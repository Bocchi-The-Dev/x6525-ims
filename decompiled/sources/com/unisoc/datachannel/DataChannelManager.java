package com.unisoc.datachannel;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import com.spreadtrum.ims.datachannel.DataChannelNegotiateResult;
import com.spreadtrum.ims.datachannel.ImsDataChannelCallBack;
import com.spreadtrum.ims.datachannel.ImsDataChannelConfiguration;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class DataChannelManager {
    public static final int DATA_CHANNEL_BUFFER_AMOUNT_EVENT = 1004;
    public static final int DATA_CHANNEL_MAX_MESSAGE_SIZE = 1000000;
    public static final int DATA_CHANNEL_MESSAGE_EVENT = 1003;
    public static final int DATA_CHANNEL_SEND_DC_UNAVAILABLE = 20002;
    public static final int DATA_CHANNEL_SEND_NEED_RETRY = 20004;
    public static final int DATA_CHANNEL_SEND_OUT_OF_BUFFER_SIZE = 20001;
    public static final int DATA_CHANNEL_SEND_PARAM_INCORRECT = 20003;
    public static final int DATA_CHANNEL_SEND_SUCCESS = 20000;
    public static final int DATA_CHANNEL_STATE_EVENT = 1002;
    public static final int EVENT_NONE = 1000;
    public static final int INVALID_PEER_CONNECTION_ID = -1;
    public static final int PEER_CONNECTION_STATE_EVENT = 1001;
    private static String TAG = "DataChannelManager";
    private static DataChannelManager gInstance = null;
    private Context mContext;
    ImsDataChannelCallBack mDcCallback;
    private EventHandler mEventHandler;
    private String mFingerPrint = "";
    private Object mRequestLock = new Object();
    private int mPcId = -1;
    private HashMap<Integer, PeerConnectionHandler> mPeerConnectionHandlers = new HashMap<>();

    public static native void closeDataChannel(int i, int i2);

    public static native void closePeerConnection(int i);

    public static native void createDataChannel(int i, int i2, Parcel parcel);

    public static native void createPeerConnection(int i, Parcel parcel);

    public static native String getFingerPrint();

    public static native void initDataChannel(Object obj);

    public static native int sendData(int i, int i2, byte[] bArr);

    static {
        System.loadLibrary("data_channel_manager_jni");
    }

    public DataChannelManager(Context context) {
        this.mContext = context;
        initContext(context);
        gInstance = this;
        Log.i(TAG, "DataChannelManager create.");
        try {
            initDataChannel(new WeakReference(this));
        } catch (Error e) {
            Log.i(TAG, "initDataChannel() fail:" + e);
            e.printStackTrace();
        }
        HandleNativeMessage(new WeakReference(this), 0, null, null);
    }

    public static DataChannelManager getInstance() {
        return gInstance;
    }

    private void initContext(Context context) {
        log("initContext() E");
        this.mEventHandler = new EventHandler(context.getMainLooper());
    }

    private static void HandleNativeMessage(Object dc_ref, int what, Object obj, byte[] data) {
        if (dc_ref == null) {
            return;
        }
        Log.i(TAG, "HandleNativeMessage what=" + what);
        DataChannelManager dcm = (DataChannelManager) ((WeakReference) dc_ref).get();
        if (dcm.mEventHandler != null) {
            if (obj != null && data == null) {
                Message msg = dcm.mEventHandler.obtainMessage(what, obj);
                dcm.mEventHandler.sendMessage(msg);
            }
            if (obj != null && data != null) {
                Parcel parcel = (Parcel) obj;
                parcel.readInt();
                int streamId = parcel.readInt();
                int length = parcel.readInt();
                Message msg2 = dcm.mEventHandler.obtainMessage(what, streamId, length, data);
                dcm.mEventHandler.sendMessage(msg2);
            }
        }
    }

    public void registerImsDcCallback(ImsDataChannelCallBack callback) {
        this.mDcCallback = callback;
    }

    public void unRegisterImsDcCallback(ImsDataChannelCallBack callback) {
        this.mDcCallback = null;
    }

    public void createDataChannel(int slotId, String callId, String streamId, ImsDataChannelConfiguration config, DataChannelNegotiateResult negotiateResult) {
        Log.i(TAG, "createDataChannel slotId:" + slotId + ", callId:" + callId + ", streamId:" + streamId);
        if (config == null || negotiateResult == null) {
            Log.i(TAG, "Create  data channel with invalid paramerers.");
            return;
        }
        if (isKnownDataChannel(slotId, callId, negotiateResult)) {
            Log.i(TAG, "Create data channel with known stream " + streamId);
            return;
        }
        int pcIdResult = processNegotiateResult(slotId, callId, negotiateResult);
        if (pcIdResult == -1) {
            PeerConnectionHandler pcHandler = new PeerConnectionHandler(this, slotId, callId, getPcId(), config, negotiateResult);
            pcHandler.emplacePendingdataChannel(streamId);
            pcHandler.setupPeerConnection();
            this.mPeerConnectionHandlers.put(Integer.valueOf(pcHandler.getPcId()), pcHandler);
            return;
        }
        PeerConnectionHandler pcHandler2 = this.mPeerConnectionHandlers.get(Integer.valueOf(pcIdResult));
        pcHandler2.emplacePendingdataChannel(streamId);
        if (pcHandler2.getPcState() == 2) {
            pcHandler2.flushPendingdataChannel();
        }
    }

    public void closeDataChannel(int slotId, String callId, String[] streamIds) {
        Log.i(TAG, "closeDataChannel slotId: " + slotId + " callId: " + callId + "dcIds: " + Arrays.toString(streamIds));
        ArrayList<String> dataChannels = new ArrayList<>(Arrays.asList(streamIds));
        for (String dcId : dataChannels) {
            if (!TextUtils.isEmpty(dcId)) {
                closeDataChannel(slotId, callId, dcId);
            }
        }
    }

    public void updateDataChannelInfo(int slotId, String callId, String streamId, DataChannelNegotiateResult negotiateResult) {
        Log.i(TAG, "updateDataChannelInfo slotId:" + slotId + ", callId:" + callId + ", streamId:" + streamId);
        int matchedId = -1;
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler pcHandler = entry.getValue();
            DataChannelNegotiateResult resoredResult = pcHandler.getNegotiateResult();
            if (resoredResult != null && resoredResult.getIpType().equals(negotiateResult.getIpType()) && resoredResult.getLocalIp().equals(negotiateResult.getLocalIp()) && resoredResult.getRemoteIp().equals(negotiateResult.getRemoteIp()) && resoredResult.getLocalPort().equals(negotiateResult.getLocalPort()) && resoredResult.getRemotePort().equals(negotiateResult.getRemotePort()) && resoredResult.getLocalSctpPort().equals(negotiateResult.getLocalSctpPort()) && resoredResult.getRemoteSctpPort().equals(negotiateResult.getRemoteSctpPort()) && resoredResult.getLocalSetupRole().equals(negotiateResult.getLocalSetupRole()) && resoredResult.getRemoteSetupRole().equals(negotiateResult.getRemoteSetupRole())) {
                matchedId = pcHandler.getPcId();
            }
        }
        Log.i(TAG, "updateDataChannelInfo Matched peer connection id is " + matchedId);
        PeerConnectionHandler handler = this.mPeerConnectionHandlers.get(Integer.valueOf(matchedId));
        if (handler != null && handler.getSlotId() == slotId && handler.isDcExist(streamId)) {
            handler.setCallId(callId);
        }
    }

    public void closeDataChannel(int slotId, String callId, String dcId) {
        Log.i(TAG, "closeDataChannel slotId:" + slotId + ", callId:" + callId + ", streamId:" + dcId);
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler handler = entry.getValue();
            int state = handler.getDcState(dcId);
            if (handler.getSlotId() == slotId && handler.getCallId().equals(callId) && state != -1 && handler.isDcExist(dcId)) {
                handler.releaseDataChannel(dcId);
            }
        }
    }

    public void setupPeerConnection(int pcId, Parcel param) {
        Log.i(TAG, "createPeerConnection pcId:" + pcId);
        try {
            createPeerConnection(pcId, param);
        } catch (Error e) {
            Log.i(TAG, "createPeerConnection fail:" + e);
            e.printStackTrace();
        }
    }

    public void releasePeerConnection(int pcId) {
        Log.i(TAG, "releasePeerConnection pcId:" + pcId);
        try {
            closePeerConnection(pcId);
        } catch (Error e) {
            Log.i(TAG, "closePeerConnection fail:" + e);
            e.printStackTrace();
        }
    }

    public void releaseDataChannel(int pcId, int streamId) {
        Log.i(TAG, "releaseDataChannel pcId:" + pcId + ", streamId:" + streamId);
        try {
            closeDataChannel(pcId, streamId);
        } catch (Error e) {
            Log.i(TAG, "closeDataChannel() fail:" + e);
            e.printStackTrace();
        }
    }

    public void setupDataChannel(int pcId, int streamId, Parcel param) {
        Log.i(TAG, "setupDataChannel pcId:" + pcId + ", streamId:" + streamId);
        try {
            createDataChannel(pcId, streamId, param);
        } catch (Error e) {
            Log.i(TAG, "createDataChannel() fail:" + e);
            e.printStackTrace();
        }
    }

    public int sendData(int slotId, String callId, String streamId, int length, byte[] data) {
        Log.i(TAG, "sendData slotId:" + slotId + ", callId:" + callId + ", streamId:" + streamId);
        int pcId = getPcIdFromStreamId(slotId, callId, streamId);
        if (pcId == -1) {
            Log.i(TAG, "There is no data channel found to send data, return.");
            return DATA_CHANNEL_SEND_DC_UNAVAILABLE;
        }
        try {
            return sendData(pcId, Integer.parseInt(streamId), data);
        } catch (Error e) {
            Log.i(TAG, "sendData() fail:" + e);
            e.printStackTrace();
            return DATA_CHANNEL_SEND_NEED_RETRY;
        }
    }

    public String getLocalFingerPrint() {
        if (!TextUtils.isEmpty(this.mFingerPrint)) {
            return this.mFingerPrint;
        }
        try {
            this.mFingerPrint = getFingerPrint();
            Log.d(TAG, "getFingerPrint mFingerPrint is " + this.mFingerPrint);
            return this.mFingerPrint;
        } catch (Error e) {
            Log.i(TAG, "getFingerPrint() fail:" + e);
            e.printStackTrace();
            return "";
        }
    }

    private boolean isKnownDataChannel(int slotId, String callId, DataChannelNegotiateResult negotiateResult) {
        DataChannelNegotiateResult resoredResult;
        if (this.mPeerConnectionHandlers.size() <= 0) {
            Log.i(TAG, "New data channel.");
            return false;
        }
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler pcHandler = entry.getValue();
            if (pcHandler.getSlotId() == slotId && pcHandler.getCallId().equals(callId) && (resoredResult = pcHandler.getNegotiateResult()) != null && resoredResult.getStreamid().equals(negotiateResult.getStreamid())) {
                Log.i(TAG, "The same stream is found.");
                return true;
            }
        }
        return false;
    }

    private int processNegotiateResult(int slotId, String callId, DataChannelNegotiateResult negotiateResult) {
        if (this.mPeerConnectionHandlers.size() <= 0) {
            Log.i(TAG, "New negotiate result.");
            return -1;
        }
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler pcHandler = entry.getValue();
            if (pcHandler.getSlotId() != slotId || !pcHandler.getCallId().equals(callId)) {
                Log.i(TAG, "New negotiate result with new slot id(" + slotId + ") or new call id(" + callId + ").");
            } else {
                DataChannelNegotiateResult resoredResult = pcHandler.getNegotiateResult();
                if (resoredResult == null) {
                    continue;
                } else {
                    Log.i(TAG, "processNegotiateResult resoredResult:" + resoredResult.toString());
                    Log.i(TAG, "processNegotiateResult negotiateResult:" + negotiateResult.toString());
                    if (resoredResult.getIpType().equals(negotiateResult.getIpType()) && resoredResult.getLocalIp().equals(negotiateResult.getLocalIp()) && resoredResult.getRemoteIp().equals(negotiateResult.getRemoteIp()) && resoredResult.getLocalPort().equals(negotiateResult.getLocalPort()) && resoredResult.getRemotePort().equals(negotiateResult.getRemotePort()) && resoredResult.getLocalSctpPort().equals(negotiateResult.getLocalSctpPort()) && resoredResult.getRemoteSctpPort().equals(negotiateResult.getRemoteSctpPort()) && resoredResult.getLocalSetupRole().equals(negotiateResult.getLocalSetupRole()) && resoredResult.getRemoteSetupRole().equals(negotiateResult.getRemoteSetupRole())) {
                        Log.i(TAG, "The same negotiate result is found.");
                        return pcHandler.getPcId();
                    }
                }
            }
        }
        Log.i(TAG, "New negotiate result.");
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDataChannelState(int pcId, String streamId, int newState) {
        PeerConnectionHandler handler = this.mPeerConnectionHandlers.get(Integer.valueOf(pcId));
        if (handler == null) {
            Log.d(TAG, "notifyDataChannelState No peer connection handler foud.");
            return;
        }
        int state = handler.getDcState(streamId);
        if (state != newState && state != -1) {
            handler.updateDataChannelState(streamId, newState);
        }
        if (this.mDcCallback != null && state == 0 && newState == 1) {
            this.mDcCallback.onCreateDataChannelCompleted(streamId, 1);
        }
        if (this.mDcCallback != null && state == 0 && newState == 3) {
            this.mDcCallback.onCreateDataChannelCompleted(streamId, 0);
        }
        if (this.mDcCallback != null && state != newState && state != -1 && newState != 3 && newState != 1) {
            this.mDcCallback.onDataChannelStatusChanged(streamId, newState);
        }
        if (handler.getAllStreamIds().size() < 1) {
            closePeerConnection(handler.getPcId());
            handler.releasePcHander();
            this.mPeerConnectionHandlers.remove(Integer.valueOf(pcId));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyPeerConnectionState(int pcId, int newState) {
        Log.d(TAG, "notifyPeerConnectionState pcId: " + pcId + ", newState: " + newState);
        PeerConnectionHandler invalidHandler = null;
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler handler = entry.getValue();
            int key = entry.getKey().intValue();
            if (handler == null) {
                Log.i(TAG, "notifyPeerConnectionState handler is null");
                return;
            }
            int state = handler.getPcState();
            Log.i(TAG, "notifyPeerConnectionState key: " + key + ", state: " + state);
            if (pcId == key) {
                Log.i(TAG, "notifyPeerConnectionState pcId == key: ");
                if (state != newState && state != 5) {
                    handler.setPcState(newState);
                }
                Log.i(TAG, "notifyPeerConnectionState newState: " + newState);
                if (newState == 2) {
                    handler.flushPendingdataChannel();
                }
                if (newState == 5 || newState == 4) {
                    ArrayList<String> streamIds = handler.getAllStreamIds();
                    for (String dcId : streamIds) {
                        if (!TextUtils.isEmpty(dcId)) {
                            handler.releaseAllDataChannel();
                            if (this.mDcCallback != null) {
                                this.mDcCallback.onDataChannelStatusChanged(dcId, 3);
                            }
                        }
                    }
                    invalidHandler = handler;
                }
            }
        }
        if (invalidHandler != null) {
            invalidHandler.releasePcHander();
            this.mPeerConnectionHandlers.remove(invalidHandler);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDataChannelBufferAmount(int pcId, String streamId, int amount) {
        new ArrayList();
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler handler = entry.getValue();
            if (handler.getPcId() == pcId && this.mDcCallback != null && amount > 0) {
                this.mDcCallback.onBufferAmountChanged(streamId, amount);
            }
        }
    }

    private int getPcIdFromStreamId(int slotId, String callId, String streamId) {
        for (Map.Entry<Integer, PeerConnectionHandler> entry : this.mPeerConnectionHandlers.entrySet()) {
            PeerConnectionHandler handler = entry.getValue();
            if (handler.isDcExist(slotId, callId, streamId)) {
                return entry.getKey().intValue();
            }
        }
        return -1;
    }

    private int getPcId() {
        int i;
        synchronized (this.mRequestLock) {
            this.mPcId++;
            if (this.mPcId > 1000) {
                this.mPcId = 0;
            }
            i = this.mPcId;
        }
        return i;
    }

    private class EventHandler extends Handler {
        public EventHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            byte[] newBytes;
            Log.d(DataChannelManager.TAG, "handleMessage " + msg);
            switch (msg.what) {
                case 1000:
                    DataChannelManager.this.getLocalFingerPrint();
                    break;
                case 1001:
                    if (msg.obj != null) {
                        Parcel data = (Parcel) msg.obj;
                        int pcId = data.readInt();
                        int state = data.readInt();
                        DataChannelManager.this.notifyPeerConnectionState(pcId, state);
                    }
                    break;
                case 1002:
                    if (msg.obj != null) {
                        Parcel data2 = (Parcel) msg.obj;
                        int pcId2 = data2.readInt();
                        int streamId = data2.readInt();
                        int state2 = data2.readInt();
                        DataChannelManager.this.notifyDataChannelState(pcId2, Integer.toString(streamId), state2);
                    }
                    break;
                case 1003:
                    if (msg.obj != null) {
                        byte[] message = (byte[]) msg.obj;
                        if (DataChannelManager.this.mDcCallback != null) {
                            if (message.length > 1000000) {
                                ByteBuffer byteBuffer = ByteBuffer.wrap(message);
                                for (int i = 0; i <= message.length / DataChannelManager.DATA_CHANNEL_MAX_MESSAGE_SIZE; i++) {
                                    if (message.length < (i + 1) * DataChannelManager.DATA_CHANNEL_MAX_MESSAGE_SIZE) {
                                        newBytes = new byte[message.length - (i * DataChannelManager.DATA_CHANNEL_MAX_MESSAGE_SIZE)];
                                        byteBuffer.get(newBytes, 0, newBytes.length);
                                    } else {
                                        newBytes = new byte[DataChannelManager.DATA_CHANNEL_MAX_MESSAGE_SIZE];
                                        byteBuffer.get(newBytes, 0, newBytes.length);
                                    }
                                    Log.d(DataChannelManager.TAG, "Split message with the length " + newBytes.length);
                                    DataChannelManager.this.mDcCallback.onMessage(Integer.toString(msg.arg1), newBytes, newBytes.length);
                                }
                            } else {
                                DataChannelManager.this.mDcCallback.onMessage(Integer.toString(msg.arg1), message, msg.arg2);
                            }
                        }
                    }
                    break;
                case 1004:
                    if (msg.obj != null) {
                        Parcel data3 = (Parcel) msg.obj;
                        int pcId3 = data3.readInt();
                        int streamId2 = data3.readInt();
                        int amount = data3.readInt();
                        DataChannelManager.this.notifyDataChannelBufferAmount(pcId3, Integer.toString(streamId2), amount);
                    }
                    break;
                default:
                    Log.e(DataChannelManager.TAG, "Unknown message type " + msg.what);
                    break;
            }
        }
    }

    private void log(String msg) {
        Log.d(TAG, msg);
    }
}
