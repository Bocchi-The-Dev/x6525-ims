#!/bin/sh
# Append a no-op TelephonyMetrics stub to the vendor IMS APK.
#
# com.spreadtrum.ims (versionCode 35, built for Android 15) resolves
# com.android.internal.telephony.metrics.TelephonyMetrics from the boot
# classpath. Android 16 no longer ships that class - it is in neither
# /system/framework/telephony-common.jar nor framework.jar - so the app dies in
# the constructor, before onCreate:
#
#   java.lang.NoClassDefFoundError: Failed resolution of:
#       Lcom/android/internal/telephony/metrics/TelephonyMetrics;
#     at com.spreadtrum.ims.ImsRadioInterface.<init>(ImsRadioInterface.java:219)
#
# ActivityManager then defers the crashed service 30 minutes, so IMS never
# binds and VoLTE never registers.
#
# The app uses exactly two members of the class, both a metrics sink:
#
#   static TelephonyMetrics getInstance()
#   void writeOnRilSolicitedResponse(int, int, int, int, Object)
#
# The stub carrying those two is appended as the next free classes<N>.dex and
# the APK is re-signed with the AOSP test platform key. Because the class loader
# asks the boot classpath first, a platform that still has the real class wins
# and the stub is never loaded, so this is safe to carry unconditionally.
#
# Usage: sh modules/add-ims-metrics-stub.sh [input.apk] [output.apk]
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
IN=${1:-$HERE/out/ims-patched.apk}
OUT=${2:-$HERE/out/ims-stubbed.apk}
KEYDIR=${KEYDIR:-$ROOT/tools/testkey}
WORK=$HERE/out/metrics-stub

[ -f "$IN" ] || { echo "no input APK at $IN" >&2; exit 1; }
[ -f "$KEYDIR/platform.pk8" ] && [ -f "$KEYDIR/platform.x509.pem" ] || {
    echo "missing AOSP testkey in $KEYDIR (platform.pk8, platform.x509.pem)" >&2; exit 1; }
command -v d8 >/dev/null 2>&1 || { echo "d8 not found in PATH" >&2; exit 1; }

mkdir -p "$(dirname "$OUT")" "$WORK"
rm -rf "$WORK/classes" "$WORK/classes.dex"

# Compile against nothing but java.lang: the stub imports no platform types.
javac -source 8 -target 8 -nowarn -Xlint:-options -d "$WORK/classes" \
    "$HERE/stub/com/android/internal/telephony/metrics/TelephonyMetrics.java" >/dev/null 2>&1 \
    || javac -nowarn -d "$WORK/classes" \
        "$HERE/stub/com/android/internal/telephony/metrics/TelephonyMetrics.java"

d8 --min-api 33 --output "$WORK" \
    "$WORK/classes/com/android/internal/telephony/metrics/TelephonyMetrics.class" >/dev/null

python3 - "$IN" "$WORK/classes.dex" "$OUT.unsigned" <<'PY'
import sys, zipfile

src, stub_path, dst = sys.argv[1], sys.argv[2], sys.argv[3]
stub = open(stub_path, "rb").read()

zin = zipfile.ZipFile(src)
existing = {n for n in zin.namelist() if n.endswith(".dex")}
n = 2
while "classes%d.dex" % n in existing:
    n += 1
name = "classes%d.dex" % n

zout = zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    fname = item.filename
    if fname.upper().startswith("META-INF/") and fname.upper().endswith(
            (".SF", ".RSA", ".DSA", ".MF")):
        continue  # old signature is invalid after adding a dex
    zout.writestr(item, zin.read(fname))
zout.writestr(name, stub)
zout.close()
print("appended %s (%d bytes) -> %s" % (name, len(stub), dst))
PY

zipalign -f -p 4 "$OUT.unsigned" "$OUT.aligned"
apksigner sign --key "$KEYDIR/platform.pk8" --cert "$KEYDIR/platform.x509.pem" \
    --out "$OUT" "$OUT.aligned"
rm -f "$OUT.aligned" "$OUT.unsigned"

echo "=== dex entries in the result"
unzip -l "$OUT" | grep -E 'classes[0-9]*\.dex'
apksigner verify --print-certs "$OUT" | grep -E "DN|SHA-256" | head -2
