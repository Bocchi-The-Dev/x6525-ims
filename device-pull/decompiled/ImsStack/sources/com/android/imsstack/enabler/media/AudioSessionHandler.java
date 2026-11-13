package com.android.imsstack.enabler.media;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.MediaThreshold;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.imsmedia.AnbrMode;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.AudioSessionCallback;
import android.telephony.imsmedia.ImsAudioSession;
import android.telephony.imsmedia.ImsMediaSession;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpReceptionStats;
import android.util.Pair;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.QosAgent;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.util.ImsLog;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AudioSessionHandler extends MediaState {
    private boolean mAnbrEnabled;
    private AudioImsQosCallback mAudioImsQosCallback;
    private final AudioMessageHandler mAudioMessageHandler;
    private QosAgent mAudioQosAgent;
    private ImsAudioSession mAudioSession;
    private final AudioSessionCallbackProxy mAudioSessionCallback;
    private final AudioSessionCallbackHandler mAudioSessionCallbackHandler;
    private int mAudioSessionId;
    private int mCodecType;
    private final IBaseContext mContext;
    private DtmfToneGenerator mDtmfToneGenerator;
    private Pair mLocalAddress;
    private final Object mLock;
    private MediaConfig mMediaConfig;
    private final MediaManagerHelper mMediaManager;
    private boolean mQosUpdateRequired;
    private final ArrayList mRtpSocketList;

    enum EDirectionType {
        DIRECTION_NONE(0),
        DIRECTION_UPLINK(1),
        DIRECTION_DOWNLINK(2);

        private final int mDirection;

        EDirectionType(int i) {
            this.mDirection = i;
        }

        public int getDirection() {
            return this.mDirection;
        }
    }

    public AudioSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, IMtcMediaInterface iMtcMediaInterface) {
        super(0);
        this.mRtpSocketList = new ArrayList();
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mAudioSessionCallbackHandler = new AudioSessionCallbackHandler(iMtcMediaInterface);
        this.mAudioSessionCallback = new AudioSessionCallbackProxy();
        this.mAudioMessageHandler = new AudioMessageHandler(mediaManagerHelper.getMediaLooper());
        this.mMediaConfig = new MediaConfig();
        createQosAgent(iBaseContext.getSlotId());
        this.mAnbrEnabled = false;
        this.mDtmfToneGenerator = new DtmfToneGenerator(iBaseContext);
        ImsLog.d("AudioSessionHandler created");
    }

    public AudioSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, AudioSessionCallbackHandler audioSessionCallbackHandler, ImsAudioSession imsAudioSession, MediaConfig mediaConfig, Looper looper, DtmfToneGenerator dtmfToneGenerator, QosAgent qosAgent) {
        super(0);
        this.mRtpSocketList = new ArrayList();
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mAudioSessionCallbackHandler = audioSessionCallbackHandler;
        this.mAudioSession = imsAudioSession;
        this.mMediaConfig = mediaConfig;
        this.mAudioQosAgent = qosAgent;
        this.mAudioSessionCallback = new AudioSessionCallbackProxy();
        this.mAudioMessageHandler = new AudioMessageHandler(looper);
        createQosAgent(iBaseContext.getSlotId());
        this.mAnbrEnabled = false;
        this.mDtmfToneGenerator = dtmfToneGenerator == null ? new DtmfToneGenerator(iBaseContext) : dtmfToneGenerator;
        ImsLog.d("AudioSessionHandler created");
    }

    void setAudioSession(ImsAudioSession imsAudioSession) {
        this.mAudioSession = imsAudioSession;
    }

    void setAudioQosAgent(QosAgent qosAgent) {
        this.mAudioQosAgent = qosAgent;
    }

    void setLocalAddress(String str, int i) {
        this.mLocalAddress = new Pair(str, Integer.valueOf(i));
    }

    void setQosUpdateRequired(boolean z) {
        this.mQosUpdateRequired = z;
    }

    void setRtpSocket(Pair pair) {
        synchronized (this.mRtpSocketList) {
            this.mRtpSocketList.clear();
            this.mRtpSocketList.add(pair);
        }
    }

    void setAudioAnbrEnabled(boolean z) {
        this.mAnbrEnabled = z;
    }

    void setCodecType(int i) {
        this.mCodecType = i;
    }

    AudioSessionCallback getAudioSessionCallback() {
        return this.mAudioSessionCallback;
    }

    int getAudioSessionId() {
        return this.mAudioSessionId;
    }

    boolean getAudioAnbrEnabled() {
        return this.mAnbrEnabled;
    }

    AudioImsQosCallback getAudioImsQosCallback() {
        return this.mAudioImsQosCallback;
    }

    QosAgent getAudioQosAgent() {
        return this.mAudioQosAgent;
    }

    class AudioMessageHandler extends Handler {
        AudioMessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.d("messageType = " + message.what);
            if (AudioSessionHandler.this.isClosed() && MediaSessionUtils.isDiscardRequired(message.what)) {
                ImsLog.w("Session=" + AudioSessionHandler.this.getAudioSessionId() + " is closing, discard request: " + message.what);
                return;
            }
            try {
                synchronized (AudioSessionHandler.this.mLock) {
                    try {
                        if (AudioSessionHandler.this.mAudioSession == null && MediaSessionUtils.isWaitRequired(message.what)) {
                            ImsLog.d(Thread.currentThread().getName() + " is waiting for Audio openSession response");
                            AudioSessionHandler.this.mLock.wait(2500L);
                            if (AudioSessionHandler.this.mAudioSession == null) {
                                ImsLog.e("Audio openSession response timeout");
                                AudioSessionHandler.this.handleOpenSessionResponse(null, 2);
                                return;
                            } else {
                                ImsLog.d(Thread.currentThread().getName() + " received Audio openSession response");
                            }
                        }
                        int i = message.what;
                        if (i == 1511) {
                            AudioSessionHandler.this.handleFirstMediaPacketReceived((AudioConfig) message.obj);
                            return;
                        }
                        if (i == 1512) {
                            AudioSessionHandler.this.handleHeaderExtensionReceived((List) message.obj);
                            return;
                        }
                        if (i != 1540) {
                            switch (i) {
                                case 1401:
                                    AudioSessionHandler.this.handleAudioOpenSession((String) message.obj, message.arg1);
                                    return;
                                case 1402:
                                    AudioSessionHandler.this.handleAudioCloseSession();
                                    return;
                                case 1403:
                                    AudioSessionHandler.this.handleAudioModifySession((AudioConfig) message.obj);
                                    return;
                                case 1404:
                                    AudioSessionHandler.this.handleAudioAddConfig((AudioConfig) message.obj);
                                    return;
                                case 1405:
                                    AudioSessionHandler.this.handleAudioDeleteConfig((AudioConfig) message.obj);
                                    return;
                                case 1406:
                                    AudioSessionHandler.this.handleAudioConfirmConfig((AudioConfig) message.obj);
                                    return;
                                case 1407:
                                    AudioSessionHandler.this.handleAudioSendDtmf(((Character) message.obj).charValue(), message.arg1);
                                    return;
                                case 1408:
                                    AudioSessionHandler.this.handleAudioSetMediaQualityThreshold((MediaQualityThreshold) message.obj, Boolean.valueOf(message.arg1 == 1));
                                    return;
                                case 1409:
                                    AudioSessionHandler.this.handleAudioSendHeaderExtension((ArrayList) message.obj);
                                    return;
                                case 1410:
                                    AudioSessionHandler.this.handleAudioQos((String) message.obj, message.arg1);
                                    return;
                                case 1411:
                                    AudioSessionHandler.this.handleAudioSetQnsMediaThreshold((MediaThreshold) message.obj);
                                    return;
                                case 1412:
                                    AudioSessionHandler audioSessionHandler = AudioSessionHandler.this;
                                    Boolean bool = (Boolean) message.obj;
                                    bool.booleanValue();
                                    audioSessionHandler.handleAudioUpdateAnbrEnabledConfig(bool);
                                    return;
                                case 1413:
                                    AudioSessionHandler.this.handleRequestRtpReceptionStats(message.arg1);
                                    return;
                                default:
                                    switch (i) {
                                        case 1501:
                                            AudioSessionHandler.this.handleOpenSessionResponse((ImsMediaSession) message.obj, message.arg1);
                                            return;
                                        case 1502:
                                            AudioSessionHandler.this.handleModifySessionResponse((AudioConfig) message.obj, message.arg1);
                                            return;
                                        case 1503:
                                            AudioSessionHandler.this.handleAddConfigResponse((AudioConfig) message.obj, message.arg1);
                                            return;
                                        case 1504:
                                            AudioSessionHandler.this.handleConfirmConfigResponse((AudioConfig) message.obj, message.arg1);
                                            return;
                                        case 1505:
                                            AudioSessionHandler.this.mAudioMessageHandler.removeMessages(1506);
                                            AudioSessionHandler.this.handleSessionClosed();
                                            return;
                                        case 1506:
                                            ImsLog.e("onSessionClosed is not received within 2500ms for SessionId[" + AudioSessionHandler.this.getAudioSessionId() + "]. Forcing cleanup.");
                                            AudioSessionHandler.this.handleSessionClosed();
                                            return;
                                        default:
                                            switch (i) {
                                                case 1515:
                                                    AudioSessionHandler.this.handleMediaQualityStatusNotification((MediaQualityStatus) message.obj);
                                                    return;
                                                case 1516:
                                                    AudioSessionHandler.this.handleCallQualityChanged((CallQuality) message.obj);
                                                    return;
                                                case 1517:
                                                    AudioSessionHandler.this.handleAudioDisconnection();
                                                    return;
                                                default:
                                                    switch (i) {
                                                        case 1520:
                                                            AudioSessionHandler.this.handleTriggerAnbrQuery((AudioConfig) message.obj);
                                                            return;
                                                        case 1521:
                                                            AudioSessionHandler.this.handleAudioAnbrReceived(((Integer) message.obj).intValue(), message.arg1, message.arg2);
                                                            return;
                                                        case 1522:
                                                            AudioSessionHandler.this.handleNotifyRtpReceptionStats((RtpReceptionStats) message.obj);
                                                            return;
                                                        default:
                                                            ImsLog.e("Invalid RequestType");
                                                            return;
                                                    }
                                            }
                                    }
                            }
                        }
                        AudioSessionHandler.this.handleNotifyIncomingDtmfReceived(((Integer) message.obj).intValue(), message.arg1);
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (InterruptedException e) {
                ImsLog.e("unexpectedly interrupted while waiting" + e.getMessage());
            }
        }
    }

    class AudioSessionCallbackProxy extends AudioSessionCallback {
        private AudioSessionCallbackProxy() {
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionSuccess(ImsMediaSession imsMediaSession) {
            synchronized (AudioSessionHandler.this.mLock) {
                AudioSessionHandler.this.mAudioSession = (ImsAudioSession) imsMediaSession;
                AudioSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1501, 0, -1, imsMediaSession).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionFailure(int i) {
            ImsLog.d("error=" + i);
            synchronized (AudioSessionHandler.this.mLock) {
                AudioSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1501, i, -1, null).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onSessionClosed() {
            ImsLog.d("onSessionClosed for SessionId[" + AudioSessionHandler.this.getAudioSessionId() + "]");
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1505).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onModifySessionResponse(AudioConfig audioConfig, int i) {
            ImsLog.d("result=" + i);
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1502, i, -1, audioConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onAddConfigResponse(AudioConfig audioConfig, int i) {
            ImsLog.d("result=" + i);
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1503, i, -1, audioConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onConfirmConfigResponse(AudioConfig audioConfig, int i) {
            ImsLog.d("result=" + i);
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1504, i, -1, audioConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onFirstMediaPacketReceived(AudioConfig audioConfig) {
            ImsLog.d("FirstMediaPacketReceived for SessionId[" + AudioSessionHandler.this.getAudioSessionId() + "]");
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1511, audioConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onHeaderExtensionReceived(List list) {
            ImsLog.d("onHeaderExtensionReceived");
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1512, list).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus) {
            ImsLog.d("notifyMediaQualityStatus: " + mediaQualityStatus.toString());
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1515, mediaQualityStatus).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onCallQualityChanged(CallQuality callQuality) {
            ImsLog.d("Media Quality Changed: " + callQuality.toString());
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1516, callQuality).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void triggerAnbrQuery(AudioConfig audioConfig) {
            ImsLog.d("triggerAnbrQuery for SessionId[" + AudioSessionHandler.this.getAudioSessionId() + "]");
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1520, audioConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
            ImsLog.d("notifyRtpReceptionStats: stats=" + rtpReceptionStats);
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1522, rtpReceptionStats).sendToTarget();
        }

        @Override // android.telephony.imsmedia.AudioSessionCallback
        public void onDtmfReceived(char c, int i) {
            ImsLog.d("onDtmfReceived: digit=" + ((int) c) + ", duration=" + i);
            Message.obtain(AudioSessionHandler.this.mAudioMessageHandler, 1540, i, -1, Integer.valueOf(c)).sendToTarget();
        }
    }

    class AudioImsQosCallback implements QosAgent.ImsQosCallback {
        private AudioImsQosCallback() {
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionAvailable(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - connected");
            if (AudioSessionHandler.this.mAudioSessionCallbackHandler != null) {
                AudioSessionHandler.this.mAudioSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), true);
            }
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionLost(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - disconnected");
            if (AudioSessionHandler.this.mAudioSessionCallbackHandler != null) {
                AudioSessionHandler.this.mAudioSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), false);
            }
        }
    }

    public void onImsMediaAudioMessage(int i, Parcel parcel) {
        ImsLog.d("requestType= " + i);
        if (i != 1517) {
            if (i != 1521) {
                switch (i) {
                    case 1401:
                        setMediaState(1);
                        String string = parcel.readString();
                        int i2 = parcel.readInt();
                        ImsLog.d("localIpAddress= " + string + " localPortNumber= " + i2);
                        Message.obtain(this.mAudioMessageHandler, i, i2, -1, string).sendToTarget();
                        break;
                    case 1402:
                        break;
                    case 1403:
                    case 1404:
                    case 1405:
                    case 1406:
                        Message.obtain(this.mAudioMessageHandler, i, (AudioConfig) AudioConfig.CREATOR.createFromParcel(parcel)).sendToTarget();
                        break;
                    case 1407:
                        char c = (char) parcel.readByte();
                        int i3 = parcel.readInt();
                        ImsLog.d("dtmfDigit=" + c + ", duration=" + i3);
                        Message.obtain(this.mAudioMessageHandler, i, i3, -1, Character.valueOf(c)).sendToTarget();
                        break;
                    case 1408:
                        MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) MediaQualityThreshold.CREATOR.createFromParcel(parcel);
                        boolean z = parcel.readBoolean();
                        ImsLog.d("MediaQualityThreshold: " + mediaQualityThreshold.toString() + ", needFwkTimer=" + Boolean.valueOf(z));
                        Message.obtain(this.mAudioMessageHandler, i, z ? 1 : 0, -1, mediaQualityThreshold).sendToTarget();
                        break;
                    case 1409:
                        int i4 = parcel.readInt();
                        ArrayList arrayList = new ArrayList();
                        if (i4 != 0) {
                            for (int i5 = 0; i5 < i4; i5++) {
                                arrayList.add((RtpHeaderExtension) RtpHeaderExtension.CREATOR.createFromParcel(parcel));
                            }
                        }
                        Message.obtain(this.mAudioMessageHandler, i, arrayList).sendToTarget();
                        break;
                    case 1410:
                        String string2 = parcel.readString();
                        int i6 = parcel.readInt();
                        ImsLog.d("remoteIpAddress= " + string2 + " remotePortNumber= " + i6);
                        Message.obtain(this.mAudioMessageHandler, i, i6, -1, string2).sendToTarget();
                        break;
                    case 1411:
                        MediaThreshold mediaThreshold = (MediaThreshold) MediaThreshold.CREATOR.createFromParcel(parcel);
                        ImsLog.d("MediaThreshold: " + mediaThreshold.toString());
                        Message.obtain(this.mAudioMessageHandler, i, mediaThreshold).sendToTarget();
                        break;
                    case 1412:
                        Boolean boolValueOf = Boolean.valueOf(parcel.readBoolean());
                        ImsLog.d("ANBR  config= " + boolValueOf);
                        Message.obtain(this.mAudioMessageHandler, i, boolValueOf).sendToTarget();
                        break;
                    case 1413:
                        Message.obtain(this.mAudioMessageHandler, i, parcel.readInt(), -1).sendToTarget();
                        break;
                    default:
                        parcel.recycle();
                        ImsLog.e("Invalid RequestType");
                        break;
                }
                return;
            }
            int i7 = parcel.readInt();
            int i8 = parcel.readInt();
            int i9 = parcel.readInt();
            ImsLog.d("media type= " + i7 + " direction= " + i8 + " bitrate= " + i9);
            Message.obtain(this.mAudioMessageHandler, i, i8, i9, Integer.valueOf(i7)).sendToTarget();
            return;
        }
        Message.obtain(this.mAudioMessageHandler, i).sendToTarget();
    }

    public boolean isValidRequest(int i) {
        if (isIdle() && i == 1401) {
            return true;
        }
        return (isIdle() || i == 1401 || isClosed()) ? false : true;
    }

    private void createQosAgent(int i) {
        if (this.mAudioQosAgent == null) {
            this.mAudioQosAgent = new QosAgent(i);
        }
        if (this.mAudioImsQosCallback == null) {
            this.mAudioImsQosCallback = new AudioImsQosCallback();
        }
        this.mAudioQosAgent.setCallback(this.mAudioImsQosCallback);
    }

    public int getSamplingRateKHz() {
        return this.mCodecType == 1 ? 8 : 16;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioOpenSession(String str, int i) {
        Object obj;
        this.mCodecType = -1;
        if (this.mAudioSession == null) {
            if (!MediaManagerHelper.isImsMediaConnected()) {
                ImsLog.d("ImsMediaManager is not ready, waiting...");
                this.mMediaManager.waitForConnection(1000L);
            }
            if (MediaManagerHelper.isImsMediaConnected()) {
                Pair pairCreateQosConnection = this.mAudioQosAgent.createQosConnection(str, i);
                synchronized (this.mRtpSocketList) {
                    this.mRtpSocketList.clear();
                    this.mRtpSocketList.add(pairCreateQosConnection);
                }
                setQosUpdateRequired(true);
                setLocalAddress(str, i);
                if (pairCreateQosConnection == null) {
                    ImsLog.e("rtp socket creation failed");
                    AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
                    if (audioSessionCallbackHandler != null) {
                        audioSessionCallbackHandler.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                Object obj2 = pairCreateQosConnection.first;
                if (obj2 == null || (obj = pairCreateQosConnection.second) == null) {
                    ImsLog.e("rtp socket creation failed");
                    closeSockets();
                    AudioSessionCallbackHandler audioSessionCallbackHandler2 = this.mAudioSessionCallbackHandler;
                    if (audioSessionCallbackHandler2 != null) {
                        audioSessionCallbackHandler2.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                this.mMediaManager.openSession((DatagramSocket) obj2, (DatagramSocket) obj, 0, null, this.mAudioSessionCallback);
                setMediaState(1);
                return;
            }
            ImsLog.d("ImsMediaManager is not ready");
            AudioSessionCallbackHandler audioSessionCallbackHandler3 = this.mAudioSessionCallbackHandler;
            if (audioSessionCallbackHandler3 != null) {
                audioSessionCallbackHandler3.openSessionResponse(2);
            }
            setMediaState(0);
            return;
        }
        ImsLog.w("Audio Session is already created: SessionId=" + this.mAudioSession.getSessionId());
        AudioSessionCallbackHandler audioSessionCallbackHandler4 = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler4 != null) {
            audioSessionCallbackHandler4.openSessionResponse(6);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioCloseSession() {
        ImsAudioSession imsAudioSession = this.mAudioSession;
        if (imsAudioSession != null) {
            this.mMediaManager.closeSession(imsAudioSession);
            setMediaState(3);
            this.mAudioMessageHandler.sendEmptyMessageDelayed(1506, 2500L);
            this.mCodecType = -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRequestRtpReceptionStats(int i) {
        if (this.mAudioSession != null) {
            ImsLog.d("requestRtpReceptionStats - intervalMs=" + i);
            this.mAudioSession.requestRtpReceptionStats(i);
        }
    }

    private void closeSockets() {
        synchronized (this.mRtpSocketList) {
            try {
                ArrayList arrayList = this.mRtpSocketList;
                int size = arrayList.size();
                int i = 0;
                while (i < size) {
                    Object obj = arrayList.get(i);
                    i++;
                    Pair pair = (Pair) obj;
                    this.mAudioQosAgent.destroyQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second);
                }
                this.mRtpSocketList.clear();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioModifySession(AudioConfig audioConfig) {
        if (this.mAudioSession != null) {
            this.mCodecType = audioConfig.getCodecType();
            this.mAudioSession.modifySession(audioConfig);
            this.mMediaConfig.updateRtpConfig(audioConfig);
            return;
        }
        handleModifySessionResponse(audioConfig, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioQos(String str, int i) {
        if (isOpening() || isLive()) {
            synchronized (this.mRtpSocketList) {
                if (str != null && i != 0) {
                    try {
                        if (this.mLocalAddress != null) {
                            if (this.mQosUpdateRequired) {
                                updateQosConnection(str, i, false);
                                setQosUpdateRequired(false);
                            } else if (isNewRemoteAddress(str, i)) {
                                updateQosConnection(str, i, true);
                            }
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            }
            return;
        }
        ImsLog.d("OpenSession was not successful or session is already closed, state : " + getMediaState());
    }

    private void updateQosConnection(String str, int i, boolean z) {
        if (!this.mRtpSocketList.isEmpty()) {
            Pair pair = (Pair) this.mRtpSocketList.get(0);
            if (pair != null) {
                this.mAudioQosAgent.updateQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second, str, i, z);
                ImsLog.d("Updated QoS Connection for remoteIpAddress= " + str + " remotePortNumber= " + i + " new Remote received= " + z);
                return;
            }
            return;
        }
        ImsLog.d("Rtp socket list is empty");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioAddConfig(AudioConfig audioConfig) {
        if (this.mAudioSession != null) {
            this.mCodecType = audioConfig.getCodecType();
            ImsLog.d("handleAudioAddConfig: codec type: " + this.mCodecType);
            this.mAudioSession.addConfig(audioConfig);
            this.mMediaConfig.updateRtpConfig(audioConfig);
            return;
        }
        handleAddConfigResponse(audioConfig, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioDeleteConfig(AudioConfig audioConfig) {
        if (this.mAudioSession != null) {
            InetSocketAddress remoteRtpAddress = audioConfig.getRemoteRtpAddress();
            if (remoteRtpAddress != null) {
                InetAddress address = remoteRtpAddress.getAddress();
                Pair rtpSocketFromList = getRtpSocketFromList(address.getHostAddress(), remoteRtpAddress.getPort());
                if (rtpSocketFromList != null) {
                    this.mAudioQosAgent.destroyQosConnection((DatagramSocket) rtpSocketFromList.first, (DatagramSocket) rtpSocketFromList.second);
                    synchronized (this.mRtpSocketList) {
                        this.mRtpSocketList.remove(rtpSocketFromList);
                    }
                }
            }
            this.mAudioSession.deleteConfig(audioConfig);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioConfirmConfig(AudioConfig audioConfig) {
        if (this.mAudioSession != null) {
            InetSocketAddress remoteRtpAddress = audioConfig.getRemoteRtpAddress();
            if (remoteRtpAddress != null) {
                InetAddress address = remoteRtpAddress.getAddress();
                if (address != null) {
                    String hostAddress = address.getHostAddress();
                    int port = remoteRtpAddress.getPort();
                    Pair rtpSocketFromList = getRtpSocketFromList(hostAddress, port);
                    synchronized (this.mRtpSocketList) {
                        try {
                            ArrayList arrayList = this.mRtpSocketList;
                            int size = arrayList.size();
                            int i = 0;
                            while (i < size) {
                                Object obj = arrayList.get(i);
                                i++;
                                Pair pair = (Pair) obj;
                                InetSocketAddress inetSocketAddress = (InetSocketAddress) ((DatagramSocket) pair.first).getRemoteSocketAddress();
                                if (hostAddress != null && (!hostAddress.equals(inetSocketAddress.getAddress().getHostAddress()) || port != inetSocketAddress.getPort())) {
                                    this.mAudioQosAgent.destroyQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second);
                                    ImsLog.d("destroyed QoS Connection for remoteIpAddress= " + inetSocketAddress.getAddress().getHostAddress() + " remotePortNumber= " + inetSocketAddress.getPort());
                                }
                            }
                            this.mRtpSocketList.clear();
                            this.mRtpSocketList.add(rtpSocketFromList);
                            ImsLog.d("rtpSocketList has [%d] sockets available" + this.mRtpSocketList.size());
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                    this.mCodecType = audioConfig.getCodecType();
                    ImsLog.d("handleAudioConfirmConfig: codec type: " + this.mCodecType);
                    this.mAudioSession.confirmConfig(audioConfig);
                    this.mMediaConfig.updateRtpConfig(audioConfig);
                    return;
                }
                handleConfirmConfigResponse(audioConfig, 1);
                return;
            }
            handleConfirmConfigResponse(audioConfig, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioSendDtmf(char c, int i) {
        ImsAudioSession imsAudioSession = this.mAudioSession;
        if (imsAudioSession != null) {
            imsAudioSession.sendDtmf(c, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold, Boolean bool) {
        this.mMediaConfig.updateMediaQualityThreshold(mediaQualityThreshold, bool.booleanValue());
        setAudioQualityThreshold();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioSetQnsMediaThreshold(MediaThreshold mediaThreshold) {
        this.mMediaConfig.updateMediaQualityThreshold(mediaThreshold);
        setAudioQualityThreshold();
    }

    private void setAudioQualityThreshold() {
        if (this.mAudioSession != null) {
            MediaQualityThreshold mediaQualityThreshold = this.mMediaConfig.getMediaQualityThreshold();
            ImsLog.d("setMediaQualityThreshold: " + mediaQualityThreshold.toString());
            this.mAudioSession.setMediaQualityThreshold(mediaQualityThreshold);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioSendHeaderExtension(List list) {
        ImsAudioSession imsAudioSession = this.mAudioSession;
        if (imsAudioSession != null) {
            imsAudioSession.sendHeaderExtension(list);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioUpdateAnbrEnabledConfig(Boolean bool) {
        if (this.mAudioSession != null) {
            this.mAnbrEnabled = bool.booleanValue();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioAnbrReceived(int i, int i2, int i3) {
        ImsLog.d("handleAudioAnbrReceived: bitsPerSecond= " + i3);
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.notifyAnbrReceived(i, i2, i3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSessionResponse(ImsMediaSession imsMediaSession, int i) {
        if (i != 0) {
            setMediaState(0);
        } else {
            if (imsMediaSession == null) {
                ImsLog.e("Audio Session is not created");
                AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
                if (audioSessionCallbackHandler != null) {
                    audioSessionCallbackHandler.openSessionResponse(3);
                }
                setMediaState(0);
                return;
            }
            this.mAudioSessionId = this.mAudioSession.getSessionId();
            setMediaState(2);
            ImsLog.d("Audio Session created: SessionId=" + this.mAudioSessionId);
        }
        AudioSessionCallbackHandler audioSessionCallbackHandler2 = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler2 != null) {
            audioSessionCallbackHandler2.openSessionResponse(i);
            this.mMediaConfig.updateMediaQualityThreshold(this.mAudioSessionCallbackHandler.getMediaThreshold(0));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSessionClosed() {
        setMediaState(0);
        closeSockets();
        this.mAudioSession = null;
        this.mAudioSessionId = 0;
        this.mAudioMessageHandler.removeCallbacksAndMessages(null);
        this.mDtmfToneGenerator.release();
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.closeSessionResponse();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAudioDisconnection() {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.nofityMediaDetach();
        }
        handleSessionClosed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySessionResponse(AudioConfig audioConfig, int i) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.modifySessionResponse(audioConfig, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAddConfigResponse(AudioConfig audioConfig, int i) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.addConfigResponse(audioConfig, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConfirmConfigResponse(AudioConfig audioConfig, int i) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.confirmConfigResponse(audioConfig, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFirstMediaPacketReceived(AudioConfig audioConfig) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.firstMediaPacketReceived(audioConfig);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHeaderExtensionReceived(List list) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.headerExtensionReceived(list);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMediaQualityStatusNotification(MediaQualityStatus mediaQualityStatus) {
        if (this.mAudioSessionCallbackHandler != null) {
            if (this.mMediaConfig.getRtpConfig() != null) {
                this.mAudioSessionCallbackHandler.onNotifyMediaQualityStatus(this.mMediaConfig.getRtpConfig().getAccessNetwork(), mediaQualityStatus);
            } else {
                ImsLog.e("RtpConfig is null, cannot notify media quality status");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCallQualityChanged(CallQuality callQuality) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.callQualityChanged(callQuality);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTriggerAnbrQuery(AudioConfig audioConfig) {
        int direction;
        int iConvertCodecModeToBitrate;
        int iConvertCodecModeToBitrate2;
        if (!this.mAnbrEnabled) {
            ImsLog.d("Anbr feature is disabled");
            return;
        }
        if (audioConfig.getCodecType() != this.mCodecType) {
            ImsLog.e("Anbr codec type is invalid");
            return;
        }
        if (this.mAudioSessionCallbackHandler != null) {
            AnbrMode anbrMode = audioConfig.getAnbrMode();
            ImsLog.d("handleTriggerAnbrQuery: ul=" + anbrMode.getAnbrUplinkCodecMode() + " dl=" + anbrMode.getAnbrDownlinkCodecMode());
            if (anbrMode.getAnbrUplinkCodecMode() > 0) {
                direction = EDirectionType.DIRECTION_UPLINK.getDirection();
                iConvertCodecModeToBitrate = convertCodecModeToBitrate(this.mCodecType, anbrMode.getAnbrUplinkCodecMode());
            } else if (anbrMode.getAnbrDownlinkCodecMode() > 0) {
                direction = EDirectionType.DIRECTION_DOWNLINK.getDirection();
                iConvertCodecModeToBitrate = convertCodecModeToBitrate(this.mCodecType, anbrMode.getAnbrDownlinkCodecMode());
            } else {
                ImsLog.d("handleTriggerAnbrQuery: invalid codec mode ");
                direction = -1;
                iConvertCodecModeToBitrate = -1;
            }
            if (iConvertCodecModeToBitrate > 0) {
                ImsLog.d("handleTriggerAnbrQuery: dir= " + direction + " bitrate= " + iConvertCodecModeToBitrate);
                this.mAudioSessionCallbackHandler.triggerAnbrQuery(1, direction, iConvertCodecModeToBitrate);
                int i = this.mCodecType;
                if (i == 4) {
                    iConvertCodecModeToBitrate2 = convertCodecModeToBitrate(4, audioConfig.getEvsParams().getEvsMode());
                } else if (i == 1) {
                    iConvertCodecModeToBitrate2 = convertCodecModeToBitrate(1, audioConfig.getAmrParams().getAmrMode());
                } else {
                    iConvertCodecModeToBitrate2 = i == 2 ? convertCodecModeToBitrate(2, audioConfig.getAmrParams().getAmrMode()) : 0;
                }
                if (iConvertCodecModeToBitrate > iConvertCodecModeToBitrate2 || this.mAudioSession == null) {
                    return;
                }
                ImsLog.d("handleTriggerAnbrQuery: Applying current bitrate= " + iConvertCodecModeToBitrate2);
                this.mAudioSession.modifySession(audioConfig);
                this.mMediaConfig.updateRtpConfig(audioConfig);
                return;
            }
            return;
        }
        ImsLog.d("Enter Anbr Callback is null");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    int convertCodecModeToBitrate(int i, int i2) {
        int i3 = 5900;
        if (i == 4) {
            switch (i2) {
                case 512:
                    break;
                case 1024:
                    i3 = 7200;
                    break;
                case 2048:
                    i3 = 8000;
                    break;
                case 4096:
                    i3 = 9600;
                    break;
                case 8192:
                    i3 = 13200;
                    break;
                case 16384:
                    i3 = 16400;
                    break;
                case 32768:
                    i3 = 24400;
                    break;
                case 65536:
                    i3 = 32000;
                    break;
                case 131072:
                    i3 = 48000;
                    break;
                case 262144:
                    i3 = 64000;
                    break;
                case 524288:
                    i3 = 96000;
                    break;
                case 1048576:
                    i3 = 128000;
                    break;
                default:
                    ImsLog.d("convertCodecModeToBitrate: Error - set to 13.2kbps");
                    i3 = 13200;
                    break;
            }
        } else if (i == 1) {
            if (i2 == 1) {
                i3 = 4750;
            } else if (i2 == 2) {
                i3 = 5150;
            } else if (i2 != 4) {
                if (i2 == 8) {
                    i3 = 6700;
                } else if (i2 == 16) {
                    i3 = 7400;
                } else if (i2 != 32) {
                    i3 = i2 != 64 ? 12200 : 10200;
                } else {
                    i3 = 7950;
                }
            }
        } else if (i != 2) {
            i3 = -1;
        } else if (i2 == 1) {
            i3 = 6600;
        } else if (i2 == 2) {
            i3 = 8850;
        } else if (i2 == 4) {
            i3 = 12650;
        } else if (i2 == 8) {
            i3 = 14250;
        } else if (i2 == 16) {
            i3 = 15850;
        } else if (i2 == 32) {
            i3 = 18250;
        } else if (i2 != 64) {
            i3 = i2 != 128 ? 23850 : 23050;
        } else {
            i3 = 19850;
        }
        ImsLog.d("convertedBitrate= " + i3);
        return i3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
        AudioSessionCallbackHandler audioSessionCallbackHandler = this.mAudioSessionCallbackHandler;
        if (audioSessionCallbackHandler != null) {
            audioSessionCallbackHandler.onNotifyRtpReceptionStats(rtpReceptionStats);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyIncomingDtmfReceived(int i, int i2) {
        if (this.mAudioSessionCallbackHandler != null) {
            int iConvertDigitToTone = convertDigitToTone(i);
            if (iConvertDigitToTone != -1) {
                if (isIncomingDtmfTonePlaySupported()) {
                    this.mDtmfToneGenerator.play(iConvertDigitToTone, i2);
                }
                this.mAudioSessionCallbackHandler.onNotifyIncomingDtmfReceived(i, i2);
            } else {
                ImsLog.e("handleNotifyIncomingDtmfReceived: Invalid DTMF digit: " + i);
            }
        }
    }

    private boolean isNewRemoteAddress(String str, int i) {
        InetAddress address;
        synchronized (this.mRtpSocketList) {
            if (str != null) {
                try {
                    ArrayList arrayList = this.mRtpSocketList;
                    int size = arrayList.size();
                    int i2 = 0;
                    while (i2 < size) {
                        Object obj = arrayList.get(i2);
                        i2++;
                        InetSocketAddress inetSocketAddress = (InetSocketAddress) ((DatagramSocket) ((Pair) obj).first).getRemoteSocketAddress();
                        if (inetSocketAddress != null && (address = inetSocketAddress.getAddress()) != null && str.equals(address.getHostAddress()) && i == inetSocketAddress.getPort()) {
                            return false;
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return true;
        }
    }

    private Pair getRtpSocketFromList(String str, int i) {
        InetAddress address;
        synchronized (this.mRtpSocketList) {
            if (str != null) {
                try {
                    ArrayList arrayList = this.mRtpSocketList;
                    int size = arrayList.size();
                    int i2 = 0;
                    while (i2 < size) {
                        Object obj = arrayList.get(i2);
                        i2++;
                        Pair pair = (Pair) obj;
                        InetSocketAddress inetSocketAddress = (InetSocketAddress) ((DatagramSocket) pair.first).getRemoteSocketAddress();
                        if (inetSocketAddress != null && (address = inetSocketAddress.getAddress()) != null && str.equals(address.getHostAddress()) && i == inetSocketAddress.getPort()) {
                            return pair;
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return null;
        }
    }

    private boolean isIncomingDtmfTonePlaySupported() {
        CarrierConfig carrierConfig;
        ImsLog.d("isIncomingDtmfTonePlaySupported");
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mContext.getSlotId());
        if (configInterface == null || (carrierConfig = configInterface.getCarrierConfig()) == null) {
            return false;
        }
        return carrierConfig.getBoolean("imsvoice.incoming_dtmf_tone_play_support_bool", false);
    }

    private int convertDigitToTone(int i) {
        int iDigit = 10;
        if (Character.isDigit(i)) {
            iDigit = Character.digit(i, 10);
        } else if (i != 42) {
            iDigit = i == 35 ? 11 : -1;
        }
        ImsLog.d("convertDigitToTone: dtmfDigit=" + i + " tone= " + iDigit);
        return iDigit;
    }

    public DtmfToneGenerator createDtmfToneGenerator() {
        return new DtmfToneGenerator(this.mContext);
    }
}
