#!/bin/sh
# Export the IWLAN services of com.spreadtrum.ims.
#
# On a GSI the telephony stack (com.android.phone, uid 1001) must bind three services owned by the
# vendor IMS app:
#
#   .IwlanDataService              android.telephony.data.DataService
#   .IwlanNetworkService           android.telephony.NetworkService
#   .IwlanQualifiedNetworksService android.telephony.data.QualifiedNetworksService
#
# The vendor manifest declares them with android:exported="false", which is harmless on a stock
# Unisoc build but on a GSI yields:
#
#   W/ActivityManager: Permission Denial: Accessing service com.spreadtrum.ims/.IwlanDataService
#     from pid=..., uid=1001 that is not exported from uid 10219
#
# so an IWLAN PDN is never requested and VoWiFi can never register. This flips only that attribute
# (the typed boolean value), leaving sizes, offsets and the signature-level BIND_TELEPHONY_*
# permissions untouched, so only the phone process gains access. patch-ims.sh then applies the
# format-string fix and signs with the AOSP test platform key.
#
# Usage: sh modules/patch-ims-exported.sh [input.apk] [output.apk]
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
IN=${1:-$ROOT/ims.apk}
OUT=${2:-$HERE/out/ims-exported.apk}

[ -f "$IN" ] || { echo "no input APK at $IN" >&2; exit 1; }
mkdir -p "$(dirname "$OUT")"

python3 - "$IN" "$OUT.axml" <<'PY'
import sys, struct, zipfile

src, axml_out = sys.argv[1], sys.argv[2]
TARGETS = {".IwlanDataService", ".IwlanNetworkService", ".IwlanQualifiedNetworksService"}
ATTR_EXPORTED = 0x01010010
TYPE_INT_BOOLEAN = 0x12

raw = zipfile.ZipFile(src).read("AndroidManifest.xml")
buf = bytearray(raw)
assert struct.unpack_from("<H", buf, 0)[0] == 0x0003, "not a binary XML manifest"

# ---- string pool ------------------------------------------------------------------
pool = {}
pos = 8
xml_end = struct.unpack_from("<I", buf, 4)[0]
while pos < min(len(buf), xml_end):
    ctype, hsize, size = struct.unpack_from("<HHI", buf, pos)
    if ctype == 0x0001:  # string pool
        count, style_count, flags, strings_start, _styles = struct.unpack_from("<IIIII", buf, pos + 8)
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

# ---- resource map (attribute name index -> attribute resource id) ------------------
resmap = []
pos = 8
while pos < min(len(buf), xml_end):
    ctype, hsize, size = struct.unpack_from("<HHI", buf, pos)
    if ctype == 0x0180:
        n = (size - hsize) // 4
        resmap = list(struct.unpack_from("<%dI" % n, buf, pos + hsize))
    pos += size

pos = 8
patched = set()
while pos < min(len(buf), xml_end):
    ctype, hsize, size = struct.unpack_from("<HHI", buf, pos)
    if ctype == 0x0102:  # start element
        ext = pos + 16
        _ns, name_idx = struct.unpack_from("<II", buf, ext)
        attr_start, attr_size, attr_count = struct.unpack_from("<HHH", buf, ext + 8)
        name = pool.get(name_idx, "")
        if name == "service":
            ap = ext + attr_start
            svc_name = None
            exported_off = None
            for i in range(attr_count):
                a = ap + i * attr_size
                _ans, aname, _raw = struct.unpack_from("<III", buf, a)
                if pool.get(aname, "") == "exported":
                    exported_off = a
                else:
                    # string attribute: typed data is the string pool index
                    val = pool.get(struct.unpack_from("<I", buf, a + 16)[0], "")
                    if val in TARGETS:
                        svc_name = val
            if svc_name and exported_off is not None:
                # attribute: ns, name, rawValue, then typed value (size, res0, dataType, data)
                struct.pack_into("<I", buf, exported_off + 8, 0xFFFFFFFF)      # no raw string
                struct.pack_into("<H", buf, exported_off + 12, 8)              # Res_value.size
                buf[exported_off + 14] = 0                                     # res0
                buf[exported_off + 15] = TYPE_INT_BOOLEAN
                struct.pack_into("<I", buf, exported_off + 16, 1)              # true
                patched.add(svc_name)
    pos += size

missing = TARGETS - patched
if missing:
    sys.exit("failed to patch: %s" % ", ".join(sorted(missing)))
open(axml_out, "wb").write(bytes(buf))
print("patched services:", len(patched))
PY

python3 - "$IN" "$OUT.axml" "$OUT.stage" <<'PY'
import sys, zipfile
src, axml, dst = sys.argv[1], sys.argv[2], sys.argv[3]
new_manifest = open(axml, "rb").read()
zin = zipfile.ZipFile(src)
zout = zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    n = item.filename
    if n.upper().startswith("META-INF/") and n.upper().endswith((".SF", ".RSA", ".DSA", ".MF")):
        continue
    zout.writestr(item, new_manifest if n == "AndroidManifest.xml" else zin.read(n))
zout.close()
PY
rm -f "$OUT.axml"

echo ">>> dex fix + signing"
sh "$HERE/patch-ims.sh" "$OUT.stage" "$OUT" >/dev/null
rm -f "$OUT.stage"

echo "=== exported flags in the result"
aapt2 dump xmltree --file AndroidManifest.xml "$OUT" 2>/dev/null \
    | grep -B4 'exported(0x01010010)=true' | grep -E 'name\(0x01010003\)="\.Iwlan' | head -6
