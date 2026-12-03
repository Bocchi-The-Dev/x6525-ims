#!/bin/sh
# Assemble the merged module zip. Overlay APKs come from overlay/out (built by
# overlay/build.sh); the CallFix payload lives in modules/sprdims_unified/.
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
SRC=$HERE/sprdims_unified
OUT=$HERE/out
VER=$(sed -n 's/^version=//p' "$SRC/module.prop" | head -1)
ZIP=$OUT/sprdims_unified-${VER:-v0}.zip

sh "$ROOT/overlay/build.sh" >/dev/null
mkdir -p "$SRC/system/product/overlay" "$OUT"
cp "$ROOT/overlay/out/sprdims-framework.apk" \
   "$SRC/system/product/overlay/org.buffy.treble.overlay.sprdims.framework.apk"
cp "$ROOT/overlay/out/sprdims-telephony.apk" \
   "$SRC/system/product/overlay/org.buffy.treble.overlay.sprdims.telephony.apk"


# IMS APK. The X6525 firmware never shipped XOS 15, so the Android 15 build
# (versionCode 35) that this module used to bundle is from a different product.
# Prefer the Android 13 build (versionCode 33, X6528B dump) that matches this
# vendor image; fall back to the old APK only when it is absent.
# The Android 13 app is opt-in: it was written to run as android.uid.phone (uid
# 1001) and therefore never requests 15 of the permissions it uses (WAKE_LOCK,
# MODIFY_PHONE_STATE, ...). As its own uid on a GSI it dies in ImsAdapterService.
# Use IMS_A13=1 only when testing that path.
if [ "${IMS_A13:-0}" = "1" ] && [ -f "$HERE/ims-13.apk" ]; then
    IMS_SRC=$HERE/ims-13.apk
else
    IMS_SRC=$ROOT/ims.apk
fi
# The Android 13 IMS app links against Unisoc framework classes that a GSI does
# not ship, so it dies on the first lookup:
#   unisoc_ims_common.jar     -> com.android.ims.internal.IVoWiFiAttachCallback
#   radio_interactor_common.jar -> com.android.unisoc.telephony.RadioInteractor
# Both jars are dex-formatted, so each one is appended to the APK as its own
# secondary dex (classes2, classes3) before the single signing pass. The radio
# interactor dex is self-contained: all 31 classes it references are its own.
if [ "${IMS_A13:-0}" = "1" ]; then
    dex_n=2
    for extra_dex in "$HERE/unisoc_ims_common.dex" "$HERE/radio_interactor_common.dex"; do
        [ -f "$extra_dex" ] || continue
        python3 - "$IMS_SRC" "$extra_dex" "$OUT/ims-a13-extra-$dex_n.apk" "classes$dex_n.dex" <<'PY'
import sys, zipfile
src, dex, dst, name = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
raw = open(dex, "rb").read()
zin = zipfile.ZipFile(src)
items = [(i, zin.read(i.filename)) for i in zin.infolist()]
zin.close()
with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
    for item, data in items:
        zout.writestr(item, data)
    zout.writestr(name, raw)
PY
        IMS_SRC=$OUT/ims-a13-extra-$dex_n.apk
        dex_n=$((dex_n + 1))
    done
fi

[ -f "$IMS_SRC" ] || {
    echo "no IMS APK at $IMS_SRC (put the vendor ims.apk at the repo root)" >&2
    exit 1
}
# Android 16 dropped com.android.internal.telephony.metrics.TelephonyMetrics
# from the boot classpath, and the Android 15 IMS app links against it in
# ImsRadioInterface's constructor, so it dies with NoClassDefFoundError before
# onCreate and never registers. Append a no-op stub for it (see the script).
sh "$HERE/add-ims-metrics-stub.sh" "$OUT/ims-patched.apk" "$OUT/ims-stubbed.apk" >/dev/null
# The vendor app gates IWLAN voice on two accessors that are decided by internal
# state a GSI never produces, so both are forced to true in the dex (in place, so
# nothing moves). See patch-ims-vowifi.sh.
sh "$HERE/patch-ims-vowifi.sh" "$OUT/ims-stubbed.apk" "$OUT/ims-vowifi.apk" >/dev/null
mkdir -p "$SRC/system/system_ext/priv-app/ims"
cp "$OUT/ims-vowifi.apk" "$SRC/system/system_ext/priv-app/ims/ims.apk"

# SRMI app for the legacy (Android 13) SRMI generation. It is signed with the
# same platform key as the IMS APK, which is what lets it hold the signature
# permission com.spreadtrum.ims.permisson.SRMI_COMMON.
if [ "${IMS_A13:-0}" = "1" ] && [ -f "$HERE/Srmi.apk" ]; then
    sh "$HERE/patch-ims.sh" "$HERE/Srmi.apk" "$OUT/Srmi.apk" >/dev/null
    mkdir -p "$SRC/system/system_ext/priv-app/Srmi"
    cp "$OUT/Srmi.apk" "$SRC/system/system_ext/priv-app/Srmi/Srmi.apk"
    chmod 0644 "$SRC/system/system_ext/priv-app/Srmi/Srmi.apk"
fi
[ -f "$SRC/system/system_ext/bin/srmi_proxyd" ] && chmod 0755 "$SRC/system/system_ext/bin/srmi_proxyd"

# Stub qualified networks service (replaces the vendor one via a carrier config override).
sh "$HERE/build-qns.sh" >/dev/null
mkdir -p "$SRC/system/system_ext/priv-app/iwlanqns"
cp "$OUT/qns/iwlanqns.apk" "$SRC/system/system_ext/priv-app/iwlanqns/iwlanqns.apk"

rm -f "$ZIP"
( cd "$SRC" && zip -qr "$ZIP" . -x '*.DS_Store' 'qns' 'qns/*' '*.java' )
echo "built $ZIP"
unzip -l "$ZIP" | tail -3
