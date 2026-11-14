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


# Use the format-string-patched IMS APK (see modules/patch-ims.sh).
if [ -f "$ROOT/ims.apk" ]; then
    sh "$HERE/patch-ims-exported.sh" "$ROOT/ims.apk" "$OUT/ims-patched.apk" >/dev/null
    cp "$OUT/ims-patched.apk" "$SRC/system/system_ext/priv-app/ims/ims.apk"
fi

# Stub qualified networks service (replaces the vendor one via a carrier config override).
sh "$HERE/build-qns.sh" >/dev/null
mkdir -p "$SRC/system/system_ext/priv-app/iwlanqns"
cp "$OUT/qns/iwlanqns.apk" "$SRC/system/system_ext/priv-app/iwlanqns/iwlanqns.apk"

rm -f "$ZIP"
( cd "$SRC" && zip -qr "$ZIP" . -x '*.DS_Store' 'qns' 'qns/*' '*.java' )
echo "built $ZIP"
unzip -l "$ZIP" | tail -3
