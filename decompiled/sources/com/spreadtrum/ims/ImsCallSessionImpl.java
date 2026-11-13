package com.spreadtrum.ims;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.telecom.VideoProfile;
import android.telephony.PhoneNumberUtils;
import android.telephony.Rlog;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsCallSessionListener;
import android.telephony.ims.ImsConferenceState;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsStreamMediaProfile;
import android.telephony.ims.ImsSuppServiceNotification;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import android.text.TextUtils;
import android.util.Log;
import android.view.Surface;
import com.android.ims.internal.ImsManagerEx;
import com.android.internal.telephony.LastCallFailCause;
import com.android.internal.telephony.gsm.SuppServiceNotification;
import com.android.unisoc.telephony.RadioInteractor;
import com.spreadtrum.ims.datachannel.ImsDataChannel;
import com.spreadtrum.ims.datachannel.ImsDataChannelService;
import com.spreadtrum.ims.utils.Base58;
import com.spreadtrum.ims.vt.ImsVideoCallProvider;
import com.spreadtrum.ims.vt.VideoCallEngine;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import org.json.JSONException;
import org.json.JSONObject;
import vendor.unisoc.hardware.radio.ims.QosFilterExt;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsCallSessionImpl extends ImsCallSessionImplBase {
    private static final int ACTION_COMPLETE_ACCEPT = 4;
    private static final int ACTION_COMPLETE_ACCEPT_AS_AUDIO = 15;
    private static final int ACTION_COMPLETE_ADD_PARTICIPANT = 10;
    private static final int ACTION_COMPLETE_CONFERENCE = 9;
    private static final int ACTION_COMPLETE_CONSULTATTVT_TRANSFER = 17;
    private static final int ACTION_COMPLETE_DEFLECT = 7;
    private static final int ACTION_COMPLETE_DIAL = 1;
    private static final int ACTION_COMPLETE_DIAL_USSD = 19;
    private static final int ACTION_COMPLETE_GET_CALL_FAIL_CAUSE = 13;
    private static final int ACTION_COMPLETE_HANGUP = 5;
    private static final int ACTION_COMPLETE_HOLD = 2;
    private static final int ACTION_COMPLETE_HOLD_ACTIVE = 18;
    private static final int ACTION_COMPLETE_MERGE = 8;
    private static final int ACTION_COMPLETE_REJECT = 6;
    private static final int ACTION_COMPLETE_REMOVE_PARTICIPANT = 12;
    private static final int ACTION_COMPLETE_RESUME = 3;
    private static final int ACTION_COMPLETE_RINGBACK_TONE = 11;
    private static final int ACTION_COMPLETE_SEND_USSD = 14;
    private static final int ACTION_COMPLETE_TRANSFER = 16;
    private static final String ANONYMOUS_INVALID_HOST = "@anonymous.invalid";
    private static final int CALL_ANSWERED_ELSEWHERE = 2100;
    private static final int CALL_RAT_INVALID = -1;
    private static final int CALL_RAT_VOLTE = 2;
    private static final int CALL_RAT_VONR = 1;
    private static final int CALL_RAT_VOWIFI = 3;
    private static final int CALL_REJECTED_ELSEWHERE = 1017;
    private static final int CODE_LOCAL_CALL_IMS_HANDOVER_RETRY = 151;
    private static final int EVENT_CALL_TEXT_INFOR = 1009;
    private static final int EVENT_CLOSE_SESSION = 1011;
    private static final int EVENT_EARLY_MEDIA_STATE_CHANGE = 1001;
    private static final int EVENT_HOLD_TONE = 1007;
    private static final int EVENT_ON_IMS_USSD = 1006;
    private static final int EVENT_RTT_CPS_CAPABILITY_CHANGE = 1002;
    private static final int EVENT_RTT_MESSAGE_RECEIVED = 1004;
    private static final int EVENT_SEND_DTMF_DONE = 1008;
    private static final int EVENT_SET_RTT_CHANNEL_DONE = 1003;
    private static final int EVENT_SIMMGR_SIM_STATE_CHANGE = 1005;
    private static final int EVENT_SSN = 1010;
    private static final String FLASH_CALL_ACK_TAG = "flash_call_ack";
    private static final String FLASH_CALL_MESSAGE = "fcmsg";
    private static final String FLASH_CALL_MESSAGE_ACK = "fcack";
    private static final String FLASH_CALL_TAG = "flash_call";
    private static final int IMS_AUDIO_QUALITY_EXC_UNSOL_EVENTID = 260;
    private static final int IMS_AUDIO_QUALITY_EXC_UNSOL_SCENEID = 4161;
    private static final String IMS_CONFERENCE_ID = "id";
    public static final String LOCAL_STATUS = "local_status";
    public static final int NET_PLAY_TONES = 1;
    private static final int OEM_CAUSE_2_REDIAL_WHEN_IMS_REGISTERING = 61442;
    private static final int OEM_CAUSE_3_EMERGENCY_TEMP_FAILURE = 61443;
    private static final int OEM_CAUSE_4_EMERGENCY_PERM_FAILURE = 61444;
    public static final String REMOTE_STATUS = "remote_status";
    private static final int RIL_RTT_CHANNEL_CLOSED = 0;
    private static final int RIL_RTT_CHANNEL_OPEN = 1;
    private static final int SIM_ABSENT_AT = 25;
    private static final int SIM_ABSENT_PLUGOUT = 34;
    private static final String SIP_INVITE_HEADER_CALL_INFO = "Call-Info";
    private static final int SPECIAL_CODE_SEND_DOWNGRADE_AUDIO_COMMAND = 99;
    private static final int SPECIAL_CODE_SEND_DOWNGRADE_RX_COMMAND = 98;
    private static final int SPECIAL_CODE_SEND_DOWNGRADE_TX_COMMAND = 97;
    private static final long SSN_DELAY_MSEC = 1000;
    private static final String TAG = ImsCallSessionImpl.class.getSimpleName();
    private static final String TRAN_KEY_PREVENTING_FRAUD_BOOL = "tran_key_preventing_fraud_bool";
    private static final String VISUALIZED_VOICE_CALL = "isVisualizedCall=1";
    private static final int VODEO_CALL_FDN_BLOCKED = 241;
    private String AMR;
    private String CALL_FAIL_NORMAL_CAUSE_1;
    private String CALL_FAIL_NORMAL_CAUSE_2;
    private String CALL_FAIL_NORMAL_CAUSE_3;
    private String EMERGENCY_PERM_FAILURE_CAUSE;
    private String EVS_NB;
    private String EVS_SWB;
    private String EVS_WB;
    private int RESUME_FAILED_CAUSE;
    private boolean mAllowEmergencyVideoCalls;
    private List<Listener> mCallSessionImplListeners;
    private String mCallee;
    public boolean mCancelVideoDowngradeToastForCVRSOrCVAT;
    private AsyncResult mCatchSuppServiceInfo;
    public ImsRadioInterface mCi;
    private boolean mConferenceDriverCallUpdated;
    private boolean mConferenceHost;
    private Object mConferenceLock;
    private Context mContext;
    private boolean mDesiredMute;
    private boolean mDisableHoldTone;
    private int mDisconnCause;
    private ImsHandler mHandler;
    public ImsCallProfile mImsCallProfile;
    private ImsCallSessionListener mImsCallSessionListener;
    private ImsConferenceState mImsConferenceState;
    public ImsDriverCall mImsDriverCall;
    public ImsServiceCallTracker mImsServiceCallTracker;
    private ImsVideoCallProvider mImsVideoCallProvider;
    public boolean mInLocalCallForward;
    private boolean mIsConferenceActived;
    private boolean mIsConferenceHeld;
    boolean mIsDialWithVideoCall;
    private boolean mIsGoogleDialer;
    private boolean mIsInLocalConference;
    private boolean mIsLocalHold;
    private MergeStatus mIsMegerAction;
    public boolean mIsNewConfSession;
    private boolean mIsPendingTerminate;
    private boolean mIsRemoteHold;
    private boolean mIsResumeRequestAction;
    private boolean mIsRxDisable;
    boolean mIsSupportCVA;
    boolean mIsSupportCVAT;
    boolean mIsSupportCVRS;
    private boolean mIsSupportRejectedElsewhere;
    boolean mIsSupportScreenInteraction;
    public boolean mIsSupportTxRxVideo;
    boolean mIsSupportVisualizedCall;
    private boolean mIsTxDisable;
    public boolean mIsVideoAnnounce;
    private ImsCallProfile mLocalCallProfile;
    private boolean mLocalConferenceUpdate;
    private ImsCallProfile mLocalRequestProfile;
    private int mMaxConferenceParticipants;
    public boolean mMultiVideoCallDisabled;
    private ImsCallProfile mRemoteCallProfile;
    private ImsCallProfile mRemoteRequestProfile;
    private RadioInteractor mRi;
    private boolean mRttChannelDesired;
    private boolean mRttChannelEnabled;
    private boolean mRttSupport;
    private int mServiceId;
    private boolean mShowConferenceSizeLimitToast;
    private int mState;
    private boolean mSupportRetryEccWhenFailed;
    private UpdateRequest mUpdateRequest;
    private int mVideoState;

    private enum ImsCallExtInforTag {
        TAG_NONE,
        TAG_INDENTIFY,
        TAG_NOTIFY,
        TAG_TEXT_REJECT,
        TAG_TEXT_ESTABLISH,
        TAG_MO_CALLFORWARD_NUMBER,
        TAG_COLORING_VALUE,
        TAG_CALL_RAT
    }

    public interface Listener {
        void onDisconnected(ImsCallSessionImpl imsCallSessionImpl);

        void onUpdate(ImsCallSessionImpl imsCallSessionImpl);
    }

    public enum MergeStatus {
        MERGE_UNKNOWN,
        MERGE_START,
        MERGE_COMPLETED,
        MERGE_END
    }

    private enum UpdateRequest {
        UPDATE_NONE,
        UPDATE_HOLD,
        UPDATE_RESUME
    }

    public ImsCallSessionImpl(ImsCallProfile profile, ImsCallSessionListener listener, Context context, ImsRadioInterface ci, ImsServiceCallTracker callTracker) {
        this(null, profile, listener, context, ci, callTracker);
    }

    public ImsCallSessionImpl(ImsDriverCall dc, ImsCallProfile profile, ImsCallSessionListener listener, Context context, ImsRadioInterface ci, ImsServiceCallTracker callTracker) throws JSONException {
        this.mCallSessionImplListeners = new CopyOnWriteArrayList();
        this.mState = 0;
        this.mImsCallProfile = new ImsCallProfile();
        this.mLocalCallProfile = new ImsCallProfile(1, 3);
        this.mRemoteCallProfile = new ImsCallProfile(1, 3);
        this.mLocalRequestProfile = new ImsCallProfile();
        this.mRemoteRequestProfile = new ImsCallProfile();
        this.mDisconnCause = 0;
        this.mDesiredMute = false;
        this.mIsMegerAction = MergeStatus.MERGE_UNKNOWN;
        this.mConferenceLock = new Object();
        this.mConferenceHost = false;
        this.mIsConferenceHeld = false;
        this.mIsConferenceActived = false;
        this.mIsTxDisable = false;
        this.mIsRxDisable = false;
        this.mIsInLocalConference = false;
        this.mInLocalCallForward = false;
        this.mDisableHoldTone = false;
        this.mConferenceDriverCallUpdated = false;
        this.mIsSupportRejectedElsewhere = false;
        this.mIsNewConfSession = false;
        this.mAllowEmergencyVideoCalls = false;
        this.mRttSupport = false;
        this.mRttChannelEnabled = false;
        this.mRttChannelDesired = false;
        this.mCatchSuppServiceInfo = null;
        this.mIsGoogleDialer = false;
        this.AMR = "voicetype=1";
        this.EVS_NB = "voicetype=4";
        this.EVS_WB = "voicetype=8";
        this.EVS_SWB = "voicetype=16";
        this.mShowConferenceSizeLimitToast = false;
        this.mMaxConferenceParticipants = 5;
        this.CALL_FAIL_NORMAL_CAUSE_1 = "16";
        this.CALL_FAIL_NORMAL_CAUSE_2 = "31";
        this.CALL_FAIL_NORMAL_CAUSE_3 = "999";
        this.EMERGENCY_PERM_FAILURE_CAUSE = "326";
        this.mSupportRetryEccWhenFailed = false;
        this.RESUME_FAILED_CAUSE = 174;
        this.mUpdateRequest = UpdateRequest.UPDATE_NONE;
        this.mImsCallProfile = profile;
        this.mImsCallSessionListener = listener;
        this.mContext = context;
        this.mCi = ci;
        this.mImsServiceCallTracker = callTracker;
        this.mServiceId = this.mImsServiceCallTracker.mServiceId;
        this.mHandler = new ImsHandler(context.getMainLooper());
        this.mIsGoogleDialer = ImsUtils.isGoogleDialer(this.mContext);
        this.mIsSupportCVRS = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_CUSTOMIZED_VIDEO_RINGING_SIGNAL, this.mContext);
        this.mIsSupportCVAT = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_CUSTOMIZED_VIDEO_ALERTING_TONE, this.mContext);
        this.mIsSupportCVA = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_CUSTOMIZED_VIDEO_ANNOUNCEMENTS, this.mContext);
        this.mIsSupportVisualizedCall = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_VISUALIZED_VOICE_CALL, this.mContext);
        this.mIsSupportScreenInteraction = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_SCREEN_INTERACTION, this.mContext);
        this.mIsSupportRejectedElsewhere = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_REJECTED_ELSEWHERE, this.mContext);
        this.mSupportRetryEccWhenFailed = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SUPPORT_RETRY_ECC_WHEN_FAILED_BOOL, this.mContext);
        this.mMultiVideoCallDisabled = !ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_CARRIER_SUPPORT_MULTI_VIDEO_CALL, this.mContext);
        this.mIsSupportTxRxVideo = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_CARRIER_SUPPORT_VIDEO_CALL_TX_RX_CONTROL, this.mContext);
        this.mAllowEmergencyVideoCalls = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), "allow_emergency_video_calls_bool", this.mContext);
        this.mRi = new RadioInteractor(this.mContext);
        if (dc != null) {
            this.mImsDriverCall = new ImsDriverCall(dc);
            updateImsCallProfileFromDC(dc);
        } else {
            setImsFlashCallInfo(profile);
        }
        if (this.mImsCallProfile != null) {
            this.mVideoState = ImsCallProfile.getVideoStateFromImsCallProfile(this.mImsCallProfile);
        }
        this.mDisableHoldTone = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_CARRIER_DISABLE_PLAY_HOLD_TONE, this.mContext);
        this.mRttSupport = ImsService.isRttSupported(getServiceId(), this.mContext);
        this.mShowConferenceSizeLimitToast = ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_SHOW_CONFERENCE_MAX_SIZE_LIMIT_TOAST, this.mContext);
        int maxConferenceParticipants = ImsService.getIntCarrierConfigByServiceId(getServiceId(), CarrierConfigStrings.KEY_IMS_CONFERENCE_SIZE_LIMIT_INT, this.mContext);
        if (maxConferenceParticipants != -1) {
            this.mMaxConferenceParticipants = maxConferenceParticipants;
        }
        this.mImsVideoCallProvider = new ImsVideoCallProvider(this, ci, this.mContext);
        this.mCi.setOnSuppServiceNotification(this.mHandler, 1010, null);
        registerRadioInteractorEvent();
        if (this.mRttSupport) {
            registerCPSCapabilityChange();
            registerRttMessageReceived();
        }
        this.mCi.registerForRealOnImsUssd(this.mHandler, 1006, null);
        this.mCi.registerForImsCallTextInforChanged(this.mHandler, 1009, null);
    }

    private boolean updateImsCallProfileFromDC(ImsDriverCall dc) {
        if (dc == null) {
            return false;
        }
        if (dc.negStatusPresent == 1 && dc.negStatus == 2 && !dc.isRttCall() && ((this.mImsDriverCall == null || !this.mImsDriverCall.isRttCall()) && dc.state != ImsDriverCall.State.INCOMING)) {
            return false;
        }
        if (this.mImsCallProfile == null) {
            this.mImsCallProfile = new ImsCallProfile();
        }
        updateEcnamInfo(dc);
        boolean isImsCallProfileUpdate = updateCallNumberName(dc);
        updateCallTypeFromDC(dc);
        boolean isImsCallProfileUpdate2 = isImsCallProfileUpdate | updateRTTCallProfileFromDC(dc) | updateCVRSCallProfileFromDC(dc) | updateCVATCallProfileFromDC(dc) | updateVisualizedCallProfileFromDC(dc) | updateAudioQualityFormDC(dc) | updateScreenInteraction(dc);
        updateVideoAnnounceFromDC(dc);
        boolean isImsCallProfileUpdate3 = isImsCallProfileUpdate2 | updateLocalCallProfile(dc) | updateRemoteCallProfile(dc);
        updateMtConference(dc);
        this.mImsCallProfile.setCallExtra(ImsManagerEx.IMS_CALL_EXTRA_CALL_INDEX, "" + dc.index);
        return isImsCallProfileUpdate3;
    }

    public void updateVideoTxRxState(boolean disableTX, boolean disableRX) {
        Log.d(TAG, "updateVideoTxRxState-> mIsTxDisable:" + this.mIsTxDisable + " ->" + disableTX + " mIsRxDisable:" + this.mIsRxDisable + " ->" + disableRX);
        if (this.mImsDriverCall == null || (this.mIsTxDisable == disableTX && this.mIsRxDisable == disableRX)) {
            Log.d(TAG, "updateVideoTxRxState-> dc:" + this.mImsDriverCall);
            return;
        }
        this.mIsTxDisable = disableTX;
        this.mIsRxDisable = disableRX;
        if (this.mImsDriverCall.isVideoCall()) {
            if (this.mIsTxDisable) {
                this.mImsCallProfile.mCallType = 6;
            } else if (this.mIsRxDisable) {
                this.mImsCallProfile.mCallType = 5;
            } else {
                this.mImsCallProfile.mCallType = 4;
            }
        }
        Log.d(TAG, "updateVideoTxRxState-> mImsCallProfile.mCallType:" + this.mImsCallProfile.mCallType);
        try {
            if (this.mImsCallSessionListener != null) {
                this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    /* JADX WARN: Code duplicated, block: B:61:0x00d3 A[Catch: RuntimeException -> 0x00d7, TRY_LEAVE, TryCatch #0 {RuntimeException -> 0x00d7, blocks: (B:52:0x00ba, B:54:0x00be, B:57:0x00c9, B:59:0x00cd, B:61:0x00d3), top: B:81:0x00ba }] */
    public boolean updateFromDc(ImsDriverCall dc) {
        if (isImsSessionInvalid() || dc == null) {
            Log.d(TAG, "updateFromDc->ImsSessionInvalid! dc:" + dc);
            return false;
        }
        boolean knownState = !(this.mImsDriverCall == null || dc == null || this.mImsDriverCall.state != dc.state) || (this.mImsDriverCall == null && ImsDriverCall.State.DIALING == dc.state);
        boolean hasUpdate = 0 != 0 || updateImsCallProfileFromDC(dc);
        ImsDriverCall.State state = dc.state;
        boolean[] conferenceResult = updateConferenceHostState();
        if (this.mConferenceHost) {
            if (this.mIsConferenceHeld) {
                state = ImsDriverCall.State.HOLDING;
            } else if (this.mIsConferenceActived) {
                state = ImsDriverCall.State.ACTIVE;
            }
        }
        Log.d(TAG, "updateFromDc->mIsConferenceHeld:" + this.mIsConferenceHeld + " mIsConferenceActived:" + this.mIsConferenceActived + " mIsMegerAction:" + this.mIsMegerAction);
        if (this.mIsLocalHold) {
            if (dc.state == ImsDriverCall.State.ACTIVE) {
                state = ImsDriverCall.State.HOLDING;
            } else if (dc.state == ImsDriverCall.State.HOLDING) {
                this.mIsLocalHold = false;
            }
        }
        updateCallSessionState(state, conferenceResult[2], conferenceResult[0]);
        if (this.mImsDriverCall == null) {
            this.mImsDriverCall = new ImsDriverCall(dc);
            hasUpdate = true;
        }
        boolean hasUpdate2 = this.mImsDriverCall.update(dc) || hasUpdate;
        if (!hasUpdate2 || !knownState) {
            if (!hasUpdate2 || !knownState || (this.mImsVideoCallProvider != null && this.mImsVideoCallProvider.mLocalRequestProfile != null)) {
                notifySessionUpdate();
            }
        } else {
            try {
                if (this.mImsCallSessionListener != null) {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                }
                if (!hasUpdate2) {
                    notifySessionUpdate();
                } else {
                    notifySessionUpdate();
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
        boolean hasUpdate3 = hasUpdate2 || conferenceResult[0] || conferenceResult[1];
        Log.d(TAG, "updateFromDc->hasUpdate:" + hasUpdate3 + " dc:" + dc);
        if (this.mIsPendingTerminate) {
            terminate(this.mDisconnCause == 0 ? 501 : this.mDisconnCause);
        }
        return hasUpdate3;
    }

    private boolean[] updateConferenceHostState() {
        boolean[] result = new boolean[3];
        boolean conferenceHeldStateChange = false;
        boolean conferenceActiveStateChange = false;
        boolean conferenceResumed = false;
        if (this.mConferenceHost) {
            boolean conferenceHeld = false;
            boolean conferenceActive = false;
            for (Map.Entry<String, Bundle> entry : this.mImsConferenceState.mParticipants.entrySet()) {
                String stateString = entry.getValue().getString(LOCAL_STATUS);
                if (stateString != null) {
                    ImsDriverCall.State conferenceState = ImsDriverCall.ConferenceStringToState(stateString);
                    if (conferenceState == ImsDriverCall.State.HOLDING) {
                        conferenceHeld = true;
                    } else if (conferenceState == ImsDriverCall.State.ACTIVE) {
                        conferenceActive = true;
                    }
                }
            }
            if (conferenceHeld && conferenceActive) {
                conferenceActive = false;
                Log.d(TAG, "updateFromDc->conferenceHeld and conferenceActive both true!");
            }
            if (conferenceActive && this.mIsConferenceHeld) {
                conferenceResumed = true;
            }
            if (conferenceHeld != this.mIsConferenceHeld) {
                this.mIsConferenceHeld = conferenceHeld;
                conferenceHeldStateChange = true;
            }
            if (this.mIsConferenceActived != conferenceActive) {
                this.mIsConferenceActived = conferenceActive;
                conferenceActiveStateChange = true;
            }
            Log.d(TAG, "updateConferenceHostState->conferenceHeld:" + conferenceHeld + " conferenceResumed:" + conferenceResumed);
        }
        result[0] = conferenceHeldStateChange;
        result[1] = conferenceActiveStateChange;
        result[2] = conferenceResumed;
        return result;
    }

    private void updateCallSessionState(ImsDriverCall.State state, boolean conferenceresumed, boolean conferenceheldstatechange) {
        ImsStreamMediaProfile mediaProfile;
        switch (state) {
            case DIALING:
                if (this.mImsCallProfile != null && this.mImsCallProfile.mMediaProfile != null) {
                    this.mImsCallProfile.mMediaProfile.mAudioDirection = 0;
                    break;
                }
                break;
            case ALERTING:
                try {
                    this.mState = 2;
                    if ((this.mImsDriverCall == null || this.mImsDriverCall.state != ImsDriverCall.State.ALERTING) && this.mImsCallSessionListener != null && this.mImsCallProfile != null) {
                        Log.i(TAG, "updateCallSessionState->mImsCallProfile.mMediaProfile:" + this.mImsCallProfile.mMediaProfile);
                        this.mImsCallSessionListener.callSessionProgressing(this.mImsCallProfile.mMediaProfile);
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    return;
                }
                break;
            case ACTIVE:
                if (this.mImsCallProfile != null && (mediaProfile = this.mImsCallProfile.mMediaProfile) != null && this.mState != 4) {
                    mediaProfile.mAudioDirection = 3;
                }
                this.mState = 4;
                if (this.mLocalConferenceUpdate && this.mIsInLocalConference) {
                    this.mLocalConferenceUpdate = false;
                    this.mCi.imsEnableLocalConference(true, null);
                }
                try {
                    if (this.mImsCallSessionListener != null) {
                        if ((this.mImsDriverCall != null && this.mImsDriverCall.state == ImsDriverCall.State.HOLDING) || conferenceresumed) {
                            this.mImsCallSessionListener.callSessionResumed(this.mImsCallProfile);
                            this.mUpdateRequest = UpdateRequest.UPDATE_NONE;
                        } else {
                            if (!isCallStateEstablishing() && this.mImsDriverCall != null) {
                                if (this.mUpdateRequest == UpdateRequest.UPDATE_HOLD && this.mImsDriverCall != null && this.mImsCallSessionListener != null && this.mImsDriverCall.state == ImsDriverCall.State.ACTIVE) {
                                    Log.i(TAG, "updateCallSessionState->callSessionHoldFailed!");
                                    this.mImsCallSessionListener.callSessionHoldFailed(new ImsReasonInfo(0, 0, "Hold Failed"));
                                    this.mUpdateRequest = UpdateRequest.UPDATE_NONE;
                                    break;
                                }
                            }
                            this.mImsCallSessionListener.callSessionInitiated(this.mImsCallProfile);
                        }
                    }
                } catch (RuntimeException e2) {
                    e2.printStackTrace();
                    return;
                }
                break;
            case HOLDING:
                if (this.mLocalConferenceUpdate && !this.mIsInLocalConference) {
                    this.mLocalConferenceUpdate = false;
                    this.mCi.imsEnableLocalConference(false, null);
                }
                try {
                    if (this.mImsDriverCall != null && this.mImsCallSessionListener != null && (this.mImsDriverCall.state != ImsDriverCall.State.HOLDING || conferenceheldstatechange)) {
                        this.mImsCallSessionListener.callSessionHeld(this.mImsCallProfile);
                    }
                    if (this.mUpdateRequest == UpdateRequest.UPDATE_RESUME && this.mImsDriverCall != null && this.mImsCallSessionListener != null && this.mImsDriverCall.state == ImsDriverCall.State.HOLDING) {
                        Log.i(TAG, "updateCallSessionState->callSessionResumeFailed!");
                        this.mImsCallSessionListener.callSessionResumeFailed(new ImsReasonInfo(0, 0, "Resume Failed"));
                        this.mUpdateRequest = UpdateRequest.UPDATE_NONE;
                        break;
                    }
                } catch (RuntimeException e3) {
                    e3.printStackTrace();
                    return;
                }
                break;
            case INCOMING:
            case WAITING:
                break;
            case DISCONNECTED:
                this.mState = 8;
                try {
                    if (this.mImsCallSessionListener != null) {
                        this.mImsCallSessionListener.callSessionTerminated(new ImsReasonInfo(this.mDisconnCause, 0));
                    }
                } catch (RuntimeException e4) {
                    e4.printStackTrace();
                    return;
                }
                break;
            default:
                Log.w(TAG, "updateCallSessionState->state is error.");
                break;
        }
    }

    private boolean isCallStateEstablishing() {
        if (this.mImsDriverCall == null) {
            return false;
        }
        return this.mImsDriverCall.state == ImsDriverCall.State.DIALING || this.mImsDriverCall.state == ImsDriverCall.State.ALERTING || this.mImsDriverCall.state == ImsDriverCall.State.INCOMING || this.mImsDriverCall.state == ImsDriverCall.State.WAITING;
    }

    private boolean isImsSessionInvalid() {
        boolean invalid = this.mState == -1;
        if (invalid) {
            Log.w(TAG, "isImsSessionInvalid session is invalid");
        }
        return invalid;
    }

    public void addListener(Listener listener) {
        if (isImsSessionInvalid()) {
            return;
        }
        if (listener == null) {
            Log.w(TAG, "addListener->Listener is null!");
        }
        synchronized (this.mCallSessionImplListeners) {
            if (!this.mCallSessionImplListeners.contains(listener)) {
                this.mCallSessionImplListeners.add(listener);
            } else {
                Log.w(TAG, "Listener already add :" + listener);
            }
        }
    }

    public void removeListener(Listener listener) {
        if (isImsSessionInvalid()) {
            return;
        }
        if (listener == null) {
            Log.w(TAG, "removeListener->Listener is null!");
        }
        synchronized (this.mCallSessionImplListeners) {
            if (this.mCallSessionImplListeners.contains(listener)) {
                this.mCallSessionImplListeners.remove(listener);
            } else {
                Log.w(TAG, "removeListener listener not find " + listener);
            }
        }
    }

    private void notifySessionUpdate() {
        if (isImsSessionInvalid()) {
            return;
        }
        synchronized (this.mCallSessionImplListeners) {
            for (Listener l : this.mCallSessionImplListeners) {
                l.onUpdate(this);
            }
        }
    }

    public void notifySessionDisconnected() {
        this.mState = 8;
        this.mCi.getLastCallFailCause(this.mHandler.obtainMessage(13, this));
        synchronized (this.mCallSessionImplListeners) {
            for (Listener l : this.mCallSessionImplListeners) {
                l.onDisconnected(this);
                Log.i(TAG, "notifySessionDisconnected..l=" + l);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String messageToString(int message) {
        switch (message) {
            case 1:
                return "ACTION_COMPLETE_DIAL";
            case 2:
                return "ACTION_COMPLETE_HOLD";
            case 3:
                return "ACTION_COMPLETE_RESUME";
            case 4:
                return "ACTION_COMPLETE_ACCEPT";
            case 5:
                return "ACTION_COMPLETE_HANGUP";
            case 6:
                return "ACTION_COMPLETE_REJECT";
            case 7:
                return "ACTION_COMPLETE_DEFLECT";
            case 8:
                return "ACTION_COMPLETE_MERGE";
            case 9:
                return "ACTION_COMPLETE_CONFERENCE";
            case 10:
                return "ACTION_COMPLETE_ADD_PARTICIPANT";
            case 11:
                return "ACTION_COMPLETE_RINGBACK_TONE";
            case 12:
                return "ACTION_COMPLETE_REMOVE_PARTICIPANT";
            case 13:
                return "ACTION_COMPLETE_GET_CALL_FAIL_CAUSE";
            case 14:
                return "ACTION_COMPLETE_SEND_USSD";
            case 15:
                return "ACTION_COMPLETE_ACCEPT_AS_AUDIO";
            case 18:
                return "ACTION_COMPLETE_HOLD_ACTIVE";
            case 19:
                return "ACTION_COMPLETE_DIAL_USSD";
            case 1001:
                return "EVENT_EARLY_MEDIA_STATE_CHANGE";
            case 1002:
                return "EVENT_RTT_CPS_CAPABILITY_CHANGE";
            case 1003:
                return "EVENT_SET_RTT_CHANNEL_DONE";
            case 1004:
                return "EVENT_RTT_MESSAGE_RECEIVED";
            case 1005:
                return "EVENT_SIMMGR_SIM_STATE_CHANGE";
            case 1006:
                return "EVENT_ON_IMS_USSD";
            case 1007:
                return "EVENT_HOLD_TONE";
            case 1008:
                return "EVENT_SEND_DTMF_DONE";
            case 1009:
                return "EVENT_CALL_TEXT_INFOR";
            case 1010:
                return "EVENT_SSN";
            case 1011:
                return "EVENT_CLOSE_SESSION";
            default:
                return "messageToString unknown message:" + message;
        }
    }

    private class ImsHandler extends Handler {
        ImsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            AsyncResult ar = (AsyncResult) msg.obj;
            Log.i(ImsCallSessionImpl.TAG, "handleMessage->message:" + ImsCallSessionImpl.this.messageToString(msg.what));
            switch (msg.what) {
                case 1:
                    if (ar != null && ar.exception != null && ImsCallSessionImpl.this.mImsCallSessionListener != null) {
                        Log.w(ImsCallSessionImpl.TAG, "handleMessage->ACTION_COMPLETE_DIAL error!");
                        ImsCallSessionImpl.this.mCi.getLastCallFailCause(ImsCallSessionImpl.this.mHandler.obtainMessage(13, this));
                    }
                    ImsCallSessionImpl.this.mImsServiceCallTracker.dialOperationComplete();
                    break;
                case 2:
                case 18:
                    ImsCallSessionImpl.this.handleHoldAction(ar);
                    break;
                case 3:
                    ImsCallSessionImpl.this.handleResumeAction(ar);
                    break;
                case 4:
                case 7:
                case 11:
                case 12:
                case 16:
                    ImsCallSessionImpl.this.handleExceptionEvent(ar, msg);
                    break;
                case 5:
                    ImsCallSessionImpl.this.handleExceptionEvent(ar, msg);
                    ImsCallSessionImpl.this.mImsServiceCallTracker.pollCallsWhenSafe();
                    break;
                case 6:
                    ImsCallSessionImpl.this.handleRejectAction(ar);
                    break;
                case 8:
                    ImsCallSessionImpl.this.handleMergeAction(ar);
                    break;
                case 9:
                    ImsCallSessionImpl.this.handleConferenceAction(ar);
                    break;
                case 10:
                    ImsCallSessionImpl.this.handleAddParticipantAction(ar);
                    break;
                case 13:
                    ImsCallSessionImpl.this.handleCallFailCauseAction(ar);
                    break;
                case 14:
                    ImsCallSessionImpl.this.handleSendUssdAction(ar);
                    break;
                case 17:
                    ImsCallSessionImpl.this.handleConsultattvtTransferAction(ar);
                    break;
                case 19:
                    ImsCallSessionImpl.this.handleDialUssdAction(ar);
                    break;
                case 1001:
                case 1007:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsCallSessionImpl.TAG, "handleMessage->EVENT_HOLD_TONE or handleMessage->EVENT_EARLY_MEDIA_STATE_CHANGE error!");
                        } else if (ar.result instanceof Integer) {
                            ImsCallSessionImpl.this.handleToneEvent(((Integer) ar.result).intValue(), msg.what);
                        }
                    }
                    break;
                case 1002:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsCallSessionImpl.TAG, "handleMessage->EVENT_RTT_CPS_CAPABILITY_CHANGE error!");
                        } else if (ar.result instanceof int[]) {
                            int[] data = (int[]) ar.result;
                            ImsCallSessionImpl.this.handleCPSCapabilityChange(data[0], data[1]);
                        }
                    }
                    break;
                case 1003:
                    ImsCallSessionImpl.this.handleRttChannelProcessDone(ar);
                    break;
                case 1004:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsCallSessionImpl.TAG, "handleMessage->EVENT_RTT_MESSAGE_RECEIVED: invalid message!");
                        } else if (ar.result instanceof byte[]) {
                            byte[] message = (byte[]) ar.result;
                            ImsCallSessionImpl.this.handleRttMessageReceived(message);
                        }
                    }
                    break;
                case 1005:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsCallSessionImpl.TAG, "handleMessage->EVENT_SIMMGR_SIM_STATE_CHANGE error!");
                        } else if (ar.result instanceof Integer) {
                            ImsCallSessionImpl.this.handleSimmgrSimEvent(((Integer) ar.result).intValue());
                        }
                    }
                    break;
                case 1006:
                    ImsCallSessionImpl.this.handleImsUssdEvent(ar);
                    break;
                case 1008:
                    ImsCallSessionImpl.this.handleSendDtmfToneEvent(ar);
                    break;
                case 1009:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsCallSessionImpl.TAG, "handleMessage->EVENT_CALL_TEXT_INFOR error!");
                        } else if (ar.result instanceof String[]) {
                            ImsCallSessionImpl.this.handleImsCallTextInforChanged((String[]) ar.result);
                        }
                    }
                    break;
                case 1010:
                    ImsCallSessionImpl.this.notifyRemoteVideoProfile(ar);
                    break;
                case 1011:
                    ImsCallSessionImpl.this.closeImsCallSession();
                    break;
                default:
                    Log.w(ImsCallSessionImpl.TAG, "handleMessage->unsupport message:" + msg.what);
                    break;
            }
        }
    }

    private boolean isCallSessionTerminatedSuccessed(LastCallFailCause failCause, String vendorCause) {
        try {
            if (this.mImsDriverCall.state == ImsDriverCall.State.INCOMING || this.mImsDriverCall.state == ImsDriverCall.State.WAITING) {
                if (failCause != null && failCause.causeCode == 2100) {
                    this.mDisconnCause = VideoCallEngine.VCE_EVENT_STRM_RTP_BREAK;
                } else if (this.mIsSupportRejectedElsewhere && failCause != null && failCause.causeCode == 1017) {
                    this.mDisconnCause = 1017;
                } else if (this.mDisconnCause != 504) {
                    this.mDisconnCause = 510;
                }
            } else if (failCause != null && failCause.causeCode == 17) {
                this.mDisconnCause = 338;
            } else if (isNormalRemoteDisconnected(failCause)) {
                this.mDisconnCause = 510;
            }
            Log.w(TAG, "callSessionTerminated  mDisconnCause=" + this.mDisconnCause);
            this.mImsCallSessionListener.callSessionTerminated(new ImsReasonInfo(this.mDisconnCause, 0, vendorCause));
            return true;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isNormalRemoteDisconnected(LastCallFailCause failCause) {
        return (this.mDisconnCause == 501 || failCause == null || (failCause.causeCode != 16 && failCause.causeCode != 31)) ? false : true;
    }

    private void notifyCallSessionInitiatedFailed(LastCallFailCause failCause, int causeCode, ImsReasonInfo reasonInfo) {
        if (failCause != null) {
            if (this.mDisconnCause == 0) {
                this.mDisconnCause = causeCode;
                switch (causeCode) {
                    case 17:
                        this.mDisconnCause = 338;
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                    case 241:
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                    case 243:
                        this.mDisconnCause = 243;
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                    case 61442:
                        this.mDisconnCause = CODE_LOCAL_CALL_IMS_HANDOVER_RETRY;
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                    case 61443:
                        this.mDisconnCause = 363;
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                    case 61444:
                        this.mDisconnCause = 364;
                        reasonInfo.mCode = this.mDisconnCause;
                        break;
                }
            } else {
                reasonInfo.mCode = this.mDisconnCause;
            }
        }
        try {
            this.mImsCallSessionListener.callSessionInitiatedFailed(reasonInfo);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleExceptionEvent(AsyncResult ar, Message msg) {
        if (ar != null && ar.exception != null) {
            Log.w(TAG, "handleExceptionEvent->message:" + messageToString(msg.what));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHoldAction(AsyncResult ar) {
        if (ar != null && ar.exception != null && !isRemoteHangupHoldOrResumeFailed(ar)) {
            Log.w(TAG, "handleHoldAction->ACTION_COMPLETE_HOLD error! mIsLocalHold:" + this.mIsLocalHold);
            if (this.mIsLocalHold) {
                return;
            }
            if (ar.userObj != null && this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionHoldFailed(new ImsReasonInfo(0, 0, "Hold Failed"));
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        } else {
            if (!isRemoteHangupHoldOrResumeFailed(ar)) {
                this.mUpdateRequest = UpdateRequest.UPDATE_HOLD;
            }
            this.mIsLocalHold = false;
        }
        this.mImsServiceCallTracker.operationComplete();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleResumeAction(AsyncResult ar) {
        if (ar != null && ar.exception != null) {
            Log.w(TAG, "handleResumeAction->ACTION_COMPLETE_RESUME error!");
            if (ar.userObj != null && this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionResumeFailed(new ImsReasonInfo(0, 0, "Resume Failed"));
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        } else {
            this.mUpdateRequest = UpdateRequest.UPDATE_RESUME;
        }
        this.mIsResumeRequestAction = false;
    }

    private boolean isRemoteHangupHoldOrResumeFailed(AsyncResult ar) {
        if (ar != null && ar.result != null && (ar.result instanceof Integer) && ((Integer) ar.result).intValue() == this.RESUME_FAILED_CAUSE) {
            Log.d(TAG, "isRemoteHangupHoldOrResumeFailed->FAILED_CAUSE: " + this.RESUME_FAILED_CAUSE);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRejectAction(AsyncResult ar) {
        if (ar != null && ar.exception != null) {
            Log.w(TAG, "handleRejectAction->ACTION_COMPLETE_REJECT error!");
            if (ar.userObj != null && this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionInitiatedFailed(new ImsReasonInfo(0, 0, "Reject Failed"));
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMergeAction(AsyncResult ar) {
        if (ar != null && ar.exception != null) {
            Log.w(TAG, "handleMergeAction->ACTION_COMPLETE_MERGE error!");
            this.mImsServiceCallTracker.onCallMergeFailed((ImsCallSessionImpl) ar.userObj);
            String failMessage = "Merge Failed";
            if (this.mShowConferenceSizeLimitToast && this.mImsServiceCallTracker.getConSession() != null && this.mImsServiceCallTracker.getConSession().getParticipantsSize() >= this.mMaxConferenceParticipants) {
                ImsService imsservice = this.mImsServiceCallTracker.getService();
                if (imsservice != null) {
                    imsservice.notifyImsEventListener(200, ImsManagerEx.IMS_CALL_EVENT_CONF_CANT_MERGE_MORE, null);
                }
                failMessage = "Can not merge as it already contains " + this.mMaxConferenceParticipants + " participants";
            }
            if (ar.userObj != null && this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionMergeFailed(new ImsReasonInfo(0, 0, failMessage));
                    return;
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    return;
                }
            }
            return;
        }
        this.mImsServiceCallTracker.updateSessionMergeState(MergeStatus.MERGE_COMPLETED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConferenceAction(AsyncResult ar) {
        if (ar != null) {
            Log.i(TAG, "handleConferenceAction ACTION_COMPLETE_CONFERENCE->ar:" + ar + " ar.exception:" + ar.exception + "  ar.userObj:" + ar.userObj);
        }
        if (ar != null && ar.exception != null && ar.userObj != null && this.mImsCallSessionListener != null) {
            try {
                this.mImsCallSessionListener.callSessionInitiatedFailed(new ImsReasonInfo(0, 0, "Dial Conference Failed"));
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAddParticipantAction(AsyncResult ar) {
        if (ar != null) {
            try {
                if (ar.userObj != null && this.mImsCallSessionListener != null) {
                    if (ar.exception != null) {
                        Log.w(TAG, "handleAddParticipantAction->ACTION_COMPLETE_ADD_PARTICIPANT error!");
                        this.mImsCallSessionListener.callSessionInviteParticipantsRequestFailed(new ImsReasonInfo(0, 0, "Dial Conference Failed"));
                    } else {
                        this.mImsCallSessionListener.callSessionInviteParticipantsRequestDelivered();
                    }
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCallFailCauseAction(AsyncResult ar) {
        ImsDataChannelService dcService;
        LastCallFailCause failCause = null;
        int causeCode = 0;
        String vendorCause = null;
        if (SystemProperties.getBoolean(ImsDataChannelService.PROPERTY_DATACHANNEL_ENABLE, false) && (dcService = ImsDataChannelService.getInstance()) != null) {
            dcService.closeDcs(this.mServiceId - 1, getCallId());
        }
        if (this.mImsCallSessionListener == null) {
            Log.w(TAG, "handleCallFailCauseAction mImsCallSessionListener is null!");
            return;
        }
        if (ar != null && (ar.exception != null || ar.result == null)) {
            Log.w(TAG, "handleCallFailCauseAction->ACTION_COMPLETE_GET_CALL_FAIL_CAUSE error!");
        } else if (ar != null && (failCause = (LastCallFailCause) ar.result) != null) {
            vendorCause = failCause.vendorCause;
            causeCode = failCause.causeCode;
        }
        if (this.mImsDriverCall != null && this.mImsDriverCall.state != ImsDriverCall.State.DIALING && isCallSessionTerminatedSuccessed(failCause, vendorCause)) {
            Log.i(TAG, "handleCallFailCauseAction CallSession Terminated Successed!");
            return;
        }
        if (shouldRetryEccWhenFailed(vendorCause)) {
            Log.d(TAG, "handleCallFailCauseAction-> Set permanent cause when ecc dial failed.");
            vendorCause = this.EMERGENCY_PERM_FAILURE_CAUSE;
            causeCode = 61444;
        }
        ImsReasonInfo reasonInfo = new ImsReasonInfo(0, 0, vendorCause);
        notifyCallSessionInitiatedFailed(failCause, causeCode, reasonInfo);
    }

    private boolean shouldRetryEccWhenFailed(String vendorCause) {
        boolean isEmergencyCall = this.mImsDriverCall == null ? false : PhoneNumberUtils.isEmergencyNumber(this.mImsDriverCall.number);
        return this.mSupportRetryEccWhenFailed && isEmergencyCall && isMultiSimInserted() && this.mImsDriverCall.state == ImsDriverCall.State.DIALING && isRetryCauseForEcc(vendorCause);
    }

    private boolean isMultiSimInserted() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        ImsService imsservice = this.mImsServiceCallTracker.getService();
        int simInserted = 0;
        if (telephonyManager != null && imsservice != null) {
            for (int i = 0; i < telephonyManager.getActiveModemCount(); i++) {
                if (ImsService.getSubIdByServiceId(i + 1) != -1) {
                    simInserted++;
                }
            }
        }
        if (simInserted > 1) {
            return true;
        }
        return false;
    }

    private boolean isRetryCauseForEcc(String vendorCause) {
        if (vendorCause == null || vendorCause.equals(this.CALL_FAIL_NORMAL_CAUSE_1) || vendorCause.equals(this.CALL_FAIL_NORMAL_CAUSE_2) || vendorCause.equals(this.CALL_FAIL_NORMAL_CAUSE_3)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendUssdAction(AsyncResult ar) {
        Log.i(TAG, "handleSendUssdAction-> ACTION_COMPLETE_SEND_USSD:");
        if (this.mImsCallSessionListener != null && isUssdCall()) {
            try {
                ImsReasonInfo reasonInfo = new ImsReasonInfo();
                if (ar != null && ar.exception != null) {
                    this.mImsCallSessionListener.callSessionTerminated(reasonInfo);
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendDtmfToneEvent(AsyncResult ar) {
        Message uniMsg = (Message) ar.userObj;
        if (uniMsg != null) {
            Log.i(TAG, "handleSendDtmfToneEvent-> EVENT_SEND_DTMF_DONE");
            try {
                Messenger dtmfMessenger = uniMsg.replyTo;
                if (dtmfMessenger != null) {
                    dtmfMessenger.send(uniMsg);
                }
            } catch (RemoteException e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConsultattvtTransferAction(AsyncResult ar) {
        if (ar != null && ar.exception != null) {
            Log.w(TAG, "handleConsultattvtTransferAction->ACTION_COMPLETE_CONSULTATTVT_TRANSFER error!");
            try {
                ImsReasonInfo reasonInfo = new ImsReasonInfo();
                this.mImsCallSessionListener.callSessionTransferFailed(reasonInfo);
                return;
            } catch (RuntimeException e) {
                e.printStackTrace();
                return;
            }
        }
        try {
            this.mImsCallSessionListener.callSessionTransferred();
        } catch (RuntimeException e2) {
            e2.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDialUssdAction(AsyncResult ar) {
        Log.i(TAG, "handleDialUssdAction-> isUssdCall():" + isUssdCall());
        if (this.mImsCallSessionListener != null && isUssdCall()) {
            try {
                ImsReasonInfo reasonInfo = new ImsReasonInfo();
                if (ar != null && ar.exception != null) {
                    this.mImsCallSessionListener.callSessionInitiatedFailed(reasonInfo);
                } else {
                    this.mImsCallSessionListener.callSessionInitiated(this.mImsCallProfile);
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsUssdEvent(AsyncResult ar) {
        if (this.mImsCallSessionListener != null && ar != null && isUssdCall()) {
            int ussdMode = -1;
            try {
                String ussdMessage = "ussd error";
                ImsReasonInfo reasonInfo = new ImsReasonInfo();
                if (ar.exception == null && ar.result != null) {
                    String[] ussdResult = (String[]) ar.result;
                    if (ussdResult != null) {
                        ussdMode = Integer.parseInt(ussdResult[0]);
                        if (ussdResult.length > 1) {
                            ussdMessage = ussdResult[1];
                        }
                    }
                    Log.i(TAG, "handleImsUssdEvent ussdMode = " + ussdMode);
                    this.mImsCallSessionListener.callSessionUssdMessageReceived(ussdMode, ussdMessage);
                    if (ussdMode != 1) {
                        this.mImsCallSessionListener.callSessionTerminated(reasonInfo);
                        return;
                    }
                    return;
                }
                Log.w(TAG, "handleImsUssdEvent->EVENT_ON_IMS_USSD error!");
                this.mImsCallSessionListener.callSessionUssdMessageReceived(-1, "ussd error");
                this.mImsCallSessionListener.callSessionTerminated(reasonInfo);
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    public void deflect(String deflectNumber) {
        this.mCi.explicitCallTransfer(this.mHandler.obtainMessage(7, this));
    }

    public void transfer(String number, boolean isConfirmationRequired) {
        this.mCi.explicitCallTransfer(this.mHandler.obtainMessage(16, this));
    }

    public void transfer(ImsCallSessionImplBase transferToSession) {
        this.mCi.explicitCallTransfer(this.mHandler.obtainMessage(17, this));
    }

    public void close() {
        Log.i(TAG, "session close!");
        this.mHandler.sendEmptyMessage(1011);
    }

    public String getCallId() {
        if ((isConferenceHost() && (getMergeState() == MergeStatus.MERGE_START || getMergeState() == MergeStatus.MERGE_COMPLETED)) || this.mImsDriverCall == null) {
            return null;
        }
        return Integer.toString(this.mImsDriverCall.index);
    }

    public ImsCallProfile getCallProfile() {
        return this.mImsCallProfile;
    }

    public ImsCallProfile getLocalCallProfile() {
        return this.mLocalCallProfile;
    }

    public ImsCallProfile getRemoteCallProfile() {
        return this.mRemoteCallProfile;
    }

    public ImsCallProfile getLocalRequestProfile() {
        return this.mLocalRequestProfile;
    }

    public ImsCallProfile getRemoteRequestProfile() {
        return this.mRemoteRequestProfile;
    }

    public String getProperty(String name) {
        if (isImsSessionInvalid()) {
            return null;
        }
        return this.mImsCallProfile.getCallExtra(name);
    }

    public int getState() {
        if (isImsSessionInvalid()) {
            return -1;
        }
        return this.mState;
    }

    public boolean isInCall() {
        return (isImsSessionInvalid() || this.mImsDriverCall == null || this.mImsDriverCall.state == ImsDriverCall.State.DISCONNECTED) ? false : true;
    }

    public void setListener(ImsCallSessionListener listener) {
        Log.d(TAG, "setListener listener : " + listener);
        this.mImsCallSessionListener = listener;
        if (listener != null && this.mCatchSuppServiceInfo != null) {
            Message msg = this.mHandler.obtainMessage(1010, this.mCatchSuppServiceInfo);
            this.mHandler.sendMessageDelayed(msg, SSN_DELAY_MSEC);
            this.mCatchSuppServiceInfo = null;
        }
        Log.d(TAG, "setListener notifyConferenceStateChange");
        notifyConferenceStateChange();
    }

    public void setMute(boolean muted) {
        Log.w(TAG, "setMute->muted state: " + muted);
        this.mDesiredMute = muted;
        this.mCi.setMute(this.mDesiredMute, null);
    }

    public void start(String callee, ImsCallProfile profile) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "start-> ImsSessionInvalid!");
            this.mImsServiceCallTracker.setInCreateCallSession(false);
            return;
        }
        this.mImsCallProfile.mCallType = profile.mCallType;
        this.mImsCallProfile.mMediaProfile = profile.mMediaProfile;
        this.mImsCallProfile.mServiceType = profile.getServiceType();
        this.mState = 1;
        this.mCallee = callee;
        int clir = profile.getCallExtraInt("oir");
        Log.d(TAG, "start profile: " + profile);
        if (isUssdCall()) {
            this.mImsServiceCallTracker.setInCreateCallSession(false);
            this.mCi.dial(this.mCallee, 0, null, this.mHandler.obtainMessage(19, this));
            return;
        }
        this.mImsServiceCallTracker.countPendingOperations();
        if (this.mImsCallProfile.mCallType == 4 || this.mImsCallProfile.mCallType == 3) {
            this.mCi.dialVP(this.mCallee, null, 0, this.mHandler.obtainMessage(1, this));
            this.mIsDialWithVideoCall = true;
        } else if (profile.getServiceType() == 2) {
            if (this.mImsCallProfile.mMediaProfile.isRttCall() && this.mRttSupport) {
                this.mCi.emergencyDialRTT(this.mCallee, profile.getEmergencyServiceCategories(), profile.getEmergencyUrns(), profile.getEmergencyCallRouting(), profile.hasKnownUserIntentEmergency(), profile.isEmergencyCallTesting(), clir, null, this.mHandler.obtainMessage(1, this));
            } else {
                this.mCi.emergencyDial(this.mCallee, profile.getEmergencyServiceCategories(), profile.getEmergencyUrns(), profile.getEmergencyCallRouting(), profile.hasKnownUserIntentEmergency(), profile.isEmergencyCallTesting(), clir, null, this.mHandler.obtainMessage(1, this));
            }
        } else if (!this.mImsCallProfile.mMediaProfile.isRttCall() || !this.mRttSupport) {
            this.mCi.dial(this.mCallee, clir, null, this.mHandler.obtainMessage(1, this));
        } else {
            this.mCi.dialRTT(this.mCallee, clir, null, this.mHandler.obtainMessage(1, this));
        }
        this.mVideoState = ImsCallProfile.getVideoStateFromImsCallProfile(this.mImsCallProfile);
        this.mImsServiceCallTracker.removeMessageAfterDial();
    }

    boolean isUssdCall() {
        if (this.mImsCallProfile == null) {
            return false;
        }
        boolean isUssd = this.mImsCallProfile.getCallExtraInt("dialstring", 0) == 2;
        return isUssd;
    }

    public void startConference(String[] participants, ImsCallProfile profile) {
        if (isImsSessionInvalid() || participants == null) {
            this.mImsServiceCallTracker.setInCreateCallSession(false);
            Log.w(TAG, "startConference-> participants is null or invalid session");
            return;
        }
        synchronized (this.mConferenceLock) {
            this.mConferenceHost = true;
            this.mImsConferenceState = new ImsConferenceState();
        }
        String participantsNumber = formatParticipantsNumber(participants);
        Log.d(TAG, "startConference-> participantsNumber : " + participantsNumber);
        this.mImsServiceCallTracker.countPendingOperations();
        this.mImsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", true);
        this.mIsNewConfSession = true;
        this.mCi.requestInitialGroupCall(participantsNumber, this.mHandler.obtainMessage(1, this));
    }

    public void accept(int callType, ImsStreamMediaProfile profile) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "accept-> ImsSessionInvalid!");
            return;
        }
        Log.i(TAG, "ImsCallSessionImpl accept callType:" + callType);
        if (isAcceptDowngradeCode(callType)) {
            return;
        }
        if (callType != this.mImsCallProfile.mCallType) {
            if (this.mImsVideoCallProvider != null) {
                this.mImsVideoCallProvider.onSendSessionModifyRequest(new VideoProfile(ImsCallProfile.getVideoStateFromCallType(this.mImsCallProfile.mCallType)), new VideoProfile(ImsCallProfile.getVideoStateFromCallType(callType)));
            }
            if (callType == 6 && this.mImsCallProfile.mCallType == 4) {
                Log.i(TAG, "ImsCallSessionImpl accept: CALL_TYPE_VT_RX !!");
                updateVideoTxRxState(true, false);
            }
        }
        ImsStreamMediaProfile mediaProfile = this.mImsCallProfile.mMediaProfile;
        if (mediaProfile != null && mediaProfile.mAudioDirection == 0) {
            profile.mAudioDirection = 0;
        }
        this.mCi.acceptCall(this.mHandler.obtainMessage(4, this));
    }

    private boolean isAcceptDowngradeCode(int callType) {
        boolean isAcceptDowngradeFlag = false;
        if (this.mImsVideoCallProvider != null) {
            int videoState = 0;
            switch (callType) {
                case 97:
                    isAcceptDowngradeFlag = true;
                    videoState = 1;
                    break;
                case 98:
                    isAcceptDowngradeFlag = true;
                    videoState = 2;
                    break;
                case 99:
                    isAcceptDowngradeFlag = true;
                    videoState = 0;
                    break;
            }
            if (isAcceptDowngradeFlag) {
                this.mImsVideoCallProvider.onSendSessionModifyRequest(new VideoProfile(ImsCallProfile.getVideoStateFromCallType(this.mImsCallProfile.mCallType)), new VideoProfile(videoState));
            }
        }
        return isAcceptDowngradeFlag;
    }

    public void reject(int reason) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "reject-> ImsSessionInvalid!");
        } else {
            this.mDisconnCause = reason;
            this.mCi.rejectCall(this.mHandler.obtainMessage(6, this));
        }
    }

    public void terminate(int reason) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "terminate-> ImsSessionInvalid!");
            return;
        }
        this.mDisconnCause = reason;
        if (this.mConferenceHost) {
            boolean hasRinging = this.mImsServiceCallTracker.hasRingingCall();
            boolean conferenceActive = isConferenceCallActive();
            Log.i(TAG, "terminate conference->hasRinging:" + hasRinging + " isConferenceCallActive():" + conferenceActive + " mIsResumeRequestAction:" + this.mIsResumeRequestAction);
            if (isForegroundCall() || isTurningToForegroundCall()) {
                if (conferenceActive && !hasRinging) {
                    this.mCi.hangupForegroundResumeBackground(this.mHandler.obtainMessage(5, this));
                    return;
                } else {
                    hangupAllConferenceCall();
                    return;
                }
            }
            if (isBackgroundCall()) {
                if (!hasRinging) {
                    this.mCi.hangupWaitingOrBackground(this.mHandler.obtainMessage(5, this));
                    return;
                } else {
                    hangupAllConferenceCall();
                    return;
                }
            }
            return;
        }
        if (this.mImsDriverCall != null) {
            this.mCi.hangupConnection(this.mImsDriverCall.index, this.mHandler.obtainMessage(5, this));
            this.mIsPendingTerminate = false;
        } else {
            this.mIsPendingTerminate = true;
            Log.w(TAG, "terminate-> mImsDriverCall is null!");
        }
    }

    public void hold(ImsStreamMediaProfile profile) {
        if (isImsSessionInvalid() || this.mState == 8) {
            Log.w(TAG, "hold-> ImsSessionInvalid!");
            return;
        }
        if (this.mIsLocalHold) {
            Log.i(TAG, "hold-> clear mIsLocalHold!");
            this.mIsLocalHold = false;
        } else {
            String value = SystemProperties.get("gsm.sys.volte.localhold", ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
            if (value != null && value.equalsIgnoreCase("1")) {
                SystemProperties.set("gsm.sys.volte.localhold", ImsDataChannel.STREAM_ID_BOOTSTRAP_0);
                Log.i(TAG, "localhold is true.");
                this.mIsLocalHold = true;
                enableLocalHold(true);
                this.mImsServiceCallTracker.pollCallsWhenSafe();
            }
        }
        if (this.mIsMegerAction == MergeStatus.MERGE_START) {
            try {
                Log.w(TAG, "hold-> mIsMegerAction!");
                if (this.mImsCallSessionListener != null) {
                    this.mImsCallSessionListener.callSessionHoldFailed(new ImsReasonInfo(0, 0, "Hold Failed"));
                    return;
                }
                return;
            } catch (RuntimeException e) {
                e.printStackTrace();
                return;
            }
        }
        this.mImsServiceCallTracker.countPendingOperations();
        if (this.mImsServiceCallTracker.isAllCallsActive()) {
            this.mCi.holdActiveCall(this.mHandler.obtainMessage(18, this));
        } else {
            this.mCi.switchWaitingOrHoldingAndActive(this.mHandler.obtainMessage(2, this));
        }
    }

    public void resume(ImsStreamMediaProfile profile) {
        if (isImsSessionInvalid() || this.mState == 8) {
            Log.w(TAG, "resume-> ImsSessionInvalid!");
            return;
        }
        if (this.mIsLocalHold) {
            this.mIsLocalHold = false;
            Log.i(TAG, "resume-> clear mIsLocalHold!");
            this.mImsServiceCallTracker.pollCallsWhenSafe();
        } else {
            if (this.mIsMegerAction == MergeStatus.MERGE_START) {
                try {
                    Log.w(TAG, "resume-> mIsMegerAction!");
                    if (this.mImsCallSessionListener != null) {
                        this.mImsCallSessionListener.callSessionResumeFailed(new ImsReasonInfo(0, 0, "resume Failed"));
                        return;
                    }
                    return;
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    return;
                }
            }
            if (!isBackgroundCall()) {
                Log.i(TAG, "resume-> call had resumed");
            } else {
                this.mIsResumeRequestAction = true;
                this.mCi.switchWaitingOrHoldingAndActive(this.mHandler.obtainMessage(3, this));
            }
        }
    }

    public void merge() {
        this.mImsServiceCallTracker.onCallMergeStart(this);
        this.mCi.conference(this.mHandler.obtainMessage(8, this));
    }

    public void update(int callType, ImsStreamMediaProfile profile) {
        if (this.mImsDriverCall == null) {
            Log.w(TAG, "update-> ImsSessionInvalid!");
            return;
        }
        if (callType == 10) {
            if (profile.mAudioDirection == 2) {
                this.mCi.imsSilenceSingleCall(this.mImsDriverCall.index, true, null);
                return;
            } else {
                if (profile.mAudioDirection == 3) {
                    this.mCi.imsSilenceSingleCall(this.mImsDriverCall.index, false, null);
                    return;
                }
                return;
            }
        }
        if (callType == 9) {
            if (profile.mAudioDirection == 1) {
                this.mCi.imsMuteSingleCall(this.mImsDriverCall.index, true, null);
            } else if (profile.mAudioDirection == 3) {
                this.mCi.imsMuteSingleCall(this.mImsDriverCall.index, false, null);
            }
        }
    }

    public void extendToConference(String[] participants) {
        if (participants != null && participants[0] != null) {
            Log.i(TAG, "extendToConference-> inLocalCallForward:" + participants[0]);
            if (participants[0].contains("inLocalCallForward")) {
                if (participants[0].contains("true")) {
                    this.mInLocalCallForward = true;
                    return;
                } else {
                    this.mInLocalCallForward = false;
                    return;
                }
            }
            if (this.mImsDriverCall != null) {
                Log.i(TAG, "extendToConference-> action:" + participants[0]);
                if (participants[0].contentEquals("hold")) {
                    this.mCi.imsHoldSingleCall(this.mImsDriverCall.index, true, this.mHandler.obtainMessage(2, this));
                    this.mLocalConferenceUpdate = true;
                    this.mIsInLocalConference = false;
                    return;
                } else {
                    if (participants[0].contentEquals("resume")) {
                        this.mCi.imsHoldSingleCall(this.mImsDriverCall.index, false, this.mHandler.obtainMessage(2, this));
                        this.mLocalConferenceUpdate = true;
                        this.mIsInLocalConference = true;
                        return;
                    }
                    return;
                }
            }
            return;
        }
        Log.w(TAG, "extendToConference: participants is null,mImsDriverCall:" + this.mImsDriverCall);
    }

    public void inviteParticipants(String[] participants) {
        if (isImsSessionInvalid() || participants == null) {
            Log.w(TAG, "inviteParticipants-> participants is null or invalid session");
            return;
        }
        String participantsNumber = formatParticipantsNumber(participants);
        Log.d(TAG, "inviteParticipants-> participantsNumber:" + participantsNumber);
        this.mCi.requestAddGroupCall(participantsNumber, this.mHandler.obtainMessage(10));
    }

    public void removeParticipants(String[] participants) {
        if (isImsSessionInvalid() || participants == null) {
            Log.w(TAG, "removeParticipants error: invalid session or participants is null");
            return;
        }
        for (String s : participants) {
            removeSessionFromConference(s);
        }
    }

    public void sendDtmf(char c, Message result) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "sendDtmf-> ImsSessionInvalid!");
            return;
        }
        Message response = this.mHandler.obtainMessage(1008);
        response.obj = result;
        this.mCi.sendDtmf(c, response);
    }

    public void startDtmf(char c) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "startDtmf-> ImsSessionInvalid!");
        } else {
            this.mCi.startDtmf(c, null);
        }
    }

    public void stopDtmf() {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "stopDtmf-> ImsSessionInvalid!");
        } else {
            this.mCi.stopDtmf(null);
        }
    }

    public void sendUssd(String ussdMessage) {
        this.mCi.sendUSSD(ussdMessage, this.mHandler.obtainMessage(14));
    }

    public ImsVideoCallProvider getImsVideoCallProvider() {
        return this.mImsVideoCallProvider;
    }

    public boolean isMultiparty() {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "isMultiparty->session is invalid");
            return false;
        }
        if (this.mImsCallProfile == null) {
            return false;
        }
        return this.mImsCallProfile.getCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", false) || this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_MT_CONFERENCE);
    }

    public void sendRttMessage(String rttMessage) {
        if (!this.mRttChannelEnabled && this.mRttChannelDesired) {
            Log.w(TAG, "sendRttMessage->failed, will enable rtt channel again");
            this.mCi.setRTTChannelEnable(1, this.mHandler.obtainMessage(1003, this));
        } else if (!this.mRttChannelEnabled && !this.mRttChannelDesired) {
            Log.w(TAG, "sendRttMessage->failed, mRttChannelEnabled false!");
        } else {
            this.mCi.sendRTTMessage(rttMessage, null);
            Log.i(TAG, "sendRttMessage-> rttMessage: " + rttMessage);
        }
    }

    public void sendRttModifyRequest(ImsCallProfile to) {
        if (to == null || TextUtils.isEmpty(getCallId())) {
            Log.w(TAG, "sendRttModifyRequest->ImsCallProfile is null or CallId invalid");
            return;
        }
        Log.i(TAG, "sendRttModifyRequest-> to.isRttCall : " + to.mMediaProfile.isRttCall());
        if (to.mMediaProfile.isRttCall() && !this.mImsCallProfile.mMediaProfile.isRttCall()) {
            this.mCi.requestVolteCallMediaChange(11, Integer.valueOf(getCallId()).intValue(), null);
        } else if (!to.mMediaProfile.isRttCall() && this.mImsCallProfile.mMediaProfile.isRttCall()) {
            this.mCi.requestVolteCallMediaChange(12, Integer.valueOf(getCallId()).intValue(), null);
        }
    }

    public void sendRttModifyResponse(boolean response) {
        Log.i(TAG, "sendRttModifyResponse-> response : " + response);
        if (!TextUtils.isEmpty(getCallId())) {
            Message msg = this.mHandler.obtainMessage();
            msg.arg1 = 1004;
            this.mCi.responseVolteCallMediaChange(response, Integer.valueOf(getCallId()).intValue(), msg);
        }
    }

    public void sendRtpHeaderExtensions(Set<RtpHeaderExtension> extensions) {
        Log.i(TAG, "sendRtpHeaderExtensions ");
    }

    public void callSessionNotifyAnbr(int mediaType, int direction, int bitsPerSecond) {
        Log.i(TAG, "callSessionNotifyAnbr ");
    }

    public void hangup() {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "hangup-> ImsSessionInvalid!");
        } else if (this.mImsDriverCall != null) {
            Log.i(TAG, "hangup-> isMultiparty state:" + this.mImsDriverCall.state);
            this.mCi.hangupConnection(this.mImsDriverCall.index, this.mHandler.obtainMessage(5, this));
        } else {
            Log.w(TAG, "terminate-> mImsDriverCall is null!");
        }
    }

    public int getServiceId() {
        return this.mImsServiceCallTracker.getServiceId();
    }

    public boolean isForegroundCall() {
        return this.mImsDriverCall != null && (this.mImsDriverCall.state == ImsDriverCall.State.ACTIVE || this.mImsDriverCall.state == ImsDriverCall.State.DIALING || this.mImsDriverCall.state == ImsDriverCall.State.ALERTING);
    }

    private boolean isTurningToForegroundCall() {
        return this.mImsServiceCallTracker.isAllCallsHolding() && this.mIsResumeRequestAction;
    }

    public boolean isBackgroundCall() {
        return this.mImsDriverCall != null && this.mImsDriverCall.state == ImsDriverCall.State.HOLDING;
    }

    public void setMergeState(MergeStatus isMerge) {
        this.mIsMegerAction = isMerge;
    }

    public MergeStatus getMergeState() {
        return this.mIsMegerAction;
    }

    public void notifyMergeComplete() {
        try {
            if (this.mImsCallSessionListener != null) {
                Log.d(TAG, "notifyMergeComplete->this: " + this + " mImsCallSessionListener: " + this.mImsCallSessionListener);
                ImsCallSessionImpl conferenceSession = this.mImsServiceCallTracker.getConSession();
                if (conferenceSession != null) {
                    if (conferenceSession.isNewConfSession()) {
                        conferenceSession = null;
                    } else {
                        conferenceSession.mIsNewConfSession = true;
                    }
                }
                Log.d(TAG, "notifyMergeComplete->conferenceSession: " + conferenceSession);
                this.mImsCallSessionListener.callSessionMergeComplete(conferenceSession != null ? conferenceSession.getServiceImpl() : null);
            }
            this.mIsMegerAction = MergeStatus.MERGE_END;
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public boolean isConferenceHost() {
        return this.mConferenceHost;
    }

    public boolean inSameConference(ImsDriverCall dc) {
        if (!this.mConferenceHost || this.mImsDriverCall == null || dc == null) {
            Log.d(TAG, "inSameConference-> mConferenceHost:" + this.mConferenceHost + " mImsDriverCall is null:" + (this.mImsDriverCall == null) + " dc is null:" + (dc == null));
            return false;
        }
        Log.d(TAG, "inSameConference-> mImsDriverCall.mptyState:" + dc.mptyState);
        return this.mImsConferenceState != null && this.mImsConferenceState.mParticipants.containsKey(Integer.toString(dc.index));
    }

    public boolean updateImsConfrenceMember(ImsDriverCall dc) {
        synchronized (this.mConferenceLock) {
            if (!isImsSessionInvalid() && this.mImsConferenceState != null) {
                boolean isChanged = false;
                if (this.mImsConferenceState.mParticipants.containsKey(Integer.toString(dc.index))) {
                    Bundle b = (Bundle) this.mImsConferenceState.mParticipants.get(Integer.toString(dc.index));
                    String number = b.getString("endpoint");
                    if (number == null || !number.equals(dc.number)) {
                        b.remove("endpoint");
                        b.remove("user");
                        updateConferenceMemberAddress(dc, b);
                        isChanged = true;
                    }
                    String local_state = b.getString(LOCAL_STATUS);
                    if (local_state == null || ImsDriverCall.ConferenceStringToState(local_state) != dc.state) {
                        b.remove(LOCAL_STATUS);
                        b.putString(LOCAL_STATUS, ImsDriverCall.stateToConferenceString(dc.state));
                    }
                    String state = b.getString("status");
                    String remote_state = b.getString(REMOTE_STATUS);
                    if (remote_state == null && (state == null || ImsDriverCall.ConferenceStringToState(state) != dc.state)) {
                        b.remove("status");
                        b.putString("status", ImsDriverCall.stateToConferenceString(dc.state));
                        isChanged = true;
                    }
                } else {
                    Bundle b2 = new Bundle();
                    b2.putString(IMS_CONFERENCE_ID, Integer.toString(dc.index));
                    updateConferenceMemberAddress(dc, b2);
                    b2.putString("status", ImsDriverCall.stateToConferenceString(dc.state));
                    b2.putString(LOCAL_STATUS, ImsDriverCall.stateToConferenceString(dc.state));
                    this.mImsConferenceState.mParticipants.put(Integer.toString(dc.index), b2);
                    isChanged = true;
                }
                Log.i(TAG, "updateImsConfrenceMember cid:" + dc.index + " state:" + dc.state + " mImsConferenceState:" + this.mImsConferenceState + "this:" + this);
                return isChanged;
            }
            Log.w(TAG, "updateImsConfrenceMember-> isImsSessionInvalid or mImsConferenceState is null:" + (this.mImsConferenceState == null));
            return false;
        }
    }

    private void updateConferenceMemberAddress(ImsDriverCall dc, Bundle b) {
        if (dc == null) {
            Log.i(TAG, "updateConferenceMemberAddress-> dc is null!");
            return;
        }
        String address = dc.number;
        if (!TextUtils.isEmpty(dc.number)) {
            b.putString("endpoint", dc.number);
            if (dc.numberPresentation == 2 && !dc.number.contains(ANONYMOUS_INVALID_HOST)) {
                address = dc.number + ANONYMOUS_INVALID_HOST + ";" + dc.index;
            } else {
                address = dc.number + "@" + dc.index;
            }
        } else {
            b.putString("endpoint", dc.number + "@" + dc.index);
        }
        b.putString("user", address);
    }

    public void notifyConferenceStateChange() {
        if (this.mImsConferenceState == null) {
            Log.w(TAG, "notifyConferenceStateChange->mImsConferenceState is null!");
            return;
        }
        Log.d(TAG, "notifyConferenceStateChange->mImsConferenceState:" + this.mImsConferenceState);
        try {
            if (this.mImsCallSessionListener != null) {
                this.mImsCallSessionListener.callSessionConferenceStateUpdated(this.mImsConferenceState);
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public void initConferenceDc(ImsDriverCall dc) {
        if (this.mImsDriverCall == null) {
            Log.i(TAG, "initConferenceDc-> dc is null!");
            this.mImsDriverCall = new ImsDriverCall(dc);
        }
    }

    public void removeInvalidSessionFromConference(Map<String, ImsDriverCall> validConfDriverCall) {
        if (this.mImsConferenceState == null) {
            Log.w(TAG, "removeInvalidSessionFromConference->mImsConferenceState is null!");
            return;
        }
        Iterator<Map.Entry<String, Bundle>> it = this.mImsConferenceState.mParticipants.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Bundle> e = it.next();
            String index = e.getValue().getString(IMS_CONFERENCE_ID);
            if (index != null && validConfDriverCall.get(index) == null) {
                it.remove();
                Log.i(TAG, "removeInvalidSessionFromConference-> index:" + index);
            }
        }
    }

    private void removeSessionFromConference(String number) {
        if (this.mImsConferenceState == null || number == null) {
            Log.w(TAG, "removeSessionFromConference->mImsConferenceState is null:" + (this.mImsConferenceState == null) + " number is null:" + (number == null));
            return;
        }
        for (Map.Entry<String, Bundle> e : this.mImsConferenceState.mParticipants.entrySet()) {
            String index = e.getValue().getString(IMS_CONFERENCE_ID);
            String address = e.getValue().getString("endpoint");
            Log.d(TAG, "removeSessionFromConference-> number:" + Rlog.pii(TAG, number) + " address:" + Rlog.pii(TAG, address));
            if (number.equalsIgnoreCase(address)) {
                this.mCi.hangupConnection(Integer.parseInt(index), this.mHandler.obtainMessage(5, this));
            }
        }
    }

    public boolean isConferenceAlive() {
        if (this.mImsConferenceState != null) {
            return this.mImsConferenceState.mParticipants.size() > 0;
        }
        Log.w(TAG, "isConferenceDisconnected->mImsConferenceState is null!");
        return false;
    }

    public void hangupAllConferenceCall() {
        if (this.mImsConferenceState == null) {
            Log.w(TAG, "hangupAllConferenceCall->mImsConferenceState is null:" + (this.mImsConferenceState == null));
            return;
        }
        for (Map.Entry<String, Bundle> e : this.mImsConferenceState.mParticipants.entrySet()) {
            String index = e.getValue().getString(IMS_CONFERENCE_ID);
            this.mCi.hangupConnection(Integer.parseInt(index), this.mHandler.obtainMessage(5, this));
        }
    }

    private boolean isConferenceCallActive() {
        if (this.mImsConferenceState == null) {
            Log.w(TAG, "isConferenceCallActive->mImsConferenceState is null:" + (this.mImsConferenceState == null));
            return false;
        }
        for (Map.Entry<String, Bundle> e : this.mImsConferenceState.mParticipants.entrySet()) {
            String status = e.getValue().getString(LOCAL_STATUS);
            if (status != null && ImsDriverCall.ConferenceStringToState(status) == ImsDriverCall.State.ACTIVE) {
                return true;
            }
        }
        return false;
    }

    public boolean isRingingCall() {
        return this.mImsDriverCall != null && (this.mImsDriverCall.state == ImsDriverCall.State.INCOMING || this.mImsDriverCall.state == ImsDriverCall.State.WAITING);
    }

    public void disconnectForConferenceMember() {
        this.mState = 8;
        notifySessionDisconnectedByMerge();
        this.mImsServiceCallTracker.removeConferenceMemberSession(this);
    }

    private void notifySessionDisconnectedByMerge() {
        this.mState = 8;
        synchronized (this.mCallSessionImplListeners) {
            for (Listener l : this.mCallSessionImplListeners) {
                l.onDisconnected(this);
                Log.i(TAG, "notifySessionDisconnectedByMerge..l=" + l);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyRemoteVideoProfile(AsyncResult ar) {
        SuppServiceNotification notification = (SuppServiceNotification) ar.result;
        if (notification == null) {
            Log.i(TAG, "notifyRemoteVideoProfile: notification is null");
            return;
        }
        int notificationCode = notification.code;
        int notificationType = notification.notificationType;
        if (notificationType == 0) {
            if ((notificationCode == 2 || notificationCode == 3) && !TextUtils.isEmpty(getCallId()) && Integer.valueOf(getCallId()).intValue() == notification.index) {
                setCVAValue(notificationCode);
                ImsSuppServiceNotification imsSuppServiceNotification = new ImsSuppServiceNotification(notificationType, notificationCode, notification.index, notification.type, notification.number, notification.history);
                try {
                    if (this.mImsCallSessionListener != null) {
                        this.mImsCallSessionListener.callSessionSuppServiceReceived(imsSuppServiceNotification);
                        return;
                    }
                    return;
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    return;
                }
            }
            return;
        }
        if (notificationType == 1) {
            Log.i(TAG, "notifyRemoteVideoProfile getCallId()=" + getCallId() + " notification.index=" + notification.index + " getMergeState()=" + getMergeState());
            if (notification.index > 0 && (isConferenceMember(notification.index) || (this.mConferenceHost && this.mImsConferenceState != null))) {
                updateImsConfrenceMemberState(notification);
                return;
            }
            if (notification.index > 0 && !TextUtils.isEmpty(getCallId()) && Integer.valueOf(getCallId()).intValue() == notification.index && getMergeState() != MergeStatus.MERGE_START && getMergeState() != MergeStatus.MERGE_COMPLETED) {
                handleNotificationCode(ar);
                return;
            }
            if (notificationCode == 4) {
                try {
                    if (this.mImsCallSessionListener != null) {
                        ImsSuppServiceNotification imsSuppServiceNotification2 = new ImsSuppServiceNotification(notificationType, notificationCode, notification.index, notification.type, notification.number, notification.history);
                        this.mImsCallSessionListener.callSessionSuppServiceReceived(imsSuppServiceNotification2);
                    }
                } catch (RuntimeException e2) {
                    e2.printStackTrace();
                }
            }
        }
    }

    private void setCVAValue(int notificationCode) {
        if (this.mImsCallProfile != null && this.mIsSupportCVA) {
            this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_NOTIFY_TYPE, 4);
            if (notificationCode == 3) {
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_REJECT_REASON, 1);
            } else if (notificationCode == 2) {
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_REJECT_REASON, 2);
            }
            this.mImsCallProfile.setCallExtra(ImsManagerEx.IMS_CALL_EXTRA_REJECT_TEXT, "");
            if (this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void handleNotificationCode(AsyncResult ar) {
        SuppServiceNotification notification = (SuppServiceNotification) ar.result;
        int notificationCode = notification.code;
        int notificationType = notification.notificationType;
        switch (notificationCode) {
            case 2:
                this.mIsRemoteHold = true;
                this.mRemoteCallProfile.mCallType = 2;
                try {
                    if (this.mImsCallSessionListener != null) {
                        this.mImsCallSessionListener.callSessionHoldReceived(this.mImsCallProfile);
                        this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    return;
                }
                break;
            case 3:
                this.mIsRemoteHold = false;
                if (this.mImsDriverCall != null) {
                    updateRemoteCallProfile(this.mImsDriverCall);
                }
                try {
                    if (this.mImsCallSessionListener != null) {
                        this.mImsCallSessionListener.callSessionResumeReceived(this.mImsCallProfile);
                        this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    }
                } catch (RuntimeException e2) {
                    e2.printStackTrace();
                    return;
                }
                break;
            default:
                final ImsSuppServiceNotification imsSuppServiceNotification = new ImsSuppServiceNotification(notificationType, notificationCode, notification.index, notification.type, notification.number, notification.history);
                if (this.mImsCallSessionListener != null) {
                    this.mHandler.postDelayed(new Runnable() { // from class: com.spreadtrum.ims.ImsCallSessionImpl$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$handleNotificationCode$0(imsSuppServiceNotification);
                        }
                    }, SSN_DELAY_MSEC);
                    this.mCatchSuppServiceInfo = null;
                } else {
                    this.mCatchSuppServiceInfo = ar;
                }
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleNotificationCode$0(ImsSuppServiceNotification imsSuppServiceNotification) {
        try {
            this.mImsCallSessionListener.callSessionSuppServiceReceived(imsSuppServiceNotification);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public int getOneConferenceMember() {
        if (this.mImsConferenceState == null) {
            Log.w(TAG, "getOneConferenceMember->mImsConferenceState is null!");
            return -1;
        }
        for (Map.Entry<String, Bundle> e : this.mImsConferenceState.mParticipants.entrySet()) {
            String index = e.getValue().getString(IMS_CONFERENCE_ID);
            if (index != null) {
                return Integer.parseInt(index);
            }
        }
        return -1;
    }

    public boolean isActiveCall() {
        return this.mImsDriverCall != null && this.mImsDriverCall.state == ImsDriverCall.State.ACTIVE;
    }

    public void enableLocalHold(boolean enable) {
        this.mCi.enableLocalHold(enable, null);
    }

    public boolean isInLocalConference() {
        return this.mIsInLocalConference;
    }

    public boolean getIsInLocalConference() {
        return this.mImsServiceCallTracker.isHasInLocalConferenceSession();
    }

    public void updateCallRatType(ImsService.CallRatState state) {
        String oldExtraRatType = this.mImsCallProfile == null ? "" : this.mImsCallProfile.getCallExtra("CallRadioTech");
        Log.d(TAG, "updateCallRatType-> oldExtraRatType" + oldExtraRatType + ", CallRatState:" + state);
        if (this.mImsCallProfile != null) {
            switch (state) {
                case CALL_VOLTE:
                    this.mImsCallProfile.setCallExtra("CallRadioTech", String.valueOf(14));
                    break;
                case CALL_VOWIFI:
                    this.mImsCallProfile.setCallExtra("CallRadioTech", String.valueOf(18));
                    break;
                default:
                    this.mImsCallProfile.setCallExtra("CallRadioTech", "");
                    break;
            }
            try {
                if (this.mImsCallSessionListener != null && !oldExtraRatType.equals(this.mImsCallProfile.getCallExtra("CallRadioTech"))) {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    if (isMultiparty()) {
                        this.mImsCallSessionListener.callSessionConferenceStateUpdated(this.mImsConferenceState);
                    }
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean getIsPendingTerminate() {
        return this.mIsPendingTerminate;
    }

    public void terminatePendingCall(int reason, int index) {
        if (isImsSessionInvalid()) {
            Log.w(TAG, "terminatePendingCall-> ImsSessionInvalid!");
            return;
        }
        this.mDisconnCause = reason;
        this.mCi.hangupConnection(index, this.mHandler.obtainMessage(5, this));
        this.mIsPendingTerminate = false;
    }

    private boolean isMtConference(ImsDriverCall dc) {
        if (this.mImsDriverCall == null || dc == null) {
            return false;
        }
        return (this.mImsConferenceState == null || this.mImsConferenceState.mParticipants == null || !this.mImsConferenceState.mParticipants.containsKey(Integer.toString(dc.index))) && dc.isMpty;
    }

    private void registerRadioInteractorEvent() {
        this.mCi.registerForEarlyMedia(this.mHandler, 1001, null);
        this.mCi.registerForHoldTone(this.mHandler, 1007, null);
        this.mCi.registerForRealSimStateChanged(this.mHandler, 1005, null);
    }

    private void unRegisterRadioInteractorEvent() {
        this.mCi.unregisterForEarlyMedia(this.mHandler);
        this.mCi.unregisterForHoldTone(this.mHandler);
        this.mCi.unregisterForRealSimStateChanged(this.mHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:26:0x0069  */
    /* JADX WARN: Code duplicated, block: B:28:0x006d A[Catch: RuntimeException -> 0x0067, TRY_LEAVE, TryCatch #0 {RuntimeException -> 0x0067, blocks: (B:19:0x0051, B:21:0x0055, B:23:0x005d, B:28:0x006d), top: B:35:0x0051 }] */
    public void handleToneEvent(int State, int what) {
        Log.i(TAG, "handleToneEvent State :" + State + " what :" + messageToString(what));
        if (isToneNeedHandle(State, what)) {
            boolean audioDirectionChanged = false;
            ImsStreamMediaProfile mediaProfile = this.mImsCallProfile.mMediaProfile;
            if (1 == State) {
                if (mediaProfile.mAudioDirection != 3) {
                    mediaProfile.mAudioDirection = 3;
                    audioDirectionChanged = true;
                }
            } else if (mediaProfile.mAudioDirection != 0) {
                mediaProfile.mAudioDirection = 0;
                audioDirectionChanged = true;
            }
            if (!audioDirectionChanged || this.mImsCallSessionListener == null) {
                return;
            }
            if (1001 != what) {
                if (1007 == what) {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                }
            } else {
                try {
                    if (this.mImsDriverCall != null && this.mImsDriverCall.state == ImsDriverCall.State.ALERTING) {
                        this.mImsCallSessionListener.callSessionProgressing(this.mImsCallProfile.mMediaProfile);
                    } else if (1007 == what) {
                        this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean isToneNeedHandle(int State, int what) {
        if (this.mIsMegerAction == MergeStatus.MERGE_START && what == 1001) {
            Log.i(TAG, "isToneNeedHandle during conference merge.");
            return false;
        }
        if (this.mImsCallProfile == null || this.mImsCallProfile.mMediaProfile == null || (this.mImsDriverCall != null && this.mImsDriverCall.state == ImsDriverCall.State.HOLDING)) {
            Log.i(TAG, "isToneNeedHandle mImsCallProfile is null mImsCallProfile:" + this.mImsCallProfile + " or mImsCallProfile.mMediaProfile is null or ImsDriverCall state is holding.");
            return false;
        }
        if (1 == State || 1007 != what || !this.mDisableHoldTone) {
            return true;
        }
        Log.i(TAG, "isToneNeedHandle operator not support hold tone");
        return false;
    }

    public int getParticipantsSize() {
        if (this.mImsConferenceState == null) {
            return 0;
        }
        return this.mImsConferenceState.mParticipants.size();
    }

    public void updateConferenceDriverCallChange(boolean conferenceDriverCallUpdated) {
        this.mConferenceDriverCallUpdated = conferenceDriverCallUpdated;
    }

    public boolean getConferenceDriverCallUpdated() {
        return this.mConferenceDriverCallUpdated;
    }

    public void updateState(int state) {
        this.mState = state;
    }

    public void createConferenceState() {
        this.mConferenceHost = true;
        this.mImsConferenceState = new ImsConferenceState();
    }

    private boolean isNewConfSession() {
        return this.mIsNewConfSession;
    }

    public void updateConfHeldState(boolean conferenceHeld) {
        Log.d(TAG, "updateConfHeldState conferenceHeld= " + conferenceHeld);
        this.mIsConferenceHeld = conferenceHeld;
    }

    private boolean isConferenceMember(int index) {
        Log.d(TAG, "isConferenceMember->index:" + index);
        if (this.mImsConferenceState != null && this.mImsConferenceState.mParticipants.containsKey(Integer.toString(index))) {
            return true;
        }
        return false;
    }

    private void updateImsConfrenceMemberState(SuppServiceNotification notification) {
        synchronized (this.mConferenceLock) {
            if (!isImsSessionInvalid() && this.mImsConferenceState != null && notification != null && notification.index > 0) {
                String newState = null;
                if (notification.code == 2) {
                    newState = "on-hold";
                } else if (notification.code == 3) {
                    newState = "connected";
                }
                if (newState == null) {
                    Log.i(TAG, "updateImsConfrenceMemberState newState is null");
                    return;
                }
                if (this.mImsConferenceState.mParticipants.containsKey(Integer.toString(notification.index))) {
                    Bundle b = (Bundle) this.mImsConferenceState.mParticipants.get(Integer.toString(notification.index));
                    if (b != null) {
                        b.putString(REMOTE_STATUS, newState);
                        String state = b.getString("status");
                        if (state == null || !state.equals(newState)) {
                            b.remove("status");
                            b.putString("status", newState);
                            notifyConferenceStateChange();
                        }
                    }
                } else {
                    Bundle b2 = new Bundle();
                    b2.putString(IMS_CONFERENCE_ID, Integer.toString(notification.index));
                    b2.putString("status", newState);
                    b2.putString(REMOTE_STATUS, newState);
                    this.mImsConferenceState.mParticipants.put(Integer.toString(notification.index), b2);
                }
                Log.i(TAG, "updateImsConfrenceMemberState notification.index:" + notification.index + " newState = " + newState + " code:" + notification.code + " mImsConferenceState:" + this.mImsConferenceState);
                return;
            }
            String str = TAG;
            boolean z = true;
            StringBuilder sbAppend = new StringBuilder().append("updateImsConfrenceMemberState-> isImsSessionInvalid or mImsConferenceState is null:").append(this.mImsConferenceState == null).append(" or notification is null:");
            if (notification != null) {
                z = false;
            }
            Log.w(str, sbAppend.append(z).toString());
        }
    }

    private boolean updateScreenInteraction(ImsDriverCall dc) {
        if (dc == null) {
            return false;
        }
        int oldScreenInteractionCap = this.mImsCallProfile.getCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_INTERACTION_CAP, 0);
        if (this.mIsSupportScreenInteraction) {
            if (dc == null || dc.mediaDescription == null || !dc.mediaDescription.contains("interactTextflag=1")) {
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_INTERACTION_CAP, 0);
            } else {
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_INTERACTION_CAP, 1);
            }
        }
        if (oldScreenInteractionCap != this.mImsCallProfile.getCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_INTERACTION_CAP, 0)) {
            Log.i(TAG, "updateScreenInteraction, newScreenInteractionCap:" + this.mImsCallProfile.getCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_INTERACTION_CAP, 0));
            return true;
        }
        return false;
    }

    private boolean updateLocalCallProfile(ImsDriverCall dc) {
        if (dc == null) {
            return false;
        }
        int oldLocalCallType = this.mLocalCallProfile.mCallType;
        if (this.mImsServiceCallTracker.getVideoCapabilityEnabled()) {
            this.mLocalCallProfile.mCallType = 3;
        } else {
            this.mLocalCallProfile.mCallType = 2;
        }
        boolean isEmergencyCall = PhoneNumberUtils.isEmergencyNumber(dc.number);
        if (isEmergencyCall && !this.mAllowEmergencyVideoCalls && this.mImsCallProfile.mCallType == 1) {
            this.mLocalCallProfile.mCallType = 2;
        }
        if (oldLocalCallType == this.mLocalCallProfile.mCallType) {
            return false;
        }
        Log.i(TAG, "updateLocalCallProfile, mLocalCallProfile.mCallType:" + this.mLocalCallProfile.mCallType);
        return true;
    }

    private boolean updateRemoteCallProfile(ImsDriverCall dc) {
        int oldRemoteCallType = this.mRemoteCallProfile.mCallType;
        boolean voiceOnly = true;
        if (dc != null && dc.mediaDescription != null && dc.mediaDescription.contains("cap:video") && !this.mIsRemoteHold && ((!this.mMultiVideoCallDisabled || !this.mImsServiceCallTracker.isHasBackgroundCallAndActiveCall()) && !isMtConference(dc))) {
            voiceOnly = false;
        }
        if (voiceOnly) {
            this.mRemoteCallProfile.mCallType = 2;
        } else {
            this.mRemoteCallProfile.mCallType = 3;
        }
        if (oldRemoteCallType != this.mRemoteCallProfile.mCallType) {
            Log.i(TAG, "updateRemoteCallProfile: mRemoteCallProfile.mCallType = " + this.mRemoteCallProfile.mCallType);
            return true;
        }
        return false;
    }

    private void updateMtConference(ImsDriverCall dc) {
        boolean newMtConference = isMtConference(dc);
        boolean mtConference = this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_MT_CONFERENCE);
        if (mtConference != newMtConference) {
            Log.d(TAG, "updateMtConference: newMtConference = " + newMtConference);
            this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_MT_CONFERENCE, newMtConference);
            if (this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionMultipartyStateChanged(newMtConference);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String formatParticipantsNumber(String[] participants) {
        StringBuilder participantsNumber = new StringBuilder();
        for (int i = 0; i < participants.length; i++) {
            participantsNumber.append(PhoneNumberUtils.extractNetworkPortionAlt(participants[i]));
            if (i < participants.length - 1) {
                participantsNumber.append(",");
            }
        }
        return participantsNumber.toString();
    }

    private void registerCPSCapabilityChange() {
        this.mCi.registerCPSCapabilityChange(this.mHandler, 1002, null);
    }

    private void unRegisterCPSCapabilityChange() {
        this.mCi.unRegisterCPSCapabilityChange(this.mHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCPSCapabilityChange(int callId, int cpsResult) {
        Log.i(TAG, "handleCPSCapabilityChange -> callId:" + callId + " cpsResult" + cpsResult);
        if (this.mImsCallProfile != null && this.mImsDriverCall != null && this.mImsCallProfile.mMediaProfile.isRttCall() && callId == this.mImsDriverCall.index) {
            this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_CALL_RTT_CPS, cpsResult);
            try {
                if (this.mImsCallSessionListener != null) {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    return;
                }
                return;
            } catch (RuntimeException e) {
                e.printStackTrace();
                return;
            }
        }
        Log.w(TAG, "handleCPSCapabilityChange -> not in RTT call or callId miss match");
    }

    private void registerRttMessageReceived() {
        this.mCi.registerRttMessageReceived(this.mHandler, 1004, null);
    }

    private void unRegisterRttMessageReceived() {
        this.mCi.unRegisterRttMessageReceived(this.mHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRttMessageReceived(byte[] message) {
        String deMessage = "";
        try {
            deMessage = new String(message, "UTF-8");
            Log.i(TAG, "handleRttMessageReceived -> demessage =" + deMessage);
        } catch (UnsupportedEncodingException e) {
            Log.i(TAG, "UnsupportedEncodingException ");
        }
        if (!this.mRttChannelEnabled) {
            Log.i(TAG, "handleRttMessageReceived-> mRttChannelEnabled false, will enable rtt channel");
            this.mCi.setRTTChannelEnable(1, this.mHandler.obtainMessage(1003, this));
            this.mRttChannelDesired = true;
        }
        try {
            if (this.mImsCallSessionListener != null) {
                this.mImsCallSessionListener.callSessionRttMessageReceived(deMessage);
            }
        } catch (RuntimeException e2) {
            e2.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRttChannelProcessDone(AsyncResult ar) {
        Log.i(TAG, "handleRttChannelProcessDone -> ar:" + ar);
        if (ar != null) {
            if (ar.exception != null) {
                Log.w(TAG, "handleRttChannelProcessDone: error!");
                this.mRttChannelDesired = this.mRttChannelEnabled;
                if (this.mImsCallProfile != null && this.mImsCallProfile.mMediaProfile.isRttCall() && !this.mRttChannelEnabled && !TextUtils.isEmpty(getCallId())) {
                    Log.w(TAG, "rtt channel open error, need to downgrade to voice");
                    this.mCi.requestVolteCallFallBackToVoice(Integer.valueOf(getCallId()).intValue(), this.mHandler.obtainMessage(15, this));
                    return;
                }
                return;
            }
            this.mRttChannelEnabled = this.mRttChannelDesired;
            Log.i(TAG, "handleRttChannelProcessDone, mRttChannelEnabled = " + this.mRttChannelEnabled);
            return;
        }
        Log.w(TAG, "handleRttChannelProcessDone: ar is null !");
        this.mRttChannelDesired = this.mRttChannelEnabled;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimmgrSimEvent(int simState) {
        Log.i(TAG, "handleSimmgrSimEvent simState : " + simState);
        if (simState == 25 || simState == 34) {
            try {
                Log.i(TAG, "handleSimmgrSimEvent mImsCallProfile : " + this.mImsCallProfile);
                if (this.mImsCallSessionListener != null && this.mImsCallProfile != null && this.mImsCallProfile.mServiceType != 2) {
                    this.mImsCallSessionListener.callSessionTerminated(new ImsReasonInfo(501, 0, "501"));
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean isCVRSOrCVATType(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in isCVRSOrCVATType.");
            return false;
        }
        if (dc.mediaDescription == null || !dc.mediaDescription.contains("AleartType=1")) {
            return false;
        }
        return true;
    }

    private boolean isVisualizedCall(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in isVisualizedCall.");
            return false;
        }
        if (dc.mediaDescription == null || !dc.mediaDescription.contains(VISUALIZED_VOICE_CALL)) {
            return false;
        }
        Log.i(TAG, "dc is Visualized in isVisualizedCall.");
        return true;
    }

    private boolean updateCallNumberName(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in updateCallNumberName.");
            return false;
        }
        boolean numberNameChanged = false;
        String oldNumber = this.mImsCallProfile.getCallExtra("oi", "");
        String oldName = this.mImsCallProfile.getCallExtra("cna", "");
        int oldNumberP = this.mImsCallProfile.getCallExtraInt("oir");
        int oldNameP = this.mImsCallProfile.getCallExtraInt("cnap");
        if (!oldNumber.equals(dc.number)) {
            this.mImsCallProfile.setCallExtra("oi", dc.number);
            numberNameChanged = true;
        }
        if (!oldName.equals(dc.name) && showPauName(dc.name, dc.number)) {
            this.mImsCallProfile.setCallExtra("cna", dc.name);
            numberNameChanged = true;
        }
        if (oldNumberP != ImsCallProfile.presentationToOIR(dc.numberPresentation)) {
            this.mImsCallProfile.setCallExtraInt("oir", ImsCallProfile.presentationToOIR(dc.numberPresentation));
            numberNameChanged = true;
        }
        if (oldNameP != ImsCallProfile.presentationToOIR(dc.namePresentation)) {
            this.mImsCallProfile.setCallExtraInt("cnap", ImsCallProfile.presentationToOIR(dc.namePresentation));
            numberNameChanged = true;
        }
        Log.i(TAG, "updateCallNumberName, numberNameChanged:" + numberNameChanged);
        return numberNameChanged;
    }

    private void updateCallTypeFromDC(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in updateCallTypeFromDC.");
            return;
        }
        boolean isCVRSOrCVATType = isCVRSOrCVATType(dc);
        if (dc.isVideoCall()) {
            if (isVisualizedCall(dc)) {
                Log.i(TAG, "updateCallTypeFromDC, isVisualizedCall ImsDriverCall State:" + dc.state);
                if (dc.state == ImsDriverCall.State.ACTIVE) {
                    this.mImsCallProfile.mCallType = 6;
                }
            } else if (!this.mIsSupportTxRxVideo) {
                if (this.mIsTxDisable) {
                    this.mImsCallProfile.mCallType = 6;
                } else if (this.mIsRxDisable) {
                    this.mImsCallProfile.mCallType = 5;
                } else {
                    this.mImsCallProfile.mCallType = 4;
                }
            } else {
                int direction = dc.getVideoCallMediaDirection();
                Log.i(TAG, "updateCallTypeFromDC dc.getVideoCallMediaDirection() = " + direction);
                if (direction == 1001) {
                    this.mImsCallProfile.mCallType = 4;
                } else if (direction == 1002) {
                    this.mImsCallProfile.mCallType = 5;
                } else if (direction == 1003) {
                    this.mImsCallProfile.mCallType = 6;
                }
            }
        } else {
            if (!this.mIsSupportTxRxVideo) {
                this.mIsTxDisable = false;
                this.mIsRxDisable = false;
            }
            if (!this.mIsGoogleDialer && isCVRSOrCVATType && dc.state == ImsDriverCall.State.INCOMING && this.mIsSupportCVRS) {
                this.mImsCallProfile.mCallType = 6;
            } else {
                this.mImsCallProfile.mCallType = 1;
            }
        }
        Log.d(TAG, "updateCallTypeFromDC mImsCallProfile.mCallType = " + this.mImsCallProfile.mCallType);
    }

    private boolean updateRTTCallProfileFromDC(ImsDriverCall dc) {
        boolean update = false;
        if (dc == null) {
            Log.i(TAG, "dc is null in updateRTTCallProfileFromDC.");
            return false;
        }
        if (dc.isRttCall()) {
            if (!this.mImsCallProfile.mMediaProfile.isRttCall()) {
                if (dc.negStatus == 2 || dc.negStatus == 1 || dc.negStatus == 0) {
                    Log.i(TAG, "updateRTTCallProfileFromDC -> update mImsCallProfile to rtt");
                    this.mImsCallProfile.mMediaProfile.setRttMode(1);
                    update = true;
                    if (dc.negStatus == 2) {
                        sendRttModifyResponse(true);
                    }
                    if (this.mImsCallSessionListener != null) {
                        try {
                            this.mImsCallSessionListener.callSessionRttModifyRequestReceived(this.mImsCallProfile);
                        } catch (RuntimeException e) {
                            e.printStackTrace();
                        }
                    }
                } else if (dc.negStatus == 3 || dc.negStatus == 4) {
                    if (dc.negStatus == 3) {
                        this.mImsCallProfile.mMediaProfile.setRttMode(1);
                        update = true;
                        Log.i(TAG, "updateRTTCallProfileFromDC -> RTT upgrade request accepted");
                    }
                    if (this.mImsCallSessionListener != null) {
                        try {
                            this.mImsCallSessionListener.callSessionRttModifyResponseReceived(dc.negStatus == 3 ? 1 : 5);
                        } catch (RuntimeException e2) {
                            e2.printStackTrace();
                        }
                    }
                }
            }
            if (!this.mRttChannelEnabled) {
                Log.i(TAG, "updateRTTCallProfileFromDC -> need to enable rtt channel");
                this.mCi.setRTTChannelEnable(1, this.mHandler.obtainMessage(1003, this));
                this.mRttChannelDesired = true;
            }
            if (dc.isRttVTCall() && !TextUtils.isEmpty(getCallId())) {
                Log.i(TAG, "updateRTTCallProfileFromDC -> text + vt, need to change to text to vt");
                this.mCi.requestVolteCallMediaChange(11, Integer.valueOf(getCallId()).intValue(), null);
            }
        } else {
            if (this.mImsCallProfile.mMediaProfile.isRttCall()) {
                Log.i(TAG, "updateRTTCallProfileFromDC -> rtt to voice");
                this.mImsCallProfile.mMediaProfile.setRttMode(0);
                if (this.mImsCallSessionListener != null) {
                    try {
                        this.mImsCallSessionListener.callSessionRttModifyRequestReceived(this.mImsCallProfile);
                    } catch (RuntimeException e3) {
                        e3.printStackTrace();
                    }
                }
                ImsService imsservice = this.mImsServiceCallTracker.getService();
                if (!dc.isVideoCall()) {
                    imsservice.notifyImsEventListener(200, ImsManagerEx.IMS_CALL_EVENT_RTT_CALL_DOWNGRADE, null);
                }
            }
            if (this.mRttChannelEnabled) {
                this.mCi.setRTTChannelEnable(0, this.mHandler.obtainMessage(1003, this));
                this.mRttChannelDesired = false;
            }
        }
        return update;
    }

    private boolean updateAudioQualityFormDC(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in updateAudioQualityFormDC.");
            return false;
        }
        int audioQuality = 0;
        if (dc.mediaDescription != null) {
            if (dc.mediaDescription.contains("hd=1")) {
                if (dc.mediaDescription.contains(this.EVS_NB)) {
                    audioQuality = 17;
                } else if (dc.mediaDescription.contains(this.EVS_WB)) {
                    audioQuality = 18;
                } else {
                    audioQuality = dc.mediaDescription.contains(this.EVS_SWB) ? 19 : 2;
                }
            } else if (dc.mediaDescription.contains(this.AMR)) {
                audioQuality = 1;
            }
        }
        Log.i(TAG, "ImsStreamMediaProfile.audioQuality = " + audioQuality);
        if (this.mImsCallProfile.mMediaProfile.mAudioQuality == audioQuality && this.mLocalCallProfile.mMediaProfile.mAudioQuality == audioQuality) {
            return false;
        }
        this.mImsCallProfile.mMediaProfile.mAudioQuality = audioQuality;
        this.mLocalCallProfile.mMediaProfile.mAudioQuality = audioQuality;
        return true;
    }

    private void updateVideoAnnounceFromDC(ImsDriverCall dc) {
        if (dc != null && dc.mediaDescription != null && dc.mediaDescription.contains("isVideoAnnounce=1")) {
            this.mIsVideoAnnounce = true;
        } else {
            this.mIsVideoAnnounce = false;
        }
    }

    private boolean updateCVRSCallProfileFromDC(ImsDriverCall dc) {
        boolean oldCVRSVideo = this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VIDEO);
        boolean oldCVRSVoice = this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE);
        if (dc == null) {
            Log.i(TAG, "dc is null in updateCVRSCallProfileFromDC.");
            return false;
        }
        if (this.mIsGoogleDialer) {
            Log.i(TAG, "This is google dialer and not handle CVRS function.");
            return false;
        }
        if (!dc.isMT) {
            Log.i(TAG, "This is MO call and not handle CVRS function.");
            return false;
        }
        boolean isCVRSOrCVATType = isCVRSOrCVATType(dc);
        if (isCVRSOrCVATType && dc.state == ImsDriverCall.State.INCOMING && this.mIsSupportCVRS) {
            if (!dc.isVideoCall()) {
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VIDEO, false);
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE, true);
            } else {
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VIDEO, true);
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE, false);
            }
        } else if (dc.state != ImsDriverCall.State.DISCONNECTED) {
            this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VIDEO, false);
            this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE, false);
        }
        if (oldCVRSVoice && !this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE)) {
            this.mCancelVideoDowngradeToastForCVRSOrCVAT = true;
        } else {
            this.mCancelVideoDowngradeToastForCVRSOrCVAT = false;
        }
        if (oldCVRSVideo == this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VIDEO) && oldCVRSVoice == this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVRS_VOICE)) {
            return false;
        }
        return true;
    }

    private boolean updateCVATCallProfileFromDC(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in updateCVATCallProfileFromDC.");
            return false;
        }
        if (this.mIsGoogleDialer) {
            Log.i(TAG, "This is google dialer and not handle CVAT function.");
            return false;
        }
        if (dc.isMT) {
            Log.i(TAG, "This is MT call and not handle CVAT function.");
            return false;
        }
        boolean oldCVATVideo = this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VIDEO);
        boolean oldCVATVoice = this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE);
        boolean isCVRSOrCVATType = isCVRSOrCVATType(dc);
        if (isCVRSOrCVATType && ((dc.state == ImsDriverCall.State.DIALING || dc.state == ImsDriverCall.State.ALERTING) && this.mIsSupportCVAT && dc.isVideoCall())) {
            if (!this.mIsDialWithVideoCall) {
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VIDEO, false);
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE, true);
            } else {
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VIDEO, true);
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE, false);
            }
        } else if (dc.state != ImsDriverCall.State.ACTIVE && dc.state != ImsDriverCall.State.DISCONNECTED) {
            this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VIDEO, false);
            this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE, false);
        }
        if (oldCVATVoice && !this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE)) {
            this.mCancelVideoDowngradeToastForCVRSOrCVAT = true;
        } else {
            this.mCancelVideoDowngradeToastForCVRSOrCVAT = false;
        }
        if (oldCVATVideo == this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VIDEO) && oldCVATVoice == this.mImsCallProfile.getCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_CVAT_VOICE)) {
            return false;
        }
        return true;
    }

    private boolean updateVisualizedCallProfileFromDC(ImsDriverCall dc) {
        if (dc == null) {
            Log.i(TAG, "dc is null in updateVisualizedCallProfileFromDC.");
            return false;
        }
        boolean oldVisualizedVoice = this.mImsCallProfile.getCallExtraBoolean("ims_call_extra_visualized_voice");
        if (this.mIsSupportVisualizedCall && isVisualizedCall(dc) && dc.state == ImsDriverCall.State.ACTIVE) {
            Log.i(TAG, "is visualized Call in updateVisualizedCallProfileFromDC.");
            this.mImsCallProfile.setCallExtraBoolean("ims_call_extra_visualized_voice", true);
        } else if (dc.state != ImsDriverCall.State.DISCONNECTED) {
            this.mImsCallProfile.setCallExtraBoolean("ims_call_extra_visualized_voice", false);
        }
        return oldVisualizedVoice != this.mImsCallProfile.getCallExtraBoolean("ims_call_extra_visualized_voice");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsCallTextInforChanged(String[] data) {
        if (data == null || data.length < 2) {
            Log.w(TAG, "handleImsCallTextInforChanged: parameter error! data = " + data);
            return;
        }
        int callId = Integer.parseInt(data[0]);
        int tag = Integer.parseInt(data[1]);
        Log.i(TAG, "handleImsCallTextInforChanged: callId = " + callId + ", tag = " + tag + ", data.length = " + data.length);
        if (this.mImsDriverCall != null && this.mImsDriverCall.index != callId) {
            Log.w(TAG, "handleImsCallTextInforChanged: parameter error! mImsDriverCall = " + this.mImsDriverCall);
            return;
        }
        if (tag == ImsCallExtInforTag.TAG_TEXT_ESTABLISH.ordinal() || tag == ImsCallExtInforTag.TAG_TEXT_REJECT.ordinal()) {
            if ((this.mImsDriverCall == null && this.mState != 1) || data.length < 4 || !this.mIsSupportCVA) {
                Log.w(TAG, "handleImsCallTextInforChanged: TAG_TEXT_ESTABLISH or REJECT parameter error!, mImsDriverCall = " + this.mImsDriverCall + ", mIsSupportCVA = " + this.mIsSupportCVA);
                return;
            }
            int reason = Integer.parseInt(data[2]);
            String text = data[3];
            Log.i(TAG, "handleImsCallTextInforChanged: reason = " + reason + ", text = " + text);
            try {
                if (this.mImsCallSessionListener != null && this.mImsCallProfile != null) {
                    this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_NOTIFY_TYPE, tag);
                    this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_REJECT_REASON, reason);
                    this.mImsCallProfile.setCallExtra(ImsManagerEx.IMS_CALL_EXTRA_REJECT_TEXT, text);
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                    return;
                }
                return;
            } catch (RuntimeException e) {
                e.printStackTrace();
                return;
            }
        }
        if (tag == ImsCallExtInforTag.TAG_CALL_RAT.ordinal()) {
            if (data.length < 3) {
                Log.w(TAG, "handleImsCallTextInforChanged: TAG_CALL_RAT parameter error!");
                return;
            }
            ImsService.CallRatState newCallRat = ImsService.CallRatState.CALL_NONE;
            int callRat = Integer.parseInt(data[2]);
            if (callRat == 3) {
                newCallRat = ImsService.CallRatState.CALL_VOWIFI;
            } else if (callRat == 2 || callRat == 1) {
                newCallRat = ImsService.CallRatState.CALL_VOLTE;
            }
            updateCallRatType(newCallRat);
        }
    }

    public void putScreenSurfaceExtra(Surface surface, boolean isPreDestroySurface, int width, int height, int frameRate) {
        Log.d(TAG, "putScreenSurfaceExtra surface = " + surface + " isPreDestroySurface = " + isPreDestroySurface);
        if (surface != null) {
            Log.d(TAG, "putScreenSurfaceExtra surface.isvalid:" + surface.isValid());
        }
        if (this.mImsVideoCallProvider != null && this.mImsCallProfile != null) {
            boolean surfaceChanged = false;
            if (this.mImsVideoCallProvider.getIsInScreenShare()) {
                this.mImsCallProfile.setCallExtraParcelable(ImsManagerEx.IMS_CALL_EXTRA_SCREEN_SHARE_SURFACE, surface);
                surfaceChanged = true;
            } else if (this.mImsVideoCallProvider.getIsInARCall()) {
                this.mImsCallProfile.setCallExtraParcelable(ImsManagerEx.IMS_CALL_EXTRA_ARCALL_SURFACE, surface);
                this.mImsCallProfile.setCallExtraBoolean(ImsManagerEx.IMS_CALL_EXTRA_ARCALL_ISPREDESTROY, isPreDestroySurface);
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_ARCALL_WIDTH, width);
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_ARCALL_HEIGHT, height);
                this.mImsCallProfile.setCallExtraInt(ImsManagerEx.IMS_CALL_EXTRA_ARCALL_FRAMERATE, frameRate);
                surfaceChanged = true;
            }
            if (surfaceChanged && this.mImsCallSessionListener != null) {
                try {
                    this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
        if (this.mImsVideoCallProvider != null && surface == null) {
            if (this.mImsVideoCallProvider.getIsInScreenShare()) {
                this.mImsVideoCallProvider.setIsInScreenShare(false);
            } else if (this.mImsVideoCallProvider.getIsInARCall()) {
                this.mImsVideoCallProvider.setIsInARCall(false);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeImsCallSession() {
        Log.i(TAG, "closeImsCallSession!");
        if (this.mImsDriverCall != null) {
            this.mImsServiceCallTracker.removeEcnamInfo(this.mImsDriverCall.index);
        }
        this.mState = -1;
        this.mImsCallProfile = null;
        this.mLocalCallProfile = null;
        this.mRemoteCallProfile = null;
        this.mImsDriverCall = null;
        this.mCallee = null;
        this.mImsVideoCallProvider = null;
        this.mCi.unSetOnSuppServiceNotification(this.mHandler);
        this.mImsConferenceState = null;
        this.mCatchSuppServiceInfo = null;
        unRegisterRadioInteractorEvent();
        if (this.mRttSupport) {
            unRegisterCPSCapabilityChange();
            unRegisterRttMessageReceived();
            if (this.mRttChannelEnabled && !this.mImsServiceCallTracker.isHasAnotherRTTCall()) {
                this.mCi.setRTTChannelEnable(0, null);
            }
        }
        this.mCi.unRegisterForRealOnImsUssd(this.mHandler);
        this.mCi.unregisterForImsCallTextInforChanged(this.mHandler);
    }

    private boolean showPauName(String displayName, String address) {
        String strTrim = !TextUtils.isEmpty(displayName) ? displayName.replaceAll("^(0+)", "").trim() : "";
        String strTrim2 = TextUtils.isEmpty(address) ? "" : address.replaceAll("^(0+)", "").trim();
        if (strTrim.contains(strTrim2) || strTrim2.contains(strTrim)) {
            return false;
        }
        return true;
    }

    private void setImsFlashCallInfo(ImsCallProfile profile) throws JSONException {
        if (isSupportFlashCallV2()) {
            String flashCallInfo = getInfoFromSubject(profile, FLASH_CALL_MESSAGE);
            if (!TextUtils.isEmpty(flashCallInfo)) {
                String flashCallInfo2 = "Call-Info: <https://flash_call>;purpose=icon;call-reason=\"" + Base58.encodeBase58(flashCallInfo) + "\"";
                Log.i(TAG, "setImsFlashCallInfo flashCallInfo: " + flashCallInfo2);
                sendSipMessageHeader(flashCallInfo2);
            }
        }
    }

    private void sendSipMessageHeader(String extraHeaders) {
        String extraHeaders2 = "\"" + stringToUtf8(extraHeaders) + "\"";
        Log.i(TAG, "sendSipMessageHeader: extraHeaders " + extraHeaders2);
        String[] rep = new String[0];
        String atCmd = "AT+SPIMSINFO=1,1,1,5,1," + extraHeaders2;
        Log.i(TAG, "sendSipMessageHeader: atCmd " + atCmd);
        this.mRi.sendAtCmd(atCmd, rep, this.mServiceId - 1);
    }

    public JSONObject getJSONObject(String jsonString) {
        JSONObject jsonObject;
        try {
            if (!TextUtils.isEmpty(jsonString)) {
                jsonObject = new JSONObject(jsonString);
            } else {
                jsonObject = new JSONObject();
            }
            return jsonObject;
        } catch (Exception e) {
            JSONObject jsonObject2 = convertToJson(jsonString);
            return jsonObject2;
        }
    }

    public static JSONObject convertToJson(String input) {
        JSONObject json = new JSONObject();
        try {
            String content = input.substring(1, input.length() - 1);
            String[] pairs = content.split(",(?=\\w+:)");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0];
                    String value = keyValue[1];
                    if (FLASH_CALL_MESSAGE.equals(key) || "extra".equals(key) || FLASH_CALL_MESSAGE_ACK.equals(key)) {
                        json.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return json;
    }

    public String getInfoFromSubject(ImsCallProfile profile, String key) throws JSONException {
        JSONObject callExrtas;
        String info = null;
        String callSubject = profile.getCallExtra("android.telephony.ims.extra.CALL_SUBJECT");
        if (!TextUtils.isEmpty(callSubject) && (callExrtas = getJSONObject(callSubject)) != null) {
            try {
                info = callExrtas.getString(key);
            } catch (Exception e) {
                Log.i(TAG, "getInfoFromSubject : " + e);
            }
        }
        Log.i(TAG, "getInfoFromSubject : " + info);
        return info;
    }

    public void setSubjectInfo(ImsCallProfile profile, String key, String value) {
        String callSubject = profile.getCallExtra("android.telephony.ims.extra.CALL_SUBJECT");
        JSONObject callExrtas = getJSONObject(callSubject);
        if (callExrtas != null) {
            try {
                callExrtas.put(key, value);
            } catch (Exception e) {
                Log.i(TAG, "setSubjectInfo : " + e);
            }
            Log.i(TAG, "setSubjectInfo : " + callExrtas.toString());
            profile.setCallExtra("android.telephony.ims.extra.CALL_SUBJECT", callExrtas.toString());
            profile.setCallExtra("DisplayText", callExrtas.toString());
        }
    }

    private void notifyCallSessionUpdated() {
        try {
            if (this.mImsCallSessionListener != null) {
                this.mImsCallSessionListener.callSessionUpdated(this.mImsCallProfile);
            }
        } catch (RuntimeException e) {
            Log.i(TAG, "RuntimeException callSessionUpdated()" + e.getMessage());
        }
    }

    private String getDetailInfoFromCallInfo(String callInfo, String start, String end) {
        if (callInfo == null || TextUtils.isEmpty(callInfo) || start == null || TextUtils.isEmpty(start) || end == null || TextUtils.isEmpty(end)) {
            return "";
        }
        if (!callInfo.contains(start)) {
            return callInfo;
        }
        int startIndex = callInfo.indexOf(start);
        if (startIndex == -1) {
            return "";
        }
        int startIndex2 = startIndex + start.length();
        int endIndex = callInfo.indexOf(end, startIndex2);
        if (endIndex < 0) {
            String value = callInfo.substring(startIndex2);
            return value;
        }
        String value2 = callInfo.substring(startIndex2, endIndex);
        return value2;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x00bd  */
    private void updateEcnamInfo(ImsDriverCall imsDc) {
        byte b;
        if (imsDc == null) {
            return;
        }
        ImsServiceCallTracker.EcnamInfo ecnamInfo = this.mImsServiceCallTracker.getEcnamInfo(imsDc.index);
        this.mImsServiceCallTracker.removeEcnamInfo(imsDc.index);
        Log.i(TAG, "updateEcnamInfo: ecnamInfo = " + ecnamInfo);
        if (this.mImsCallProfile == null || ecnamInfo == null) {
            return;
        }
        if (this.mImsCallProfile.getCallerNumberVerificationStatus() != ecnamInfo.mVerSta) {
            Log.i(TAG, "updateEcnamInfo: PreVerSta = " + this.mImsCallProfile.getCallerNumberVerificationStatus());
            this.mImsCallProfile.setCallerNumberVerificationStatus(ecnamInfo.mVerSta);
        }
        String callInfo = ecnamInfo.mCallInfo;
        Log.i(TAG, "updateEcnamInfo: callId = " + imsDc.index + ", callInfo = " + callInfo);
        if (isSupportFlashCallV2() && !TextUtils.isEmpty(callInfo)) {
            String reason = getDetailInfoFromCallInfo(callInfo, "<https://", ">");
            if (!TextUtils.isEmpty(reason)) {
                switch (reason.hashCode()) {
                    case -1549340009:
                        if (!reason.equals(FLASH_CALL_ACK_TAG)) {
                            b = -1;
                        } else {
                            b = 1;
                        }
                        break;
                    case -1195263667:
                        if (!reason.equals(FLASH_CALL_TAG)) {
                            b = -1;
                        } else {
                            b = 0;
                        }
                        break;
                    default:
                        b = -1;
                        break;
                }
                switch (b) {
                    case 0:
                        String flashCallInfo = getDetailInfoFromCallInfo(callInfo, "call-reason=\"", "\"");
                        Log.i(TAG, "flashCallInfo : " + flashCallInfo);
                        String flashCallInfo2 = decodeBase58OrBase64(flashCallInfo);
                        Log.i(TAG, "flashCallInfo decodeBase64 : " + flashCallInfo2);
                        if (!TextUtils.isEmpty(flashCallInfo2)) {
                            setSubjectInfo(this.mImsCallProfile, FLASH_CALL_MESSAGE, flashCallInfo2);
                            break;
                        }
                    case 1:
                        setSubjectInfo(this.mImsCallProfile, FLASH_CALL_MESSAGE_ACK, FLASH_CALL_MESSAGE_ACK);
                        break;
                }
            }
        }
        if (ImsService.getBooleanCarrierConfigByServiceId(getServiceId(), TRAN_KEY_PREVENTING_FRAUD_BOOL, this.mContext)) {
            if (!this.mImsCallProfile.getCallExtra("android.telephony.ims.extra.PICTURE_URL", "").equals(ecnamInfo.mPicUrl)) {
                Log.d(TAG, "updateEcnamInfo: prePicUrl = " + this.mImsCallProfile.getCallExtra("android.telephony.ims.extra.PICTURE_URL", ""));
                this.mImsCallProfile.setCallExtra("android.telephony.ims.extra.PICTURE_URL", ecnamInfo.mPicUrl);
            }
            if (!this.mImsCallProfile.getCallExtra("android.telephony.ims.extra.CALL_SUBJECT", "").equals(ecnamInfo.mCallReason)) {
                Log.d(TAG, "updateEcnamInfo: preCallReason = " + this.mImsCallProfile.getCallExtra("android.telephony.ims.extra.CALL_SUBJECT", ""));
                this.mImsCallProfile.setCallExtra("android.telephony.ims.extra.CALL_SUBJECT", ecnamInfo.mCallReason);
            }
        }
    }

    private static String stringToUtf8(String input) {
        if (input == null) {
            return null;
        }
        StringBuilder hexString = new StringBuilder();
        try {
            byte[] bytes = input.getBytes("UTF-8");
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & QosFilterExt.PROTOCOL_UNSPECIFIED);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    private static String encodeBase64(String input) {
        if (input == null) {
            return null;
        }
        try {
            byte[] bytes = input.getBytes("UTF-8");
            return Base64.getEncoder().encodeToString(bytes);
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "encodeBase64: Unsupported encoding exception", e);
            return null;
        }
    }

    private static String decodeBase58OrBase64(String encoded) {
        if (encoded == null) {
            return null;
        }
        try {
            if (Base58.isBase58(encoded)) {
                return Base58.decodeBase58(encoded);
            }
            byte[] decodedBytes = Base64.getDecoder().decode(encoded);
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Rlog.i(TAG, "decodeBase58OrBase64 exception: " + e.getMessage());
            return null;
        }
    }

    private static boolean isSupportFlashCallV2() {
        return "1".equals(SystemProperties.get("ro.tran_flash_call_v2.support", ImsDataChannel.STREAM_ID_BOOTSTRAP_0));
    }
}
