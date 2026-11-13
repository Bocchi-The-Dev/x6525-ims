package com.spreadtrum.ims;

import android.net.InetAddresses;
import android.net.LinkAddress;
import android.os.AsyncResult;
import android.os.Message;
import android.telephony.Rlog;
import android.telephony.data.EpsQos;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.NrQos;
import android.telephony.data.Qos;
import android.telephony.data.QosBearerFilter;
import android.telephony.data.QosBearerSession;
import android.telephony.data.TrafficDescriptor;
import com.android.ims.internal.DataCallResponse;
import com.android.ims.internal.ImsSmsResponse;
import com.android.internal.telephony.LastCallFailCause;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import vendor.unisoc.hardware.radio.ims.CallForwardInfoUri;
import vendor.unisoc.hardware.radio.ims.CallVoLTE;
import vendor.unisoc.hardware.radio.ims.EpsQosExt;
import vendor.unisoc.hardware.radio.ims.GbaResult;
import vendor.unisoc.hardware.radio.ims.IImsRadioResponse;
import vendor.unisoc.hardware.radio.ims.ImsNetworkInfo;
import vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo;
import vendor.unisoc.hardware.radio.ims.LastCallFailCauseInfo;
import vendor.unisoc.hardware.radio.ims.LinkAddressExt;
import vendor.unisoc.hardware.radio.ims.NrQosExt;
import vendor.unisoc.hardware.radio.ims.OptionsResponseInfo;
import vendor.unisoc.hardware.radio.ims.PublishAndSubscribeResponseInfo;
import vendor.unisoc.hardware.radio.ims.QosBandwidthExt;
import vendor.unisoc.hardware.radio.ims.QosExt;
import vendor.unisoc.hardware.radio.ims.QosFilterExt;
import vendor.unisoc.hardware.radio.ims.QosFilterIpsecSpiExt;
import vendor.unisoc.hardware.radio.ims.QosFilterIpv6FlowLabelExt;
import vendor.unisoc.hardware.radio.ims.QosFilterTypeOfServiceExt;
import vendor.unisoc.hardware.radio.ims.QosSessionExt;
import vendor.unisoc.hardware.radio.ims.SendSmsResult;
import vendor.unisoc.hardware.radio.ims.SetupDataCallResultExt;
import vendor.unisoc.hardware.radio.ims.SliceInfoExt;
import vendor.unisoc.hardware.radio.ims.TrafficDescriptorExt;
import vendor.unisoc.hardware.radio.ims.UceCapabilitiesResponseInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsAidlServiceResponse extends IImsRadioResponse.Stub {
    static final String LOG_TAG = "ImsAidlServiceResponse";
    ImsRadioInterface mRil;

    public ImsAidlServiceResponse(ImsRadioInterface ril) {
        this.mRil = ril;
    }

    static void sendMessageResponse(Message msg, Object ret) {
        if (msg != null) {
            AsyncResult.forMessage(msg, ret, (Throwable) null);
            msg.sendToTarget();
        }
    }

    public void acknowledgeRequest(int serial) {
        this.mRil.processRequestAck(serial);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsRegistrationStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) {
        ImsRadioResponse.responseInts(1, this.mRil, imsRadioResponseInfo, z ? 1 : 0, i);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void dialResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void emergencyDialResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void hangupResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseError(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void conferenceResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void acceptCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void rejectCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getLastCallFailCauseResponse(ImsRadioResponseInfo responseInfo, LastCallFailCauseInfo fcInfo) {
        responseLastCallFailCauseInfo(1, responseInfo, fcInfo);
    }

    private void responseLastCallFailCauseInfo(int service, ImsRadioResponseInfo responseInfo, LastCallFailCauseInfo fcInfo) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            LastCallFailCause ret = new LastCallFailCause();
            ret.causeCode = fcInfo.causeCode;
            ret.vendorCause = fcInfo.vendorCause;
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void startDtmfResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendDtmfResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void stopDtmfResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getClirResponse(ImsRadioResponseInfo responseInfo, int n, int m) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, n, m);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setClirResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getClipResponse(ImsRadioResponseInfo responseInfo, int status) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, status);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) {
        ImsRadioResponse.responseInts(1, this.mRil, imsRadioResponseInfo, z ? 1 : 0, i);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setCallWaitingResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void separateConnectionResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setMuteResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void explicitCallTransferResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setBarringPasswordResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getFacilityLockForAppResponse(ImsRadioResponseInfo responseInfo, int status) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, status);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setFacilityLockForAppResponse(ImsRadioResponseInfo responseInfo, int retry) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, retry);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendUssdResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void initISIMResponse(ImsRadioResponseInfo responseInfo, int response) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, response);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void enableImsResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void videoPhoneDialResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsCurrentCallsResponse(ImsRadioResponseInfo responseInfo, CallVoLTE[] calls) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, calls);
            }
            this.mRil.processResponseDone(rr, responseInfo, calls);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsInitialGroupCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsAddGroupCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsHandoverResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyImsCallEndResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsHoldSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsMuteSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsSilenceSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo responseInfo, int state) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, state);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void queryColpResponse(ImsRadioResponseInfo responseInfo, int result) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, result);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void queryColrResponse(ImsRadioResponseInfo responseInfo, int result) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, result);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void updateCLIPResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getCallForwardStatusUriResponse(ImsRadioResponseInfo responseInfo, CallForwardInfoUri[] callForwardInfos) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        ArrayList<CallForwardInfoUri> callForwardInfoUri = new ArrayList<>(callForwardInfos.length);
        for (CallForwardInfoUri info : callForwardInfos) {
            callForwardInfoUri.add(info);
        }
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, callForwardInfoUri);
            }
            this.mRil.processResponseDone(rr, responseInfo, callForwardInfoUri);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setCallForwardUriResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setImsInitialAttachApnResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setImsSmscAddressResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsBearerStateResponse(ImsRadioResponseInfo responseInfo, int state) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, state);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyVoWifiEnableResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyDataRouterUpdateResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyHandoverCallInfoResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setVideoResolutionResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void enableLocalHoldResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void enableWiFiParamReportResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getVideoResolutionResponse(ImsRadioResponseInfo responseInfo, int res) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, res);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getSpecialRatcapResponse(ImsRadioResponseInfo responseInfo, int domain) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, domain);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsPaniInfoResponse(ImsRadioResponseInfo responseInfo, ImsNetworkInfo networkInfo) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, networkInfo);
            }
            this.mRil.processResponseDone(rr, responseInfo, networkInfo);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getSrvccCapbilityResponse(ImsRadioResponseInfo responseInfo, int response) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, response);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setImsPcscfAddressResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsPcscfAddressResponse(ImsRadioResponseInfo responseInfo, String addr) {
        ImsRadioResponse.responseString(1, this.mRil, responseInfo, addr);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getPAUResponse(ImsRadioResponseInfo responseInfo, String addr) {
        ImsRadioResponse.responseString(1, this.mRil, responseInfo, addr);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsRegAddressResponse(ImsRadioResponseInfo responseInfo, String[] data) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, data);
            }
            this.mRil.processResponseDone(rr, responseInfo, data);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setImsRegAddressResponse(ImsRadioResponseInfo info) {
        ImsRadioResponse.responseVoid(1, this.mRil, info);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setSmsBearerResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getSmsBearerResponse(ImsRadioResponseInfo responseInfo, int res) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, res);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo responseInfo, int delta) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, delta);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void holdActiveCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseError(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setPAUResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setRTTEnableResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getRTTAllowedPLMNResponse(ImsRadioResponseInfo responseInfo, int res) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, res);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void dialRTTResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void emergencyDialRTTResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setRTTChannelEnableResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendRTTMessageResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsUserAgentResponse(ImsRadioResponseInfo responseInfo, String addr) {
        ImsRadioResponse.responseString(1, this.mRil, responseInfo, addr);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setCarrierImsUserAgentResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void bootstrapAuthenticationResponse(ImsRadioResponseInfo responseInfo, GbaResult gbaResult) {
        ImsRadioResponse.responsebootstrapAuthentication(1, this.mRil, responseInfo, gbaResult);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsStackVersionResponse(ImsRadioResponseInfo responseInfo, int version) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, version);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setUceCapabilitiesResponse(ImsRadioResponseInfo responseInfo, UceCapabilitiesResponseInfo[] uceCapabilitiesResponse) {
        ImsRadioResponse.responsetUceCapabilities(1, this.mRil, responseInfo, uceCapabilitiesResponse);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void publishCapabilitiesResponse(ImsRadioResponseInfo responseInfo, PublishAndSubscribeResponseInfo publishResponse) {
        ImsRadioResponse.responsePublishAndSubscribe(1, this.mRil, responseInfo, publishResponse);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void subscribeForCapabilitiesResponse(ImsRadioResponseInfo responseInfo, PublishAndSubscribeResponseInfo subscribeResponse) {
        ImsRadioResponse.responsePublishAndSubscribe(1, this.mRil, responseInfo, subscribeResponse);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo responseInfo, OptionsResponseInfo optionsResponseInfo) {
        ImsRadioResponse.responseOptionsCapability(1, this.mRil, responseInfo, optionsResponseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendSipMessageResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void closeDialogResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setLocalToneResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getImsEmergencySupportResponse(ImsRadioResponseInfo responseInfo, int result) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, result);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void setupImsDataCallResponse(ImsRadioResponseInfo responseInfo, SetupDataCallResultExt setupDataCallResult) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            DataCallResponse response = convertHalDataCallResult(setupDataCallResult);
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, response);
            }
            this.mRil.processResponseDone(rr, responseInfo, response);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void deactivateImsDataCallResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    public static DataCallResponse convertHalDataCallResult(SetupDataCallResultExt result) {
        NetworkSliceInfo networkSliceInfoConvertHalSliceInfo = null;
        if (result == null) {
            return null;
        }
        List<LinkAddress> laList = new ArrayList<>();
        for (LinkAddressExt la : result.addresses) {
            laList.add(convertToLinkAddress(la.address, la.addressProperties, la.deprecationTime, la.expirationTime));
        }
        List<InetAddress> dnsList = new ArrayList<>();
        if (result.dnses != null) {
            for (String str : result.dnses) {
                String dns = str.trim();
                try {
                    InetAddress ia = InetAddresses.parseNumericAddress(dns);
                    dnsList.add(ia);
                } catch (IllegalArgumentException e) {
                    Rlog.e(LOG_TAG, "Unknown dns: " + dns);
                }
            }
        }
        List<InetAddress> gatewayList = new ArrayList<>();
        if (result.gateways != null) {
            for (String str2 : result.gateways) {
                String gateway = str2.trim();
                try {
                    InetAddress ia2 = InetAddresses.parseNumericAddress(gateway);
                    gatewayList.add(ia2);
                } catch (IllegalArgumentException e2) {
                    Rlog.e(LOG_TAG, "Unknown gateway: " + gateway);
                }
            }
        }
        List<InetAddress> pcscfList = new ArrayList<>();
        if (result.pcscf != null) {
            for (String str3 : result.pcscf) {
                String pcscf = str3.trim();
                try {
                    InetAddress ia3 = InetAddresses.parseNumericAddress(pcscf);
                    pcscfList.add(ia3);
                } catch (IllegalArgumentException e3) {
                    Rlog.e(LOG_TAG, "Unknown pcscf: " + pcscf);
                }
            }
        }
        List<QosBearerSession> qosSessions = new ArrayList<>();
        for (QosSessionExt session : result.qosSessions) {
            qosSessions.add(convertHalQosBearerSession(session));
        }
        List<TrafficDescriptor> trafficDescriptors = new ArrayList<>();
        for (TrafficDescriptorExt td : result.trafficDescriptors) {
            try {
                trafficDescriptors.add(convertHalTrafficDescriptor(td));
            } catch (IllegalArgumentException e4) {
                Rlog.e(LOG_TAG, "convertHalDataCallResult: Failed to convert traffic descriptor. e=" + e4);
            }
        }
        DataCallResponse.Builder qosBearerSessions = new DataCallResponse.Builder().setCause(result.cause).setRetryDurationMillis(result.suggestedRetryTime).setId(result.cid).setLinkStatus(result.active).setProtocolType(result.type).setInterfaceName(result.ifname).setAddresses(laList).setDnsAddresses(dnsList).setGatewayAddresses(gatewayList).setPcscfAddresses(pcscfList).setMtu(Math.max(result.mtuV4, result.mtuV6)).setMtuV4(result.mtuV4).setMtuV6(result.mtuV6).setHandoverFailureMode(result.handoverFailureMode).setPduSessionId(result.pduSessionId).setDefaultQos(convertHalQos(result.defaultQos)).setQosBearerSessions(qosSessions);
        if (result.sliceInfo != null) {
            networkSliceInfoConvertHalSliceInfo = convertHalSliceInfo(result.sliceInfo);
        }
        return qosBearerSessions.setSliceInfo(networkSliceInfoConvertHalSliceInfo).setTrafficDescriptors(trafficDescriptors).build();
    }

    private static LinkAddress convertToLinkAddress(String addressString) {
        return convertToLinkAddress(addressString, 0, -1L, -1L);
    }

    private static LinkAddress convertToLinkAddress(String addressString, int properties, long deprecationTime, long expirationTime) {
        String addressString2 = addressString.trim();
        InetAddress address = null;
        int prefixLength = -1;
        try {
            String[] pieces = addressString2.split("/", 2);
            address = InetAddresses.parseNumericAddress(pieces[0]);
            if (pieces.length == 1) {
                prefixLength = address instanceof Inet4Address ? 32 : 128;
            } else if (pieces.length == 2) {
                prefixLength = Integer.parseInt(pieces[1]);
            }
        } catch (ArrayIndexOutOfBoundsException e) {
        } catch (NumberFormatException e2) {
        } catch (IllegalArgumentException e3) {
        } catch (NullPointerException e4) {
        }
        if (address == null || prefixLength == -1) {
            throw new IllegalArgumentException("Invalid link address " + addressString2);
        }
        return new LinkAddress(address, prefixLength, properties, 0, deprecationTime, expirationTime);
    }

    private static Qos convertHalQos(QosExt qos) {
        switch (qos.getTag()) {
            case 1:
                EpsQosExt eps = qos.getEps();
                return new EpsQos(convertHalQosBandwidth(eps.downlink), convertHalQosBandwidth(eps.uplink), eps.qci);
            case 2:
                NrQosExt nr = qos.getNr();
                return new NrQos(convertHalQosBandwidth(nr.downlink), convertHalQosBandwidth(nr.uplink), nr.qfi, nr.fiveQi, nr.averagingWindowMs);
            default:
                return null;
        }
    }

    private static NetworkSliceInfo convertHalSliceInfo(SliceInfoExt si) {
        NetworkSliceInfo.Builder builder = new NetworkSliceInfo.Builder().setSliceServiceType(si.sliceServiceType).setMappedHplmnSliceServiceType(si.mappedHplmnSst);
        if (si.sliceDifferentiator != -1) {
            builder.setSliceDifferentiator(si.sliceDifferentiator).setMappedHplmnSliceDifferentiator(si.mappedHplmnSd);
        }
        return builder.build();
    }

    private static Qos.QosBandwidth convertHalQosBandwidth(QosBandwidthExt bandwidth) {
        return new Qos.QosBandwidth(bandwidth.maxBitrateKbps, bandwidth.guaranteedBitrateKbps);
    }

    private static QosBearerSession convertHalQosBearerSession(QosSessionExt qosSession) {
        List<QosBearerFilter> qosBearerFilters = new ArrayList<>();
        if (qosSession.qosFilters != null) {
            for (QosFilterExt filter : qosSession.qosFilters) {
                qosBearerFilters.add(convertHalQosBearerFilter(filter));
            }
        }
        return new QosBearerSession(qosSession.qosSessionId, convertHalQos(qosSession.qos), qosBearerFilters);
    }

    private static QosBearerFilter convertHalQosBearerFilter(QosFilterExt qosFilter) {
        QosBearerFilter.PortRange localPort;
        QosBearerFilter.PortRange remotePort;
        int tos;
        long flowLabel;
        long spi;
        List<LinkAddress> localAddressList = new ArrayList<>();
        String[] localAddresses = qosFilter.localAddresses;
        if (localAddresses != null) {
            for (String address : localAddresses) {
                localAddressList.add(convertToLinkAddress(address));
            }
        }
        List<LinkAddress> remoteAddressList = new ArrayList<>();
        String[] remoteAddresses = qosFilter.remoteAddresses;
        if (remoteAddresses != null) {
            for (String address2 : remoteAddresses) {
                remoteAddressList.add(convertToLinkAddress(address2));
            }
        }
        if (qosFilter.localPort == null) {
            localPort = null;
        } else {
            QosBearerFilter.PortRange localPort2 = new QosBearerFilter.PortRange(qosFilter.localPort.start, qosFilter.localPort.end);
            localPort = localPort2;
        }
        if (qosFilter.remotePort == null) {
            remotePort = null;
        } else {
            QosBearerFilter.PortRange remotePort2 = new QosBearerFilter.PortRange(qosFilter.remotePort.start, qosFilter.remotePort.end);
            remotePort = remotePort2;
        }
        if (qosFilter.tos != null && qosFilter.tos.getTag() == 1) {
            QosFilterTypeOfServiceExt qosFilterTypeOfServiceExt = qosFilter.tos;
            tos = 1;
        } else {
            tos = -1;
        }
        if (qosFilter.flowLabel != null && qosFilter.flowLabel.getTag() == 1) {
            QosFilterIpv6FlowLabelExt qosFilterIpv6FlowLabelExt = qosFilter.flowLabel;
            flowLabel = 1;
        } else {
            flowLabel = -1;
        }
        if (qosFilter.spi != null && qosFilter.spi.getTag() == 1) {
            QosFilterIpsecSpiExt qosFilterIpsecSpiExt = qosFilter.spi;
            spi = 1;
        } else {
            spi = -1;
        }
        return new QosBearerFilter(localAddressList, remoteAddressList, localPort, remotePort, qosFilter.protocol, tos, flowLabel, spi, qosFilter.direction, qosFilter.precedence);
    }

    private static TrafficDescriptor convertHalTrafficDescriptor(TrafficDescriptorExt td) throws IllegalArgumentException {
        String dnn = td.dnn;
        byte[] osAppId = td.osAppId == null ? null : td.osAppId.osAppId;
        TrafficDescriptor.Builder builder = new TrafficDescriptor.Builder();
        if (dnn != null) {
            builder.setDataNetworkName(dnn);
        }
        if (osAppId != null) {
            builder.setOsAppId(osAppId);
        }
        return builder.build();
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void getDataChannelCapabilityResponse(ImsRadioResponseInfo responseInfo, int delta) {
        ImsRadioResponse.responseInts(1, this.mRil, responseInfo, delta);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendImsEncryptCallInfoResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void enableExceptionEventsResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendSmsResponse(ImsRadioResponseInfo responseInfo, SendSmsResult sms) {
        RILRequest rr = this.mRil.processResponse(1, responseInfo);
        if (rr != null) {
            ImsSmsResponse ret = new ImsSmsResponse(sms.messageRef, sms.ackPDU, sms.errorCode);
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void acknowledgeSmsResponse(ImsRadioResponseInfo responseInfo) {
        ImsRadioResponse.responseVoid(1, this.mRil, responseInfo);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public void sendCmdAsyncImsResponse(ImsRadioResponseInfo responseInfo, String response) {
        ImsRadioResponse.responseString(1, this.mRil, responseInfo, response);
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public String getInterfaceHash() {
        return "70beebfb650e6191eb01f274476db7462ba8633c";
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioResponse
    public int getInterfaceVersion() {
        return 2;
    }
}
