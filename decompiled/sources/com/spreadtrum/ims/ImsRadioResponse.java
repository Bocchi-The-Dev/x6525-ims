package com.spreadtrum.ims;

import android.os.AsyncResult;
import android.os.Message;
import com.android.ims.internal.GbaAuthResult;
import com.android.internal.telephony.CommandException;
import com.android.internal.telephony.LastCallFailCause;
import java.util.ArrayList;
import java.util.Collections;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri;
import vendor.sprd.hardware.radio.ims.V1_0.CallVoLTE;
import vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo;
import vendor.sprd.hardware.radio.ims.V1_0.ImsRadioResponseInfo;
import vendor.sprd.hardware.radio.ims.V1_0.LastCallFailCauseInfo;
import vendor.sprd.hardware.radio.ims.V1_1.GbaResult;
import vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse;
import vendor.sprd.hardware.radio.ims.V1_1.OptionsResponseInfo;
import vendor.sprd.hardware.radio.ims.V1_1.PublishAndSubscribeResponseInfo;
import vendor.sprd.hardware.radio.ims.V1_1.UceCapabilitiesResponseInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsRadioResponse extends IImsRadioResponse.Stub {
    ImsRadioInterface mRil;

    public ImsRadioResponse(ImsRadioInterface ril) {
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

    private void responseInts(ImsRadioResponseInfo responseInfo, int... var) {
        ArrayList<Integer> ints = new ArrayList<>();
        for (int i : var) {
            ints.add(Integer.valueOf(i));
        }
        responseIntArrayList(responseInfo, ints);
    }

    private void responseIntArrayList(ImsRadioResponseInfo responseInfo, ArrayList<Integer> var) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            int[] ret = new int[var.size()];
            for (int i = 0; i < var.size(); i++) {
                ret[i] = var.get(i).intValue();
            }
            int i2 = responseInfo.error;
            if (i2 == 0) {
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    private void responseVoid(ImsRadioResponseInfo responseInfo) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, null);
            }
            this.mRil.processResponseDone(rr, responseInfo, (Object) null);
        }
    }

    private void responseString(ImsRadioResponseInfo responseInfo, String str) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, str);
            }
            this.mRil.processResponseDone(rr, responseInfo, str);
        }
    }

    private void responseStrings(ImsRadioResponseInfo responseInfo, String... str) {
        ArrayList<String> strings = new ArrayList<>();
        for (String str2 : str) {
            strings.add(str2);
        }
        responseStringArrayList(this.mRil, responseInfo, strings);
    }

    static void responseStringArrayList(ImsRadioInterface ril, ImsRadioResponseInfo responseInfo, ArrayList<String> strings) {
        RILRequest rr = ril.processResponse(responseInfo);
        if (rr != null) {
            String[] ret = new String[strings.size()];
            for (int i = 0; i < strings.size(); i++) {
                ret[i] = strings.get(i);
            }
            int i2 = responseInfo.error;
            if (i2 == 0) {
                sendMessageResponse(rr.mResult, ret);
            }
            ril.processResponseDone(rr, responseInfo, ret);
        }
    }

    private void responsebootstrapAuthentication(ImsRadioResponseInfo responseInfo, GbaResult result) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            GbaAuthResult ret = null;
            if (responseInfo.error == 0 && result != null) {
                ret = new GbaAuthResult(result.token, result.failureReason, result.gbaKey.getBytes(), result.btId);
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    public void responsetUceCapabilities(ImsRadioResponseInfo responseInfo, ArrayList<UceCapabilitiesResponseInfo> uceCapabilitiesResponse) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            int num = uceCapabilitiesResponse.size();
            ArrayList<SetUceCapabilitiesResult> results = new ArrayList<>(num);
            for (int i = 0; i < num; i++) {
                SetUceCapabilitiesResult result = new SetUceCapabilitiesResult(uceCapabilitiesResponse.get(i).radioTech, uceCapabilitiesResponse.get(i).capabilities, uceCapabilitiesResponse.get(i).reason);
                results.add(result);
            }
            int i2 = responseInfo.error;
            if (i2 == 0) {
                sendMessageResponse(rr.mResult, results);
            }
            this.mRil.processResponseDone(rr, responseInfo, results);
        }
    }

    public void responsePublishAndSubscribe(ImsRadioResponseInfo responseInfo, PublishAndSubscribeResponseInfo response) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            PublishAndSubscribeResult ret = null;
            if (responseInfo.error == 0 && response != null) {
                ret = new PublishAndSubscribeResult(response.code, response.sipCode, response.reason, response.reasonHeaderCause, response.reasonHeaderText);
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    public void responseOptionsCapability(ImsRadioResponseInfo responseInfo, OptionsResponseInfo response) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            OptionsResult ret = null;
            if (responseInfo.error == 0 && response != null) {
                ret = new OptionsResult(response.code, response.sipCode, response.reason, (ArrayList) response.theirCaps.stream().collect(Collectors.toCollection(new Supplier() { // from class: com.spreadtrum.ims.ImsRadioResponse$$ExternalSyntheticLambda0
                    @Override // java.util.function.Supplier
                    public final Object get() {
                        return new ArrayList();
                    }
                })));
                sendMessageResponse(rr.mResult, ret);
            }
            this.mRil.processResponseDone(rr, responseInfo, ret);
        }
    }

    public static void responseInts(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, int... var) {
        ArrayList<Integer> ints = new ArrayList<>();
        for (int i : var) {
            ints.add(Integer.valueOf(i));
        }
        responseIntArrayList(service, ril, responseInfo, ints);
    }

    public static void responseVoid(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo) {
        RILRequest rr = ril.processResponse(1, responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, null);
            }
            ril.processResponseDone(rr, responseInfo, (Object) null);
        }
    }

    public static void responseIntArrayList(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, ArrayList<Integer> var) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            int[] ret = new int[var.size()];
            for (int i = 0; i < var.size(); i++) {
                ret[i] = var.get(i).intValue();
            }
            int i2 = responseInfo.error;
            if (i2 == 0) {
                sendMessageResponse(rr.mResult, ret);
            }
            ril.processResponseDone(rr, responseInfo, ret);
        }
    }

    public static void responseString(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, String str) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, str);
            }
            ril.processResponseDone(rr, responseInfo, str);
        }
    }

    public static void responseStrings(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, String... str) {
        ArrayList<String> strings = new ArrayList<>();
        for (String str2 : str) {
            strings.add(str2);
        }
        responseStringArrayList(service, ril, responseInfo, strings);
    }

    public static void responseStringArrayList(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, ArrayList<String> strings) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null && strings != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, strings);
            }
            ril.processResponseDone(rr, responseInfo, strings);
        }
    }

    public static void responseError(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            Object ret = null;
            if (responseInfo.error == 174) {
                ret = 174;
            }
            CommandException ex = CommandException.fromRilErrno(responseInfo.error);
            if (rr.mResult != null) {
                AsyncResult.forMessage(rr.mResult, ret, ex);
                rr.mResult.sendToTarget();
            }
            ril.processErrorResponseDone(rr, responseInfo.error, responseInfo.type, ret);
        }
    }

    public static void responsebootstrapAuthentication(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, vendor.unisoc.hardware.radio.ims.GbaResult result) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            GbaAuthResult ret = null;
            if (responseInfo.error == 0 && result != null) {
                ret = new GbaAuthResult(result.token, result.failureReason, result.gbaKey.getBytes(), result.btId);
                sendMessageResponse(rr.mResult, ret);
            }
            ril.processResponseDone(rr, responseInfo, ret);
        }
    }

    public static void responsetUceCapabilities(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, vendor.unisoc.hardware.radio.ims.UceCapabilitiesResponseInfo[] uceCapabilitiesResponse) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            int num = uceCapabilitiesResponse.length;
            ArrayList<SetUceCapabilitiesResult> results = new ArrayList<>(num);
            for (int i = 0; i < num; i++) {
                SetUceCapabilitiesResult result = new SetUceCapabilitiesResult(uceCapabilitiesResponse[i].radioTech, uceCapabilitiesResponse[i].capabilities, uceCapabilitiesResponse[i].reason);
                results.add(result);
            }
            int i2 = responseInfo.error;
            if (i2 == 0) {
                sendMessageResponse(rr.mResult, results);
            }
            ril.processResponseDone(rr, responseInfo, results);
        }
    }

    public static void responsePublishAndSubscribe(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, vendor.unisoc.hardware.radio.ims.PublishAndSubscribeResponseInfo response) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            PublishAndSubscribeResult ret = null;
            if (responseInfo.error == 0 && response != null) {
                ret = new PublishAndSubscribeResult(response.code, response.sipCode, response.reason, response.reasonHeaderCause, response.reasonHeaderText);
                sendMessageResponse(rr.mResult, ret);
            }
            ril.processResponseDone(rr, responseInfo, ret);
        }
    }

    public static void responseOptionsCapability(int service, ImsRadioInterface ril, vendor.unisoc.hardware.radio.ims.ImsRadioResponseInfo responseInfo, vendor.unisoc.hardware.radio.ims.OptionsResponseInfo response) {
        RILRequest rr = ril.processResponse(service, responseInfo);
        if (rr != null) {
            OptionsResult ret = null;
            ArrayList<String> list = new ArrayList<>();
            if (responseInfo.error == 0 && response != null) {
                Collections.addAll(list, response.theirCaps);
                ret = new OptionsResult(response.code, response.sipCode, response.reason, list);
                sendMessageResponse(rr.mResult, ret);
            }
            ril.processResponseDone(rr, responseInfo, ret);
        }
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsRegistrationStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) {
        responseInts(imsRadioResponseInfo, z ? 1 : 0, i);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void dialResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void emergencyDialResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void hangupResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void conferenceResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void acceptCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void rejectCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getLastCallFailCauseResponse(ImsRadioResponseInfo responseInfo, LastCallFailCauseInfo fcInfo) {
        responseLastCallFailCauseInfo(responseInfo, fcInfo);
    }

    private void responseLastCallFailCauseInfo(ImsRadioResponseInfo responseInfo, LastCallFailCauseInfo fcInfo) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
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

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void startDtmfResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void sendDtmfResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void stopDtmfResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getClirResponse(ImsRadioResponseInfo responseInfo, int n, int m) {
        responseInts(responseInfo, n, m);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setClirResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getClipResponse(ImsRadioResponseInfo responseInfo, int status) {
        responseInts(responseInfo, status);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i) {
        responseInts(imsRadioResponseInfo, z ? 1 : 0, i);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setCallWaitingResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void separateConnectionResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setMuteResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void explicitCallTransferResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setBarringPasswordResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getFacilityLockForAppResponse(ImsRadioResponseInfo responseInfo, int status) {
        responseInts(responseInfo, status);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setFacilityLockForAppResponse(ImsRadioResponseInfo responseInfo, int retry) {
        responseInts(responseInfo, retry);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void sendUssdResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void initISIMResponse(ImsRadioResponseInfo responseInfo, int response) {
        responseInts(responseInfo, response);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void enableImsResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void videoPhoneDialResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsCurrentCallsResponse(ImsRadioResponseInfo responseInfo, ArrayList<CallVoLTE> calls) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, calls);
            }
            this.mRil.processResponseDone(rr, responseInfo, calls);
        }
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsInitialGroupCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsAddGroupCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsHandoverResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyImsCallEndResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsHoldSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsMuteSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsSilenceSingleCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo responseInfo, int state) {
        responseInts(responseInfo, state);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void queryColpResponse(ImsRadioResponseInfo responseInfo, int result) {
        responseInts(responseInfo, result);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void queryColrResponse(ImsRadioResponseInfo responseInfo, int result) {
        responseInts(responseInfo, result);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void updateCLIPResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getCallForwardStatusUriResponse(ImsRadioResponseInfo responseInfo, ArrayList<CallForwardInfoUri> callForwardInfos) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, callForwardInfos);
            }
            this.mRil.processResponseDone(rr, responseInfo, callForwardInfos);
        }
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setCallForwardUriResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setImsInitialAttachApnResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setImsSmscAddressResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsBearerStateResponse(ImsRadioResponseInfo responseInfo, int state) {
        responseInts(responseInfo, state);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyVoWifiEnableResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyDataRouterUpdateResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyHandoverCallInfoResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setVideoResolutionResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void enableLocalHoldResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void enableWiFiParamReportResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getVideoResolutionResponse(ImsRadioResponseInfo responseInfo, int res) {
        responseInts(responseInfo, res);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getSpecialRatcapResponse(ImsRadioResponseInfo responseInfo, int domain) {
        responseInts(responseInfo, domain);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsPaniInfoResponse(ImsRadioResponseInfo responseInfo, ImsNetworkInfo networkInfo) {
        RILRequest rr = this.mRil.processResponse(responseInfo);
        if (rr != null) {
            if (responseInfo.error == 0) {
                sendMessageResponse(rr.mResult, networkInfo);
            }
            this.mRil.processResponseDone(rr, responseInfo, networkInfo);
        }
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getSrvccCapbilityResponse(ImsRadioResponseInfo responseInfo, int response) {
        responseInts(responseInfo, response);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setImsPcscfAddressResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsPcscfAddressResponse(ImsRadioResponseInfo responseInfo, String addr) {
        responseString(responseInfo, addr);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getPAUResponse(ImsRadioResponseInfo responseInfo, String addr) {
        responseString(responseInfo, addr);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsRegAddressResponse(ImsRadioResponseInfo responseInfo, ArrayList<String> data) {
        responseStringArrayList(this.mRil, responseInfo, data);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setImsRegAddressResponse(ImsRadioResponseInfo info) {
        responseVoid(info);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setSmsBearerResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getSmsBearerResponse(ImsRadioResponseInfo responseInfo, int res) {
        responseInts(responseInfo, res);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo responseInfo, int delta) {
        responseInts(responseInfo, delta);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void holdActiveCallResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setPAUResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setRTTEnableResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getRTTAllowedPLMNResponse(ImsRadioResponseInfo responseInfo, int res) {
        responseInts(responseInfo, res);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void dialRTTResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void emergencyDialRTTResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void setRTTChannelEnableResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void sendRTTMessageResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsUserAgentResponse(ImsRadioResponseInfo responseInfo, String addr) {
        responseString(responseInfo, addr);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void setCarrierImsUserAgentResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void bootstrapAuthenticationResponse(ImsRadioResponseInfo responseInfo, GbaResult gbaResult) {
        responsebootstrapAuthentication(responseInfo, gbaResult);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
    public void getImsStackVersionResponse(ImsRadioResponseInfo responseInfo, int version) {
        responseInts(responseInfo, version);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void setUceCapabilitiesResponse(ImsRadioResponseInfo responseInfo, ArrayList<UceCapabilitiesResponseInfo> uceCapabilitiesResponse) {
        responsetUceCapabilities(responseInfo, uceCapabilitiesResponse);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void publishCapabilitiesResponse(ImsRadioResponseInfo responseInfo, PublishAndSubscribeResponseInfo publishResponse) {
        responsePublishAndSubscribe(responseInfo, publishResponse);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void subscribeForCapabilitiesResponse(ImsRadioResponseInfo responseInfo, PublishAndSubscribeResponseInfo subscribeResponse) {
        responsePublishAndSubscribe(responseInfo, subscribeResponse);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo responseInfo, OptionsResponseInfo optionsResponseInfo) {
        responseOptionsCapability(responseInfo, optionsResponseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void sendSipMessageResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void closeDialogResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }

    @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
    public void setLocalToneResponse(ImsRadioResponseInfo responseInfo) {
        responseVoid(responseInfo);
    }
}
