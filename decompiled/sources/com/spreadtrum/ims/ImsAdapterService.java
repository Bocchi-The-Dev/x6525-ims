package com.spreadtrum.ims;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.LinkProperties;
import android.os.IBinder;
import android.os.Messenger;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionManager;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.aidl.IImsConfig;
import android.telephony.ims.aidl.IImsMmTelFeature;
import android.telephony.ims.aidl.IImsRcsFeature;
import android.telephony.ims.aidl.IImsRegistration;
import android.telephony.ims.aidl.IImsServiceController;
import android.telephony.ims.aidl.IImsServiceControllerListener;
import android.telephony.ims.aidl.ISipTransport;
import android.telephony.ims.stub.ImsFeatureConfiguration;
import android.util.Log;
import com.android.ims.internal.ContactId;
import com.android.ims.internal.GbaAuthResult;
import com.android.ims.internal.IImsDataCallListChangedCallback;
import com.android.ims.internal.IImsEmergencySupportListener;
import com.android.ims.internal.IImsEventListener;
import com.android.ims.internal.IImsFeatureStatusCallback;
import com.android.ims.internal.IImsRegisterListener;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.IImsUtEx;
import com.android.ims.internal.IImsUtListenerEx;
import com.android.ims.internal.IIwlanAttachActionListener;
import com.android.ims.internal.IIwlanMmsActionListener;
import com.android.ims.internal.IVoWiFiAttachCallback;
import com.android.ims.internal.IVoWiFiAvailabilityCallback;
import com.android.ims.internal.IWifiIPStateListener;
import com.android.ims.internal.ImsCallIdsInfor;
import com.android.ims.internal.ImsManagerEx;
import com.android.ims.internal.PhoneNumber;
import com.spreadtrum.ims.sip.SipTransportImpl;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsAdapterService extends Service {
    public static final long CAPABILITY_EMERGENCY_OVER_MMTEL = 1;
    public static final long CAPABILITY_MAX_INDEX;
    public static final long CAPABILITY_SIP_DELEGATE_CREATION = 2;
    private static final boolean DBG;
    private static final String TAG = ImsAdapterService.class.getSimpleName();
    private static final String UNISOC_IMS_SERVICE_COMMON_PERMISSION = "com.spreadtrum.ims.permisson.IMS_COMMON";
    private ImsAdapter mImsAdapter = null;
    protected final IBinder mImsServiceController = new IImsServiceController.Stub() { // from class: com.spreadtrum.ims.ImsAdapterService.1
        public void setListener(IImsServiceControllerListener l) {
            ImsAdapterService.this.mImsAdapter.setListener(l);
        }

        public IImsMmTelFeature createMmTelFeature(int slotId, int subId) {
            return ImsAdapterService.this.mImsAdapter.createMmTelFeature(slotId, subId);
        }

        public IImsMmTelFeature createEmergencyOnlyMmTelFeature(int slotId) {
            return ImsAdapterService.this.mImsAdapter.createEmergencyOnlyMmTelFeature(slotId);
        }

        public IImsRcsFeature createRcsFeature(int slotId, int subId) {
            return ImsAdapterService.this.mImsAdapter.createRcsFeature(slotId, subId);
        }

        public void addFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
            ImsAdapterService.this.mImsAdapter.addImsFeatureStatusCallback(slotId, featureType, c);
        }

        public void removeFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
            ImsAdapterService.this.mImsAdapter.removeImsFeatureStatusCallback(slotId, featureType, c);
        }

        public ImsFeatureConfiguration querySupportedImsFeatures() {
            return ImsAdapterService.this.mImsAdapter.querySupportedImsFeatures();
        }

        public void notifyImsServiceReadyForFeatureCreation() {
        }

        public void removeImsFeature(int slotId, int featureType, boolean changeSubId) {
            ImsAdapterService.this.mImsAdapter.removeImsFeature(slotId, featureType, changeSubId);
        }

        public IImsConfig getConfig(int slotId, int subId) throws RemoteException {
            ImsConfigImpl c = ImsAdapterService.this.mImsAdapter.getImsConfig(slotId);
            if (c != null) {
                return c.getIImsConfig();
            }
            return null;
        }

        public IImsRegistration getRegistration(int slotId, int subId) throws RemoteException {
            ImsRegistrationImpl r = ImsAdapterService.this.mImsAdapter.getRegistration(slotId);
            if (r != null) {
                return r.getBinder();
            }
            return null;
        }

        public ISipTransport getSipTransport(int slotId) throws RemoteException {
            SipTransportImpl r = ImsAdapterService.this.mImsAdapter.getSipTransport(slotId);
            if (r != null) {
                return r.getBinder();
            }
            return null;
        }

        public void enableIms(int slotId, int subId) throws RemoteException {
            ImsAdapterService.this.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "turnOnIms");
            ImsAdapterService.this.mImsAdapter.enableIms(slotId, subId);
        }

        public void disableIms(int slotId, int subId) throws RemoteException {
            ImsAdapterService.this.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "turnOffIms");
            ImsAdapterService.this.mImsAdapter.disableIms(slotId, subId);
        }

        public long getImsServiceCapabilities() {
            long caps = ImsAdapterService.this.mImsAdapter.getImsServiceCapabilities();
            long sanitizedCaps = ImsAdapterService.sanitizeCapabilities(caps);
            if (caps != sanitizedCaps) {
                ImsAdapterService.logi("removing invalid bits from field: 0x" + Long.toHexString(caps ^ sanitizedCaps));
            }
            return sanitizedCaps;
        }

        public void resetIms(int slotId, int subId) throws RemoteException {
            ImsAdapterService.this.enforceCallingOrSelfPermission("android.permission.MODIFY_PHONE_STATE", "resetIms");
            ImsAdapterService.this.mImsAdapter.resetIms(slotId, subId);
        }
    };
    private final IImsServiceEx.Stub mImsServiceExBinder = new IImsServiceEx.Stub() { // from class: com.spreadtrum.ims.ImsAdapterService.2
        @Override // com.android.ims.internal.IImsServiceEx.Stub, android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            int check = ImsAdapterService.this.checkCallingOrSelfPermission("com.spreadtrum.ims.permisson.IMS_COMMON");
            if (check == -1) {
                Log.e(ImsAdapterService.TAG, "IImsServiceEx-> permission denied !");
                return false;
            }
            return super.onTransact(code, data, reply, flags);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCurrentImsFeature() {
            return ImsAdapterService.this.mImsAdapter.getCurrentImsFeature();
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCurrentImsFeatureForPhone(int phoneId) {
            return ImsAdapterService.this.mImsAdapter.getCurrentImsFeatureForPhone(phoneId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int setVoWifiUnavailable(int wifiState, boolean isOnlySendAT) {
            return -1;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforImsRegisterStateChanged(IImsRegisterListener listener) {
            ImsAdapterService.this.mImsAdapter.registerforImsRegisterStateChanged(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterforImsRegisterStateChanged(IImsRegisterListener listener) {
            ImsAdapterService.this.mImsAdapter.unregisterforImsRegisterStateChanged(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getVolteRegisterState() {
            return ImsAdapterService.this.mImsAdapter.getVolteRegisterState();
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getVolteRegisterStateForPhone(int phoneId) {
            return ImsAdapterService.this.mImsAdapter.getVolteRegisterStateForPhone(phoneId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String[] getPAU(int phoneID) {
            return ImsAdapterService.this.mImsAdapter.getPAU(phoneID);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void addImsEventListener(IImsEventListener listener) {
            ImsAdapterService.this.mImsAdapter.addImsEventListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void removeImsEventListener(IImsEventListener listener) {
            ImsAdapterService.this.mImsAdapter.removeImsEventListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
            ImsAdapterService.this.mImsAdapter.registerforVoWiFiAvailabilityChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
            ImsAdapterService.this.mImsAdapter.unregisterVoWiFiAvailabilityChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiAvailable(int slotId) {
            ImsAdapterService.this.mImsAdapter.notifyVoWiFiAvailable(slotId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiUnavailable(int slotId) {
            ImsAdapterService.this.mImsAdapter.notifyVoWiFiUnavailable(slotId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
            ImsAdapterService.this.mImsAdapter.registerforVoWiFiAttachStateChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
            ImsAdapterService.this.mImsAdapter.unregisterVoWiFiAttachStateChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiAttachState(int slotId, int pdnState) {
            ImsAdapterService.this.mImsAdapter.notifyVoWiFiAttachState(slotId, pdnState);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public GbaAuthResult onAuthenticationRequest(int phoneId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
            return ImsAdapterService.this.mImsAdapter.onAuthenticationRequest(phoneId, token, appType, nafUrl, securityProtocol, forceBootStrapping);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerIwlanAttachActionListener(IIwlanAttachActionListener listener) {
            ImsAdapterService.this.mImsAdapter.registerIwlanAttachActionListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterIwlanAttachActionListener(IIwlanAttachActionListener listener) {
            ImsAdapterService.this.mImsAdapter.unregisterIwlanAttachActionListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerIwlanMmsActionListener(IIwlanMmsActionListener listener) {
            ImsAdapterService.this.mImsAdapter.registerIwlanMmsActionListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterIwlanMmsActionListener(IIwlanMmsActionListener listener) {
            ImsAdapterService.this.mImsAdapter.unregisterIwlanMmsActionListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyMmsTranportStateChange(int slotId, boolean isRetrySend) {
            ImsAdapterService.this.mImsAdapter.notifyMmsTranportStateChange(slotId, isRetrySend);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isSupportVoWifiMms(int slotId) {
            return ImsAdapterService.getBooleanCarrierConfigBySlotId(slotId, CarrierConfigStrings.KEY_CARRIER_SUPPORTS_VOWIFI_MMS, ImsAdapterService.this);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat, int phoneId) {
            ImsAdapterService.this.mImsAdapter.setupImsDataCall(accessNetworkType, dataProfile, isRoaming, allowRoaming, reason, linkProperties, pduSessionId, sliceInfo, trafficDescriptor, matchAllRuleAllowed, messenger, messageWhat, phoneId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat, int phoneId) {
            ImsAdapterService.this.mImsAdapter.deactivateImsDataCall(cid, reason, messenger, messageWhat, phoneId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
            ImsAdapterService.this.mImsAdapter.registerForDataCallListChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
            ImsAdapterService.this.mImsAdapter.unregisterForDataCallListChanged(callBack);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) {
            ImsAdapterService.this.mImsAdapter.setCallInfor(imsCallIdsInfor);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerWifiIPStateListener(IWifiIPStateListener listener) {
            ImsAdapterService.this.mImsAdapter.registerWifiIPStateListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterWifiIPStateListener(IWifiIPStateListener listener) {
            ImsAdapterService.this.mImsAdapter.unregisterWifiIPStateListener(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) {
            ImsAdapterService.this.mImsAdapter.notifyWifiIPStateChange(isWifiConnected, isWifiIPAvailable);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isWifiIPAvailable() {
            return ImsAdapterService.this.mImsAdapter.isWifiIPAvailable();
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public PhoneNumber getValidPhoneNumberFromAndroid(String contact) {
            return ImsAdapterService.this.mImsAdapter.getValidPhoneNumberFromAndroid(contact);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void responseReceived(ContactId contact) {
            ImsAdapterService.this.mImsAdapter.responseReceived(contact);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) {
            return ImsAdapterService.this.mImsAdapter.createContactIdFromValidatedData(phoneNumber);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void getImsEmergencySupport(Messenger messenger, int messageWhat, int slotId) {
            ImsAdapterService.this.mImsAdapter.getImsEmergencySupport(messenger, messageWhat, slotId);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerForImsEmergencySupport(IImsEmergencySupportListener listener) {
            ImsAdapterService.this.mImsAdapter.registerForImsEmergencySupport(listener);
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterForImsEmergencySupport(IImsEmergencySupportListener listener) {
            ImsAdapterService.this.mImsAdapter.unregisterForImsEmergencySupport(listener);
        }
    };
    private final IImsUtEx.Stub mImsUtExBinder = new IImsUtEx.Stub() { // from class: com.spreadtrum.ims.ImsAdapterService.3
        @Override // com.android.ims.internal.IImsUtEx.Stub, android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            int check = ImsAdapterService.this.checkCallingOrSelfPermission("com.spreadtrum.ims.permisson.IMS_COMMON");
            if (check == -1) {
                Log.e(ImsAdapterService.TAG, "IImsUtEx-> permission denied !");
                return false;
            }
            return super.onTransact(code, data, reply, flags);
        }

        @Override // com.android.ims.internal.IImsUtEx
        public int setCallForwardingOption(int phoneId, int commandInterfaceCFAction, int commandInterfaceCFReason, int serviceClass, String dialingNumber, int timerSeconds, String ruleSet) {
            return ImsAdapterService.this.mImsAdapter.setCallForwardingOption(phoneId, commandInterfaceCFAction, commandInterfaceCFReason, serviceClass, dialingNumber, timerSeconds, ruleSet);
        }

        @Override // com.android.ims.internal.IImsUtEx
        public int getCallForwardingOption(int phoneId, int commandInterfaceCFReason, int serviceClass, String ruleSet) {
            return ImsAdapterService.this.mImsAdapter.getCallForwardingOption(phoneId, commandInterfaceCFReason, serviceClass, ruleSet);
        }

        @Override // com.android.ims.internal.IImsUtEx
        public void setListenerEx(int phoneId, IImsUtListenerEx listener) {
            ImsAdapterService.this.mImsAdapter.setListenerEx(phoneId, listener);
        }

        @Override // com.android.ims.internal.IImsUtEx
        public int changeBarringPassword(int phoneId, String facility, String oldPwd, String newPwd) {
            return ImsAdapterService.this.mImsAdapter.changeBarringPassword(phoneId, facility, oldPwd, newPwd);
        }
    };

    @Retention(RetentionPolicy.SOURCE)
    public @interface ImsServiceCapability {
    }

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
        CAPABILITY_MAX_INDEX = Long.numberOfTrailingZeros(2L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long sanitizeCapabilities(long caps) {
        long filter = (-1) << ((int) (CAPABILITY_MAX_INDEX + 1));
        return caps & (~filter) & (-2);
    }

    @Override // android.app.Service
    public void onCreate() {
        logi("ImsAdapterService onCreate.");
        if (!ImsConfigImpl.isImsEnabledBySystemProperties(this) && !ImsConfigImpl.isVoWiFiEnabledByBoard(this)) {
            logw("Could Not Start Ims Service because volte disabled by system properties!");
            return;
        }
        super.onCreate();
        initAdapter();
        try {
            ServiceManager.addService(ImsManagerEx.IMS_SERVICE_EX, this.mImsServiceExBinder);
        } catch (SecurityException unused) {
            Log.e("ImsAdapterService", "addService ims_ex failed (app uid)");
        }
        try {
            ServiceManager.addService(ImsManagerEx.IMS_UT_EX, this.mImsUtExBinder);
        } catch (SecurityException unused2) {
            Log.e("ImsAdapterService", "addService ims_ut_ex failed (app uid)");
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        logi("ImsAdapterService Destroyed.");
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        logi("ImsAdapterService onBind:" + intent.getAction());
        if (!ImsConfigImpl.isImsEnabledBySystemProperties(this) && !ImsConfigImpl.isVoWiFiEnabledByBoard(this)) {
            logw("Could Not Start Ims Service because volte disabled by system properties!");
            return null;
        }
        if ("android.telephony.ims.ImsService".equals(intent.getAction())) {
            return this.mImsServiceController;
        }
        return this.mImsServiceController;
    }

    private void initAdapter() {
        this.mImsAdapter = new ImsService(this);
    }

    public static boolean getBooleanCarrierConfigBySlotId(int slotId, String key, Context context) {
        int subId = getSubIdBySlotId(slotId);
        CarrierConfigManager configManager = (CarrierConfigManager) context.getSystemService("carrier_config");
        if (configManager.getConfigForSubId(subId) != null) {
            return configManager.getConfigForSubId(subId).getBoolean(key);
        }
        return false;
    }

    public static int getSubIdBySlotId(int slotId) {
        int[] subIds = SubscriptionManager.getSubId(slotId);
        if (subIds == null || subIds.length < 1) {
            return -1;
        }
        int subId = subIds[0];
        return subId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String msg) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.i(TAG, msg);
        }
    }

    private static void logd(String msg) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.d(TAG, msg);
        }
    }

    private static void logw(String msg) {
        if (DBG || IMSLogController.IMS_DEBUG) {
            Log.w(TAG, msg);
        }
    }
}
