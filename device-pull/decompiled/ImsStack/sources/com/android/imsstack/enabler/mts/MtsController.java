package com.android.imsstack.enabler.mts;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.util.Base64;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MtsController {
    private IBaseContext mContext;
    private MessageHandler mHandler;
    private Listener mListener;
    private MtsJni mMtsJni;
    private int mRetryCount;
    private int mSlotId;
    private boolean mUseDialedNumber;

    public abstract class Listener {
        public abstract void notifyIncomingMessage(int i, byte[] bArr);

        public abstract void notifyStatusForOutgoingMessage(int i, int i2, int i3);
    }

    public MtsController(IBaseContext iBaseContext) {
        this.mContext = null;
        this.mSlotId = -1;
        this.mHandler = null;
        this.mListener = null;
        this.mUseDialedNumber = false;
        this.mRetryCount = 0;
        ImsLog.d(iBaseContext.getSlotId(), "");
        this.mContext = iBaseContext;
        this.mSlotId = iBaseContext.getSlotId();
        this.mHandler = new MessageHandler(this.mContext.getCallLooper());
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null) {
            CarrierConfig carrierConfig = configInterface.getCarrierConfig();
            if (carrierConfig == null) {
                ImsLog.w(this.mSlotId, "CarrierConfig is null");
                return;
            } else {
                this.mUseDialedNumber = carrierConfig.getBoolean("imssms.sms_use_dialed_number_for_request_uri_bool");
                return;
            }
        }
        ImsLog.w(this.mSlotId, "config is null");
    }

    public MtsController(IBaseContext iBaseContext, Looper looper) {
        this.mContext = null;
        this.mSlotId = -1;
        this.mHandler = null;
        this.mListener = null;
        this.mUseDialedNumber = false;
        this.mRetryCount = 0;
        ImsLog.d(iBaseContext.getSlotId(), "");
        this.mContext = iBaseContext;
        this.mSlotId = iBaseContext.getSlotId();
        this.mHandler = new MessageHandler(looper);
    }

    public void setListener(Listener listener) {
        this.mListener = listener;
    }

    public void startNativeConnection() {
        ImsLog.d(this.mSlotId, "");
        MtsJni mtsJni = MtsJni.getInstance();
        this.mMtsJni = mtsJni;
        mtsJni.init(this.mHandler, this.mSlotId);
    }

    public void startNativeConnection(MtsJni mtsJni) {
        this.mMtsJni = mtsJni;
        mtsJni.init(this.mHandler, this.mSlotId);
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    public boolean sendMessage(int i, byte[] bArr, String str, String str2, int i2) {
        return sendMessage(i, bArr, str, str2, i2, false);
    }

    public boolean sendMessage(int i, byte[] bArr, String str, String str2, int i2, boolean z) {
        int i3 = this.mSlotId;
        if (bArr == null) {
            ImsLog.e(i3, "smsData is null");
            processNotifySendMoSmsError(i, i2, 2);
            return false;
        }
        ImsLog.d(i3, "smsFormat : " + i + ", smsDataLength = " + bArr.length + ", psiSmsc = " + str + ", dialedNumber = " + str2 + ", seqId = " + i2 + ", isRetry = " + z);
        if (z) {
            this.mRetryCount++;
        } else {
            this.mRetryCount = 0;
        }
        String strEncodeToString = Base64.encodeToString(bArr, 0);
        if (strEncodeToString == null || str == null) {
            processNotifySendMoSmsError(i, i2, 3);
            return false;
        }
        Parcel parcelObtain = Parcel.obtain();
        if (parcelObtain == null) {
            ImsLog.e(this.mSlotId, "parcel is null");
            processNotifySendMoSmsError(i, i2, 3);
            return false;
        }
        if (this.mUseDialedNumber) {
            if (str2 == null) {
                processNotifySendMoSmsError(i, i2, 3);
                return false;
            }
            str = str2;
        }
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        parcelObtain.writeInt(1001);
        parcelObtain.writeInt(i);
        parcelObtain.writeString(strEncodeToString);
        parcelObtain.writeString(str);
        parcelObtain.writeInt(i2);
        parcelObtain.writeBoolean(telephonyInterface != null ? telephonyInterface.isEmergencyNumber(str2) : false);
        parcelObtain.writeInt(this.mRetryCount);
        this.mMtsJni.sendMessage(parcelObtain, this.mSlotId);
        return true;
    }

    public void notifyMoSmsTimedOut() {
        ImsLog.d(this.mSlotId, "notifyMoSmsTimedOut");
        Parcel parcelObtain = Parcel.obtain();
        if (parcelObtain == null) {
            ImsLog.e(this.mSlotId, "parcel is null");
        } else {
            parcelObtain.writeInt(1002);
            this.mMtsJni.sendMessage(parcelObtain, this.mSlotId);
        }
    }

    public void notifyMtSmsTimedOut(int i) {
        ImsLog.d(this.mSlotId, "notifyMtSmsTimedOut, messageRef: " + i);
        Parcel parcelObtain = Parcel.obtain();
        if (parcelObtain == null) {
            ImsLog.e(this.mSlotId, "parcel is null");
            return;
        }
        parcelObtain.writeInt(1003);
        parcelObtain.writeInt(i);
        this.mMtsJni.sendMessage(parcelObtain, this.mSlotId);
    }

    private void processNotifySendMoSmsError(int i, int i2, int i3) {
        ImsLog.d(this.mSlotId, "");
        if (this.mHandler == null) {
            ImsLog.e(this.mSlotId, "mHandler is null");
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putInt("ReportMOStatus_reason", i3);
        bundle.putInt("ReportMOStatus_smsFormat", i);
        bundle.putInt("ReportMOStatus_seqId", i2);
        Message messageObtain = Message.obtain();
        messageObtain.what = 1;
        messageObtain.obj = bundle;
        this.mHandler.sendMessage(messageObtain);
    }

    class MessageHandler extends Handler {
        public MessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.i(MtsController.this.mSlotId, "MessageHandler - what=" + message.what);
            if (MtsController.this.mListener == null) {
                ImsLog.e(MtsController.this.mSlotId, "mListener is null");
                return;
            }
            int i = message.what;
            if (i != 1) {
                if (i != 2) {
                    return;
                }
                MtsController.this.mListener.notifyIncomingMessage(message.arg1, Base64.decode(((String) message.obj).replaceAll("\\s", ""), 1));
                return;
            }
            Bundle bundle = (Bundle) message.obj;
            MtsController.this.mListener.notifyStatusForOutgoingMessage(bundle.getInt("ReportMOStatus_reason", 0), bundle.getInt("ReportMOStatus_smsFormat", 0), bundle.getInt("ReportMOStatus_seqId", -1));
        }
    }
}
