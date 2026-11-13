package vendor.unisoc.hardware.radio.ims;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadio extends IInterface {
    public static final String DESCRIPTOR = "vendor$unisoc$hardware$radio$ims$IImsRadio".replace('$', '.');
    public static final String HASH = "70beebfb650e6191eb01f274476db7462ba8633c";
    public static final int VERSION = 2;

    void ImsAddGroupCall(int i, String str) throws RemoteException;

    void ImsEnableLocalConference(int i, boolean z) throws RemoteException;

    void ImsHandover(int i, int i2) throws RemoteException;

    void ImsHoldSingleCall(int i, int i2, boolean z) throws RemoteException;

    void ImsInitialGroupCall(int i, String str) throws RemoteException;

    void ImsMuteSingleCall(int i, int i2, boolean z) throws RemoteException;

    void ImsSilenceSingleCall(int i, int i2, boolean z) throws RemoteException;

    void acceptCall(int i) throws RemoteException;

    void acknowledgeSms(int i, boolean z, int i2) throws RemoteException;

    void bootstrapAuthentication(int i, int i2, int i3, String str, byte[] bArr, boolean z) throws RemoteException;

    void callMediaChangeRequestTimeOut(int i, int i2) throws RemoteException;

    void closeDialog(int i, String str) throws RemoteException;

    void conference(int i) throws RemoteException;

    void deactivateImsDataCall(int i, int i2, int i3) throws RemoteException;

    void dial(int i, Dial dial) throws RemoteException;

    void dialRTT(int i, Dial dial) throws RemoteException;

    void emergencyDial(int i, Dial dial, int i2, String[] strArr, int i3, boolean z, boolean z2) throws RemoteException;

    void emergencyDialRTT(int i, Dial dial, int i2, String[] strArr, int i3, boolean z, boolean z2) throws RemoteException;

    void enableExceptionEvents(int i, boolean z, String str, String str2) throws RemoteException;

    void enableIms(int i, boolean z) throws RemoteException;

    void enableLocalHold(int i, boolean z) throws RemoteException;

    void enableWiFiParamReport(int i, boolean z) throws RemoteException;

    void explicitCallTransfer(int i) throws RemoteException;

    void getCallForwardStatusUri(int i, CallForwardInfoUri callForwardInfoUri) throws RemoteException;

    void getCallWaiting(int i, int i2) throws RemoteException;

    void getClip(int i) throws RemoteException;

    void getClir(int i) throws RemoteException;

    void getDataChannelCapability(int i) throws RemoteException;

    void getFacilityLockForApp(int i, String str, String str2, int i2, String str3) throws RemoteException;

    void getImsBearerState(int i) throws RemoteException;

    void getImsCurrentCalls(int i) throws RemoteException;

    void getImsEmergencySupport(int i) throws RemoteException;

    void getImsPaniInfo(int i) throws RemoteException;

    void getImsPcscfAddress(int i) throws RemoteException;

    void getImsRegAddress(int i) throws RemoteException;

    void getImsRegistrationState(int i) throws RemoteException;

    void getImsStackVersion(int i) throws RemoteException;

    void getImsUserAgent(int i) throws RemoteException;

    void getImsVoiceCallAvailability(int i) throws RemoteException;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    void getLastCallFailCause(int i) throws RemoteException;

    void getPAU(int i) throws RemoteException;

    void getRTTAllowedPLMN(int i) throws RemoteException;

    void getSmsBearer(int i) throws RemoteException;

    void getSpecialRatcap(int i, int i2) throws RemoteException;

    void getSrvccCapbility(int i) throws RemoteException;

    void getVideoResolution(int i) throws RemoteException;

    void getVoLTEAllowedPLMN(int i) throws RemoteException;

    void hangup(int i, int i2) throws RemoteException;

    void hangupForegroundResumeBackground(int i) throws RemoteException;

    void hangupWaitingOrBackground(int i) throws RemoteException;

    void holdActiveCall(int i) throws RemoteException;

    void initISIM(int i) throws RemoteException;

    void notifyDataRouterUpdate(int i) throws RemoteException;

    void notifyHandoverCallInfo(int i, String str) throws RemoteException;

    void notifyImsCallEnd(int i, int i2) throws RemoteException;

    void notifyImsHandoverStatusUpdate(int i, int i2) throws RemoteException;

    void notifyImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo) throws RemoteException;

    void notifyVoWifiCallStateChanged(int i, boolean z) throws RemoteException;

    void notifyVoWifiEnable(int i, boolean z) throws RemoteException;

    void notifyVoWifiWhiteList(int i, int i2) throws RemoteException;

    void publishCapabilities(int i, String str) throws RemoteException;

    void queryColp(int i) throws RemoteException;

    void queryColr(int i) throws RemoteException;

    void rejectCall(int i) throws RemoteException;

    void requestVolteCallMediaChange(int i, int i2, int i3) throws RemoteException;

    void responseAcknowledgement() throws RemoteException;

    void responseVolteCallMediaChange(int i, int i2, boolean z, int i3) throws RemoteException;

    void sendCmdAsyncIms(int i, String str) throws RemoteException;

    void sendDtmf(int i, String str) throws RemoteException;

    void sendImsEncryptCallInfo(int i, ImsCallExtInfo imsCallExtInfo) throws RemoteException;

    void sendOptionsCapabilityRequest(int i, String str, String[] strArr) throws RemoteException;

    void sendRTTMessage(int i, String str) throws RemoteException;

    void sendSipMessage(int i, RcsSipMessage rcsSipMessage) throws RemoteException;

    void sendSms(int i, ImsSmsMessage imsSmsMessage) throws RemoteException;

    void sendUssd(int i, String str) throws RemoteException;

    void separateConnection(int i, int i2) throws RemoteException;

    void setBarringPassword(int i, String str, String str2, String str3) throws RemoteException;

    void setCallForwardUri(int i, CallForwardInfoUri callForwardInfoUri) throws RemoteException;

    void setCallWaiting(int i, boolean z, int i2) throws RemoteException;

    void setCarrierImsUserAgent(int i, String str) throws RemoteException;

    void setClir(int i, int i2) throws RemoteException;

    void setFacilityLockForApp(int i, String str, boolean z, String str2, int i2, String str3) throws RemoteException;

    void setImsInitialAttachApn(int i, DataProfileInfo dataProfileInfo) throws RemoteException;

    void setImsPcscfAddress(int i, String str) throws RemoteException;

    void setImsRegAddress(int i, int i2, String str) throws RemoteException;

    void setImsResponseFunctions(IImsRadioResponse iImsRadioResponse, IImsRadioIndication iImsRadioIndication) throws RemoteException;

    void setImsSmscAddress(int i, String str) throws RemoteException;

    void setImsVoiceCallAvailability(int i, int i2) throws RemoteException;

    void setLocalTone(int i, int i2) throws RemoteException;

    void setMute(int i, boolean z) throws RemoteException;

    void setPAU(int i, String str) throws RemoteException;

    void setRTTChannelEnable(int i, int i2) throws RemoteException;

    void setRTTEnable(int i, int i2) throws RemoteException;

    void setSmsBearer(int i, int i2) throws RemoteException;

    void setUceCapabilities(int i, UceCapabilitiesInfo[] uceCapabilitiesInfoArr) throws RemoteException;

    void setVideoResolution(int i, int i2) throws RemoteException;

    void setupImsDataCall(int i, int i2, DataProfileInfoExt dataProfileInfoExt, boolean z, int i3, LinkAddressExt[] linkAddressExtArr, String[] strArr, int i4, SliceInfoExt sliceInfoExt, boolean z2) throws RemoteException;

    void startDtmf(int i, String str) throws RemoteException;

    void stopDtmf(int i) throws RemoteException;

    void subscribeForCapabilities(int i, String[] strArr) throws RemoteException;

    void switchWaitingOrHoldingAndActive(int i) throws RemoteException;

    void triggerFullNetworkRegistration(int i, int i2, String str) throws RemoteException;

    void triggerSipDelegateDeregistration(int i) throws RemoteException;

    void updateCLIP(int i, int i2) throws RemoteException;

    void updateSipDelegateRegistration(int i, String[] strArr) throws RemoteException;

    void videoPhoneDial(int i, VideoPhoneDial videoPhoneDial) throws RemoteException;

    void volteCallFallBackToVoice(int i, int i2) throws RemoteException;

    public static class Default implements IImsRadio {
        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsAddGroupCall(int serial, String numbers) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsEnableLocalConference(int serial, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsHandover(int serial, int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsHoldSingleCall(int serial, int callId, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsInitialGroupCall(int serial, String numbers) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsMuteSingleCall(int serial, int callId, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void ImsSilenceSingleCall(int serial, int callId, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void acceptCall(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void bootstrapAuthentication(int serial, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void callMediaChangeRequestTimeOut(int serial, int callId) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void closeDialog(int serial, String callId) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void conference(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void dial(int serial, Dial dialInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void dialRTT(int serial, Dial dialInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void emergencyDial(int serial, Dial dialInfo, int categories, String[] urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void emergencyDialRTT(int serial, Dial dialInfo, int categories, String[] urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void enableIms(int serial, boolean enabled) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void enableLocalHold(int serial, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void enableWiFiParamReport(int serial, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void explicitCallTransfer(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getCallForwardStatusUri(int serial, CallForwardInfoUri info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getCallWaiting(int serial, int serviceClass) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getClip(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getClir(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getFacilityLockForApp(int serial, String facility, String password, int serviceClass, String appId) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsBearerState(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsCurrentCalls(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsPaniInfo(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsPcscfAddress(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsRegAddress(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsRegistrationState(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsStackVersion(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsUserAgent(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsVoiceCallAvailability(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getLastCallFailCause(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getPAU(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getRTTAllowedPLMN(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getSmsBearer(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getSpecialRatcap(int serial, int value) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getSrvccCapbility(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getVideoResolution(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getVoLTEAllowedPLMN(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void hangup(int serial, int gsmIndex) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void hangupForegroundResumeBackground(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void hangupWaitingOrBackground(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void holdActiveCall(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void initISIM(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyDataRouterUpdate(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyHandoverCallInfo(int serial, String callInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyImsCallEnd(int serial, int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyImsHandoverStatusUpdate(int serial, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyImsNetworkInfoChanged(int serial, ImsNetworkInfo networkInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyVoWifiCallStateChanged(int serial, boolean inCall) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyVoWifiEnable(int serial, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void notifyVoWifiWhiteList(int serial, int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void publishCapabilities(int serial, String pidfXml) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void queryColp(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void queryColr(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void rejectCall(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void requestVolteCallMediaChange(int serial, int callID, int mediaRequest) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void responseAcknowledgement() throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void responseVolteCallMediaChange(int serial, int callID, boolean isAccept, int videoCallMediaDirection) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendDtmf(int serial, String s) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendOptionsCapabilityRequest(int serial, String contactUri, String[] optionsCapabilities) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendRTTMessage(int serial, String rttMessage) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendSipMessage(int serial, RcsSipMessage message) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendUssd(int serial, String ussd) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void separateConnection(int serial, int gsmIndex) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setBarringPassword(int serial, String facility, String oldPassword, String newPassword) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setCallForwardUri(int serial, CallForwardInfoUri info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setCallWaiting(int serial, boolean enable, int serviceClass) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setCarrierImsUserAgent(int serial, String userAgentName) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setClir(int serial, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setFacilityLockForApp(int serial, String facility, boolean lockState, String password, int serviceClass, String appId) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsInitialAttachApn(int serial, DataProfileInfo dataProfileInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsPcscfAddress(int serial, String addr) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsRegAddress(int serial, int IPType, String address) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsResponseFunctions(IImsRadioResponse radioResponse, IImsRadioIndication radioIndication) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsSmscAddress(int serial, String smsc) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setImsVoiceCallAvailability(int serial, int state) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setMute(int serial, boolean enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setPAU(int serial, String PAUstr) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setRTTChannelEnable(int serial, int enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setRTTEnable(int serial, int enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setSmsBearer(int serial, int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setUceCapabilities(int serial, UceCapabilitiesInfo[] capabilities) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setVideoResolution(int serial, int resolution) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void startDtmf(int serial, String s) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void stopDtmf(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void subscribeForCapabilities(int serial, String[] uris) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void switchWaitingOrHoldingAndActive(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void triggerFullNetworkRegistration(int serial, int sipCode, String sipReason) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void triggerSipDelegateDeregistration(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void updateCLIP(int serial, int enable) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void updateSipDelegateRegistration(int serial, String[] featureTagList) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void videoPhoneDial(int serial, VideoPhoneDial dialInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void volteCallFallBackToVoice(int serial, int callID) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setLocalTone(int serial, int state) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void setupImsDataCall(int serial, int accessNetwork, DataProfileInfoExt dataProfileInfo, boolean roamingAllowed, int reason, LinkAddressExt[] addresses, String[] dnses, int pduSessionId, SliceInfoExt sliceInfo, boolean matchAllRuleAllowed) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void deactivateImsDataCall(int serial, int cid, int reason) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getImsEmergencySupport(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void getDataChannelCapability(int serial) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendImsEncryptCallInfo(int serial, ImsCallExtInfo callExtInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void enableExceptionEvents(int serial, boolean enable, String eventList, String scenariaList) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendSms(int serial, ImsSmsMessage message) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void acknowledgeSms(int serial, boolean success, int cause) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public void sendCmdAsyncIms(int serial, String cmd) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsRadio {
        static final int TRANSACTION_ImsAddGroupCall = 1;
        static final int TRANSACTION_ImsEnableLocalConference = 2;
        static final int TRANSACTION_ImsHandover = 3;
        static final int TRANSACTION_ImsHoldSingleCall = 4;
        static final int TRANSACTION_ImsInitialGroupCall = 5;
        static final int TRANSACTION_ImsMuteSingleCall = 6;
        static final int TRANSACTION_ImsSilenceSingleCall = 7;
        static final int TRANSACTION_acceptCall = 8;
        static final int TRANSACTION_acknowledgeSms = 106;
        static final int TRANSACTION_bootstrapAuthentication = 9;
        static final int TRANSACTION_callMediaChangeRequestTimeOut = 10;
        static final int TRANSACTION_closeDialog = 11;
        static final int TRANSACTION_conference = 12;
        static final int TRANSACTION_deactivateImsDataCall = 100;
        static final int TRANSACTION_dial = 13;
        static final int TRANSACTION_dialRTT = 14;
        static final int TRANSACTION_emergencyDial = 15;
        static final int TRANSACTION_emergencyDialRTT = 16;
        static final int TRANSACTION_enableExceptionEvents = 104;
        static final int TRANSACTION_enableIms = 17;
        static final int TRANSACTION_enableLocalHold = 18;
        static final int TRANSACTION_enableWiFiParamReport = 19;
        static final int TRANSACTION_explicitCallTransfer = 20;
        static final int TRANSACTION_getCallForwardStatusUri = 21;
        static final int TRANSACTION_getCallWaiting = 22;
        static final int TRANSACTION_getClip = 23;
        static final int TRANSACTION_getClir = 24;
        static final int TRANSACTION_getDataChannelCapability = 102;
        static final int TRANSACTION_getFacilityLockForApp = 25;
        static final int TRANSACTION_getImsBearerState = 26;
        static final int TRANSACTION_getImsCurrentCalls = 27;
        static final int TRANSACTION_getImsEmergencySupport = 101;
        static final int TRANSACTION_getImsPaniInfo = 28;
        static final int TRANSACTION_getImsPcscfAddress = 29;
        static final int TRANSACTION_getImsRegAddress = 30;
        static final int TRANSACTION_getImsRegistrationState = 31;
        static final int TRANSACTION_getImsStackVersion = 32;
        static final int TRANSACTION_getImsUserAgent = 33;
        static final int TRANSACTION_getImsVoiceCallAvailability = 34;
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_getLastCallFailCause = 35;
        static final int TRANSACTION_getPAU = 36;
        static final int TRANSACTION_getRTTAllowedPLMN = 37;
        static final int TRANSACTION_getSmsBearer = 38;
        static final int TRANSACTION_getSpecialRatcap = 39;
        static final int TRANSACTION_getSrvccCapbility = 40;
        static final int TRANSACTION_getVideoResolution = 41;
        static final int TRANSACTION_getVoLTEAllowedPLMN = 42;
        static final int TRANSACTION_hangup = 43;
        static final int TRANSACTION_hangupForegroundResumeBackground = 44;
        static final int TRANSACTION_hangupWaitingOrBackground = 45;
        static final int TRANSACTION_holdActiveCall = 46;
        static final int TRANSACTION_initISIM = 47;
        static final int TRANSACTION_notifyDataRouterUpdate = 48;
        static final int TRANSACTION_notifyHandoverCallInfo = 49;
        static final int TRANSACTION_notifyImsCallEnd = 50;
        static final int TRANSACTION_notifyImsHandoverStatusUpdate = 51;
        static final int TRANSACTION_notifyImsNetworkInfoChanged = 52;
        static final int TRANSACTION_notifyVoWifiCallStateChanged = 53;
        static final int TRANSACTION_notifyVoWifiEnable = 54;
        static final int TRANSACTION_notifyVoWifiWhiteList = 55;
        static final int TRANSACTION_publishCapabilities = 56;
        static final int TRANSACTION_queryColp = 57;
        static final int TRANSACTION_queryColr = 58;
        static final int TRANSACTION_rejectCall = 59;
        static final int TRANSACTION_requestVolteCallMediaChange = 60;
        static final int TRANSACTION_responseAcknowledgement = 61;
        static final int TRANSACTION_responseVolteCallMediaChange = 62;
        static final int TRANSACTION_sendCmdAsyncIms = 107;
        static final int TRANSACTION_sendDtmf = 63;
        static final int TRANSACTION_sendImsEncryptCallInfo = 103;
        static final int TRANSACTION_sendOptionsCapabilityRequest = 64;
        static final int TRANSACTION_sendRTTMessage = 65;
        static final int TRANSACTION_sendSipMessage = 66;
        static final int TRANSACTION_sendSms = 105;
        static final int TRANSACTION_sendUssd = 67;
        static final int TRANSACTION_separateConnection = 68;
        static final int TRANSACTION_setBarringPassword = 69;
        static final int TRANSACTION_setCallForwardUri = 70;
        static final int TRANSACTION_setCallWaiting = 71;
        static final int TRANSACTION_setCarrierImsUserAgent = 72;
        static final int TRANSACTION_setClir = 73;
        static final int TRANSACTION_setFacilityLockForApp = 74;
        static final int TRANSACTION_setImsInitialAttachApn = 75;
        static final int TRANSACTION_setImsPcscfAddress = 76;
        static final int TRANSACTION_setImsRegAddress = 77;
        static final int TRANSACTION_setImsResponseFunctions = 78;
        static final int TRANSACTION_setImsSmscAddress = 79;
        static final int TRANSACTION_setImsVoiceCallAvailability = 80;
        static final int TRANSACTION_setLocalTone = 98;
        static final int TRANSACTION_setMute = 81;
        static final int TRANSACTION_setPAU = 82;
        static final int TRANSACTION_setRTTChannelEnable = 83;
        static final int TRANSACTION_setRTTEnable = 84;
        static final int TRANSACTION_setSmsBearer = 85;
        static final int TRANSACTION_setUceCapabilities = 86;
        static final int TRANSACTION_setVideoResolution = 87;
        static final int TRANSACTION_setupImsDataCall = 99;
        static final int TRANSACTION_startDtmf = 88;
        static final int TRANSACTION_stopDtmf = 89;
        static final int TRANSACTION_subscribeForCapabilities = 90;
        static final int TRANSACTION_switchWaitingOrHoldingAndActive = 91;
        static final int TRANSACTION_triggerFullNetworkRegistration = 92;
        static final int TRANSACTION_triggerSipDelegateDeregistration = 93;
        static final int TRANSACTION_updateCLIP = 94;
        static final int TRANSACTION_updateSipDelegateRegistration = 95;
        static final int TRANSACTION_videoPhoneDial = 96;
        static final int TRANSACTION_volteCallFallBackToVoice = 97;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IImsRadio asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IImsRadio)) {
                return (IImsRadio) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public static String getDefaultTransactionName(int transactionCode) {
            switch (transactionCode) {
                case 1:
                    return "ImsAddGroupCall";
                case 2:
                    return "ImsEnableLocalConference";
                case 3:
                    return "ImsHandover";
                case 4:
                    return "ImsHoldSingleCall";
                case 5:
                    return "ImsInitialGroupCall";
                case 6:
                    return "ImsMuteSingleCall";
                case 7:
                    return "ImsSilenceSingleCall";
                case 8:
                    return "acceptCall";
                case 9:
                    return "bootstrapAuthentication";
                case 10:
                    return "callMediaChangeRequestTimeOut";
                case 11:
                    return "closeDialog";
                case 12:
                    return "conference";
                case 13:
                    return "dial";
                case 14:
                    return "dialRTT";
                case 15:
                    return "emergencyDial";
                case 16:
                    return "emergencyDialRTT";
                case 17:
                    return "enableIms";
                case 18:
                    return "enableLocalHold";
                case 19:
                    return "enableWiFiParamReport";
                case 20:
                    return "explicitCallTransfer";
                case 21:
                    return "getCallForwardStatusUri";
                case 22:
                    return "getCallWaiting";
                case 23:
                    return "getClip";
                case 24:
                    return "getClir";
                case 25:
                    return "getFacilityLockForApp";
                case 26:
                    return "getImsBearerState";
                case 27:
                    return "getImsCurrentCalls";
                case 28:
                    return "getImsPaniInfo";
                case 29:
                    return "getImsPcscfAddress";
                case 30:
                    return "getImsRegAddress";
                case 31:
                    return "getImsRegistrationState";
                case 32:
                    return "getImsStackVersion";
                case 33:
                    return "getImsUserAgent";
                case 34:
                    return "getImsVoiceCallAvailability";
                case 35:
                    return "getLastCallFailCause";
                case 36:
                    return "getPAU";
                case 37:
                    return "getRTTAllowedPLMN";
                case 38:
                    return "getSmsBearer";
                case 39:
                    return "getSpecialRatcap";
                case 40:
                    return "getSrvccCapbility";
                case 41:
                    return "getVideoResolution";
                case 42:
                    return "getVoLTEAllowedPLMN";
                case 43:
                    return "hangup";
                case 44:
                    return "hangupForegroundResumeBackground";
                case 45:
                    return "hangupWaitingOrBackground";
                case 46:
                    return "holdActiveCall";
                case 47:
                    return "initISIM";
                case 48:
                    return "notifyDataRouterUpdate";
                case 49:
                    return "notifyHandoverCallInfo";
                case 50:
                    return "notifyImsCallEnd";
                case 51:
                    return "notifyImsHandoverStatusUpdate";
                case 52:
                    return "notifyImsNetworkInfoChanged";
                case 53:
                    return "notifyVoWifiCallStateChanged";
                case 54:
                    return "notifyVoWifiEnable";
                case 55:
                    return "notifyVoWifiWhiteList";
                case 56:
                    return "publishCapabilities";
                case 57:
                    return "queryColp";
                case 58:
                    return "queryColr";
                case 59:
                    return "rejectCall";
                case 60:
                    return "requestVolteCallMediaChange";
                case 61:
                    return "responseAcknowledgement";
                case 62:
                    return "responseVolteCallMediaChange";
                case 63:
                    return "sendDtmf";
                case 64:
                    return "sendOptionsCapabilityRequest";
                case 65:
                    return "sendRTTMessage";
                case 66:
                    return "sendSipMessage";
                case 67:
                    return "sendUssd";
                case 68:
                    return "separateConnection";
                case 69:
                    return "setBarringPassword";
                case 70:
                    return "setCallForwardUri";
                case 71:
                    return "setCallWaiting";
                case 72:
                    return "setCarrierImsUserAgent";
                case 73:
                    return "setClir";
                case 74:
                    return "setFacilityLockForApp";
                case 75:
                    return "setImsInitialAttachApn";
                case 76:
                    return "setImsPcscfAddress";
                case TRANSACTION_setImsRegAddress /* 77 */:
                    return "setImsRegAddress";
                case TRANSACTION_setImsResponseFunctions /* 78 */:
                    return "setImsResponseFunctions";
                case 79:
                    return "setImsSmscAddress";
                case TRANSACTION_setImsVoiceCallAvailability /* 80 */:
                    return "setImsVoiceCallAvailability";
                case 81:
                    return "setMute";
                case TRANSACTION_setPAU /* 82 */:
                    return "setPAU";
                case TRANSACTION_setRTTChannelEnable /* 83 */:
                    return "setRTTChannelEnable";
                case TRANSACTION_setRTTEnable /* 84 */:
                    return "setRTTEnable";
                case TRANSACTION_setSmsBearer /* 85 */:
                    return "setSmsBearer";
                case TRANSACTION_setUceCapabilities /* 86 */:
                    return "setUceCapabilities";
                case 87:
                    return "setVideoResolution";
                case 88:
                    return "startDtmf";
                case TRANSACTION_stopDtmf /* 89 */:
                    return "stopDtmf";
                case TRANSACTION_subscribeForCapabilities /* 90 */:
                    return "subscribeForCapabilities";
                case 91:
                    return "switchWaitingOrHoldingAndActive";
                case TRANSACTION_triggerFullNetworkRegistration /* 92 */:
                    return "triggerFullNetworkRegistration";
                case TRANSACTION_triggerSipDelegateDeregistration /* 93 */:
                    return "triggerSipDelegateDeregistration";
                case TRANSACTION_updateCLIP /* 94 */:
                    return "updateCLIP";
                case 95:
                    return "updateSipDelegateRegistration";
                case 96:
                    return "videoPhoneDial";
                case 97:
                    return "volteCallFallBackToVoice";
                case 98:
                    return "setLocalTone";
                case 99:
                    return "setupImsDataCall";
                case 100:
                    return "deactivateImsDataCall";
                case 101:
                    return "getImsEmergencySupport";
                case 102:
                    return "getDataChannelCapability";
                case 103:
                    return "sendImsEncryptCallInfo";
                case 104:
                    return "enableExceptionEvents";
                case 105:
                    return "sendSms";
                case 106:
                    return "acknowledgeSms";
                case 107:
                    return "sendCmdAsyncIms";
                case TRANSACTION_getInterfaceHash /* 16777214 */:
                    return "getInterfaceHash";
                case TRANSACTION_getInterfaceVersion /* 16777215 */:
                    return "getInterfaceVersion";
                default:
                    return null;
            }
        }

        public String getTransactionName(int transactionCode) {
            return getDefaultTransactionName(transactionCode);
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String descriptor = DESCRIPTOR;
            if (code >= 1 && code <= TRANSACTION_getInterfaceVersion) {
                data.enforceInterface(descriptor);
            }
            if (code == 1598968902) {
                reply.writeString(descriptor);
                return true;
            }
            if (code == TRANSACTION_getInterfaceVersion) {
                reply.writeNoException();
                reply.writeInt(getInterfaceVersion());
                return true;
            }
            if (code == TRANSACTION_getInterfaceHash) {
                reply.writeNoException();
                reply.writeString(getInterfaceHash());
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    String _arg1 = data.readString();
                    data.enforceNoDataAvail();
                    ImsAddGroupCall(_arg0, _arg1);
                    return true;
                case 2:
                    int _arg2 = data.readInt();
                    boolean _arg3 = data.readBoolean();
                    data.enforceNoDataAvail();
                    ImsEnableLocalConference(_arg2, _arg3);
                    return true;
                case 3:
                    int _arg4 = data.readInt();
                    int _arg5 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsHandover(_arg4, _arg5);
                    return true;
                case 4:
                    int _arg6 = data.readInt();
                    int _arg7 = data.readInt();
                    boolean _arg8 = data.readBoolean();
                    data.enforceNoDataAvail();
                    ImsHoldSingleCall(_arg6, _arg7, _arg8);
                    return true;
                case 5:
                    int _arg9 = data.readInt();
                    String _arg10 = data.readString();
                    data.enforceNoDataAvail();
                    ImsInitialGroupCall(_arg9, _arg10);
                    return true;
                case 6:
                    int _arg11 = data.readInt();
                    int _arg12 = data.readInt();
                    boolean _arg13 = data.readBoolean();
                    data.enforceNoDataAvail();
                    ImsMuteSingleCall(_arg11, _arg12, _arg13);
                    return true;
                case 7:
                    int _arg14 = data.readInt();
                    int _arg15 = data.readInt();
                    boolean _arg16 = data.readBoolean();
                    data.enforceNoDataAvail();
                    ImsSilenceSingleCall(_arg14, _arg15, _arg16);
                    return true;
                case 8:
                    int _arg17 = data.readInt();
                    data.enforceNoDataAvail();
                    acceptCall(_arg17);
                    return true;
                case 9:
                    int _arg18 = data.readInt();
                    int _arg19 = data.readInt();
                    int _arg20 = data.readInt();
                    String _arg21 = data.readString();
                    byte[] _arg22 = data.createByteArray();
                    boolean _arg23 = data.readBoolean();
                    data.enforceNoDataAvail();
                    bootstrapAuthentication(_arg18, _arg19, _arg20, _arg21, _arg22, _arg23);
                    return true;
                case 10:
                    int _arg24 = data.readInt();
                    int _arg25 = data.readInt();
                    data.enforceNoDataAvail();
                    callMediaChangeRequestTimeOut(_arg24, _arg25);
                    return true;
                case 11:
                    int _arg26 = data.readInt();
                    String _arg27 = data.readString();
                    data.enforceNoDataAvail();
                    closeDialog(_arg26, _arg27);
                    return true;
                case 12:
                    int _arg28 = data.readInt();
                    data.enforceNoDataAvail();
                    conference(_arg28);
                    return true;
                case 13:
                    int _arg29 = data.readInt();
                    Dial _arg30 = (Dial) data.readTypedObject(Dial.CREATOR);
                    data.enforceNoDataAvail();
                    dial(_arg29, _arg30);
                    return true;
                case 14:
                    int _arg31 = data.readInt();
                    Dial _arg32 = (Dial) data.readTypedObject(Dial.CREATOR);
                    data.enforceNoDataAvail();
                    dialRTT(_arg31, _arg32);
                    return true;
                case 15:
                    int _arg33 = data.readInt();
                    Dial _arg34 = (Dial) data.readTypedObject(Dial.CREATOR);
                    int _arg35 = data.readInt();
                    String[] _arg36 = data.createStringArray();
                    int _arg37 = data.readInt();
                    boolean _arg38 = data.readBoolean();
                    boolean _arg39 = data.readBoolean();
                    data.enforceNoDataAvail();
                    emergencyDial(_arg33, _arg34, _arg35, _arg36, _arg37, _arg38, _arg39);
                    return true;
                case 16:
                    int _arg40 = data.readInt();
                    Dial _arg41 = (Dial) data.readTypedObject(Dial.CREATOR);
                    int _arg42 = data.readInt();
                    String[] _arg43 = data.createStringArray();
                    int _arg44 = data.readInt();
                    boolean _arg45 = data.readBoolean();
                    boolean _arg46 = data.readBoolean();
                    data.enforceNoDataAvail();
                    emergencyDialRTT(_arg40, _arg41, _arg42, _arg43, _arg44, _arg45, _arg46);
                    return true;
                case 17:
                    int _arg47 = data.readInt();
                    boolean _arg48 = data.readBoolean();
                    data.enforceNoDataAvail();
                    enableIms(_arg47, _arg48);
                    return true;
                case 18:
                    int _arg49 = data.readInt();
                    boolean _arg50 = data.readBoolean();
                    data.enforceNoDataAvail();
                    enableLocalHold(_arg49, _arg50);
                    return true;
                case 19:
                    int _arg51 = data.readInt();
                    boolean _arg52 = data.readBoolean();
                    data.enforceNoDataAvail();
                    enableWiFiParamReport(_arg51, _arg52);
                    return true;
                case 20:
                    int _arg53 = data.readInt();
                    data.enforceNoDataAvail();
                    explicitCallTransfer(_arg53);
                    return true;
                case 21:
                    int _arg54 = data.readInt();
                    CallForwardInfoUri _arg55 = (CallForwardInfoUri) data.readTypedObject(CallForwardInfoUri.CREATOR);
                    data.enforceNoDataAvail();
                    getCallForwardStatusUri(_arg54, _arg55);
                    return true;
                case 22:
                    int _arg56 = data.readInt();
                    int _arg57 = data.readInt();
                    data.enforceNoDataAvail();
                    getCallWaiting(_arg56, _arg57);
                    return true;
                case 23:
                    int _arg58 = data.readInt();
                    data.enforceNoDataAvail();
                    getClip(_arg58);
                    return true;
                case 24:
                    int _arg59 = data.readInt();
                    data.enforceNoDataAvail();
                    getClir(_arg59);
                    return true;
                case 25:
                    int _arg60 = data.readInt();
                    String _arg61 = data.readString();
                    String _arg62 = data.readString();
                    int _arg63 = data.readInt();
                    String _arg64 = data.readString();
                    data.enforceNoDataAvail();
                    getFacilityLockForApp(_arg60, _arg61, _arg62, _arg63, _arg64);
                    return true;
                case 26:
                    int _arg65 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsBearerState(_arg65);
                    return true;
                case 27:
                    int _arg66 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsCurrentCalls(_arg66);
                    return true;
                case 28:
                    int _arg67 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsPaniInfo(_arg67);
                    return true;
                case 29:
                    int _arg68 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsPcscfAddress(_arg68);
                    return true;
                case 30:
                    int _arg69 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsRegAddress(_arg69);
                    return true;
                case 31:
                    int _arg70 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsRegistrationState(_arg70);
                    return true;
                case 32:
                    int _arg71 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsStackVersion(_arg71);
                    return true;
                case 33:
                    int _arg72 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsUserAgent(_arg72);
                    return true;
                case 34:
                    int _arg73 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsVoiceCallAvailability(_arg73);
                    return true;
                case 35:
                    int _arg74 = data.readInt();
                    data.enforceNoDataAvail();
                    getLastCallFailCause(_arg74);
                    return true;
                case 36:
                    int _arg75 = data.readInt();
                    data.enforceNoDataAvail();
                    getPAU(_arg75);
                    return true;
                case 37:
                    int _arg76 = data.readInt();
                    data.enforceNoDataAvail();
                    getRTTAllowedPLMN(_arg76);
                    return true;
                case 38:
                    int _arg77 = data.readInt();
                    data.enforceNoDataAvail();
                    getSmsBearer(_arg77);
                    return true;
                case 39:
                    int _arg78 = data.readInt();
                    int _arg79 = data.readInt();
                    data.enforceNoDataAvail();
                    getSpecialRatcap(_arg78, _arg79);
                    return true;
                case 40:
                    int _arg80 = data.readInt();
                    data.enforceNoDataAvail();
                    getSrvccCapbility(_arg80);
                    return true;
                case 41:
                    int _arg81 = data.readInt();
                    data.enforceNoDataAvail();
                    getVideoResolution(_arg81);
                    return true;
                case 42:
                    int _arg82 = data.readInt();
                    data.enforceNoDataAvail();
                    getVoLTEAllowedPLMN(_arg82);
                    return true;
                case 43:
                    int _arg83 = data.readInt();
                    int _arg84 = data.readInt();
                    data.enforceNoDataAvail();
                    hangup(_arg83, _arg84);
                    return true;
                case 44:
                    int _arg85 = data.readInt();
                    data.enforceNoDataAvail();
                    hangupForegroundResumeBackground(_arg85);
                    return true;
                case 45:
                    int _arg86 = data.readInt();
                    data.enforceNoDataAvail();
                    hangupWaitingOrBackground(_arg86);
                    return true;
                case 46:
                    int _arg87 = data.readInt();
                    data.enforceNoDataAvail();
                    holdActiveCall(_arg87);
                    return true;
                case 47:
                    int _arg88 = data.readInt();
                    data.enforceNoDataAvail();
                    initISIM(_arg88);
                    return true;
                case 48:
                    int _arg89 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyDataRouterUpdate(_arg89);
                    return true;
                case 49:
                    int _arg90 = data.readInt();
                    String _arg91 = data.readString();
                    data.enforceNoDataAvail();
                    notifyHandoverCallInfo(_arg90, _arg91);
                    return true;
                case 50:
                    int _arg92 = data.readInt();
                    int _arg93 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyImsCallEnd(_arg92, _arg93);
                    return true;
                case 51:
                    int _arg94 = data.readInt();
                    int _arg95 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyImsHandoverStatusUpdate(_arg94, _arg95);
                    return true;
                case 52:
                    int _arg96 = data.readInt();
                    ImsNetworkInfo _arg97 = (ImsNetworkInfo) data.readTypedObject(ImsNetworkInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyImsNetworkInfoChanged(_arg96, _arg97);
                    return true;
                case 53:
                    int _arg98 = data.readInt();
                    boolean _arg99 = data.readBoolean();
                    data.enforceNoDataAvail();
                    notifyVoWifiCallStateChanged(_arg98, _arg99);
                    return true;
                case 54:
                    int _arg100 = data.readInt();
                    boolean _arg101 = data.readBoolean();
                    data.enforceNoDataAvail();
                    notifyVoWifiEnable(_arg100, _arg101);
                    return true;
                case 55:
                    int _arg102 = data.readInt();
                    int _arg103 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyVoWifiWhiteList(_arg102, _arg103);
                    return true;
                case 56:
                    int _arg104 = data.readInt();
                    String _arg105 = data.readString();
                    data.enforceNoDataAvail();
                    publishCapabilities(_arg104, _arg105);
                    return true;
                case 57:
                    int _arg106 = data.readInt();
                    data.enforceNoDataAvail();
                    queryColp(_arg106);
                    return true;
                case 58:
                    int _arg107 = data.readInt();
                    data.enforceNoDataAvail();
                    queryColr(_arg107);
                    return true;
                case 59:
                    int _arg108 = data.readInt();
                    data.enforceNoDataAvail();
                    rejectCall(_arg108);
                    return true;
                case 60:
                    int _arg109 = data.readInt();
                    int _arg110 = data.readInt();
                    int _arg111 = data.readInt();
                    data.enforceNoDataAvail();
                    requestVolteCallMediaChange(_arg109, _arg110, _arg111);
                    return true;
                case 61:
                    responseAcknowledgement();
                    return true;
                case 62:
                    int _arg112 = data.readInt();
                    int _arg113 = data.readInt();
                    boolean _arg114 = data.readBoolean();
                    int _arg115 = data.readInt();
                    data.enforceNoDataAvail();
                    responseVolteCallMediaChange(_arg112, _arg113, _arg114, _arg115);
                    return true;
                case 63:
                    int _arg116 = data.readInt();
                    String _arg117 = data.readString();
                    data.enforceNoDataAvail();
                    sendDtmf(_arg116, _arg117);
                    return true;
                case 64:
                    int _arg118 = data.readInt();
                    String _arg119 = data.readString();
                    String[] _arg120 = data.createStringArray();
                    data.enforceNoDataAvail();
                    sendOptionsCapabilityRequest(_arg118, _arg119, _arg120);
                    return true;
                case 65:
                    int _arg121 = data.readInt();
                    String _arg122 = data.readString();
                    data.enforceNoDataAvail();
                    sendRTTMessage(_arg121, _arg122);
                    return true;
                case 66:
                    int _arg123 = data.readInt();
                    RcsSipMessage _arg124 = (RcsSipMessage) data.readTypedObject(RcsSipMessage.CREATOR);
                    data.enforceNoDataAvail();
                    sendSipMessage(_arg123, _arg124);
                    return true;
                case 67:
                    int _arg125 = data.readInt();
                    String _arg126 = data.readString();
                    data.enforceNoDataAvail();
                    sendUssd(_arg125, _arg126);
                    return true;
                case 68:
                    int _arg127 = data.readInt();
                    int _arg128 = data.readInt();
                    data.enforceNoDataAvail();
                    separateConnection(_arg127, _arg128);
                    return true;
                case 69:
                    int _arg129 = data.readInt();
                    String _arg130 = data.readString();
                    String _arg131 = data.readString();
                    String _arg132 = data.readString();
                    data.enforceNoDataAvail();
                    setBarringPassword(_arg129, _arg130, _arg131, _arg132);
                    return true;
                case 70:
                    int _arg133 = data.readInt();
                    CallForwardInfoUri _arg134 = (CallForwardInfoUri) data.readTypedObject(CallForwardInfoUri.CREATOR);
                    data.enforceNoDataAvail();
                    setCallForwardUri(_arg133, _arg134);
                    return true;
                case 71:
                    int _arg135 = data.readInt();
                    boolean _arg136 = data.readBoolean();
                    int _arg137 = data.readInt();
                    data.enforceNoDataAvail();
                    setCallWaiting(_arg135, _arg136, _arg137);
                    return true;
                case 72:
                    int _arg138 = data.readInt();
                    String _arg139 = data.readString();
                    data.enforceNoDataAvail();
                    setCarrierImsUserAgent(_arg138, _arg139);
                    return true;
                case 73:
                    int _arg140 = data.readInt();
                    int _arg141 = data.readInt();
                    data.enforceNoDataAvail();
                    setClir(_arg140, _arg141);
                    return true;
                case 74:
                    int _arg142 = data.readInt();
                    String _arg143 = data.readString();
                    boolean _arg144 = data.readBoolean();
                    String _arg145 = data.readString();
                    int _arg146 = data.readInt();
                    String _arg147 = data.readString();
                    data.enforceNoDataAvail();
                    setFacilityLockForApp(_arg142, _arg143, _arg144, _arg145, _arg146, _arg147);
                    return true;
                case 75:
                    int _arg148 = data.readInt();
                    DataProfileInfo _arg149 = (DataProfileInfo) data.readTypedObject(DataProfileInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsInitialAttachApn(_arg148, _arg149);
                    return true;
                case 76:
                    int _arg150 = data.readInt();
                    String _arg151 = data.readString();
                    data.enforceNoDataAvail();
                    setImsPcscfAddress(_arg150, _arg151);
                    return true;
                case TRANSACTION_setImsRegAddress /* 77 */:
                    int _arg152 = data.readInt();
                    int _arg153 = data.readInt();
                    String _arg154 = data.readString();
                    data.enforceNoDataAvail();
                    setImsRegAddress(_arg152, _arg153, _arg154);
                    return true;
                case TRANSACTION_setImsResponseFunctions /* 78 */:
                    IImsRadioResponse _arg155 = IImsRadioResponse.Stub.asInterface(data.readStrongBinder());
                    IImsRadioIndication _arg156 = IImsRadioIndication.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    setImsResponseFunctions(_arg155, _arg156);
                    reply.writeNoException();
                    return true;
                case 79:
                    int _arg157 = data.readInt();
                    String _arg158 = data.readString();
                    data.enforceNoDataAvail();
                    setImsSmscAddress(_arg157, _arg158);
                    return true;
                case TRANSACTION_setImsVoiceCallAvailability /* 80 */:
                    int _arg159 = data.readInt();
                    int _arg160 = data.readInt();
                    data.enforceNoDataAvail();
                    setImsVoiceCallAvailability(_arg159, _arg160);
                    return true;
                case 81:
                    int _arg161 = data.readInt();
                    boolean _arg162 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setMute(_arg161, _arg162);
                    return true;
                case TRANSACTION_setPAU /* 82 */:
                    int _arg163 = data.readInt();
                    String _arg164 = data.readString();
                    data.enforceNoDataAvail();
                    setPAU(_arg163, _arg164);
                    return true;
                case TRANSACTION_setRTTChannelEnable /* 83 */:
                    int _arg165 = data.readInt();
                    int _arg166 = data.readInt();
                    data.enforceNoDataAvail();
                    setRTTChannelEnable(_arg165, _arg166);
                    return true;
                case TRANSACTION_setRTTEnable /* 84 */:
                    int _arg167 = data.readInt();
                    int _arg168 = data.readInt();
                    data.enforceNoDataAvail();
                    setRTTEnable(_arg167, _arg168);
                    return true;
                case TRANSACTION_setSmsBearer /* 85 */:
                    int _arg169 = data.readInt();
                    int _arg170 = data.readInt();
                    data.enforceNoDataAvail();
                    setSmsBearer(_arg169, _arg170);
                    return true;
                case TRANSACTION_setUceCapabilities /* 86 */:
                    int _arg171 = data.readInt();
                    UceCapabilitiesInfo[] _arg172 = (UceCapabilitiesInfo[]) data.createTypedArray(UceCapabilitiesInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setUceCapabilities(_arg171, _arg172);
                    return true;
                case 87:
                    int _arg173 = data.readInt();
                    int _arg174 = data.readInt();
                    data.enforceNoDataAvail();
                    setVideoResolution(_arg173, _arg174);
                    return true;
                case 88:
                    int _arg175 = data.readInt();
                    String _arg176 = data.readString();
                    data.enforceNoDataAvail();
                    startDtmf(_arg175, _arg176);
                    return true;
                case TRANSACTION_stopDtmf /* 89 */:
                    int _arg177 = data.readInt();
                    data.enforceNoDataAvail();
                    stopDtmf(_arg177);
                    return true;
                case TRANSACTION_subscribeForCapabilities /* 90 */:
                    int _arg178 = data.readInt();
                    String[] _arg179 = data.createStringArray();
                    data.enforceNoDataAvail();
                    subscribeForCapabilities(_arg178, _arg179);
                    return true;
                case 91:
                    int _arg180 = data.readInt();
                    data.enforceNoDataAvail();
                    switchWaitingOrHoldingAndActive(_arg180);
                    return true;
                case TRANSACTION_triggerFullNetworkRegistration /* 92 */:
                    int _arg181 = data.readInt();
                    int _arg182 = data.readInt();
                    String _arg183 = data.readString();
                    data.enforceNoDataAvail();
                    triggerFullNetworkRegistration(_arg181, _arg182, _arg183);
                    return true;
                case TRANSACTION_triggerSipDelegateDeregistration /* 93 */:
                    int _arg184 = data.readInt();
                    data.enforceNoDataAvail();
                    triggerSipDelegateDeregistration(_arg184);
                    return true;
                case TRANSACTION_updateCLIP /* 94 */:
                    int _arg185 = data.readInt();
                    int _arg186 = data.readInt();
                    data.enforceNoDataAvail();
                    updateCLIP(_arg185, _arg186);
                    return true;
                case 95:
                    int _arg187 = data.readInt();
                    String[] _arg188 = data.createStringArray();
                    data.enforceNoDataAvail();
                    updateSipDelegateRegistration(_arg187, _arg188);
                    return true;
                case 96:
                    int _arg189 = data.readInt();
                    VideoPhoneDial _arg190 = (VideoPhoneDial) data.readTypedObject(VideoPhoneDial.CREATOR);
                    data.enforceNoDataAvail();
                    videoPhoneDial(_arg189, _arg190);
                    return true;
                case 97:
                    int _arg191 = data.readInt();
                    int _arg192 = data.readInt();
                    data.enforceNoDataAvail();
                    volteCallFallBackToVoice(_arg191, _arg192);
                    return true;
                case 98:
                    int _arg193 = data.readInt();
                    int _arg194 = data.readInt();
                    data.enforceNoDataAvail();
                    setLocalTone(_arg193, _arg194);
                    return true;
                case 99:
                    int _arg195 = data.readInt();
                    int _arg196 = data.readInt();
                    DataProfileInfoExt _arg197 = (DataProfileInfoExt) data.readTypedObject(DataProfileInfoExt.CREATOR);
                    boolean _arg198 = data.readBoolean();
                    int _arg199 = data.readInt();
                    LinkAddressExt[] _arg200 = (LinkAddressExt[]) data.createTypedArray(LinkAddressExt.CREATOR);
                    String[] _arg201 = data.createStringArray();
                    int _arg202 = data.readInt();
                    SliceInfoExt _arg203 = (SliceInfoExt) data.readTypedObject(SliceInfoExt.CREATOR);
                    boolean _arg204 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setupImsDataCall(_arg195, _arg196, _arg197, _arg198, _arg199, _arg200, _arg201, _arg202, _arg203, _arg204);
                    return true;
                case 100:
                    int _arg205 = data.readInt();
                    int _arg206 = data.readInt();
                    int _arg207 = data.readInt();
                    data.enforceNoDataAvail();
                    deactivateImsDataCall(_arg205, _arg206, _arg207);
                    return true;
                case 101:
                    int _arg208 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsEmergencySupport(_arg208);
                    return true;
                case 102:
                    int _arg209 = data.readInt();
                    data.enforceNoDataAvail();
                    getDataChannelCapability(_arg209);
                    return true;
                case 103:
                    int _arg210 = data.readInt();
                    ImsCallExtInfo _arg211 = (ImsCallExtInfo) data.readTypedObject(ImsCallExtInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendImsEncryptCallInfo(_arg210, _arg211);
                    return true;
                case 104:
                    int _arg212 = data.readInt();
                    boolean _arg213 = data.readBoolean();
                    String _arg214 = data.readString();
                    String _arg215 = data.readString();
                    data.enforceNoDataAvail();
                    enableExceptionEvents(_arg212, _arg213, _arg214, _arg215);
                    return true;
                case 105:
                    int _arg216 = data.readInt();
                    ImsSmsMessage _arg217 = (ImsSmsMessage) data.readTypedObject(ImsSmsMessage.CREATOR);
                    data.enforceNoDataAvail();
                    sendSms(_arg216, _arg217);
                    reply.writeNoException();
                    return true;
                case 106:
                    int _arg218 = data.readInt();
                    boolean _arg219 = data.readBoolean();
                    int _arg220 = data.readInt();
                    data.enforceNoDataAvail();
                    acknowledgeSms(_arg218, _arg219, _arg220);
                    reply.writeNoException();
                    return true;
                case 107:
                    int _arg221 = data.readInt();
                    String _arg222 = data.readString();
                    data.enforceNoDataAvail();
                    sendCmdAsyncIms(_arg221, _arg222);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsRadio {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsAddGroupCall(int serial, String numbers) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(numbers);
                    boolean _status = this.mRemote.transact(1, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsAddGroupCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsEnableLocalConference(int serial, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(2, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsEnableLocalConference is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsHandover(int serial, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(3, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHandover is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsHoldSingleCall(int serial, int callId, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callId);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(4, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHoldSingleCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsInitialGroupCall(int serial, String numbers) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(numbers);
                    boolean _status = this.mRemote.transact(5, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsInitialGroupCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsMuteSingleCall(int serial, int callId, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callId);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(6, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsMuteSingleCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void ImsSilenceSingleCall(int serial, int callId, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callId);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(7, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsSilenceSingleCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void acceptCall(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(8, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method acceptCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void bootstrapAuthentication(int serial, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(token);
                    _data.writeInt(appType);
                    _data.writeString(nafUrl);
                    _data.writeByteArray(securityProtocol);
                    _data.writeBoolean(forceBootStrapping);
                    boolean _status = this.mRemote.transact(9, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method bootstrapAuthentication is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void callMediaChangeRequestTimeOut(int serial, int callId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callId);
                    boolean _status = this.mRemote.transact(10, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method callMediaChangeRequestTimeOut is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void closeDialog(int serial, String callId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(callId);
                    boolean _status = this.mRemote.transact(11, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method closeDialog is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void conference(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(12, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method conference is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void dial(int serial, Dial dialInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dialInfo, 0);
                    boolean _status = this.mRemote.transact(13, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method dial is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void dialRTT(int serial, Dial dialInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dialInfo, 0);
                    boolean _status = this.mRemote.transact(14, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method dialRTT is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void emergencyDial(int serial, Dial dialInfo, int categories, String[] urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dialInfo, 0);
                    _data.writeInt(categories);
                    _data.writeStringArray(urns);
                    _data.writeInt(routing);
                    _data.writeBoolean(hasKnownUserIntentEmergency);
                    _data.writeBoolean(isTesting);
                    boolean _status = this.mRemote.transact(15, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method emergencyDial is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void emergencyDialRTT(int serial, Dial dialInfo, int categories, String[] urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dialInfo, 0);
                    _data.writeInt(categories);
                    _data.writeStringArray(urns);
                    _data.writeInt(routing);
                    _data.writeBoolean(hasKnownUserIntentEmergency);
                    _data.writeBoolean(isTesting);
                    boolean _status = this.mRemote.transact(16, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method emergencyDialRTT is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void enableIms(int serial, boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enabled);
                    boolean _status = this.mRemote.transact(17, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableIms is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void enableLocalHold(int serial, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(18, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableLocalHold is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void enableWiFiParamReport(int serial, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(19, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableWiFiParamReport is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void explicitCallTransfer(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(20, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method explicitCallTransfer is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getCallForwardStatusUri(int serial, CallForwardInfoUri info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(21, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getCallForwardStatusUri is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getCallWaiting(int serial, int serviceClass) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(serviceClass);
                    boolean _status = this.mRemote.transact(22, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getCallWaiting is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getClip(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(23, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getClip is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getClir(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(24, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getClir is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getFacilityLockForApp(int serial, String facility, String password, int serviceClass, String appId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(facility);
                    _data.writeString(password);
                    _data.writeInt(serviceClass);
                    _data.writeString(appId);
                    boolean _status = this.mRemote.transact(25, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getFacilityLockForApp is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsBearerState(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(26, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsBearerState is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsCurrentCalls(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(27, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsCurrentCalls is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsPaniInfo(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(28, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsPaniInfo is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsPcscfAddress(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(29, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsPcscfAddress is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsRegAddress(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(30, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsRegAddress is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsRegistrationState(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(31, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsRegistrationState is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsStackVersion(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(32, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsStackVersion is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsUserAgent(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(33, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsUserAgent is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsVoiceCallAvailability(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(34, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsVoiceCallAvailability is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getLastCallFailCause(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(35, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getLastCallFailCause is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getPAU(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(36, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getPAU is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getRTTAllowedPLMN(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(37, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getRTTAllowedPLMN is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getSmsBearer(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(38, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSmsBearer is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getSpecialRatcap(int serial, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(value);
                    boolean _status = this.mRemote.transact(39, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSpecialRatcap is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getSrvccCapbility(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(40, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSrvccCapbility is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getVideoResolution(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(41, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getVideoResolution is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getVoLTEAllowedPLMN(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(42, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getVoLTEAllowedPLMN is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void hangup(int serial, int gsmIndex) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(gsmIndex);
                    boolean _status = this.mRemote.transact(43, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangup is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void hangupForegroundResumeBackground(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(44, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangupForegroundResumeBackground is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void hangupWaitingOrBackground(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(45, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangupWaitingOrBackground is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void holdActiveCall(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(46, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method holdActiveCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void initISIM(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(47, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method initISIM is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyDataRouterUpdate(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(48, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyDataRouterUpdate is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyHandoverCallInfo(int serial, String callInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(callInfo);
                    boolean _status = this.mRemote.transact(49, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyHandoverCallInfo is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyImsCallEnd(int serial, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(50, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsCallEnd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyImsHandoverStatusUpdate(int serial, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(51, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsHandoverStatusUpdate is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyImsNetworkInfoChanged(int serial, ImsNetworkInfo networkInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(networkInfo, 0);
                    boolean _status = this.mRemote.transact(52, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsNetworkInfoChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyVoWifiCallStateChanged(int serial, boolean inCall) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(inCall);
                    boolean _status = this.mRemote.transact(53, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiCallStateChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyVoWifiEnable(int serial, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(54, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiEnable is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void notifyVoWifiWhiteList(int serial, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(55, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiWhiteList is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void publishCapabilities(int serial, String pidfXml) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(pidfXml);
                    boolean _status = this.mRemote.transact(56, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method publishCapabilities is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void queryColp(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(57, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method queryColp is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void queryColr(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(58, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method queryColr is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void rejectCall(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(59, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method rejectCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void requestVolteCallMediaChange(int serial, int callID, int mediaRequest) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callID);
                    _data.writeInt(mediaRequest);
                    boolean _status = this.mRemote.transact(60, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method requestVolteCallMediaChange is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void responseAcknowledgement() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    boolean _status = this.mRemote.transact(61, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method responseAcknowledgement is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void responseVolteCallMediaChange(int serial, int callID, boolean isAccept, int videoCallMediaDirection) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callID);
                    _data.writeBoolean(isAccept);
                    _data.writeInt(videoCallMediaDirection);
                    boolean _status = this.mRemote.transact(62, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method responseVolteCallMediaChange is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendDtmf(int serial, String s) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(s);
                    boolean _status = this.mRemote.transact(63, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendDtmf is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendOptionsCapabilityRequest(int serial, String contactUri, String[] optionsCapabilities) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(contactUri);
                    _data.writeStringArray(optionsCapabilities);
                    boolean _status = this.mRemote.transact(64, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendOptionsCapabilityRequest is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendRTTMessage(int serial, String rttMessage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(rttMessage);
                    boolean _status = this.mRemote.transact(65, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendRTTMessage is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendSipMessage(int serial, RcsSipMessage message) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(message, 0);
                    boolean _status = this.mRemote.transact(66, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendSipMessage is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendUssd(int serial, String ussd) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(ussd);
                    boolean _status = this.mRemote.transact(67, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendUssd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void separateConnection(int serial, int gsmIndex) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(gsmIndex);
                    boolean _status = this.mRemote.transact(68, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method separateConnection is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setBarringPassword(int serial, String facility, String oldPassword, String newPassword) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(facility);
                    _data.writeString(oldPassword);
                    _data.writeString(newPassword);
                    boolean _status = this.mRemote.transact(69, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setBarringPassword is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setCallForwardUri(int serial, CallForwardInfoUri info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(70, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCallForwardUri is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setCallWaiting(int serial, boolean enable, int serviceClass) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    _data.writeInt(serviceClass);
                    boolean _status = this.mRemote.transact(71, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCallWaiting is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setCarrierImsUserAgent(int serial, String userAgentName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(userAgentName);
                    boolean _status = this.mRemote.transact(72, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCarrierImsUserAgent is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setClir(int serial, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(73, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setClir is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setFacilityLockForApp(int serial, String facility, boolean lockState, String password, int serviceClass, String appId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(facility);
                    _data.writeBoolean(lockState);
                    _data.writeString(password);
                    _data.writeInt(serviceClass);
                    _data.writeString(appId);
                    boolean _status = this.mRemote.transact(74, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setFacilityLockForApp is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsInitialAttachApn(int serial, DataProfileInfo dataProfileInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dataProfileInfo, 0);
                    boolean _status = this.mRemote.transact(75, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsInitialAttachApn is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsPcscfAddress(int serial, String addr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(addr);
                    boolean _status = this.mRemote.transact(76, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsPcscfAddress is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsRegAddress(int serial, int IPType, String address) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(IPType);
                    _data.writeString(address);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setImsRegAddress, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsRegAddress is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsResponseFunctions(IImsRadioResponse radioResponse, IImsRadioIndication radioIndication) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(radioResponse);
                    _data.writeStrongInterface(radioIndication);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setImsResponseFunctions, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method setImsResponseFunctions is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsSmscAddress(int serial, String smsc) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(smsc);
                    boolean _status = this.mRemote.transact(79, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsSmscAddress is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setImsVoiceCallAvailability(int serial, int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(state);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setImsVoiceCallAvailability, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsVoiceCallAvailability is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setMute(int serial, boolean enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    boolean _status = this.mRemote.transact(81, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setMute is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setPAU(int serial, String PAUstr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(PAUstr);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setPAU, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setPAU is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setRTTChannelEnable(int serial, int enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(enable);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setRTTChannelEnable, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setRTTChannelEnable is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setRTTEnable(int serial, int enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(enable);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setRTTEnable, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setRTTEnable is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setSmsBearer(int serial, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setSmsBearer, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setSmsBearer is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setUceCapabilities(int serial, UceCapabilitiesInfo[] capabilities) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedArray(capabilities, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setUceCapabilities, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setUceCapabilities is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setVideoResolution(int serial, int resolution) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(resolution);
                    boolean _status = this.mRemote.transact(87, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setVideoResolution is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void startDtmf(int serial, String s) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(s);
                    boolean _status = this.mRemote.transact(88, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method startDtmf is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void stopDtmf(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_stopDtmf, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method stopDtmf is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void subscribeForCapabilities(int serial, String[] uris) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeStringArray(uris);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_subscribeForCapabilities, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method subscribeForCapabilities is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void switchWaitingOrHoldingAndActive(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(91, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method switchWaitingOrHoldingAndActive is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void triggerFullNetworkRegistration(int serial, int sipCode, String sipReason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(sipCode);
                    _data.writeString(sipReason);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_triggerFullNetworkRegistration, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method triggerFullNetworkRegistration is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void triggerSipDelegateDeregistration(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_triggerSipDelegateDeregistration, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method triggerSipDelegateDeregistration is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void updateCLIP(int serial, int enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(enable);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_updateCLIP, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method updateCLIP is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void updateSipDelegateRegistration(int serial, String[] featureTagList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeStringArray(featureTagList);
                    boolean _status = this.mRemote.transact(95, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method updateSipDelegateRegistration is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void videoPhoneDial(int serial, VideoPhoneDial dialInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(dialInfo, 0);
                    boolean _status = this.mRemote.transact(96, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method videoPhoneDial is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void volteCallFallBackToVoice(int serial, int callID) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(callID);
                    boolean _status = this.mRemote.transact(97, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method volteCallFallBackToVoice is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setLocalTone(int serial, int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(state);
                    boolean _status = this.mRemote.transact(98, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setLocalTone is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void setupImsDataCall(int serial, int accessNetwork, DataProfileInfoExt dataProfileInfo, boolean roamingAllowed, int reason, LinkAddressExt[] addresses, String[] dnses, int pduSessionId, SliceInfoExt sliceInfo, boolean matchAllRuleAllowed) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(accessNetwork);
                    _data.writeTypedObject(dataProfileInfo, 0);
                    _data.writeBoolean(roamingAllowed);
                    _data.writeInt(reason);
                    _data.writeTypedArray(addresses, 0);
                    _data.writeStringArray(dnses);
                    _data.writeInt(pduSessionId);
                    _data.writeTypedObject(sliceInfo, 0);
                    _data.writeBoolean(matchAllRuleAllowed);
                    boolean _status = this.mRemote.transact(99, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setupImsDataCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void deactivateImsDataCall(int serial, int cid, int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeInt(cid);
                    _data.writeInt(reason);
                    boolean _status = this.mRemote.transact(100, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method deactivateImsDataCall is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getImsEmergencySupport(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(101, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsEmergencySupport is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void getDataChannelCapability(int serial) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    boolean _status = this.mRemote.transact(102, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getDataChannelCapability is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendImsEncryptCallInfo(int serial, ImsCallExtInfo callExtInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(callExtInfo, 0);
                    boolean _status = this.mRemote.transact(103, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendImsEncryptCallInfo is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void enableExceptionEvents(int serial, boolean enable, String eventList, String scenariaList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(enable);
                    _data.writeString(eventList);
                    _data.writeString(scenariaList);
                    boolean _status = this.mRemote.transact(104, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableExceptionEvents is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendSms(int serial, ImsSmsMessage message) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeTypedObject(message, 0);
                    boolean _status = this.mRemote.transact(105, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendSms is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void acknowledgeSms(int serial, boolean success, int cause) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeBoolean(success);
                    _data.writeInt(cause);
                    boolean _status = this.mRemote.transact(106, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method acknowledgeSms is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public void sendCmdAsyncIms(int serial, String cmd) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(serial);
                    _data.writeString(cmd);
                    boolean _status = this.mRemote.transact(107, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendCmdAsyncIms is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public int getInterfaceVersion() throws RemoteException {
                if (this.mCachedVersion == -1) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceVersion, data, reply, 0);
                        reply.readException();
                        this.mCachedVersion = reply.readInt();
                    } finally {
                        reply.recycle();
                        data.recycle();
                    }
                }
                return this.mCachedVersion;
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadio
            public synchronized String getInterfaceHash() throws RemoteException {
                if ("-1".equals(this.mCachedHash)) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceHash, data, reply, 0);
                        reply.readException();
                        this.mCachedHash = reply.readString();
                        reply.recycle();
                        data.recycle();
                    } catch (Throwable th) {
                        reply.recycle();
                        data.recycle();
                        throw th;
                    }
                }
                return this.mCachedHash;
            }
        }

        public int getMaxTransactionId() {
            return TRANSACTION_getInterfaceHash;
        }
    }
}
