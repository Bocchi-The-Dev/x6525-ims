#!/bin/sh
# Build the two RRO overlays for the Unisoc IMS stack on a GSI (Android 13+).
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
AJ=${ANDROID_JAR:-$ROOT/tools/android-13/android.jar}
OUT=$HERE/out
KS=$HERE/keys/overlay.jks
KSPASS=overlay
mkdir -p "$OUT" "$(dirname "$KS")"

if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias overlay -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$KSPASS" -keypass "$KSPASS" \
    -dname "CN=Buffy Unisoc IMS Overlay, O=local" >/dev/null 2>&1
fi

build() {
  name=$1; dir=$2
  echo ">>> $name"
  rm -rf "$OUT/$name.flat" "$OUT/$name-unsigned.apk" "$OUT/$name.apk"
  mkdir -p "$OUT/$name.flat"
  aapt2 compile --dir "$dir/res" -o "$OUT/$name.flat/res.zip"
  aapt2 link -o "$OUT/$name-unsigned.apk" \
      --manifest "$dir/AndroidManifest.xml" \
      --auto-add-overlay \
      -I "$AJ" \
      "$OUT/$name.flat/res.zip"
  zipalign -f -p 4 "$OUT/$name-unsigned.apk" "$OUT/$name-aligned.apk"
  apksigner sign --ks "$KS" --ks-pass "pass:$KSPASS" --key-pass "pass:$KSPASS" \
      --out "$OUT/$name.apk" "$OUT/$name-aligned.apk"
  apksigner verify --print-certs "$OUT/$name.apk" | head -3
}

build sprdims-framework "$HERE/fw"
build sprdims-telephony "$HERE/phone"

# Keep the merged module's copy of the APKs in sync.
for pair in "sprdims-framework:org.buffy.treble.overlay.sprdims.framework" \
            "sprdims-telephony:org.buffy.treble.overlay.sprdims.telephony"; do
  src=${pair%%:*}; dst=${pair##*:}
  d="$ROOT/modules/sprdims_unified/system/product/overlay"
  [ -d "$d" ] && cp "$OUT/$src.apk" "$d/$dst.apk"
done

echo
echo "=== outputs"
ls -la "$OUT"/*.apk
for f in "$OUT"/*.apk; do echo "--- $f"; aapt2 dump badging "$f" 2>/dev/null | head -6; aapt2 dump resources "$f" 2>/dev/null | grep -E "bool/|string/" | head -10; done
