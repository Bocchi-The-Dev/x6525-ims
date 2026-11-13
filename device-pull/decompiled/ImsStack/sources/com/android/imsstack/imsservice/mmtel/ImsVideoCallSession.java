package com.android.imsstack.imsservice.mmtel;

import android.telecom.VideoProfile;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsStreamMediaProfile;
import android.telephony.ims.ImsVideoCallProvider;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.call.IVideoCallSession;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ImsVideoCallSession implements IVideoCallSession {
    private final ICallContext mCallContext;
    private final ImsCallSessionImplBase mCallSession;
    private IVideoCallSession.EventListener mEventListener;
    private final boolean mMoCall;
    private ImsStreamMediaProfile mProposalMediaProfile;
    private VideoProfile mProposalProfile;
    private ImsVideoCallProvider mVideoCallProvider;
    private int mModificationType = 0;
    private int mUpdateState = 0;
    private int mCameraSetting = 1;
    private int mMultitaskingState = 0;
    private boolean mIsPausedByRemote = false;

    private static boolean isHeldByRemote(int i, int i2) {
        return i == 1 && i2 == 0;
    }

    public ImsVideoCallSession(ICallContext iCallContext, ImsCallSessionImplBase imsCallSessionImplBase, boolean z) {
        this.mCallContext = iCallContext;
        this.mCallSession = imsCallSessionImplBase;
        this.mMoCall = z;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public ICallContext getCallContext() {
        return this.mCallContext;
    }

    public int getCallType() {
        ImsCallProfile callProfile = getCallProfile();
        if (callProfile != null) {
            return callProfile.getCallType();
        }
        return 2;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public int getSessionModificationType() {
        return this.mModificationType;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public ImsStreamMediaProfile getProposedStreamMediaProfile() {
        return this.mProposalMediaProfile;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public ImsStreamMediaProfile getStreamMediaProfile() {
        ImsCallProfile callProfile = getCallProfile();
        if (callProfile != null) {
            return callProfile.getMediaProfile();
        }
        return null;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public void sendSessionModifyRequest(VideoProfile videoProfile, VideoProfile videoProfile2) {
        int i = 3;
        if (isSessionModificationInProgress() || isSessionModificationFinalizing()) {
            log("SessionModification-InProgress: " + ImsCallMediaUtils.toString(videoProfile2));
            if (isPauseOrResumeRequest(videoProfile.getVideoState(), videoProfile2.getVideoState())) {
                return;
            }
            this.mVideoCallProvider.receiveSessionModifyResponse(3, (VideoProfile) null, videoProfile);
            return;
        }
        logi("SessionModification-Request(SEND) :: " + ImsCallMediaUtils.toString(videoProfile2));
        VideoProfile videoProfileCloneVideoProfile = ImsCallMediaUtils.cloneVideoProfile(videoProfile2);
        setProposalProfile(videoProfileCloneVideoProfile);
        if (videoProfileCloneVideoProfile == null) {
            log("Invalid request profile");
            this.mVideoCallProvider.receiveSessionModifyResponse(3, (VideoProfile) null, videoProfile);
            return;
        }
        ImsCallProfile callProfile = getCallProfile();
        ImsStreamMediaProfile imsStreamMediaProfileCreateProposalMedia = createProposalMedia(videoProfileCloneVideoProfile, true);
        int callType = callProfile != null ? callProfile.getCallType() : 1;
        if (ImsCallUtils.isVoiceCall(callType) && imsStreamMediaProfileCreateProposalMedia.getVideoQuality() != 0) {
            setSessionModificationType(1);
        } else if (ImsCallUtils.isVideoCall(callType) && imsStreamMediaProfileCreateProposalMedia.getVideoQuality() == 0) {
            setSessionModificationType(1);
            i = 1;
        } else {
            setSessionModificationType(2);
            handleVideoProfileUpdate(videoProfile, videoProfile2, callProfile.getMediaProfile());
            if (!isClearedSessionModificationInfo()) {
                imsStreamMediaProfileCreateProposalMedia = createProposalMedia(getProposalProfile(), true);
            }
            i = callType;
        }
        try {
            if (!isClearedSessionModificationInfo()) {
                setUpdateState(1);
            }
            this.mCallSession.update(i, imsStreamMediaProfileCreateProposalMedia);
        } catch (Throwable th) {
            loge(th.toString(), th);
        }
    }

    public void handleVideoProfileUpdate(VideoProfile videoProfile, VideoProfile videoProfile2, ImsStreamMediaProfile imsStreamMediaProfile) {
        int audioDirection = imsStreamMediaProfile.getAudioDirection();
        int videoDirection = imsStreamMediaProfile.getVideoDirection();
        int videoState = videoProfile.getVideoState();
        int videoState2 = videoProfile2.getVideoState();
        boolean zIsTurnOffCameraRequest = isTurnOffCameraRequest(videoState, videoState2);
        boolean zIsTurnOnCameraRequest = isTurnOnCameraRequest(videoState, videoState2);
        log("handleVideoProfileUpdate :: AudioDirection:" + audioDirection + ", VideoDirection:" + videoDirection + ", FromVideoState:" + videoState + ", ToVideoState:" + videoState2 + ", IsCameraTurnOffRequest:" + zIsTurnOffCameraRequest + ", IsCameraTurnOnRequest:" + zIsTurnOnCameraRequest);
        if (zIsTurnOnCameraRequest) {
            setCameraSetting(1);
        } else if (zIsTurnOffCameraRequest) {
            setCameraSetting(0);
        }
        if ((zIsTurnOffCameraRequest || zIsTurnOnCameraRequest || isPauseOrResumeRequest(videoState, videoState2)) && (isHeldByRemote(audioDirection, videoDirection) || isPausedByRemote())) {
            log("Ignore camera on/off when video direction is inactive");
            clearSessionModificationInfo();
            finalizeSessionModification();
            if (isResumeRequest(videoState, videoState2) && isMultitaskingState()) {
                setMultitaskingState(0);
                return;
            } else {
                this.mVideoCallProvider.receiveSessionModifyResponse(1, videoProfile2, videoProfile2);
                return;
            }
        }
        if (!isResumeRequest(videoState, videoState2) || isCameraOn()) {
            return;
        }
        log("come to foreground with camera off");
        setProposalProfile(new VideoProfile(2, videoProfile2.getQuality()));
    }

    private void setPausedByRemote(boolean z) {
        this.mIsPausedByRemote = z;
    }

    private boolean isPausedByRemote() {
        return this.mIsPausedByRemote;
    }

    private static boolean isPauseOrResumeRequest(int i, int i2) {
        return isPauseRequest(i, i2) || isResumeRequest(i, i2);
    }

    private static boolean isTurnOffCameraRequest(int i, int i2) {
        return (isPauseRequest(i, i2) || !VideoProfile.isTransmissionEnabled(i) || VideoProfile.isTransmissionEnabled(i2)) ? false : true;
    }

    private static boolean isTurnOnCameraRequest(int i, int i2) {
        return (isResumeRequest(i, i2) || VideoProfile.isTransmissionEnabled(i) || !VideoProfile.isTransmissionEnabled(i2)) ? false : true;
    }

    private static boolean isResumeRequest(int i, int i2) {
        return VideoProfile.isPaused(i) && !VideoProfile.isPaused(i2);
    }

    private static boolean isPauseRequest(int i, int i2) {
        return !VideoProfile.isPaused(i) && VideoProfile.isPaused(i2);
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public void sendSessionModifyResponse(VideoProfile videoProfile) {
        int sessionModificationType = getSessionModificationType();
        ImsCallProfile callProfile = getCallProfile();
        if (callProfile == null) {
            rejectSessionModification(504);
            clearSessionModificationInfo();
            if (sessionModificationType == 1) {
                sendSessionModifyRejectCompleted();
                return;
            }
            return;
        }
        logi("SessionModification-Response(SEND) :: " + ImsCallMediaUtils.toString(videoProfile));
        if (videoProfile == null) {
            rejectSessionModification(504);
            clearSessionModificationInfo();
            if (sessionModificationType == 1) {
                sendSessionModifyRejectCompleted();
                return;
            }
            return;
        }
        boolean zIsCallTypeChanged = false;
        ImsStreamMediaProfile imsStreamMediaProfileCreateProposalMedia = createProposalMedia(videoProfile, false);
        int callType = callProfile.getCallType();
        if (ImsCallUtils.isVoiceCall(callType) && imsStreamMediaProfileCreateProposalMedia.getVideoQuality() != 0) {
            callType = 3;
        } else if (ImsCallUtils.isVideoCall(callType) && imsStreamMediaProfileCreateProposalMedia.getVideoQuality() == 0) {
            callType = 1;
        }
        if (sessionModificationType == 1) {
            zIsCallTypeChanged = ImsCallUtils.isCallTypeChanged(callProfile.getCallType(), callType);
            if (zIsCallTypeChanged) {
                acceptSessionModification(callType, imsStreamMediaProfileCreateProposalMedia);
            } else {
                rejectSessionModification(511);
            }
        } else if (sessionModificationType == 2) {
            setPausedByRemote(imsStreamMediaProfileCreateProposalMedia.getAudioDirection() == 3 && VideoProfile.isPaused(videoProfile.getVideoState()));
            acceptSessionModification(callType, imsStreamMediaProfileCreateProposalMedia);
        } else {
            acceptSessionModification(callType, imsStreamMediaProfileCreateProposalMedia);
        }
        clearSessionModificationInfo();
        if (sessionModificationType != 1 || zIsCallTypeChanged) {
            return;
        }
        sendSessionModifyRejectCompleted();
    }

    public void setCameraSetting(int i) {
        if (this.mCameraSetting != i) {
            logi("setCameraSetting :: " + this.mCameraSetting + " >> " + i);
            this.mCameraSetting = i;
        }
    }

    public void setMultitaskingState(int i) {
        if (this.mMultitaskingState != i) {
            logi("setMultitaskingState :: " + this.mMultitaskingState + " >> " + i);
            this.mMultitaskingState = i;
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public void setVideoCallProvider(ImsVideoCallProvider imsVideoCallProvider) {
        this.mVideoCallProvider = imsVideoCallProvider;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public void setEventListener(IVideoCallSession.EventListener eventListener) {
        this.mEventListener = eventListener;
    }

    @Override // com.android.imsstack.imsservice.mmtel.call.IVideoCallSession
    public void onSetCamera(String str) {
        logi("onSetCamera :: " + str);
        if (CallFeature.isSipSignalingRequiredOnMultitasking(this.mCallContext.getSlotId()) && !ImsCallUtils.isVoiceCall(getCallType())) {
            boolean zIsVideoDirectionMatched = isVideoDirectionMatched(0);
            if (str != null) {
                if (isMultitaskingState() && zIsVideoDirectionMatched) {
                    sendSessionModifyRequest(new VideoProfile(getVideoState() | 4), new VideoProfile(getVideoState()));
                    return;
                }
                return;
            }
            if (!zIsVideoDirectionMatched) {
                sendSessionModifyRequest(new VideoProfile(getVideoState()), new VideoProfile(getVideoState() | 4));
            } else {
                if (isMultitaskingState()) {
                    return;
                }
                setMultitaskingState(1);
            }
        }
    }

    public void finalizeSessionModification() {
        setUpdateState(0);
    }

    public void handleCallSessionEvent(int i) {
        logi("handleCallSessionEvent: ignored - mediaEvent=" + i);
    }

    public boolean isCameraOn() {
        return this.mCameraSetting == 1;
    }

    public boolean isMultitaskingState() {
        return this.mMultitaskingState != 0;
    }

    public boolean isSessionModificationFinalizing() {
        return this.mUpdateState == 3;
    }

    public boolean isSessionModificationInProgress() {
        int i = this.mUpdateState;
        return i == 1 || i == 2;
    }

    public void notifyCallEvent(int i) {
        IVideoCallSession.EventListener eventListener = this.mEventListener;
        if (eventListener != null) {
            eventListener.onCallEvent(i);
        }
    }

    public void receiveSessionModifyRequest(int i, MediaInfo mediaInfo) {
        VideoProfile videoProfileCreateVideoProfileFromMediaInfo = ImsCallMediaUtils.createVideoProfileFromMediaInfo(mediaInfo);
        setProposedStreamMediaProfile(ImsCallMediaUtils.createMediaProfileFromMediaInfo(mediaInfo));
        setProposalProfile(ImsCallMediaUtils.cloneVideoProfile(videoProfileCreateVideoProfileFromMediaInfo));
        setSessionModificationType(i);
        setUpdateState(2);
        logi("SessionModification-Request(RECV) :: " + ImsCallMediaUtils.toString(videoProfileCreateVideoProfileFromMediaInfo));
        if (videoProfileCreateVideoProfileFromMediaInfo.getVideoState() != 4 && isMultitaskingState()) {
            sendSessionModifyResponse(new VideoProfile(4));
        } else {
            this.mVideoCallProvider.receiveSessionModifyRequest(videoProfileCreateVideoProfileFromMediaInfo);
        }
    }

    public void receiveSessionModifyResponse(int i, MediaInfo mediaInfo) {
        int i2;
        VideoProfile videoProfileCreateVideoProfileFromMediaInfo = mediaInfo != null ? ImsCallMediaUtils.createVideoProfileFromMediaInfo(mediaInfo) : null;
        VideoProfile videoProfileCloneVideoProfile = ImsCallMediaUtils.cloneVideoProfile(getProposalProfile());
        int i3 = 2;
        if (getSessionModificationType() != 1 || isCallTypeChanged(videoProfileCloneVideoProfile, videoProfileCreateVideoProfileFromMediaInfo) || i >= 0) {
            i2 = 1;
        } else {
            log("SessionModification :: Call type is not changed");
            i2 = 2;
        }
        if (i < 0 && videoProfileCloneVideoProfile != null && videoProfileCreateVideoProfileFromMediaInfo != null && videoProfileCloneVideoProfile.getVideoState() != videoProfileCreateVideoProfileFromMediaInfo.getVideoState()) {
            i2 = 5;
        }
        clearSessionModificationInfo();
        finalizeSessionModification();
        if (i < 0) {
            i3 = i2;
        } else if (i == 203) {
            i3 = 4;
        } else if (i == 101) {
            i3 = 3;
        } else if (i == 511) {
            i3 = 5;
        }
        logi("SessionModification-Response(RECV) :: errorCode=" + i + ", status=" + i3 + ", request=" + ImsCallMediaUtils.toString(videoProfileCloneVideoProfile) + ", response=" + ImsCallMediaUtils.toString(videoProfileCreateVideoProfileFromMediaInfo));
        if (videoProfileCreateVideoProfileFromMediaInfo != null) {
            boolean zIsPaused = VideoProfile.isPaused(videoProfileCreateVideoProfileFromMediaInfo.getVideoState());
            if (zIsPaused) {
                setMultitaskingState(1);
                return;
            } else if (!zIsPaused && isMultitaskingState()) {
                setMultitaskingState(0);
                return;
            }
        }
        this.mVideoCallProvider.receiveSessionModifyResponse(i3, videoProfileCloneVideoProfile, videoProfileCreateVideoProfileFromMediaInfo);
    }

    public void setStateAndType(int i, int i2) {
        this.mUpdateState = i;
        this.mModificationType = i2;
    }

    public boolean isClearedSessionModificationInfo() {
        return this.mProposalProfile == null && this.mProposalMediaProfile == null && this.mModificationType == 0;
    }

    private void sendSessionModifyRejectCompleted() {
        logi("SessionModification-RejectCompleted");
        this.mVideoCallProvider.receiveSessionModifyResponse(1, (VideoProfile) null, new VideoProfile(0));
    }

    private void clearSessionModificationInfo() {
        setProposalProfile(null);
        setSessionModificationType(0);
        setProposedStreamMediaProfile(null);
    }

    private ImsStreamMediaProfile createProposalMedia(VideoProfile videoProfile, boolean z) {
        ImsCallProfile callProfile = getCallProfile();
        if (callProfile == null) {
            return new ImsStreamMediaProfile(0, -1, 0, -1, 0);
        }
        ImsStreamMediaProfile mediaProfile = callProfile.getMediaProfile();
        ImsStreamMediaProfile proposedStreamMediaProfile = getProposedStreamMediaProfile();
        int audioQuality = mediaProfile.getAudioQuality();
        int videoQuality = mediaProfile.getVideoQuality();
        int audioDirection = mediaProfile.getAudioDirection();
        mediaProfile.getVideoDirection();
        if (!z && proposedStreamMediaProfile != null) {
            if (mediaProfile.getAudioQuality() != proposedStreamMediaProfile.getAudioQuality()) {
                log("MediaProfile :: audioQuality - " + mediaProfile.getAudioQuality() + " >> " + proposedStreamMediaProfile.getAudioQuality());
                audioQuality = proposedStreamMediaProfile.getAudioQuality();
            }
            if (mediaProfile.getVideoQuality() != proposedStreamMediaProfile.getVideoQuality()) {
                log("MediaProfile :: videoQuality - " + mediaProfile.getVideoQuality() + " >> " + proposedStreamMediaProfile.getVideoQuality());
                videoQuality = proposedStreamMediaProfile.getVideoQuality();
            }
            if (audioDirection != proposedStreamMediaProfile.getAudioDirection()) {
                audioDirection = proposedStreamMediaProfile.getAudioDirection();
            }
        }
        int i = audioQuality;
        int i2 = audioDirection;
        int directionFromVideoProfileForMediaInfo = ImsCallMediaUtils.getDirectionFromVideoProfileForMediaInfo(videoProfile.getVideoState());
        int directionFromMediaInfoForMediaProfile = -1;
        if (directionFromVideoProfileForMediaInfo == -1) {
            videoQuality = 0;
        } else {
            directionFromMediaInfoForMediaProfile = ImsCallMediaUtils.getDirectionFromMediaInfoForMediaProfile(directionFromVideoProfileForMediaInfo);
            if (videoQuality == 0) {
                videoQuality = 16;
            }
        }
        return new ImsStreamMediaProfile(i, i2, videoQuality, directionFromMediaInfoForMediaProfile, mediaProfile.getRttMode());
    }

    private ImsCallProfile getCallProfile() {
        try {
            return this.mCallSession.getCallProfile();
        } catch (Throwable th) {
            loge("CallProfile Exception:" + th.toString(), th);
            return null;
        }
    }

    private void acceptSessionModification(int i, ImsStreamMediaProfile imsStreamMediaProfile) {
        try {
            int state = this.mCallSession.getState();
            this.mCallSession.accept(i, imsStreamMediaProfile);
            if (state != 4) {
                setUpdateState(3);
            } else {
                log("acceptSessionModification :: ignored...");
            }
        } catch (Throwable th) {
            loge("acceptSessionModification Exception:" + th.toString(), th);
        }
    }

    private void rejectSessionModification(int i) {
        try {
            int state = this.mCallSession.getState();
            this.mCallSession.reject(i);
            if (state != 4) {
                setUpdateState(3);
            } else {
                log("rejectSessionModification :: ignored...");
            }
        } catch (Throwable th) {
            loge("rejectSessionModification Exception:" + th.toString(), th);
        }
    }

    private void setProposedStreamMediaProfile(ImsStreamMediaProfile imsStreamMediaProfile) {
        this.mProposalMediaProfile = imsStreamMediaProfile;
    }

    private void setUpdateState(int i) {
        int i2 = this.mUpdateState;
        if (i2 == 0 && i == 3) {
            log("ImsVideoCallSession :: FINALIZING on IDLE - Ignored");
            return;
        }
        if (i2 != i) {
            logi("ImsVideoCallSession :: " + updateStateToString(this.mUpdateState) + " >> " + updateStateToString(i));
            this.mUpdateState = i;
        }
    }

    private VideoProfile getProposalProfile() {
        return this.mProposalProfile;
    }

    private void setProposalProfile(VideoProfile videoProfile) {
        this.mProposalProfile = videoProfile;
    }

    private void setSessionModificationType(int i) {
        if (this.mModificationType != i) {
            log("ImsVideoCallSession(mod-type) :: " + modificationTypeToString(this.mModificationType) + " >> " + modificationTypeToString(i));
            this.mModificationType = i;
        }
    }

    private int getVideoState() {
        return isCameraOn() ? 3 : 2;
    }

    private static boolean isCallTypeChanged(VideoProfile videoProfile, VideoProfile videoProfile2) {
        if (videoProfile == null || videoProfile2 == null) {
            return false;
        }
        return !ImsCallUtils.isCallTypeChanged(ImsCallProfile.getCallTypeFromVideoState(videoProfile.getVideoState()), ImsCallProfile.getCallTypeFromVideoState(videoProfile2.getVideoState()));
    }

    private boolean isVideoDirectionMatched(int i) {
        ImsStreamMediaProfile streamMediaProfile = getStreamMediaProfile();
        return streamMediaProfile != null && streamMediaProfile.getVideoDirection() == i;
    }

    private static String modificationTypeToString(int i) {
        if (i == 0) {
            return "NONE";
        }
        if (i == 1) {
            return "CALL_TYPE";
        }
        if (i == 2) {
            return "VIDEO_PROFILE";
        }
        return "UNKNOWN";
    }

    private static String updateStateToString(int i) {
        if (i == 0) {
            return "IDLE";
        }
        if (i == 1) {
            return "SENT";
        }
        if (i == 2) {
            return "RECEIVED";
        }
        if (i == 3) {
            return "FINALIZING";
        }
        return "UNKNOWN";
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    private void loge(String str, Throwable th) {
        ImsLog.e("[ISIL] " + str, th);
    }
}
