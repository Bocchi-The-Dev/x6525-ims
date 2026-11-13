package com.spreadtrum.ims;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.LinkProperties;
import android.os.Binder;
import android.os.IBinder;
import android.os.Messenger;
import android.os.PersistableBundle;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.telephony.CarrierConfigManager;
import android.telephony.PhoneStateListener;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsSuppServiceNotification;
import android.telephony.ims.aidl.IImsConfig;
import android.telephony.ims.aidl.IImsMmTelFeature;
import android.telephony.ims.aidl.IImsRcsFeature;
import android.telephony.ims.aidl.IImsServiceControllerListener;
import android.telephony.ims.feature.ImsFeature;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import android.telephony.ims.stub.ImsFeatureConfiguration;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.ImsManager;
import com.android.ims.internal.ContactId;
import com.android.ims.internal.DataCallResponse;
import com.android.ims.internal.GbaAuthResult;
import com.android.ims.internal.IImsDataCallListChangedCallback;
import com.android.ims.internal.IImsEmergencySupportListener;
import com.android.ims.internal.IImsEventListener;
import com.android.ims.internal.IImsExternalCallStateListener;
import com.android.ims.internal.IImsFeatureStatusCallback;
import com.android.ims.internal.IImsMultiEndpoint;
import com.android.ims.internal.IImsRegisterListener;
import com.android.ims.internal.IImsUtListenerEx;
import com.android.ims.internal.IIwlanAttachActionListener;
import com.android.ims.internal.IIwlanMmsActionListener;
import com.android.ims.internal.IVoWiFiAttachCallback;
import com.android.ims.internal.IVoWiFiAvailabilityCallback;
import com.android.ims.internal.IWifiIPStateListener;
import com.android.ims.internal.ImsCallIdsInfor;
import com.android.ims.internal.PhoneNumber;
import com.android.internal.telephony.ITelephony;
import com.spreadtrum.ims.acs.AcsController;
import com.spreadtrum.ims.acs.AcsProvisioningManager;
import com.spreadtrum.ims.acs.AcsProvisioningMsisdnInput;
import com.spreadtrum.ims.acs.ContactUtil;
import com.spreadtrum.ims.datachannel.ImsDataChannelService;
import com.spreadtrum.ims.gba.GbaHandler;
import com.spreadtrum.ims.n3am.vowifi.WFCStateMonitorService;
import com.spreadtrum.ims.sip.SipTransportImpl;
import com.spreadtrum.ims.ut.ImsUtImpl;
import com.spreadtrum.ims.ut.SuppSvcNetworkManager;
import com.spreadtrum.ims.vt.VTManagerProxy;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsService extends ImsAdapter {
    private static final int ACTION_NOTIFY_VIDEO_CAPABILITY_CHANGE = 106;
    private static final boolean DBG;
    public static final int IMS_INVALID_SERVICE_ID = -1;
    public static final int IMS_REG_STATE_DEREGISTERING = 6;
    public static final int IMS_REG_STATE_INACTIVE = 0;
    public static final int IMS_REG_STATE_REGISTERED = 1;
    public static final int IMS_REG_STATE_REGISTERING = 2;
    public static final int IMS_REG_STATE_REG_FAIL = 3;
    public static final int IMS_REG_STATE_ROAMING = 5;
    public static final int IMS_REG_STATE_UNKNOWN = 4;
    private static final String PROPERTY_VOWIFI_LAB_SIM_ENABLE = "persist.sys.vowifi.lab.sim";
    private static final String PROPERTY_VOWIFI_WHITELIST_ENABLE = "persist.sys.vowifi.whitelist";
    private static final String TAG = ImsService.class.getSimpleName();
    private ImsServiceBinder mBinder;
    private Context mContext;
    private Executor mExecutor;
    private GbaHandler mGbaHandler;
    private IImsServiceControllerListener mIImsServiceControllerListener;
    ImsCallIdsInfor mImsCallIdsInfor;
    private int mPhoneCount;
    private PhoneStateListener mPhoneStateListener;
    private TelephonyManager mTelephonyManager;
    private SparseArray<ImsServiceImpl> mImsServiceImplArray = new SparseArray<>();
    private SparseArray<RcsFeatureImpl> mRcsFeatureImplArray = new SparseArray<>();
    private SparseArray<ImsRegistrationImpl> mImsRegImplArray = new SparseArray<>();
    private SparseArray<ImsConfigImpl> mImsConfigImplArray = new SparseArray<>();
    private SparseArray<ImsRadioInterface> mImsRadioInterfaceArray = new SparseArray<>();
    private SparseArray<SipTransportImpl> mSipTransportImplArray = new SparseArray<>();
    private SparseArray<AcsController> mAcsControllerArray = new SparseArray<>();
    private ConcurrentHashMap<IBinder, IImsRegisterListener> mImsRegisterListeners = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IImsEventListener> mIImsEventListeners = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IVoWiFiAvailabilityCallback> mIVoWiFiAvailabilityCallbacks = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IVoWiFiAttachCallback> mIVoWiFiAttachCallbacks = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IImsDataCallListChangedCallback> mImsDataCallListChangedCallbacks = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IImsEmergencySupportListener> mImsEmergencySupportListeners = new ConcurrentHashMap<>();
    private int mRequestId = -1;
    private Object mRequestLock = new Object();
    private VoLTERegisterListener mVoLTERegisterListener = new VoLTERegisterListener();
    private boolean mVolteAvailable = false;
    private int mNetworkType = -1;
    private String mNetworkInfo = "Network info is null";
    private int mMakeCallPrimaryCardServiceId = -1;
    private int mWifiState = -1;
    private ConcurrentHashMap<IBinder, IIwlanAttachActionListener> mIwlanAttachActionListeners = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IIwlanMmsActionListener> mIwlanMmsActionListeners = new ConcurrentHashMap<>();
    private ConcurrentHashMap<IBinder, IWifiIPStateListener> mWifiIPStateListeners = new ConcurrentHashMap<>();
    private boolean mWifiIPAvailable = false;
    private final SparseArray<SparseArray<ImsFeature>> mFeaturesBySlot = new SparseArray<>();
    private final IImsMultiEndpoint.Stub mImsMultiEndpointBinder = new IImsMultiEndpoint.Stub() { // from class: com.spreadtrum.ims.ImsService.2
        public void setListener(IImsExternalCallStateListener listener) {
        }

        public void requestImsExternalCallStateInfo() {
        }
    };
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.ImsService.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            ImsDataChannelService dcService;
            String action = intent.getAction();
            if ("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED".equals(action)) {
                ImsService.logi("ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED, update Ims Feature For Data Change.");
                return;
            }
            if ("android.intent.action.SIM_STATE_CHANGED".equals(action)) {
                String stateExtra = intent.getStringExtra("ss");
                int phoneId = intent.getIntExtra("phone", -1);
                if ("ABSENT".equals(stateExtra)) {
                    ImsService.logd("ACTION_SIM_STATE_CHANGED, sim card absent.phoneid = " + phoneId);
                    ImsServiceImpl imsService = (ImsServiceImpl) ImsService.this.mImsServiceImplArray.get(phoneId + 1);
                    if (imsService != null) {
                        imsService.setUtDisableByNetWork(false);
                        return;
                    }
                    return;
                }
                if ("LOADED".equals(stateExtra) && SystemProperties.getBoolean(ImsDataChannelService.PROPERTY_DATACHANNEL_ENABLE, false) && (dcService = ImsDataChannelService.getInstance()) != null) {
                    dcService.setImsService(ImsService.this, phoneId);
                }
            }
        }
    };

    public enum CallRatState {
        CALL_VOLTE,
        CALL_VOWIFI,
        CALL_NONE
    }

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    static class ImsPDNStatus {
        public static final int IMS_PDN_ACTIVE_FAILED = 0;
        public static final int IMS_PDN_READY = 1;
        public static final int IMS_PDN_START = 2;

        ImsPDNStatus() {
        }
    }

    private static class VoWifiDbgType {
        public static final int VOWIFI_DBG_LAB_SIM_ENABLE = 2;
        public static final int VOWIFI_DBG_NONE = 0;
        public static final int VOWIFI_DBG_WHILTE_LIST_ENABLE = 1;

        private VoWifiDbgType() {
        }
    }

    public class ImsServiceBinder extends Binder {
        public ImsServiceBinder() {
        }

        public ImsService getService() {
            return ImsService.this;
        }
    }

    public ImsService(Context context) {
        this.mPhoneCount = 2;
        this.mBinder = null;
        logi("Ims Service onCreate.");
        this.mContext = context;
        if (SystemProperties.getBoolean(ImsDataChannelService.PROPERTY_DATACHANNEL_ENABLE, false)) {
            this.mContext.startService(new Intent(this.mContext, (Class<?>) ImsDataChannelService.class));
        }
        this.mExecutor = getExecutor();
        if (this.mExecutor == null) {
            this.mExecutor = new ImsService$$ExternalSyntheticLambda0();
        }
        this.mTelephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        this.mBinder = new ImsServiceBinder();
        this.mGbaHandler = new GbaHandler(this.mContext, this);
        VTManagerProxy.init(this.mContext, this);
        ImsCallParameterManager.init(this.mContext, this);
        synchronized (this.mImsRadioInterfaceArray) {
            for (int i = 0; i < this.mPhoneCount; i++) {
                ImsRadioInterface imsRadioInterface = new ImsRadioInterface(this.mContext, Integer.valueOf(i));
                this.mImsRadioInterfaceArray.put(i, imsRadioInterface);
            }
        }
        SuppSvcNetworkManager suppSvcNetworkManager = new SuppSvcNetworkManager(this.mContext);
        suppSvcNetworkManager.startRegisterTelephonyCallback();
        synchronized (this.mImsServiceImplArray) {
            for (int i2 = 0; i2 < this.mPhoneCount; i2++) {
                ImsServiceImpl impl = new ImsServiceImpl(i2, this.mContext, this, this.mImsRadioInterfaceArray.get(i2), suppSvcNetworkManager);
                impl.setDefaultExecutor(this.mExecutor);
                impl.addListener(this.mVoLTERegisterListener);
                this.mImsServiceImplArray.put(impl.getServiceId(), impl);
                int VoWifiDbgMode = getVoWifiDebugMode();
                impl.notifyVoWifiDebugMode(VoWifiDbgMode);
            }
        }
        synchronized (this.mRcsFeatureImplArray) {
            for (int i3 = 0; i3 < this.mPhoneCount; i3++) {
                RcsFeatureImpl rcsFeatureImpl = new RcsFeatureImpl(i3, this.mContext, this.mImsServiceImplArray.get(i3 + 1), this.mImsRadioInterfaceArray.get(i3));
                rcsFeatureImpl.setDefaultExecutor(this.mExecutor);
                this.mRcsFeatureImplArray.put(rcsFeatureImpl.getServiceId(), rcsFeatureImpl);
            }
        }
        synchronized (this.mImsRegImplArray) {
            for (int i4 = 0; i4 < this.mPhoneCount; i4++) {
                ImsRegistrationImpl imsRegImpl = new ImsRegistrationImpl(i4, this.mContext, this, this.mImsServiceImplArray.get(i4 + 1));
                imsRegImpl.setDefaultExecutor(this.mExecutor);
                this.mImsRegImplArray.put(imsRegImpl.getServiceId(), imsRegImpl);
            }
        }
        synchronized (this.mImsConfigImplArray) {
            for (int i5 = 0; i5 < this.mPhoneCount; i5++) {
                ImsConfigImpl imsConfigImpl = new ImsConfigImpl(this.mContext, this.mImsServiceImplArray.get(i5 + 1), i5 + 1, this.mImsRadioInterfaceArray.get(i5), this);
                imsConfigImpl.setDefaultExecutor(this.mExecutor);
                this.mImsConfigImplArray.put(imsConfigImpl.getServiceId(), imsConfigImpl);
            }
        }
        synchronized (this.mSipTransportImplArray) {
            for (int i6 = 0; i6 < this.mPhoneCount; i6++) {
                SipTransportImpl sipTransportImpl = new SipTransportImpl(i6, this.mContext, this.mImsServiceImplArray.get(i6 + 1));
                sipTransportImpl.setDefaultExecutor(this.mExecutor);
                this.mSipTransportImplArray.put(sipTransportImpl.getServiceId(), sipTransportImpl);
            }
        }
        synchronized (this.mAcsControllerArray) {
            for (int i7 = 0; i7 < this.mPhoneCount; i7++) {
                AcsController acsController = new AcsController(this.mContext, i7);
                this.mAcsControllerArray.put(acsController.getServiceId(), acsController);
            }
        }
        this.mPhoneStateListener = new PhoneStateListener() { // from class: com.spreadtrum.ims.ImsService.1
            @Override // android.telephony.PhoneStateListener
            public void onCallStateChanged(int state, String incomingNumber) {
                ImsServiceImpl imsService;
                ImsService.logi("onCallStateChanged->state:" + state);
                int mInCallPhoneId = -1;
                if (state == 0) {
                    if (ImsService.this.mMakeCallPrimaryCardServiceId != -1) {
                        ImsService.this.mMakeCallPrimaryCardServiceId = -1;
                    }
                } else {
                    for (int i8 = 0; i8 < ImsService.this.mPhoneCount; i8++) {
                        if (ImsService.this.mTelephonyManager.getCallState(ImsService.getSubIdByServiceId(i8 + 1)) != 0) {
                            mInCallPhoneId = i8;
                            break;
                        }
                    }
                    if (mInCallPhoneId != -1) {
                        for (int i9 = 0; i9 < ImsService.this.mImsServiceImplArray.size(); i9++) {
                            if (i9 != mInCallPhoneId && (imsService = (ImsServiceImpl) ImsService.this.mImsServiceImplArray.valueAt(i9)) != null) {
                                imsService.notifyWifiCalling(true);
                            }
                        }
                    }
                }
                if (state == 0) {
                    for (int i10 = 0; i10 < ImsService.this.mImsServiceImplArray.size(); i10++) {
                        ImsServiceImpl service = (ImsServiceImpl) ImsService.this.mImsServiceImplArray.valueAt(i10);
                        if (service != null && service.getSrvccState() == 1) {
                            ImsService.logi("onCallStateChanged->setSrvccState for call end");
                            service.setSrvccState(-1);
                        }
                    }
                    ImsService.this.updateWifiCallingState(false);
                }
            }
        };
        this.mTelephonyManager.listen(this.mPhoneStateListener, 32);
        this.mContext.startService(new Intent(this.mContext, (Class<?>) WFCStateMonitorService.class));
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED");
        intentFilter.addAction("android.intent.action.SIM_STATE_CHANGED");
        intentFilter.setPriority(Integer.MAX_VALUE);
        this.mContext.registerReceiver(this.mReceiver, intentFilter);
    }

    public ImsCallSessionImplBase createCallSessionInternal(int serviceId, ImsCallProfile profile) {
        CallRatState callRatState;
        logd("createCallSessionInternal  serviceId:" + serviceId);
        ImsServiceImpl service = this.mImsServiceImplArray.get(serviceId);
        if (service != null) {
            int imsFeature = service.getCurrentImsFeature();
            if (!getCarrierValueByServiceId(serviceId, CarrierConfigStrings.KEY_CARRIER_ECALL_ON_VOWIFI_FIRST, this.mContext) && profile != null && profile.getServiceType() == 2) {
                service.setCallRatType(CallRatState.CALL_NONE);
                logi("createCallSession dialEmergencyCall over cpvowifi");
            } else {
                if (imsFeature == 2) {
                    callRatState = CallRatState.CALL_VOWIFI;
                } else {
                    callRatState = imsFeature == 0 ? CallRatState.CALL_VOLTE : CallRatState.CALL_NONE;
                }
                service.setCallRatType(callRatState);
            }
            return service.createCallSessionInternal(profile);
        }
        return null;
    }

    private boolean isUssdCall(ImsCallProfile profile) {
        if (profile == null) {
            return false;
        }
        boolean isUssd = profile.getCallExtraInt("dialstring", 0) == 2;
        return isUssd;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void setListener(IImsServiceControllerListener l) {
        logi("ImsService-> setListener: " + l);
        this.mIImsServiceControllerListener = l;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public IImsMmTelFeature createMmTelFeature(int slotId, int subId) {
        return createMmTelFeatureInternal(slotId);
    }

    private IImsMmTelFeature createMmTelFeatureInternal(int slotId) {
        logd("createMmTelFeatureInternal-> slotId: " + slotId);
        synchronized (this.mImsServiceImplArray) {
            ImsServiceImpl service = this.mImsServiceImplArray.get(slotId + 1);
            if (service != null) {
                setupFeature(service, slotId, 1);
                return service.getBinder();
            }
            logw("createMmTelFeatureInternal: null feature returned.");
            return null;
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void removeImsFeature(int slotId, int featureType, boolean changeSubId) {
        logi("removeImsFeature-> slotId: " + slotId + " featureType:" + featureType);
        synchronized (this.mImsServiceImplArray) {
            this.mContext.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "removeImsFeature");
            synchronized (this.mFeaturesBySlot) {
                SparseArray<ImsFeature> features = this.mFeaturesBySlot.get(slotId);
                if (features == null) {
                    logw("Can not remove ImsFeature. No ImsFeatures exist on slot " + slotId);
                    return;
                }
                ImsFeature f = features.get(featureType);
                if (f == null) {
                    logw("Can not remove ImsFeature. No feature with type " + featureType + " exists on slot " + slotId);
                } else {
                    f.onFeatureRemoved();
                    features.remove(featureType);
                }
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public IImsMmTelFeature createEmergencyOnlyMmTelFeature(int slotId) {
        return createMmTelFeatureInternal(slotId);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public IImsRcsFeature createRcsFeature(int slotId, int subId) {
        logi("createRcsFeatureInternal-> slotId: " + slotId);
        synchronized (this.mRcsFeatureImplArray) {
            RcsFeatureImpl rcsFeatureImpl = this.mRcsFeatureImplArray.get(slotId + 1);
            if (rcsFeatureImpl != null) {
                setupFeature(rcsFeatureImpl, slotId, 2);
                return rcsFeatureImpl.getBinder();
            }
            logw("createRcsFeatureInternal: null feature returned.");
            return null;
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void enableIms(int slotId, int subId) {
        this.mContext.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "turnOnIms");
        synchronized (this.mImsServiceImplArray) {
            ImsServiceImpl feature = getMMTelFeature(slotId);
            if (feature != null) {
                feature.turnOnIms();
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void disableIms(int slotId, int subId) {
        this.mContext.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "turnOffIms");
        synchronized (this.mImsServiceImplArray) {
            ImsServiceImpl feature = getMMTelFeature(slotId);
            if (feature != null) {
                feature.turnOffIms();
            }
        }
    }

    private ImsServiceImpl getMMTelFeature(int slotId) {
        ImsServiceImpl service = this.mImsServiceImplArray.get(slotId + 1);
        return service;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int setCallForwardingOption(int phoneId, int commandInterfaceCFAction, int commandInterfaceCFReason, int serviceClass, String dialingNumber, int timerSeconds, String ruleSet) {
        ImsServiceImpl service = this.mImsServiceImplArray.get(phoneId + 1);
        if (service == null) {
            logw("setCallForwardingOption invalid phoneId " + phoneId);
            return -1;
        }
        ImsUtImpl ut = service.getUtImpl();
        return ut.setCallForwardingOption(commandInterfaceCFAction, commandInterfaceCFReason, serviceClass, dialingNumber, timerSeconds, ruleSet);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int getCallForwardingOption(int phoneId, int commandInterfaceCFReason, int serviceClass, String ruleSet) {
        ImsServiceImpl service = this.mImsServiceImplArray.get(phoneId + 1);
        if (service == null) {
            logw("getCallForwardingOption invalid phoneId " + phoneId);
            return -1;
        }
        ImsUtImpl ut = service.getUtImpl();
        return ut.getCallForwardingOption(commandInterfaceCFReason, serviceClass, ruleSet);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void setListenerEx(int phoneId, IImsUtListenerEx listener) {
        ImsServiceImpl service = this.mImsServiceImplArray.get(phoneId + 1);
        if (service == null) {
            logw("setListenerEx invalid phoneId " + phoneId);
        } else {
            ImsUtImpl ut = service.getUtImpl();
            ut.setListenerEx(listener);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int changeBarringPassword(int phoneId, String facility, String oldPwd, String newPwd) {
        ImsServiceImpl service = this.mImsServiceImplArray.get(phoneId + 1);
        if (service == null) {
            logw("changeBarringPassword invalid phoneId " + phoneId);
            return -1;
        }
        ImsUtImpl ut = service.getUtImpl();
        return ut.changeBarringPassword(facility, oldPwd, newPwd);
    }

    public IImsConfig getConfigInterface(int serviceId) {
        ImsConfigImpl c = getImsConfig(serviceId - 1);
        if (c != null) {
            return c.getIImsConfig();
        }
        return null;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int getCurrentImsFeature() {
        int currentImsFeature = getPrimaryCardImsFeature();
        return currentImsFeature;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int getCurrentImsFeatureForPhone(int phoneId) {
        int currentImsFeature = getImsFeature(phoneId + 1);
        return currentImsFeature;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerforImsRegisterStateChanged(IImsRegisterListener listener) {
        if (listener == null) {
            logw("registerforImsRegisterStateChanged->Listener is null!");
            Thread.dumpStack();
            return;
        }
        synchronized (this.mImsRegisterListeners) {
            if (!this.mImsRegisterListeners.keySet().contains(listener.asBinder())) {
                this.mImsRegisterListeners.put(listener.asBinder(), listener);
                logi(" registerforImsRegisterStateChanged() -> notifyListenerWhenRegister");
                notifyListenerWhenRegister(listener);
            } else {
                logw("Listener already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterforImsRegisterStateChanged(IImsRegisterListener listener) {
        if (listener == null) {
            logw("unregisterforImsRegisterStateChanged->Listener is null!");
            Thread.dumpStack();
            return;
        }
        synchronized (this.mImsRegisterListeners) {
            if (this.mImsRegisterListeners.keySet().contains(listener.asBinder())) {
                this.mImsRegisterListeners.remove(listener.asBinder());
            } else {
                logw("Listener not find " + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int getVolteRegisterState() {
        int primaryPhoneId = ImsRegister.getPrimaryCard(this.mPhoneCount);
        int volteRegisterState = getVolteRegisterStateForPhone(primaryPhoneId);
        return volteRegisterState;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public int getVolteRegisterStateForPhone(int phoneId) {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(phoneId + 1);
        if (imsService == null) {
            logi("getVolteRegisterStateForPhone->ImsServiceImpl is null");
            return -1;
        }
        if (imsService.isRadioAvailableForImsService()) {
            int volteRegisterState = imsService.getVolteRegisterState();
            return volteRegisterState;
        }
        return 0;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public String[] getPAU(int phoneID) {
        if (phoneID != -1) {
            ImsServiceImpl imsService = this.mImsServiceImplArray.get(phoneID + 1);
            if (imsService != null) {
                return imsService.getPAU();
            }
            return new String[0];
        }
        return new String[0];
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void addImsEventListener(IImsEventListener listener) {
        logd("addImsEventListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIImsEventListeners) {
            if (!this.mIImsEventListeners.keySet().contains(listener.asBinder())) {
                this.mIImsEventListeners.put(listener.asBinder(), listener);
            } else {
                logw("Listener already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void removeImsEventListener(IImsEventListener listener) {
        logd("removeImsEventListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIImsEventListeners) {
            if (this.mIImsEventListeners.keySet().contains(listener.asBinder())) {
                this.mIImsEventListeners.remove(listener.asBinder());
            } else {
                logw("Listener not find " + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
        logd("registerforVoWiFiAvailabilityChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mIVoWiFiAvailabilityCallbacks) {
            if (!this.mIVoWiFiAvailabilityCallbacks.keySet().contains(callBack.asBinder())) {
                this.mIVoWiFiAvailabilityCallbacks.put(callBack.asBinder(), callBack);
            } else {
                logw("mIVoWiFiAvailabilityCallbacks already add :" + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
        logd("unregisterVoWiFiAvailabilityChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mIVoWiFiAvailabilityCallbacks) {
            if (this.mIVoWiFiAvailabilityCallbacks.keySet().contains(callBack.asBinder())) {
                this.mIVoWiFiAvailabilityCallbacks.remove(callBack.asBinder());
            } else {
                logw("unregisterVoWiFiAvailabilityChanged callBack not find " + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void notifyVoWiFiAvailable(int slotId) {
        notifyVoWiFiAvailableState(slotId, true);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void notifyVoWiFiUnavailable(int slotId) {
        notifyVoWiFiAvailableState(slotId, false);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
        logd("registerforVoWiFiAttachStateChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mIVoWiFiAttachCallbacks) {
            if (!this.mIVoWiFiAttachCallbacks.keySet().contains(callBack.asBinder())) {
                this.mIVoWiFiAttachCallbacks.put(callBack.asBinder(), callBack);
            } else {
                logw("registerforVoWiFiAttachStateChanged already add :" + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
        logd("unregisterVoWiFiAttachStateChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mIVoWiFiAttachCallbacks) {
            if (this.mIVoWiFiAttachCallbacks.keySet().contains(callBack.asBinder())) {
                this.mIVoWiFiAttachCallbacks.remove(callBack.asBinder());
            } else {
                logw("unregisterVoWiFiAttachStateChanged callBack not find " + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void notifyVoWiFiAttachState(int slotId, int pdnState) {
        notifyVoWiFiAttachStateChange(slotId, pdnState);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public GbaAuthResult onAuthenticationRequest(int phoneId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
        logd("onAuthenticationRequest");
        return this.mGbaHandler.onAuthenticationRequest(phoneId, token, appType, nafUrl, securityProtocol, forceBootStrapping);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerIwlanAttachActionListener(IIwlanAttachActionListener listener) {
        logd("registerIwlanAttachActionListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIwlanAttachActionListeners) {
            if (!this.mIwlanAttachActionListeners.keySet().contains(listener.asBinder())) {
                this.mIwlanAttachActionListeners.put(listener.asBinder(), listener);
            } else {
                logw("Listener already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterIwlanAttachActionListener(IIwlanAttachActionListener listener) {
        logd("unregisterIwlanAttachActionListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIwlanAttachActionListeners) {
            if (this.mIwlanAttachActionListeners.keySet().contains(listener.asBinder())) {
                this.mIwlanAttachActionListeners.remove(listener.asBinder());
            } else {
                logw("Listener not find " + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerIwlanMmsActionListener(IIwlanMmsActionListener listener) {
        logd("registerIwlanMmsActionListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIwlanMmsActionListeners) {
            if (!this.mIwlanMmsActionListeners.keySet().contains(listener.asBinder())) {
                this.mIwlanMmsActionListeners.put(listener.asBinder(), listener);
            } else {
                logw("Listener already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterIwlanMmsActionListener(IIwlanMmsActionListener listener) {
        logd("unregisterIwlanMmsActionListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mIwlanMmsActionListeners) {
            if (this.mIwlanMmsActionListeners.keySet().contains(listener.asBinder())) {
                this.mIwlanMmsActionListeners.remove(listener.asBinder());
            } else {
                logw("Listener not find " + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void notifyMmsTranportStateChange(int slotId, boolean isRetrySend) {
        logd("notifyMmsTranportStateChange slotId:" + slotId + " isRetrySend:" + isRetrySend);
        onMmsTransportStateChange(slotId, isRetrySend);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat, int phoneId) {
        ImsServiceImpl imsService;
        logd("setupImsDataCall phoneId:" + phoneId + "messenger:" + messenger + "messageWhat" + messageWhat);
        if (phoneId != -1 && (imsService = this.mImsServiceImplArray.get(phoneId + 1)) != null) {
            imsService.setupImsDataCall(accessNetworkType, dataProfile, isRoaming, allowRoaming, reason, linkProperties, pduSessionId, sliceInfo, trafficDescriptor, matchAllRuleAllowed, messenger, messageWhat);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat, int phoneId) {
        ImsServiceImpl imsService;
        logd("deactivateImsDataCall phoneId:" + phoneId + "messenger:" + messenger + "messageWhat" + messageWhat);
        if (phoneId != -1 && (imsService = this.mImsServiceImplArray.get(phoneId + 1)) != null) {
            imsService.deactivateImsDataCall(cid, reason, messenger, messageWhat);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
        logd("registerForDataCallListChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mImsDataCallListChangedCallbacks) {
            if (!this.mImsDataCallListChangedCallbacks.keySet().contains(callBack.asBinder())) {
                this.mImsDataCallListChangedCallbacks.put(callBack.asBinder(), callBack);
            } else {
                logw("registerForDataCallListChanged already add :" + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
        logd("unregisterForDataCallListChanged->callBack:" + callBack);
        if (callBack == null) {
            return;
        }
        synchronized (this.mImsDataCallListChangedCallbacks) {
            if (this.mImsDataCallListChangedCallbacks.keySet().contains(callBack.asBinder())) {
                this.mImsDataCallListChangedCallbacks.remove(callBack.asBinder());
            } else {
                logw("unregisterForDataCallListChanged callBack not find " + callBack);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) {
        this.mImsCallIdsInfor = imsCallIdsInfor;
        if (this.mImsCallIdsInfor == null || (this.mImsCallIdsInfor.mImsCallSessionIdByConnCallIds.size() == 0 && this.mImsCallIdsInfor.mImsCallSessionIdByConfCallIds.size() == 0)) {
            Log.d(TAG, "setCallInfor no call mImsCallIdsInfor:" + this.mImsCallIdsInfor);
            return;
        }
        Log.d(TAG, "setCallInfor connection size:" + imsCallIdsInfor.mImsCallSessionIdByConnCallIds.size() + " conference size:" + imsCallIdsInfor.mImsCallSessionIdByConfCallIds.size());
        for (Map.Entry<String, String> entry : imsCallIdsInfor.mImsCallSessionIdByConnCallIds.entrySet()) {
            String connCallId = entry.getKey();
            String callSessionId = entry.getValue();
            Log.d(TAG, "setCallInfor connCallId:" + connCallId + ", callSessionId:" + callSessionId);
        }
        for (Map.Entry<String, String> entry2 : imsCallIdsInfor.mImsCallSessionIdByConfCallIds.entrySet()) {
            String confCallId = entry2.getKey();
            String callSessionId2 = entry2.getValue();
            Log.d(TAG, "setCallInfor confCallId:" + confCallId + ", callSessionId:" + callSessionId2);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerWifiIPStateListener(IWifiIPStateListener listener) {
        logd("registerWifiIPStateListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mWifiIPStateListeners) {
            if (!this.mWifiIPStateListeners.keySet().contains(listener.asBinder())) {
                this.mWifiIPStateListeners.put(listener.asBinder(), listener);
            } else {
                logw("Listener already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterWifiIPStateListener(IWifiIPStateListener listener) {
        logd("unregisterWifiIPStateListener->Listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mWifiIPStateListeners) {
            if (this.mWifiIPStateListeners.keySet().contains(listener.asBinder())) {
                this.mWifiIPStateListeners.remove(listener.asBinder());
            } else {
                logw("Listener not find " + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void notifyWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) {
        logd("notifyWifiIPStateChange isWifiConnected:" + isWifiConnected + " isWifiIPAvailable:" + isWifiIPAvailable);
        this.mWifiIPAvailable = isWifiIPAvailable;
        onWifiIPStateChange(isWifiConnected, isWifiIPAvailable);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public boolean isWifiIPAvailable() {
        return this.mWifiIPAvailable;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public PhoneNumber getValidPhoneNumberFromAndroid(String contact) {
        return ContactUtil.getInstance(this.mContext).getValidPhoneNumberFromAndroid(contact);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void responseReceived(ContactId contact) {
        AcsProvisioningMsisdnInput.getInstance().responseReceived(contact);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) {
        return ContactUtil.getInstance(this.mContext).createContactIdFromValidatedData(phoneNumber);
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void getImsEmergencySupport(Messenger messenger, int messageWhat, int phoneId) {
        ImsServiceImpl imsService;
        logd("getImsEmergencySupport phoneId:" + phoneId + "messenger:" + messenger + "messageWhat" + messageWhat);
        if (phoneId != -1 && (imsService = this.mImsServiceImplArray.get(phoneId + 1)) != null) {
            imsService.getImsEmergencySupport(messenger, messageWhat);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void registerForImsEmergencySupport(IImsEmergencySupportListener listener) {
        logd("registerForImsEmergencySupport->listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mImsEmergencySupportListeners) {
            if (!this.mImsEmergencySupportListeners.keySet().contains(listener.asBinder())) {
                this.mImsEmergencySupportListeners.put(listener.asBinder(), listener);
            } else {
                logw("registerForImsEmergencySupport already add :" + listener);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void unregisterForImsEmergencySupport(IImsEmergencySupportListener listener) {
        logd("unregisterForImsEmergencySupport->listener:" + listener);
        if (listener == null) {
            return;
        }
        synchronized (this.mImsEmergencySupportListeners) {
            if (this.mImsEmergencySupportListeners.keySet().contains(listener.asBinder())) {
                this.mImsEmergencySupportListeners.remove(listener.asBinder());
            } else {
                logw("unregisterForDataCallListChanged listener not find " + listener);
            }
        }
    }

    public void notifyImsEventListener(int eventType, int eventCode, ImsSuppServiceNotification ssNotification) {
        logd("notifyImsEvent->eventType:" + eventType + " eventCode:" + eventCode + " ssNotification:" + ssNotification);
        if (this.mIImsEventListeners.size() < 1) {
            logw("notifyImsEvent, Listener not registered.");
            return;
        }
        synchronized (this.mIImsEventListeners) {
            try {
                for (IImsEventListener l : this.mIImsEventListeners.values()) {
                    switch (eventType) {
                        case 100:
                            l.onImsRegisterEvent(eventCode);
                            break;
                        case 200:
                            try {
                                l.onImsCallEvent(eventCode);
                            } catch (RemoteException e) {
                                logi("DeadObjectException : l = " + l);
                            } catch (NullPointerException e2) {
                                logi("NullPointerException : l = " + l);
                            }
                            break;
                        default:
                            break;
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void notifyVoWiFiAvailableState(int slotId, boolean iwlanAvaliable) {
        logd("notifyVoWiFiAvailableState->slotId" + slotId + "iwlanAvaliable:" + iwlanAvaliable);
        if (this.mIVoWiFiAvailabilityCallbacks.size() < 1) {
            logw("notifyVoWiFiAvailableState, Callback not registered.");
            return;
        }
        synchronized (this.mIVoWiFiAvailabilityCallbacks) {
            try {
                for (IVoWiFiAvailabilityCallback callback : this.mIVoWiFiAvailabilityCallbacks.values()) {
                    if (iwlanAvaliable) {
                        try {
                            try {
                                callback.onVoWiFiAvailable(slotId);
                            } catch (RemoteException e) {
                                logi("notifyVoWiFiAvailableState DeadObjectException : callback = " + callback);
                            }
                        } catch (NullPointerException e2) {
                            logi("notifyVoWiFiAvailableState NullPointerException : callback = " + callback);
                        }
                    } else {
                        callback.onVoWiFiUnavailable(slotId);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void notifyVoWiFiAttachStateChange(int slotId, int pdnState) {
        logd("notifyVoWiFiAttachStateChange->slotId" + slotId + "pdnState:" + pdnState);
        if (this.mIVoWiFiAttachCallbacks.size() < 1) {
            logw("notifyVoWiFiAttachStateChange, Callback not registered.");
            return;
        }
        synchronized (this.mIVoWiFiAttachCallbacks) {
            try {
                for (IVoWiFiAttachCallback callback : this.mIVoWiFiAttachCallbacks.values()) {
                    try {
                        callback.onVoWiFiAttachStateChanged(slotId, pdnState);
                    } catch (RemoteException e) {
                        logi("notifyVoWiFiAttachStateChange DeadObjectException,callback=" + callback);
                    } catch (NullPointerException e2) {
                        logi("notifyVoWiFiAttachStateChange NullPointerException,callback=" + callback);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void notifyUnsolImsDataCallListChanged(int slotId, List<DataCallResponse> dcList) {
        logd("notifyUnsolImsDataCallListChanged->slotId" + slotId + "dcList:" + dcList);
        if (this.mImsDataCallListChangedCallbacks.size() < 1) {
            logw("notifyUnsolImsDataCallListChanged, Callback not registered.");
            return;
        }
        synchronized (this.mImsDataCallListChangedCallbacks) {
            try {
                for (IImsDataCallListChangedCallback callback : this.mImsDataCallListChangedCallbacks.values()) {
                    try {
                        callback.onImsDataCallListChanged(slotId, dcList);
                    } catch (RemoteException e) {
                        logi("notifyUnsolImsDataCallListChanged DeadObjectException,callback=" + callback);
                    } catch (NullPointerException e2) {
                        logi("notifyUnsolImsDataCallListChanged NullPointerException,callback=" + callback);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void notifyUnsolImsEmergencySupport(int slotId, int support) {
        logi(" notifyUnsolImsEmergencySupport -> support: " + support);
        if (this.mImsEmergencySupportListeners.size() < 1) {
            logw("notifyUnsolImsEmergencySupport, Listener not registered.");
            return;
        }
        synchronized (this.mImsEmergencySupportListeners) {
            try {
                for (IImsEmergencySupportListener l : this.mImsEmergencySupportListeners.values()) {
                    try {
                        try {
                            l.onImsEmergencySupport(slotId, support);
                        } catch (RemoteException e) {
                            logi("DeadObjectException : l = " + l);
                        }
                    } catch (NullPointerException e2) {
                        logi("NullPointerException : l = " + l);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void notifyListenerWhenRegister(IImsRegisterListener listener) {
        int currentImsFeature = getPrimaryCardImsFeature();
        boolean isImsRegistered = (currentImsFeature == 0 || currentImsFeature == 2) || this.mVolteAvailable;
        logi(" notifyListenerWhenRegister() -> isImsRegistered: " + isImsRegistered + " mVolteAvailable:" + this.mVolteAvailable);
        synchronized (this.mImsRegisterListeners) {
            try {
                listener.imsRegisterStateChange(isImsRegistered);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public void notifyImsRegisterState() {
        boolean isImsRegistered = false;
        for (int i = 0; i < this.mImsServiceImplArray.size(); i++) {
            ImsServiceImpl service = this.mImsServiceImplArray.valueAt(i);
            if (service != null) {
                int imsFeature = service.getCurrentImsFeature();
                logi(" notifyImsRegisterState() -> serviceId:" + service.getServiceId() + " imsFeature:" + imsFeature);
                isImsRegistered = isImsRegistered || imsFeature == 0 || imsFeature == 2;
            }
        }
        logi(" notifyImsRegisterState() -> isImsRegistered: " + isImsRegistered);
        synchronized (this.mImsRegisterListeners) {
            for (IImsRegisterListener l : this.mImsRegisterListeners.values()) {
                try {
                    l.imsRegisterStateChange(isImsRegistered);
                } catch (RemoteException e) {
                    logi("DeadObjectException : l = " + l);
                } catch (NullPointerException e2) {
                    logi("NullPointerException : l = " + l);
                }
            }
        }
    }

    public void updateImsRegisterState() {
        synchronized (this.mImsRegisterListeners) {
            for (int i = 0; i < this.mImsServiceImplArray.size(); i++) {
                ImsServiceImpl service = this.mImsServiceImplArray.valueAt(i);
                if (service != null && service.isImsRegisterState() && service.isRadioAvailableForImsService()) {
                    this.mVolteAvailable = true;
                    return;
                }
            }
            this.mVolteAvailable = false;
        }
    }

    private int getReuestId() {
        int i;
        synchronized (this.mRequestLock) {
            this.mRequestId++;
            if (this.mRequestId > 100) {
                this.mRequestId = 0;
            }
            i = this.mRequestId;
        }
        return i;
    }

    class VoLTERegisterListener implements ImsServiceImpl.Listener {
        VoLTERegisterListener() {
        }

        @Override // com.spreadtrum.ims.ImsServiceImpl.Listener
        public void onVoWifiAttachStateChange(int serviceId, int state) {
            ImsService.this.notifyVoWifiAttachStateChange(serviceId - 1, state);
        }
    }

    public boolean isImsEnabled() {
        int currentImsFeature = getPrimaryCardImsFeature();
        return currentImsFeature == 0 || currentImsFeature == 2;
    }

    public boolean isVoWifiEnabled() {
        int currentImsFeature = getPrimaryCardImsFeature();
        return currentImsFeature == 2;
    }

    public boolean isPrimaryCardVoLTEEnabled() {
        int currentImsFeature = getPrimaryCardImsFeature();
        return currentImsFeature == 0;
    }

    public boolean isVoLTEEnabled(int serviceId) {
        int currentImsFeature = getImsFeature(serviceId);
        return currentImsFeature == 0;
    }

    private boolean isVoLTERegisted(int serviceId) {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(serviceId);
        if (imsService == null) {
            return false;
        }
        boolean volteRegistered = imsService.isImsRegisterState();
        return volteRegistered;
    }

    public void onImsCallEnd(int serviceId) {
    }

    public void showHandoverSuccessToast(int serviceId) {
        boolean mShowToast = getBooleanCarrierConfigByServiceId(serviceId, CarrierConfigStrings.KEY_SHOW_IMS_CAPABILITY_CHANGE_TOAST, this.mContext);
        logi("ShowHandoverSuccessToast :" + mShowToast);
        if (mShowToast) {
            notifyImsEventListener(100, 102, null);
        }
    }

    public static TelephonyManager getTelephonyManager(int serviceId, Context context) {
        int subId = getSubIdByServiceId(serviceId);
        return TelephonyManager.from(context).createForSubscriptionId(subId);
    }

    public static boolean getLTECapability(int serviceId, Context context) {
        try {
            ITelephony telephony = ITelephony.Stub.asInterface(ServiceManager.getService("phone"));
            long radioAccessFamily = telephony.getRadioAccessFamily(serviceId - 1, context.getPackageName());
            return (0 == radioAccessFamily || (((long) 266240) & radioAccessFamily) == 0) ? false : true;
        } catch (Exception e) {
            logw("getLTECapability error: serviceId: " + serviceId + " Exception:" + e);
        }
        return false;
    }

    private int getPrimaryCardImsFeature() {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(ImsRegister.getPrimaryCard(this.mPhoneCount) + 1);
        if (imsService != null) {
            return imsService.getCurrentImsFeature();
        }
        return -1;
    }

    private int getImsFeature(int serviceId) {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(serviceId);
        if (imsService != null) {
            return imsService.getCurrentImsFeature();
        }
        return -1;
    }

    private void setCurrentImsFeature(int serviceId, int imsFeature) {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(serviceId);
        if (imsService != null) {
            imsService.setCurrentImsFeature(imsFeature);
        }
    }

    public static boolean getBooleanCarrierConfigByServiceId(int serviceId, String key, Context context) {
        PersistableBundle b;
        int subId = getSubIdByServiceId(serviceId);
        CarrierConfigManager configManager = (CarrierConfigManager) context.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            return b.getBoolean(key);
        }
        return false;
    }

    public static int getIntCarrierConfigByServiceId(int serviceId, String key, Context context) {
        PersistableBundle b;
        int subId = getSubIdByServiceId(serviceId);
        CarrierConfigManager configManager = (CarrierConfigManager) context.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            return b.getInt(key);
        }
        return -1;
    }

    public static int getSubIdByServiceId(int serviceId) {
        int subId = SubscriptionManager.getSubscriptionId(serviceId - 1);
        if (SubscriptionManager.isValidSubscriptionId(subId)) {
            return subId;
        }
        return -1;
    }

    public boolean isRadioSupportImsService(int radioType) {
        switch (radioType) {
            case 14:
            case 19:
            case 20:
                return true;
            default:
                return false;
        }
    }

    private boolean getCarrierValueByServiceId(int serviceId, String key, Context context) {
        PersistableBundle b;
        int subId = getSubIdByServiceId(serviceId);
        boolean value = false;
        CarrierConfigManager configManager = (CarrierConfigManager) context.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            value = b.getBoolean(key);
        }
        logi("getCarrierValueByServiceId serviceId = " + serviceId + " key = " + key + " subId = " + subId + " value = " + value);
        return value;
    }

    private int getWfcMode(int serviceId) {
        int subId = getSubIdByServiceId(serviceId);
        int phoneId = SubscriptionManager.getPhoneId(subId);
        boolean isRoaming = false;
        TelephonyManager tm = TelephonyManager.from(this.mContext);
        if (tm != null) {
            isRoaming = tm.isNetworkRoaming(subId);
        }
        return ImsManager.getInstance(this.mContext, phoneId).getWfcMode(isRoaming);
    }

    public static boolean isRttSupported(int serviceId, Context context) {
        TelephonyManager tm = getTelephonyManager(serviceId, context);
        boolean result = tm != null ? tm.isRttSupported() : false;
        logi("isRttSupported : " + result);
        return result;
    }

    public void setTelephonyProperty(int phoneId, String property, String value) {
        String propVal = "";
        String[] p = null;
        String prop = SystemProperties.get(property);
        if (value == null) {
            value = "";
        }
        value.replace(',', ' ');
        if (prop != null) {
            p = prop.split(",");
        }
        if (!SubscriptionManager.isValidPhoneId(phoneId)) {
            logi("setTelephonyProperty: invalid phoneId=" + phoneId + " property=" + property + " value: " + value + " prop=" + prop);
            return;
        }
        for (int i = 0; i < phoneId; i++) {
            String str = "";
            if (p != null && i < p.length) {
                str = p[i];
            }
            propVal = propVal + str + ",";
        }
        String propVal2 = propVal + value;
        if (p != null) {
            for (int i2 = phoneId + 1; i2 < p.length; i2++) {
                propVal2 = propVal2 + "," + p[i2];
            }
        }
        int propValLen = propVal2.length();
        try {
            propValLen = propVal2.getBytes(AcsProvisioningManager.UTF8_STR).length;
        } catch (UnsupportedEncodingException e) {
            logi("setTelephonyProperty: utf-8 not supported");
        }
        if (propValLen > 91) {
            logi("setTelephonyProperty: property too long phoneId=" + phoneId + " property=" + property + " value: " + value + " propVal=" + propVal2);
            return;
        }
        try {
            SystemProperties.set(property, propVal2);
        } catch (Throwable unused) {
            logw("setTelephonyProperty: SystemProperties.set failed");
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void addImsFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
        synchronized (this.mFeaturesBySlot) {
            SparseArray<ImsFeature> features = this.mFeaturesBySlot.get(slotId);
            if (features == null) {
                logw("Can not add ImsFeatureStatusCallback - no features on slot " + slotId);
                return;
            }
            ImsFeature f = features.get(featureType);
            if (f != null) {
                f.addImsFeatureStatusCallback(c);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public void removeImsFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
        synchronized (this.mFeaturesBySlot) {
            SparseArray<ImsFeature> features = this.mFeaturesBySlot.get(slotId);
            if (features == null) {
                logw("Can not remove ImsFeatureStatusCallback - no features on slot " + slotId);
                return;
            }
            ImsFeature f = features.get(featureType);
            if (f != null) {
                f.removeImsFeatureStatusCallback(c);
            }
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public ImsFeatureConfiguration querySupportedImsFeatures() {
        ImsFeatureConfiguration.Builder build = new ImsFeatureConfiguration.Builder();
        for (int i = 0; i < this.mPhoneCount; i++) {
            build.addFeature(i, 1);
            build.addFeature(i, 0);
        }
        return build.build();
    }

    private void setupFeature(ImsFeature f, int slotId, int featureType) {
        f.initialize(this.mContext, slotId);
        addImsFeature(slotId, featureType, f);
    }

    private void addImsFeature(int slotId, int featureType, ImsFeature f) {
        synchronized (this.mFeaturesBySlot) {
            SparseArray<ImsFeature> features = this.mFeaturesBySlot.get(slotId);
            if (features == null) {
                features = new SparseArray<>();
                this.mFeaturesBySlot.put(slotId, features);
            }
            features.put(featureType, f);
        }
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public long getImsServiceCapabilities() {
        return 0L;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public ImsRegistrationImpl getRegistration(int slotId) {
        logi("getRegistration-> slotId: " + slotId);
        ImsRegistrationImpl imsRegistrationImpl = this.mImsRegImplArray.get(slotId + 1);
        return imsRegistrationImpl;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public ImsConfigImpl getImsConfig(int slotId) {
        logi("getImsConfig-> slotId: " + slotId);
        ImsConfigImpl imsConfigImpl = this.mImsConfigImplArray.get(slotId + 1);
        return imsConfigImpl;
    }

    public ImsRadioInterface getImsRadioInterface(int slotId) {
        logi("getImsRadioInterface-> slotId: " + slotId);
        ImsRadioInterface imsRadioInterface = this.mImsRadioInterfaceArray.get(slotId);
        return imsRadioInterface;
    }

    @Override // com.spreadtrum.ims.ImsAdapter
    public SipTransportImpl getSipTransport(int slotId) {
        logi("getSipTransport-> slotId: " + slotId);
        SipTransportImpl sipTransportImpl = this.mSipTransportImplArray.get(slotId + 1);
        return sipTransportImpl;
    }

    public AcsController getAcsController(int slotId) {
        logi("getAcsController-> slotId: " + slotId);
        AcsController acsController = this.mAcsControllerArray.get(slotId + 1);
        return acsController;
    }

    public void notifyImsRegistration(int serviceId, boolean isRegistered, boolean isVolte) {
        this.mImsRegImplArray.get(serviceId).notifyImsRegistration(isRegistered, isVolte);
    }

    public void notifyVoWifiAttachStateChange(int slotId, int state) {
        logi("notifyVoWifiAttachStateChange -> slot:" + slotId + " state:" + state);
        for (IIwlanAttachActionListener listener : this.mIwlanAttachActionListeners.values()) {
            try {
                listener.onVoWifiAttachStateChange(slotId, state);
            } catch (RemoteException e) {
                logw("DeadObjectException : listener = " + listener);
            } catch (NullPointerException e2) {
                logw("NullPointerException : listener = " + listener);
            }
        }
    }

    public void onMmsTransportStateChange(int slotId, boolean isRetrySend) {
        logd("onMmsTransportStateChange slotId:" + slotId + " isRetrySend:" + isRetrySend);
        for (IIwlanMmsActionListener listener : this.mIwlanMmsActionListeners.values()) {
            try {
                listener.onMmsTransportStateChange(slotId, isRetrySend);
            } catch (RemoteException e) {
                logi("DeadObjectException : listener = " + listener);
            } catch (NullPointerException e2) {
                logw("NullPointerException : listener = " + listener);
            }
        }
    }

    public void onWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) {
        logd("onWifiIPStateChange isWifiConnected:" + isWifiConnected + " isWifiIPAvailable:" + isWifiIPAvailable);
        for (IWifiIPStateListener listener : this.mWifiIPStateListeners.values()) {
            try {
                listener.onWifiIPStateChange(isWifiConnected, isWifiIPAvailable);
            } catch (RemoteException e) {
                logi("DeadObjectException : listener = " + listener);
            } catch (NullPointerException e2) {
                logw("NullPointerException : listener = " + listener);
            }
        }
    }

    private int getVoWifiDebugMode() {
        boolean isVowifiLabSimEnable = SystemProperties.getBoolean(PROPERTY_VOWIFI_LAB_SIM_ENABLE, false);
        boolean isVowifiWhiteListEnable = SystemProperties.getBoolean(PROPERTY_VOWIFI_WHITELIST_ENABLE, false);
        if (isVowifiLabSimEnable) {
            logi("VoWifi Engineer Mode Lab SIM Enable");
            return 2;
        }
        if (!isVowifiWhiteListEnable) {
            return 0;
        }
        logi("VoWifi Engineer Mode WhiteList Enable");
        return 1;
    }

    public void updateWifiCallingState(boolean isWifiCall) {
        for (int i = 0; i < this.mImsServiceImplArray.size(); i++) {
            ImsServiceImpl imsService = this.mImsServiceImplArray.valueAt(i);
            if (imsService != null) {
                imsService.notifyWifiCalling(isWifiCall);
            }
        }
    }

    public String getCallSessionId(String callId) {
        Log.d(TAG, "getCallSessionId callId:" + callId);
        if (this.mImsCallIdsInfor == null || TextUtils.isEmpty(callId) || (this.mImsCallIdsInfor.mImsCallSessionIdByConnCallIds.size() == 0 && this.mImsCallIdsInfor.mImsCallSessionIdByConfCallIds.size() == 0)) {
            Log.d(TAG, "getCallSessionId no call return mImsCallIdsInfor:" + this.mImsCallIdsInfor);
            return "";
        }
        for (Map.Entry<String, String> entry : this.mImsCallIdsInfor.mImsCallSessionIdByConnCallIds.entrySet()) {
            String connCallId = entry.getKey();
            String callSessionId = entry.getValue();
            Log.d(TAG, "getCallSessionId connCall Id:" + connCallId + ", callSessionId:" + callSessionId);
            if (!TextUtils.isEmpty(connCallId) && connCallId.contains(callId)) {
                return callSessionId;
            }
        }
        for (Map.Entry<String, String> entry2 : this.mImsCallIdsInfor.mImsCallSessionIdByConfCallIds.entrySet()) {
            String confCallId = entry2.getKey();
            String callSessionId2 = entry2.getValue();
            Log.d(TAG, "getCallSessionId confCallId:" + confCallId + ", callSessionId:" + callSessionId2);
            if (!TextUtils.isEmpty(confCallId) && confCallId.contains(callId)) {
                return callSessionId2;
            }
        }
        return "";
    }

    public String getCallId(String callSessionIndex) {
        Log.d(TAG, "getCallId callSessionIndex:" + callSessionIndex);
        if (this.mImsCallIdsInfor == null || TextUtils.isEmpty(callSessionIndex) || (this.mImsCallIdsInfor.mImsCallSessionIdByConnCallIds.size() == 0 && this.mImsCallIdsInfor.mImsCallSessionIdByConfCallIds.size() == 0)) {
            Log.d(TAG, "getCallId no call return mImsCallIdsInfor:" + this.mImsCallIdsInfor);
            return "";
        }
        for (Map.Entry<String, String> entry : this.mImsCallIdsInfor.mImsCallSessionIdByConnCallIds.entrySet()) {
            String connCallId = entry.getKey();
            String callSessionId = entry.getValue();
            Log.d(TAG, "getCallId connCall Id:" + connCallId + ", callSessionId:" + callSessionId);
            if (callSessionIndex.equals(callSessionId) && !TextUtils.isEmpty(connCallId) && connCallId.indexOf(95) > 0) {
                return connCallId.substring(0, connCallId.indexOf(95));
            }
        }
        for (Map.Entry<String, String> entry2 : this.mImsCallIdsInfor.mImsCallSessionIdByConfCallIds.entrySet()) {
            String confCallId = entry2.getKey();
            String callSessionId2 = entry2.getValue();
            Log.d(TAG, "getCallId confCallId:" + confCallId + ", callSessionId:" + callSessionId2);
            if (callSessionIndex.equals(callSessionId2) && !TextUtils.isEmpty(confCallId) && confCallId.indexOf(95) > 0) {
                return confCallId.substring(0, confCallId.indexOf(95));
            }
        }
        return "";
    }

    public ImsServiceCallTracker getImsServiceCallTracker(int phoneId) {
        ImsServiceImpl imsService = this.mImsServiceImplArray.get(phoneId + 1);
        if (imsService != null) {
            return imsService.getImsServiceCallTracker();
        }
        return null;
    }

    public Executor getExecutor() {
        return new ImsService$$ExternalSyntheticLambda0();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String msg) {
        Log.i(TAG, msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logd(String msg) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.d(TAG, msg);
        }
    }

    private static void logw(String msg) {
        Log.w(TAG, msg);
    }
}
