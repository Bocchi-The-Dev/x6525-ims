package com.android.imsstack.core.config;

import android.os.Build;
import android.os.Parcel;
import android.os.PersistableBundle;
import android.text.TextUtils;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import java.util.Arrays;
import java.util.Set;
import java.util.StringTokenizer;

/* JADX INFO: loaded from: classes.dex */
public class CarrierConfig {
    private final PersistableBundle mConfig = new PersistableBundle();
    public static final String[] IMS_COMMON_KEYS = {"carrier_volte_available_bool", "carrier_vt_available_bool", "carrier_wfc_ims_available_bool", "ignore_data_enabled_changed_for_video_calls", "carrier_cross_sim_ims_available_bool", "carrier_supports_ss_over_ut_bool", "support_emergency_sms_over_ims_bool", "carrier_ussd_method_int", "rtt_supported_bool", "rtt_supported_while_roaming_bool", "carrier_volte_tty_supported_bool", "carrier_volte_override_wfc_provisioning_bool", "carrier_rcs_provisioning_required_bool", "use_rcs_sip_options_bool", "support_pause_ims_video_calls_bool", "support_adhoc_conference_calls_bool", "support_add_conference_participants_bool", "is_ims_conference_size_enforced_bool", "ims_conference_size_limit_int", "supports_device_to_device_communication_using_rtp_bool", "supports_device_to_device_communication_using_dtmf_bool", "supports_sdp_negotiation_of_d2d_rtp_header_extensions_bool", "carrier_nr_availabilities_int_array", "rtt_auto_upgrade_bool", "rtt_supported_for_vt_bool", "rtt_upgrade_supported_bool", "rtt_downgrade_supported_bool", "rcs_config_server_url_string", "support_manage_ims_conference_call_bool", "support_ims_conference_event_package_bool", "support_ims_conference_event_package_on_peer_bool", "gba_mode_int", "iwlan_handover_policy_string_array", "carrier_volte_provisioning_required_bool", "carrier_default_wfc_ims_enabled_bool", "carrier_default_wfc_ims_mode_int", "carrier_default_wfc_ims_roaming_enabled_bool", "carrier_default_wfc_ims_roaming_mode_int", "editable_wfc_mode_bool"};
    public static final String[] IMS_PREFIX_KEYS = {"ims.wifi_off_deferring_time_millis_int", "ims.ims_single_registration_required_bool", "ims.enable_presence_publish_bool", "ims.publish_service_desc_feature_tag_map_override_string_array", "ims.enable_presence_capability_exchange_bool", "ims.rcs_bulk_capability_exchange_bool", "ims.enable_presence_group_subscribe_bool", "ims.subscribe_retry_duration_millis_long", "ims.use_sip_uri_for_presence_subscribe_bool", "ims.use_tel_uri_for_pidf_xml", "ims.non_rcs_capabilities_cache_expiration_sec_int", "ims.rcs_feature_tag_allowed_string_array", "ims.rcs_request_forbidden_by_sip_489_bool", "ims.rcs_request_retry_interval_millis_long", "ims.sip_timer_t1_millis_int", "ims.sip_timer_t2_millis_int", "ims.sip_timer_t4_millis_int", "ims.sip_timer_b_millis_int", "ims.sip_timer_c_millis_int", "ims.sip_timer_d_millis_int", "ims.sip_timer_f_millis_int", "ims.sip_timer_h_millis_int", "ims.sip_timer_j_millis_int", "ims.sip_server_port_number_int", "ims.phone_context_domain_name_string", "ims.request_uri_type_int", "ims.gruu_enabled_bool", "ims.keep_pdn_up_in_no_vops_bool", "ims.sip_preferred_transport_int", "ims.ipv4_sip_mtu_size_cellular_int", "ims.ipv6_sip_mtu_size_cellular_int", "ims.ims_pdn_enabled_in_no_vops_support_int_array", "ims.sip_over_ipsec_enabled_bool", "ims.ipsec_authentication_algorithms_int_array", "ims.ipsec_encryption_algorithms_int_array", "ims.registration_expiry_timer_sec_int", "ims.registration_retry_base_timer_millis_int", "ims.registration_retry_max_timer_millis_int", "ims.registration_event_package_supported_bool", "ims.registration_subscribe_expiry_timer_sec_int", "ims.geolocation_pidf_in_sip_register_support_int_array", "ims.geolocation_pidf_in_sip_invite_support_int_array", "ims.ims_user_agent_string", "ims.supported_rats_int_array", "ims.mmtel_requires_provisioning_bundle", "ims.capability_type_voice_int_array", "ims.capability_type_video_int_array", "ims.capability_type_ut_int_array", "ims.capability_type_sms_int_array", "ims.capability_type_call_composer_int_array", "ims.rcs_requires_provisioning_bundle", "ims.capability_type_options_uce_int_array", "ims.capability_type_presence_uce_int_array", "ims.sa_disable_policy_int", "ims.allow_non_global_phone_number_format_bool", "ims.use_config_of_last_inserted_sim_when_no_sim_bool", "ims.parent_carrier_ids_int_array", "ims.override_public_config_bool"};
    public static final String[] IMS_VOICE_PREFIX_KEYS = {"imsvoice.carrier_volte_roaming_available_bool", "imsvoice.include_caller_id_service_codes_in_sip_invite_bool", "imsvoice.multiendpoint_supported_bool", "imsvoice.session_timer_supported_bool", "imsvoice.session_expires_timer_sec_int", "imsvoice.minimum_session_expires_timer_sec_int", "imsvoice.session_refresher_type_int", "imsvoice.session_privacy_type_int", "imsvoice.prack_supported_for_18x_bool", "imsvoice.conference_subscribe_type_int", "imsvoice.voice_qos_precondition_supported_bool", "imsvoice.voice_on_default_bearer_supported_bool", "imsvoice.dedicated_bearer_wait_timer_millis_int", "imsvoice.srvcc_type_int_array", "imsvoice.ringing_timer_millis_int", "imsvoice.ringback_timer_millis_int", "imsvoice.audio_rtp_inactivity_timer_millis_int", "imsvoice.audio_rtcp_inactivity_timer_millis_int", "imsvoice.conference_factory_uri_string", "imsvoice.session_refresh_method_int", "imsvoice.oip_source_from_header_bool", "imsvoice.mo_call_request_timeout_millis_int", "imsvoice.audio_inactivity_call_end_reasons_int_array", "imsvoice.audio_as_bandwidth_kbps_int", "imsvoice.audio_rs_bandwidth_bps_int", "imsvoice.audio_rr_bandwidth_bps_int", "imsvoice.audio_codec_capability_payload_types_bundle", "imsvoice.evs_payload_type_int_array", "imsvoice.amrwb_payload_type_int_array", "imsvoice.amrnb_payload_type_int_array", "imsvoice.dtmfwb_payload_type_int_array", "imsvoice.dtmfnb_payload_type_int_array", "imsvoice.rtp_packet_loss_rate_threshold_int", "imsvoice.rtp_jitter_threshold_millis_int", "imsvoice.rtp_inactivity_time_threshold_millis_long", "imsvoice.amr_codec_attribute_payload_format_int", "imsvoice.amr_codec_attribute_modeset_int_array", "imsvoice.amrnb_payload_description_bundle", "imsvoice.amrwb_payload_description_bundle", "imsvoice.evs_codec_attribute_mode_switch_int", "imsvoice.evs_codec_attribute_bandwidth_int", "imsvoice.evs_codec_attribute_bitrate_int_array", "imsvoice.evs_codec_attribute_ch_aw_recv_int", "imsvoice.evs_codec_attribute_hf_only_int", "imsvoice.evs_codec_attribute_dtx_bool", "imsvoice.evs_codec_attribute_dtx_recv_bool", "imsvoice.evs_codec_attribute_channels_int", "imsvoice.codec_attribute_cmr_int", "imsvoice.codec_attribute_mode_change_period_int", "imsvoice.codec_attribute_mode_change_capability_int", "imsvoice.codec_attribute_mode_change_neighbor_int", "imsvoice.evs_payload_description_bundle"};
    public static final String[] IMS_SMS_PREFIX_KEYS = {"imssms.sms_over_ims_supported_bool", "imssms.sms_csfb_retry_on_failure_bool", "imssms.sms_over_ims_format_int", "imssms.sms_over_ims_supported_rats_int_array", "imssms.sms_max_retry_count_int", "imssms.sms_max_retry_over_ims_count_int", "imssms.sms_over_ims_send_retry_delay_millis_int", "imssms.sms_tr1_timer_millis_int", "imssms.sms_tr2_timer_millis_int", "imssms.sms_rp_cause_values_to_retry_over_ims_int_array", "imssms.sms_rp_cause_values_to_fallback_int_array"};
    public static final String[] IMS_RTT_PREFIX_KEYS = {"imsrtt.text_on_default_bearer_supported_bool", "imsrtt.text_qos_precondition_supported_bool", "imsrtt.text_as_bandwidth_kbps_int", "imsrtt.text_rs_bandwidth_bps_int", "imsrtt.text_rr_bandwidth_bps_int", "imsrtt.text_codec_capability_payload_types_bundle", "imsrtt.t140_payload_type_int", "imsrtt.red_payload_type_int"};
    public static final String[] IMS_EMERGENCY_PREFIX_KEYS = {"imsemergency.retry_emergency_on_ims_pdn_bool", "imsemergency.emergency_callback_mode_supported_bool", "imsemergency.emergency_qos_precondition_supported_bool", "imsemergency.emergency_over_ims_supported_rats_int_array", "imsemergency.emergency_registration_timer_millis_int", "imsemergency.refresh_geolocation_timeout_millis_int", "imsemergency.emergency_over_ims_supported_3gpp_network_types_int_array", "imsemergency.emergency_over_ims_roaming_supported_3gpp_network_types_int_array", "imsemergency.emergency_over_cs_supported_access_network_types_int_array", "imsemergency.emergency_over_cs_roaming_supported_access_network_types_int_array", "imsemergency.emergency_domain_preference_int_array", "imsemergency.emergency_domain_preference_roaming_int_array", "imsemergency.prefer_ims_emergency_when_voice_calls_on_cs_bool", "imsemergency.emergency_vowifi_requires_condition_int", "imsemergency.maximum_number_of_emergency_tries_over_vowifi_int", "imsemergency.emergency_scan_timer_sec_int", "imsemergency.maximum_cellular_search_timer_sec_int", "imsemergency.emergency_network_scan_type_int", "imsemergency.emergency_call_setup_timer_on_current_network_sec_int", "imsemergency.emergency_requires_ims_registration_bool", "imsemergency.emergency_lte_preferred_after_nr_failed_bool", "imsemergency.emergency_cdma_preferred_numbers_string_array", "imsemergency.emergency_requires_volte_enabled_bool", "imsemergency.cross_stack_redial_timer_sec_int", "imsemergency.quick_cross_stack_redial_timer_sec_int", "imsemergency.start_quick_cross_stack_redial_timer_when_registered_bool", "imsemergency.scan_limited_service_after_volte_failure_bool", "imsemergency.ims_reasoninfo_code_to_retry_emergency_int_array"};
    public static final String[] IMS_VT_PREFIX_KEYS = {"imsvt.video_on_default_bearer_supported_bool", "imsvt.video_rtp_inactivity_timer_millis_int", "imsvt.video_rtcp_inactivity_timer_millis_int", "imsvt.video_as_bandwidth_kbps_int", "imsvt.video_rs_bandwidth_bps_int", "imsvt.video_rr_bandwidth_bps_int", "imsvt.video_rtp_dscp_int", "imsvt.video_qos_precondition_supported_bool", "imsvt.video_codec_capability_payload_types_bundle", "imsvt.h264_payload_type_int_array", "imsvt.h264_payload_description_bundle", "imsvt.video_codec_attribute_packetization_mode_int", "imsvt.video_codec_attribute_frame_rate_int", "imsvt.video_codec_attribute_resolution_int_array", "imsvt.h264_video_codec_attribute_profile_level_id_string"};
    public static final String[] IMS_WFC_PREFIX_KEYS = {"imswfc.pidf_short_code_string_array", "imswfc.emergency_call_over_emergency_pdn_bool"};
    public static final String[] IMS_SS_PREFIX_KEYS = {"imsss.ut_requires_ims_registration_bool", "imsss.ut_supported_when_roaming_bool", "imsss.use_csfb_on_xcap_over_ut_failure_bool", "imsss.ut_supported_when_ps_data_off_bool", "imsss.network_initiated_ussd_over_ims_supported_bool", "imsss.ut_iptype_home_int", "imsss.ut_iptype_roaming_int", "imsss.ut_as_server_fqdn_string", "imsss.ut_as_server_port_int", "imsss.ut_transport_type_int", "imsss.ut_server_based_services_int_array", "imsss.ut_terminal_based_services_int_array", "imsss.xcap_over_ut_supported_rats_int_array"};

    public void setConfig(PersistableBundle persistableBundle, int i) {
        this.mConfig.clear();
        this.mConfig.putAll(persistableBundle);
        adjustSpecialKeys(i);
    }

    public String getString(String str) {
        return getString(str, null);
    }

    public String getString(String str, String str2) {
        return this.mConfig.getString(str, str2);
    }

    public boolean getBoolean(String str) {
        return getBoolean(str, false);
    }

    public boolean getBoolean(String str, boolean z) {
        return this.mConfig.getBoolean(str, z);
    }

    public int getInt(String str) {
        return getInt(str, -1);
    }

    public int getInt(String str, int i) {
        return this.mConfig.getInt(str, i);
    }

    public int[] getIntArray(String str) {
        return this.mConfig.getIntArray(str);
    }

    public String[] getStringArray(String str) {
        return this.mConfig.getStringArray(str);
    }

    public PersistableBundle getBundle(String str) {
        return this.mConfig.getPersistableBundle(str);
    }

    public PersistableBundle getConfig() {
        return this.mConfig;
    }

    public void writeToParcel(Parcel parcel) {
        this.mConfig.writeToParcel(parcel, 0);
    }

    public boolean isVoLteProvisioningRequired() {
        return getBoolean("carrier_volte_provisioning_required_bool");
    }

    public static String getValue(PersistableBundle persistableBundle, String str) {
        if (str.endsWith("_bool") || str.endsWith("_boolean")) {
            return String.valueOf(persistableBundle.getBoolean(str, false));
        }
        if (str.endsWith("_int")) {
            return String.valueOf(persistableBundle.getInt(str, -1));
        }
        if (str.endsWith("_long")) {
            return String.valueOf(persistableBundle.getLong(str, -1L));
        }
        if (str.endsWith("_string")) {
            return persistableBundle.getString(str);
        }
        if (str.endsWith("_double")) {
            return String.valueOf(persistableBundle.getDouble(str, 0.0d));
        }
        if (str.endsWith("_bool_array")) {
            return Arrays.toString(persistableBundle.getBooleanArray(str));
        }
        if (str.endsWith("_int_array")) {
            return Arrays.toString(persistableBundle.getIntArray(str));
        }
        if (str.endsWith("_long_array")) {
            return Arrays.toString(persistableBundle.getLongArray(str));
        }
        if (str.endsWith("_string_array")) {
            return Arrays.toString(persistableBundle.getStringArray(str));
        }
        if (str.endsWith("_double_array")) {
            return Arrays.toString(persistableBundle.getDoubleArray(str));
        }
        if (str.endsWith("_bundle") || TextUtils.isDigitsOnly(str)) {
            PersistableBundle persistableBundle2 = persistableBundle.getPersistableBundle(str);
            if (persistableBundle2 != null) {
                Set<String> setKeySet = persistableBundle2.keySet();
                StringBuilder sb = new StringBuilder("{ ");
                for (String str2 : setKeySet) {
                    sb.append(str2);
                    sb.append("=");
                    sb.append(getValue(persistableBundle2, str2));
                    sb.append(",");
                }
                sb.append(" }");
                return sb.toString();
            }
            return "null";
        }
        if (str.equals("ignore_data_enabled_changed_for_video_calls")) {
            return String.valueOf(persistableBundle.getBoolean(str, false));
        }
        return "UnknownKeyType";
    }

    private void adjustSpecialKeys(int i) {
        String string = this.mConfig.getString("ims.ims_user_agent_string");
        if (TextUtils.isEmpty(string) || !string.contains("#")) {
            return;
        }
        StringTokenizer stringTokenizer = new StringTokenizer(string, "#");
        StringBuilder sb = new StringBuilder();
        while (stringTokenizer.hasMoreTokens()) {
            String strNextToken = stringTokenizer.nextToken();
            strNextToken.hashCode();
            switch (strNextToken) {
                case "IMEISV":
                    sb.append(getImeiSv(i));
                    break;
                case "MCCMNC":
                    sb.append(getMccMnc(i));
                    break;
                case "AV":
                    sb.append(Build.VERSION.RELEASE.replaceAll("\\s", ""));
                    break;
                case "IMEI":
                    sb.append(getImei(i));
                    break;
                case "TYPE":
                    sb.append("smart-phone");
                    break;
                case "BUILD":
                    sb.append(Build.ID.replaceAll("\\s", ""));
                    break;
                case "HWSKU":
                    sb.append(Build.SKU);
                    break;
                case "MODEL":
                    sb.append(Build.MODEL.replaceAll("\\s", ""));
                    break;
                case "MANUFACTURER":
                case "MANUFACTURE":
                    sb.append(Build.MANUFACTURER.replaceAll("\\s", ""));
                    break;
                default:
                    sb.append(strNextToken);
                    break;
            }
        }
        this.mConfig.putString("ims.ims_user_agent_string", sb.toString());
    }

    private static String getMccMnc(int i) {
        TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(MSimUtils.getSubId(i));
        if (telephonyManagerProxy != null) {
            String simOperator = telephonyManagerProxy.getSimOperator();
            if (simOperator.length() != 5) {
                return simOperator.length() == 6 ? simOperator : "000000";
            }
            return simOperator.substring(0, 3) + "0" + simOperator.substring(3);
        }
        return "000000";
    }

    private static String getImei(int i) {
        String imei = ((TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class)).getImei(i);
        return TextUtils.isEmpty(imei) ? "000000000000000" : imei;
    }

    private static String getImeiSv(int i) {
        String strSubstring;
        TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
        String imei = telephonyManagerProxy.getImei(i);
        if (TextUtils.isEmpty(imei)) {
            strSubstring = "00000000000000";
        } else {
            strSubstring = imei.substring(0, imei.length() - 1);
        }
        String deviceSoftwareVersion = telephonyManagerProxy.getDeviceSoftwareVersion(i);
        if (TextUtils.isEmpty(deviceSoftwareVersion)) {
            deviceSoftwareVersion = "00";
        } else if (deviceSoftwareVersion.length() == 1) {
            deviceSoftwareVersion = "0".concat(deviceSoftwareVersion);
        }
        return strSubstring.concat(deviceSoftwareVersion);
    }
}
