package com.android.imsstack.enabler.media;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.telephony.imsmedia.ImsMediaSession;
import android.telephony.imsmedia.ImsVideoSession;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpReceptionStats;
import android.telephony.imsmedia.VideoConfig;
import android.telephony.imsmedia.VideoSessionCallback;
import android.util.Pair;
import com.android.imsstack.core.agents.QosAgent;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.enabler.mtc.IMtcMediaVideoCallProvider;
import com.android.imsstack.util.ImsLog;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VideoSessionHandler extends MediaState {
    private final IBaseContext mContext;
    private boolean mDisplaySurfaceSet;
    private String mLocalIpAddress;
    private int mLocalPortNumber;
    private final Object mLock;
    private final MediaManagerHelper mMediaManager;
    private IMtcMediaVideoCallProvider mMtcMediaVideoCallProvider;
    private boolean mPreviewSurfaceSet;
    private Pair mRtpSocket;
    private VideoImsQosCallback mVideoImsQosCallback;
    private final VideoMessageHandler mVideoMessageHandler;
    private QosAgent mVideoQosAgent;
    private ImsVideoSession mVideoSession;
    private final VideoSessionCallbackProxy mVideoSessionCallback;
    private final VideoSessionCallbackHandler mVideoSessionCallbackHandler;
    private int mVideoSessionId;

    public int getSamplingRateKHz() {
        return 90;
    }

    public VideoSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, IMtcMediaInterface iMtcMediaInterface, IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider) {
        super(1);
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mMtcMediaVideoCallProvider = iMtcMediaVideoCallProvider;
        this.mVideoSessionCallbackHandler = new VideoSessionCallbackHandler(iMtcMediaInterface);
        this.mVideoSessionCallback = new VideoSessionCallbackProxy();
        this.mVideoMessageHandler = new VideoMessageHandler(mediaManagerHelper.getMediaLooper());
        createQosAgent(iBaseContext.getSlotId());
        ImsLog.d("VideoSessionHandler created");
    }

    public VideoSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider, VideoSessionCallbackHandler videoSessionCallbackHandler, ImsVideoSession imsVideoSession, Looper looper, QosAgent qosAgent) {
        super(1);
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mMtcMediaVideoCallProvider = iMtcMediaVideoCallProvider;
        this.mVideoSessionCallbackHandler = videoSessionCallbackHandler;
        this.mVideoSession = imsVideoSession;
        this.mVideoQosAgent = qosAgent;
        this.mVideoSessionCallback = new VideoSessionCallbackProxy();
        this.mVideoMessageHandler = new VideoMessageHandler(looper);
        createQosAgent(iBaseContext.getSlotId());
        ImsLog.d("VideoSessionHandler created");
    }

    void setVideoSession(ImsVideoSession imsVideoSession) {
        this.mVideoSession = imsVideoSession;
    }

    ImsVideoSession getVideoSession() {
        return this.mVideoSession;
    }

    void setVideoQosAgent(QosAgent qosAgent) {
        this.mVideoQosAgent = qosAgent;
    }

    void setRtpSocket(Pair pair) {
        this.mRtpSocket = pair;
    }

    VideoSessionCallback getVideoSessionCallback() {
        return this.mVideoSessionCallback;
    }

    VideoMessageHandler getVideoMessageHandler() {
        return this.mVideoMessageHandler;
    }

    int getVideoSessionId() {
        return this.mVideoSessionId;
    }

    VideoImsQosCallback getVideoImsQosCallback() {
        return this.mVideoImsQosCallback;
    }

    boolean isPreviewSurfaceSet() {
        return this.mPreviewSurfaceSet;
    }

    boolean isDisplaySurfaceSet() {
        return this.mDisplaySurfaceSet;
    }

    class VideoMessageHandler extends Handler {
        VideoMessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.d("messageType = " + message.what);
            if (VideoSessionHandler.this.isClosed() && MediaSessionUtils.isDiscardRequired(message.what)) {
                ImsLog.w("Session=" + VideoSessionHandler.this.getVideoSessionId() + " is closing, discard request: " + message.what);
                return;
            }
            try {
                synchronized (VideoSessionHandler.this.mLock) {
                    try {
                        if (VideoSessionHandler.this.mVideoSession == null && MediaSessionUtils.isWaitRequired(message.what)) {
                            ImsLog.d(Thread.currentThread().getName() + " is waiting for Video openSession response");
                            VideoSessionHandler.this.mLock.wait(2500L);
                            if (VideoSessionHandler.this.mVideoSession == null) {
                                ImsLog.e("Video openSession response timeout");
                                VideoSessionHandler.this.handleVideoOpenSessionResponse(null, 2);
                                return;
                            } else {
                                ImsLog.d(Thread.currentThread().getName() + " received Video openSession response");
                            }
                        }
                        int i = message.what;
                        if (i == 1408) {
                            VideoSessionHandler.this.handleVideoSetMediaQualityThreshold((MediaQualityThreshold) message.obj);
                            return;
                        }
                        if (i == 1410) {
                            VideoSessionHandler.this.handleVideoQos((String) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1413) {
                            VideoSessionHandler.this.handleVideoRequestRtpReceptionStats(message.arg1);
                            return;
                        }
                        if (i == 1511) {
                            VideoSessionHandler.this.handleVideoFirstMediaPacketReceived((VideoConfig) message.obj);
                            return;
                        }
                        if (i == 1513) {
                            VideoSessionHandler.this.handleVideoMediaInactivityNotification(message.arg1);
                            return;
                        }
                        if (i == 1517) {
                            VideoSessionHandler.this.handleVideoSessionClosed();
                            return;
                        }
                        if (i == 1522) {
                            VideoSessionHandler.this.handleNotifyRtpReceptionStats((RtpReceptionStats) message.obj);
                            return;
                        }
                        if (i == 1501) {
                            VideoSessionHandler.this.handleVideoOpenSessionResponse((ImsMediaSession) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1502) {
                            VideoSessionHandler.this.handleVideoModifySessionResponse((VideoConfig) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1505) {
                            VideoSessionHandler.this.mVideoMessageHandler.removeMessages(1506);
                            VideoSessionHandler.this.handleVideoSessionClosed();
                            return;
                        }
                        if (i != 1506) {
                            switch (i) {
                                case 1401:
                                    VideoSessionHandler.this.handleVideoOpenSession(null);
                                    return;
                                case 1402:
                                    VideoSessionHandler.this.handleVideoCloseSession();
                                    return;
                                case 1403:
                                    VideoSessionHandler.this.handleVideoModifySession((VideoConfig) message.obj);
                                    return;
                                default:
                                    switch (i) {
                                        case 1451:
                                            VideoSessionHandler.this.handleSetPreviewSurface();
                                            return;
                                        case 1452:
                                            VideoSessionHandler.this.handleSetDisplaySurface();
                                            return;
                                        case 1453:
                                            VideoSessionHandler.this.handleVideoDataUsageRequest();
                                            return;
                                        case 1454:
                                            VideoSessionHandler.this.handleAdjustDelay(((Integer) message.obj).intValue());
                                            return;
                                        default:
                                            switch (i) {
                                                case 1561:
                                                    VideoSessionHandler.this.handleVideoBitrateNotification(message.arg1);
                                                    return;
                                                case 1562:
                                                    VideoSessionHandler.this.handlePeerDimensionChanged(message.arg1, message.arg2);
                                                    return;
                                                case 1563:
                                                    VideoSessionHandler.this.handleVideoDataUsageNotification(((Long) message.obj).longValue());
                                                    return;
                                                default:
                                                    ImsLog.e("Invalid RequestType");
                                                    return;
                                            }
                                    }
                            }
                        }
                        ImsLog.e("onSessionClosed is not received within 2500ms for SessionId[" + VideoSessionHandler.this.getVideoSessionId() + "]. Forcing cleanup.");
                        VideoSessionHandler.this.handleVideoSessionClosed();
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (InterruptedException e) {
                ImsLog.e("unexpectedly interrupted while waiting" + e.getMessage());
            }
        }
    }

    class VideoSessionCallbackProxy extends VideoSessionCallback {
        private VideoSessionCallbackProxy() {
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionSuccess(ImsMediaSession imsMediaSession) {
            synchronized (VideoSessionHandler.this.mLock) {
                VideoSessionHandler.this.mVideoSession = (ImsVideoSession) imsMediaSession;
                VideoSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1501, 0, -1, imsMediaSession).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionFailure(int i) {
            ImsLog.d("error=" + i);
            synchronized (VideoSessionHandler.this.mLock) {
                VideoSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1501, i, -1, null).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onSessionClosed() {
            ImsLog.d("onSessionClosed for SessionId[" + VideoSessionHandler.this.getVideoSessionId() + "]");
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1505).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void onModifySessionResponse(VideoConfig videoConfig, int i) {
            ImsLog.d("result=" + i);
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1502, i, -1, videoConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void onFirstMediaPacketReceived(VideoConfig videoConfig) {
            ImsLog.d("FirstMediaPacketReceived for SessionId[" + VideoSessionHandler.this.getVideoSessionId() + "]");
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1511, videoConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void onPeerDimensionChanged(int i, int i2) {
            ImsLog.d("Peer Dimensions Changed width[" + i + "] height[" + i2 + "]");
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1562, i, i2).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void onHeaderExtensionReceived(List list) {
            ImsLog.d("onHeaderExtensionReceived");
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void notifyMediaInactivity(int i) {
            ImsLog.d("packetType=" + i);
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1513, i, -1).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void notifyBitrate(int i) {
            ImsLog.d("notifyBitrate=" + i);
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1561, i, -1).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void notifyVideoDataUsage(long j) {
            ImsLog.d("Video Data Usage in bytes: " + j);
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1563, Long.valueOf(j)).sendToTarget();
        }

        @Override // android.telephony.imsmedia.VideoSessionCallback
        public void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
            ImsLog.d("notifyRtpReceptionStats: stats=" + rtpReceptionStats);
            Message.obtain(VideoSessionHandler.this.mVideoMessageHandler, 1522, rtpReceptionStats).sendToTarget();
        }
    }

    class VideoImsQosCallback implements QosAgent.ImsQosCallback {
        private VideoImsQosCallback() {
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionAvailable(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - connected");
            if (VideoSessionHandler.this.mVideoSessionCallbackHandler != null) {
                VideoSessionHandler.this.mVideoSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), true);
            }
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionLost(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - disconnected");
            if (VideoSessionHandler.this.mVideoSessionCallbackHandler != null) {
                VideoSessionHandler.this.mVideoSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), false);
            }
        }
    }

    public void onImsMediaVideoMessage(int i, Parcel parcel) {
        ImsLog.d("requestType= " + i);
        if (i == 1408) {
            MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) MediaQualityThreshold.CREATOR.createFromParcel(parcel);
            ImsLog.d("onVideoSetMediaQualityThreshold: " + mediaQualityThreshold.toString());
            Message.obtain(this.mVideoMessageHandler, i, mediaQualityThreshold).sendToTarget();
            return;
        }
        if (i == 1410) {
            String string = parcel.readString();
            int i2 = parcel.readInt();
            ImsLog.d("remoteIpAddress= " + string + " remotePortNumber= " + i2);
            Message.obtain(this.mVideoMessageHandler, i, i2, -1, string).sendToTarget();
            return;
        }
        if (i != 1413) {
            if (i != 1517) {
                switch (i) {
                    case 1401:
                        setMediaState(1);
                        this.mLocalIpAddress = parcel.readString();
                        this.mLocalPortNumber = parcel.readInt();
                        ImsLog.d("localIpAddress= " + this.mLocalIpAddress + " localPortNumber= " + this.mLocalPortNumber);
                        Message.obtain(this.mVideoMessageHandler, i).sendToTarget();
                        return;
                    case 1402:
                        break;
                    case 1403:
                        Message.obtain(this.mVideoMessageHandler, i, (VideoConfig) VideoConfig.CREATOR.createFromParcel(parcel)).sendToTarget();
                        return;
                    default:
                        switch (i) {
                            case 1451:
                            case 1452:
                            case 1453:
                                break;
                            case 1454:
                                Message.obtain(this.mVideoMessageHandler, i, Integer.valueOf(parcel.readInt())).sendToTarget();
                                break;
                            default:
                                parcel.recycle();
                                ImsLog.e("Invalid RequestType");
                                break;
                        }
                        return;
                }
            }
            Message.obtain(this.mVideoMessageHandler, i).sendToTarget();
            return;
        }
        Message.obtain(this.mVideoMessageHandler, i, parcel.readInt(), -1).sendToTarget();
    }

    public boolean isValidRequest(int i) {
        if (isIdle() && i == 1401) {
            return true;
        }
        return (isIdle() || i == 1401 || isClosed()) ? false : true;
    }

    private void createQosAgent(int i) {
        if (this.mVideoQosAgent == null) {
            this.mVideoQosAgent = new QosAgent(i);
        }
        if (this.mVideoImsQosCallback == null) {
            this.mVideoImsQosCallback = new VideoImsQosCallback();
        }
        this.mVideoQosAgent.setCallback(this.mVideoImsQosCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoOpenSession(VideoConfig videoConfig) {
        Object obj;
        if (this.mVideoSession == null) {
            if (!MediaManagerHelper.isImsMediaConnected()) {
                ImsLog.d("ImsMediaManager is not ready, waiting...");
                this.mMediaManager.waitForConnection(1000L);
            }
            if (MediaManagerHelper.isImsMediaConnected()) {
                Pair pairCreateQosConnection = this.mVideoQosAgent.createQosConnection(this.mLocalIpAddress, this.mLocalPortNumber);
                this.mRtpSocket = pairCreateQosConnection;
                if (pairCreateQosConnection == null) {
                    ImsLog.e("rtp socket creation failed");
                    VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
                    if (videoSessionCallbackHandler != null) {
                        videoSessionCallbackHandler.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                Object obj2 = pairCreateQosConnection.first;
                if (obj2 == null || (obj = pairCreateQosConnection.second) == null) {
                    ImsLog.e("rtp socket creation failed");
                    closeSockets();
                    VideoSessionCallbackHandler videoSessionCallbackHandler2 = this.mVideoSessionCallbackHandler;
                    if (videoSessionCallbackHandler2 != null) {
                        videoSessionCallbackHandler2.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                this.mMediaManager.openSession((DatagramSocket) obj2, (DatagramSocket) obj, 1, videoConfig, this.mVideoSessionCallback);
                setMediaState(1);
                return;
            }
            ImsLog.d("ImsMediaManager is not ready");
            VideoSessionCallbackHandler videoSessionCallbackHandler3 = this.mVideoSessionCallbackHandler;
            if (videoSessionCallbackHandler3 != null) {
                videoSessionCallbackHandler3.openSessionResponse(2);
            }
            setMediaState(0);
            return;
        }
        ImsLog.w("Video Session is already created: SessionId=" + this.mVideoSession.getSessionId());
        VideoSessionCallbackHandler videoSessionCallbackHandler4 = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler4 != null) {
            videoSessionCallbackHandler4.openSessionResponse(6);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoCloseSession() {
        ImsVideoSession imsVideoSession = this.mVideoSession;
        if (imsVideoSession != null) {
            this.mMediaManager.closeSession(imsVideoSession);
            setMediaState(3);
            this.mVideoMessageHandler.sendEmptyMessageDelayed(1506, 2500L);
        }
    }

    private void closeSockets() {
        Pair pair = this.mRtpSocket;
        if (pair != null) {
            this.mVideoQosAgent.destroyQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoModifySession(VideoConfig videoConfig) {
        ImsVideoSession imsVideoSession = this.mVideoSession;
        if (imsVideoSession != null) {
            imsVideoSession.modifySession(videoConfig);
        } else {
            handleVideoModifySessionResponse(videoConfig, 2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoQos(String str, int i) {
        if (str == null || i == 0 || !isNewRemoteAddress(str, i)) {
            return;
        }
        QosAgent qosAgent = this.mVideoQosAgent;
        Pair pair = this.mRtpSocket;
        qosAgent.updateQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second, str, i, false);
        ImsLog.d("Updated QoS Connection for remoteIpAddress= " + str + " remotePortNumber= " + i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetPreviewSurface() {
        IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider;
        if (this.mVideoSession != null && (iMtcMediaVideoCallProvider = this.mMtcMediaVideoCallProvider) != null) {
            if (iMtcMediaVideoCallProvider.getPreviewSurface() != null) {
                this.mVideoSession.setPreviewSurface(this.mMtcMediaVideoCallProvider.getPreviewSurface());
                this.mPreviewSurfaceSet = true;
                return;
            } else {
                this.mPreviewSurfaceSet = false;
                return;
            }
        }
        this.mPreviewSurfaceSet = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetDisplaySurface() {
        IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider;
        if (this.mVideoSession != null && (iMtcMediaVideoCallProvider = this.mMtcMediaVideoCallProvider) != null) {
            if (iMtcMediaVideoCallProvider.getDisplaySurface() != null) {
                this.mVideoSession.setDisplaySurface(this.mMtcMediaVideoCallProvider.getDisplaySurface());
                this.mDisplaySurfaceSet = true;
                return;
            } else {
                this.mDisplaySurfaceSet = false;
                return;
            }
        }
        this.mDisplaySurfaceSet = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        ImsVideoSession imsVideoSession = this.mVideoSession;
        if (imsVideoSession != null) {
            imsVideoSession.setMediaQualityThreshold(mediaQualityThreshold);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoRequestRtpReceptionStats(int i) {
        if (this.mVideoSession != null) {
            ImsLog.d("handleVideoRequestRtpReceptionStats - intervalMs=" + i);
            this.mVideoSession.requestRtpReceptionStats(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoDataUsageRequest() {
        ImsVideoSession imsVideoSession = this.mVideoSession;
        if (imsVideoSession != null) {
            imsVideoSession.requestVideoDataUsage();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjustDelay(int i) {
        ImsVideoSession imsVideoSession = this.mVideoSession;
        if (imsVideoSession != null) {
            imsVideoSession.adjustDelay(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoOpenSessionResponse(ImsMediaSession imsMediaSession, int i) {
        if (i != 0) {
            setMediaState(0);
        } else {
            if (imsMediaSession == null) {
                ImsLog.e("Video Session is not created");
                VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
                if (videoSessionCallbackHandler != null) {
                    videoSessionCallbackHandler.openSessionResponse(3);
                }
                setMediaState(0);
                return;
            }
            this.mVideoSessionId = this.mVideoSession.getSessionId();
            setMediaState(2);
            ImsLog.d("Video Session created: SessionId=" + this.mVideoSessionId);
            if (!this.mPreviewSurfaceSet) {
                Message.obtain(this.mVideoMessageHandler, 1451).sendToTarget();
            }
            if (!this.mDisplaySurfaceSet) {
                Message.obtain(this.mVideoMessageHandler, 1452).sendToTarget();
            }
        }
        VideoSessionCallbackHandler videoSessionCallbackHandler2 = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler2 != null) {
            videoSessionCallbackHandler2.openSessionResponse(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoSessionClosed() {
        closeSockets();
        setMediaState(0);
        this.mVideoSession = null;
        this.mVideoSessionId = 0;
        this.mVideoMessageHandler.removeCallbacksAndMessages(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoModifySessionResponse(VideoConfig videoConfig, int i) {
        VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler != null) {
            videoSessionCallbackHandler.modifySessionResponse(videoConfig, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoFirstMediaPacketReceived(VideoConfig videoConfig) {
        VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler != null) {
            videoSessionCallbackHandler.firstMediaPacketReceived(videoConfig);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePeerDimensionChanged(int i, int i2) {
        IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider = this.mMtcMediaVideoCallProvider;
        if (iMtcMediaVideoCallProvider != null) {
            iMtcMediaVideoCallProvider.peerDimensionChanged(i, i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoMediaInactivityNotification(int i) {
        VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler != null) {
            videoSessionCallbackHandler.onNotifyMediaInactivity(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoBitrateNotification(int i) {
        VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler != null) {
            videoSessionCallbackHandler.onNotifyBitrate(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVideoDataUsageNotification(long j) {
        IMtcMediaVideoCallProvider iMtcMediaVideoCallProvider = this.mMtcMediaVideoCallProvider;
        if (iMtcMediaVideoCallProvider != null) {
            iMtcMediaVideoCallProvider.onNotifyVideoDataUsage(j);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
        VideoSessionCallbackHandler videoSessionCallbackHandler = this.mVideoSessionCallbackHandler;
        if (videoSessionCallbackHandler != null) {
            videoSessionCallbackHandler.onNotifyRtpReceptionStats(rtpReceptionStats);
        }
    }

    private boolean isNewRemoteAddress(String str, int i) {
        InetSocketAddress inetSocketAddress;
        InetAddress address;
        return str == null || (inetSocketAddress = (InetSocketAddress) ((DatagramSocket) this.mRtpSocket.first).getRemoteSocketAddress()) == null || (address = inetSocketAddress.getAddress()) == null || !str.equals(address.getHostAddress()) || i != inetSocketAddress.getPort();
    }
}
