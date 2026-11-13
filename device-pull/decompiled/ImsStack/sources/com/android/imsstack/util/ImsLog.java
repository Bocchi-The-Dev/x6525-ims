package com.android.imsstack.util;

import java.util.Arrays;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsLog {
    public static final boolean DBG = !ImsUtils.IS_USER;
    private static int sOption = 0;

    public static void v(Object obj, String str) {
        if (isLoggable(1)) {
            Log.v(null, getMessage(obj, str));
        }
    }

    public static void d(Object obj, String str) {
        if (isLoggable(1)) {
            Log.d(null, getMessage(obj, str));
        }
    }

    public static void d(Object obj, int i, String str) {
        if (isLoggable(1)) {
            Log.d(null, getMessage(obj, "[s" + i + "] " + str));
        }
    }

    public static void i(Object obj, String str) {
        if (isLoggable(4)) {
            Log.i(null, getMessage(obj, str));
        }
    }

    public static void i(Object obj, int i, String str) {
        if (isLoggable(4)) {
            Log.i(null, getMessage(obj, "[s" + i + "] " + str));
        }
    }

    public static void w(Object obj, String str) {
        if (isLoggable(2)) {
            Log.w(null, getMessage(obj, str));
        }
    }

    public static void w(Object obj, int i, String str) {
        if (isLoggable(2)) {
            Log.w(null, getMessage(obj, "[s" + i + "] " + str));
        }
    }

    public static void e(Object obj, String str) {
        if (isLoggable(2)) {
            Log.e(null, getMessage(obj, str));
        }
    }

    public static void e(Object obj, int i, String str) {
        if (isLoggable(2)) {
            Log.e(null, getMessage(obj, "[s" + i + "] " + str));
        }
    }

    public static void e(Object obj, String str, Throwable th) {
        if (isLoggable(2)) {
            Log.e(null, getMessage(obj, str), th);
        }
    }

    public static void e(Object obj, int i, String str, Throwable th) {
        if (isLoggable(2)) {
            Log.e(null, getMessage(obj, "[s" + i + "] " + str), th);
        }
    }

    public static void v(String str) {
        v(null, str);
    }

    public static void d(String str) {
        d((Object) null, str);
    }

    public static void d(int i, String str) {
        d(null, i, str);
    }

    public static void i(String str) {
        i((Object) null, str);
    }

    public static void i(int i, String str) {
        i(null, i, str);
    }

    public static void w(String str) {
        w((Object) null, str);
    }

    public static void w(int i, String str) {
        w(null, i, str);
    }

    public static void e(String str) {
        e((Object) null, str);
    }

    public static void e(int i, String str) {
        e((Object) null, i, str);
    }

    public static void e(String str, Throwable th) {
        e((Object) null, str, th);
    }

    public static void e(int i, String str, Throwable th) {
        e(null, i, str, th);
    }

    public static boolean isDebuggable() {
        return isOptionEnabled(268435456);
    }

    public static boolean isLogEnabled() {
        return (sOption & 65536) != 0;
    }

    public static boolean isLoggable(int i) {
        return isLogEnabled() && isOptionEnabled(i) && ((i == 1 || i == 4) ? isOptionEnabled(256) ^ true : true);
    }

    public static boolean isOptionEnabled(int i) {
        return (i & sOption) != 0;
    }

    public static void init() {
        int logOptions = Log.getLogOptions();
        boolean zIsImsDebugEnabled = Log.isImsDebugEnabled();
        Log.d(ImsLog.class, "ImsLog: option=0x" + Integer.toHexString(logOptions) + ", debug=" + zIsImsDebugEnabled);
        setLogOption(logOptions);
        if (!zIsImsDebugEnabled) {
            zIsImsDebugEnabled = DBG;
        }
        setDebugOn(zIsImsDebugEnabled);
    }

    public static void setLogEnabled(boolean z) {
        if (z) {
            setOption(65536);
        } else {
            clearOption(65536);
        }
    }

    public static void setDebugOn(boolean z) {
        if (z) {
            setOption(268435456);
        } else {
            clearOption(268435456);
        }
        Log.setImsDebug(z);
    }

    public static String lastSubString(String str, String str2) {
        return Log.lastSubString(str, str2);
    }

    public static String hiddenString(String str) {
        if (str == null) {
            return "(null)";
        }
        if (str.isEmpty()) {
            return "(empty)";
        }
        return isDebuggable() ? str : "****";
    }

    public static String hiddenString(String[] strArr) {
        if (isDebuggable()) {
            return Arrays.toString(strArr);
        }
        return strArr != null ? String.valueOf(strArr.length) : "(null)";
    }

    private static String getMessage(String str) {
        StackTraceElement[] stackTrace = new Throwable().getStackTrace();
        StackTraceElement stackTraceElement = (StackTraceElement) Arrays.stream(stackTrace).filter(new Predicate() { // from class: com.android.imsstack.util.ImsLog$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ImsLog.$r8$lambda$HIG08NyYOy2t5IuE6ITTJvtBYLA((StackTraceElement) obj);
            }
        }).findFirst().orElse(stackTrace[4]);
        return str + " [@" + lastSubString(stackTraceElement.getClassName(), ".") + "." + stackTraceElement.getMethodName() + ":" + stackTraceElement.getLineNumber();
    }

    public static /* synthetic */ boolean $r8$lambda$HIG08NyYOy2t5IuE6ITTJvtBYLA(StackTraceElement stackTraceElement) {
        return (stackTraceElement.getClassName().endsWith(ImsLog.class.getSimpleName()) || stackTraceElement.getMethodName().startsWith("log")) ? false : true;
    }

    private static String getMessage(final Object obj, String str) {
        if (obj == null) {
            return getMessage(str);
        }
        StackTraceElement stackTraceElement = (StackTraceElement) Arrays.stream(new Throwable().getStackTrace()).filter(new Predicate() { // from class: com.android.imsstack.util.ImsLog$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj2) {
                return ImsLog.$r8$lambda$7hEgASnB7a1YjzBGUV1v196PEWA(obj, (StackTraceElement) obj2);
            }
        }).findFirst().orElse(null);
        if (stackTraceElement == null) {
            return str + " [@" + obj.getClass().getSimpleName();
        }
        return str + " [@" + lastSubString(stackTraceElement.getClassName(), ".") + "." + stackTraceElement.getMethodName() + ":" + stackTraceElement.getLineNumber();
    }

    public static /* synthetic */ boolean $r8$lambda$7hEgASnB7a1YjzBGUV1v196PEWA(Object obj, StackTraceElement stackTraceElement) {
        return stackTraceElement.getClassName().endsWith(obj.getClass().getSimpleName()) && !stackTraceElement.getMethodName().startsWith("log");
    }

    private static void clearOption(int i) {
        sOption = (~i) & sOption;
    }

    private static void setOption(int i) {
        sOption = i | sOption;
    }

    private static void setLogOption(int i) {
        clearOption(1048575);
        setOption(i);
        StringBuilder sb = new StringBuilder("LOG is ");
        sb.append(isLogEnabled() ? "ON" : "OFF");
        sb.append("; D=");
        sb.append(isOptionEnabled(1));
        sb.append(", E=");
        sb.append(isOptionEnabled(2));
        sb.append(", I=");
        sb.append(isOptionEnabled(4));
        sb.append(", HidePrivacy=");
        sb.append(isOptionEnabled(256));
        Log.w(ImsLog.class, sb.toString());
    }
}
