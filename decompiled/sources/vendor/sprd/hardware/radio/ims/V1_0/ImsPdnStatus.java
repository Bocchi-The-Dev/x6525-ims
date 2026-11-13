package vendor.sprd.hardware.radio.ims.V1_0;

import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class ImsPdnStatus {
    public static final int IMS_PDN_ACTIVE_FAILED = 0;
    public static final int IMS_PDN_READY = 1;
    public static final int IMS_PDN_START = 2;

    public static final String toString(int o) {
        if (o == 0) {
            return "IMS_PDN_ACTIVE_FAILED";
        }
        if (o == 1) {
            return "IMS_PDN_READY";
        }
        if (o == 2) {
            return "IMS_PDN_START";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        list.add("IMS_PDN_ACTIVE_FAILED");
        if ((o & 1) == 1) {
            list.add("IMS_PDN_READY");
            flipped = 0 | 1;
        }
        if ((o & 2) == 2) {
            list.add("IMS_PDN_START");
            flipped |= 2;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
