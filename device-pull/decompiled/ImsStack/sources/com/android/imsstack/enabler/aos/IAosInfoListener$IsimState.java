package com.android.imsstack.enabler.aos;

/* JADX INFO: loaded from: classes.dex */
public abstract class IAosInfoListener$IsimState {
    public static String toString(int i) {
        if (i == 0) {
            return "INVALID";
        }
        if (i == 1) {
            return "VALID";
        }
        if (i == 2) {
            return "REFRESH_STARTED";
        }
        if (i == 3) {
            return "REFRESH_COMPLETE";
        }
        return "UNKNOWN(" + i + ")";
    }
}
