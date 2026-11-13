package com.android.telephony.qns.wfc;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.ims.ImsException;
import android.telephony.ims.ImsMmTelManager;
import android.telephony.ims.ImsReasonInfo;
import android.util.Log;
import com.android.telephony.qns.R;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class WfcActivationHelper {
    static final int EVENT_FINISH_ATTEMPT = 2;
    static final int EVENT_PRE_START_ATTEMPT = 0;
    static final int EVENT_START_ATTEMPT = 1;
    static final int PRE_EPDG_CONNECTION_DELAY_MS = 1000;
    private final Executor mBackgroundExecutor;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private final ImsMmTelManager mImsMmTelManager;
    private final int mSubId;
    private final WfcCarrierConfigManager mWfcConfigManager;

    public WfcActivationHelper(Context context, int i) {
        this(context, i, (ConnectivityManager) context.getSystemService(ConnectivityManager.class), WfcUtils.getImsMmTelManager(i), new WfcCarrierConfigManager(context.getApplicationContext(), i), AsyncTask.THREAD_POOL_EXECUTOR);
    }

    WfcActivationHelper(Context context, int i, ConnectivityManager connectivityManager, ImsMmTelManager imsMmTelManager, WfcCarrierConfigManager wfcCarrierConfigManager, Executor executor) {
        this.mContext = context;
        this.mSubId = i;
        this.mConnectivityManager = connectivityManager;
        this.mImsMmTelManager = imsMmTelManager;
        this.mWfcConfigManager = wfcCarrierConfigManager;
        this.mBackgroundExecutor = executor;
        wfcCarrierConfigManager.loadConfigurations();
    }

    public void checkWiFi(Message message) {
        message.arg1 = !checkWiFiAvailability() ? 1 : 0;
        message.sendToTarget();
    }

    private boolean checkWiFiAvailability() {
        NetworkInfo activeNetworkInfo = this.mConnectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected() && activeNetworkInfo.getType() == EVENT_START_ATTEMPT;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyQnsServiceToSetWfcMode(int i) {
        String string = this.mContext.getResources().getString(R.string.qns_package);
        Intent intent = new Intent("com.android.qns.wfcactivation.TRY_WFC_CONNECTION");
        intent.putExtra("SUB_ID", this.mSubId);
        intent.putExtra("TRY_STATUS", i);
        intent.setPackage(string);
        Log.d("QNS-WfcActivationActivity", "notify QNS: subId =" + this.mSubId + ", status =" + i);
        this.mContext.sendBroadcast(intent);
    }

    class EpdgConnectHandler extends Handler {
        final ImsCallback imsCallback;
        boolean imsCallbackRegistered;
        final Message result;
        boolean waitingForResult;

        EpdgConnectHandler(Looper looper, Message message) {
            super(looper);
            this.imsCallback = new ImsCallback(this);
            this.result = message;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                this.waitingForResult = false;
                registerImsRegistrationCallback();
                sendMessageDelayed(obtainMessage(WfcActivationHelper.EVENT_START_ATTEMPT, message.arg1, WfcActivationHelper.EVENT_PRE_START_ATTEMPT), message.arg2);
                return;
            }
            if (i == WfcActivationHelper.EVENT_START_ATTEMPT) {
                Log.d("QNS-WfcActivationActivity", "Try to setup ePDG connection over WiFi");
                this.waitingForResult = true;
                WfcActivationHelper.this.mBackgroundExecutor.execute(new Runnable() { // from class: com.android.telephony.qns.wfc.WfcActivationHelper$EpdgConnectHandler$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$handleMessage$0();
                    }
                });
                Log.d("QNS-WfcActivationActivity", "Will timeout after " + message.arg1 + " ms");
                sendEmptyMessageDelayed(4, (long) message.arg1);
                return;
            }
            if (i == WfcActivationHelper.EVENT_FINISH_ATTEMPT) {
                this.waitingForResult = false;
                removeMessages(4);
                unregisterImsRegistrationCallback();
                WfcActivationHelper.this.mBackgroundExecutor.execute(new Runnable() { // from class: com.android.telephony.qns.wfc.WfcActivationHelper$EpdgConnectHandler$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$handleMessage$2();
                    }
                });
                return;
            }
            if (i == 3) {
                this.result.arg1 = WfcActivationHelper.EVENT_PRE_START_ATTEMPT;
                sendEmptyMessage(WfcActivationHelper.EVENT_FINISH_ATTEMPT);
                return;
            }
            if (i == 4) {
                Log.d("QNS-WfcActivationActivity", "Timeout: IKEV2 Auth failure not received.");
                if (WfcActivationHelper.this.getTimeoutResult() == 0) {
                    sendEmptyMessage(3);
                    return;
                } else {
                    sendEmptyMessage(5);
                    return;
                }
            }
            if (i != 5) {
                return;
            }
            Log.d("QNS-WfcActivationActivity", "Turn off WFC");
            WfcActivationHelper.this.mBackgroundExecutor.execute(new Runnable() { // from class: com.android.telephony.qns.wfc.WfcActivationHelper$EpdgConnectHandler$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleMessage$1();
                }
            });
            this.result.arg1 = WfcActivationHelper.EVENT_START_ATTEMPT;
            sendEmptyMessage(WfcActivationHelper.EVENT_FINISH_ATTEMPT);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$handleMessage$0() {
            WfcActivationHelper.this.mImsMmTelManager.setVoWiFiNonPersistent(true, WfcActivationHelper.EVENT_FINISH_ATTEMPT);
            WfcActivationHelper.this.notifyQnsServiceToSetWfcMode(WfcActivationHelper.EVENT_START_ATTEMPT);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$handleMessage$1() {
            WfcActivationHelper.this.mImsMmTelManager.setVoWiFiNonPersistent(false, WfcActivationHelper.EVENT_START_ATTEMPT);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$handleMessage$2() {
            if (this.result.arg1 == 0) {
                Log.d("QNS-WfcActivationActivity", "Turn on WFC");
                WfcActivationHelper.this.mImsMmTelManager.setVoWiFiSettingEnabled(true);
            }
            WfcActivationHelper.this.notifyQnsServiceToSetWfcMode(WfcActivationHelper.EVENT_FINISH_ATTEMPT);
            this.result.sendToTarget();
        }

        private void registerImsRegistrationCallback() {
            try {
                Log.d("QNS-WfcActivationActivity", "registerImsRegistrationCallback");
                WfcActivationHelper.this.mImsMmTelManager.registerImsRegistrationCallback(new Executor() { // from class: com.android.telephony.qns.wfc.WfcActivationHelper$EpdgConnectHandler$$ExternalSyntheticLambda3
                    @Override // java.util.concurrent.Executor
                    public final void execute(Runnable runnable) {
                        this.f$0.post(runnable);
                    }
                }, this.imsCallback);
                this.imsCallbackRegistered = true;
            } catch (ImsException | RuntimeException e) {
                Log.e("QNS-WfcActivationActivity", "registerImsRegistrationCallback failed", e);
                this.imsCallbackRegistered = false;
            }
        }

        private void unregisterImsRegistrationCallback() {
            if (this.imsCallbackRegistered) {
                try {
                    Log.d("QNS-WfcActivationActivity", "unregisterImsRegistrationCallback");
                    WfcActivationHelper.this.mImsMmTelManager.unregisterImsRegistrationCallback(this.imsCallback);
                    this.imsCallbackRegistered = false;
                } catch (RuntimeException e) {
                    Log.e("QNS-WfcActivationActivity", "unregisterImsRegistrationCallback failed", e);
                }
            }
        }
    }

    public void tryEpdgConnectionOverWiFi(Message message, int i) {
        if (this.mImsMmTelManager == null) {
            Log.e("QNS-WfcActivationActivity", "ImsMmTelManager is null");
            message.arg1 = EVENT_START_ATTEMPT;
            message.sendToTarget();
            return;
        }
        new EpdgConnectHandler(message.getTarget().getLooper(), message).obtainMessage(EVENT_PRE_START_ATTEMPT, i, PRE_EPDG_CONNECTION_DELAY_MS).sendToTarget();
    }

    class ImsCallback extends ImsMmTelManager.RegistrationCallback {
        private final EpdgConnectHandler handler;

        ImsCallback(EpdgConnectHandler epdgConnectHandler) {
            this.handler = epdgConnectHandler;
        }

        public void onRegistered(int i) {
            if (this.handler.waitingForResult && i == WfcActivationHelper.EVENT_FINISH_ATTEMPT) {
                Log.d("QNS-WfcActivationActivity", "IMS connected on WLAN.");
                this.handler.sendEmptyMessage(3);
            }
        }

        public void onUnregistered(ImsReasonInfo imsReasonInfo) {
            if (this.handler.waitingForResult) {
                Log.d("QNS-WfcActivationActivity", "IMS disconnected: " + imsReasonInfo);
                boolean zIsIkev2AuthFailure = WfcActivationHelper.isIkev2AuthFailure(imsReasonInfo);
                EpdgConnectHandler epdgConnectHandler = this.handler;
                if (zIsIkev2AuthFailure) {
                    epdgConnectHandler.sendEmptyMessage(5);
                } else {
                    epdgConnectHandler.obtainMessage(6, imsReasonInfo.getCode(), imsReasonInfo.getExtraCode()).sendToTarget();
                }
            }
        }

        public void onTechnologyChangeFailed(int i, ImsReasonInfo imsReasonInfo) {
            if (this.handler.waitingForResult && i == WfcActivationHelper.EVENT_FINISH_ATTEMPT) {
                Log.d("QNS-WfcActivationActivity", "IMS registration failed on WLAN: " + imsReasonInfo);
                boolean zIsIkev2AuthFailure = WfcActivationHelper.isIkev2AuthFailure(imsReasonInfo);
                EpdgConnectHandler epdgConnectHandler = this.handler;
                if (zIsIkev2AuthFailure) {
                    epdgConnectHandler.sendEmptyMessage(5);
                } else {
                    epdgConnectHandler.obtainMessage(6, imsReasonInfo.getCode(), imsReasonInfo.getExtraCode()).sendToTarget();
                }
            }
        }
    }

    static boolean isIkev2AuthFailure(ImsReasonInfo imsReasonInfo) {
        return imsReasonInfo.getCode() == 1400 && imsReasonInfo.getExtraCode() == 1408;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTimeoutResult() {
        return this.mWfcConfigManager.isShowVowifiPortalAfterTimeout() ? 1 : 0;
    }

    public String getWebPortalUrl() {
        return this.mWfcConfigManager.getVowifiEntitlementServerUrl();
    }

    public int getVowifiRegistrationTimerForVowifiActivation() {
        return this.mWfcConfigManager.getVowifiRegistrationTimerForVowifiActivation();
    }

    public boolean supportJsCallbackForVowifiPortal() {
        return this.mWfcConfigManager.supportJsCallbackForVowifiPortal();
    }
}
