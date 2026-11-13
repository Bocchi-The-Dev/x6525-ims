package com.spreadtrum.ims.vt;

import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PersistableBundle;
import android.os.PowerManager;
import android.os.SystemClock;
import android.telecom.VideoProfile;
import android.telephony.CarrierConfigManager;
import android.telephony.ims.ImsCallProfile;
import android.text.TextUtils;
import android.util.Log;
import android.view.Surface;
import com.android.ims.ImsManager;
import com.spreadtrum.ims.CarrierConfigStrings;
import com.spreadtrum.ims.ImsCallSessionImpl;
import com.spreadtrum.ims.ImsDriverCall;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.ImsService;
import com.spreadtrum.ims.ImsUtils;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsVideoCallProvider extends android.telephony.ims.ImsVideoCallProvider {
    private static final int EVENT_SRVCC_STATE_CHANGED = 100;
    private static final int EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT = 500;
    private static final int EVENT_VOLTE_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT = 101;
    private static final long MO_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT_MSEC = 30000;
    private static final long MT_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT_MSEC = 10000;
    private static final String TAG = ImsVideoCallProvider.class.getSimpleName();
    private ImsRadioInterface mCi;
    private Context mContext;
    private ImsCallSessionImpl mImsCallSessionImpl;
    private boolean mIsGoogleDialer;
    public boolean mIsOrigionVideo;
    private boolean mIsSupportTxRxVideo;
    private boolean mIsVideo;
    public boolean mIsVoiceRingTone;
    public VideoProfile mLocalRequestProfile;
    private VideoProfile mRemoteRequestProfile;
    private VTHandler mVTHandler;
    private AlertDialog mVolteMediaDegradeDialog;
    private AlertDialog mVolteMediaUpdateDialog;
    private ImsCallProfile mNegotiatedCallProfile = new ImsCallProfile();
    private boolean mIsInScreenShare = false;
    private boolean mIsInARCall = false;
    private VTManagerProxy mVTManagerProxy = VTManagerProxy.getInstance();
    private Handler mHandler = this.mVTManagerProxy.mHandler;
    private ImsCallSessionImplListner mImsCallSessionImplListner = new ImsCallSessionImplListner();

    private class VTHandler extends Handler {
        VTHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ImsVideoCallProvider.this.log("handleMessage msg = " + msg.what);
            switch (msg.what) {
                case 100:
                    AsyncResult ar = (AsyncResult) msg.obj;
                    if (ar.exception == null) {
                        ImsVideoCallProvider.this.handleSrvccStateChanged((int[]) ar.result);
                    } else {
                        ImsVideoCallProvider.this.log("Srvcc exception: " + ar.exception);
                    }
                    break;
                case 101:
                    ImsVideoCallProvider.this.log("handle message EVENT_VOLTE_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT");
                    ImsVideoCallProvider.this.handleNotifyLocalRequestMediaChangedTimeOut();
                    break;
                case ImsVideoCallProvider.EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT /* 500 */:
                    ImsVideoCallProvider.this.log("handle message EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT");
                    ImsVideoCallProvider.this.handleNotifyRemoteRequestMediaChangedTimeOut();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyRemoteRequestMediaChangedTimeOut() {
        if (this.mImsCallSessionImpl != null && this.mImsCallSessionImpl.mImsDriverCall != null) {
            Message callIdMess = this.mVTHandler.obtainMessage();
            int videoCallMediaDirection = this.mImsCallSessionImpl.mImsDriverCall.getVideoCallMediaDirection();
            ImsDriverCall imsDriverCall = this.mImsCallSessionImpl.mImsDriverCall;
            if (videoCallMediaDirection != 1000) {
                callIdMess.arg1 = videoCallMediaDirection;
            }
            if (this.mCi != null && !TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
                this.mCi.responseVolteCallMediaChange(false, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), callIdMess);
            }
            showCapabilityChangeToast();
            if (this.mRemoteRequestProfile != null) {
                receiveSessionModifyResponse(3, null, null);
                this.mRemoteRequestProfile = null;
            }
            onVTConnectionDisconnected(this.mImsCallSessionImpl);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyLocalRequestMediaChangedTimeOut() {
        if (this.mImsCallSessionImpl != null && this.mImsCallSessionImpl.mImsCallProfile != null) {
            if (this.mCi != null && this.mImsCallSessionImpl.mImsCallProfile.mCallType != 4 && !TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
                this.mCi.callMediaChangeRequestTimeOut(Integer.parseInt(this.mImsCallSessionImpl.getCallId()), null);
                this.mVTManagerProxy.notifyImsEventListener(200, 201);
            }
            if (this.mLocalRequestProfile != null) {
                receiveSessionModifyResponse(4, this.mLocalRequestProfile, getResponseVideoProfile(this.mImsCallSessionImpl.mImsCallProfile));
                showRequestStateToast();
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 1;
                this.mLocalRequestProfile = null;
            }
        }
        onVTConnectionDisconnected(this.mImsCallSessionImpl);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSrvccStateChanged(int[] ret) {
        log("handleSrvccStateChanged");
        if (ret != null && ret.length != 0) {
            int state = ret[0];
            log("handleSrvccStateChanged..state:" + state + "   mIsVideo=" + this.mIsVideo + "   mContext:" + this.mContext);
            switch (state) {
                case 1:
                    if (this.mIsVideo) {
                        if (this.mLocalRequestProfile != null && this.mImsCallSessionImpl != null) {
                            receiveSessionModifyResponse(3, null, null);
                            this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 1;
                            this.mLocalRequestProfile = null;
                        }
                        this.mCi.unregisterForSrvccStateChanged(this.mVTHandler);
                        onVTConnectionDisconnected(this.mImsCallSessionImpl);
                        if (!this.mIsVoiceRingTone) {
                            showCapabilityChangeToast();
                        }
                    }
                    break;
            }
        }
    }

    public ImsVideoCallProvider(ImsCallSessionImpl imsCallSessionImpl, ImsRadioInterface ci, Context context) {
        this.mIsVoiceRingTone = false;
        this.mIsOrigionVideo = false;
        this.mIsGoogleDialer = false;
        this.mVTHandler = new VTHandler(context.getMainLooper());
        this.mImsCallSessionImpl = imsCallSessionImpl;
        this.mContext = context;
        this.mCi = ci;
        this.mImsCallSessionImpl.addListener(this.mImsCallSessionImplListner);
        if (imsCallSessionImpl.mImsCallProfile != null) {
            if (isVideoCall(this.mImsCallSessionImpl.mImsCallProfile.mCallType)) {
                onVTConnectionEstablished(this.mImsCallSessionImpl);
                log("ImsVideoCallProvider mIsOrigionVideo = true");
                this.mIsOrigionVideo = true;
                this.mIsVoiceRingTone = false;
            }
            updateNegotiatedCallProfileInfor();
        }
        this.mCi.registerForSrvccStateChanged(this.mVTHandler, 100, null);
        this.mIsSupportTxRxVideo = this.mImsCallSessionImpl.mIsSupportTxRxVideo;
        this.mIsGoogleDialer = ImsUtils.isGoogleDialer(this.mContext);
    }

    public void onVTConnectionEstablished(ImsCallSessionImpl mImsCallSessionImpl) {
        this.mIsVideo = true;
        this.mHandler.obtainMessage(VTManagerProxy.EVENT_ON_VT_ESTABLISH, mImsCallSessionImpl).sendToTarget();
    }

    public void onVTConnectionDisconnected(ImsCallSessionImpl mImsCallSessionImpl) {
        this.mIsVideo = false;
        this.mHandler.obtainMessage(VTManagerProxy.EVENT_ON_VT_DISCONNECT, mImsCallSessionImpl).sendToTarget();
    }

    public void onSetCamera(String cameraId) {
        this.mHandler.obtainMessage(200, cameraId).sendToTarget();
    }

    public void onSetPreviewSurface(Surface surface) {
        this.mHandler.obtainMessage(201, surface).sendToTarget();
    }

    public void onSetDisplaySurface(Surface surface) {
        this.mHandler.obtainMessage(202, surface).sendToTarget();
    }

    public void onSetDeviceOrientation(int rotation) {
        this.mHandler.obtainMessage(204, Integer.valueOf(rotation)).sendToTarget();
    }

    public void onSetZoom(float value) {
    }

    public void onSendSessionModifyRequest(VideoProfile fromProfile, VideoProfile toProfile) {
        if (isInvalidSessionModifyRequest(fromProfile, toProfile)) {
            log("onSendSessionModifyRequest videoProfile or mImsCallSessionImpl is worng, return");
            receiveSessionModifyResponse(3, fromProfile, toProfile);
            return;
        }
        log("onSendSessionModifyRequest from " + fromProfile + " to " + toProfile);
        int mediaRequest = getModifyRequestWithVideoProfile(fromProfile, toProfile);
        if (mediaRequest != 0) {
            if (!this.mIsSupportTxRxVideo && (mediaRequest == 10 || mediaRequest == 5)) {
                if (mediaRequest == 5) {
                    receiveSessionModifyResponse(1, null, null);
                }
                this.mImsCallSessionImpl.updateVideoTxRxState(!VideoProfile.isTransmissionEnabled(toProfile.getVideoState()), true ^ VideoProfile.isReceptionEnabled(toProfile.getVideoState()));
                return;
            }
            this.mLocalRequestProfile = toProfile;
            if (!TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
                this.mCi.requestVolteCallMediaChange(mediaRequest, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), null);
            }
            if ((VideoProfile.isAudioOnly(fromProfile.getVideoState()) && VideoProfile.isVideo(toProfile.getVideoState())) || (VideoProfile.isVideo(fromProfile.getVideoState()) && VideoProfile.isBidirectional(toProfile.getVideoState()))) {
                onVTConnectionEstablished(this.mImsCallSessionImpl);
                Message msg = new Message();
                msg.what = 101;
                this.mVTHandler.removeMessages(101);
                this.mVTHandler.sendMessageDelayed(msg, MO_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT_MSEC);
            }
        }
    }

    private boolean isInvalidSessionModifyRequest(VideoProfile fromProfile, VideoProfile toProfile) {
        return fromProfile == null || toProfile == null || fromProfile.getVideoState() == toProfile.getVideoState() || this.mImsCallSessionImpl == null || this.mImsCallSessionImpl.mImsCallProfile == null || toProfile.getVideoState() == ImsCallProfile.getVideoStateFromImsCallProfile(this.mImsCallSessionImpl.mImsCallProfile);
    }

    private int getModifyRequestWithVideoProfile(VideoProfile fromProfile, VideoProfile toProfile) {
        int mediaRequest = 0;
        if (VideoProfile.isAudioOnly(fromProfile.getVideoState()) && VideoProfile.isVideo(toProfile.getVideoState())) {
            if (VideoProfile.isBidirectional(toProfile.getVideoState())) {
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 4;
                mediaRequest = 1;
            } else if (VideoProfile.isTransmissionEnabled(toProfile.getVideoState())) {
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 5;
                mediaRequest = 2;
            } else if (VideoProfile.isReceptionEnabled(toProfile.getVideoState())) {
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 6;
                mediaRequest = 3;
            }
        } else if (VideoProfile.isVideo(fromProfile.getVideoState()) && VideoProfile.isBidirectional(toProfile.getVideoState())) {
            this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 4;
            if (VideoProfile.isTransmissionEnabled(fromProfile.getVideoState())) {
                mediaRequest = 4;
            } else if (VideoProfile.isReceptionEnabled(fromProfile.getVideoState())) {
                mediaRequest = 5;
            }
        } else if (VideoProfile.isVideo(fromProfile.getVideoState()) && VideoProfile.isAudioOnly(toProfile.getVideoState())) {
            this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 1;
            if (VideoProfile.isBidirectional(fromProfile.getVideoState())) {
                mediaRequest = 6;
            } else if (VideoProfile.isTransmissionEnabled(fromProfile.getVideoState())) {
                mediaRequest = 7;
            } else if (VideoProfile.isReceptionEnabled(fromProfile.getVideoState())) {
                mediaRequest = 8;
            }
        } else if (VideoProfile.isBidirectional(fromProfile.getVideoState()) && VideoProfile.isVideo(toProfile.getVideoState())) {
            if (VideoProfile.isTransmissionEnabled(toProfile.getVideoState())) {
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 5;
                mediaRequest = 9;
            } else if (VideoProfile.isReceptionEnabled(toProfile.getVideoState())) {
                this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 6;
                mediaRequest = 10;
            }
        }
        log("getModifyRequestWithVideoProfile, mediaRequest = " + mediaRequest);
        return mediaRequest;
    }

    public void onSendSessionModifyResponse(VideoProfile responseProfile) {
        if (this.mImsCallSessionImpl == null || this.mImsCallSessionImpl.mImsDriverCall == null) {
            log("mImsCallSessionImpl or mImsDriverCall is null, return");
            return;
        }
        log("onSendSessionModifyResponse->responseProfile:" + responseProfile + " callId:" + this.mImsCallSessionImpl.getCallId());
        this.mVTHandler.removeMessages(EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT);
        Message callIdMess = this.mVTHandler.obtainMessage();
        int videoCallMediaDirection = this.mImsCallSessionImpl.mImsDriverCall.getVideoCallMediaDirection();
        if (videoCallMediaDirection != 1000) {
            callIdMess.arg1 = videoCallMediaDirection;
        }
        boolean isAccept = shouldAcceptOfResponseProfile(responseProfile);
        int reponseVideoState = 0;
        if (isAccept) {
            reponseVideoState = responseProfile.getVideoState();
            callIdMess.arg1 = getVideoCallMediaDirection(reponseVideoState);
        }
        if (!TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
            this.mCi.responseVolteCallMediaChange(isAccept, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), callIdMess);
        }
        if (!isAccept) {
            receiveSessionModifyResponse(3, null, null);
        } else if (!this.mIsSupportTxRxVideo) {
            this.mImsCallSessionImpl.updateVideoTxRxState(!VideoProfile.isTransmissionEnabled(reponseVideoState), !VideoProfile.isReceptionEnabled(reponseVideoState));
        }
        this.mRemoteRequestProfile = null;
    }

    private int getVideoCallMediaDirection(int videoState) {
        log("getVideoCallMediaDirection..state: " + videoState);
        switch (videoState) {
            case 1:
                return 1002;
            case 2:
                return 1003;
            case 3:
                return 1001;
            default:
                return 1000;
        }
    }

    private boolean shouldAcceptOfResponseProfile(VideoProfile responseProfile) {
        if (this.mRemoteRequestProfile == null || responseProfile == null || this.mImsCallSessionImpl == null) {
            log("shouldAcceptOfResponseProfile mRemoteRequestProfile or responseProfile is null, return false");
            return false;
        }
        int remoteVideoState = this.mRemoteRequestProfile.getVideoState();
        int reponseVideoState = responseProfile.getVideoState();
        int videoState = ImsCallProfile.getVideoStateFromImsCallProfile(this.mImsCallSessionImpl.mImsCallProfile);
        boolean isResponseTxEnabled = VideoProfile.isTransmissionEnabled(reponseVideoState);
        boolean isResponseRxEnabled = VideoProfile.isReceptionEnabled(reponseVideoState);
        log("shouldAcceptOfResponseProfile remoteVideoState = " + remoteVideoState + " reponseVideoState = " + reponseVideoState + " videoState = " + videoState);
        if (reponseVideoState != remoteVideoState) {
            if (VideoProfile.isBidirectional(remoteVideoState) && !VideoProfile.isVideo(videoState)) {
                if (!isResponseTxEnabled && isResponseRxEnabled) {
                    return true;
                }
                if (isResponseTxEnabled && !isResponseRxEnabled) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    public void onRequestCameraCapabilities() {
    }

    public void onRequestCallDataUsage() {
    }

    public void onSetPauseImage(Uri uri) {
        this.mHandler.obtainMessage(203, uri).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String string) {
        Log.i(TAG, string);
    }

    class ImsCallSessionImplListner implements ImsCallSessionImpl.Listener {
        ImsCallSessionImplListner() {
        }

        @Override // com.spreadtrum.ims.ImsCallSessionImpl.Listener
        public void onDisconnected(ImsCallSessionImpl session) {
            ImsVideoCallProvider.this.log("onDisconnected->session=" + session);
            if ((ImsVideoCallProvider.this.mLocalRequestProfile != null || ImsVideoCallProvider.this.mRemoteRequestProfile != null) && ImsVideoCallProvider.this.mImsCallSessionImpl != null) {
                ImsVideoCallProvider.this.receiveSessionModifyResponse(3, null, null);
                ImsVideoCallProvider.this.mLocalRequestProfile = null;
                ImsVideoCallProvider.this.mRemoteRequestProfile = null;
            }
            ImsVideoCallProvider.this.onVTConnectionDisconnected(session);
            ImsVideoCallProvider.this.mImsCallSessionImpl.removeListener(ImsVideoCallProvider.this.mImsCallSessionImplListner);
            if (ImsVideoCallProvider.this.mVTHandler.hasMessages(101)) {
                ImsVideoCallProvider.this.mVTHandler.removeMessages(101);
            }
        }

        @Override // com.spreadtrum.ims.ImsCallSessionImpl.Listener
        public void onUpdate(ImsCallSessionImpl session) {
            if (ImsVideoCallProvider.this.mImsCallSessionImpl != session) {
                ImsVideoCallProvider.this.log("onUpdate->session is not match.");
                return;
            }
            ImsVideoCallProvider.this.updateNegotiatedCallProfile(session);
            ImsVideoCallProvider.this.handleClearLocalCallProfile(session);
            ImsVideoCallProvider.this.handleVolteCallMediaChange(session);
        }
    }

    public void updateNegotiatedCallProfile(ImsCallSessionImpl session) {
        if (session == null) {
            log("updateNegotiatedCallProfile, session is null!");
            return;
        }
        ImsCallProfile imsCallProfile = session.getCallProfile();
        if (imsCallProfile == null) {
            log("updateNegotiatedCallProfile, imsCallProfile is null!");
            return;
        }
        log("updateNegotiatedCallProfile->mCallType=" + imsCallProfile.mCallType + " session state = " + session.getState() + "mIsVoiceRingTone =" + this.mIsVoiceRingTone + " mIsVideo = " + this.mIsVideo);
        if (isVideoCall(imsCallProfile.mCallType) && session.mImsDriverCall != null && session.mImsDriverCall.state != ImsDriverCall.State.HOLDING) {
            onVTConnectionEstablished(session);
            if (session.getState() == 2 && !this.mIsOrigionVideo && !session.mImsDriverCall.isMT) {
                log("updateNegotiatedCallProfile->set mIsVoiceRingTone = true");
                this.mIsVoiceRingTone = true;
            }
            notifySessionModifyResponse(session, imsCallProfile);
        } else if (!isVideoCall(imsCallProfile.mCallType) && session.mImsDriverCall != null && this.mIsVideo) {
            boolean isRequestUpgradefromDriverCall = session.mImsDriverCall.isRequestUpgrade();
            boolean isRequestVideofromLocal = (this.mLocalRequestProfile == null || !VideoProfile.isVideo(this.mLocalRequestProfile.getVideoState()) || session.mImsDriverCall.isReuestReject()) ? false : true;
            if (session.mImsDriverCall.state != ImsDriverCall.State.HOLDING && ((isRequestUpgradefromDriverCall || isRequestVideofromLocal) && (!isRequestUpgradefromDriverCall || !isRequestVideofromLocal))) {
                log("updateNegotiatedCallProfile, it is upgrading and return, not degrade to audio");
                return;
            }
            if (!this.mIsVoiceRingTone && !session.getConferenceDriverCallUpdated()) {
                showCapabilityChangeToast();
            }
            notifySessionModifyResponse(session, imsCallProfile);
            onVTConnectionDisconnected(session);
        }
        if (session.getState() == 4 && this.mIsVoiceRingTone) {
            log("updateNegotiatedCallProfile->set mIsVoiceRingTone false");
            this.mIsVoiceRingTone = false;
        }
        if (session.getConferenceDriverCallUpdated()) {
            session.updateConferenceDriverCallChange(false);
        }
        updateNegotiatedCallProfileInfor();
    }

    private void notifySessionModifyResponse(ImsCallSessionImpl session, ImsCallProfile imsCallProfile) {
        if (this.mLocalRequestProfile != null) {
            VideoProfile responseProfile = getResponseVideoProfile(imsCallProfile);
            log("notifySessionModifyResponse, mLocalRequestProfile = " + this.mLocalRequestProfile + ", responseProfile = " + responseProfile);
            if (this.mImsCallSessionImpl.getLocalRequestProfile().mCallType == imsCallProfile.mCallType || session.mImsDriverCall.isReuestAccept()) {
                receiveSessionModifyResponse(1, this.mLocalRequestProfile, responseProfile);
            } else if (session.mImsDriverCall.isReuestReject()) {
                receiveSessionModifyResponse(5, this.mLocalRequestProfile, responseProfile);
            } else if (session.mImsDriverCall.isPresentationInvalid() || session.mImsDriverCall.isRequestUpgrade()) {
                receiveSessionModifyResponse(2, this.mLocalRequestProfile, responseProfile);
            }
            showRequestStateToast();
        }
    }

    private VideoProfile getResponseVideoProfile(ImsCallProfile imsCallProfile) {
        if (imsCallProfile != null) {
            int videoState = ImsCallProfile.getVideoStateFromImsCallProfile(imsCallProfile);
            return new VideoProfile(videoState);
        }
        return null;
    }

    private void updateNegotiatedCallProfileInfor() {
        if (this.mImsCallSessionImpl == null || this.mImsCallSessionImpl.mImsCallProfile == null) {
            return;
        }
        if (this.mNegotiatedCallProfile.mCallType != this.mImsCallSessionImpl.mImsCallProfile.mCallType) {
            this.mNegotiatedCallProfile.mCallType = this.mImsCallSessionImpl.mImsCallProfile.mCallType;
        }
        if (this.mNegotiatedCallProfile.mMediaProfile.mAudioQuality != this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mAudioQuality) {
            this.mNegotiatedCallProfile.mMediaProfile.mAudioQuality = this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mAudioQuality;
        }
        if (this.mNegotiatedCallProfile.mMediaProfile.mAudioDirection != this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mAudioDirection) {
            this.mNegotiatedCallProfile.mMediaProfile.mAudioDirection = this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mAudioDirection;
        }
        if (this.mNegotiatedCallProfile.mMediaProfile.mVideoQuality != this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mVideoQuality) {
            this.mNegotiatedCallProfile.mMediaProfile.mVideoQuality = this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mVideoQuality;
        }
        if (this.mNegotiatedCallProfile.mMediaProfile.mVideoDirection != this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mVideoDirection) {
            this.mNegotiatedCallProfile.mMediaProfile.mVideoDirection = this.mImsCallSessionImpl.mImsCallProfile.mMediaProfile.mVideoDirection;
        }
    }

    public void handleClearLocalCallProfile(ImsCallSessionImpl session) {
        log("handleClearLocalCallProfile mImsCallSessionImpl.getLocalRequestProfile():" + this.mImsCallSessionImpl.getLocalRequestProfile() + " mImsCallSessionImpl.mImsCallProfile:" + this.mImsCallSessionImpl.mImsCallProfile);
        if ((session != null && session.mImsDriverCall != null && (session.mImsDriverCall.isReuestReject() || session.mImsDriverCall.isReuestAccept() || session.mImsDriverCall.isRequestUpgrade() || session.mImsDriverCall.isRequestDowngradeToVoice() || session.mImsDriverCall.state == ImsDriverCall.State.HOLDING)) || this.mImsCallSessionImpl.getLocalRequestProfile().mCallType == this.mImsCallSessionImpl.mImsCallProfile.mCallType) {
            this.mImsCallSessionImpl.getLocalRequestProfile().mCallType = 1;
            log("handleClearLocalCallProfile->should set mLocalRequestProfile null");
            this.mLocalRequestProfile = null;
            if (this.mVTHandler != null && this.mVTHandler.hasMessages(101)) {
                log("handleClearLocalCallProfile remove EVENT_VOLTE_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT");
                this.mVTHandler.removeMessages(101);
            }
        }
    }

    public void handleVolteCallMediaChange(ImsCallSessionImpl session) {
        log("handleVolteCallMediaChange->session=" + session);
        if (session == null || session.mImsDriverCall == null || !session.mImsDriverCall.isRequestUpgrade() || isVoiceToVideo(session)) {
            return;
        }
        Message callIdMess = this.mVTHandler.obtainMessage();
        int videoCallMediaDirection = session.mImsDriverCall.getVideoCallMediaDirection();
        ImsDriverCall imsDriverCall = session.mImsDriverCall;
        if (videoCallMediaDirection != 1000) {
            callIdMess.arg1 = videoCallMediaDirection;
        }
        ImsManager imsManager = ImsManager.getInstance(this.mContext, this.mImsCallSessionImpl.getServiceId() - 1);
        if ((!imsManager.isVtEnabledByUser() || !imsManager.isVtEnabledByPlatform() || this.mImsCallSessionImpl.mImsServiceCallTracker.getCurrentUserId() != 0 || this.mImsCallSessionImpl.getIsInLocalConference() || this.mImsCallSessionImpl.mInLocalCallForward || this.mImsCallSessionImpl.mImsServiceCallTracker.hasRingingCall()) && !TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
            log("handleVolteCallMediaChange reject");
            this.mCi.responseVolteCallMediaChange(false, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), callIdMess);
            return;
        }
        if (rejectMediaChange(this.mImsCallSessionImpl) && !TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId())) {
            log("handleVolteCallMediaChange-is cmcc project, has one active adn one hold call reject MediaChange");
            this.mCi.responseVolteCallMediaChange(false, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), callIdMess);
            return;
        }
        if (isAutoAcceptMediaChange(videoCallMediaDirection)) {
            this.mCi.responseVolteCallMediaChange(true, Integer.parseInt(this.mImsCallSessionImpl.getCallId()), callIdMess);
            return;
        }
        sendRemoteRequestMediaChangedTimeout();
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager != null && !powerManager.isScreenOn()) {
            powerManager.wakeUp(SystemClock.uptimeMillis(), "android.phone:WAKEUP");
        }
        if (makeRemoteRequestProfile(callIdMess)) {
            onVTConnectionEstablished(this.mImsCallSessionImpl);
            receiveSessionModifyRequest(this.mRemoteRequestProfile);
        }
    }

    public void changeCameraCapabilities(VideoProfile.CameraCapabilities CameraCapabilities) {
        super.changeCameraCapabilities(CameraCapabilities);
    }

    public void receiveSessionModifyResponse(int status, VideoProfile requestedProfile, VideoProfile responseProfile) {
        super.receiveSessionModifyResponse(status, requestedProfile, responseProfile);
    }

    private boolean isVoiceToVideo(ImsCallSessionImpl session) {
        if (session.getCallProfile() != null && session.getCallProfile().mCallType == 1) {
            return this.mIsVideo;
        }
        return false;
    }

    private void sendRemoteRequestMediaChangedTimeout() {
        Message msg = new Message();
        msg.what = EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT;
        this.mVTHandler.removeMessages(EVENT_VOLTE_CALL_REMOTE_REQUEST_MEDIA_CHANGED_TIMEOUT);
        this.mVTHandler.sendMessageDelayed(msg, getMeidaChangeTimeout());
    }

    private boolean makeRemoteRequestProfile(Message callIdMess) {
        if (callIdMess == null) {
            return false;
        }
        if (callIdMess.arg1 == 1001) {
            this.mRemoteRequestProfile = new VideoProfile(3);
        } else if (callIdMess.arg1 == 1002) {
            this.mRemoteRequestProfile = new VideoProfile(1);
        } else if (callIdMess.arg1 == 1003) {
            this.mRemoteRequestProfile = new VideoProfile(2);
        } else {
            log("makeRemoteRequestProfile->callIdMess.arg1 = " + callIdMess.arg1);
            return false;
        }
        return true;
    }

    public void showRequestStateToast() {
        if (this.mImsCallSessionImpl.mImsDriverCall != null && this.mImsCallSessionImpl.mImsDriverCall.isReuestAccept()) {
            this.mVTManagerProxy.notifyImsEventListener(200, 202);
        } else if (this.mImsCallSessionImpl.mImsDriverCall != null && this.mImsCallSessionImpl.mImsDriverCall.isReuestReject()) {
            this.mVTManagerProxy.notifyImsEventListener(200, 203);
        }
    }

    public boolean isVideoCall(int calltype) {
        return calltype == 4 || calltype == 6 || calltype == 5;
    }

    public void showCapabilityChangeToast() {
        PersistableBundle b;
        boolean showToast = true;
        int subId = -1;
        if (this.mImsCallSessionImpl != null) {
            subId = ImsService.getSubIdByServiceId(this.mImsCallSessionImpl.getServiceId());
        }
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
            showToast = b.getBoolean(CarrierConfigStrings.KEY_SHOW_IMS_CAPABILITY_CHANGE_TOAST);
            log("ImsVideoCallProvider_mShowCapabilityChangeToast :" + showToast);
        }
        if (this.mImsCallSessionImpl != null) {
            showToast = showToast && !this.mImsCallSessionImpl.mCancelVideoDowngradeToastForCVRSOrCVAT;
        }
        if (showToast) {
            this.mVTManagerProxy.notifyImsEventListener(200, 204);
        }
    }

    public long getMeidaChangeTimeout() {
        PersistableBundle b;
        if (this.mImsCallSessionImpl != null) {
            int subId = ImsService.getSubIdByServiceId(this.mImsCallSessionImpl.getServiceId());
            CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
            if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null && CarrierConfigManager.isConfigForIdentifiedCarrier(b)) {
                return b.getLong(CarrierConfigStrings.KEY_MT_REQUEST_MEDIA_CHANGE_TIMER);
            }
            return MT_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT_MSEC;
        }
        return MT_CALL_REQUEST_MEDIA_CHANGED_TIMEOUT_MSEC;
    }

    public boolean rejectMediaChange(ImsCallSessionImpl session) {
        if (session != null && session.mMultiVideoCallDisabled && session.mImsServiceCallTracker.isHasBackgroundCallAndActiveCall()) {
            return true;
        }
        return false;
    }

    private boolean isAutoAcceptMediaChange(int videoCallMediaDirection) {
        return ((!this.mIsSupportTxRxVideo && isVideoCall(this.mImsCallSessionImpl.mImsCallProfile.mCallType) && videoCallMediaDirection == 1001) || ((!this.mIsGoogleDialer || this.mImsCallSessionImpl.mIsVideoAnnounce) && ((!isVideoCall(this.mImsCallSessionImpl.mImsCallProfile.mCallType) && videoCallMediaDirection == 1003) || (VideoProfile.isTransmissionEnabled(ImsCallProfile.getVideoStateFromCallType(this.mImsCallSessionImpl.mImsCallProfile.mCallType)) && videoCallMediaDirection == 1001)))) && !TextUtils.isEmpty(this.mImsCallSessionImpl.getCallId());
    }

    public void setIsInScreenShare(boolean isInScreenShare) {
        this.mIsInScreenShare = isInScreenShare;
    }

    public boolean getIsInScreenShare() {
        return this.mIsInScreenShare;
    }

    public void setIsInARCall(boolean isInARCall) {
        this.mIsInARCall = isInARCall;
    }

    public boolean getIsInARCall() {
        return this.mIsInARCall;
    }
}
