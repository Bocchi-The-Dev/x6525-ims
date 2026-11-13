package com.spreadtrum.ims;

import android.content.Context;
import android.net.LinkProperties;
import android.net.Uri;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.IBinder;
import android.os.IHwBinder;
import android.os.Message;
import android.os.PowerManager;
import android.os.Registrant;
import android.os.RegistrantList;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.WorkSource;
import android.provider.Settings;
import android.telephony.AccessNetworkConstants;
import android.telephony.NeighboringCellInfo;
import android.telephony.Rlog;
import android.telephony.TelephonyHistogram;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.SipMessage;
import android.telephony.ims.feature.RcsFeature;
import android.util.SparseArray;
import com.android.internal.telephony.CallForwardInfo;
import com.android.internal.telephony.ClientWakelockTracker;
import com.android.internal.telephony.CommandException;
import com.android.internal.telephony.DriverCall;
import com.android.internal.telephony.HalVersion;
import com.android.internal.telephony.HardwareConfig;
import com.android.internal.telephony.RadioBugDetector;
import com.android.internal.telephony.UUSInfo;
import com.android.internal.telephony.metrics.TelephonyMetrics;
import com.android.internal.util.FunctionalUtils;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import vendor.sprd.hardware.radio.ims.V1_0.IImsRadio;
import vendor.sprd.hardware.radio.ims.V1_0.ImsRadioResponseInfo;
import vendor.sprd.hardware.radio.ims.V1_1.RcsSipMessage;
import vendor.unisoc.hardware.radio.ims.DataCallFailCauseExt;
import vendor.unisoc.hardware.radio.ims.Dial;
import vendor.unisoc.hardware.radio.ims.ImsCallExtInfo;
import vendor.unisoc.hardware.radio.ims.UusInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsRadioInterface {
    static final String ACK_WAKELOCK_NAME = "ACK_WL";
    private static final boolean DBG;
    private static final int DEFAULT_ACK_WAKE_LOCK_TIMEOUT_MS = 200;
    private static final int DEFAULT_BLOCKING_MESSAGE_RESPONSE_TIMEOUT_MS = 2000;
    private static final int DEFAULT_WAKE_LOCK_TIMEOUT_MS = 60000;
    static final int EVENT_ACK_WAKE_LOCK_TIMEOUT = 4;
    static final int EVENT_AIDL_PROXY_DEAD = 6;
    static final int EVENT_RADIO_PROXY_DEAD = 5;
    static final int EVENT_WAKE_LOCK_TIMEOUT = 2;
    public static final int FOR_ACK_WAKELOCK = 1;
    public static final int FOR_WAKELOCK = 0;
    public static final int GET_RAT_CAP_NV_CONFIG = -1;
    public static final int GET_RAT_CAP_RESULT = 0;
    static final String[] HIDL_SERVICE_NAME;
    static final int IMS_AIDL_SERVICE = 1;
    public static final HalVersion IMS_RADIO_HAL_VERSION_1_0;
    public static final HalVersion IMS_RADIO_HAL_VERSION_1_1;
    public static final HalVersion IMS_RADIO_HAL_VERSION_2_0;
    public static final HalVersion IMS_RADIO_HAL_VERSION_2_1;
    public static final HalVersion IMS_RADIO_HAL_VERSION_UNKNOWN;
    public static final HalVersion IMS_RADIO_HAL_VERSION_UNSUPPORTED;
    static final int IMS_RADIO_SERVICE = 0;
    public static final int INVALID_WAKELOCK = -1;
    static final boolean LOGD = true;
    static final boolean LOGV = false;
    static final String LOG_TAG = "ImsRIL";
    static final int MAX_SERVICE_IDX = 1;
    public static final int MEDIA_REQUEST_AUDIO_RTT_DOWNGRADE_AUDIO = 12;
    public static final int MEDIA_REQUEST_AUDIO_UPGRADE_AUDIO_RTT = 11;
    public static final int MEDIA_REQUEST_AUDIO_UPGRADE_VIDEO_BIDIRECTIONAL = 1;
    public static final int MEDIA_REQUEST_AUDIO_UPGRADE_VIDEO_RX = 3;
    public static final int MEDIA_REQUEST_AUDIO_UPGRADE_VIDEO_TX = 2;
    public static final int MEDIA_REQUEST_DEFAULT = 0;
    public static final int MEDIA_REQUEST_VIDEO_BIDIRECTIONAL_DOWNGRADE_AUDIO = 6;
    public static final int MEDIA_REQUEST_VIDEO_BIDIRECTIONAL_DOWNGRADE_VIDEO_RX = 10;
    public static final int MEDIA_REQUEST_VIDEO_BIDIRECTIONAL_DOWNGRADE_VIDEO_TX = 9;
    public static final int MEDIA_REQUEST_VIDEO_RX_DOWNGRADE_AUDIO = 8;
    public static final int MEDIA_REQUEST_VIDEO_RX_UPGRADE_VIDEO_BIDIRECTIONAL = 5;
    public static final int MEDIA_REQUEST_VIDEO_TX_DOWNGRADE_AUDIO = 7;
    public static final int MEDIA_REQUEST_VIDEO_TX_UPGRADE_VIDEO_BIDIRECTIONAL = 4;
    static final int MIN_SERVICE_IDX = 0;
    static final int RIL_HISTOGRAM_BUCKET_COUNT = 5;
    static final String WAKELOCK_TAG = "*unisoc-ims-radio*";
    static SparseArray<TelephonyHistogram> mRilTimeHistograms;
    final BinderServiceDeathRecipient mAIDLProxyDeathRecipients;
    final PowerManager.WakeLock mAckWakeLock;
    final int mAckWakeLockTimeout;
    volatile int mAckWlSequenceNum;
    private WorkSource mActiveWakelockWorkSource;
    protected RegistrantList mAvailRegistrants;
    protected RegistrantList mCallStateRegistrants;
    private final ClientWakelockTracker mClientWakelockTracker;
    Context mContext;
    private final SparseArray<Set<Integer>> mDisabledRadioServices;
    protected RegistrantList mIccRefreshRegistrants;
    protected RegistrantList mIccStatusChangedRegistrants;
    ImsAidlServiceIndication mImsAidlServiceIndication;
    ImsAidlServiceResponse mImsAidlServiceResponse;
    protected RegistrantList mImsBearerStateRegistrants;
    protected RegistrantList mImsCallStateRegistrants;
    protected RegistrantList mImsEncryptCallInfoRegistrant;
    protected RegistrantList mImsHandoverRequestRegistrant;
    protected RegistrantList mImsHandoverStatusRegistrant;
    protected RegistrantList mImsNetworkInfoRegistrant;
    protected RegistrantList mImsNetworkStateChangedRegistrants;
    private ImsRadioServiceProxy mImsRadioServiceProxy;
    protected RegistrantList mImsRegAddressRegistrant;
    protected RegistrantList mImsVideoQosRegistrant;
    protected RegistrantList mImsWiFiParamRegistrant;
    private TelephonyMetrics mMetrics;
    protected RegistrantList mNotAvailRegistrants;
    protected RegistrantList mOffOrNotAvailRegistrants;
    protected RegistrantList mOnRegistrants;
    final Integer mPhoneId;
    private WorkSource mRILDefaultWorkSource;
    private RadioBugDetector mRadioBugDetector;
    ImsRadioIndication mRadioIndication;
    volatile IImsRadio mRadioProxy;
    final RadioProxyDeathRecipient mRadioProxyDeathRecipient;
    ImsRadioResponse mRadioResponse;
    protected RegistrantList mRadioStateChangedRegistrants;
    private Map<Integer, HalVersion> mRadioVersion;
    SparseArray<RILRequest> mRequestList;
    protected RegistrantList mRilConnectedRegistrants;
    final RilHandler mRilHandler;
    private final SparseArray<AtomicLong> mServiceCookies;
    protected RegistrantList mSrvccStateRegistrants;
    protected RegistrantList mSsnRegistrants;
    protected int mState;
    protected Object mStateMonitor;
    protected RegistrantList mUnsolAirPlaneModeExitRegistrants;
    protected RegistrantList mUnsolAtCmdImsRegistrants;
    protected RegistrantList mUnsolCapabilitiesChanged;
    protected RegistrantList mUnsolCtccAutoSwitchRegistrants;
    protected RegistrantList mUnsolDataCallListChangedRegistrants;
    protected RegistrantList mUnsolEarlyMediaRegistrants;
    protected RegistrantList mUnsolEnableExceptionEventsRegistrants;
    protected RegistrantList mUnsolFeatureTagRegistrationChangedRegistrants;
    protected RegistrantList mUnsolHdStatusdRegistrants;
    protected RegistrantList mUnsolHoldToneRegistrants;
    protected RegistrantList mUnsolImsCallTextInforRegistrants;
    protected RegistrantList mUnsolImsCbPwdRequiredRegistrants;
    protected RegistrantList mUnsolImsConfigurationChangedRegistrants;
    protected RegistrantList mUnsolImsCsfbVendorCauseRegistrant;
    protected RegistrantList mUnsolImsEmergencySupportRegistrants;
    protected RegistrantList mUnsolImsErrorCauseRegistrant;
    protected RegistrantList mUnsolImsHandoverStateRegistrants;
    protected RegistrantList mUnsolImsNewSmsStatusReportRegistrants;
    protected RegistrantList mUnsolImsPdnRejCauseRegistrants;
    protected RegistrantList mUnsolOnImsUssdRegistrants;
    protected RegistrantList mUnsolPublishUpdateChangedRegistrants;
    protected RegistrantList mUnsolRealSimStateChangedRegistrants;
    protected RegistrantList mUnsolReceiveSipMessageRegistrants;
    protected RegistrantList mUnsolRemoteCapabilitiesRequest;
    protected RegistrantList mUnsolResourceTerminated;
    protected RegistrantList mUnsolRttCPSCapabilityChangeRegistrants;
    protected RegistrantList mUnsolRttMessageReceivedRegistrants;
    protected RegistrantList mUnsolSendSipMessageResultRegistrants;
    protected RegistrantList mUnsolSubscriberAssociatedUriChangeRegistrants;
    protected RegistrantList mUnsolTerminated;
    protected RegistrantList mUnsolUnpublishRegistrants;
    protected RegistrantList mUnsolVoWifiAttachStateRegistrants;
    protected RegistrantList mUnsolVoWifiEmergencyAttachStateRegistrants;
    protected RegistrantList mUnsolVolteEmergencyBearerStateRegistrants;
    final PowerManager.WakeLock mWakeLock;
    int mWakeLockCount;
    final int mWakeLockTimeout;
    volatile int mWlSequenceNum;

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
        IMS_RADIO_HAL_VERSION_UNKNOWN = HalVersion.UNKNOWN;
        IMS_RADIO_HAL_VERSION_UNSUPPORTED = HalVersion.UNSUPPORTED;
        IMS_RADIO_HAL_VERSION_1_0 = new HalVersion(1, 0);
        IMS_RADIO_HAL_VERSION_1_1 = new HalVersion(1, 1);
        IMS_RADIO_HAL_VERSION_2_0 = new HalVersion(2, 0);
        IMS_RADIO_HAL_VERSION_2_1 = new HalVersion(2, 1);
        mRilTimeHistograms = new SparseArray<>();
        HIDL_SERVICE_NAME = new String[]{"slot1", "slot2", "slot3"};
    }

    public static List<TelephonyHistogram> getTelephonyRILTimingHistograms() {
        List<TelephonyHistogram> list;
        synchronized (mRilTimeHistograms) {
            list = new ArrayList<>(mRilTimeHistograms.size());
            for (int i = 0; i < mRilTimeHistograms.size(); i++) {
                TelephonyHistogram entry = new TelephonyHistogram(mRilTimeHistograms.valueAt(i));
                list.add(entry);
            }
        }
        return list;
    }

    class RilHandler extends Handler {
        WeakReference<ImsRadioInterface> imsRadioInterfaceWR;

        RilHandler(ImsRadioInterface outerImsRadioInterface) {
            this.imsRadioInterfaceWR = new WeakReference<>(outerImsRadioInterface);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsRadioInterface imsRadioInterface = this.imsRadioInterfaceWR.get();
            if (imsRadioInterface == null) {
                Rlog.e(ImsRadioInterface.LOG_TAG, "handleMessage->outer reference is null. msg drop:" + msg.what);
                return;
            }
            switch (msg.what) {
                case 2:
                    synchronized (imsRadioInterface.mRequestList) {
                        if (msg.arg1 == imsRadioInterface.mWlSequenceNum && imsRadioInterface.clearWakeLock(0)) {
                            if (imsRadioInterface.mRadioBugDetector != null) {
                                imsRadioInterface.mRadioBugDetector.processWakelockTimeout();
                            }
                            int count = imsRadioInterface.mRequestList.size();
                            Rlog.d(ImsRadioInterface.LOG_TAG, "WAKE_LOCK_TIMEOUT  mRequestList=" + count);
                            for (int i = 0; i < count; i++) {
                                RILRequest rr = imsRadioInterface.mRequestList.valueAt(i);
                                Rlog.d(ImsRadioInterface.LOG_TAG, i + ": [" + rr.mSerial + "] " + ImsRadioInterface.requestToString(rr.mRequest));
                            }
                        }
                        break;
                    }
                    return;
                case 3:
                default:
                    return;
                case 4:
                    int radioService = msg.arg1;
                    if (radioService == imsRadioInterface.mAckWlSequenceNum && imsRadioInterface.clearWakeLock(1) && IMSLogController.IMS_DEBUG) {
                        Rlog.d(ImsRadioInterface.LOG_TAG, "ACK_WAKE_LOCK_TIMEOUT");
                        return;
                    }
                    return;
                case 5:
                    int aidlService = msg.arg1;
                    ImsRadioInterface.this.riljLog("handleMessage: EVENT_RADIO_PROXY_DEAD cookie = " + msg.obj + ", service = " + ImsRadioInterface.serviceToString(aidlService) + ", service cookie = " + ImsRadioInterface.this.mServiceCookies.get(aidlService));
                    if (((Long) msg.obj).longValue() == ((AtomicLong) ImsRadioInterface.this.mServiceCookies.get(aidlService)).get()) {
                        imsRadioInterface.resetProxyAndRequestList(aidlService);
                        return;
                    }
                    return;
                case 6:
                    int aidlService2 = msg.arg1;
                    AtomicLong obj = (AtomicLong) msg.obj;
                    ImsRadioInterface.this.riljLog("handleMessage: EVENT_AIDL_PROXY_DEAD cookie = " + msg.obj + ", service = " + ImsRadioInterface.serviceToString(aidlService2) + ", cookie = " + ImsRadioInterface.this.mServiceCookies.get(aidlService2));
                    if (obj.get() == ((AtomicLong) ImsRadioInterface.this.mServiceCookies.get(aidlService2)).get()) {
                        imsRadioInterface.resetProxyAndRequestList(aidlService2);
                        return;
                    }
                    return;
            }
        }
    }

    public RadioBugDetector getRadioBugDetector() {
        if (this.mRadioBugDetector == null) {
            this.mRadioBugDetector = new RadioBugDetector(this.mContext, this.mPhoneId.intValue());
        }
        return this.mRadioBugDetector;
    }

    final class RadioProxyDeathRecipient implements IHwBinder.DeathRecipient {
        RadioProxyDeathRecipient() {
        }

        public void serviceDied(long cookie) {
            ImsRadioInterface.this.riljLog("serviceDied");
            ImsRadioInterface.this.mRilHandler.sendMessage(ImsRadioInterface.this.mRilHandler.obtainMessage(5, 0, 0, Long.valueOf(cookie)));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void resetProxyAndRequestList(int service) {
        try {
            if (service == 0) {
                this.mRadioProxy = null;
            } else {
                this.mImsRadioServiceProxy.clear();
            }
            this.mServiceCookies.get(service).incrementAndGet();
            setRadioState(2, true);
            RILRequest.resetSerial();
            clearRequestList(1, LOGV);
            if (service == 0) {
                getRadioProxy(null);
            } else {
                getRadioServiceProxy(1, (Message) null);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized IImsRadio getRadioProxy(Message result) {
        if (this.mRadioVersion.containsKey(0) && this.mRadioVersion.get(0).greaterOrEqual(IMS_RADIO_HAL_VERSION_2_0)) {
            return null;
        }
        if (this.mRadioProxy != null) {
            return this.mRadioProxy;
        }
        try {
            if (!this.mDisabledRadioServices.get(0).contains(this.mPhoneId)) {
                try {
                    this.mRadioProxy = vendor.sprd.hardware.radio.ims.V1_1.IImsRadio.getService(HIDL_SERVICE_NAME[this.mPhoneId.intValue()], true);
                    this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_1_1);
                } catch (NoSuchElementException e) {
                    riljLoge("getRadioProxy_V1.1: NoSuchElementException!");
                }
                if (this.mRadioProxy == null) {
                    try {
                        this.mRadioProxy = IImsRadio.getService(HIDL_SERVICE_NAME[this.mPhoneId.intValue()], true);
                        this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_1_0);
                    } catch (NoSuchElementException e2) {
                        riljLoge("getRadioProxy_V1.0: NoSuchElementException!");
                    }
                }
                if (this.mRadioProxy != null) {
                    this.mRadioProxy.linkToDeath(this.mRadioProxyDeathRecipient, this.mServiceCookies.get(0).incrementAndGet());
                    this.mRadioProxy.setImsResponseFunctions(this.mRadioResponse, this.mRadioIndication);
                } else {
                    this.mDisabledRadioServices.get(0).add(this.mPhoneId);
                    riljLoge("getRadioProxy: mRadioProxy for " + HIDL_SERVICE_NAME[this.mPhoneId.intValue()] + " is disabled");
                }
            } else {
                riljLoge("getRadioProxy: mRadioProxy for " + HIDL_SERVICE_NAME[this.mPhoneId.intValue()] + " is disabled");
            }
        } catch (RemoteException e3) {
            this.mRadioProxy = null;
            riljLoge("RadioProxy getService/setResponseFunctions: " + e3);
        }
        if (this.mRadioProxy == null) {
            riljLoge("getRadioProxy: mRadioProxy == null");
            if (result != null) {
                AsyncResult.forMessage(result, (Object) null, CommandException.fromRilErrno(1));
                result.sendToTarget();
            }
        }
        return this.mRadioProxy;
    }

    public ImsRadioInterface(Context context, Integer instanceId) {
        this(context, instanceId, null);
    }

    public ImsRadioInterface(Context context, Integer instanceId, ImsRadioServiceProxy imsproxy) {
        this.mRadioVersion = new HashMap();
        this.mClientWakelockTracker = new ClientWakelockTracker();
        this.mWlSequenceNum = 0;
        this.mAckWlSequenceNum = 0;
        this.mRequestList = new SparseArray<>();
        this.mDisabledRadioServices = new SparseArray<>();
        this.mRadioBugDetector = null;
        this.mRadioProxy = null;
        this.mServiceCookies = new SparseArray<>();
        this.mMetrics = TelephonyMetrics.getInstance();
        this.mStateMonitor = new Object();
        this.mState = 2;
        this.mRadioStateChangedRegistrants = new RegistrantList();
        this.mOnRegistrants = new RegistrantList();
        this.mAvailRegistrants = new RegistrantList();
        this.mOffOrNotAvailRegistrants = new RegistrantList();
        this.mNotAvailRegistrants = new RegistrantList();
        this.mCallStateRegistrants = new RegistrantList();
        this.mSrvccStateRegistrants = new RegistrantList();
        this.mSsnRegistrants = new RegistrantList();
        this.mIccRefreshRegistrants = new RegistrantList();
        this.mIccStatusChangedRegistrants = new RegistrantList();
        this.mUnsolImsCsfbVendorCauseRegistrant = new RegistrantList();
        this.mUnsolImsErrorCauseRegistrant = new RegistrantList();
        this.mImsCallStateRegistrants = new RegistrantList();
        this.mImsNetworkStateChangedRegistrants = new RegistrantList();
        this.mImsBearerStateRegistrants = new RegistrantList();
        this.mUnsolHdStatusdRegistrants = new RegistrantList();
        this.mImsVideoQosRegistrant = new RegistrantList();
        this.mImsHandoverRequestRegistrant = new RegistrantList();
        this.mImsHandoverStatusRegistrant = new RegistrantList();
        this.mImsNetworkInfoRegistrant = new RegistrantList();
        this.mImsRegAddressRegistrant = new RegistrantList();
        this.mImsWiFiParamRegistrant = new RegistrantList();
        this.mUnsolEarlyMediaRegistrants = new RegistrantList();
        this.mUnsolHoldToneRegistrants = new RegistrantList();
        this.mUnsolImsNewSmsStatusReportRegistrants = new RegistrantList();
        this.mUnsolRttCPSCapabilityChangeRegistrants = new RegistrantList();
        this.mUnsolRttMessageReceivedRegistrants = new RegistrantList();
        this.mUnsolRemoteCapabilitiesRequest = new RegistrantList();
        this.mUnsolCapabilitiesChanged = new RegistrantList();
        this.mUnsolResourceTerminated = new RegistrantList();
        this.mUnsolTerminated = new RegistrantList();
        this.mUnsolSendSipMessageResultRegistrants = new RegistrantList();
        this.mUnsolReceiveSipMessageRegistrants = new RegistrantList();
        this.mUnsolImsConfigurationChangedRegistrants = new RegistrantList();
        this.mUnsolFeatureTagRegistrationChangedRegistrants = new RegistrantList();
        this.mUnsolPublishUpdateChangedRegistrants = new RegistrantList();
        this.mUnsolUnpublishRegistrants = new RegistrantList();
        this.mRilConnectedRegistrants = new RegistrantList();
        this.mUnsolVoWifiAttachStateRegistrants = new RegistrantList();
        this.mUnsolImsHandoverStateRegistrants = new RegistrantList();
        this.mUnsolAirPlaneModeExitRegistrants = new RegistrantList();
        this.mUnsolVolteEmergencyBearerStateRegistrants = new RegistrantList();
        this.mUnsolVoWifiEmergencyAttachStateRegistrants = new RegistrantList();
        this.mUnsolRealSimStateChangedRegistrants = new RegistrantList();
        this.mUnsolOnImsUssdRegistrants = new RegistrantList();
        this.mUnsolCtccAutoSwitchRegistrants = new RegistrantList();
        this.mUnsolSubscriberAssociatedUriChangeRegistrants = new RegistrantList();
        this.mUnsolImsCallTextInforRegistrants = new RegistrantList();
        this.mUnsolImsEmergencySupportRegistrants = new RegistrantList();
        this.mUnsolDataCallListChangedRegistrants = new RegistrantList();
        this.mUnsolImsPdnRejCauseRegistrants = new RegistrantList();
        this.mImsEncryptCallInfoRegistrant = new RegistrantList();
        this.mUnsolEnableExceptionEventsRegistrants = new RegistrantList();
        this.mUnsolImsCbPwdRequiredRegistrants = new RegistrantList();
        this.mUnsolAtCmdImsRegistrants = new RegistrantList();
        this.mContext = context;
        this.mPhoneId = instanceId;
        try {
            if (isImsRadioVersion2_0()) {
                this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_2_0);
            } else {
                this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_UNKNOWN);
            }
        } catch (SecurityException e) {
            riljLog("AIDL radio service proxy is null.");
        }
        riljLog(" init mPhoneId=" + instanceId + ")");
        if (isRadioBugDetectionEnabled()) {
            this.mRadioBugDetector = new RadioBugDetector(context, this.mPhoneId.intValue());
        }
        this.mRadioResponse = new ImsRadioResponse(this);
        this.mRadioIndication = new ImsRadioIndication(this);
        this.mImsAidlServiceResponse = new ImsAidlServiceResponse(this);
        this.mImsAidlServiceIndication = new ImsAidlServiceIndication(this);
        this.mRilHandler = new RilHandler(this);
        this.mRadioProxyDeathRecipient = new RadioProxyDeathRecipient();
        this.mAIDLProxyDeathRecipients = new BinderServiceDeathRecipient();
        for (int service = 0; service <= 1; service++) {
            this.mDisabledRadioServices.put(service, new HashSet());
            this.mServiceCookies.put(service, new AtomicLong(0L));
        }
        if (imsproxy == null) {
            this.mImsRadioServiceProxy = new ImsRadioServiceProxy();
        } else {
            this.mImsRadioServiceProxy = imsproxy;
        }
        PowerManager pm = (PowerManager) context.getSystemService("power");
        this.mWakeLock = pm.newWakeLock(1, WAKELOCK_TAG);
        this.mWakeLock.setReferenceCounted(LOGV);
        this.mAckWakeLock = pm.newWakeLock(1, ACK_WAKELOCK_NAME);
        this.mAckWakeLock.setReferenceCounted(LOGV);
        this.mWakeLockTimeout = SystemProperties.getInt("ro.ril.wake_lock_timeout", DEFAULT_WAKE_LOCK_TIMEOUT_MS);
        this.mAckWakeLockTimeout = SystemProperties.getInt("ro.ril.wake_lock_timeout", 200);
        this.mWakeLockCount = 0;
        this.mRILDefaultWorkSource = new WorkSource(context.getApplicationInfo().uid, context.getPackageName());
        this.mActiveWakelockWorkSource = new WorkSource();
        for (int service2 = 0; service2 <= 1; service2++) {
            if (service2 == 0) {
                getRadioProxy(null);
            } else if (imsproxy == null) {
                getRadioServiceProxy(service2, (Message) null);
            }
            riljLog("HAL version of " + serviceToString(service2) + ": " + this.mRadioVersion.get(Integer.valueOf(service2)));
        }
    }

    protected void setRadioState(int newState, boolean forceNotifyRegistrants) {
        synchronized (this.mStateMonitor) {
            int oldState = this.mState;
            this.mState = newState;
            if (oldState != this.mState || forceNotifyRegistrants) {
                this.mRadioStateChangedRegistrants.notifyRegistrants();
                if (this.mState != 2 && oldState == 2) {
                    this.mAvailRegistrants.notifyRegistrants();
                }
                if (this.mState == 2 && oldState != 2) {
                    this.mNotAvailRegistrants.notifyRegistrants();
                }
                if (this.mState == 1 && oldState != 1) {
                    this.mOnRegistrants.notifyRegistrants();
                }
                if ((this.mState == 0 || this.mState == 2) && oldState == 1) {
                    this.mOffOrNotAvailRegistrants.notifyRegistrants();
                }
            }
        }
    }

    void notifyRegistrantsRilConnectionChanged(int rilVer) {
        if (this.mRilConnectedRegistrants != null) {
            this.mRilConnectedRegistrants.notifyRegistrants(new AsyncResult((Object) null, new Integer(rilVer), (Throwable) null));
        }
    }

    public void registerForRilConnected(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mRilConnectedRegistrants.add(r);
        r.notifyRegistrant(new AsyncResult((Object) null, new Integer(1), (Throwable) null));
    }

    public void unregisterForRilConnected(Handler h) {
        this.mRilConnectedRegistrants.remove(h);
    }

    public void registerForRadioStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        synchronized (this.mStateMonitor) {
            this.mRadioStateChangedRegistrants.add(r);
            r.notifyRegistrant();
        }
    }

    public void unregisterForRadioStateChanged(Handler h) {
        synchronized (this.mStateMonitor) {
            this.mRadioStateChangedRegistrants.remove(h);
        }
    }

    public void registerForOn(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        synchronized (this.mStateMonitor) {
            this.mOnRegistrants.add(r);
            if (this.mState == 1) {
                r.notifyRegistrant(new AsyncResult((Object) null, (Object) null, (Throwable) null));
            }
        }
    }

    public void unregisterForOn(Handler h) {
        synchronized (this.mStateMonitor) {
            this.mOnRegistrants.remove(h);
        }
    }

    public void registerForAvailable(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        synchronized (this.mStateMonitor) {
            this.mAvailRegistrants.add(r);
            if (this.mState != 2) {
                r.notifyRegistrant(new AsyncResult((Object) null, (Object) null, (Throwable) null));
            }
        }
    }

    public void unregisterForAvailable(Handler h) {
        synchronized (this.mStateMonitor) {
            this.mAvailRegistrants.remove(h);
        }
    }

    public void registerForNotAvailable(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        synchronized (this.mStateMonitor) {
            this.mNotAvailRegistrants.add(r);
            if (this.mState == 2) {
                r.notifyRegistrant(new AsyncResult((Object) null, (Object) null, (Throwable) null));
            }
        }
    }

    public void unregisterForNotAvailable(Handler h) {
        synchronized (this.mStateMonitor) {
            this.mNotAvailRegistrants.remove(h);
        }
    }

    public void registerForOffOrNotAvailable(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        synchronized (this.mStateMonitor) {
            this.mOffOrNotAvailRegistrants.add(r);
            if (this.mState == 0 || this.mState == 2) {
                r.notifyRegistrant(new AsyncResult((Object) null, (Object) null, (Throwable) null));
            }
        }
    }

    public void unregisterForOffOrNotAvailable(Handler h) {
        synchronized (this.mStateMonitor) {
            this.mOffOrNotAvailRegistrants.remove(h);
        }
    }

    public void registerForCallStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mCallStateRegistrants.add(r);
    }

    public void unregisterForCallStateChanged(Handler h) {
        this.mCallStateRegistrants.remove(h);
    }

    public void registerForSrvccStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mSrvccStateRegistrants.add(r);
    }

    public void unregisterForSrvccStateChanged(Handler h) {
        this.mSrvccStateRegistrants.remove(h);
    }

    public void setOnSuppServiceNotification(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mSsnRegistrants.add(r);
    }

    public void unSetOnSuppServiceNotification(Handler h) {
        this.mSsnRegistrants.remove(h);
    }

    public void registerForIccRefresh(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mIccRefreshRegistrants.add(r);
    }

    public void unregisterForIccRefresh(Handler h) {
        this.mIccRefreshRegistrants.remove(h);
    }

    public void registerForImsCsfbVendorCause(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsCsfbVendorCauseRegistrant.add(r);
    }

    public void unregisterForImsCsfbVendorCause(Handler h) {
        this.mUnsolImsCsfbVendorCauseRegistrant.remove(h);
    }

    public void registerForImsErrorCause(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsErrorCauseRegistrant.add(r);
    }

    public void unregisterForImsErrorCause(Handler h) {
        this.mUnsolImsErrorCauseRegistrant.remove(h);
    }

    public void registerForImsCallStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsCallStateRegistrants.add(r);
    }

    public void unregisterForImsCallStateChanged(Handler h) {
        this.mImsCallStateRegistrants.remove(h);
    }

    public void registerForImsVideoQos(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsVideoQosRegistrant.add(r);
    }

    public void unregisterForImsVideoQos(Handler h) {
        if (this.mImsVideoQosRegistrant != null) {
            this.mImsVideoQosRegistrant.remove(h);
        }
    }

    public void registerForImsBearerStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsBearerStateRegistrants.add(r);
    }

    public void unregisterForImsBearerStateChanged(Handler h) {
        this.mImsBearerStateRegistrants.remove(h);
    }

    public void registerImsHandoverRequest(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsHandoverRequestRegistrant.add(r);
    }

    public void unregisterImsHandoverRequest(Handler h) {
        if (this.mImsHandoverRequestRegistrant != null) {
            this.mImsHandoverRequestRegistrant.remove(h);
        }
    }

    public void registerImsHandoverStatus(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsHandoverStatusRegistrant.add(r);
    }

    public void unregisterImsHandoverStatus(Handler h) {
        if (this.mImsHandoverStatusRegistrant != null) {
            this.mImsHandoverStatusRegistrant.remove(h);
        }
    }

    public void registerImsNetworkInfo(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsNetworkInfoRegistrant.add(r);
    }

    public void unregisterImsNetworkInfo(Handler h) {
        if (this.mImsNetworkInfoRegistrant != null) {
            this.mImsNetworkInfoRegistrant.remove(h);
        }
    }

    public void registerImsRegAddress(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsRegAddressRegistrant.add(r);
    }

    public void unregisterImsRegAddress(Handler h) {
        if (this.mImsRegAddressRegistrant != null) {
            this.mImsRegAddressRegistrant.remove(h);
        }
    }

    public void registerImsWiFiParam(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsWiFiParamRegistrant.add(r);
    }

    public void unregisterImsWiFiParam(Handler h) {
        if (this.mImsWiFiParamRegistrant != null) {
            this.mImsWiFiParamRegistrant.remove(h);
        }
    }

    public void registerForImsNetworkStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsNetworkStateChangedRegistrants.add(r);
    }

    public void unregisterForImsNetworkStateChanged(Handler h) {
        this.mImsNetworkStateChangedRegistrants.remove(h);
    }

    public void registerForEarlyMedia(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolEarlyMediaRegistrants.add(r);
    }

    public void unregisterForEarlyMedia(Handler h) {
        this.mUnsolEarlyMediaRegistrants.remove(h);
    }

    public void registerForHoldTone(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolHoldToneRegistrants.add(r);
    }

    public void unregisterForHoldTone(Handler h) {
        this.mUnsolHoldToneRegistrants.remove(h);
    }

    public void registerForImsNewSmsStatusReport(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsNewSmsStatusReportRegistrants.add(r);
    }

    public void unregisterForImsNewSmsStatusReport(Handler h) {
        this.mUnsolImsNewSmsStatusReportRegistrants.remove(h);
    }

    public void registerCPSCapabilityChange(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolRttCPSCapabilityChangeRegistrants.add(r);
    }

    public void unRegisterCPSCapabilityChange(Handler h) {
        this.mUnsolRttCPSCapabilityChangeRegistrants.remove(h);
    }

    public void registerRttMessageReceived(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolRttMessageReceivedRegistrants.add(r);
    }

    public void unRegisterRttMessageReceived(Handler h) {
        this.mUnsolRttMessageReceivedRegistrants.remove(h);
    }

    public void registerRemoteCapabilitiesRequest(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolRemoteCapabilitiesRequest.add(r);
    }

    public void unRegisterRemoteCapabilitiesRequest(Handler h) {
        this.mUnsolRemoteCapabilitiesRequest.remove(h);
    }

    public void registerCapabilitiesChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolCapabilitiesChanged.add(r);
    }

    public void unRegisterCapabilitiesChanged(Handler h) {
        this.mUnsolCapabilitiesChanged.remove(h);
    }

    public void registerResourceTerminated(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolResourceTerminated.add(r);
    }

    public void unRegisterResourceTerminated(Handler h) {
        this.mUnsolResourceTerminated.remove(h);
    }

    public void registerTerminated(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolTerminated.add(r);
    }

    public void unRegisterTerminated(Handler h) {
        this.mUnsolTerminated.remove(h);
    }

    public void registerForSendSipMessageResult(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolSendSipMessageResultRegistrants.add(r);
    }

    public void unregisterForSendSipMessageResult(Handler h) {
        if (this.mUnsolSendSipMessageResultRegistrants != null) {
            this.mUnsolSendSipMessageResultRegistrants.remove(h);
        }
    }

    public void registerForReceiveSipMessage(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolReceiveSipMessageRegistrants.add(r);
    }

    public void unregisterForReceiveSipMessage(Handler h) {
        if (this.mUnsolReceiveSipMessageRegistrants != null) {
            this.mUnsolReceiveSipMessageRegistrants.remove(h);
        }
    }

    public void registerForImsConfigurationChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsConfigurationChangedRegistrants.add(r);
    }

    public void unregisterForImsConfigurationChanged(Handler h) {
        if (this.mUnsolImsConfigurationChangedRegistrants != null) {
            this.mUnsolImsConfigurationChangedRegistrants.remove(h);
        }
    }

    public void registerForFeatureTagRegistrationChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolFeatureTagRegistrationChangedRegistrants.add(r);
    }

    public void unregisterForFeatureTagRegistrationChanged(Handler h) {
        if (this.mUnsolFeatureTagRegistrationChangedRegistrants != null) {
            this.mUnsolFeatureTagRegistrationChangedRegistrants.remove(h);
        }
    }

    private boolean isRadioBugDetectionEnabled() {
        if (Settings.Global.getInt(this.mContext.getContentResolver(), "enable_radio_bug_detection", 0) != 0) {
            return true;
        }
        return LOGV;
    }

    public void registerForVoWifiAttachStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolVoWifiAttachStateRegistrants.add(r);
    }

    public void unregisterForVoWifiAttachStateChanged(Handler h) {
        this.mUnsolVoWifiAttachStateRegistrants.remove(h);
    }

    public void registerForRealSimStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolRealSimStateChangedRegistrants.add(r);
    }

    public void unregisterForRealSimStateChanged(Handler h) {
        this.mUnsolRealSimStateChangedRegistrants.remove(h);
    }

    public void registerForImsHandoverStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsHandoverStateRegistrants.add(r);
    }

    public void unregisterForImsHandoverStateChanged(Handler h) {
        this.mUnsolImsHandoverStateRegistrants.remove(h);
    }

    public void registerForAirPlaneModeExitRequest(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolAirPlaneModeExitRegistrants.add(r);
    }

    public void unregisterForAirPlaneModeExitRequest(Handler h) {
        this.mUnsolAirPlaneModeExitRegistrants.remove(h);
    }

    public void registerForVolteEmergencyBearerStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolVolteEmergencyBearerStateRegistrants.add(r);
    }

    public void unregisterForVolteEmergencyBearerStateChanged(Handler h) {
        this.mUnsolVolteEmergencyBearerStateRegistrants.remove(h);
    }

    public void registerForVoWifiEmergencyAttachStateChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolVoWifiEmergencyAttachStateRegistrants.add(r);
    }

    public void unregisterForVoWifiEmergencyAttachStateChanged(Handler h) {
        this.mUnsolVoWifiEmergencyAttachStateRegistrants.remove(h);
    }

    public void registerForImsCallTextInforChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsCallTextInforRegistrants.add(r);
    }

    public void unregisterForImsCallTextInforChanged(Handler h) {
        this.mUnsolImsCallTextInforRegistrants.remove(h);
    }

    public void registerForRealOnImsUssd(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolOnImsUssdRegistrants.add(r);
    }

    public void unRegisterForRealOnImsUssd(Handler h) {
        this.mUnsolOnImsUssdRegistrants.remove(h);
    }

    public void registerForCtccAutoSwitchChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolCtccAutoSwitchRegistrants.add(r);
    }

    public void unregisterForCtccAutoSwitchChanged(Handler h) {
        this.mUnsolCtccAutoSwitchRegistrants.remove(h);
    }

    public void registerForSubscriberAssociatedUriChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolSubscriberAssociatedUriChangeRegistrants.add(r);
    }

    public void unregisterForSubscriberAssociatedUriChanged(Handler h) {
        if (this.mUnsolSubscriberAssociatedUriChangeRegistrants != null) {
            this.mUnsolSubscriberAssociatedUriChangeRegistrants.remove(h);
        }
    }

    public void registerForImsEmergencySupport(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsEmergencySupportRegistrants.add(r);
    }

    public void unregisterForImsEmergencySupport(Handler h) {
        if (this.mUnsolImsEmergencySupportRegistrants != null) {
            this.mUnsolImsEmergencySupportRegistrants.remove(h);
        }
    }

    public void registerForDataCallListChanged(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolDataCallListChangedRegistrants.add(r);
    }

    public void unregisterForDataCallListChanged(Handler h) {
        if (this.mUnsolDataCallListChangedRegistrants != null) {
            this.mUnsolDataCallListChangedRegistrants.remove(h);
        }
    }

    public void registerForImsPdnRejCause(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsPdnRejCauseRegistrants.add(r);
    }

    public void unregisterForImsPdnRejCause(Handler h) {
        if (this.mUnsolImsPdnRejCauseRegistrants != null) {
            this.mUnsolImsPdnRejCauseRegistrants.remove(h);
        }
    }

    public void registerFormImsEncryptCallInfo(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mImsEncryptCallInfoRegistrant.add(r);
    }

    public void unRegisterFormImsEncryptCallInfo(Handler h) {
        this.mImsEncryptCallInfoRegistrant.remove(h);
    }

    public void registerForexceptionEventsIms(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        if (this.mRadioVersion.get(1).greaterOrEqual(IMS_RADIO_HAL_VERSION_2_1)) {
            this.mUnsolEnableExceptionEventsRegistrants.add(r);
        } else {
            r.notifyRegistrant(new AsyncResult((Object) null, (Object) null, CommandException.fromRilErrno(6)));
        }
    }

    public void unregisterForexceptionEventsIms(Handler h) {
        if (this.mUnsolEnableExceptionEventsRegistrants != null) {
            this.mUnsolEnableExceptionEventsRegistrants.remove(h);
        }
    }

    public void registerForCallBarringPwdRequired(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolImsCbPwdRequiredRegistrants.add(r);
    }

    public void unregisterForCallBarringPwdRequired(Handler h) {
        if (this.mUnsolImsCbPwdRequiredRegistrants != null) {
            this.mUnsolImsCbPwdRequiredRegistrants.remove(h);
        }
    }

    public void registerForAtCmdIms(Handler h, int what, Object obj) {
        Registrant r = new Registrant(h, what, obj);
        this.mUnsolAtCmdImsRegistrants.add(r);
    }

    public void unregisterForAtCmdIms(Handler h) {
        if (this.mUnsolAtCmdImsRegistrants != null) {
            this.mUnsolAtCmdImsRegistrants.remove(h);
        }
    }

    private void addRequest(RILRequest rr) {
        acquireWakeLock(rr, 0);
        synchronized (this.mRequestList) {
            rr.mStartTimeMs = SystemClock.elapsedRealtime();
            this.mRequestList.append(rr.mSerial, rr);
        }
    }

    private RILRequest obtainRequest(int request, Message result, WorkSource workSource) {
        RILRequest rr = RILRequest.obtain(request, result, workSource);
        addRequest(rr);
        return rr;
    }

    private void handleRadioProxyExceptionForRR(int service, String caller, Exception e) {
        riljLoge(caller + ": " + e);
        if (IMSLogController.IMS_DEBUG) {
            e.printStackTrace();
        }
        resetProxyAndRequestList(service);
    }

    private String convertNullToEmptyString(String string) {
        return string != null ? string : "";
    }

    void processIndication(int service, int indicationType) {
        if (indicationType == 1) {
            sendAck(service);
            riljLog("Unsol response received; Sending ack to ril.cpp");
        }
    }

    void processRequestAck(int serial) {
        RILRequest rr;
        synchronized (this.mRequestList) {
            rr = this.mRequestList.get(serial);
        }
        if (rr == null) {
            Rlog.w(LOG_TAG, "processRequestAck: Unexpected solicited ack response! serial: " + serial);
        } else {
            decrementWakeLock(rr);
            riljLog(rr.serialString() + " Ack < " + requestToString(rr.mRequest));
        }
    }

    public RILRequest processResponse(ImsRadioResponseInfo responseInfo) {
        return processResponseInternal(0, responseInfo.serial, responseInfo.error, responseInfo.type);
    }

    public RILRequest processResponse(int service, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo) {
        return processResponseInternal(service, responseInfo.serial, responseInfo.error, responseInfo.type);
    }

    public RILRequest processResponseInternal(int service, int serial, int error, int type) {
        RILRequest rr;
        if (type == 1) {
            synchronized (this.mRequestList) {
                rr = this.mRequestList.get(serial);
            }
            if (rr == null) {
                Rlog.w(LOG_TAG, "Unexpected solicited ack response! sn: " + serial);
            } else {
                decrementWakeLock(rr);
                if (this.mRadioBugDetector != null) {
                    this.mRadioBugDetector.detectRadioBug(rr.mRequest, error);
                }
                riljLog(rr.serialString() + " Ack < " + serviceToString(service) + requestToString(rr.mRequest));
            }
            return rr;
        }
        RILRequest rr2 = findAndRemoveRequestFromList(serial);
        if (rr2 == null) {
            Rlog.e(LOG_TAG, "processResponse: Unexpected response! serial: " + serial + " error: " + error);
            return null;
        }
        addToRilHistogram(rr2);
        if (this.mRadioBugDetector != null) {
            this.mRadioBugDetector.detectRadioBug(rr2.mRequest, error);
        }
        if (type == 2) {
            sendAck(service);
            riljLog("Response received for " + rr2.serialString() + " " + requestToString(rr2.mRequest) + " Sending ack to ril.cpp");
        }
        return rr2;
    }

    public void processResponseDone(RILRequest rr, ImsRadioResponseInfo responseInfo, Object ret) {
        processResponseDoneInternal(rr, responseInfo.error, responseInfo.type, ret);
    }

    public void processResponseDone(RILRequest rr, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, Object ret) {
        processResponseDoneInternal(rr, responseInfo.error, responseInfo.type, ret);
    }

    public void processResponseDoneInternal(RILRequest rr, int rilError, int responseType, Object ret) {
        if (rr != null) {
            if (rilError != 0) {
                riljLog(rr.serialString() + "< " + requestToString(rr.mRequest) + " error " + rilError);
                rr.onError(rilError, ret);
            } else {
                riljLog(rr.serialString() + "< " + requestToString(rr.mRequest) + " " + retToString(rr.mRequest, ret));
            }
            this.mMetrics.writeOnRilSolicitedResponse(this.mPhoneId.intValue(), rr.mSerial, rilError, rr.mRequest, ret);
            if (responseType == 0) {
                decrementWakeLock(rr);
            }
            rr.release();
        }
    }

    public void processErrorResponseDone(RILRequest rr, int rilError, int responseType, Object ret) {
        if (rr != null) {
            riljLog(rr.serialString() + "< " + requestToString(rr.mRequest) + " error " + rilError);
            this.mMetrics.writeOnRilSolicitedResponse(this.mPhoneId.intValue(), rr.mSerial, rilError, rr.mRequest, ret);
            if (responseType == 0) {
                decrementWakeLock(rr);
            }
            rr.release();
        }
    }

    static String serviceToString(int service) {
        switch (service) {
            case 0:
                return "IMS_RADIO_SERVICE";
            case 1:
                return "IMS_AIDL_SERVICE";
            default:
                return "UNKNOWN:" + service;
        }
    }

    private void sendAck(int service) {
        RILRequest rr = RILRequest.obtain(800, null, this.mRILDefaultWorkSource);
        acquireWakeLock(rr, 1);
        if (service == 0) {
            IImsRadio radioProxy = getRadioProxy(null);
            if (radioProxy != null) {
                try {
                    radioProxy.responseAcknowledgement();
                } catch (RemoteException | RuntimeException e) {
                    handleRadioProxyExceptionForRR(0, "sendAck", e);
                    riljLoge("sendAck: " + e);
                }
            } else {
                Rlog.e(LOG_TAG, "Error trying to send ack, radioProxy = null");
            }
        } else {
            ImsRadioServiceProxy radioServiceProxy = getRadioServiceProxy(1, (Message) null);
            if (!radioServiceProxy.isEmpty()) {
                try {
                    radioServiceProxy.responseAcknowledgement();
                } catch (RemoteException | RuntimeException e2) {
                    handleRadioProxyExceptionForRR(1, "sendAck", e2);
                }
            }
        }
        rr.release();
    }

    private WorkSource getDeafultWorkSourceIfInvalid(WorkSource workSource) {
        if (workSource == null) {
            return this.mRILDefaultWorkSource;
        }
        return workSource;
    }

    private void acquireWakeLock(RILRequest rr, int wakeLockType) {
        synchronized (rr) {
            if (rr.mWakeLockType != -1) {
                Rlog.d(LOG_TAG, "Failed to aquire wakelock for " + rr.serialString());
                return;
            }
            switch (wakeLockType) {
                case 0:
                    synchronized (this.mWakeLock) {
                        this.mWakeLock.acquire();
                        this.mWakeLockCount++;
                        this.mWlSequenceNum++;
                        String clientId = rr.getWorkSourceClientId();
                        if (!this.mClientWakelockTracker.isClientActive(clientId)) {
                            this.mActiveWakelockWorkSource.add(rr.mWorkSource);
                            this.mWakeLock.setWorkSource(this.mActiveWakelockWorkSource);
                        }
                        this.mClientWakelockTracker.startTracking(rr.mClientId, rr.mRequest, rr.mSerial, this.mWakeLockCount);
                        Message msg = this.mRilHandler.obtainMessage(2);
                        msg.arg1 = this.mWlSequenceNum;
                        this.mRilHandler.sendMessageDelayed(msg, this.mWakeLockTimeout);
                        break;
                    }
                    rr.mWakeLockType = wakeLockType;
                    return;
                case 1:
                    synchronized (this.mAckWakeLock) {
                        this.mAckWakeLock.acquire();
                        this.mAckWlSequenceNum++;
                        Message msg2 = this.mRilHandler.obtainMessage(4);
                        msg2.arg1 = this.mAckWlSequenceNum;
                        this.mRilHandler.sendMessageDelayed(msg2, this.mAckWakeLockTimeout);
                        break;
                    }
                    rr.mWakeLockType = wakeLockType;
                    return;
                default:
                    Rlog.w(LOG_TAG, "Acquiring Invalid Wakelock type " + wakeLockType);
                    return;
            }
        }
    }

    public PowerManager.WakeLock getWakeLock(int wakeLockType) {
        return wakeLockType == 0 ? this.mWakeLock : this.mAckWakeLock;
    }

    public RilHandler getRilHandler() {
        return this.mRilHandler;
    }

    private void decrementWakeLock(RILRequest rr) {
        synchronized (rr) {
            switch (rr.mWakeLockType) {
                case -1:
                    rr.mWakeLockType = -1;
                    break;
                case 0:
                    synchronized (this.mWakeLock) {
                        this.mClientWakelockTracker.stopTracking(rr.mClientId, rr.mRequest, rr.mSerial, this.mWakeLockCount > 1 ? this.mWakeLockCount - 1 : 0);
                        String clientId = rr.getWorkSourceClientId();
                        if (!this.mClientWakelockTracker.isClientActive(clientId)) {
                            this.mActiveWakelockWorkSource.remove(rr.mWorkSource);
                            this.mWakeLock.setWorkSource(this.mActiveWakelockWorkSource);
                        }
                        if (this.mWakeLockCount > 1) {
                            this.mWakeLockCount--;
                        } else {
                            this.mWakeLockCount = 0;
                            this.mWakeLock.release();
                        }
                        break;
                    }
                    rr.mWakeLockType = -1;
                    break;
                case 1:
                    rr.mWakeLockType = -1;
                    break;
                default:
                    Rlog.w(LOG_TAG, "Decrementing Invalid Wakelock type " + rr.mWakeLockType);
                    rr.mWakeLockType = -1;
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean clearWakeLock(int wakeLockType) {
        if (wakeLockType == 0) {
            synchronized (this.mWakeLock) {
                if (this.mWakeLockCount == 0 && !this.mWakeLock.isHeld()) {
                    return LOGV;
                }
                Rlog.d(LOG_TAG, "NOTE: mWakeLockCount is " + this.mWakeLockCount + "at time of clearing");
                this.mWakeLockCount = 0;
                this.mWakeLock.release();
                this.mClientWakelockTracker.stopTrackingAll();
                this.mActiveWakelockWorkSource = new WorkSource();
                return true;
            }
        }
        synchronized (this.mAckWakeLock) {
            if (!this.mAckWakeLock.isHeld()) {
                return LOGV;
            }
            this.mAckWakeLock.release();
            return true;
        }
    }

    private void clearRequestList(int error, boolean loggable) {
        synchronized (this.mRequestList) {
            int count = this.mRequestList.size();
            if (loggable) {
                Rlog.d(LOG_TAG, "clearRequestList: mRequestList=" + count);
            }
            for (int i = 0; i < count; i++) {
                RILRequest rr = this.mRequestList.valueAt(i);
                if (loggable) {
                    Rlog.d(LOG_TAG, i + ": [" + rr.mSerial + "] " + requestToString(rr.mRequest));
                }
                rr.onError(error, null);
                decrementWakeLock(rr);
                rr.release();
            }
            this.mRequestList.clear();
        }
    }

    private RILRequest findAndRemoveRequestFromList(int serial) {
        RILRequest rr;
        synchronized (this.mRequestList) {
            rr = this.mRequestList.get(serial);
            if (rr != null) {
                this.mRequestList.remove(serial);
            }
        }
        return rr;
    }

    private void addToRilHistogram(RILRequest rr) {
        long endTime = SystemClock.elapsedRealtime();
        int totalTime = (int) (endTime - rr.mStartTimeMs);
        synchronized (mRilTimeHistograms) {
            TelephonyHistogram entry = mRilTimeHistograms.get(rr.mRequest);
            if (entry == null) {
                entry = new TelephonyHistogram(1, rr.mRequest, 5);
                mRilTimeHistograms.put(rr.mRequest, entry);
            }
            entry.addTimeTaken(totalTime);
        }
    }

    public void getImsRegistrationState(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getImsRegistrationState", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8001, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsRegistrationState", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda99
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsRegistrationState(rr.mSerial);
            }
        });
    }

    public void changeBarringPassword(final String facility, final String oldPwd, final String newPwd, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("changeBarringPassword", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8023, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsRegistrationState", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda91
            public final void runOrThrow() throws RemoteException {
                radioProxy.setBarringPassword(rr.mSerial, facility, oldPwd, newPwd);
            }
        });
    }

    public void dial(final String address, final int clirMode, final UUSInfo uusInfo, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("dial", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8002, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "dial", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda96
            public final void runOrThrow() throws RemoteException {
                radioProxy.dial(rr.mSerial, address, clirMode, uusInfo);
            }
        });
    }

    public void emergencyDial(final String address, final int categories, final List<String> emergencyUrns, final int routing, final boolean hasKnownUserIntentEmergency, final boolean isTesting, final int clirMode, final UUSInfo uusInfo, Message result) {
        riljLog("emergencyDial> isEmergencyCall ");
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (canMakeRequest("emergencyDial", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            final RILRequest rr = obtainRequest(8003, result, this.mRILDefaultWorkSource);
            Dial dialInfo = new Dial();
            dialInfo.address = convertNullToEmptyString(address);
            dialInfo.clir = clirMode;
            if (uusInfo != null) {
                UusInfo info = new UusInfo();
                info.uusType = uusInfo.getType();
                info.uusDcs = uusInfo.getDcs();
                info.uusData = new String(uusInfo.getUserData());
                dialInfo.uusInfo = new UusInfo[]{info};
            } else {
                dialInfo.uusInfo = new UusInfo[0];
            }
            String[] ret = new String[emergencyUrns.size()];
            for (int i = 0; i < emergencyUrns.size(); i++) {
                ret[i] = emergencyUrns.get(i);
            }
            riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
            radioServiceInvokeHelper(1, rr, "emergencyDial", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda6
                public final void runOrThrow() throws RemoteException {
                    radioProxy.emergencyDial(rr.mSerial, address, categories, emergencyUrns, routing, hasKnownUserIntentEmergency, isTesting, clirMode, uusInfo);
                }
            });
        }
    }

    public void hangupWaitingOrBackground(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("hangupWaitingOrBackground", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8005, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "hangupWaitingOrBackground", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda54
            public final void runOrThrow() throws RemoteException {
                radioProxy.hangupWaitingOrBackground(rr.mSerial);
            }
        });
    }

    public void hangupForegroundResumeBackground(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("hangupForegroundResumeBackground", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8006, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "hangupForegroundResumeBackground", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda4
            public final void runOrThrow() throws RemoteException {
                radioProxy.hangupForegroundResumeBackground(rr.mSerial);
            }
        });
    }

    public void hangupConnection(final int gsmIndex, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("hangupConnection", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8004, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "hangup", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda26
            public final void runOrThrow() throws RemoteException {
                radioProxy.hangup(rr.mSerial, gsmIndex);
            }
        });
    }

    public void switchWaitingOrHoldingAndActive(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("switchWaitingOrHoldingAndActive", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8007, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "switchWaitingOrHoldingAndActive", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda86
            public final void runOrThrow() throws RemoteException {
                radioProxy.switchWaitingOrHoldingAndActive(rr.mSerial);
            }
        });
    }

    public void conference(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("conference", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8008, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "conference", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda15
            public final void runOrThrow() throws RemoteException {
                radioProxy.conference(rr.mSerial);
            }
        });
    }

    public void acceptCall(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("acceptCall", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8009, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "acceptCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda35
            public final void runOrThrow() throws RemoteException {
                radioProxy.acceptCall(rr.mSerial);
            }
        });
    }

    public void rejectCall(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("rejectCall", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8010, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "rejectCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda25
            public final void runOrThrow() throws RemoteException {
                radioProxy.rejectCall(rr.mSerial);
            }
        });
    }

    public void explicitCallTransfer(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("explicitCallTransfer", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8022, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "explicitCallTransfer", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda41
            public final void runOrThrow() throws RemoteException {
                radioProxy.explicitCallTransfer(rr.mSerial);
            }
        });
    }

    public void getLastCallFailCause(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getLastCallFailCause", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8011, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getLastCallFailCause", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda3
            public final void runOrThrow() throws RemoteException {
                radioProxy.getLastCallFailCause(rr.mSerial);
            }
        });
    }

    public void setMute(final boolean enableMute, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setMute", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8021, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setMute", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda58
            public final void runOrThrow() throws RemoteException {
                radioProxy.setMute(rr.mSerial, enableMute);
            }
        });
    }

    public void sendDtmf(final char c, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("sendDtmf", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8013, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "sendDtmf", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda78
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendDtmf(rr.mSerial, c + "");
            }
        });
    }

    public void startDtmf(final char c, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("startDtmf", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8012, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "startDtmf", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda1
            public final void runOrThrow() throws RemoteException {
                radioProxy.startDtmf(rr.mSerial, c + "");
            }
        });
    }

    public void stopDtmf(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("stopDtmf", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8014, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "startDtmf", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda39
            public final void runOrThrow() throws RemoteException {
                radioProxy.stopDtmf(rr.mSerial);
            }
        });
    }

    public void getCLIR(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getCLIR", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8015, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getClir", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda101
            public final void runOrThrow() throws RemoteException {
                radioProxy.getClir(rr.mSerial);
            }
        });
    }

    public void setCLIR(final int clirMode, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setCLIR", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8016, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setClir", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda52
            public final void runOrThrow() throws RemoteException {
                radioProxy.setClir(rr.mSerial, clirMode);
            }
        });
    }

    public void queryCallWaiting(final int serviceClass, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("queryCallWaiting", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8018, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getCallWaiting", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda67
            public final void runOrThrow() throws RemoteException {
                radioProxy.getCallWaiting(rr.mSerial, serviceClass);
            }
        });
    }

    public void setCallWaiting(final boolean enable, final int serviceClass, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setCallWaiting", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8019, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getCallWaiting", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda77
            public final void runOrThrow() throws RemoteException {
                radioProxy.setCallWaiting(rr.mSerial, enable, serviceClass);
            }
        });
    }

    public void setCallForward(int action, int cfReason, int serviceClass, String number, int timeSeconds, Message response) {
        setCallForward(action, cfReason, serviceClass, number, timeSeconds, null, response);
    }

    public void queryCallForwardStatus(int cfReason, int serviceClass, String number, Message response) {
        queryCallForwardStatus(cfReason, serviceClass, number, null, response);
    }

    public void queryCLIP(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("queryCLIP", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8017, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getClip", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda76
            public final void runOrThrow() throws RemoteException {
                radioProxy.getClip(rr.mSerial);
            }
        });
    }

    public void queryCOLP(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("queryCOLP", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8046, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "queryColp", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda60
            public final void runOrThrow() throws RemoteException {
                radioProxy.queryColp(rr.mSerial);
            }
        });
    }

    public void queryCOLR(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("queryCOLR", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8047, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "queryColr", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda89
            public final void runOrThrow() throws RemoteException {
                radioProxy.queryColr(rr.mSerial);
            }
        });
    }

    public void queryFacilityLock(String facility, String password, int serviceClass, Message response) {
        queryFacilityLockForApp(facility, password, serviceClass, null, response);
    }

    public void queryFacilityLockForApp(final String facility, final String password, final int serviceClass, final String appId, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("queryFacilityLockForApp", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8024, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getFacilityLockForApp", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda43
            public final void runOrThrow() throws Exception {
                this.f$0.lambda$queryFacilityLockForApp$24(radioProxy, rr, facility, password, serviceClass, appId);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$queryFacilityLockForApp$24(ImsRadioServiceProxy radioProxy, RILRequest rr, String facility, String password, int serviceClass, String appId) throws Exception {
        radioProxy.getFacilityLockForApp(rr.mSerial, convertNullToEmptyString(facility), convertNullToEmptyString(password), serviceClass, convertNullToEmptyString(appId));
    }

    public void setFacilityLock(String facility, boolean lockState, String password, int serviceClass, Message response) {
        setFacilityLockForApp(facility, lockState, password, serviceClass, null, response);
    }

    public void setFacilityLockForApp(final String facility, final boolean lockState, final String password, final int serviceClass, final String appId, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (canMakeRequest("setFacilityLockForApp", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            final RILRequest rr = obtainRequest(8025, response, this.mRILDefaultWorkSource);
            riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
            radioServiceInvokeHelper(1, rr, "setFacilityLockForApp", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda70
                public final void runOrThrow() throws Exception {
                    this.f$0.lambda$setFacilityLockForApp$25(radioProxy, rr, facility, lockState, password, serviceClass, appId);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setFacilityLockForApp$25(ImsRadioServiceProxy radioProxy, RILRequest rr, String facility, boolean lockState, String password, int serviceClass, String appId) throws Exception {
        radioProxy.setFacilityLockForApp(rr.mSerial, convertNullToEmptyString(facility), lockState, convertNullToEmptyString(password), serviceClass, convertNullToEmptyString(appId));
    }

    public void sendUSSD(final String ussdString, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("sendUSSD", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8026, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "sendUssd", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda11
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendUssd(rr.mSerial, ussdString);
            }
        });
    }

    static String retToString(int req, Object ret) {
        if (ret == null) {
            return "";
        }
        switch (req) {
            case 11:
            case 38:
            case 39:
            case DataCallFailCauseExt.EMM_ACCESS_BARRED /* 115 */:
            case DataCallFailCauseExt.IFACE_MISMATCH /* 117 */:
            case 8081:
            case 9036:
                return "";
            default:
                if (ret instanceof int[]) {
                    return handleIntArrayToString(ret);
                }
                if (ret instanceof String[]) {
                    return handleStringArrayToString(ret);
                }
                if (req == 9) {
                    return handleGetCurrentCallsToString(ret);
                }
                if (req == 75) {
                    return handleGetNeighboringCellIdsToString(ret);
                }
                if (req == 33) {
                    return handleQueryCallForwardStatusToString(ret);
                }
                if (req == 124) {
                    return handleGetHardwareConfigToString(ret);
                }
                return ret.toString();
        }
    }

    private static String handleIntArrayToString(Object ret) {
        int[] intArray = (int[]) ret;
        int length = intArray.length;
        StringBuilder sb = new StringBuilder("{");
        if (length > 0) {
            int i = intArray[0];
            sb.append(i);
            for (int i2 = 0 + 1; i2 < length; i2++) {
                sb.append(", ").append(intArray[i2]);
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private static String handleStringArrayToString(Object ret) {
        String[] strings = (String[]) ret;
        int length = strings.length;
        StringBuilder sb = new StringBuilder("{");
        if (length > 0) {
            sb.append(strings[0]);
            for (int i = 0 + 1; i < length; i++) {
                sb.append(", ").append(strings[i]);
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private static String handleGetCurrentCallsToString(Object ret) {
        ArrayList<DriverCall> calls = (ArrayList) ret;
        StringBuilder sb = new StringBuilder("{");
        for (DriverCall dc : calls) {
            sb.append("[").append(dc).append("] ");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String handleGetNeighboringCellIdsToString(Object ret) {
        ArrayList<NeighboringCellInfo> cells = (ArrayList) ret;
        StringBuilder sb = new StringBuilder("{");
        for (NeighboringCellInfo cell : cells) {
            sb.append("[").append(cell).append("] ");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String handleQueryCallForwardStatusToString(Object ret) {
        CallForwardInfo[] cinfo = (CallForwardInfo[]) ret;
        StringBuilder sb = new StringBuilder("{");
        for (CallForwardInfo callForwardInfo : cinfo) {
            sb.append("[").append(callForwardInfo).append("] ");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String handleGetHardwareConfigToString(Object ret) {
        ArrayList<HardwareConfig> hwcfgs = (ArrayList) ret;
        StringBuilder sb = new StringBuilder(" ");
        for (HardwareConfig hwcfg : hwcfgs) {
            sb.append("[").append(hwcfg).append("] ");
        }
        return sb.toString();
    }

    static String requestToString(int request) {
        switch (request) {
            case 8001:
                return "RIL_IMS_REQUEST_IMS_REGISTRATION_STATE";
            case 8002:
                return "RIL_IMS_REQUEST_DIAL";
            case 8003:
                return "RIL_IMS_REQUEST_EMERGENCY_DIAL";
            case 8004:
                return "RIL_IMS_REQUEST_HANGUP";
            case 8005:
                return "RIL_IMS_REQUEST_HANGUP_WAITING_OR_BACKGROUND";
            case 8006:
                return "RIL_IMS_REQUEST_HANGUP_FOREGROUND_RESUME_BACKGROUND";
            case 8007:
                return "RIL_IMS_REQUEST_SWITCH_WAITING_OR_HOLDING_AND_ACTIVE";
            case 8008:
                return "RIL_IMS_REQUEST_CONFERENCE";
            case 8009:
                return "RIL_IMS_REQUEST_ANSWER";
            case 8010:
                return "RIL_IMS_REQUEST_UDUB";
            case 8011:
                return "RIL_IMS_REQUEST_LAST_CALL_FAIL_CAUSE";
            case 8012:
                return "RIL_IMS_REQUEST_DTMF_START";
            case 8013:
                return "RIL_IMS_REQUEST_DTMF";
            case 8014:
                return "RIL_IMS_REQUEST_DTMF_STOP";
            case 8015:
                return "RIL_IMS_REQUEST_GET_CLIR";
            case 8016:
                return "RIL_IMS_REQUEST_SET_CLIR";
            case 8017:
                return "RIL_IMS_REQUEST_QUERY_CLIP";
            case 8018:
                return "RIL_IMS_REQUEST_QUERY_CALL_WAITING";
            case 8019:
                return "RIL_IMS_REQUEST_SET_CALL_WAITING";
            case 8020:
                return "RIL_IMS_REQUEST_SEPARATE_CONNECTION";
            case 8021:
                return "RIL_IMS_REQUEST_SET_MUTE";
            case 8022:
                return "RIL_IMS_REQUEST_EXPLICIT_CALL_TRANSFER";
            case 8023:
                return "RIL_IMS_REQUEST_CHANGE_BARRING_PASSWORD";
            case 8024:
                return "RIL_IMS_REQUEST_QUERY_FACILITY_LOCK";
            case 8025:
                return "RIL_IMS_REQUEST_SET_FACILITY_LOCK";
            case 8026:
                return "RIL_IMS_REQUEST_SEND_USSD";
            case 8027:
                return "RIL_IMS_REQUEST_INIT_ISIM";
            case 8028:
                return "RIL_IMS_REQUEST_ENABLE_IMS";
            case 8029:
                return "RIL_IMS_REQUEST_VIDEOPHONE_DIAL";
            case 8030:
                return "RIL_IMS_REQUEST_GET_CURRENT_CALLS";
            case 8031:
                return "RIL_IMS_REQUEST_CALL_FALL_BACK_TO_VOICE";
            case 8032:
                return "RIL_IMS_REQUEST_INITIAL_GROUP_CALL";
            case 8033:
                return "RIL_IMS_REQUEST_ADD_TO_GROUP_CALL";
            case 8034:
                return "RIL_IMS_REQUEST_HANDOVER";
            case 8035:
                return "RIL_IMS_REQUEST_HANDOVER_STATUS_UPDATE";
            case 8036:
                return "RIL_IMS_REQUEST_NETWORK_INFO_CHANGE";
            case 8037:
                return "RIL_IMS_REQUEST_HANDOVER_CALL_END";
            case 8038:
                return "RIL_IMS_REQUEST_HOLD_SINGLE_CALL";
            case 8039:
            case 8068:
            case 8070:
            case 8071:
            case 8073:
            case 8074:
            case 8081:
            case 8087:
            default:
                return "<unknown request>";
            case 8040:
                return "RIL_IMS_REQUEST_SILENCE_SINGLE_CALL";
            case 8041:
                return "RIL_IMS_REQUEST_ENABLE_LOCAL_CONFERENCE";
            case 8042:
                return "RIL_IMS_REQUEST_SET_VOICE_CALL_AVAILABILITY";
            case 8043:
                return "RIL_IMS_REQUEST_GET_VOICE_CALL_AVAILABILITY";
            case 8044:
                return "RIL_IMS_REQUEST_CALL_REQUEST_MEDIA_CHANGE";
            case 8045:
                return "RIL_IMS_REQUEST_CALL_RESPONSE_MEDIA_CHANGE";
            case 8046:
                return "RIL_IMS_REQUEST_QUERY_COLP";
            case 8047:
                return "RIL_IMS_REQUEST_QUERY_COLR";
            case 8048:
                return "RIL_IMS_REQUEST_UPDATE_CLIP";
            case 8049:
                return "RIL_IMS_REQUEST_QUERY_CALL_FORWARD_STATUS";
            case 8050:
                return "RIL_IMS_REQUEST_SET_CALL_FORWARD";
            case 8051:
                return "RIL_IMS_REQUEST_SET_INITIAL_ATTACH_APN";
            case 8052:
                return "RIL_IMS_REQUEST_SET_SMSC";
            case 8053:
                return "RIL_IMS_REQUEST_GET_BEARER_STATE";
            case 8054:
                return "RIL_IMS_REQUEST_WIFI_ENABLE";
            case 8055:
                return "RIL_IMS_REQUEST_WIFI_CALL_STATE_CHANGE";
            case 8056:
                return "RIL_IMS_REQUEST_UPDATE_DATA_ROUTER";
            case 8057:
                return "RIL_IMS_REQUEST_NOTIFY_HANDOVER_CALL_INFO";
            case 8058:
                return "RIL_IMS_REQUEST_GET_VIDEO_RESOLUTION";
            case 8059:
                return "RIL_IMS_REQUEST_SET_VIDEO_RESOLUTION";
            case 8060:
                return "RIL_IMS_REQUEST_ENABLE_LOCAL_HOLD";
            case 8061:
                return "RIL_IMS_REQUEST_ENABLE_WIFI_PARAM_REPORT";
            case 8062:
                return "RIL_IMS_REQUEST_CALL_MEDIA_CHANGE_REQUEST_TIMEOUT";
            case 8063:
                return "RIL_IMS_REQUEST_GET_SPECIAL_RATCAP";
            case 8064:
                return "RIL_IMS_REQUEST_GET_PANI_INFO";
            case 8065:
                return "RIL_IMS_REQUEST_GET_SRVCC_CAPBILITY";
            case 8066:
                return "RIL_IMS_REQUEST_GET_PCSCF_ADDR";
            case 8067:
                return "RIL_IMS_REQUEST_SET_PCSCF_ADDR";
            case 8069:
                return "RIL_IMS_REQUEST_SET_REG_ADDR";
            case 8072:
                return "RIL_IMS_REQUEST_GET_VOLTE_ALLOWED_PLMN";
            case 8075:
                return "RIL_IMS_REQUEST_SET_RTT_ENABLE";
            case 8076:
                return "RIL_IMS_REQUEST_GET_RTT_ALLOWED_PLMN";
            case 8077:
                return "RIL_IMS_REQUEST_DIAL_RTT";
            case 8078:
                return "RIL_IMS_REQUEST_EMERGENCY_DIAL_RTT";
            case 8079:
                return "RIL_IMS_REQUEST_SET_RTT_CHANNEL_ENABLE";
            case 8080:
                return "RIL_IMS_REQUEST_SEND_RTT_MESSAGE";
            case 8082:
                return "RIL_REQUEST_GET_IMS_USER_AGENT";
            case 8083:
                return "RIL_IMS_REQUEST_SET_CARRIER_IMS_USER_AGENT";
            case 8084:
                return "RIL_IMS_REQUEST_GBA";
            case 8085:
                return "RIL_IMS_REQUEST_NOTIFY_VOWIFI_WHITE_LIST";
            case 8086:
                return "RIL_IMS_REQUEST_GET_IMS_STACK_VERSION";
            case 8088:
                return "RIL_IMS_REQUEST_SET_UCE_CAPABILITIES";
            case 8089:
                return "RIL_IMS_REQUEST_PUBLISH_CAPABILITIES";
            case 8090:
                return "RIL_IMS_REQUEST_SUBSCRIBE_CAPABILITIES";
            case 8091:
                return "RIL_IMS_REQUEST_OPTIONS_CAPABILITIES";
            case 8092:
                return "RIL_IMS_REQUEST_SEND_SIP_MESSAGE";
            case 8093:
                return "RIL_IMS_REQUEST_UPDATE_SIP_DELEGATE_REGISTRATION";
            case 8094:
                return "RIL_IMS_REQUEST_TRIGGER_SIP_DELEGATE_DEREGISTRATION";
            case 8095:
                return "RIL_IMS_REQUEST_TRIGGER_FULL_NETWORK_REGISTRATION";
            case 8096:
                return "RIL_IMS_REQUEST_CLOSE_DIALOG";
            case 8097:
                return "RIL_IMS_REQUEST_SET_LOCAL_TONE";
            case 8098:
                return "RIL_IMS_REQUEST_GET_IMS_EMERGENCY_SUPPORT";
            case 8099:
                return "RIL_IMS_REQUEST_SEND_RESPOND_FOR_CAPABILITY_REQUEST";
            case 8100:
                return "RIL_IMS_REQUEST_SEND_ERROR_FOR_CAPABILITY_REQUEST";
            case 8101:
                return "RIL_IMS_REQUEST_SET_UP_IMS_DATA_CALL";
            case 8102:
                return "RIL_IMS_REQUEST_DEACTIVEATE_IMS_DATA_CALL";
            case 8103:
                return "RIL_IMS_REQUEST_GET_DC_CAPABILITIES";
            case 8104:
                return "RIL_IMS_ENCRYPT_CALL_INFOR";
            case 8105:
                return "RIL_IMS_REQUEST_ENABLE_EXCEPTION_EVENTS";
            case 8106:
                return "RIL_IMS_REQUEST_SEND_SMS";
            case 8107:
                return "RIL_IMS_REQUEST_ACKOWLEDE_SMS";
            case 8108:
                return "RIL_IMS_REQUEST_SEND_ASYNCH_ATCMD";
        }
    }

    static String responseToString(int response) {
        switch (response) {
            case 9000:
                return "RIL_IMS_UNSOL_RESPONSE_RADIO_STATE_CHANGED";
            case 9001:
                return "RIL_IMS_UNSOL_RESPONSE_CALL_STATE_CHANGED";
            case 9002:
                return "RIL_IMS_UNSOL_SRVCC_STATE_NOTIFY";
            case 9003:
                return "RIL_IMS_UNSOL_SUPP_SVC_NOTIFICATION";
            case 9004:
                return "RIL_IMS_UNSOL_SIM_REFRESH";
            case 9005:
                return "RIL_IMS_UNSOL_RESPONSE_IMS_CALL_STATE_CHANGED";
            case 9006:
                return "RIL_IMS_UNSOL_RESPONSE_BEARER_ESTABLISTED";
            case 9007:
                return "RIL_IMS_UNSOL_RESPONSE_VIDEO_QUALITY";
            case 9008:
                return "RIL_IMS_UNSOL_NETWORK_STATE_CHANGED";
            case 9009:
                return "RIL_IMS_UNSOL_HANDOVER_REQUEST";
            case 9010:
                return "RIL_IMS_UNSOL_HANDOVER_STATUS_CHANGED";
            case 9011:
                return "RIL_IMS_UNSOL_NETWORK_INFO_CHANGED";
            case 9012:
                return "RIL_IMS_UNSOL_REGISTER_ADDRESS_CHANGED";
            case 9013:
                return "RIL_IMS_UNSOL_WIFI_PARAM";
            case 9014:
                return "RIL_IMS_UNSOL_ERROR_CAUSE";
            case 9015:
                return "RIL_IMS_UNSOL_CSFB_VENDOR_CAUSE";
            case 9016:
                return "RIL_IMS_UNSOL_EARLY_MEDIA";
            case 9017:
                return "RIL_IMS_UNSOL_NEW_SMS_STATUS_REPORT";
            case 9018:
                return "RIL_IMS_UNSOL_RTT_CPS_CAPABILITY_CHANGED";
            case 9019:
                return "RIL_IMS_UNSOL_RTT_MESSAGE_RECEIVED";
            case 9020:
                return "RIL_IMS_UNSOL_VOWIFI_ATTACH_STATE_CHANGED";
            case 9021:
                return "RIL_IMS_UNSOL_IMS_HANDOVER_STATE_CHANGED";
            case 9022:
                return "RIL_IMS_UNSOL_AIRPLANE_MODE_EXIT_REQUEST";
            case 9023:
                return "RIL_IMS_UNSOL_VOLTE_EMERGENCY_BEARER_STATE_CHANGED";
            case 9024:
                return "RIL_IMS_UNSOL_VOWIFI_EMERGENCY_ATTACH_STATE_CHANGED";
            case 9025:
                return "RIL_IMS_UNSOL_REMOTE_CAPABILITIES_REQUEST";
            case 9026:
                return "RIL_IMS_UNSOL_CAPABILITIES_CHANGED";
            case 9027:
                return "RIL_IMS_UNSOL_RESOURCE_TERMINATED";
            case 9028:
                return "RIL_IMS_UNSOL_TERMINATED";
            case 9029:
                return "RIL_IMS_UNSOL_SENT_SIP_MESSAGE_RESULT";
            case 9030:
                return "RIL_IMS_UNSOL_RECEIVE_SIP_MESSAGE";
            case 9031:
                return "RIL_IMS_UNSOL_IMS_CONFIGURATION_CHANGED";
            case 9032:
                return "RIL_IMS_UNSOL_SIMMGR_SIM_STATUS_CHANGED";
            case 9033:
                return "RIL_IMS_UNSOL_ON_IMS_USSD";
            case 9034:
                return "RIL_IMS_UNSOL_HOLD_TONE";
            case 9035:
                return "RIL_IMS_UNSOL_CTCC_AUTO_SWITCH";
            case 9036:
                return "RIL_IMS_UNSOL_SUBSCRIBER_ASSOCIATED_URI";
            case 9037:
                return "RIL_IMS_UNSOL_CALL_TEXT_INFOR";
            case 9038:
                return "RIL_IMS_UNSOL_EMERGENCY_SUPPORT";
            case 9039:
                return "RIL_IMS_UNSOL_DATA_CALL_LIST_CHANGED";
            case 9040:
                return "RIL_IMS_UNSOL_IMS_PDN_REJECT_CAUSE";
            case 9041:
                return "RIL_IMS_UNSOL_ENCRYPT_CALL_INFOR";
            case 9042:
            default:
                return "<unknown response>";
            case 9043:
                return "RIL_IMS_UNSOL_CB_PWD_REQUIRED_CHANGED";
            case 9044:
                return "RIL_IMS_UNSOL_AT_CMD";
        }
    }

    void riljLog(String msg) {
        Rlog.d(LOG_TAG, msg + (this.mPhoneId != null ? " [SUB" + this.mPhoneId + "]" : ""));
    }

    void riljLoge(String msg) {
        Rlog.e(LOG_TAG, msg + (this.mPhoneId != null ? " [SUB" + this.mPhoneId + "]" : ""));
    }

    void riljLoge(String msg, Exception e) {
        Rlog.e(LOG_TAG, msg + (this.mPhoneId != null ? " [SUB" + this.mPhoneId + "]" : ""), e);
    }

    void riljLogv(String msg) {
        Rlog.v(LOG_TAG, msg + (this.mPhoneId != null ? " [SUB" + this.mPhoneId + "]" : ""));
    }

    void unsljLog(int response) {
        riljLog("[UNSL]< " + responseToString(response));
    }

    void unsljLogMore(int response, String more) {
        riljLog("[UNSL]< " + responseToString(response) + " " + more);
    }

    void unsljLogRet(int response, Object ret) {
        riljLog("[UNSL]< " + responseToString(response) + " " + retToString(response, ret));
    }

    void unsljLogvRet(int response, Object ret) {
        riljLogv("[UNSL]< " + responseToString(response) + " " + retToString(response, ret));
    }

    public static ArrayList<Byte> primitiveArrayToArrayList(byte[] arr) {
        ArrayList<Byte> arrayList = new ArrayList<>(arr.length);
        for (byte b : arr) {
            arrayList.add(Byte.valueOf(b));
        }
        return arrayList;
    }

    public static byte[] arrayListToPrimitiveArray(ArrayList<Byte> bytes) {
        byte[] ret = new byte[bytes.size()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = bytes.get(i).byteValue();
        }
        return ret;
    }

    public void dialVP(final String address, final String sub_address, final int clirMode, Message result) {
        if (DBG) {
            riljLog("ril--dialVP: address = " + address);
        }
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("dialVP", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8029, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "videoPhoneDial", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda46
            public final void runOrThrow() throws RemoteException {
                radioProxy.videoPhoneDial(rr.mSerial, address, sub_address, clirMode);
            }
        });
    }

    public void getImsCurrentCalls(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getImsCurrentCalls", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8030, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsCurrentCalls", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda34
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsCurrentCalls(rr.mSerial);
            }
        });
    }

    public void setImsVoiceCallAvailability(final int state, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("setImsVoiceCallAvailability", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8042, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setImsVoiceCallAvailability", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda18
            public final void runOrThrow() throws RemoteException {
                radioProxy.setImsVoiceCallAvailability(rr.mSerial, state);
            }
        });
    }

    public void getImsVoiceCallAvailability(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsVoiceCallAvailability", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8043, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsVoiceCallAvailability", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda87
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsVoiceCallAvailability(rr.mSerial);
            }
        });
    }

    public void initISIM(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("initISIM", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8027, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "initISIM", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda9
            public final void runOrThrow() throws RemoteException {
                radioProxy.initISIM(rr.mSerial);
            }
        });
    }

    public void requestVolteCallMediaChange(final int action, final int callId, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("requestVolteCallMediaChange", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8044, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "requestVolteCallMediaChange", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda92
            public final void runOrThrow() throws RemoteException {
                radioProxy.requestVolteCallMediaChange(rr.mSerial, callId, action);
            }
        });
    }

    public void responseVolteCallMediaChange(final boolean isAccept, final int callId, final Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("responseVolteCallMediaChange", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8045, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "responseVolteCallMediaChange", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda49
            public final void runOrThrow() throws RemoteException {
                radioProxy.responseVolteCallMediaChange(rr.mSerial, callId, isAccept, response);
            }
        });
    }

    public void setImsSmscAddress(final String smsc, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("setImsSmscAddress", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8052, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setImsSmscAddress", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda12
            public final void runOrThrow() throws RemoteException {
                radioProxy.setImsSmscAddress(rr.mSerial, smsc);
            }
        });
    }

    public void requestVolteCallFallBackToVoice(final int callId, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("requestVolteCallFallBackToVoice", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8031, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "volteCallFallBackToVoice", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda90
            public final void runOrThrow() throws RemoteException {
                radioProxy.volteCallFallBackToVoice(rr.mSerial, callId);
            }
        });
    }

    public void requestInitialGroupCall(final String numbers, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("requestInitialGroupCall", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8032, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsInitialGroupCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda65
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsInitialGroupCall(rr.mSerial, numbers);
            }
        });
    }

    public void requestAddGroupCall(final String numbers, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("requestAddGroupCall", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8033, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsAddGroupCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda53
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsAddGroupCall(rr.mSerial, numbers);
            }
        });
    }

    public void setCallForward(final int action, final int cfReason, final int serviceClass, final String number, final int timeSeconds, final String ruleSet, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("setCallForward", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8050, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setCallForwardUri", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda57
            public final void runOrThrow() throws RemoteException {
                radioProxy.setCallForwardUri(rr.mSerial, action, cfReason, serviceClass, number, timeSeconds, ruleSet);
            }
        });
    }

    public void queryCallForwardStatus(final int cfReason, final int serviceClass, final String number, final String ruleSet, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("queryCallForwardStatus", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8049, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getCallForwardStatusUri", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda82
            public final void runOrThrow() throws RemoteException {
                radioProxy.getCallForwardStatusUri(rr.mSerial, cfReason, serviceClass, number, ruleSet);
            }
        });
    }

    public void enableIms(final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("enableIms", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8028, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "enableIms", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda23
            public final void runOrThrow() throws RemoteException {
                radioProxy.enableIms(rr.mSerial, enable);
            }
        });
    }

    public void getImsBearerState(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsBearerState", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8053, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsBearerState", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda55
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsBearerState(rr.mSerial);
            }
        });
    }

    public void notifyVoWifiEnable(final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyVoWifiEnable", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8054, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyVoWifiEnable", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda29
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyVoWifiEnable(rr.mSerial, enable);
            }
        });
    }

    public void notifyVoWifiCallStateChanged(final boolean incall, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyVoWifiCallStateChanged", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8055, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyVoWifiCallStateChanged", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda48
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyVoWifiCallStateChanged(rr.mSerial, incall);
            }
        });
    }

    public void notifyDataRouter(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyDataRouter", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8056, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyDataRouterUpdate", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda68
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyDataRouterUpdate(rr.mSerial);
            }
        });
    }

    public void requestImsHandover(final int type, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("requestImsHandover", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8034, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyDataRouterUpdate", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda10
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsHandover(rr.mSerial, type);
            }
        });
    }

    public void notifyImsHandoverStatus(final int status, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyImsHandoverStatus", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8035, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyImsHandoverStatusUpdate", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda47
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyImsHandoverStatusUpdate(rr.mSerial, status);
            }
        });
    }

    public void notifyImsNetworkInfo(final int type, final String info, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyImsNetworkInfo", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8036, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyImsNetworkInfoChanged", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda0
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyImsNetworkInfoChanged(rr.mSerial, type, info);
            }
        });
    }

    public void notifyImsCallEnd(final int type, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyImsCallEnd", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8037, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyImsCallEnd", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda19
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyImsCallEnd(rr.mSerial, type);
            }
        });
    }

    public void imsHoldSingleCall(final int callid, final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("imsHoldSingleCall", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8038, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsHoldSingleCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda13
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsHoldSingleCall(rr.mSerial, callid, enable);
            }
        });
    }

    public void imsMuteSingleCall(final int callid, final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("imsMuteSingleCall", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8021, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsMuteSingleCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda30
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsMuteSingleCall(rr.mSerial, callid, enable);
            }
        });
    }

    public void imsSilenceSingleCall(final int callid, final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("imsSilenceSingleCall", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8040, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsMuteSingleCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda74
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsSilenceSingleCall(rr.mSerial, callid, enable);
            }
        });
    }

    public void imsEnableLocalConference(final boolean enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("imsEnableLocalConference", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8041, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "ImsEnableLocalConference", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda93
            public final void runOrThrow() throws RemoteException {
                radioProxy.ImsEnableLocalConference(rr.mSerial, enable);
            }
        });
    }

    public void notifyHandoverCallInfo(final String callInfo, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("notifyHandoverCallInfo", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8057, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "notifyHandoverCallInfo", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda62
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyHandoverCallInfo(rr.mSerial, callInfo);
            }
        });
    }

    public void setImsPcscfAddress(final String addr, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("setImsPcscfAddress", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8067, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setImsPcscfAddress", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda71
            public final void runOrThrow() throws RemoteException {
                radioProxy.setImsPcscfAddress(rr.mSerial, addr);
            }
        });
    }

    public void getSrvccCapbility(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getSrvccCapbility", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8065, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getSrvccCapbility", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda45
            public final void runOrThrow() throws RemoteException {
                radioProxy.getSrvccCapbility(rr.mSerial);
            }
        });
    }

    public void getImsPcscfAddress(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsPcscfAddress", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8066, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsPcscfAddress", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda84
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsPcscfAddress(rr.mSerial);
            }
        });
    }

    public void getPAU(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getPAU", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8081, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getPAU", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda17
            public final void runOrThrow() throws RemoteException {
                radioProxy.getPAU(rr.mSerial);
            }
        });
    }

    public void getImsRegAddress(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsRegAddress", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8068, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsRegAddress", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda33
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsRegAddress(rr.mSerial);
            }
        });
    }

    public void updateCLIP(final int enable, Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("updateCLIP", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8048, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "updateCLIP", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda97
            public final void runOrThrow() throws RemoteException {
                radioProxy.updateCLIP(rr.mSerial, enable);
            }
        });
    }

    public void setVideoResolution(final int resolution, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setVideoResolution", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8059, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setVideoResolution", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda2
            public final void runOrThrow() throws RemoteException {
                radioProxy.setVideoResolution(rr.mSerial, resolution);
            }
        });
    }

    public void enableLocalHold(final boolean enable, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("enableLocalHold", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8060, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "enableLocalHold", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda79
            public final void runOrThrow() throws RemoteException {
                radioProxy.enableLocalHold(rr.mSerial, enable);
            }
        });
    }

    public void enableWiFiParamReport(final boolean enable, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("enableWiFiParamReport", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8061, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "enableWiFiParamReport", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda27
            public final void runOrThrow() throws RemoteException {
                radioProxy.enableWiFiParamReport(rr.mSerial, enable);
            }
        });
    }

    public void callMediaChangeRequestTimeOut(final int callId, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("callMediaChangeRequestTimeOut", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8062, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "callMediaChangeRequestTimeOut", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda69
            public final void runOrThrow() throws RemoteException {
                radioProxy.callMediaChangeRequestTimeOut(rr.mSerial, callId);
            }
        });
    }

    public void getVideoResolution(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getVideoResolution", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8058, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getVideoResolution", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda28
            public final void runOrThrow() throws RemoteException {
                radioProxy.getVideoResolution(rr.mSerial);
            }
        });
    }

    public void getSpecialRatcap(Message result, final int value) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getSpecialRatcap", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8063, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getSpecialRatcap", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda61
            public final void runOrThrow() throws RemoteException {
                radioProxy.getSpecialRatcap(rr.mSerial, value);
            }
        });
    }

    public void getImsCNIInfo(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsCNIInfo", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8064, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsPaniInfo", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda20
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsPaniInfo(rr.mSerial);
            }
        });
    }

    public void setImsRegAddress(final int iPType, final String address, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setImsRegAddress", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8069, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setImsRegAddress", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda42
            public final void runOrThrow() throws RemoteException {
                radioProxy.setImsRegAddress(rr.mSerial, iPType, address);
            }
        });
    }

    public void getSmsBearer(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getSmsBearer", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8070, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getSmsBearer", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda7
            public final void runOrThrow() throws RemoteException {
                radioProxy.getSmsBearer(rr.mSerial);
            }
        });
    }

    public void setSmsBearer(final int type, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setSmsBearer", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8071, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setSmsBearer", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda32
            public final void runOrThrow() throws RemoteException {
                radioProxy.setSmsBearer(rr.mSerial, type);
            }
        });
    }

    public void getVoLTEAllowedPLMN(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getVoLTEAllowedPLMN", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8072, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getVoLTEAllowedPLMN", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda38
            public final void runOrThrow() throws RemoteException {
                radioProxy.getVoLTEAllowedPLMN(rr.mSerial);
            }
        });
    }

    public void holdActiveCall(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("holdActiveCall", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8073, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "holdActiveCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda85
            public final void runOrThrow() throws RemoteException {
                radioProxy.holdActiveCall(rr.mSerial);
            }
        });
    }

    public void setPAU(final String pau, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setPAU", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8074, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " pau: " + pau);
        radioServiceInvokeHelper(1, rr, "setPAU", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda64
            public final void runOrThrow() throws RemoteException {
                radioProxy.setPAU(rr.mSerial, pau);
            }
        });
    }

    public void setRTTEnable(final int state, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setRTTEnable", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8075, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setRTTEnable", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda14
            public final void runOrThrow() throws RemoteException {
                radioProxy.setRTTEnable(rr.mSerial, state);
            }
        });
    }

    public void getRTTAllowedPLMN(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getRTTAllowedPLMN", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8076, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getRTTAllowedPLMN", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda8
            public final void runOrThrow() throws RemoteException {
                radioProxy.getRTTAllowedPLMN(rr.mSerial);
            }
        });
    }

    public void dialRTT(final String address, final int clirMode, final UUSInfo uusInfo, Message result) {
        riljLog("dialRTT");
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("dialRTT", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8077, result, this.mRILDefaultWorkSource);
        radioServiceInvokeHelper(1, rr, "dialRTT", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda94
            public final void runOrThrow() throws RemoteException {
                radioProxy.dialRTT(rr.mSerial, address, clirMode, uusInfo);
            }
        });
    }

    public void emergencyDialRTT(final String address, final int categories, final List<String> emergencyUrns, final int routing, final boolean hasKnownUserIntentEmergency, final boolean isTesting, final int clirMode, final UUSInfo uusInfo, Message result) {
        riljLog("emergencyDialRTT");
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (canMakeRequest("emergencyDialRTT", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            final RILRequest rr = obtainRequest(8078, result, this.mRILDefaultWorkSource);
            riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
            radioServiceInvokeHelper(1, rr, "emergencyDialRTT", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda44
                public final void runOrThrow() throws RemoteException {
                    radioProxy.emergencyDialRTT(rr.mSerial, address, categories, emergencyUrns, routing, hasKnownUserIntentEmergency, isTesting, clirMode, uusInfo);
                }
            });
        }
    }

    public void setRTTChannelEnable(final int state, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setRTTChannelEnable", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8079, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setRTTChannelEnable", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda51
            public final void runOrThrow() throws RemoteException {
                radioProxy.setRTTChannelEnable(rr.mSerial, state);
            }
        });
    }

    public void sendRTTMessage(final String msg, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("sendRTTMessage", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8080, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "sendRTTMessage", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda63
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendRTTMessage(rr.mSerial, msg);
            }
        });
    }

    public void notifyVoWifiWhiteList(final int type, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("notifyVoWifiWhiteList", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8085, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " type: " + type);
        radioServiceInvokeHelper(1, rr, "notifyVoWifiWhiteList", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda31
            public final void runOrThrow() throws RemoteException {
                radioProxy.notifyVoWifiWhiteList(rr.mSerial, type);
            }
        });
    }

    public void getImsStackVersion(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getImsStackVersion", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8086, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsStackVersion", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda75
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsStackVersion(rr.mSerial);
            }
        });
    }

    public void getImsUserAgent(Message response) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, response);
        if (!canMakeRequest("getImsUserAgent", radioProxy, response, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8082, response, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsUserAgent", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda100
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsUserAgent(rr.mSerial);
            }
        });
    }

    public void setCarrierImsUserAgent(final String pau, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setCarrierImsUserAgent", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8083, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " pau: " + pau);
        radioServiceInvokeHelper(1, rr, "setCarrierImsUserAgent", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda66
            public final void runOrThrow() throws RemoteException {
                radioProxy.setCarrierImsUserAgent(rr.mSerial, pau);
            }
        });
    }

    public void bootstrapAuthenticationRequest(Message result, final int token, final int appType, final String nafUrl, final byte[] securityProtocol, final boolean forceBootStrapping) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("bootstrapAuthenticationRequest", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8084, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "bootstrapAuthentication", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda83
            public final void runOrThrow() throws RemoteException {
                ImsRadioServiceProxy imsRadioServiceProxy = radioProxy;
                RILRequest rILRequest = rr;
                imsRadioServiceProxy.bootstrapAuthentication(rILRequest.mSerial, token, appType, nafUrl.toString(), securityProtocol, forceBootStrapping);
            }
        });
    }

    public void setUceCapabilities(final ConcurrentHashMap<Integer, RcsFeature.RcsImsCapabilities> rcsUceCapabilities, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setUceCapabilities", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8088, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "setUceCapabilities", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda88
            public final void runOrThrow() throws RemoteException {
                radioProxy.setUceCapabilities(rr.mSerial, rcsUceCapabilities);
            }
        });
    }

    public void publishCapabilities(final String pidfXml, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("publishCapabilities", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8089, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "publishCapabilities", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda40
            public final void runOrThrow() throws RemoteException {
                radioProxy.publishCapabilities(rr.mSerial, pidfXml);
            }
        });
    }

    public void subscribeForCapabilities(final Collection<Uri> uris, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("subscribeForCapabilities", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8090, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "subscribeForCapabilities", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda98
            public final void runOrThrow() throws RemoteException {
                radioProxy.subscribeForCapabilities(rr.mSerial, uris);
            }
        });
    }

    public void sendOptionsCapabilityRequest(final Uri contactUri, final Set<String> myCapabilities, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("sendOptionsCapabilityRequest", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8091, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "sendOptionsCapabilityRequest", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda16
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendOptionsCapabilityRequest(rr.mSerial, contactUri.toString(), myCapabilities);
            }
        });
    }

    private static RcsSipMessage convertToHalSipMessage(int delegate, SipMessage message) {
        RcsSipMessage sipMessage = new RcsSipMessage();
        sipMessage.delegateid = delegate;
        sipMessage.startLine = message.getStartLine();
        sipMessage.headerSection = message.getHeaderSection();
        sipMessage.content = primitiveArrayToArrayList(message.getContent());
        sipMessage.viaBranch = message.getViaBranchParameter();
        sipMessage.callId = message.getCallIdParameter();
        return sipMessage;
    }

    public void sendSipMessage(final int delegate, final SipMessage message, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("sendSipMessage", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8092, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "sendSipMessage", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda59
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendSipMessage(rr.mSerial, delegate, message);
            }
        });
    }

    public void updateSipDelegateRegistration(final ArrayList<String> featureTagList, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("updateSipDelegateRegistration", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8093, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "updateSipDelegateRegistration", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda73
            public final void runOrThrow() throws RemoteException {
                radioProxy.updateSipDelegateRegistration(rr.mSerial, featureTagList);
            }
        });
    }

    public void triggerSipDelegateDeregistration(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("triggerSipDelegateDeregistration", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8094, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "triggerSipDelegateDeregistration", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda102
            public final void runOrThrow() throws RemoteException {
                radioProxy.triggerSipDelegateDeregistration(rr.mSerial);
            }
        });
    }

    public void triggerFullNetworkRegistration(final int sipCode, final String sipReason, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("triggerFullNetworkRegistration", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8095, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "triggerFullNetworkRegistration", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda72
            public final void runOrThrow() throws RemoteException {
                radioProxy.triggerFullNetworkRegistration(rr.mSerial, sipCode, sipReason);
            }
        });
    }

    public void closeDialog(final String callId, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("closeDialog", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8096, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "triggerFullNetworkRegistration", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda50
            public final void runOrThrow() throws RemoteException {
                radioProxy.closeDialog(rr.mSerial, callId);
            }
        });
    }

    public void getDataChannelCapability(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getDataChannelCapability", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8103, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getDataChannelCapability", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda5
            public final void runOrThrow() throws RemoteException {
                radioProxy.getDataChannelCapability(rr.mSerial);
            }
        });
    }

    public boolean isImsRadioVersion2_0() {
        if (ServiceManager.isDeclared("vendor.unisoc.hardware.radio.ims.IImsRadio/" + HIDL_SERVICE_NAME[this.mPhoneId.intValue()])) {
            return true;
        }
        return LOGV;
    }

    public <T extends ImsRadioServiceProxy> T getRadioServiceProxy(Class<T> cls, Message message) {
        if (cls == ImsRadioServiceProxy.class) {
            return (T) getRadioServiceProxy(1, message);
        }
        riljLoge("getRadioServiceProxy: unrecognized " + cls);
        return null;
    }

    public synchronized ImsRadioServiceProxy getRadioServiceProxy(int imsService, Message result) {
        if (!this.mImsRadioServiceProxy.isEmpty()) {
            return this.mImsRadioServiceProxy;
        }
        try {
            if (this.mDisabledRadioServices.get(1).contains(this.mPhoneId)) {
                riljLoge("getRadioServiceProxy: mImsRadioServiceProxy for " + this.mPhoneId + " is disabled");
            } else {
                IBinder binder = ServiceManager.waitForDeclaredService(vendor.unisoc.hardware.radio.ims.IImsRadio.DESCRIPTOR + "/" + HIDL_SERVICE_NAME[this.mPhoneId.intValue()]);
                riljLoge("getRadioServiceProxy binder: " + binder + " for " + HIDL_SERVICE_NAME[this.mPhoneId.intValue()]);
                if (binder != null) {
                    this.mRadioVersion.put(1, this.mImsRadioServiceProxy.setAidl(this.mRadioVersion.get(Integer.valueOf(imsService)), vendor.unisoc.hardware.radio.ims.IImsRadio.Stub.asInterface(binder)));
                }
                if (this.mImsRadioServiceProxy.isEmpty() && this.mRadioVersion.get(Integer.valueOf(imsService)).less(IMS_RADIO_HAL_VERSION_2_0)) {
                    try {
                        this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_1_1);
                        this.mImsRadioServiceProxy.setHidl(this.mRadioVersion.get(Integer.valueOf(imsService)), vendor.sprd.hardware.radio.ims.V1_1.IImsRadio.getService(HIDL_SERVICE_NAME[this.mPhoneId.intValue()], true));
                    } catch (NoSuchElementException e) {
                    }
                }
                if (this.mImsRadioServiceProxy.isEmpty() && this.mRadioVersion.get(Integer.valueOf(imsService)).less(IMS_RADIO_HAL_VERSION_2_0)) {
                    try {
                        this.mRadioVersion.put(0, IMS_RADIO_HAL_VERSION_1_0);
                        this.mImsRadioServiceProxy.setHidl(this.mRadioVersion.get(Integer.valueOf(imsService)), IImsRadio.getService(HIDL_SERVICE_NAME[this.mPhoneId.intValue()], true));
                    } catch (NoSuchElementException e2) {
                    }
                }
                if (this.mImsRadioServiceProxy.isEmpty()) {
                    this.mDisabledRadioServices.get(1).add(this.mPhoneId);
                    riljLoge("getRadioServiceProxy: mImsRadioServiceProxy for " + this.mPhoneId + " is disabled");
                } else if (this.mImsRadioServiceProxy.isAidl()) {
                    this.mAIDLProxyDeathRecipients.linkToDeath(this.mImsRadioServiceProxy.getAidl().asBinder());
                    this.mImsRadioServiceProxy.getAidl().setImsResponseFunctions(this.mImsAidlServiceResponse, this.mImsAidlServiceIndication);
                } else {
                    if (this.mRadioVersion.get(Integer.valueOf(imsService)).greaterOrEqual(IMS_RADIO_HAL_VERSION_2_0)) {
                        throw new AssertionError("serviceProxy shouldn't be HIDL with HAL 2.0");
                    }
                    this.mImsRadioServiceProxy.getHidl().linkToDeath(this.mRadioProxyDeathRecipient, this.mServiceCookies.get(0).incrementAndGet());
                    this.mImsRadioServiceProxy.getHidl().setImsResponseFunctions(this.mRadioResponse, this.mRadioIndication);
                }
            }
        } catch (Exception e3) {
            this.mImsRadioServiceProxy.clear();
            riljLoge("RadioProxy getService/setResponseFunctions: " + e3);
        }
        if (this.mImsRadioServiceProxy.isEmpty()) {
            riljLoge("getRadioServiceProxy: mImsRadioServiceProxy == null");
            if (result != null) {
                AsyncResult.forMessage(result, (Object) null, CommandException.fromRilErrno(1));
                result.sendToTarget();
            }
        }
        return this.mImsRadioServiceProxy;
    }

    public void setLocalTone(final int data, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("setLocalTone", radioProxy, result, IMS_RADIO_HAL_VERSION_1_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8097, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " data: " + data);
        radioServiceInvokeHelper(1, rr, "setLocalTone", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda56
            public final void runOrThrow() throws RemoteException {
                radioProxy.setLocalTone(rr.mSerial, data);
            }
        });
    }

    public void getImsEmergencySupport(Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("getImsEmergencySupport", radioProxy, result, IMS_RADIO_HAL_VERSION_2_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8098, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest));
        radioServiceInvokeHelper(1, rr, "getImsEmergencySupport", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda24
            public final void runOrThrow() throws RemoteException {
                radioProxy.getImsEmergencySupport(rr.mSerial);
            }
        });
    }

    public void setupImsDataCall(final int accessNetworkType, final DataProfile dataProfile, final boolean isRoaming, final boolean allowRoaming, final int reason, final LinkProperties linkProperties, final int pduSessionId, final NetworkSliceInfo sliceInfo, final TrafficDescriptor trafficDescriptor, final boolean matchAllRuleAllowed, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (canMakeRequest("setupImsDataCall", radioProxy, result, IMS_RADIO_HAL_VERSION_2_0)) {
            final RILRequest rr = obtainRequest(8101, result, this.mRILDefaultWorkSource);
            riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + ",reason=" + setupDataReasonToString(reason) + ",accessNetworkType=" + AccessNetworkConstants.AccessNetworkType.toString(accessNetworkType) + ",dataProfile=" + dataProfile + ",isRoaming=" + isRoaming + ",allowRoaming=" + allowRoaming + ",linkProperties=" + linkProperties + ",pduSessionId=" + pduSessionId + ",sliceInfo=" + sliceInfo + ",trafficDescriptor=" + trafficDescriptor + ",matchAllRuleAllowed=" + matchAllRuleAllowed);
            radioServiceInvokeHelper(1, rr, "setupImsDataCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda37
                public final void runOrThrow() throws RemoteException {
                    radioProxy.setupImsDataCall(rr.mSerial, accessNetworkType, dataProfile, isRoaming, allowRoaming, reason, linkProperties, pduSessionId, sliceInfo, trafficDescriptor, matchAllRuleAllowed);
                }
            });
        }
    }

    public void deactivateImsDataCall(final int cid, final int reason, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("deactivateImsDataCall", radioProxy, result, IMS_RADIO_HAL_VERSION_2_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8102, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " cid: " + cid + " reason: " + reason);
        radioServiceInvokeHelper(1, rr, "deactivateImsDataCall", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda95
            public final void runOrThrow() throws RemoteException {
                radioProxy.deactivateImsDataCall(rr.mSerial, cid, reason);
            }
        });
    }

    public void enableExceptionEvents(final boolean enable, final String eventList, final String scenariaList, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("enableExceptionEvents", radioProxy, result, IMS_RADIO_HAL_VERSION_2_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8105, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " enable: " + enable + " eventList: " + eventList + " scenariaList: " + scenariaList);
        radioServiceInvokeHelper(1, rr, "enableExceptionEvents", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda81
            public final void runOrThrow() throws RemoteException {
                radioProxy.enableExceptionEvents(rr.mSerial, enable, eventList, scenariaList);
            }
        });
    }

    static String setupDataReasonToString(int reason) {
        switch (reason) {
            case 0:
                return "UNKNOWN";
            case 1:
                return "NORMAL";
            case 2:
            default:
                return "UNKNOWN(" + reason + ")";
            case 3:
                return "HANDOVER";
        }
    }

    public void sendImsEncryptCallInfo(int type, String sessionId, byte[] key, int status, Message result) {
        final ImsCallExtInfo imsCallExtInfo = new ImsCallExtInfo();
        if (sessionId == null) {
            sessionId = "";
        }
        imsCallExtInfo.type = type;
        imsCallExtInfo.sessionId = sessionId;
        imsCallExtInfo.key = key;
        imsCallExtInfo.status = status;
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("enableExceptionEvents", radioProxy, result, IMS_RADIO_HAL_VERSION_1_0)) {
            return;
        }
        final RILRequest rr = obtainRequest(8104, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " type:" + imsCallExtInfo.type + " sessionid:" + imsCallExtInfo.sessionId + " key:" + imsCallExtInfo.key + " key.size:" + imsCallExtInfo.key.length + " status:" + imsCallExtInfo.status);
        radioServiceInvokeHelper(1, rr, "enableExceptionEvents", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda22
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendImsEncryptCallInfo(rr.mSerial, imsCallExtInfo);
            }
        });
    }

    public void sendSms(final int messageRef, final String format, final String smsc, final boolean retry, final String pdu, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (canMakeRequest("sendSms", radioProxy, result, IMS_RADIO_HAL_VERSION_2_1)) {
            final RILRequest rr = obtainRequest(8106, result, this.mRILDefaultWorkSource);
            riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " messageRef: " + messageRef + "format: " + format + "smsc: " + smsc + "retry: " + retry + "pdu: " + pdu);
            radioServiceInvokeHelper(1, rr, "sendSms", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda36
                public final void runOrThrow() throws RemoteException {
                    radioProxy.sendSms(rr.mSerial, messageRef, format, smsc, retry, pdu);
                }
            });
        }
    }

    public void acknowledgeSms(final boolean success, final int data, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("acknowledgeSms", radioProxy, result, IMS_RADIO_HAL_VERSION_2_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8107, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " success: " + success + " data: " + data);
        radioServiceInvokeHelper(1, rr, "acknowledgeSms", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda21
            public final void runOrThrow() throws RemoteException {
                radioProxy.acknowledgeSms(rr.mSerial, success, data);
            }
        });
    }

    public void sendCmdAsyncIms(final String cmd, Message result) {
        final ImsRadioServiceProxy radioProxy = getRadioServiceProxy(1, result);
        if (!canMakeRequest("sendCmdAsyncIms", radioProxy, result, IMS_RADIO_HAL_VERSION_2_1)) {
            return;
        }
        final RILRequest rr = obtainRequest(8108, result, this.mRILDefaultWorkSource);
        riljLog(rr.serialString() + "> " + requestToString(rr.mRequest) + " cmd: " + cmd);
        radioServiceInvokeHelper(1, rr, "sendCmdAsyncIms", new FunctionalUtils.ThrowingRunnable() { // from class: com.spreadtrum.ims.ImsRadioInterface$$ExternalSyntheticLambda80
            public final void runOrThrow() throws RemoteException {
                radioProxy.sendCmdAsyncIms(rr.mSerial, cmd);
            }
        });
    }

    private boolean canMakeRequest(String request, ImsRadioServiceProxy radioProxy, Message result, HalVersion version) {
        if (radioProxy == null || radioProxy.isEmpty()) {
            riljLog(String.format("Unable to complete %s because service %s is not available.", request));
            if (result != null) {
                AsyncResult.forMessage(result, (Object) null, CommandException.fromRilErrno(1));
                result.sendToTarget();
            }
            return LOGV;
        }
        int service = 0;
        if (radioProxy.isAidl()) {
            service = 1;
        }
        if (!this.mRadioVersion.get(Integer.valueOf(service)).less(version)) {
            return true;
        }
        riljLog(String.format("%s not supported on service %s < %s.", request, serviceToString(service), version));
        if (result != null) {
            AsyncResult.forMessage(result, (Object) null, CommandException.fromRilErrno(6));
            result.sendToTarget();
        }
        return LOGV;
    }

    private void radioServiceInvokeHelper(int service, RILRequest rr, String methodName, FunctionalUtils.ThrowingRunnable helper) {
        try {
            helper.runOrThrow();
        } catch (RuntimeException e) {
            riljLog(methodName + " RuntimeException: " + e);
            processResponseInternal(service, rr.mSerial, 39, 0);
            processResponseDoneInternal(rr, 39, 0, null);
        } catch (Exception e2) {
            handleRadioProxyExceptionForRR(service, methodName, e2);
        }
    }

    private final class BinderServiceDeathRecipient implements IBinder.DeathRecipient {
        private IBinder mBinder;

        private BinderServiceDeathRecipient() {
        }

        public void linkToDeath(IBinder service) throws RemoteException {
            if (service != null) {
                this.mBinder = service;
                this.mBinder.linkToDeath(this, (int) ((AtomicLong) ImsRadioInterface.this.mServiceCookies.get(1)).incrementAndGet());
            }
        }

        public synchronized void unlinkToDeath() {
            if (this.mBinder != null) {
                this.mBinder.unlinkToDeath(this, 0);
                this.mBinder = null;
            }
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            ImsRadioInterface.this.riljLog("Service " + ImsRadioInterface.serviceToString(1) + " has died.");
            ImsRadioInterface.this.mRilHandler.sendMessage(ImsRadioInterface.this.mRilHandler.obtainMessage(6, 1, 0, ImsRadioInterface.this.mServiceCookies.get(1)));
            unlinkToDeath();
        }
    }

    public HalVersion getImsHalVersion(int service) {
        HalVersion imsHalVersion = this.mRadioVersion.get(Integer.valueOf(service));
        if (imsHalVersion == null) {
            return IMS_RADIO_HAL_VERSION_UNKNOWN;
        }
        return imsHalVersion;
    }

    public static HalVersion getServiceHalVersion(int interfaceVersion) {
        switch (interfaceVersion) {
            case 1:
                return IMS_RADIO_HAL_VERSION_2_0;
            case 2:
                return IMS_RADIO_HAL_VERSION_2_1;
            default:
                return IMS_RADIO_HAL_VERSION_UNKNOWN;
        }
    }
}
