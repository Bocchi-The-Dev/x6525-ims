package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MtcJniProxy {
    private static MtcJniProxy sMtcJniProxy;
    private static MtcJniProxy sTestInstance;

    public static MtcJniProxy getInstance() {
        MtcJniProxy mtcJniProxy = sTestInstance;
        if (mtcJniProxy != null) {
            return mtcJniProxy;
        }
        synchronized (MtcJniProxy.class) {
            try {
                if (sMtcJniProxy == null) {
                    sMtcJniProxy = new MtcJniProxy();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return sMtcJniProxy;
    }

    public static void setInstanceForTesting(MtcJniProxy mtcJniProxy) {
        sTestInstance = mtcJniProxy;
    }

    public long getJniInterfaceAndSetListener(int i, int i2, JniImsListener jniImsListener) {
        long j = JniImsProxy.getInterface(i2, i);
        if (j != 0) {
            JniImsProxy.setListener(j, jniImsListener);
        }
        return j;
    }

    public void releaseJniInterfaceAndrRemoveListener(long j, JniImsListener jniImsListener) {
        JniImsProxy.releaseInterface(j);
        JniImsProxy.removeListener(j);
    }

    public void sendDataToNative(long j, Parcel parcel) {
        if (parcel == null) {
            ImsLog.i("parcel is null");
        } else {
            JniImsProxy.sendData(j, parcel.marshall());
            parcel.recycle();
        }
    }
}
