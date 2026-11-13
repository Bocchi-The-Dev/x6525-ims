package com.android.imsstack.util;

/* JADX INFO: loaded from: classes.dex */
public abstract class Log {
    private static int sDebug = -1;
    private static int sImsDebug = -1;
    private static int sLogOptions = -1;

    static {
        if (ImsUtils.IS_USER) {
            return;
        }
        sDebug = 1;
    }

    public static void init(int i, boolean z) {
        setLogOptions(i);
        setImsDebug(z);
    }

    public static boolean isDebuggable() {
        int i = sDebug;
        if (i == 1 || sImsDebug == 1) {
            return true;
        }
        if (i == -1) {
            return isLoggable(3);
        }
        return false;
    }

    public static boolean isLoggable(int i) {
        return android.util.Log.isLoggable("ImsStack", i);
    }

    public static void d(Object obj, String str) {
        if (isLogEnabled(1)) {
            android.util.Log.d("ImsStack", str + getClassName(obj));
        }
    }

    public static void e(Object obj, String str) {
        if (isLogEnabled(2)) {
            android.util.Log.e("ImsStack", str + getClassName(obj));
        }
    }

    public static void e(Object obj, String str, Throwable th) {
        if (isLogEnabled(2)) {
            android.util.Log.e("ImsStack", str + getClassName(obj), th);
        }
    }

    public static void i(Object obj, String str) {
        if (isLogEnabled(4)) {
            android.util.Log.i("ImsStack", str + getClassName(obj));
        }
    }

    public static void v(Object obj, String str) {
        if (isLogEnabled(1)) {
            android.util.Log.v("ImsStack", str + getClassName(obj));
        }
    }

    public static void w(Object obj, String str) {
        if (isLogEnabled(4)) {
            android.util.Log.w("ImsStack", str + getClassName(obj));
        }
    }

    private static String getClassName(Object obj) {
        if (obj instanceof Class) {
            return " [@".concat(((Class) obj).getSimpleName());
        }
        return obj == null ? "" : " [@".concat(obj.getClass().getSimpleName());
    }

    public static String pii(String str) {
        if (str == null) {
            return "(null)";
        }
        if (str.isEmpty()) {
            return "(empty)";
        }
        return isDebuggable() ? str : "****";
    }

    public static void setDebuggable() {
        sDebug = isLoggable(3) ? 1 : 0;
    }

    static boolean isImsDebugEnabled() {
        return sImsDebug == 1;
    }

    public static void setImsDebug(boolean z) {
        sImsDebug = z ? 1 : 0;
    }

    static int getLogOptions() {
        return sLogOptions;
    }

    public static void setLogOptions(int i) {
        sLogOptions = i;
    }

    private static boolean isLogEnabled(int i) {
        int i2 = sLogOptions;
        return i2 == -1 || (i2 & i) == i;
    }

    public static String lastSubString(String str, String str2) {
        if (str == null) {
            return "(null)";
        }
        if (str.isEmpty()) {
            return "(empty)";
        }
        int iLastIndexOf = str2 == null ? -1 : str.lastIndexOf(str2);
        return iLastIndexOf < 0 ? str : str.substring(iLastIndexOf + 1, str.length());
    }
}
