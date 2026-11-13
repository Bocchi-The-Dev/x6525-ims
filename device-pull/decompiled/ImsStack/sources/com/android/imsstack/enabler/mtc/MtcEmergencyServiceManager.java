package com.android.imsstack.enabler.mtc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.text.TextUtils;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MtcEmergencyServiceManager {
    private MtcCall mCall;
    private final ICallStateTracker mCallStateTracker;
    private final IBaseContext mContext;
    private ECallStateListener mECallStateListener;
    private int mEmergencyType;
    private BroadcastReceiver mIntentReceiver;
    private boolean mIsStopEmergencyServiceRequired;
    private MessageHandler mMessageHandler;
    private MtcJniProxy mMtcJniProxy;
    private long mNativeObject;

    private int convertEmergencyRoutingToServiceType(int i) {
        return i != 2 ? 2 : 1;
    }

    public MtcEmergencyServiceManager(IBaseContext iBaseContext, ICallStateTracker iCallStateTracker) {
        this.mMessageHandler = null;
        this.mCall = null;
        this.mNativeObject = 0L;
        this.mECallStateListener = null;
        this.mIntentReceiver = new BroadcastReceiver(this) { // from class: com.android.imsstack.enabler.mtc.MtcEmergencyServiceManager.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.telephony.action.NETWORK_COUNTRY_CHANGED".equals(intent.getAction())) {
                    String stringExtra = intent.getStringExtra("android.telephony.extra.NETWORK_COUNTRY");
                    int intExtra = intent.getIntExtra("phone", -1);
                    MtcEmergencyServiceManager.log("ACTION_NETWORK_COUNTRY_CHANGED [" + intExtra + "] : " + stringExtra);
                    if (TextUtils.isEmpty(stringExtra)) {
                        return;
                    }
                    MtcEmergencyServiceManager.updatePersistentProperty("network_country_iso", stringExtra, intExtra);
                    MtcEmergencyServiceManager.updatePersistentProperty("overall_last_network_country_iso", stringExtra, 0);
                }
            }
        };
        this.mContext = iBaseContext;
        this.mCallStateTracker = iCallStateTracker;
        this.mMtcJniProxy = MtcJniProxy.getInstance();
    }

    public MtcEmergencyServiceManager(IBaseContext iBaseContext, ICallStateTracker iCallStateTracker, MtcJniProxy mtcJniProxy) {
        this.mMessageHandler = null;
        this.mCall = null;
        this.mNativeObject = 0L;
        this.mECallStateListener = null;
        this.mIntentReceiver = new BroadcastReceiver(this) { // from class: com.android.imsstack.enabler.mtc.MtcEmergencyServiceManager.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.telephony.action.NETWORK_COUNTRY_CHANGED".equals(intent.getAction())) {
                    String stringExtra = intent.getStringExtra("android.telephony.extra.NETWORK_COUNTRY");
                    int intExtra = intent.getIntExtra("phone", -1);
                    MtcEmergencyServiceManager.log("ACTION_NETWORK_COUNTRY_CHANGED [" + intExtra + "] : " + stringExtra);
                    if (TextUtils.isEmpty(stringExtra)) {
                        return;
                    }
                    MtcEmergencyServiceManager.updatePersistentProperty("network_country_iso", stringExtra, intExtra);
                    MtcEmergencyServiceManager.updatePersistentProperty("overall_last_network_country_iso", stringExtra, 0);
                }
            }
        };
        this.mContext = iBaseContext;
        this.mCallStateTracker = iCallStateTracker;
        this.mMtcJniProxy = mtcJniProxy;
    }

    public void init() {
        log("init");
        this.mMessageHandler = new MessageHandler(this.mContext.getCallLooper());
        this.mCall = null;
        this.mNativeObject = 0L;
        this.mECallStateListener = new ECallStateListener();
        AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this.mIntentReceiver, new IntentFilter("android.telephony.action.NETWORK_COUNTRY_CHANGED"));
    }

    public void clear() {
        log("clear");
        this.mMessageHandler = null;
        this.mCall = null;
        this.mNativeObject = 0L;
        this.mCallStateTracker.removeListener(this.mECallStateListener);
        AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this.mIntentReceiver);
    }

    public void setNativeObject(long j) {
        this.mNativeObject = j;
    }

    public void setCall(MtcCall mtcCall) {
        log("setCall");
        this.mCall = mtcCall;
    }

    public String getNetworkCountryIso() {
        String networkCountryIso;
        String str = ImsPrivateProperties.Persistent.get("network_country_iso", this.mContext.getPhoneId());
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mContext.getSlotId());
        if (telephonyInterface == null) {
            networkCountryIso = "";
        } else {
            networkCountryIso = telephonyInterface.getNetworkCountryIso();
        }
        if (!TextUtils.isEmpty(networkCountryIso)) {
            if (!networkCountryIso.equals(str)) {
                updatePersistentProperty("network_country_iso", networkCountryIso, this.mContext.getSlotId());
            }
            log("Country ISO from telephony : ".concat(networkCountryIso));
            return networkCountryIso;
        }
        if (!TextUtils.isEmpty(str)) {
            log("Country ISO from KEY_NETWORK_COUNTRY_ISO : " + str);
            return str;
        }
        String str2 = ImsPrivateProperties.Persistent.get("overall_last_network_country_iso", 0);
        if (!TextUtils.isEmpty(str2)) {
            log("Country ISO from KEY_OVERALL_LAST_NETWORK_COUNTRY_ISO : " + str2);
            return str2;
        }
        log("No valid country ISO");
        return "";
    }

    public void openEmergencyService(int i, IServiceStateTracker iServiceStateTracker) {
        this.mEmergencyType = i == 2 ? 2 : 1;
        if (this.mCall.getCallExtraBoolean("wifi_e_call", false) && !CallFeature.isWiFiEmcOverEmergencyPdn(this.mContext.getSlotId())) {
            i = 2;
        }
        log("openEmergencyService :: emergencyRouting=" + i);
        if (iServiceStateTracker.isServiceRegistered(4)) {
            onEsOpened(i == 2 ? 1 : 2, true);
            return;
        }
        this.mCallStateTracker.addListener(this.mECallStateListener);
        this.mIsStopEmergencyServiceRequired = true;
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1007);
        parcelObtain.writeInt(convertEmergencyRoutingToServiceType(i));
        sendRequest(parcelObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopEmergencyService() {
        log("stopEmergencyService");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1008);
        sendRequest(parcelObtain);
    }

    public void onEmergencyServiceStateChanged(int i, int i2, int i3) {
        logi("onEmergencyServiceStateChanged :: state=" + i + ", reason=" + i2 + ", serviceType=" + i3);
        if (i == 0) {
            onEsIdle();
            return;
        }
        if (i == 1) {
            onEsOpening();
        } else if (i == 2) {
            onEsOpened(i3, false);
        } else {
            if (i != 3) {
                return;
            }
            onEsUnavailable();
        }
    }

    private void onEsIdle() {
        log("onEsIdle");
        this.mIsStopEmergencyServiceRequired = false;
    }

    private void onEsOpening() {
        log("onEsOpening");
    }

    private void onEsOpened(int i, boolean z) {
        log("onEsOpened :: serviceType=" + i + ", usingAlreadyOpenedEmergencyService=" + z);
        this.mIsStopEmergencyServiceRequired = false;
        MtcCall mtcCall = this.mCall;
        if (mtcCall == null) {
            return;
        }
        mtcCall.createNativeCallObject();
        this.mCall.open(i, this.mEmergencyType, false, false, z);
    }

    private void onEsUnavailable() {
        log("onEsUnavailable");
        this.mIsStopEmergencyServiceRequired = false;
    }

    private void sendRequest(Parcel parcel) {
        Message.obtain(this.mMessageHandler, 101, parcel).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long getNativeObject() {
        return this.mNativeObject;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseCall() {
        this.mCall = null;
        this.mCallStateTracker.removeListener(this.mECallStateListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updatePersistentProperty(String str, String str2, int i) {
        ImsPrivateProperties.Persistent.set(str, str2, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class MessageHandler extends Handler {
        public MessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 101) {
                return;
            }
            MtcEmergencyServiceManager.log("MtcEmergencyServiceManager :: sendRequest");
            MtcEmergencyServiceManager.this.mMtcJniProxy.sendDataToNative(MtcEmergencyServiceManager.this.getNativeObject(), (Parcel) message.obj);
        }
    }

    class ECallStateListener extends CallStateListener {
        ECallStateListener() {
        }

        @Override // com.android.imsstack.enabler.mtc.CallStateListener
        public void onCallDestroyed(Call call) {
            if (MtcEmergencyServiceManager.this.mCall != call) {
                return;
            }
            MtcEmergencyServiceManager.this.mContext.getServiceStateTracker().handleEmergencyCallDestroyed();
            MtcEmergencyServiceManager.this.releaseCall();
            if (MtcEmergencyServiceManager.this.mIsStopEmergencyServiceRequired) {
                MtcEmergencyServiceManager.this.mIsStopEmergencyServiceRequired = false;
                MtcEmergencyServiceManager.this.stopEmergencyService();
            }
        }
    }

    BroadcastReceiver getBroadcastReceiver() {
        return this.mIntentReceiver;
    }
}
