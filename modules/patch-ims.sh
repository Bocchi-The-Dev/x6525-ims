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

# Drop two manifest attributes that only work on a stock Unisoc ROM.
#
#   android:sharedUserId  The Android 13 APKs (com.spreadtrum.ims ->
#                         android.uid.phone, com.sprd.srmi -> android.uid.system)
#                         join a shared UID whose existing members are signed with
#                         the ROM's platform key. We are re-signed with the AOSP
#                         test key, so PMS refuses the mismatch by killing
#                         system_server before boot completes:
#
#                           IllegalStateException: Signature mismatch on system
#                           package com.spreadtrum.ims for shared user .../1001
#
#   android:persistent    Makes ActivityManager pre-start the app at boot. For
#                         com.sprd.srmi that means its SrmiManager service is
#                         created while the process is a plain app uid, and
#                         ServiceManager refuses ("App UIDs cannot add services"),
#                         which turns into a boot-long crash loop.
#
# Both attributes are deleted from the binary XML (attributes shifted, chunk and
# document sizes fixed up) rather than blanked.
python3 - "$IN" "$OUT.manifest" <<'PY'
import sys, struct, zipfile

src, dst = sys.argv[1], sys.argv[2]
DROP = {"sharedUserId", "persistent"}

buf = bytearray(zipfile.ZipFile(src).read("AndroidManifest.xml"))
assert struct.unpack_from("<H", buf, 0)[0] == 0x0003, "not a binary XML manifest"
xml_end = struct.unpack_from("<I", buf, 4)[0]

pool = {}
pos = 8
while pos < min(len(buf), xml_end):
    ctype, hsize, size = struct.unpack_from("<HHI", buf, pos)
    if ctype == 0x0001:
        count, _sc, flags, strings_start, _st = struct.unpack_from("<IIIII", buf, pos + 8)
        utf8 = bool(flags & 0x100)
        offs = struct.unpack_from("<%dI" % count, buf, pos + hsize)
        base = pos + strings_start
        for i, off in enumerate(offs):
            p = base + off
            if utf8:
                n = buf[p]
                if n & 0x80:
                    p += 1
                    n = ((n & 0x7F) << 8) | buf[p]
                p += 1
                pool[i] = bytes(buf[p:p + n]).decode("utf-8", "replace")
            else:
                n = struct.unpack_from("<H", buf, p)[0]
                p += 2
                pool[i] = bytes(buf[p:p + n * 2]).decode("utf-16-le", "replace")
    pos += size

dropped = []
pos = 8
while pos < min(len(buf), xml_end):
    ctype, hsize, size = struct.unpack_from("<HHI", buf, pos)
    if ctype == 0x0102:
        ext = pos + 16
        attr_start, attr_size, attr_count = struct.unpack_from("<HHH", buf, ext + 8)
        start = ext + attr_start
        keep = []
        for i in range(attr_count):
            a = start + i * attr_size
            attrs = buf[a:a + attr_size]
            aname = struct.unpack_from("<I", attrs, 4)[0]
            if pool.get(aname) in DROP:
                dropped.append(pool[aname])
            else:
                keep.append(attrs)
        if len(keep) != attr_count:
            removed = attr_count - len(keep)
            buf[start:start + len(keep) * attr_size] = b"".join(keep)
            del buf[start + len(keep) * attr_size:start + attr_count * attr_size]
            struct.pack_into("<H", buf, ext + 12, len(keep))
            struct.pack_into("<I", buf, pos + 4, size - removed * attr_size)
            struct.pack_into("<I", buf, 4, xml_end - removed * attr_size)
            xml_end -= removed * attr_size
            # this element shrank; continue from its (unchanged) start offset
            pos += size - removed * attr_size
            continue
    pos += size

if not dropped:
    sys.exit(0)  # nothing to do; caller keeps the original manifest

open(dst, "wb").write(bytes(buf))
print("dropped:", ", ".join(dropped))
PY

python3 - "$IN" "$OUT" "$OUT.manifest" <<'PY'
import sys, os, zipfile, struct, hashlib, zlib

src, dst, man = sys.argv[1], sys.argv[2], sys.argv[3]
new_manifest = open(man, "rb").read() if os.path.exists(man) else None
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
    if name == "AndroidManifest.xml" and new_manifest is not None:
        zout.writestr(item, new_manifest)
        continue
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
if patched > 1:
    sys.exit("expected at most one patched dex, got %d" % patched)
if patched == 0:
    # Older Unisoc IMS builds (Android 13) word this message differently and do not
    # need the fix; they still have to be walked here for the re-sign step below.
    print("format bug not present, signing only")
else:
    print("patched dex:", patched)
PY
rm -f "$OUT.manifest"

zipalign -f -p 4 "$OUT" "$OUT.aligned"
apksigner sign --key "$KEYDIR/platform.pk8" --cert "$KEYDIR/platform.x509.pem" \
    --out "$OUT" "$OUT.aligned"
rm -f "$OUT.aligned"
apksigner verify --print-certs "$OUT" | grep -E "DN|SHA-256" | head -2
ls -l "$OUT"
