package android.hardware.radio.ims.media;

/* JADX INFO: loaded from: classes.dex */
public interface EvsBandwidth$$ {
    static String toString(int i) {
        if (i == 0) {
            return "NONE";
        }
        if (i == 1) {
            return "NARROW_BAND";
        }
        if (i == 2) {
            return "WIDE_BAND";
        }
        if (i == 4) {
            return "SUPER_WIDE_BAND";
        }
        if (i == 8) {
            return "FULL_BAND";
        }
        return Integer.toString(i);
    }
}
