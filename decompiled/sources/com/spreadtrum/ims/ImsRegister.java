package com.spreadtrum.ims;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import com.android.internal.telephony.uicc.IccRefreshResponse;
import com.android.unisoc.telephony.RadioInteractor;
import com.spreadtrum.ims.datachannel.ImsDataChannel;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsRegister {
    private static final boolean DBG;
    private static final int DEFAULT_PHONE_ID = 0;
    private static final int EVENT_GET_RTT_ALLOWED = 210;
    private static final int EVENT_GET_VOLTE_ALLOWED_PLMN = 209;
    private static final int EVENT_INIT_ISIM_DONE = 204;
    private static final int EVENT_RADIO_CAPABILITY_CHANGED = 207;
    private static final int EVENT_RADIO_STATE_CHANGED = 203;
    private static final int EVENT_SIM_REFRESH = 208;
    static final String OEM_SPN_OVERRIDE_PATH = "telephony/spn-conf.xml";
    static final String PARTNER_SPN_OVERRIDE_PATH = "etc/spn-conf.xml";
    public static final String PROP_RTT_ALLOWED_BY_CP = "gsm.sys.sim.rtt.allowed";
    public static final String PROP_VOLTE_ALLOWED_PLMN = "gsm.sys.sim.volte.allowedplmn";
    private static final int SLOTTWO_PHONE_ID = 1;
    private static final String TAG = "ImsRegister";
    private ImsRadioInterface mCi;
    private Context mContext;
    private BaseHandler mHandler;
    private String mIccId = "";
    private ImsService mImsService;
    private boolean mInitISIMDone;
    private int mPhoneCount;
    private int mPhoneId;
    private boolean mSIMReady;
    private int mServiceId;
    public boolean mSimChanged;
    private TelephonyManager mTelephonyManager;

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    public ImsRegister(Context context, ImsService service, ImsRadioInterface ci, int serviceId) {
        this.mContext = context;
        this.mImsService = service;
        this.mCi = ci;
        this.mServiceId = serviceId;
        this.mTelephonyManager = ImsService.getTelephonyManager(serviceId, context);
        this.mPhoneId = serviceId - 1;
        this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        this.mHandler = new BaseHandler(this.mContext.getMainLooper());
        this.mCi.registerForRadioStateChanged(this.mHandler, 203, null);
        this.mCi.registerForIccRefresh(this.mHandler, 208, null);
        IntentFilter filter = new IntentFilter("android.telephony.action.CARRIER_CONFIG_CHANGED");
        this.mContext.registerReceiver(new BroadcastReceiver() { // from class: com.spreadtrum.ims.ImsRegister.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                String action = intent.getAction();
                if ("android.intent.action.ACTION_SET_RADIO_CAPABILITY_DONE".equals(action)) {
                    ImsRegister.this.logi("ImsRegister>ACTION_SET_RADIO_CAPABILITY_DONE");
                    ImsRegister.this.mHandler.obtainMessage(207).sendToTarget();
                }
            }
        }, filter);
    }

    public void sendIccCardChangeEvent() {
        onUpdateIccAvailability();
    }

    public void sendRecordsReadyEvent() {
        logi("sendRecordsReadyEvent > sim is ready");
        this.mCi.getVoLTEAllowedPLMN(this.mHandler.obtainMessage(209));
        this.mCi.getRTTAllowedPLMN(this.mHandler.obtainMessage(210));
        this.mSIMReady = true;
        initISIM();
    }

    private class BaseHandler extends Handler {
        BaseHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsRegister.this.logd("handleMessage msg=" + msg);
            switch (msg.what) {
                case 203:
                    ImsRegister.this.logi("EVENT_RADIO_STATE_CHANGED");
                    if (!ImsRegister.this.isRadioOn()) {
                        ImsRegister.this.mInitISIMDone = false;
                    } else {
                        ImsRegister.this.logi("EVENT_RADIO_STATE_CHANGED -> radio is on");
                        ImsRegister.this.initISIM();
                        ImsRegister.this.SetUserAgent();
                        ImsRegister.this.mCi.getVoLTEAllowedPLMN(ImsRegister.this.mHandler.obtainMessage(209));
                        ImsRegister.this.mCi.getRTTAllowedPLMN(ImsRegister.this.mHandler.obtainMessage(210));
                    }
                    break;
                case 204:
                    ImsRegister.this.logi("EVENT_INIT_ISIM_DONE");
                    AsyncResult ar = (AsyncResult) msg.obj;
                    if (ar == null) {
                        ImsRegister.this.logi("EVENT_INIT_ISIM_DONE: ar == null");
                    } else {
                        if (ar.exception != null) {
                            ImsRegister.this.logi("EVENT_INIT_ISIM_DONE ar.exception");
                        } else {
                            ImsRegister.this.mInitISIMDone = true;
                            ImsRegister.this.mCi.getVoLTEAllowedPLMN(ImsRegister.this.mHandler.obtainMessage(209));
                        }
                    }
                    break;
                case 207:
                    ImsRegister.this.logi("EVENT_RADIO_CAPABILITY_CHANGED");
                    if (!ImsService.getLTECapability(ImsRegister.this.mServiceId, ImsRegister.this.mContext)) {
                        ImsRegister.this.mInitISIMDone = false;
                    } else {
                        ImsRegister.this.logi("EVENT_RADIO_CAPABILITY_CHANGED -> initisim");
                        ImsRegister.this.initISIM();
                    }
                    break;
                case 208:
                    ImsRegister.this.logi("EVENT_SIM_REFRESH");
                    AsyncResult ar2 = (AsyncResult) msg.obj;
                    if (ar2 == null) {
                        ImsRegister.this.logi("EVENT_SIM_REFRESH: ar == null");
                        break;
                    } else if (ar2.exception == null) {
                        IccRefreshResponse resp = (IccRefreshResponse) ar2.result;
                        if (resp != null && resp.refreshResult == 1) {
                            ImsRegister.this.logi("Uicc initialized, need to init ISIM again.");
                            ImsRegister.this.mInitISIMDone = false;
                            break;
                        }
                    } else {
                        ImsRegister.this.logi("Sim REFRESH with exception: " + ar2.exception);
                        break;
                    }
                    break;
                case 209:
                    ImsRegister.this.logi("EVENT_GET_VOLTE_ALLOWED_PLMN");
                    AsyncResult ar3 = (AsyncResult) msg.obj;
                    if (ar3 == null) {
                        ImsRegister.this.logi("EVENT_GET_VOLTE_ALLOWED_PLMN: ar == null");
                    } else if (ar3.exception != null || ar3.result == null) {
                        ImsRegister.this.logi("EVENT_GET_VOLTE_ALLOWED_PLMN : ar.exception = " + ar3.exception);
                    } else {
                        int volteEnable = 0;
                        if ((ar3.result instanceof int[]) && ((int[]) ar3.result).length > 0) {
                            volteEnable = ((int[]) ar3.result)[0];
                        }
                        ImsRegister.this.mImsService.setTelephonyProperty(ImsRegister.this.mPhoneId, ImsRegister.PROP_VOLTE_ALLOWED_PLMN, volteEnable != 1 ? ImsDataChannel.STREAM_ID_BOOTSTRAP_0 : "1");
                    }
                    break;
                case 210:
                    ImsRegister.this.logi("EVENT_GET_RTT_ALLOWED");
                    AsyncResult ar4 = (AsyncResult) msg.obj;
                    if (ar4 == null) {
                        ImsRegister.this.logi("EVENT_GET_RTT_ALLOWED: ar == null");
                    } else if (ar4.exception != null || ar4.result == null) {
                        ImsRegister.this.logi("EVENT_GET_RTT_ALLOWED : ar.exception = " + ar4.exception);
                    } else {
                        int rttEnable = -1;
                        if ((ar4.result instanceof int[]) && ((int[]) ar4.result).length > 0) {
                            rttEnable = ((int[]) ar4.result)[0];
                        }
                        if (rttEnable == 1) {
                            ImsRegister.this.mImsService.setTelephonyProperty(ImsRegister.this.mPhoneId, ImsRegister.PROP_RTT_ALLOWED_BY_CP, "1");
                        } else if (rttEnable == 0) {
                            ImsRegister.this.mImsService.setTelephonyProperty(ImsRegister.this.mPhoneId, ImsRegister.PROP_RTT_ALLOWED_BY_CP, ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
                        }
                    }
                    break;
            }
        }
    }

    public boolean isRadioOn() {
        boolean isRadioOn = ImsService.getTelephonyManager(this.mServiceId, this.mContext).getRadioPowerState() == 1;
        return isRadioOn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initISIM() {
        boolean isRadioOn = isRadioOn();
        boolean isLteEnable = ImsService.getLTECapability(this.mServiceId, this.mContext);
        int simState = this.mTelephonyManager != null ? this.mTelephonyManager.getSimState(this.mPhoneId) : 0;
        logi("initISIM() : mSIMReady = " + this.mSIMReady + " | mPhone.isRadioOn() = " + isRadioOn + " | simState = " + simState + " | mPhoneId = " + this.mPhoneId + " | isLteEnable = " + isLteEnable);
        if (this.mSIMReady && isRadioOn && !this.mInitISIMDone && simState == 5 && isLteEnable) {
            this.mCi.initISIM(this.mHandler.obtainMessage(204));
        }
    }

    private int getPrimaryCard() {
        int primaryCard;
        logd("-getPrimaryCard() mPhoneCount = " + this.mPhoneCount);
        if (this.mPhoneCount == 1 || (primaryCard = SubscriptionManager.getSlotIndex(SubscriptionManager.getDefaultDataSubscriptionId())) == -1) {
            return 0;
        }
        return primaryCard;
    }

    public static int getPrimaryCard(int phoneCount) {
        int primaryCard;
        if (phoneCount == 1 || (primaryCard = SubscriptionManager.getSlotIndex(SubscriptionManager.getDefaultDataSubscriptionId())) == -1) {
            return 0;
        }
        return primaryCard;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:22:0x004b A[RETURN] */
    private static int getPrimaryCardFromProp(int[] workMode) {
        switch (workMode[0]) {
            case 10:
                if (workMode[1] == 10 || workMode[1] == 254) {
                    return 0;
                }
                return 1;
            case 254:
                if (workMode[1] != 254) {
                    return 1;
                }
                return 0;
            case 255:
                Log.d(TAG, "getPrimaryCardFromProp() workMode[2] = " + workMode[1]);
                if (workMode[1] == 9 || workMode[1] == 6 || workMode[1] == 7 || workMode[1] == 20) {
                    return 1;
                }
                return 0;
            default:
                return 0;
        }
    }

    private String getIccId() {
        RadioInteractor radioInteractor = new RadioInteractor(this.mContext);
        return radioInteractor.getIccIdFromIccStatus(this.mPhoneId);
    }

    private void onUpdateIccAvailability() {
        String currentIcc = getIccId();
        if (currentIcc != null && !TextUtils.equals(this.mIccId, currentIcc)) {
            this.mIccId = currentIcc;
            logi("New card found");
            this.mInitISIMDone = false;
            this.mSIMReady = false;
            this.mSimChanged = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logd(String s) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.d(TAG, "[" + this.mPhoneId + "] " + s);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logi(String s) {
        Log.i(TAG, "[" + this.mPhoneId + "] " + s);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void SetUserAgent() {
        String userAgent = SystemProperties.get("ro.config.useragent", "SPRD VOLTE");
        if ("SPRD VOLTE".equals(userAgent)) {
            return;
        }
        String[] cmd = {"AT+SPENGMDVOLTE=22,1,\"" + userAgent + "\""};
        logi("SetUserAgent :" + cmd[0]);
    }
}
