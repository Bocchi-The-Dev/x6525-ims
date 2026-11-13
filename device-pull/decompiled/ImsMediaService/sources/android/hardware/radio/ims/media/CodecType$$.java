package android.hardware.radio.ims.media;

/* JADX INFO: loaded from: classes.dex */
public interface CodecType$$ {
    static String toString(int i) {
        if (i == 1) {
            return "AMR";
        }
        if (i == 2) {
            return "AMR_WB";
        }
        if (i == 4) {
            return "EVS";
        }
        if (i == 8) {
            return "PCMA";
        }
        if (i == 16) {
            return "PCMU";
        }
        return Integer.toString(i);
    }
}
