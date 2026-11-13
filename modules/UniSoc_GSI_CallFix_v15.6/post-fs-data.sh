#!/system/bin/sh
# Early boot stage. Magisk runs this BEFORE modules are mounted and BEFORE
# zygote starts, and it is time-limited. Keep it short and never wait for
# boot_completed here.

MODDIR=${0%/*}
TAG=CallFix
KSUD=/data/adb/ksud
[ -x "$KSUD" ] || KSUD=$(command -v ksud 2>/dev/null)

log_msg() {
    if command -v log >/dev/null 2>&1; then
        log -t "$TAG" "$1"
    fi
}

# Apply the IMS SELinux rules as early as possible. The persistent
# sepolicy.rule file is loaded at pre-init by Magisk; KernelSU needs an
# explicit apply.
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

# The stock IMS app starts very early. Keep SELinux permissive until the
# service stage has verified that the rules are in place.
if [ "$(getenforce)" = "Enforcing" ]; then
    echo 0 > /sys/fs/selinux/enforce 2>/dev/null
    log_msg "post-fs-data: SELinux set to permissive (compatibility fallback)"
fi
