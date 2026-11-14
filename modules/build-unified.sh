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
# The Android 13 IMS app links against Unisoc's own ims-common framework classes
# (com.android.ims.internal.IVoWiFiAttachCallback and friends), which a GSI does
# not ship, so its Application.onCreate() dies on the first lookup. Bundle that
# dex inside the APK as classes2.dex, before the one signing pass.
if [ "${IMS_A13:-0}" = "1" ] && [ -f "$HERE/unisoc_ims_common.dex" ]; then
    python3 - "$IMS_SRC" "$HERE/unisoc_ims_common.dex" "$OUT/ims-a13-common.apk" <<'PY'
import sys, zipfile
src, dex, dst = sys.argv[1], sys.argv[2], sys.argv[3]
raw = open(dex, "rb").read()
zin = zipfile.ZipFile(src)
items = [(i, zin.read(i.filename)) for i in zin.infolist()]
zin.close()
with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
    for item, data in items:
        zout.writestr(item, data)
    zout.writestr("classes2.dex", raw)
PY
    IMS_SRC=$OUT/ims-a13-common.apk
fi

if [ -f "$IMS_SRC" ]; then
    sh "$HERE/patch-ims-exported.sh" "$IMS_SRC" "$OUT/ims-patched.apk" >/dev/null
    cp "$OUT/ims-patched.apk" "$SRC/system/system_ext/priv-app/ims/ims.apk"
fi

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
