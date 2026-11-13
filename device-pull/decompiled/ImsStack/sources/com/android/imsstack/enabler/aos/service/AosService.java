package com.android.imsstack.enabler.aos.service;

import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcel;
import android.os.PersistableBundle;
import android.telephony.DataFailCause;
import android.telephony.PreciseCallState;
import android.telephony.data.ApnSetting;
import android.util.ArraySet;
import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.EmergencyStateInterface;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import com.android.imsstack.core.agents.ImsPhoneStateListener;
import com.android.imsstack.core.agents.LocationInterface;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.IApn;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.aos.IAosInfo;
import com.android.imsstack.enabler.aos.IAosInfoListener$IsimState;
import com.android.imsstack.enabler.aos.IAosRegistration;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.LocalLog;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import kotlin.ranges.IntProgression$$ExternalSyntheticBUOutline0;

/* JADX INFO: loaded from: classes.dex */
public class AosService implements IAosRegistration, IAosInfo, Sim.Listener, Sim.IsimListener, IDcNetWatcher.Listener, IApn.Listener, ImsPhoneStateListener {
    IAosRegistration.CapabilityPairs mCapabilityPairs;
    Handler mHandler;
    final JniImsListenerProxy mJniImsListenerProxy;
    private NativeStateListener mNativeStateListener;
    private IPhoneStateNotifier mNotifier;
    final ImsServiceRegistryListener mServiceRegistryListener;
    private long mNativeObject = 0;
    private int mSlotId = 0;
    private IAosRegistrationListener.RegistrationState mRegState = IAosRegistrationListener.RegistrationState.DEREGISTERED;
    private final LocalLog mLocalLog = new LocalLog(100);
    private final LocalLog mNormalTraceLog = new LocalLog(100);
    private final LocalLog mEmergencyTraceLog = new LocalLog(50);
    IAosRegistrationListener.NetworkType mRegisteredNetworkType = IAosRegistrationListener.NetworkType.NONE;
    int mFeatureTagBits = 0;
    int mPreciseCallState = 0;
    boolean mIsEmergencyAttached = false;
    boolean mIsConnectedOverCrossSim = false;
    final Set mAosRegistrationListeners = new CopyOnWriteArraySet();
    final Set mAosInfoListeners = new CopyOnWriteArraySet();
    final Set mFeatureTags = new CopyOnWriteArraySet();
    final LocationInterface.Listener mLocationListener = new LocationInterface.Listener() { // from class: com.android.imsstack.enabler.aos.service.AosService.1
        @Override // com.android.imsstack.core.agents.LocationInterface.Listener
        public void onLastKnownCountryUpdated() {
            LocalLog localLog = AosService.this.mLocalLog;
            StringBuilder sb = new StringBuilder("J2N_NOTIFY_LOCATION_INFO: state=");
            IAosInfo.LocationInfo locationInfo = IAosInfo.LocationInfo.COUNTRY_CHANGED;
            sb.append(locationInfo);
            localLog.log(sb.toString());
            AosService.this.sendRequest(1103, locationInfo.getValue());
        }

        @Override // com.android.imsstack.core.agents.LocationInterface.Listener
        public void onInstantRequestedLocationUpdated() {
            LocalLog localLog = AosService.this.mLocalLog;
            StringBuilder sb = new StringBuilder("J2N_NOTIFY_LOCATION_INFO: state=");
            IAosInfo.LocationInfo locationInfo = IAosInfo.LocationInfo.FIXED;
            sb.append(locationInfo);
            localLog.log(sb.toString());
            AosService.this.sendRequest(1103, locationInfo.getValue());
        }
    };
    final WifiInterface.Listener mWifiListener = new WifiInterface.Listener() { // from class: com.android.imsstack.enabler.aos.service.AosService.2
        @Override // com.android.imsstack.core.agents.WifiInterface.Listener
        public void onWifiStateChanged() {
            WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
            boolean z = wifiInterface != null && wifiInterface.isWifiEnabled();
            AosService.this.mLocalLog.log("J2N_NOTIFY_WIFI_SETTING: Enabled=" + z);
            AosService.this.sendRequest(1113, z);
        }
    };
    final EmergencyStateInterface.EmergencyStateListener mEmergencyStateListener = new EmergencyStateInterface.EmergencyStateListener() { // from class: com.android.imsstack.enabler.aos.service.AosService.3
        @Override // com.android.imsstack.core.agents.EmergencyStateInterface.EmergencyStateListener
        public void onEmergencyModeChanged(int i, boolean z) {
            AosService.this.notifyEmergencyModeChanged(i, z);
        }

        @Override // com.android.imsstack.core.agents.EmergencyStateInterface.EmergencyStateListener
        public void onEmergencyCallbackModeChanged(int i, EmergencyStateInterface.EmergencyCallbackModeState emergencyCallbackModeState, long j) {
            AosService.this.notifyEmergencyCallbackModeChanged(i == 1 ? IAosInfo.EmergencyCallbackModeType.CALL : IAosInfo.EmergencyCallbackModeType.SMS, emergencyCallbackModeState, j);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onWifiServiceRequest, reason: merged with bridge method [inline-methods] */
    public void lambda$requestWifiService$17(int i) {
    }

    public AosService() {
        this.mServiceRegistryListener = new ImsServiceRegistryListener();
        this.mJniImsListenerProxy = new JniImsListenerProxy();
    }

    public void init(int i) {
        this.mSlotId = i;
        this.mHandler = new Handler(Looper.myLooper());
        long j = JniImsProxy.getInterface(11, this.mSlotId);
        this.mNativeObject = j;
        if (j != 0) {
            JniImsProxy.setListener(j, this.mJniImsListenerProxy);
        }
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            NativeStateListener nativeStateListener = new NativeStateListener();
            this.mNativeStateListener = nativeStateListener;
            nativeStateInterface.addListener(nativeStateListener);
        }
        ImsServiceRegistry.getInstance(this.mSlotId).addListener(this.mServiceRegistryListener);
    }

    public void cleanup() {
        ImsServiceRegistry.getInstance(this.mSlotId).removeListener(this.mServiceRegistryListener);
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.mHandler = null;
        }
        long j = this.mNativeObject;
        if (j == 0) {
            return;
        }
        JniImsProxy.removeListener(j);
        JniImsProxy.releaseInterface(this.mNativeObject);
        this.mNativeObject = 0L;
        this.mSlotId = 0;
    }

    public void start() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this);
            simInterface.addIsimListener(this);
        }
        PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mSlotId);
        if (phoneStateInterface != null) {
            IPhoneStateNotifier iPhoneStateNotifierCreateNotifier = phoneStateInterface.createNotifier(this, this.mHandler.getLooper());
            this.mNotifier = iPhoneStateNotifierCreateNotifier;
            iPhoneStateNotifierCreateNotifier.setEvents(4);
            phoneStateInterface.addNotifier(this.mNotifier);
        }
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            locationInterface.addListener(this.mLocationListener);
        }
        IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
        if (iDcNetWatcher != null) {
            iDcNetWatcher.addListener(this);
        }
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
        IApn apnControl = iDcApn != null ? iDcApn.getApnControl(EApnType.IMS.getType()) : null;
        if (apnControl != null) {
            apnControl.addListener(this);
        }
        WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
        if (wifiInterface != null) {
            wifiInterface.addListener(this.mWifiListener);
        }
        EmergencyStateInterface emergencyStateInterface = (EmergencyStateInterface) AgentFactory.getInstance().getAgent(EmergencyStateInterface.class, this.mSlotId);
        if (emergencyStateInterface != null) {
            emergencyStateInterface.addListener(this.mEmergencyStateListener);
        }
    }

    public void stop() {
        EmergencyStateInterface emergencyStateInterface = (EmergencyStateInterface) AgentFactory.getInstance().getAgent(EmergencyStateInterface.class, this.mSlotId);
        if (emergencyStateInterface != null) {
            emergencyStateInterface.removeListener(this.mEmergencyStateListener);
        }
        WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
        if (wifiInterface != null) {
            wifiInterface.removeListener(this.mWifiListener);
        }
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
        IApn apnControl = iDcApn != null ? iDcApn.getApnControl(EApnType.IMS.getType()) : null;
        if (apnControl != null) {
            apnControl.removeListener(this);
        }
        IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
        if (iDcNetWatcher != null) {
            iDcNetWatcher.removeListener(this);
        }
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            locationInterface.removeListener(this.mLocationListener);
        }
        if (this.mNotifier != null) {
            PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mSlotId);
            if (phoneStateInterface != null) {
                phoneStateInterface.removeNotifier(this.mNotifier);
            }
            this.mNotifier.setListener(null);
            this.mNotifier = null;
        }
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.removeListener(this);
            simInterface.removeIsimListener(this);
        }
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void addListener(IAosRegistrationListener iAosRegistrationListener) {
        Objects.requireNonNull(iAosRegistrationListener, "listener must not be null");
        this.mAosRegistrationListeners.add(iAosRegistrationListener);
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void removeListener(IAosRegistrationListener iAosRegistrationListener) {
        Objects.requireNonNull(iAosRegistrationListener, "listener must not be null");
        this.mAosRegistrationListeners.remove(iAosRegistrationListener);
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void updateSipDelegateRegistration() {
        this.mLocalLog.log("J2N_REQUEST_REGISTRATION");
        sendRequest(1071);
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void triggerSipDelegateDeregistration() {
        this.mLocalLog.log("J2N_REQUEST_DEREGISTRATION");
        sendRequest(1072);
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void triggerFullNetworkRegistration(int i, String str) {
        if (i < 100 || i > 699) {
            IntProgression$$ExternalSyntheticBUOutline0.m("Invalid sipCode. Must be between 100 and 699.");
            return;
        }
        if (str == null) {
            str = "";
        }
        this.mLocalLog.log("J2N_REQUEST_FULL_REGISTRATION: code=" + i + " reason=" + str);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1073);
        parcelObtain.writeInt(i);
        parcelObtain.writeString(str);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void changeCapabilities(IAosRegistration.CapabilityPairs capabilityPairs) {
        Objects.requireNonNull(capabilityPairs, "listener must not be null");
        IAosRegistration.CapabilityPairs capabilityPairs2 = this.mCapabilityPairs;
        if (capabilityPairs2 == null || !capabilityPairs2.equals(capabilityPairs)) {
            this.mCapabilityPairs = capabilityPairs;
            notifyCapabilitiesChanged();
        }
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public void controlRegistration(IAosRegistration.RequestType requestType, IAosRegistration.Pcscf pcscf, IAosRegistration.Cause cause) {
        this.mLocalLog.log("J2N_REQUEST_CONTROL_REGISTRATION: requestType=" + requestType + " pcscfOrder=" + pcscf + " cause=" + cause);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1075);
        parcelObtain.writeInt(requestType.getValue());
        parcelObtain.writeInt(pcscf.getValue());
        parcelObtain.writeInt(cause.getValue());
        sendRequest(parcelObtain);
    }

    public IAosRegistrationListener.NetworkType getRegisteredNetworkType() {
        return this.mRegisteredNetworkType;
    }

    @Override // com.android.imsstack.enabler.aos.IAosRegistration
    public IAosRegistrationListener.RegistrationState getRegistrationState() {
        return this.mRegState;
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyMobileDataSetting(boolean z) {
        this.mLocalLog.log("J2N_NOTIFY_MOBILE_DATA_SETTING: isOn=" + z);
        sendRequest(1093, z);
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyServiceSetting(IAosInfo.ServiceSetting serviceSetting, int i) {
        this.mLocalLog.log("J2N_NOTIFY_SERVICE_SETTING: state=" + serviceSetting + " serviceBits=" + i);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1095);
        parcelObtain.writeInt(serviceSetting.getValue());
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
    }

    public void notifyAosStart() {
        this.mLocalLog.log("J2N_NOTIFY_AOS_START");
        sendRequest(1100);
    }

    public void notifyIsimState(int i) {
        this.mLocalLog.log("J2N_NOTIFY_ISIM_STATE: state=" + Sim.isimStateToString(i));
        sendRequest(1102, i);
    }

    public void notifyPhoneNumberState(boolean z, IAosInfo.PhoneNumberState phoneNumberState) {
        this.mLocalLog.log("J2N_NOTIFY_PHONE_NUMBER_STATE: isRefresh=" + z + " state=" + phoneNumberState);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1106);
        parcelObtain.writeInt(z ? 1 : 0);
        parcelObtain.writeInt(phoneNumberState.getValue());
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyPowerOff() {
        this.mLocalLog.log("J2N_NOTIFY_POWER_OFF");
        sendRequest(1108);
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyCarrierSignalPcoValueChanged(final Intent intent) {
        Objects.requireNonNull(intent, "intent must not be null");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyCarrierSignalPcoValueChanged$0(intent);
            }
        });
    }

    public void notifyEmergencyCallbackModeChanged(IAosInfo.EmergencyCallbackModeType emergencyCallbackModeType, EmergencyStateInterface.EmergencyCallbackModeState emergencyCallbackModeState, long j) {
        this.mLocalLog.log("J2N_NOTIFY_EMERGENCY_CALLBACK_MODE_CHANGED: type=" + emergencyCallbackModeType + " state=" + emergencyCallbackModeState + " duration=" + j);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1111);
        parcelObtain.writeInt(emergencyCallbackModeType.getValue());
        parcelObtain.writeInt(emergencyCallbackModeState.getValue());
        parcelObtain.writeLong(j);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyNasSecurityAlgorithmChanged(boolean z) {
        ImsLog.d(this.mSlotId, "AosService: notifyNasSecurityAlgorithmChanged - null=" + z);
        this.mLocalLog.log("J2N_NOTIFY_NAS_ALGORITHM_CHANGED: isNullAlgo=" + z);
        sendRequest(1115, z);
    }

    @Override // com.android.imsstack.enabler.aos.IAosInfo
    public void notifyAllowedNetworkTypesChanged(long j) {
        ImsLog.d(this.mSlotId, "AosService: notifyAllowedNetworkTypesChanged - network types=" + j);
        this.mLocalLog.log("J2N_NOTIFY_ALLOWED_NETWORK_TYPES_CHANGED: networkTypesBitMask=" + j);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1116);
        parcelObtain.writeLong(j);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.core.agents.Sim.Listener
    public void onSimStateChanged() {
        ImsLog.d(this.mSlotId, "AosService: onSimStateChanged");
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            if (simInterface.isSimLoaded()) {
                notifyPhoneNumberState(false, IAosInfo.PhoneNumberState.SIM_LOADED);
            }
            notifySimStateChanged(simInterface.getSimState());
        }
    }

    public void notifyEmergencyModeChanged(int i, boolean z) {
        ImsLog.d(this.mSlotId, "AosService: notifyEmergencyModeChanged - type=" + i + ", entered=" + z);
        this.mLocalLog.log("J2N_NOTIFY_EMERGENCY_MODE_CHANGED: type=" + i + ", entered=" + z);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1119);
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(z ? 1 : 0);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.core.agents.Sim.IsimListener
    public void onIsimStateChanged() {
        ImsLog.d(this.mSlotId, "AosService: onIsimStateChanged");
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            notifyIsimState(simInterface.getIsimState());
            return;
        }
        ImsLog.e(this.mSlotId, "SimInterface is null for slot: " + this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
    public void onPreciseCallStateChanged(PreciseCallState preciseCallState) {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if ((telephonyInterface != null ? telephonyInterface.getCsCallState() : 0) == 0) {
            if (this.mPreciseCallState != 0) {
                this.mPreciseCallState = 0;
                this.mLocalLog.log("J2N_NOTIFY_PRECISE_CALL_STATE: PreciseCallState=" + this.mPreciseCallState);
                sendRequest(1109, this.mPreciseCallState);
                return;
            }
            return;
        }
        int foregroundCallState = preciseCallState.getForegroundCallState();
        int backgroundCallState = preciseCallState.getBackgroundCallState();
        ImsLog.i(this.mSlotId, "ForegroundCallState = " + foregroundCallState + ", BackgroundCallState = " + backgroundCallState);
        if (backgroundCallState == 2 || backgroundCallState == 1) {
            this.mPreciseCallState = backgroundCallState;
            this.mLocalLog.log("J2N_NOTIFY_PRECISE_CALL_STATE: PreciseCallState=" + this.mPreciseCallState);
            sendRequest(1109, this.mPreciseCallState);
            return;
        }
        if (this.mPreciseCallState != foregroundCallState) {
            this.mPreciseCallState = foregroundCallState;
            this.mLocalLog.log("J2N_NOTIFY_PRECISE_CALL_STATE: PreciseCallState=" + this.mPreciseCallState);
            sendRequest(1109, this.mPreciseCallState);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
    public void onNetworkOperatorChanged(String str) {
        ImsLog.d(this.mSlotId, "AosService: onNetworkOperatorChanged");
        this.mLocalLog.log("J2N_NOTIFY_PLMN_CHANGED: networkOperator=" + str);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1107);
        parcelObtain.writeString(str);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
    public void onAirplaneModeChanged(boolean z) {
        ImsLog.d(this.mSlotId, "AosService: onAirplaneModeChanged");
        this.mLocalLog.log("J2N_NOTIFY_AIRPLANE_SETTING: airplaneMode=" + z);
        sendRequest(1091, z);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
    public void onVopsStateChanged(int i, String str) {
        ImsLog.d(this.mSlotId, "AosService: onVopsStateChanged");
        this.mLocalLog.log("J2N_NOTIFY_VOPS_STATE_CHANGED: state=" + i + " plmn=" + str);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1114);
        parcelObtain.writeInt(i);
        parcelObtain.writeString(str);
        sendRequest(parcelObtain);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
    public void onNetworkRegistrationStateChanged(int i) {
        ImsLog.d(this.mSlotId, "AosService : onNetworkRegistrationStateChanged");
        boolean z = i == 6;
        if (this.mIsEmergencyAttached != z) {
            this.mIsEmergencyAttached = z;
            this.mLocalLog.log("J2N_NOTIFY_EMERGENCY_REGISTRATION_STATE_CHANGED: IsEmergencyAttached=" + this.mIsEmergencyAttached);
            sendRequest(1117, this.mIsEmergencyAttached);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn.Listener
    public void onHandoverStateChanged(int i, final int i2, int i3) {
        ImsLog.d(this.mSlotId, "AosService: onHandoverStateChanged");
        if (i == 13) {
            if (i3 == 16385 && isIkeAuthFailureNotificationRequired()) {
                this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHandoverStateChanged$1(i2);
                    }
                });
            }
            int i4 = i2 == 18 ? 0 : 1;
            this.mLocalLog.log("J2N_NOTIFY_IPCAN_HANDOVER_FAILURE: targetNetwork=" + i4 + " failCause=" + DataFailCause.toString(i3));
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1101);
            parcelObtain.writeInt(i4);
            parcelObtain.writeInt(i3);
            sendRequest(parcelObtain);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onHandoverStateChanged$1(int i) {
        lambda$updateTechnologyChangeFailed$10(0, getRegistrationNetworkType(i), IAosRegistrationListener.ReasonCode.DATA_EPDG_TUNNEL_IKEV2_AUTH_FAILURE);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn.Listener
    public void onCrossSimStatusChanged(boolean z, boolean z2) {
        if (this.mIsConnectedOverCrossSim == z) {
            return;
        }
        ImsLog.d(this.mSlotId, "AosService: onCrossSimStatusChanged - isCrossSimUsed=" + z + ", isNetworkTypeIwlan=" + z2 + ", currentStatus=" + this.mIsConnectedOverCrossSim);
        this.mIsConnectedOverCrossSim = z;
        notifyCrossSimStatus();
        if (z2) {
            IAosRegistrationListener.NetworkType networkType = this.mRegisteredNetworkType;
            IAosRegistrationListener.NetworkType networkType2 = IAosRegistrationListener.NetworkType.CROSS_SIM;
            if (networkType == networkType2 && !this.mIsConnectedOverCrossSim) {
                updateRegisteredNetworkType(IAosRegistrationListener.NetworkType.IWLAN);
            } else if (networkType == IAosRegistrationListener.NetworkType.IWLAN && this.mIsConnectedOverCrossSim) {
                updateRegisteredNetworkType(networkType2);
            }
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn.Listener
    public void onPreciseDataConnectionStateChanged(int i, int i2, final int i3, final int i4) {
        if (i != EApnType.IMS.getType()) {
            return;
        }
        ImsLog.d(this.mSlotId, "AosService: onPreciseDataConnectionStateChanged");
        if (i2 == 0) {
            if (i3 == 16385 && isIkeAuthFailureNotificationRequired()) {
                this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onPreciseDataConnectionStateChanged$2(i4, i3);
                    }
                });
            }
            updateDataFailureReason(i3);
            return;
        }
        if (i2 == 1) {
            controlRegistration(IAosRegistration.RequestType.START_IMS_EST_TIMER, IAosRegistration.Pcscf.CURRENT, IAosRegistration.Cause.DATA_CONNECTING);
        } else if (i2 == 4 && getRegisteredNetworkType() != IAosRegistrationListener.NetworkType.NONE) {
            updateDataFailureReason(i3);
            controlRegistration(IAosRegistration.RequestType.STOP, IAosRegistration.Pcscf.CURRENT, IAosRegistration.Cause.DATA);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onPreciseDataConnectionStateChanged$2(int i, int i2) {
        lambda$updateDeregistered$8(getRegistrationNetworkType(i), IAosRegistrationListener.ReasonCode.DATA_EPDG_TUNNEL_IKEV2_AUTH_FAILURE, i2);
    }

    private boolean isImsEnabled() {
        return ImsServiceRegistry.getInstance(this.mSlotId).isImsEnabled();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendRequest(int i, boolean z) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(z ? 1 : 0);
        sendRequest(parcelObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendRequest(int i, int i2) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(i2);
        sendRequest(parcelObtain);
    }

    private void sendRequest(int i) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
    }

    private void sendRequest(Parcel parcel) {
        if (this.mNativeObject == 0) {
            parcel.recycle();
            return;
        }
        byte[] bArrMarshall = parcel.marshall();
        parcel.recycle();
        JniImsProxy.sendData(this.mNativeObject, bArrMarshall);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCapabilitiesChanged() {
        IAosRegistration.CapabilityPairs capabilityPairs = this.mCapabilityPairs;
        if (capabilityPairs == null) {
            return;
        }
        ImsLog.d(this.mSlotId, capabilityPairs.toString());
        this.mLocalLog.log("J2N_REQUEST_CAPABILITIES_CHANGED: CapabilityPairs=" + this.mCapabilityPairs);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1074);
        parcelObtain.writeInt(this.mCapabilityPairs.getCapabilities().size());
        for (Map.Entry entry : this.mCapabilityPairs.getCapabilities().entrySet()) {
            parcelObtain.writeInt(((IAosRegistrationListener.NetworkType) entry.getKey()).getValue());
            parcelObtain.writeInt(((Integer) entry.getValue()).intValue());
        }
        sendRequest(parcelObtain);
        notifyCapabilitiesUpdated(this.mCapabilityPairs);
    }

    private void updateDataFailureReason(int i) {
        this.mLocalLog.log("J2N_UPDATE_DATA_FAILURE_REASON: reason=" + DataFailCause.toString(i));
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1076);
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleCarrierSignalPcoValueChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$notifyCarrierSignalPcoValueChanged$0(Intent intent) {
        if ("ims".equals(ApnSetting.getApnTypeString(intent.getIntExtra("android.telephony.extra.APN_TYPE", -1))) && 65280 == intent.getIntExtra("android.telephony.extra.PCO_ID", 0)) {
            int pcoValue = getPcoValue(intent.getByteArrayExtra("android.telephony.extra.PCO_VALUE"));
            this.mLocalLog.log("J2N_NOTIFY_CARRIER_SIGNAL_PCO_VALUE_CHANGED: pcoValue=" + pcoValue);
            sendRequest(1110, pcoValue);
        }
    }

    private int getPcoValue(byte[] bArr) {
        byte b = 0;
        if (bArr == null) {
            return 0;
        }
        int length = bArr.length;
        if (length == 1) {
            b = bArr[0];
        } else if (length == 4) {
            b = bArr[3];
        } else {
            ImsLog.d(this.mSlotId, "Invalid PCO values length : " + bArr.length);
        }
        ImsLog.d(this.mSlotId, "Returns PCO value : " + ((int) b));
        return b;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyImsServiceChanged() {
        controlRegistration(isImsEnabled() ? IAosRegistration.RequestType.START : IAosRegistration.RequestType.STOP, IAosRegistration.Pcscf.CURRENT, IAosRegistration.Cause.IMS_SERVICE);
    }

    private void notifyCrossSimStatus() {
        this.mLocalLog.log("J2N_NOTIFY_CROSS_SIM_STATUS: IsConnectedOverCrossSim=" + this.mIsConnectedOverCrossSim);
        sendRequest(1112, (this.mIsConnectedOverCrossSim ? IAosInfo.CrossSimStatus.DATA_CONNECTED : IAosInfo.CrossSimStatus.DATA_DISCONNECTED).getValue());
    }

    private void notifySimStateChanged(int i) {
        this.mLocalLog.log("J2N_NOTIFY_SIM_STATE_CHANGED: simState=" + i);
        sendRequest(1118, i);
    }

    private void updateRegisteredNetworkType(IAosRegistrationListener.NetworkType networkType) {
        ImsLog.d(this.mSlotId, "updateRegisteredNetworkType :: networkType(" + networkType + ")");
        this.mRegisteredNetworkType = networkType;
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegistered(0, this.mRegisteredNetworkType, this.mFeatureTagBits, this.mFeatureTags);
        }
    }

    private IAosRegistrationListener.NetworkType adjustedNetworkType(IAosRegistrationListener.NetworkType networkType, int i, Set set) {
        this.mFeatureTagBits = i;
        this.mFeatureTags.clear();
        this.mFeatureTags.addAll(set);
        if (this.mIsConnectedOverCrossSim) {
            if (networkType == IAosRegistrationListener.NetworkType.IWLAN) {
                return IAosRegistrationListener.NetworkType.CROSS_SIM;
            }
            ImsLog.d(this.mSlotId, "Even though it connected over CrossSim, networkType is not IWLAN");
        }
        return networkType;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onRegistered, reason: merged with bridge method [inline-methods] */
    public void lambda$updateRegistered$4(IAosRegistrationListener.NetworkType networkType, int i, Set set) {
        this.mRegState = IAosRegistrationListener.RegistrationState.REGISTERED;
        this.mRegisteredNetworkType = adjustedNetworkType(networkType, i, set);
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegistered(0, this.mRegisteredNetworkType, i, set);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onRegisteredForEmergency, reason: merged with bridge method [inline-methods] */
    public void lambda$updateRegistered$3(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegistered(i, networkType, i2, set);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onRegistering, reason: merged with bridge method [inline-methods] */
    public void lambda$updateRegistering$6(IAosRegistrationListener.NetworkType networkType, int i, Set set) {
        IAosRegistrationListener.NetworkType networkTypeAdjustedNetworkType = adjustedNetworkType(networkType, i, set);
        this.mRegState = IAosRegistrationListener.RegistrationState.REGISTERING;
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegistering(0, networkTypeAdjustedNetworkType, i, set);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onRegisteringForEmergency, reason: merged with bridge method [inline-methods] */
    public void lambda$updateRegistering$5(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegistering(i, networkType, i2, set);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onDeregistered, reason: merged with bridge method [inline-methods] */
    public void lambda$updateDeregistered$8(IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, int i) {
        IDcNetWatcher iDcNetWatcher;
        IAosRegistrationListener.RegistrationState registrationState = this.mRegState;
        IAosRegistrationListener.RegistrationState registrationState2 = IAosRegistrationListener.RegistrationState.DEREGISTERED;
        if (registrationState == registrationState2 && reasonCode == IAosRegistrationListener.ReasonCode.UNSPECIFIED) {
            return;
        }
        this.mRegState = registrationState2;
        IAosRegistrationListener.NetworkType networkType2 = IAosRegistrationListener.NetworkType.NONE;
        this.mRegisteredNetworkType = networkType2;
        this.mFeatureTagBits = 0;
        this.mFeatureTags.clear();
        if (networkType == networkType2 && ((reasonCode == IAosRegistrationListener.ReasonCode.PLMN_BLOCK || reasonCode == IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT || reasonCode == IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_VOPS_NOT_SUPPORTED || reasonCode == IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_SSAC_BARRED) && (iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId)) != null)) {
            networkType = getRegistrationNetworkType(iDcNetWatcher.getNetworkType());
            ImsLog.d(this.mSlotId, "update actual networkType : " + networkType);
        }
        IAosRegistrationListener.NetworkType networkType3 = networkType;
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyDeregistered(0, networkType3, reasonCode, getErrorMessage(reasonCode), i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onDeregisteredForEmergency, reason: merged with bridge method [inline-methods] */
    public void lambda$updateDeregistered$7(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, int i2) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyDeregistered(i, networkType, reasonCode, getErrorMessage(reasonCode), i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onDeregistering, reason: merged with bridge method [inline-methods] */
    public void lambda$updateDeregistering$9(int i) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyDeregistering(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onTechnologyChangeFailed, reason: merged with bridge method [inline-methods] */
    public void lambda$updateTechnologyChangeFailed$10(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyTechnologyChangeFailed(i, networkType, reasonCode, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onAssociatedUriChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$updateAssociatedUriChanged$11(Uri[] uriArr) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyAssociatedUriChanged(uriArr);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onCapabilitiesUpdateFailed, reason: merged with bridge method [inline-methods] */
    public void lambda$updateCapabilitiesUpdateFailed$12(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyCapabilitiesUpdateFailed(i, networkType, i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onCapabilitiesUpdated, reason: merged with bridge method [inline-methods] */
    public void lambda$notifyCapabilitiesUpdated$13(IAosRegistration.CapabilityPairs capabilityPairs) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyCapabilitiesUpdated(capabilityPairs);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onRegEventStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$notifyRegEventStateChanged$15(int i, Set set) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyRegEventStateChanged(i, set);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onAosIsimStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$notifyAosIsimStateChanged$14(int i) {
        Iterator it = this.mAosInfoListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onImsFeatureChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$updateImsFeatureChanged$16(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        Iterator it = this.mAosRegistrationListeners.iterator();
        while (it.hasNext()) {
            ((IAosRegistrationListener) it.next()).notifyImsFeatureChanged(i, networkType, i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRegistered(final int i, final IAosRegistrationListener.NetworkType networkType, final int i2, final Set set) {
        ImsLog.d(this.mSlotId, "updateRegistered :: regType(" + i + "), networkType(" + networkType + "), featureTagBits (" + i2 + "), featureTags : " + set);
        if (i == 1 || i == 2) {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateRegistered$3(i, networkType, i2, set);
                }
            });
        } else {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateRegistered$4(networkType, i2, set);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRegistering(final int i, final IAosRegistrationListener.NetworkType networkType, final int i2, final Set set) {
        ImsLog.d(this.mSlotId, "updateRegistering :: regType(" + i + "), networkType(" + networkType + "), featureTagBits (" + i2 + "), featureTags : " + set);
        if (i == 1 || i == 2) {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateRegistering$5(i, networkType, i2, set);
                }
            });
        } else {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateRegistering$6(networkType, i2, set);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeregistered(final int i, final IAosRegistrationListener.NetworkType networkType, final IAosRegistrationListener.ReasonCode reasonCode, final int i2) {
        ImsLog.d(this.mSlotId, "updateDeregistered :: regType(" + i + "), networkType(" + networkType + "), reason(" + reasonCode + "), dataFailCause(" + i2 + ")");
        if (i == 1 || i == 2) {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateDeregistered$7(i, networkType, reasonCode, i2);
                }
            });
        } else {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateDeregistered$8(networkType, reasonCode, i2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeregistering(final int i) {
        ImsLog.d(this.mSlotId, "updateDeregistering");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateDeregistering$9(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTechnologyChangeFailed(final int i, final IAosRegistrationListener.NetworkType networkType, final IAosRegistrationListener.ReasonCode reasonCode) {
        ImsLog.d(this.mSlotId, "updateTechnologyChangeFailed :: regType(" + i + "), networkType(" + networkType + "), reason(" + reasonCode + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateTechnologyChangeFailed$10(i, networkType, reasonCode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAssociatedUriChanged(final Uri[] uriArr) {
        ImsLog.d(this.mSlotId, "updateAssociatedUriChanged :: URIs : " + ImsLog.hiddenString(Arrays.toString(uriArr)));
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateAssociatedUriChanged$11(uriArr);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCapabilitiesUpdateFailed(final int i, final IAosRegistrationListener.NetworkType networkType, final int i2) {
        ImsLog.d(this.mSlotId, "updateCapabilitiesUpdateFailed :: capabilities(" + i + "), networkType(" + networkType + "), reason(" + i2 + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateCapabilitiesUpdateFailed$12(i, networkType, i2);
            }
        });
    }

    private void notifyCapabilitiesUpdated(final IAosRegistration.CapabilityPairs capabilityPairs) {
        ImsLog.d(this.mSlotId, "notifyCapabilitiesUpdated :: pairs(" + capabilityPairs + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyCapabilitiesUpdated$13(capabilityPairs);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAosIsimStateChanged(final int i) {
        ImsLog.d(this.mSlotId, "notifyAosIsimStateChanged :: state(" + i + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyAosIsimStateChanged$14(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyRegEventStateChanged(final int i, final Set set) {
        ImsLog.d(this.mSlotId, "notifyRegEventStateChanged :: statusCode(" + i + "), IMPU: " + ImsLog.hiddenString(String.valueOf(set)));
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyRegEventStateChanged$15(i, set);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateImsFeatureChanged(final int i, final IAosRegistrationListener.NetworkType networkType, final int i2) {
        ImsLog.d(this.mSlotId, "updateImsFeatureChanged :: regType(" + i + "), networkType(" + networkType + "), featureTagBits (" + i2 + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateImsFeatureChanged$16(i, networkType, i2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordTrace(int i, String str) {
        int iOf = IAosRegistrationListener.RegistrationType.of(i);
        if (iOf == 0) {
            this.mNormalTraceLog.log(str);
        } else {
            if (iOf != 1) {
                return;
            }
            this.mEmergencyTraceLog.log(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestWifiService(final int i) {
        ImsLog.d(this.mSlotId, "RequestWifiService :: command(" + i + ")");
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.aos.service.AosService$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$requestWifiService$17(i);
            }
        });
    }

    private String getErrorMessage(IAosRegistrationListener.ReasonCode reasonCode) {
        String strConvertReasonToKey = convertReasonToKey(reasonCode);
        if (strConvertReasonToKey == null) {
            return null;
        }
        return getStringFromBundle("imswfc.wfc_err_message_bundle", strConvertReasonToKey);
    }

    private boolean isIkeAuthFailureNotificationRequired() {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        CarrierConfig carrierConfig = configInterface == null ? null : configInterface.getCarrierConfig();
        if (carrierConfig == null) {
            return false;
        }
        return carrierConfig.getBoolean("imswfc.notify_ike_auth_failure_for_wfc_activation_bool");
    }

    private static IAosRegistrationListener.NetworkType getRegistrationNetworkType(int i) {
        if (i != 3) {
            if (i == 13) {
                return IAosRegistrationListener.NetworkType.LTE;
            }
            if (i != 15) {
                if (i == 20) {
                    return IAosRegistrationListener.NetworkType.NR;
                }
                if (i != 17) {
                    if (i == 18) {
                        return IAosRegistrationListener.NetworkType.IWLAN;
                    }
                    switch (i) {
                        case 8:
                        case 9:
                        case 10:
                            break;
                        default:
                            return IAosRegistrationListener.NetworkType.NONE;
                    }
                }
            }
        }
        return IAosRegistrationListener.NetworkType.UTRAN;
    }

    /* JADX INFO: renamed from: com.android.imsstack.enabler.aos.service.AosService$4, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode;

        static {
            int[] iArr = new int[IAosRegistrationListener.ReasonCode.values().length];
            $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode = iArr;
            try {
                iArr[IAosRegistrationListener.ReasonCode.WFC_REG_RESP_403.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.WFC_REG_RESP_403_NOT_SUPPORTED_COUNTRY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.WFC_REG_RESP_500.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.WFC_REG_RESP_OTHER_FAILURES.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.WFC_SUB_RESP_403.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.WFC_SUB_NOTIFY_TERMINATED.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    private static String convertReasonToKey(IAosRegistrationListener.ReasonCode reasonCode) {
        switch (AnonymousClass4.$SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[reasonCode.ordinal()]) {
            case 1:
                return "imswfc.wfc_err_reg_403_string";
            case 2:
                return "imswfc.wfc_err_not_supported_country_string";
            case 3:
                return "imswfc.wfc_err_reg_500_string";
            case 4:
                return "imswfc.wfc_err_other_failures_string";
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return "imswfc.wfc_err_sub_403_string";
            case 6:
                return "imswfc.wfc_err_notify_terminated_string";
            default:
                return null;
        }
    }

    private String getStringFromBundle(String str, String str2) {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        CarrierConfig carrierConfig = configInterface == null ? null : configInterface.getCarrierConfig();
        PersistableBundle bundle = carrierConfig == null ? null : carrierConfig.getBundle(str);
        if (bundle == null) {
            return null;
        }
        return bundle.getString(str2, null);
    }

    final class NativeStateListener implements NativeStateInterface.Listener {
        private NativeStateListener() {
        }

        @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
        public void onNativeServiceReady() {
            String str;
            ImsLog.d(AosService.this.mSlotId, "NativeState: service ready.");
            AosService.this.notifyCapabilitiesChanged();
            AosService.this.notifyImsServiceChanged();
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, AosService.this.mSlotId);
            if (simInterface != null) {
                boolean zIsSimLoaded = simInterface.isSimLoaded();
                if (zIsSimLoaded) {
                    AosService.this.notifyPhoneNumberState(false, IAosInfo.PhoneNumberState.SIM_LOADED);
                }
                int isimState = simInterface.getIsimState();
                str = "SimLoaded=" + zIsSimLoaded + " IsimState=" + Sim.isimStateToString(isimState);
                AosService.this.notifyIsimState(isimState);
            } else {
                ImsLog.e(AosService.this.mSlotId, "SimInterface is null for slot: " + AosService.this.mSlotId);
                str = "Sim Interface is null";
            }
            AosService.this.notifyAosStart();
            AosService.this.mLocalLog.log("NativeService Ready:".concat(str));
        }
    }

    ImsServiceRegistryListener getServiceRegistryListener() {
        return this.mServiceRegistryListener;
    }

    class ImsServiceRegistryListener implements ImsServiceRegistry.Listener {
        private ImsServiceRegistryListener() {
        }

        @Override // com.android.imsstack.internal.imsservice.ImsServiceRegistry.Listener
        public void onImsOnOffChanged() {
            AosService.this.notifyImsServiceChanged();
        }
    }

    JniImsListenerProxy getJniImsListenerProxy() {
        return this.mJniImsListenerProxy;
    }

    class JniImsListenerProxy implements JniImsListener {
        private JniImsListenerProxy() {
        }

        @Override // com.android.imsstack.jni.JniImsListener
        public void onMessage(Parcel parcel) {
            int i = parcel.readInt();
            ImsLog.i("ListenerProxy.onMessage() :: message=" + i);
            AosService aosService = AosService.this;
            if (aosService.mHandler == null) {
                ImsLog.w("ListenerProxy.onMessage() :: handler is null");
                return;
            }
            if (i == 1191) {
                int i2 = parcel.readInt();
                AosService.this.mLocalLog.log("N2J_NOTIFY_AOS_ISIM_STATE: state=" + IAosInfoListener$IsimState.toString(i2));
                AosService.this.notifyAosIsimStateChanged(i2);
                return;
            }
            if (i != 1192) {
                int i3 = 0;
                switch (i) {
                    case 1171:
                        int i4 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        int i5 = parcel.readInt();
                        ArraySet arraySet = new ArraySet();
                        int i6 = parcel.readInt();
                        while (i3 < i6) {
                            arraySet.add(parcel.readString());
                            i3++;
                        }
                        AosService.this.mLocalLog.log("N2J_NOTIFY_REGISTERED: type=" + IAosRegistrationListener.RegistrationType.toString(i4) + " net=" + networkTypeOf + " bits=" + IAosRegistrationListener.FeatureTagMask.toString(i5) + " tags=" + arraySet);
                        AosService.this.updateRegistered(i4, networkTypeOf, i5, arraySet);
                        break;
                    case 1172:
                        int i7 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf2 = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        int i8 = parcel.readInt();
                        ArraySet arraySet2 = new ArraySet();
                        int i9 = parcel.readInt();
                        while (i3 < i9) {
                            arraySet2.add(parcel.readString());
                            i3++;
                        }
                        AosService.this.mLocalLog.log("N2J_NOTIFY_REGISTERING: type=" + IAosRegistrationListener.RegistrationType.toString(i7) + " net=" + networkTypeOf2 + " bits=" + IAosRegistrationListener.FeatureTagMask.toString(i8) + " tags=" + arraySet2);
                        AosService.this.updateRegistering(i7, networkTypeOf2, i8, arraySet2);
                        break;
                    case 1173:
                        int i10 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf3 = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        IAosRegistrationListener.ReasonCode reasonCodeOf = IAosRegistrationListener.ReasonCode.of(parcel.readInt());
                        int i11 = parcel.readInt();
                        AosService.this.mLocalLog.log("N2J_NOTIFY_DEREGISTERED: type=" + IAosRegistrationListener.RegistrationType.toString(i10) + " net=" + networkTypeOf3 + " reason=" + reasonCodeOf + " dataFailCause=" + DataFailCause.toString(i11));
                        AosService.this.updateDeregistered(i10, networkTypeOf3, reasonCodeOf, i11);
                        break;
                    case 1174:
                        int i12 = parcel.readInt();
                        AosService.this.mLocalLog.log("N2J_NOTIFY_DEREGISTERING: type=" + IAosRegistrationListener.RegistrationType.toString(i12));
                        AosService.this.updateDeregistering(i12);
                        break;
                    case 1175:
                        int i13 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf4 = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        IAosRegistrationListener.ReasonCode reasonCodeOf2 = IAosRegistrationListener.ReasonCode.of(parcel.readInt());
                        AosService.this.mLocalLog.log("N2J_NOTIFY_TECHNOLOGY_CHANGE_FAILED: type=" + IAosRegistrationListener.RegistrationType.toString(i13) + " net=" + networkTypeOf4 + " reason=" + reasonCodeOf2);
                        AosService.this.updateTechnologyChangeFailed(i13, networkTypeOf4, reasonCodeOf2);
                        break;
                    case 1176:
                        int i14 = parcel.readInt();
                        if (i14 <= 0) {
                            ImsLog.d(AosService.this.mSlotId, "No URIs");
                            AosService.this.mLocalLog.log("N2J_NOTIFY_ASSOCIATED_URI_CHANGED: count=0 uris=null");
                            AosService.this.updateAssociatedUriChanged(null);
                        } else {
                            Uri[] uriArr = new Uri[i14];
                            while (i3 < i14) {
                                uriArr[i3] = Uri.parse(parcel.readString());
                                i3++;
                            }
                            AosService.this.mLocalLog.log("N2J_NOTIFY_ASSOCIATED_URI_CHANGED: count=" + i14);
                            AosService.this.updateAssociatedUriChanged(uriArr);
                        }
                        break;
                    case 1177:
                        int i15 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf5 = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        int i16 = parcel.readInt();
                        AosService.this.mLocalLog.log("N2J_NOTIFY_CAPABILITIES_UPDATE_FAILED: caps=" + IAosRegistrationListener.Capability.toString(i15) + " net=" + networkTypeOf5 + " reason=" + IAosRegistrationListener.CapabilityReason.toString(i16));
                        AosService.this.updateCapabilitiesUpdateFailed(i15, networkTypeOf5, i16);
                        break;
                    case 1178:
                        int i17 = parcel.readInt();
                        ArraySet arraySet3 = new ArraySet();
                        int i18 = parcel.readInt();
                        while (i3 < i18) {
                            arraySet3.add(Uri.parse(parcel.readString()));
                            i3++;
                        }
                        AosService.this.mLocalLog.log("N2J_NOTIFY_REG_EVENT_STATE: statusCode=" + i17 + " impusCount=" + arraySet3.size());
                        AosService.this.notifyRegEventStateChanged(i17, arraySet3);
                        break;
                    case 1179:
                        int i19 = parcel.readInt();
                        IAosRegistrationListener.NetworkType networkTypeOf6 = IAosRegistrationListener.NetworkType.of(parcel.readInt());
                        int i20 = parcel.readInt();
                        AosService.this.mLocalLog.log("N2J_NOTIFY_IMS_FEATURE_CHANGED: type=" + IAosRegistrationListener.RegistrationType.toString(i19) + " net=" + networkTypeOf6 + " bits=" + IAosRegistrationListener.FeatureTagMask.toString(i20));
                        AosService.this.updateImsFeatureChanged(i19, networkTypeOf6, i20);
                        break;
                    case 1180:
                        AosService.this.recordTrace(parcel.readInt(), parcel.readString());
                        break;
                    default:
                        aosService.mLocalLog.log("Message: Not handled (" + i + ")");
                        ImsLog.d("Not handled");
                        break;
                }
                return;
            }
            int i21 = parcel.readInt();
            AosService.this.mLocalLog.log("N2J_REQUEST_WIFI_SERVICE: command=" + i21);
            AosService.this.requestWifiService(i21);
        }
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("Service:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("state=" + this.mRegState + ", network=" + this.mRegisteredNetworkType + " CrossSim=" + this.mIsConnectedOverCrossSim);
        StringBuilder sb = new StringBuilder("FeatureTagBits=");
        sb.append(IAosRegistrationListener.FeatureTagMask.toString(this.mFeatureTagBits));
        sb.append(" FeatureTags=");
        sb.append(this.mFeatureTags);
        indentingPrintWriter.println(sb.toString());
        indentingPrintWriter.println("CapabilityPairs=" + this.mCapabilityPairs);
        indentingPrintWriter.println("Most recent logs:");
        indentingPrintWriter.increaseIndent();
        this.mLocalLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.println("Most recent Trace logs:");
        indentingPrintWriter.println("NORMAL:");
        indentingPrintWriter.increaseIndent();
        this.mNormalTraceLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.println("EMERGENCY:");
        indentingPrintWriter.increaseIndent();
        this.mEmergencyTraceLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.decreaseIndent();
    }
}
