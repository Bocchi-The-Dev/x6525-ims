package com.android.imsstack.imsservice.mmtel;

import android.location.Location;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;
import android.telephony.CallQuality;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsCallSessionListener;
import android.telephony.ims.ImsConferenceState;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsStreamMediaProfile;
import android.telephony.ims.ImsVideoCallProvider;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import android.text.TextUtils;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.Usat$CallControlCommand;
import com.android.imsstack.core.agents.Usat$CallControlCommandResponse;
import com.android.imsstack.core.agents.Usat$CommandResponse;
import com.android.imsstack.core.agents.Usat$Listener;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.enabler.mtc.Call;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.CallInfo;
import com.android.imsstack.enabler.mtc.CallReasonInfo;
import com.android.imsstack.enabler.mtc.CallTracker;
import com.android.imsstack.enabler.mtc.ConferenceInfo;
import com.android.imsstack.enabler.mtc.ConferenceInfoHelper;
import com.android.imsstack.enabler.mtc.IServiceStateTracker;
import com.android.imsstack.enabler.mtc.IncomingMtcCall;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.MtcCallInfo;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.enabler.mtc.MtcConference;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.enabler.mtc.SuppServiceUtils;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.enabler.mtc.reg.MtcServiceState;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy;
import com.android.imsstack.imsservice.mmtel.base.TtyModeTracker;
import com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy;
import com.android.imsstack.imsservice.mmtel.videocall.ImsVideoCallProviderFactory;
import com.android.imsstack.imsservice.mmtel.videocall.base.ImsVideoCallProviderBase;
import com.android.imsstack.test.ImsTestMode;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class ImsCallSessionImpl extends ImsCallSessionImplBase {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final CallTracker mCT;
    private ImsReasonInfo mCacheCallEndReason;
    private MtcCall mCall;
    private final ICallContext mCallContext;
    private final CallDetails mCallDetails;
    private Map mCallFeatureCache;
    private final String mCallId;
    private ImsCallProfile mCallProfile;
    private ImsCallSessionCallback mCallback;
    private final MtcConferenceListenerProxy mConferenceListenerProxy;
    private ConferenceProxy mConferenceProxy;
    private final EmergencyCallFailureListener mEmergencyCallFailureListener;
    protected ImsReasonInfo mImmediateCallEndReason;
    protected boolean mIsEctConfirmationRequired;
    private final MtcCallListenerProxy mListenerProxy;
    private ImsCallProfile mLocalCallProfile;
    private LocationBasedCall mLocationBasedCall;
    private MoPendingCall mMoPendingCall;
    private ImsReasonInfo mOperationFailReason;
    private ImsCallProfile mProposedCallProfile;
    private ImsCallProfile mRemoteCallProfile;
    private MtcServiceStateListener mServiceStateListener;
    private int mState;
    private int mTerminationReason;
    protected ImsCallSessionImpl mTransferRequestedSession;
    private String mTransferTargetNumber;
    protected ImsCallSessionImpl mTransferTargetSession;
    private TtyModeListenerProxy mTtyModeListener;
    private UsatBasedCall mUsatBasedCall;
    private final ImsVideoCallProviderBase mVideoCallProvider;
    private final ImsVideoCallSession mVideoCallSession;

    enum FinalCallEndCallback {
        START_FAILED,
        TERMINATED
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getReasonCodeForUsatMediaType(int i, int i2) {
        if (i == 0 && i2 == 1) {
            return 247;
        }
        return (i == 1 && i2 == 0) ? 248 : 0;
    }

    public void deflect(String str) {
    }

    public void setMute(boolean z) {
    }

    public void stopDtmf() {
    }

    public ImsCallSessionImpl(ICallContext iCallContext, CallTracker callTracker, MtcCall mtcCall, String str, ImsCallProfile imsCallProfile, boolean z) {
        this(iCallContext, callTracker, mtcCall, str, imsCallProfile, z, new ImsCallSessionCallback(), null);
    }

    public ImsCallSessionImpl(ICallContext iCallContext, CallTracker callTracker, MtcCall mtcCall, String str, ImsCallProfile imsCallProfile, boolean z, ImsCallSessionCallback imsCallSessionCallback, ImsVideoCallSession imsVideoCallSession) {
        MtcCallListenerProxy mtcCallListenerProxy = new MtcCallListenerProxy();
        this.mListenerProxy = mtcCallListenerProxy;
        EmergencyCallFailureListener emergencyCallFailureListener = new EmergencyCallFailureListener();
        this.mEmergencyCallFailureListener = emergencyCallFailureListener;
        MtcConferenceListenerProxy mtcConferenceListenerProxy = new MtcConferenceListenerProxy();
        this.mConferenceListenerProxy = mtcConferenceListenerProxy;
        CallDetails callDetails = new CallDetails();
        this.mCallDetails = callDetails;
        this.mState = 0;
        this.mLocalCallProfile = null;
        this.mRemoteCallProfile = null;
        this.mCallProfile = null;
        this.mProposedCallProfile = new ImsCallProfile();
        this.mImmediateCallEndReason = null;
        this.mOperationFailReason = null;
        this.mTerminationReason = 0;
        this.mConferenceProxy = null;
        this.mMoPendingCall = null;
        this.mTtyModeListener = null;
        this.mServiceStateListener = null;
        this.mLocationBasedCall = null;
        this.mUsatBasedCall = null;
        this.mTransferTargetNumber = null;
        this.mIsEctConfirmationRequired = false;
        this.mTransferRequestedSession = null;
        this.mTransferTargetSession = null;
        this.mCallFeatureCache = new HashMap();
        this.mCacheCallEndReason = null;
        this.mCallContext = iCallContext;
        this.mCT = callTracker;
        this.mCall = mtcCall;
        this.mCallId = createCallId(str);
        this.mCallback = imsCallSessionCallback;
        initCallProfile(imsCallProfile);
        if (mtcCall != null) {
            mtcCall.setListener(mtcCallListenerProxy);
            MtcCall.setListener(mtcCall, mtcConferenceListenerProxy);
            mtcCall.setEmergencyCallFailureListener(emergencyCallFailureListener);
        }
        imsVideoCallSession = imsVideoCallSession == null ? new ImsVideoCallSession(iCallContext, this, z) : imsVideoCallSession;
        this.mVideoCallSession = imsVideoCallSession;
        this.mVideoCallProvider = ImsVideoCallProviderFactory.createVideoCallProvider(imsVideoCallSession, mtcCall != null ? mtcCall.getMediaSession() : null);
        if (z) {
            callDetails.set(1);
            if (this.mCallProfile.getServiceType() != 1) {
                this.mMoPendingCall = new MoPendingCall(this.mCallProfile.getServiceType());
            }
        }
        clearProposedCallProfile();
        TtyModeTracker ttyModeTracker = iCallContext.getTtyModeTracker();
        if (ttyModeTracker != null) {
            TtyModeListenerProxy ttyModeListenerProxy = new TtyModeListenerProxy();
            this.mTtyModeListener = ttyModeListenerProxy;
            ttyModeTracker.addListener(ttyModeListenerProxy);
        }
    }

    MtcCall.Listener getMtcCallListenerProxy() {
        return this.mListenerProxy;
    }

    public void close() {
        ImsGarbageCalls imsGarbageCalls = ImsGarbageCalls.getInstance();
        clearConferenceProxy();
        clearPendingCall();
        clearLocationBasedCall();
        clearUsatBasedCall();
        logi("close");
        if (this.mCall != null) {
            if (this.mCallDetails.is(8) && isImplicitTerminatedCondition()) {
                logi("Close is pending");
                this.mCall.detach();
                this.mCallDetails.set(32);
                clearSpecificFeatures();
                imsGarbageCalls.add(this.mCallContext.getSlotId(), this);
                this.mCT.updateCallState(this, 9, null);
                return;
            }
            if (this.mCallDetails.is(4096)) {
                logi("Don't close MtcCall before audio session closed");
                this.mCallDetails.set(32);
                return;
            }
            int state = getState();
            if (!this.mCallDetails.is(1) && state < 4) {
                this.mCall.reject(0);
            } else if (state < 2) {
                SystemClock.sleep(10L);
                int state2 = getState();
                if (state2 > 1 && state2 < 7) {
                    this.mCall.terminate(0);
                }
            } else if (state < 7) {
                this.mCall.terminate(0);
            }
            if (isMultiparty()) {
                removeCallConnectionId();
            } else if (!this.mCallDetails.is(2)) {
                ImsCallConnectionIds.remove(this.mCallContext.getSlotId(), getCallConnectionId());
            }
            this.mCall.setListener(null);
            this.mCall.setEmergencyCallFailureListener(null);
            this.mCall.close();
            this.mCall = null;
        }
        setState(8);
        this.mConferenceListenerProxy.closeSession();
        this.mVideoCallProvider.close();
        clearSpecificFeatures();
        if (imsGarbageCalls.contains(this)) {
            imsGarbageCalls.remove(this);
        } else {
            this.mCT.updateCallState(this, 9, null);
        }
        log("close callId=" + getCallId() + " host=" + isMultiparty() + " participant=" + this.mCallDetails.is(2));
        this.mCallback.setListener(null);
    }

    public String getCallId() {
        return this.mCallId;
    }

    public ImsCallProfile getCallProfile() {
        return this.mCallProfile;
    }

    public ImsCallProfile getLocalCallProfile() {
        return this.mLocalCallProfile;
    }

    public ImsCallProfile getRemoteCallProfile() {
        return this.mRemoteCallProfile;
    }

    public String getProperty(String str) {
        if (str == null || this.mCall == null) {
            return null;
        }
        if (Call.isCallExtraBoolean(str)) {
            return String.valueOf(this.mCall.getCallExtraBoolean(str, false));
        }
        boolean zIsCallExtraInt = Call.isCallExtraInt(str);
        MtcCall mtcCall = this.mCall;
        if (zIsCallExtraInt) {
            return String.valueOf(mtcCall.getCallExtraInt(str, -1));
        }
        return mtcCall.getCallExtra(str, null);
    }

    public int getState() {
        return this.mState;
    }

    public boolean isInCall() {
        MtcCall mtcCall = this.mCall;
        if (mtcCall != null) {
            return mtcCall.isInCall();
        }
        return false;
    }

    public void setListener(ImsCallSessionListener imsCallSessionListener) {
        log("setListener : " + imsCallSessionListener);
        this.mCallback.setListener(imsCallSessionListener);
        if (imsCallSessionListener == null || this.mCallDetails.is(1) || getState() != 2) {
            return;
        }
        notifySuppServiceForForwardedCall(false);
    }

    public void start(String str, ImsCallProfile imsCallProfile) {
        int i;
        int i2 = 2;
        boolean z = false;
        if (this.mCall == null) {
            if (this.mCallProfile.getCallExtraBoolean("e_call", false) || this.mCallProfile.getServiceType() == 2) {
                i = 146;
            } else {
                i = 131;
                i2 = 0;
            }
            loge("start :: No native session - code=" + i + ", extraCode=" + i2);
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(i, i2, "No native session"));
            return;
        }
        MtcApp mtcApp = ((ImsCallApp) this.mCallContext.getApp()).getCallManager().getMtcApp();
        if (!this.mCall.isEmergencyCall() && mtcApp.isOutgoingCallBarringActivated(ImsCallUtils.getCallTypeFromProfile(imsCallProfile.getCallType(), imsCallProfile.getMediaProfile().isRttCall()), str)) {
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(240));
            return;
        }
        this.mCallDetails.set(1073741824);
        if (this.mCall.isEmergencyCall()) {
            mtcApp.openEmergencyService(this.mCall, ImsCallUtils.maybeUpdateEmergencyRouting(this.mCallContext, ImsCallUtils.getEmergencyRoutingFromCallProfile(imsCallProfile), str, mtcApp.getMtcEmergencyServiceManager().getNetworkCountryIso()));
        }
        if (this.mCallProfile.getCallExtraBoolean("e_call", false)) {
            z = true;
            imsCallProfile.setCallExtraBoolean("e_call", true);
        }
        if (this.mCallProfile.getServiceType() != 2 && !z && isUsatBasedCallRequired()) {
            UsatBasedCall usatBasedCall = new UsatBasedCall();
            this.mUsatBasedCall = usatBasedCall;
            usatBasedCall.start(str);
            log("USAT based call is started");
            return;
        }
        if (startMoPendingCall(str, imsCallProfile)) {
            return;
        }
        ICallLocationPolicy callLocationPolicy = this.mCallContext.getCallLocationPolicy();
        if (callLocationPolicy != null && callLocationPolicy.isLocationRequired(str, imsCallProfile)) {
            LocationBasedCall locationBasedCall = new LocationBasedCall();
            this.mLocationBasedCall = locationBasedCall;
            locationBasedCall.start(str);
            log("Location based call :: waits for the location updates");
            return;
        }
        startInternal(str, imsCallProfile);
    }

    public void startConference(String[] strArr, ImsCallProfile imsCallProfile) {
        if (this.mCall == null) {
            loge("startConference :: No native session");
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(131, "No native session"));
            return;
        }
        this.mCallDetails.set(1073741824);
        this.mCall.startConference(ImsCallUtils.getCallTypeFromProfile(imsCallProfile.getCallType(), imsCallProfile.getMediaProfile().isRttCall()), MtcCallUtils.createUsersInfo(strArr), ImsCallMediaUtils.createMediaInfoFromMediaProfile(imsCallProfile.getMediaProfile()), ImsCallUtils.createSuppInfoFromCallProfile(this.mCallContext, imsCallProfile, null, ""));
        setState(2);
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(this.mCall.getCallId());
        if (conferenceInfo == null || strArr == null) {
            return;
        }
        for (String str : strArr) {
            conferenceInfo.addUserForInterimStatus(0, str, "pending", 0, 0);
        }
        if (strArr.length > 0) {
            notifyCallSessionConferenceStateUpdated();
        }
    }

    public void accept(int i, ImsStreamMediaProfile imsStreamMediaProfile) {
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile;
        int state = getState();
        if (state != 2 && state != 5) {
            loge("accept :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            return;
        }
        if (ImsCallMediaUtils.isDefaultMediaProfile(imsStreamMediaProfile)) {
            int mediaCapabilities = this.mCallContext.getMediaCapabilities(i, 1);
            int mediaCapabilities2 = this.mCallContext.getMediaCapabilities(i, 2);
            log("accept :: audioCaps=" + mediaCapabilities + ", videoCaps=" + mediaCapabilities2 + ", mediaProfile" + this.mCallProfile.getMediaProfile());
            if (state == 5) {
                mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoForCallAccept(this.mProposedCallProfile, i, mediaCapabilities, mediaCapabilities2);
            } else {
                mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoForCallAccept(this.mCallProfile, i, mediaCapabilities, mediaCapabilities2);
            }
        } else {
            mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(imsStreamMediaProfile);
        }
        boolean zIsRttCall = imsStreamMediaProfile != null ? imsStreamMediaProfile.isRttCall() : false;
        setRttGttInfo(mediaInfoCreateMediaInfoFromMediaProfile, zIsRttCall);
        this.mCall.accept(ImsCallUtils.getCallTypeFromProfile(i, zIsRttCall), mediaInfoCreateMediaInfoFromMediaProfile);
        setState(4);
        clearProposedCallProfile();
    }

    public void reject(int i) {
        int state = getState();
        if (state == 4) {
            logi("reject >> terminate");
            try {
                terminate(i);
                return;
            } catch (Throwable th) {
                loge("reject :: " + th.toString());
                return;
            }
        }
        if (state != 2 && state != 5) {
            loge("reject :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            if (this.mImmediateCallEndReason != null) {
                log("Call end reason :: " + this.mImmediateCallEndReason);
                notifyCallEnd(this.mImmediateCallEndReason);
                return;
            }
            if (state != 8 || this.mCallDetails.is(Integer.MIN_VALUE)) {
                return;
            }
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(501, "Call disconnected by user"));
            return;
        }
        MtcCall mtcCall = this.mCall;
        if (state == 5) {
            mtcCall.reject(511);
            setState(4);
        } else {
            mtcCall.reject(ImsCallUtils.getRejectCallReasonInfoCodeFromImsReasonInfo(i));
            setState(8);
        }
        clearProposedCallProfile();
    }

    public void transfer(String str, boolean z) {
        log("Blind/Assured CallTransfer :: callId=" + getCallId());
        if (this.mCallDetails.is(128)) {
            log("ECT is already in progress.");
            return;
        }
        this.mIsEctConfirmationRequired = z;
        this.mTransferTargetNumber = str;
        this.mTransferRequestedSession = this;
        if (this.mCall.isOnHold()) {
            this.mCall.transfer(this.mTransferTargetNumber);
        } else if (!this.mCallDetails.is(16777216)) {
            MtcCall mtcCall = this.mCall;
            mtcCall.hold(MtcCallUtils.createHoldMedia(mtcCall.getCallInfo(), this.mCall.getMediaInfo(), isCallFeatureSupported(2), isCallFeatureSupported(3)));
        }
        this.mCallDetails.set(128);
    }

    public void transfer(ImsCallSessionImplBase imsCallSessionImplBase) {
        log("Consultative CallTransfer :: callId=" + getCallId());
        ImsCallSessionImpl activeSession = ((ImsCallApp) this.mCallContext.getApp()).getCallManager().getActiveSession();
        if (this != activeSession) {
            this.mTransferTargetSession = activeSession;
            this.mIsEctConfirmationRequired = true;
            activeSession.doConsultativeTransfer(this);
        }
    }

    private void doConsultativeTransfer(ImsCallSessionImpl imsCallSessionImpl) {
        if (this.mCallDetails.is(128)) {
            log("ECT is already in progress.");
            return;
        }
        log("Consultative CallTransfer :: callId=" + getCallId());
        this.mTransferRequestedSession = imsCallSessionImpl;
        if (this.mCall.isOnHold()) {
            this.mTransferRequestedSession.mCall.transfer(null);
        } else if (!this.mCallDetails.is(16777216)) {
            MtcCall mtcCall = this.mCall;
            mtcCall.hold(MtcCallUtils.createHoldMedia(mtcCall.getCallInfo(), this.mCall.getMediaInfo(), isCallFeatureSupported(2), isCallFeatureSupported(3)));
        }
        this.mCallDetails.set(128);
    }

    public void terminate(int i) {
        MoPendingCall moPendingCall;
        LocationBasedCall locationBasedCall;
        UsatBasedCall usatBasedCall;
        int state = getState();
        if (state == 7) {
            return;
        }
        setTerminationReason(i);
        if (state == 8) {
            if (this.mCallDetails.is(Integer.MIN_VALUE)) {
                return;
            }
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(501, "Call disconnected by user"));
        } else {
            if (state < 2 && (((moPendingCall = this.mMoPendingCall) != null && !moPendingCall.isStartDone()) || (((locationBasedCall = this.mLocationBasedCall) != null && !locationBasedCall.isStartDone()) || ((usatBasedCall = this.mUsatBasedCall) != null && !usatBasedCall.isStartDone())))) {
                this.mListenerProxy.onCallStartFailed(this.mCall, new CallReasonInfo(501, 0, ""));
                return;
            }
            clearConferenceProxy();
            this.mCall.terminate(ImsCallUtils.getTerminateCallReasonInfoCodeFromImsReasonInfo(i));
            if (getState() != 8) {
                setState(7);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:30:0x008c  */
    public void hold(ImsStreamMediaProfile imsStreamMediaProfile) {
        int i;
        int state = getState();
        int audioDirection = imsStreamMediaProfile.getAudioDirection();
        int videoDirection = imsStreamMediaProfile.getVideoDirection();
        if (state == 7 || state == 8) {
            loge("hold :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            notifyCallHoldOrResumeFailed(148, true);
            if (state != 8 || this.mCallDetails.is(Integer.MIN_VALUE)) {
                return;
            }
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(501));
            return;
        }
        if (state == 5) {
            loge("hold :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            notifyCallHoldOrResumeFailed(131, true);
            return;
        }
        int i2 = (isCallFeatureSupported(1) || this.mCall.isOnHeld()) ? 0 : audioDirection;
        if (ImsCallUtils.isVideoCall(this.mCallProfile.getCallType())) {
            if (!this.mCall.isOnHeld()) {
                if (isCallFeatureSupported(2)) {
                    log("Video direction :: INACTIVE");
                } else if (this.mCall.is1WayVideo() || this.mCall.is1WayVideoByRemoteEnd()) {
                    log("Video direction :: INACTIVE by 1 way video");
                } else {
                    i = videoDirection;
                }
            }
            i = 0;
        } else {
            i = videoDirection;
        }
        this.mCallDetails.set(16777216);
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(new ImsStreamMediaProfile(imsStreamMediaProfile.getAudioQuality(), i2, imsStreamMediaProfile.getVideoQuality(), i, imsStreamMediaProfile.getRttMode()));
        setRttGttInfo(mediaInfoCreateMediaInfoFromMediaProfile, this.mCallProfile.getMediaProfile().isRttCall());
        setState(5);
        this.mCall.hold(mediaInfoCreateMediaInfoFromMediaProfile);
    }

    /* JADX WARN: Code duplicated, block: B:39:0x0093  */
    public void resume(ImsStreamMediaProfile imsStreamMediaProfile) {
        int i;
        int state = getState();
        int audioDirection = imsStreamMediaProfile.getAudioDirection();
        int videoDirection = imsStreamMediaProfile.getVideoDirection();
        if (state == 7 || state == 8) {
            loge("resume :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            notifyCallHoldOrResumeFailed(148, false);
            if (state != 8 || this.mCallDetails.is(Integer.MIN_VALUE)) {
                return;
            }
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(501));
            return;
        }
        int i2 = this.mCall.isOnHeld() ? 1 : audioDirection;
        if (!ImsCallUtils.isVideoCall(this.mCallProfile.getCallType())) {
            i = videoDirection;
        } else if (this.mCall.isOnHeld()) {
            i = isCallFeatureSupported(2) ? 0 : 1;
        } else {
            ImsVideoCallSession imsVideoCallSession = this.mVideoCallSession;
            if (imsVideoCallSession == null) {
                i = videoDirection;
            } else {
                if (!imsVideoCallSession.isCameraOn() && imsStreamMediaProfile.getVideoDirection() == 3) {
                    log("Video direction :: RECEIVE by cam off");
                } else if (isCallFeatureSupported(5) && this.mVideoCallSession.isCameraOn() && this.mCall.is1WayVideo()) {
                    log("Video direction :: SEND by 1 way video");
                    i = 2;
                } else if (isCallFeatureSupported(6) && this.mVideoCallSession.isCameraOn() && this.mCall.is1WayVideoByRemoteEnd()) {
                    log("Video direction :: RECEIVE by 1 way video by remote end");
                } else {
                    i = videoDirection;
                }
            }
        }
        this.mCallDetails.set(33554432);
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(new ImsStreamMediaProfile(imsStreamMediaProfile.getAudioQuality(), i2, imsStreamMediaProfile.getVideoQuality(), i, imsStreamMediaProfile.getRttMode()));
        setRttGttInfo(mediaInfoCreateMediaInfoFromMediaProfile, this.mCallProfile.getMediaProfile().isRttCall());
        setState(5);
        this.mCall.resume(mediaInfoCreateMediaInfoFromMediaProfile);
    }

    public void merge() {
        if (isConferenceTransitionInProgress()) {
            loge("merge :: Illegal state - merge in progress; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(getState()));
            return;
        }
        int state = getState();
        if (state == 5 || state == 6) {
            loge("merge :: Illegal state - callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(state));
            notifyCallSessionMergeFailed(ImsCallUtils.createImsReasonInfo(102));
            return;
        }
        if (ImsConferenceHelper.getInstance().merge(this.mCallContext)) {
            return;
        }
        notifyCallSessionMergeFailed(ImsCallUtils.createImsReasonInfo(103));
    }

    public void update(int i, ImsStreamMediaProfile imsStreamMediaProfile) {
        if (this.mVideoCallSession.isClearedSessionModificationInfo()) {
            ImsStreamMediaProfile mediaProfile = this.mCallProfile.getMediaProfile();
            ImsCallProfile imsCallProfileCreateCallProfile = ImsCallUtils.createCallProfile(this.mCallProfile.getServiceType(), ImsCallMediaUtils.getVideoCallType(imsStreamMediaProfile), mediaProfile.getAudioQuality(), mediaProfile.getAudioDirection(), mediaProfile.getVideoQuality(), mediaProfile.getVideoDirection(), mediaProfile.getRttMode());
            setCallInfo(imsCallProfileCreateCallProfile);
            this.mCallback.invokeUpdated(this, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallProfileCreateCallProfile));
            return;
        }
        updateInternal(i, imsStreamMediaProfile);
    }

    public void extendToConference(String[] strArr) {
        MtcConference conference;
        if (strArr == null || strArr.length == 0) {
            return;
        }
        if (ImsConferenceHelper.getInstance().extendToConference(this.mCallContext, (String[]) Arrays.copyOf(strArr, strArr.length)) || (conference = MtcCall.getConference(this.mCall)) == null) {
            return;
        }
        this.mConferenceListenerProxy.onCallConferenceExtendFailed(conference, new CallReasonInfo(0, 0, ""));
    }

    public void inviteParticipants(String[] strArr) {
        log("inviteParticipants :: participants=" + ImsLog.hiddenString(strArr));
        if (strArr == null || strArr.length == 0) {
            this.mCallback.invokeInviteParticipantsRequestFailed(this, ImsCallUtils.createImsReasonInfo(101));
            return;
        }
        UsersInfo usersInfoCreateUsersInfoForInvitation = createUsersInfoForInvitation(strArr);
        MtcCall mtcCall = this.mCall;
        if (usersInfoCreateUsersInfoForInvitation == null) {
            MtcCall.inviteParticipants(mtcCall, MtcCallUtils.createUsersInfo(strArr));
        } else {
            MtcCall.inviteParticipants(mtcCall, usersInfoCreateUsersInfoForInvitation);
            notifyCallSessionConferenceStateUpdated();
        }
    }

    public void removeParticipants(String[] strArr) {
        log("removeParticipants :: participants=" + ImsLog.hiddenString(strArr));
        if (strArr == null || strArr.length == 0) {
            this.mCallback.invokeRemoveParticipantsRequestFailed(this, ImsCallUtils.createImsReasonInfo(101));
            return;
        }
        int i = 0;
        if (strArr.length == 1 && strArr[0].startsWith("callId:")) {
            if (this.mCall.getCallExtraBoolean("conference_event", false)) {
                try {
                    i = Integer.parseInt(strArr[0].substring(7));
                } catch (NumberFormatException unused) {
                    log("Invalid callId=" + strArr[0]);
                }
            }
            if (i <= 0) {
                this.mCallback.invokeRemoveParticipantsRequestFailed(this, ImsCallUtils.createImsReasonInfo(101));
                return;
            }
        }
        UsersInfo usersInfoCreateUsersInfoForDrop = createUsersInfoForDrop(strArr, i);
        if (usersInfoCreateUsersInfoForDrop == null) {
            return;
        }
        MtcCall.removeParticipants(this.mCall, usersInfoCreateUsersInfoForDrop);
        notifyCallSessionConferenceStateUpdated();
    }

    public void sendDtmf(char c, Message message) {
        Messenger messenger;
        if (ImsCallMediaUtils.isDtmfEvent(c)) {
            this.mCall.sendDtmf(c);
        } else {
            loge("sendDtmf :: not supported - dtmf=" + c);
        }
        if (message == null || (messenger = message.replyTo) == null) {
            return;
        }
        try {
            messenger.send(message);
        } catch (RemoteException e) {
            loge("sendDtmf :: reply error - " + e.toString());
        }
    }

    public void startDtmf(char c) {
        sendDtmf(c, null);
    }

    public void sendUssd(String str) {
        this.mCall.sendUssd(str);
    }

    public ImsVideoCallProvider getImsVideoCallProvider() {
        return this.mVideoCallProvider;
    }

    public boolean isMultiparty() {
        ImsCallProfile imsCallProfile = this.mCallProfile;
        if (imsCallProfile != null) {
            return imsCallProfile.getCallExtraBoolean("android.telephony.ims.extra.CONFERENCE");
        }
        return false;
    }

    public void sendRttModifyRequest(ImsCallProfile imsCallProfile) {
        if (imsCallProfile == null) {
            this.mCallback.invokeRttModifyResponseReceived(this, 3);
            return;
        }
        if (getState() != 4) {
            loge("sendRttModifyRequest :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(getState()));
            this.mCallback.invokeRttModifyResponseReceived(this, 2);
            return;
        }
        boolean zIsRttCall = imsCallProfile.getMediaProfile().isRttCall();
        if (zIsRttCall == this.mCallProfile.getMediaProfile().isRttCall()) {
            log("sendRttModifyRequest :: No need to modify RTT (already in mode)");
            this.mCallback.invokeRttModifyResponseReceived(this, 1);
            return;
        }
        CallDetails callDetails = this.mCallDetails;
        if (zIsRttCall) {
            callDetails.set(268435456);
        } else {
            callDetails.set(536870912);
        }
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(this.mCallProfile.getMediaProfile());
        setRttInfo(mediaInfoCreateMediaInfoFromMediaProfile, zIsRttCall);
        setState(5);
        this.mCall.update(ImsCallUtils.getCallTypeFromProfile(this.mCallProfile.getCallType(), zIsRttCall), mediaInfoCreateMediaInfoFromMediaProfile);
    }

    public void sendRttModifyResponse(boolean z) {
        if (getState() != 5) {
            loge("sendRttModifyResponse :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(getState()));
            return;
        }
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(this.mProposedCallProfile.getMediaProfile());
        setRttInfo(mediaInfoCreateMediaInfoFromMediaProfile, z);
        this.mCall.accept(ImsCallUtils.getCallTypeFromProfile(this.mCallProfile.getCallType(), z), mediaInfoCreateMediaInfoFromMediaProfile);
        setState(4);
        clearProposedCallProfile();
    }

    public void sendRttMessage(String str) {
        if (this.mCall == null) {
            loge("sendRttMessage :: session is null");
        } else if (!this.mCallProfile.getMediaProfile().isRttCall()) {
            loge("sendRttMessage :: not RTT call. ignore");
        } else {
            this.mCall.sendRttMessage(str);
        }
    }

    public void sendRtpHeaderExtensions(Set set) {
        MtcCall mtcCall = this.mCall;
        if (mtcCall == null) {
            loge("sendRtpHeaderExtensions :: session is null");
        } else {
            mtcCall.sendRtpHeaderExtensions(set);
        }
    }

    public void callSessionNotifyAnbr(int i, int i2, int i3) {
        MtcCall mtcCall = this.mCall;
        if (mtcCall == null) {
            loge("callSessionNotifyAnbr :: session is null");
        } else {
            mtcCall.notifyAnbr(i, i2, i3);
        }
    }

    public int getPreciseState() {
        int i;
        int i2;
        if (!this.mCall.isOnHold() && this.mState == 4) {
            return 1;
        }
        int i3 = this.mState;
        if (i3 == 3) {
            return 4;
        }
        if (i3 == 8) {
            return 7;
        }
        if (i3 == 7) {
            return 8;
        }
        if (this.mCall.isOnHold() || (this.mCallDetails.is(16777216) && this.mState == 5)) {
            return 2;
        }
        if (this.mCall.isOnPreIncoming()) {
            return 9;
        }
        if (this.mCallDetails.is(1) && (i2 = this.mState) != -1 && i2 <= 2) {
            return 3;
        }
        if (this.mCT.getActiveCalls() <= 0 || this.mCallDetails.is(1) || this.mState != 0) {
            return (this.mCallDetails.is(1) || (i = this.mState) == -1 || i > 2) ? -1 : 5;
        }
        return 6;
    }

    public void onIncomingcallNotified(boolean z) {
        log("onIncomingcallNotified isHandled: " + z);
        if (z) {
            this.mCallDetails.set(1073741824);
            if (this.mImmediateCallEndReason != null) {
                log("Call end reason :: " + this.mImmediateCallEndReason);
                notifyCallEnd(this.mImmediateCallEndReason);
                return;
            }
            alertUser();
            return;
        }
        reject(131);
        closeInternal(this);
    }

    public int getCallConnectionId() {
        return this.mLocalCallProfile.getCallExtraInt("call_connection_id", 0);
    }

    public void setCallConnectionId(int i) {
        int callConnectionId = getCallConnectionId();
        if (callConnectionId != i) {
            logi("setCallConnectionId :: callId=" + getCallId() + ", callConnectionId: " + callConnectionId + " >> " + i);
            this.mLocalCallProfile.setCallExtraInt("call_connection_id", i);
        }
    }

    public MtcCall getMtcCall() {
        return this.mCall;
    }

    public boolean isConferenceTransitionInProgress() {
        return this.mConferenceProxy != null;
    }

    public void notifyCallTerminatedByServiceUnavailable() {
        if (getState() == 8) {
            return;
        }
        setTerminationReason(132);
        notifyCallEnd(ImsCallUtils.createImsReasonInfo(132, "Service unavailable; IMS is not registered"));
    }

    public void setConferenceProxy(ConferenceProxy conferenceProxy) {
        if (this.mConferenceProxy != null && conferenceProxy == null) {
            clearConferenceProxy();
        }
        this.mConferenceProxy = conferenceProxy;
        if (conferenceProxy != null) {
            conferenceProxy.addListener(this.mListenerProxy, this.mConferenceListenerProxy);
            MtcCall mtcCall = this.mCall;
            if ((mtcCall == null || !mtcCall.isConference()) && !(isFirstCallMergeInitiator() && this.mConferenceProxy.isConferenceForCallMerge())) {
                return;
            }
            this.mCallDetails.set(67108864);
        }
    }

    public void takeCall() {
        if (getState() == 0) {
            setState(2);
        } else {
            StringBuilder sb = new StringBuilder("takeCall :: state=");
            sb.append(getState());
            sb.append(", callEndReason=");
            Object obj = this.mImmediateCallEndReason;
            if (obj == null) {
                obj = "__null__";
            }
            sb.append(obj);
            log(sb.toString());
        }
        notifyCallEventForVideoCallSession(2);
    }

    public CallDetails getCallDetails() {
        return this.mCallDetails;
    }

    protected Handler getCallHandler() {
        return this.mCallContext.getCallHandler();
    }

    protected MtcCallListenerProxy getCallListenerProxy() {
        return this.mListenerProxy;
    }

    protected MtcCall.IEmergencyCallFailureListener getEmergencyCallFailureListener() {
        return this.mEmergencyCallFailureListener;
    }

    public boolean isCacheCallEndReasonPresent() {
        return this.mCacheCallEndReason != null;
    }

    protected boolean isCallFeatureSupported(int i) {
        if (this.mCallFeatureCache.containsKey(Integer.valueOf(i))) {
            return ((Boolean) this.mCallFeatureCache.get(Integer.valueOf(i))).booleanValue();
        }
        boolean featureSupportedStatus = getFeatureSupportedStatus(i);
        this.mCallFeatureCache.put(Integer.valueOf(i), Boolean.valueOf(featureSupportedStatus));
        return featureSupportedStatus;
    }

    private boolean getFeatureSupportedStatus(int i) {
        int slotId = this.mCallContext.getSlotId();
        switch (i) {
            case 0:
                return CallFeature.isTtySupported(slotId);
            case 1:
                return CallFeature.isCallHoldUsingInactive(slotId);
            case 2:
                return CallFeature.isVideoDirectionInactiveOnVideoCallHold(slotId);
            case 3:
                return CallFeature.isTextDirectionInactiveOnRttCallHold(slotId);
            case 4:
                return CallFeature.isIncomingResumeEventSupported(slotId);
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return CallFeature.isOneWayVideoCallByLocalEndSupported(slotId);
            case 6:
                return CallFeature.isOneWayVideoCallByRemoteEndSupported(slotId);
            case 7:
                return CallFeature.isNotifyConfStateWhenAnonymousUser(slotId);
            default:
                return false;
        }
    }

    private void alertUser() {
        int i;
        MtcCall mtcCall = this.mCall;
        if (mtcCall == null) {
            return;
        }
        if (mtcCall.isTerminatedByAutoRejectedCall()) {
            log("alertUser for Auto Rejected Call");
            String callExtra = this.mCallProfile.getCallExtra("android.telephony.ims.extra.CALL_DISCONNECT_CAUSE", (String) null);
            if (callExtra != null) {
                try {
                    i = Integer.parseInt(callExtra);
                } catch (NumberFormatException unused) {
                    loge("Call extra is invalid");
                    i = 0;
                }
            } else {
                i = 0;
            }
            setState(8);
            notifyCallEnd(ImsCallUtils.createImsReasonInfo(i));
            return;
        }
        this.mCall.alertUser();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearConferenceProxy() {
        ConferenceProxy conferenceProxy = this.mConferenceProxy;
        if (conferenceProxy != null) {
            conferenceProxy.removeListener(this.mListenerProxy, this.mConferenceListenerProxy);
            this.mConferenceProxy = null;
            if (this.mCall == null || !this.mCallDetails.is(4096)) {
                return;
            }
            this.mCall.setListener(this.mListenerProxy);
            MtcCall.setListener(this.mCall, this.mConferenceListenerProxy);
        }
    }

    private void clearSpecificFeatures() {
        if (this.mTtyModeListener != null) {
            TtyModeTracker ttyModeTracker = this.mCallContext.getTtyModeTracker();
            if (ttyModeTracker != null) {
                ttyModeTracker.removeListener(this.mTtyModeListener);
            }
            this.mTtyModeListener = null;
        }
    }

    private void clearLocationBasedCall() {
        LocationBasedCall locationBasedCall = this.mLocationBasedCall;
        if (locationBasedCall != null) {
            locationBasedCall.dispose();
            this.mLocationBasedCall = null;
        }
    }

    private void clearPendingCall() {
        MoPendingCall moPendingCall = this.mMoPendingCall;
        if (moPendingCall != null) {
            moPendingCall.dispose();
            this.mMoPendingCall = null;
        }
    }

    private void clearUsatBasedCall() {
        UsatBasedCall usatBasedCall = this.mUsatBasedCall;
        if (usatBasedCall != null) {
            usatBasedCall.dispose();
            this.mUsatBasedCall = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeInternal(final ImsCallSessionImpl imsCallSessionImpl) {
        if (DBG) {
            log("closeInternal :: session=" + imsCallSessionImpl);
        }
        postAndRunTask(new Runnable(this) { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ImsCallSessionImpl imsCallSessionImpl2 = imsCallSessionImpl;
                    if (imsCallSessionImpl2 != null) {
                        imsCallSessionImpl2.close();
                    }
                } catch (Throwable unused) {
                    ImsCallSessionImpl.loge("closeInternal");
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeMtcCall(final MtcCall mtcCall) {
        if (DBG) {
            log("closeMtcCall :: call=" + mtcCall);
        }
        postAndRunTask(new Runnable(this) { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MtcCall mtcCall2 = mtcCall;
                    if (mtcCall2 != null) {
                        mtcCall2.setListener(null);
                        mtcCall.close();
                    }
                } catch (Throwable unused) {
                    ImsCallSessionImpl.log("closeMtcCall");
                }
            }
        });
    }

    private String createCallId(String str) {
        return !TextUtils.isEmpty(str) ? str : String.valueOf(hashCode());
    }

    private ImsConferenceState createConferenceState(String str) {
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(str);
        if (conferenceInfo == null || !conferenceInfo.hasActiveUser()) {
            log("createConferenceState :: no active users");
            return null;
        }
        List users = conferenceInfo.getUsers();
        ImsConferenceState imsConferenceState = getImsConferenceState();
        for (int i = 0; i < users.size(); i++) {
            ConferenceInfo.User user = (ConferenceInfo.User) users.get(i);
            if (user.isReportable()) {
                String uuid = user.getUuid();
                imsConferenceState.mParticipants.put(uuid, ImsCallUtils.createConferenceParticipant(user.getId(), TextUtils.isEmpty(uuid) ? user.getEndpoint() : uuid, user.getDisplayText(), user.getStatus(), user.getSIPStatusCode(), user.getDisconnectedCause()));
                if (DBG) {
                    log("ConferenceState(add) :: " + user);
                }
            }
        }
        return imsConferenceState;
    }

    protected ImsConferenceState getImsConferenceState() {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInt(0);
            parcelObtain.setDataPosition(0);
            return (ImsConferenceState) ImsConferenceState.CREATOR.createFromParcel(parcelObtain);
        } finally {
            parcelObtain.recycle();
        }
    }

    private UsersInfo createUsersInfoForInvitation(String[] strArr) {
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(this.mCall.getCallId());
        if (conferenceInfo == null) {
            return null;
        }
        UsersInfo usersInfo = new UsersInfo();
        for (int i = 0; i < strArr.length; i++) {
            String str = strArr[i];
            ConferenceInfo.User userForEntity = conferenceInfo.getUserForEntity(str, str);
            if (userForEntity == null) {
                userForEntity = conferenceInfo.getUser(null, strArr[i]);
            }
            ConferenceInfo.User user = userForEntity;
            if (user != null) {
                MtcCallUtils.addUser(usersInfo, 0L, strArr[i]);
                String str2 = strArr[i];
                user.initForInterimEvent(str2, str2, str2, "", "pending");
                user.setSIPStatusCode(0);
            } else {
                log("User does not exist; participant=" + ImsLog.hiddenString(strArr[i]));
                MtcCallUtils.addUser(usersInfo, 0L, strArr[i]);
                conferenceInfo.addUserForInterimStatus(0, strArr[i], "pending", 0, 0);
            }
        }
        return usersInfo;
    }

    private UsersInfo createUsersInfoForDrop(String[] strArr, int i) {
        ConferenceInfo.User userForEntity;
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(this.mCall.getCallId());
        if (conferenceInfo == null) {
            return null;
        }
        int length = i > 0 ? 1 : strArr.length;
        UsersInfo usersInfo = new UsersInfo();
        for (int i2 = 0; i2 < length; i2++) {
            if (i > 0) {
                userForEntity = conferenceInfo.getUserForCallConnectionId(i);
            } else {
                String str = strArr[i2];
                userForEntity = conferenceInfo.getUserForEntity(str, str);
            }
            if (userForEntity == null) {
                userForEntity = conferenceInfo.getUser(null, strArr[i2]);
            }
            if (userForEntity != null) {
                long j = Long.parseLong(userForEntity.getCallId());
                String idForNative = userForEntity.getIdForNative();
                if (TextUtils.isEmpty(idForNative)) {
                    idForNative = userForEntity.getId();
                }
                if (userForEntity.isInterim()) {
                    MtcCallUtils.addUser(usersInfo, j, idForNative);
                } else {
                    ConferenceInfo.User user = userForEntity;
                    MtcCallUtils.addUser(usersInfo, j, idForNative, user.getUser(), user.getEndpoint());
                }
            } else {
                log("User does not exist; participant=" + ImsLog.hiddenString(strArr[i2]));
            }
        }
        return usersInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ImsCallSessionImpl createNewCallSession(MtcCall mtcCall, ImsCallProfile imsCallProfile) {
        return new ImsCallSessionImpl(this.mCallContext, this.mCT, mtcCall, this.mCT.createCallId(), imsCallProfile, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTerminationReason() {
        return this.mTerminationReason;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public MtcCall getMtcCall(long j) {
        return (MtcCall) (j == 0 ? null : this.mCallContext.getMtcCall(j));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCallProfile(ImsCallProfile imsCallProfile) {
        this.mLocalCallProfile = imsCallProfile;
        this.mCallProfile = ImsCallUtils.cloneCallProfile(imsCallProfile);
        this.mRemoteCallProfile = new ImsCallProfile(imsCallProfile.getServiceType(), imsCallProfile.getCallType());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isConferenceExtended(CallInfo callInfo) {
        return !isMultiparty() && MtcCallInfo.isConference(callInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isFirstCallMergeInitiator() {
        ConferenceProxy conferenceProxy;
        return this.mCall != null && (conferenceProxy = this.mConferenceProxy) != null && conferenceProxy.isInitialConferenceExtension() && this.mConferenceProxy.isConferenceExtensionRequestor(this.mCall);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isImplicitTerminatedCondition() {
        return this.mCallDetails.is(2) || this.mCallDetails.is(4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTerminationReasonPresent() {
        return this.mTerminationReason != 0;
    }

    private boolean isUsatBasedCallRequired() {
        UsatInterface usatInterface = this.mCallContext.getUsatInterface();
        if (usatInterface != null) {
            return usatInterface.isServiceAvailable(29);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallEventForVideoCallSession(int i) {
        this.mVideoCallSession.notifyCallEvent(i);
    }

    private void notifyCallHoldOrResumeFailed(int i, boolean z) {
        if (isTerminationReasonPresent() || this.mCall.isTerminated()) {
            i = 148;
        }
        ImsReasonInfo imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(i, z ? "Hold Failed" : "Resume Failed");
        ImsCallSessionCallback imsCallSessionCallback = this.mCallback;
        if (z) {
            imsCallSessionCallback.invokeHoldFailed(this, imsReasonInfoCreateImsReasonInfo);
        } else {
            imsCallSessionCallback.invokeResumeFailed(this, imsReasonInfoCreateImsReasonInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallSessionConferenceStateUpdated() {
        notifyCallSessionConferenceStateUpdated(this.mCall.getCallId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallSessionConferenceStateUpdated(String str) {
        if (str == null) {
            str = this.mCall.getCallId();
        }
        ImsConferenceState imsConferenceStateCreateConferenceState = createConferenceState(str);
        if (imsConferenceStateCreateConferenceState == null) {
            log("notifyCallSessionConferenceStateUpdated :: no active users");
            return;
        }
        this.mCallback.invokeConferenceStateUpdated(this, imsConferenceStateCreateConferenceState);
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(str);
        if (conferenceInfo != null) {
            conferenceInfo.notifyUserStatusIfChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallSessionMergeFailed(ImsReasonInfo imsReasonInfo) {
        if (this.mCallback.hasListener()) {
            this.mCallback.invokeMergeFailed(this, imsReasonInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallSessionMultipartyStateChanged(boolean z) {
        if (z) {
            this.mCallback.invokeMultipartyStateChanged(this, true);
            this.mCallback.invokeSuppServiceReceived(this, ImsSuppServiceUtils.MT.getMultipartyCall());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean notifyCallStartFailedIfAlreadyTerminated() {
        if (getState() != 8 || this.mImmediateCallEndReason == null || this.mCallDetails.is(Integer.MIN_VALUE)) {
            return false;
        }
        notifyCallEnd(this.mImmediateCallEndReason);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallEnd(ImsReasonInfo imsReasonInfo) {
        if (determineFinalCallEndCallback(imsReasonInfo) == FinalCallEndCallback.START_FAILED) {
            notifyCallStartFailed(imsReasonInfo);
        } else {
            notifyCallTerminated(imsReasonInfo);
        }
    }

    private FinalCallEndCallback determineFinalCallEndCallback(ImsReasonInfo imsReasonInfo) {
        if (this.mCallDetails.is(1) && (ImsCallUtils.isCsSilentRedialRequired(imsReasonInfo) || !this.mCallDetails.is(1024))) {
            return FinalCallEndCallback.START_FAILED;
        }
        return FinalCallEndCallback.TERMINATED;
    }

    private void notifyCallStartFailed(ImsReasonInfo imsReasonInfo) {
        if (this.mCallDetails.is(4096)) {
            this.mCacheCallEndReason = imsReasonInfo;
            return;
        }
        if (this.mCallDetails.is(Integer.MIN_VALUE)) {
            return;
        }
        this.mCallDetails.set(Integer.MIN_VALUE);
        if (isTerminationReasonPresent()) {
            imsReasonInfo = ImsCallUtils.createImsReasonInfo(getTerminationReason());
        }
        this.mCallback.invokeStartFailed(this, imsReasonInfo);
        closeInternal(this);
    }

    private void notifyCallTerminated(ImsReasonInfo imsReasonInfo) {
        if (this.mCallDetails.is(4096)) {
            this.mCacheCallEndReason = imsReasonInfo;
            return;
        }
        if (this.mCallDetails.is(Integer.MIN_VALUE)) {
            return;
        }
        setTerminationReason(imsReasonInfo.getCode());
        this.mCallDetails.set(Integer.MIN_VALUE);
        if (imsReasonInfo.getCode() == 144) {
            return;
        }
        if (isTerminationReasonPresent()) {
            imsReasonInfo = ImsCallUtils.createImsReasonInfo(getTerminationReason());
        }
        this.mCallback.invokeTerminated(this, imsReasonInfo);
    }

    protected void closeSessionWithDelay(final ImsCallSessionImpl imsCallSessionImpl, long j) {
        if (imsCallSessionImpl != null || this.mCallDetails.is(32)) {
            logi("closeSessionWithDelay ::" + j);
            if (j <= 0) {
                imsCallSessionImpl.close();
                this.mCallDetails.clear(32);
            } else {
                getCallHandler().postDelayed(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$closeSessionWithDelay$0(imsCallSessionImpl);
                    }
                }, j);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$closeSessionWithDelay$0(ImsCallSessionImpl imsCallSessionImpl) {
        if (imsCallSessionImpl.getMtcCall() != null) {
            imsCallSessionImpl.close();
            this.mCallDetails.clear(32);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySuppServiceForForwardedCall(final boolean z) {
        MtcCall mtcCall = this.mCall;
        if (mtcCall == null) {
            return;
        }
        final String callExtra = mtcCall.getCallExtra("cdiv_history", null);
        if (TextUtils.isEmpty(callExtra)) {
            return;
        }
        final int callExtraInt = this.mCall.getCallExtraInt("cdiv_cause", 0);
        logi("Forwarded call :: number=" + ImsLog.hiddenString(callExtra) + ", cause=" + callExtraInt);
        getCallHandler().postDelayed(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    boolean z2 = z;
                    ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                    if (z2) {
                        imsCallSessionImpl.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MO.getCallForwarded());
                    } else {
                        imsCallSessionImpl.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MT.getForwardedCall(callExtraInt, callExtra, null));
                    }
                } catch (Throwable th) {
                    ImsCallSessionImpl.loge("invokeSuppServiceReceived :: " + th.toString());
                }
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postAndRunTask(Runnable runnable) {
        this.mCallContext.getExecutor().execute(runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rejectSessionUpdateAsync(MtcCall mtcCall, int i, String str) {
        log(str);
        if (i == 0) {
            i = 511;
        }
        mtcCall.reject(i);
    }

    private void removeCallConnectionId() {
        ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(this.mCall.getCallId());
        if (conferenceInfo == null) {
            log("ConferenceInfo is null; " + this.mCall);
        } else {
            for (ConferenceInfo.User user : conferenceInfo.getUsers()) {
                if (!"disconnected".equals(user.getStatus())) {
                    ImsCallConnectionIds.remove(this.mCallContext.getSlotId(), user.getCallConnectionId());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeConferenceUsersOnDisconnected() {
        if (ConferenceInfoHelper.removeConferenceUsersByStatus(this.mCall.getCallId(), "disconnected") > 0) {
            notifyCallSessionConferenceStateUpdated();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCallInfo(ImsCallProfile imsCallProfile) {
        ImsCallProfile imsCallProfile2 = this.mCallProfile;
        if (imsCallProfile2 == null) {
            return;
        }
        imsCallProfile.setCallExtraBoolean("e_call", imsCallProfile2.getCallExtraBoolean("e_call"));
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", this.mCallProfile.getCallExtraBoolean("android.telephony.ims.extra.CONFERENCE"));
        imsCallProfile.setCallExtraBoolean("call_mode_changeable", this.mCallProfile.getCallExtraBoolean("call_mode_changeable"));
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "android.telephony.ims.extra.IS_CROSS_SIM_CALL", 2, imsCallProfile);
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "android.telephony.ims.extra.CALL_NETWORK_TYPE", 0, imsCallProfile);
        int callerNumberVerificationStatus = this.mCallProfile.getCallerNumberVerificationStatus();
        if (callerNumberVerificationStatus != -1) {
            imsCallProfile.setCallerNumberVerificationStatus(callerNumberVerificationStatus);
        }
        imsCallProfile.setCallExtraBoolean("conference_avail", this.mCall.getCallExtraBoolean("conference_avail", false));
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "oir", 0, imsCallProfile);
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "cnap", 0, imsCallProfile);
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "oi", 1, imsCallProfile);
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "cna", 1, imsCallProfile);
        ImsCallUtils.setCallExtraIfPresent(this.mCallProfile, "cdiv_cause", 0, imsCallProfile);
    }

    private void setRttGttInfo(MediaInfo mediaInfo, boolean z) {
        if (z) {
            setRttInfo(mediaInfo, z);
        } else if (isCallFeatureSupported(0)) {
            setGttInfo(mediaInfo);
        }
    }

    private void setGttInfo(MediaInfo mediaInfo) {
        int ttyModeFromTelecomToMediaInfo;
        int directionFromGTTMode;
        if (isCallFeatureSupported(0) && !this.mCall.isConference() && ImsCallUtils.isVoiceCall(this.mCallProfile.getCallType())) {
            TtyModeTracker ttyModeTracker = this.mCallContext.getTtyModeTracker();
            int ttyMode = ttyModeTracker != null ? ttyModeTracker.getTtyMode() : TtyModeTracker.getTtyModeOff();
            if (TtyModeTracker.isTtyModeOff(ttyMode)) {
                this.mLocalCallProfile.setCallExtraInt("media_gtt_mode", -1);
                if (getState() == 5) {
                    ttyModeFromTelecomToMediaInfo = this.mProposedCallProfile.getCallExtraInt("media_gtt_mode", -1);
                    directionFromGTTMode = this.mProposedCallProfile.getCallExtraInt("media_text_direction", -1);
                } else {
                    ttyModeFromTelecomToMediaInfo = this.mCall.getMediaInfo().gttMode;
                    directionFromGTTMode = this.mCall.getMediaInfo().textDir;
                }
                if (!MtcCallUtils.isGttEnabled(ttyModeFromTelecomToMediaInfo)) {
                    return;
                }
            } else {
                ttyModeFromTelecomToMediaInfo = ImsCallMediaUtils.getTtyModeFromTelecomToMediaInfo(ttyMode);
                directionFromGTTMode = ImsCallMediaUtils.getDirectionFromGTTMode(ttyModeFromTelecomToMediaInfo);
                this.mLocalCallProfile.setCallExtraInt("media_gtt_mode", ttyModeFromTelecomToMediaInfo);
            }
            if (this.mCallDetails.is(16777216)) {
                ImsCallMediaUtils.setGttInfo(mediaInfo, 0, ttyModeFromTelecomToMediaInfo);
            } else if (this.mCallDetails.is(33554432)) {
                ImsCallMediaUtils.setGttInfo(mediaInfo, 3, ttyModeFromTelecomToMediaInfo);
            } else {
                ImsCallMediaUtils.setGttInfo(mediaInfo, directionFromGTTMode, ttyModeFromTelecomToMediaInfo);
            }
        }
    }

    private void setRttInfo(MediaInfo mediaInfo, boolean z) {
        int i;
        int i2;
        if (this.mCall.isConference()) {
            return;
        }
        if (z) {
            if (this.mCallDetails.is(16777216)) {
                i = (isCallFeatureSupported(3) || this.mCall.isOnHeld()) ? 0 : 2;
            } else {
                i = 3;
            }
            if (this.mCallDetails.is(33554432) && this.mCall.isOnHeld()) {
                i2 = isCallFeatureSupported(3) ? 0 : 1;
            } else {
                i2 = i;
            }
        } else {
            i2 = -1;
        }
        StringBuilder sb = new StringBuilder("setRttInfo isRttOn=");
        sb.append(z ? "Y" : "N");
        sb.append(", rttDirection=");
        sb.append(i2);
        log(sb.toString());
        ImsCallMediaUtils.setRttInfo(mediaInfo, i2, z);
    }

    protected void setTerminationReason(int i) {
        if (isTerminationReasonPresent()) {
            return;
        }
        this.mTerminationReason = i;
        logi("TerminationReason=" + this.mTerminationReason);
    }

    protected void setState(int i) {
        if (this.mState != i) {
            logi("ImsCallSession :: " + this.mState + " >> " + i);
            this.mState = i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startInternal(String str, ImsCallProfile imsCallProfile) {
        if (this.mCall == null) {
            return;
        }
        boolean zIsRttCall = imsCallProfile.getMediaProfile().isRttCall();
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(imsCallProfile.getMediaProfile());
        setRttGttInfo(mediaInfoCreateMediaInfoFromMediaProfile, zIsRttCall);
        int state = getState();
        if (state != 0 && state != 1) {
            if (state == 8) {
                notifyCallStartFailedIfAlreadyTerminated();
            }
        } else {
            setState(2);
            this.mCall.start(ImsCallUtils.getCallTypeFromProfile(imsCallProfile.getCallType(), zIsRttCall), str, null, mediaInfoCreateMediaInfoFromMediaProfile, ImsCallUtils.createSuppInfoFromCallProfile(this.mCallContext, imsCallProfile, str, ((ImsCallApp) this.mCallContext.getApp()).getCallManager().getMtcApp().getMtcEmergencyServiceManager().getNetworkCountryIso()));
            notifyCallEventForVideoCallSession(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean startMoPendingCall(String str, ImsCallProfile imsCallProfile) {
        boolean z;
        boolean z2;
        if (this.mMoPendingCall == null) {
            return false;
        }
        IServiceStateTracker serviceStateTracker = this.mCallContext.getServiceStateTracker();
        if (imsCallProfile.getServiceType() == 0) {
            int callTypeFromProfile = ImsCallUtils.getCallTypeFromProfile(imsCallProfile.getCallType(), imsCallProfile.getMediaProfile().isRttCall());
            if ((callTypeFromProfile == 1 || callTypeFromProfile == 3) && !serviceStateTracker.isServiceRegistered(1)) {
                this.mMoPendingCall.start(str);
            } else {
                if ((callTypeFromProfile == 2 || callTypeFromProfile == 4) && !serviceStateTracker.isServiceRegistered(2)) {
                    this.mMoPendingCall.start(str);
                } else {
                    z = false;
                }
                z2 = false;
            }
            z = true;
            z2 = false;
        } else if (serviceStateTracker.isServiceRegistered(4)) {
            z = false;
            z2 = false;
        } else {
            this.mMoPendingCall.start(str);
            z = false;
            z2 = true;
        }
        if (!z && !z2) {
            return false;
        }
        logi("MoPendingCall :: starts - offline=" + z + ", e-call=" + z2);
        return true;
    }

    private void updateInternal(int i, ImsStreamMediaProfile imsStreamMediaProfile) {
        if (getState() != 4) {
            loge("updateInternal :: Illegal state; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(getState()));
            if (this.mVideoCallSession.isSessionModificationInProgress()) {
                this.mVideoCallSession.receiveSessionModifyResponse(102, null);
                return;
            }
            return;
        }
        if (isConferenceTransitionInProgress()) {
            loge("updateInternal :: Illegal state - merge in progress; callId=" + getCallId() + ", state=" + ImsCallSessionImplBase.State.toString(getState()));
            if (this.mVideoCallSession.isSessionModificationInProgress()) {
                this.mVideoCallSession.receiveSessionModifyResponse(102, null);
                return;
            }
            return;
        }
        MediaInfo mediaInfoCreateMediaInfoFromMediaProfile = ImsCallMediaUtils.createMediaInfoFromMediaProfile(imsStreamMediaProfile);
        setRttGttInfo(mediaInfoCreateMediaInfoFromMediaProfile, this.mCallProfile.getMediaProfile().isRttCall());
        setState(5);
        this.mCall.update(ImsCallUtils.getCallTypeFromProfile(i, this.mCallProfile.getMediaProfile().isRttCall()), mediaInfoCreateMediaInfoFromMediaProfile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallExtraForHDVoice(ImsCallProfile imsCallProfile, MediaInfo mediaInfo) {
        boolean zIsAudioUHDQuality;
        boolean zIsAudioHDQuality;
        if (mediaInfo != null && MtcCallUtils.isAudioEvsCategory(mediaInfo.audioQuality)) {
            zIsAudioHDQuality = MtcCallUtils.isAudioHDQuality(mediaInfo.audioQuality);
            zIsAudioUHDQuality = MtcCallUtils.isAudioUHDQuality(mediaInfo.audioQuality);
        } else {
            boolean zIsAudioHDQuality2 = ImsCallMediaUtils.isAudioHDQuality(imsCallProfile.getMediaProfile().getAudioQuality());
            zIsAudioUHDQuality = ImsCallMediaUtils.isAudioUHDQuality(imsCallProfile.getMediaProfile().getAudioQuality());
            zIsAudioHDQuality = zIsAudioHDQuality2;
        }
        if (zIsAudioHDQuality || zIsAudioUHDQuality) {
            this.mRemoteCallProfile.setCallRestrictCause(0);
        } else {
            this.mRemoteCallProfile.setCallRestrictCause(3);
        }
        updateMediaProfile(this.mLocalCallProfile, this.mCallProfile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallProfile(CallInfo callInfo, MediaInfo mediaInfo) {
        log("updateCallProfile");
        if (callInfo != null) {
            ImsCallUtils.updateCallProfileFromCallInfo(this.mCallContext, this.mCallProfile, callInfo);
        }
        if (mediaInfo != null) {
            ImsCallMediaUtils.updateCallProfileFromMediaInfo(this.mCallContext, this.mCallProfile, mediaInfo);
            updateCallExtraForHDVoice(this.mCallProfile, mediaInfo);
        }
        updateCallTypeChangeCapability();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateCallTypeChangeCapability() {
        int callType = this.mCallProfile.getCallType();
        if (this.mCall.isOnHeld() || this.mCall.isOnHold()) {
            logi("CallTypeChangeCapability :: on-hold call");
        } else if (this.mCallProfile.getCallExtraBoolean("call_mode_changeable", false)) {
            callType = 3;
        }
        int callType2 = this.mLocalCallProfile.getCallType();
        this.mLocalCallProfile.updateCallType(new ImsCallProfile(this.mLocalCallProfile.getServiceType(), callType));
        this.mRemoteCallProfile.updateCallType(new ImsCallProfile(this.mRemoteCallProfile.getServiceType(), callType));
        if (callType2 == callType) {
            return false;
        }
        logi("CallTypeChangeCapability is updated - " + callType2 + " >> " + callType);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLocalTtyMode() {
        if (isCallFeatureSupported(0)) {
            if (this.mCallDetails.is(134217728)) {
                this.mCallDetails.clear(134217728);
                log("updateLocalTtyMode :: TTY_MODE_CHANGED is cleared");
            }
            if (ImsCallUtils.isVoiceCall(this.mCallProfile.getCallType()) && getState() == 4) {
                int callExtraInt = this.mLocalCallProfile.getCallExtraInt("media_gtt_mode", -1);
                int callExtraInt2 = this.mCallProfile.getCallExtraInt("media_gtt_mode", -1);
                if (MtcCallUtils.isGttEnabled(callExtraInt) || MtcCallUtils.isGttEnabled(callExtraInt2)) {
                    return;
                }
                TtyModeTracker ttyModeTracker = this.mCallContext.getTtyModeTracker();
                if (TtyModeTracker.isTtyModeOff(ttyModeTracker != null ? ttyModeTracker.getTtyMode() : TtyModeTracker.getTtyModeOff())) {
                    return;
                }
                try {
                    update(this.mCallProfile.getCallType(), this.mCallProfile.getMediaProfile());
                } catch (Throwable th) {
                    loge("updateLocalTtyMode :: " + th.toString());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isRttChanged(MediaInfo mediaInfo) {
        return this.mCallProfile.getMediaProfile().isRttCall() != MtcCallUtils.isGttEnabled(mediaInfo.gttMode);
    }

    private static void updateMediaProfile(ImsCallProfile imsCallProfile, ImsCallProfile imsCallProfile2) {
        if (imsCallProfile == null || imsCallProfile2 == null || imsCallProfile.getMediaProfile() == null || imsCallProfile2.getMediaProfile() == null) {
            return;
        }
        imsCallProfile.getMediaProfile().copyFrom(new ImsStreamMediaProfile(imsCallProfile2.getMediaProfile().getAudioQuality(), imsCallProfile.getMediaProfile().getAudioDirection(), imsCallProfile2.getMediaProfile().getVideoQuality(), imsCallProfile.getMediaProfile().getVideoDirection(), imsCallProfile2.getMediaProfile().getRttMode()));
        ImsCallMediaUtils.updateCallProfileForAudioCodecAttributes(imsCallProfile, imsCallProfile2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean shouldUpdateVideoCapabilityBeforeModifyRequest(ImsCallProfile imsCallProfile, ImsCallProfile imsCallProfile2) {
        return ImsCallUtils.isVideoCall(imsCallProfile2.getCallType()) && !imsCallProfile.getCallExtraBoolean("call_mode_changeable", false) && imsCallProfile2.getCallExtraBoolean("call_mode_changeable", false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    public final class CallDetails {
        private int mDetails = 0;

        public boolean is(int i) {
            return (this.mDetails & i) != 0;
        }

        public void clear(int i) {
            this.mDetails = (~i) & this.mDetails;
        }

        public void set(int i) {
            this.mDetails = i | this.mDetails;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[ CallDetails: mo=");
            sb.append(is(1) ? "Y" : "N");
            sb.append(", merged=");
            sb.append(is(2) ? "Y" : "N");
            sb.append(", mergedAndDetached=");
            sb.append(is(4) ? "Y" : "N");
            sb.append(", implicitTerminated=");
            sb.append(is(8) ? "Y" : "N");
            sb.append(", terminatedOnConference=");
            sb.append(is(16) ? "Y" : "N");
            sb.append(", closePending=");
            sb.append(is(32) ? "Y" : "N");
            sb.append(", callEndFinished=");
            sb.append(is(Integer.MIN_VALUE) ? "Y" : "N");
            sb.append(", 0x");
            sb.append(Integer.toHexString(this.mDetails));
            sb.append(" ]");
            return sb.toString();
        }
    }

    class MoPendingCall extends Handler {
        private String mCallee;
        private int mServiceType;
        private boolean mStartDone;

        public MoPendingCall(int i) {
            super(ImsCallSessionImpl.this.mCallContext.getCallLooper());
            this.mCallee = null;
            this.mStartDone = false;
            this.mServiceType = i;
        }

        public void dispose() {
            if (ImsCallSessionImpl.this.mServiceStateListener != null) {
                ImsCallSessionImpl.this.mCallContext.getServiceStateTracker().removeListener(ImsCallSessionImpl.this.mServiceStateListener);
                ImsCallSessionImpl.this.mServiceStateListener = null;
            }
        }

        public boolean isStartDone() {
            return this.mStartDone;
        }

        public void start(String str) {
            this.mCallee = str;
            setStartDone(false);
            if (ImsCallSessionImpl.this.mServiceStateListener == null) {
                IServiceStateTracker serviceStateTracker = ImsCallSessionImpl.this.mCallContext.getServiceStateTracker();
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.mServiceStateListener = new MtcServiceStateListener();
                serviceStateTracker.addListener(ImsCallSessionImpl.this.mServiceStateListener);
            }
            ImsCallSessionImpl.this.notifyCallStartFailedIfAlreadyTerminated();
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsCallSessionImpl.log("MoPendingCall :: msg=" + message.what);
            int i = message.what;
            if (i == 101) {
                if (this.mServiceType != 2) {
                    ImsCallSessionImpl.logi("MoPendingCall :: Service type is not matching, ignore");
                    return;
                }
                MtcServiceState mtcServiceState = (MtcServiceState) message.obj;
                ImsCallSessionImpl.logi("MoPendingCall :: " + mtcServiceState);
                int iStartEmergencyCall = startEmergencyCall(mtcServiceState);
                if (iStartEmergencyCall == -1) {
                    notifyPendingECallStartFailed(mtcServiceState);
                }
                if (iStartEmergencyCall != 1) {
                    dispose();
                    return;
                }
                return;
            }
            if (i != 102) {
                return;
            }
            if (this.mServiceType != 1) {
                ImsCallSessionImpl.logi("MoPendingCall :: Service type is not matching, ignore");
                return;
            }
            MtcServiceState mtcServiceState2 = (MtcServiceState) message.obj;
            ImsCallSessionImpl.logi("MoPendingCall :: " + mtcServiceState2);
            int iStartCall = startCall(mtcServiceState2);
            if (iStartCall == -1) {
                notifyPendingCallStartFailed();
            }
            if (iStartCall != 1) {
                dispose();
            }
        }

        private int startCall(MtcServiceState mtcServiceState) {
            if (mtcServiceState == null) {
                return -1;
            }
            int i = mtcServiceState.mServiceType;
            if (i == 5) {
                return 1;
            }
            if (i != 3 && ((i != 2 || !ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) && (mtcServiceState.mServiceType != 1 || !ImsCallUtils.isVoiceCall(ImsCallSessionImpl.this.mCallProfile.getCallType())))) {
                return -1;
            }
            if (ImsCallSessionImpl.this.getState() == 8) {
                ImsCallSessionImpl.log("Call is already terminated by user");
                return 0;
            }
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            imsCallSessionImpl.startInternal(this.mCallee, imsCallSessionImpl.mCallProfile);
            setStartDone(true);
            return 0;
        }

        private int startEmergencyCall(MtcServiceState mtcServiceState) {
            if (mtcServiceState == null) {
                return -1;
            }
            int i = mtcServiceState.mExtraState;
            if (i != 2) {
                return i == 1 ? 1 : -1;
            }
            if (ImsCallSessionImpl.this.getState() == 8) {
                ImsCallSessionImpl.log("Call is already terminated by user");
                return 0;
            }
            ICallLocationPolicy callLocationPolicy = ImsCallSessionImpl.this.mCallContext.getCallLocationPolicy();
            if (callLocationPolicy != null && callLocationPolicy.isLocationRequired(this.mCallee, ImsCallSessionImpl.this.mCallProfile)) {
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.mLocationBasedCall = imsCallSessionImpl.new LocationBasedCall();
                ImsCallSessionImpl.this.mLocationBasedCall.start(this.mCallee);
                ImsCallSessionImpl.log("Location based E-Call :: waits for the location updates");
            } else {
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.startInternal(this.mCallee, imsCallSessionImpl2.mCallProfile);
                setStartDone(true);
            }
            return 0;
        }

        private void notifyPendingCallStartFailed() {
            int i;
            if (ImsCallSessionImpl.this.notifyCallStartFailedIfAlreadyTerminated() || ImsCallSessionImpl.this.mCall == null || ImsCallSessionImpl.this.mListenerProxy == null || ImsCallSessionImpl.this.getState() == 8) {
                return;
            }
            ImsCallSessionImpl.this.mCallContext.getSlotId();
            int i2 = 2;
            if (this.mServiceType == 2) {
                i = 146;
            } else {
                i = 1612;
                i2 = 0;
            }
            ImsCallSessionImpl.this.mListenerProxy.onCallStartFailed(ImsCallSessionImpl.this.mCall, new CallReasonInfo(i, i2, ""));
        }

        private void notifyPendingECallStartFailed(MtcServiceState mtcServiceState) {
            int i;
            if (ImsCallSessionImpl.this.notifyCallStartFailedIfAlreadyTerminated() || ImsCallSessionImpl.this.mCall == null || ImsCallSessionImpl.this.mListenerProxy == null || ImsCallSessionImpl.this.getState() == 8) {
                return;
            }
            if (mtcServiceState.mExtraState == 3) {
                int i2 = mtcServiceState.mReason;
                if (i2 != 1) {
                    i = i2 != 2 ? 132 : 364;
                } else {
                    i = 363;
                }
            } else {
                i = 1612;
            }
            ImsCallSessionImpl.this.mListenerProxy.onCallStartFailed(ImsCallSessionImpl.this.mCall, new CallReasonInfo(i, 0, ""));
        }

        private void setStartDone(boolean z) {
            this.mStartDone = z;
        }
    }

    class LocationBasedCall implements ImsLocationHelper.Listener {
        private boolean mStartDone;
        private ImsLocationHelper mLocationHelper = null;
        private String mCallee = null;
        private boolean mDisposed = false;

        public LocationBasedCall() {
        }

        public void dispose() {
            this.mDisposed = true;
            ImsLocationHelper imsLocationHelper = this.mLocationHelper;
            if (imsLocationHelper != null) {
                imsLocationHelper.dispose();
                this.mLocationHelper = null;
            }
        }

        public boolean isStartDone() {
            return this.mStartDone;
        }

        public void start(String str) {
            ImsCallSessionImpl.log("start");
            this.mCallee = str;
            startLocationUpdate();
            ImsCallSessionImpl.this.notifyCallStartFailedIfAlreadyTerminated();
        }

        @Override // com.android.imsstack.imsservice.mmtel.ImsLocationHelper.Listener
        public void onLocationUpdateTimeout() {
            onLocationUpdated();
        }

        @Override // com.android.imsstack.imsservice.mmtel.ImsLocationHelper.Listener
        public void onLocationUpdated() {
            Location currentLocation;
            if (isStartDone()) {
                ImsCallSessionImpl.logi("Call is already started");
                return;
            }
            ImsLocationHelper imsLocationHelper = this.mLocationHelper;
            if (imsLocationHelper != null) {
                currentLocation = imsLocationHelper.getCurrentLocation();
                if (currentLocation == null) {
                    currentLocation = this.mLocationHelper.getLastKnownLocationInfo();
                }
                if (currentLocation == null) {
                    currentLocation = this.mLocationHelper.getCachedLocation();
                }
            } else {
                currentLocation = null;
            }
            stopLocationUpdate();
            if (currentLocation == null) {
                ImsCallSessionImpl.logi("No valid location");
            }
            ImsCallSessionImpl.this.mCallProfile.setCallExtraBoolean("geolocation", currentLocation != null);
            if (checkImsRegistrationAndNotifyError()) {
                return;
            }
            if (ImsCallSessionImpl.this.getState() == 8) {
                ImsCallSessionImpl.log("Call is already terminated by user");
                return;
            }
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            imsCallSessionImpl.startInternal(this.mCallee, imsCallSessionImpl.mCallProfile);
            this.mStartDone = true;
        }

        private boolean checkImsRegistrationAndNotifyError() {
            if (ImsCallSessionImpl.this.mCallContext.getApp().isConnected(1, 0)) {
                return false;
            }
            ImsCallSessionImpl.logi("IMS is not registered");
            notifyCallStartFailed(131, 0);
            return true;
        }

        private void stopLocationUpdate() {
            ImsLocationHelper imsLocationHelper = this.mLocationHelper;
            if (imsLocationHelper != null) {
                imsLocationHelper.stopLocationUpdates();
            }
        }

        private void startLocationUpdate() {
            if (this.mDisposed || checkImsRegistrationAndNotifyError()) {
                return;
            }
            this.mLocationHelper = new ImsLocationHelper(ImsCallSessionImpl.this.mCallContext, this, ImsCallSessionImpl.this.mCallContext.getCallLooper());
            ICallLocationPolicy callLocationPolicy = ImsCallSessionImpl.this.mCallContext.getCallLocationPolicy();
            if (callLocationPolicy != null) {
                this.mLocationHelper.setValidityOption(callLocationPolicy.isPositionInfoRequired(), callLocationPolicy.getValidityPeriod());
                this.mLocationHelper.startLocationUpdates(callLocationPolicy.getWaitingTimeForLocationFix());
            }
        }

        private void notifyCallStartFailed(int i, int i2) {
            if (ImsCallSessionImpl.this.mCall == null || ImsCallSessionImpl.this.mListenerProxy == null) {
                return;
            }
            ImsCallSessionImpl.this.mListenerProxy.onCallStartFailed(ImsCallSessionImpl.this.mCall, new CallReasonInfo(i, i2, ""));
        }
    }

    class UsatBasedCall implements Usat$Listener {
        private Usat$CallControlCommand mCcCmd = null;
        private boolean mStartDone;

        public UsatBasedCall() {
        }

        @Override // com.android.imsstack.core.agents.Usat$Listener
        public void onCommandResponse(final Usat$CommandResponse usat$CommandResponse) {
            ImsCallSessionImpl.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl$UsatBasedCall$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCommandResponse$0(usat$CommandResponse);
                }
            });
        }

        public void dispose() {
            if (this.mCcCmd != null) {
                UsatInterface usatInterface = ImsCallSessionImpl.this.mCallContext.getUsatInterface();
                if (usatInterface != null) {
                    usatInterface.cancelCommand(this.mCcCmd);
                }
                this.mCcCmd = null;
            }
        }

        public boolean isStartDone() {
            return this.mStartDone;
        }

        public void start(String str) {
            ImsCallSessionImpl.log("start");
            UsatInterface usatInterface = ImsCallSessionImpl.this.mCallContext.getUsatInterface();
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            if (usatInterface == null) {
                if (imsCallSessionImpl.startMoPendingCall(str, imsCallSessionImpl.mCallProfile)) {
                    return;
                }
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.startInternal(str, imsCallSessionImpl2.mCallProfile);
                return;
            }
            Usat$CallControlCommand usat$CallControlCommandCreateCallControlCommand = usatInterface.createCallControlCommand(ImsCallSessionImpl.this.mCallProfile.getCallExtraInt("dialstring", 0) == 2 ? 3 : 1, str, imsCallSessionImpl.mCallProfile.getCallExtraInt("android.telephony.ims.extra.CALL_NETWORK_TYPE", 13), !ImsCallUtils.isVoiceCall(ImsCallSessionImpl.this.mCallProfile.getCallType()) ? 1 : 0, this);
            this.mCcCmd = usat$CallControlCommandCreateCallControlCommand;
            usatInterface.sendCommand(usat$CallControlCommandCreateCallControlCommand);
        }

        private void notifyCallStartFailed(int i) {
            if (ImsCallSessionImpl.this.mCall != null && ImsCallSessionImpl.this.mListenerProxy != null) {
                if (i != 0) {
                    ImsCallSessionImpl.this.setTerminationReason(i);
                }
                ImsCallSessionImpl.this.mListenerProxy.onCallStartFailed(ImsCallSessionImpl.this.mCall, new CallReasonInfo(0, 0, ""));
            }
            this.mCcCmd = null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX INFO: renamed from: handleCommandResponse, reason: merged with bridge method [inline-methods] */
        public void lambda$onCommandResponse$0(Usat$CommandResponse usat$CommandResponse) {
            Usat$CallControlCommandResponse usat$CallControlCommandResponse = (Usat$CallControlCommandResponse) usat$CommandResponse;
            Usat$CallControlCommand usat$CallControlCommand = (Usat$CallControlCommand) usat$CallControlCommandResponse.getCommand();
            if (!usat$CallControlCommand.equals(this.mCcCmd)) {
                ImsCallSessionImpl.loge("Command mismatched - " + usat$CallControlCommand);
                return;
            }
            ImsCallSessionImpl.log("onCommandResponse :: cmd=" + usat$CallControlCommand + ", result=" + usat$CallControlCommandResponse.getResult() + ", dialedString=" + ImsLog.hiddenString(usat$CallControlCommandResponse.getDialedString()));
            if (usat$CallControlCommandResponse.getResult() == 1) {
                notifyCallStartFailed(0);
                return;
            }
            String dialedString = usat$CallControlCommand.getDialedString();
            if (usat$CallControlCommandResponse.getResult() == 2) {
                dialedString = usat$CallControlCommandResponse.getDialedString();
                int reasonCodeForUsatCallControlType = ImsCallSessionImpl.getReasonCodeForUsatCallControlType(usat$CallControlCommand.getCcType(), usat$CallControlCommandResponse.getCcType(), usat$CallControlCommand.getMediaType(), dialedString);
                if (reasonCodeForUsatCallControlType == 0) {
                    reasonCodeForUsatCallControlType = ImsCallSessionImpl.getReasonCodeForUsatMediaType(usat$CallControlCommand.getMediaType(), usat$CallControlCommandResponse.getMediaType());
                }
                if (reasonCodeForUsatCallControlType != 0) {
                    notifyCallStartFailed(reasonCodeForUsatCallControlType);
                    return;
                } else if (TextUtils.isEmpty(dialedString)) {
                    dialedString = usat$CallControlCommand.getDialedString();
                } else {
                    ImsCallSessionImpl.this.mCallProfile.setCallExtra("oi", dialedString);
                    ImsCallSessionImpl.this.mRemoteCallProfile.setCallExtraInt("oir", 2);
                    ImsCallSessionCallback imsCallSessionCallback = ImsCallSessionImpl.this.mCallback;
                    ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                    imsCallSessionCallback.invokeUpdated(imsCallSessionImpl, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallSessionImpl.mCallProfile));
                }
            }
            ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
            if (!imsCallSessionImpl2.startMoPendingCall(dialedString, imsCallSessionImpl2.mCallProfile)) {
                ImsCallSessionImpl imsCallSessionImpl3 = ImsCallSessionImpl.this;
                imsCallSessionImpl3.startInternal(dialedString, imsCallSessionImpl3.mCallProfile);
            }
            this.mStartDone = true;
            this.mCcCmd = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getReasonCodeForUsatCallControlType(int i, int i2, int i3, String str) {
        if (i != 1) {
            if (i == 2) {
                return ((i2 == 2 || i2 == 1) && ImsUtils.hasWildValueForDialString(str)) ? 246 : 0;
            }
            if (i != 3) {
                return 0;
            }
            if (i2 == 2) {
                return 245;
            }
            return (i2 == 1 && ImsUtils.hasWildValueForDialString(str)) ? 246 : 0;
        }
        if (i3 == 1) {
            if (i2 == 2) {
                return 250;
            }
            if (i2 == 3) {
                return 251;
            }
            return (i2 == 1 && ImsUtils.hasWildValueForDialString(str)) ? 249 : 0;
        }
        if (i2 == 2) {
            return 245;
        }
        if (i2 == 3) {
            return 244;
        }
        return (i2 == 1 && ImsUtils.hasWildValueForDialString(str)) ? 246 : 0;
    }

    class TtyModeListenerProxy implements TtyModeTracker.Listener {
        private TtyModeListenerProxy() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.base.TtyModeTracker.Listener
        public void onTtyModeChanged(int i) {
            ImsCallSessionImpl.log("onTtyModeChanged :: ttyMode=" + i);
            if (TtyModeTracker.isTtyModeOff(i) || !ImsCallUtils.isVoiceCall(ImsCallSessionImpl.this.mCallProfile.getCallType()) || ImsCallSessionImpl.this.mCall == null) {
                return;
            }
            if (MtcCallUtils.isGttEnabled(ImsCallSessionImpl.this.mCall.getMediaInfo().gttMode)) {
                ImsCallSessionImpl.log("TTY mode is already enabled");
                return;
            }
            int state = ImsCallSessionImpl.this.getState();
            if (state == 2 || state == 3 || state == 5 || state == 6) {
                ImsCallSessionImpl.this.mCallDetails.set(134217728);
                ImsCallSessionImpl.log("Session update for TTY mode changed is postponed");
            } else {
                ImsCallSessionImpl.this.updateLocalTtyMode();
            }
        }
    }

    class MtcServiceStateListener implements IServiceStateTracker.Listener {
        private MtcServiceStateListener() {
        }

        @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker.Listener
        public void onEmergencyServiceStateChanged(MtcServiceState mtcServiceState) {
            Message.obtain(ImsCallSessionImpl.this.mMoPendingCall, 101, mtcServiceState).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker.Listener
        public void onNormalServiceStateChanged(MtcServiceState mtcServiceState) {
            Message.obtain(ImsCallSessionImpl.this.mMoPendingCall, 102, mtcServiceState).sendToTarget();
        }
    }

    public class EmergencyCallFailureListener implements MtcCall.IEmergencyCallFailureListener {
        protected EmergencyCallFailureListener() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.IEmergencyCallFailureListener
        public boolean onEmergencyCallFailedByAlreadyOpenedServiceClosed() {
            if (ImsCallSessionImpl.this.mMoPendingCall == null) {
                ImsCallSessionImpl.log("There is no MoPendingCall.");
                return false;
            }
            if (ImsCallSessionImpl.this.mCall == null) {
                ImsCallSessionImpl.log("There is no MtcCall.");
                return false;
            }
            if (ImsCallSessionImpl.this.mCallContext.getServiceStateTracker().isServiceRegistered(4)) {
                ImsCallSessionImpl.log("The emergency service is already registered.");
                return false;
            }
            ((ImsCallApp) ImsCallSessionImpl.this.mCallContext.getApp()).getCallManager().getMtcApp().openEmergencyService(ImsCallSessionImpl.this.mCall, 1);
            ImsCallSessionImpl.this.setState(0);
            ImsCallSessionImpl.this.mMoPendingCall.start(ImsCallSessionImpl.this.mCall.getRemoteNumber());
            return true;
        }
    }

    public class MtcCallListenerProxy extends MtcCall.Listener {
        protected MtcCallListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallProxyHold(MtcCall mtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallProxyHold :: call=" + mtcCall);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallProxyResume(MtcCall mtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallProxyResume :: call=" + mtcCall);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallInitiating(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeInitiating(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallProgressing(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallSessionImpl.this.mCallDetails.is(1)) {
                    ImsCallSessionImpl.this.mCallDetails.set(1024);
                }
                ImsCallSessionImpl.this.setState(3);
                ImsCallUtils.updateCallProfileOnSessionProgressing(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo, suppInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallSessionImpl.this.mCallback.invokeProgressing(ImsCallSessionImpl.this, ImsCallMediaUtils.createMediaProfileFromMediaInfo(mediaInfo));
                ImsCallSessionImpl.this.notifySuppServiceForForwardedCall(true);
                if (MtcCallUtils.isCallWaitingEnabled(suppInfo)) {
                    ImsCallSessionImpl.this.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MO.getCallIsWaiting());
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallStarted(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.this.setState(4);
                ImsCallUtils.updateCallProfileForEmergency(ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallUtils.updateCallProfileOnSessionStarted(ImsCallSessionImpl.this.mCallProfile, suppInfo);
                ImsCallUtils.updateCallProfileFromSuppInfoExtension(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, suppInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallSessionImpl.this.updateCallProfile(null, null);
                int callConnectionId = ImsCallSessionImpl.this.getCallConnectionId();
                if (callConnectionId > 0) {
                    ImsCallSessionImpl.this.mCall.setCallConnectionId(callConnectionId);
                }
                SuppServiceUtils.SuppService service = suppInfo.getService(8);
                if (ImsCallSessionImpl.this.mCallDetails.is(1) && service != null && service.intValue == 0) {
                    ImsCallUtils.setCallExtraIfPresent(ImsCallSessionImpl.this.mRemoteCallProfile, "oir", 0, ImsCallSessionImpl.this.mCallProfile);
                }
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeStarted(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                onTtyModeReceived(mediaInfo.gttMode, true);
                ImsCallSessionImpl.this.updateLocalTtyMode();
                if (ImsCallSessionImpl.this.mCallDetails.is(1)) {
                    ImsCallSessionImpl.this.mCallDetails.set(1024);
                    ImsCallSessionImpl.this.mCallDetails.set(64);
                }
                ImsCallSessionImpl.this.notifyCallEventForVideoCallSession(3);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallStartFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallSessionImpl.this.mCallDetails.is(Integer.MIN_VALUE)) {
                    ImsCallSessionImpl.log("Ignore the duplicated start-failed event");
                    return;
                }
                if (mtcCall.isOnPreIncoming()) {
                    ImsCallSessionImpl.log("closeInternal on ON_PRE_INCOMING");
                    ImsCallSessionImpl.this.setState(8);
                    ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                    imsCallSessionImpl.closeInternal(imsCallSessionImpl);
                    return;
                }
                if (!ImsCallSessionImpl.this.mCallDetails.is(1073741824)) {
                    ImsCallSessionImpl.this.mImmediateCallEndReason = ImsCallUtils.createImsReasonInfo(callReasonInfo);
                    ImsCallSessionImpl.this.setState(8);
                    return;
                }
                if (ImsCallUtils.isAlternateEmergencyCall(callReasonInfo)) {
                    ImsCallUtils.setSosUrnFromCallReasonInfo(callReasonInfo, ImsCallSessionImpl.this.mCallProfile);
                    ImsCallSessionCallback imsCallSessionCallback = ImsCallSessionImpl.this.mCallback;
                    ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                    imsCallSessionCallback.invokeUpdated(imsCallSessionImpl2, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallSessionImpl2.mCallProfile));
                    ImsCallSessionImpl.this.mCallDetails.clear(1024);
                }
                ImsCallSessionImpl.this.setState(8);
                ImsCallSessionImpl.this.notifyCallEnd(ImsCallUtils.createImsReasonInfo(callReasonInfo));
                if (MtcCallUtils.isOutgoingCallsBarred(callReasonInfo)) {
                    ImsCallSessionImpl.this.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MO.getOutgoingCallsBarred());
                }
                ImsCallSessionImpl.this.notifyCallEventForVideoCallSession(4);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallTerminated(), call=" + ImsCallSessionImpl.this);
                if (ImsCallSessionImpl.this.mCallDetails.is(32) && ImsCallSessionImpl.this.mCallDetails.is(8)) {
                    ImsCallSessionImpl.this.mCallDetails.clear(32);
                    ImsCallSessionImpl.this.mCallDetails.clear(8);
                    ImsCallSessionImpl.this.setState(8);
                    ImsCallSessionImpl.log("closeInternal on CLOSE_PENDING");
                    ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                    imsCallSessionImpl.closeInternal(imsCallSessionImpl);
                    return;
                }
                ImsCallSessionImpl.this.mCallDetails.clear(8);
                if (checkAndHandleConferenceOnCallTerminated(callReasonInfo)) {
                    return;
                }
                checkAndHandleTransferOnCallTerminated(callReasonInfo);
                int state = ImsCallSessionImpl.this.getState();
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                if (state == 8) {
                    ImsCallSessionImpl.log("Call is already terminated; call=" + imsCallSessionImpl2);
                } else {
                    if (imsCallSessionImpl2.mCallDetails.is(1) && !ImsCallSessionImpl.this.mCallDetails.is(64)) {
                        ImsCallSessionImpl.logi("Callback-Replacement :: onCallTerminated >> onCallStartFailed");
                        onCallStartFailed(mtcCall, callReasonInfo);
                        return;
                    }
                    ImsCallSessionImpl.this.setState(8);
                    checkAndNotifyCallOperationFailureOnCallTerminated(mtcCall, callReasonInfo);
                    ImsReasonInfo imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(callReasonInfo);
                    if (ImsCallSessionImpl.this.mCallDetails.is(Integer.MIN_VALUE)) {
                        ImsCallSessionImpl.log("Ignore the duplicated terminated event");
                    } else {
                        ImsCallSessionImpl.this.notifyCallEnd(imsReasonInfoCreateImsReasonInfo);
                    }
                    if (ImsCallSessionImpl.this.isMultiparty()) {
                        ConferenceInfoHelper.updateAndNotifyDisconnectedForAllConferenceUsers(ImsCallSessionImpl.this.mCall.getCallId());
                    }
                    ImsCallSessionImpl.this.notifyCallEventForVideoCallSession(4);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHeld(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallSessionImpl.this.mCallDetails.is(128)) {
                    ImsCallSessionImpl.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.MtcCallListenerProxy.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MtcCall mtcCall2 = ImsCallSessionImpl.this.mTransferRequestedSession.mCall;
                            ImsCallSessionImpl.logi("transfer :: " + mtcCall2);
                            if (ImsCallSessionImpl.this.mTransferTargetNumber != null) {
                                mtcCall2.transfer(ImsCallSessionImpl.this.mTransferTargetNumber);
                            } else {
                                mtcCall2.transfer(null);
                            }
                        }
                    });
                    if (!ImsCallSessionImpl.this.mCallDetails.is(16777216)) {
                        ImsCallSessionImpl.this.mCallDetails.set(256);
                        return;
                    }
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                boolean zIsRttChanged = ImsCallSessionImpl.this.isRttChanged(mediaInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                if (ImsCallSessionImpl.this.isConferenceTransitionInProgress()) {
                    return;
                }
                ImsCallSessionImpl.this.mCallDetails.clear(16777216);
                ImsCallSessionImpl.this.updateCallTypeChangeCapability();
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeHeld(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                if (zIsRttChanged) {
                    ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                final ImsReasonInfo imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(callReasonInfo);
                if (ImsCallSessionImpl.this.mCallDetails.is(128)) {
                    ImsCallSessionImpl.this.mCallDetails.clear(128);
                    ImsCallSessionImpl.this.mCallDetails.clear(256);
                    boolean zIs = ImsCallSessionImpl.this.mCallDetails.is(16777216);
                    ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                    if (!zIs) {
                        ImsCallSessionImpl imsCallSessionImpl2 = imsCallSessionImpl.mTransferRequestedSession;
                        if (!imsCallSessionImpl2.mIsEctConfirmationRequired) {
                            ImsCallSessionImpl.log("CallTransfer: Confirmation not required");
                            return;
                        } else {
                            imsCallSessionImpl2.mCallback.invokeCallSessionTransferFailed(ImsCallSessionImpl.this.mTransferRequestedSession, imsReasonInfoCreateImsReasonInfo);
                            return;
                        }
                    }
                    if (!imsCallSessionImpl.mTransferRequestedSession.mIsEctConfirmationRequired) {
                        ImsCallSessionImpl.log("CallTransfer: Confirmation not required");
                        clearTransferRequestedSessionEctDetails();
                    } else {
                        imsCallSessionImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.MtcCallListenerProxy.2
                            @Override // java.lang.Runnable
                            public void run() {
                                ImsCallSessionImpl.this.mTransferRequestedSession.mCallback.invokeCallSessionTransferFailed(ImsCallSessionImpl.this.mTransferRequestedSession, imsReasonInfoCreateImsReasonInfo);
                                MtcCallListenerProxy.this.clearTransferRequestedSessionEctDetails();
                            }
                        });
                    }
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                if (ImsCallSessionImpl.this.isConferenceTransitionInProgress()) {
                    return;
                }
                ImsCallSessionImpl.this.mCallDetails.clear(16777216);
                if (ImsCallSessionImpl.this.getTerminationReason() == 501) {
                    imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(148);
                } else if (ImsCallSessionImpl.this.isTerminationReasonPresent() || ImsCallSessionImpl.this.mCall.isTerminated()) {
                    imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(1201);
                }
                ImsCallSessionImpl.this.mCallback.invokeHoldFailed(ImsCallSessionImpl.this, imsReasonInfoCreateImsReasonInfo);
            }
        }

        /* JADX WARN: Code duplicated, block: B:16:0x0033  */
        /* JADX WARN: Code duplicated, block: B:9:0x0025  */
        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            boolean z;
            int i;
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                boolean zIsLocalHoldToneEnforced = MtcCallUtils.isLocalHoldToneEnforced(suppInfo);
                if (zIsLocalHoldToneEnforced) {
                    int audioDirection = ImsCallSessionImpl.this.mCallProfile.getMediaProfile().getAudioDirection();
                    if (audioDirection == 0) {
                        zIsLocalHoldToneEnforced = false;
                        z = false;
                    } else if (audioDirection != 1) {
                        z = false;
                    } else {
                        int i2 = mediaInfo.audioDir;
                        if (i2 == 0) {
                            zIsLocalHoldToneEnforced = false;
                            z = false;
                        } else if (i2 == 1) {
                            z = true;
                        } else {
                            z = false;
                        }
                    }
                } else {
                    z = false;
                }
                boolean zIsRttChanged = ImsCallSessionImpl.this.isRttChanged(mediaInfo);
                boolean zIsConferenceExtended = ImsCallSessionImpl.this.isConferenceExtended(callInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                boolean z2 = ImsCallSessionImpl.this.updateCallTypeChangeCapability() ? true : zIsRttChanged;
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                int audioDirection2 = imsCallProfileCreateCallProfileFromCallInfo.getMediaProfile().getAudioDirection();
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                if (ImsTestMode.getInstance().getTestMode(ImsCallSessionImpl.this.mCallContext.getSlotId()).isLocalHoldToneEnabled()) {
                    ImsCallSessionImpl.log("LocalHoldTone :: testmode");
                    audioDirection2 = 0;
                }
                if (zIsLocalHoldToneEnforced) {
                    ImsCallSessionImpl.logi("LocalHoldTone :: enforced");
                    i = 0;
                } else {
                    i = audioDirection2;
                }
                ImsStreamMediaProfile mediaProfile = imsCallProfileCreateCallProfileFromCallInfo.getMediaProfile();
                imsCallProfileCreateCallProfileFromCallInfo.getMediaProfile().copyFrom(new ImsStreamMediaProfile(mediaProfile.getAudioQuality(), i, mediaProfile.getVideoQuality(), mediaProfile.getVideoDirection(), mediaProfile.getRttMode()));
                ImsCallSessionImpl.this.mCallback.invokeHoldReceived(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                if (!z) {
                    ImsCallSessionImpl.this.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MT.getCallOnHold());
                }
                if (z2) {
                    ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                }
                ImsCallSessionImpl.this.notifyCallSessionMultipartyStateChanged(zIsConferenceExtended);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumed(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallSessionImpl.this.mCallDetails.is(128) && ImsCallSessionImpl.this.mCallDetails.is(256)) {
                    ImsCallSessionImpl.this.mCallDetails.clear(128);
                    ImsCallSessionImpl.this.mCallDetails.clear(256);
                    if (ImsCallSessionImpl.this.mOperationFailReason != null) {
                        ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this.mTransferRequestedSession;
                        if (!imsCallSessionImpl.mIsEctConfirmationRequired) {
                            ImsCallSessionImpl.log("CallTransfer: Confirmation not required");
                        } else {
                            ImsCallSessionCallback imsCallSessionCallback = imsCallSessionImpl.mCallback;
                            ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                            imsCallSessionCallback.invokeCallSessionTransferFailed(imsCallSessionImpl2.mTransferRequestedSession, imsCallSessionImpl2.mOperationFailReason);
                        }
                        ImsCallSessionImpl.this.mOperationFailReason = null;
                    }
                    clearTransferRequestedSessionEctDetails();
                    return;
                }
                if (ImsCallSessionImpl.this.isCallFeatureSupported(4) && !ImsCallSessionImpl.this.mCallDetails.is(33554432)) {
                    ImsCallSessionImpl.logi("Ignore onCallResumed() by IncomingResume");
                    return;
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                boolean zIsRttChanged = ImsCallSessionImpl.this.isRttChanged(mediaInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl3 = ImsCallSessionImpl.this;
                imsCallSessionImpl3.updateCallExtraForHDVoice(imsCallSessionImpl3.mCallProfile, mediaInfo);
                if (ImsCallSessionImpl.this.isConferenceTransitionInProgress()) {
                    return;
                }
                ImsCallSessionImpl.this.mCallDetails.clear(33554432);
                ImsCallSessionImpl.this.updateCallTypeChangeCapability();
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeResumed(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                if (zIsRttChanged) {
                    ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumeFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallSessionImpl.this.mCallDetails.is(128) && ImsCallSessionImpl.this.mCallDetails.is(256)) {
                    ImsCallSessionImpl.this.getCallHandler().postDelayed(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl$MtcCallListenerProxy$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onCallResumeFailed$0();
                        }
                    }, 2000L);
                    return;
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                if (ImsCallSessionImpl.this.isConferenceTransitionInProgress()) {
                    return;
                }
                ImsCallSessionImpl.this.mCallDetails.clear(33554432);
                ImsReasonInfo imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(callReasonInfo);
                if (ImsCallSessionImpl.this.getTerminationReason() == 501) {
                    imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(148);
                } else if (ImsCallSessionImpl.this.isTerminationReasonPresent() || ImsCallSessionImpl.this.mCall.isTerminated()) {
                    imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(1201);
                }
                ImsCallSessionImpl.this.mCallback.invokeResumeFailed(ImsCallSessionImpl.this, imsReasonInfoCreateImsReasonInfo);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onCallResumeFailed$0() {
            ImsCallSessionImpl.this.mCall.resume(MtcCallUtils.createUnholdMedia(ImsCallSessionImpl.this.mCall.getCallInfo(), ImsCallSessionImpl.this.mCall.getMediaInfo(), ImsCallSessionImpl.this.isCallFeatureSupported(2)));
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                boolean zIsRttChanged = ImsCallSessionImpl.this.isRttChanged(mediaInfo);
                boolean zIsConferenceExtended = ImsCallSessionImpl.this.isConferenceExtended(callInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                if (ImsCallSessionImpl.this.updateCallTypeChangeCapability()) {
                    zIsRttChanged = true;
                }
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeResumeReceived(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MT.getCallRetrieved());
                if (zIsRttChanged) {
                    ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                }
                ImsCallSessionImpl.this.notifyCallSessionMultipartyStateChanged(zIsConferenceExtended);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallAutoUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                boolean zIsConferenceExtended = ImsCallSessionImpl.this.isConferenceExtended(callInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.notifyCallSessionMultipartyStateChanged(zIsConferenceExtended);
                onTtyModeReceived(mediaInfo.gttMode, false);
                ImsCallSessionImpl.this.updateLocalTtyMode();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                    if (ImsCallSessionImpl.this.mCallDetails.is(16777216)) {
                        onCallHeld(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    } else if (ImsCallSessionImpl.this.mCallDetails.is(33554432)) {
                        onCallResumed(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    }
                }
                boolean zIsConferenceExtended = ImsCallSessionImpl.this.isConferenceExtended(callInfo);
                onRttChanged(MtcCallUtils.isGttEnabled(mediaInfo.gttMode), MtcCallUtils.isGttEnabled(ImsCallSessionImpl.this.mCall.getMediaInfo().gttMode));
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                ImsCallSessionImpl.this.updateCallProfile(callInfo, mediaInfo);
                if (state == 5 && ImsCallSessionImpl.this.mVideoCallSession.isSessionModificationInProgress()) {
                    ImsCallSessionImpl.this.mVideoCallSession.receiveSessionModifyResponse(-1, mediaInfo);
                } else if (ImsCallSessionImpl.this.mVideoCallSession.isSessionModificationFinalizing()) {
                    ImsCallSessionImpl.this.mVideoCallSession.finalizeSessionModification();
                }
                ImsCallSessionImpl.this.clearProposedCallProfile();
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.notifyCallSessionMultipartyStateChanged(zIsConferenceExtended);
                onTtyModeReceived(mediaInfo.gttMode, false);
                ImsCallSessionImpl.this.updateLocalTtyMode();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallUpdateFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                    if (ImsCallSessionImpl.this.mCallDetails.is(16777216)) {
                        onCallHoldFailed(mtcCall, callReasonInfo);
                        return;
                    } else if (ImsCallSessionImpl.this.mCallDetails.is(33554432)) {
                        onCallResumeFailed(mtcCall, callReasonInfo);
                        return;
                    }
                }
                boolean zIs = ImsCallSessionImpl.this.mCallDetails.is(268435456);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (zIs) {
                    imsCallSessionImpl.mCallDetails.clear(268435456);
                    ImsCallSessionImpl.log("onCallUpdateFailed :: RTT_TURNING_ON is cleared");
                    ImsCallSessionImpl.this.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 2);
                } else if (imsCallSessionImpl.mCallDetails.is(536870912)) {
                    ImsCallSessionImpl.this.mCallDetails.clear(536870912);
                    ImsCallSessionImpl.log("onCallUpdateFailed :: RTT_TURNING_OFF is cleared");
                    ImsCallSessionImpl.this.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 2);
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state == 5 || state == 6) {
                    ImsCallSessionImpl.this.setState(4);
                }
                if (state == 5 && ImsCallSessionImpl.this.mVideoCallSession.isSessionModificationInProgress()) {
                    ImsCallSessionImpl.this.mVideoCallSession.receiveSessionModifyResponse(ImsCallUtils.getCodeFromCallReasonInfo(callReasonInfo.mCode), null);
                    ImsCallSessionImpl.this.clearProposedCallProfile();
                    return;
                }
                boolean zIsSessionModificationFinalizing = ImsCallSessionImpl.this.mVideoCallSession.isSessionModificationFinalizing();
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                if (zIsSessionModificationFinalizing) {
                    imsCallSessionImpl2.mVideoCallSession.finalizeSessionModification();
                    ImsCallSessionImpl.this.clearProposedCallProfile();
                } else {
                    imsCallSessionImpl2.clearProposedCallProfile();
                    ImsCallSessionImpl.this.mCallback.invokeUpdateFailed(ImsCallSessionImpl.this, ImsCallUtils.createImsReasonInfo(callReasonInfo));
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallUpdateReceived(MtcCall mtcCall, CallInfo callInfo, final MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallUpdateReceived :: slotId" + ImsCallSessionImpl.this.mCallContext.getSlotId());
                if (ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                    if (!mtcCall.isOnHeld() && MtcCallUtils.isHoldMediaOnVideoCallByRemoteEnd(mediaInfo, ImsCallSessionImpl.this.isCallFeatureSupported(2))) {
                        onVideoCallHoldReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    } else if (mtcCall.isOnHeld() && MtcCallUtils.isUnholdMediaOnVideoCallByRemoteEnd(mediaInfo)) {
                        onVideoCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    }
                }
                boolean zIsSessionModificationInProgress = ImsCallSessionImpl.this.mVideoCallSession.isSessionModificationInProgress();
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (zIsSessionModificationInProgress) {
                    imsCallSessionImpl.rejectSessionUpdateAsync(mtcCall, 1616, "onCallUpdateReceived :: SessionModification-InProgress");
                    return;
                }
                imsCallSessionImpl.setState(5);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mProposedCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mProposedCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.updateCallExtraForHDVoice(imsCallSessionImpl2.mProposedCallProfile, mediaInfo);
                if (ImsCallSessionImpl.this.isCallFeatureSupported(0)) {
                    ImsCallSessionImpl.this.mProposedCallProfile.setCallExtraInt("media_text_direction", mediaInfo.textDir);
                    ImsCallSessionImpl.this.mProposedCallProfile.setCallExtraInt("media_gtt_mode", mediaInfo.gttMode);
                }
                boolean zIsCallTypeChanged = ImsCallUtils.isCallTypeChanged(ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallSessionImpl imsCallSessionImpl3 = ImsCallSessionImpl.this;
                if (zIsCallTypeChanged) {
                    boolean zShouldUpdateVideoCapabilityBeforeModifyRequest = ImsCallSessionImpl.shouldUpdateVideoCapabilityBeforeModifyRequest(imsCallSessionImpl3.mCallProfile, ImsCallSessionImpl.this.mProposedCallProfile);
                    ImsCallSessionImpl imsCallSessionImpl4 = ImsCallSessionImpl.this;
                    if (zShouldUpdateVideoCapabilityBeforeModifyRequest) {
                        imsCallSessionImpl4.mCallProfile.setCallExtraBoolean("call_mode_changeable", true);
                        ImsCallSessionImpl.this.updateCallTypeChangeCapability();
                        ImsCallSessionCallback imsCallSessionCallback = ImsCallSessionImpl.this.mCallback;
                        ImsCallSessionImpl imsCallSessionImpl5 = ImsCallSessionImpl.this;
                        imsCallSessionCallback.invokeUpdated(imsCallSessionImpl5, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallSessionImpl5.mCallProfile));
                        ImsCallSessionImpl.log("onCallUpdateReceived :: delay the video upgradeto sync video capability with the call framework");
                        ImsCallSessionImpl.this.getCallHandler().postDelayed(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl$MtcCallListenerProxy$$ExternalSyntheticLambda1
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$onCallUpdateReceived$1(mediaInfo);
                            }
                        }, 100L);
                        return;
                    }
                    imsCallSessionImpl4.mVideoCallSession.receiveSessionModifyRequest(1, mediaInfo);
                    return;
                }
                if (ImsCallUtils.isVideoProfileChanged(imsCallSessionImpl3.mCallProfile, callInfo, mediaInfo)) {
                    ImsCallSessionImpl.this.mVideoCallSession.receiveSessionModifyRequest(2, mediaInfo);
                    return;
                }
                if (MtcCallUtils.isGttEnabled(mediaInfo.gttMode) && !MtcCallUtils.isGttEnabled(ImsCallSessionImpl.this.mCall.getMediaInfo().gttMode)) {
                    ImsCallSessionImpl.log("onCallUpdateReceived :: RTT upgrade request");
                    ImsCallSessionCallback imsCallSessionCallback2 = ImsCallSessionImpl.this.mCallback;
                    ImsCallSessionImpl imsCallSessionImpl6 = ImsCallSessionImpl.this;
                    imsCallSessionCallback2.invokeRttModifyRequestReceived(imsCallSessionImpl6, imsCallSessionImpl6.mProposedCallProfile);
                    return;
                }
                if (!MtcCallUtils.isGttEnabled(mediaInfo.gttMode) && MtcCallUtils.isGttEnabled(ImsCallSessionImpl.this.mCall.getMediaInfo().gttMode)) {
                    ImsCallSessionImpl.log("onCallUpdateReceived :: RTT downgrade request");
                    try {
                        ImsCallSessionImpl.logi("Voice call is automatically accepted (RTT)");
                        ImsCallSessionImpl.this.sendRttModifyResponse(false);
                        ImsCallSessionCallback imsCallSessionCallback3 = ImsCallSessionImpl.this.mCallback;
                        ImsCallSessionImpl imsCallSessionImpl7 = ImsCallSessionImpl.this;
                        imsCallSessionCallback3.invokeUpdated(imsCallSessionImpl7, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallSessionImpl7.mCallProfile));
                        return;
                    } catch (Throwable th) {
                        ImsCallSessionImpl.loge("onCallUpdateReceived: " + th.toString());
                        return;
                    }
                }
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.updateCallExtraForHDVoice(imsCallProfileCreateCallProfileFromCallInfo, mediaInfo);
                ImsCallSessionImpl.this.mCallback.invokeUpdateReceived(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onCallUpdateReceived$1(MediaInfo mediaInfo) {
            ImsCallSessionImpl.this.mVideoCallSession.receiveSessionModifyRequest(1, mediaInfo);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallUpdateResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (mtcCall.isOnHeld()) {
                    if (ImsCallUtils.isVoiceCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                        onVoiceCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    } else if (ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                        onVideoCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                        return;
                    }
                }
                ImsCallSessionImpl.this.rejectSessionUpdateAsync(mtcCall, 1616, "onCallUpdateResumeReceived");
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallIncomingReceived(MtcCall mtcCall, IncomingMtcCall incomingMtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsStreamMediaProfile mediaProfile = ImsCallSessionImpl.this.mLocalCallProfile.getMediaProfile();
                int videoQuality = mediaProfile.getVideoQuality();
                ImsCallSessionImpl.this.initCallProfile(ImsCallUtils.createCallProfileFromIncomingCallInfo(ImsCallSessionImpl.this.mCallContext, incomingMtcCall));
                int mediaCapabilities = ImsCallSessionImpl.this.mCallContext.getMediaCapabilities(ImsCallSessionImpl.this.mCallProfile.getCallType(), 1);
                if (ImsCallUtils.isVideoCall(ImsCallSessionImpl.this.mCallProfile.getCallType())) {
                    videoQuality = ImsCallSessionImpl.this.mCallContext.getMediaCapabilities(ImsCallSessionImpl.this.mCallProfile.getCallType(), 2);
                }
                ImsCallSessionImpl.this.mLocalCallProfile.getMediaProfile().copyFrom(new ImsStreamMediaProfile(mediaCapabilities, mediaProfile.getAudioDirection(), videoQuality, mediaProfile.getVideoDirection(), mediaProfile.getRttMode()));
                ImsCallSessionImpl.this.mCT.updateCallState(ImsCallSessionImpl.this, 10, null);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallInfoChanged(MtcCall mtcCall, CallInfo callInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallInfoChanged");
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, ImsCallSessionImpl.this.mCall.getMediaInfo());
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, ImsCallUtils.getSanitizedCallProfileForVideoDirection(imsCallProfileCreateCallProfileFromCallInfo));
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTransferred(MtcCall mtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallTransferred callId=" + ImsCallSessionImpl.this.getCallId());
                ImsCallSessionImpl.this.mTransferTargetSession.mCallDetails.clear(128);
                ImsCallSessionImpl.this.mTransferTargetSession.mCallDetails.clear(256);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (!imsCallSessionImpl.mIsEctConfirmationRequired) {
                    ImsCallSessionImpl.log("CallTransfer: Confirmation not required");
                } else {
                    imsCallSessionImpl.mCallback.invokeCallSessionTransferred(ImsCallSessionImpl.this);
                }
                clearTransferTargetSessionEctDetails();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTransferFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallTransferFailed callId=" + ImsCallSessionImpl.this.getCallId());
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (imsCallSessionImpl.mTransferRequestedSession != null) {
                    imsCallSessionImpl.mTransferRequestedSession = null;
                    if (imsCallSessionImpl.mCallDetails.is(128) && ImsCallSessionImpl.this.mCall.isOnHold() && ImsCallSessionImpl.this.mCallDetails.is(256)) {
                        ImsCallSessionImpl.this.mCall.resume(MtcCallUtils.createUnholdMedia(ImsCallSessionImpl.this.mCall.getCallInfo(), ImsCallSessionImpl.this.mCall.getMediaInfo(), ImsCallSessionImpl.this.isCallFeatureSupported(2)));
                        return;
                    }
                    return;
                }
                ImsReasonInfo imsReasonInfoCreateImsReasonInfo = ImsCallUtils.createImsReasonInfo(callReasonInfo);
                if (ImsCallSessionImpl.this.mTransferTargetSession.mCallDetails.is(128)) {
                    MtcCall mtcCall2 = ImsCallSessionImpl.this.mTransferTargetSession.mCall;
                    if (mtcCall2.isOnHold() && ImsCallSessionImpl.this.mTransferTargetSession.mCallDetails.is(256)) {
                        ImsCallSessionImpl.this.mOperationFailReason = imsReasonInfoCreateImsReasonInfo;
                        mtcCall2.resume(MtcCallUtils.createUnholdMedia(mtcCall2.getCallInfo(), mtcCall2.getMediaInfo(), ImsCallSessionImpl.this.isCallFeatureSupported(2)));
                    }
                }
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                if (!imsCallSessionImpl2.mIsEctConfirmationRequired) {
                    ImsCallSessionImpl.log("CallTransfer: Confirmation not required");
                } else {
                    imsCallSessionImpl2.mCallback.invokeCallSessionTransferFailed(ImsCallSessionImpl.this, imsReasonInfoCreateImsReasonInfo);
                }
                clearTransferTargetSessionEctDetails();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTransferReceived(MtcCall mtcCall, MtcCall mtcCall2, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (mtcCall2 != null) {
                    mtcCall2.setListener(ImsCallSessionImpl.this.mListenerProxy);
                    MtcCall.setListener(mtcCall2, ImsCallSessionImpl.this.mConferenceListenerProxy);
                    ImsCallSessionImpl.this.mCall.setListener(null);
                    MtcCall.setListener(ImsCallSessionImpl.this.mCall, null);
                    ImsCallSessionImpl.this.mVideoCallProvider.updateMediaSession(mtcCall2.getMediaSession());
                    MtcCall mtcCall3 = ImsCallSessionImpl.this.mCall;
                    ImsCallSessionImpl.this.mCall = mtcCall2;
                    mtcCall3.setListener(null);
                }
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mLocalCallProfile, callInfo);
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.updateCallExtraForHDVoice(imsCallSessionImpl2.mLocalCallProfile, null);
                ImsCallSessionImpl.this.mCallback.invokeUpdated(ImsCallSessionImpl.this, imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.mCallback.invokeSuppServiceReceived(ImsCallSessionImpl.this, ImsSuppServiceUtils.MT.getForwardedCall(0, null, null));
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallInfoUpdated(MtcCall mtcCall, int i, String str, int i2, boolean z) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.log("onCallInfoUpdated :: type=" + i + ", strValue=" + str + ", intValue=" + i2 + ", boolValue=" + z);
                if (i == 11) {
                    ImsCallSessionImpl.this.mCallback.invokeUssdMessageReceived(ImsCallSessionImpl.this, i2, str);
                    return;
                }
                if (i == 12 || i == 13) {
                    if (ImsCallSessionImpl.this.mVideoCallSession != null) {
                        ImsCallSessionImpl.this.mVideoCallSession.handleCallSessionEvent(i);
                    }
                } else if (i == 14) {
                    ImsCallSessionImpl.this.mCallback.invokeDtmfReceived(ImsCallSessionImpl.this, str.charAt(0));
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallRttMessageReceived(MtcCall mtcCall, String str) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (!ImsCallSessionImpl.this.mCallProfile.getMediaProfile().isRttCall()) {
                    ImsCallSessionImpl.loge("onCallRttMessageReceived :: not RTT call. ignore");
                } else {
                    ImsCallSessionImpl.this.mCallback.invokeRttMessageReceived(ImsCallSessionImpl.this, str);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallRttAudioIndication(MtcCall mtcCall, boolean z) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                if (!ImsCallSessionImpl.this.mCallProfile.getMediaProfile().isRttCall()) {
                    ImsCallSessionImpl.loge("onCallRttAudioIndication :: not RTT call. ignore");
                    return;
                }
                ImsStreamMediaProfile mediaProfile = ImsCallSessionImpl.this.mCallProfile.getMediaProfile();
                ImsStreamMediaProfile imsStreamMediaProfile = new ImsStreamMediaProfile(mediaProfile.getAudioQuality(), mediaProfile.getAudioDirection(), mediaProfile.getVideoQuality(), mediaProfile.getVideoDirection(), mediaProfile.getRttMode());
                imsStreamMediaProfile.setReceivingRttAudio(z);
                ImsCallSessionImpl.this.mCallback.invokeRttAudioIndicatorChanged(ImsCallSessionImpl.this, imsStreamMediaProfile);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onAudioSessionOpened(MtcCall mtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.logi("onAudioSessionOpened");
                ImsCallSessionImpl.this.mCallDetails.set(4096);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onAudioSessionClosed(MtcCall mtcCall) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.logi("onAudioSessionClosed");
                if (ImsCallSessionImpl.this.mCallDetails.is(4096)) {
                    ImsCallSessionImpl.this.mCallDetails.clear(4096);
                    if (ImsCallSessionImpl.this.getState() == 8 && !ImsCallSessionImpl.this.mCallDetails.is(Integer.MIN_VALUE) && ImsCallSessionImpl.this.isCacheCallEndReasonPresent()) {
                        ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                        imsCallSessionImpl.notifyCallEnd(imsCallSessionImpl.mCacheCallEndReason);
                    }
                    if (ImsCallSessionImpl.this.mCallDetails.is(32) && !ImsCallSessionImpl.this.mCallDetails.is(8)) {
                        ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                        imsCallSessionImpl2.closeSessionWithDelay(imsCallSessionImpl2, 500L);
                    }
                }
                if (ImsCallSessionImpl.this.isConferenceTransitionInProgress() && ImsCallSessionImpl.this.isImplicitTerminatedCondition()) {
                    ImsCallSessionImpl.this.clearConferenceProxy();
                    ImsCallSessionImpl.this.mConferenceListenerProxy.closeMtcCallIfSessionTerminatedOnConference(ImsCallSessionImpl.this.mCall);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallQualityChanged(MtcCall mtcCall, CallQuality callQuality) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall) && !ImsCallSessionImpl.this.mCallDetails.is(32)) {
                ImsCallSessionImpl.this.mCallback.invokeCallQualityChanged(callQuality);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallRtpHeaderExtensionsReceived(MtcCall mtcCall, Set set) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.logi("onCallRtpHeaderExtensionsReceived");
                ImsCallSessionImpl.this.mCallback.invokeRtpHeaderExtensionsReceived(set);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onTriggerAnbrQueryReceived(MtcCall mtcCall, int i, int i2, int i3) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.logi("onTriggerAnbrQueryReceived");
                ImsCallSessionImpl.this.mCallback.invokeSendAnbrQuery(i, i2, i3);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onNotifyIncomingDtmfReceived(MtcCall mtcCall, int i) {
            if (mtcCall.equals(ImsCallSessionImpl.this.mCall)) {
                ImsCallSessionImpl.logi("onNotifyIncomingDtmfReceived");
                ImsCallSessionImpl.this.mCallback.invokeDtmfReceived(ImsCallSessionImpl.this, ImsCallUtils.convertIntToDtmfDigit(i));
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTransferRequestedSessionEctDetails() {
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this.mTransferRequestedSession;
            if (imsCallSessionImpl != null) {
                imsCallSessionImpl.mTransferTargetNumber = null;
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                ImsCallSessionImpl imsCallSessionImpl3 = imsCallSessionImpl2.mTransferRequestedSession;
                imsCallSessionImpl3.mIsEctConfirmationRequired = false;
                imsCallSessionImpl3.mTransferTargetSession = null;
                imsCallSessionImpl2.mTransferRequestedSession = null;
            }
        }

        private void clearTransferTargetSessionEctDetails() {
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            if (imsCallSessionImpl.mTransferTargetSession != null) {
                imsCallSessionImpl.mIsEctConfirmationRequired = false;
                imsCallSessionImpl.mTransferTargetNumber = null;
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.mTransferTargetSession.mTransferRequestedSession = null;
                imsCallSessionImpl2.mTransferTargetSession = null;
            }
        }

        private void onVideoCallHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ImsCallSessionImpl.logi("onVideoCallHoldReceived");
            mtcCall.accept(MtcCallInfo.getCallType(callInfo), mediaInfo);
            onCallHoldReceived(mtcCall, callInfo, mediaInfo, suppInfo);
        }

        private void onVideoCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ImsCallSessionImpl.logi("onVideoCallResumeReceived");
            if (mtcCall.isOnHold()) {
                ImsCallSessionImpl.log("onVideoCallResumeReceived :: on-hold");
            } else if (ImsCallSessionImpl.this.mVideoCallSession != null && !ImsCallSessionImpl.this.mVideoCallSession.isCameraOn()) {
                int i = mediaInfo.videoDir;
                if (i == 3) {
                    if (ImsCallSessionImpl.this.mVideoCallSession.isMultitaskingState()) {
                        ImsCallSessionImpl.log("onVideoCallResumeReceived :: inactive");
                        mediaInfo.videoDir = 0;
                    } else {
                        ImsCallSessionImpl.log("onVideoCallResumeReceived :: recvonly");
                        mediaInfo.videoDir = 1;
                    }
                } else if (i == 2) {
                    ImsCallSessionImpl.log("onVideoCallResumeReceived :: call type is changed");
                    MtcCallInfo.setCallType(callInfo, 1);
                    mediaInfo.videoDir = 3;
                }
            } else if (ImsCallSessionImpl.this.mVideoCallSession != null && ImsCallSessionImpl.this.mVideoCallSession.isMultitaskingState()) {
                ImsCallSessionImpl.log("onVideoCallResumeReceived :: inactive by multitasking");
                mediaInfo.videoDir = 0;
            }
            mtcCall.accept(MtcCallInfo.getCallType(callInfo), mediaInfo);
            if (MtcCallInfo.getCallType(callInfo) == 1) {
                mediaInfo.videoQuality = 0;
                mediaInfo.videoDir = -1;
            }
            onCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
        }

        private void onVoiceCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ImsCallSessionImpl.logi("onVoiceCallResumeReceived");
            if (mtcCall.isOnHold()) {
                if (ImsCallSessionImpl.this.isCallFeatureSupported(1)) {
                    mediaInfo.audioDir = 0;
                } else {
                    int i = mediaInfo.audioDir;
                    if (i == 3) {
                        mediaInfo.audioDir = 2;
                    } else if (i == 1) {
                        mediaInfo.audioDir = 0;
                    }
                }
            }
            mtcCall.accept(MtcCallInfo.getCallType(callInfo), mediaInfo);
            onCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
        }

        private void onTtyModeReceived(int i, boolean z) {
            if (ImsCallSessionImpl.this.isCallFeatureSupported(0)) {
                if (!z) {
                    if (ImsCallSessionImpl.this.mCallProfile.getCallExtraInt("media_gtt_mode", -1) == i) {
                        return;
                    }
                } else if (!MtcCallUtils.isGttEnabled(i)) {
                    return;
                }
                ImsCallSessionImpl.this.mCallProfile.setCallExtraInt("media_gtt_mode", i);
                ImsCallSessionImpl.logi("onTtyModeReceived :: mode=" + i);
                ImsCallSessionImpl.this.mCallback.invokeTtyModeReceived(ImsCallSessionImpl.this, ImsCallMediaUtils.getTtyModeFromMediaInfoToTelecom(i));
            }
        }

        private void onRttChanged(boolean z, boolean z2) {
            ImsCallSessionImpl.log("onRttChanged :: isRttOn=" + z + ", oldRttOn=" + z2);
            boolean zIs = ImsCallSessionImpl.this.mCallDetails.is(268435456);
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            if (zIs) {
                imsCallSessionImpl.mCallDetails.clear(268435456);
                ImsCallSessionImpl.log("onRttChanged :: RTT_TURNING_ON is cleared");
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                if (z) {
                    imsCallSessionImpl2.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 1);
                    return;
                } else {
                    imsCallSessionImpl2.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 5);
                    return;
                }
            }
            if (imsCallSessionImpl.mCallDetails.is(536870912)) {
                ImsCallSessionImpl.this.mCallDetails.clear(536870912);
                ImsCallSessionImpl.log("onRttChanged :: RTT_TURNING_OFF is cleared");
                ImsCallSessionImpl imsCallSessionImpl3 = ImsCallSessionImpl.this;
                if (!z) {
                    imsCallSessionImpl3.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 1);
                } else {
                    imsCallSessionImpl3.mCallback.invokeRttModifyResponseReceived(ImsCallSessionImpl.this, 5);
                }
            }
        }

        private boolean checkAndHandleConferenceOnCallTerminated(CallReasonInfo callReasonInfo) {
            if (MtcCallUtils.isCallTerminatedByJoiningConference(callReasonInfo.mCode) && !ImsCallSessionImpl.this.isTerminationReasonPresent()) {
                ImsCallSessionImpl.logi("CALL_MERGE :: ignore the TERMINATED event");
                ImsCallSessionImpl.this.setState(8);
                boolean zIsConferenceTransitionInProgress = ImsCallSessionImpl.this.isConferenceTransitionInProgress();
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (!zIsConferenceTransitionInProgress) {
                    ConferenceInfoHelper.setListenerForConferenceUser(imsCallSessionImpl.mCall.getCallConnectionId() + "", ImsCallSessionImpl.this.mCall.getConferenceUserId(), null);
                    ImsCallSessionImpl.this.notifyCallEnd(ImsCallUtils.createImsReasonInfo(callReasonInfo));
                    ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                    imsCallSessionImpl2.closeMtcCall(imsCallSessionImpl2.mCall);
                    return true;
                }
                imsCallSessionImpl.mCallDetails.set(16);
                return true;
            }
            if (!MtcCallUtils.isCallTerminatedByJoiningConference(callReasonInfo.mExtraCode)) {
                return false;
            }
            if (ImsCallSessionImpl.this.mTerminationReason != 510 && ImsCallSessionImpl.this.mTerminationReason != 108) {
                return false;
            }
            ImsCallSessionImpl.logi("CALL_MERGE :: Call state will be restored to ESTABLISHED");
            ImsCallSessionImpl.this.setState(4);
            ImsCallSessionImpl.this.mTerminationReason = ImsCallUtils.getCodeFromCallReasonInfo(callReasonInfo.mCode);
            return false;
        }

        private void checkAndHandleTransferOnCallTerminated(CallReasonInfo callReasonInfo) {
            if (MtcCallUtils.isCallTerminatedByCallForward(callReasonInfo)) {
                if (!ImsCallSessionImpl.this.isTerminationReasonPresent()) {
                    ImsCallSessionImpl.this.setTerminationReason(501);
                }
                ImsCallSessionImpl.logi("Call terminated by ECT");
            }
            ImsCallSessionImpl.this.mCallDetails.clear(128);
            ImsCallSessionImpl.this.mCallDetails.clear(256);
            ImsCallSessionImpl.this.mTransferTargetNumber = null;
            ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
            imsCallSessionImpl.mIsEctConfirmationRequired = false;
            imsCallSessionImpl.mTransferRequestedSession = null;
            imsCallSessionImpl.mTransferTargetSession = null;
        }

        private void checkAndNotifyCallOperationFailureOnCallTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            MtcConference conference;
            if (ImsCallSessionImpl.this.mCallDetails.is(16777216)) {
                onCallHoldFailed(mtcCall, callReasonInfo);
                return;
            }
            if (ImsCallSessionImpl.this.mCallDetails.is(33554432)) {
                onCallResumeFailed(mtcCall, callReasonInfo);
                return;
            }
            if (!ImsCallSessionImpl.this.mCallDetails.is(67108864) || ImsCallSessionImpl.this.isConferenceTransitionInProgress()) {
                return;
            }
            ImsCallSessionImpl.log("Foreground call is terminated by user during call merge");
            ImsCallSessionImpl.this.mCallDetails.clear(67108864);
            ImsConferenceHelper imsConferenceHelper = ImsConferenceHelper.getInstance();
            ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) imsConferenceHelper.getTransientConferenceSession();
            imsConferenceHelper.setTransientConferenceSession(null);
            ConferenceInfoHelper.removeConferenceUser(ImsCallSessionImpl.this.mCall.getCallId(), ImsCallSessionImpl.this.mCall.getConferenceUserId());
            ImsCallSessionImpl.this.notifyCallSessionMergeFailed(ImsCallUtils.createImsReasonInfo(callReasonInfo));
            if (imsCallSessionImpl != null) {
                imsCallSessionImpl.closeInternal(imsCallSessionImpl);
                return;
            }
            ImsCallSessionImpl imsCallSessionImpl2 = (ImsCallSessionImpl) imsConferenceHelper.getBackgroundSession();
            if (imsCallSessionImpl2 == null || ImsCallSessionImpl.this == imsCallSessionImpl2 || (conference = MtcCall.getConference(imsCallSessionImpl2.mCall)) == null) {
                return;
            }
            imsCallSessionImpl2.mConferenceListenerProxy.onCallMergeFailed(conference, callReasonInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearProposedCallProfile() {
        ImsCallProfile imsCallProfile = new ImsCallProfile(1, 1);
        this.mProposedCallProfile = imsCallProfile;
        imsCallProfile.setCallerNumberVerificationStatus(0);
    }

    public class MtcConferenceListenerProxy extends MtcConference.Listener implements ConferenceInfo.User.Listener {
        private int mSlotId = 0;
        private boolean mIsConferenceHost = false;
        private ImsCallSessionImpl mCallSession = null;

        protected MtcConferenceListenerProxy() {
        }

        public void closeSession() {
            ImsCallSessionImpl imsCallSessionImpl = this.mCallSession;
            if (imsCallSessionImpl != null) {
                imsCallSessionImpl.closeInternal(imsCallSessionImpl);
                this.mCallSession = null;
            }
        }

        public void setConferenceAttributes(int i, boolean z, ImsCallSessionImpl imsCallSessionImpl) {
            this.mSlotId = i;
            this.mIsConferenceHost = z;
            this.mCallSession = imsCallSessionImpl;
        }

        @Override // com.android.imsstack.enabler.mtc.ConferenceInfo.User.Listener
        public void onConferenceUserStatusUpdated(ConferenceInfo.User user) {
            if (ImsCallSessionImpl.DBG) {
                ImsCallSessionImpl.log("onConferenceUserStatusUpdated: " + user);
            }
            if ("disconnected".equals(user.getStatus())) {
                ImsCallConnectionIds.remove(this.mSlotId, user.getCallConnectionId());
                if (this.mIsConferenceHost) {
                    ImsCallSessionImpl.log("Peer participant of conference host dropped");
                    ImsCallSessionImpl.this.setCallConnectionId(0);
                    this.mCallSession.mCallDetails.set(32);
                    ImsCallSessionImpl imsCallSessionImpl = this.mCallSession;
                    imsCallSessionImpl.closeSessionWithDelay(imsCallSessionImpl, 500L);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallProxyMerge(MtcConference mtcConference, MtcConference mtcConference2, MtcConference mtcConference3) {
            if (mtcConference2.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                MtcCall mtcCall = (MtcCall) mtcConference.getParent();
                MtcCall mtcCall2 = (MtcCall) mtcConference2.getParent();
                MtcCall mtcCall3 = (MtcCall) mtcConference3.getParent();
                ImsCallSessionImpl.log("onCallProxyMerge :: host=" + mtcCall2 + ", peer=" + mtcCall3);
                if (!mtcCall2.isConference()) {
                    ConferenceInfoHelper.setAnonymousId(1);
                    mtcCall2.updateConferenceUserId(null);
                    mtcCall3.updateConferenceUserId(null);
                    ConferenceInfoHelper.addConferenceUser(mtcCall.getCallId(), mtcCall2.getConferenceUserId(), mtcCall2.getCallExtraInt("call_connection_id", 0));
                    ConferenceInfoHelper.addConferenceUser(mtcCall.getCallId(), mtcCall3.getConferenceUserId(), mtcCall3.getCallExtraInt("call_connection_id", 0));
                } else {
                    if (ConferenceInfoHelper.isConferenceUserRemovable(mtcCall3.getConferenceUserId())) {
                        ConferenceInfoHelper.removeConferenceUser(null, mtcCall3.getConferenceUserId());
                    }
                    ConferenceInfoHelper.addConferenceUser(mtcCall2.getCallId(), mtcCall3.getConferenceUserId(), mtcCall3.getCallExtraInt("call_connection_id", 0));
                }
                ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(mtcCall.getCallId());
                if (conferenceInfo != null && !mtcCall2.isConference()) {
                    conferenceInfo.updateUser(mtcCall2.getCallId(), mtcCall2.getConferenceUserId(), "dialing-in");
                }
                if (conferenceInfo != null) {
                    conferenceInfo.updateUser(mtcCall3.getCallId(), mtcCall3.getConferenceUserId(), "dialing-in");
                }
                if (!ImsCallSessionImpl.this.isCallFeatureSupported(7) || mtcCall2.isConference()) {
                    return;
                }
                String conferenceUserId = mtcCall2.getConferenceUserId();
                String conferenceUserId2 = mtcCall3.getConferenceUserId();
                if (conferenceUserId == null || !conferenceUserId.startsWith("anonymous") || conferenceUserId2 == null || !conferenceUserId2.startsWith("anonymous")) {
                    return;
                }
                ImsCallSessionImpl.log("notifyCallSessionConferenceStateUpdated");
                ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated(mtcCall.getCallId());
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallProxyExtendToConference(MtcConference mtcConference, MtcConference mtcConference2, String[] strArr) {
            if (mtcConference2.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                MtcCall mtcCall = (MtcCall) mtcConference.getParent();
                MtcCall mtcCall2 = (MtcCall) mtcConference2.getParent();
                ImsCallSessionImpl.log("onCallProxyExtendToConference :: host=" + mtcCall2);
                ConferenceInfoHelper.addConferenceUser(mtcCall.getCallId(), mtcCall2.getConferenceUserId(), 0);
                ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(mtcCall.getCallId());
                if (conferenceInfo != null) {
                    conferenceInfo.updateUser(mtcCall2.getCallId(), mtcCall2.getConferenceUserId(), "connected");
                    if (strArr != null) {
                        for (String str : strArr) {
                            conferenceInfo.addUserForInterimStatus(0, str, "pending", 0, 0);
                        }
                    }
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallMergeStarted(MtcConference mtcConference, MtcConference mtcConference2, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall)) && mtcConference2 != null) {
                ImsCallSessionImpl.logi("onCallMergeStarted :: " + ImsCallSessionImpl.this.mCall);
                MtcCall mtcCall = (MtcCall) mtcConference2.getParent();
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl imsCallSessionImplCreateNewCallSession = ImsCallSessionImpl.this.createNewCallSession(mtcCall, imsCallProfileCreateCallProfileFromCallInfo);
                imsCallSessionImplCreateNewCallSession.setState(3);
                ImsCallSessionImpl.this.mCT.updateCallState(imsCallSessionImplCreateNewCallSession, 1, null);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsConferenceHelper.getInstance().setTransientConferenceSession(imsCallSessionImplCreateNewCallSession);
                ImsCallSessionImpl.this.mCallback.invokeMergeStarted(ImsCallSessionImpl.this, imsCallSessionImplCreateNewCallSession, imsCallProfileCreateCallProfileFromCallInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallMerged(MtcConference mtcConference, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo, UsersInfo usersInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.logi("onCallMerged :: " + ImsCallSessionImpl.this.mCall);
                ImsCallSessionImpl transientConferenceSession = getTransientConferenceSession();
                updateCallDetailsForNonConferenceSession(transientConferenceSession, callInfo, mediaInfo);
                UsersInfo conferenceParticipants = (ImsCallSessionImpl.this.mCall.isConference() || ImsCallSessionImpl.this.isFirstCallMergeInitiator()) ? ImsCallSessionImpl.this.mConferenceProxy.getConferenceParticipants() : null;
                ImsCallSessionImpl.this.mCallDetails.clear(67108864);
                if (!ImsCallSessionImpl.this.mCallDetails.is(4096) || ImsCallSessionImpl.this.mCall.isConference()) {
                    ImsCallSessionImpl.this.clearConferenceProxy();
                }
                int state = ImsCallSessionImpl.this.getState();
                if (state != 7 && state != 8) {
                    ImsCallSessionImpl.this.setState(4);
                    if (!ImsCallSessionImpl.this.mCall.isConference()) {
                        ImsCallSessionImpl.this.mCallDetails.set(8);
                        ImsCallSessionImpl.this.setState(8);
                    }
                }
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (transientConferenceSession != null) {
                    updateConferenceSession(imsCallSessionImpl, transientConferenceSession, usersInfo, conferenceParticipants);
                    ImsCallSessionImpl.logi("Conference participants notified in initial merge");
                    ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated(transientConferenceSession.getMtcCall().getCallId());
                    ImsCallSessionImpl.this.mCallback.invokeMergeComplete(ImsCallSessionImpl.this, transientConferenceSession);
                } else if (imsCallSessionImpl.mCall.isConference()) {
                    ImsCallSessionImpl.this.updateCallProfile(callInfo, mediaInfo);
                    ImsCallSessionImpl.this.mCallback.invokeMergeComplete(ImsCallSessionImpl.this, null);
                    updateConferenceSession(ImsCallSessionImpl.this, transientConferenceSession, usersInfo, conferenceParticipants);
                }
                closeMtcCallIfSessionTerminatedOnConference(ImsCallSessionImpl.this.mCall);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallMergeFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.logi("onCallMergeFailed :: " + ImsCallSessionImpl.this.mCall);
                boolean z = true;
                ImsCallSessionImpl imsCallSessionImpl = null;
                if (ImsCallSessionImpl.this.isFirstCallMergeInitiator()) {
                    ImsConferenceHelper imsConferenceHelper = ImsConferenceHelper.getInstance();
                    ImsCallSessionImpl imsCallSessionImpl2 = (ImsCallSessionImpl) imsConferenceHelper.getTransientConferenceSession();
                    imsConferenceHelper.setTransientConferenceSession(null);
                    imsCallSessionImpl = imsCallSessionImpl2;
                } else if (!ImsCallSessionImpl.this.mCall.isConference()) {
                    z = false;
                }
                ConferenceInfoHelper.removeConferenceUser(ImsCallSessionImpl.this.mCall.getCallId(), ImsCallSessionImpl.this.mCall.getConferenceUserId());
                ImsCallSessionImpl.this.mCallDetails.clear(67108864);
                ImsCallSessionImpl.this.clearConferenceProxy();
                if (ImsCallSessionImpl.this.mCall.isConference()) {
                    ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated();
                }
                if (z) {
                    ImsCallSessionImpl.this.notifyCallSessionMergeFailed(ImsCallUtils.createImsReasonInfo(callReasonInfo));
                }
                closeMtcCallIfSessionTerminatedOnConference(ImsCallSessionImpl.this.mCall);
                if (imsCallSessionImpl != null) {
                    imsCallSessionImpl.closeInternal(imsCallSessionImpl);
                }
                int terminationReason = ImsCallSessionImpl.this.getTerminationReason();
                if (ImsCallSessionImpl.this.mCall.isConference() || ImsCallSessionImpl.this.getState() != 8) {
                    return;
                }
                if ((terminationReason == 108 || terminationReason == 510) && !ImsCallSessionImpl.this.mCallDetails.is(Integer.MIN_VALUE)) {
                    ImsCallSessionImpl.this.notifyCallEnd(ImsCallUtils.createImsReasonInfo(501, "Call disconnected by merge-failed"));
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceExtended(MtcConference mtcConference, long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.clearConferenceProxy();
                ImsCallSessionImpl.this.setState(4);
                MtcCall mtcCall = ImsCallSessionImpl.this.getMtcCall(j);
                if (mtcCall != null) {
                    mtcCall.setListener(ImsCallSessionImpl.this.mListenerProxy);
                    MtcCall.setListener(mtcCall, ImsCallSessionImpl.this.mConferenceListenerProxy);
                    ImsCallSessionImpl.this.mCall.setListener(null);
                    MtcCall.setListener(ImsCallSessionImpl.this.mCall, null);
                    ImsCallSessionImpl.this.mVideoCallProvider.updateMediaSession(mtcCall.getMediaSession());
                    final MtcCall mtcCall2 = ImsCallSessionImpl.this.mCall;
                    ImsCallSessionImpl.this.mCall = mtcCall;
                    mtcCall2.setListener(null);
                    if (!closeMtcCallIfSessionTerminatedOnConference(mtcCall2)) {
                        ImsCallSessionImpl.this.postAndRunTask(new Runnable(this) { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.MtcConferenceListenerProxy.1
                            @Override // java.lang.Runnable
                            public void run() {
                                mtcCall2.terminate(0);
                            }
                        });
                    }
                }
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mLocalCallProfile, callInfo);
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.updateCallExtraForHDVoice(imsCallSessionImpl2.mLocalCallProfile, null);
                ImsCallSessionImpl.this.mCallback.invokeConferenceExtended(ImsCallSessionImpl.this, null, imsCallProfileCreateCallProfileFromCallInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceExtendFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.clearConferenceProxy();
                boolean zIs = ImsCallSessionImpl.this.mCallDetails.is(16);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                if (zIs) {
                    imsCallSessionImpl.mCallDetails.clear(16);
                    ImsCallSessionImpl.this.notifyCallEnd(ImsCallUtils.createImsReasonInfo(510, "Call disconnected by merge-failed"));
                    return;
                }
                imsCallSessionImpl.setState(4);
                ImsCallSessionImpl.this.mCallback.invokeConferenceExtendFailed(ImsCallSessionImpl.this, ImsCallUtils.createImsReasonInfo(callReasonInfo));
                ImsCallSessionCallback imsCallSessionCallback = ImsCallSessionImpl.this.mCallback;
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionCallback.invokeConferenceStateUpdated(imsCallSessionImpl2, imsCallSessionImpl2.getImsConferenceState());
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceExtendReceived(MtcConference mtcConference, long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                MtcCall mtcCall = ImsCallSessionImpl.this.getMtcCall(j);
                if (mtcCall != null) {
                    mtcCall.setListener(ImsCallSessionImpl.this.mListenerProxy);
                    MtcCall.setListener(mtcCall, ImsCallSessionImpl.this.mConferenceListenerProxy);
                    ImsCallSessionImpl.this.mCall.setListener(null);
                    MtcCall.setListener(ImsCallSessionImpl.this.mCall, null);
                    ImsCallSessionImpl.this.mVideoCallProvider.updateMediaSession(mtcCall.getMediaSession());
                    final MtcCall mtcCall2 = ImsCallSessionImpl.this.mCall;
                    ImsCallSessionImpl.this.mCall = mtcCall;
                    mtcCall2.setListener(null);
                    ImsCallSessionImpl.this.postAndRunTask(new Runnable(this) { // from class: com.android.imsstack.imsservice.mmtel.ImsCallSessionImpl.MtcConferenceListenerProxy.2
                        @Override // java.lang.Runnable
                        public void run() {
                            mtcCall2.terminate(0);
                        }
                    });
                }
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, callInfo);
                ImsCallMediaUtils.updateCallProfileFromMediaInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mCallProfile, mediaInfo);
                ImsCallSessionImpl imsCallSessionImpl = ImsCallSessionImpl.this;
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.setCallInfo(imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallUtils.updateCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, ImsCallSessionImpl.this.mLocalCallProfile, callInfo);
                ImsCallSessionImpl imsCallSessionImpl2 = ImsCallSessionImpl.this;
                imsCallSessionImpl2.updateCallExtraForHDVoice(imsCallSessionImpl2.mLocalCallProfile, null);
                ImsCallSessionImpl.this.mCallback.invokeConferenceExtendReceived(ImsCallSessionImpl.this, null, imsCallProfileCreateCallProfileFromCallInfo);
                ImsCallSessionImpl.this.notifyCallSessionMultipartyStateChanged(true);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallInviteParticipantsRequestDelivered(MtcConference mtcConference) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.mCallback.invokeInviteParticipantsRequestDelivered(ImsCallSessionImpl.this);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallInviteParticipantsRequestFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.mCallback.invokeInviteParticipantsRequestFailed(ImsCallSessionImpl.this, ImsCallUtils.createImsReasonInfo(callReasonInfo));
                ConferenceInfoHelper.removeConferenceUsersOnInvitationFailed(ImsCallSessionImpl.this.mCall.getCallId());
                ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallRemoveParticipantsRequestDelivered(MtcConference mtcConference) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.mCallback.invokeRemoveParticipantsRequestDelivered(ImsCallSessionImpl.this);
                ConferenceInfoHelper.updateConferenceUsersOnRemoval(ImsCallSessionImpl.this.mCall.getCallId());
                ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated();
                ImsCallSessionImpl.this.removeConferenceUsersOnDisconnected();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallRemoveParticipantsRequestFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                ImsCallSessionImpl.this.mCallback.invokeRemoveParticipantsRequestFailed(ImsCallSessionImpl.this, ImsCallUtils.createImsReasonInfo(callReasonInfo));
                ConferenceInfoHelper.updateConferenceUsersOnRemoval(ImsCallSessionImpl.this.mCall.getCallId());
                ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated();
                ImsCallSessionImpl.this.removeConferenceUsersOnDisconnected();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceStateUpdated(MtcConference mtcConference, UsersInfo usersInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ImsCallSessionImpl.this.mCall))) {
                updateConferenceState(mtcConference, usersInfo, false, true);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean closeMtcCallIfSessionTerminatedOnConference(MtcCall mtcCall) {
            if (!ImsCallSessionImpl.this.mCallDetails.is(16) || ImsCallSessionImpl.this.mCallDetails.is(4096)) {
                return false;
            }
            ImsCallSessionImpl.this.closeMtcCall(mtcCall);
            ImsCallSessionImpl.this.mCallDetails.clear(16);
            return true;
        }

        private ImsCallSessionImpl getTransientConferenceSession() {
            if (ImsCallSessionImpl.this.mCall.isConference() || !ImsCallSessionImpl.this.isFirstCallMergeInitiator()) {
                return null;
            }
            return (ImsCallSessionImpl) ImsConferenceHelper.getInstance().getTransientConferenceSession();
        }

        private void updateCallDetailsForNonConferenceSession(ImsCallSessionImpl imsCallSessionImpl, CallInfo callInfo, MediaInfo mediaInfo) {
            if (ImsCallSessionImpl.this.mCall.isConference()) {
                return;
            }
            if (!ImsCallSessionImpl.this.isFirstCallMergeInitiator()) {
                ImsCallSessionImpl.this.mCallDetails.set(2);
                ConferenceInfoHelper.setListenerForConferenceUser(ImsCallSessionImpl.this.mCall.getCallConnectionId() + "", ImsCallSessionImpl.this.mCall.getConferenceUserId(), this);
                ImsCallSessionImpl.this.mConferenceListenerProxy.setConferenceAttributes(ImsCallSessionImpl.this.mCallContext.getSlotId(), false, null);
                return;
            }
            if (imsCallSessionImpl != null) {
                imsCallSessionImpl.mCallDetails.set(1024);
                imsCallSessionImpl.mCallDetails.set(64);
                imsCallSessionImpl.mCallDetails.set(4096);
                imsCallSessionImpl.setState(4);
                ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = ImsCallUtils.createCallProfileFromCallInfo(ImsCallSessionImpl.this.mCallContext, callInfo, mediaInfo);
                ImsCallSessionImpl.this.updateCallExtraForHDVoice(imsCallProfileCreateCallProfileFromCallInfo, mediaInfo);
                ImsCallUtils.setCallExtraIfPresent(ImsCallSessionImpl.this.mCallProfile, "android.telephony.ims.extra.CALL_NETWORK_TYPE", 0, imsCallProfileCreateCallProfileFromCallInfo);
                imsCallSessionImpl.initCallProfile(imsCallProfileCreateCallProfileFromCallInfo);
                imsCallSessionImpl.updateCallExtraForHDVoice(imsCallSessionImpl.mCallProfile, mediaInfo);
                imsCallSessionImpl.setCallConnectionId(ImsCallSessionImpl.this.getCallConnectionId());
                ImsCallSessionImpl.this.setCallConnectionId(0);
                ConferenceInfoHelper.setListenerForConferenceUser(ImsCallSessionImpl.this.mCall.getCallConnectionId() + "", ImsCallSessionImpl.this.mCall.getConferenceUserId(), imsCallSessionImpl.mConferenceListenerProxy);
                imsCallSessionImpl.mConferenceListenerProxy.setConferenceAttributes(ImsCallSessionImpl.this.mCallContext.getSlotId(), true, ImsCallSessionImpl.this);
            }
            ImsConferenceHelper.getInstance().setTransientConferenceSession(null);
            ImsCallSessionImpl.this.mCallDetails.set(4);
        }

        private void updateConferenceSession(ImsCallSessionImpl imsCallSessionImpl, ImsCallSessionImpl imsCallSessionImpl2, UsersInfo usersInfo, UsersInfo usersInfo2) {
            MtcConferenceListenerProxy mtcConferenceListenerProxy;
            MtcConference conference;
            boolean z;
            boolean z2 = false;
            if (imsCallSessionImpl2 != null) {
                mtcConferenceListenerProxy = imsCallSessionImpl2.mConferenceListenerProxy;
                conference = MtcCall.getConference(imsCallSessionImpl2.mCall);
                z = false;
            } else {
                if (imsCallSessionImpl.mCall == null || !imsCallSessionImpl.mCall.isConference()) {
                    mtcConferenceListenerProxy = null;
                    conference = null;
                } else {
                    MtcConferenceListenerProxy mtcConferenceListenerProxy2 = imsCallSessionImpl.mConferenceListenerProxy;
                    conference = MtcCall.getConference(imsCallSessionImpl.mCall);
                    mtcConferenceListenerProxy = mtcConferenceListenerProxy2;
                }
                z = true;
            }
            if (mtcConferenceListenerProxy == null || conference == null) {
                return;
            }
            Call parent = conference.getParent();
            if (parent != null) {
                parent.getCallExtraBoolean("conference_event", false);
            } else {
                z2 = true;
            }
            mtcConferenceListenerProxy.updateConferenceState(conference, usersInfo, z2, z);
            if (usersInfo2 != null) {
                ImsCallSessionImpl.logi("Cached conference participants updated");
                mtcConferenceListenerProxy.updateConferenceState(conference, usersInfo2, z2, z);
            }
        }

        private void updateConferenceState(MtcConference mtcConference, UsersInfo usersInfo, boolean z, boolean z2) {
            if (usersInfo == null) {
                return;
            }
            ImsCallSessionImpl.log("updateConferenceState :: call=" + mtcConference);
            int size = usersInfo.Users.size();
            if (size == 0) {
                ImsCallSessionImpl.log("No users in UsersInfo");
                return;
            }
            ConferenceInfo conferenceInfo = ConferenceInfoHelper.getConferenceInfo(ImsCallSessionImpl.this.mCall.getCallId());
            if (conferenceInfo == null) {
                ImsCallSessionImpl.loge("ConferenceInfo is null; " + ImsCallSessionImpl.this.mCall);
                return;
            }
            boolean z3 = false;
            for (int i = 0; i < size; i++) {
                UsersInfo.User user = (UsersInfo.User) usersInfo.Users.get(i);
                String callId = Call.getCallId(ImsCallSessionImpl.this.getMtcCall(user.callID), user.callID);
                if ((!z || !ConferenceInfo.isInterimUser(callId, user.target, user.userEntity, user.epEntity)) && ConferenceInfoHelper.updateConferenceUser(conferenceInfo, callId, user.target, user.userEntity, user.epEntity, user.displayName, ImsCallUtils.getStringFromUserStatus(user.status), MtcCallUtils.getSIPStatusCodeFromUserStatusCode(user.statusCode), ImsCallUtils.getDisconnectedCauseFromUserStatus(user.status))) {
                    z3 = true;
                }
            }
            if (z3 && z2) {
                ImsCallSessionImpl.this.notifyCallSessionConferenceStateUpdated();
                ImsCallSessionImpl.this.removeConferenceUsersOnDisconnected();
            }
        }
    }
}
