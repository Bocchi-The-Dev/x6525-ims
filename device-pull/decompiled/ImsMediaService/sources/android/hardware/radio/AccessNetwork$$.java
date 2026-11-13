package android.hardware.radio;

/* JADX INFO: loaded from: classes.dex */
public interface AccessNetwork$$ {
    static String toString(int i) {
        if (i == 0) {
            return "UNKNOWN";
        }
        if (i == 1) {
            return "GERAN";
        }
        if (i == 2) {
            return "UTRAN";
        }
        if (i == 3) {
            return "EUTRAN";
        }
        if (i == 4) {
            return "CDMA2000";
        }
        if (i == 5) {
            return "IWLAN";
        }
        if (i == 6) {
            return "NGRAN";
        }
        return Integer.toString(i);
    }
}
