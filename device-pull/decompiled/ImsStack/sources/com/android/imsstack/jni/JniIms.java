package com.android.imsstack.jni;

import android.os.Parcel;
import android.util.ArrayMap;
import com.android.imsstack.util.Log;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public class JniIms {
    public static final int ERROR = -1;
    public static final int ERROR_NO_LISTENER = -2;
    public static final int OK = 0;
    public static final byte[] RESULT_FAILURE = {0};
    private static Callback sCallback = null;
    private final ArrayMap mListeners = new ArrayMap();
    private final ArrayMap mSystemListeners = new ArrayMap();

    private static native void nativeDeInit();

    private static native long nativeGetInterface(int i, int i2);

    private static native void nativeInit();

    private static native void nativeReleaseInterface(long j);

    private static native int nativeSendCommand(int i, int i2, byte[] bArr);

    private static native int nativeSendData(long j, byte[] bArr);

    private static native byte[] nativeSendDataForSystem(long j, byte[] bArr);

    static {
        try {
            Log.i(JniIms.class, "Loading library... start");
            System.loadLibrary("imsstack");
            Log.i(JniIms.class, "Loading library... end");
        } catch (UnsatisfiedLinkError e) {
            Log.e(JniIms.class, "Loading library failed: libimsstack");
            e.printStackTrace();
        }
    }

    class Callback {
        private Callback() {
        }

        public int onDataReceived(long j, byte[] bArr) {
            return JniIms.this.handleData(j, bArr);
        }

        public byte[] onDataReceivedForSystem(long j, byte[] bArr, FileDescriptor fileDescriptor) {
            return JniIms.this.handleDataForSystem(j, bArr, fileDescriptor);
        }
    }

    JniIms() {
        initCallback();
    }

    public void init() {
        nativeInit();
    }

    public void deinit() {
        nativeDeInit();
    }

    public long getInterface(int i, int i2) {
        return nativeGetInterface(i, i2);
    }

    public void releaseInterface(long j) {
        nativeReleaseInterface(j);
    }

    public int sendData(long j, byte[] bArr) {
        return nativeSendData(j, bArr);
    }

    public byte[] sendDataForSystem(long j, byte[] bArr) {
        return nativeSendDataForSystem(j, bArr);
    }

    public int sendCommand(int i, int i2, byte[] bArr) {
        return nativeSendCommand(i, i2, bArr);
    }

    public int setListener(long j, JniImsListener jniImsListener) {
        if (j == 0 || jniImsListener == null) {
            return -1;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mListeners) {
            this.mListeners.put(lValueOf, jniImsListener);
        }
        return 0;
    }

    public JniImsListener getListener(long j) {
        JniImsListener jniImsListener;
        if (j == 0) {
            return null;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mListeners) {
            jniImsListener = (JniImsListener) this.mListeners.get(lValueOf);
        }
        return jniImsListener;
    }

    public int removeListener(long j) {
        if (j == 0) {
            return -1;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mListeners) {
            this.mListeners.remove(lValueOf);
        }
        return 0;
    }

    public int setSystemListener(long j, JniSystemListener jniSystemListener) {
        if (j == 0 || jniSystemListener == null) {
            return -1;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mSystemListeners) {
            this.mSystemListeners.put(lValueOf, jniSystemListener);
        }
        return 0;
    }

    public JniSystemListener getSystemListener(long j) {
        JniSystemListener jniSystemListener;
        if (j == 0) {
            return null;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mSystemListeners) {
            jniSystemListener = (JniSystemListener) this.mSystemListeners.get(lValueOf);
        }
        return jniSystemListener;
    }

    public int removeSystemListener(long j) {
        if (j == 0) {
            return -1;
        }
        Long lValueOf = Long.valueOf(j);
        synchronized (this.mSystemListeners) {
            this.mSystemListeners.remove(lValueOf);
        }
        return 0;
    }

    private void initCallback() {
        sCallback = new Callback();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int handleData(long j, byte[] bArr) {
        JniImsListener listener = getListener(j);
        if (listener == null) {
            Log.d(this, "No listener :: nativeObject=" + j);
            return -2;
        }
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.unmarshall(bArr, 0, bArr.length);
            parcelObtain.setDataPosition(0);
            listener.onMessage(parcelObtain);
            return 0;
        } finally {
            parcelObtain.recycle();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte[] handleDataForSystem(long j, byte[] bArr, FileDescriptor fileDescriptor) {
        JniSystemListener systemListener = getSystemListener(j);
        if (systemListener == null) {
            Log.d(this, "No listener :: nativeObject=" + j);
            return RESULT_FAILURE;
        }
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.unmarshall(bArr, 0, bArr.length);
            parcelObtain.setDataPosition(0);
            return systemListener.onMessage(parcelObtain, fileDescriptor);
        } finally {
            parcelObtain.recycle();
        }
    }

    public static int sendDataToJava(long j, byte[] bArr) {
        return sCallback.onDataReceived(j, bArr);
    }

    public static byte[] sendDataToJavaForSystem(long j, byte[] bArr, FileDescriptor fileDescriptor) {
        return sCallback.onDataReceivedForSystem(j, bArr, fileDescriptor);
    }
}
