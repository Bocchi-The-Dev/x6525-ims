package com.android.imsstack.enabler.mtc;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.telephony.CallQuality;
import android.text.TextUtils;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.util.ImsArgs;
import com.android.imsstack.util.ImsLog;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class MtcCall extends Call implements ConferenceTracker {
    private static final boolean DBG = ImsLog.isDebuggable();
    protected AudioSessionListener mAudioListener;
    private final CallTracker mCT;
    private MtcCallInfo mCallInfo;
    private final MtcConference mConference;
    private IEmergencyCallFailureListener mEmergencyCallFailureListener;
    private final MessageHandler mHandler;
    boolean mJniCreated;
    private Listener mListener;
    private MediaInfo mMediaInfo;
    protected MtcMediaSession mMediaSession;
    private MtcJniProxy mMtcJniProxy;
    private final JNIImsListenerProxy mNativeListener;
    private int mOldCallTypeOnUpdateAccept;
    private CallReasonInfo mTerminationReason;
    protected TextSessionListener mTextListener;
    private boolean mUsingAlreadyOpenedEmergencyService;
    private int mVideoState;

    public interface IEmergencyCallFailureListener {
        boolean onEmergencyCallFailedByAlreadyOpenedServiceClosed();
    }

    public abstract class Listener {
        public void onAudioSessionClosed(MtcCall mtcCall) {
        }

        public void onAudioSessionOpened(MtcCall mtcCall) {
        }

        public void onCallAutoUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallHeld(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallHoldFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallIncomingReceived(MtcCall mtcCall, IncomingMtcCall incomingMtcCall) {
        }

        public void onCallInfoChanged(MtcCall mtcCall, CallInfo callInfo) {
        }

        public void onCallInfoUpdated(MtcCall mtcCall, int i, String str, int i2, boolean z) {
        }

        public void onCallInitiating(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo) {
        }

        public void onCallProgressing(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallProxyHold(MtcCall mtcCall) {
        }

        public void onCallProxyResume(MtcCall mtcCall) {
        }

        public void onCallPushRequestCompleted(MtcCall mtcCall) {
        }

        public void onCallPushRequestFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallQualityChanged(MtcCall mtcCall, CallQuality callQuality) {
        }

        public void onCallResumeFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallResumed(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallRtpHeaderExtensionsReceived(MtcCall mtcCall, Set set) {
        }

        public void onCallRttAudioIndication(MtcCall mtcCall, boolean z) {
        }

        public void onCallRttMessageReceived(MtcCall mtcCall, String str) {
        }

        public void onCallStartFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallStarted(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallTransferFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallTransferReceived(MtcCall mtcCall, MtcCall mtcCall2, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallTransferred(MtcCall mtcCall) {
        }

        public void onCallUpdateFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        }

        public void onCallUpdateReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallUpdateResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onCallUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        public void onNotifyIncomingDtmfReceived(MtcCall mtcCall, int i) {
        }

        public void onTriggerAnbrQueryReceived(MtcCall mtcCall, int i, int i2, int i3) {
        }
    }

    public class AudioSessionListener extends MtcMediaSession.AudioListener {
        protected AudioSessionListener() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onAudioSessionOpened() {
            Message.obtain(MtcCall.this.mHandler, 301).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onAudioSessionClosed() {
            Message.obtain(MtcCall.this.mHandler, 302).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onCallQualityChanged(CallQuality callQuality) {
            Message.obtain(MtcCall.this.mHandler, 303, callQuality).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onRtpHeaderExtensionsReceived(Set set) {
            Message.obtain(MtcCall.this.mHandler, 304, set).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onTriggerAnbrQueryReceived(int i, int i2, int i3) {
            Message.obtain(MtcCall.this.mHandler, 305, i, i2, Integer.valueOf(i3)).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.AudioListener
        public void onNotifyIncomingDtmfReceived(int i) {
            Message.obtain(MtcCall.this.mHandler, 306, Integer.valueOf(i)).sendToTarget();
        }
    }

    public class TextSessionListener extends MtcMediaSession.TextListener {
        protected TextSessionListener() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcMediaSession.TextListener
        public void onRttMessageReceived(MtcMediaSession mtcMediaSession, String str) {
            MtcCall mtcCall = MtcCall.this;
            if (mtcMediaSession != mtcCall.mMediaSession) {
                return;
            }
            Message.obtain(mtcCall.mHandler, 307, str).sendToTarget();
        }
    }

    static {
        SuppServiceUtils.addKey(2, "cdiv_cause");
        SuppServiceUtils.addValueType(2, 2);
        SuppServiceUtils.addKey(1, "cna");
        SuppServiceUtils.addValueType(1, 3);
        SuppServiceUtils.addKey(3, "cdiv_history");
        SuppServiceUtils.addValueType(3, 3);
        SuppServiceUtils.addValueType(4, 1);
        SuppServiceUtils.addValueType(5, 1);
        SuppServiceUtils.addValueType(0, 2);
        SuppServiceUtils.addValueType(7, 2);
    }

    public MtcCall(IBaseContext iBaseContext, CallTracker callTracker, int i, int i2, String str) {
        super(iBaseContext, i2, str);
        this.mNativeListener = new JNIImsListenerProxy();
        this.mListener = null;
        this.mEmergencyCallFailureListener = null;
        this.mAudioListener = null;
        this.mTextListener = null;
        this.mCallInfo = null;
        this.mMediaInfo = null;
        this.mTerminationReason = null;
        this.mOldCallTypeOnUpdateAccept = 1;
        this.mVideoState = 0;
        this.mUsingAlreadyOpenedEmergencyService = false;
        this.mMtcJniProxy = MtcJniProxy.getInstance();
        this.mCT = callTracker;
        this.mHandler = new MessageHandler(this.mContext.getCallLooper());
        if ((i & 16) != 0) {
            setDetails(128, true);
        } else {
            setDetails(512, true);
        }
        if ((i & 1) != 0) {
            setCallExtraBoolean("e_call", true);
        } else {
            createNativeCallObject();
        }
        if ((i & 2) != 0) {
            setCallExtraBoolean("conference", true);
        }
        if ((i & 4) != 0) {
            setCallExtraBoolean("wifi_e_call", true);
        }
        int i3 = i & 8;
        if (i3 != 0 && (i & 32) != 0) {
            setCallType(4);
        } else if (i3 != 0) {
            setCallType(2);
        } else if ((i & 32) != 0) {
            setCallType(3);
        }
        this.mCallInfo = new MtcCallInfo(1, getCallType(), isConference());
        this.mConference = new MtcConference(this.mContext.getCallLooper(), this, this);
        if (isConference()) {
            ConferenceInfoHelper.createConferenceInfo(getCallId());
        }
        initMedia();
        logi(toString());
    }

    public MtcCall(IBaseContext iBaseContext, CallTracker callTracker, int i, String str, Looper looper, MtcConference mtcConference, MtcMediaSession mtcMediaSession, MtcJniProxy mtcJniProxy, CallInfo callInfo, MediaInfo mediaInfo) {
        super(iBaseContext, i, str);
        this.mNativeListener = new JNIImsListenerProxy();
        this.mListener = null;
        this.mEmergencyCallFailureListener = null;
        this.mAudioListener = null;
        this.mTextListener = null;
        this.mCallInfo = null;
        this.mMediaInfo = null;
        this.mTerminationReason = null;
        this.mOldCallTypeOnUpdateAccept = 1;
        this.mVideoState = 0;
        this.mUsingAlreadyOpenedEmergencyService = false;
        this.mCT = callTracker;
        this.mHandler = new MessageHandler(looper);
        this.mConference = mtcConference;
        this.mMediaSession = mtcMediaSession;
        this.mAudioListener = new AudioSessionListener();
        this.mTextListener = new TextSessionListener();
        this.mMtcJniProxy = mtcJniProxy;
        this.mCallInfo = new MtcCallInfo(callInfo);
        this.mMediaInfo = mediaInfo;
    }

    MtcMediaSession.AudioListener getAudioListener() {
        return this.mAudioListener;
    }

    MtcMediaSession.TextListener getTextListener() {
        return this.mTextListener;
    }

    boolean hasListener() {
        return this.mListener != null;
    }

    @Override // com.android.imsstack.enabler.mtc.Call, java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        if (this.mHandler.hasMessages(102)) {
            return;
        }
        if (this.mHandler.hasMessages(101)) {
            closeInternal(this);
            return;
        }
        if (!isCallValid() && !isTerminatedByAutoRejectedCall()) {
            if (isEmergencyCall() && !this.mJniCreated) {
                logi("close :: emergency call has been terminated before Native is ready");
            } else {
                logi("close :: already closed");
                return;
            }
        }
        log("close :: " + toString());
        long nativeCallId = getNativeCallId();
        String callId = getCallId();
        super.close();
        setCallState(0);
        ConferenceInfoHelper.destroyConferenceInfo(callId);
        this.mConference.dispose();
        this.mAudioListener = null;
        this.mTextListener = null;
        requestCloseSessionToImsMediaSession();
        this.mMediaSession.setAudioListener(null);
        this.mMediaSession.setTextListener(null);
        this.mMediaSession.dispose();
        Message.obtain(this.mHandler, 103, Long.valueOf(nativeCallId)).sendToTarget();
        if (hasDetails(16)) {
            return;
        }
        this.mCT.updateCallState(this, 9, null);
    }

    public void terminate(int i, boolean z) {
        logi("terminate :: call=" + Long.toHexString(getNativeCallId()) + ", reason=" + i + ", immediateCallback=" + z);
        if (!isCallValid()) {
            log("Call is already closed");
            return;
        }
        clearHoldState();
        setCallState(0);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1208);
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
        if (z && hasListener()) {
            Message.obtain(this.mHandler, 206, new CallReasonInfo(501, 0, "")).sendToTarget();
        }
        this.mCT.updateCallState(this, 7, null);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[ MtcCall: id=");
        sb.append(Long.toHexString(getNativeCallId()));
        sb.append(", state=");
        sb.append(getCallIndex());
        sb.append(", connectionid=");
        sb.append(getCallConnectionId() + "");
        if (this.mCallInfo == null) {
            sb.append(", { callInfo=null }");
        } else {
            sb.append(", { service=");
            sb.append(this.mCallInfo.getServiceType());
            sb.append(", call=");
            sb.append(this.mCallInfo.getCallType());
            sb.append(", conf=");
            sb.append(this.mCallInfo.isConference() ? "Y" : "N");
            sb.append(isConference() ? "-Y" : "-N");
            sb.append(", conf-avail=");
            sb.append(this.mCallInfo.isConferenceAvailable() ? "Y" : "N");
            sb.append(", conf-event=");
            sb.append(this.mCallInfo.isConferenceEventSupported() ? "Y" : "N");
            sb.append(" ");
            sb.append(this.mCallDetails);
            sb.append(" }");
        }
        if (this.mMediaInfo == null) {
            sb.append(", { mediaInfo=null }");
        } else {
            sb.append(", { AQ=");
            sb.append(this.mMediaInfo.audioQuality);
            sb.append(", AD=");
            sb.append(this.mMediaInfo.audioDir);
            sb.append(", VQ=");
            sb.append(this.mMediaInfo.videoQuality);
            sb.append(", VD=");
            sb.append(this.mMediaInfo.videoDir);
            sb.append(", TD=");
            sb.append(this.mMediaInfo.textDir);
            sb.append(", GTT=");
            sb.append(this.mMediaInfo.gttMode);
            sb.append(" }");
        }
        sb.append(" ]");
        return sb.toString();
    }

    @Override // com.android.imsstack.enabler.mtc.ConferenceTracker
    public void updateConferenceState(Object obj, int i, ImsArgs imsArgs) {
        if (i == 5) {
            CallInfo callInfo = (CallInfo) imsArgs.mArg1;
            MediaInfo mediaInfo = (MediaInfo) imsArgs.mArg2;
            SuppInfo suppInfo = (SuppInfo) imsArgs.mArg3;
            long j = imsArgs.mLongArg;
            logi("EVENT_EXTENDED :: call=" + Long.toHexString(getNativeCallId()));
            setCallState(2);
            updateCallParameters(callInfo, mediaInfo, suppInfo);
            if (j == 0) {
                setAdhocGroup();
                ConferenceInfoHelper.createConferenceInfo(getCallId());
            } else {
                this.mCT.updateCallState(createAndSetMtcCallForConference(j, callInfo, mediaInfo, suppInfo), 1, null);
            }
        } else if (i == 6) {
            CallInfo callInfo2 = (CallInfo) imsArgs.mArg1;
            MediaInfo mediaInfo2 = (MediaInfo) imsArgs.mArg2;
            SuppInfo suppInfo2 = (SuppInfo) imsArgs.mArg3;
            long j2 = imsArgs.mLongArg;
            logi("EVENT_EXTEND_RECEIVED :: call=" + Long.toHexString(getNativeCallId()));
            updateCallParameters(callInfo2, mediaInfo2, suppInfo2);
            if (j2 == 0) {
                ConferenceInfoHelper.createConferenceInfo(getCallId());
            } else {
                this.mCT.updateCallState(createAndSetMtcCallForConference(j2, callInfo2, mediaInfo2, suppInfo2), 1, null);
            }
        } else if (i == 7) {
            CallInfo callInfo3 = (CallInfo) imsArgs.mArg1;
            MediaInfo mediaInfo3 = (MediaInfo) imsArgs.mArg2;
            SuppInfo suppInfo3 = (SuppInfo) imsArgs.mArg3;
            logi("EVENT_MERGED :: call=" + Long.toHexString(getNativeCallId()));
            int callState = getCallState();
            setCallState(2);
            updateCallParameters(callInfo3, mediaInfo3, suppInfo3);
            if (DBG && callState == 0) {
                log("MERGED :: " + this);
            }
            this.mCT.updateCallState(this, 5, null);
        }
        if (imsArgs != null) {
            imsArgs.recycle();
        }
    }

    public void createNativeCallObject() {
        super.updateNativeCallObject(this.mMtcJniProxy.getJniInterfaceAndSetListener(this.mContext.getSlotId(), 21, this.mNativeListener));
        this.mJniCreated = true;
    }

    public void detach() {
        if (isCallValid()) {
            if (DBG) {
                log("detach() :: " + this);
            }
            setCallState(0);
            setDetails(16, true);
            this.mCT.updateCallState(this, 9, null);
        }
    }

    public MtcConference getConferenceInterface() {
        return this.mConference;
    }

    public MediaInfo getMediaInfo() {
        return this.mMediaInfo;
    }

    public CallInfo getCallInfo() {
        return this.mCallInfo.getCallInfo();
    }

    public boolean is1WayVideo() {
        return (this.mVideoState & 1) != 0;
    }

    public boolean is1WayVideoByRemoteEnd() {
        return (this.mVideoState & 2) != 0;
    }

    public void updateCallExtras(IncomingMtcCall incomingMtcCall) {
        if (incomingMtcCall == null) {
            return;
        }
        setCallType(MtcCallInfo.getCallType(incomingMtcCall.callInfo));
        updateCallParameters(incomingMtcCall.callInfo, incomingMtcCall.mediaInfo, incomingMtcCall.suppInfo);
        updateCallExtraForEmergency(incomingMtcCall.callInfo);
        updateAutoRejectedCall(incomingMtcCall.isAutoRejectedCall());
        setCallExtraBoolean("vms", false);
        setCallExtraBoolean("conference_avail", false);
        setCallExtraInt("oir", incomingMtcCall.OIPType);
        setCallExtraInt("cnap", incomingMtcCall.OIPType);
        setCallExtra("oi", incomingMtcCall.callerPartyNum);
        updateConferenceUserId(incomingMtcCall.callerPartyNum);
    }

    public void setListener(Listener listener) {
        StringBuilder sb = new StringBuilder("setListener :: ");
        sb.append(listener != null ? getCallId() : "(null)");
        logi(sb.toString());
        this.mListener = listener;
    }

    public void setEmergencyCallFailureListener(IEmergencyCallFailureListener iEmergencyCallFailureListener) {
        this.mEmergencyCallFailureListener = iEmergencyCallFailureListener;
    }

    public void open(int i, int i2, boolean z, boolean z2, boolean z3) {
        this.mUsingAlreadyOpenedEmergencyService = z3;
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1299);
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(getCallType());
        parcelObtain.writeInt(i2);
        parcelObtain.writeInt(z ? 1 : 0);
        parcelObtain.writeInt(z2 ? 1 : 0);
        parcelObtain.writeString(getLogTag());
        sendRequest(parcelObtain);
    }

    public void start(int i, String str, String str2, MediaInfo mediaInfo, SuppInfo suppInfo) {
        logi("start :: callType=" + i + ", callee=" + ImsLog.hiddenString(str));
        setCallType(i);
        setRemoteNumber(str);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1201);
        parcelObtain.writeInt(i);
        parcelObtain.writeString(str);
        if (DBG) {
            log(MtcCallUtils.toString(mediaInfo) + ", " + MtcCallUtils.toString(suppInfo));
        }
        mediaInfo.writeToParcel(parcelObtain, 1);
        suppInfo.writeToParcel(parcelObtain, 1);
        this.mCallInfo.setCallType(i);
        MtcCallUtils.copyMediaInfo(mediaInfo, this.mMediaInfo);
        sendRequest(parcelObtain);
        if (!TextUtils.isEmpty(str2)) {
            setCallExtra("ti_origin", str2);
            updateConferenceUserId(str2);
        } else {
            setCallExtra("ti_origin", str);
            updateConferenceUserId(str);
        }
        this.mCT.updateCallState(this, 2, null);
    }

    public void startConference(int i, UsersInfo usersInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        log("startConference :: callType=" + i);
        setCallType(i);
        setCallExtraBoolean("conference", true);
        ConferenceInfoHelper.createConferenceInfo(getCallId());
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1202);
        parcelObtain.writeInt(i);
        if (DBG) {
            log(MtcCallUtils.toString(mediaInfo) + ", " + MtcCallUtils.toString(usersInfo) + ", " + MtcCallUtils.toString(suppInfo));
        }
        mediaInfo.writeToParcel(parcelObtain, 1);
        suppInfo.writeToParcel(parcelObtain, 1);
        usersInfo.writeToParcel(parcelObtain, 1);
        this.mCallInfo.setCallType(i);
        this.mCallInfo.setConference(true);
        this.mCallInfo.setConferenceAvailable(false);
        MtcCallUtils.copyMediaInfo(mediaInfo, this.mMediaInfo);
        sendRequest(parcelObtain);
        this.mCT.updateCallState(this, 2, null);
    }

    public void attach(long j) {
        log("attach for incoming");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1298);
        parcelObtain.writeLong(j);
        sendRequest(parcelObtain);
    }

    public void alertUser() {
        log("alertUser");
        setCallState(1);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1203);
        sendRequest(parcelObtain);
        this.mCT.updateCallState(this, 3, null);
    }

    public void accept(int i, MediaInfo mediaInfo) {
        StringBuilder sb = new StringBuilder("accept :: callType=");
        sb.append(i);
        sb.append(" ");
        sb.append(mediaInfo != null ? MtcCallUtils.toString(mediaInfo) : "");
        logi(sb.toString());
        if (isTerminated() && !isOnceInCall()) {
            notifyStartFailed();
            return;
        }
        int callType = getCallType();
        checkAndSetCallType(i);
        int updateState = getUpdateState();
        Parcel parcelObtain = Parcel.obtain();
        if (!isInCall()) {
            parcelObtain.writeInt(1204);
        } else if (updateState == 3) {
            parcelObtain.writeInt(1213);
            this.mOldCallTypeOnUpdateAccept = callType;
        } else {
            parcelObtain.writeInt(1210);
            this.mOldCallTypeOnUpdateAccept = callType;
        }
        parcelObtain.writeInt(i);
        this.mCallInfo.setCallType(i);
        if (mediaInfo != null) {
            mediaInfo.writeToParcel(parcelObtain, 1);
            MtcCallUtils.copyMediaInfo(mediaInfo, this.mMediaInfo);
        }
        if (isInCall()) {
            if (updateState == 3) {
                setUpdateState(6);
            } else {
                setUpdateState(4);
            }
        }
        sendRequest(parcelObtain);
        setCallState(2);
        this.mCT.updateCallState(this, 4, null);
    }

    public void reject(int i) {
        logi("reject :: reason=" + i);
        if (isTerminated() && !isOnceInCall()) {
            notifyStartFailed();
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        if (!isInCall()) {
            parcelObtain.writeInt(1205);
        } else if (getUpdateState() == 3) {
            parcelObtain.writeInt(1214);
        } else {
            parcelObtain.writeInt(1211);
        }
        parcelObtain.writeInt(i);
        if (isInCall()) {
            setUpdateState(5);
        }
        sendRequest(parcelObtain);
    }

    public void terminate(int i) {
        logi("terminate() :: call=" + Long.toHexString(getNativeCallId()) + ", reason=" + i);
        if (!isCallValid()) {
            log("Call is already closed");
            return;
        }
        clearHoldState();
        setCallState(0);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1208);
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
        this.mCT.updateCallState(this, 7, null);
    }

    public void hold(MediaInfo mediaInfo) {
        log("hold");
        if (isTerminated()) {
            Message.obtain(this.mHandler, 204, getOrCreateTerminationReason()).sendToTarget();
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1206);
        if (DBG) {
            log(MtcCallUtils.toString(mediaInfo));
        }
        mediaInfo.writeToParcel(parcelObtain, 1);
        sendRequest(parcelObtain);
    }

    public void resume(MediaInfo mediaInfo) {
        log("resume");
        if (isTerminated()) {
            Message.obtain(this.mHandler, 205, getOrCreateTerminationReason()).sendToTarget();
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1207);
        if (DBG) {
            log(MtcCallUtils.toString(mediaInfo));
        }
        mediaInfo.writeToParcel(parcelObtain, 1);
        sendRequest(parcelObtain);
    }

    public void update(int i, MediaInfo mediaInfo) {
        logi("update :: callType=" + i);
        if (DBG) {
            log(MtcCallUtils.toString(mediaInfo));
        }
        if (isTerminated()) {
            Message.obtain(this.mHandler, 203, getOrCreateTerminationReason()).sendToTarget();
            return;
        }
        if (getUpdateState() == 2) {
            Message.obtain(this.mHandler, 203, new CallReasonInfo(1616, 0, "")).sendToTarget();
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1209);
        parcelObtain.writeInt(i);
        mediaInfo.writeToParcel(parcelObtain, 1);
        setUpdateState(1);
        sendRequest(parcelObtain);
    }

    public void transfer(String str) {
        boolean zIsEmpty = TextUtils.isEmpty(str);
        StringBuilder sb = new StringBuilder("transfer :: target=");
        sb.append(zIsEmpty ? "null" : ImsLog.hiddenString(str));
        log(sb.toString());
        Parcel parcelObtain = Parcel.obtain();
        if (zIsEmpty) {
            parcelObtain.writeInt(1261);
        } else {
            parcelObtain.writeInt(1264);
            parcelObtain.writeString(str);
        }
        sendRequest(parcelObtain);
    }

    public void sendDtmf(char c) {
        log("sendDtmf :: code=" + c);
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.sendDtmf(c);
        }
    }

    public void sendRttMessage(String str) {
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.sendRttMessage(str);
        }
    }

    public void sendRtpHeaderExtensions(Set set) {
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.sendRtpHeaderExtensions(set);
        }
    }

    public void notifyAnbr(int i, int i2, int i3) {
        logi("notifyAnbr - call mediaSession");
        MtcMediaSession mtcMediaSession = this.mMediaSession;
        if (mtcMediaSession != null) {
            mtcMediaSession.notifyAnbr(i, i2, i3);
        }
    }

    public void sendUssd(String str) {
        log("sendUssd :: ussdMessage=" + str);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1215);
        parcelObtain.writeString(str);
        sendRequest(parcelObtain);
    }

    public void updateConferenceUserId(String str) {
        String strReplace;
        int anonymousId;
        if (TextUtils.isEmpty(str)) {
            anonymousId = ConferenceInfoHelper.getAnonymousId();
            strReplace = "anonymous" + anonymousId + "@anonymous.invalid";
        } else {
            strReplace = str.replace("#", "%23");
            anonymousId = 0;
        }
        String callExtra = getCallExtra("conference_user_id", "");
        if (TextUtils.isEmpty(callExtra)) {
            setCallExtra("conference_user_id", strReplace);
            if (anonymousId > 0) {
                ConferenceInfoHelper.setAnonymousId(anonymousId + 1);
                return;
            }
            return;
        }
        if (callExtra.length() < 9 || !"anonymous".equalsIgnoreCase(callExtra.substring(0, 9))) {
            return;
        }
        setCallExtra("conference_user_id", strReplace);
        if (anonymousId > 0) {
            ConferenceInfoHelper.setAnonymousId(anonymousId + 1);
        }
    }

    public MtcMediaSession getMediaSession() {
        return this.mMediaSession;
    }

    public void invokeIncomingCallReceivedForAutoRejecting(IncomingMtcCall incomingMtcCall) {
        log("invokeIncomingCallReceivedForAutoRejecting");
        this.mNativeListener.onIncomingCallReceived(incomingMtcCall);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkAndHandleMediaMessage(int i, Parcel parcel) {
        if (!MtcMediaSession.isMessageForMediaSession(i)) {
            return false;
        }
        if (this.mMediaSession != null) {
            parcel.setDataPosition(0);
            this.mMediaSession.onMessage(parcel);
            return true;
        }
        loge("MtcMediaSession is null");
        return true;
    }

    protected void initMedia() {
        this.mMediaInfo = new MediaInfo(2, 0, 3, -1, -1, -1);
        this.mMediaSession = new MtcMediaSession(this.mContext, this);
        AudioSessionListener audioSessionListener = new AudioSessionListener();
        this.mAudioListener = audioSessionListener;
        this.mMediaSession.setAudioListener(audioSessionListener);
        TextSessionListener textSessionListener = new TextSessionListener();
        this.mTextListener = textSessionListener;
        this.mMediaSession.setTextListener(textSessionListener);
    }

    protected MtcCall createAndSetMtcCallForConference(long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        MtcCall mtcCall = new MtcCall(this.mContext, this.mCT, isEmergencyCall() ? 3 : 2, -1, "EX");
        mtcCall.updateNativeCallObject(j);
        mtcCall.setAdhocGroup();
        mtcCall.setCallType(getCallType());
        mtcCall.setCallState(2);
        mtcCall.updateCallParameters(callInfo, mediaInfo, suppInfo);
        return mtcCall;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkAndSetCallType(int i) {
        if (getCallType() == i) {
            return false;
        }
        logi("CallTypeChanged :: " + getCallType() + " >> " + i);
        setCallType(i);
        clearHoldState();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearHoldState() {
        if (isOnHeld()) {
            log("clearHoldState :: on-held");
            setOnHeld(false);
        }
        if (isOnHold()) {
            log("clearHoldState :: on-hold");
            setOnHold(false);
        }
    }

    private CallReasonInfo getOrCreateTerminationReason() {
        return this.mTerminationReason != null ? new CallReasonInfo(this.mTerminationReason) : new CallReasonInfo(510, 0, "");
    }

    private void notifyStartFailed() {
        CallReasonInfo callReasonInfo;
        logi("notifyStartFailed");
        if (getCallState() != 0) {
            setCallState(0);
            this.mCT.updateCallState(this, 8, null);
        }
        if (this.mTerminationReason != null) {
            callReasonInfo = new CallReasonInfo(this.mTerminationReason);
        } else {
            callReasonInfo = new CallReasonInfo(339, 0, "");
        }
        Message.obtain(this.mHandler, 202, callReasonInfo).sendToTarget();
    }

    private void removeAllCallExtrasFromSuppInfo() {
        removeCallExtra("mmc");
        removeCallExtra("gtt");
        removeCallExtra("vms");
        removeCallExtra("cdiv_cause");
        removeCallExtra("cna");
        removeCallExtra("cdiv_history");
    }

    private void sendRequest(Parcel parcel) {
        if (!isCallValid()) {
            parcel.recycle();
            loge("Call is already closed");
        } else {
            Message.obtain(this.mHandler, 101, parcel).sendToTarget();
        }
    }

    private void setHoldStateAsLocalEnd(MediaInfo mediaInfo) {
        if (!MtcCallUtils.hasVideo(getCallType())) {
            if (MtcCallUtils.isHoldMediaOnVoiceCall(mediaInfo)) {
                setOnHold(true);
                return;
            }
            return;
        }
        boolean zIsVideoDirectionInactiveOnVideoCallHold = CallFeature.isVideoDirectionInactiveOnVideoCallHold(this.mContext.getSlotId());
        if (MtcCallUtils.isHoldMediaOnVideoCall(mediaInfo, zIsVideoDirectionInactiveOnVideoCallHold)) {
            setOnHold(true);
        } else if (isOnHold() && MtcCallUtils.isUnholdMediaOnVideoCall(mediaInfo, zIsVideoDirectionInactiveOnVideoCallHold)) {
            setOnHold(false);
        }
    }

    private void setHoldStateAsRemoteEnd(MediaInfo mediaInfo) {
        if (!MtcCallUtils.hasVideo(getCallType())) {
            if (MtcCallUtils.isHoldMediaOnVoiceCallByRemoteEnd(mediaInfo)) {
                setOnHeld(true);
            }
        } else if (MtcCallUtils.isHoldMediaOnVideoCallByRemoteEnd(mediaInfo, CallFeature.isVideoDirectionInactiveOnVideoCallHold(this.mContext.getSlotId()))) {
            setOnHeld(true);
        } else if (isOnHeld() && MtcCallUtils.isUnholdMediaOnVideoCallByRemoteEnd(mediaInfo)) {
            setOnHeld(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHoldStateOnCallStarted(MediaInfo mediaInfo) {
        if (!MtcCallUtils.hasVideo(getCallType())) {
            if (MtcCallUtils.isHoldMediaOnVoiceCall(mediaInfo)) {
                setOnHold(true);
            }
            if (MtcCallUtils.isHoldMediaOnVoiceCallByRemoteEnd(mediaInfo)) {
                setOnHeld(true);
                return;
            }
            return;
        }
        boolean zIsVideoDirectionInactiveOnVideoCallHold = CallFeature.isVideoDirectionInactiveOnVideoCallHold(this.mContext.getSlotId());
        if (MtcCallUtils.isHoldMediaOnVideoCall(mediaInfo, zIsVideoDirectionInactiveOnVideoCallHold)) {
            setOnHold(true);
        }
        if (MtcCallUtils.isHoldMediaOnVideoCallByRemoteEnd(mediaInfo, zIsVideoDirectionInactiveOnVideoCallHold)) {
            setOnHeld(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setVideoHoldState(MediaInfo mediaInfo) {
        if (MtcCallUtils.hasVideo(getCallType())) {
            int updateState = getUpdateState();
            if (updateState == 4) {
                setHoldStateAsRemoteEnd(mediaInfo);
            } else if (updateState == 1) {
                setHoldStateAsLocalEnd(mediaInfo);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setVideoState(MediaInfo mediaInfo) {
        int i = this.mVideoState;
        if (!MtcCallUtils.hasVideo(getCallType())) {
            this.mVideoState = 0;
        } else if (!isOnHold() && !isOnHeld()) {
            if (MtcCallUtils.is1WayVideo(mediaInfo)) {
                this.mVideoState = (this.mVideoState | 1) & (-3);
            } else if (MtcCallUtils.is1WayVideoByRemoteEnd(mediaInfo)) {
                this.mVideoState = (this.mVideoState & (-2)) | 2;
            } else {
                this.mVideoState = 0;
            }
        }
        if (i != this.mVideoState) {
            logi("VideoState :: " + i + " >> " + this.mVideoState);
        }
    }

    private void updateCallExtraForEmergency(CallInfo callInfo) {
        setCallExtraBoolean("e_call", MtcCallInfo.getServiceType(callInfo) == 2);
    }

    private void updateCallExtraFromSuppInfo(SuppInfo suppInfo) {
        String key;
        removeAllCallExtrasFromSuppInfo();
        for (SuppServiceUtils.SuppService suppService : suppInfo.getServices()) {
            boolean zIsSuppInfoBoolean = MtcCallUtils.isSuppInfoBoolean(suppService.type);
            int i = suppService.type;
            if (zIsSuppInfoBoolean) {
                String key2 = SuppServiceUtils.getKey(i);
                if (key2 != null) {
                    setCallExtraBoolean(key2, suppService.boolValue);
                }
            } else {
                boolean zIsSuppInfoInt = MtcCallUtils.isSuppInfoInt(i);
                int i2 = suppService.type;
                if (zIsSuppInfoInt) {
                    String key3 = SuppServiceUtils.getKey(i2);
                    if (key3 != null) {
                        setCallExtraInt(key3, suppService.intValue);
                    }
                } else if (MtcCallUtils.isSuppInfoString(i2) && (key = SuppServiceUtils.getKey(suppService.type)) != null) {
                    setCallExtra(key, suppService.strValue);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallParameters(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        this.mCallInfo.copyFrom(callInfo);
        MtcCallUtils.copyMediaInfo(mediaInfo, this.mMediaInfo);
        setCallExtraBoolean("conference", this.mCallInfo.isConference());
        setCallExtraBoolean("call_mode_changeable", isVideoCapable(callInfo));
        setCallExtraBoolean("conference_event", this.mCallInfo.isConferenceEventSupported());
        setCallExtraBoolean("rtt_avail", this.mCallInfo.isRttCapable());
        setCallExtra("ussd", this.mCallInfo.isUssi() ? "true" : "false");
        updateCallExtraFromSuppInfo(suppInfo);
    }

    private void updateAutoRejectedCall(boolean z) {
        setDetails(256, z);
    }

    private void requestCloseSessionToImsMediaSession() {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1402);
        parcelObtain.writeInt(0);
        parcelObtain.setDataPosition(0);
        this.mMediaSession.onMessage(parcelObtain);
        parcelObtain.recycle();
        Parcel parcelObtain2 = Parcel.obtain();
        parcelObtain2.writeInt(1402);
        parcelObtain2.writeInt(1);
        parcelObtain2.setDataPosition(0);
        this.mMediaSession.onMessage(parcelObtain2);
        parcelObtain2.recycle();
        Parcel parcelObtain3 = Parcel.obtain();
        parcelObtain3.writeInt(1402);
        parcelObtain3.writeInt(2);
        parcelObtain3.setDataPosition(0);
        this.mMediaSession.onMessage(parcelObtain3);
        parcelObtain3.recycle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CallReasonInfo updateCallReasonInfoOnInvalidCallKey(CallReasonInfo callReasonInfo) {
        if (callReasonInfo.mCode == 103 && callReasonInfo.mExtraCode == 0) {
            return new CallReasonInfo(146, isEmergencyCall() ? 4 : 2, "");
        }
        return callReasonInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCallFailedByAlreadyOpenedServiceClosed(CallReasonInfo callReasonInfo) {
        if (!this.mUsingAlreadyOpenedEmergencyService) {
            return false;
        }
        if (callReasonInfo.mCode == 146 && "AOS_DISCONNECTED".equals(callReasonInfo.mExtraMessage)) {
            return true;
        }
        return callReasonInfo.mCode == 103 && callReasonInfo.mExtraCode == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeInternal(MtcCall mtcCall) {
        if (mtcCall == null) {
            return;
        }
        Message.obtain(mtcCall.mHandler, 102, mtcCall).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rejectInternal(MtcCall mtcCall, int i, int i2) {
        if (mtcCall == null) {
            return;
        }
        mtcCall.logi("rejectInternal :: reason=" + i2);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(i2);
        mtcCall.sendRequest(parcelObtain);
    }

    private static boolean isVideoCapable(CallInfo callInfo) {
        return MtcCallInfo.isVideoCapable(callInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String str) {
        ImsLog.d("[ISIL][" + getLogTag() + "] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loge(String str) {
        ImsLog.e("[ISIL][" + getLogTag() + "] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logi(String str) {
        ImsLog.i("[ISIL][" + getLogTag() + "] " + str);
    }

    class MessageHandler extends Handler {
        public MessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i != 201) {
                switch (i) {
                    case 101:
                        MtcCall.this.log("MtcCall :: sendRequest");
                        MtcCall.this.mMtcJniProxy.sendDataToNative(MtcCall.this.getNativeCallId(), (Parcel) message.obj);
                        break;
                    case 102:
                        MtcCall mtcCall = (MtcCall) message.obj;
                        if (mtcCall != null) {
                            mtcCall.close();
                        }
                        break;
                    case 103:
                        Long l = (Long) message.obj;
                        if (l != null) {
                            MtcCall.this.logi("clearInterface=" + l);
                            MtcCall.this.mMtcJniProxy.releaseJniInterfaceAndrRemoveListener(l.longValue(), MtcCall.this.mNativeListener);
                        }
                        break;
                    default:
                        handleMessageForListener(message);
                        break;
                }
                return;
            }
            Parcel parcel = (Parcel) message.obj;
            if (parcel == null) {
                return;
            }
            MtcCall.this.mNativeListener.handleMessage(parcel);
            parcel.recycle();
        }

        private void handleMessageForListener(Message message) {
            Listener listener = MtcCall.this.mListener;
            MtcCall.this.log("handleMessageForListener :: msg=" + message.what + ", listener=" + listener);
            if (listener == null) {
                return;
            }
            int i = message.what;
            switch (i) {
                case 202:
                    listener.onCallStartFailed(MtcCall.this, (CallReasonInfo) message.obj);
                    break;
                case 203:
                    listener.onCallUpdateFailed(MtcCall.this, (CallReasonInfo) message.obj);
                    break;
                case 204:
                    listener.onCallHoldFailed(MtcCall.this, (CallReasonInfo) message.obj);
                    break;
                case 205:
                    listener.onCallResumeFailed(MtcCall.this, (CallReasonInfo) message.obj);
                    break;
                case 206:
                    listener.onCallTerminated(MtcCall.this, (CallReasonInfo) message.obj);
                    break;
                default:
                    switch (i) {
                        case 301:
                            listener.onAudioSessionOpened(MtcCall.this);
                            break;
                        case 302:
                            listener.onAudioSessionClosed(MtcCall.this);
                            break;
                        case 303:
                            listener.onCallQualityChanged(MtcCall.this, (CallQuality) message.obj);
                            break;
                        case 304:
                            listener.onCallRtpHeaderExtensionsReceived(MtcCall.this, (Set) message.obj);
                            break;
                        case 305:
                            listener.onTriggerAnbrQueryReceived(MtcCall.this, message.arg1, message.arg2, ((Integer) message.obj).intValue());
                            break;
                        case 306:
                            listener.onNotifyIncomingDtmfReceived(MtcCall.this, ((Integer) message.obj).intValue());
                            break;
                        case 307:
                            listener.onCallRttMessageReceived(MtcCall.this, (String) message.obj);
                            break;
                        case 308:
                            listener.onCallRttAudioIndication(MtcCall.this, ((Boolean) message.obj).booleanValue());
                            break;
                    }
                    break;
            }
        }
    }

    class JNIImsListenerProxy implements JniImsListener {
        private JNIImsListenerProxy() {
        }

        @Override // com.android.imsstack.jni.JniImsListener
        public void onMessage(Parcel parcel) {
            byte[] bArrMarshall = parcel.marshall();
            if (bArrMarshall == null) {
                return;
            }
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.unmarshall(bArrMarshall, 0, bArrMarshall.length);
            parcelObtain.setDataPosition(0);
            Message.obtain(MtcCall.this.mHandler, 201, parcelObtain).sendToTarget();
        }

        public void handleMessage(Parcel parcel) {
            boolean z;
            int i = parcel.readInt();
            MtcCall.this.logi("MtcCall::Mtc-MSG=" + i);
            if (i == 1302 || i == 1311) {
                MtcCall.this.log("Call is terminated - " + Long.toHexString(MtcCall.this.getNativeCallId()));
                MtcCall.this.setCallTerminated();
                z = true;
            } else {
                z = false;
            }
            if (MtcCall.this.checkAndHandleMediaMessage(i, parcel)) {
                return;
            }
            if (!MtcCall.this.hasListener() && MtcCall.this.isTerminated()) {
                MtcCall.this.loge("Listener is null & terminated");
                handleStartFailedOrTerminated(i, parcel);
                return;
            }
            if (!z && MtcCall.this.isTerminated()) {
                MtcCall.this.log("Call is already terminated");
            }
            if (i == 1319) {
                onIncomingCallReceived(new IncomingMtcCall(parcel));
                return;
            }
            if (i != 1320) {
                switch (i) {
                    case 1301:
                        onStarted(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1302:
                        onStartFailed(new CallReasonInfo(parcel));
                        break;
                    case 1303:
                        onInitiating(new CallInfo(parcel), new MediaInfo(parcel));
                        break;
                    case 1304:
                        onProgressing(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1305:
                        onHeld(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1306:
                        onHoldFailed(new CallReasonInfo(parcel));
                        break;
                    case 1307:
                        onHeldBy(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1308:
                        onResumed(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1309:
                        onResumeFailed(new CallReasonInfo(parcel));
                        break;
                    case 1310:
                        onResumedBy(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1311:
                        onTerminated(new CallReasonInfo(parcel));
                        break;
                    case 1312:
                        onIncomingUpdate(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1313:
                        onUpdated(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1314:
                        onUpdateFailed(new CallReasonInfo(parcel));
                        break;
                    case 1315:
                        onUpdatedBy(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    case 1316:
                        onNotifyInfo(parcel.readInt(), parcel.readString(), parcel.readInt(), parcel.readInt() == 1);
                        break;
                    case 1317:
                        onIncomingResume(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel));
                        break;
                    default:
                        switch (i) {
                            case 1361:
                                int i2 = parcel.readInt();
                                onEctCompleted(i2, i2 == 0 ? new CallReasonInfo(parcel) : null);
                                break;
                            case 1362:
                                onReplacedBy(new CallInfo(parcel), new MediaInfo(parcel), new SuppInfo(parcel), parcel.readLong(), parcel.readInt());
                                break;
                            case 1363:
                                int i3 = parcel.readInt();
                                onCallPushCompleted(i3, i3 == 0 ? new CallReasonInfo(parcel) : null);
                                break;
                            default:
                                if (MtcConference.isMessageForConference(i)) {
                                    try {
                                        MtcCall.this.mConference.handleMessage(i, parcel);
                                    } catch (Throwable th) {
                                        MtcCall.this.loge("MtcConference#handleMessage :: " + th.toString());
                                        th.printStackTrace();
                                        return;
                                    }
                                }
                                break;
                        }
                        break;
                }
                return;
            }
            onCallInfoChanged(new CallInfo(parcel));
        }

        private void handleStartFailedOrTerminated(int i, Parcel parcel) {
            if (i == 1302 || i == 1311) {
                CallReasonInfo callReasonInfo = new CallReasonInfo(parcel);
                if (i == 1302 && MtcCallUtils.isCallTerminatedByCSRetry(callReasonInfo.mCode)) {
                    MtcCall.this.setDetails(32, true);
                }
                MtcCall.this.mTerminationReason = new CallReasonInfo(callReasonInfo);
            }
            MtcCall.this.setCallState(0);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 8, null);
            MtcCall.closeInternal(MtcCall.this);
        }

        private void onInitiating(CallInfo callInfo, MediaInfo mediaInfo) {
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallInitiating(MtcCall.this, callInfo, mediaInfo);
            }
        }

        private void onProgressing(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.setCallState(3);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallProgressing(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onStarted(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.setCallState(2);
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.setCallExtraBoolean("conference_avail", MtcCallInfo.isConferenceAvailable(callInfo));
            MtcCall.this.checkAndSetCallType(MtcCallInfo.getCallType(callInfo));
            if (MtcCall.this.isConference()) {
                ConferenceInfoHelper.createConferenceInfo(MtcCall.this.getCallId());
            }
            MtcCall.this.setVideoState(mediaInfo);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 5, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallStarted(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
            MtcCall.this.setHoldStateOnCallStarted(mediaInfo);
            if (MtcCall.DBG) {
                MtcCall.this.log("onStarted :: " + MtcCall.this);
            }
        }

        private void onStartFailed(CallReasonInfo callReasonInfo) {
            if (MtcCall.this.isCallFailedByAlreadyOpenedServiceClosed(callReasonInfo) && MtcCall.this.mEmergencyCallFailureListener != null && MtcCall.this.mEmergencyCallFailureListener.onEmergencyCallFailedByAlreadyOpenedServiceClosed()) {
                MtcCall.this.mUsingAlreadyOpenedEmergencyService = false;
                Message.obtain(MtcCall.this.mHandler, 103, Long.valueOf(MtcCall.this.getNativeCallId())).sendToTarget();
                MtcCall.this.updateNativeCallObject(0L);
                MtcCall.this.mJniCreated = false;
                return;
            }
            CallReasonInfo callReasonInfoUpdateCallReasonInfoOnInvalidCallKey = MtcCall.this.updateCallReasonInfoOnInvalidCallKey(callReasonInfo);
            MtcCall.this.setCallState(0);
            if (MtcCallUtils.isCallTerminatedByCSRetry(callReasonInfoUpdateCallReasonInfoOnInvalidCallKey.mCode)) {
                MtcCall.this.setDetails(32, true);
            }
            MtcCall.this.mTerminationReason = new CallReasonInfo(callReasonInfoUpdateCallReasonInfoOnInvalidCallKey);
            if (!MtcCall.this.isOnPreIncoming()) {
                MtcCall.this.mCT.updateCallState(MtcCall.this, 8, null);
            }
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallStartFailed(MtcCall.this, callReasonInfoUpdateCallReasonInfoOnInvalidCallKey);
            }
        }

        private void onTerminated(CallReasonInfo callReasonInfo) {
            MtcCall.this.clearHoldState();
            MtcCall.this.setCallState(0);
            MtcCall.this.mTerminationReason = new CallReasonInfo(callReasonInfo);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 8, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallTerminated(MtcCall.this, callReasonInfo);
            }
        }

        private void onHeld(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.setOnHold(true);
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallHeld(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onHoldFailed(CallReasonInfo callReasonInfo) {
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallHoldFailed(MtcCall.this, callReasonInfo);
            }
        }

        private void onHeldBy(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.setOnHeld(true);
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallHoldReceived(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onResumed(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            int updateState = MtcCall.this.getUpdateState();
            MtcCall mtcCall = MtcCall.this;
            if (updateState == 6) {
                mtcCall.setOnHeld(false);
            } else {
                mtcCall.setOnHold(false);
            }
            MtcCall.this.setUpdateState(0);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallResumed(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onResumeFailed(CallReasonInfo callReasonInfo) {
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallResumeFailed(MtcCall.this, callReasonInfo);
            }
        }

        private void onResumedBy(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.setUpdateState(0);
            MtcCall.this.setOnHeld(false);
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallResumeReceived(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onUpdatedBy(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.checkAndSetCallType(MtcCallInfo.getCallType(callInfo));
            MtcCall.this.logi("HoldState :: isOnHold=" + MtcCall.this.isOnHold() + ", isOnHeld=" + MtcCall.this.isOnHeld());
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallAutoUpdated(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
            if (MtcCall.DBG) {
                MtcCall.this.log("onUpdatedBy :: " + MtcCall.this);
            }
        }

        private void onUpdated(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
            MtcCall.this.setCallExtraBoolean("conference_avail", MtcCallInfo.isConferenceAvailable(callInfo));
            int callType = MtcCallInfo.getCallType(callInfo);
            if (!MtcCall.this.checkAndSetCallType(callType)) {
                if (MtcCall.this.getUpdateState() == 4 && MtcCall.this.mOldCallTypeOnUpdateAccept != callType) {
                    if (!MtcCallUtils.hasVideo(callType)) {
                        if (!MtcCall.this.isOnHold() && MtcCallUtils.isHoldMediaOnVoiceCall(mediaInfo)) {
                            MtcCall.this.log("Voice call is on HOLD");
                            MtcCall.this.setOnHold(true);
                        }
                        if (!MtcCall.this.isOnHeld() && MtcCallUtils.isHoldMediaOnVoiceCallByRemoteEnd(mediaInfo)) {
                            MtcCall.this.log("Voice call is on HELD");
                            MtcCall.this.setOnHeld(true);
                        }
                    }
                } else {
                    MtcCall.this.setVideoHoldState(mediaInfo);
                }
            }
            MtcCall.this.setVideoState(mediaInfo);
            MtcCall.this.setUpdateState(0);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 6, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallUpdated(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
            if (MtcCall.DBG) {
                MtcCall.this.log("onUpdated :: " + MtcCall.this);
            }
        }

        private void onUpdateFailed(CallReasonInfo callReasonInfo) {
            MtcCall.this.setUpdateState(0);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallUpdateFailed(MtcCall.this, callReasonInfo);
            }
        }

        private void onIncomingUpdate(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            int updateState = MtcCall.this.getUpdateState();
            MtcCall mtcCall = MtcCall.this;
            if (updateState == 1) {
                MtcCall.rejectInternal(mtcCall, 1211, 1616);
                return;
            }
            mtcCall.setUpdateState(2);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallUpdateReceived(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        private void onIncomingResume(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            MtcCall.this.setUpdateState(3);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallUpdateResumeReceived(MtcCall.this, callInfo, mediaInfo, suppInfo);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void onIncomingCallReceived(IncomingMtcCall incomingMtcCall) {
            MtcCall.this.setDetails(512, false);
            MtcCall.this.setRemoteNumber(incomingMtcCall.callerPartyNum);
            MtcCall.this.updateCallExtras(incomingMtcCall);
            MtcCall.this.mCT.updateCallState(MtcCall.this, 10, null);
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallIncomingReceived(MtcCall.this, incomingMtcCall);
            }
        }

        private void onCallInfoChanged(CallInfo callInfo) {
            if (MtcCall.this.hasListener()) {
                MtcCall.this.mListener.onCallInfoChanged(MtcCall.this, callInfo);
            }
        }

        private void onEctCompleted(int i, CallReasonInfo callReasonInfo) {
            if (MtcCall.this.hasListener()) {
                MtcCall mtcCall = MtcCall.this;
                if (i != 0) {
                    mtcCall.mListener.onCallTransferred(MtcCall.this);
                } else {
                    mtcCall.mListener.onCallTransferFailed(MtcCall.this, callReasonInfo);
                }
            }
        }

        private void onReplacedBy(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo, long j, int i) {
            MtcCall mtcCall;
            MtcCall.this.logi("REPLACED_BY :: newCallId=" + Long.toHexString(j));
            if (MtcCall.this.hasListener()) {
                if (j == 0) {
                    MtcCall.this.updateCallParameters(callInfo, mediaInfo, suppInfo);
                    mtcCall = null;
                } else {
                    MtcCall mtcCall2 = MtcCall.this;
                    MtcCall mtcCall3 = new MtcCall(mtcCall2.mContext, mtcCall2.mCT, 0, -1, "RB");
                    mtcCall3.updateNativeCallObject(j);
                    mtcCall3.setCallType(MtcCallInfo.getCallType(callInfo));
                    mtcCall3.setCallState(2);
                    mtcCall3.updateCallParameters(callInfo, mediaInfo, suppInfo);
                    MtcCall.this.mCT.updateCallState(mtcCall3, 1, null);
                    mtcCall = mtcCall3;
                }
                if (i == 0) {
                    MtcCall.this.mListener.onCallTransferReceived(MtcCall.this, mtcCall, callInfo, mediaInfo, suppInfo);
                }
            }
        }

        private void onCallPushCompleted(int i, CallReasonInfo callReasonInfo) {
            MtcCall.this.logi("CALL_PUSH_COMPLETED :: result=" + i);
            if (MtcCall.this.hasListener()) {
                MtcCall mtcCall = MtcCall.this;
                if (i != 0) {
                    mtcCall.mListener.onCallPushRequestCompleted(MtcCall.this);
                } else {
                    mtcCall.mListener.onCallPushRequestFailed(MtcCall.this, callReasonInfo);
                }
            }
        }

        private void onNotifyInfo(int i, String str, int i2, boolean z) {
            MtcCall.this.logi("NOTIFY_INFO :: type=" + i + ", strV=" + str + ", intV=" + i2 + ", boolV=" + z);
            boolean zIsInfoTypeForMediaSession = MtcCallUtils.isInfoTypeForMediaSession(i);
            MtcCall mtcCall = MtcCall.this;
            if (zIsInfoTypeForMediaSession) {
                mtcCall.mMediaSession.notifyMediaInfoChanged(i, i2, str);
            } else if (mtcCall.hasListener()) {
                MtcCall.this.mListener.onCallInfoUpdated(MtcCall.this, i, str, i2, z);
            }
        }
    }

    public static MtcConference getConference(MtcCall mtcCall) {
        if (mtcCall != null) {
            return mtcCall.getConferenceInterface();
        }
        return null;
    }

    public static void extendToConference(MtcCall mtcCall, UsersInfo usersInfo) {
        MtcConference conference = getConference(mtcCall);
        if (conference != null) {
            conference.extendToConference(usersInfo);
        }
    }

    public static void merge(MtcCall mtcCall, UsersInfo usersInfo) {
        MtcConference conference = getConference(mtcCall);
        if (conference != null) {
            conference.merge(usersInfo);
        }
    }

    public static void inviteParticipants(MtcCall mtcCall, UsersInfo usersInfo) {
        MtcConference conference = getConference(mtcCall);
        if (conference != null) {
            conference.inviteParticipants(usersInfo);
        }
    }

    public static void removeParticipants(MtcCall mtcCall, UsersInfo usersInfo) {
        MtcConference conference = getConference(mtcCall);
        if (conference != null) {
            conference.removeParticipants(usersInfo);
        }
    }

    public static void setListener(MtcCall mtcCall, MtcConference.Listener listener) {
        MtcConference conference = getConference(mtcCall);
        if (conference != null) {
            conference.setListener(listener);
        }
    }
}
