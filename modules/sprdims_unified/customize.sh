# UniSoc GSI Call Fix - Android 15+ IMS port

ui_print ""
ui_print " Unisoc IMS unified (VoLTE + RRO)"
ui_print " ====================================="
ui_print ""
ui_print " Stock Unisoc IMS (com.spreadtrum.ims) v15"
ui_print " patched for Generic System Images."
ui_print ""
ui_print " This module applies:"
ui_print " 1. Patched stock IMS APK (system_ext/priv-app)"
ui_print " 2. Missing Unisoc IMS framework classes, bundled"
ui_print " 3. ims_bridged daemon + libimsbrd.so"
ui_print " 4. VoLTE enablement properties for slot 0 + slot 1"
ui_print " 5. LTE preferred network mode (9) for slot 0 + slot 1"
ui_print " 6. SELinux rules for IMS communication"
ui_print " 7. RRO overlays binding com.spreadtrum.ims as MmTel"
ui_print "    (org.buffy.treble.overlay.sprdims.*)"
ui_print ""

SDK=$(getprop ro.build.version.sdk)
REL=$(getprop ro.build.version.release)
ui_print " Android: ${REL:-unknown} (SDK ${SDK:-unknown})"
if [ -n "$SDK" ] && [ "$SDK" -lt 35 ] 2>/dev/null; then
    ui_print " WARNING: this APK targets Android 15+ (SDK 35+)."
    ui_print "          Older releases need the upstream Android 14 module."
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
chmod 0755 "$MODPATH/system/system_ext/bin/ims_bridged" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib/libimsbrd.so" 2>/dev/null
chmod 0644 "$MODPATH/system/system_ext/lib64/libimsbrd.so" 2>/dev/null

# Android 15+ caches the parsed system_ext package. Drop any stale IMS entry
# so the freshly mounted APK is picked up on the next boot.
find /data/system/package_cache -maxdepth 2 -name 'ims-*' -delete 2>/dev/null

# Some GSIs (Android 17 AOSP/Langsdorff builds) ship com.android.imsstack and
# an overlay that forces config_ims_mmtel_package to it. Disable those at
# install time so the next boot resolves MMTEL to com.spreadtrum.ims.
if command -v cmd >/dev/null 2>&1; then
    for ov in \
        com.android.overlay.imsstack_telephony \
        com.langsdorff.overlay.ims_telephony \
        me.phh.treble.overlay.flossims_telephony \
        me.phh.treble.overlay.mtkims_telephony \
        me.phh.treble.overlay.cafims_telephony \
        me.phh.treble.overlay.slsiims_telephony \
        me.phh.treble.overlay.hwims_telephony
    do
        if cmd overlay list 2>/dev/null | grep -q "$ov"; then
            cmd overlay disable "$ov" 2>/dev/null
            ui_print " Disabled conflicting IMS overlay: $ov"
        fi
    done
    if cmd overlay list 2>/dev/null | grep -q me.phh.treble.overlay.sprdims_telephony; then
        cmd overlay enable me.phh.treble.overlay.sprdims_telephony 2>/dev/null
        ui_print " Enabled Spreadtrum IMS overlay"
    fi
    for ov in \
        org.buffy.treble.overlay.sprdims.framework \
        org.buffy.treble.overlay.sprdims.telephony
    do
        if cmd overlay list 2>/dev/null | grep -q "$ov"; then
            cmd overlay enable "$ov" 2>/dev/null
            ui_print " Enabled bundled IMS overlay: $ov"
        else
            ui_print " IMS overlay not scanned yet (applies after reboot): $ov"
        fi
    done
fi

ui_print " Notes:"
ui_print " - APK is signed with the AOSP test platform key."
ui_print "   GSIs using that key grant its privileged permissions."
ui_print " - Both SIM slots are configured; an empty slot is ignored."
ui_print ""
ui_print " After reboot:"
ui_print " - getprop gsm.sys.volte.state should show 0,1 for slot 1"
ui_print " - *#*#4636#*#* should show IMS Registration: Registered"
ui_print " - Test an incoming/outgoing call"
ui_print " - If not, see README.md for diagnostics"
ui_print ""
ui_print " Installation complete. Reboot required."
