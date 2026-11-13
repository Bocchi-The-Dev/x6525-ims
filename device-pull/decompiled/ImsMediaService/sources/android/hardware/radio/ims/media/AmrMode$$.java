package android.hardware.radio.ims.media;

/* JADX INFO: loaded from: classes.dex */
public interface AmrMode$$ {
    static String toString(int i) {
        if (i == 1) {
            return "AMR_MODE_0";
        }
        if (i == 2) {
            return "AMR_MODE_1";
        }
        if (i == 4) {
            return "AMR_MODE_2";
        }
        if (i == 8) {
            return "AMR_MODE_3";
        }
        if (i == 16) {
            return "AMR_MODE_4";
        }
        if (i == 32) {
            return "AMR_MODE_5";
        }
        if (i == 64) {
            return "AMR_MODE_6";
        }
        if (i == 128) {
            return "AMR_MODE_7";
        }
        if (i == 256) {
            return "AMR_MODE_8";
        }
        return Integer.toString(i);
    }
}
