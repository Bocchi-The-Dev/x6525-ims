package com.spreadtrum.ims.srmi;

import android.os.SystemProperties;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Utils {
    public static final boolean DEBUG;
    private static final String TAG = getTag(Utils.class.getSimpleName());

    static {
        DEBUG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    public static String getTag(String tag) {
        return "[IMS_SRMI] " + tag;
    }
}
