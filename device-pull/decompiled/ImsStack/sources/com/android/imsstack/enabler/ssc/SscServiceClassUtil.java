package com.android.imsstack.enabler.ssc;

/* JADX INFO: loaded from: classes.dex */
public abstract class SscServiceClassUtil {
    static boolean hasVideo(int i) {
        return (i & 80) == 80;
    }

    static boolean hasVoice(int i) {
        return (i & 1) == 1;
    }

    public static int removeInvalidServiceClass(int i) {
        return i & 81;
    }

    public static boolean isValid(int i) {
        return hasVoice(i) || hasVideo(i) || i == 0;
    }
}
