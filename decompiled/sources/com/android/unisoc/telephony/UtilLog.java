package com.android.unisoc.telephony;

import android.telephony.Rlog;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class UtilLog {
    private static final boolean DBG = true;
    public static final String TAG = "RadioInteractor";

    public static void logd(String cTag, String content) {
        Rlog.d(TAG, "[" + cTag + "] " + content);
    }

    public static void loge(String cTag, String content) {
        Rlog.e(TAG, "[" + cTag + "] " + content);
    }

    public static void loge(String cTag, String content, Throwable tr) {
        Rlog.e(TAG, "[" + cTag + "] " + content, tr);
    }
}
