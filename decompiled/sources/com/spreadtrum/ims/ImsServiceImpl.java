package com.spreadtrum.ims;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkRequest;
import android.os.AsyncResult;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.PersistableBundle;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.provider.Settings;
import android.telephony.CarrierConfigManager;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.aidl.IImsMmTelFeature;
import android.telephony.ims.feature.CapabilityChangeRequest;
import android.telephony.ims.feature.ImsFeature;
import android.telephony.ims.feature.MmTelFeature;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import android.telephony.ims.stub.ImsSmsImplBase;
import android.text.TextUtils;
import android.util.Log;
import com.android.ims.ImsManager;
import com.android.ims.internal.DataCallResponse;
import com.android.ims.internal.IImsEcbm;
import com.android.ims.internal.IImsFeatureStatusCallback;
import com.android.ims.internal.IImsRegistrationListener;
import com.android.ims.internal.IImsUt;
import com.android.ims.internal.ImsManagerEx;
import com.android.internal.telephony.CommandException;
import com.android.unisoc.telephony.RadioInteractor;
import com.spreadtrum.ims.datachannel.ImsDataChannel;
import com.spreadtrum.ims.smsDomainSelection.DomainSelectionSmsManager;
import com.spreadtrum.ims.ut.ImsUtImpl;
import com.spreadtrum.ims.ut.SuppSvcNetworkManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import vendor.unisoc.hardware.radio.ims.ImsErrorCauseInfo;
import vendor.unisoc.hardware.radio.ims.ImsNetworkInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsServiceImpl extends MmTelFeature {
    public static final String AT_DISABLE_CVRS = "AT+SPVOLTEENG=234,1,";
    private static final boolean DBG;
    public static final String DO_NOT_SUPPORT_IMS_DESCRIPTION = "HTTP/1.1 403";
    protected static final int EVENT_AIRPLANE_MODE_EXIT_REQ = 131;
    protected static final int EVENT_C2K_AUTO_SWITCH = 136;
    protected static final int EVENT_CHANGE_IMS_STATE = 101;
    protected static final int EVENT_DEACTIVE_IMS_DATA_CALL = 138;
    protected static final int EVENT_ENABLE_EXCEPTION_EVENTS = 142;
    protected static final int EVENT_GET_IMS_EMERGENCY_SUPPORT = 140;
    protected static final int EVENT_GET_IMS_USER_AGENT = 128;
    protected static final int EVENT_GET_RAT_CAP_NV_CONFIG = 121;
    protected static final int EVENT_GET_RAT_CAP_RESULT = 124;
    protected static final int EVENT_GET_SMS_OVER_IP = 126;
    protected static final int EVENT_GET_VIDEO_RESOLUTION = 120;
    protected static final int EVENT_IMS_CAPABILITY_CHANGED = 104;
    protected static final int EVENT_IMS_ERROR_CAUSE_INFO = 123;
    protected static final int EVENT_IMS_GET_IMS_CNI_INFO = 122;
    protected static final int EVENT_IMS_GET_PAU = 127;
    protected static final int EVENT_IMS_HANDOVER_STATUS_CHANGED = 130;
    protected static final int EVENT_IMS_PND_STATE_CHANGED = 112;
    protected static final int EVENT_IMS_SET_IMS_REG_ADDRESS = 125;
    protected static final int EVENT_IMS_STATE_CHANGED = 102;
    protected static final int EVENT_IMS_STATE_DONE = 103;
    protected static final int EVENT_RADIO_AVAILABLE = 118;
    protected static final int EVENT_RADIO_OFF_OR_NOT_AVAILABLE = 107;
    protected static final int EVENT_RADIO_ON = 119;
    public static final int EVENT_RECORDS_LOADED = 11;
    protected static final int EVENT_SET_UP_IMS_DATA_CALL = 137;
    protected static final int EVENT_SET_VOICE_CALL_AVAILABILITY_DONE = 108;
    protected static final int EVENT_SRVCC_STATE_CHANGED = 105;
    protected static final int EVENT_SUBSCRIBER_ASSOCIATED_URI_CHANGED = 133;
    protected static final int EVENT_UNSOL_DATA_CALL_LIST_CHANGED = 139;
    protected static final int EVENT_UNSOL_IMS_EMERGENCY_SUPPORT = 141;
    protected static final int EVENT_VOWIFI_ATTACH_STATE_CHANGED = 129;
    private static final int IMS_CALLING_RTP_TIME_OUT = 1;
    public static final int IMS_ERROR_CAUSE_ERRCODE_REG_FORBIDDED = 403;
    public static final int IMS_ERROR_CAUSE_TYPE_CALL_FAILED = 0;
    public static final int IMS_ERROR_CAUSE_TYPE_IMSREG_FAILED = 2;
    public static final int IMS_ERROR_CAUSE_TYPE_SMS_FAILED = 1;
    public static final int IMS_ERROR_CAUSE_TYPE_SS_FAILED = 4;
    public static final int IMS_ERROR_CAUSE_TYPE_USSD_FAILED = 5;
    private static final int IMS_INVALID_VOLTE_SETTING = -1;
    public static final int IMS_REG_STATE_DEREGISTERING = 6;
    public static final int IMS_REG_STATE_INACTIVE = 0;
    public static final int IMS_REG_STATE_REGISTERED = 1;
    public static final int IMS_REG_STATE_REGISTERING = 2;
    public static final int IMS_REG_STATE_REG_FAIL = 3;
    public static final int IMS_REG_STATE_ROAMING = 5;
    public static final int IMS_REG_STATE_UNKNOWN = 4;
    public static final int NETWORK_RAT_CS_ONLY = 2;
    public static final int NETWORK_RAT_PS_BY_IMS_STATUS = 3;
    public static final int NETWORK_RAT_PS_ONLY = 1;
    public static final int NETWORK_RAT_PS_PREFER = 0;
    private static final String PROP_OEM_C2K_AUTO_SWITCH_ENABLED = "persist.sys.c2k.autoswitch_enabled";
    private static final String PROP_RADIO_IMSUA_SETTING = "persist.vendor.radio.imsua.setting";
    private static final String TAG = ImsServiceImpl.class.getSimpleName();
    private static final String VOLTE_REGISTED_BROADCAST = "com.spreadtrum.ims.VOLTE_REGISTED";
    private static final String VOLTE_REGISTED_CLASSNAME = "com.sprd.dm.mbselfreg.DmReceiver";
    private static final String VOLTE_REGISTED_PAC_NAME = "com.sprd.dm.mbselfreg";
    private int VoLTECallAvailSync;
    private int currentVoLTESetting;
    private Context mContext;
    private int mCurrentImsFeature;
    private DomainSelectionSmsManager mDSSms;
    private MmTelFeature.MmTelCapabilities mDeviceVolteCapabilities;
    private MmTelFeature.MmTelCapabilities mDeviceVowifiCapabilities;
    private int[] mDisabledFeatures;
    private int[] mEnabledFeatures;
    private ImsEcbmImpl mImsEcbmImpl;
    private IImsFeatureStatusCallback mImsFeatureStatusCallback;
    private ImsHandler mImsHandler;
    private ImsRadioInterface mImsRadioInterface;
    private ImsRegister mImsRegister;
    private ConcurrentHashMap<IBinder, IImsRegistrationListener> mImsRegisterListeners;
    private int mImsRegisterRat;
    private ImsService mImsService;
    private ImsServiceCallTracker mImsServiceCallTracker;
    private ImsServiceState mImsServiceState;
    private ImsUtImpl mImsUtImpl;
    private PendingIntent mIncomingCallIntent;
    boolean mIsC2kMode;
    private boolean mIsUtDisableByNetWork;
    private boolean mIsVoWifiAttached;
    private boolean mIsVoltePdnActive;
    private TelephonyManager mLastRegisterTM;
    private int mLatestTransport;
    private IImsRegistrationListener mListener;
    private ArrayList<Listener> mListeners;
    private NetworkRequestCallback mNetworkCallback;
    private int mNetworkRATPrefer;
    private NetworkRequest mNetworkRequest;
    private int mPhoneId;
    private RadioInteractor mRi;
    private int mServiceClass;
    public int mServiceId;
    private int mServiceState;
    private int mSubId;
    private ImsServiceTelephonyCallback mTelephonyCallback;
    private String[] mUris;
    private MmTelFeature.MmTelCapabilities mVolteCapabilities;
    private MmTelFeature.MmTelCapabilities mVowifiCapabilities;
    private int pendingVoLTESetting;

    public interface Listener {
        void onVoWifiAttachStateChange(int i, int i2);
    }

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    static class VoWifiAttachStatus {
        public static final int VOWIFI_ATTACHED = 1;
        public static final int VOWIFI_ATTACH_FAIL = 3;
        public static final int VOWIFI_ATTACH_START = 2;
        public static final int VOWIFI_DETACHED = 0;
        public static final int VOWIFI_DETACH_START = 4;

        VoWifiAttachStatus() {
        }
    }

    static class ImsHandoverType {
        public static final int INCALL_HANDOVER_TO_VOLTE = 2;
        public static final int INCALL_HANDOVER_TO_VOWIFI = 1;

        ImsHandoverType() {
        }
    }

    static class ImsHandoverStatus {
        public static final int IMS_HANDOVER_FAIL = 0;
        public static final int IMS_HANDOVER_NONE = -1;
        public static final int IMS_HANDOVER_START = 2;
        public static final int IMS_HANDOVER_SUCCESS = 1;

        ImsHandoverStatus() {
        }
    }

    class VoLTECallAvailSyncStatus {
        public static final int VOLTE_CALL_AVAIL_SYNC_FAIL = 2;
        public static final int VOLTE_CALL_AVAIL_SYNC_IDLE = 0;
        public static final int VOLTE_CALL_AVAIL_SYNC_ONGOING = 1;

        VoLTECallAvailSyncStatus() {
        }
    }

    public ImsCallSessionImplBase createCallSession(ImsCallProfile profile) {
        logi("createCallSessionInterface->profile:" + profile);
        return this.mImsService.createCallSessionInternal(this.mServiceId, profile);
    }

    public ImsCallSessionImplBase createCallSessionInternal(ImsCallProfile profile) {
        if (this.mImsServiceCallTracker != null) {
            return this.mImsServiceCallTracker.createCallSession(profile);
        }
        return null;
    }

    public int shouldProcessCall(String[] uris) {
        return 0;
    }

    public void changeEnabledCapabilities(CapabilityChangeRequest request, ImsFeature.CapabilityCallbackProxy c) {
        int newVoLTESetting;
        List<CapabilityChangeRequest.CapabilityPair> enableCap = request.getCapabilitiesToEnable();
        List<CapabilityChangeRequest.CapabilityPair> disableCap = request.getCapabilitiesToDisable();
        logi("changeEnabledCapabilities->enableCap:" + enableCap + "/n disableCap:" + disableCap);
        boolean isVideoCapabilityChanged = false;
        synchronized (this.mDeviceVolteCapabilities) {
            Iterator<CapabilityChangeRequest.CapabilityPair> it = enableCap.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                CapabilityChangeRequest.CapabilityPair pair = it.next();
                if (pair.getRadioTech() == 0) {
                    this.mDeviceVolteCapabilities.addCapabilities(pair.getCapability());
                } else if (pair.getRadioTech() == 1) {
                    this.mDeviceVowifiCapabilities.addCapabilities(pair.getCapability());
                }
            }
            for (CapabilityChangeRequest.CapabilityPair pair2 : disableCap) {
                if (pair2.getRadioTech() == 0) {
                    this.mDeviceVolteCapabilities.removeCapabilities(pair2.getCapability());
                } else if (pair2.getRadioTech() == 1) {
                    this.mDeviceVowifiCapabilities.removeCapabilities(pair2.getCapability());
                }
            }
            if (this.mIsC2kMode) {
                logi("changeEnabledCapabilities: escape c2k mode for volte switch changed");
                this.mIsC2kMode = false;
            }
            if (this.mDeviceVolteCapabilities.isCapable(1)) {
                logd("changeEnabledCapabilities-> setImsVoiceCallAvailability on");
                newVoLTESetting = 1;
            } else {
                newVoLTESetting = 0;
            }
            if (this.VoLTECallAvailSync != 1) {
                this.currentVoLTESetting = newVoLTESetting;
                setVoLTECallAvailablity();
            } else if (newVoLTESetting == this.currentVoLTESetting) {
                this.pendingVoLTESetting = -1;
            } else {
                this.pendingVoLTESetting = newVoLTESetting;
            }
            boolean newVideoCapabilityEnabled = this.mDeviceVolteCapabilities.isCapable(2);
            boolean newVowifiCapabilityEnabled = this.mDeviceVowifiCapabilities.isCapable(2);
            boolean oldVideoCapabilityEnabled = this.mVolteCapabilities.isCapable(2);
            boolean oldVowifiCapabilityEnabled = this.mVowifiCapabilities.isCapable(2);
            if (oldVideoCapabilityEnabled != newVideoCapabilityEnabled || oldVowifiCapabilityEnabled != newVowifiCapabilityEnabled) {
                isVideoCapabilityChanged = true;
                logd("changeEnabledCapabilities->newVideoCapabilityEnabled:" + newVideoCapabilityEnabled);
            }
        }
        if (isVideoCapabilityChanged) {
            updateImsFeatures(this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
        }
    }

    public ImsSmsImplBase getSmsImplementation() {
        logi("getSmsImplementation mDSSms " + this.mDSSms);
        if (this.mDSSms != null) {
            return this.mDSSms.getSmsImplementation(this.mServiceId - 1, this.mImsRadioInterface);
        }
        logw("getSmsImplementation mWifiService is null");
        return new ImsSmsImplBase();
    }

    public ImsServiceImpl(int phoneId, Context mockContext, ImsRegister mockImsRegister, ImsRadioInterface mockImsRadioInterface) {
        this.mServiceClass = 1;
        this.mImsRegisterListeners = new ConcurrentHashMap<>();
        this.mImsRegister = null;
        this.mListeners = new ArrayList<>();
        this.mTelephonyCallback = null;
        this.mLastRegisterTM = null;
        this.mUris = new String[0];
        this.mNetworkRATPrefer = 0;
        this.mServiceState = 3;
        this.mIsUtDisableByNetWork = false;
        this.mVolteCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mVowifiCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mDeviceVolteCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mDeviceVowifiCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mCurrentImsFeature = -1;
        this.VoLTECallAvailSync = 0;
        this.currentVoLTESetting = -1;
        this.pendingVoLTESetting = -1;
        this.mSubId = -1;
        this.mIsVoltePdnActive = false;
        this.mIsVoWifiAttached = false;
        this.mLatestTransport = -1;
        this.mImsRegisterRat = -1;
        this.mNetworkCallback = null;
        this.mNetworkRequest = null;
        this.mIsC2kMode = false;
        this.mEnabledFeatures = new int[]{-1, -1, -1, -1, -1, -1, -1, -1};
        this.mDisabledFeatures = new int[]{-1, -1, -1, -1, -1, -1, -1, -1};
        this.mPhoneId = phoneId;
        this.mContext = mockContext;
        this.mImsRadioInterface = mockImsRadioInterface;
        this.mImsRegister = mockImsRegister;
    }

    public ImsServiceImpl(int phoneId, Context context, ImsService imsService, ImsRadioInterface radioInterface, SuppSvcNetworkManager suppSvcNetworkManager) {
        this.mServiceClass = 1;
        this.mImsRegisterListeners = new ConcurrentHashMap<>();
        this.mImsRegister = null;
        this.mListeners = new ArrayList<>();
        this.mTelephonyCallback = null;
        this.mLastRegisterTM = null;
        this.mUris = new String[0];
        this.mNetworkRATPrefer = 0;
        this.mServiceState = 3;
        this.mIsUtDisableByNetWork = false;
        this.mVolteCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mVowifiCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mDeviceVolteCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mDeviceVowifiCapabilities = new MmTelFeature.MmTelCapabilities();
        this.mCurrentImsFeature = -1;
        this.VoLTECallAvailSync = 0;
        this.currentVoLTESetting = -1;
        this.pendingVoLTESetting = -1;
        this.mSubId = -1;
        this.mIsVoltePdnActive = false;
        this.mIsVoWifiAttached = false;
        this.mLatestTransport = -1;
        this.mImsRegisterRat = -1;
        this.mNetworkCallback = null;
        this.mNetworkRequest = null;
        this.mIsC2kMode = false;
        this.mEnabledFeatures = new int[]{-1, -1, -1, -1, -1, -1, -1, -1};
        this.mDisabledFeatures = new int[]{-1, -1, -1, -1, -1, -1, -1, -1};
        this.mPhoneId = phoneId;
        this.mContext = context;
        this.mImsService = imsService;
        this.mImsRadioInterface = radioInterface;
        this.mServiceId = phoneId + 1;
        this.mImsRegister = new ImsRegister(this.mContext, this.mImsService, this.mImsRadioInterface, this.mServiceId);
        this.mImsServiceState = new ImsServiceState(false, 0);
        this.mImsUtImpl = new ImsUtImpl(this.mImsRadioInterface, context, this, suppSvcNetworkManager);
        this.mImsEcbmImpl = new ImsEcbmImpl();
        this.mImsHandler = new ImsHandler(this.mContext.getMainLooper());
        this.mTelephonyCallback = new ImsServiceTelephonyCallback();
        if (this.mImsServiceCallTracker == null) {
            this.mImsServiceCallTracker = new ImsServiceCallTracker(this.mContext, this.mImsService, this.mImsRadioInterface, null, this.mServiceId, this);
            SessionListListener listListener = new SessionListListener();
            this.mImsServiceCallTracker.addListener(listListener);
        }
        this.mRi = new RadioInteractor(this.mContext);
        this.mDSSms = new DomainSelectionSmsManager(this.mContext);
        Intent intent = new Intent("com.android.ims.IMS_SERVICE_UP");
        intent.putExtra("android:phone_id", this.mPhoneId);
        try {
            this.mContext.sendBroadcast(intent);
        } catch (SecurityException unused) {
            Log.e("ImsServiceImpl", "broadcast IMS_SERVICE_UP failed");
        }
        if (SystemProperties.getBoolean(PROP_OEM_C2K_AUTO_SWITCH_ENABLED, false)) {
            this.mImsRadioInterface.registerForCtccAutoSwitchChanged(this.mImsHandler, EVENT_C2K_AUTO_SWITCH, null);
        }
        this.mImsRadioInterface.registerForImsBearerStateChanged(this.mImsHandler, 112, null);
        this.mImsRadioInterface.registerForImsNetworkStateChanged(this.mImsHandler, 102, null);
        this.mImsRadioInterface.registerForSrvccStateChanged(this.mImsHandler, 105, null);
        this.mImsRadioInterface.registerForAvailable(this.mImsHandler, 118, null);
        this.mImsRadioInterface.registerForOn(this.mImsHandler, 119, null);
        this.mImsRadioInterface.getImsRegistrationState(this.mImsHandler.obtainMessage(102));
        this.mImsRadioInterface.getImsBearerState(this.mImsHandler.obtainMessage(112));
        this.mImsRadioInterface.registerForSubscriberAssociatedUriChanged(this.mImsHandler, EVENT_SUBSCRIBER_ASSOCIATED_URI_CHANGED, null);
        this.mImsRadioInterface.registerForDataCallListChanged(this.mImsHandler, EVENT_UNSOL_DATA_CALL_LIST_CHANGED, null);
        this.mImsRadioInterface.registerForImsEmergencySupport(this.mImsHandler, EVENT_UNSOL_IMS_EMERGENCY_SUPPORT, null);
        this.mImsRadioInterface.registerForVoWifiAttachStateChanged(this.mImsHandler, 129, null);
        this.mImsRadioInterface.registerForImsHandoverStateChanged(this.mImsHandler, 130, null);
        this.mImsRadioInterface.registerForAirPlaneModeExitRequest(this.mImsHandler, 131, null);
        this.mImsRadioInterface.registerForImsErrorCause(this.mImsHandler, 123, null);
        this.mImsRadioInterface.registerForOffOrNotAvailable(this.mImsHandler, 107, null);
        IntentFilter filter = new IntentFilter("android.intent.action.SIM_STATE_CHANGED");
        this.mContext.registerReceiver(new BroadcastReceiver() { // from class: com.spreadtrum.ims.ImsServiceImpl.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent2) {
                String action = intent2.getAction();
                if ("android.intent.action.SIM_STATE_CHANGED".equals(action)) {
                    int phoneId2 = intent2.getIntExtra("phone", Integer.MAX_VALUE);
                    String simState = intent2.getStringExtra("ss");
                    ImsServiceImpl.this.logi("ImsServiceImpl iccReceiver->phoneId:" + phoneId2 + " simState:" + simState);
                    if (!SubscriptionManager.isValidPhoneId(phoneId2) || phoneId2 != ImsServiceImpl.this.mPhoneId) {
                        return;
                    }
                    ImsServiceImpl.this.mImsRegister.sendIccCardChangeEvent();
                    if ("LOADED".equals(simState)) {
                        ImsServiceImpl.this.mImsHandler.obtainMessage(11).sendToTarget();
                        if (SystemProperties.getBoolean("persist.vendor.sys.qostest.enable", false)) {
                            ImsServiceImpl.this.setImsCallParameterSwitch();
                        }
                    }
                    if ("ABSENT".equals(simState)) {
                        ImsServiceImpl.this.mUris = new String[0];
                    }
                    if ("READY".equals(simState)) {
                        ImsServiceImpl.this.mImsRegister.sendRecordsReadyEvent();
                        ImsServiceImpl.this.mImsRadioInterface.getImsBearerState(ImsServiceImpl.this.mImsHandler.obtainMessage(112));
                        ImsServiceImpl.this.mImsRadioInterface.getImsRegistrationState(ImsServiceImpl.this.mImsHandler.obtainMessage(103));
                        ImsServiceImpl.this.initTelephonyCallbackListener();
                    }
                    if ("UNKNOWN".equals(simState) && ImsServiceImpl.this.mImsServiceState.mImsRegistered) {
                        ImsServiceImpl.this.mImsServiceState.mImsRegistered = false;
                        ImsServiceImpl.this.mIsVoltePdnActive = false;
                        ImsServiceImpl.this.mIsVoWifiAttached = false;
                        ImsServiceImpl.this.mLatestTransport = -1;
                        ImsServiceImpl.this.mImsRegisterRat = -1;
                        ImsServiceImpl.this.updateImsRegisterState();
                    }
                }
            }
        }, filter);
        if (ImsUtils.isGoogleDialer(this.mContext)) {
            this.mImsRadioInterface.sendCmdAsyncIms("AT+SPVOLTEENG=234,1,\"0\"", null);
        }
        logi("ImsServiceImpl onCreate->phoneId:" + phoneId);
        initTelephonyCallbackListener();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initTelephonyCallbackListener() {
        logi("initTelephonyCallbackListener");
        if (!SubscriptionManager.isValidPhoneId(this.mPhoneId) || this.mTelephonyCallback == null) {
            return;
        }
        if (this.mLastRegisterTM != null) {
            this.mLastRegisterTM.unregisterTelephonyCallback(this.mTelephonyCallback);
            logi("unregisterTelephonyCallback done subid = " + this.mLastRegisterTM.getSubscriptionId());
        }
        this.mLastRegisterTM = ImsService.getTelephonyManager(this.mServiceId, this.mContext);
        this.mLastRegisterTM.registerTelephonyCallback(this.mContext.getMainExecutor(), this.mTelephonyCallback);
        logi("registerTelephonyCallback done subid = " + this.mLastRegisterTM.getSubscriptionId());
    }

    private class ImsServiceTelephonyCallback extends TelephonyCallback implements TelephonyCallback.ServiceStateListener {
        private ImsServiceTelephonyCallback() {
        }

        @Override // android.telephony.TelephonyCallback.ServiceStateListener
        public void onServiceStateChanged(ServiceState state) {
            ImsServiceImpl.this.logi("onServiceStateChanged");
            ImsServiceImpl.this.handleServiceStateChange(state);
        }
    }

    private void handleImsStateChange(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            Integer responseArray = -1;
            if (ar.result instanceof Integer) {
                responseArray = (Integer) ar.result;
            } else if ((ar.result instanceof int[]) && ((int[]) ar.result).length > 0) {
                int[] connArray = (int[]) ar.result;
                responseArray = Integer.valueOf(connArray[0]);
            }
            logi("EVENT_IMS_STATE_CHANGED-> recv state:" + responseArray.intValue());
            if (responseArray.intValue() == 2) {
                logi("EVENT_IMS_STATE_CHANGED -> not handle IMS_REG_STATE_REGISTERING");
                return;
            }
            this.mImsServiceState.mRegState = responseArray.intValue();
            this.mImsServiceState.mImsRegistered = this.mImsServiceState.mRegState == 1;
            if (this.mImsServiceState.mImsRegistered) {
                this.mImsRegisterRat = this.mLatestTransport;
            }
            this.mImsServiceState.mSrvccState = -1;
            logi("EVENT_IMS_STATE_CHANGED->mRegState = " + this.mImsServiceState.mRegState + " | mSrvccState = " + this.mImsServiceState.mSrvccState);
            reportRegState(this.mImsServiceState.mRegState);
            if ((this.mImsServiceState.mRegState == 0 || this.mImsServiceState.mRegState == 1) && this.VoLTECallAvailSync == 2) {
                logi("EVENT_IMS_STATE_CHANGED -> setVoLTECallAvailablity");
                setVoLTECallAvailablity();
                return;
            }
            return;
        }
        logi("EVENT_IMS_STATE_CHANGED : ar.exception = " + ar.exception + " ar.result:" + ar.result);
    }

    private void reportRegState(int regState) {
        switch (regState) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            default:
                return;
            case 6:
                try {
                    if (this.mListener == null) {
                        logw("reportRegState  mListener is null!");
                        return;
                    }
                    this.mListener.registrationProgressing();
                    synchronized (this.mImsRegisterListeners) {
                        for (IImsRegistrationListener l : this.mImsRegisterListeners.values()) {
                            l.registrationProgressing();
                        }
                        break;
                    }
                    return;
                } catch (RemoteException e) {
                    e.printStackTrace();
                    return;
                }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleServiceStateChange(ServiceState state) {
        if (state != null) {
            logi("handleSSChange -> DataRadioType:" + state.getRilDataRadioTechnology() + ", DataRegState:" + state.getDataRegState());
            logd("handleSSChange -> mImsRegistered:" + this.mImsServiceState.mImsRegistered + ", isVoLteEnabled:" + isVoLteEnabled() + ", isVoLTERegistered:" + ImsManagerEx.isVoLTERegisteredForPhone(this.mServiceId - 1));
            if (state.getDataRegState() == 0 && this.mImsService.isRadioSupportImsService(state.getRilDataRadioTechnology())) {
                if (this.mImsServiceState.mImsRegistered && !isVoWifiEnabled() && (!isVoLteEnabled() || !ImsManagerEx.isVoLTERegisteredForPhone(this.mServiceId - 1))) {
                    logi("handleSSChange ->RAT switched to VoPS radioType:" + state.getRilDataRadioTechnology() + ", mImsRegistered:" + this.mImsServiceState.mImsRegistered + ", isVoLteEnabled:" + isVoLteEnabled());
                    this.mImsRadioInterface.getImsRegistrationState(this.mImsHandler.obtainMessage(102));
                } else if (this.mIsVoltePdnActive || this.mIsVoWifiAttached) {
                    this.mImsRadioInterface.getImsRegistrationState(this.mImsHandler.obtainMessage(102));
                }
                this.mImsRadioInterface.getVideoResolution(this.mImsHandler.obtainMessage(120));
                this.mImsRadioInterface.getSmsBearer(this.mImsHandler.obtainMessage(126));
            } else if (isRadioAvailableForImsService()) {
                logi("handleSSChange -> RAT switched to temp non-VoPS radioType:" + state.getRilDataRadioTechnology() + ", mSrvccState:" + this.mImsServiceState.mSrvccState);
            } else if (isVoLteEnabled() || ImsManagerEx.isVoLTERegisteredForPhone(this.mServiceId - 1) || this.mImsServiceState.mSrvccState == 1 || this.mImsServiceState.mImsRegistered) {
                logi("handleSSChange -> RAT switched to non-VoPS radioType:" + state.getRilDataRadioTechnology() + ", mSrvccState:" + this.mImsServiceState.mSrvccState);
                if (!this.mImsService.isRadioSupportImsService(state.getRilDataRadioTechnology())) {
                    this.mImsServiceState.mSrvccState = -1;
                }
                this.mImsService.setTelephonyProperty(this.mServiceId - 1, "gsm.sys.volte.state", ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
            }
            getSpecialRatcap(state);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetCallAbilityDone(AsyncResult ar) {
        if (ar.exception != null) {
            logi("EVENT_SET_VOICE_CALL_AVAILABILITY_DONE: exception " + ar.exception);
            logd("Set VoLTE Call Availability failure, currentVoLTESetting = " + this.currentVoLTESetting);
        }
        if (this.pendingVoLTESetting != -1) {
            logi("set new VoLTESetting = " + this.pendingVoLTESetting);
            this.currentVoLTESetting = this.pendingVoLTESetting;
            setVoLTECallAvailablity();
            this.pendingVoLTESetting = -1;
            return;
        }
        if (ar.exception != null) {
            this.VoLTECallAvailSync = 2;
            return;
        }
        logi("EVENT_SET_VOICE_CALL_AVAILABILITY_DONE, currentVoLTESetting: " + this.currentVoLTESetting + " mImsRegister.mSimChanged: " + this.mImsRegister.mSimChanged);
        if (this.currentVoLTESetting == 1) {
            boolean z = this.mImsRegister.mSimChanged;
        }
        this.VoLTECallAvailSync = 0;
        this.currentVoLTESetting = -1;
    }

    private void handleImsStateDone(AsyncResult ar) {
        if (ar.exception != null || ar.result == null) {
            logw("EVENT_IMS_STATE_DONE->ar.exception mServiceId:" + this.mServiceId);
            this.mImsServiceState.mImsRegistered = false;
        }
        if (ar.exception == null && ar.result != null) {
            Integer responseArray = -1;
            if (ar.result instanceof Integer) {
                responseArray = (Integer) ar.result;
            } else if ((ar.result instanceof int[]) && ((int[]) ar.result).length > 0) {
                int[] regArray = (int[]) ar.result;
                responseArray = Integer.valueOf(regArray[0]);
            }
            this.mImsServiceState.mRegState = responseArray.intValue();
            this.mImsServiceState.mImsRegistered = this.mImsServiceState.mRegState == 1;
            if (this.mImsServiceState.mImsRegistered) {
                this.mImsRegisterRat = this.mLatestTransport;
            }
        }
        if (this.mImsServiceState.mImsRegistered && this.mIsVoltePdnActive && this.mLatestTransport == 1) {
            sendImsRegistedBroadcast(this.mServiceId - 1);
            this.mImsRadioInterface.getPAU(this.mImsHandler.obtainMessage(127));
        }
        this.mImsService.setTelephonyProperty(this.mServiceId - 1, "gsm.sys.volte.state", (this.mImsServiceState.mImsRegistered && this.mIsVoltePdnActive && isRadioAvailableForImsService()) ? "1" : ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
        updateImsRegisterState();
        logi("EVENT_IMS_STATE_DONE->mServiceState:" + this.mImsServiceState.mImsRegistered);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSrvccStateChange(AsyncResult ar) {
        if (ar.exception == null) {
            int[] ret = (int[]) ar.result;
            if (ret != null && ret.length != 0) {
                this.mImsServiceState.mSrvccState = ret[0];
                if (this.mImsServiceState.mSrvccState == 1) {
                    logi("Srvcc HANDOVER_COMPLETED : mServiceId = " + this.mServiceId);
                    updateImsRegisterState();
                }
                logi("Srvcc state: " + ret[0]);
                return;
            }
            logi("Srvcc error ret: " + Arrays.toString(ret));
            return;
        }
        logi("Srvcc exception: " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGetRatCapNvConfig(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            int[] responseArray = (int[]) ar.result;
            logi("GET_RAT_CAP_NV_CONFIG " + responseArray[0]);
            this.mNetworkRATPrefer = responseArray[0];
            this.mImsRadioInterface.getSpecialRatcap(this.mImsHandler.obtainMessage(124), 0);
            return;
        }
        logi("GET_RAT_CAP_NV_CONFIG ar.exception: " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRadioOffOrNotAvailable() {
        logi("EVENT_RADIO_OFF_OR_NOT_AVAILABLE->mImsRegistered:" + this.mImsServiceState.mImsRegistered);
        if (this.mImsServiceState.mImsRegistered && this.mCurrentImsFeature == 0) {
            this.mImsServiceState.mImsRegistered = false;
            this.mImsService.setTelephonyProperty(this.mServiceId - 1, "gsm.sys.volte.state", ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
            updateImsRegisterState();
        }
    }

    private void handleImsPdnStateChange(AsyncResult ar) {
        if (ar != null) {
            if (ar.exception == null && ar.result != null) {
                Integer responseArray = -1;
                if (ar.result instanceof Integer) {
                    responseArray = (Integer) ar.result;
                } else if ((ar.result instanceof int[]) && ((int[]) ar.result).length > 0) {
                    int[] connArray = (int[]) ar.result;
                    responseArray = Integer.valueOf(connArray[0]);
                }
                logi("handleImsPdnStateChange -> ImsPDNStatus = " + responseArray.intValue());
                VoLTEPdnStatusChange(responseArray.intValue());
                return;
            }
            logw("EVENT_IMS_PND_STATE_CHANGED : ar.exception = " + ar.exception + " ar.result:" + ar.result);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCallAbilitySyncFail() {
        logi("EVENT_RADIO_ON-> mIsC2kMode:" + this.mIsC2kMode);
        if (this.mIsC2kMode) {
            logi("EVENT_RADIO_ON -> escape c2k mode for radio on");
            ImsManager imsManager = ImsManager.getInstance(this.mContext, this.mServiceId - 1);
            if (imsManager != null && imsManager.isEnhanced4gLteModeSettingEnabledByUser()) {
                logi("EVENT_RADIO_ON -> sync user volte switch");
                if (this.VoLTECallAvailSync != 1) {
                    this.currentVoLTESetting = 1;
                    setVoLTECallAvailablity();
                } else {
                    this.pendingVoLTESetting = 1;
                }
            }
            this.mIsC2kMode = false;
            return;
        }
        if (this.VoLTECallAvailSync == 2) {
            logi("sync fail-> setVoLTECallAvailablity");
            setVoLTECallAvailablity();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGetImsCniInfo(AsyncResult ar) {
        if (ar != null && ar.exception == null && ar.result != null) {
            if (this.mImsRadioInterface.isImsRadioVersion2_0()) {
                ImsNetworkInfo info = (ImsNetworkInfo) ar.result;
                logd("EVENT_IMS_GET_IMS_CNI_INFO->info.type: " + info.type + " info.info:" + info.info + " info.age:" + info.age);
            } else {
                vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo info2 = (vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo) ar.result;
                logd("EVENT_IMS_GET_IMS_CNI_INFO->info.type: " + info2.type + " info.info:" + info2.info + " info.age:" + info2.age);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsErrorCauseInfo(AsyncResult ar) {
        if (ar != null && ar.exception == null && ar.result != null) {
            if (this.mImsRadioInterface.isImsRadioVersion2_0()) {
                ImsErrorCauseInfo info = (ImsErrorCauseInfo) ar.result;
                logi("EVENT_IMS_ERROR_CAUSE_INFO->info.type: " + info.type + "info.errCode:" + info.errCode + "info.errDescription:" + info.errDescription);
                onImsErrCauseInfoChange(info.type, info.errCode, info.errDescription);
                return;
            } else {
                vendor.sprd.hardware.radio.ims.V1_0.ImsErrorCauseInfo info2 = (vendor.sprd.hardware.radio.ims.V1_0.ImsErrorCauseInfo) ar.result;
                logi("EVENT_IMS_ERROR_CAUSE_INFO->info.type: " + info2.type + "info.errCode:" + info2.errCode + "info.errDescription:" + info2.errDescription);
                onImsErrCauseInfoChange(info2.type, info2.errCode, info2.errDescription);
                return;
            }
        }
        if (ar != null) {
            logw("EVENT_IMS_REGISTER_SPIMS_REASON: ar.exception" + ar.exception + " ar.result: " + ar.result);
        } else {
            logi("EVENT_IMS_REGISTER_SPIMS_REASON: ar == null");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGetRatCapResault(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            int[] responseArray = (int[]) ar.result;
            logi("EVENT_GET_RAT_CAP_RESULT " + responseArray[0]);
            setUtDisableByNetWork(responseArray[0] == 1);
            updateImsFeatures(this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
            return;
        }
        logw("EVENT_GET_RAT_CAP_RESULT ar.exception: " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGetPAU(AsyncResult ar) {
        logi("EVENT_IMS_GET_PAU");
        if (ar != null && ar.exception == null && ar.result != null) {
            String pau = (String) ar.result;
            this.mUris = pau.split(",");
            this.mImsService.getRegistration(this.mPhoneId).notifySubscriberAssociatedUriChanged(this.mUris);
        } else if (ar != null) {
            logi("EVENT_IMS_GET_PAU ar.exception: " + ar.exception);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleC2kAutoSwitch(AsyncResult ar) {
        if (ar != null && ar.exception == null && (ar.result instanceof Integer)) {
            Integer responseArray = (Integer) ar.result;
            logi("EVENT_C2K_AUTO_SWITCH -> recv state:" + responseArray.intValue());
            logi("EVENT_C2K_AUTO_SWITCH -> mIsC2kMode:" + this.mIsC2kMode);
            if (responseArray.intValue() == 0 && !this.mIsC2kMode) {
                if (this.VoLTECallAvailSync != 1) {
                    this.currentVoLTESetting = 0;
                    setVoLTECallAvailablity();
                } else if (this.currentVoLTESetting != 0) {
                    this.pendingVoLTESetting = 0;
                } else {
                    this.pendingVoLTESetting = -1;
                }
                this.mIsC2kMode = true;
                logi("EVENT_C2K_AUTO_SWITCH -> turn off volte for c2k mode");
            }
            if (responseArray.intValue() == 1 && this.mIsC2kMode) {
                ImsManager imsManager = ImsManager.getInstance(this.mContext, this.mServiceId - 1);
                if (imsManager != null && imsManager.isEnhanced4gLteModeSettingEnabledByUser()) {
                    logi("EVENT_C2K_AUTO_SWITCH -> sync user volte switch");
                    if (this.VoLTECallAvailSync != 1) {
                        this.currentVoLTESetting = 1;
                        setVoLTECallAvailablity();
                    } else {
                        this.pendingVoLTESetting = 1;
                    }
                }
                this.mIsC2kMode = false;
                return;
            }
            return;
        }
        if (ar != null) {
            logi("EVENT_C2K_AUTO_SWITCH: ar.exception" + ar.exception);
        } else {
            logi("EVENT_C2K_AUTO_SWITCH: ar is null");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetupDataCall(AsyncResult ar, Message msg) {
        logi("handleSetupDataCall");
        AsyncResult ar2 = (AsyncResult) msg.obj;
        Messenger messengerForParcel = (Messenger) ar2.userObj;
        if (messengerForParcel == null) {
            logi("messengerForParcel is null, return.");
            return;
        }
        Message messengeForParcel = Message.obtain();
        messengeForParcel.what = msg.arg1;
        if (ar2.exception != null) {
            Bundle bundleForError = new Bundle();
            bundleForError.putBoolean("hasException", true);
            messengeForParcel.setData(bundleForError);
        } else if (ar2.exception == null && ar2.result != null) {
            DataCallResponse Infor = (DataCallResponse) ar2.result;
            Bundle bundleForParcel = new Bundle();
            bundleForParcel.putParcelable("result", Infor);
            messengeForParcel.setData(bundleForParcel);
        } else {
            Bundle bundleForParcel2 = new Bundle();
            bundleForParcel2.putParcelable("result", null);
            messengeForParcel.setData(bundleForParcel2);
        }
        try {
            messengerForParcel.send(messengeForParcel);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeactiveDataCall(AsyncResult ar, Message msg) {
        logi("handleDeactiveDataCall");
        Messenger messengerForInt = (Messenger) ar.userObj;
        if (messengerForInt == null) {
            logi("messengerForInt is null, return.");
            return;
        }
        Message messageForInt = Message.obtain();
        messageForInt.what = msg.arg1;
        if (ar.exception != null) {
            Bundle bundleForDeactiveError = new Bundle();
            bundleForDeactiveError.putBoolean("hasException", true);
            messageForInt.setData(bundleForDeactiveError);
        } else if (ar.exception == null && ar.result != null) {
            int result = ((int[]) ar.result)[0];
            Bundle bundleForInt = new Bundle();
            bundleForInt.putInt("result", result);
            messageForInt.setData(bundleForInt);
        } else {
            Bundle bundleForInt2 = new Bundle();
            bundleForInt2.putInt("result", -1);
            messageForInt.setData(bundleForInt2);
        }
        try {
            messengerForInt.send(messageForInt);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void handleEnableExceptionEvents(AsyncResult ar) {
        if (ar != null && ar.exception != null && (ar.exception instanceof CommandException) && ar.exception.getCommandError() == CommandException.Error.REQUEST_NOT_SUPPORTED) {
            setImsCallParameterSwitchATCmd();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUnsolDataCallListChanged(AsyncResult ar) {
        logi("handleUnsolDataCallListChanged");
        if (ar != null && ar.exception == null && ar.result != null) {
            List<DataCallResponse> dataResponse = new CopyOnWriteArrayList<>();
            ArrayList<DataCallResponse> infor = (ArrayList) ar.result;
            for (DataCallResponse result : infor) {
                dataResponse.add(convertHalDataCallResult(result));
            }
            this.mImsService.notifyUnsolImsDataCallListChanged(this.mPhoneId, dataResponse);
            return;
        }
        logi("handleUnsolDataCallListChanged has exception !");
    }

    public static DataCallResponse convertHalDataCallResult(DataCallResponse result) {
        if (result == null) {
            return null;
        }
        return new DataCallResponse.Builder().setCause(result.getCause()).setRetryDurationMillis(result.getSuggestedRetryTime()).setId(result.getId()).setLinkStatus(result.getLinkStatus()).setProtocolType(result.getProtocolType()).setInterfaceName(result.getInterfaceName()).setAddresses(result.getAddresses()).setDnsAddresses(result.getDnsAddresses()).setGatewayAddresses(result.getGatewayAddresses()).setPcscfAddresses(result.getPcscfAddresses()).setMtu(Math.max(result.getMtuV4(), result.getMtuV6())).setMtuV4(result.getMtuV4()).setMtuV6(result.getMtuV6()).setHandoverFailureMode(result.getHandoverFailureMode()).setPduSessionId(result.getPduSessionId()).setDefaultQos(result.getDefaultQos()).setQosBearerSessions(result.getQosBearerSessions()).setSliceInfo(result.getSliceInfo()).setTrafficDescriptors(result.getTrafficDescriptors()).build();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGetImsUserAgent(AsyncResult ar) {
        if (ar != null && ar.exception == null && ar.result != null) {
            String useragent = (String) ar.result;
            logi("EVENT_GET_IMS_USER_AGENT:" + useragent);
        } else if (ar != null) {
            logw("EVENT_GET_IMS_USER_AGENT ar.exception: " + ar.exception);
        }
    }

    private void handleVoWifiAttachStateChange(AsyncResult ar) {
        if (ar != null && ar.exception == null && ar.result != null && (ar.result instanceof Integer)) {
            int state = ((Integer) ar.result).intValue();
            VoWifiAttachStateChange(state);
        } else if (ar != null) {
            logi("EVENT_VOWIFI_ATTACH_STATE_CHANGED: ar.exception" + ar.exception + " ar.result: " + ar.result);
        } else {
            logi("EVENT_VOWIFI_ATTACH_STATE_CHANGED: ar is null");
        }
    }

    private void handleImsHandoverStatusChange(AsyncResult ar) {
        if (ar != null && ar.exception == null && ar.result != null && (ar.result instanceof int[])) {
            int[] responseArray = (int[]) ar.result;
            int type = responseArray[0];
            int status = responseArray[1];
            logi("EVENT_IMS_HANDOVER_STATUS_CHANGED->type:" + type + " status:" + status);
            imsHandoverStatusChange(type, status);
            return;
        }
        if (ar != null) {
            logi("EVENT_IMS_HANDOVER_STATUS_CHANGED ar.exception: " + ar.exception);
        }
    }

    private void handleAirplaneModeExitRequest(AsyncResult ar) {
        if (ar != null && ar.exception == null) {
            logi("EVENT_AIRPLANE_MODE_EXIT_REQ");
            boolean isAirplaneModeOn = Settings.Global.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) > 0;
            if (isAirplaneModeOn) {
                if (getCarrierBooleanByKey("show_alternative_service_error_dialog", false)) {
                    terminateVolteCall(111);
                    return;
                }
                logi("EVENT_AIRPLANE_MODE_EXIT_REQ-> turn off APM");
                ConnectivityManager cm = (ConnectivityManager) this.mContext.getSystemService("connectivity");
                if (cm == null) {
                    logd("EVENT_AIRPLANE_MODE_EXIT_REQ ConnectivityManager is null.");
                    return;
                } else {
                    cm.setAirplaneMode(false);
                    return;
                }
            }
            return;
        }
        if (ar != null) {
            logi("EVENT_AIRPLANE_MODE_EXIT_REQ ar.exception: " + ar.exception);
        }
    }

    private void handleSubscriberAssociatedUriChanged(AsyncResult ar) {
        if (ar != null && ar.exception == null) {
            logi("EVENT_SUBSCRIBER_ASSOCIATED_URI_CHANGED");
            this.mUris = (String[]) ar.result;
            this.mImsService.getRegistration(this.mPhoneId).notifySubscriberAssociatedUriChanged(this.mUris);
        } else if (ar != null) {
            logi("EVENT_SUBSCRIBER_ASSOCIATED_URI_CHANGED ar.exception: " + ar.exception);
        }
    }

    private void handleGetImsEmergencySupport(AsyncResult ar, Message msg) {
        logi("handleGetImsEmergencySupport");
        Messenger messengerForInt = (Messenger) ar.userObj;
        if (messengerForInt == null) {
            logi("messengerForInt is null, return.");
            return;
        }
        Message messageForInt = Message.obtain();
        messageForInt.what = msg.arg1;
        if (ar.exception != null) {
            Bundle bundleForDeactiveError = new Bundle();
            bundleForDeactiveError.putBoolean("hasException", true);
            messageForInt.setData(bundleForDeactiveError);
        } else if (ar.exception == null && ar.result != null) {
            int result = ((int[]) ar.result)[0];
            Bundle bundleForInt = new Bundle();
            bundleForInt.putInt("result", result);
            messageForInt.setData(bundleForInt);
        } else {
            Bundle bundleForInt2 = new Bundle();
            bundleForInt2.putInt("result", -1);
            messageForInt.setData(bundleForInt2);
        }
        try {
            messengerForInt.send(messageForInt);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void handleUnsolImsEmergencySupport(AsyncResult ar) {
        logi("handleUnsolImsEmergencySupport");
        if (ar.result == null || ar.exception != null) {
            logi("EVENT_UNSOL_IMS_EMERGENCY_SUPPORT has exception");
            return;
        }
        Integer resultArray = -1;
        if (ar.result instanceof Integer) {
            resultArray = (Integer) ar.result;
        } else if ((ar.result instanceof int[]) && ((int[]) ar.result).length > 0) {
            int[] connArray = (int[]) ar.result;
            resultArray = Integer.valueOf(connArray[0]);
        }
        this.mImsService.notifyUnsolImsEmergencySupport(this.mPhoneId, resultArray.intValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsIccEvent(Message msg) {
        switch (msg.what) {
            case 11:
                onRecordsLoaded();
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsRegEvent(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        switch (msg.what) {
            case 102:
                this.mImsRadioInterface.getImsRegistrationState(this.mImsHandler.obtainMessage(103));
                handleImsStateChange(ar);
                break;
            case 103:
                handleImsStateDone(ar);
                break;
            case 112:
                handleImsPdnStateChange(ar);
                break;
            case 129:
                handleVoWifiAttachStateChange(ar);
                break;
            case 130:
                handleImsHandoverStatusChange(ar);
                break;
            case 131:
                handleAirplaneModeExitRequest(ar);
                break;
            case EVENT_SUBSCRIBER_ASSOCIATED_URI_CHANGED /* 133 */:
                handleSubscriberAssociatedUriChanged(ar);
                break;
            case EVENT_GET_IMS_EMERGENCY_SUPPORT /* 140 */:
                logi("EVENT_GET_IMS_EMERGENCY_SUPPORT");
                handleGetImsEmergencySupport(ar, msg);
                break;
            case EVENT_UNSOL_IMS_EMERGENCY_SUPPORT /* 141 */:
                logi("EVENT_UNSOL_IMS_EMERGENCY_SUPPORT");
                handleUnsolImsEmergencySupport(ar);
                break;
        }
    }

    public class ImsHandler extends Handler {
        public ImsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsServiceImpl.this.logd("handleMessage msg=" + msg);
            AsyncResult ar = (AsyncResult) msg.obj;
            ImsServiceImpl.this.handleImsIccEvent(msg);
            ImsServiceImpl.this.handleImsRegEvent(msg);
            switch (msg.what) {
                case 105:
                    ImsServiceImpl.this.handleSrvccStateChange(ar);
                    break;
                case 107:
                    ImsServiceImpl.this.handleRadioOffOrNotAvailable();
                    break;
                case 108:
                    ImsServiceImpl.this.handleSetCallAbilityDone(ar);
                    break;
                case 118:
                    ImsServiceImpl.this.logi("EVENT_RADIO_AVAILABLE");
                    ImsServiceImpl.this.handleCallAbilitySyncFail();
                    break;
                case 119:
                    ImsServiceImpl.this.logi("EVENT_RADIO_ON");
                    ImsServiceImpl.this.handleCallAbilitySyncFail();
                    break;
                case 120:
                    ImsServiceImpl.this.setVideoResolution(ar);
                    break;
                case 121:
                    ImsServiceImpl.this.handleGetRatCapNvConfig(ar);
                    break;
                case 122:
                    ImsServiceImpl.this.handleGetImsCniInfo(ar);
                    break;
                case 123:
                    ImsServiceImpl.this.handleImsErrorCauseInfo(ar);
                    break;
                case 124:
                    ImsServiceImpl.this.handleGetRatCapResault(ar);
                    break;
                case 126:
                    ImsServiceImpl.this.setSmsOverIp(ar);
                    break;
                case 127:
                    ImsServiceImpl.this.handleGetPAU(ar);
                    break;
                case 128:
                    ImsServiceImpl.this.logi("EVENT_GET_IMS_USER_AGENT");
                    ImsServiceImpl.this.handleGetImsUserAgent(ar);
                    break;
                case ImsServiceImpl.EVENT_C2K_AUTO_SWITCH /* 136 */:
                    ImsServiceImpl.this.handleC2kAutoSwitch(ar);
                    break;
                case ImsServiceImpl.EVENT_SET_UP_IMS_DATA_CALL /* 137 */:
                    ImsServiceImpl.this.logi("EVENT_SET_UP_IMS_DATA_CALL");
                    ImsServiceImpl.this.handleSetupDataCall(ar, msg);
                    break;
                case ImsServiceImpl.EVENT_DEACTIVE_IMS_DATA_CALL /* 138 */:
                    ImsServiceImpl.this.logi("EVENT_DEACTIVE_IMS_DATA_CALL");
                    ImsServiceImpl.this.handleDeactiveDataCall(ar, msg);
                    break;
                case ImsServiceImpl.EVENT_UNSOL_DATA_CALL_LIST_CHANGED /* 139 */:
                    ImsServiceImpl.this.handleUnsolDataCallListChanged(ar);
                    break;
                case ImsServiceImpl.EVENT_ENABLE_EXCEPTION_EVENTS /* 142 */:
                    ImsServiceImpl.this.logi("EVENT_ENABLE_EXCEPTION_EVENTS");
                    ImsServiceImpl.this.handleEnableExceptionEvents(ar);
                    break;
            }
        }
    }

    public int startSession(PendingIntent incomingCallIntent, IImsRegistrationListener listener) {
        this.mIncomingCallIntent = incomingCallIntent;
        this.mListener = listener;
        if (this.mImsServiceCallTracker == null) {
            this.mImsServiceCallTracker = new ImsServiceCallTracker(this.mContext, this.mImsService, this.mImsRadioInterface, this.mIncomingCallIntent, this.mServiceId, this);
            SessionListListener listListener = new SessionListListener();
            this.mImsServiceCallTracker.addListener(listListener);
        }
        try {
            this.mEnabledFeatures[0] = -1;
            this.mEnabledFeatures[1] = -1;
            this.mEnabledFeatures[2] = -1;
            this.mEnabledFeatures[3] = -1;
            this.mListener.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
            synchronized (this.mImsRegisterListeners) {
                for (IImsRegistrationListener l : this.mImsRegisterListeners.values()) {
                    try {
                        l.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }
            setFeatureState(2);
        } catch (RemoteException e2) {
            e2.printStackTrace();
        }
        return this.mServiceId;
    }

    private void sendImsRegistedBroadcast(int phoneId) {
        Intent intent = new Intent(VOLTE_REGISTED_BROADCAST);
        intent.putExtra("android:phone_id", phoneId);
        intent.setFlags(32);
        intent.setComponent(new ComponentName(VOLTE_REGISTED_PAC_NAME, VOLTE_REGISTED_CLASSNAME));
        try {
            this.mContext.sendBroadcast(intent, Manifest.permission.IMS_COMMON);
        } catch (SecurityException unused) {
            logw("sendImsRegistedBroadcast failed");
        }
    }

    public int getFeatureState() {
        return 2;
    }

    public void addRegistrationListener(IImsRegistrationListener listener) {
        if (listener == null) {
            logw("addRegistrationListener->Listener is null!");
            Thread.dumpStack();
            return;
        }
        synchronized (this.mImsRegisterListeners) {
            if (!this.mImsRegisterListeners.keySet().contains(listener.asBinder())) {
                this.mImsRegisterListeners.put(listener.asBinder(), listener);
            } else {
                logi("Listener already add :" + listener);
            }
        }
    }

    public void removeRegistrationListener(IImsRegistrationListener listener) {
        if (listener == null) {
            logw("removeRegistrationListener->Listener is null!");
            Thread.dumpStack();
            return;
        }
        synchronized (this.mImsRegisterListeners) {
            if (this.mImsRegisterListeners.keySet().contains(listener.asBinder())) {
                this.mImsRegisterListeners.remove(listener.asBinder());
            } else {
                logi("Listener already add :" + listener);
            }
        }
    }

    public ImsCallProfile createCallProfile(int callSessionType, int callType) {
        return new ImsCallProfile(callSessionType, callType);
    }

    public IImsUt getUtInterface() {
        return this.mImsUtImpl.getInterface();
    }

    public void turnOnIms() {
        logd("turnOnIms.");
    }

    public void turnOffIms() {
        logd("turnOffIms.");
    }

    public IImsEcbm getEcbmInterface() {
        return this.mImsEcbmImpl;
    }

    public void setUiTtyMode(int uiTtyMode, Message onComplete) {
    }

    public void onFeatureRemoved() {
    }

    public IImsMmTelFeature onCreateImsFeature() {
        logi("onCreateImsFeature.");
        return getBinder();
    }

    public int open(int serviceClass, PendingIntent incomingCallIntent, IImsRegistrationListener listener) {
        this.mServiceClass = serviceClass;
        this.mIncomingCallIntent = incomingCallIntent;
        this.mListener = listener;
        if (this.mImsServiceCallTracker == null) {
            this.mImsServiceCallTracker = new ImsServiceCallTracker(this.mContext, this.mImsService, this.mImsRadioInterface, this.mIncomingCallIntent, this.mServiceId, this);
            SessionListListener listListener = new SessionListListener();
            this.mImsServiceCallTracker.addListener(listListener);
        }
        try {
            this.mEnabledFeatures[0] = -1;
            this.mEnabledFeatures[1] = -1;
            this.mEnabledFeatures[2] = -1;
            this.mEnabledFeatures[3] = -1;
            this.mListener.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
            synchronized (this.mImsRegisterListeners) {
                for (IImsRegistrationListener l : this.mImsRegisterListeners.values()) {
                    try {
                        l.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (RemoteException e2) {
            e2.printStackTrace();
        }
        setFeatureState(2);
        return this.mServiceId;
    }

    public void close() {
    }

    public void setRegistrationListener(IImsRegistrationListener listener) {
        this.mListener = listener;
    }

    public ImsUtImpl getUtImpl() {
        return this.mImsUtImpl;
    }

    private void onRecordsLoaded() {
        logd("onRecordsLoaded");
        if (this.mIsC2kMode) {
            logi("onRecordsLoaded: escape c2k mode for records loaded");
            this.mIsC2kMode = false;
        }
        if (SystemProperties.getBoolean(PROP_RADIO_IMSUA_SETTING, false)) {
            this.mImsRadioInterface.getImsUserAgent(this.mImsHandler.obtainMessage(128));
            return;
        }
        String useragent = getImsUAFromCC(this.mServiceId, CarrierConfigStrings.KEY_CARRIER_IMS_USER_AGENT, this.mContext);
        logd("useragent = " + useragent);
        if (!TextUtils.isEmpty(useragent)) {
            this.mImsRadioInterface.setCarrierImsUserAgent(useragent, null);
        }
    }

    private String getSimOperator() {
        TelephonyManager tm = ImsService.getTelephonyManager(this.mServiceId, this.mContext);
        String operator = tm.getSimOperator(ImsService.getSubIdByServiceId(this.mServiceId));
        return operator == null ? "" : operator;
    }

    public int getServiceId() {
        return this.mServiceId;
    }

    public boolean isImsRegisterState() {
        if (!this.mImsServiceState.mImsRegistered || this.mImsServiceState.mSrvccState == 1) {
            return false;
        }
        if (this.mImsServiceState.mSrvccState != 2) {
            int i = this.mImsServiceState.mSrvccState;
        }
        return true;
    }

    public int getSrvccState() {
        return this.mImsServiceState.mSrvccState;
    }

    public void setVideoResolution(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            int[] videoResolution = (int[]) ar.result;
            logi("EVENT_GET_VIDEO_RESOLUTION from NV: " + videoResolution[0]);
            this.mImsService.getImsConfig(this.mPhoneId).sendVideoQualitytoIMS(videoResolution[0]);
        }
    }

    public void setSmsOverIp(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            int[] smsType = (int[]) ar.result;
            logi("ImsServiceImpl ==> setSmsOverIp mDefaultSmsOverIp = " + smsType[0]);
            this.mImsService.getImsConfig(this.mPhoneId).configSmsBearer(smsType[0]);
        }
    }

    class SessionListListener implements ImsServiceCallTracker.SessionListListener {
        SessionListListener() {
        }

        @Override // com.spreadtrum.ims.ImsServiceCallTracker.SessionListListener
        public void onSessionConnected(ImsCallSessionImpl callSession) {
        }

        @Override // com.spreadtrum.ims.ImsServiceCallTracker.SessionListListener
        public void onSessionDisonnected(ImsCallSessionImpl callSession) {
            if (ImsServiceImpl.this.mImsServiceCallTracker.isSessionListEmpty()) {
                ImsServiceImpl.this.setSrvccState(-1);
            }
        }
    }

    public void addListener(Listener listener) {
        if (listener == null) {
            logi("addListener-> listener is null!");
        } else if (!this.mListeners.contains(listener)) {
            this.mListeners.add(listener);
        } else {
            logi("addListener-> listener already add!");
        }
    }

    public void removeListener(Listener listener) {
        if (listener == null) {
            logi("removeListener-> listener is null!");
        } else if (this.mListeners.contains(listener)) {
            this.mListeners.remove(listener);
        } else {
            logi("addListener-> listener already remove!");
        }
    }

    public void notifyVoWifiAttachStateChange(int state) {
        for (Listener listener : this.mListeners) {
            listener.onVoWifiAttachStateChange(this.mServiceId, state);
        }
    }

    public boolean isImsRegistered() {
        return this.mImsServiceState.mImsRegistered;
    }

    public ImsRegister getImsRegister() {
        return this.mImsRegister;
    }

    public void notifyImsRegister(boolean isRegistered, boolean isVolte, boolean isWifiRegistered) {
        this.mImsService.notifyImsRegistration(this.mServiceId, isRegistered, isVolte);
        logi("notifyImsRegister->isRegistered:" + isRegistered + " isWifiRegistered:" + isWifiRegistered + " isImsEnabled():" + this.mImsService.isImsEnabled() + " mImsService.isPrimaryCardVoLTEEnabled():" + this.mImsService.isPrimaryCardVoLTEEnabled() + " mImsService.isVoWifiEnabled():" + this.mImsService.isVoWifiEnabled());
        this.mImsService.setTelephonyProperty(this.mServiceId - 1, "gsm.sys.vowifi.state", isWifiRegistered ? "1" : ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
        if (this.mListener == null) {
            logi("notifyImsRegister->mListener is null!");
            return;
        }
        try {
            if (isRegistered) {
                this.mListener.registrationConnected();
            } else {
                this.mListener.registrationDisconnected(new ImsReasonInfo());
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        synchronized (this.mImsRegisterListeners) {
            for (IImsRegistrationListener l : this.mImsRegisterListeners.values()) {
                if (isRegistered) {
                    try {
                        l.registrationConnected();
                    } catch (RemoteException e2) {
                        e2.printStackTrace();
                    }
                } else {
                    l.registrationDisconnected(new ImsReasonInfo());
                }
            }
        }
    }

    public void sendIncomingCallIntent(ImsCallSessionImplBase c, String callId, boolean unknownSession, boolean isVolteCall) {
        ImsService.CallRatState callRatState;
        Bundle extras = new Bundle();
        extras.putBoolean("android:ussd", false);
        extras.putBoolean("android:isUnknown", unknownSession);
        logi("sendIncomingCallIntent-> " + (isVoLteEnabled() ? "startVolteCall" : "startVoWifiCall"));
        if (this.mCurrentImsFeature == 2) {
            callRatState = ImsService.CallRatState.CALL_VOWIFI;
        } else {
            callRatState = this.mCurrentImsFeature == 0 ? ImsService.CallRatState.CALL_VOLTE : ImsService.CallRatState.CALL_NONE;
        }
        setCallRatType(callRatState);
        try {
            notifyIncomingCall(c, callId, extras);
        } catch (IllegalStateException e) {
            terminateVolteCall();
            e.printStackTrace();
        } catch (RuntimeException e2) {
            terminateVolteCall();
            e2.printStackTrace();
        }
    }

    public String[] getPAU() {
        logd("getPAU mUris = ");
        return this.mUris;
    }

    public void onImsCallEnd() {
        this.mImsService.onImsCallEnd(this.mServiceId);
    }

    public void notifyWifiCalling(boolean inCall) {
        this.mImsRadioInterface.notifyVoWifiCallStateChanged(inCall, null);
    }

    public void notifyDataRouter() {
        logi("notifyDataRouter");
        this.mImsRadioInterface.notifyDataRouter(null);
    }

    public boolean isVolteSessionListEmpty() {
        if (this.mImsServiceCallTracker == null) {
            return false;
        }
        logi("isSessionListEmpty: " + this.mImsServiceCallTracker.isSessionListEmpty() + " hasConferenceSession: " + this.mImsServiceCallTracker.hasConferenceSession());
        return this.mImsServiceCallTracker.isSessionListEmpty() && !this.mImsServiceCallTracker.hasConferenceSession();
    }

    public void updateImsFeatures(boolean volteEnable, boolean wifiEnable) {
        logi("updateImsFeatures->volteEnable:" + volteEnable + " wifiEnable:" + wifiEnable + " id:" + this.mServiceId);
        ImsManager imsManager = ImsManager.getInstance(this.mContext, this.mPhoneId);
        synchronized (this.mVolteCapabilities) {
            try {
                if (volteEnable) {
                    this.mEnabledFeatures[0] = 0;
                    this.mVolteCapabilities.addCapabilities(1);
                    if (imsManager.isVtEnabledByUser() && imsManager.isVtEnabledByPlatform()) {
                        this.mEnabledFeatures[1] = 1;
                        this.mVolteCapabilities.addCapabilities(2);
                    } else {
                        this.mEnabledFeatures[1] = -1;
                        this.mVolteCapabilities.removeCapabilities(2);
                    }
                } else {
                    this.mEnabledFeatures[0] = -1;
                    this.mEnabledFeatures[1] = -1;
                    this.mVolteCapabilities.removeCapabilities(1);
                    this.mVolteCapabilities.removeCapabilities(8);
                    this.mVolteCapabilities.removeCapabilities(2);
                }
                if (wifiEnable) {
                    this.mEnabledFeatures[2] = 2;
                    this.mVowifiCapabilities.addCapabilities(1);
                    this.mVowifiCapabilities.removeCapabilities(8);
                    if (imsManager.isVtEnabledByUser() && imsManager.isVtEnabledByPlatform()) {
                        this.mEnabledFeatures[3] = 3;
                        this.mVowifiCapabilities.addCapabilities(2);
                    } else {
                        this.mEnabledFeatures[3] = -1;
                        this.mVowifiCapabilities.removeCapabilities(2);
                    }
                } else {
                    this.mVowifiCapabilities.removeCapabilities(1);
                    this.mVowifiCapabilities.removeCapabilities(8);
                    this.mVowifiCapabilities.removeCapabilities(2);
                    this.mEnabledFeatures[2] = -1;
                    this.mEnabledFeatures[3] = -1;
                    this.mEnabledFeatures[5] = -1;
                }
                if (isVolteUtEnable()) {
                    this.mVolteCapabilities.addCapabilities(4);
                    this.mVowifiCapabilities.addCapabilities(4);
                    this.mEnabledFeatures[4] = 4;
                    this.mEnabledFeatures[5] = 5;
                } else {
                    this.mVolteCapabilities.removeCapabilities(4);
                    this.mVowifiCapabilities.removeCapabilities(4);
                    this.mEnabledFeatures[5] = -1;
                    this.mEnabledFeatures[4] = -1;
                }
                if (volteEnable) {
                    notifyCapabilitiesStatusChanged(this.mVolteCapabilities);
                } else if (wifiEnable) {
                    notifyCapabilitiesStatusChanged(this.mVowifiCapabilities);
                }
                synchronized (this.mImsRegisterListeners) {
                    for (IImsRegistrationListener l : this.mImsRegisterListeners.values()) {
                        l.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
                    }
                }
                if (!volteEnable && !wifiEnable) {
                    notifyCapabilitiesStatusChanged(this.mVolteCapabilities);
                }
                if (this.mListener == null) {
                    logi("updateImsFeatures mListener is null!");
                } else {
                    this.mListener.registrationFeatureCapabilityChanged(1, this.mEnabledFeatures, this.mDisabledFeatures);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public void setCallRatType(ImsService.CallRatState state) {
        if (this.mImsServiceCallTracker != null) {
            this.mImsServiceCallTracker.setCallRatType(state);
            logi(" setCallRatType->ok" + state);
        } else {
            logi(" setCallRatType->mImsServiceCallTracker is null");
        }
    }

    public int getVolteRegisterState() {
        logi("getVolteRegisterState->VolteRegisterState:" + this.mImsServiceState.mRegState);
        return this.mImsServiceState.mRegState;
    }

    public void terminateVolteCall() {
        terminateVolteCall(501);
    }

    private void terminateVolteCall(int reason) {
        if (this.mImsServiceCallTracker != null) {
            this.mImsServiceCallTracker.terminateVolteCall(reason);
            logi("terminateVolteCall -> reason: " + reason);
        } else {
            logi("terminateVolteCall -> mImsServiceCallTracker is null");
        }
    }

    public void setSrvccState(int srvccState) {
        this.mImsServiceState.mSrvccState = srvccState;
    }

    public boolean isImsEnabled() {
        return this.mEnabledFeatures[0] == 0 || this.mEnabledFeatures[2] == 2;
    }

    public boolean isVoLteEnabled() {
        return this.mEnabledFeatures[0] == 0;
    }

    public boolean isVoWifiEnabled() {
        return this.mEnabledFeatures[2] == 2;
    }

    public void getSpecialRatcap(ServiceState state) {
        if (state != null && this.mImsRadioInterface != null) {
            if (this.mServiceState != state.getState()) {
                logi("getSpecialRatcap: servaiceState: " + state.getState());
                this.mImsRadioInterface.getSpecialRatcap(this.mImsHandler.obtainMessage(121), -1);
                if (state.getState() == 3) {
                    setUtDisableByNetWork(false);
                    logi("getSpecialRatcap: mIsUtDisableByNetWork: " + this.mIsUtDisableByNetWork);
                }
            }
            this.mServiceState = state.getState();
        }
    }

    public void setUtDisableByNetWork(boolean value) {
        this.mIsUtDisableByNetWork = value;
    }

    public boolean getCarrierCofValueByKey(int sudId, String key) {
        PersistableBundle b;
        logd("getCarrierCofValueByKey sudId = " + sudId + " key = " + key);
        CarrierConfigManager carrierConfig = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (carrierConfig == null || (b = carrierConfig.getConfigForSubId(sudId)) == null || !CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            return false;
        }
        boolean carrierCofValue = b.getBoolean(key, false);
        return carrierCofValue;
    }

    public void onImsErrCauseInfoChange(int type, int errCode, String errDescription) {
        if (getCarrierCofValueByKey(ImsService.getSubIdByServiceId(this.mServiceId), CarrierConfigStrings.KEY_CARRIER_SUPPORT_DISABLE_UT_BY_NETWORK) && type == 2 && errCode == 403) {
            setUtDisableByNetWork(true);
            logd("onImsCsfbReasonInfoChange = " + this.mIsUtDisableByNetWork);
            updateImsFeatures(this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
        }
        if (DO_NOT_SUPPORT_IMS_DESCRIPTION.equals(errDescription)) {
            logi("errDescription is HTTP/1.1 403, setUtDisableByNetWork true.");
            setUtDisableByNetWork(true);
            updateImsFeatures(this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
        }
        if (type == 4) {
            this.mImsRadioInterface.getSpecialRatcap(this.mImsHandler.obtainMessage(124), 0);
        }
    }

    public int getNetworkRATPrefer() {
        return this.mNetworkRATPrefer;
    }

    public boolean isVolteUtEnable() {
        if (this.mIsUtDisableByNetWork) {
            logi("isUtEnable mIsUtDisableByNetWork = " + this.mIsUtDisableByNetWork);
            return false;
        }
        if (this.mNetworkRATPrefer == 0 || this.mNetworkRATPrefer == 1) {
            return true;
        }
        if (this.mNetworkRATPrefer == 3) {
            boolean isUtEnable = isImsEnabled();
            return isUtEnable;
        }
        return false;
    }

    public int getSubId() {
        int[] subIds = SubscriptionManager.getSubId(this.mPhoneId);
        if (subIds == null || subIds.length < 1) {
            return -1;
        }
        int subId = subIds[0];
        return subId;
    }

    public int getCurrentImsFeature() {
        return this.mCurrentImsFeature;
    }

    public void setCurrentImsFeature(int imsFeature) {
        this.mCurrentImsFeature = imsFeature;
    }

    private void setVoLTECallAvailablity() {
        if (this.currentVoLTESetting != -1) {
            this.VoLTECallAvailSync = 1;
            logi("setVoLTECallAvailablity, currentVoLTESetting = " + this.currentVoLTESetting);
            this.mImsRadioInterface.setImsVoiceCallAvailability(this.currentVoLTESetting, this.mImsHandler.obtainMessage(108, Integer.valueOf(this.currentVoLTESetting)));
        }
    }

    public void getImsCNIInfo() {
        this.mImsRadioInterface.getImsCNIInfo(this.mImsHandler.obtainMessage(122));
    }

    public void notifyVoWiFiRegAddress(String address) {
        if (TextUtils.isEmpty(address)) {
            logi("notifyVoWiFiRegAddress, address is null.");
        } else {
            this.mImsRadioInterface.setImsRegAddress(address.contains(".") ? 1 : 2, address, this.mImsHandler.obtainMessage(EVENT_IMS_SET_IMS_REG_ADDRESS));
        }
    }

    public int getCurrentVideoState() {
        return this.mImsServiceCallTracker.getCurrentVideoState();
    }

    public boolean isRadioAvailableForImsService() {
        ServiceState state = ImsService.getTelephonyManager(this.mServiceId, this.mContext).getServiceStateForSubscriber(ImsService.getSubIdByServiceId(this.mServiceId));
        if (state == null || state.getDataRegState() != 0 || !this.mImsService.isRadioSupportImsService(state.getRilDataRadioTechnology())) {
            return false;
        }
        return true;
    }

    public void setPAU(String pau) {
        this.mImsRadioInterface.setPAU(pau, null);
    }

    private String getImsUAFromCC(int serviceId, String key, Context context) {
        PersistableBundle b;
        ImsService.getSubIdByServiceId(serviceId);
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(this.mSubId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            return b.getString(key);
        }
        return "";
    }

    private void VoLTEPdnStatusChange(int state) {
        logi("VoLTEPdnStatusChange --> state = " + state);
        if (state == 1) {
            this.mIsVoltePdnActive = true;
            this.mLatestTransport = 1;
            return;
        }
        this.mIsVoltePdnActive = false;
        if (this.mLatestTransport == 1) {
            if (this.mIsVoWifiAttached) {
                this.mLatestTransport = 2;
            } else {
                this.mLatestTransport = -1;
            }
        }
    }

    private void VoWifiAttachStateChange(int state) {
        logi("VoWifiAttachStateChange --> state = " + state);
        if (state == 1) {
            this.mIsVoWifiAttached = true;
            this.mLatestTransport = 2;
        } else {
            if (state == 2) {
                requestNetwork();
            } else if (this.mIsVoWifiAttached && state == 4) {
                releaseNetwork();
            }
            this.mIsVoWifiAttached = false;
            if (this.mLatestTransport == 2) {
                if (this.mIsVoltePdnActive) {
                    this.mLatestTransport = 1;
                } else {
                    this.mLatestTransport = -1;
                }
            }
            releaseNetwork();
        }
        this.mImsService.notifyVoWiFiAvailableState(this.mPhoneId, this.mIsVoWifiAttached);
        notifyVoWifiAttachStateChange(state);
    }

    private void imsHandoverStatusChange(int type, int status) {
        switch (status) {
            case 0:
                if (type == 1) {
                    logi("IMS Handover to VoWifi fail");
                } else if (type != 2) {
                    logi("imsHandoverStatusChange: Invalid handover type:" + type);
                } else {
                    logi("IMS Handover to VoLTE fail");
                }
                break;
            case 1:
                if (type != 1 && type != 2) {
                    logi("imsHandoverStatusChange: Invalid handover type:" + type);
                } else {
                    logi("IMS Handover succeed,type:" + type);
                    this.mImsRegisterRat = this.mLatestTransport;
                    updateImsRegisterState();
                    setCallRatType(type == 1 ? ImsService.CallRatState.CALL_VOWIFI : ImsService.CallRatState.CALL_VOLTE);
                    if (type == 2) {
                        this.mImsService.showHandoverSuccessToast(this.mServiceId);
                    }
                }
                break;
            case 2:
                if (type == 1) {
                    logi("IMS Handover to VoWifi start");
                } else if (type != 2) {
                    logi("imsHandoverStatusChange: Invalid handover type:" + type);
                } else {
                    logi("IMS Handover to VoLTE start");
                }
                break;
            default:
                logi("imsHandoverStatusChange: Invalid handover status:" + status);
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateImsRegisterState() {
        ImsService.CallRatState callRatState;
        boolean isImsServiceAvailable = false;
        int currentImsFeature = -1;
        logi("updateImsRegisterState --> mImsRegisterRat = " + this.mImsRegisterRat + " mIsVoltePdnActive:" + this.mIsVoltePdnActive + " mIsVoWifiAttached:" + this.mIsVoWifiAttached);
        int oldImsFeature = this.mCurrentImsFeature;
        boolean isImsRegistered = isImsRegisterState();
        if (isImsRegistered) {
            if (this.mIsVoltePdnActive && this.mImsRegisterRat == 1) {
                if (isRadioAvailableForImsService()) {
                    isImsServiceAvailable = true;
                    currentImsFeature = 0;
                } else {
                    logi("updateImsRegisterState --> radio not available for IMS service");
                }
            } else if (this.mIsVoWifiAttached && this.mImsRegisterRat == 2) {
                isImsServiceAvailable = true;
                currentImsFeature = 2;
            }
        }
        this.mCurrentImsFeature = currentImsFeature;
        if (this.mCurrentImsFeature != oldImsFeature) {
            this.mImsRadioInterface.getSpecialRatcap(this.mImsHandler.obtainMessage(121), -1);
        }
        this.mImsService.setTelephonyProperty(this.mServiceId - 1, "gsm.sys.volte.state", this.mCurrentImsFeature == 0 ? "1" : ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
        updateImsFeatures(this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
        notifyImsRegister(isImsServiceAvailable, this.mCurrentImsFeature == 0, this.mCurrentImsFeature == 2);
        if (this.mCurrentImsFeature == 2) {
            callRatState = ImsService.CallRatState.CALL_VOWIFI;
        } else {
            callRatState = this.mCurrentImsFeature == 0 ? ImsService.CallRatState.CALL_VOLTE : ImsService.CallRatState.CALL_NONE;
        }
        setCallRatType(callRatState);
        this.mImsService.notifyImsRegisterState();
        logi("updateImsRegisterState --> isImsRegistered = " + isImsRegistered + " isImsServiceAvailable:" + isImsServiceAvailable + " mCurrentImsFeature:" + this.mCurrentImsFeature + " oldImsFeature:" + oldImsFeature);
    }

    public void notifyVoWifiDebugMode(int mode) {
        if (this.mImsRadioInterface != null) {
            this.mImsRadioInterface.notifyVoWifiWhiteList(mode, null);
        }
    }

    public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat) {
        Message response = this.mImsHandler.obtainMessage(EVENT_SET_UP_IMS_DATA_CALL, messageWhat, 0, messenger);
        this.mImsRadioInterface.setupImsDataCall(accessNetworkType, dataProfile, isRoaming, allowRoaming, reason, linkProperties, pduSessionId, sliceInfo, trafficDescriptor, matchAllRuleAllowed, response);
    }

    public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat) {
        Message response = this.mImsHandler.obtainMessage(EVENT_DEACTIVE_IMS_DATA_CALL, messageWhat, 0, messenger);
        this.mImsRadioInterface.deactivateImsDataCall(cid, reason, response);
    }

    public void getImsEmergencySupport(Messenger messenger, int messageWhat) {
        Message response = this.mImsHandler.obtainMessage(EVENT_GET_IMS_EMERGENCY_SUPPORT, messageWhat, 0, messenger);
        this.mImsRadioInterface.getImsEmergencySupport(response);
    }

    private void requestNetwork() {
        logd("requestNetwork");
        ConnectivityManager cm = (ConnectivityManager) this.mContext.getSystemService("connectivity");
        if (cm == null) {
            logd("requestNetwork ConnectivityManager is null.");
        } else {
            if (this.mNetworkRequest != null) {
                logd("requestNetwork, there already exists a network request.");
                return;
            }
            this.mNetworkRequest = new NetworkRequest.Builder().addTransportType(1).addCapability(4).build();
            this.mNetworkCallback = new NetworkRequestCallback();
            cm.requestNetwork(this.mNetworkRequest, this.mNetworkCallback);
        }
    }

    private void releaseNetwork() {
        logd("releaseNetwork");
        ConnectivityManager cm = (ConnectivityManager) this.mContext.getSystemService("connectivity");
        if (cm == null) {
            logd("releaseNetwork ConnectivityManager is null.");
            return;
        }
        this.mNetworkRequest = null;
        if (this.mNetworkCallback != null) {
            cm.unregisterNetworkCallback(this.mNetworkCallback);
            this.mNetworkCallback = null;
        }
    }

    class NetworkRequestCallback extends ConnectivityManager.NetworkCallback {
        NetworkRequestCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            ImsServiceImpl.this.logd("onAvailable");
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            ImsServiceImpl.this.logd("onLost");
        }
    }

    public ImsRadioInterface getImsRadioInterface() {
        return this.mImsRadioInterface;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setImsCallParameterSwitch() {
        logi("setImsCallParameterSwitch");
        Message response = this.mImsHandler.obtainMessage(EVENT_ENABLE_EXCEPTION_EVENTS);
        this.mImsRadioInterface.enableExceptionEvents(true, "260", "4161", response);
    }

    private void setImsCallParameterSwitchATCmd() {
        logi("setImsCallParameterSwitchATCmd -->mRi = " + this.mRi);
        if (this.mRi != null) {
            String callParamCommand = "AT+SPCHRSWITCH=" + String.valueOf(1) + "," + String.valueOf(0) + ",\"260\",\"4161\"";
            logi("setImsCallParameterSwitchATCmd -->sendAtCmd callParamCommand = " + callParamCommand);
            String[] repArray = new String[0];
            this.mRi.sendAtCmd(callParamCommand, repArray, this.mServiceId - 1);
        }
    }

    public ImsServiceCallTracker getImsServiceCallTracker() {
        return this.mImsServiceCallTracker;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logi(String msg) {
        Log.i(TAG, "[" + this.mServiceId + "] " + msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logd(String msg) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.d(TAG, "[" + this.mServiceId + "] " + msg);
        }
    }

    private void logw(String msg) {
        Log.w(TAG, "[" + this.mServiceId + "] " + msg);
    }

    public boolean hasVolteVideoCapabilities() {
        boolean zIsCapable;
        synchronized (this.mVolteCapabilities) {
            zIsCapable = this.mVolteCapabilities.isCapable(2);
        }
        return zIsCapable;
    }

    public boolean hasVowifiVideoCapabilities() {
        boolean zIsCapable;
        synchronized (this.mVolteCapabilities) {
            zIsCapable = this.mVowifiCapabilities.isCapable(2);
        }
        return zIsCapable;
    }

    private boolean getCarrierBooleanByKey(String key, boolean defaultValue) {
        PersistableBundle b;
        int subId = ImsService.getSubIdByServiceId(this.mServiceId);
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (configManager == null || (b = configManager.getConfigForSubId(subId)) == null || !CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            return defaultValue;
        }
        boolean keyValue = b.getBoolean(key);
        logi("getCarrierBooleanByKey, key = " + key + ", keyValue = " + keyValue);
        return keyValue;
    }
}
