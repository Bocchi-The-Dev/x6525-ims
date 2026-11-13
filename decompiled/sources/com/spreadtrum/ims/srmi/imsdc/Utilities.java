package com.spreadtrum.ims.srmi.imsdc;

import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Utilities {

    public static class IMSDCMsgSendFingerPrinterReq extends SrmiServiceProxy.SrmiMsg {
        public IMSDCMsgSendFingerPrinterReq() {
            super(1, new String[]{IMSDCAttrSerial.class.getSimpleName(), IMSDCAttrFingerPrinter.class.getSimpleName()});
        }
    }

    public static class IMSDCMsgDataChannelNegotiateReq extends SrmiServiceProxy.SrmiMsg {
        public IMSDCMsgDataChannelNegotiateReq() {
            super(2, new String[]{IMSDCAttrSerial.class.getSimpleName(), IMSDCAttrCallId.class.getSimpleName(), IMSDCAttrStreamId.class.getSimpleName(), IMSDCAttrIsOrdered.class.getSimpleName(), IMSDCAttrMaxRetr.class.getSimpleName(), IMSDCAttrMaxTime.class.getSimpleName(), IMSDCAttrPriority.class.getSimpleName(), IMSDCAttrBandWidth.class.getSimpleName(), IMSDCAttrMaxMessageSize.class.getSimpleName(), IMSDCAttrdcLable.class.getSimpleName(), IMSDCAttrSubProtocol.class.getSimpleName(), IMSDCAttr3gppQosHint.class.getSimpleName(), IMSDCAttrContent.class.getSimpleName(), IMSDCAttrIsReqEnd.class.getSimpleName()});
        }
    }

    public static class IMSDCMsgCloseDataChannelReq extends SrmiServiceProxy.SrmiMsg {
        public IMSDCMsgCloseDataChannelReq() {
            super(5, new String[]{IMSDCAttrSerial.class.getSimpleName(), IMSDCAttrCallId.class.getSimpleName(), IMSDCAttrStreamId.class.getSimpleName()});
        }
    }

    public static class IMSDCAttrSerial extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrSerial(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_MSG_SERIAL_ID, 0, 0, value);
        }
    }

    public static class IMSDCAttrFingerPrinter extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrFingerPrinter(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_FINGERPRINT, 1, 2, value);
        }
    }

    public static class IMSDCAttrCallId extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrCallId(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_CALLID, 2, 0, value);
        }
    }

    public static class IMSDCAttrStreamId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrStreamId(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_STREAMID, 3, 2, value);
        }
    }

    public static class IMSDCAttrdcLable extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrdcLable(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LABLE, 4, 2, value);
        }
    }

    public static class IMSDCAttrSubProtocol extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrSubProtocol(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_SUBPROTOCOL, 5, 2, value);
        }
    }

    public static class IMSDCAttr3gppQosHint extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttr3gppQosHint(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_3GPP_QOS_HINT, 6, 2, value);
        }
    }

    public static class IMSDCAttrContent extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrContent(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_CONTENT, 25, 2, value);
        }
    }

    public static class IMSDCAttrIsReqEnd extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrIsReqEnd(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_IS_REQ_END, 7, 1, value);
        }
    }

    public static class IMSDCAttrIsOrdered extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrIsOrdered(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_IS_ORDERED, 8, 1, value);
        }
    }

    public static class IMSDCAttrMaxRetr extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrMaxRetr(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_MAXRETR, 9, 0, value);
        }
    }

    public static class IMSDCAttrMaxTime extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrMaxTime(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_MAXTIME, 10, 0, value);
        }
    }

    public static class IMSDCAttrPriority extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrPriority(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_PRIORITY, 11, 0, value);
        }
    }

    public static class IMSDCAttrBandWidth extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrBandWidth(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_BANDWIDTH, 12, 0, value);
        }
    }

    public static class IMSDCAttrMaxMessageSize extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrMaxMessageSize(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_MAX_MESSAGE_SIZE, 13, 0, value);
        }
    }

    public static class IMSDCAttrIpaddrType extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrIpaddrType(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_IPADDR_TYPE, 14, 0, value);
        }
    }

    public static class IMSDCAttrLocalIp extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrLocalIp(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LOCAL_IP, 15, 2, value);
        }
    }

    public static class IMSDCAttrRemoteIp extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrRemoteIp(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_REMOTE_IP, 16, 2, value);
        }
    }

    public static class IMSDCAttrLocalPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrLocalPort(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LOCAL_PORT, 17, 0, value);
        }
    }

    public static class IMSDCAttrRemotePort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrRemotePort(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_REMOTE_PORT, 18, 0, value);
        }
    }

    public static class IMSDCAttrLocalSctpPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrLocalSctpPort(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LOCAL_SCTP_PORT, 19, 0, value);
        }
    }

    public static class IMSDCAttrRemoteSctpPort extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public IMSDCAttrRemoteSctpPort(Integer value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_REMOTE_SCTP_PORT, 20, 0, value);
        }
    }

    public static class IMSDCAttrLocalTlsId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrLocalTlsId(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LOCAL_TLS_ID, 21, 2, value);
        }
    }

    public static class IMSDCAttrRemoteTlsId extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrRemoteTlsId(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_REMOTE_TLS_ID, 22, 2, value);
        }
    }

    public static class IMSDCAttrLocalSetupRole extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrLocalSetupRole(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_LOCAL_SETUP_ROLE, 23, 2, value);
        }
    }

    public static class IMSDCAttrRemoteSetupRole extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public IMSDCAttrRemoteSetupRole(String value) {
            super(Constants.IMSDCAttr.NAME_IMSDC_REMOTE_SETUP_ROLE, 24, 2, value);
        }
    }
}
