#!/bin/sh
# Patch the one-argument/two-specifier format bug in com.spreadtrum.ims that makes
# ImsAdapterService crash whenever the IMS radio HAL is not up yet at boot:
#
#   ImsRadioInterface.canMakeRequest():
#       String.format("Unable to complete %s because service %s is not available.", request)
#       -> java.util.MissingFormatArgumentException: Format specifier '%s'
#
# The crash kills the process, ActivityManager then defers the service restart by
# 90 minutes, and VoLTE stays unregistered. The fix replaces the second "%s" with
# two spaces, keeping the dex byte-for-byte the same length (so no offsets move)
# and only recomputing the dex checksum/signature. The APK is re-signed with the
# AOSP test platform key, which is what the original uses, so its privileged
# permissions still apply.
#
# Usage: sh modules/patch-ims.sh [input.apk] [output.apk]
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
IN=${1:-$ROOT/ims.apk}
OUT=${2:-$HERE/out/ims-patched.apk}
KEYDIR=${KEYDIR:-$ROOT/tools/testkey}

[ -f "$IN" ] || { echo "no input APK at $IN" >&2; exit 1; }
[ -f "$KEYDIR/platform.pk8" ] && [ -f "$KEYDIR/platform.x509.pem" ] || {
    echo "missing AOSP testkey in $KEYDIR (platform.pk8, platform.x509.pem)" >&2; exit 1; }

mkdir -p "$(dirname "$OUT")"

python3 - "$IN" "$OUT" <<'PY'
import sys, zipfile, struct, hashlib, zlib

src, dst = sys.argv[1], sys.argv[2]
TARGET = b"Unable to complete %s because service %s is not available."
REPL   = b"Unable to complete %s because service    is not available."
assert len(TARGET) == len(REPL), "patch must not change length"

patched = 0
zin = zipfile.ZipFile(src)
zout = zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    name = item.filename
    if name.upper().startswith("META-INF/") and name.upper().endswith((".SF", ".RSA", ".DSA", ".MF")):
        continue  # old signature is invalid after the edit
    data = zin.read(name)
    if name.endswith(".dex") and TARGET in data:
        data = data.replace(TARGET, REPL)
        # dex header: signature = SHA-1 of everything after it, checksum = adler32
        # of everything after the checksum field.
        data = bytearray(data)
        data[12:32] = hashlib.sha1(bytes(data[32:])).digest()
        struct.pack_into("<I", data, 8, zlib.adler32(bytes(data[12:])) & 0xFFFFFFFF)
        data = bytes(data)
        patched += 1
    zout.writestr(item, data)
zout.close()
if patched != 1:
    sys.exit("expected exactly one patched dex, got %d" % patched)
print("patched dex:", patched)
PY

zipalign -f -p 4 "$OUT" "$OUT.aligned"
apksigner sign --key "$KEYDIR/platform.pk8" --cert "$KEYDIR/platform.x509.pem" \
    --out "$OUT" "$OUT.aligned"
rm -f "$OUT.aligned"
apksigner verify --print-certs "$OUT" | grep -E "DN|SHA-256" | head -2
ls -l "$OUT"
