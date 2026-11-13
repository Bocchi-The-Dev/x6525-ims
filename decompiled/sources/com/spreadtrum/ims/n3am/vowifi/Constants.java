package com.spreadtrum.ims.n3am.vowifi;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Constants {
    public static final String SRMI_NAME_CM = "CMCP_CPAP";
    public static final String SRMI_NAME_CM_SIM1 = "CMCP_CPAP_SIM1";
    public static final String SRMI_NAME_CM_SIM2 = "CMCP_CPAP_SIM2";
    public static final String SRMI_NAME_IKE = "ike-srmi-ap-n3am";
    public static final String SRMI_NAME_IMS = "VoWifi-cpims";
    public static final int SRMI_TYPE_CM = 0;
    public static final int SRMI_TYPE_IKE = 0;
    public static final int SRMI_TYPE_IMS = 0;

    public static class CmAttr {
        public static final int ID_AIRPLANE_MODE = 6;
        public static final int ID_COUNTRY_RSP = 16;
        public static final int ID_OBSERVE_WIFI = 17;
        public static final int ID_PRIMARY_PHONE = 1;
        public static final int ID_SCREEN_STATE = 18;
        public static final int ID_SIM_READY = 0;
        public static final int ID_VIDEO_FIRST_REC_RTP = 15;
        public static final int ID_VIDEO_NO_RTP = 14;
        public static final int ID_VIDEO_QOS_JITTER = 12;
        public static final int ID_VIDEO_QOS_LOSS = 11;
        public static final int ID_VIDEO_QOS_RTT = 13;
        public static final int ID_VOLTE_ENABLED = 5;
        public static final int ID_WFC_ENABLED = 2;
        public static final int ID_WFC_PREF_MODE = 3;
        public static final int ID_WFC_PREF_MODE_ROAMING = 4;
        public static final int ID_WIFI_BSSID = 8;
        public static final int ID_WIFI_DISABLED = 10;
        public static final int ID_WIFI_RSSI_RSP = 224;
        public static final int ID_WIFI_SAME_IP = 9;
        public static final int ID_WIFI_SSID = 20;
        public static final int ID_WIFI_STANDARD = 19;
        public static final int ID_WIFI_STATUS = 7;
        public static final String NAME_AIRPLANE_MODE = "airplane_mode";
        public static final String NAME_COUNTRY_RSP = "country_code_response";
        public static final String NAME_OBSERVE_WIFI = "notify_observe_wifi";
        public static final String NAME_PRIMARY_PHONE = "primary_phone";
        public static final String NAME_SCREEN_STATE = "screen_state";
        public static final String NAME_SIM_READY = "sim_ready";
        public static final String NAME_VIDEO_FIRST_REC_RTP = "video_rtp_received";
        public static final String NAME_VIDEO_NO_RTP = "video_no_rtp";
        public static final String NAME_VIDEO_QOS_JITTER = "video_qos_jitter";
        public static final String NAME_VIDEO_QOS_LOSS = "video_qos_loss";
        public static final String NAME_VIDEO_QOS_RTT = "video_qos_rtt";
        public static final String NAME_VOLTE_ENABLED = "volte_enabled";
        public static final String NAME_WFC_ENABLED = "wfc_enabled";
        public static final String NAME_WFC_PREF_MODE = "wfc_pref_mode";
        public static final String NAME_WFC_PREF_MODE_ROAMING = "wfc_pref_mode_roaming";
        public static final String NAME_WIFI_BSSID = "wifi_bssid";
        public static final String NAME_WIFI_DISABLED = "wifi_disabled";
        public static final String NAME_WIFI_RSSI_RSP = "wifi_rssi_response";
        public static final String NAME_WIFI_SAME_IP = "wifi_ip_same_as_old";
        public static final String NAME_WIFI_SSID = "wifi_SSID";
        public static final String NAME_WIFI_STANDARD = "wifi_standard";
        public static final String NAME_WIFI_STATUS = "wifi_status";
        public static final int START_OBSERVE_WIFI = 1;
        public static final int STOP_OBSERVE_WIFI = 0;
    }

    public static class CmMsgId {
        public static final int IN_BEGIN = 0;
        public static final int NOTIFY_AIRPLANE_MODE = 6;
        public static final int NOTIFY_CARD = 1;
        public static final int NOTIFY_COUNTRY_REQ = 129;
        public static final int NOTIFY_COUNTRY_RSP = 11;
        public static final int NOTIFY_OBSERVE_WIFI_REQ = 130;
        public static final int NOTIFY_POWER_OFF = 7;
        public static final int NOTIFY_PREFER_MODE = 3;
        public static final int NOTIFY_RECONNECT_WIFI_REQ = 132;
        public static final int NOTIFY_SCREEN_STATE = 13;
        public static final int NOTIFY_VIDEO_5S_NO_RTP = 9;
        public static final int NOTIFY_VIDEO_FIRST_RTP = 10;
        public static final int NOTIFY_VIDEO_QOS = 8;
        public static final int NOTIFY_VOLTE_ENABLE = 4;
        public static final int NOTIFY_WFC = 2;
        public static final int NOTIFY_WIFI_RSSI_REQ = 224;
        public static final int NOTIFY_WIFI_RSSI_RSP = 12;
        public static final int NOTIFY_WIFI_STATUS = 5;
        public static final int NOTIFY_WIFI_STATUS_REQ = 131;
        public static final int OUT_BEGIN = 128;
    }

    public static class IkeAttr {
        public static final int ID_CFG_DSCP_AUDIO = 2;
        public static final int ID_CFG_DSCP_IKE = 0;
        public static final int ID_CFG_DSCP_PORT1 = 5;
        public static final int ID_CFG_DSCP_PORT2 = 7;
        public static final int ID_CFG_DSCP_REMOTE_ADDR = 4;
        public static final int ID_CFG_DSCP_SIP = 1;
        public static final int ID_CFG_DSCP_VIDEO = 3;
    }

    public static class IkeMsgId {
        public static final int NOTIFY_EVENT_CFG_DSCP = 0;
        public static final int NOTIFY_EVENT_DEL_DSCP = 1;
    }

    public static class ImsAttr {
        public static final int ID_COUNTRY_RSP = 1;
        public static final String NAME_COUNTRY_RSP = "country_code_response";
    }

    public static class ImsMsgId {
        public static final int NOTIFY_CALL_END_NOTIFY = 3;
        public static final int NOTIFY_CALL_START_NOTIFY = 1;
        public static final int NOTIFY_CALL_TALKING_NOTIFY = 2;
        public static final int NOTIFY_COUNTRY_CODE_REQUEST = 4;
        public static final int NOTIFY_COUNTRY_CODE_RESPONSE = 5;
        public static final int NOTIFY_REGISTER_SUCCESS = 6;
    }
}
