package com.android.telephony.imsmedia.util;

import android.os.Build;

/* JADX INFO: loaded from: classes.dex */
public abstract class Log {
    private static int sDebug = -1;
    private static int sLogLevel;

    static {
        if (Build.IS_DEBUGGABLE) {
            sDebug = 1;
            init(0);
            d("Log", "All logs are enabled");
        } else {
            init(2);
            d("Log", "Verbose logs are disabled");
        }
    }

    public static void init(int i) {
        setLogLevel(i);
    }

    public static boolean isDebuggable() {
        int i = sDebug;
        if (i == 1) {
            return true;
        }
        if (i == -1) {
            return isLoggable(3);
        }
        return false;
    }

    public static boolean isLoggable(int i) {
        return android.util.Log.isLoggable("Log", i);
    }

    static void setDebuggable(boolean z) {
        sDebug = z ? 1 : 0;
    }

    static int getLogLevel() {
        return sLogLevel;
    }

    public static void setLogLevel(int i) {
        sLogLevel = i;
    }

    static boolean isLogEnabled(int i) {
        int i2 = sLogLevel;
        return i2 == 0 || i2 <= i;
    }

    public static void d(String str, String str2) {
        if (isLogEnabled(2)) {
            android.util.Log.d(str, str2);
        }
    }

    public static void dc(String str, String str2) {
        if (isDebuggable()) {
            d(str, str2);
        }
    }

    public static void w(String str, String str2) {
        if (isLogEnabled(4)) {
            android.util.Log.w(str, str2);
        }
    }

    public static void e(String str, String str2) {
        if (isLogEnabled(5)) {
            android.util.Log.e(str, str2);
        }
    }

    public static void e(String str, String str2, Throwable th) {
        if (isLogEnabled(5)) {
            android.util.Log.e(str, str2, th);
        }
    }

    public static String hidePii(String str) {
        if (str == null) {
            return "(null)";
        }
        if (str.isEmpty()) {
            return "(empty)";
        }
        return isDebuggable() ? str : "****";
    }
}
