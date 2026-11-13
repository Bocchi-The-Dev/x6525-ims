package com.android.imsstack.imsservice.mmtel.videocall.base;

import android.net.Uri;
import android.telecom.VideoProfile;
import android.telephony.ims.ImsVideoCallProvider;
import android.view.Surface;
import com.android.imsstack.enabler.mtc.MtcMediaSession;
import com.android.imsstack.imsservice.mmtel.call.IVideoCallSession;
import com.android.imsstack.util.ImsLog;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsVideoCallProviderBase extends ImsVideoCallProvider implements IVideoCallSession.EventListener {
    protected final IVideoCallSession mCallSession;
    protected final Executor mExecutor;
    protected MtcMediaSession mMediaSession;
    private MtcMediaSessionListenerProxy mListenerProxy = new MtcMediaSessionListenerProxy();
    private int mCallState = 0;

    protected static boolean checkRadius(int i, int i2, int i3) {
        return i >= i2 - i3 && i < i2 + i3;
    }

    protected abstract void handleMediaSessionMediaInfoChanged(int i, int i2, String str);

    protected abstract void handleMediaSessionPeerDimensionsChanged(int i, int i2);

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: requestCameraCapabilities, reason: merged with bridge method [inline-methods] */
    public abstract void lambda$onRequestCameraCapabilities$7();

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setCamera, reason: merged with bridge method [inline-methods] */
    public abstract void lambda$onSetCamera$0(String str);

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setPauseImage, reason: merged with bridge method [inline-methods] */
    public void lambda$onSetPauseImage$9(Uri uri) {
    }

    public ImsVideoCallProviderBase(IVideoCallSession iVideoCallSession, MtcMediaSession mtcMediaSession) {
        this.mCallSession = iVideoCallSession;
        this.mMediaSession = mtcMediaSession;
        this.mExecutor = iVideoCallSession.getCallContext().getExecutor();
        if (mtcMediaSession != null) {
            mtcMediaSession.setVideoListener(this.mListenerProxy);
        }
        iVideoCallSession.setVideoCallProvider(this);
        iVideoCallSession.setEventListener(this);
    }

    public final void onSetCamera(final String str) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetCamera$0(str);
            }
        });
    }

    public final void onSetPreviewSurface(final Surface surface) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetPreviewSurface$1(surface);
            }
        });
    }

    public final void onSetDisplaySurface(final Surface surface) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetDisplaySurface$2(surface);
            }
        });
    }

    public final void onSetDeviceOrientation(final int i) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetDeviceOrientation$3(i);
            }
        });
    }

    public final void onSetZoom(final float f) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetZoom$4(f);
            }
        });
    }

    public final void onSendSessionModifyRequest(final VideoProfile videoProfile, final VideoProfile videoProfile2) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSendSessionModifyRequest$5(videoProfile, videoProfile2);
            }
        });
    }

    public final void onSendSessionModifyResponse(final VideoProfile videoProfile) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSendSessionModifyResponse$6(videoProfile);
            }
        });
    }

    public final void onRequestCameraCapabilities() {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onRequestCameraCapabilities$7();
            }
        });
    }

    public final void onRequestCallDataUsage() {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onRequestCallDataUsage$8();
            }
        });
    }

    public final void onSetPauseImage(final Uri uri) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSetPauseImage$9(uri);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setPreviewSurface, reason: merged with bridge method [inline-methods] */
    public void lambda$onSetPreviewSurface$1(Surface surface) {
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession == null) {
            return;
        }
        mtcMediaSession.setPreviewSurface(surface);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setDisplaySurface, reason: merged with bridge method [inline-methods] */
    public void lambda$onSetDisplaySurface$2(Surface surface) {
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession == null) {
            return;
        }
        mtcMediaSession.setDisplaySurface(surface);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setDeviceOrientation, reason: merged with bridge method [inline-methods] */
    public void lambda$onSetDeviceOrientation$3(int i) {
        if (this.mMediaSession == null) {
            return;
        }
        logi("setDeviceOrientation :: rotation=" + i);
        this.mMediaSession.setDeviceOrientation(getQuartile(i));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: setZoom, reason: merged with bridge method [inline-methods] */
    public void lambda$onSetZoom$4(float f) {
        if (this.mMediaSession == null) {
            return;
        }
        this.mMediaSession.setCameraZoom(Float.valueOf(f).intValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: sendSessionModifyRequest, reason: merged with bridge method [inline-methods] */
    public void lambda$onSendSessionModifyRequest$5(VideoProfile videoProfile, VideoProfile videoProfile2) {
        this.mCallSession.sendSessionModifyRequest(videoProfile, videoProfile2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: sendSessionModifyResponse, reason: merged with bridge method [inline-methods] */
    public void lambda$onSendSessionModifyResponse$6(VideoProfile videoProfile) {
        this.mCallSession.sendSessionModifyResponse(videoProfile);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: requestCallDataUsage, reason: merged with bridge method [inline-methods] */
    public void lambda$onRequestCallDataUsage$8() {
        log("requestCallDataUsage");
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession == null) {
            return;
        }
        mtcMediaSession.requestCallDataUsage();
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession.EventListener
    public void onCallEvent(int i) {
        log("VideoCallProvider :: callEvent=" + i);
        handleCallEvent(i);
    }

    public void updateMediaSession(MtcMediaSession mtcMediaSession) {
        MtcMediaSession mtcMediaSession2 = this.mMediaSession;
        if (mtcMediaSession2 != null) {
            mtcMediaSession2.setVideoListener(null);
            this.mMediaSession = null;
        }
        this.mMediaSession = mtcMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.setVideoListener(this.mListenerProxy);
        }
    }

    public void close() {
        this.mCallSession.setEventListener(null);
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.setVideoListener(null);
            this.mMediaSession = null;
        }
    }

    public int getCallState() {
        return this.mCallState;
    }

    protected final IVideoCallSession getVideoCallSession() {
        return this.mCallSession;
    }

    protected void setCallState(int i) {
        if (this.mCallState != i) {
            logi("VideoCallProvider :: callState - " + this.mCallState + " >> " + i);
            this.mCallState = i;
        }
    }

    protected void handleCallEvent(int i) {
        if (i == 0) {
            setCallState(0);
            return;
        }
        if (i == 1) {
            setCallState(1);
            return;
        }
        if (i == 2) {
            setCallState(2);
        } else if (i == 3) {
            setCallState(3);
        } else {
            if (i != 4) {
                return;
            }
            setCallState(4);
        }
    }

    protected void handleMediaSessionDataUsageChanged(long j) {
        log("changeCallDataUsage dataSize : " + j);
        changeCallDataUsage(j);
    }

    protected static int getQuartile(int i) {
        if (checkRadius(i, 90, 45)) {
            return 90;
        }
        if (checkRadius(i, 180, 45)) {
            return 180;
        }
        return checkRadius(i, 270, 45) ? 270 : 0;
    }

    protected static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    protected static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class MtcMediaSessionListenerProxy extends MtcMediaSession.VideoListener {
        private MtcMediaSessionListenerProxy() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onMediaSessionDataUsageChanged$0(long j) {
            ImsVideoCallProviderBase.this.handleMediaSessionDataUsageChanged(j);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.VideoListener
        public void onMediaSessionDataUsageChanged(MtcMediaSession mtcMediaSession, final long j) {
            ImsVideoCallProviderBase.this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$MtcMediaSessionListenerProxy$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onMediaSessionDataUsageChanged$0(j);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onMediaSessionMediaInfoChanged$1(int i, int i2, String str) {
            ImsVideoCallProviderBase.this.handleMediaSessionMediaInfoChanged(i, i2, str);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.VideoListener
        public void onMediaSessionMediaInfoChanged(MtcMediaSession mtcMediaSession, final int i, final int i2, final String str) {
            ImsVideoCallProviderBase.this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$MtcMediaSessionListenerProxy$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onMediaSessionMediaInfoChanged$1(i, i2, str);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onMediaSessionPeerDimensionsChanged$3(int i, int i2) {
            ImsVideoCallProviderBase.this.handleMediaSessionPeerDimensionsChanged(i, i2);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.VideoListener
        public void onMediaSessionPeerDimensionsChanged(MtcMediaSession mtcMediaSession, final int i, final int i2) {
            ImsVideoCallProviderBase.this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase$MtcMediaSessionListenerProxy$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onMediaSessionPeerDimensionsChanged$3(i, i2);
                }
            });
        }
    }
}
