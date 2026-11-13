package com.spreadtrum.ims.smsDomainSelection;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.SubscriptionManager;
import android.telephony.ims.stub.ImsSmsImplBase;
import android.util.Log;
import com.android.ims.internal.ImsSmsResponse;
import com.android.internal.telephony.CommandException;
import com.android.internal.telephony.uicc.IccUtils;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.srmi.rcs.Constants;
import com.spreadtrum.ims.vt.VideoCallEngine;
import java.util.Arrays;
import java.util.HashMap;
import vendor.unisoc.hardware.radio.ims.DataCallFailCauseExt;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class DomainSelectionSmsManager {
    private static final boolean DEBUG = true;
    private static final int EVENT_SEND_SMS_COMPLETE = 1001;
    private static final int EVENT_SMS_ACKNOWLEDGE = 1002;
    private static final int INVALID = -1;
    private static final int NO_ERROR_CODE = -1;
    private static final int SMS_SEND_FAIL_RETRY = 313;
    private static final String TAG = "DomainSelectionSmsManager";
    private Context mContext;
    private MyHandler mEventHandler;
    private HashMap<Integer, ImsSmsImpl> mSmsImpls = new HashMap<>();

    public DomainSelectionSmsManager(Context context) {
        this.mContext = context;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        this.mEventHandler = new MyHandler(thread.getLooper());
    }

    public int getMessageId() {
        return 1001;
    }

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.d(DomainSelectionSmsManager.TAG, "Handle the message: " + msg.what);
            switch (msg.what) {
                case 1001:
                    DomainSelectionSmsManager.this.handleSendComplete((AsyncResult) msg.obj);
                    break;
                case 1002:
                    DomainSelectionSmsManager.this.handleAckSms((AsyncResult) msg.obj);
                    break;
            }
        }
    }

    public ImsSmsImplBase getSmsImplementation(int phoneId, ImsRadioInterface imsRil) {
        if (this.mSmsImpls.size() < 1) {
            ImsSmsImpl smsImpl = new ImsSmsImpl(phoneId, imsRil);
            this.mSmsImpls.put(Integer.valueOf(phoneId), smsImpl);
            return smsImpl;
        }
        ImsSmsImpl smsImpl2 = this.mSmsImpls.get(Integer.valueOf(phoneId));
        if (smsImpl2 == null) {
            ImsSmsImpl smsImpl3 = new ImsSmsImpl(phoneId, imsRil);
            this.mSmsImpls.put(Integer.valueOf(phoneId), smsImpl3);
            return smsImpl3;
        }
        return smsImpl2;
    }

    private class ImsSmsImpl extends ImsSmsImplBase {
        private int mPhoneId;
        private ImsRadioInterface mRadioInterface;
        private boolean mReady = false;
        private String mTag;

        protected ImsSmsImpl(int phoneId, ImsRadioInterface imsRil) {
            this.mRadioInterface = null;
            Log.i(DomainSelectionSmsManager.TAG, "new ImsSmsImpl[" + phoneId + "]");
            this.mTag = "ImsSmsImpl[" + phoneId + "]";
            this.mPhoneId = phoneId;
            this.mRadioInterface = imsRil;
        }

        public void acknowledgeSms(int token, int messageRef, int result) {
            Log.i(this.mTag, "Acknowledge the sms: token[" + token + "], messageRef[" + messageRef + "], result[" + result + "]");
            int[] smsObj = {token, messageRef, this.mPhoneId};
            Message reply = DomainSelectionSmsManager.this.mEventHandler.obtainMessage(1002, smsObj);
            if (this.mRadioInterface != null) {
                this.mRadioInterface.acknowledgeSms(true, result, reply);
            }
        }

        public void acknowledgeSmsReport(int token, int messageRef, int result) {
            Log.i(this.mTag, "acknowledgeSmsReport the sms: token[" + token + "], messageRef[" + messageRef + "], result[" + result + "]");
            acknowledgeSms(token, messageRef, result);
        }

        public void sendSms(int token, int messageRef, String format, String smsc, boolean retry, byte[] pdu) {
            Log.i(this.mTag, "Send the sms: token[" + token + "], messageRef[" + messageRef + "], smsc[" + smsc + "], retry[" + retry + "], pdu[" + Arrays.toString(pdu) + "]:" + IccUtils.bytesToHexString(pdu));
            int[] smsObj = {token, messageRef, this.mPhoneId};
            Message reply = DomainSelectionSmsManager.this.mEventHandler.obtainMessage(1001, smsObj);
            if (this.mRadioInterface != null) {
                this.mRadioInterface.sendSms(messageRef, format, smsc, retry, IccUtils.bytesToHexString(pdu), reply);
            }
        }

        public void onReady() {
            Log.d(this.mTag, "Connect to MmTelFeatureConnection. SmsImpl[" + this.mPhoneId + "] ready.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendComplete(AsyncResult ar) {
        if (ar == null || !isValid(ar)) {
            return;
        }
        int[] obj = (int[]) ar.userObj;
        ImsSmsResponse smsResponse = (ImsSmsResponse) ar.result;
        int token = obj[0];
        int phoneId = obj[2];
        int messageRef = smsResponse.getMessageRef();
        Log.d(TAG, "handleSendComplete token: " + token + ", messageRef = " + messageRef + ", phoneId =" + phoneId);
        ImsSmsImpl imsSmsImpl = this.mSmsImpls.get(Integer.valueOf(phoneId));
        if (imsSmsImpl == null) {
            return;
        }
        handleSendSmsResult(ar, imsSmsImpl, token, messageRef, smsResponse);
    }

    private boolean isValid(AsyncResult ar) {
        int[] obj = (int[]) ar.userObj;
        int phoneId = -1;
        if (obj != null && obj.length == 3) {
            phoneId = obj[2];
        }
        return (obj == null || obj.length != 3 || !SubscriptionManager.isValidSlotIndex(phoneId) || obj[0] == -1 || obj[1] == -1) ? false : true;
    }

    private void handleSendSmsResult(AsyncResult ar, ImsSmsImpl imsSmsImpl, int token, int messageRef, ImsSmsResponse smsResponse) {
        int reason;
        if (ar.exception == null) {
            imsSmsImpl.onSendSmsResultSuccess(token, messageRef);
            return;
        }
        if (!(ar.exception instanceof CommandException)) {
            reason = 124;
        } else {
            CommandException.Error err = ar.exception.getCommandError();
            int reason2 = rilErrorToSmsManagerResult(err);
            reason = reason2;
        }
        int errorCode = smsResponse != null ? smsResponse.getErrorCode() : -1;
        int status = errorCodeToStatus(reason);
        Log.d(TAG, "handleSendComplete status: " + status + ", reason =" + reason + ", errorCode =" + errorCode);
        imsSmsImpl.onSendSmsResultError(token, messageRef, status, reason, errorCode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAckSms(AsyncResult ar) {
        if (ar == null || !isValid(ar)) {
            return;
        }
        if (ar.exception == null) {
            Log.d(TAG, "handleAckSms Success!");
        } else {
            Log.d(TAG, "handleAckSms Failed!");
        }
    }

    private int errorCodeToStatus(int errorCode) {
        Log.d(TAG, "errorCodeToStatus: " + errorCode);
        switch (errorCode) {
            case 101:
                return 3;
            default:
                return 2;
        }
    }

    /* JADX INFO: renamed from: com.spreadtrum.ims.smsDomainSelection.DomainSelectionSmsManager$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$internal$telephony$CommandException$Error = new int[CommandException.Error.values().length];

        static {
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.RADIO_NOT_AVAILABLE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SMS_FAIL_RETRY.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NETWORK_REJECT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_STATE.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_ARGUMENTS.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NO_MEMORY.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.REQUEST_RATE_LIMITED.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_SMS_FORMAT.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SYSTEM_ERR.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.ENCODING_ERR.ordinal()] = 10;
            } catch (NoSuchFieldError e10) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.MODEM_ERR.ordinal()] = 11;
            } catch (NoSuchFieldError e11) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NETWORK_ERR.ordinal()] = 12;
            } catch (NoSuchFieldError e12) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INTERNAL_ERR.ordinal()] = 13;
            } catch (NoSuchFieldError e13) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.REQUEST_NOT_SUPPORTED.ordinal()] = 14;
            } catch (NoSuchFieldError e14) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_MODEM_STATE.ordinal()] = 15;
            } catch (NoSuchFieldError e15) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NETWORK_NOT_READY.ordinal()] = 16;
            } catch (NoSuchFieldError e16) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.OPERATION_NOT_ALLOWED.ordinal()] = 17;
            } catch (NoSuchFieldError e17) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NO_RESOURCES.ordinal()] = 18;
            } catch (NoSuchFieldError e18) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.REQUEST_CANCELLED.ordinal()] = 19;
            } catch (NoSuchFieldError e19) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_ABSENT.ordinal()] = 20;
            } catch (NoSuchFieldError e20) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.FDN_CHECK_FAILURE.ordinal()] = 21;
            } catch (NoSuchFieldError e21) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIMULTANEOUS_SMS_AND_CALL_NOT_ALLOWED.ordinal()] = 22;
            } catch (NoSuchFieldError e22) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.ACCESS_BARRED.ordinal()] = 23;
            } catch (NoSuchFieldError e23) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.BLOCKED_DUE_TO_CALL.ordinal()] = 24;
            } catch (NoSuchFieldError e24) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_SMSC_ADDRESS.ordinal()] = 25;
            } catch (NoSuchFieldError e25) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_RESPONSE.ordinal()] = 26;
            } catch (NoSuchFieldError e26) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_PIN2.ordinal()] = 27;
            } catch (NoSuchFieldError e27) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_PUK2.ordinal()] = 28;
            } catch (NoSuchFieldError e28) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SUBSCRIPTION_NOT_AVAILABLE.ordinal()] = 29;
            } catch (NoSuchFieldError e29) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_ERR.ordinal()] = 30;
            } catch (NoSuchFieldError e30) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.INVALID_SIM_STATE.ordinal()] = 31;
            } catch (NoSuchFieldError e31) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NO_SMS_TO_ACK.ordinal()] = 32;
            } catch (NoSuchFieldError e32) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_BUSY.ordinal()] = 33;
            } catch (NoSuchFieldError e33) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.SIM_FULL.ordinal()] = 34;
            } catch (NoSuchFieldError e34) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NO_SUBSCRIPTION.ordinal()] = 35;
            } catch (NoSuchFieldError e35) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.NO_NETWORK_FOUND.ordinal()] = 36;
            } catch (NoSuchFieldError e36) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.DEVICE_IN_USE.ordinal()] = 37;
            } catch (NoSuchFieldError e37) {
            }
            try {
                $SwitchMap$com$android$internal$telephony$CommandException$Error[CommandException.Error.ABORTED.ordinal()] = 38;
            } catch (NoSuchFieldError e38) {
            }
        }
    }

    private int rilErrorToSmsManagerResult(CommandException.Error rilError) {
        Log.d(TAG, "rilErrorToSmsManagerResult: " + rilError);
        switch (AnonymousClass1.$SwitchMap$com$android$internal$telephony$CommandException$Error[rilError.ordinal()]) {
            case 1:
                return 100;
            case 2:
                return 101;
            case 3:
                return 102;
            case 4:
                return 103;
            case 5:
                return 104;
            case 6:
                return VideoCallEngine.MEDIA_CALLEVENT_CODEC_SET_PARAM_ENCODER;
            case 7:
                return VideoCallEngine.MEDIA_CALLEVENT_CODEC_START;
            case 8:
                return VideoCallEngine.MEDIA_CALLEVENT_CODEC_CLOSE;
            case 9:
                return VideoCallEngine.MEDIA_CALLEVENT_MEDIA_START;
            case 10:
                return 109;
            case 11:
                return 111;
            case 12:
                return DataCallFailCauseExt.APN_TYPE_CONFLICT;
            case 13:
                return DataCallFailCauseExt.INVALID_PCSCF_ADDR;
            case 14:
                return DataCallFailCauseExt.INTERNAL_CALL_PREEMPT_BY_HIGH_PRIO_APN;
            case 15:
                return DataCallFailCauseExt.EMM_ACCESS_BARRED;
            case 16:
                return DataCallFailCauseExt.EMERGENCY_IFACE_ONLY;
            case 17:
                return DataCallFailCauseExt.IFACE_MISMATCH;
            case 18:
                return DataCallFailCauseExt.COMPANION_IFACE_IN_USE;
            case 19:
                return DataCallFailCauseExt.IP_ADDRESS_MISMATCH;
            case 20:
                return DataCallFailCauseExt.IFACE_AND_POL_FAMILY_MISMATCH;
            case 21:
                return 6;
            case 22:
                return DataCallFailCauseExt.EMM_ACCESS_BARRED_INFINITE_RETRY;
            case 23:
                return DataCallFailCauseExt.AUTH_FAILURE_ON_EMERGENCY_CALL;
            case 24:
                return DataCallFailCauseExt.INVALID_DNS_ADDR;
            case 25:
                return 19;
            case 26:
                return 125;
            case 27:
                return Constants.RCSSRAttr.TYPE_ID_RCSSR_MAX;
            case 28:
                return 127;
            case 29:
                return 128;
            case 30:
                return com.spreadtrum.ims.n3am.vowifi.Constants.CmMsgId.NOTIFY_COUNTRY_REQ;
            case 31:
                return com.spreadtrum.ims.n3am.vowifi.Constants.CmMsgId.NOTIFY_OBSERVE_WIFI_REQ;
            case 32:
                return com.spreadtrum.ims.n3am.vowifi.Constants.CmMsgId.NOTIFY_WIFI_STATUS_REQ;
            case 33:
                return com.spreadtrum.ims.n3am.vowifi.Constants.CmMsgId.NOTIFY_RECONNECT_WIFI_REQ;
            case 34:
                return 133;
            case 35:
                return 134;
            case 36:
                return 135;
            case 37:
                return 136;
            case 38:
                return 137;
            default:
                return DataCallFailCauseExt.INVALID_PCSCF_OR_DNS_ADDRESS;
        }
    }
}
