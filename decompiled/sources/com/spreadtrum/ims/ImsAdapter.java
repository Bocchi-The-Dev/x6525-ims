package com.spreadtrum.ims;

import android.net.LinkProperties;
import android.os.Messenger;
import android.os.SystemProperties;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.aidl.IImsMmTelFeature;
import android.telephony.ims.aidl.IImsRcsFeature;
import android.telephony.ims.aidl.IImsServiceControllerListener;
import android.telephony.ims.stub.ImsFeatureConfiguration;
import com.android.ims.internal.ContactId;
import com.android.ims.internal.GbaAuthResult;
import com.android.ims.internal.IImsDataCallListChangedCallback;
import com.android.ims.internal.IImsEmergencySupportListener;
import com.android.ims.internal.IImsEventListener;
import com.android.ims.internal.IImsFeatureStatusCallback;
import com.android.ims.internal.IImsRegisterListener;
import com.android.ims.internal.IImsUtListenerEx;
import com.android.ims.internal.IIwlanAttachActionListener;
import com.android.ims.internal.IIwlanMmsActionListener;
import com.android.ims.internal.IVoWiFiAttachCallback;
import com.android.ims.internal.IVoWiFiAvailabilityCallback;
import com.android.ims.internal.IWifiIPStateListener;
import com.android.ims.internal.ImsCallIdsInfor;
import com.android.ims.internal.PhoneNumber;
import com.spreadtrum.ims.sip.SipTransportImpl;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsAdapter {
    private static final boolean DBG;
    private static final String TAG = ImsAdapter.class.getSimpleName();

    static {
        DBG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    public void setListener(IImsServiceControllerListener l) {
    }

    public IImsMmTelFeature createMmTelFeature(int slotId, int subId) {
        return null;
    }

    public IImsMmTelFeature createEmergencyOnlyMmTelFeature(int slotId) {
        return null;
    }

    public IImsRcsFeature createRcsFeature(int slotId, int subId) {
        return null;
    }

    public void addImsFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
    }

    public void removeImsFeatureStatusCallback(int slotId, int featureType, IImsFeatureStatusCallback c) {
    }

    public ImsFeatureConfiguration querySupportedImsFeatures() {
        return null;
    }

    public void notifyImsServiceReadyForFeatureCreation() {
    }

    public void removeImsFeature(int slotId, int feature, boolean changeSubId) {
    }

    public ImsRegistrationImpl getRegistration(int slotId) {
        return null;
    }

    public ImsConfigImpl getImsConfig(int slotId) {
        return null;
    }

    public SipTransportImpl getSipTransport(int slotId) {
        return null;
    }

    public void enableIms(int slotId, int subId) {
    }

    public void disableIms(int slotId, int subId) {
    }

    public void resetIms(int slotId, int subId) {
    }

    public long getImsServiceCapabilities() {
        return 0L;
    }

    public int getCurrentImsFeature() {
        return -1;
    }

    public int getCurrentImsFeatureForPhone(int phoneId) {
        return -1;
    }

    public void registerforImsRegisterStateChanged(IImsRegisterListener listener) {
    }

    public void unregisterforImsRegisterStateChanged(IImsRegisterListener listener) {
    }

    public int getVolteRegisterState() {
        return -1;
    }

    public int getVolteRegisterStateForPhone(int phoneId) {
        return -1;
    }

    public String[] getPAU(int phoneID) {
        return null;
    }

    public void addImsEventListener(IImsEventListener listener) {
    }

    public void removeImsEventListener(IImsEventListener listener) {
    }

    public void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
    }

    public void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) {
    }

    public void notifyVoWiFiAvailable(int slotId) {
    }

    public void notifyVoWiFiUnavailable(int slotId) {
    }

    public void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
    }

    public void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) {
    }

    public void notifyVoWiFiAttachState(int slotId, int pdnState) {
    }

    public GbaAuthResult onAuthenticationRequest(int phoneId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
        return null;
    }

    public void registerIwlanAttachActionListener(IIwlanAttachActionListener listener) {
    }

    public void unregisterIwlanAttachActionListener(IIwlanAttachActionListener listener) {
    }

    public void registerIwlanMmsActionListener(IIwlanMmsActionListener listener) {
    }

    public void unregisterIwlanMmsActionListener(IIwlanMmsActionListener listener) {
    }

    public void notifyMmsTranportStateChange(int slotId, boolean isRetrySend) {
    }

    public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat, int phoneId) {
    }

    public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat, int phoneId) {
    }

    public void registerForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
    }

    public void unregisterForDataCallListChanged(IImsDataCallListChangedCallback callBack) {
    }

    public void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) {
    }

    public PhoneNumber getValidPhoneNumberFromAndroid(String contact) {
        return null;
    }

    public void responseReceived(ContactId contact) {
    }

    public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) {
        return null;
    }

    public void registerWifiIPStateListener(IWifiIPStateListener listener) {
    }

    public void unregisterWifiIPStateListener(IWifiIPStateListener listener) {
    }

    public void notifyWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) {
    }

    public boolean isWifiIPAvailable() {
        return false;
    }

    public int setCallForwardingOption(int phoneId, int commandInterfaceCFAction, int commandInterfaceCFReason, int serviceClass, String dialingNumber, int timerSeconds, String ruleSet) {
        return -1;
    }

    public int getCallForwardingOption(int phoneId, int commandInterfaceCFReason, int serviceClass, String ruleSet) {
        return -1;
    }

    public void setListenerEx(int phoneId, IImsUtListenerEx listener) {
    }

    public int changeBarringPassword(int phoneId, String facility, String oldPwd, String newPwd) {
        return -1;
    }

    public void getImsEmergencySupport(Messenger messenger, int messageWhat, int phoneId) {
    }

    public void registerForImsEmergencySupport(IImsEmergencySupportListener listener) {
    }

    public void unregisterForImsEmergencySupport(IImsEmergencySupportListener listener) {
    }
}
