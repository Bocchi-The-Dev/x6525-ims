package com.android.imsstack.enabler.uce.impl.jni;

import android.os.Parcel;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class UceJNI {
    private static UceJNI mUceJni;
    private HashMap mUceJNIImsListenerMap = new HashMap();
    private HashMap mNativeObjMap = new HashMap();

    public static UceJNI getInstance() {
        synchronized (UceJNI.class) {
            try {
                if (mUceJni == null) {
                    mUceJni = new UceJNI();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return mUceJni;
    }

    public void init(int i) {
        ImsLog.d(i, "");
        if (this.mUceJNIImsListenerMap.containsKey(Integer.valueOf(i))) {
            return;
        }
        long j = JniImsProxy.getInterface(14, i);
        ImsLog.i(i, "mNativeObj: " + j);
        this.mNativeObjMap.put(Integer.valueOf(i), Long.valueOf(j));
        this.mUceJNIImsListenerMap.put(Integer.valueOf(i), new UceJNIImsListener());
        JniImsProxy.setListener(j, (JniImsListener) this.mUceJNIImsListenerMap.get(Integer.valueOf(i)));
    }

    public void release(int i) {
        ImsLog.d(i, "");
        if (this.mUceJNIImsListenerMap.containsKey(Integer.valueOf(i))) {
            long jLongValue = ((Long) this.mNativeObjMap.get(Integer.valueOf(i))).longValue();
            ImsLog.i(i, "mNativeObj: " + jLongValue);
            JniImsProxy.releaseInterface(jLongValue);
            JniImsProxy.removeListener(jLongValue);
        }
        this.mNativeObjMap.remove(Integer.valueOf(i));
        this.mUceJNIImsListenerMap.remove(Integer.valueOf(i));
    }

    public void addListener(int i, IUceJNIListener iUceJNIListener, int i2) {
        ImsLog.d(i, "");
        UceJNIImsListener uceJNIImsListener = (UceJNIImsListener) this.mUceJNIImsListenerMap.get(Integer.valueOf(i));
        if (uceJNIImsListener == null) {
            ImsLog.i(i, "mUceJNIImsListener is null");
        } else {
            uceJNIImsListener.addListener(iUceJNIListener, i2);
        }
    }

    public void sendMessage(int i, Parcel parcel) {
        ImsLog.d(i, "");
        if (parcel == null) {
            ImsLog.i(i, "parcel is null");
            return;
        }
        ImsLog.i(i, "send Message to native.");
        byte[] bArrMarshall = parcel.marshall();
        if (this.mNativeObjMap.containsKey(Integer.valueOf(i))) {
            JniImsProxy.sendData(((Long) this.mNativeObjMap.get(Integer.valueOf(i))).longValue(), bArrMarshall);
        }
        parcel.recycle();
    }

    class UceJNIImsListener implements JniImsListener {
        private final HashMap mListenersMap = new HashMap();
        private final Map mMessageHandler;
        private UceJNIMessageHandlerFunc mNetworkStatusHandler;
        private UceJNIMessageHandlerFunc mOptionsControllerHandler;
        private UceJNIMessageHandlerFunc mPublishControllerHandler;
        private UceJNIMessageHandlerFunc mPublishStatusHandler;
        private UceJNIMessageHandlerFunc mReceivedRemoteOptionsHandler;
        private UceJNIMessageHandlerFunc mServiceStatusHandler;
        private UceJNIMessageHandlerFunc mSubscribeControllerHandler;

        public UceJNIImsListener() {
            HashMap map = new HashMap();
            this.mMessageHandler = map;
            this.mServiceStatusHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.1
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onServiceStatusMessage(parcel);
                    }
                }
            };
            this.mNetworkStatusHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.2
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onNetworkStatusMessage(parcel);
                    }
                }
            };
            this.mPublishStatusHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.3
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onPublishStatusMessage(parcel);
                    }
                }
            };
            this.mSubscribeControllerHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.4
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onSubscribeResponseMessage(parcel);
                    }
                }
            };
            this.mReceivedRemoteOptionsHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.5
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onReceivedRemoteOptionsMessage(parcel);
                    }
                }
            };
            this.mPublishControllerHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.6
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onPublishResponseMessage(parcel);
                    }
                }
            };
            this.mOptionsControllerHandler = new UceJNIMessageHandlerFunc() { // from class: com.android.imsstack.enabler.uce.impl.jni.UceJNI.UceJNIImsListener.7
                @Override // com.android.imsstack.enabler.uce.impl.jni.UceJNIMessageHandlerFunc
                public void onMessage(int i, byte[] bArr, Parcel parcel) {
                    ImsLog.i("- messageType:" + i);
                    ArrayList arrayList = (ArrayList) UceJNIImsListener.this.mListenersMap.get(Integer.valueOf(i));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        parcel.unmarshall(bArr, 0, bArr.length);
                        parcel.setDataPosition(0);
                        ((IUceJNIListener) arrayList.get(i2)).onOptionsResponseMessage(parcel);
                    }
                }
            };
            map.put(3080, this.mServiceStatusHandler);
            map.put(3081, this.mServiceStatusHandler);
            map.put(3082, this.mServiceStatusHandler);
            map.put(3083, this.mNetworkStatusHandler);
            map.put(3052, this.mPublishStatusHandler);
            map.put(3053, this.mPublishStatusHandler);
            map.put(3072, this.mReceivedRemoteOptionsHandler);
            map.put(3051, this.mPublishControllerHandler);
            map.put(3054, this.mPublishControllerHandler);
            map.put(3060, this.mSubscribeControllerHandler);
            map.put(3061, this.mSubscribeControllerHandler);
            map.put(3062, this.mSubscribeControllerHandler);
            map.put(3063, this.mSubscribeControllerHandler);
            map.put(3064, this.mSubscribeControllerHandler);
            map.put(3070, this.mOptionsControllerHandler);
            map.put(3071, this.mOptionsControllerHandler);
        }

        public void addListener(IUceJNIListener iUceJNIListener, int i) {
            if (iUceJNIListener == null) {
                ImsLog.i("ISPIJNIListener is null. MsgType : " + i);
                return;
            }
            ImsLog.i("( Listener : " + iUceJNIListener + ", MsgType : " + i + " )");
            synchronized (this.mListenersMap) {
                try {
                    if (this.mListenersMap.containsKey(Integer.valueOf(i))) {
                        ArrayList arrayList = (ArrayList) this.mListenersMap.get(Integer.valueOf(i));
                        if (!arrayList.contains(iUceJNIListener)) {
                            arrayList.add(iUceJNIListener);
                        }
                    } else {
                        ArrayList arrayList2 = new ArrayList();
                        arrayList2.add(iUceJNIListener);
                        this.mListenersMap.put(Integer.valueOf(i), arrayList2);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        @Override // com.android.imsstack.jni.JniImsListener
        public void onMessage(Parcel parcel) {
            byte[] bArrMarshall = parcel.marshall();
            Parcel parcelObtain = Parcel.obtain();
            int i = parcel.readInt();
            synchronized (this.mListenersMap) {
                try {
                    if (this.mListenersMap.containsKey(Integer.valueOf(i))) {
                        UceJNIMessageHandlerFunc uceJNIMessageHandlerFunc = (UceJNIMessageHandlerFunc) this.mMessageHandler.get(Integer.valueOf(i));
                        if (uceJNIMessageHandlerFunc == null) {
                            ImsLog.i("message can not be handled.");
                            return;
                        }
                        uceJNIMessageHandlerFunc.onMessage(i, bArrMarshall, parcelObtain);
                    } else {
                        ImsLog.i("do not contain this msg type : " + i);
                    }
                    ImsLog.i("nMsgType : " + i);
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }
}
