package com.spreadtrum.ims.datachannel;

import android.app.Service;
import android.content.Intent;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.Xml;
import com.android.internal.util.XmlUtils;
import com.newcalllib.datachannel.V1_0.IImsDCObserver;
import com.newcalllib.datachannel.V1_0.IImsDataChannelCallback;
import com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController;
import com.newcalllib.datachannel.V1_0.ImsDCStatus;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.ImsService;
import com.spreadtrum.ims.srmi.imsdc.ImsSRMIInterface;
import com.unisoc.datachannel.DataChannelManager;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsDataChannelService extends Service {
    private static final int EVENT_CREATE_DC_RESULT = 101;
    private static final int EVENT_DC_RELEASED = 103;
    private static final int EVENT_GET_DATA_CHANNEL_CAPABILITY = 102;
    private static final int EVENT_NEGOTIATE_DC_RESULT = 100;
    private static final int EVENT_UNSOLICITED_DC_NEGOTIATE = 104;
    private static final boolean IMS_DEBUG = true;
    private static ImsDataChannelService INSTANCE;
    private DataChannelManager mDataChannelManager;
    private int[] mDcCapabilities;
    private String[] mFingerprint;
    private ImsService mImsService;
    private int mPhoneNumber;
    private ImsSRMIInterface mSrmi;
    private static final String TAG = ImsDataChannelService.class.getSimpleName();
    public static String PROPERTY_DATACHANNEL_ENABLE = "persist.vendor.sys.datachannel.enable";
    private HashMap<String, ImsDataChannel> mImsDcMap = new HashMap<>();
    private HashMap<String, IImsDataChannelCallback> mImsDcCreateCallbacks = new HashMap<>();
    private int mIcreaseAppDCStreamId = 1000;
    protected final IBinder mImsDClServiceController = new IImsDataChannelServiceController.Stub() { // from class: com.spreadtrum.ims.datachannel.ImsDataChannelService.1
        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
        public void createImsDataChannel(String[] labels, String appInfoXml, int slotId, String telecomCallId, String phoneNo) throws RemoteException {
            ImsDataChannelService.logd("IImsDataChannelServiceController-createImsDataChannel");
            ImsDataChannelService.this.createDC(labels, appInfoXml, slotId, telecomCallId);
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
        public void setImsDataChannelCallback(IImsDataChannelCallback l, int slotId, String telecomCallId) throws RemoteException {
            ImsDataChannelService.logd("IImsDataChannelServiceController-setImsDataChannelCallback.");
            ImsDataChannelService.this.setDcCallback(l, telecomCallId);
        }
    };
    private final Handler mHandler = new Handler(Looper.myLooper()) { // from class: com.spreadtrum.ims.datachannel.ImsDataChannelService.2
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsDataChannelService.logd("handleMessage msg=" + msg);
            switch (msg.what) {
                case 100:
                    ImsDataChannelService.logi("EVENT_NEGOTIATE_DC_RESULT");
                    ImsDataChannelService.this.handleNegotiateDCResult(msg);
                    break;
                case 101:
                    ImsDataChannelService.logi("EVENT_CREATE_DC_RESULT");
                    ImsDataChannelService.this.handleCreateDCResult(msg);
                    break;
                case 102:
                    ImsDataChannelService.logi("EVENT_GET_DATA_CHANNEL_CAPABILITY");
                    ImsDataChannelService.this.handleDataChannelCapability(msg);
                    break;
                case 103:
                    ImsDataChannelService.logd("EVENT_DC_RELEASED");
                    ImsDataChannelService.this.handleDcReleased(msg);
                    break;
                case 104:
                    ImsDataChannelService.logd("EVENT_UNSOLICITED_DC_NEGOTIATE");
                    ImsDataChannelService.this.handleNegotiateDCResult(msg);
                    break;
            }
        }
    };
    private final ImsDataChannelCallBack mCallBack = new ImsDataChannelCallBack() { // from class: com.spreadtrum.ims.datachannel.ImsDataChannelService.3
        @Override // com.spreadtrum.ims.datachannel.ImsDataChannelCallBack
        public void onCreateDataChannelCompleted(String streamId, int result) {
            ImsDataChannelService.logd("onCreateDataChannelCompleted streamId: " + streamId + " result: " + result);
            String[] resultString = {streamId, result + ""};
            ImsDataChannelService.this.mHandler.sendMessage(ImsDataChannelService.this.mHandler.obtainMessage(101, resultString));
        }

        @Override // com.spreadtrum.ims.datachannel.ImsDataChannelCallBack
        public void onDataChannelStatusChanged(String streamId, int status) {
            ImsDataChannelService.logd("onDataChannelStatusChanged streamId: " + streamId + " status: " + status);
            ImsDataChannel dc = (ImsDataChannel) ImsDataChannelService.this.mImsDcMap.get(streamId);
            if (dc != null) {
                ImsDCStatus lastDCStatus = dc.getState();
                if (status == 3) {
                    dc.clear();
                    ImsDataChannelService.this.mSrmi.closeDataChannel(dc.getSlotId(), dc.getCallSessionId(), dc.getStreamId(), null);
                    ImsDataChannelService.this.mImsDcMap.remove(streamId);
                } else {
                    dc.setState(ImsDCStatus.fromInteger(status));
                }
                ImsDataChannelService.this.notifyDcStateChanged(dc, lastDCStatus);
                return;
            }
            ImsDataChannelService.logd("onDataChannelStatusChanged-dc is null");
        }

        @Override // com.spreadtrum.ims.datachannel.ImsDataChannelCallBack
        public void onMessage(String streamId, byte[] data, int length) {
            ImsDataChannelService.logd("onMessage for streamId: " + streamId);
            ImsDataChannel dc = (ImsDataChannel) ImsDataChannelService.this.mImsDcMap.get(streamId);
            if (dc != null) {
                dc.receiveMessage(data, length);
            } else {
                ImsDataChannelService.logd("onMessage-dc is null");
            }
        }

        @Override // com.spreadtrum.ims.datachannel.ImsDataChannelCallBack
        public void onSendDataResult(int state) {
            ImsDataChannelService.logd("onSendDataResult-state: " + state);
        }

        @Override // com.spreadtrum.ims.datachannel.ImsDataChannelCallBack
        public void onBufferAmountChanged(String streamId, int amount) {
            ImsDataChannelService.logd("onBufferAmountChanged streamId: " + streamId + " amount: " + amount);
            ImsDataChannel dc = (ImsDataChannel) ImsDataChannelService.this.mImsDcMap.get(streamId);
            if (dc == null) {
                ImsDataChannelService.logd("onBufferAmountChanged dc is null");
            } else {
                dc.updateBufferAmount(amount);
            }
        }
    };

    public static ImsDataChannelService getInstance() {
        logd("getInstance-INSTANCE: " + INSTANCE);
        return INSTANCE;
    }

    @Override // android.app.Service
    public void onCreate() {
        if (!SystemProperties.getBoolean(PROPERTY_DATACHANNEL_ENABLE, false)) {
            logw("Could Not Start ImsDataChannelService!");
            return;
        }
        INSTANCE = this;
        this.mSrmi = ImsSRMIInterface.getInstance(this);
        this.mSrmi.registerForDataChannelStateChanged(this.mHandler, 103, null);
        this.mSrmi.registerForUnsolicitedDCNegotiate(this.mHandler, 104, null);
        this.mDataChannelManager = new DataChannelManager(this);
        this.mDataChannelManager.registerImsDcCallback(this.mCallBack);
        this.mPhoneNumber = TelephonyManager.getDefault().getActiveModemCount();
        this.mDcCapabilities = new int[this.mPhoneNumber];
        this.mFingerprint = new String[this.mPhoneNumber];
        for (int i = 0; i < this.mPhoneNumber; i++) {
            this.mFingerprint[i] = this.mDataChannelManager.getLocalFingerPrint();
            this.mSrmi.setFingerPrinter(i, this.mFingerprint[i], null);
        }
        logi("ImsDataChannelService onCreate.");
        super.onCreate();
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (!SystemProperties.getBoolean(PROPERTY_DATACHANNEL_ENABLE, false)) {
            logw("Not support newcall!");
            return;
        }
        logi("ImsDataChannelService Destroyed.");
        this.mSrmi = null;
        this.mImsDcMap.clear();
        this.mDataChannelManager.unRegisterImsDcCallback(this.mCallBack);
        this.mDataChannelManager = null;
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        if (!SystemProperties.getBoolean(PROPERTY_DATACHANNEL_ENABLE, false)) {
            logw("Not support newcall!");
            return null;
        }
        logi("ImsDataChannelService onBind:" + intent.getAction());
        return this.mImsDClServiceController;
    }

    public void createDC(String[] labels, String appInfoXml, int slotId, String callId) {
        int i = slotId;
        logi("createDC labels: " + Arrays.toString(labels) + " slotId: " + i + " callId: " + callId);
        ArrayList<ImsDataChannelConfiguration> dcConfigs = createDcConfigFromXml(appInfoXml);
        int dcCount = 0;
        ArrayList<String> labelList = new ArrayList<>(Arrays.asList(labels));
        for (ImsDataChannelConfiguration dcConfig : dcConfigs) {
            logi("createDC-dcConfig[" + dcCount + "]: " + dcConfig.toString());
            if (!labelList.contains(dcConfig.getLabel())) {
                logi("createDC-labelList do not contains " + dcConfig.getLabel());
            } else if (!isKnownDataChannel(dcConfig)) {
                int dcCount2 = dcCount + 1;
                int dcCount3 = this.mIcreaseAppDCStreamId;
                this.mIcreaseAppDCStreamId = dcCount3 + 2;
                while (this.mImsDcMap.containsKey(String.valueOf(this.mIcreaseAppDCStreamId))) {
                    this.mIcreaseAppDCStreamId += 2;
                }
                logi("createDC-mIcreaseAppDCStreamId: " + this.mIcreaseAppDCStreamId);
                ImsDataChannel dc = new ImsDataChannel(i, callId, String.valueOf(this.mIcreaseAppDCStreamId), this);
                dc.setConfig(dcConfig);
                dc.setCallSessionId(this.mImsService.getCallSessionId(callId));
                if (!TextUtils.isEmpty(dcConfig.getStreamId()) && !this.mImsDcMap.containsKey(dcConfig.getStreamId())) {
                    dc.setStreamId(dcConfig.getStreamId());
                }
                logw("createDC-save dc streamid:" + dc.getStreamId());
                this.mImsDcMap.put(dc.getStreamId(), dc);
                logi("createDC-callSessionId: " + this.mImsService.getCallSessionId(callId));
                this.mSrmi.requestDataChannelNegotiate(slotId, dc.getCallSessionId(), dc.getStreamId(), dcConfig, dcCount2 == labels.length, this.mHandler.obtainMessage(100));
                notifyImsDc(dc);
                i = slotId;
                dcCount = dcCount2;
            }
        }
    }

    public void deleteDC(String[] labels, int slotId, String callId) {
        logi("deleteDC labels: " + Arrays.toString(labels) + " slotId: " + slotId + " callId: " + callId);
        if (labels == null || labels.length == 0) {
            return;
        }
        StringBuilder deleteids = new StringBuilder();
        ArrayList<String> labelList = new ArrayList<>(Arrays.asList(labels));
        ArrayList<String> dcIds = new ArrayList<>();
        int i = 0;
        while (i < labels.length) {
            for (ImsDataChannel dc : this.mImsDcMap.values()) {
                if (dc != null && dc.getSlotId() == slotId && dc.getTelecomCallId().equals(callId) && labelList.get(i).equals(dc.getDcLabel())) {
                    ImsDCStatus lastDCStatus = dc.getState();
                    dcIds.add(dc.getStreamId());
                    dc.clear();
                    notifyDcStateChanged(dc, lastDCStatus);
                    deleteids.append(dc.getStreamId()).append(i == labels.length + (-1) ? "" : ",");
                }
            }
            i++;
        }
        for (String dcId : dcIds) {
            logd("dcId: " + dcId);
            if (!TextUtils.isEmpty(dcId)) {
                this.mImsDcMap.remove(dcId);
            }
        }
        this.mSrmi.closeDataChannel(slotId, this.mImsService.getCallSessionId(callId), deleteids.toString(), null);
        this.mDataChannelManager.closeDataChannel(slotId, callId, (String[]) dcIds.toArray(new String[dcIds.size()]));
    }

    public void setDcCallback(IImsDataChannelCallback callback, String telecomCallId) {
        String key = "callId" + telecomCallId;
        logd("setDcCallback key: " + key);
        this.mImsDcCreateCallbacks.put(key, callback);
        if (this.mImsDcMap.size() > 0) {
            logd("setDcCallback-notify pending dcs!  telecomCallId:" + telecomCallId);
            for (ImsDataChannel dc : this.mImsDcMap.values()) {
                String dcCallId = this.mImsService.getCallId(dc.getCallSessionId());
                logd("setDcCallback-get callId[" + dcCallId + "] by callSessionId[" + dc.getCallSessionId() + "] for dc streamId[" + dc.getStreamId() + "]");
                dc.setCallId(dcCallId);
                this.mDataChannelManager.updateDataChannelInfo(dc.getSlotId(), dcCallId, dc.getStreamId(), dc.getNegotiateResult());
                notifyImsDc(dc);
            }
        }
    }

    private boolean isKnownDataChannel(ImsDataChannelConfiguration dcConfig) {
        if (dcConfig == null) {
            logd("isKnownDataChannel dcConfig is null!");
            return false;
        }
        for (ImsDataChannel dc : this.mImsDcMap.values()) {
            if (dc != null && dcConfig.getLabel().equals(dc.getDcLabel()) && dc.getConfig() != null && dc.getConfig().getQos_hint().equals(dcConfig.getQos_hint())) {
                notifyImsDc(dc);
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:19:0x00a4  */
    private ArrayList<ImsDataChannelConfiguration> createDcConfigFromXml(String appInfoXml) {
        ArrayList<ImsDataChannelConfiguration> configs = new ArrayList<>();
        if (TextUtils.isEmpty(appInfoXml)) {
            logd("createDcConfigFromXml-createDcConfigFromXml is empty!");
            return configs;
        }
        XmlPullParser parser = Xml.newPullParser();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(appInfoXml.getBytes());
        ImsDataChannelConfiguration dcConfig = new ImsDataChannelConfiguration();
        try {
            try {
                try {
                    parser.setInput(inputStream, null);
                    XmlUtils.beginDocument(parser, "DataChannelAppInfo");
                    XmlUtils.nextElement(parser);
                    int loadCount = 0;
                    while (true) {
                        byte b = 1;
                        if (parser.getEventType() != 1) {
                            String name = parser.getName();
                            logd("createDcConfigFromXml document: " + name);
                            if (parser.getEventType() == 2) {
                                logd("createDcConfigFromXml-tag: " + name);
                                loadCount++;
                                if (!"DataChannelApp".equals(name) && !"DataChannel".equals(name)) {
                                    String text = parser.nextText();
                                    logd("createDcConfigFromXml-text: " + text);
                                    switch (name.hashCode()) {
                                        case -2135323108:
                                            b = !name.equals("QosHint") ? (byte) -1 : (byte) 10;
                                            break;
                                        case -1786266795:
                                            if (name.equals("MaxRetr")) {
                                                b = 5;
                                            }
                                            break;
                                        case -1786203599:
                                            if (name.equals("MaxTime")) {
                                                b = 6;
                                            }
                                            break;
                                        case -1678783399:
                                            if (name.equals("Content")) {
                                                b = 11;
                                            }
                                            break;
                                        case -1166798443:
                                            if (!name.equals("DcLabel")) {
                                            }
                                            break;
                                        case -1100816956:
                                            if (name.equals("Priority")) {
                                                b = 7;
                                            }
                                            break;
                                        case 38199441:
                                            if (name.equals("Bandwidth")) {
                                                b = 9;
                                            }
                                            break;
                                        case 457543757:
                                            if (name.equals("Ordered")) {
                                                b = 4;
                                            }
                                            break;
                                        case 1516122423:
                                            if (name.equals("UseCase")) {
                                                b = 2;
                                            }
                                            break;
                                        case 1654023559:
                                            if (name.equals("AutoAcceptDcSetup")) {
                                                b = 8;
                                            }
                                            break;
                                        case 1855577307:
                                            if (name.equals("StreamId")) {
                                                b = 0;
                                            }
                                            break;
                                        case 1928574136:
                                            if (name.equals("Subprotocol")) {
                                                b = 3;
                                            }
                                            break;
                                        default:
                                            break;
                                    }
                                    switch (b) {
                                        case 0:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setStreamId(text);
                                            }
                                            break;
                                        case 1:
                                            dcConfig.setLabel(text);
                                            break;
                                        case 2:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setUseCase(Integer.valueOf(text).intValue());
                                            }
                                            break;
                                        case 3:
                                            dcConfig.setSubprotocol(text);
                                            break;
                                        case 4:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setOrdered(Integer.valueOf(text).intValue());
                                            }
                                            break;
                                        case 5:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setMaxretr(Integer.valueOf(text));
                                            }
                                            break;
                                        case 6:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setMaxtime(Integer.valueOf(text));
                                            }
                                            break;
                                        case 7:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setPriority(Integer.valueOf(text));
                                            }
                                            break;
                                        case 8:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setAutoAcceptDcSetup(Integer.valueOf(text));
                                            }
                                            break;
                                        case 9:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setBandwidth(Integer.valueOf(text));
                                            }
                                            break;
                                        case 10:
                                            dcConfig.setQos_hint(text);
                                            break;
                                        case 11:
                                            if (!TextUtils.isEmpty(text)) {
                                                dcConfig.setContent(text);
                                            }
                                            break;
                                    }
                                }
                            } else if (parser.getEventType() == 3 && "DataChannel".equals(name)) {
                                configs.add(dcConfig);
                                dcConfig = new ImsDataChannelConfiguration();
                            }
                            parser.next();
                        } else {
                            inputStream.close();
                            return configs;
                        }
                    }
                } catch (Exception e) {
                    logd("createDcConfigFromXml-Got exception while parseing App info." + e);
                    inputStream.close();
                }
            } catch (IOException e2) {
                logd("createDcConfigFromXml-error to close input stream, skip.");
            }
        } catch (Throwable th) {
            try {
                inputStream.close();
            } catch (IOException e3) {
                logd("createDcConfigFromXml-error to close input stream, skip.");
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNegotiateDCResult(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar != null && ar.exception == null && ar.result != null) {
            DataChannelNegotiateResult negotiateResult = (DataChannelNegotiateResult) ar.result;
            String streamidString = negotiateResult.getStreamid();
            if (TextUtils.isEmpty(streamidString)) {
                logw("handleNegotiateDCResult streamidString is null or empty");
                return;
            }
            String[] streamids = streamidString.split(",");
            String callSessionId = negotiateResult.getCallSessionId();
            int slotId = negotiateResult.getSlotId();
            if (negotiateResult.getNegotiateResult() == 0) {
                for (int i = 0; i < streamids.length; i++) {
                    logi("handleNegotiateDCResult failed! streamids " + streamids[i]);
                    ImsDataChannel dc = getDcForId(streamids[i], null, callSessionId, slotId);
                    if (dc != null) {
                        ImsDCStatus lastDCStatus = dc.getState();
                        dc.clear();
                        notifyDcStateChanged(dc, lastDCStatus);
                        this.mImsDcMap.remove(streamids[i]);
                    } else {
                        logi("negotiate result of unknown dc[" + streamids[i] + "] is 0!");
                    }
                }
                return;
            }
            logi("handleNegotiateDCResult success! negotiateResult: " + negotiateResult.toString());
            String[] dclabels = negotiateResult.getDclabel().split(",", -1);
            String[] subprotocols = negotiateResult.getSubprotocol().split(",", -1);
            for (int i2 = 0; i2 < streamids.length; i2++) {
                ImsDataChannel dc2 = getDcForId(streamids[i2], null, callSessionId, slotId);
                if (dc2 == null) {
                    dc2 = new ImsDataChannel(slotId, this.mImsService.getCallId(callSessionId), streamids[i2], this);
                    ImsDataChannelConfiguration dcConfig = new ImsDataChannelConfiguration();
                    dcConfig.setLabel(dclabels[i2]);
                    dcConfig.setSubprotocol(subprotocols[i2]);
                    dc2.setConfig(dcConfig);
                    dc2.setCallSessionId(callSessionId);
                    dc2.setNegotiateResult(negotiateResult);
                    logw("handleNegotiateDCResult save dc streamid:" + streamids[i2]);
                    this.mImsDcMap.put(streamids[i2], dc2);
                    notifyImsDc(dc2);
                }
                this.mDataChannelManager.createDataChannel(slotId, this.mImsService.getCallId(callSessionId), streamids[i2], dc2.getConfig(), negotiateResult);
            }
            return;
        }
        if (ar != null) {
            logi("handleNegotiateDCResult : ar.exception = " + ar.exception);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCreateDCResult(Message msg) {
        String[] resultStrings = (String[]) msg.obj;
        String streamId = resultStrings[0];
        int result = Integer.valueOf(resultStrings[1]).intValue();
        logi("handleCreateDCResult streamId: " + streamId + " result: " + result);
        ImsDataChannel dc = this.mImsDcMap.get(streamId);
        if (dc != null) {
            ImsDCStatus lastDCStatus = dc.getState();
            if (result == 1) {
                dc.setState(ImsDCStatus.DC_STATE_OPEN);
            } else {
                dc.clear();
                this.mSrmi.closeDataChannel(dc.getSlotId(), dc.getCallSessionId(), dc.getStreamId(), null);
                this.mImsDcMap.remove(streamId);
            }
            notifyDcStateChanged(dc, lastDCStatus);
            return;
        }
        logw("handleCreateDCResult-no dc for streamId " + streamId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDataChannelCapability(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar != null && ar.exception == null && ar.result != null) {
            int phoneId = ((Integer) ar.userObj).intValue();
            int[] responseArray = (int[]) ar.result;
            int dataChannelCapability = responseArray[0];
            logi("EVENT_GET_DATA_CHANNEL_CAPABILITY[" + phoneId + "]: " + dataChannelCapability);
            this.mDcCapabilities[phoneId] = dataChannelCapability;
            return;
        }
        if (ar != null) {
            logi("EVENT_GET_DATA_CHANNEL_CAPABILITY ar.exception: " + ar.exception);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDcReleased(Message msg) {
        AsyncResult ar = (AsyncResult) msg.obj;
        if (ar != null && ar.exception == null && ar.result != null) {
            String[] responseArray = (String[]) ar.result;
            int slotId = Integer.valueOf(responseArray[0]).intValue();
            String callSessionId = responseArray[1];
            String streamidString = responseArray[2];
            String[] streamids = streamidString.split(",");
            for (int i = 0; i < streamids.length; i++) {
                ImsDataChannel dc = this.mImsDcMap.get(streamids[i]);
                if (dc != null && callSessionId.equals(dc.getCallSessionId()) && slotId == dc.getSlotId()) {
                    ImsDCStatus lastDCStatus = dc.getState();
                    dc.clear();
                    notifyDcStateChanged(dc, lastDCStatus);
                    this.mImsDcMap.remove(streamids[i]);
                }
            }
            this.mDataChannelManager.closeDataChannel(slotId, this.mImsService.getCallId(callSessionId), streamids);
            return;
        }
        if (ar != null) {
            logi("handleDcReleased ar.exception: " + ar.exception);
        }
    }

    public void notifyImsDc(ImsDataChannel dc) {
        String key = "callId" + dc.getTelecomCallId();
        logd("notifyImsDc key: " + key);
        if (this.mImsDcCreateCallbacks.get(key) == null) {
            logd("can not notify dc state changed because mImsDcCreateCallback is null");
            return;
        }
        logd("notifyImsDc streamid: " + dc.getStreamId() + " state: " + dc.getState() + " TelecomCallId: " + dc.getTelecomCallId() + " callSessionId: " + dc.getCallSessionId());
        try {
            if (dc.getDCType() == 2) {
                this.mImsDcCreateCallbacks.get(key).onApplicationDataChannelResponse(dc);
            } else {
                this.mImsDcCreateCallbacks.get(key).onBootstrapDataChannelResponse(dc);
            }
        } catch (Exception e) {
            logd("notifyImsDc-Exception: " + e);
        }
    }

    public void notifyDcStateChanged(ImsDataChannel dc, ImsDCStatus lastDCStatus) {
        ImsDCStatus currentDCStatus = dc.getState();
        logd("notifyDcStateChanged currentDCStatus = " + currentDCStatus + "lastDCStatus = " + lastDCStatus);
        if (lastDCStatus != currentDCStatus) {
            IImsDCObserver imsDCObserver = dc.getImsDCObserver();
            if (imsDCObserver != null) {
                try {
                    if (currentDCStatus == ImsDCStatus.DC_STATE_OPEN) {
                        imsDCObserver.onDataChannelStateChange(ImsDCStatus.DC_STATE_OPEN, DataChannelManager.DATA_CHANNEL_SEND_SUCCESS);
                    } else {
                        imsDCObserver.onDataChannelStateChange(currentDCStatus, DataChannelManager.DATA_CHANNEL_SEND_NEED_RETRY);
                    }
                    return;
                } catch (RemoteException e) {
                    logd("notifyDcStateChanged RemoteException" + e);
                    return;
                }
            }
            logd("notifyDcStateChanged imsDCObserver = null");
            return;
        }
        logd("notifyDcStateChanged DCStatus didn't changed");
    }

    private ImsDataChannel getDcForId(String streamid, String callId, String callSessionId, int slotId) {
        logd("getDcForId- streamid: " + streamid + " callId: " + callId + " callSessionId: " + callSessionId);
        ImsDataChannel dc = this.mImsDcMap.get(streamid);
        if (dc == null) {
            return null;
        }
        logd("getDcForId- dc callId: " + dc.getTelecomCallId() + " callSessionId: " + dc.getCallSessionId());
        if (!TextUtils.isEmpty(callId) && !callId.equals(dc.getTelecomCallId())) {
            return null;
        }
        if (!TextUtils.isEmpty(callSessionId) && !callSessionId.equals(dc.getCallSessionId())) {
            return null;
        }
        if (SubscriptionManager.isValidPhoneId(slotId) && slotId != dc.getSlotId()) {
            return null;
        }
        return dc;
    }

    public int getDataChannelCapability(int phoneId) {
        if (SubscriptionManager.isValidPhoneId(phoneId)) {
            return this.mDcCapabilities[phoneId];
        }
        return 0;
    }

    public void closeDcs(int slotId, String callSessionId) {
        logd("closeDcs-slotId: " + slotId + " callSessionId: " + callSessionId);
        if (TextUtils.isEmpty(callSessionId) || !SubscriptionManager.isValidPhoneId(slotId)) {
            return;
        }
        Iterator<ImsDataChannel> interator = this.mImsDcMap.values().iterator();
        while (interator.hasNext()) {
            ImsDataChannel dc = interator.next();
            logd("closeDcs-dc: streamid: " + dc.getStreamId() + " slotId:" + dc.getSlotId() + " callSessionId: " + dc.getCallSessionId());
            if (callSessionId.equals(dc.getCallSessionId()) && slotId == dc.getSlotId()) {
                ImsDCStatus lastDCStatus = dc.getState();
                logd("closeDcs-find dc for streamid: " + dc.getStreamId());
                interator.remove();
                dc.clear();
                notifyDcStateChanged(dc, lastDCStatus);
                this.mDataChannelManager.closeDataChannel(slotId, dc.getTelecomCallId(), dc.getStreamId());
                String key = "callId" + dc.getTelecomCallId();
                if (this.mImsDcCreateCallbacks.get(key) != null) {
                    this.mImsDcCreateCallbacks.remove(key);
                }
            }
        }
    }

    public void setImsService(ImsService service, int phoneId) {
        this.mImsService = service;
        logd("setImsService phoneId = " + phoneId);
        ImsRadioInterface imsRadioInterface = this.mImsService.getImsRadioInterface(phoneId);
        if (imsRadioInterface != null) {
            imsRadioInterface.getDataChannelCapability(this.mHandler.obtainMessage(102, Integer.valueOf(phoneId)));
        }
        if (this.mDataChannelManager != null) {
            this.mFingerprint[phoneId] = this.mDataChannelManager.getLocalFingerPrint();
        }
    }

    public void setImsSRMIInterface(ImsSRMIInterface srmi) {
        this.mSrmi = srmi;
    }

    public HashMap<String, ImsDataChannel> getDcMap() {
        return this.mImsDcMap;
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String msg) {
        Log.i(TAG, msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logd(String msg) {
        Log.d(TAG, msg);
    }

    private static void logw(String msg) {
        Log.w(TAG, msg);
    }
}
