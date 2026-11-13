package com.android.imsstack.jni;

/* JADX INFO: loaded from: classes.dex */
public abstract class JniImsProxy {
    public static final byte[] RESULT_FAILURE = JniIms.RESULT_FAILURE;
    private static JniIms sJniIms;

    public static void setJniIms(JniIms jniIms) {
        sJniIms = jniIms;
    }

    public static void init() {
        getJniIms().init();
    }

    public static long getInterface(int i, int i2) {
        return getJniIms().getInterface(i, i2);
    }

    public static void releaseInterface(long j) {
        getJniIms().releaseInterface(j);
    }

    public static int sendData(long j, byte[] bArr) {
        return getJniIms().sendData(j, bArr);
    }

    public static byte[] sendDataForSystem(long j, byte[] bArr) {
        return getJniIms().sendDataForSystem(j, bArr);
    }

    public static int sendCommand(int i, int i2, byte[] bArr) {
        return getJniIms().sendCommand(i, i2, bArr);
    }

    public static int setListener(long j, JniImsListener jniImsListener) {
        return getJniIms().setListener(j, jniImsListener);
    }

    public static int removeListener(long j) {
        return getJniIms().removeListener(j);
    }

    public static int setSystemListener(long j, JniSystemListener jniSystemListener) {
        return getJniIms().setSystemListener(j, jniSystemListener);
    }

    private static JniIms getJniIms() {
        if (sJniIms == null) {
            sJniIms = new JniIms();
        }
        return sJniIms;
    }
}
