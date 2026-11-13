package com.android.telephony.imsmedia;

import android.app.Application;
import android.content.Context;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ImsMediaApplication extends Application {
    private static Context sAppContext;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        sAppContext = getApplicationContext();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(this) { // from class: com.android.telephony.imsmedia.ImsMediaApplication.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread thread, Throwable th) {
                th.printStackTrace();
                Log.e("ImsMediaApplication", "UncaughtException. Releasing all wakelocks.");
                WakeLockManager wakeLockManager = WakeLockManager.getInstance();
                if (wakeLockManager != null) {
                    wakeLockManager.cleanup();
                }
            }
        });
    }

    public static Context getAppContext() {
        return sAppContext;
    }

    public static void setAppContext(Context context) {
        sAppContext = context;
    }
}
