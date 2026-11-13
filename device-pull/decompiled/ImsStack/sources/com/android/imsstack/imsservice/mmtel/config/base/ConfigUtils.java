package com.android.imsstack.imsservice.mmtel.config.base;

import android.util.SparseArray;

/* JADX INFO: loaded from: classes.dex */
public abstract class ConfigUtils {
    private static SparseArray sProvisioningItems;

    public static SparseArray getProvisioningItems() {
        return sProvisioningItems;
    }

    public static ProvisioningItem getProvisioningItem(int i) {
        return (ProvisioningItem) sProvisioningItems.get(i);
    }

    static {
        SparseArray sparseArray = new SparseArray();
        sProvisioningItems = sparseArray;
        sparseArray.put(0, new ProvisioningItem("AMR_CODEC_MODE_SET_VALUES", String.class, null));
        sProvisioningItems.put(1, new ProvisioningItem("AMR_WB_CODEC_MODE_SET_VALUES", String.class, null));
        sProvisioningItems.put(2, new ProvisioningItem("SIP_SESSION_TIMER_SEC", Integer.class, "imsvoice.session_expires_timer_sec_int"));
        sProvisioningItems.put(3, new ProvisioningItem("MINIMUM_SIP_SESSION_EXPIRATION_TIMER_SEC", Integer.class, "imsvoice.minimum_session_expires_timer_sec_int"));
        sProvisioningItems.put(4, new ProvisioningItem("SIP_INVITE_CANCELLATION_TIMER_MS", Integer.class, null));
        sProvisioningItems.put(5, new ProvisioningItem("TRANSITION_TO_LTE_DELAY_MS", Integer.class, null));
        sProvisioningItems.put(6, new ProvisioningItem("ENABLE_SILENT_REDIAL", Boolean.class, null));
        sProvisioningItems.put(7, new ProvisioningItem("T1_TIMER_VALUE_MS", Integer.class, "ims.sip_timer_t1_millis_int"));
        sProvisioningItems.put(8, new ProvisioningItem("T2_TIMER_VALUE_MS", Integer.class, "ims.sip_timer_t2_millis_int"));
        sProvisioningItems.put(9, new ProvisioningItem("TF_TIMER_VALUE_MS", Integer.class, "ims.sip_timer_f_millis_int"));
        sProvisioningItems.put(10, new ProvisioningItem("VOLTE_PROVISIONING_STATUS", Boolean.class, null));
        sProvisioningItems.put(11, new ProvisioningItem("VT_PROVISIONING_STATUS", Boolean.class, null));
        sProvisioningItems.put(12, new ProvisioningItem("REGISTRATION_DOMAIN_NAME", String.class, null));
        sProvisioningItems.put(13, new ProvisioningItem("SMS_FORMAT", Integer.class, "imssms.sms_over_ims_format_int"));
        sProvisioningItems.put(14, new ProvisioningItem("SMS_OVER_IP_ENABLED", Boolean.class, null));
        sProvisioningItems.put(15, new ProvisioningItem("RCS_PUBLISH_TIMER_SEC", Integer.class, null));
        sProvisioningItems.put(16, new ProvisioningItem("RCS_PUBLISH_OFFLINE_AVAILABILITY_TIMER_SEC", Integer.class, null));
        sProvisioningItems.put(17, new ProvisioningItem("RCS_CAPABILITY_DISCOVERY_ENABLED", Boolean.class, null));
        sProvisioningItems.put(18, new ProvisioningItem("RCS_CAPABILITIES_CACHE_EXPIRATION_SEC", Integer.class, null));
        sProvisioningItems.put(19, new ProvisioningItem("RCS_AVAILABILITY_CACHE_EXPIRATION_SEC", Integer.class, null));
        sProvisioningItems.put(20, new ProvisioningItem("RCS_CAPABILITIES_POLL_INTERVAL_SEC", Integer.class, null));
        sProvisioningItems.put(21, new ProvisioningItem("RCS_PUBLISH_SOURCE_THROTTLE_MS", Integer.class, null));
        sProvisioningItems.put(22, new ProvisioningItem("RCS_MAX_NUM_ENTRIES_IN_RCL", Integer.class, null));
        sProvisioningItems.put(23, new ProvisioningItem("RCS_CAPABILITY_POLL_LIST_SUB_EXP_SEC", Integer.class, null));
        sProvisioningItems.put(24, new ProvisioningItem("USE_GZIP_FOR_LIST_SUBSCRIPTION", Boolean.class, null));
        sProvisioningItems.put(25, new ProvisioningItem("EAB_PROVISIONING_STATUS", Boolean.class, null));
        sProvisioningItems.put(26, new ProvisioningItem("VOICE_OVER_WIFI_ROAMING_ENABLED_OVERRIDE", Boolean.class, "carrier_default_wfc_ims_roaming_enabled_bool"));
        sProvisioningItems.put(27, new ProvisioningItem("VOICE_OVER_WIFI_MODE_OVERRIDE", Integer.class, "carrier_default_wfc_ims_mode_int"));
        sProvisioningItems.put(28, new ProvisioningItem("VOICE_OVER_WIFI_ENABLED_OVERRIDE", Boolean.class, null));
        sProvisioningItems.put(29, new ProvisioningItem("MOBILE_DATA_ENABLED", Boolean.class, null));
        sProvisioningItems.put(30, new ProvisioningItem("VOLTE_USER_OPT_IN_STATUS", Boolean.class, null));
        sProvisioningItems.put(31, new ProvisioningItem("LOCAL_BREAKOUT_PCSCF_ADDRESS", String.class, null));
        sProvisioningItems.put(32, new ProvisioningItem("SIP_KEEP_ALIVE_ENABLED", Boolean.class, null));
        sProvisioningItems.put(33, new ProvisioningItem("REGISTRATION_RETRY_BASE_TIME_SEC", Integer.class, "ims.registration_retry_base_timer_millis_int"));
        sProvisioningItems.put(34, new ProvisioningItem("REGISTRATION_RETRY_MAX_TIME_SEC", Integer.class, "ims.registration_retry_max_timer_millis_int"));
        sProvisioningItems.put(35, new ProvisioningItem("RTP_SPEECH_START_PORT", Integer.class, null));
        sProvisioningItems.put(36, new ProvisioningItem("RTP_SPEECH_END_PORT", Integer.class, null));
        sProvisioningItems.put(37, new ProvisioningItem("SIP_INVITE_REQUEST_TRANSMIT_INTERVAL_MS", Integer.class, "ims.sip_timer_t1_millis_int"));
        sProvisioningItems.put(38, new ProvisioningItem("SIP_INVITE_ACK_WAIT_TIME_MS", Integer.class, "ims.sip_timer_b_millis_int"));
        sProvisioningItems.put(39, new ProvisioningItem("SIP_INVITE_RESPONSE_RETRANSMIT_WAIT_TIME_MS", Integer.class, "ims.sip_timer_d_millis_int"));
        sProvisioningItems.put(40, new ProvisioningItem("SIP_NON_INVITE_REQUEST_RETRANSMIT_INTERVAL_MS", Integer.class, "ims.sip_timer_d_millis_int"));
        sProvisioningItems.put(41, new ProvisioningItem("SIP_NON_INVITE_TRANSACTION_TIMEOUT_TIMER_MS", Integer.class, "ims.sip_timer_f_millis_int"));
        sProvisioningItems.put(42, new ProvisioningItem("SIP_INVITE_RESPONSE_RETRANSMIT_INTERVAL_MS", Integer.class, "ims.sip_timer_t1_millis_int"));
        sProvisioningItems.put(43, new ProvisioningItem("SIP_ACK_RECEIPT_WAIT_TIME_MS", Integer.class, "ims.sip_timer_h_millis_int"));
        sProvisioningItems.put(44, new ProvisioningItem("SIP_ACK_RETRANSMIT_WAIT_TIME_MS", Integer.class, "ims.sip_timer_t4_millis_int"));
        sProvisioningItems.put(45, new ProvisioningItem("SIP_NON_INVITE_REQUEST_RETRANSMISSION_WAIT_TIME_MS", Integer.class, "ims.sip_timer_j_millis_int"));
        sProvisioningItems.put(46, new ProvisioningItem("SIP_NON_INVITE_RESPONSE_RETRANSMISSION_WAIT_TIME_MS", Integer.class, "ims.sip_timer_t4_millis_int"));
        sProvisioningItems.put(47, new ProvisioningItem("AMR_WB_OCTET_ALIGNED_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(48, new ProvisioningItem("AMR_WB_BANDWIDTH_EFFICIENT_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(49, new ProvisioningItem("AMR_OCTET_ALIGNED_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(50, new ProvisioningItem("AMR_BANDWIDTH_EFFICIENT_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(51, new ProvisioningItem("DTMF_WB_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(52, new ProvisioningItem("DTMF_NB_PAYLOAD_TYPE", Integer.class, null));
        sProvisioningItems.put(53, new ProvisioningItem("AMR_DEFAULT_ENCODING_MODE", Integer.class, null));
        sProvisioningItems.put(54, new ProvisioningItem("SMS_PUBLIC_SERVICE_IDENTITY", String.class, null));
        sProvisioningItems.put(55, new ProvisioningItem("VIDEO_QUALITY", Integer.class, null));
        sProvisioningItems.put(56, new ProvisioningItem("LTE_THRESHOLD_1", Integer.class, null));
        sProvisioningItems.put(57, new ProvisioningItem("LTE_THRESHOLD_2", Integer.class, null));
        sProvisioningItems.put(58, new ProvisioningItem("LTE_THRESHOLD_3", Integer.class, null));
        sProvisioningItems.put(59, new ProvisioningItem("1X_THRESHOLD", Integer.class, null));
        sProvisioningItems.put(60, new ProvisioningItem("WIFI_THRESHOLD_A", Integer.class, null));
        sProvisioningItems.put(61, new ProvisioningItem("WIFI_THRESHOLD_B", Integer.class, null));
        sProvisioningItems.put(62, new ProvisioningItem("LTE_EPDG_TIMER_SEC", Integer.class, null));
        sProvisioningItems.put(63, new ProvisioningItem("WIFI_EPDG_TIMER_SEC", Integer.class, null));
        sProvisioningItems.put(64, new ProvisioningItem("1X_EPDG_TIMER_SEC", Integer.class, null));
        sProvisioningItems.put(65, new ProvisioningItem("MULTIENDPOINT_ENABLED", Integer.class, null));
        sProvisioningItems.put(66, new ProvisioningItem("RTT_ENABLED", Integer.class, null));
        sProvisioningItems.put(67, new ProvisioningItem("VOICE_OVER_WIFI_ENTITLEMENT_ID", String.class, null));
        sProvisioningItems.put(68, new ProvisioningItem("VOIMS_OPT_IN_STATUS", Boolean.class, null));
    }
}
