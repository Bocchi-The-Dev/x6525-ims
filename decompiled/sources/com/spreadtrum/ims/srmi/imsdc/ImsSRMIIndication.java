package com.spreadtrum.ims.srmi.imsdc;

import android.os.AsyncResult;
import android.util.Log;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIIndication {
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    ImsSRMIInterface mSil;
    private static final String TAG = "[IMSDC_SRMI] " + ImsSRMIIndication.class.getSimpleName();
    private static boolean DEBUG = true;

    public ImsSRMIIndication(ImsSRMIInterface sil) {
        Log.d(TAG, "Enter ImsSRMIIndication.");
        this.mSil = sil;
        this.mChannelSim1 = this.mSil.getIMSDCChannel(0);
        IMSDCMsgIndReceiver mIMSDCMsgIndReceiverSIM1 = new IMSDCMsgIndReceiver(0);
        this.mChannelSim1.registerRequestMsgReceiver(mIMSDCMsgIndReceiverSIM1);
        this.mChannelSim2 = this.mSil.getIMSDCChannel(1);
        IMSDCMsgIndReceiver mIMSDCMsgIndReceiverSIM2 = new IMSDCMsgIndReceiver(1);
        this.mChannelSim2.registerRequestMsgReceiver(mIMSDCMsgIndReceiverSIM2);
    }

    private class IMSDCMsgIndReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        private int mPhoneId;

        public IMSDCMsgIndReceiver(int PhoneId) {
            super(6);
            this.mPhoneId = PhoneId;
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            if (ImsSRMIIndication.this.getchannel(this.mPhoneId) != null) {
                Log.i(ImsSRMIIndication.TAG, "IMSDCMsgIndReceiver channel: " + ImsSRMIIndication.this.getchannel(this.mPhoneId).getName() + "IMSDCMsgIndReceiver recieve the message: " + msgId);
            }
            switch (msgId) {
                case 6:
                    ImsSRMIIndication.this.DataChannelStateChangedInd(this.mPhoneId, msgId);
                    break;
            }
        }
    }

    public void DataChannelStateChangedInd(int PhoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel mChannel = getchannel(PhoneId);
        if (mChannel == null) {
            Log.d(TAG, "SrmiChannel is null");
            return;
        }
        try {
            if (this.mSil.mUnsolDataChannelStateRegistrants != null) {
                String[] result = {String.valueOf(PhoneId), String.valueOf(mChannel.getIntExtra(msgId, 2)), mChannel.getStringExtra(msgId, 3)};
                this.mSil.mUnsolDataChannelStateRegistrants.notifyRegistrants(new AsyncResult((Object) null, result, (Throwable) null));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to handle DataChannelStateChangedInd as ex: " + e.toString());
        }
    }

    public SrmiServiceProxy.SrmiChannel getchannel(int PhoneId) {
        if (PhoneId == 0) {
            return this.mChannelSim1;
        }
        if (PhoneId == 1) {
            return this.mChannelSim2;
        }
        Log.d(TAG, "Valid PhoneId: " + PhoneId);
        return null;
    }

    private class Response {
        public SrmiServiceProxy.SrmiChannel mMsgChannel;
        public int mRequestMsgId;
        public SrmiServiceProxy.SrmiMsg mResponseMsg;

        public Response(int requestMsgId, SrmiServiceProxy.SrmiMsg responseMsg, SrmiServiceProxy.SrmiChannel channel) {
            this.mRequestMsgId = -1;
            this.mResponseMsg = null;
            this.mMsgChannel = null;
            this.mRequestMsgId = requestMsgId;
            this.mResponseMsg = responseMsg;
            this.mMsgChannel = channel;
        }

        public void addRspAttr(SrmiServiceProxy.SrmiMsgAttr attr) {
            if (attr != null) {
                this.mResponseMsg.addAttr(attr);
            }
        }

        public void send() {
            this.mMsgChannel.sendMsg(this.mResponseMsg);
        }
    }
}
