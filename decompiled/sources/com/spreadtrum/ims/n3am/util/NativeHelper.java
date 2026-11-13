package com.spreadtrum.ims.n3am.util;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class NativeHelper {
    private static NativeHelper sInstance;

    public native void native_observe_wifi_start();

    public native void native_observe_wifi_stop();

    static {
        System.loadLibrary("n3am_jni");
        sInstance = null;
    }

    public static NativeHelper get() {
        if (sInstance == null) {
            sInstance = new NativeHelper();
        }
        return sInstance;
    }
}
