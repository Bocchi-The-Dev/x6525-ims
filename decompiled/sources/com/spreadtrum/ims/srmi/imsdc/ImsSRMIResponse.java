package com.spreadtrum.ims.srmi.imsdc;

import android.os.AsyncResult;
import android.os.Message;
import android.util.Log;
import com.spreadtrum.ims.datachannel.DataChannelNegotiateResult;
import com.spreadtrum.ims.srmi.SRMIRequest;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsSRMIResponse {
    private static final String TAG = "[IMSDC_SRMI] " + ImsSRMIResponse.class.getSimpleName();
    private Boolean DEBUG = true;
    private SrmiServiceProxy.SrmiChannel mChannelSim1;
    private SrmiServiceProxy.SrmiChannel mChannelSim2;
    ImsSRMIInterface mSil;

    public ImsSRMIResponse(ImsSRMIInterface sil) {
        this.mChannelSim1 = null;
        this.mChannelSim2 = null;
        Log.d(TAG, "Enter request resolver.");
        this.mSil = sil;
        this.mChannelSim1 = this.mSil.getIMSDCChannel(0);
        IMSDCMsgReqReceiver mIMSDCMsgReqReceiverSIM1 = new IMSDCMsgReqReceiver(0);
        this.mChannelSim1.registerRequestMsgReceiver(mIMSDCMsgReqReceiverSIM1);
        this.mChannelSim2 = this.mSil.getIMSDCChannel(1);
        IMSDCMsgReqReceiver mIMSDCMsgReqReceiverSIM2 = new IMSDCMsgReqReceiver(1);
        this.mChannelSim2.registerRequestMsgReceiver(mIMSDCMsgReqReceiverSIM2);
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

    private class IMSDCMsgReqReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        private int mPhoneId;

        public IMSDCMsgReqReceiver(int PhoneId) {
            super(3, 4);
            this.mPhoneId = PhoneId;
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            if (ImsSRMIResponse.this.getchannel(this.mPhoneId) != null) {
                Log.i(ImsSRMIResponse.TAG, "IMSDCMsgReqReceiver channel: " + ImsSRMIResponse.this.getchannel(this.mPhoneId).getName() + "IMSDCMsgReqReceiver recieve the message: " + msgId);
            }
            switch (msgId) {
                case 3:
                    ImsSRMIResponse.this.responseNegotiateResultFail(this.mPhoneId, msgId);
                    break;
                case 4:
                    ImsSRMIResponse.this.responseNegotiateResultEstablished(this.mPhoneId, msgId);
                    break;
            }
        }
    }

    public void responseNegotiateResultFail(int PhoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel mChannel = getchannel(PhoneId);
        if (mChannel == null) {
            Log.d(TAG, "SrmiChannel is null");
            return;
        }
        try {
            int mserial = mChannel.getIntExtra(msgId, 0);
            SRMIRequest sr = this.mSil.processResponse(mserial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + mserial);
                return;
            }
            DataChannelNegotiateResult negotiateFail = new DataChannelNegotiateResult();
            negotiateFail.setNegotiateResult(0);
            negotiateFail.setSlotId(PhoneId);
            negotiateFail.setCallSessionId(String.valueOf(mChannel.getIntExtra(msgId, 2)));
            negotiateFail.setStreamid(mChannel.getStringExtra(msgId, 3));
            sendMessageResponse(sr.mResult, negotiateFail);
        } catch (Exception e) {
            Log.e(TAG, "Failed to responseNegotiateResultFail as ex: " + e.toString());
        }
    }

    public void responseNegotiateResultEstablished(int PhoneId, int msgId) {
        SrmiServiceProxy.SrmiChannel mChannel = getchannel(PhoneId);
        if (mChannel == null) {
            Log.d(TAG, "SrmiChannel is null");
            return;
        }
        try {
            int mserial = mChannel.getIntExtra(msgId, 0);
            DataChannelNegotiateResult negotiateEstablished = new DataChannelNegotiateResult();
            negotiateEstablished.setNegotiateResult(1);
            negotiateEstablished.setSlotId(PhoneId);
            negotiateEstablished.setCallSessionId(String.valueOf(mChannel.getIntExtra(msgId, 2)));
            negotiateEstablished.setStreamid(mChannel.getStringExtra(msgId, 3));
            negotiateEstablished.setIpType(Integer.valueOf(mChannel.getIntExtra(msgId, 14)));
            negotiateEstablished.setLocalIp(mChannel.getStringExtra(msgId, 15));
            negotiateEstablished.setRemoteIp(mChannel.getStringExtra(msgId, 16));
            negotiateEstablished.setLocalPort(Integer.valueOf(mChannel.getIntExtra(msgId, 17)));
            negotiateEstablished.setRemotePort(Integer.valueOf(mChannel.getIntExtra(msgId, 18)));
            negotiateEstablished.setMaxMessageSize(Integer.valueOf(mChannel.getIntExtra(msgId, 13)));
            negotiateEstablished.setLocalSctpPort(Integer.valueOf(mChannel.getIntExtra(msgId, 19)));
            negotiateEstablished.setRemoteSctpPort(Integer.valueOf(mChannel.getIntExtra(msgId, 20)));
            negotiateEstablished.setLocalTlsId(mChannel.getStringExtra(msgId, 21));
            negotiateEstablished.setRemoteTlsId(mChannel.getStringExtra(msgId, 22));
            negotiateEstablished.setLocalSetupRole(mChannel.getStringExtra(msgId, 23));
            negotiateEstablished.setRemoteSetupRole(mChannel.getStringExtra(msgId, 24));
            negotiateEstablished.setDclabel(mChannel.getStringExtra(msgId, 4));
            negotiateEstablished.setSubprotocol(mChannel.getStringExtra(msgId, 5));
            negotiateEstablished.setRemoteFingerprint(mChannel.getStringExtra(msgId, 1));
            if (mserial == -1) {
                Log.d(TAG, "mserial = " + mserial);
                this.mSil.mUnsolDCNegotiateRegistrants.notifyRegistrants(new AsyncResult((Object) null, negotiateEstablished, (Throwable) null));
                return;
            }
            SRMIRequest sr = this.mSil.processResponse(mserial);
            if (sr == null) {
                Log.d(TAG, "SRMIRequest is null, serialid: " + mserial);
            } else {
                sendMessageResponse(sr.mResult, negotiateEstablished);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to responseNegotiateResultEstablished as ex: " + e.toString());
        }
    }

    static void sendMessageResponse(Message msg, Object ret) {
        if (msg != null) {
            AsyncResult.forMessage(msg, ret, (Throwable) null);
            msg.sendToTarget();
        }
    }
}
