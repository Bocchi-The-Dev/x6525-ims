#!/system/bin/sh
# Late_start service stage. Non-blocking, so it is safe to wait for Android to
# finish booting before touching settings/overlays.
#
# Portability rules used throughout:
#   * every Unisoc-only action is gated on is_unisoc()
#   * network mode is only forced when the current value has no LTE in it
#   * overlays are only touched when the package is actually installed
#   * SELinux uses magiskpolicy, ksud or apd, whichever exists
#   * a probe failure is logged, never fatal

MODDIR=${0%/*}
. "$MODDIR/common.sh"

# Wait for boot completion, but never hang forever.
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ "$i" -lt 100 ]; do
    sleep 3
    i=$((i + 1))
done
sleep 3

log_msg "service: start ($(getprop ro.build.version.release) / SDK $(getprop ro.build.version.sdk))"

# Belt and braces for the sysconfig allow-in-power-save entry: an exempt app is
# allowed to start its adapter service from Application.onCreate(). Without it
# ImsApp throws BackgroundServiceStartNotAllowedException and crash loops.
if is_unisoc; then
    for pkg in com.spreadtrum.ims com.sprd.srmi; do
        cmd deviceidle whitelist "+$pkg" >/dev/null 2>&1 && log_msg "service: power-save exemption -> $pkg"
    done
fi

if is_unisoc; then
    UNISOC=1
else
    UNISOC=0
    log_msg "service: non-Unisoc platform, applying only generic settings"
fi

# ---------------------------------------------------------------------------
# Network / VoLTE properties
# ---------------------------------------------------------------------------
setprop persist.ims.apn ims 2>/dev/null

if [ "$UNISOC" = "1" ]; then
    # Unisoc IMS stack switches. Unknown on other SoCs, so never set there.
    setprop persist.vendor.sys.volte.enable true 2>/dev/null
    setprop gsm.radio.networkmode 9 2>/dev/null

    # On a PHH/TrebleDroid GSI, stop its IMS selector from mounting a competing
    # implementation. No-op everywhere else.
    neutralise_phh_ims || true

    ensure_lte_mode || true
else
    # Keep whatever LTE/5G selection the GSI and carrier already agree on.
    log_msg "service: network mode left untouched ($(settings get global preferred_network_mode0 2>/dev/null))"
fi

# ---------------------------------------------------------------------------
# Mobile data recovery after a data off/on toggle
# ---------------------------------------------------------------------------
# On the Unisoc RIL the data-call-list change after deactivateDataCall() is
# sometimes not delivered, and the network sits in DISCONNECTING for the full
# anomaly timeout. Only meaningful with that RIL, so gate it.
if [ "$UNISOC" = "1" ] && command -v device_config >/dev/null 2>&1; then
    device_config put telephony anomaly_network_disconnecting_timeout 5000 2>/dev/null
    log_msg "service: data disconnect recovery timeout set to 5s"
fi

# ---------------------------------------------------------------------------
# Overlays: bind com.spreadtrum.ims as MmTel, disable competing IMS overlays
# ---------------------------------------------------------------------------
if [ "$UNISOC" = "1" ]; then
    reconcile_overlays || log_msg "service: overlay tool unavailable"

    # ImsResolver reads config_ims_mmtel_package once, when com.android.phone
    # starts, and this stage runs long after that. So an overlay enabled here
    # changes nothing for the running phone process: the MMTEL package it sees
    # stays empty and the vendor IMS app is never bound - the module looks
    # installed and does nothing until the *next* boot. Restart telephony once,
    # and only on the boot that actually changed an overlay.
    if [ "${OVERLAYS_CHANGED:-0}" = "1" ] && ! ims_service_bound; then
        if restart_phone_process; then
            log_msg "service: com.android.phone restarted so config_ims_mmtel_package is re-read"
            # The restarted process needs a moment before it binds ImsService;
            # give the log line below something truthful to report.
            _w=0
            while [ "$_w" -lt 10 ] && ! ims_service_bound; do
                sleep 2
                _w=$((_w + 1))
            done
        else
            log_msg "service: could not restart com.android.phone, binding waits for a reboot"
        fi
    fi
fi

# ---------------------------------------------------------------------------
# Bind MmTel a second way: carrier config override
# ---------------------------------------------------------------------------
# Independent of the RRO, so the app still becomes the MMTEL provider on a GSI
# whose phone overlay surface differs (or where the overlay has not been scanned
# yet). Re-applied on every boot because overrides are keyed by subscription and
# a SIM swap creates a new one.
if [ "$UNISOC" = "1" ]; then
    bind_mmtel_via_carrier_config || log_msg "service: carrier-config MmTel binding unavailable"
fi

# ---------------------------------------------------------------------------
# SELinux rules (idempotent; post-fs-data already ran them)
# ---------------------------------------------------------------------------
apply_sepolicy || log_msg "service: sepolicy apply unavailable"

# ---------------------------------------------------------------------------
# ims_bridged daemon
# ---------------------------------------------------------------------------
if [ "$UNISOC" = "1" ]; then
    if [ "$(getprop init.svc.ims_bridged)" = "running" ]; then
        : # init-based service is running
    elif command -v pidof >/dev/null 2>&1 && pidof ims_bridged >/dev/null 2>&1; then
        : # already started directly
    elif [ -x /system/system_ext/bin/ims_bridged ]; then
        nohup /system/system_ext/bin/ims_bridged >/dev/null 2>&1 &
        log_msg "service: started ims_bridged directly (no init service)"
    fi

    if [ "$(getprop init.svc.vendor.ril-daemon)" != "running" ]; then
        setprop ctl.start vendor.ril-daemon 2>/dev/null
    fi
fi

# ---------------------------------------------------------------------------
# SRMI proxy daemon (legacy Unisoc SRMI used by the Android 13 IMS app)
# ---------------------------------------------------------------------------
# srmi_proxyd owns /dev/spipe_lte15 and the srmi unix socket; the persistent
# com.sprd.srmi app only serves ISrmiService while its proxy is up. init would
# start it from system_ext/etc/init/srmi_proxyd.rc, but init parses rc files
# before module mounts exist, so start it here instead.
if [ "$UNISOC" = "1" ]; then
    if pidof srmi_proxyd >/dev/null 2>&1; then
        log_msg "service: srmi_proxyd already running"
    elif [ ! -x /system/system_ext/bin/srmi_proxyd ]; then
        log_msg "service: srmi_proxyd not in payload"
    elif [ ! -c /dev/spipe_lte15 ]; then
        log_msg "service: srmi_proxyd not started - /dev/spipe_lte15 missing"
    else
        nohup /system/system_ext/bin/srmi_proxyd >/dev/null 2>&1 &
        sleep 1
        if pidof srmi_proxyd >/dev/null 2>&1; then
            log_msg "service: srmi_proxyd started, srmi=$( srmi_present && echo present || echo missing )"
        else
            log_msg "service: srmi_proxyd exited immediately"
        fi
    fi
fi

# ---------------------------------------------------------------------------
# Wi-Fi Calling / IWLAN qualified-networks stub
# ---------------------------------------------------------------------------
# Only applied when the vendor IwlanQualifiedNetworksService actually cannot
# report: it asks SRMI for usable transports, so with no SRMI manager service it
# never reports IMS-on-WLAN and the framework keeps preferred transport at WWAN
# forever. Where SRMI is present the vendor service works and is left alone, and
# any override this module previously installed is removed again.
if [ "$UNISOC" = "1" ]; then
    if qns_stub_needed; then
        # Only fill in the user switches when they were never set, so a choice
        # made in Settings survives every boot.
        if command -v settings >/dev/null 2>&1; then
            case "$(settings get global wfc_ims_enabled 2>/dev/null)" in
                null|"") settings put global wfc_ims_enabled 1 2>/dev/null ;;
            esac
            case "$(settings get global wfc_ims_mode 2>/dev/null)" in
                null|"") settings put global wfc_ims_mode 2 2>/dev/null ;;
            esac
        fi
        if pkg_installed org.buffy.iwlanqns; then
            if cc_set "$QNS_KEY" org.buffy.iwlanqns; then
                log_msg "service: vendor QNS is SRMI-gated, override -> org.buffy.iwlanqns"
            elif [ "$CC_DENIED" = "1" ]; then
                log_msg "service: QNS override comes from the carrier-config cache (cmd phone cc unavailable)"
            else
                log_msg "service: QNS override not writable on this ROM, vendor QNS stays in use"
            fi
        else
            log_msg "service: stub needed but org.buffy.iwlanqns is not installed, skipped"
        fi
    else
        if [ -f "$QNS_STUB_OPT_OUT" ]; then
            log_msg "service: QNS stub disabled by $QNS_STUB_OPT_OUT"
        elif srmi_present; then
            log_msg "service: SRMI present, vendor QNS left alone"
        else
            log_msg "service: QNS stub not worthwhile - no SRMI and no WLAN data service that can tunnel"
        fi
        case "$(cc_value "$QNS_KEY")" in
            *org.buffy.iwlanqns*)
                if cc_set "$QNS_KEY" ""; then
                    log_msg "service: cleared stale QNS override"
                else
                    log_msg "service: stale QNS override could not be cleared on this ROM"
                fi
                ;;
        esac
    fi
fi

# ---------------------------------------------------------------------------
# Report what this GSI actually ended up with
# ---------------------------------------------------------------------------
log_msg "service: ims.apk=$( [ -f /system/system_ext/priv-app/ims/ims.apk ] && echo present || echo missing ) hal=$( has_ims_radio && echo present || echo missing ) privapp=$(getprop ro.control_privapp_permissions) enforcing=$(getenforce 2>/dev/null) phh=$( is_phh_gsi && echo yes || echo no )"

# Give IMS a bounded chance to register, then record the result. This is a log
# line only; registration itself is driven by telephony.
n=0
while [ "$n" -lt 10 ]; do
    state="$(getprop gsm.sys.volte.state)"
    case "$state" in
        *,1*) break ;;
    esac
    sleep 3
    n=$((n + 1))
done
log_msg "service: votle=$(getprop gsm.sys.volte.state) vowifi=$(getprop gsm.sys.vowifi.state)"

log_msg "service: done (UNISOC=$UNISOC)"
