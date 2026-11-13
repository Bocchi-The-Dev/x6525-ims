package com.spreadtrum.ims;

import android.net.InetAddresses;
import android.net.Uri;
import android.os.AsyncResult;
import android.telephony.ims.FeatureTagState;
import android.telephony.ims.SipDelegateConfiguration;
import android.telephony.ims.SipMessage;
import android.text.TextUtils;
import com.android.ims.internal.DataCallResponse;
import com.android.internal.telephony.SipMessageParsingUtils;
import com.android.internal.telephony.gsm.SuppServiceNotification;
import com.android.internal.telephony.uicc.IccRefreshResponse;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import vendor.unisoc.hardware.radio.ims.DelegateRegistrationStateInfo;
import vendor.unisoc.hardware.radio.ims.IImsRadioIndication;
import vendor.unisoc.hardware.radio.ims.ImsCallExtInfo;
import vendor.unisoc.hardware.radio.ims.ImsErrorCauseInfo;
import vendor.unisoc.hardware.radio.ims.ImsNetworkInfo;
import vendor.unisoc.hardware.radio.ims.RcsSipMessage;
import vendor.unisoc.hardware.radio.ims.SetupDataCallResultExt;
import vendor.unisoc.hardware.radio.ims.SimRefreshResult;
import vendor.unisoc.hardware.radio.ims.SipDelegateImsConfigurationInfo;
import vendor.unisoc.hardware.radio.ims.SuppSvcNotification;
import vendor.unisoc.hardware.radio.ims.TerminatedReason;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsAidlServiceIndication extends IImsRadioIndication.Stub {
    private static int DELEGATE_REGISTRATION_REGISTERED = 2;
    private static int DELEGATE_REGISTRATION_REGISTERING = 3;
    ImsRadioInterface mRil;

    ImsAidlServiceIndication(ImsRadioInterface ril) {
        this.mRil = ril;
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void radioStateChanged(int type, int radioState) {
        this.mRil.processIndication(1, type);
        int state = getRadioStateFromInt(radioState);
        this.mRil.unsljLogMore(9000, "radioStateChanged: " + state);
        this.mRil.setRadioState(state, false);
    }

    private int getRadioStateFromInt(int radioState) {
        if (radioState == 0) {
            return 0;
        }
        if (radioState == 1) {
            return 2;
        }
        if (radioState != 10) {
            return 0;
        }
        return 1;
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void callStateChanged(int type) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9001);
        this.mRil.mCallStateRegistrants.notifyRegistrants();
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void srvccStateNotify(int type, int state) {
        this.mRil.processIndication(1, type);
        int[] response = {state};
        this.mRil.unsljLogRet(9002, response);
        this.mRil.mSrvccStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, response, (Throwable) null));
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void suppSvcNotify(int i, SuppSvcNotification suppSvcNotification) {
        this.mRil.processIndication(1, i);
        SuppServiceNotification suppServiceNotification = new SuppServiceNotification();
        suppServiceNotification.notificationType = suppSvcNotification.isMT ? 1 : 0;
        suppServiceNotification.code = suppSvcNotification.code;
        suppServiceNotification.index = suppSvcNotification.index;
        suppServiceNotification.type = suppSvcNotification.type;
        suppServiceNotification.number = suppSvcNotification.number;
        this.mRil.unsljLogRet(9003, suppServiceNotification);
        this.mRil.mSsnRegistrants.notifyRegistrants(new AsyncResult((Object) null, suppServiceNotification, (Throwable) null));
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void simRefresh(int type, SimRefreshResult refreshResult) {
        this.mRil.processIndication(1, type);
        IccRefreshResponse response = new IccRefreshResponse();
        response.refreshResult = refreshResult.type;
        response.efId = refreshResult.efId;
        response.aid = refreshResult.aid;
        this.mRil.unsljLogRet(9004, response);
        this.mRil.mIccRefreshRegistrants.notifyRegistrants(new AsyncResult((Object) null, response, (Throwable) null));
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsCallStateChanged(int type) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9005);
        if (this.mRil.mImsCallStateRegistrants != null) {
            this.mRil.mImsCallStateRegistrants.notifyRegistrants();
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsBearerEstablished(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9006, Integer.valueOf(status));
        if (this.mRil.mImsBearerStateRegistrants != null) {
            this.mRil.mImsBearerStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void videoQualityInd(int type, int[] data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9007);
        if (this.mRil.mImsVideoQosRegistrant != null) {
            this.mRil.mImsVideoQosRegistrant.notifyRegistrants(new AsyncResult((Object) null, data, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsNetworkStateChanged(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9008, Integer.valueOf(status));
        if (this.mRil.mImsNetworkStateChangedRegistrants != null) {
            this.mRil.mImsNetworkStateChangedRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsHandoverRequestInd(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9009, Integer.valueOf(status));
        if (this.mRil.mImsHandoverRequestRegistrant != null) {
            this.mRil.mImsHandoverRequestRegistrant.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsHandoverStatusChanged(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9010, Integer.valueOf(status));
        if (this.mRil.mImsHandoverStatusRegistrant != null) {
            this.mRil.mImsHandoverStatusRegistrant.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsNetworkInfoChanged(int type, ImsNetworkInfo nwInfo) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9011);
        if (this.mRil.mImsNetworkInfoRegistrant != null) {
            this.mRil.mImsNetworkInfoRegistrant.notifyRegistrants(new AsyncResult((Object) null, nwInfo, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsRegisterAddressChanged(int type, String[] data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9012);
        if (this.mRil.mImsRegAddressRegistrant != null) {
            this.mRil.mImsRegAddressRegistrant.notifyRegistrants(new AsyncResult((Object) null, data, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsWifiParamInd(int type, int[] data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9013);
        if (this.mRil.mImsWiFiParamRegistrant != null) {
            this.mRil.mImsWiFiParamRegistrant.notifyRegistrants(new AsyncResult((Object) null, data, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsNewSmsStatusReportInd(int indicationType, byte[] pdu) {
        this.mRil.processIndication(1, indicationType);
        this.mRil.unsljLog(9017);
        if (this.mRil.mUnsolImsNewSmsStatusReportRegistrants != null) {
            this.mRil.mUnsolImsNewSmsStatusReportRegistrants.notifyRegistrants(new AsyncResult((Object) null, pdu, (Throwable) null));
        }
    }

    public static byte[] arrayListToByteArray(ArrayList<Byte> bytes) {
        byte[] ret = new byte[bytes.size()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = bytes.get(i).byteValue();
        }
        return ret;
    }

    public static int[] arrayListToPrimitiveArray(ArrayList<Integer> ints) {
        int[] ret = new int[ints.size()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = ints.get(i).intValue();
        }
        return ret;
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsErrorCauseInd(int type, ImsErrorCauseInfo errCauseInfo) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9014);
        if (this.mRil.mUnsolImsErrorCauseRegistrant != null) {
            this.mRil.mUnsolImsErrorCauseRegistrant.notifyRegistrants(new AsyncResult((Object) null, errCauseInfo, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsCsfbVendorCauseInd(int type, String causeCode) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9015, causeCode);
        if (this.mRil.mUnsolImsCsfbVendorCauseRegistrant != null) {
            this.mRil.mUnsolImsCsfbVendorCauseRegistrant.notifyRegistrants(new AsyncResult((Object) null, causeCode, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void earlyMediaInd(int type, int data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9016, Integer.valueOf(data));
        if (this.mRil.mUnsolEarlyMediaRegistrants != null) {
            this.mRil.mUnsolEarlyMediaRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(data), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void holdToneInd(int type, int data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9034, Integer.valueOf(data));
        if (this.mRil.mUnsolHoldToneRegistrants != null) {
            this.mRil.mUnsolHoldToneRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(data), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void RttCPSCapabilityChangeInd(int type, int callId, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9018, Integer.valueOf(status));
        if (this.mRil.mUnsolRttCPSCapabilityChangeRegistrants != null) {
            int[] response = {callId, status};
            this.mRil.mUnsolRttCPSCapabilityChangeRegistrants.notifyRegistrants(new AsyncResult((Object) null, response, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void RttMessageReceived(int type, byte[] msg) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9019, msg);
        if (this.mRil.mUnsolRttMessageReceivedRegistrants != null) {
            this.mRil.mUnsolRttMessageReceivedRegistrants.notifyRegistrants(new AsyncResult((Object) null, msg, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void voWifiAttachStateChangedInd(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9020, Integer.valueOf(status));
        if (this.mRil.mUnsolVoWifiAttachStateRegistrants != null) {
            this.mRil.mUnsolVoWifiAttachStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void IMSHandoverStateChangedInd(int type, int handoverType, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9021, Integer.valueOf(status));
        if (this.mRil.mUnsolImsHandoverStateRegistrants != null) {
            int[] ret = {handoverType, status};
            this.mRil.mUnsolImsHandoverStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, ret, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void airPlaneModeExitRequestInd(int type) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLog(9022);
        if (this.mRil.mUnsolAirPlaneModeExitRegistrants != null) {
            this.mRil.mUnsolAirPlaneModeExitRegistrants.notifyRegistrants();
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void volteEmergencyBearerStateChangedInd(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9023, Integer.valueOf(status));
        if (this.mRil.mUnsolVolteEmergencyBearerStateRegistrants != null) {
            this.mRil.mUnsolVolteEmergencyBearerStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void voWifiEmergencyAttachStateChangedInd(int type, int status) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9024, Integer.valueOf(status));
        if (this.mRil.mUnsolVoWifiEmergencyAttachStateRegistrants != null) {
            this.mRil.mUnsolVoWifiEmergencyAttachStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void onRemoteCapabilitiesDemandInd(int type, String contactUri, String[] remoteCapabilities) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9025, remoteCapabilities);
        if (this.mRil.mUnsolRemoteCapabilitiesRequest != null) {
            Object[] result = {contactUri, remoteCapabilities};
            this.mRil.mUnsolRemoteCapabilitiesRequest.notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void notifyCapabilitiesChangedInd(int type, String[] pidfXmls) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9026, pidfXmls);
        if (this.mRil.mUnsolCapabilitiesChanged != null) {
            this.mRil.mUnsolCapabilitiesChanged.notifyRegistrants(new AsyncResult((Object) null, pidfXmls, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void onResourceTerminatedInd(int type, TerminatedReason[] terminatedReason) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9027, terminatedReason);
        if (this.mRil.mUnsolResourceTerminated != null) {
            this.mRil.mUnsolResourceTerminated.notifyRegistrants(new AsyncResult((Object) null, terminatedReason, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void simMgrSimStatusChangedInd(int type, int data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9032, Integer.valueOf(data));
        if (this.mRil.mUnsolRealSimStateChangedRegistrants != null) {
            this.mRil.mUnsolRealSimStateChangedRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(data), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void onTerminatedInd(int type, String reason, long retryAfterMillisecon) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9028, Long.valueOf(retryAfterMillisecon));
        if (this.mRil.mUnsolTerminated != null) {
            Object[] result = {reason, Long.valueOf(retryAfterMillisecon)};
            this.mRil.mUnsolTerminated.notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void sendSipMessageResultInd(int type, int delegateId, String viaTransactionId, int failCause) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9029, Integer.valueOf(failCause));
        if (this.mRil.mUnsolSendSipMessageResultRegistrants != null) {
            String[] response = {"" + delegateId, viaTransactionId, "" + failCause};
            this.mRil.mUnsolSendSipMessageResultRegistrants.notifyRegistrants(new AsyncResult((Object) null, response, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void receiveSipMessageInd(int type, RcsSipMessage message) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9030, message);
        if (this.mRil.mUnsolReceiveSipMessageRegistrants != null) {
            this.mRil.mUnsolReceiveSipMessageRegistrants.notifyRegistrants(new AsyncResult((Object) null, convertSipMessage(message), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsConfigurationChangedInd(int type, SipDelegateImsConfigurationInfo configInfo) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9031, configInfo);
        if (this.mRil.mUnsolImsConfigurationChangedRegistrants != null) {
            SipDelegateConfiguration config = convertSipDelegateImsConfiguration(configInfo);
            this.mRil.mUnsolImsConfigurationChangedRegistrants.notifyRegistrants(new AsyncResult((Object) null, config, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void featureTagRegistrationChangedInd(int type, DelegateRegistrationStateInfo[] regStateList) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9031, regStateList);
        if (this.mRil.mUnsolFeatureTagRegistrationChangedRegistrants != null) {
            ArrayList<DelegateRegistrationStateInfo> list = new ArrayList<>(regStateList.length);
            Collections.addAll(list, regStateList);
            ArrayList<FeatureTagState> featureTagStates = convertFeatureTagStateList(list);
            this.mRil.mUnsolFeatureTagRegistrationChangedRegistrants.notifyRegistrants(new AsyncResult((Object) null, featureTagStates, (Throwable) null));
        }
    }

    private SipMessage convertSipMessage(RcsSipMessage message) {
        byte[] content = message.content;
        this.mRil.riljLogv("convertSipMessage, viaBranchParam from cp : " + message.viaBranch + "viaBranchParam parsed : " + SipMessageParsingUtils.getTransactionId(message.headerSection) + "callIdParam from cp : " + message.callId + "callIdParam parsed : " + SipMessageParsingUtils.getCallId(message.headerSection));
        return new SipMessage(message.startLine, message.headerSection, content);
    }

    private SipDelegateConfiguration convertSipDelegateImsConfiguration(SipDelegateImsConfigurationInfo configInfo) {
        int transportType;
        if (configInfo.protocl_type != null && configInfo.protocl_type.equals("UDP")) {
            transportType = 0;
        } else {
            transportType = 1;
        }
        SipDelegateConfiguration.Builder builder = new SipDelegateConfiguration.Builder(1L, transportType, getSocketAddr(configInfo.ue_default_ipaddress, configInfo.ue_default_port_int), getSocketAddr(configInfo.server_default_ipaddress, configInfo.server_default_port_int));
        builder.setSipCompactFormEnabled(configInfo.is_compact_form_enabled_bool);
        builder.setSipKeepaliveEnabled(configInfo.is_keepalive_enabled_bool);
        builder.setMaxUdpPayloadSizeBytes(configInfo.udp_max_payload_size_int);
        builder.setPublicUserIdentifier(configInfo.ue_public_user_id);
        builder.setPrivateUserIdentifier(configInfo.ue_private_user_id);
        builder.setHomeDomain(configInfo.home_domain);
        builder.setImei(configInfo.imei);
        builder.setSipAuthenticationHeader(configInfo.auhentication_header);
        builder.setSipAuthenticationNonce(configInfo.authentication_nonce);
        builder.setSipServiceRouteHeader(configInfo.service_route_header);
        builder.setSipPathHeader(configInfo.path_header);
        builder.setSipUserAgentHeader(configInfo.sip_user_agent_header);
        builder.setSipContactUserParameter(configInfo.uri_user_part);
        builder.setSipPaniHeader(configInfo.p_access_network_info_header);
        builder.setSipPlaniHeader(configInfo.p_last_access_network_info_header);
        builder.setSipCniHeader(configInfo.cellular_network_info_header);
        builder.setSipAssociatedUriHeader(configInfo.p_associated_uri_header);
        if (configInfo.is_gruu_enabled_bool && !TextUtils.isEmpty(configInfo.ue_public_gruu)) {
            Uri gruuUri = Uri.parse(configInfo.ue_public_gruu);
            builder.setPublicGruuUri(gruuUri);
        }
        if (configInfo.is_ipsec_enabled_bool) {
            builder.setIpSecConfiguration(new SipDelegateConfiguration.IpSecConfiguration(configInfo.ue_ipsec_client_port_int, configInfo.ue_ipsec_server_port_int, configInfo.ue_ipsec_old_client_port_int, configInfo.server_ipsec_client_port_int, configInfo.server_ipsec_server_port_int, configInfo.server_ipsec_old_client_port_int, configInfo.security_verify_header));
        }
        if (configInfo.is_nat_enabled_bool) {
            builder.setNatSocketAddress(getSocketAddr(configInfo.ue_public_ipaddress_with_nat, configInfo.ue_public_port_with_nat_int));
        }
        return builder.build();
    }

    private InetSocketAddress getSocketAddr(String ipAddr, int port) {
        return new InetSocketAddress(InetAddresses.parseNumericAddress(ipAddr), port);
    }

    private ArrayList<FeatureTagState> convertFeatureTagStateList(ArrayList<DelegateRegistrationStateInfo> regStateList) {
        ArrayList<FeatureTagState> featureTagStateList = new ArrayList<>(regStateList.size());
        for (DelegateRegistrationStateInfo state : regStateList) {
            if (state.state == DELEGATE_REGISTRATION_REGISTERED) {
                featureTagStateList.add(new FeatureTagState(state.featureTag, -1));
            } else if (state.state == DELEGATE_REGISTRATION_REGISTERING) {
                featureTagStateList.add(new FeatureTagState(state.featureTag, -2));
            } else {
                featureTagStateList.add(new FeatureTagState(state.featureTag, state.reason));
            }
        }
        return featureTagStateList;
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void onImsUssd(int type, int modeType, String data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9033, data);
        String[] resp = {"" + modeType, data};
        if (this.mRil.mUnsolOnImsUssdRegistrants != null) {
            this.mRil.mUnsolOnImsUssdRegistrants.notifyRegistrants(new AsyncResult((Object) null, resp, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsCallTextInfoInd(int type, int callId, int tag, int cause, String text) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9037, Integer.valueOf(tag));
        if (this.mRil.mUnsolImsCallTextInforRegistrants != null) {
            String[] ret = {"" + callId, "" + tag, "" + cause, text};
            this.mRil.mUnsolImsCallTextInforRegistrants.notifyRegistrants(new AsyncResult((Object) null, ret, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void subscriberAssociatedUriChangedInd(int type, String[] uris) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9036, uris);
        if (this.mRil.mUnsolSubscriberAssociatedUriChangeRegistrants != null) {
            this.mRil.mUnsolSubscriberAssociatedUriChangeRegistrants.notifyRegistrants(new AsyncResult((Object) null, uris, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ctccAutoSwitchInd(int indicationType, int status) {
        this.mRil.processIndication(1, indicationType);
        this.mRil.unsljLogRet(9035, Integer.valueOf(status));
        if (this.mRil.mUnsolCtccAutoSwitchRegistrants != null) {
            this.mRil.mUnsolCtccAutoSwitchRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(status), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void imsEmergencySupportInd(int type, int support) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9038, Integer.valueOf(support));
        if (this.mRil.mUnsolHoldToneRegistrants != null) {
            this.mRil.mUnsolImsEmergencySupportRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(support), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void imsDataCallListChangedInd(int indicationType, SetupDataCallResultExt[] dcList) {
        this.mRil.processIndication(1, indicationType);
        this.mRil.unsljLogRet(9039, dcList);
        if (dcList != null) {
            ArrayList<DataCallResponse> dataCallResponse = new ArrayList<>(dcList.length);
            for (SetupDataCallResultExt result : dcList) {
                dataCallResponse.add(ImsAidlServiceResponse.convertHalDataCallResult(result));
            }
            if (this.mRil.mUnsolDataCallListChangedRegistrants != null) {
                this.mRil.mUnsolDataCallListChangedRegistrants.notifyRegistrants(new AsyncResult((Object) null, dataCallResponse, (Throwable) null));
                return;
            }
            return;
        }
        this.mRil.riljLog(" The dcList of imsDataCallListChangedInd is null !");
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsPdnRejCauseInd(int type, int cause) {
        this.mRil.processIndication(1, cause);
        this.mRil.unsljLogRet(9040, Integer.valueOf(cause));
        if (this.mRil.mUnsolImsPdnRejCauseRegistrants != null) {
            this.mRil.mUnsolImsPdnRejCauseRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(cause), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void ImsEncryptCallInfoInd(int type, ImsCallExtInfo imsCallExtInfo) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9041, imsCallExtInfo);
        if (this.mRil.mImsEncryptCallInfoRegistrant != null) {
            this.mRil.mImsEncryptCallInfoRegistrant.notifyRegistrants(new AsyncResult((Object) null, imsCallExtInfo, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void exceptionEventsImsInd(int type, String data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9042, data);
        if (this.mRil.mUnsolEnableExceptionEventsRegistrants != null) {
            this.mRil.mUnsolEnableExceptionEventsRegistrants.notifyRegistrants(new AsyncResult((Object) null, data, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void imsCallBarringPwdRequiredInd(int type, int pwdId) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9043, Integer.valueOf(pwdId));
        if (this.mRil.mUnsolImsCbPwdRequiredRegistrants != null) {
            this.mRil.mUnsolImsCbPwdRequiredRegistrants.notifyRegistrants(new AsyncResult((Object) null, Integer.valueOf(pwdId), (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public void unsolAtCmdImsInd(int type, String data) {
        this.mRil.processIndication(1, type);
        this.mRil.unsljLogRet(9044, data);
        if (this.mRil.mUnsolAtCmdImsRegistrants != null) {
            this.mRil.mUnsolAtCmdImsRegistrants.notifyRegistrants(new AsyncResult((Object) null, data, (Throwable) null));
        }
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public String getInterfaceHash() {
        return "70beebfb650e6191eb01f274476db7462ba8633c";
    }

    @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
    public int getInterfaceVersion() {
        return 2;
    }
}
