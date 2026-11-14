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
else
    log_msg "post-fs-data: non-Unisoc platform ($(getprop ro.board.platform)) - IMS actions deferred/skipped"
fi
