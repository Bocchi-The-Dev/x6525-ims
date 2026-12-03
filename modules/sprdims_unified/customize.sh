# UniSoc GSI Call Fix - Android 15+ IMS port

ui_print ""
ui_print " Unisoc IMS + VoLTE for GSIs"
ui_print " $(sed -n 's/^version=//p' "$MODPATH/module.prop" 2>/dev/null | head -1) by Nova"
ui_print " ====================================="
ui_print ""
ui_print " Stock Unisoc IMS (com.spreadtrum.ims) v15"
ui_print " patched for Generic System Images."
ui_print ""
ui_print " This module applies:"
ui_print " 1. Patched stock IMS APK (system_ext/priv-app)"
ui_print " 2. Missing Unisoc IMS framework classes, bundled"
ui_print " 3. ims_bridged daemon + libimsbrd.so"
ui_print " 4. VoLTE enablement properties (Unisoc platforms only)"
ui_print " 5. LTE preferred network mode when the device has none"
ui_print " 6. SELinux rules for IMS communication"
ui_print " 7. RRO overlays binding com.spreadtrum.ims as MmTel"
ui_print "    (org.buffy.treble.overlay.sprdims.*)"
ui_print ""

[ -n "$MODPATH" ] && MODDIR="$MODPATH"
MODDIR=${MODDIR:-${0%/*}}
. "$MODDIR/common.sh"

SDK=$(getprop ro.build.version.sdk)
REL=$(getprop ro.build.version.release)
ui_print " Android: ${REL:-unknown} (SDK ${SDK:-unknown})"
if [ -n "$SDK" ] && [ "$SDK" -lt 35 ] 2>/dev/null; then
    ui_print " WARNING: this APK targets Android 15+ (SDK 35+)."
    ui_print "          Older releases need the upstream Android 14 module."
fi

if is_unisoc; then
    ui_print " Platform: Unisoc ($(getprop ro.board.platform)) - full feature set"
else
    ui_print " Platform: $(getprop ro.board.platform) (not Unisoc)"
    ui_print " The IMS APK and radio properties are Unisoc specific."
    ui_print " The module will install but skip every Unisoc-only step,"
    ui_print " so a non-Unisoc device is left exactly as it was."
fi

# The IWLAN qualified-networks stub only exists to work around a vendor QNS
# that is gated on SRMI. If this device has SRMI (vendor QNS works) or the user
# opted out, drop it from the payload so nothing overrides telephony at all.
QNS_DIR="$MODPATH/system/system_ext/priv-app/iwlanqns"
if [ -d "$QNS_DIR" ]; then
    if qns_stub_needed; then
        ui_print " IWLAN QNS stub: kept (vendor QNS is SRMI-gated)"
    else
        rm -rf "$QNS_DIR"
        rm -f "$MODPATH/system/system_ext/etc/permissions/privapp-permissions-org.buffy.iwlanqns.xml"
        ui_print " IWLAN QNS stub: removed from payload (not needed)"
        if [ -f "$QNS_STUB_OPT_OUT" ]; then
            ui_print "   disabled by $QNS_STUB_OPT_OUT"
        elif srmi_present; then
            ui_print "   SRMI manager present: the vendor QNS works here"
        else
            ui_print "   no SRMI and no WLAN IMS data service that can tunnel"
            ui_print "   (the stub would only move IMS onto a path nothing can bring up)"
        fi
    fi
fi

RIL_IMPL=$(getprop gsm.version.ril-impl)
NET_TYPE=$(getprop gsm.network.type)
VOLTE_STATE=$(getprop gsm.sys.volte.state)
ui_print " Current RIL: ${RIL_IMPL:-unknown}"
ui_print " Network: ${NET_TYPE:-unknown}"
ui_print " VoLTE state: ${VOLTE_STATE:-not registered yet}"
ui_print ""

if command -v service >/dev/null 2>&1; then
    if service list 2>/dev/null | grep -q 'vendor.unisoc.hardware.radio.ims.IImsRadio'; then
        ui_print " Unisoc IMS HAL: found"
    else
        ui_print " WARNING: vendor.unisoc.hardware.radio.ims.IImsRadio not found."
        ui_print "          This device may not expose the Unisoc IMS radio."
    fi
fi

# File modes (zip extraction normally preserves them, but be explicit).
chmod 0755 "$MODPATH/customize.sh" "$MODPATH/post-fs-data.sh" "$MODPATH/service.sh" 2>/dev/null
chmod 0644 "$MODPATH/common.sh" 2>/dev/null
chmod 0755 "$MODPATH/system/system_ext/bin/ims_bridged" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib/libimsbrd.so" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib64/libimsbrd.so" 2>/dev/null
chmod 0755 "$MODPATH/system/system_ext/bin/srmi_proxyd" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib/libsrmi.so" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib/libsrmi_jni.so" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib64/libsrmi.so" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib64/libsrmi_jni.so" 2>/dev/null

# SRMI needs the modem shared-pipe node; without it srmi_proxyd cannot open a
# channel to the modem and VoWiFi has nothing to tunnel through.
if [ -c /dev/spipe_lte15 ]; then
    ui_print " SRMI modem pipe: /dev/spipe_lte15 present"
else
    ui_print " SRMI modem pipe: /dev/spipe_lte15 missing"
    ui_print "  srmi_proxyd will not start; VoLTE is unaffected."
fi

# Android 15+ caches the parsed system_ext package. Drop any stale IMS entry
# so the freshly mounted APK is picked up on the next boot.
find /data/system/package_cache -maxdepth 2 -name 'ims-*' -delete 2>/dev/null
find /data/system/package_cache -maxdepth 2 -name 'Srmi-*' -delete 2>/dev/null
# The bundled APK is the Android 13 build (versionCode 33), i.e. a downgrade
# from the 15-branded one on devices that had a newer IMS firmware installed.
# PMS keeps the old parsed copy keyed by path, so drop it to force a rescan.
rm -f /data/system/package_cache/*/com.spreadtrum.ims* 2>/dev/null

# Some GSIs ship a competing IMS stack (com.android.imsstack, PHH floss/mtk/
# caf/slsi/hw overlays, vendor overlays) whose RRO forces config_ims_mmtel_package
# away from us. common.sh knows the list and only touches packages that exist.
if is_unisoc && command -v cmd >/dev/null 2>&1; then
    reconcile_overlays
    for ov in $IMS_OVERLAY_CONFLICTS; do
        overlay_installed "$ov" && ui_print " Conflicting IMS overlay disabled: $ov"
    done
    for ov in $IMS_OVERLAY_OURS; do
        if overlay_installed "$ov"; then
            ui_print " Bundled IMS overlay enabled: $ov"
        else
            ui_print " IMS overlay not scanned yet (applies after reboot): $ov"
        fi
    done
else
    ui_print " Overlay step skipped (not the Unisoc stack on this device)."
fi

# Second, GSI-independent path for the same binding: the per-subscription
# carrier config override. Applied now so the very first boot already has it.
if is_unisoc; then
    if bind_mmtel_via_carrier_config; then
        ui_print " MmTel also bound via carrier config (independent of the overlay)."
    elif [ "$CC_DENIED" = "1" ]; then
        ui_print " Carrier-config overrides need a non-user ROM; the overlay carries the binding."
    else
        ui_print " Carrier-config binding skipped; the overlay carries the binding."
    fi
fi

ui_print " Notes:"
ui_print " - APK is signed with the AOSP test platform key. GSIs using that"
ui_print "   key grant its privileged permissions; on GSIs with a different"
ui_print "   platform key the module relaxes ro.control_privapp_permissions to"
ui_print "   log at boot so the app still starts (check logcat if it does not)."
ui_print " - Wi-Fi calling keys are written into the carrier-config cache at"
ui_print "   boot (the shell cannot write them on a user build). Registration"
ui_print "   still depends on the vendor stack; calls stay on 4G either way."
ui_print " - Both SIM slots are configured; an empty slot is ignored."
ui_print " - Any other IMS overlay on this GSI is reported in logcat as"
ui_print "   \"overlay noticed (not touched)\" so it can be added to the list."
ui_print ""
ui_print " After reboot:"
ui_print " - getprop gsm.sys.volte.state should show 0,1 for slot 1"
ui_print " - *#*#4636#*#* should show IMS Registration: Registered"
ui_print " - Test an incoming/outgoing call"
ui_print " - If not, see README.md for diagnostics"
ui_print ""
ui_print " Installation complete. Reboot required."
