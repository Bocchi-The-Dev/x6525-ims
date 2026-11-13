package com.unisoc.datachannel;

import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import com.spreadtrum.ims.datachannel.DataChannelNegotiateResult;
import com.spreadtrum.ims.datachannel.ImsDataChannelConfiguration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class PeerConnectionHandler {
    private static final String BOOTSTRAP_DATA_CHANNEL_STREAM_ID_0 = "0";
    private static final String BOOTSTRAP_DATA_CHANNEL_STREAM_ID_100 = "100";
    public static final int DATA_CHANNEL_CREATED_FAILED = 0;
    public static final int DATA_CHANNEL_CREATED_SUCCESS = 1;
    public static final int DATA_CHANNEL_STATUS_CLOSED = 3;
    public static final int DATA_CHANNEL_STATUS_CLOSING = 2;
    public static final int DATA_CHANNEL_STATUS_CONNECTING = 0;
    public static final int DATA_CHANNEL_STATUS_INVALID = -1;
    public static final int DATA_CHANNEL_STATUS_OPEN = 1;
    public static final int PEER_CONNECTION_STATE_CLOSED = 5;
    public static final int PEER_CONNECTION_STATE_CONNECTED = 2;
    public static final int PEER_CONNECTION_STATE_CONNECTING = 1;
    public static final int PEER_CONNECTION_STATE_DISCONNECTED = 3;
    public static final int PEER_CONNECTION_STATE_FAILED = 4;
    public static final int PEER_CONNECTION_STATE_NEW = 0;
    private static String TAG = "PeerConnectionHandler";
    private String mCallId;
    private ImsDataChannelConfiguration mConfig;
    private DataChannelManager mDcManager;
    private DataChannelNegotiateResult mNegotiateResult;
    private int mPcId;
    private int mSlotId;
    private int mPcState = 0;
    private HashMap<String, Integer> mDataChannelStates = new HashMap<>();

    public PeerConnectionHandler(DataChannelManager dcManager, int slotId, String callId, int pcId, ImsDataChannelConfiguration config, DataChannelNegotiateResult negotiateResult) {
        this.mPcId = -1;
        this.mSlotId = -1;
        this.mCallId = "";
        this.mDcManager = dcManager;
        this.mSlotId = slotId;
        this.mCallId = callId;
        this.mPcId = pcId;
        this.mConfig = config;
        this.mNegotiateResult = negotiateResult;
        Log.i(TAG, "PeerConnectionHandler create.");
    }

    public void emplacePendingdataChannel(String streamId) {
        Log.i(TAG, "emplacePendingdataChannel streamId:" + streamId);
        String id = "";
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            if (key.equals(streamId)) {
                id = key;
            }
        }
        if (TextUtils.isEmpty(id)) {
            this.mDataChannelStates.put(streamId, 0);
        }
    }

    public void flushPendingdataChannel() {
        Log.i(TAG, "flushPendingdataChannel pcid:" + this.mPcId + ", size:" + this.mDataChannelStates.size());
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            int state = entry.getValue().intValue();
            Log.i(TAG, "flushPendingdataChannel state:" + state);
            if (state == 0) {
                setupDataChannel(entry.getKey());
            }
        }
    }

    public void setupPeerConnection() {
        Parcel param = Parcel.obtain();
        param.writeInt(this.mNegotiateResult.getIpType().intValue());
        param.writeString8(this.mNegotiateResult.getLocalIp());
        param.writeString8(this.mNegotiateResult.getRemoteIp());
        param.writeString8(Integer.toString(this.mNegotiateResult.getLocalPort().intValue()));
        param.writeString8(Integer.toString(this.mNegotiateResult.getRemotePort().intValue()));
        param.writeInt(this.mNegotiateResult.getMaxMessageSize().intValue());
        param.writeInt(this.mNegotiateResult.getLocalSctpPort().intValue());
        param.writeInt(this.mNegotiateResult.getRemoteSctpPort().intValue());
        param.writeString8(this.mNegotiateResult.getLocalTlsId());
        param.writeString8(this.mNegotiateResult.getRemoteTlsId());
        param.writeString8(this.mNegotiateResult.getLocalSetupRole());
        param.writeString8(this.mNegotiateResult.getRemoteSetupRole());
        param.setDataPosition(0);
        Log.d(TAG, "setupPeerConnection param.dataSize(): " + param.dataSize());
        this.mDcManager.setupPeerConnection(this.mPcId, param);
        param.recycle();
    }

    public void releaseDataChannel(String streamId) {
        boolean matched = false;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            int state = entry.getValue().intValue();
            if (key.equals(streamId) && state != 3 && state != 2) {
                matched = true;
                this.mDcManager.releaseDataChannel(this.mPcId, Integer.parseInt(key));
            }
        }
        if (matched) {
            this.mDataChannelStates.replace(streamId, 2);
        }
    }

    public void releaseAllDataChannel() {
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            int state = entry.getValue().intValue();
            if (state != 3 && state != 2) {
                this.mDcManager.releaseDataChannel(this.mPcId, Integer.parseInt(key));
                entry.setValue(2);
            }
        }
    }

    public void updateDataChannelState(String streamId, int newState) {
        boolean isClosed = false;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            int state = entry.getValue().intValue();
            if (key.equals(streamId) && state != newState) {
                entry.setValue(Integer.valueOf(newState));
                if (newState == 3) {
                    isClosed = true;
                }
            }
        }
        if (isClosed) {
            this.mDataChannelStates.remove(streamId);
        }
    }

    private void setupDataChannel(String streamId) {
        boolean matched = false;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            int state = entry.getValue().intValue();
            if (key.equals(streamId) && state == 0) {
                matched = true;
                Parcel param = Parcel.obtain();
                Log.d(TAG, "setupDataChannel mConfig.getLabel(): " + this.mConfig.getLabel());
                Log.d(TAG, "setupDataChannel mConfig.getSubprotocol(): " + this.mConfig.getSubprotocol());
                param.writeString8(this.mConfig.getLabel());
                param.writeInt(this.mConfig.getUseCase());
                param.writeString8(this.mConfig.getSubprotocol());
                param.writeInt(this.mConfig.getOrdered());
                param.writeInt(this.mConfig.getMaxretr().intValue());
                param.writeInt(this.mConfig.getMaxtime().intValue());
                param.writeInt(this.mConfig.getPriority().intValue());
                if (streamId.equals("0") || streamId.equals("100")) {
                    param.writeInt(1);
                } else {
                    param.writeInt(this.mConfig.getAutoAcceptDcSetup().intValue());
                }
                param.writeInt(this.mConfig.getMaxMessageSize().intValue());
                param.setDataPosition(0);
                Log.d(TAG, "setupDataChannel param.dataSize(): " + param.dataSize());
                this.mDcManager.setupDataChannel(this.mPcId, Integer.parseInt(key), param);
                param.recycle();
            }
        }
        if (matched) {
            this.mDataChannelStates.replace(streamId, 0);
        }
    }

    public void setPcState(int pcState) {
        this.mPcState = pcState;
    }

    public int getPcState() {
        return this.mPcState;
    }

    public int getDcState(String streamId) {
        int dcState = -1;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            if (key.equals(streamId)) {
                dcState = entry.getValue().intValue();
            }
        }
        return dcState;
    }

    public boolean isDcExist(int slotId, String callId, String streamId) {
        if (slotId != this.mSlotId || !callId.equals(this.mCallId)) {
            return false;
        }
        boolean exist = false;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            if (key.equals(streamId)) {
                exist = true;
            }
        }
        return exist;
    }

    public boolean isDcExist(String streamId) {
        boolean exist = false;
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            if (key.equals(streamId)) {
                exist = true;
            }
        }
        return exist;
    }

    public ArrayList<String> getAllStreamIds() {
        ArrayList<String> streamIds = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : this.mDataChannelStates.entrySet()) {
            String key = entry.getKey();
            streamIds.add(key);
        }
        return streamIds;
    }

    public int getSlotId() {
        return this.mSlotId;
    }

    public String getCallId() {
        return this.mCallId;
    }

    public int getPcId() {
        return this.mPcId;
    }

    public void setCallId(String callId) {
        this.mCallId = callId;
    }

    public ImsDataChannelConfiguration getImsDcConfiguration() {
        return this.mConfig;
    }

    public DataChannelNegotiateResult getNegotiateResult() {
        return this.mNegotiateResult;
    }

    private void log(String msg) {
        Log.d(TAG, msg);
    }

    public void releasePcHander() {
        Log.d(TAG, "Release peer connection with id " + this.mPcId);
        this.mNegotiateResult = null;
        this.mConfig = null;
        this.mDcManager = null;
        this.mDataChannelStates.clear();
        this.mNegotiateResult = null;
    }
}
