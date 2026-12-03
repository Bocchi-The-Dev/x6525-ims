#!/bin/sh
# Make com.spreadtrum.ims report VoWiFi as enabled at the API level.
#
# The vendor ImsService gates IWLAN voice on two trivial accessors, both of which
# are decided by internal state the GSI never produces:
#
#   ImsServiceImpl.isVoWifiEnabled()  ->  mEnabledFeatures[2] == 2
#   ImsService.isVoWifiEnabled()      ->  getPrimaryCardImsFeature() == 2
#
# On this device the framework asks ImsService for IMS voice availability on
# IWLAN ("ImsRepository: Unable to query IMS voice availability ... regTech=IWLAN")
# and the vendor answers false, so ImsServiceImpl.changeEnabledCapabilities()
# disables voice on radioTech=IWLAN and no ePDG tunnel is ever requested.
#
# Both methods are 11 code units of straight-line code, so each is replaced by
#   const/4 v0, #1 ; return v0 ; nop * 9
# in place: instruction offsets, code size and every other dex offset stay
# identical, and only the dex checksum/signature are recomputed. The APK is
# re-signed with the AOSP test platform key, the same one the original and the
# rest of this pipeline use, so privileged permissions still apply.
#
# Usage: sh modules/patch-ims-vowifi.sh [input.apk] [output.apk]
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
IN=${1:-$HERE/out/ims-stubbed.apk}
OUT=${2:-$HERE/out/ims-vowifi.apk}
KEYDIR=${KEYDIR:-$ROOT/tools/testkey}
SDK_BT=${ANDROID_SDK_BUILD_TOOLS:-/opt/android-sdk/build-tools/37.0.0}

[ -f "$IN" ] || { echo "no input APK at $IN" >&2; exit 1; }
[ -f "$KEYDIR/platform.pk8" ] && [ -f "$KEYDIR/platform.x509.pem" ] || {
    echo "missing AOSP testkey in $KEYDIR" >&2; exit 1; }

# The exact instruction words of each method, as disassembled from the vendor dex.
# Matching them (rather than patching fixed file offsets) means the script still
# finds the right code if the APK is ever replaced with another build.
OLD_SVCIMPL="54206805122144000001331004001210280212000f00" # 11 units, isVoWifiEnabled (ImsServiceImpl)
OLD_SVC="70102d0b02000a001221331004001211280212010f01"     # 11 units, isVoWifiEnabled (ImsService)
# const/4 v0,#1 ; return v0 ; then nops to fill the original 11 code units.
NEW="12100f00$(printf '%036d' 0)"

mkdir -p "$(dirname "$OUT")"
python3 - "$IN" "$OUT" "$OLD_SVCIMPL" "$OLD_SVC" "$NEW" <<'PY'
import hashlib, struct, sys, zipfile

src, dst, old_impl_hex, old_svc_hex, new_hex = sys.argv[1:6]
old_impl = bytes.fromhex(old_impl_hex)
old_svc = bytes.fromhex(old_svc_hex)
new = bytes.fromhex(new_hex)
assert len(old_impl) == len(old_svc) == len(new) == 22

zin = zipfile.ZipFile(src)
dex = bytearray(zin.read("classes.dex"))

for label, old in (("ImsServiceImpl.isVoWifiEnabled", old_impl),
                   ("ImsService.isVoWifiEnabled", old_svc)):
    hits = []
    start = 0
    while True:
        i = dex.find(old, start)
        if i < 0:
            break
        hits.append(i)
        start = i + 1
    if len(hits) != 1:
        raise SystemExit(f"{label}: expected exactly 1 match, found {len(hits)}")
    off = hits[0]
    dex[off:off + 22] = new
    print(f"patched {label} at 0x{off:06x}")

# dex header: SHA-1 signature (over 32..end) at 12, then checksum (adler32 over
# 12..end, which includes the signature) at 8. Order matters: checksum last.
dex[12:32] = hashlib.sha1(bytes(dex[32:])).digest()
struct.pack_into("<I", dex, 8, 0)
struct.pack_into("<I", dex, 8, zipfile.zlib.adler32(bytes(dex[12:])) & 0xFFFFFFFF)

with zipfile.ZipFile(dst, "w") as zout:
    for item in zin.infolist():
        data = dex if item.filename == "classes.dex" else zin.read(item.filename)
        zout.writestr(item, data)
print("wrote", dst)
PY

"$SDK_BT/zipalign" -f -p 4 "$OUT" "$OUT.aligned"
"$SDK_BT/apksigner" sign --key "$KEYDIR/platform.pk8" --cert "$KEYDIR/platform.x509.pem" \
    --min-sdk-version 35 --out "$OUT" "$OUT.aligned"
rm -f "$OUT.aligned"
"$SDK_BT/apksigner" verify "$OUT" >/dev/null && echo "verified $OUT"
