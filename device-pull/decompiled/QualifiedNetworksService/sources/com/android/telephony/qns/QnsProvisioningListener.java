package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.SubscriptionManager;
import android.telephony.ims.ProvisioningManager;
import android.text.TextUtils;
import android.util.Log;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
class QnsProvisioningListener {
    private final Context mContext;
    private boolean mIsProvisioningCallbackRegistered;
    private final String mLogTag;
    private final QnsProvisioningInfo mProvisioningInfo;
    private ProvisioningManager mProvisioningManager;
    private final QnsImsManager mQnsImsManager;
    private final QnsProvisioningCallback mQnsProvisioningCallback;
    QnsProvisioningHandler mQnsProvisioningHandler;
    private final QnsRegistrantList mRegistrantList;
    private final int mSlotIndex;

    QnsProvisioningListener(Context context, QnsImsManager qnsImsManager, int i) {
        this.mSlotIndex = i;
        String str = QnsProvisioningListener.class.getSimpleName() + "_" + i;
        this.mLogTag = str;
        this.mContext = context;
        this.mQnsImsManager = qnsImsManager;
        this.mProvisioningInfo = new QnsProvisioningInfo();
        this.mQnsProvisioningCallback = new QnsProvisioningCallback();
        this.mIsProvisioningCallbackRegistered = false;
        this.mRegistrantList = new QnsRegistrantList();
        HandlerThread handlerThread = new HandlerThread(str);
        handlerThread.start();
        this.mQnsProvisioningHandler = new QnsProvisioningHandler(handlerThread.getLooper());
        registerProvisioningCallback();
        qnsImsManager.registerImsStateChanged(this.mQnsProvisioningHandler, 11005);
    }

    void close() {
        this.mQnsImsManager.unregisterImsStateChanged(this.mQnsProvisioningHandler);
        this.mRegistrantList.removeAll();
        this.mProvisioningInfo.clear();
        unregisterProvisioningCallback();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerProvisioningCallback() {
        if (this.mIsProvisioningCallbackRegistered) {
            log("registerProvisioningCallback: already registered.");
            return;
        }
        int subId = QnsUtils.getSubId(this.mContext, this.mSlotIndex);
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            log("registerProvisioningCallback failed Invalid Subscription Id");
            return;
        }
        log("on registering provisioning callback");
        try {
            if (this.mQnsImsManager.getImsServiceState() != 2) {
                throw new Exception();
            }
            if (this.mProvisioningManager == null) {
                this.mProvisioningManager = ProvisioningManager.createForSubscriptionId(subId);
            }
            this.mProvisioningManager.registerProvisioningChangedCallback(this.mContext.getMainExecutor(), this.mQnsProvisioningCallback);
            this.mIsProvisioningCallbackRegistered = true;
            log("registered provisioning callback");
            this.mQnsProvisioningHandler.sendProvisioningCallbackRegistered();
        } catch (Exception e) {
            loge("registerProvisioningCallback error: " + e);
            unregisterProvisioningCallback();
            if (this.mIsProvisioningCallbackRegistered) {
                return;
            }
            this.mQnsProvisioningHandler.sendRegisterProvisioningCallback();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterProvisioningCallback() {
        log("unregisterProvisioningCallback");
        ProvisioningManager provisioningManager = this.mProvisioningManager;
        if (provisioningManager != null) {
            try {
                provisioningManager.unregisterProvisioningChangedCallback(this.mQnsProvisioningCallback);
            } catch (Exception e) {
                loge("unregisterProvisioningCallback error:" + e);
            }
        }
        if (this.mIsProvisioningCallbackRegistered) {
            this.mIsProvisioningCallbackRegistered = false;
        }
        if (this.mProvisioningManager != null) {
            this.mProvisioningManager = null;
        }
    }

    void registerProvisioningItemInfoChanged(Handler handler, int i, Object obj, boolean z) {
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i, obj);
            this.mRegistrantList.add(qnsRegistrant);
            if (z) {
                qnsRegistrant.notifyRegistrant(new QnsAsyncResult(null, new QnsProvisioningInfo(this.mProvisioningInfo), null));
            }
        }
    }

    void unregisterProvisioningItemInfoChanged(Handler handler) {
        if (handler != null) {
            this.mRegistrantList.remove(handler);
        }
    }

    boolean getLastProvisioningWfcRoamingEnabledInfo() {
        try {
            return this.mProvisioningInfo.getIntegerItem(26).intValue() != 0;
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyProvisioningItemInfoChanged(QnsProvisioningInfo qnsProvisioningInfo) {
        log("notify ProvisioningItemInfo:" + qnsProvisioningInfo);
        this.mRegistrantList.notifyRegistrants(new QnsAsyncResult(null, qnsProvisioningInfo, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadDefaultItems() {
        synchronized (this.mProvisioningInfo) {
            try {
                loadIntegerItem(10);
                loadIntegerItem(26);
                loadIntegerItem(27);
                loadIntegerItem(28);
                loadIntegerItem(56);
                loadIntegerItem(57);
                loadIntegerItem(58);
                loadIntegerItem(59);
                loadIntegerItem(60);
                loadIntegerItem(61);
                loadIntegerItem(62);
                loadIntegerItem(63);
                loadIntegerItem(64);
                loadStringItem(67);
                if (this.mProvisioningInfo.isUpdated()) {
                    this.mQnsProvisioningHandler.sendNotifyProvisioningInfoChanged();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void loadIntegerItem(int i) {
        try {
            int provisioningIntValue = this.mProvisioningManager.getProvisioningIntValue(i);
            log("loadIntegerItem item:" + i + " value:" + provisioningIntValue);
            this.mProvisioningInfo.setIntegerItem(i, provisioningIntValue);
        } catch (Exception e) {
            loge("got exception e:" + e);
        }
    }

    private void loadStringItem(int i) {
        try {
            String provisioningStringValue = this.mProvisioningManager.getProvisioningStringValue(i);
            log("loadStringItem item:" + i + " value:" + provisioningStringValue);
            this.mProvisioningInfo.setStringItem(i, provisioningStringValue);
        } catch (Exception e) {
            loge("got exception e:" + e);
        }
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    protected void loge(String str) {
        Log.e(this.mLogTag, str);
    }

    class QnsProvisioningInfo {
        private final ConcurrentHashMap mIntegerItems;
        private final ConcurrentHashMap mStringItems;
        private boolean mUpdated;

        private boolean isValueZeroValidItem(int i) {
            switch (i) {
                case 56:
                case 57:
                case 58:
                case 59:
                case 60:
                case 61:
                case 62:
                case 63:
                case 64:
                    return false;
                default:
                    return true;
            }
        }

        QnsProvisioningInfo() {
            this.mIntegerItems = new ConcurrentHashMap();
            this.mStringItems = new ConcurrentHashMap();
            this.mUpdated = false;
        }

        QnsProvisioningInfo(QnsProvisioningInfo qnsProvisioningInfo) {
            ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
            this.mIntegerItems = concurrentHashMap;
            ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
            this.mStringItems = concurrentHashMap2;
            concurrentHashMap.putAll(qnsProvisioningInfo.mIntegerItems);
            concurrentHashMap2.putAll(qnsProvisioningInfo.mStringItems);
            this.mUpdated = qnsProvisioningInfo.mUpdated;
        }

        public String toString() {
            return "QnsProvisioningInfo{mIntegerItems=" + this.mIntegerItems + ", mStringItems=" + this.mStringItems + ", mUpdated=" + this.mUpdated + '}';
        }

        boolean hasItem(int i) {
            return (this.mIntegerItems.get(Integer.valueOf(i)) == null && this.mStringItems.get(Integer.valueOf(i)) == null) ? false : true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIntegerItem(int i, int i2) {
            if (i2 == -1 || (!isValueZeroValidItem(i) && i2 == 0)) {
                if (this.mIntegerItems.remove(Integer.valueOf(i)) != null) {
                    markUpdated(true);
                }
            } else if (getIntegerItem(i) == null || getIntegerItem(i).intValue() != i2) {
                this.mIntegerItems.put(Integer.valueOf(i), Integer.valueOf(i2));
                markUpdated(true);
            }
        }

        Integer getIntegerItem(int i) {
            return (Integer) this.mIntegerItems.get(Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStringItem(int i, String str) {
            if ("STRING_QUERY_RESULT_ERROR_GENERIC".equals(str) || "STRING_QUERY_RESULT_ERROR_NOT_READY".equals(str)) {
                if (this.mStringItems.remove(Integer.valueOf(i)) != null) {
                    markUpdated(true);
                }
            } else {
                if (TextUtils.equals(str, getStringItem(i))) {
                    return;
                }
                this.mStringItems.put(Integer.valueOf(i), str);
                markUpdated(true);
            }
        }

        String getStringItem(int i) {
            return (String) this.mStringItems.get(Integer.valueOf(i));
        }

        void clear() {
            this.mIntegerItems.clear();
            this.mStringItems.clear();
            markUpdated(false);
        }

        void markUpdated(boolean z) {
            this.mUpdated = z;
        }

        boolean isUpdated() {
            return this.mUpdated;
        }

        boolean equalsIntegerItem(QnsProvisioningInfo qnsProvisioningInfo, int i) {
            Integer integerItem = getIntegerItem(i);
            Integer integerItem2 = qnsProvisioningInfo.getIntegerItem(i);
            if (integerItem == null && integerItem2 == null) {
                return true;
            }
            return (integerItem == null || integerItem2 == null || integerItem.intValue() != integerItem2.intValue()) ? false : true;
        }
    }

    class QnsProvisioningCallback extends ProvisioningManager.Callback {
        QnsProvisioningCallback() {
        }

        public void onProvisioningIntChanged(int i, int i2) {
            synchronized (QnsProvisioningListener.this.mProvisioningInfo) {
                try {
                    QnsProvisioningListener.this.mProvisioningInfo.setIntegerItem(i, i2);
                    if (QnsProvisioningListener.this.mProvisioningInfo.isUpdated()) {
                        QnsProvisioningListener.this.mQnsProvisioningHandler.sendNotifyProvisioningInfoChanged();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        public void onProvisioningStringChanged(int i, String str) {
            synchronized (QnsProvisioningListener.this.mProvisioningInfo) {
                try {
                    QnsProvisioningListener.this.mProvisioningInfo.setStringItem(i, str);
                    if (QnsProvisioningListener.this.mProvisioningInfo.isUpdated()) {
                        QnsProvisioningListener.this.mQnsProvisioningHandler.sendNotifyProvisioningInfoChanged();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    class QnsProvisioningHandler extends Handler {
        private int mRetryRegisterProvisioningCallbackCount;

        QnsProvisioningHandler(Looper looper) {
            super(looper);
            this.mRetryRegisterProvisioningCallbackCount = 10;
        }

        void resetRetryRegisterProvisioningCallbackCount() {
            this.mRetryRegisterProvisioningCallbackCount = 10;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            QnsProvisioningListener.this.log("message what:" + message.what);
            QnsAsyncResult qnsAsyncResult = (QnsAsyncResult) message.obj;
            switch (message.what) {
                case 11001:
                    QnsProvisioningListener.this.registerProvisioningCallback();
                    return;
                case 11002:
                default:
                    return;
                case 11003:
                    QnsProvisioningListener.this.loadDefaultItems();
                    return;
                case 11004:
                    synchronized (QnsProvisioningListener.this.mProvisioningInfo) {
                        try {
                            if (QnsProvisioningListener.this.mProvisioningInfo.isUpdated()) {
                                QnsProvisioningListener qnsProvisioningListener = QnsProvisioningListener.this;
                                qnsProvisioningListener.notifyProvisioningItemInfoChanged(new QnsProvisioningInfo(qnsProvisioningListener.mProvisioningInfo));
                                QnsProvisioningListener.this.mProvisioningInfo.markUpdated(false);
                            }
                        } catch (Throwable th) {
                            throw th;
                        }
                        break;
                    }
                    return;
                case 11005:
                    if (qnsAsyncResult != null) {
                        boolean zIsImsAvailable = ((QnsImsManager.ImsState) qnsAsyncResult.mResult).isImsAvailable();
                        QnsProvisioningListener qnsProvisioningListener2 = QnsProvisioningListener.this;
                        if (zIsImsAvailable) {
                            qnsProvisioningListener2.log("ImsState is changed to available");
                            QnsProvisioningListener.this.unregisterProvisioningCallback();
                            resetRetryRegisterProvisioningCallbackCount();
                            QnsProvisioningListener.this.registerProvisioningCallback();
                            return;
                        }
                        qnsProvisioningListener2.log("ImsState is changed to unavailable");
                        QnsProvisioningListener.this.clearLastProvisioningInfo();
                        return;
                    }
                    return;
            }
        }

        void sendRegisterProvisioningCallback() {
            int i = this.mRetryRegisterProvisioningCallbackCount - 1;
            this.mRetryRegisterProvisioningCallbackCount = i;
            if (i > 0) {
                removeMessages(11001);
                sendMessageDelayed(obtainMessage(11001), 2000L);
            }
        }

        void sendProvisioningCallbackRegistered() {
            removeMessages(11001);
            resetRetryRegisterProvisioningCallbackCount();
            sendMessage(obtainMessage(11003));
        }

        void sendNotifyProvisioningInfoChanged() {
            removeMessages(11004);
            sendMessageDelayed(obtainMessage(11004), 100L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearLastProvisioningInfo() {
        synchronized (this.mProvisioningInfo) {
            this.mProvisioningInfo.clear();
        }
    }
}
