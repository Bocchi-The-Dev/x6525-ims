package com.android.telephony.imsmedia;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.imsmedia.IImsVideoSession;
import android.telephony.imsmedia.IImsVideoSessionCallback;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpConfig;
import android.telephony.imsmedia.RtpReceptionStats;
import android.telephony.imsmedia.VideoConfig;
import android.view.Surface;
import com.android.telephony.imsmedia.util.Log;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class VideoSession extends IImsVideoSession.Stub implements IMediaSession {
    private IImsVideoSessionCallback mCallback;
    private VideoSessionHandler mHandler;
    private VideoLocalSession mLocalSession;
    private int mSessionId;
    private VideoListener mVideoListener;
    private VideoService mVideoService;

    VideoSession(int i, IImsVideoSessionCallback iImsVideoSessionCallback) {
        this.mSessionId = i;
        this.mCallback = iImsVideoSessionCallback;
        this.mHandler = new VideoSessionHandler(Looper.getMainLooper());
        Log.d("VideoSession", "Initialize local video service");
        this.mVideoService = new VideoService();
        VideoListener videoListener = new VideoListener(this.mHandler);
        this.mVideoListener = videoListener;
        this.mVideoService.setListener(videoListener);
        this.mVideoListener.setNativeObject(this.mVideoService.getNativeObject());
    }

    VideoSession(int i, IImsVideoSessionCallback iImsVideoSessionCallback, VideoService videoService, VideoLocalSession videoLocalSession, Looper looper) {
        this.mSessionId = i;
        this.mCallback = iImsVideoSessionCallback;
        VideoSessionHandler videoSessionHandler = new VideoSessionHandler(looper);
        this.mHandler = videoSessionHandler;
        this.mVideoService = videoService;
        this.mLocalSession = videoLocalSession;
        this.mVideoListener = new VideoListener(videoSessionHandler);
    }

    VideoSessionHandler getVideoSessionHandler() {
        return this.mHandler;
    }

    VideoListener getVideoListener() {
        return this.mVideoListener;
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void openSession(Utils.OpenSessionParams openSessionParams) {
        Utils.sendMessage(this.mHandler, 101, openSessionParams);
        RtpConfig rtpConfig = openSessionParams.getRtpConfig();
        if (rtpConfig != null) {
            WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, rtpConfig.getMediaDirection());
        }
    }

    public void closeSession() {
        Utils.sendMessage(this.mHandler, 102);
        WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, 0);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public int getSessionId() {
        return this.mSessionId;
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void modifySession(VideoConfig videoConfig) {
        Log.d("VideoSession", "modifySession: " + Log.hidePii(String.valueOf(videoConfig)));
        Utils.sendMessage(this.mHandler, 103, videoConfig);
        WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, videoConfig.getMediaDirection());
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void setPreviewSurface(Surface surface) {
        Log.dc("VideoSession", "setPreviewSurface: " + surface);
        Utils.sendMessage(this.mHandler, 104, surface);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void setDisplaySurface(Surface surface) {
        Log.dc("VideoSession", "setDisplaySurface: " + surface);
        Utils.sendMessage(this.mHandler, 105, surface);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void sendHeaderExtension(List list) {
        Log.d("VideoSession", "sendHeaderExtension" + Log.hidePii(String.valueOf(list)));
        Utils.sendMessage(this.mHandler, 106, list);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Log.d("VideoSession", "setMediaQualityThreshold: " + Log.hidePii(String.valueOf(mediaQualityThreshold)));
        Utils.sendMessage(this.mHandler, 107, mediaQualityThreshold);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void requestVideoDataUsage() {
        Log.dc("VideoSession", "requestVideoDataUsage: ");
        Utils.sendMessage(this.mHandler, 108);
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void requestRtpReceptionStats(int i) {
        Log.d("VideoSession", "requestRtpReceptionStats: interval=" + i);
        Utils.sendMessage(this.mHandler, 109, Integer.valueOf(i));
    }

    @Override // android.telephony.imsmedia.IImsVideoSession
    public void adjustDelay(int i) {
        Log.d("VideoSession", "adjustDelay: delay=" + i);
        Utils.sendMessage(this.mHandler, 110, Integer.valueOf(i));
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onOpenSessionSuccess(Object obj) {
        Utils.sendMessage(this.mHandler, 201, obj);
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onOpenSessionFailure(int i) {
        Utils.sendMessage(this.mHandler, 202, Integer.valueOf(i));
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onSessionClosed() {
        Utils.sendMessage(this.mHandler, 210);
    }

    class VideoSessionHandler extends Handler {
        VideoSessionHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.dc("VideoSession", "handleMessage() -" + this + ", " + message.what);
            int i = message.what;
            switch (i) {
                case 101:
                    VideoSession.this.handleOpenSession((Utils.OpenSessionParams) message.obj);
                    break;
                case 102:
                    VideoSession.this.handleCloseSession();
                    break;
                case 103:
                    VideoSession.this.handleModifySession((VideoConfig) message.obj);
                    break;
                case 104:
                    VideoSession.this.handleSetPreviewSurface((Surface) message.obj);
                    break;
                case 105:
                    VideoSession.this.handleSetDisplaySurface((Surface) message.obj);
                    break;
                case 106:
                    VideoSession.this.handleSendRtpHeaderExtension((List) message.obj);
                    break;
                case 107:
                    VideoSession.this.handleSetMediaQualityThreshold((MediaQualityThreshold) message.obj);
                    break;
                case 108:
                    VideoSession.this.handleRequestVideoDataUsage();
                    break;
                case 109:
                    VideoSession.this.handleRequestRtpReceptionStats(((Integer) message.obj).intValue());
                    break;
                case 110:
                    VideoSession.this.handleAdjustDelay(((Integer) message.obj).intValue());
                    break;
                default:
                    switch (i) {
                        case 201:
                            VideoSession.this.handleOpenSuccess(message.obj);
                            break;
                        case 202:
                            VideoSession.this.handleOpenFailure(((Integer) message.obj).intValue());
                            break;
                        case 203:
                            VideoSession.this.handleModifySessionResponse((VideoConfig) message.obj, message.arg1);
                            break;
                        case 204:
                            VideoSession.this.handleFirstMediaPacketInd((VideoConfig) message.obj);
                            break;
                        case 205:
                            VideoSession.this.handlePeerDimensionChanged(message.arg1, message.arg2);
                            break;
                        case 206:
                            VideoSession.this.handleRtpHeaderExtensionInd((List) message.obj);
                            break;
                        case 207:
                            VideoSession.this.handleNotifyMediaInactivityInd(message.arg1);
                            break;
                        case 208:
                            VideoSession.this.handleNotifyBitrateInd(message.arg1);
                            break;
                        case 209:
                            VideoSession.this.handleNotifyVideoDataUsage(((Long) message.obj).longValue());
                            break;
                        case 210:
                            VideoSession.this.handleSessionClosed();
                            break;
                        case 211:
                            VideoSession.this.handleNotifyReceptionStats((RtpReceptionStats) message.obj);
                            break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSession(Utils.OpenSessionParams openSessionParams) {
        this.mVideoListener.setMediaCallback(openSessionParams.getCallback());
        int iOpenSession = this.mVideoService.openSession(this.mSessionId, openSessionParams);
        if (iOpenSession != 0) {
            handleOpenFailure(iOpenSession);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCloseSession() {
        this.mVideoService.closeSession(this.mSessionId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySession(VideoConfig videoConfig) {
        this.mLocalSession.modifySession(videoConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetPreviewSurface(Surface surface) {
        this.mLocalSession.setPreviewSurface(surface);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetDisplaySurface(Surface surface) {
        this.mLocalSession.setDisplaySurface(surface);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendRtpHeaderExtension(List list) {
        this.mLocalSession.sendHeaderExtension(list);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        this.mLocalSession.setMediaQualityThreshold(mediaQualityThreshold);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRequestVideoDataUsage() {
        this.mLocalSession.requestVideoDataUsage();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRequestRtpReceptionStats(int i) {
        this.mLocalSession.requestRtpReceptionStats(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjustDelay(int i) {
        this.mLocalSession.adjustDelay(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSuccess(Object obj) {
        this.mLocalSession = (VideoLocalSession) obj;
        try {
            this.mCallback.onOpenSessionSuccess(this);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify openSuccess: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v3, types: [int] */
    public void handleOpenFailure(int i) {
        try {
            try {
                this.mCallback.onOpenSessionFailure(i);
            } catch (RemoteException e) {
                Log.e("VideoSession", "Failed to notify openFailure: ", e);
            }
        } finally {
            WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSessionClosed() {
        try {
            this.mCallback.onSessionClosed();
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify SessionClosed: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySessionResponse(VideoConfig videoConfig, int i) {
        try {
            this.mCallback.onModifySessionResponse(videoConfig, i);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify modifySessionResponse: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFirstMediaPacketInd(VideoConfig videoConfig) {
        try {
            this.mCallback.onFirstMediaPacketReceived(videoConfig);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify first media packet received indication: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePeerDimensionChanged(int i, int i2) {
        try {
            this.mCallback.onPeerDimensionChanged(i, i2);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify dimension changed: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRtpHeaderExtensionInd(List list) {
        try {
            this.mCallback.onHeaderExtensionReceived(list);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify RTP header extension: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyMediaInactivityInd(int i) {
        try {
            this.mCallback.notifyMediaInactivity(i);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify media timeout: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyBitrateInd(int i) {
        try {
            this.mCallback.notifyBitrate(i);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify packet loss: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyVideoDataUsage(long j) {
        try {
            this.mCallback.notifyVideoDataUsage(j);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify video data usage: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyReceptionStats(RtpReceptionStats rtpReceptionStats) {
        try {
            this.mCallback.notifyRtpReceptionStats(rtpReceptionStats);
        } catch (RemoteException e) {
            Log.e("VideoSession", "Failed to notify rtp reception statistics: ", e);
        }
    }
}
