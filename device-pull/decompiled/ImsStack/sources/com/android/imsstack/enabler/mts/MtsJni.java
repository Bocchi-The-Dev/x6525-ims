package com.android.imsstack.enabler.mts;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcel;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class MtsJni {
    private static MtsJni mMtsJni;
    private final JniImsProxyWrapper mJniProxy;
    private final HashMap mMtsJniImsListenerMap;
    private final HashMap mNativeObjMap;

    public class JniImsProxyWrapper {
        public long getInterface(int i, int i2) {
            return JniImsProxy.getInterface(i, i2);
        }

        public void setListener(long j, JniImsListener jniImsListener) {
            JniImsProxy.setListener(j, jniImsListener);
        }

        public void sendData(long j, byte[] bArr) {
            JniImsProxy.sendData(j, bArr);
        }
    }

    public MtsJni() {
        this.mMtsJniImsListenerMap = new HashMap();
        this.mNativeObjMap = new HashMap();
        this.mJniProxy = new JniImsProxyWrapper();
    }

    public MtsJni(JniImsProxyWrapper jniImsProxyWrapper) {
        this.mMtsJniImsListenerMap = new HashMap();
        this.mNativeObjMap = new HashMap();
        this.mJniProxy = jniImsProxyWrapper;
    }

    public static MtsJni getInstance() {
        synchronized (MtsJni.class) {
            try {
                if (mMtsJni == null) {
                    mMtsJni = new MtsJni();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return mMtsJni;
    }

    public void init(Handler handler, int i) {
        ImsLog.d(i, "");
        if (!this.mMtsJniImsListenerMap.containsKey(Integer.valueOf(i))) {
            long j = this.mJniProxy.getInterface(13, i);
            ImsLog.i(i, "mNativeObj: " + j);
            this.mNativeObjMap.put(Integer.valueOf(i), Long.valueOf(j));
            this.mMtsJniImsListenerMap.put(Integer.valueOf(i), new MtsJniImsListener());
            this.mJniProxy.setListener(j, (JniImsListener) this.mMtsJniImsListenerMap.get(Integer.valueOf(i)));
        }
        ((MtsJniImsListener) this.mMtsJniImsListenerMap.get(Integer.valueOf(i))).setHandler(handler);
    }

    public void sendMessage(Parcel parcel, int i) {
        ImsLog.d(i, "");
        if (parcel == null) {
            ImsLog.i("parcel is null");
            return;
        }
        ImsLog.i("send Message to native.");
        byte[] bArrMarshall = parcel.marshall();
        if (this.mNativeObjMap.containsKey(Integer.valueOf(i))) {
            this.mJniProxy.sendData(((Long) this.mNativeObjMap.get(Integer.valueOf(i))).longValue(), bArrMarshall);
        }
        parcel.recycle();
    }

    public class MtsJniImsListener implements JniImsListener {
        private Handler mHandler;

        public void setHandler(Handler handler) {
            this.mHandler = handler;
        }

        @Override // com.android.imsstack.jni.JniImsListener
        public void onMessage(Parcel parcel) {
            int i = parcel.readInt();
            ImsLog.d("msg=" + i);
            if (i == 1051) {
                Bundle bundle = new Bundle();
                bundle.putInt("ReportMOStatus_reason", parcel.readInt());
                bundle.putInt("ReportMOStatus_smsFormat", parcel.readInt());
                bundle.putInt("ReportMOStatus_seqId", parcel.readInt());
                Message messageObtain = Message.obtain();
                messageObtain.what = 1;
                messageObtain.obj = bundle;
                this.mHandler.sendMessage(messageObtain);
                return;
            }
            if (i == 1052) {
                int i2 = parcel.readInt();
                String string = parcel.readString();
                Message messageObtain2 = Message.obtain();
                messageObtain2.what = 2;
                messageObtain2.arg1 = i2;
                messageObtain2.obj = string;
                this.mHandler.sendMessage(messageObtain2);
                return;
            }
            ImsLog.e("OnMessage : no handle message");
        }
    }
}
