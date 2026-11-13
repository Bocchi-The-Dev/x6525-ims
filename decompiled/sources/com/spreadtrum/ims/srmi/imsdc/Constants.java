package com.spreadtrum.ims.srmi.imsdc;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Constants {
    public static final String IMSDC_SRMI_SIM1_NAME = "IMSDC_CPAP_SIM1";
    public static final String IMSDC_SRMI_SIM2_NAME = "IMSDC_CPAP_SIM2";
    public static final int SRMI_TYPE_IMSDC = 0;

    public static class IMSDCAttr {
        public static final String NAME_IMSDC_3GPP_QOS_HINT = "3gpp_qos_hint";
        public static final String NAME_IMSDC_BANDWIDTH = "bandwidth";
        public static final String NAME_IMSDC_CALLID = "callid";
        public static final String NAME_IMSDC_CONTENT = "content";
        public static final String NAME_IMSDC_FINGERPRINT = "fingerprint";
        public static final String NAME_IMSDC_IPADDR_TYPE = "ipaddr_type";
        public static final String NAME_IMSDC_IS_ORDERED = "is_ordered";
        public static final String NAME_IMSDC_IS_REQ_END = "is_req_end";
        public static final String NAME_IMSDC_LABLE = "lable";
        public static final String NAME_IMSDC_LOCAL_IP = "local_ip";
        public static final String NAME_IMSDC_LOCAL_PORT = "local_port";
        public static final String NAME_IMSDC_LOCAL_SCTP_PORT = "local_sctp_port";
        public static final String NAME_IMSDC_LOCAL_SETUP_ROLE = "local_setup_role";
        public static final String NAME_IMSDC_LOCAL_TLS_ID = "local_tls_id";
        public static final String NAME_IMSDC_MAXRETR = "maxretr";
        public static final String NAME_IMSDC_MAXTIME = "maxtime";
        public static final String NAME_IMSDC_MAX_MESSAGE_SIZE = "max_message_size";
        public static final String NAME_IMSDC_MSG_SERIAL_ID = "msg_serial_id";
        public static final String NAME_IMSDC_PRIORITY = "priority";
        public static final String NAME_IMSDC_REMOTE_IP = "remote_ip";
        public static final String NAME_IMSDC_REMOTE_PORT = "remote_port";
        public static final String NAME_IMSDC_REMOTE_SCTP_PORT = "remote_sctp_port";
        public static final String NAME_IMSDC_REMOTE_SETUP_ROLE = "remote_setup_role";
        public static final String NAME_IMSDC_REMOTE_TLS_ID = "remote_tls_id";
        public static final String NAME_IMSDC_STREAMID = "streamid";
        public static final String NAME_IMSDC_SUBPROTOCOL = "subprotocol";
        public static final int TYPE_ID_IMSDC_3GPP_QOS_HINT = 6;
        public static final int TYPE_ID_IMSDC_BANDWIDTH = 12;
        public static final int TYPE_ID_IMSDC_CALLID = 2;
        public static final int TYPE_ID_IMSDC_CONTENT = 25;
        public static final int TYPE_ID_IMSDC_FINGERPRINT = 1;
        public static final int TYPE_ID_IMSDC_IPADDR_TYPE = 14;
        public static final int TYPE_ID_IMSDC_IS_ORDERED = 8;
        public static final int TYPE_ID_IMSDC_IS_REQ_END = 7;
        public static final int TYPE_ID_IMSDC_LABLE = 4;
        public static final int TYPE_ID_IMSDC_LOCAL_IP = 15;
        public static final int TYPE_ID_IMSDC_LOCAL_PORT = 17;
        public static final int TYPE_ID_IMSDC_LOCAL_SCTP_PORT = 19;
        public static final int TYPE_ID_IMSDC_LOCAL_SETUP_ROLE = 23;
        public static final int TYPE_ID_IMSDC_LOCAL_TLS_ID = 21;
        public static final int TYPE_ID_IMSDC_MAXRETR = 9;
        public static final int TYPE_ID_IMSDC_MAXTIME = 10;
        public static final int TYPE_ID_IMSDC_MAX_MESSAGE_SIZE = 13;
        public static final int TYPE_ID_IMSDC_MSG_SERIAL_ID = 0;
        public static final int TYPE_ID_IMSDC_PRIORITY = 11;
        public static final int TYPE_ID_IMSDC_REMOTE_IP = 16;
        public static final int TYPE_ID_IMSDC_REMOTE_PORT = 18;
        public static final int TYPE_ID_IMSDC_REMOTE_SCTP_PORT = 20;
        public static final int TYPE_ID_IMSDC_REMOTE_SETUP_ROLE = 24;
        public static final int TYPE_ID_IMSDC_REMOTE_TLS_ID = 22;
        public static final int TYPE_ID_IMSDC_STREAMID = 3;
        public static final int TYPE_ID_IMSDC_SUBPROTOCOL = 5;
    }

    public static class IMSDCMsgId {
        public static final int MSG_IMSDC_AP_CREATE_DC = 2;
        public static final int MSG_IMSDC_AP_DC_DELETE = 5;
        public static final int MSG_IMSDC_CP_CREATE_DC_FAIL = 3;
        public static final int MSG_IMSDC_CP_DC_ESTABLISHED = 4;
        public static final int MSG_IMSDC_CP_DC_RELEASED = 6;
        public static final int MSG_IMSDC_FINGERPRINT = 1;
    }
}
