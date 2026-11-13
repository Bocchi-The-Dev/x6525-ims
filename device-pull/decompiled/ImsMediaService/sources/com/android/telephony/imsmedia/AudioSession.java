package com.android.telephony.imsmedia;

import android.hardware.radio.ims.media.IImsMediaSession;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.CallQuality;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.IImsAudioSession;
import android.telephony.imsmedia.IImsAudioSessionCallback;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpConfig;
import android.telephony.imsmedia.RtpReceptionStats;
import com.android.telephony.imsmedia.util.Log;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public final class AudioSession extends IImsAudioSession.Stub implements IMediaSession {
    private AudioListener mAudioListener;
    private AudioService mAudioService;
    private IImsAudioSessionCallback mCallback;
    private IImsMediaSession mHalSession;
    private AudioSessionHandler mHandler;
    private boolean mIsAudioOffload;
    private AudioLocalSession mLocalSession;
    private AudioOffloadListener mOffloadListener;
    private AudioOffloadService mOffloadService;
    private int mSessionId;

    AudioSession(int i, IImsAudioSessionCallback iImsAudioSessionCallback) {
        this.mSessionId = i;
        this.mCallback = iImsAudioSessionCallback;
        this.mHandler = new AudioSessionHandler(Looper.getMainLooper());
        if (isAudioOffload()) {
            Log.d("AudioSession", "Initialize offload service");
            this.mOffloadService = AudioOffloadService.getInstance();
            this.mOffloadListener = new AudioOffloadListener(this.mHandler);
        } else {
            Log.d("AudioSession", "Initialize local audio service");
            this.mAudioService = new AudioService();
            AudioListener audioListener = new AudioListener(this.mHandler);
            this.mAudioListener = audioListener;
            this.mAudioService.setListener(audioListener);
            this.mAudioListener.setNativeObject(this.mAudioService.getNativeObject());
        }
    }

    AudioSession(int i, IImsAudioSessionCallback iImsAudioSessionCallback, AudioService audioService, AudioLocalSession audioLocalSession, AudioOffloadService audioOffloadService, Looper looper) {
        this.mSessionId = i;
        this.mCallback = iImsAudioSessionCallback;
        AudioSessionHandler audioSessionHandler = new AudioSessionHandler(looper);
        this.mHandler = audioSessionHandler;
        this.mAudioService = audioService;
        this.mLocalSession = audioLocalSession;
        this.mAudioListener = new AudioListener(audioSessionHandler);
        this.mOffloadService = audioOffloadService;
        this.mOffloadListener = new AudioOffloadListener(this.mHandler);
    }

    void setAudioOffload(boolean z) {
        this.mIsAudioOffload = z;
    }

    AudioSessionHandler getAudioSessionHandler() {
        return this.mHandler;
    }

    AudioListener getAudioListener() {
        return this.mAudioListener;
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

    @Override // android.telephony.imsmedia.IImsAudioSession
    public int getSessionId() {
        return this.mSessionId;
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void modifySession(AudioConfig audioConfig) {
        Log.d("AudioSession", "modifySession: " + Log.hidePii(String.valueOf(audioConfig)));
        Utils.sendMessage(this.mHandler, 103, audioConfig);
        WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, audioConfig.getMediaDirection());
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void addConfig(AudioConfig audioConfig) {
        Log.d("AudioSession", "addConfig: " + Log.hidePii(String.valueOf(audioConfig)));
        Utils.sendMessage(this.mHandler, 104, audioConfig);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void deleteConfig(AudioConfig audioConfig) {
        Log.d("AudioSession", "deleteConfig: " + Log.hidePii(String.valueOf(audioConfig)));
        Utils.sendMessage(this.mHandler, 105, audioConfig);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void confirmConfig(AudioConfig audioConfig) {
        Log.d("AudioSession", "confirmConfig: " + Log.hidePii(String.valueOf(audioConfig)));
        Utils.sendMessage(this.mHandler, 106, audioConfig);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void sendDtmf(char c, int i) {
        Log.dc("AudioSession", "sendDtmf: digit=" + c + ",duration=" + i);
        Utils.sendMessage(this.mHandler, 107, i, -1, Character.valueOf(c));
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void startDtmf(char c) {
        Log.dc("AudioSession", "startDtmf: digit=" + c);
        Utils.sendMessage(this.mHandler, 110, Character.valueOf(c));
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void stopDtmf() {
        Log.dc("AudioSession", "stopDtmf");
        Utils.sendMessage(this.mHandler, 111);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void sendHeaderExtension(List list) {
        Log.d("AudioSession", "sendHeaderExtension" + Log.hidePii(String.valueOf(list)));
        Utils.sendMessage(this.mHandler, 108, list);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Log.d("AudioSession", "setMediaQualityThreshold: " + Log.hidePii(String.valueOf(mediaQualityThreshold)));
        Utils.sendMessage(this.mHandler, 109, mediaQualityThreshold);
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void requestRtpReceptionStats(int i) {
        Log.d("AudioSession", "requestRtpReceptionStats: interval=" + i);
        Utils.sendMessage(this.mHandler, 112, Integer.valueOf(i));
    }

    @Override // android.telephony.imsmedia.IImsAudioSession
    public void adjustDelay(int i) {
        Log.d("AudioSession", "adjustDelay: delay=" + i);
        Utils.sendMessage(this.mHandler, 113, Integer.valueOf(i));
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
        Utils.sendMessage(this.mHandler, 212);
    }

    private boolean isAudioOffload() {
        return this.mIsAudioOffload;
    }

    class AudioSessionHandler extends Handler {
        AudioSessionHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.dc("AudioSession", "handleMessage() -" + this + ", " + message.what);
            int i = message.what;
            switch (i) {
                case 101:
                    AudioSession.this.handleOpenSession((Utils.OpenSessionParams) message.obj);
                    break;
                case 102:
                    AudioSession.this.handleCloseSession();
                    break;
                case 103:
                    AudioSession.this.handleModifySession((AudioConfig) message.obj);
                    break;
                case 104:
                    AudioSession.this.handleAddConfig((AudioConfig) message.obj);
                    break;
                case 105:
                    AudioSession.this.handleDeleteConfig((AudioConfig) message.obj);
                    break;
                case 106:
                    AudioSession.this.handleConfirmConfig((AudioConfig) message.obj);
                    break;
                case 107:
                    AudioSession.this.handleSendDtmf(((Character) message.obj).charValue(), message.arg1);
                    break;
                case 108:
                    AudioSession.this.handleSendRtpHeaderExtension((List) message.obj);
                    break;
                case 109:
                    AudioSession.this.handleSetMediaQualityThreshold((MediaQualityThreshold) message.obj);
                    break;
                case 110:
                    AudioSession.this.handleStartDtmf(((Character) message.obj).charValue());
                    break;
                case 111:
                    AudioSession.this.handleStopDtmf();
                    break;
                case 112:
                    AudioSession.this.handleRequestRtpReceptionStats(((Integer) message.obj).intValue());
                    break;
                case 113:
                    AudioSession.this.handleAdjustDelay(((Integer) message.obj).intValue());
                    break;
                default:
                    switch (i) {
                        case 201:
                            AudioSession.this.handleOpenSuccess(message.obj);
                            break;
                        case 202:
                            AudioSession.this.handleOpenFailure(((Integer) message.obj).intValue());
                            break;
                        case 203:
                            AudioSession.this.handleModifySessionResponse((AudioConfig) message.obj, message.arg1);
                            break;
                        case 204:
                            AudioSession.this.handleAddConfigResponse((AudioConfig) message.obj, message.arg1);
                            break;
                        case 205:
                            AudioSession.this.handleConfirmConfigResponse((AudioConfig) message.obj, message.arg1);
                            break;
                        case 206:
                            AudioSession.this.handleFirstMediaPacketInd((AudioConfig) message.obj);
                            break;
                        case 207:
                            AudioSession.this.handleRtpHeaderExtensionInd((List) message.obj);
                            break;
                        case 208:
                            AudioSession.this.handleNotifyMediaQualityStatus((MediaQualityStatus) message.obj);
                            break;
                        case 209:
                            AudioSession.this.handleTriggerAnbrQuery((AudioConfig) message.obj);
                            break;
                        case 210:
                            AudioSession.this.handleDtmfReceived((char) message.arg1, message.arg2);
                            break;
                        case 211:
                            AudioSession.this.handleCallQualityChangeInd((CallQuality) message.obj);
                            break;
                        case 212:
                            AudioSession.this.handleSessionClosed();
                            break;
                        case 213:
                            AudioSession.this.handleNotifyReceptionStats((RtpReceptionStats) message.obj);
                            break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSession(Utils.OpenSessionParams openSessionParams) {
        if (isAudioOffload()) {
            this.mOffloadService.openSession(this.mSessionId, openSessionParams);
            return;
        }
        this.mAudioListener.setMediaCallback(openSessionParams.getCallback());
        int iOpenSession = this.mAudioService.openSession(this.mSessionId, openSessionParams);
        if (iOpenSession != 0) {
            handleOpenFailure(iOpenSession);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCloseSession() {
        if (isAudioOffload()) {
            this.mOffloadService.closeSession(this.mSessionId);
        } else {
            this.mAudioService.closeSession(this.mSessionId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySession(AudioConfig audioConfig) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.modifySession(Utils.convertToRtpConfig(audioConfig));
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in modifySession", e);
                return;
            }
        }
        this.mLocalSession.modifySession(audioConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAddConfig(AudioConfig audioConfig) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.modifySession(Utils.convertToRtpConfig(audioConfig));
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Remote exception occurred in HAL modifySession.", e);
                return;
            }
        }
        this.mLocalSession.addConfig(audioConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeleteConfig(AudioConfig audioConfig) {
        if (isAudioOffload()) {
            return;
        }
        this.mLocalSession.deleteConfig(audioConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConfirmConfig(AudioConfig audioConfig) {
        if (isAudioOffload()) {
            return;
        }
        this.mLocalSession.confirmConfig(audioConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendDtmf(char c, int i) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.sendDtmf(c, i);
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL sendDtmf", e);
                return;
            }
        }
        this.mLocalSession.sendDtmf(c, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartDtmf(char c) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.startDtmf(c);
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL startDtmf", e);
                return;
            }
        }
        this.mLocalSession.sendDtmf(c, 140);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStopDtmf() {
        if (isAudioOffload()) {
            try {
                this.mHalSession.stopDtmf();
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL stopDtmf", e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendRtpHeaderExtension(List list) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.sendHeaderExtension((List) list.stream().map(new Function() { // from class: com.android.telephony.imsmedia.AudioSession$$ExternalSyntheticLambda0
                    @Override // java.util.function.Function
                    public final Object apply(Object obj) {
                        return Utils.convertRtpHeaderExtension((RtpHeaderExtension) obj);
                    }
                }).collect(Collectors.toList()));
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL sendHeaderExtension", e);
                return;
            }
        }
        this.mLocalSession.sendHeaderExtension(list);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.setMediaQualityThreshold(Utils.convertMediaQualityThreshold(mediaQualityThreshold));
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL setMediaQualityThreshold", e);
                return;
            }
        }
        this.mLocalSession.setMediaQualityThreshold(mediaQualityThreshold);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRequestRtpReceptionStats(int i) {
        if (isAudioOffload()) {
            try {
                this.mHalSession.requestRtpReceptionStats(i);
                return;
            } catch (RemoteException e) {
                Log.e("AudioSession", "Exception occurred in HAL requestRtpReceptionStats", e);
                return;
            }
        }
        this.mLocalSession.requestRtpReceptionStats(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjustDelay(int i) {
        if (isAudioOffload()) {
            return;
        }
        this.mLocalSession.adjustDelay(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSuccess(Object obj) {
        if (obj instanceof IImsMediaSession) {
            try {
                ((IImsMediaSession) obj).setListener(this.mOffloadListener);
            } catch (RemoteException e) {
                Log.e("AudioSession", "Failed to notify openSuccess", e);
            }
            this.mHalSession = (IImsMediaSession) obj;
        } else {
            this.mLocalSession = (AudioLocalSession) obj;
        }
        try {
            this.mCallback.onOpenSessionSuccess(this);
        } catch (RemoteException e2) {
            Log.e("AudioSession", "Failed to notify openSuccess", e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v3, types: [int] */
    public void handleOpenFailure(int i) {
        try {
            try {
                this.mCallback.onOpenSessionFailure(i);
            } catch (RemoteException e) {
                Log.e("AudioSession", "Failed to notify openFailure: " + e);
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
            Log.e("AudioSession", "Failed to notify SessionClosed", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySessionResponse(AudioConfig audioConfig, int i) {
        if (i != 0) {
            try {
                Log.e("AudioSession", "modifySession failed with error: " + i);
            } catch (RemoteException e) {
                Log.e("AudioSession", "Failed to notify modifySessionResponse", e);
                return;
            }
        }
        this.mCallback.onModifySessionResponse(audioConfig, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAddConfigResponse(AudioConfig audioConfig, int i) {
        try {
            this.mCallback.onAddConfigResponse(audioConfig, i);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify onAddConfigResponse", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConfirmConfigResponse(AudioConfig audioConfig, int i) {
        try {
            this.mCallback.onConfirmConfigResponse(audioConfig, i);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify onConfirmConfigResponse", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFirstMediaPacketInd(AudioConfig audioConfig) {
        try {
            this.mCallback.onFirstMediaPacketReceived(audioConfig);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify first media packet received indication", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRtpHeaderExtensionInd(List list) {
        try {
            this.mCallback.onHeaderExtensionReceived(list);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify RTP header extension", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus) {
        try {
            this.mCallback.notifyMediaQualityStatus(mediaQualityStatus);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify media quality status", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTriggerAnbrQuery(AudioConfig audioConfig) {
        try {
            this.mCallback.triggerAnbrQuery(audioConfig);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to trigger ANBR query", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDtmfReceived(char c, int i) {
        try {
            this.mCallback.onDtmfReceived(c, i);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to Dtmf received", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCallQualityChangeInd(CallQuality callQuality) {
        try {
            this.mCallback.onCallQualityChanged(callQuality);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify call quality changed indication", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyReceptionStats(RtpReceptionStats rtpReceptionStats) {
        try {
            this.mCallback.notifyRtpReceptionStats(rtpReceptionStats);
        } catch (RemoteException e) {
            Log.e("AudioSession", "Failed to notify rtp reception statistics", e);
        }
    }
}
