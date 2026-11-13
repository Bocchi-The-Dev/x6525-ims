package com.spreadtrum.ims.n3am.vowifi;

import android.os.SystemProperties;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Utilities {
    private static final String PROP_KEY_DUAL_VOWIFI = "persist.sys.wfc.supp_dual_sim";

    public static boolean isSupportDualVoWifi() {
        return SystemProperties.getBoolean(PROP_KEY_DUAL_VOWIFI, true);
    }

    public static class CmMsgCardInfo extends SrmiServiceProxy.SrmiMsg {
        public CmMsgCardInfo() {
            super(1, new String[]{CmAttrSimReady.class.getSimpleName(), CmAttrPrimaryPhone.class.getSimpleName(), CmAttrWFCEnabled.class.getSimpleName(), CmAttrWFCPrefMode.class.getSimpleName(), CmAttrWFCPrefModeRoaming.class.getSimpleName(), CmAttrVoLTEEnabled.class.getSimpleName()});
        }
    }

    public static class CmMsgWFCEnabled extends SrmiServiceProxy.SrmiMsg {
        public CmMsgWFCEnabled() {
            super(2, new String[]{CmAttrWFCEnabled.class.getSimpleName()});
        }
    }

    public static class CmMsgWFCPreferMode extends SrmiServiceProxy.SrmiMsg {
        public CmMsgWFCPreferMode() {
            super(3, new String[]{CmAttrWFCPrefMode.class.getSimpleName(), CmAttrWFCPrefModeRoaming.class.getSimpleName()});
        }
    }

    public static class CmMsgVoLTEEnabled extends SrmiServiceProxy.SrmiMsg {
        public CmMsgVoLTEEnabled() {
            super(4, new String[]{CmAttrVoLTEEnabled.class.getSimpleName()});
        }
    }

    public static class CmMsgWifiStatus extends SrmiServiceProxy.SrmiMsg {
        public CmMsgWifiStatus() {
            super(5, new String[]{CmAttrWifiStatus.class.getSimpleName(), CmAttrWifiSameAddr.class.getSimpleName(), CmAttrWifiDisabled.class.getSimpleName(), CmAttrWifiBSSID.class.getSimpleName(), CmAttrWifiStandard.class.getSimpleName(), CmAttrWifiSSID.class.getSimpleName()});
        }
    }

    public static class CmMsgAirplaneMode extends SrmiServiceProxy.SrmiMsg {
        public CmMsgAirplaneMode() {
            super(6, new String[]{CmAttrAirplaneMode.class.getSimpleName()});
        }
    }

    public static class CmMsgPowerOff extends SrmiServiceProxy.SrmiMsg {
        public CmMsgPowerOff() {
            super(7, null);
        }
    }

    public static class CmMsgVideoQos extends SrmiServiceProxy.SrmiMsg {
        public CmMsgVideoQos() {
            super(8, new String[]{CmAttrVideoQosLoss.class.getSimpleName(), CmAttrVideoQosJitter.class.getSimpleName(), CmAttrVideoQosRtt.class.getSimpleName()});
        }
    }

    public static class CmMsgVideoNoRtp extends SrmiServiceProxy.SrmiMsg {
        public CmMsgVideoNoRtp() {
            super(9, null);
        }
    }

    public static class CmMsgVideoRtpReceived extends SrmiServiceProxy.SrmiMsg {
        public CmMsgVideoRtpReceived() {
            super(10, null);
        }
    }

    public static class CmMsgCountryRsp extends SrmiServiceProxy.SrmiMsg {
        public CmMsgCountryRsp() {
            super(11, new String[]{CmAttrCountryCode.class.getSimpleName()});
        }
    }

    public static class CmMsgWifiRssiRsp extends SrmiServiceProxy.SrmiMsg {
        public CmMsgWifiRssiRsp() {
            super(12, new String[]{CmAttrWifiRssi.class.getSimpleName()});
        }
    }

    public static class CmMsgScreenState extends SrmiServiceProxy.SrmiMsg {
        public CmMsgScreenState() {
            super(13, new String[]{CmAttrScreenState.class.getSimpleName()});
        }
    }

    public static class CmAttrSimReady extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int NO = 0;
        public static final int YES = 1;

        public CmAttrSimReady(Integer value) {
            super(Constants.CmAttr.NAME_SIM_READY, 0, 1, value);
        }
    }

    public static class CmAttrPrimaryPhone extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int NO = 0;
        public static final int YES = 1;

        public CmAttrPrimaryPhone(Integer value) {
            super(Constants.CmAttr.NAME_PRIMARY_PHONE, 1, 1, value);
        }
    }

    public static class CmAttrWFCEnabled extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int DISABLED = 0;
        public static final int ENABLED = 1;

        public CmAttrWFCEnabled(Integer value) {
            super(Constants.CmAttr.NAME_WFC_ENABLED, 2, 1, value);
        }
    }

    public static class CmAttrWFCPrefMode extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int WFC_MODE_CELL_PREF = 1;
        public static final int WFC_MODE_IMS_PREF = 3;
        public static final int WFC_MODE_WIFI_ONLY = 0;
        public static final int WFC_MODE_WIFI_PREF = 2;

        public CmAttrWFCPrefMode(Integer value) {
            super(Constants.CmAttr.NAME_WFC_PREF_MODE, 3, 1, value);
        }
    }

    public static class CmAttrWFCPrefModeRoaming extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int WFC_MODE_CELL_PREF = 1;
        public static final int WFC_MODE_WIFI_ONLY = 0;
        public static final int WFC_MODE_WIFI_PREF = 2;

        public CmAttrWFCPrefModeRoaming(Integer value) {
            super(Constants.CmAttr.NAME_WFC_PREF_MODE_ROAMING, 4, 1, value);
        }
    }

    public static class CmAttrVoLTEEnabled extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int DISABLED = 0;
        public static final int ENABLED = 1;

        public CmAttrVoLTEEnabled(Integer value) {
            super(Constants.CmAttr.NAME_VOLTE_ENABLED, 5, 1, value);
        }
    }

    public static class CmAttrAirplaneMode extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int DISABLED = 0;
        public static final int ENABLED = 1;

        public CmAttrAirplaneMode(Integer value) {
            super(Constants.CmAttr.NAME_AIRPLANE_MODE, 6, 1, value);
        }
    }

    public static class CmAttrWifiStatus extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int CONNECT = 1;
        public static final int CONNECTING = 2;
        public static final int DISCONNECT = 0;
        public static final int PRECLOSE = 3;

        public CmAttrWifiStatus(Integer value) {
            super(Constants.CmAttr.NAME_WIFI_STATUS, 7, 1, value);
        }
    }

    public static class CmAttrWifiSameAddr extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int NO = 0;
        public static final int YES = 1;

        public CmAttrWifiSameAddr(Integer value) {
            super(Constants.CmAttr.NAME_WIFI_SAME_IP, 9, 1, value);
        }
    }

    public static class CmAttrWifiDisabled extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int NO = 0;
        public static final int YES = 1;

        public CmAttrWifiDisabled(Integer value) {
            super(Constants.CmAttr.NAME_WIFI_DISABLED, 10, 1, value);
        }
    }

    public static class CmAttrWifiBSSID extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public CmAttrWifiBSSID(String value) {
            super(Constants.CmAttr.NAME_WIFI_BSSID, 8, 2, value);
        }
    }

    public static class CmAttrVideoQosLoss extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public CmAttrVideoQosLoss(Integer value) {
            super(Constants.CmAttr.NAME_VIDEO_QOS_LOSS, 11, 0, value);
        }
    }

    public static class CmAttrVideoQosJitter extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public CmAttrVideoQosJitter(Integer value) {
            super(Constants.CmAttr.NAME_VIDEO_QOS_JITTER, 12, 0, value);
        }
    }

    public static class CmAttrVideoQosRtt extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public CmAttrVideoQosRtt(Integer value) {
            super(Constants.CmAttr.NAME_VIDEO_QOS_RTT, 13, 0, value);
        }
    }

    public static class CmAttrCountryCode extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public CmAttrCountryCode(String countryCodeIso) {
            super("country_code_response", 16, 2, countryCodeIso);
        }
    }

    public static class CmAttrWifiRssi extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int INVALID = -127;

        public CmAttrWifiRssi(Integer value) {
            super(Constants.CmAttr.NAME_WIFI_RSSI_RSP, 224, 0, value);
        }
    }

    public static class ImsMsgCountryRsp extends SrmiServiceProxy.SrmiMsg {
        public ImsMsgCountryRsp() {
            super(5, new String[]{ImsAttrCountryCode.class.getSimpleName()});
        }
    }

    public static class ImsAttrCountryCode extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public ImsAttrCountryCode(String countryCodeIso) {
            super("country_code_response", 1, 2, countryCodeIso);
        }
    }

    public static class CmAttrScreenState extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int OFF = 0;
        public static final int ON = 1;

        public CmAttrScreenState(Integer value) {
            super(Constants.CmAttr.NAME_SCREEN_STATE, 18, 1, value);
        }
    }

    public static class CmAttrWifiStandard extends SrmiServiceProxy.SrmiMsgAttr<Integer> {
        public static final int WIFI_STANDARD_11 = 1;
        public static final int WIFI_STANDARD_11A = 2;
        public static final int WIFI_STANDARD_11AC = 6;
        public static final int WIFI_STANDARD_11B = 3;
        public static final int WIFI_STANDARD_11G = 4;
        public static final int WIFI_STANDARD_11N = 5;

        public CmAttrWifiStandard(Integer value) {
            super(Constants.CmAttr.NAME_WIFI_STANDARD, 19, 1, value);
        }
    }

    public static class CmAttrWifiSSID extends SrmiServiceProxy.SrmiMsgAttr<String> {
        public CmAttrWifiSSID(String value) {
            super(Constants.CmAttr.NAME_WIFI_SSID, 20, 2, value);
        }
    }
}
