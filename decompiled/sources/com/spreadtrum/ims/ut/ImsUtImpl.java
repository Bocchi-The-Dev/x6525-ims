package com.spreadtrum.ims.ut;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionManager;
import android.telephony.ims.ImsCallForwardInfo;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsSsInfo;
import android.telephony.ims.ImsUtListener;
import android.telephony.ims.stub.ImsUtImplBase;
import android.util.Log;
import com.android.ims.internal.IImsUtListenerEx;
import com.android.ims.internal.ImsCallForwardInfoEx;
import com.android.internal.telephony.CommandException;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.ImsServiceImpl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import vendor.unisoc.hardware.radio.ims.CallForwardInfoUri;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsUtImpl extends ImsUtImplBase {
    private static final int ACTION_CHANGE_CB_PW = 19;
    private static final int ACTION_QUERY_CB = 1;
    private static final int ACTION_QUERY_CF = 2;
    private static final int ACTION_QUERY_CF_EX = 17;
    private static final int ACTION_QUERY_CLIP = 5;
    private static final int ACTION_QUERY_CLIR = 4;
    private static final int ACTION_QUERY_COLP = 7;
    private static final int ACTION_QUERY_COLR = 6;
    private static final int ACTION_QUERY_CW = 3;
    private static final int ACTION_TRANSACT = 8;
    private static final int ACTION_UPDATE_CB = 9;
    private static final int ACTION_UPDATE_CF = 10;
    private static final int ACTION_UPDATE_CF_EX = 18;
    private static final int ACTION_UPDATE_CLIP = 13;
    private static final int ACTION_UPDATE_CLIR = 12;
    private static final int ACTION_UPDATE_CLOR = 14;
    private static final int ACTION_UPDATE_COLP = 15;
    private static final int ACTION_UPDATE_COLR = 16;
    private static final int ACTION_UPDATE_CW = 11;
    private static final int CALL_BARRING_PWD_NOT_REQUIRED = 0;
    private static final int CALL_BARRING_PWD_REQUIRED = 1;
    private static final int CALL_BARRING_PWD_UNKNOW = 2;
    private static final String CB_PASSWORD_DEFAULT_VALUTE = "0000";
    private static final int EVENT_CB_PWD_REQUIRED_CHANGED = 101;
    private static final int EVENT_REQUEST_SWITCH_DATASIM_DONE = 100;
    private static final String EXTRA_ACTION = "action";
    private static final String EXTRA_CFACTION = "CFAction";
    private static final String EXTRA_CFREASON = "CFReason";
    private static final String EXTRA_CLIR_MODE = "clirMode";
    private static final String EXTRA_DIALING_NUM = "dialingNumber";
    private static final String EXTRA_ENABLE = "enable";
    private static final String EXTRA_FACILITY = "facility";
    private static final String EXTRA_ID = "id";
    private static final String EXTRA_LOCK_STATE = "lockState";
    private static final String EXTRA_OLD_PASSWORD = "oldPassword";
    private static final String EXTRA_PASSWORD = "password";
    private static final String EXTRA_RULE_SET = "ruleSet";
    private static final String EXTRA_SERVICE_CLASS = "serviceClass";
    private static final String EXTRA_TIMER_SECONDS = "timerSeconds";
    private static final String EXTRA_UT_ENABLE = "utEnable";
    private static final String SS_SERVICE_CLASS_PROP = "gsm.ss.sc";
    private static final String TAG = ImsUtImpl.class.getSimpleName();
    private ImsRadioInterface mCi;
    private Context mContext;
    private ImsHandler mHandler;
    private ImsServiceImpl mImsServiceImpl;
    private ImsUtListener mImsUtListener;
    private ImsUtListenerEx mImsUtListenerEx;
    private int mServiceId;
    private final SuppSvcNetworkManager mSuppSvcNetworkManager;
    private int mRequestId = -1;
    private Object mLock = new Object();
    private boolean mCbPwdRequired = true;

    public ImsUtImpl(ImsRadioInterface ci, Context context, ImsServiceImpl service, SuppSvcNetworkManager suppSvcNetworkManager) {
        this.mCi = ci;
        this.mContext = context;
        this.mImsServiceImpl = service;
        this.mServiceId = this.mImsServiceImpl.mServiceId;
        this.mSuppSvcNetworkManager = suppSvcNetworkManager;
        HandlerThread thread = new HandlerThread("UT for phoneId :" + (this.mServiceId - 1));
        thread.start();
        Looper looper = thread.getLooper();
        this.mHandler = new ImsHandler(looper);
        this.mCi.registerForCallBarringPwdRequired(this.mHandler, 101, null);
    }

    private class ImsHandler extends Handler {
        ImsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsUtImpl.this.logd("handleMessage what = " + msg.what);
            switch (msg.what) {
                case 1:
                    ImsUtImpl.this.processQueryCb(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 2:
                    ImsUtImpl.this.processQueryCf(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 3:
                    ImsUtImpl.this.processQueryCw(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 4:
                    ImsUtImpl.this.processQueryClir(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 5:
                    ImsUtImpl.this.processQueryResult(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 6:
                    ImsUtImpl.this.processQueryResult(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 7:
                    ImsUtImpl.this.processQueryResult(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                    ImsUtImpl.this.processUpdateResult(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 14:
                case 15:
                case 16:
                    ImsUtImpl.this.processUpdateColrAndColp(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 17:
                    ImsUtImpl.this.processQueryCfExt(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 18:
                    ImsUtImpl.this.processUpdataCfExt(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 19:
                    ImsUtImpl.this.processChangeCbPw(msg);
                    ImsUtImpl.this.releaseNetwork(msg.arg2);
                    break;
                case 100:
                    Bundle bundle = msg.getData();
                    ImsUtImpl.this.onSsRequest(bundle);
                    break;
                case 101:
                    ImsUtImpl.this.updateCallBarringPwdRequired(msg);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryCb(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryCb AsyncResult is null");
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        int[] infoArray = (int[]) ar.result;
        if (infoArray == null || infoArray.length == 0 || (ar.userObj instanceof Throwable)) {
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(803, 0));
            return;
        }
        ImsSsInfo ssInfo = new ImsSsInfo();
        ssInfo.mStatus = infoArray[0];
        ImsSsInfo[] ssInfos = {ssInfo};
        logd("processQueryCb -> ssInfo:" + Arrays.toString(ssInfos));
        this.mImsUtListener.onUtConfigurationCallBarringQueried(msg.arg1, ssInfos);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryCf(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryCf AsyncResult is null");
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        if (ar.userObj instanceof Throwable) {
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(803, 0));
        } else {
            List<ImsCallForwardInfo> imsCallForwardInfos = getImsCallForwardInfo(ar);
            this.mImsUtListener.onUtConfigurationCallForwardQueried(msg.arg1, (ImsCallForwardInfo[]) imsCallForwardInfos.toArray(new ImsCallForwardInfo[0]));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryCw(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryCw AsyncResult is null");
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        int[] infoArray = (int[]) ar.result;
        if (infoArray == null || infoArray.length == 0 || (ar.userObj instanceof Throwable)) {
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(803, 0));
            return;
        }
        ImsSsInfo ssInfo = new ImsSsInfo();
        ssInfo.mStatus = infoArray[0];
        ImsSsInfo[] ssInfos = {ssInfo};
        logd("processQueryCw->ssInfos:" + Arrays.toString(ssInfos));
        this.mImsUtListener.onUtConfigurationCallWaitingQueried(msg.arg1, ssInfos);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryClir(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryClir AsyncResult is null ");
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        int[] clirResp = (int[]) ar.result;
        Bundle clirInfo = new Bundle();
        clirInfo.putIntArray("queryClir", clirResp);
        logd("processQueryClir - >clirInfo : " + clirInfo);
        this.mImsUtListener.onUtConfigurationQueried(msg.arg1, clirInfo);
    }

    public void close() {
        logd("close");
    }

    public int queryCallBarring(int cbType) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 1);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_FACILITY, typeToString(cbType));
        bundle.putString(EXTRA_PASSWORD, "");
        bundle.putInt(EXTRA_SERVICE_CLASS, 1);
        requestNetwork(bundle);
        return id;
    }

    public int queryCallForward(int condition, String number) {
        int serviceClass = getCFServiceClass() != -1 ? getCFServiceClass() : 1;
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 2);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_CFREASON, condition);
        bundle.putString(EXTRA_DIALING_NUM, number);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        resetCFServiceClass();
        requestNetwork(bundle);
        return id;
    }

    public int queryCallWaiting() {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 3);
        bundle.putInt(EXTRA_ID, id);
        int serviceClass = 1;
        CarrierConfigManager carrierMgr = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        int subId = getSubId(this.mServiceId - 1);
        if (carrierMgr != null && carrierMgr.getConfigForSubId(subId) != null) {
            serviceClass = carrierMgr.getConfigForSubId(subId).getInt("call_waiting_service_class_int");
        }
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        requestNetwork(bundle);
        return id;
    }

    public int queryCLIR() {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 4);
        bundle.putInt(EXTRA_ID, id);
        requestNetwork(bundle);
        return id;
    }

    public int queryCLIP() {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 5);
        bundle.putInt(EXTRA_ID, id);
        requestNetwork(bundle);
        return id;
    }

    public int queryCOLR() {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 6);
        bundle.putInt(EXTRA_ID, id);
        requestNetwork(bundle);
        return id;
    }

    public int queryCOLP() {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 7);
        bundle.putInt(EXTRA_ID, id);
        requestNetwork(bundle);
        return id;
    }

    public int transact(Bundle ssInfo) {
        int id = getReuestId();
        return id;
    }

    public int updateCallBarring(int cbType, int action, String[] barrList) {
        int id = getReuestId();
        boolean enable = false;
        if (action == 1) {
            enable = true;
        }
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 9);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_FACILITY, typeToString(cbType));
        bundle.putBoolean(EXTRA_LOCK_STATE, enable);
        bundle.putString(EXTRA_PASSWORD, CB_PASSWORD_DEFAULT_VALUTE);
        bundle.putInt(EXTRA_SERVICE_CLASS, 1);
        requestNetwork(bundle);
        return id;
    }

    public int updateCallForward(int action, int condition, String number, int serviceClass, int timeSeconds) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 10);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_CFACTION, action);
        bundle.putInt(EXTRA_CFREASON, condition);
        bundle.putString(EXTRA_DIALING_NUM, number);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        bundle.putInt(EXTRA_TIMER_SECONDS, timeSeconds);
        requestNetwork(bundle);
        return id;
    }

    public int updateCallWaiting(boolean enable, int serviceClass) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 11);
        bundle.putInt(EXTRA_ID, id);
        bundle.putBoolean(EXTRA_LOCK_STATE, enable);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        requestNetwork(bundle);
        return id;
    }

    public int updateCLIR(int clirMode) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 12);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_CLIR_MODE, clirMode);
        requestNetwork(bundle);
        return id;
    }

    public int updateCLIP(boolean z) {
        int reuestId = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 13);
        bundle.putInt(EXTRA_ID, reuestId);
        bundle.putInt(EXTRA_ENABLE, z ? 1 : 0);
        requestNetwork(bundle);
        return reuestId;
    }

    public int updateCOLR(int presentation) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 16);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_ENABLE, presentation);
        requestNetwork(bundle);
        return id;
    }

    public int updateCOLP(boolean z) {
        int reuestId = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 15);
        bundle.putInt(EXTRA_ID, reuestId);
        bundle.putInt(EXTRA_ENABLE, z ? 1 : 0);
        requestNetwork(bundle);
        return reuestId;
    }

    public void setListener(ImsUtListener listener) {
        logi("setListener->listener:" + listener);
        this.mImsUtListener = listener;
    }

    public int queryCallBarringForServiceClass(int cbType, int serviceClass) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 1);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_FACILITY, typeToString(cbType));
        bundle.putString(EXTRA_PASSWORD, "");
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        requestNetwork(bundle);
        return id;
    }

    public int updateCallBarringForServiceClass(int cbType, int action, String[] barrList, int serviceClass) {
        return updateCallBarringWithPassword(cbType, action, barrList, serviceClass, CB_PASSWORD_DEFAULT_VALUTE);
    }

    public int updateCallBarringWithPassword(int cbType, int action, String[] barrList, int serviceClass, String password) {
        int id = getReuestId();
        boolean enable = false;
        if (action == 1) {
            enable = true;
        }
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 9);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_FACILITY, typeToString(cbType));
        bundle.putBoolean(EXTRA_LOCK_STATE, enable);
        bundle.putString(EXTRA_PASSWORD, password);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        requestNetwork(bundle);
        return id;
    }

    private void requestNetwork(Bundle bundle) {
        Message request = this.mHandler.obtainMessage(100);
        boolean isUtEnabled = isUtEnabled();
        bundle.putBoolean(EXTRA_UT_ENABLE, isUtEnabled);
        request.setData(bundle);
        if (!isUtEnabled) {
            onSsRequest(bundle);
        } else {
            int subId = this.mImsServiceImpl.getSubId();
            this.mSuppSvcNetworkManager.addSuppServiceRequest(subId, request);
        }
    }

    public boolean isUtEnabled() {
        boolean isUtEnable = true;
        if (this.mImsServiceImpl != null) {
            isUtEnable = this.mImsServiceImpl.isVolteUtEnable();
        }
        logd("isUtEnable isUtEnable = " + isUtEnable);
        return isUtEnable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseNetwork(int utEnabled) {
        if (utEnabled == 0) {
            return;
        }
        this.mSuppSvcNetworkManager.removeSuppServiceRequest(this.mImsServiceImpl.getSubId());
    }

    private int getSubId(int phoneId) {
        return SubscriptionManager.getSubscriptionId(phoneId);
    }

    public void setListenerEx(IImsUtListenerEx listener) {
        if (this.mImsUtListenerEx != null && !this.mImsUtListenerEx.getListenerInterface().asBinder().isBinderAlive()) {
            logw("setListenerEx: discarding dead Binder");
            this.mImsUtListenerEx = null;
        }
        if (this.mImsUtListenerEx != null && listener != null && Objects.equals(this.mImsUtListenerEx.getListenerInterface().asBinder(), listener.asBinder())) {
            return;
        }
        if (listener == null) {
            logw("setListenerEx listener is null");
            this.mImsUtListenerEx = null;
        } else if (listener != null && this.mImsUtListenerEx == null) {
            this.mImsUtListenerEx = new ImsUtListenerEx(listener);
        } else {
            logw("setListenerEx is being called when there is already an active ");
            this.mImsUtListenerEx = new ImsUtListenerEx(listener);
        }
        logd("setListenerEx->mImsUtListenerEx:" + this.mImsUtListenerEx);
    }

    private int getReuestId() {
        int i;
        synchronized (this.mLock) {
            this.mRequestId++;
            if (this.mRequestId > 100) {
                this.mRequestId = 0;
            }
            i = this.mRequestId;
        }
        return i;
    }

    private String typeToString(int reason) {
        switch (reason) {
            case 1:
                return "AI";
            case 2:
                return "AO";
            case 3:
                return "OI";
            case 4:
                return "OX";
            case 5:
                return "IR";
            case 6:
            default:
                return "AO";
            case 7:
                return "AB";
            case 8:
                return "AG";
            case 9:
                return "AC";
        }
    }

    public int setCallForwardingOption(int commandInterfaceCFAction, int commandInterfaceCFReason, int serviceClass, String dialingNumber, int timerSeconds, String ruleSet) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 18);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_CFREASON, commandInterfaceCFReason);
        bundle.putInt(EXTRA_CFACTION, commandInterfaceCFAction);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        bundle.putString(EXTRA_DIALING_NUM, dialingNumber);
        bundle.putInt(EXTRA_TIMER_SECONDS, timerSeconds);
        bundle.putString(EXTRA_RULE_SET, ruleSet);
        if (isUtEnabled()) {
            requestNetwork(bundle);
        } else {
            setCallForwardingOption(bundle);
        }
        return id;
    }

    public int getCallForwardingOption(int commandInterfaceCFReason, int serviceClass, String ruleSet) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 17);
        bundle.putInt(EXTRA_ID, id);
        bundle.putInt(EXTRA_CFREASON, commandInterfaceCFReason);
        bundle.putInt(EXTRA_SERVICE_CLASS, serviceClass);
        bundle.putString(EXTRA_RULE_SET, ruleSet);
        bundle.putString(EXTRA_DIALING_NUM, "");
        if (isUtEnabled()) {
            requestNetwork(bundle);
        } else {
            getCallForwardingOption(bundle);
        }
        return id;
    }

    private List<ImsCallForwardInfo> getImsCallForwardInfo(AsyncResult ar) {
        if (this.mCi.isImsRadioVersion2_0()) {
            List<CallForwardInfoUri> infos = (List) ar.result;
            List<ImsCallForwardInfo> imsCallForwardInfoList = (List) infos.stream().map(new Function() { // from class: com.spreadtrum.ims.ut.ImsUtImpl$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return ImsUtImpl.lambda$getImsCallForwardInfo$0((CallForwardInfoUri) obj);
                }
            }).collect(Collectors.toList());
            return imsCallForwardInfoList;
        }
        List<vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri> infos2 = (List) ar.result;
        List<ImsCallForwardInfo> imsCallForwardInfoList2 = (List) infos2.stream().map(new Function() { // from class: com.spreadtrum.ims.ut.ImsUtImpl$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImsUtImpl.lambda$getImsCallForwardInfo$1((vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri) obj);
            }
        }).collect(Collectors.toList());
        return imsCallForwardInfoList2;
    }

    static /* synthetic */ ImsCallForwardInfo lambda$getImsCallForwardInfo$0(CallForwardInfoUri cfInfo) {
        ImsCallForwardInfo callForwardInfo = new ImsCallForwardInfo();
        callForwardInfo.mStatus = cfInfo.status;
        callForwardInfo.mCondition = cfInfo.reason;
        callForwardInfo.mToA = cfInfo.ton;
        callForwardInfo.mNumber = cfInfo.number;
        callForwardInfo.mTimeSeconds = cfInfo.timeSeconds;
        callForwardInfo.mServiceClass = cfInfo.serviceClass;
        return callForwardInfo;
    }

    static /* synthetic */ ImsCallForwardInfo lambda$getImsCallForwardInfo$1(vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri cfInfo) {
        ImsCallForwardInfo callForwardInfo = new ImsCallForwardInfo();
        callForwardInfo.mStatus = cfInfo.status;
        callForwardInfo.mCondition = cfInfo.reason;
        callForwardInfo.mToA = cfInfo.ton;
        callForwardInfo.mNumber = cfInfo.number;
        callForwardInfo.mTimeSeconds = cfInfo.timeSeconds;
        callForwardInfo.mServiceClass = cfInfo.serviceClass;
        return callForwardInfo;
    }

    private List<ImsCallForwardInfoEx> getImsCallForwardInfoEx(AsyncResult ar) {
        if (this.mCi.isImsRadioVersion2_0()) {
            List<CallForwardInfoUri> infos = (List) ar.result;
            List<ImsCallForwardInfoEx> imsCallForwardInfoList = (List) infos.stream().map(new Function() { // from class: com.spreadtrum.ims.ut.ImsUtImpl$$ExternalSyntheticLambda2
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return ImsUtImpl.lambda$getImsCallForwardInfoEx$2((CallForwardInfoUri) obj);
                }
            }).collect(Collectors.toList());
            return imsCallForwardInfoList;
        }
        ArrayList<vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri> infos2 = (ArrayList) ar.result;
        List<ImsCallForwardInfoEx> imsCallForwardInfoList2 = (List) infos2.stream().map(new Function() { // from class: com.spreadtrum.ims.ut.ImsUtImpl$$ExternalSyntheticLambda3
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImsUtImpl.lambda$getImsCallForwardInfoEx$3((vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri) obj);
            }
        }).collect(Collectors.toList());
        return imsCallForwardInfoList2;
    }

    static /* synthetic */ ImsCallForwardInfoEx lambda$getImsCallForwardInfoEx$2(CallForwardInfoUri cfInfo) {
        ImsCallForwardInfoEx callForwardInfo = new ImsCallForwardInfoEx();
        callForwardInfo.mStatus = cfInfo.status;
        callForwardInfo.mCondition = cfInfo.reason;
        callForwardInfo.mNumberType = cfInfo.numberType;
        callForwardInfo.mToA = cfInfo.ton;
        callForwardInfo.mNumber = cfInfo.number;
        callForwardInfo.mServiceClass = cfInfo.serviceClass;
        callForwardInfo.mRuleset = cfInfo.ruleset;
        callForwardInfo.mTimeSeconds = cfInfo.timeSeconds;
        return callForwardInfo;
    }

    static /* synthetic */ ImsCallForwardInfoEx lambda$getImsCallForwardInfoEx$3(vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri cfInfo) {
        ImsCallForwardInfoEx callForwardInfo = new ImsCallForwardInfoEx();
        callForwardInfo.mStatus = cfInfo.status;
        callForwardInfo.mCondition = cfInfo.reason;
        callForwardInfo.mNumberType = cfInfo.numberType;
        callForwardInfo.mToA = cfInfo.ton;
        callForwardInfo.mNumber = cfInfo.number;
        callForwardInfo.mServiceClass = cfInfo.serviceClass;
        callForwardInfo.mRuleset = cfInfo.ruleset;
        callForwardInfo.mTimeSeconds = cfInfo.timeSeconds;
        return callForwardInfo;
    }

    private static class Cf {
        boolean mIsCfEnable;
        boolean mIsCfu;
        int mServiceClass;
        String mSetCfNumber;

        Cf() {
        }
    }

    private int getImsReasonInfoFromCommandException(CommandException ce) {
        if (ce == null) {
            return 804;
        }
        switch (AnonymousClass1.$SwitchMap$com$android$internal$telephony$CommandException$Error[ce.getCommandError().ordinal()]) {
            case 1:
                return 241;
            case 2:
                return 802;
            case 3:
                return 824;
            case 4:
                return 821;
            default:
                return 804;
        }
    }

    /* JADX INFO: renamed from: com.spreadtrum.ims.ut.ImsUtImpl$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$internal$telephony$CommandException$Error = new int[CommandException.Error.values().length];

        static {
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.FDN_CHECK_FAILURE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.RADIO_NOT_AVAILABLE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SS_MODIFIED_TO_SS.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.PASSWORD_INCORRECT.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
        }
    }

    public int changeBarringPassword(String facility, String oldPwd, String newPwd) {
        int id = getReuestId();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_ACTION, 19);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_FACILITY, facility);
        bundle.putString(EXTRA_OLD_PASSWORD, oldPwd);
        bundle.putString(EXTRA_PASSWORD, newPwd);
        requestNetwork(bundle);
        return id;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSsRequest(Bundle bundle) {
        if (bundle == null) {
        }
        int action = bundle.getInt(EXTRA_ACTION, -1);
        logd("onSsRequest action = " + action);
        switch (action) {
            case 1:
                queryCallBarring(bundle);
                break;
            case 2:
                queryCallForward(bundle);
                break;
            case 3:
                queryCallWaiting(bundle);
                break;
            case 4:
                queryCLIR(bundle);
                break;
            case 5:
                queryCLIP(bundle);
                break;
            case 6:
                queryCOLR(bundle);
                break;
            case 7:
                queryCOLP(bundle);
                break;
            case 9:
                updateCallBarring(bundle);
                break;
            case 10:
                updateCallForward(bundle);
                break;
            case 11:
                updateCallWaiting(bundle);
                break;
            case 12:
                updateCLIR(bundle);
                break;
            case 13:
                updateCLIP(bundle);
                break;
            case 15:
                updateCOLP(bundle);
                break;
            case 16:
                updateCOLR(bundle);
                break;
            case 17:
                getCallForwardingOption(bundle);
                break;
            case 18:
                setCallForwardingOption(bundle);
                break;
            case 19:
                changeBarringPassword(bundle);
                break;
        }
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCallBarring(Bundle bundle) {
        logd("onexcue queryCallBarring = " + bundle.toString());
        this.mCi.queryFacilityLock(bundle.getString(EXTRA_FACILITY, ""), bundle.getString(EXTRA_PASSWORD, ""), bundle.getInt(EXTRA_SERVICE_CLASS, 1), this.mHandler.obtainMessage(1, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCallForward(Bundle bundle) {
        logd("onexcue queryCallForward = " + bundle.toString());
        int i = bundle.getInt(EXTRA_ID, -1);
        this.mCi.queryCallForwardStatus(bundle.getInt(EXTRA_CFREASON, -1), bundle.getInt(EXTRA_SERVICE_CLASS, 1), bundle.getString(EXTRA_DIALING_NUM, ""), this.mHandler.obtainMessage(2, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCallWaiting(Bundle bundle) {
        logd("onexcue queryCallWaiting = " + bundle.toString());
        this.mCi.queryCallWaiting(bundle.getInt(EXTRA_SERVICE_CLASS, 1), this.mHandler.obtainMessage(3, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCLIR(Bundle bundle) {
        logd("onexcue queryCLIR = " + bundle.toString());
        this.mCi.getCLIR(this.mHandler.obtainMessage(4, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCLIP(Bundle bundle) {
        logd("onexcue queryCLIP = " + bundle.toString());
        this.mCi.queryCLIP(this.mHandler.obtainMessage(5, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCOLP(Bundle bundle) {
        logd("onexcue queryCOLP = " + bundle.toString());
        this.mCi.queryCOLP(this.mHandler.obtainMessage(7, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void queryCOLR(Bundle bundle) {
        logd("onexcue queryCOLR = " + bundle.toString());
        this.mCi.queryCOLR(this.mHandler.obtainMessage(6, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCallBarring(Bundle bundle) {
        logd("onexcue updateCallBarring");
        int i = bundle.getInt(EXTRA_ID, -1);
        this.mCi.setFacilityLock(bundle.getString(EXTRA_FACILITY, ""), bundle.getBoolean(EXTRA_LOCK_STATE, false), bundle.getString(EXTRA_PASSWORD, ""), bundle.getInt(EXTRA_SERVICE_CLASS, 1), this.mHandler.obtainMessage(9, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCallForward(Bundle bundle) {
        logd("onexcue updateCallForward");
        int i = bundle.getInt(EXTRA_ID, -1);
        this.mCi.setCallForward(bundle.getInt(EXTRA_CFACTION, -1), bundle.getInt(EXTRA_CFREASON, -1), bundle.getInt(EXTRA_SERVICE_CLASS, -1), bundle.getString(EXTRA_DIALING_NUM, ""), bundle.getInt(EXTRA_TIMER_SECONDS, -1), this.mHandler.obtainMessage(10, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCallWaiting(Bundle bundle) {
        logd("onexcue updateCallWaiting = " + bundle.toString());
        this.mCi.setCallWaiting(bundle.getBoolean(EXTRA_LOCK_STATE, false), bundle.getInt(EXTRA_SERVICE_CLASS, 1), this.mHandler.obtainMessage(11, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCLIR(Bundle bundle) {
        logd("onexcue updateCLIR = " + bundle.toString());
        this.mCi.setCLIR(bundle.getInt(EXTRA_CLIR_MODE, -1), this.mHandler.obtainMessage(12, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void setCallForwardingOption(Bundle bundle) {
        logd("onexcue setCallForwardingOption");
        Cf cf = new Cf();
        int i = bundle.getInt(EXTRA_ID, -1);
        int i2 = bundle.getInt(EXTRA_CFREASON, -1);
        int i3 = bundle.getInt(EXTRA_CFACTION, -1);
        int i4 = bundle.getInt(EXTRA_SERVICE_CLASS, 0);
        int i5 = bundle.getInt(EXTRA_TIMER_SECONDS, -1);
        String string = bundle.getString(EXTRA_DIALING_NUM, "");
        String string2 = bundle.getString(EXTRA_RULE_SET, "");
        boolean z = bundle.getBoolean(EXTRA_UT_ENABLE, true);
        if (i2 == 0) {
            if (i3 == 1 || i3 == 3) {
                cf.mIsCfEnable = true;
            } else {
                cf.mIsCfEnable = false;
            }
            cf.mIsCfu = true;
        } else {
            cf.mIsCfu = false;
        }
        cf.mSetCfNumber = string;
        cf.mServiceClass = i4;
        this.mCi.setCallForward(i3, i2, i4, string, i5, string2, this.mHandler.obtainMessage(18, i, z ? 1 : 0, cf));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void getCallForwardingOption(Bundle bundle) {
        logd("onexcue getCallForwardingOption = " + bundle.toString());
        int i = bundle.getInt(EXTRA_ID, -1);
        this.mCi.queryCallForwardStatus(bundle.getInt(EXTRA_CFREASON, -1), bundle.getInt(EXTRA_SERVICE_CLASS, 1), bundle.getString(EXTRA_DIALING_NUM, ""), bundle.getString(EXTRA_RULE_SET, ""), this.mHandler.obtainMessage(17, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void changeBarringPassword(Bundle bundle) {
        logd("onexcue changeBarringPassword");
        int i = bundle.getInt(EXTRA_ID, -1);
        this.mCi.changeBarringPassword(bundle.getString(EXTRA_FACILITY, ""), bundle.getString(EXTRA_OLD_PASSWORD, ""), bundle.getString(EXTRA_PASSWORD, ""), this.mHandler.obtainMessage(19, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCLIP(Bundle bundle) {
        logd("onexcue updateCLIP = " + bundle.toString());
        this.mCi.updateCLIP(bundle.getInt(EXTRA_ENABLE, 0), this.mHandler.obtainMessage(13, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this));
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCOLR(Bundle bundle) {
        logd("onexcue updateCOLR = " + bundle.toString());
        this.mHandler.obtainMessage(16, bundle.getInt(EXTRA_ID, -1), bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this).sendToTarget();
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void updateCOLP(Bundle bundle) {
        logd("onexcue updateCOLP = " + bundle.toString());
        int i = bundle.getInt(EXTRA_ID, -1);
        bundle.getInt(EXTRA_ENABLE, 0);
        this.mHandler.obtainMessage(15, i, bundle.getBoolean(EXTRA_UT_ENABLE, true) ? 1 : 0, this).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryResult(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryResult AsyncResult is null");
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null || ar.result == null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListener.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        int[] result = (int[]) ar.result;
        Bundle bundle = new Bundle();
        ImsSsInfo ssinfo = new ImsSsInfo();
        ssinfo.mStatus = result[0];
        bundle.putParcelable("imsSsInfo", ssinfo);
        logd("processQueryResult bundle = " + bundle);
        this.mImsUtListener.onUtConfigurationQueried(msg.arg1, bundle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processUpdateResult(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processUpdateResult AsyncResult is null");
            this.mImsUtListener.onUtConfigurationUpdateFailed(msg.arg1, new ImsReasonInfo(804, 0));
        } else {
            if (ar.exception != null) {
                int info = 804;
                if (ar.exception instanceof CommandException) {
                    info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
                }
                this.mImsUtListener.onUtConfigurationUpdateFailed(msg.arg1, new ImsReasonInfo(info, 0));
                return;
            }
            logd("processUpdateResult message : " + msg.what + "->success!");
            this.mImsUtListener.onUtConfigurationUpdated(msg.arg1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processUpdateColrAndColp(Message msg) {
        this.mImsUtListener.onUtConfigurationUpdateFailed(msg.arg1, new ImsReasonInfo(804, 0));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueryCfExt(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processQueryCfExt AsyncResult is null");
            this.mImsUtListenerEx.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(804, 0));
            return;
        }
        if (ar.exception != null) {
            int info = 804;
            if (ar.exception instanceof CommandException) {
                info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
            }
            this.mImsUtListenerEx.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(info, 0));
            return;
        }
        if (ar.userObj instanceof Throwable) {
            this.mImsUtListenerEx.onUtConfigurationQueryFailed(msg.arg1, new ImsReasonInfo(803, 0));
            return;
        }
        List<ImsCallForwardInfoEx> imsCallForwardInfoExs = getImsCallForwardInfoEx(ar);
        logd("processQueryCfExt -> infos:" + imsCallForwardInfoExs);
        this.mImsUtListenerEx.onUtConfigurationCallForwardQueried(msg.arg1, (ImsCallForwardInfoEx[]) imsCallForwardInfoExs.toArray(new ImsCallForwardInfoEx[0]));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processUpdataCfExt(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processUpdataCfExt AsyncResult is null");
            this.mImsUtListenerEx.onUtConfigurationUpdateFailed(msg.arg1, new ImsReasonInfo(804, 0));
        } else if (!(ar.userObj instanceof Throwable)) {
            if (ar.exception != null) {
                int info = 804;
                if (ar.exception instanceof CommandException) {
                    info = getImsReasonInfoFromCommandException((CommandException) ar.exception);
                }
                this.mImsUtListenerEx.onUtConfigurationUpdateFailed(msg.arg1, new ImsReasonInfo(info, 0));
                return;
            }
            this.mImsUtListenerEx.onUtConfigurationUpdated(msg.arg1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processChangeCbPw(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null) {
            logw("processChangeCbPw  AsyncResult is null");
            this.mImsUtListenerEx.onUtConfigurationCallBarringFailed(msg.arg1, null, CommandException.Error.GENERIC_FAILURE.ordinal());
            return;
        }
        if (ar.exception != null) {
            CommandException.Error error = CommandException.Error.GENERIC_FAILURE;
            if (ar.exception instanceof CommandException) {
                error = ar.exception.getCommandError();
            }
            logd("error.ordinal() = " + error.ordinal());
            this.mImsUtListenerEx.onUtConfigurationCallBarringFailed(msg.arg1, null, error.ordinal());
            return;
        }
        if (ar.result == null) {
            this.mImsUtListenerEx.onUtConfigurationCallBarringResult(msg.arg1, null);
        } else {
            this.mImsUtListenerEx.onUtConfigurationCallBarringResult(msg.arg1, (int[]) ar.result);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallBarringPwdRequired(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar == null || ar.exception != null || !(ar.result instanceof Integer)) {
            return;
        }
        int pwdId = ((Integer) ar.result).intValue();
        if (pwdId == 0) {
            this.mCbPwdRequired = false;
        } else if (pwdId == 1 || pwdId == 2) {
            this.mCbPwdRequired = true;
        }
        logd("updateCallBarringPwdRequired mCbPwdRequired = " + this.mCbPwdRequired);
        this.mImsUtListenerEx.onImsCallBarringRequiredChange(this.mCbPwdRequired);
    }

    private static int getCFServiceClass() {
        return Integer.parseInt(SystemProperties.get(SS_SERVICE_CLASS_PROP, "-1"));
    }

    private static void resetCFServiceClass() {
        SystemProperties.set(SS_SERVICE_CLASS_PROP, "-1");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logd(String msg) {
        Log.d(TAG, "[" + this.mServiceId + "] " + msg);
    }

    private void logi(String msg) {
        Log.i(TAG, "[" + this.mServiceId + "] " + msg);
    }

    private void logw(String msg) {
        Log.w(TAG, "[" + this.mServiceId + "] " + msg);
    }
}
