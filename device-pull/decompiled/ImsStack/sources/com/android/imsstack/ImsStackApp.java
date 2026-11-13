package com.android.imsstack;

import android.app.Application;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ImsStackApp extends Application {
    private static final String TAG = ImsStackApp.class.getSimpleName();
    private final ImsStackMain mMain = new ImsStackMain();

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "onCreate");
        this.mMain.start(this);
    }

    @Override // android.app.Application
    public void onTerminate() {
        super.onTerminate();
        Log.i(TAG, "onTerminate");
        this.mMain.stop();
    }

    @Override // android.app.Application, android.content.ComponentCallbacks2
    public void onTrimMemory(int i) {
        super.onTrimMemory(i);
        Log.i(TAG, "onTrimMemory: level=" + i);
        Runtime.getRuntime().gc();
    }
}
