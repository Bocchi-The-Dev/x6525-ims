#!/system/bin/sh
# Late_start service stage. This is NON-BLOCKING, so it is safe to wait for
# Android to finish booting before changing settings/overlays.
#
# Android 15+ / dual-SIM:
#   - preferred_network_mode0 and preferred_network_mode1 are both set
#   - overlays are only touched when they actually exist
#   - SELinux rules use magiskpolicy when present, otherwise KernelSU's
#     `ksud sepolicy apply`

MODDIR=${0%/*}
TAG=SprdImsUnified

log_msg() {
    if command -v log >/dev/null 2>&1; then
        log -t "$TAG" "$1"
    fi
}

# Wait for boot completion, but never hang forever.
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ "$i" -lt 100 ]; do
    sleep 3
    i=$((i + 1))
done
sleep 3

# ---------------------------------------------------------------------------
# Network / VoLTE properties (global, used by both SIM slots)
# ---------------------------------------------------------------------------
setprop persist.sys.phh.ims.floss true 2>/dev/null
setprop persist.vendor.sys.volte.enable true 2>/dev/null
setprop persist.ims.apn ims 2>/dev/null
setprop gsm.radio.networkmode 9 2>/dev/null

# LTE/4G preferred for slot 0 and slot 1. Missing/empty slots ignore this.
if command -v settings >/dev/null 2>&1; then
    settings put global preferred_network_mode 9 2>/dev/null
    settings put global preferred_network_mode0 9 2>/dev/null
    settings put global preferred_network_mode1 9 2>/dev/null
fi

# ---------------------------------------------------------------------------
# Mobile data recovery after a data off/on toggle
# ---------------------------------------------------------------------------
# On Android 17 GSIs the Unisoc RIL sometimes does not deliver the
# data-call-list change that AOSP's DataNetwork waits for after
# deactivateDataCall(). The network stays in DISCONNECTING for the full
# anomaly timeout (300 s default), so toggling mobile data off/on appears to
# break data until the phone process is restarted. Shorten the timeout so the
# framework transitions to DISCONNECTED and reconnects by itself within a few
# seconds. It only affects the fallback path; a normal RIL event still wins.
if command -v device_config >/dev/null 2>&1; then
    device_config put telephony anomaly_network_disconnecting_timeout 5000 2>/dev/null
    log_msg "Data disconnect recovery timeout set to 5s"
fi

# ---------------------------------------------------------------------------
# PHH-style overlays. Only enable/disable packages that are installed.
# ---------------------------------------------------------------------------
if command -v cmd >/dev/null 2>&1; then
    for ov in me.phh.treble.overlay.sprdims_telephony \
        org.buffy.treble.overlay.sprdims.framework \
        org.buffy.treble.overlay.sprdims.telephony; do
        if cmd overlay list 2>/dev/null | grep -q "$ov"; then
            cmd overlay enable "$ov" 2>/dev/null
        fi
    done
    for ov in \
        me.phh.treble.overlay.flossims_telephony \
        me.phh.treble.overlay.mtkims_telephony \
        me.phh.treble.overlay.cafims_telephony \
        me.phh.treble.overlay.slsiims_telephony \
        me.phh.treble.overlay.hwims_telephony \
        com.android.overlay.imsstack_telephony \
        com.langsdorff.overlay.ims_telephony
    do
        if cmd overlay list 2>/dev/null | grep -q "$ov"; then
            cmd overlay disable "$ov" 2>/dev/null
        fi
    done
fi

# ---------------------------------------------------------------------------
# SELinux rules (Magisk or KernelSU)
# ---------------------------------------------------------------------------
KSUD=/data/adb/ksud
[ -x "$KSUD" ] || KSUD=$(command -v ksud 2>/dev/null)

apply_policy() {
    if command -v magiskpolicy >/dev/null 2>&1; then
        magiskpolicy --live "allow priv_app ext_radio_service service_manager find" 2>/dev/null
        magiskpolicy --live "allow priv_app default_android_service service_manager find" 2>/dev/null
        magiskpolicy --live "allow priv_app radio_prop property_service set" 2>/dev/null
        magiskpolicy --live "allow priv_app radio binder { call transfer }" 2>/dev/null
        magiskpolicy --live "allow priv_app rild binder { call transfer }" 2>/dev/null
        magiskpolicy --live "allow priv_app property_socket sock_file { write }" 2>/dev/null
    elif [ -n "$KSUD" ] && [ -f "$MODDIR/sepolicy.rule" ]; then
        "$KSUD" sepolicy apply "$MODDIR/sepolicy.rule" >/dev/null 2>&1
    fi
}
apply_policy

# ---------------------------------------------------------------------------
# ims_bridged daemon
# ---------------------------------------------------------------------------
if [ "$(getprop init.svc.ims_bridged)" = "running" ]; then
    : # init-based service is running
elif command -v pidof >/dev/null 2>&1 && pidof ims_bridged >/dev/null 2>&1; then
    : # already started directly
elif [ -x /system/system_ext/bin/ims_bridged ]; then
    nohup /system/system_ext/bin/ims_bridged >/dev/null 2>&1 &
    log_msg "Started ims_bridged daemon (direct, not via init)"
fi

if [ "$(getprop init.svc.vendor.ril-daemon)" != "running" ]; then
    setprop ctl.start vendor.ril-daemon 2>/dev/null
fi

# ---------------------------------------------------------------------------
# Wi-Fi Calling / IWLAN
# ---------------------------------------------------------------------------
# The vendor IwlanQualifiedNetworksService binds but never reports qualified networks (its
# SRMI channel is permanently "not ready"), so the framework keeps preferred transport at
# WWAN for the IMS APN type and never asks IwlanDataService for a WLAN IMS PDN. Point the
# qualified networks service at our stub, which reports IWLAN for IMS while Wi-Fi is up.
if command -v settings >/dev/null 2>&1; then
    settings put global wfc_ims_enabled 1 2>/dev/null
    settings put global wfc_ims_mode 2 2>/dev/null
fi
if command -v cmd >/dev/null 2>&1 && [ -d /system/system_ext/priv-app/iwlanqns ]; then
    for slot in 0 1 2; do
        cmd phone cc set-value -s "$slot" \
            -p carrier_qualified_networks_service_package_override_string \
            org.buffy.iwlanqns >/dev/null 2>&1
    done
    log_msg "Qualified networks service overridden by org.buffy.iwlanqns"
fi

log_msg "Applied: stock Unisoc IMS v15, VoLTE on, LTE mode 9, slots 0+1, RRO overlays enabled"

# ---------------------------------------------------------------------------
# SELinux stays enforcing. Anything this module needs is in sepolicy.rule; a
# denial here means the rule set is incomplete, not that enforcing is wrong.
# ---------------------------------------------------------------------------
if [ "$(getenforce)" = "Enforcing" ]; then
    log_msg "service: SELinux enforcing, IMS rules applied"
fi
