#!/system/bin/sh
# Late-start: enable both overlays once boot has settled.
MODDIR=${0%/*}
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ "$i" -lt 60 ]; do
    sleep 2; i=$((i + 1))
done
sleep 5
for p in org.buffy.treble.overlay.sprdims.framework org.buffy.treble.overlay.sprdims.telephony; do
    if cmd overlay list 2>/dev/null | grep -q "$p"; then
        cmd overlay enable "$p" 2>/dev/null
    fi
done
if command -v log >/dev/null 2>&1; then
    log -t SprdImsOverlay "state: $(cmd overlay list 2>/dev/null | grep -E 'buffy|phh.treble.overlay.sprdims' | tr '\n' ' ')"
fi
