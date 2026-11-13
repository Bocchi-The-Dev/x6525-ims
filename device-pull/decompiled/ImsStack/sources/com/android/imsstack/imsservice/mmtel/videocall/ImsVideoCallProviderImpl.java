package com.android.imsstack.imsservice.mmtel.videocall;

import android.telecom.VideoProfile;
import android.telephony.ims.ImsStreamMediaProfile;
import android.util.Size;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.MtcMediaSession;
import com.android.imsstack.imsservice.mmtel.call.IVideoCallSession;
import com.android.imsstack.imsservice.mmtel.util.VideoDimension;
import com.android.imsstack.imsservice.mmtel.videocall.base.ImsCamera;
import com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase;
import com.android.imsstack.imsservice.mmtel.videocall.base.VideoCallUtils;

/* JADX INFO: loaded from: classes.dex */
public class ImsVideoCallProviderImpl extends ImsVideoCallProviderBase {
    private String mCameraId;
    private int mSessionModificationType;

    public ImsVideoCallProviderImpl(IVideoCallSession iVideoCallSession, MtcMediaSession mtcMediaSession) {
        super(iVideoCallSession, mtcMediaSession);
        this.mCameraId = null;
        this.mSessionModificationType = 0;
    }

    public void receiveSessionModifyRequest(VideoProfile videoProfile) {
        IVideoCallSession videoCallSession = getVideoCallSession();
        boolean z = videoCallSession != null && videoCallSession.getSessionModificationType() == 1;
        boolean z2 = videoProfile != null && VideoProfile.isAudioOnly(videoProfile.getVideoState());
        if (isDynamicVideoQualitySupportedOnSessionModification() && z && !z2) {
            notifyPeerDimensionsChanged(videoCallSession.getProposedStreamMediaProfile());
        }
        if (z) {
            if (z2) {
                ImsVideoCallProviderBase.logi("Voice call is automatically accepted");
                lambda$onSendSessionModifyResponse$6(new VideoProfile(0));
                return;
            }
            ImsVideoCallProviderBase.logi("Prepare preview for video call upgrade request (RX)");
        }
        super.receiveSessionModifyRequest(videoProfile);
    }

    public void receiveSessionModifyResponse(int i, VideoProfile videoProfile, VideoProfile videoProfile2) {
        IVideoCallSession videoCallSession;
        if (isDynamicVideoQualitySupportedOnSessionModification() && (videoCallSession = getVideoCallSession()) != null && i == 1 && this.mSessionModificationType == 1 && videoProfile2 != null && !VideoProfile.isAudioOnly(videoProfile2.getVideoState())) {
            notifyPeerDimensionsChanged(videoCallSession.getStreamMediaProfile());
        }
        super.receiveSessionModifyResponse(i, videoProfile, videoProfile2);
        this.mSessionModificationType = 0;
        setCallState(3);
    }

    public void changeCallDataUsage(long j) {
        ImsVideoCallProviderBase.log("changeCallDataUsage :: " + j);
        super.changeCallDataUsage(j);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    /* JADX INFO: renamed from: setCamera */
    public void lambda$onSetCamera$0(String str) {
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession == null) {
            return;
        }
        this.mCameraId = str;
        if (str == null) {
            mtcMediaSession.selectCamera(-1);
        } else {
            int cameraIdInt = getCameraIdInt(str);
            if (cameraIdInt >= 0) {
                this.mMediaSession.selectCamera(cameraIdInt);
            }
        }
        this.mCallSession.onSetCamera(str);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    /* JADX INFO: renamed from: sendSessionModifyRequest */
    public void lambda$onSendSessionModifyRequest$5(VideoProfile videoProfile, VideoProfile videoProfile2) {
        super.lambda$onSendSessionModifyRequest$5(videoProfile, videoProfile2);
        IVideoCallSession videoCallSession = getVideoCallSession();
        if (videoCallSession != null) {
            int sessionModificationType = videoCallSession.getSessionModificationType();
            this.mSessionModificationType = sessionModificationType;
            if (sessionModificationType != 1 || VideoProfile.isAudioOnly(videoProfile2.getVideoState())) {
                return;
            }
            ImsVideoCallProviderBase.logi("Prepare preview for video call upgrade request (TX)");
            setCallState(5);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    /* JADX INFO: renamed from: sendSessionModifyResponse */
    public void lambda$onSendSessionModifyResponse$6(VideoProfile videoProfile) {
        super.lambda$onSendSessionModifyResponse$6(videoProfile);
        setCallState(3);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    /* JADX INFO: renamed from: requestCameraCapabilities */
    public void lambda$onRequestCameraCapabilities$7() {
        if (this.mCameraId == null) {
            ImsVideoCallProviderBase.log("No camera selected");
            return;
        }
        VideoDimension videoDimensionForPreview = getVideoDimensionForPreview();
        ImsCamera imsCamera = new ImsCamera(this.mCameraId);
        float maxZoom = imsCamera.getMaxZoom();
        boolean zIsZoomSupported = imsCamera.isZoomSupported(maxZoom);
        Size previewSize = imsCamera.getPreviewSize();
        int width = videoDimensionForPreview != null ? videoDimensionForPreview.getWidth() : previewSize.getWidth();
        int height = videoDimensionForPreview != null ? videoDimensionForPreview.getHeight() : previewSize.getHeight();
        if (imsCamera.isLandscape() && width < height) {
            int i = width;
            width = height;
            height = i;
        }
        ImsVideoCallProviderBase.logi("ImsCamera :: previewSize=" + width + "x" + height + ", maxZoom=" + maxZoom + ", zoomSupported=" + zIsZoomSupported);
        changeCameraCapabilities(new VideoProfile.CameraCapabilities(width, height, zIsZoomSupported, maxZoom));
    }

    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    protected void handleMediaSessionMediaInfoChanged(int i, int i2, String str) {
        if (i == 110) {
            handleCallSessionEvent(1);
        } else if (i == 111) {
            handleCallSessionEvent(2);
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase
    protected void handleMediaSessionPeerDimensionsChanged(int i, int i2) {
        if (i <= 0 || i2 <= 0) {
            return;
        }
        super.changePeerDimensions(i, i2);
    }

    private boolean isDynamicVideoQualitySupportedOnSessionModification() {
        return CallFeature.isDynamicVideoQualitySupported(getVideoCallSession().getCallContext().getSlotId());
    }

    private static int getCameraIdInt(String str) {
        try {
            int i = Integer.parseInt(str);
            if (i >= 0) {
                return i;
            }
            return -1;
        } catch (NumberFormatException unused) {
            ImsVideoCallProviderBase.logi("Invalid cameraId=" + str);
            return -1;
        }
    }

    private VideoDimension getVideoDimension(ImsStreamMediaProfile imsStreamMediaProfile, boolean z) {
        if (imsStreamMediaProfile == null) {
            return null;
        }
        int videoQualityFromMediaProfileForMediaInfo = VideoCallUtils.getVideoQualityFromMediaProfileForMediaInfo(imsStreamMediaProfile.getVideoQuality());
        if (z) {
            return VideoCallUtils.getReversedVideoDimension(videoQualityFromMediaProfileForMediaInfo);
        }
        return VideoCallUtils.getVideoDimension(videoQualityFromMediaProfileForMediaInfo);
    }

    private VideoDimension getVideoDimensionForPreview() {
        return getVideoDimension(getVideoCallSession().getStreamMediaProfile(), true);
    }

    private void notifyPeerDimensionsChanged(ImsStreamMediaProfile imsStreamMediaProfile) {
        VideoDimension videoDimension = getVideoDimension(imsStreamMediaProfile, false);
        if (videoDimension != null) {
            ImsVideoCallProviderBase.log("super.changePeerDimensions :: " + videoDimension);
            super.changePeerDimensions(videoDimension.getWidth(), videoDimension.getHeight());
        }
    }
}
