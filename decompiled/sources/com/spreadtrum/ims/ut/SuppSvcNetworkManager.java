package com.spreadtrum.ims.ut;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.UserHandle;
import android.provider.Settings;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SuppSvcNetworkManager {
    private static final int EVENT_DATA_PHONE_SWITCH_DONE = 6;
    private static final int EVENT_DELAY_RELEASE_SS = 3;
    private static final int EVENT_RESUME_SWITCH_DATA_TIMEOUT = 5;
    private static final int EVENT_SEND_SS_REQUST = 1;
    private static final int EVENT_SS_RESPONSE = 2;
    private static final int EVENT_SWITCH_DATA_TIMEOUT = 4;
    private static final int RELEASE_SS_DELAY_MILLIS = 3000;
    private static final int SWITCH_DATA_TIMEOUT_MILLIS = 30000;
    private static final String TAG = "SuppSvcNetworkManager";
    private final Context mContext;
    private Handler mHandler;
    private SubscriptionManager mSubscriptionManager;
    private TelephonyManager mTm;
    private int INVALID_SUB_ID = -1;
    private List<Message> mPendingMessages = new ArrayList();
    private Object mLock = new Object();
    private volatile Object mSSWork = null;
    private LinkedBlockingQueue<NeedRequestInfo> mRequestBuffer = new LinkedBlockingQueue<>();
    private final TelephonyCallback mTelephonyCallback = new SuppSvcNetworkManagerTelephonyCallback();
    private int mSubIdForSS = this.INVALID_SUB_ID;

    public SuppSvcNetworkManager(Context context) {
        this.mTm = null;
        this.mContext = context;
        this.mTm = (TelephonyManager) this.mContext.getSystemService("phone");
        this.mSubscriptionManager = SubscriptionManager.from(this.mContext);
    }

    public final void startRegisterTelephonyCallback() {
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        Looper looper = thread.getLooper();
        this.mHandler = new DcHandler(looper);
        if (this.mTm != null) {
            this.mTm.registerTelephonyCallback(new HandlerExecutor(this.mHandler), this.mTelephonyCallback);
        }
    }

    private class SuppSvcNetworkManagerTelephonyCallback extends TelephonyCallback implements TelephonyCallback.ActiveDataSubscriptionIdListener {
        private SuppSvcNetworkManagerTelephonyCallback() {
        }

        @Override // android.telephony.TelephonyCallback.ActiveDataSubscriptionIdListener
        public void onActiveDataSubscriptionIdChanged(int subId) {
            Log.i(SuppSvcNetworkManager.TAG, " onActiveDataSubscriptionIdChanged : subId:" + subId + " mSubIdForSS :" + SuppSvcNetworkManager.this.mSubIdForSS);
            if (SuppSvcNetworkManager.this.mHandler == null) {
                Log.w(SuppSvcNetworkManager.TAG, "onActiveDataSubscriptionIdChanged handler is null");
            } else {
                SuppSvcNetworkManager.this.mHandler.sendMessage(SuppSvcNetworkManager.this.mHandler.obtainMessage(6, Integer.valueOf(subId)));
            }
        }
    }

    private class NeedRequestInfo {
        Message message;
        final int subId;

        public NeedRequestInfo(int subId, Message message) {
            this.subId = subId;
            this.message = message;
        }
    }

    class DcHandler extends Handler {
        private boolean paused;

        DcHandler(Looper looper) {
            super(looper);
            this.paused = false;
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.d(SuppSvcNetworkManager.TAG, "DcHandler msg = " + msg.what + " mSSWork: " + SuppSvcNetworkManager.this.mSSWork);
            switch (msg.what) {
                case 1:
                    NeedRequestInfo requestInfo = (NeedRequestInfo) msg.obj;
                    if (this.paused || hasMessages(5)) {
                        Log.i(SuppSvcNetworkManager.TAG, "DcHandler SS request ongoing, add subId " + requestInfo.subId + " into the queue ");
                        SuppSvcNetworkManager.this.mRequestBuffer.add(requestInfo);
                    } else {
                        SuppSvcNetworkManager.this.requestNetwork(requestInfo.subId, requestInfo.message);
                        this.paused = true;
                    }
                    break;
                case 2:
                    SuppSvcNetworkManager.this.releaseNetworkRequest(msg.arg1);
                    this.paused = false;
                    processPendingRequest();
                    break;
                case 3:
                    if (SuppSvcNetworkManager.this.mSSWork != null) {
                        SuppSvcNetworkManager.this.mSSWork = null;
                        SuppSvcNetworkManager.this.resumeDataSim();
                    }
                    break;
                case 4:
                    if (SuppSvcNetworkManager.this.mSSWork != null) {
                        SuppSvcNetworkManager.this.clearPendingMessages();
                    }
                    break;
                case 5:
                    if (SuppSvcNetworkManager.this.mSSWork == null) {
                        processPendingRequest();
                    }
                    break;
                case 6:
                    int subId = ((Integer) msg.obj).intValue();
                    handleSwitchDataDone(subId);
                    break;
            }
        }

        private void handleSwitchDataDone(int subId) {
            Log.i(SuppSvcNetworkManager.TAG, " handleSwitchDataDone : subId:" + subId + " mSubIdForSS :" + SuppSvcNetworkManager.this.mSubIdForSS + " ,mSSWork = " + SuppSvcNetworkManager.this.mSSWork);
            if (SuppSvcNetworkManager.this.mSubIdForSS != subId) {
                if (SuppSvcNetworkManager.this.mSSWork == null && hasMessages(5)) {
                    SuppSvcNetworkManager.this.mHandler.removeMessages(5);
                    processPendingRequest();
                    return;
                }
                return;
            }
            if (SuppSvcNetworkManager.this.mSSWork != null) {
                if (SuppSvcNetworkManager.this.mHandler.hasMessages(4)) {
                    SuppSvcNetworkManager.this.mHandler.removeMessages(4);
                }
                SuppSvcNetworkManager.this.clearPendingMessages();
            }
        }

        private void processPendingRequest() {
            NeedRequestInfo request;
            if (!SuppSvcNetworkManager.this.mRequestBuffer.isEmpty() && (request = (NeedRequestInfo) SuppSvcNetworkManager.this.mRequestBuffer.poll()) != null) {
                Log.i(SuppSvcNetworkManager.TAG, "processPendingRequest remove queue for  subId " + request.subId);
                Message pendingRequest = obtainMessage(1, request);
                sendMessage(pendingRequest);
            }
        }
    }

    public void requestNetwork(int subId, Message result) {
        Log.d(TAG, "requestNetwork ");
        if (this.mHandler.hasMessages(3)) {
            this.mHandler.removeMessages(3);
        }
        if (!shouldSwitchData(subId)) {
            Log.d(TAG, "requestNetwork : should not switch data");
            sendRequestNetworkResult(result);
            return;
        }
        this.mPendingMessages.add(result);
        synchronized (this.mLock) {
            if (this.mSSWork == null) {
                this.mSSWork = new Object();
                Log.d(TAG, "requestNetwork, create mSSWork : " + this.mSSWork);
                this.mSubIdForSS = subId;
                updateSettingAndBroadcast(subId);
                this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(4), 30000L);
            }
        }
    }

    private boolean shouldSwitchData(int subId) {
        Log.d(TAG, " shouldSwitchData subId: " + subId);
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            Log.d(TAG, "the current subId is inValid");
            return false;
        }
        boolean airplaneModeOn = Settings.Global.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) == 1;
        if (airplaneModeOn) {
            Log.d(TAG, "airplane mode is on");
            return false;
        }
        TelephonyManager telephonyManager = this.mTm.createForSubscriptionId(subId);
        ServiceState ss = telephonyManager.getServiceStateForSubscriber(subId);
        if (ss == null || !isServiceStateInService(ss)) {
            Log.d(TAG, "ServiceState is null or not in service!");
            return false;
        }
        int activeSimCount = SubscriptionManager.from(this.mContext).getActiveSubscriptionInfoCount();
        Log.d(TAG, "shouldSwitchData  activeSimCount : " + activeSimCount);
        if (activeSimCount <= 1) {
            return false;
        }
        if (!shouldSwitchDataForEveluateCallState(subId)) {
            Log.d(TAG, "other phone is calling or current call is turn on auto switch");
            return false;
        }
        if (this.mSubscriptionManager.getPreferredDataSubscriptionId() == subId) {
            Log.d(TAG, "the current subId for ss is prefer data!");
            return false;
        }
        int defaultDataSubId = getDefaultDataSubId();
        if (defaultDataSubId == -1 || defaultDataSubId == subId) {
            return false;
        }
        if (this.mSSWork != null) {
            if (this.mSubIdForSS == subId) {
                Log.d(TAG, "the mSubIdForSS is same as subId");
                return false;
            }
            Log.d(TAG, "need reset the current DDS");
            this.mSSWork = null;
            this.mSubIdForSS = this.INVALID_SUB_ID;
        }
        Log.d(TAG, "the mSubIdForSS is not the subId");
        return true;
    }

    private boolean isServiceStateInService(ServiceState ss) {
        int dataRegState = ss.getDataRegState();
        int voiceRegState = ss.getState();
        return voiceRegState == 0 || dataRegState == 0;
    }

    private boolean shouldSwitchDataForEveluateCallState(int subId) {
        int phoneCount = this.mTm.getActiveModemCount();
        int phoneId = SubscriptionManager.getPhoneId(subId);
        if (phoneId == -1) {
            return false;
        }
        TelephonyManager telephonyManager = this.mTm.createForSubscriptionId(subId);
        for (int i = 0; i < phoneCount; i++) {
            if (this.mTm.getCallState(getSubIdBySlotId(i)) != 0 && (i != phoneId || telephonyManager.isMobileDataPolicyEnabled(3))) {
                return false;
            }
        }
        return true;
    }

    private void broadcastDefaultDataSubIdChanged(Context context, int subId) {
        Intent intent = new Intent("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED");
        intent.addFlags(553648128);
        intent.putExtra("subscription", subId);
        context.sendBroadcastAsUser(intent, UserHandle.ALL);
        Log.d(TAG, "broadcastDefaultDataSubIdChanged subId = " + subId);
    }

    public void releaseNetworkRequest(int subId) {
        Log.d(TAG, "releaseNetworkRequest mSSWork: " + this.mSSWork);
        if (this.mSSWork != null) {
            if (this.mHandler.hasMessages(3)) {
                this.mHandler.removeMessages(3);
            }
            this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(3), 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resumeDataSim() {
        int simDataSubId = SubscriptionManager.getDefaultDataSubscriptionId();
        Log.d(TAG, "resumeDataSim mSubIdForSS = " + this.mSubIdForSS + ", simDataSubId = " + simDataSubId);
        if (simDataSubId != this.mSubIdForSS) {
            updateSettingAndBroadcast(simDataSubId);
            this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(5), 30000L);
        }
        this.mSubIdForSS = this.INVALID_SUB_ID;
    }

    private void sendRequestNetworkResult(Message msg) {
        if (msg == null) {
            return;
        }
        AsyncResult.forMessage(msg);
        msg.sendToTarget();
    }

    private void updateSettingAndBroadcast(int subid) {
        Settings.Global.putInt(this.mContext.getContentResolver(), "multi_sim_data_call", subid);
        broadcastDefaultDataSubIdChanged(this.mContext, subid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearPendingMessages() {
        Iterator<Message> it = this.mPendingMessages.iterator();
        while (it.hasNext()) {
            Message msg = it.next();
            sendRequestNetworkResult(msg);
            it.remove();
        }
    }

    public void addSuppServiceRequest(int subId, Message result) {
        if (this.mHandler != null) {
            NeedRequestInfo requestInfo = new NeedRequestInfo(subId, result);
            Message msg = this.mHandler.obtainMessage(1, requestInfo);
            msg.sendToTarget();
        }
    }

    public void removeSuppServiceRequest(int subId) {
        if (this.mHandler != null) {
            Message msg = this.mHandler.obtainMessage(2, subId, -1);
            msg.sendToTarget();
        }
    }

    private int getDefaultDataSubId() {
        int subId = Settings.Global.getInt(this.mContext.getContentResolver(), "multi_sim_data_call", -1);
        Log.d(TAG, "[getDefaultDataSubId] subId = " + subId);
        return subId;
    }

    public int getSubIdBySlotId(int slotId) {
        int[] subIds = SubscriptionManager.getSubId(slotId);
        if (subIds == null || subIds.length < 1) {
            return -1;
        }
        int subId = subIds[0];
        return subId;
    }
}
