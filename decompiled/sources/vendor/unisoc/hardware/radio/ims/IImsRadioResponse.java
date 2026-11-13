package vendor.unisoc.hardware.radio.ims;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadioResponse extends IInterface {
    public static final String DESCRIPTOR = "vendor$unisoc$hardware$radio$ims$IImsRadioResponse".replace('$', '.');
    public static final String HASH = "70beebfb650e6191eb01f274476db7462ba8633c";
    public static final int VERSION = 2;

    void ImsAddGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsHandoverResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsHoldSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsInitialGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsMuteSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void ImsSilenceSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void acceptCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void acknowledgeSmsResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void bootstrapAuthenticationResponse(ImsRadioResponseInfo imsRadioResponseInfo, GbaResult gbaResult) throws RemoteException;

    void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void closeDialogResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void conferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void deactivateImsDataCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void dialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void dialResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void emergencyDialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void emergencyDialResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void enableExceptionEventsResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void enableImsResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void enableLocalHoldResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void enableWiFiParamReportResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void explicitCallTransferResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void getCallForwardStatusUriResponse(ImsRadioResponseInfo imsRadioResponseInfo, CallForwardInfoUri[] callForwardInfoUriArr) throws RemoteException;

    void getCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) throws RemoteException;

    void getClipResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getClirResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i, int i2) throws RemoteException;

    void getDataChannelCapabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getFacilityLockForAppResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getImsBearerStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getImsCurrentCallsResponse(ImsRadioResponseInfo imsRadioResponseInfo, CallVoLTE[] callVoLTEArr) throws RemoteException;

    void getImsEmergencySupportResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getImsPaniInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo, ImsNetworkInfo imsNetworkInfo) throws RemoteException;

    void getImsPcscfAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str) throws RemoteException;

    void getImsRegAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, String[] strArr) throws RemoteException;

    void getImsRegistrationStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) throws RemoteException;

    void getImsStackVersionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str) throws RemoteException;

    void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    void getLastCallFailCauseResponse(ImsRadioResponseInfo imsRadioResponseInfo, LastCallFailCauseInfo lastCallFailCauseInfo) throws RemoteException;

    void getPAUResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str) throws RemoteException;

    void getRTTAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getSmsBearerResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getSpecialRatcapResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getSrvccCapbilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getVideoResolutionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void hangupResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void holdActiveCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void initISIMResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void notifyDataRouterUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyHandoverCallInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyImsCallEndResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyVoWifiEnableResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void publishCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo) throws RemoteException;

    void queryColpResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void queryColrResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void rejectCallResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void sendCmdAsyncImsResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str) throws RemoteException;

    void sendDtmfResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void sendImsEncryptCallInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo imsRadioResponseInfo, OptionsResponseInfo optionsResponseInfo) throws RemoteException;

    void sendRTTMessageResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void sendSipMessageResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void sendSmsResponse(ImsRadioResponseInfo imsRadioResponseInfo, SendSmsResult sendSmsResult) throws RemoteException;

    void sendUssdResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void separateConnectionResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setBarringPasswordResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setCallForwardUriResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setCarrierImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setClirResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setFacilityLockForAppResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i) throws RemoteException;

    void setImsInitialAttachApnResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setImsPcscfAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setImsRegAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setImsSmscAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setLocalToneResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setMuteResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setPAUResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setRTTChannelEnableResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setRTTEnableResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setSmsBearerResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setUceCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, UceCapabilitiesResponseInfo[] uceCapabilitiesResponseInfoArr) throws RemoteException;

    void setVideoResolutionResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setupImsDataCallResponse(ImsRadioResponseInfo imsRadioResponseInfo, SetupDataCallResultExt setupDataCallResultExt) throws RemoteException;

    void startDtmfResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void stopDtmfResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void subscribeForCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo) throws RemoteException;

    void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void updateCLIPResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void videoPhoneDialResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    public static class Default implements IImsRadioResponse {
        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsAddGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsHandoverResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsHoldSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsInitialGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsMuteSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void ImsSilenceSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void acceptCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void bootstrapAuthenticationResponse(ImsRadioResponseInfo info, GbaResult gbaResult) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void closeDialogResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void conferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void dialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void dialResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void emergencyDialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void emergencyDialResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void enableImsResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void enableLocalHoldResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void enableWiFiParamReportResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void explicitCallTransferResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getCallForwardStatusUriResponse(ImsRadioResponseInfo info, CallForwardInfoUri[] callForwardInfos) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getCallWaitingResponse(ImsRadioResponseInfo info, boolean enable, int serviceClass) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getClipResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getClirResponse(ImsRadioResponseInfo info, int n, int m) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getFacilityLockForAppResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsBearerStateResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsCurrentCallsResponse(ImsRadioResponseInfo info, CallVoLTE[] calls) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsPaniInfoResponse(ImsRadioResponseInfo info, ImsNetworkInfo networkInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsPcscfAddressResponse(ImsRadioResponseInfo info, String addr) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsRegAddressResponse(ImsRadioResponseInfo info, String[] data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsRegistrationStateResponse(ImsRadioResponseInfo info, boolean isRegistered, int ratFamily) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsStackVersionResponse(ImsRadioResponseInfo info, int version) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsUserAgentResponse(ImsRadioResponseInfo info, String userAgent) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getLastCallFailCauseResponse(ImsRadioResponseInfo info, LastCallFailCauseInfo failCauseinfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getPAUResponse(ImsRadioResponseInfo info, String pau) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getRTTAllowedPLMNResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getSmsBearerResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getSpecialRatcapResponse(ImsRadioResponseInfo info, int domain) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getSrvccCapbilityResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getVideoResolutionResponse(ImsRadioResponseInfo info, int res) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo info, int delta) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void hangupResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void holdActiveCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void initISIMResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyDataRouterUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyHandoverCallInfoResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyImsCallEndResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyVoWifiEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void publishCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void queryColpResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void queryColrResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void rejectCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo info, OptionsResponseInfo response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendRTTMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendSipMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendUssdResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void separateConnectionResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setBarringPasswordResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setCallForwardUriResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setCallWaitingResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setCarrierImsUserAgentResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setClirResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setFacilityLockForAppResponse(ImsRadioResponseInfo info, int retry) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setImsInitialAttachApnResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setImsPcscfAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setImsRegAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setImsSmscAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setMuteResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setPAUResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setRTTChannelEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setRTTEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setSmsBearerResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setUceCapabilitiesResponse(ImsRadioResponseInfo info, UceCapabilitiesResponseInfo[] response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setVideoResolutionResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void startDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void stopDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void subscribeForCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void updateCLIPResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void videoPhoneDialResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setLocalToneResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void setupImsDataCallResponse(ImsRadioResponseInfo info, SetupDataCallResultExt dcResponse) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void deactivateImsDataCallResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getImsEmergencySupportResponse(ImsRadioResponseInfo info, int support) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void getDataChannelCapabilityResponse(ImsRadioResponseInfo info, int delta) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendImsEncryptCallInfoResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void enableExceptionEventsResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendSmsResponse(ImsRadioResponseInfo info, SendSmsResult sms) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void acknowledgeSmsResponse(ImsRadioResponseInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public void sendCmdAsyncImsResponse(ImsRadioResponseInfo info, String response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsRadioResponse {
        static final int TRANSACTION_ImsAddGroupCallResponse = 1;
        static final int TRANSACTION_ImsEnableLocalConferenceResponse = 2;
        static final int TRANSACTION_ImsHandoverResponse = 3;
        static final int TRANSACTION_ImsHoldSingleCallResponse = 4;
        static final int TRANSACTION_ImsInitialGroupCallResponse = 5;
        static final int TRANSACTION_ImsMuteSingleCallResponse = 6;
        static final int TRANSACTION_ImsSilenceSingleCallResponse = 7;
        static final int TRANSACTION_acceptCallResponse = 8;
        static final int TRANSACTION_acknowledgeSmsResponse = 104;
        static final int TRANSACTION_bootstrapAuthenticationResponse = 9;
        static final int TRANSACTION_callMediaChangeRequestTimeOutResponse = 10;
        static final int TRANSACTION_closeDialogResponse = 11;
        static final int TRANSACTION_conferenceResponse = 12;
        static final int TRANSACTION_deactivateImsDataCallResponse = 98;
        static final int TRANSACTION_dialRTTResponse = 13;
        static final int TRANSACTION_dialResponse = 14;
        static final int TRANSACTION_emergencyDialRTTResponse = 15;
        static final int TRANSACTION_emergencyDialResponse = 16;
        static final int TRANSACTION_enableExceptionEventsResponse = 102;
        static final int TRANSACTION_enableImsResponse = 17;
        static final int TRANSACTION_enableLocalHoldResponse = 18;
        static final int TRANSACTION_enableWiFiParamReportResponse = 19;
        static final int TRANSACTION_explicitCallTransferResponse = 20;
        static final int TRANSACTION_getCallForwardStatusUriResponse = 21;
        static final int TRANSACTION_getCallWaitingResponse = 22;
        static final int TRANSACTION_getClipResponse = 23;
        static final int TRANSACTION_getClirResponse = 24;
        static final int TRANSACTION_getDataChannelCapabilityResponse = 100;
        static final int TRANSACTION_getFacilityLockForAppResponse = 25;
        static final int TRANSACTION_getImsBearerStateResponse = 26;
        static final int TRANSACTION_getImsCurrentCallsResponse = 27;
        static final int TRANSACTION_getImsEmergencySupportResponse = 99;
        static final int TRANSACTION_getImsPaniInfoResponse = 28;
        static final int TRANSACTION_getImsPcscfAddressResponse = 29;
        static final int TRANSACTION_getImsRegAddressResponse = 30;
        static final int TRANSACTION_getImsRegistrationStateResponse = 31;
        static final int TRANSACTION_getImsStackVersionResponse = 32;
        static final int TRANSACTION_getImsUserAgentResponse = 33;
        static final int TRANSACTION_getImsVoiceCallAvailabilityResponse = 34;
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_getLastCallFailCauseResponse = 35;
        static final int TRANSACTION_getPAUResponse = 36;
        static final int TRANSACTION_getRTTAllowedPLMNResponse = 37;
        static final int TRANSACTION_getSmsBearerResponse = 38;
        static final int TRANSACTION_getSpecialRatcapResponse = 39;
        static final int TRANSACTION_getSrvccCapbilityResponse = 40;
        static final int TRANSACTION_getVideoResolutionResponse = 41;
        static final int TRANSACTION_getVoLTEAllowedPLMNResponse = 42;
        static final int TRANSACTION_hangupForegroundResumeBackgroundResponse = 43;
        static final int TRANSACTION_hangupResponse = 44;
        static final int TRANSACTION_hangupWaitingOrBackgroundResponse = 45;
        static final int TRANSACTION_holdActiveCallResponse = 46;
        static final int TRANSACTION_initISIMResponse = 47;
        static final int TRANSACTION_notifyDataRouterUpdateResponse = 48;
        static final int TRANSACTION_notifyHandoverCallInfoResponse = 49;
        static final int TRANSACTION_notifyImsCallEndResponse = 50;
        static final int TRANSACTION_notifyImsHandoverStatusUpdateResponse = 51;
        static final int TRANSACTION_notifyImsNetworkInfoChangedResponse = 52;
        static final int TRANSACTION_notifyVoWifiCallStateChangedResponse = 53;
        static final int TRANSACTION_notifyVoWifiEnableResponse = 54;
        static final int TRANSACTION_notifyVoWifiWhiteListResponse = 55;
        static final int TRANSACTION_publishCapabilitiesResponse = 56;
        static final int TRANSACTION_queryColpResponse = 57;
        static final int TRANSACTION_queryColrResponse = 58;
        static final int TRANSACTION_rejectCallResponse = 59;
        static final int TRANSACTION_requestVolteCallMediaChangeResponse = 60;
        static final int TRANSACTION_responseVolteCallMediaChangeResponse = 61;
        static final int TRANSACTION_sendCmdAsyncImsResponse = 105;
        static final int TRANSACTION_sendDtmfResponse = 62;
        static final int TRANSACTION_sendImsEncryptCallInfoResponse = 101;
        static final int TRANSACTION_sendOptionsCapabilityRequestResponse = 63;
        static final int TRANSACTION_sendRTTMessageResponse = 64;
        static final int TRANSACTION_sendSipMessageResponse = 65;
        static final int TRANSACTION_sendSmsResponse = 103;
        static final int TRANSACTION_sendUssdResponse = 66;
        static final int TRANSACTION_separateConnectionResponse = 67;
        static final int TRANSACTION_setBarringPasswordResponse = 68;
        static final int TRANSACTION_setCallForwardUriResponse = 69;
        static final int TRANSACTION_setCallWaitingResponse = 70;
        static final int TRANSACTION_setCarrierImsUserAgentResponse = 71;
        static final int TRANSACTION_setClirResponse = 72;
        static final int TRANSACTION_setFacilityLockForAppResponse = 73;
        static final int TRANSACTION_setImsInitialAttachApnResponse = 74;
        static final int TRANSACTION_setImsPcscfAddressResponse = 75;
        static final int TRANSACTION_setImsRegAddressResponse = 76;
        static final int TRANSACTION_setImsSmscAddressResponse = 77;
        static final int TRANSACTION_setImsVoiceCallAvailabilityResponse = 78;
        static final int TRANSACTION_setLocalToneResponse = 96;
        static final int TRANSACTION_setMuteResponse = 79;
        static final int TRANSACTION_setPAUResponse = 80;
        static final int TRANSACTION_setRTTChannelEnableResponse = 81;
        static final int TRANSACTION_setRTTEnableResponse = 82;
        static final int TRANSACTION_setSmsBearerResponse = 83;
        static final int TRANSACTION_setUceCapabilitiesResponse = 84;
        static final int TRANSACTION_setVideoResolutionResponse = 85;
        static final int TRANSACTION_setupImsDataCallResponse = 97;
        static final int TRANSACTION_startDtmfResponse = 86;
        static final int TRANSACTION_stopDtmfResponse = 87;
        static final int TRANSACTION_subscribeForCapabilitiesResponse = 88;
        static final int TRANSACTION_switchWaitingOrHoldingAndActiveResponse = 89;
        static final int TRANSACTION_triggerFullNetworkRegistrationResponse = 90;
        static final int TRANSACTION_triggerSipDelegateDeregistrationResponse = 91;
        static final int TRANSACTION_updateCLIPResponse = 92;
        static final int TRANSACTION_updateSipDelegateRegistrationResponse = 93;
        static final int TRANSACTION_videoPhoneDialResponse = 94;
        static final int TRANSACTION_volteCallFallBackToVoiceResponse = 95;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IImsRadioResponse asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IImsRadioResponse)) {
                return (IImsRadioResponse) iin;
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
                    return "ImsAddGroupCallResponse";
                case 2:
                    return "ImsEnableLocalConferenceResponse";
                case 3:
                    return "ImsHandoverResponse";
                case 4:
                    return "ImsHoldSingleCallResponse";
                case 5:
                    return "ImsInitialGroupCallResponse";
                case 6:
                    return "ImsMuteSingleCallResponse";
                case 7:
                    return "ImsSilenceSingleCallResponse";
                case 8:
                    return "acceptCallResponse";
                case 9:
                    return "bootstrapAuthenticationResponse";
                case 10:
                    return "callMediaChangeRequestTimeOutResponse";
                case 11:
                    return "closeDialogResponse";
                case 12:
                    return "conferenceResponse";
                case 13:
                    return "dialRTTResponse";
                case 14:
                    return "dialResponse";
                case 15:
                    return "emergencyDialRTTResponse";
                case 16:
                    return "emergencyDialResponse";
                case 17:
                    return "enableImsResponse";
                case 18:
                    return "enableLocalHoldResponse";
                case 19:
                    return "enableWiFiParamReportResponse";
                case 20:
                    return "explicitCallTransferResponse";
                case 21:
                    return "getCallForwardStatusUriResponse";
                case 22:
                    return "getCallWaitingResponse";
                case 23:
                    return "getClipResponse";
                case 24:
                    return "getClirResponse";
                case 25:
                    return "getFacilityLockForAppResponse";
                case 26:
                    return "getImsBearerStateResponse";
                case 27:
                    return "getImsCurrentCallsResponse";
                case 28:
                    return "getImsPaniInfoResponse";
                case 29:
                    return "getImsPcscfAddressResponse";
                case 30:
                    return "getImsRegAddressResponse";
                case 31:
                    return "getImsRegistrationStateResponse";
                case 32:
                    return "getImsStackVersionResponse";
                case 33:
                    return "getImsUserAgentResponse";
                case 34:
                    return "getImsVoiceCallAvailabilityResponse";
                case 35:
                    return "getLastCallFailCauseResponse";
                case 36:
                    return "getPAUResponse";
                case 37:
                    return "getRTTAllowedPLMNResponse";
                case 38:
                    return "getSmsBearerResponse";
                case 39:
                    return "getSpecialRatcapResponse";
                case 40:
                    return "getSrvccCapbilityResponse";
                case 41:
                    return "getVideoResolutionResponse";
                case 42:
                    return "getVoLTEAllowedPLMNResponse";
                case 43:
                    return "hangupForegroundResumeBackgroundResponse";
                case 44:
                    return "hangupResponse";
                case 45:
                    return "hangupWaitingOrBackgroundResponse";
                case 46:
                    return "holdActiveCallResponse";
                case 47:
                    return "initISIMResponse";
                case 48:
                    return "notifyDataRouterUpdateResponse";
                case 49:
                    return "notifyHandoverCallInfoResponse";
                case 50:
                    return "notifyImsCallEndResponse";
                case 51:
                    return "notifyImsHandoverStatusUpdateResponse";
                case 52:
                    return "notifyImsNetworkInfoChangedResponse";
                case 53:
                    return "notifyVoWifiCallStateChangedResponse";
                case 54:
                    return "notifyVoWifiEnableResponse";
                case 55:
                    return "notifyVoWifiWhiteListResponse";
                case 56:
                    return "publishCapabilitiesResponse";
                case 57:
                    return "queryColpResponse";
                case 58:
                    return "queryColrResponse";
                case 59:
                    return "rejectCallResponse";
                case 60:
                    return "requestVolteCallMediaChangeResponse";
                case 61:
                    return "responseVolteCallMediaChangeResponse";
                case 62:
                    return "sendDtmfResponse";
                case 63:
                    return "sendOptionsCapabilityRequestResponse";
                case 64:
                    return "sendRTTMessageResponse";
                case 65:
                    return "sendSipMessageResponse";
                case 66:
                    return "sendUssdResponse";
                case 67:
                    return "separateConnectionResponse";
                case 68:
                    return "setBarringPasswordResponse";
                case 69:
                    return "setCallForwardUriResponse";
                case 70:
                    return "setCallWaitingResponse";
                case 71:
                    return "setCarrierImsUserAgentResponse";
                case 72:
                    return "setClirResponse";
                case 73:
                    return "setFacilityLockForAppResponse";
                case 74:
                    return "setImsInitialAttachApnResponse";
                case 75:
                    return "setImsPcscfAddressResponse";
                case 76:
                    return "setImsRegAddressResponse";
                case TRANSACTION_setImsSmscAddressResponse /* 77 */:
                    return "setImsSmscAddressResponse";
                case TRANSACTION_setImsVoiceCallAvailabilityResponse /* 78 */:
                    return "setImsVoiceCallAvailabilityResponse";
                case 79:
                    return "setMuteResponse";
                case TRANSACTION_setPAUResponse /* 80 */:
                    return "setPAUResponse";
                case 81:
                    return "setRTTChannelEnableResponse";
                case TRANSACTION_setRTTEnableResponse /* 82 */:
                    return "setRTTEnableResponse";
                case TRANSACTION_setSmsBearerResponse /* 83 */:
                    return "setSmsBearerResponse";
                case TRANSACTION_setUceCapabilitiesResponse /* 84 */:
                    return "setUceCapabilitiesResponse";
                case TRANSACTION_setVideoResolutionResponse /* 85 */:
                    return "setVideoResolutionResponse";
                case TRANSACTION_startDtmfResponse /* 86 */:
                    return "startDtmfResponse";
                case 87:
                    return "stopDtmfResponse";
                case 88:
                    return "subscribeForCapabilitiesResponse";
                case TRANSACTION_switchWaitingOrHoldingAndActiveResponse /* 89 */:
                    return "switchWaitingOrHoldingAndActiveResponse";
                case TRANSACTION_triggerFullNetworkRegistrationResponse /* 90 */:
                    return "triggerFullNetworkRegistrationResponse";
                case 91:
                    return "triggerSipDelegateDeregistrationResponse";
                case TRANSACTION_updateCLIPResponse /* 92 */:
                    return "updateCLIPResponse";
                case TRANSACTION_updateSipDelegateRegistrationResponse /* 93 */:
                    return "updateSipDelegateRegistrationResponse";
                case TRANSACTION_videoPhoneDialResponse /* 94 */:
                    return "videoPhoneDialResponse";
                case 95:
                    return "volteCallFallBackToVoiceResponse";
                case 96:
                    return "setLocalToneResponse";
                case 97:
                    return "setupImsDataCallResponse";
                case 98:
                    return "deactivateImsDataCallResponse";
                case 99:
                    return "getImsEmergencySupportResponse";
                case 100:
                    return "getDataChannelCapabilityResponse";
                case 101:
                    return "sendImsEncryptCallInfoResponse";
                case 102:
                    return "enableExceptionEventsResponse";
                case 103:
                    return "sendSmsResponse";
                case 104:
                    return "acknowledgeSmsResponse";
                case 105:
                    return "sendCmdAsyncImsResponse";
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
                    ImsRadioResponseInfo _arg0 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsAddGroupCallResponse(_arg0);
                    return true;
                case 2:
                    ImsRadioResponseInfo _arg1 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsEnableLocalConferenceResponse(_arg1);
                    return true;
                case 3:
                    ImsRadioResponseInfo _arg2 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsHandoverResponse(_arg2);
                    return true;
                case 4:
                    ImsRadioResponseInfo _arg3 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsHoldSingleCallResponse(_arg3);
                    return true;
                case 5:
                    ImsRadioResponseInfo _arg4 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsInitialGroupCallResponse(_arg4);
                    return true;
                case 6:
                    ImsRadioResponseInfo _arg5 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsMuteSingleCallResponse(_arg5);
                    return true;
                case 7:
                    ImsRadioResponseInfo _arg6 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsSilenceSingleCallResponse(_arg6);
                    return true;
                case 8:
                    ImsRadioResponseInfo _arg7 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    acceptCallResponse(_arg7);
                    return true;
                case 9:
                    ImsRadioResponseInfo _arg8 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    GbaResult _arg9 = (GbaResult) data.readTypedObject(GbaResult.CREATOR);
                    data.enforceNoDataAvail();
                    bootstrapAuthenticationResponse(_arg8, _arg9);
                    return true;
                case 10:
                    ImsRadioResponseInfo _arg10 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    callMediaChangeRequestTimeOutResponse(_arg10);
                    return true;
                case 11:
                    ImsRadioResponseInfo _arg11 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    closeDialogResponse(_arg11);
                    return true;
                case 12:
                    ImsRadioResponseInfo _arg12 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    conferenceResponse(_arg12);
                    return true;
                case 13:
                    ImsRadioResponseInfo _arg13 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    dialRTTResponse(_arg13);
                    return true;
                case 14:
                    ImsRadioResponseInfo _arg14 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    dialResponse(_arg14);
                    return true;
                case 15:
                    ImsRadioResponseInfo _arg15 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    emergencyDialRTTResponse(_arg15);
                    return true;
                case 16:
                    ImsRadioResponseInfo _arg16 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    emergencyDialResponse(_arg16);
                    return true;
                case 17:
                    ImsRadioResponseInfo _arg17 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    enableImsResponse(_arg17);
                    return true;
                case 18:
                    ImsRadioResponseInfo _arg18 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    enableLocalHoldResponse(_arg18);
                    return true;
                case 19:
                    ImsRadioResponseInfo _arg19 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    enableWiFiParamReportResponse(_arg19);
                    return true;
                case 20:
                    ImsRadioResponseInfo _arg20 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    explicitCallTransferResponse(_arg20);
                    return true;
                case 21:
                    ImsRadioResponseInfo _arg21 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    CallForwardInfoUri[] _arg22 = (CallForwardInfoUri[]) data.createTypedArray(CallForwardInfoUri.CREATOR);
                    data.enforceNoDataAvail();
                    getCallForwardStatusUriResponse(_arg21, _arg22);
                    return true;
                case 22:
                    ImsRadioResponseInfo _arg23 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    boolean _arg24 = data.readBoolean();
                    int _arg25 = data.readInt();
                    data.enforceNoDataAvail();
                    getCallWaitingResponse(_arg23, _arg24, _arg25);
                    return true;
                case 23:
                    ImsRadioResponseInfo _arg26 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg27 = data.readInt();
                    data.enforceNoDataAvail();
                    getClipResponse(_arg26, _arg27);
                    return true;
                case 24:
                    ImsRadioResponseInfo _arg28 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg29 = data.readInt();
                    int _arg30 = data.readInt();
                    data.enforceNoDataAvail();
                    getClirResponse(_arg28, _arg29, _arg30);
                    return true;
                case 25:
                    ImsRadioResponseInfo _arg31 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg32 = data.readInt();
                    data.enforceNoDataAvail();
                    getFacilityLockForAppResponse(_arg31, _arg32);
                    return true;
                case 26:
                    ImsRadioResponseInfo _arg33 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg34 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsBearerStateResponse(_arg33, _arg34);
                    return true;
                case 27:
                    ImsRadioResponseInfo _arg35 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    CallVoLTE[] _arg36 = (CallVoLTE[]) data.createTypedArray(CallVoLTE.CREATOR);
                    data.enforceNoDataAvail();
                    getImsCurrentCallsResponse(_arg35, _arg36);
                    return true;
                case 28:
                    ImsRadioResponseInfo _arg37 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    ImsNetworkInfo _arg38 = (ImsNetworkInfo) data.readTypedObject(ImsNetworkInfo.CREATOR);
                    data.enforceNoDataAvail();
                    getImsPaniInfoResponse(_arg37, _arg38);
                    return true;
                case 29:
                    ImsRadioResponseInfo _arg39 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    String _arg40 = data.readString();
                    data.enforceNoDataAvail();
                    getImsPcscfAddressResponse(_arg39, _arg40);
                    return true;
                case 30:
                    ImsRadioResponseInfo _arg41 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    String[] _arg42 = data.createStringArray();
                    data.enforceNoDataAvail();
                    getImsRegAddressResponse(_arg41, _arg42);
                    return true;
                case 31:
                    ImsRadioResponseInfo _arg43 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    boolean _arg44 = data.readBoolean();
                    int _arg45 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsRegistrationStateResponse(_arg43, _arg44, _arg45);
                    return true;
                case 32:
                    ImsRadioResponseInfo _arg46 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg47 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsStackVersionResponse(_arg46, _arg47);
                    return true;
                case 33:
                    ImsRadioResponseInfo _arg48 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    String _arg49 = data.readString();
                    data.enforceNoDataAvail();
                    getImsUserAgentResponse(_arg48, _arg49);
                    return true;
                case 34:
                    ImsRadioResponseInfo _arg50 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg51 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsVoiceCallAvailabilityResponse(_arg50, _arg51);
                    return true;
                case 35:
                    ImsRadioResponseInfo _arg52 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    LastCallFailCauseInfo _arg53 = (LastCallFailCauseInfo) data.readTypedObject(LastCallFailCauseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    getLastCallFailCauseResponse(_arg52, _arg53);
                    return true;
                case 36:
                    ImsRadioResponseInfo _arg54 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    String _arg55 = data.readString();
                    data.enforceNoDataAvail();
                    getPAUResponse(_arg54, _arg55);
                    return true;
                case 37:
                    ImsRadioResponseInfo _arg56 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg57 = data.readInt();
                    data.enforceNoDataAvail();
                    getRTTAllowedPLMNResponse(_arg56, _arg57);
                    return true;
                case 38:
                    ImsRadioResponseInfo _arg58 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg59 = data.readInt();
                    data.enforceNoDataAvail();
                    getSmsBearerResponse(_arg58, _arg59);
                    return true;
                case 39:
                    ImsRadioResponseInfo _arg60 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg61 = data.readInt();
                    data.enforceNoDataAvail();
                    getSpecialRatcapResponse(_arg60, _arg61);
                    return true;
                case 40:
                    ImsRadioResponseInfo _arg62 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg63 = data.readInt();
                    data.enforceNoDataAvail();
                    getSrvccCapbilityResponse(_arg62, _arg63);
                    return true;
                case 41:
                    ImsRadioResponseInfo _arg64 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg65 = data.readInt();
                    data.enforceNoDataAvail();
                    getVideoResolutionResponse(_arg64, _arg65);
                    return true;
                case 42:
                    ImsRadioResponseInfo _arg66 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg67 = data.readInt();
                    data.enforceNoDataAvail();
                    getVoLTEAllowedPLMNResponse(_arg66, _arg67);
                    return true;
                case 43:
                    ImsRadioResponseInfo _arg68 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    hangupForegroundResumeBackgroundResponse(_arg68);
                    return true;
                case 44:
                    ImsRadioResponseInfo _arg69 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    hangupResponse(_arg69);
                    return true;
                case 45:
                    ImsRadioResponseInfo _arg70 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    hangupWaitingOrBackgroundResponse(_arg70);
                    return true;
                case 46:
                    ImsRadioResponseInfo _arg71 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    holdActiveCallResponse(_arg71);
                    return true;
                case 47:
                    ImsRadioResponseInfo _arg72 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg73 = data.readInt();
                    data.enforceNoDataAvail();
                    initISIMResponse(_arg72, _arg73);
                    return true;
                case 48:
                    ImsRadioResponseInfo _arg74 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyDataRouterUpdateResponse(_arg74);
                    return true;
                case 49:
                    ImsRadioResponseInfo _arg75 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyHandoverCallInfoResponse(_arg75);
                    return true;
                case 50:
                    ImsRadioResponseInfo _arg76 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyImsCallEndResponse(_arg76);
                    return true;
                case 51:
                    ImsRadioResponseInfo _arg77 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyImsHandoverStatusUpdateResponse(_arg77);
                    return true;
                case 52:
                    ImsRadioResponseInfo _arg78 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyImsNetworkInfoChangedResponse(_arg78);
                    return true;
                case 53:
                    ImsRadioResponseInfo _arg79 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyVoWifiCallStateChangedResponse(_arg79);
                    return true;
                case 54:
                    ImsRadioResponseInfo _arg80 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyVoWifiEnableResponse(_arg80);
                    return true;
                case 55:
                    ImsRadioResponseInfo _arg81 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    notifyVoWifiWhiteListResponse(_arg81);
                    return true;
                case 56:
                    ImsRadioResponseInfo _arg82 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    PublishAndSubscribeResponseInfo _arg83 = (PublishAndSubscribeResponseInfo) data.readTypedObject(PublishAndSubscribeResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    publishCapabilitiesResponse(_arg82, _arg83);
                    return true;
                case 57:
                    ImsRadioResponseInfo _arg84 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg85 = data.readInt();
                    data.enforceNoDataAvail();
                    queryColpResponse(_arg84, _arg85);
                    return true;
                case 58:
                    ImsRadioResponseInfo _arg86 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg87 = data.readInt();
                    data.enforceNoDataAvail();
                    queryColrResponse(_arg86, _arg87);
                    return true;
                case 59:
                    ImsRadioResponseInfo _arg88 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    rejectCallResponse(_arg88);
                    return true;
                case 60:
                    ImsRadioResponseInfo _arg89 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    requestVolteCallMediaChangeResponse(_arg89);
                    return true;
                case 61:
                    ImsRadioResponseInfo _arg90 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    responseVolteCallMediaChangeResponse(_arg90);
                    return true;
                case 62:
                    ImsRadioResponseInfo _arg91 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendDtmfResponse(_arg91);
                    return true;
                case 63:
                    ImsRadioResponseInfo _arg92 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    OptionsResponseInfo _arg93 = (OptionsResponseInfo) data.readTypedObject(OptionsResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendOptionsCapabilityRequestResponse(_arg92, _arg93);
                    return true;
                case 64:
                    ImsRadioResponseInfo _arg94 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendRTTMessageResponse(_arg94);
                    return true;
                case 65:
                    ImsRadioResponseInfo _arg95 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendSipMessageResponse(_arg95);
                    return true;
                case 66:
                    ImsRadioResponseInfo _arg96 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendUssdResponse(_arg96);
                    return true;
                case 67:
                    ImsRadioResponseInfo _arg97 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    separateConnectionResponse(_arg97);
                    return true;
                case 68:
                    ImsRadioResponseInfo _arg98 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setBarringPasswordResponse(_arg98);
                    return true;
                case 69:
                    ImsRadioResponseInfo _arg99 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setCallForwardUriResponse(_arg99);
                    return true;
                case 70:
                    ImsRadioResponseInfo _arg100 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setCallWaitingResponse(_arg100);
                    return true;
                case 71:
                    ImsRadioResponseInfo _arg101 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setCarrierImsUserAgentResponse(_arg101);
                    return true;
                case 72:
                    ImsRadioResponseInfo _arg102 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setClirResponse(_arg102);
                    return true;
                case 73:
                    ImsRadioResponseInfo _arg103 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg104 = data.readInt();
                    data.enforceNoDataAvail();
                    setFacilityLockForAppResponse(_arg103, _arg104);
                    return true;
                case 74:
                    ImsRadioResponseInfo _arg105 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsInitialAttachApnResponse(_arg105);
                    return true;
                case 75:
                    ImsRadioResponseInfo _arg106 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsPcscfAddressResponse(_arg106);
                    return true;
                case 76:
                    ImsRadioResponseInfo _arg107 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsRegAddressResponse(_arg107);
                    return true;
                case TRANSACTION_setImsSmscAddressResponse /* 77 */:
                    ImsRadioResponseInfo _arg108 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsSmscAddressResponse(_arg108);
                    return true;
                case TRANSACTION_setImsVoiceCallAvailabilityResponse /* 78 */:
                    ImsRadioResponseInfo _arg109 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setImsVoiceCallAvailabilityResponse(_arg109);
                    return true;
                case 79:
                    ImsRadioResponseInfo _arg110 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setMuteResponse(_arg110);
                    return true;
                case TRANSACTION_setPAUResponse /* 80 */:
                    ImsRadioResponseInfo _arg111 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setPAUResponse(_arg111);
                    return true;
                case 81:
                    ImsRadioResponseInfo _arg112 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setRTTChannelEnableResponse(_arg112);
                    return true;
                case TRANSACTION_setRTTEnableResponse /* 82 */:
                    ImsRadioResponseInfo _arg113 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setRTTEnableResponse(_arg113);
                    return true;
                case TRANSACTION_setSmsBearerResponse /* 83 */:
                    ImsRadioResponseInfo _arg114 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setSmsBearerResponse(_arg114);
                    return true;
                case TRANSACTION_setUceCapabilitiesResponse /* 84 */:
                    ImsRadioResponseInfo _arg115 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    UceCapabilitiesResponseInfo[] _arg116 = (UceCapabilitiesResponseInfo[]) data.createTypedArray(UceCapabilitiesResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setUceCapabilitiesResponse(_arg115, _arg116);
                    return true;
                case TRANSACTION_setVideoResolutionResponse /* 85 */:
                    ImsRadioResponseInfo _arg117 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setVideoResolutionResponse(_arg117);
                    return true;
                case TRANSACTION_startDtmfResponse /* 86 */:
                    ImsRadioResponseInfo _arg118 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    startDtmfResponse(_arg118);
                    return true;
                case 87:
                    ImsRadioResponseInfo _arg119 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    stopDtmfResponse(_arg119);
                    return true;
                case 88:
                    ImsRadioResponseInfo _arg120 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    PublishAndSubscribeResponseInfo _arg121 = (PublishAndSubscribeResponseInfo) data.readTypedObject(PublishAndSubscribeResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    subscribeForCapabilitiesResponse(_arg120, _arg121);
                    return true;
                case TRANSACTION_switchWaitingOrHoldingAndActiveResponse /* 89 */:
                    ImsRadioResponseInfo _arg122 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    switchWaitingOrHoldingAndActiveResponse(_arg122);
                    return true;
                case TRANSACTION_triggerFullNetworkRegistrationResponse /* 90 */:
                    ImsRadioResponseInfo _arg123 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    triggerFullNetworkRegistrationResponse(_arg123);
                    return true;
                case 91:
                    ImsRadioResponseInfo _arg124 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    triggerSipDelegateDeregistrationResponse(_arg124);
                    return true;
                case TRANSACTION_updateCLIPResponse /* 92 */:
                    ImsRadioResponseInfo _arg125 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    updateCLIPResponse(_arg125);
                    return true;
                case TRANSACTION_updateSipDelegateRegistrationResponse /* 93 */:
                    ImsRadioResponseInfo _arg126 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    updateSipDelegateRegistrationResponse(_arg126);
                    return true;
                case TRANSACTION_videoPhoneDialResponse /* 94 */:
                    ImsRadioResponseInfo _arg127 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    videoPhoneDialResponse(_arg127);
                    return true;
                case 95:
                    ImsRadioResponseInfo _arg128 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    volteCallFallBackToVoiceResponse(_arg128);
                    return true;
                case 96:
                    ImsRadioResponseInfo _arg129 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    setLocalToneResponse(_arg129);
                    return true;
                case 97:
                    ImsRadioResponseInfo _arg130 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    SetupDataCallResultExt _arg131 = (SetupDataCallResultExt) data.readTypedObject(SetupDataCallResultExt.CREATOR);
                    data.enforceNoDataAvail();
                    setupImsDataCallResponse(_arg130, _arg131);
                    return true;
                case 98:
                    ImsRadioResponseInfo _arg132 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    deactivateImsDataCallResponse(_arg132);
                    return true;
                case 99:
                    ImsRadioResponseInfo _arg133 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg134 = data.readInt();
                    data.enforceNoDataAvail();
                    getImsEmergencySupportResponse(_arg133, _arg134);
                    return true;
                case 100:
                    ImsRadioResponseInfo _arg135 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    int _arg136 = data.readInt();
                    data.enforceNoDataAvail();
                    getDataChannelCapabilityResponse(_arg135, _arg136);
                    return true;
                case 101:
                    ImsRadioResponseInfo _arg137 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    sendImsEncryptCallInfoResponse(_arg137);
                    return true;
                case 102:
                    ImsRadioResponseInfo _arg138 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    enableExceptionEventsResponse(_arg138);
                    return true;
                case 103:
                    ImsRadioResponseInfo _arg139 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    SendSmsResult _arg140 = (SendSmsResult) data.readTypedObject(SendSmsResult.CREATOR);
                    data.enforceNoDataAvail();
                    sendSmsResponse(_arg139, _arg140);
                    return true;
                case 104:
                    ImsRadioResponseInfo _arg141 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    acknowledgeSmsResponse(_arg141);
                    return true;
                case 105:
                    ImsRadioResponseInfo _arg142 = (ImsRadioResponseInfo) data.readTypedObject(ImsRadioResponseInfo.CREATOR);
                    String _arg143 = data.readString();
                    data.enforceNoDataAvail();
                    sendCmdAsyncImsResponse(_arg142, _arg143);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsRadioResponse {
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

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsAddGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(1, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsAddGroupCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(2, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsEnableLocalConferenceResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsHandoverResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(3, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHandoverResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsHoldSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(4, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHoldSingleCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsInitialGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(5, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsInitialGroupCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsMuteSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(6, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsMuteSingleCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void ImsSilenceSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(7, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsSilenceSingleCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void acceptCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(8, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method acceptCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void bootstrapAuthenticationResponse(ImsRadioResponseInfo info, GbaResult gbaResult) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(gbaResult, 0);
                    boolean _status = this.mRemote.transact(9, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method bootstrapAuthenticationResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(10, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method callMediaChangeRequestTimeOutResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void closeDialogResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(11, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method closeDialogResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void conferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(12, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method conferenceResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void dialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(13, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method dialRTTResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void dialResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(14, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method dialResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void emergencyDialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(15, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method emergencyDialRTTResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void emergencyDialResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(16, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method emergencyDialResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void enableImsResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(17, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableImsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void enableLocalHoldResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(18, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableLocalHoldResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void enableWiFiParamReportResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(19, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableWiFiParamReportResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void explicitCallTransferResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(20, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method explicitCallTransferResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getCallForwardStatusUriResponse(ImsRadioResponseInfo info, CallForwardInfoUri[] callForwardInfos) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedArray(callForwardInfos, 0);
                    boolean _status = this.mRemote.transact(21, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getCallForwardStatusUriResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getCallWaitingResponse(ImsRadioResponseInfo info, boolean enable, int serviceClass) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeBoolean(enable);
                    _data.writeInt(serviceClass);
                    boolean _status = this.mRemote.transact(22, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getCallWaitingResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getClipResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(23, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getClipResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getClirResponse(ImsRadioResponseInfo info, int n, int m) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(n);
                    _data.writeInt(m);
                    boolean _status = this.mRemote.transact(24, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getClirResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getFacilityLockForAppResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(25, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getFacilityLockForAppResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsBearerStateResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(state);
                    boolean _status = this.mRemote.transact(26, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsBearerStateResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsCurrentCallsResponse(ImsRadioResponseInfo info, CallVoLTE[] calls) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedArray(calls, 0);
                    boolean _status = this.mRemote.transact(27, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsCurrentCallsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsPaniInfoResponse(ImsRadioResponseInfo info, ImsNetworkInfo networkInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(networkInfo, 0);
                    boolean _status = this.mRemote.transact(28, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsPaniInfoResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsPcscfAddressResponse(ImsRadioResponseInfo info, String addr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeString(addr);
                    boolean _status = this.mRemote.transact(29, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsPcscfAddressResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsRegAddressResponse(ImsRadioResponseInfo info, String[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeStringArray(data);
                    boolean _status = this.mRemote.transact(30, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsRegAddressResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsRegistrationStateResponse(ImsRadioResponseInfo info, boolean isRegistered, int ratFamily) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeBoolean(isRegistered);
                    _data.writeInt(ratFamily);
                    boolean _status = this.mRemote.transact(31, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsRegistrationStateResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsStackVersionResponse(ImsRadioResponseInfo info, int version) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(version);
                    boolean _status = this.mRemote.transact(32, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsStackVersionResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsUserAgentResponse(ImsRadioResponseInfo info, String userAgent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeString(userAgent);
                    boolean _status = this.mRemote.transact(33, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsUserAgentResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(state);
                    boolean _status = this.mRemote.transact(34, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsVoiceCallAvailabilityResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getLastCallFailCauseResponse(ImsRadioResponseInfo info, LastCallFailCauseInfo failCauseinfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(failCauseinfo, 0);
                    boolean _status = this.mRemote.transact(35, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getLastCallFailCauseResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getPAUResponse(ImsRadioResponseInfo info, String pau) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeString(pau);
                    boolean _status = this.mRemote.transact(36, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getPAUResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getRTTAllowedPLMNResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(result);
                    boolean _status = this.mRemote.transact(37, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getRTTAllowedPLMNResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getSmsBearerResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(result);
                    boolean _status = this.mRemote.transact(38, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSmsBearerResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getSpecialRatcapResponse(ImsRadioResponseInfo info, int domain) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(domain);
                    boolean _status = this.mRemote.transact(39, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSpecialRatcapResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getSrvccCapbilityResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(response);
                    boolean _status = this.mRemote.transact(40, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getSrvccCapbilityResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getVideoResolutionResponse(ImsRadioResponseInfo info, int res) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(res);
                    boolean _status = this.mRemote.transact(41, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getVideoResolutionResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo info, int delta) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(delta);
                    boolean _status = this.mRemote.transact(42, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getVoLTEAllowedPLMNResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(43, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangupForegroundResumeBackgroundResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void hangupResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(44, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangupResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(45, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method hangupWaitingOrBackgroundResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void holdActiveCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(46, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method holdActiveCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void initISIMResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(response);
                    boolean _status = this.mRemote.transact(47, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method initISIMResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyDataRouterUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(48, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyDataRouterUpdateResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyHandoverCallInfoResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(49, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyHandoverCallInfoResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyImsCallEndResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(50, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsCallEndResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(51, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsHandoverStatusUpdateResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(52, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyImsNetworkInfoChangedResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(53, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiCallStateChangedResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyVoWifiEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(54, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiEnableResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(55, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyVoWifiWhiteListResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void publishCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(response, 0);
                    boolean _status = this.mRemote.transact(56, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method publishCapabilitiesResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void queryColpResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(result);
                    boolean _status = this.mRemote.transact(57, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method queryColpResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void queryColrResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(result);
                    boolean _status = this.mRemote.transact(58, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method queryColrResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void rejectCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(59, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method rejectCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(60, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method requestVolteCallMediaChangeResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(61, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method responseVolteCallMediaChangeResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(62, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendDtmfResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo info, OptionsResponseInfo response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(response, 0);
                    boolean _status = this.mRemote.transact(63, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendOptionsCapabilityRequestResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendRTTMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(64, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendRTTMessageResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendSipMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(65, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendSipMessageResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendUssdResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(66, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendUssdResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void separateConnectionResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(67, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method separateConnectionResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setBarringPasswordResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(68, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setBarringPasswordResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setCallForwardUriResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(69, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCallForwardUriResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setCallWaitingResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(70, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCallWaitingResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setCarrierImsUserAgentResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(71, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setCarrierImsUserAgentResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setClirResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(72, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setClirResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setFacilityLockForAppResponse(ImsRadioResponseInfo info, int retry) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(retry);
                    boolean _status = this.mRemote.transact(73, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setFacilityLockForAppResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setImsInitialAttachApnResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(74, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsInitialAttachApnResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setImsPcscfAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(75, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsPcscfAddressResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setImsRegAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(76, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsRegAddressResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setImsSmscAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setImsSmscAddressResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsSmscAddressResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setImsVoiceCallAvailabilityResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setImsVoiceCallAvailabilityResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setMuteResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(79, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setMuteResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setPAUResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setPAUResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setPAUResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setRTTChannelEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(81, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setRTTChannelEnableResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setRTTEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setRTTEnableResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setRTTEnableResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setSmsBearerResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setSmsBearerResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setSmsBearerResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setUceCapabilitiesResponse(ImsRadioResponseInfo info, UceCapabilitiesResponseInfo[] response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedArray(response, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setUceCapabilitiesResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setUceCapabilitiesResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setVideoResolutionResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_setVideoResolutionResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setVideoResolutionResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void startDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_startDtmfResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method startDtmfResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void stopDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(87, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method stopDtmfResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void subscribeForCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(response, 0);
                    boolean _status = this.mRemote.transact(88, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method subscribeForCapabilitiesResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_switchWaitingOrHoldingAndActiveResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method switchWaitingOrHoldingAndActiveResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_triggerFullNetworkRegistrationResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method triggerFullNetworkRegistrationResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(91, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method triggerSipDelegateDeregistrationResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void updateCLIPResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_updateCLIPResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method updateCLIPResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_updateSipDelegateRegistrationResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method updateSipDelegateRegistrationResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void videoPhoneDialResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(Stub.TRANSACTION_videoPhoneDialResponse, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method videoPhoneDialResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(95, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method volteCallFallBackToVoiceResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setLocalToneResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(96, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setLocalToneResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void setupImsDataCallResponse(ImsRadioResponseInfo info, SetupDataCallResultExt dcResponse) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(dcResponse, 0);
                    boolean _status = this.mRemote.transact(97, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method setupImsDataCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void deactivateImsDataCallResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(98, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method deactivateImsDataCallResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getImsEmergencySupportResponse(ImsRadioResponseInfo info, int support) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(support);
                    boolean _status = this.mRemote.transact(99, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getImsEmergencySupportResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void getDataChannelCapabilityResponse(ImsRadioResponseInfo info, int delta) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeInt(delta);
                    boolean _status = this.mRemote.transact(100, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method getDataChannelCapabilityResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendImsEncryptCallInfoResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(101, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendImsEncryptCallInfoResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void enableExceptionEventsResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(102, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method enableExceptionEventsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendSmsResponse(ImsRadioResponseInfo info, SendSmsResult sms) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeTypedObject(sms, 0);
                    boolean _status = this.mRemote.transact(103, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendSmsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void acknowledgeSmsResponse(ImsRadioResponseInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(104, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method acknowledgeSmsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
            public void sendCmdAsyncImsResponse(ImsRadioResponseInfo info, String response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeTypedObject(info, 0);
                    _data.writeString(response);
                    boolean _status = this.mRemote.transact(105, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendCmdAsyncImsResponse is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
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

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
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
