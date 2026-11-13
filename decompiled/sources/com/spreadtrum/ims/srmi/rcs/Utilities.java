package com.spreadtrum.ims.srmi.rcs;

import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Utilities {

    public static class RCSSRMsgUpdateRegInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUpdateRegInd() {
            super(1, new String[]{RCSSRAttrFeatureTags.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgRegistrationUpdatedaInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgRegistrationUpdatedaInd() {
            super(2, new String[]{RCSSRAttrRegState.class.getSimpleName(), RCSSRAttrDeregisterReason.class.getSimpleName(), RCSSRAttrFeatureTags.class.getSimpleName(), RCSSRAttrImsConfigInvariable.class.getSimpleName(), RCSSRAttrisCompactFrom.class.getSimpleName(), RCSSRAttrisKeepalive.class.getSimpleName(), RCSSRAttrUdpMaxPayloadSize.class.getSimpleName(), RCSSRAttrUeDefaultPort.class.getSimpleName(), RCSSRAttrServerDefaultPort.class.getSimpleName(), RCSSRAttrisNat.class.getSimpleName(), RCSSRAttrUePublicPortWithNat.class.getSimpleName(), RCSSRAttrisGruu.class.getSimpleName(), RCSSRAttrisIpsec.class.getSimpleName(), RCSSRAttrUeIpsecClientPort.class.getSimpleName(), RCSSRAttrUeIpsecServerPort.class.getSimpleName(), RCSSRAttrUeIpsecOldClientPort.class.getSimpleName(), RCSSRAttrServerIpsecClientPort.class.getSimpleName(), RCSSRAttrServerIpsecServerPort.class.getSimpleName(), RCSSRAttrServerIpsecOldClientPort.class.getSimpleName(), RCSSRAttrProtocolType.class.getSimpleName(), RCSSRAttrUePublicUserId.class.getSimpleName(), RCSSRAttrUePrivateUserId.class.getSimpleName(), RCSSRAttrHomeDomain.class.getSimpleName(), RCSSRAttrImei.class.getSimpleName(), RCSSRAttrIptype.class.getSimpleName(), RCSSRAttrUeDefaultIpaddress.class.getSimpleName(), RCSSRAttrServerDefaultIpaddress.class.getSimpleName(), RCSSRAttrUePublicIpaddressWithNat.class.getSimpleName(), RCSSRAttrUePublicGruu.class.getSimpleName(), RCSSRAttrAuthenticationHeader.class.getSimpleName(), RCSSRAttrAuthenticationNonce.class.getSimpleName(), RCSSRAttrServiceRouteHeader.class.getSimpleName(), RCSSRAttrSecurityVerifyHeader.class.getSimpleName(), RCSSRAttrPathHeader.class.getSimpleName(), RCSSRAttrSipUserAgentHeader.class.getSimpleName(), RCSSRAttrUriUserPart.class.getSimpleName(), RCSSRAttrPAccessNetworkInfoHeader.class.getSimpleName(), RCSSRAttrPLastAccessNetworkInfoHeader.class.getSimpleName(), RCSSRAttrCellularNetworkInfoHeader.class.getSimpleName(), RCSSRAttrPAssociatedUriHeader.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgRegAllInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgRegAllInd() {
            super(3, new String[]{RCSSRAttrInvalid.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgSendSipReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgSendSipReq() {
            super(6, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrSipDelegateId.class.getSimpleName(), RCSSRAttrSipStartLine.class.getSimpleName(), RCSSRAttrSipHeader.class.getSimpleName(), RCSSRAttrSipContent.class.getSimpleName(), RCSSRAttrSipContentLen.class.getSimpleName(), RCSSRAttrSipBranch.class.getSimpleName(), RCSSRAttrSipCallId.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgSendSipRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgSendSipRsp() {
            super(7, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrSipDelegateId.class.getSimpleName(), RCSSRAttrSipBranch.class.getSimpleName(), RCSSRAttrSipFailureReason.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgRecvSipInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgRecvSipInd() {
            super(8, new String[]{RCSSRAttrSipStartLine.class.getSimpleName(), RCSSRAttrSipHeader.class.getSimpleName(), RCSSRAttrSipContent.class.getSimpleName(), RCSSRAttrSipBranch.class.getSimpleName(), RCSSRAttrSipCallId.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgCloseDialogInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgCloseDialogInd() {
            super(9, new String[]{RCSSRAttrSipCallId.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceSendOptionsReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceSendOptionsReq() {
            super(10, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceUri.class.getSimpleName(), RCSSRAttrUceCaps.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceSendOptionsRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceSendOptionsRsp() {
            super(11, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceCommandCode.class.getSimpleName(), RCSSRAttrUceSipResponseCode.class.getSimpleName(), RCSSRAttrUceSipResponseReason.class.getSimpleName(), RCSSRAttrUceCaps.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceRemoteOptionsReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceRemoteOptionsReq() {
            super(12, new String[]{RCSSRAttrUceUri.class.getSimpleName(), RCSSRAttrUceCaps.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceRemoteOptionsRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceRemoteOptionsRsp() {
            super(13, new String[]{RCSSRAttrUceCommandCode.class.getSimpleName(), RCSSRAttrUceSipResponseCode.class.getSimpleName(), RCSSRAttrUceSipResponseReason.class.getSimpleName(), RCSSRAttrUceCaps.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUcePublishReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUcePublishReq() {
            super(14, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUcePidfXml.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUcePublishRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUcePublishRsp() {
            super(15, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceCommandCode.class.getSimpleName(), RCSSRAttrUceSipResponseCode.class.getSimpleName(), RCSSRAttrUceSipResponseReason.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderCause.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderText.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceUnpublishIND extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceUnpublishIND() {
            super(16, new String[]{RCSSRAttrInvalid.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUcePublishUpdatedInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUcePublishUpdatedInd() {
            super(17, new String[]{RCSSRAttrUceSipResponseCode.class.getSimpleName(), RCSSRAttrUceSipResponseReason.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderCause.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderText.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceSubscribeReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceSubscribeReq() {
            super(18, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceUriList.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceSubscribeRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceSubscribeRsp() {
            super(19, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceCommandCode.class.getSimpleName(), RCSSRAttrUceSipResponseCode.class.getSimpleName(), RCSSRAttrUceSipResponseReason.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderCause.class.getSimpleName(), RCSSRAttrUceSipReasonHeaderText.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceNotifyInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceNotifyInd() {
            super(20, new String[]{RCSSRAttrUcePidfXmlList.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceResourceTerminatedInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceResourceTerminatedInd() {
            super(21, new String[]{RCSSRAttrUceRsrTerminatedList.class.getSimpleName(), RCSSRAttrUceRsrTerminatedReason.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgChangeUceConfigReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgChangeUceConfigReq() {
            super(4, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceCapType.class.getSimpleName(), RCSSRAttrUceRadioTech.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgChangeUceConfigRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgChangeUceConfigRsp() {
            super(5, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrUceChangeCapsResult.class.getSimpleName(), RCSSRAttrUceCapType.class.getSimpleName(), RCSSRAttrUceRadioTech.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgUceTerminatedInd extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgUceTerminatedInd() {
            super(22, new String[]{RCSSRAttrUceRsrTerminatedReason.class.getSimpleName(), RCSSRAttrUceRetryAfter.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgGbaBsfAuthReq extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgGbaBsfAuthReq() {
            super(23, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrBsfAuthReqToken.class.getSimpleName(), RCSSRAttrBsfAuthReqAppType.class.getSimpleName(), RCSSRAttrBsfAuthReqNafUrl.class.getSimpleName(), RCSSRAttrBsfAuthReqForceBootStrapping.class.getSimpleName(), RCSSRAttrBsfAuthReqSecProto.class.getSimpleName()});
        }
    }

    public static class RCSSRMsgGbaBsfAuthRsp extends SrmiServiceProxy.SrmiMsg {
        public RCSSRMsgGbaBsfAuthRsp() {
            super(24, new String[]{RCSSRAttrSerialId.class.getSimpleName(), RCSSRAttrBsfAuthRspToken.class.getSimpleName(), RCSSRAttrBsfAuthRspErrorCode.class.getSimpleName(), RCSSRAttrBsfAuthRspKsNaf.class.getSimpleName(), RCSSRAttrBsfAuthRspBtid.class.getSimpleName()});
        }
    }

    public static class RCSSRAttrInvalid extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrInvalid(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_INVALID, 0, 0, value);
        }
    }

    public static class RCSSRAttrFeatureTags extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrFeatureTags(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_FEATURE_TAGS, 1, 2, value);
        }
    }

    public static class RCSSRAttrRegState extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrRegState(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_REG_STATE, 2, 1, value);
        }
    }

    public static class RCSSRAttrDeregisterReason extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrDeregisterReason(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_DEREGISTER_REASON, 3, 1, value);
        }
    }

    public static class RCSSRAttrImsConfigInvariable extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrImsConfigInvariable(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IMS_CONFIG_INVARIABLE, 4, 2, value);
        }
    }

    public static class RCSSRAttrUceCapType extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceCapType(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_CAPS_TYPE, 5, 2, value);
        }
    }

    public static class RCSSRAttrUceRadioTech extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceRadioTech(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_RADIO_TECH, 6, 2, value);
        }
    }

    public static class RCSSRAttrUceChangeCapsResult extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUceChangeCapsResult(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_CHANGE_CAPS_RESULT, 7, 1, value);
        }
    }

    public static class RCSSRAttrSipDelegateId extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrSipDelegateId(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_DELEGATE_ID, 8, 1, value);
        }
    }

    public static class RCSSRAttrSipStartLine extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipStartLine(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_START_LINE, 9, 2, value);
        }
    }

    public static class RCSSRAttrSipHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_HEADER, 10, 2, value);
        }
    }

    public static class RCSSRAttrSipContent extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipContent(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_CONTENT_LEN, 12, 2, value);
        }
    }

    public static class RCSSRAttrSipContentLen extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrSipContentLen(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_CONTENT, 11, 0, value);
        }
    }

    public static class RCSSRAttrSipBranch extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipBranch(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_BRANCH, 13, 2, value);
        }
    }

    public static class RCSSRAttrSipCallId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipCallId(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_CALL_ID, 14, 2, value);
        }
    }

    public static class RCSSRAttrSipFailureReason extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrSipFailureReason(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_FAILURE_REASON, 15, 1, value);
        }
    }

    public static class RCSSRAttrSerialId extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrSerialId(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERIAL_ID, 16, 1, value);
        }
    }

    public static class RCSSRAttrUceUri extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceUri(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_URI, 17, 2, value);
        }
    }

    public static class RCSSRAttrUceCaps extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceCaps(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_CAPS, 18, 2, value);
        }
    }

    public static class RCSSRAttrUceCommandCode extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUceCommandCode(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_COMMAND_CODE, 19, 1, value);
        }
    }

    public static class RCSSRAttrUceSipResponseCode extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUceSipResponseCode(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_SIP_RESPONSE_CODE, 20, 0, value);
        }
    }

    public static class RCSSRAttrUceSipResponseReason extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceSipResponseReason(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_SIP_RESPONSE_REASON, 21, 2, value);
        }
    }

    public static class RCSSRAttrUceSipReasonHeaderCause extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUceSipReasonHeaderCause(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_SIP_REASON_HEADER_CAUSE, 22, 0, value);
        }
    }

    public static class RCSSRAttrUceSipReasonHeaderText extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceSipReasonHeaderText(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_SIP_REASON_HEADER_TEXT, 23, 2, value);
        }
    }

    public static class RCSSRAttrUcePidfXml extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUcePidfXml(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_PIDF_XML, 24, 2, value);
        }
    }

    public static class RCSSRAttrUceUriList extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceUriList(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_URI_LIST, 25, 2, value);
        }
    }

    public static class RCSSRAttrUcePidfXmlList extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUcePidfXmlList(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_PIDF_XML_LIST, 26, 2, value);
        }
    }

    public static class RCSSRAttrUceRetryAfter extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUceRetryAfter(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_RETRY_AFTER, 30, 0, value);
        }
    }

    public static class RCSSRAttrUceRsrTerminatedList extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceRsrTerminatedList(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UCE_RSR_TERMINATED_LIST, 27, 2, value);
        }
    }

    public static class RCSSRAttrUceRsrTerminatedReason extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUceRsrTerminatedReason(String value) {
            super("uce_rsp_terminated_reason", 28, 2, value);
        }
    }

    public static class RCSSRAttrBsfAuthReqToken extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrBsfAuthReqToken(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_RSP_TOKEN, 36, 0, value);
        }
    }

    public static class RCSSRAttrBsfAuthReqAppType extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrBsfAuthReqAppType(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_REQ_APP_TYPE, 32, 1, value);
        }
    }

    public static class RCSSRAttrBsfAuthReqNafUrl extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrBsfAuthReqNafUrl(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_REQ_NAF_URL, 33, 2, value);
        }
    }

    public static class RCSSRAttrBsfAuthReqForceBootStrapping extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrBsfAuthReqForceBootStrapping(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_REQ_FORCE_BOOT_STRAPPING, 34, 1, value);
        }
    }

    public static class RCSSRAttrBsfAuthReqSecProto extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrBsfAuthReqSecProto(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_REQ_SEC_PROTO, 35, 2, value);
        }
    }

    public static class RCSSRAttrBsfAuthRspToken extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrBsfAuthRspToken(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_RSP_TOKEN, 36, 0, value);
        }
    }

    public static class RCSSRAttrBsfAuthRspErrorCode extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrBsfAuthRspErrorCode(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_RSP_ERROR_CODE, 37, 0, value);
        }
    }

    public static class RCSSRAttrBsfAuthRspKsNaf extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrBsfAuthRspKsNaf(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_BSF_AUTH_RSP_KS_NAF, 38, 2, value);
        }
    }

    public static class RCSSRAttrBsfAuthRspBtid extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrBsfAuthRspBtid(String value) {
            super("bsf_auth_rsp_btid", 39, 2, value);
        }
    }

    public static class RCSSRAttrisCompactFrom extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrisCompactFrom(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IS_COMPACT_FORM, 40, 0, value);
        }
    }

    public static class RCSSRAttrisKeepalive extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrisKeepalive(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IS_KEEPALIVE, 41, 0, value);
        }
    }

    public static class RCSSRAttrUdpMaxPayloadSize extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUdpMaxPayloadSize(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UDP_MAX_PAYLOAD_SIZE, 42, 1, value);
        }
    }

    public static class RCSSRAttrUeDefaultPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUeDefaultPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_DEFAULT_PORT, 43, 1, value);
        }
    }

    public static class RCSSRAttrServerDefaultPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrServerDefaultPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVER_DEFAULT_PORT, 44, 1, value);
        }
    }

    public static class RCSSRAttrisNat extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrisNat(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IS_NAT, 45, 1, value);
        }
    }

    public static class RCSSRAttrUePublicPortWithNat extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUePublicPortWithNat(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_PUBLIC_PORT_WITH_NAT, 46, 1, value);
        }
    }

    public static class RCSSRAttrisGruu extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrisGruu(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IS_GRUU, 47, 0, value);
        }
    }

    public static class RCSSRAttrisIpsec extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrisIpsec(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IS_IPSEC, 48, 0, value);
        }
    }

    public static class RCSSRAttrUeIpsecClientPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUeIpsecClientPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_IPSEC_CLIENT_PORT, 49, 1, value);
        }
    }

    public static class RCSSRAttrUeIpsecServerPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUeIpsecServerPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_IPSEC_SERVER_PORT, 50, 1, value);
        }
    }

    public static class RCSSRAttrUeIpsecOldClientPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrUeIpsecOldClientPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_IPSEC_OLD_CLIENT_PORT, 51, 1, value);
        }
    }

    public static class RCSSRAttrServerIpsecClientPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrServerIpsecClientPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVER_IPSEC_CLIENT_PORT, 52, 1, value);
        }
    }

    public static class RCSSRAttrServerIpsecServerPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrServerIpsecServerPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVER_IPSEC_SERVER_PORT, 53, 1, value);
        }
    }

    public static class RCSSRAttrServerIpsecOldClientPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public RCSSRAttrServerIpsecOldClientPort(Integer value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVER_IPSEC_OLD_CLIENT_PORT, 54, 1, value);
        }
    }

    public static class RCSSRAttrProtocolType extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrProtocolType(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_PROTOCOL_TYPE, 55, 2, value);
        }
    }

    public static class RCSSRAttrUePublicUserId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUePublicUserId(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_PUBLIC_USER_ID, 56, 2, value);
        }
    }

    public static class RCSSRAttrUePrivateUserId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUePrivateUserId(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_PRIVATE_USER_ID, 57, 2, value);
        }
    }

    public static class RCSSRAttrHomeDomain extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrHomeDomain(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_HOME_DOMAIN, 58, 2, value);
        }
    }

    public static class RCSSRAttrImei extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrImei(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IMEI, 59, 2, value);
        }
    }

    public static class RCSSRAttrIptype extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrIptype(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_IPTYPE, 60, 2, value);
        }
    }

    public static class RCSSRAttrUeDefaultIpaddress extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUeDefaultIpaddress(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_DEFAULT_IPADDRESS, 61, 2, value);
        }
    }

    public static class RCSSRAttrServerDefaultIpaddress extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrServerDefaultIpaddress(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVER_DEFAULT_IPADDRESS, 62, 2, value);
        }
    }

    public static class RCSSRAttrUePublicIpaddressWithNat extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUePublicIpaddressWithNat(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_PUBLIC_IPADDRESS_WITH_NAT, 63, 2, value);
        }
    }

    public static class RCSSRAttrUePublicGruu extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUePublicGruu(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_UE_PUBLIC_GRUU, 64, 2, value);
        }
    }

    public static class RCSSRAttrAuthenticationHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrAuthenticationHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_AUTHENTICATION_HEADER, 65, 2, value);
        }
    }

    public static class RCSSRAttrAuthenticationNonce extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrAuthenticationNonce(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_AUTHENTICATION_NONCE, 66, 2, value);
        }
    }

    public static class RCSSRAttrServiceRouteHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrServiceRouteHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SERVICE_ROUTE_HEADER, 67, 2, value);
        }
    }

    public static class RCSSRAttrSecurityVerifyHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSecurityVerifyHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SECURITY_VERIFY_HEADER, 68, 2, value);
        }
    }

    public static class RCSSRAttrPathHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrPathHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_PATH_HEADER, 69, 2, value);
        }
    }

    public static class RCSSRAttrSipUserAgentHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrSipUserAgentHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_SIP_USER_AGENT_HEADER, 70, 2, value);
        }
    }

    public static class RCSSRAttrUriUserPart extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrUriUserPart(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_URI_USER_PART, 71, 2, value);
        }
    }

    public static class RCSSRAttrPAccessNetworkInfoHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrPAccessNetworkInfoHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_P_ACCESS_NETWORK_INFO_HEADER, 72, 2, value);
        }
    }

    public static class RCSSRAttrPLastAccessNetworkInfoHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrPLastAccessNetworkInfoHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_P_LAST_ACCESS_NETWORK_INFO_HEADER, 73, 2, value);
        }
    }

    public static class RCSSRAttrCellularNetworkInfoHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrCellularNetworkInfoHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_CELLULAR_NETWORK_INFO_HEADER, 74, 2, value);
        }
    }

    public static class RCSSRAttrPAssociatedUriHeader extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public RCSSRAttrPAssociatedUriHeader(String value) {
            super(Constants.RCSSRAttr.NAME_RCSSR_P_ASSOCIATED_URI_HEADER, 75, 2, value);
        }
    }
}
