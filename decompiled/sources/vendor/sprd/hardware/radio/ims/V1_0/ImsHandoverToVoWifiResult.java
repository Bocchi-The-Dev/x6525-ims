package vendor.sprd.hardware.radio.ims.V1_0;

import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class ImsHandoverToVoWifiResult {
    public static final int IMS_HANDOVER_ATTACH_FAIL = 4;
    public static final int IMS_HANDOVER_ATTACH_SUCCESS = 5;
    public static final int IMS_HANDOVER_PDN_BUILD_FAIL = 2;
    public static final int IMS_HANDOVER_REGISTER_FAIL = 0;
    public static final int IMS_HANDOVER_RE_REGISTER_FAIL = 3;
    public static final int IMS_HANDOVER_SUCCESS = 1;

    public static final String toString(int o) {
        if (o == 0) {
            return "IMS_HANDOVER_REGISTER_FAIL";
        }
        if (o == 1) {
            return "IMS_HANDOVER_SUCCESS";
        }
        if (o == 2) {
            return "IMS_HANDOVER_PDN_BUILD_FAIL";
        }
        if (o == 3) {
            return "IMS_HANDOVER_RE_REGISTER_FAIL";
        }
        if (o == 4) {
            return "IMS_HANDOVER_ATTACH_FAIL";
        }
        if (o == 5) {
            return "IMS_HANDOVER_ATTACH_SUCCESS";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        list.add("IMS_HANDOVER_REGISTER_FAIL");
        if ((o & 1) == 1) {
            list.add("IMS_HANDOVER_SUCCESS");
            flipped = 0 | 1;
        }
        if ((o & 2) == 2) {
            list.add("IMS_HANDOVER_PDN_BUILD_FAIL");
            flipped |= 2;
        }
        if ((o & 3) == 3) {
            list.add("IMS_HANDOVER_RE_REGISTER_FAIL");
            flipped |= 3;
        }
        if ((o & 4) == 4) {
            list.add("IMS_HANDOVER_ATTACH_FAIL");
            flipped |= 4;
        }
        if ((o & 5) == 5) {
            list.add("IMS_HANDOVER_ATTACH_SUCCESS");
            flipped |= 5;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
