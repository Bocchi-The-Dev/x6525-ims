package com.android.imsstack.enabler.media;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaSessionUtils {
    public static boolean isDiscardRequired(int i) {
        return (i == 1505 || i == 1506 || i == 1517) ? false : true;
    }

    public static boolean isWaitRequired(int i) {
        return (i == 1401 || i == 1501 || i == 1410 || i == 1517) ? false : true;
    }
}
