#!/system/bin/sh
# Shared capability detection for the Unisoc IMS module.
#
# Both boot stages source this so they agree on what the device and the GSI in
# front of it actually expose. Nothing here assumes a particular GSI: every
# vendor-specific action is gated on a probe, and every probe failure is
# reported as a log line rather than aborting the script.

TAG=SprdImsUnified
MODDIR=${MODDIR:-${0%/*}}

log_msg() {
    if command -v log >/dev/null 2>&1; then
        log -t "$TAG" "$1"
    fi
    return 0
}

# ---------------------------------------------------------------------------
# Property helper
# ---------------------------------------------------------------------------
# resetprop can write ro.* properties before the property service locks them;
# plain setprop silently fails on those. KernelSU ships resetprop, older PHH
# GSIs ship resetprop_phh, Magisk has magiskpolicy's sibling as well.
set_prop() {
    _key="$1"
    _val="$2"
    if command -v resetprop >/dev/null 2>&1; then
        resetprop -n "$_key" "$_val" 2>/dev/null && return 0
    fi
    if [ -x /system/bin/resetprop_phh ]; then
        /system/bin/resetprop_phh "$_key" "$_val" 2>/dev/null && return 0
    fi
    setprop "$_key" "$_val" 2>/dev/null
    return 0
}

# ---------------------------------------------------------------------------
# Platform detection
# ---------------------------------------------------------------------------
# The IMS APK, the ims_bridged daemon and the radio properties are Unisoc
# specific. On any other SoC the module should install harmlessly and do
# nothing, rather than setting network modes or props its radio never wanted.
is_unisoc() {
    _ids="$(getprop ro.board.platform)$(getprop ro.hardware)$(getprop ro.product.board)$(getprop ro.soc.model)"
    case "$_ids" in
        *ums*|*sprd*|*unisoc*|*sharkl*|*qogirn*|*UMS*|*SPRD*|*Unisoc*|*T60[0-9]*|*T61[0-9]*|*T72[0-9]*|*T75[0-9]*|*T76[0-9]*)
            return 0
            ;;
    esac
    return 1
}

# Is a Unisoc IMS radio HAL actually published? Without it the app can run but
# can never register, so it is worth saying so out loud at boot.
has_ims_radio() {
    command -v service >/dev/null 2>&1 || return 1
    service list 2>/dev/null | grep -qE 'radio\.ims\.IImsRadio|sprd\.hardware\.radio\.ims|unisoc\.hardware\.radio\.ims'
}

# ---------------------------------------------------------------------------
# SELinux policy application
# ---------------------------------------------------------------------------
# Magisk has magiskpolicy; KernelSU has `ksud sepolicy apply <file>`; APatch
# has `apd sepolicy apply`. Fall back quietly when none is usable.
apply_sepolicy() {
    _rules="
allow priv_app ext_radio_service service_manager find
allow priv_app default_android_service service_manager find
allow priv_app radio_prop property_service set
allow priv_app radio binder { call transfer }
allow priv_app rild binder { call transfer }
allow priv_app property_socket sock_file { write }
"
    if command -v magiskpolicy >/dev/null 2>&1; then
        echo "$_rules" | while read -r _rule; do
            [ -n "$_rule" ] || continue
            magiskpolicy --live "$_rule" 2>/dev/null
        done
        return 0
    fi

    _rule_file="$MODDIR/sepolicy.rule"
    [ -f "$_rule_file" ] || return 1

    for _tool in /data/adb/ksud ksud /data/adb/apd apd; do
        case "$_tool" in
            /*) [ -x "$_tool" ] || continue ;;
            *) command -v "$_tool" >/dev/null 2>&1 || continue ;;
        esac
        "$_tool" sepolicy apply "$_rule_file" >/dev/null 2>&1 && return 0
    done
    return 1
}

# ---------------------------------------------------------------------------
# Privileged app permissions
# ---------------------------------------------------------------------------
# The bundled IMS APK is signed with the AOSP test platform key. GSIs built
# with a different key (or with ro.control_privapp_permissions=enforce) would
# refuse its privileged permissions and the app would start unprivileged and
# bind nothing. Downgrading enforcement to log is what makes the module
# portable across GSIs; it is reported so the value is never a mystery.
ensure_privapp_logging() {
    _cur="$(getprop ro.control_privapp_permissions)"
    case "$_cur" in
        log)
            return 0
            ;;
        ""|enforce)
            if set_prop ro.control_privapp_permissions log; then
                log_msg "privapp permissions: ${_cur:-unset} -> log (portability)"
                return 0
            fi
            log_msg "privapp permissions: ${_cur:-unset}, could not change (expect denials)"
            ;;
        *)
            log_msg "privapp permissions: $_cur"
            ;;
    esac
    return 0
}

# ---------------------------------------------------------------------------
# Overlay (RRO) helpers
# ---------------------------------------------------------------------------
# Overlay packages that bind some other IMS implementation as MmTel. If one of
# these is enabled it wins over our overlay, so they are disabled. The list is
# a superset of the ones seen on PHH, TrebleDroid, AOSP/Langsdorff and vendor
# GSIs; anything else matching an "ims" pattern is only logged, so a new GSI
# shows up in logcat instead of silently losing MmTel.
# Ours plus the PHH Spreadtrum overlay, which points MmTel at the same app; it is
# an ally, not a rival, and on PHH GSIs it is the one that does the binding.
IMS_OVERLAY_OURS="org.buffy.treble.overlay.sprdims.framework org.buffy.treble.overlay.sprdims.telephony me.phh.treble.overlay.sprdims_telephony"
IMS_OVERLAY_CONFLICTS="com.android.overlay.imsstack_telephony com.langsdorff.overlay.ims_telephony me.phh.treble.overlay.flossims_telephony me.phh.treble.overlay.mtkims_telephony me.phh.treble.overlay.cafims_telephony me.phh.treble.overlay.slsiims_telephony me.phh.treble.overlay.hwims_telephony org.lineageos.overlay.ims_telephony"

overlay_list() {
    # Only state-prefixed lines are overlays; bare lines are target packages.
    cmd overlay list 2>/dev/null \
        | sed -n -e 's/^\[[ x-]\][[:space:]]*//p' -e 's/^---[[:space:]]*//p' \
        | grep -E '^[A-Za-z0-9_.]+$' | sort -u
}

overlay_installed() {
    overlay_list | grep -qx "$1"
}

# Enabled state as reported by `cmd overlay list` ("[x] pkg" vs "[ ] pkg").
overlay_enabled() {
    command -v cmd >/dev/null 2>&1 || return 1
    cmd overlay list 2>/dev/null | grep -qE "^\[x\][[:space:]]*$1$"
}

pkg_installed() {
    command -v pm >/dev/null 2>&1 || return 1
    pm list packages 2>/dev/null | grep -qx "package:$1"
}

# Is this a PHH/TrebleDroid GSI? Those carry an IMS selector of their own
# (persist.sys.phh.ims.caf / .floss / .sec) that can mount a different IMS app
# under us. The properties only exist there, so they are probed rather than
# assumed, and left alone on every other GSI.
is_phh_gsi() {
    case "$(getprop ro.phh.build.version)$(getprop persist.sys.phh.ims.floss)$(getprop persist.sys.phh.ims.caf)" in
        "") return 1 ;;
    esac
    return 0
}

# Tell a PHH GSI not to substitute its own IMS implementation. This is the
# single most GSI-specific thing the module does, so it is both gated and
# idempotent: on a plain AOSP/Lineage GSI it does nothing at all.
neutralise_phh_ims() {
    is_phh_gsi || return 1
    _changed=0
    for _k in caf floss sec; do
        _cur="$(getprop "persist.sys.phh.ims.$_k")"
        [ "$_cur" = "false" ] && continue
        set_prop "persist.sys.phh.ims.$_k" false && _changed=1
    done
    [ "$_changed" = "1" ] && log_msg "phh ims selector: caf/floss/sec -> false (vendor IMS owns MmTel)"
    return 0
}

# Enable ours, disable the known conflicting ones. Unknown "ims" overlays are
# only reported. Sets OVERLAYS_CHANGED=1 when this call actually moved an overlay
# in or out, which is what the caller needs to know: the new state only reaches
# a process that starts afterwards.
OVERLAYS_CHANGED=0
reconcile_overlays() {
    command -v cmd >/dev/null 2>&1 || return 1
    OVERLAYS_CHANGED=0

    for _ov in $IMS_OVERLAY_CONFLICTS; do
        if overlay_installed "$_ov" && overlay_enabled "$_ov"; then
            cmd overlay disable "$_ov" 2>/dev/null && OVERLAYS_CHANGED=1
            log_msg "overlay disabled: $_ov"
        fi
    done

    for _ov in $IMS_OVERLAY_OURS; do
        if overlay_installed "$_ov"; then
            if overlay_enabled "$_ov"; then
                log_msg "overlay already enabled: $_ov"
            else
                cmd overlay enable "$_ov" 2>/dev/null && OVERLAYS_CHANGED=1
                log_msg "overlay enabled: $_ov"
            fi
        else
            log_msg "overlay pending scan: $_ov"
        fi
    done

    known=" $IMS_OVERLAY_OURS $IMS_OVERLAY_CONFLICTS "
    for _ov in $(overlay_list | grep -iE 'ims'); do
        case "$known" in
            *" $_ov "*) ;;
            *) log_msg "overlay noticed (not touched): $_ov" ;;
        esac
    done
    return 0
}

# ---------------------------------------------------------------------------
# Is the vendor IMS app bound as an ImsService?
# ---------------------------------------------------------------------------
# com.android.phone binds it through ImsResolver, so a ServiceRecord owned by
# com.android.phone is the observable proof. Absent output means "not bound",
# which is exactly what has to be fixed - except when dumpsys is unavailable, in
# which case the caller must not act on a guess.
ims_service_bound() {
    command -v dumpsys >/dev/null 2>&1 || return 0
    dumpsys activity services com.spreadtrum.ims 2>/dev/null | grep -q 'ServiceRecord'
}

# Restart the telephony process. ImsResolver reads config_ims_mmtel_package once,
# when com.android.phone starts, and a late_start service always runs after that:
# an overlay enabled here would otherwise only take effect on the next reboot.
restart_phone_process() {
    _pid=$(pidof com.android.phone 2>/dev/null)
    [ -n "$_pid" ] || return 1
    kill -9 $_pid 2>/dev/null || return 1
    return 0
}

# ---------------------------------------------------------------------------
# IWLAN qualified-networks stub: is it needed at all?
# ---------------------------------------------------------------------------
# The vendor IwlanQualifiedNetworksService answers "which transports are usable
# for IMS" by asking SRMI, and the vendor IwlanDataService builds the tunnel the
# same way. So a stub only earns its place when BOTH are true:
#
#   1. the vendor QNS cannot report (no SRMI manager service), so the framework
#      needs telling that IMS is allowed on WLAN, and
#   2. something on this device can actually answer with a tunnel - i.e. the
#      WLAN IMS data service has been pointed at a package that does not itself
#      need SRMI (carrier_data_service_wlan_package_override_string).
#
# Without (2) the stub would only move the framework onto a WLAN IMS path that
# nothing can bring up, which is worse than leaving it alone. That is the exact
# situation on a build with no SRMI and no alternate data service, so the answer
# there is "not worthwhile": no stub, no override.
# Two generations exist: the AIDL manager used by IMS v35 (Android 15) and the
# legacy Java binder service used by IMS v33 (Android 13) + Srmi.apk.
SRMI_SERVICES="vendor.unisoc.frameworks.srmi.ISrmiManager/default com.sprd.srmi.ISrmiService"
QNS_KEY=carrier_qualified_networks_service_package_override_string
WLAN_DATA_KEY=carrier_data_service_wlan_package_override_string
QNS_STUB_OPT_OUT=${QNS_STUB_OPT_OUT:-/data/adb/sprdims_unified/disable_iwlan_stub}
QNS_STUB_FORCE=${QNS_STUB_FORCE:-/data/adb/sprdims_unified/force_iwlan_stub}

srmi_present() {
    command -v service >/dev/null 2>&1 || return 1
    _list=$(service list 2>/dev/null) || return 1
    for _svc in $SRMI_SERVICES; do
        case "$_list" in *"$_svc"*) return 0 ;; esac
    done
    return 1
}

# ---------------------------------------------------------------------------
# MmTel binding without an RRO
# ---------------------------------------------------------------------------
# The overlay points com.android.phone's config_ims_mmtel_package at the vendor
# app, but an RRO only lands if the GSI's phone APK still has that resource and
# the overlay is actually scanned. AOSP also honours a per-subscription carrier
# config override with the same effect, and that key exists on every Android
# 13+ GSI regardless of how its resources are laid out. Setting both means the
# binding survives a GSI whose phone overlay surface differs.
#
# The carrier-config half is gated by TelephonyShellCommand's cc command:
#
#   if (!UserHandle.isSameApp(Binder.getCallingUid(), Process.ROOT_UID)
#           || TelephonyUtils.IS_USER) {
#       getErrPrintWriter().println("cc: Permission denied.");
#
# That is root on a non-user build only. A production GSI - ro.build.type=user,
# as on the X6525 - answers "cc: Permission denied." (exit 255) to every UID,
# root included, so the CLI cannot write an override there. The values are
# written through the cached default-app bundle instead (see
# carrier_config_overrides() below), which needs no permission at all at
# post-fs-data. Reads have a second fallback as well, because CarrierConfigLoader
# prints the effective bundles through dumpsys, which is not gated - and
# wlan_tunnel_possible() has to read one of them to decide whether the IWLAN
# stub is worth installing.
IMS_CC_MMTEL_PKG=config_ims_mmtel_package_override_string
IMS_CC_PKG=config_ims_package_override_string
IMS_TARGET_PKG=com.spreadtrum.ims
CC_DENIED=0

# Is the carrier-config CLI usable at all? Sticky, so one denial stops the rest
# of this process from repeating the same failed call for every slot and key,
# and logged once with the reason.
cc_available() {
    [ "$CC_DENIED" = "1" ] && return 1
    command -v cmd >/dev/null 2>&1 || return 1
    case "$(getprop ro.build.type)" in
        user)
            CC_DENIED=1
            log_msg "carrier config: cmd phone cc is root-only on non-user builds and this is ro.build.type=user, overrides unavailable"
            return 1
            ;;
    esac
    return 0
}

# A denial can also come back at runtime on a build whose type looks usable, so
# treat the message as authoritative too.
cc_denied() {
    case "$1" in
        *"Permission denied"*) CC_DENIED=1; return 0 ;;
    esac
    return 1
}

# Write one override. An empty value clears it: the CLI takes no value for null.
# Prints nothing when accepted, so silence is the success signal.
cc_set() {
    cc_available || return 1
    _key="$1"
    _val="$2"
    _ok=0
    for _slot in 0 1 2; do
        if [ -n "$_val" ]; then
            _out=$(cmd phone cc set-value -s "$_slot" -p "$_key" "$_val" 2>&1)
        else
            _out=$(cmd phone cc set-value -s "$_slot" -p "$_key" 2>&1)
        fi
        if cc_denied "$_out"; then
            log_msg "carrier config: cmd phone cc denied by the ROM, overrides unavailable"
            return 1
        fi
        [ -z "$_out" ] && _ok=1
    done
    [ "$_ok" = "1" ]
}

bind_mmtel_via_carrier_config() {
    command -v cmd >/dev/null 2>&1 || return 1
    pkg_installed "$IMS_TARGET_PKG" || return 1
    cc_available || return 1
    _ok=0
    cc_set "$IMS_CC_MMTEL_PKG" "$IMS_TARGET_PKG" && _ok=1
    cc_set "$IMS_CC_PKG" "$IMS_TARGET_PKG" && _ok=1
    [ "$_ok" = "1" ] || return 1
    _seen=$(cc_value "$IMS_CC_MMTEL_PKG")
    case "$_seen" in
        "$IMS_TARGET_PKG") log_msg "mMTel via carrier config: $IMS_CC_MMTEL_PKG=$_seen" ;;
        *) log_msg "mMTel via carrier config: set, not yet readable (${_seen:-none})" ;;
    esac
    return 0
}

# Read a carrier-config value. `get-value` takes no -p (that is a set-value
# flag), prints "key  TYPE  \"value\"", and fails with "No valid subscription"
# on a slot with no SIM, so cc is tried on each slot. Where cc is unavailable the
# value comes from `dumpsys carrier_config`: CarrierConfigLoader prints the
# platform default bundle first and every phone's carrier-app, persistent
# override and override bundles after it, so the last non-empty value seen for
# the key is the one the framework is using.
cc_value() {
    _key="$1"

    if cc_available; then
        for _slot in 0 1 2; do
            _out=$(cmd phone cc get-value -s "$_slot" "$_key" 2>&1 | tr -d '\r')
            cc_denied "$_out" && break
            case "$_out" in
                *\"*\"*)
                    _val=${_out#*\"}
                    _val=${_val%%\"*}
                    if [ -n "$_val" ]; then
                        printf '%s\n' "$_val"
                        return 0
                    fi
                    ;;
            esac
        done
    fi

    command -v dumpsys >/dev/null 2>&1 || return 1
    _val=$(dumpsys carrier_config 2>/dev/null | awk -v k="$_key" '
        { line = $0; sub(/^[ \t]+/, "", line) }
        index(line, k " = ") == 1 {
            v = substr(line, length(k) + 4)
            sub(/[ \t]+$/, "", v)
            if (v != "" && v != "null") last = v
        }
        END { if (last != "") print last }
    ')
    [ -n "$_val" ] || return 1
    printf '%s\n' "$_val"
}

# ---------------------------------------------------------------------------
# Carrier-config overrides written through the cached default bundle
# ---------------------------------------------------------------------------
# `cc` refuses to write on a user build, but the default app's bundle is cached
# on disk as plain XML and com.android.phone re-reads that cache every time it
# starts. So the keys are written there instead, at post-fs-data, before the
# phone process that reads them exists. Two jobs are done with it:
#
#   - MmTel binding. Android 16 reads config_ims_mmtel_package_override_string
#     from carrier config; the old config_ims_mmtel_package resource (which the
#     RRO below still sets) is no longer consulted, so without this key the
#     resolver binds nothing and calls never reach IMS.
#   - Wi-Fi Calling groundwork: WFC reported available, wifi-preferred, and both
#     IWLAN services pointed at the vendor app and this module's QNS stub.
CC_CACHE_DIR=${CC_CACHE_DIR:-/data/user_de/0/com.android.phone/files}
TELEPHONY_DB=${TELEPHONY_DB:-/data/user_de/0/com.android.providers.telephony/databases/telephony.db}
WFC_DATA_DIR=${WFC_DATA_DIR:-/data/adb/sprdims_unified}
CC_OVERRIDE_KEYS="config_ims_mmtel_package_override_string carrier_wfc_ims_available_bool carrier_wfc_supports_wifi_only_bool carrier_default_wfc_ims_enabled_bool carrier_wfc_ims_roaming_available_bool carrier_promote_wfc_on_call_fail_bool carrier_default_wfc_ims_mode_int carrier_default_wfc_ims_roaming_mode_int carrier_data_service_wlan_package_override_string carrier_qualified_networks_service_package_override_string"
CC_OVERRIDE_BLOCK='<string name="config_ims_mmtel_package_override_string">com.spreadtrum.ims</string>
<boolean name="carrier_wfc_ims_available_bool" value="true" />
<boolean name="carrier_default_wfc_ims_enabled_bool" value="true" />
<boolean name="carrier_wfc_supports_wifi_only_bool" value="false" />
<boolean name="carrier_wfc_ims_roaming_available_bool" value="true" />
<boolean name="carrier_promote_wfc_on_call_fail_bool" value="true" />
<int name="carrier_default_wfc_ims_mode_int" value="2" />
<int name="carrier_default_wfc_ims_roaming_mode_int" value="2" />
<string name="carrier_data_service_wlan_package_override_string">com.spreadtrum.ims</string>
<string name="carrier_qualified_networks_service_package_override_string">org.buffy.iwlanqns</string>'

# Rewrite one cached bundle: drop any previous copy of our keys so values are
# replaced rather than duplicated, then splice the block in before </bundle>.
# The result is written through the original inode, which keeps the radio:radio
# ownership and the radio_data_file label com.android.phone expects.
cc_override_apply_file() {
    _f="$1"
    _blk=$WFC_DATA_DIR/wfc_block
    mkdir -p "$WFC_DATA_DIR" 2>/dev/null
    printf '%s\n' "$CC_OVERRIDE_BLOCK" > "$_blk" 2>/dev/null || return 1
    awk -v bf="$_blk" -v keys="$CC_OVERRIDE_KEYS" '
        BEGIN { n = split(keys, k, " ") }
        {
            for (i = 1; i <= n; i++)
                if (index($0, "name=\"" k[i] "\"") > 0) next
            if (index($0, "</bundle>") > 0 && !done) {
                while ((getline line < bf) > 0) print line
                done = 1
            }
            print
        }' "$_f" > "$_f.wfc.new" 2>/dev/null || { rm -f "$_f.wfc.new"; return 1; }
    cat "$_f.wfc.new" > "$_f" || { rm -f "$_f.wfc.new"; return 1; }
    rm -f "$_f.wfc.new"
    return 0
}

# One cached bundle per subscription (keyed by ICCID hash and carrier id), so
# every file is rewritten. Returns non-zero when no cache exists yet, which is
# normal on the first boot after install and fixes itself on the next one.
carrier_config_overrides() {
    [ -d "$CC_CACHE_DIR" ] || return 1
    _n=0
    for _f in "$CC_CACHE_DIR"/carrierconfig-com.android.carrierconfig-*.xml; do
        [ -f "$_f" ] || continue
        cc_override_apply_file "$_f" && _n=$((_n + 1))
    done
    [ "$_n" -gt 0 ] || return 1
    log_msg "cc: overrides written for $_n subscription bundle(s)"
    return 0
}

# Android 15+ keeps the WFC user switch per subscription in the SIM-info DB (the
# Settings.Global keys are only a fallback), and -1 means "never set". Written
# here rather than from service.sh because the provider caches rows once it is
# running. Existing choices are never overwritten.
wfc_subscription_defaults() {
    command -v sqlite3 >/dev/null 2>&1 || return 1
    [ -f "$TELEPHONY_DB" ] || return 1
    sqlite3 "$TELEPHONY_DB" \
        "update siminfo set wfc_ims_enabled=1, wfc_ims_mode=2, wfc_ims_roaming_enabled=1, wfc_ims_roaming_mode=2 where wfc_ims_enabled=-1;" \
        >/dev/null 2>&1 || return 1
    log_msg "wfc: SIM-info WFC defaults applied where unset"
    return 0
}

# Is there a WLAN IMS data service that can build a tunnel without SRMI?
wlan_tunnel_possible() {
    srmi_present && return 0
    _pkg=$(cc_value "$WLAN_DATA_KEY")
    [ -n "$_pkg" ] || return 1
    pkg_installed "$_pkg" || return 1
    return 0
}

qns_stub_needed() {
    is_unisoc || return 1
    [ -f "$QNS_STUB_OPT_OUT" ] && return 1
    [ -f "$QNS_STUB_FORCE" ] && return 0
    srmi_present && return 1
    wlan_tunnel_possible
}

# ---------------------------------------------------------------------------
# Network mode
# ---------------------------------------------------------------------------
# Preferred network mode values are RIL-specific; blindly writing 9 (LTE /
# GSM / WCDMA) on a 5G-capable or CDMA device would strip capabilities. Only
# force LTE when the current setting has no LTE in it, and only on Unisoc.
ensure_lte_mode() {
    command -v settings >/dev/null 2>&1 || return 1

    _changed=0
    for _key in preferred_network_mode preferred_network_mode0 preferred_network_mode1; do
        _cur="$(settings get global "$_key" 2>/dev/null | tr -d '\r')"
        case "$_cur" in
            ''|null|0|1|2|3|4|5|6|7)
                settings put global "$_key" 9 2>/dev/null && _changed=1
                log_msg "network mode $_key: ${_cur:-unset} -> 9 (LTE/GSM/WCDMA)"
                ;;
            *)
                log_msg "network mode $_key: $_cur (kept)"
                ;;
        esac
    done
    [ "$_changed" = "1" ]
}
