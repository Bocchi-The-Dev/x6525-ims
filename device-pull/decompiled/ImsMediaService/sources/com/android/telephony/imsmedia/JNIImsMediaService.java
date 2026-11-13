package com.android.telephony.imsmedia;

import android.content.res.AssetManager;
import android.os.Parcel;
import android.os.Process;
import android.util.ArrayMap;
import android.view.Surface;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class JNIImsMediaService {
    private static final String TAG = "JNIImsMediaService";
    private static final int THREAD_PRIORITY_REALTIME = -20;
    private static ArrayMap sListeners = new ArrayMap();
    public static JNIImsMediaService sService;
    private final Object mLock = new Object();

    public static native String generateSprop(byte[] bArr);

    public static native long getInterface(int i);

    public static native void sendMessage(long j, int i, byte[] bArr);

    public static native void setAssetManager(AssetManager assetManager);

    public static native void setDisplaySurface(long j, int i, Surface surface);

    public static native void setLogMode(int i, int i2);

    public static native void setPreviewSurface(long j, int i, Surface surface);

    public static native void setTestMode(int i);

    static {
        try {
            Log.d(TAG, "libimsmedia :: loading");
            System.loadLibrary("imsmedia");
            Log.d(TAG, "libimsmedia :: load completed");
        } catch (UnsatisfiedLinkError unused) {
            Log.e(TAG, "Loading fail : libimsmedia.so");
        }
    }

    public static JNIImsMediaService getInstance() {
        if (sService == null) {
            sService = new JNIImsMediaService();
        }
        return sService;
    }

    public static void setListener(int i, JNIImsMediaListener jNIImsMediaListener) {
        Log.d(TAG, "setListener() - sessionId=" + i);
        if (jNIImsMediaListener == null) {
            Log.e(TAG, "setListener() - null listener");
            return;
        }
        synchronized (sListeners) {
            sListeners.put(Integer.valueOf(i), jNIImsMediaListener);
        }
    }

    public static JNIImsMediaListener getListener(int i) {
        JNIImsMediaListener jNIImsMediaListener;
        synchronized (sListeners) {
            jNIImsMediaListener = (JNIImsMediaListener) sListeners.get(Integer.valueOf(i));
        }
        return jNIImsMediaListener;
    }

    public static void clearListener() {
        synchronized (sListeners) {
            sListeners.clear();
        }
    }

    public static int getListenerSize() {
        return sListeners.size();
    }

    public static int sendData2Java(int i, byte[] bArr) {
        Log.dc(TAG, "sendData2Java() - sessionId=" + i);
        JNIImsMediaListener listener = getListener(i);
        if (listener == null) {
            Log.e(TAG, "No listener :: sessionId=" + i);
            return -1;
        }
        if (bArr == null) {
            return -1;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.unmarshall(bArr, 0, bArr.length);
        parcelObtain.setDataPosition(0);
        listener.onMessage(parcelObtain);
        parcelObtain.recycle();
        return 1;
    }

    public static void setAudioThreadPriority(int i) {
        Log.d(TAG, "setAudioThreadPriority. tid:" + i);
        Process.setThreadPriority(i, THREAD_PRIORITY_REALTIME);
    }
}
