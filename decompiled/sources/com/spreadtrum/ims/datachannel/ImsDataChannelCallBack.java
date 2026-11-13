package com.spreadtrum.ims.datachannel;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsDataChannelCallBack {
    public static final int DATA_CHANNEL_CREATED_FAILED = 0;
    public static final int DATA_CHANNEL_CREATED_SUCCESS = 1;
    public static final int DATA_CHANNEL_STATUS_CLOSED = 3;
    public static final int DATA_CHANNEL_STATUS_CLOSING = 2;
    public static final int DATA_CHANNEL_STATUS_CONNECTING = 0;
    public static final int DATA_CHANNEL_STATUS_OPEN = 1;

    public void onCreateDataChannelCompleted(String streamId, int result) {
    }

    public void onDataChannelStatusChanged(String streamId, int status) {
    }

    public void onMessage(String streamId, byte[] data, int length) {
    }

    public void onSendDataResult(int state) {
    }

    public void onBufferAmountChanged(String streamId, int amount) {
    }
}
