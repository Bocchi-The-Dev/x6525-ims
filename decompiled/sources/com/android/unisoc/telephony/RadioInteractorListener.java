package com.android.unisoc.telephony;

import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.android.unisoc.telephony.aidl.IRadioInteractorListener;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class RadioInteractorListener {
    public static final int LISTEN_ABNORMAL_POWER_DETECTED_EVENT = -2147483645;
    public static final int LISTEN_AT_CMD_EVENT = -2147483643;
    public static final int LISTEN_AVAILAVLE_NETWORKS_EVENT = 262144;
    public static final int LISTEN_CLEAR_CODE_FALLBACK_EVENT = 8192;
    public static final int LISTEN_EARLY_MEDIA_EVENT = 65536;
    public static final int LISTEN_EXPIRE_SIM = 32768;
    public static final int LISTEN_HD_STATUS_CHANGED_EVENT = 524288;
    public static final int LISTEN_IMS_CSFB_VENDOR_CAUSE_EVENT = 2097152;
    public static final int LISTEN_MNOP_RESET_MODEM_EVENT = 16777216;
    public static final int LISTEN_MODEM_STATE_CHANGED_EVENT = 8388608;
    public static final int LISTEN_NETWORK_ERROR_CODE_EVENT = 131072;
    public static final int LISTEN_NONE = 0;
    public static final int LISTEN_NR_CFG_INFO_EVENT = 67108864;
    public static final int LISTEN_NSA_CONNECTION_STATUS_EVENT = 536870912;
    public static final int LISTEN_POST_URSP_EVENT = -2147483646;
    public static final int LISTEN_PSEUDO_STATION_INFOR_REPORT_EVENT = -2147483647;
    public static final int LISTEN_RACH_FAIL_EVENT = -2147483644;
    public static final int LISTEN_RADIOINTERACTOR_EMBMS_EVENT = 4;
    public static final int LISTEN_RADIOINTERACTOR_EVENT = 1;
    public static final int LISTEN_RAU_SUCCESS_EVENT = 4096;
    public static final int LISTEN_REG_REJECTED_SCENE_INFO_EVENT = Integer.MIN_VALUE;
    public static final int LISTEN_RI_CONNECTED_EVENT = 2;
    public static final int LISTEN_SIB24_STATUS_EVENT = 1073741824;
    public static final int LISTEN_SIMMGR_SIM_STATE_CHANGED_EVENT = 134217728;
    public static final int LISTEN_SIMMGR_SIM_STATUS_CHANGED_EVENT = 16384;
    public static final int LISTEN_SIM_REFRESH_EVENT = 4194304;
    public static final int LISTEN_SMART_NR_CHANGED_EVENT = 33554432;
    public static final int LISTEN_SUBSIDYLOCK_EVENT = 1048576;
    public static final int LISTEN_SUPP_SERVICE_FAILED_EVENT = 2048;
    public static final int LISTEN_UNSOL_EXCEPTION_EVENT = 268435456;
    public static final int LISTEN_VIDEOPHONE_CODEC_EVENT = 8;
    public static final int LISTEN_VIDEOPHONE_DSCI_EVENT = 16;
    public static final int LISTEN_VIDEOPHONE_MEDIA_START_EVENT = 1024;
    public static final int LISTEN_VIDEOPHONE_MM_RING_EVENT = 128;
    public static final int LISTEN_VIDEOPHONE_RECORD_VIDEO_EVENT = 512;
    public static final int LISTEN_VIDEOPHONE_RELEASING_EVENT = 256;
    public static final int LISTEN_VIDEOPHONE_REMOTE_MEDIA_EVENT = 64;
    public static final int LISTEN_VIDEOPHONE_STRING_EVENT = 32;
    IRadioInteractorListener mCallback;
    final Handler mHandler;
    int mPhoneId;

    public RadioInteractorListener() {
        this(0, Looper.myLooper());
    }

    public RadioInteractorListener(int phoneId) {
        this(phoneId, Looper.myLooper());
    }

    public RadioInteractorListener(int phoneId, Looper looper) {
        this.mPhoneId = -1;
        this.mCallback = new IRadioInteractorListener.Stub() { // from class: com.android.unisoc.telephony.RadioInteractorListener.2
            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRadiointeractorEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, 1, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRiConnectedEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, 2, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRadiointeractorEmbmsEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, 4, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSuppServiceFailedEvent(int service) {
                Message.obtain(RadioInteractorListener.this.mHandler, 2048, service, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRealSimStateChangedEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, 16384, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onExpireSimEvent(int info) {
                AsyncResult ret = new AsyncResult((Object) null, Integer.valueOf(info), (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, 32768, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onEarlyMediaEvent(int earlyMedia) {
                Message.obtain(RadioInteractorListener.this.mHandler, 65536, earlyMedia, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onHdStatusChangedEvent(int info) {
                AsyncResult ret = new AsyncResult((Object) null, Integer.valueOf(info), (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, 524288, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSubsidyLockEvent(int subsidyLock) {
                AsyncResult ret = new AsyncResult((Object) null, Integer.valueOf(subsidyLock), (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, 1048576, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onImsCsfbVendorCauseEvent(String causeCode) {
                AsyncResult ret = new AsyncResult((Object) null, causeCode, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_IMS_CSFB_VENDOR_CAUSE_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSimRefreshEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_SIM_REFRESH_EVENT).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onModemStateChangedEvent(int status, String assertInfo) {
                ModemStatusIndication modemStatusIndication = new ModemStatusIndication(status, assertInfo);
                AsyncResult ret = new AsyncResult((Object) null, modemStatusIndication, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_MODEM_STATE_CHANGED_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onMNOPResetModem() {
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_MNOP_RESET_MODEM_EVENT, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSmartNrChangedEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_SMART_NR_CHANGED_EVENT, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onNrCfgInfoEvent(int[] data) {
                AsyncResult ret = new AsyncResult((Object) null, data, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_NR_CFG_INFO_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSimmgrSimStateChangedEvent(int data) {
                AsyncResult ret = new AsyncResult((Object) null, Integer.valueOf(data), (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_SIMMGR_SIM_STATE_CHANGED_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onUnsolExceptionEvent(String result) {
                AsyncResult ret = new AsyncResult((Object) null, result, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_UNSOL_EXCEPTION_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onNsaConnStatusEvent(int nsaConnStatus) {
                AsyncResult ret = new AsyncResult((Object) null, Integer.valueOf(nsaConnStatus), (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_NSA_CONNECTION_STATUS_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSib24StateChangedEvent(int type, int status) {
                Sib24StatusIndication info = new Sib24StatusIndication(type, status);
                AsyncResult ret = new AsyncResult((Object) null, info, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_SIB24_STATUS_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onReasonsForRegRejectedEvent(String data) {
                AsyncResult ret = new AsyncResult((Object) null, data, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_REG_REJECTED_SCENE_INFO_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onPseudoStationInforReportEvent(String information) {
                AsyncResult ret = new AsyncResult((Object) null, information, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_PSEUDO_STATION_INFOR_REPORT_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRauSuccessEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, 4096).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onPostUrspEvent(String urspResult) {
                AsyncResult ret = new AsyncResult((Object) null, urspResult, (Throwable) null);
                UtilLog.logd("RadioInteractorListener", "urspResult = " + urspResult);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_POST_URSP_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onAbnormalPowerDetectionEvent(String data) {
                AsyncResult ret = new AsyncResult((Object) null, data, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_ABNORMAL_POWER_DETECTED_EVENT, 0, 0, ret).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRachFailEvent() {
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_RACH_FAIL_EVENT, 0, 0, null).sendToTarget();
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onAtCmdEvent(String data) {
                AsyncResult ret = new AsyncResult((Object) null, data, (Throwable) null);
                Message.obtain(RadioInteractorListener.this.mHandler, RadioInteractorListener.LISTEN_AT_CMD_EVENT, 0, 0, ret).sendToTarget();
            }
        };
        this.mPhoneId = phoneId;
        this.mHandler = new Handler(looper) { // from class: com.android.unisoc.telephony.RadioInteractorListener.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case RadioInteractorListener.LISTEN_REG_REJECTED_SCENE_INFO_EVENT /* -2147483648 */:
                        RadioInteractorListener.this.onReasonsForRegRejectedEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_PSEUDO_STATION_INFOR_REPORT_EVENT /* -2147483647 */:
                        RadioInteractorListener.this.onPseudoStationInforReportEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_POST_URSP_EVENT /* -2147483646 */:
                        AsyncResult asyncResult = (AsyncResult) msg.obj;
                        String result = (String) asyncResult.result;
                        UtilLog.logd("RadioInteractorListener", "result = " + result);
                        RadioInteractorListener.this.onPostUrspEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_ABNORMAL_POWER_DETECTED_EVENT /* -2147483645 */:
                        RadioInteractorListener.this.onAbnormalPowerDetectionEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_RACH_FAIL_EVENT /* -2147483644 */:
                        RadioInteractorListener.this.onRachFailEvent();
                        break;
                    case RadioInteractorListener.LISTEN_AT_CMD_EVENT /* -2147483643 */:
                        RadioInteractorListener.this.onAtCmdEvent(msg.obj);
                        break;
                    case 1:
                        RadioInteractorListener.this.onRadiointeractorEvent();
                        break;
                    case 2:
                        RadioInteractorListener.this.onRiConnectedEvent();
                        break;
                    case 4:
                        RadioInteractorListener.this.onRadiointeractorEmbmsEvent();
                        break;
                    case 8:
                        RadioInteractorListener.this.onVideoPhoneCodecEvent(msg.obj);
                        break;
                    case 16:
                        RadioInteractorListener.this.onVideoPhoneDsciEvent(msg.obj);
                        break;
                    case 32:
                        RadioInteractorListener.this.onVideoPhoneStringEvent(msg.obj);
                        break;
                    case 64:
                        RadioInteractorListener.this.onVideoPhoneRemoteMediaEvent(msg.obj);
                        break;
                    case 128:
                        RadioInteractorListener.this.onVideoPhoneMMRingEvent(msg.obj);
                        break;
                    case 256:
                        RadioInteractorListener.this.onVideoPhoneReleasingEvent(msg.obj);
                        break;
                    case 512:
                        RadioInteractorListener.this.onVideoPhoneRecordVideoEvent(msg.obj);
                        break;
                    case 1024:
                        RadioInteractorListener.this.onVideoPhoneMediaStartEvent(msg.obj);
                        break;
                    case 2048:
                        RadioInteractorListener.this.onSuppServiceFailedEvent(msg.arg1);
                        break;
                    case 4096:
                        RadioInteractorListener.this.onRauSuccessEvent();
                        break;
                    case 8192:
                        RadioInteractorListener.this.onClearCodeFallbackEvent();
                        break;
                    case 16384:
                        RadioInteractorListener.this.onRealSimStateChangedEvent();
                        break;
                    case 32768:
                        RadioInteractorListener.this.onExpireSimEvent(msg.obj);
                        break;
                    case 65536:
                        RadioInteractorListener.this.onEarlyMediaEvent(Integer.valueOf(msg.arg1));
                        break;
                    case 131072:
                        RadioInteractorListener.this.onNetowrkErrorCodeChangedEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_AVAILAVLE_NETWORKS_EVENT /* 262144 */:
                        RadioInteractorListener.this.onAvailableNetworksEvent(msg.obj);
                        break;
                    case 524288:
                        RadioInteractorListener.this.onHdStatusChangedEvent(msg.obj);
                        break;
                    case 1048576:
                        RadioInteractorListener.this.onSubsidyLockEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_IMS_CSFB_VENDOR_CAUSE_EVENT /* 2097152 */:
                        RadioInteractorListener.this.onImsCsfbVendorCauseEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_SIM_REFRESH_EVENT /* 4194304 */:
                        RadioInteractorListener.this.onSimRefreshEvent();
                        break;
                    case RadioInteractorListener.LISTEN_MODEM_STATE_CHANGED_EVENT /* 8388608 */:
                        AsyncResult ar = (AsyncResult) msg.obj;
                        ModemStatusIndication modemStatusIndication = (ModemStatusIndication) ar.result;
                        RadioInteractorListener.this.onModemStateChangedEvent(Integer.valueOf(modemStatusIndication.getStatus()), modemStatusIndication.getAssertInfo());
                        break;
                    case RadioInteractorListener.LISTEN_MNOP_RESET_MODEM_EVENT /* 16777216 */:
                        RadioInteractorListener.this.onMNOPResetModem();
                        break;
                    case RadioInteractorListener.LISTEN_SMART_NR_CHANGED_EVENT /* 33554432 */:
                        RadioInteractorListener.this.onSmartNrChangedEvent();
                        break;
                    case RadioInteractorListener.LISTEN_NR_CFG_INFO_EVENT /* 67108864 */:
                        RadioInteractorListener.this.onNrCfgInfoEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_SIMMGR_SIM_STATE_CHANGED_EVENT /* 134217728 */:
                        RadioInteractorListener.this.onSimmgrSimStateChangedEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_UNSOL_EXCEPTION_EVENT /* 268435456 */:
                        RadioInteractorListener.this.onUnsolExceptionEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_NSA_CONNECTION_STATUS_EVENT /* 536870912 */:
                        RadioInteractorListener.this.onNsaConnStatusEvent(msg.obj);
                        break;
                    case RadioInteractorListener.LISTEN_SIB24_STATUS_EVENT /* 1073741824 */:
                        AsyncResult data = (AsyncResult) msg.obj;
                        Sib24StatusIndication sib24StatusIndication = (Sib24StatusIndication) data.result;
                        RadioInteractorListener.this.onSib24StateChangedEvent(Integer.valueOf(sib24StatusIndication.getType()), Integer.valueOf(sib24StatusIndication.getStatus()));
                        break;
                }
            }
        };
    }

    public void onRadiointeractorEvent() {
    }

    public void onRiConnectedEvent() {
    }

    public void onRadiointeractorEmbmsEvent() {
    }

    public void onSuppServiceFailedEvent(int service) {
    }

    public void onVideoPhoneCodecEvent(Object object) {
    }

    public void onVideoPhoneDsciEvent(Object object) {
    }

    public void onVideoPhoneStringEvent(Object object) {
    }

    public void onVideoPhoneRemoteMediaEvent(Object object) {
    }

    public void onVideoPhoneMMRingEvent(Object object) {
    }

    public void onVideoPhoneReleasingEvent(Object object) {
    }

    public void onVideoPhoneRecordVideoEvent(Object object) {
    }

    public void onVideoPhoneMediaStartEvent(Object object) {
    }

    public void onRauSuccessEvent() {
    }

    public void onClearCodeFallbackEvent() {
    }

    public void onRealSimStateChangedEvent() {
    }

    public void onExpireSimEvent(Object object) {
    }

    public void onEarlyMediaEvent(Object earlyMedia) {
    }

    public void onNetowrkErrorCodeChangedEvent(Object object) {
    }

    public void onAvailableNetworksEvent(Object object) {
    }

    public void onImsCsfbVendorCauseEvent(Object object) {
    }

    public void onHdStatusChangedEvent(Object object) {
    }

    public void onSubsidyLockEvent(Object object) {
    }

    public void onSimRefreshEvent() {
    }

    public void onModemStateChangedEvent(Object status, Object assertInfo) {
    }

    public void onMNOPResetModem() {
    }

    public void onSmartNrChangedEvent() {
    }

    public void onNrCfgInfoEvent(Object object) {
    }

    public void onSimmgrSimStateChangedEvent(Object object) {
    }

    public void onUnsolExceptionEvent(Object object) {
    }

    public void onNsaConnStatusEvent(Object object) {
    }

    public void onSib24StateChangedEvent(Object type, Object status) {
    }

    public void onReasonsForRegRejectedEvent(Object object) {
    }

    public void onPseudoStationInforReportEvent(Object object) {
    }

    public void onPostUrspEvent(Object object) {
    }

    public void onAbnormalPowerDetectionEvent(Object object) {
    }

    public void onRachFailEvent() {
    }

    public void onAtCmdEvent(Object object) {
    }
}
