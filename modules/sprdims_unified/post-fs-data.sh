#!/system/bin/sh
# Early boot stage. Runs BEFORE modules are mounted and before zygote starts,
# and it is time-limited. Keep it short and never wait for boot_completed.
#
# Everything device-specific is gated through common.sh so this stage stays
# harmless on a GSI or a SoC the module was not built for.

MODDIR=${0%/*}
. "$MODDIR/common.sh"

log_msg "post-fs-data: start"

# Apply the IMS SELinux rules as early as possible. The persistent
# sepolicy.rule file is loaded at pre-init by Magisk; KernelSU and APatch need
# an explicit apply. SELinux is expected to stay ENFORCING: these rules are the
# whole requirement, so a denial means the rule set is incomplete, not that
# enforcing is wrong.
if apply_sepolicy; then
    log_msg "post-fs-data: IMS sepolicy applied ($(getenforce 2>/dev/null))"
else
    log_msg "post-fs-data: no policy tool found, sepolicy.rule left for the manager"
fi

# Testkey-signed IMS APK on a GSI whose platform key differs.
ensure_privapp_logging

if is_unisoc; then
    log_msg "post-fs-data: Unisoc platform ($(getprop ro.board.platform))"

    # Framework VoLTE availability, set before zygote and therefore before
    # com.android.phone reads it.
    #
    # ImsManager.isVolteEnabledByPlatform() needs the *carrier* config to report
    # VoLTE available and provisioned. For an MVNO SIM (Lycamobile on EE, carrier
    # id 2152 here) that is false, so the vendor IMS app reports no MmTel
    # capability, never asks the modem to register, and gsm.sys.volte.state stays
    # 0 - with the app itself running perfectly and no error anywhere. These are
    # AOSP's own override properties for exactly this gate; measured on the X6525
    # GSI, they are the difference between 0,0 and 0,1.
    set_prop persist.dbg.volte_avail_ovr 1
    set_prop persist.dbg.vt_avail_ovr 1
    log_msg "post-fs-data: volte/vt availability overrides set"

    # Wi-Fi Calling groundwork. The WFC availability override and the vendor's
    # "engineer mode whitelist" switch are what make the stack consider VoWiFi at
    # all; both are booleans, and the whitelist one reads "true"/"false" rather
    # than the PLMN list its name suggests.
    set_prop persist.dbg.wfc_avail_ovr 1
    set_prop persist.sys.vowifi.whitelist true
    log_msg "post-fs-data: wfc availability override set"

    # Carrier config is not writable through `cc` on this build, so the cached
    # default-app bundle is rewritten before com.android.phone starts. This is
    # what binds com.spreadtrum.ims as MmTel on Android 16 GSIs.
    carrier_config_overrides || log_msg "post-fs-data: no carrier-config cache yet, overrides apply next boot"
    wfc_subscription_defaults || log_msg "post-fs-data: SIM-info WFC defaults not applied"
else
    log_msg "post-fs-data: non-Unisoc platform ($(getprop ro.board.platform)) - IMS actions deferred/skipped"
fi
