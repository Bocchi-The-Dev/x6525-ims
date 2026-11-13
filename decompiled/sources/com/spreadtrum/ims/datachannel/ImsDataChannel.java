package com.spreadtrum.ims.datachannel;

import android.util.Log;
import com.newcalllib.datachannel.V1_0.IDCSendDataCallback;
import com.newcalllib.datachannel.V1_0.IImsDCObserver;
import com.newcalllib.datachannel.V1_0.IImsDataChannel;
import com.newcalllib.datachannel.V1_0.ImsDCStatus;
import com.unisoc.datachannel.DataChannelManager;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsDataChannel extends IImsDataChannel.Stub {
    public static final int DC_TYPE_APPLICATION = 2;
    public static final int DC_TYPE_BOOTSTRAP = 1;
    public static final int EVENT_DC_RELEASED = 100;
    private static final boolean IMS_DEBUG = true;
    public static final String STREAM_ID_BOOTSTRAP_0 = "0";
    public static final String STREAM_ID_BOOTSTRAP_100 = "100";
    private static final String TAG = ImsDataChannel.class.getSimpleName();
    private String mCallId;
    private String mCallSessionId;
    private ImsDataChannelConfiguration mDcConfig;
    private int mDcType;
    private String mDclabel;
    private IImsDCObserver mImsDCObserver;
    private ImsDataChannelService mImsDataChannelService;
    private DataChannelNegotiateResult mNegotiateResult;
    private int mSlotId;
    private ImsDCStatus mState;
    private String mStreamId;
    private String mSubprotocol;
    private long mBufferAmount = 2097152;
    private DataChannelManager mDataChannelManager = DataChannelManager.getInstance();

    public ImsDataChannel(int slotId, String callId, String streamId, ImsDataChannelService dcService) {
        this.mSlotId = slotId;
        this.mCallId = callId;
        this.mStreamId = streamId;
        this.mImsDataChannelService = dcService;
        if (STREAM_ID_BOOTSTRAP_0.equals(this.mStreamId) || STREAM_ID_BOOTSTRAP_100.equals(this.mStreamId)) {
            this.mDcType = 1;
        } else if (Integer.valueOf(this.mStreamId).intValue() >= 1000) {
            this.mDcType = 2;
        } else {
            logd("unknown dc type for streamid:" + this.mStreamId);
        }
        setState(ImsDCStatus.DC_STATE_CONNECTING);
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public void registerObserver(IImsDCObserver l) {
        logd("registerObserver ");
        this.mImsDCObserver = l;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public void unregisterObserver() {
        this.mImsDCObserver = null;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public boolean send(byte[] data, int length, IDCSendDataCallback l) {
        int result = this.mDataChannelManager.sendData(this.mSlotId, this.mCallId, this.mStreamId, length, data);
        try {
            l.onSendDataResult(result);
        } catch (Exception e) {
            logd("sendData-Exception: " + e);
        }
        return result == 20000;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public void close() {
        this.mImsDataChannelService.deleteDC(new String[]{this.mDclabel}, this.mSlotId, this.mCallId);
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public long bufferedAmount() {
        return this.mBufferAmount;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public String getDcLabel() {
        return this.mDclabel;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public String getSubProtocol() {
        return this.mSubprotocol;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public int getDCType() {
        return this.mDcType;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public ImsDCStatus getState() {
        return this.mState;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public String getTelecomCallId() {
        return this.mCallId;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public String getStreamId() {
        return this.mStreamId;
    }

    @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
    public String getPhoneNumber() {
        return "";
    }

    public String getCallSessionId() {
        return this.mCallSessionId;
    }

    public int getSlotId() {
        return this.mSlotId;
    }

    public ImsDataChannelConfiguration getConfig() {
        return this.mDcConfig;
    }

    public DataChannelNegotiateResult getNegotiateResult() {
        return this.mNegotiateResult;
    }

    public void setConfig(ImsDataChannelConfiguration dcConfig) {
        this.mDcConfig = dcConfig;
        this.mDclabel = this.mDcConfig.getLabel();
        this.mSubprotocol = this.mDcConfig.getSubprotocol();
    }

    public void setCallId(String callId) {
        this.mCallId = callId;
    }

    public void setCallSessionId(String callsessionid) {
        this.mCallSessionId = callsessionid;
    }

    public void setStreamId(String id) {
        this.mStreamId = id;
    }

    public void setSlotId(int slotId) {
        this.mSlotId = slotId;
    }

    public void setDcType(int type) {
        this.mDcType = type;
    }

    public void setNegotiateResult(DataChannelNegotiateResult result) {
        this.mNegotiateResult = result;
    }

    public void receiveMessage(byte[] data, int length) {
        if (this.mState == ImsDCStatus.DC_STATE_OPEN && this.mImsDCObserver != null) {
            try {
                this.mImsDCObserver.onMessage(data, length);
            } catch (Exception e) {
                logd("receiveMessage-Exception: " + e);
            }
        }
    }

    public void setState(ImsDCStatus state) {
        this.mState = state;
        logd("setState is " + this.mState);
    }

    public void updateBufferAmount(long amount) {
        this.mBufferAmount = amount;
        logd("updateBufferAmount is " + amount);
    }

    public void clear() {
        setState(ImsDCStatus.DC_STATE_CLOSED);
        this.mDcConfig = null;
        this.mImsDataChannelService = null;
    }

    public IImsDCObserver getImsDCObserver() {
        return this.mImsDCObserver;
    }

    private static void logd(String msg) {
        Log.d(TAG, msg);
    }
}
