package vendor.sprd.hardware.radio.ims.V1_0;

import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class ImsHandoverType {
    public static final int IDEL_HANDOVER_TO_VOLTE = 2;
    public static final int IDEL_HANDOVER_TO_VOWIFI = 1;
    public static final int INCALL_HANDOVER_TO_VOLTE = 4;
    public static final int INCALL_HANDOVER_TO_VOWIFI = 3;

    public static final String toString(int o) {
        if (o == 1) {
            return "IDEL_HANDOVER_TO_VOWIFI";
        }
        if (o == 2) {
            return "IDEL_HANDOVER_TO_VOLTE";
        }
        if (o == 3) {
            return "INCALL_HANDOVER_TO_VOWIFI";
        }
        if (o == 4) {
            return "INCALL_HANDOVER_TO_VOLTE";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        if ((o & 1) == 1) {
            list.add("IDEL_HANDOVER_TO_VOWIFI");
            flipped = 0 | 1;
        }
        if ((o & 2) == 2) {
            list.add("IDEL_HANDOVER_TO_VOLTE");
            flipped |= 2;
        }
        if ((o & 3) == 3) {
            list.add("INCALL_HANDOVER_TO_VOWIFI");
            flipped |= 3;
        }
        if ((o & 4) == 4) {
            list.add("INCALL_HANDOVER_TO_VOLTE");
            flipped |= 4;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
