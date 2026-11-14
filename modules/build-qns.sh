#!/bin/sh
# Build the stub QualifiedNetworksService APK (org.buffy.iwlanqns).
#
# The vendor IMS app's IwlanQualifiedNetworksService binds fine once exported, but it never
# reports any qualified networks (its SRMI channel is permanently "not ready"), which leaves
# AccessNetworksManager on WWAN for the IMS APN type and means DataNetworkController never
# requests a WLAN IMS PDN. This app replaces it via the carrier config override
# carrier_qualified_networks_service_package_override_string.
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
SRC="$HERE/sprdims_unified/qns"
OUTDIR="$HERE/out/qns"
BUILD="$OUTDIR/build"
KEYDIR="$ROOT/tools/testkey"
# The SDK jar in tools/android-13 is a stub without hidden telephony APIs; the Robolectric
# android-all jar is the full framework and is what this compiles against.
ANDROID_JAR="$ROOT/tools/android-13/android-all-13.jar"
[ -f "$ANDROID_JAR" ] || ANDROID_JAR="$ROOT/tools/android-13/android.jar"
SDK_BT="${ANDROID_SDK_BUILD_TOOLS:-/opt/android-sdk/build-tools/37.0.0}"

rm -rf "$BUILD"; mkdir -p "$BUILD/res" "$BUILD/classes" "$BUILD/dex" "$OUTDIR"

aapt2 link -o "$BUILD/base.apk" \
    --manifest "$SRC/AndroidManifest.xml" \
    -I "$ANDROID_JAR" \
    --min-sdk-version 33 --target-sdk-version 33

javac -source 11 -target 11 -nowarn -encoding UTF-8 \
    -classpath "$ANDROID_JAR" -d "$BUILD/classes" \
    $(find "$SRC/src" -name '*.java')

d8 --release --min-api 33 --lib "$ANDROID_JAR" \
    --output "$BUILD/dex" $(find "$BUILD/classes" -name '*.class')

cp "$BUILD/base.apk" "$BUILD/unsigned.apk"
( cd "$BUILD/dex" && zip -q "$BUILD/unsigned.apk" classes.dex )

"$SDK_BT/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
"$SDK_BT/apksigner" sign --key "$KEYDIR/platform.pk8" --cert "$KEYDIR/platform.x509.pem" \
    --min-sdk-version 33 --out "$OUTDIR/iwlanqns.apk" "$BUILD/aligned.apk"
"$SDK_BT/apksigner" verify --print-certs "$OUTDIR/iwlanqns.apk" | grep -E 'DN|SHA-256' | head -2
echo "built $OUTDIR/iwlanqns.apk"
