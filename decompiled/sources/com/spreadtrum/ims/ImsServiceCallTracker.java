package com.spreadtrum.ims;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.telephony.PhoneNumberUtils;
import android.telephony.ims.ImsCallProfile;
import android.text.TextUtils;
import android.util.Log;
import com.android.internal.telephony.CommandException;
import com.android.unisoc.telephony.RadioInteractor;
import com.android.unisoc.telephony.RadioInteractorListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vendor.unisoc.hardware.radio.ims.CallVoLTE;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsServiceCallTracker implements ImsCallSessionImpl.Listener {
    private static final boolean DBG_POLL = false;
    private static final int EVENT_CALL_STATE_CHANGE = 1;
    private static final int EVENT_CALL_TEXT_INFO = 12;
    private static final int EVENT_GET_CURRENT_CALLS = 2;
    private static final int EVENT_GET_CURRENT_CALLS_DELAY = 8;
    private static final int EVENT_IMS_CALL_STATE_CHANGED = 5;
    private static final int EVENT_OPERATION_COMPLETE = 3;
    private static final int EVENT_POLL_CALLS_RESULT = 4;
    private static final int EVENT_POLL_CALLS_RESULT_CREATE_SESSION = 11;
    private static final int EVENT_POLL_CURRENT_CALLS = 6;
    private static final int EVENT_POLL_CURRENT_CALLS_RESULT = 7;
    private static final int EVENT_RADIO_NOT_AVAILABLE = 9;
    private static final int EVENT_UNSOL_EXCEPTION_EVENTS = 10;
    private static final int POLL_DELAY_MSEC = 200;
    private static final String TAG = ImsServiceCallTracker.class.getSimpleName();
    private static final int TAG_ECNAM = 8;
    private ImsRadioInterface mCi;
    private ImsCallSessionImpl mConferenceSession;
    private Context mContext;
    private ImsHandler mHandler;
    private ArrayList<ImsDriverCall> mImsDcList;
    private ImsService mImsService;
    private ImsServiceImpl mImsServiceImpl;
    private PendingIntent mIncomingCallIntent;
    protected Message mLastRelevantPoll;
    private ImsCallSessionImpl mMergeHost;
    protected boolean mNeedsPoll;
    protected int mPendingOperations;
    RadioInteractor mRadioInteractor;
    RadioInteractorListener mRadioInteractorListener;
    public int mServiceId;
    private Object mUpdateLock = new Object();
    private boolean mHasSendTone = DBG_POLL;
    private boolean mInCreateCallSession = DBG_POLL;
    private boolean mConferenceStateChange = DBG_POLL;
    private Map<String, ImsCallSessionImpl> mSessionList = new HashMap();
    private Map<String, EcnamInfo> mEcnamInfos = new HashMap();
    private List<ImsCallSessionImpl> mPendingSessionList = new CopyOnWriteArrayList();
    private List<SessionListListener> mSessionListListeners = new CopyOnWriteArrayList();
    private int mCurrentUserId = 0;
    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.ImsServiceCallTracker.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("android.intent.action.USER_SWITCHED")) {
                ImsServiceCallTracker.this.mCurrentUserId = intent.getIntExtra("android.intent.extra.user_handle", 0);
                Log.i(ImsServiceCallTracker.TAG, "onReceive mCurrentUserId = " + ImsServiceCallTracker.this.mCurrentUserId);
            }
        }
    };
    private String mCurRatType = String.valueOf(0);

    public interface SessionListListener {
        void onSessionConnected(ImsCallSessionImpl imsCallSessionImpl);

        void onSessionDisonnected(ImsCallSessionImpl imsCallSessionImpl);
    }

    public ImsServiceCallTracker(Context context, ImsService imsservice, ImsRadioInterface ci, PendingIntent intent, int id, ImsServiceImpl serviceimpl) {
        this.mContext = context;
        this.mCi = ci;
        this.mIncomingCallIntent = intent;
        this.mServiceId = id;
        this.mImsServiceImpl = serviceimpl;
        this.mImsService = imsservice;
        this.mHandler = new ImsHandler(this.mContext.getMainLooper());
        this.mCi.registerForImsCallStateChanged(this.mHandler, 5, null);
        this.mCi.registerForCallStateChanged(this.mHandler, 1, null);
        this.mCi.registerForNotAvailable(this.mHandler, 9, null);
        this.mCi.registerForImsCallTextInforChanged(this.mHandler, 12, null);
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.USER_SWITCHED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, filter);
        if (SystemProperties.getBoolean("persist.vendor.sys.qostest.enable", DBG_POLL)) {
            this.mCi.registerForexceptionEventsIms(this.mHandler, 10, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String messageToString(int message) {
        switch (message) {
            case 1:
                return "EVENT_CALL_STATE_CHANGE";
            case 2:
                return "EVENT_GET_CURRENT_CALLS";
            case 3:
                return "EVENT_OPERATION_COMPLETE";
            case 4:
                return "EVENT_POLL_CALLS_RESULT";
            case 5:
                return "EVENT_IMS_CALL_STATE_CHANGED";
            case 6:
                return "EVENT_POLL_CURRENT_CALLS";
            case 7:
                return "EVENT_POLL_CURRENT_CALLS_RESULT";
            case 8:
                return "EVENT_GET_CURRENT_CALLS_DELAY";
            case 9:
                return "EVENT_RADIO_NOT_AVAILABLE";
            case 10:
                return "EVENT_UNSOL_EXCEPTION_EVENTS";
            case 11:
                return "EVENT_POLL_CALLS_RESULT_CREATE_SESSION";
            case 12:
                return "EVENT_CALL_TEXT_INFO";
            default:
                return "unknown message:" + message;
        }
    }

    private class ImsHandler extends Handler {
        ImsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws Throwable {
            AsyncResult ar = (AsyncResult) msg.obj;
            Log.i(ImsServiceCallTracker.TAG, "handleMessage: " + ImsServiceCallTracker.this.messageToString(msg.what));
            switch (msg.what) {
                case 1:
                    removeMessages(6);
                    sendEmptyMessageDelayed(6, 500L);
                    break;
                case 2:
                case 5:
                case 8:
                case 9:
                    ImsServiceCallTracker.this.pollCallsWhenSafe();
                    break;
                case 3:
                    ImsServiceCallTracker.this.operationComplete();
                    break;
                case 4:
                case 11:
                    ImsServiceCallTracker.this.handlePollCallsResult(msg);
                    break;
                case 6:
                    ImsServiceCallTracker.this.pollCurrentCallsWhenSafe();
                    break;
                case 7:
                    if (msg == ImsServiceCallTracker.this.mLastRelevantPoll) {
                        Log.i(ImsServiceCallTracker.TAG, "handleMessage EVENT_POLL_CURRENT_CALLS_RESULT: set needsPoll=F");
                        ImsServiceCallTracker.this.mNeedsPoll = ImsServiceCallTracker.DBG_POLL;
                        ImsServiceCallTracker.this.mLastRelevantPoll = null;
                        ImsServiceCallTracker.this.updateCurrentCalls((AsyncResult) msg.obj);
                    }
                    break;
                case 10:
                    ImsServiceCallTracker.this.handleUnsolExceptionEvents(ar);
                    break;
                case 12:
                    if (ar != null) {
                        if (ar.exception != null || ar.result == null) {
                            Log.w(ImsServiceCallTracker.TAG, "handleMessage -> EVENT_CALL_TEXT_INFO error!");
                        } else if (ar.result instanceof String[]) {
                            String[] data = (String[]) ar.result;
                            ImsServiceCallTracker.this.handleImsCallTextInfoChanged(data);
                        }
                        break;
                    }
                    break;
            }
        }
    }

    public ImsCallSessionImpl createCallSession(ImsCallProfile profile) {
        this.mHandler.removeMessages(8);
        profile.setCallExtra("CallRadioTech", this.mCurRatType);
        ImsCallSessionImpl session = new ImsCallSessionImpl(profile, null, this.mContext, this.mCi, this);
        session.addListener(this);
        if (!session.isUssdCall()) {
            synchronized (this.mPendingSessionList) {
                this.mPendingSessionList.add(session);
                setInCreateCallSession(true);
            }
            synchronized (this.mSessionList) {
                boolean isConference = profile.getCallExtraBoolean("android.telephony.ims.extra.CONFERENCE");
                if (isConference) {
                    this.mConferenceSession = session;
                }
            }
        }
        return session;
    }

    public void setInCreateCallSession(boolean inCreateCallSession) {
        Log.i(TAG, "setInCreateCallSession: " + inCreateCallSession);
        this.mInCreateCallSession = inCreateCallSession;
    }

    public ImsCallSessionImpl getCallSession(String callId) {
        ImsCallSessionImpl session;
        synchronized (this.mSessionList) {
            session = this.mSessionList.get(callId);
        }
        return session;
    }

    @Override // com.spreadtrum.ims.ImsCallSessionImpl.Listener
    public void onDisconnected(ImsCallSessionImpl session) {
        removeDisconncetedSessionFromList(session);
    }

    @Override // com.spreadtrum.ims.ImsCallSessionImpl.Listener
    public void onUpdate(ImsCallSessionImpl session) {
    }

    public void pollCallsWhenSafe() {
        this.mHandler.removeMessages(6);
        this.mNeedsPoll = true;
        synchronized (this.mUpdateLock) {
            if (checkNoOperationsPending()) {
                if (this.mLastRelevantPoll != null) {
                    Log.i(TAG, "pollCallsWhenSafe: mLastRelevantPoll " + this.mLastRelevantPoll.what);
                    if (this.mLastRelevantPoll.what == 4 || this.mLastRelevantPoll.what == 11) {
                        pollCallsAfterDelay();
                        return;
                    }
                }
                this.mLastRelevantPoll = this.mHandler.obtainMessage(4);
                this.mCi.getImsCurrentCalls(this.mLastRelevantPoll);
            }
        }
    }

    private boolean checkNoOperationsPending() {
        if (IMSLogController.CALL_DEBUG) {
            Log.i(TAG, "checkNoOperationsPending: pendingOperations=" + this.mPendingOperations);
        }
        if (this.mPendingOperations == 0) {
            return true;
        }
        return DBG_POLL;
    }

    private Message obtainCompleteMessage(int what) {
        countPendingOperations();
        return this.mHandler.obtainMessage(what);
    }

    public void countPendingOperations() {
        synchronized (this.mUpdateLock) {
            this.mPendingOperations++;
            this.mLastRelevantPoll = null;
        }
        this.mNeedsPoll = true;
        if (IMSLogController.CALL_DEBUG) {
            Log.i(TAG, "countPendingOperations: pendingOperations=" + this.mPendingOperations + ", needsPoll=" + this.mNeedsPoll);
        }
    }

    public void removeMessageAfterDial() {
        this.mHandler.removeMessages(4);
    }

    public void dialOperationComplete() {
        if (this.mInCreateCallSession) {
            this.mPendingOperations--;
            Log.i(TAG, "dialOperationComplete: pendingOperations=" + this.mPendingOperations + ", needsPoll=" + this.mNeedsPoll);
            if (this.mPendingOperations == 0 && this.mNeedsPoll) {
                this.mHandler.removeMessages(6);
                this.mHandler.removeMessages(11);
                this.mLastRelevantPoll = this.mHandler.obtainMessage(11);
                this.mCi.getImsCurrentCalls(this.mLastRelevantPoll);
                return;
            }
            if (this.mPendingOperations < 0) {
                Log.i(TAG, "dialOperationComplete->pendingOperations < 0");
                this.mPendingOperations = 0;
                this.mInCreateCallSession = DBG_POLL;
                return;
            } else {
                Log.i(TAG, "dialOperationComplete->pendingOperations > 0");
                this.mInCreateCallSession = DBG_POLL;
                return;
            }
        }
        operationComplete();
    }

    public void operationComplete() {
        this.mPendingOperations--;
        if (IMSLogController.CALL_DEBUG) {
            Log.i(TAG, "operationComplete: pendingOperations=" + this.mPendingOperations + ", needsPoll=" + this.mNeedsPoll);
        }
        if (this.mPendingOperations == 0 && this.mNeedsPoll) {
            this.mHandler.removeMessages(6);
            this.mLastRelevantPoll = this.mHandler.obtainMessage(4);
            this.mCi.getImsCurrentCalls(this.mLastRelevantPoll);
        } else if (this.mPendingOperations < 0) {
            Log.i(TAG, "operationComplete->pendingOperations < 0");
            this.mPendingOperations = 0;
        }
    }

    private void pollCallsAfterDelay() {
        Log.i(TAG, "pollCallsAfterDelay");
        Message msg = this.mHandler.obtainMessage();
        msg.what = 5;
        this.mHandler.sendMessageDelayed(msg, 200L);
    }

    private boolean isCommandExceptionRadioNotAvailable(Throwable e) {
        if (e != null && (e instanceof CommandException) && ((CommandException) e).getCommandError() == CommandException.Error.RADIO_NOT_AVAILABLE) {
            return true;
        }
        return DBG_POLL;
    }

    /* JADX WARN: Code duplicated, block: B:114:0x0266  */
    /* JADX WARN: Code duplicated, block: B:120:0x0276 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:125:0x0289  */
    /* JADX WARN: Code duplicated, block: B:126:0x028b  */
    /* JADX WARN: Code duplicated, block: B:129:0x02ed  */
    /* JADX WARN: Code duplicated, block: B:130:0x02ef  */
    /* JADX WARN: Code duplicated, block: B:133:0x032b  */
    /* JADX WARN: Code duplicated, block: B:134:0x0331  */
    private ArrayList<ImsDriverCall> getImsCallList(AsyncResult ar) {
        boolean videoMode;
        boolean z;
        int mpty;
        boolean z2;
        boolean z3;
        int i = 2;
        boolean z4 = true;
        if (this.mCi.isImsRadioVersion2_0()) {
            CallVoLTE[] callVoltes = (CallVoLTE[]) ar.result;
            int num = callVoltes.length;
            ArrayList<ImsDriverCall> dcCalls = new ArrayList<>(num);
            ArrayList<CallVoLTE> calls = new ArrayList<>();
            for (CallVoLTE callVoLTE : callVoltes) {
                calls.add(callVoLTE);
            }
            int i2 = 0;
            while (i2 < num) {
                ImsDriverCall dc = new ImsDriverCall();
                dc.index = calls.get(i2).index;
                dc.isMT = calls.get(i2).isMT != 0 ? z4 : DBG_POLL;
                dc.negStatusPresent = calls.get(i2).negStatusPresent;
                dc.negStatus = calls.get(i2).negStatus;
                dc.mediaDescription = calls.get(i2).mediaDescription;
                dc.csMode = calls.get(i2).csMode;
                dc.state = ImsDriverCall.stateFromCLCCS(calls.get(i2).state);
                boolean videoMediaPresent = DBG_POLL;
                if (dc.mediaDescription != null && dc.mediaDescription.contains("m=video")) {
                    videoMediaPresent = true;
                }
                boolean videoMode2 = (videoMediaPresent && ((dc.negStatusPresent == z4 && dc.negStatus == z4) || ((dc.negStatusPresent == z4 && dc.negStatus == i && dc.state == ImsDriverCall.State.INCOMING) || ((dc.negStatusPresent == z4 && dc.negStatus == 3) || ((dc.negStatusPresent == z4 && dc.negStatus == 4) || (dc.negStatusPresent == 0 && dc.csMode == 0)))))) ? z4 : DBG_POLL;
                if (videoMode2 || dc.csMode == i || dc.csMode >= 7) {
                    dc.isVoice = DBG_POLL;
                } else {
                    dc.isVoice = z4;
                }
                int mpty2 = calls.get(i2).mpty;
                dc.mptyState = mpty2;
                dc.isMpty = mpty2 != 0 ? z4 : DBG_POLL;
                dc.numberType = calls.get(i2).numberType;
                dc.TOA = calls.get(i2).toa;
                dc.number = calls.get(i2).number;
                dc.prioritypresent = calls.get(i2).prioritypresent;
                dc.priority = calls.get(i2).priority;
                dc.cliValidityPresent = calls.get(i2).cliValidityPresent;
                dc.numberPresentation = ImsDriverCall.presentationFromCLIP(calls.get(i2).numberPresentation);
                dc.als = calls.get(i2).als;
                dc.isVoicePrivacy = calls.get(i2).isVoicePrivacy == z4 ? z4 : DBG_POLL;
                dc.name = calls.get(i2).name;
                dc.namePresentation = ImsDriverCall.presentationFromCLIP(calls.get(i2).namePresentation);
                Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc.toString());
                dcCalls.add(dc);
                if (dc.isVoicePrivacy) {
                    Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
                } else {
                    Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
                }
                i2++;
                i = 2;
                z4 = true;
            }
            Collections.sort(dcCalls);
            return dcCalls;
        }
        ArrayList<vendor.sprd.hardware.radio.ims.V1_0.CallVoLTE> calls2 = (ArrayList) ar.result;
        int num2 = calls2.size();
        ArrayList<ImsDriverCall> dcCalls2 = new ArrayList<>(num2);
        for (int i3 = 0; i3 < num2; i3++) {
            ImsDriverCall dc2 = new ImsDriverCall();
            dc2.index = calls2.get(i3).index;
            dc2.isMT = calls2.get(i3).isMT != 0 ? true : DBG_POLL;
            dc2.negStatusPresent = calls2.get(i3).negStatusPresent;
            dc2.negStatus = calls2.get(i3).negStatus;
            dc2.mediaDescription = calls2.get(i3).mediaDescription;
            dc2.csMode = calls2.get(i3).csMode;
            dc2.state = ImsDriverCall.stateFromCLCCS(calls2.get(i3).state);
            boolean videoMediaPresent2 = DBG_POLL;
            if (dc2.mediaDescription != null && dc2.mediaDescription.contains("video") && !dc2.mediaDescription.contains("cap:")) {
                videoMediaPresent2 = true;
            }
            if (videoMediaPresent2) {
                if ((dc2.negStatusPresent != 1 || dc2.negStatus != 1) && (dc2.negStatusPresent != 1 || dc2.negStatus != 2 || dc2.state != ImsDriverCall.State.INCOMING)) {
                    if (dc2.negStatusPresent != 1 || dc2.negStatus != 3) {
                        if (dc2.negStatusPresent != 1 || dc2.negStatus != 4) {
                            if (dc2.negStatusPresent != 0 || dc2.csMode != 0) {
                            }
                            if (videoMode && dc2.csMode != 2) {
                                if (dc2.csMode < 7) {
                                    dc2.isVoice = true;
                                    z = DBG_POLL;
                                }
                                mpty = calls2.get(i3).mpty;
                                dc2.mptyState = mpty;
                                if (mpty != 0) {
                                    z2 = true;
                                } else {
                                    z2 = z;
                                }
                                dc2.isMpty = z2;
                                dc2.numberType = calls2.get(i3).numberType;
                                dc2.TOA = calls2.get(i3).toa;
                                dc2.number = calls2.get(i3).number;
                                dc2.prioritypresent = calls2.get(i3).prioritypresent;
                                dc2.priority = calls2.get(i3).priority;
                                dc2.cliValidityPresent = calls2.get(i3).cliValidityPresent;
                                dc2.numberPresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).numberPresentation);
                                dc2.als = calls2.get(i3).als;
                                if (calls2.get(i3).isVoicePrivacy == 1) {
                                    z3 = true;
                                } else {
                                    z3 = DBG_POLL;
                                }
                                dc2.isVoicePrivacy = z3;
                                dc2.name = calls2.get(i3).name;
                                dc2.namePresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).namePresentation);
                                Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc2.toString());
                                dcCalls2.add(dc2);
                                if (dc2.isVoicePrivacy) {
                                    Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
                                } else {
                                    Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
                                }
                            }
                            z = DBG_POLL;
                            dc2.isVoice = DBG_POLL;
                            mpty = calls2.get(i3).mpty;
                            dc2.mptyState = mpty;
                            if (mpty != 0) {
                                z2 = true;
                            } else {
                                z2 = z;
                            }
                            dc2.isMpty = z2;
                            dc2.numberType = calls2.get(i3).numberType;
                            dc2.TOA = calls2.get(i3).toa;
                            dc2.number = calls2.get(i3).number;
                            dc2.prioritypresent = calls2.get(i3).prioritypresent;
                            dc2.priority = calls2.get(i3).priority;
                            dc2.cliValidityPresent = calls2.get(i3).cliValidityPresent;
                            dc2.numberPresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).numberPresentation);
                            dc2.als = calls2.get(i3).als;
                            if (calls2.get(i3).isVoicePrivacy == 1) {
                                z3 = true;
                            } else {
                                z3 = DBG_POLL;
                            }
                            dc2.isVoicePrivacy = z3;
                            dc2.name = calls2.get(i3).name;
                            dc2.namePresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).namePresentation);
                            Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc2.toString());
                            dcCalls2.add(dc2);
                            if (dc2.isVoicePrivacy) {
                                Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
                            } else {
                                Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
                            }
                        }
                    }
                    videoMode = true;
                    if (videoMode) {
                    }
                    z = DBG_POLL;
                    dc2.isVoice = DBG_POLL;
                    mpty = calls2.get(i3).mpty;
                    dc2.mptyState = mpty;
                    if (mpty != 0) {
                        z2 = true;
                    } else {
                        z2 = z;
                    }
                    dc2.isMpty = z2;
                    dc2.numberType = calls2.get(i3).numberType;
                    dc2.TOA = calls2.get(i3).toa;
                    dc2.number = calls2.get(i3).number;
                    dc2.prioritypresent = calls2.get(i3).prioritypresent;
                    dc2.priority = calls2.get(i3).priority;
                    dc2.cliValidityPresent = calls2.get(i3).cliValidityPresent;
                    dc2.numberPresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).numberPresentation);
                    dc2.als = calls2.get(i3).als;
                    if (calls2.get(i3).isVoicePrivacy == 1) {
                        z3 = true;
                    } else {
                        z3 = DBG_POLL;
                    }
                    dc2.isVoicePrivacy = z3;
                    dc2.name = calls2.get(i3).name;
                    dc2.namePresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).namePresentation);
                    Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc2.toString());
                    dcCalls2.add(dc2);
                    if (dc2.isVoicePrivacy) {
                        Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
                    } else {
                        Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
                    }
                }
                videoMode = true;
                if (videoMode) {
                }
                z = DBG_POLL;
                dc2.isVoice = DBG_POLL;
                mpty = calls2.get(i3).mpty;
                dc2.mptyState = mpty;
                if (mpty != 0) {
                    z2 = true;
                } else {
                    z2 = z;
                }
                dc2.isMpty = z2;
                dc2.numberType = calls2.get(i3).numberType;
                dc2.TOA = calls2.get(i3).toa;
                dc2.number = calls2.get(i3).number;
                dc2.prioritypresent = calls2.get(i3).prioritypresent;
                dc2.priority = calls2.get(i3).priority;
                dc2.cliValidityPresent = calls2.get(i3).cliValidityPresent;
                dc2.numberPresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).numberPresentation);
                dc2.als = calls2.get(i3).als;
                if (calls2.get(i3).isVoicePrivacy == 1) {
                    z3 = true;
                } else {
                    z3 = DBG_POLL;
                }
                dc2.isVoicePrivacy = z3;
                dc2.name = calls2.get(i3).name;
                dc2.namePresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).namePresentation);
                Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc2.toString());
                dcCalls2.add(dc2);
                if (dc2.isVoicePrivacy) {
                    Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
                } else {
                    Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
                }
            }
            videoMode = DBG_POLL;
            if (videoMode) {
            }
            z = DBG_POLL;
            dc2.isVoice = DBG_POLL;
            mpty = calls2.get(i3).mpty;
            dc2.mptyState = mpty;
            if (mpty != 0) {
                z2 = true;
            } else {
                z2 = z;
            }
            dc2.isMpty = z2;
            dc2.numberType = calls2.get(i3).numberType;
            dc2.TOA = calls2.get(i3).toa;
            dc2.number = calls2.get(i3).number;
            dc2.prioritypresent = calls2.get(i3).prioritypresent;
            dc2.priority = calls2.get(i3).priority;
            dc2.cliValidityPresent = calls2.get(i3).cliValidityPresent;
            dc2.numberPresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).numberPresentation);
            dc2.als = calls2.get(i3).als;
            if (calls2.get(i3).isVoicePrivacy == 1) {
                z3 = true;
            } else {
                z3 = DBG_POLL;
            }
            dc2.isVoicePrivacy = z3;
            dc2.name = calls2.get(i3).name;
            dc2.namePresentation = ImsDriverCall.presentationFromCLIP(calls2.get(i3).namePresentation);
            Log.d(TAG, "getImsCallList responseCallListEx: dc=" + dc2.toString());
            dcCalls2.add(dc2);
            if (dc2.isVoicePrivacy) {
                Log.d(TAG, "getImsCallList VoicePrivacy is enabled");
            } else {
                Log.d(TAG, "getImsCallList VoicePrivacy is disabled");
            }
        }
        Collections.sort(dcCalls2);
        return dcCalls2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePollCallsResult(Message msg) throws Throwable {
        if (msg == this.mLastRelevantPoll) {
            Log.i(TAG, "handle EVENT_POLL_CALL_RESULT: set needsPoll=F");
            this.mNeedsPoll = DBG_POLL;
            this.mLastRelevantPoll = null;
            if (msg.what == 11) {
                this.mInCreateCallSession = DBG_POLL;
            }
            handlePollCalls((AsyncResult) msg.obj);
        }
    }

    /* JADX WARN: Bottom block not found for handler: all -> 0x03d8 */
    /* JADX WARN: Code duplicated, block: B:120:0x0201 A[ADDED_TO_REGION, REMOVE] */
    /* JADX WARN: Code duplicated, block: B:197:0x03b6  */
    /* JADX WARN: Code duplicated, block: B:310:0x03bf A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:33:0x0081 A[Catch: all -> 0x00cb, TRY_ENTER, TryCatch #3 {all -> 0x00cb, blocks: (B:21:0x0060, B:33:0x0081, B:35:0x008b, B:37:0x0091), top: B:273:0x0060 }] */
    /* JADX WARN: Code duplicated, block: B:83:0x0134 A[Catch: all -> 0x021d, TRY_ENTER, TryCatch #18 {all -> 0x021d, blocks: (B:68:0x0103, B:83:0x0134, B:85:0x0143, B:88:0x0151, B:89:0x0153), top: B:302:0x0103 }] */
    /* JADX WARN: Code duplicated, block: B:85:0x0143 A[Catch: all -> 0x021d, TryCatch #18 {all -> 0x021d, blocks: (B:68:0x0103, B:83:0x0134, B:85:0x0143, B:88:0x0151, B:89:0x0153), top: B:302:0x0103 }] */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x01b7, code lost:
    
        addSessionToList(java.lang.Integer.valueOf(r6.index), r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:105:0x01c5, code lost:
    
        if (r0.isConferenceHost() == false) goto L108;
     */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x01c7, code lost:
    
        android.util.Log.d(com.spreadtrum.ims.ImsServiceCallTracker.TAG, "handlePollCalls mConferenceSession found");
        r25.mConferenceSession = r0;
        r25.mConferenceSession.initConferenceDc(r6);
        r25.mConferenceSession.setMergeState(com.spreadtrum.ims.ImsCallSessionImpl.MergeStatus.MERGE_END);
        r0 = r25.mConferenceSession.updateImsConfrenceMember(r6);
     */
    /* JADX WARN: Code restructure failed: missing block: B:107:0x01e2, code lost:
    
        r18 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:108:0x01e6, code lost:
    
        r0 = r17;
     */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x01e8, code lost:
    
        r7 = r4;
        r17 = r0;
        r9 = r2;
        r4 = r0;
        r3 = r7;
     */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:305:? -> B:118:0x01ff). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void handlePollCalls(android.os.AsyncResult r26) throws java.lang.Throwable {
        /*
            Method dump skipped, instruction units count: 1281
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.spreadtrum.ims.ImsServiceCallTracker.handlePollCalls(android.os.AsyncResult):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pollCurrentCallsWhenSafe() {
        this.mNeedsPoll = true;
        if (checkNoOperationsPending()) {
            this.mLastRelevantPoll = this.mHandler.obtainMessage(7);
            this.mCi.getImsCurrentCalls(this.mLastRelevantPoll);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCurrentCalls(AsyncResult ar) {
        ArrayList<ImsDriverCall> imsDcList;
        ImsCallSessionImpl callSession;
        int j;
        Map<String, ImsDriverCall> validDriverCall = new HashMap<>();
        if (ar.exception == null) {
            imsDcList = getImsCallList(ar);
        } else if (isCommandExceptionRadioNotAvailable(ar.exception)) {
            imsDcList = new ArrayList<>();
        } else {
            Log.w(TAG, "updateCurrentCalls error: " + ar.exception);
            return;
        }
        for (int i = 0; imsDcList != null && i < imsDcList.size(); i++) {
            ImsDriverCall imsDc = imsDcList.get(i);
            synchronized (this.mSessionList) {
                callSession = this.mSessionList.get(Integer.toString(imsDc.index));
                if (callSession != null) {
                    Log.d(TAG, "updateCurrentCalls find existing Session, index:" + imsDc.index);
                }
            }
            synchronized (this.mPendingSessionList) {
                if (callSession == null) {
                    int index = -1;
                    while (j < this.mPendingSessionList.size()) {
                        ImsCallSessionImpl session = this.mPendingSessionList.get(j);
                        j = (imsDc.state == ImsDriverCall.State.DIALING || imsDc.state == ImsDriverCall.State.ALERTING) ? 0 : j + 1;
                        Log.d(TAG, "updateCurrentCalls pendingSession found, index:" + imsDc.index + " session:" + session);
                        addSessionToList(Integer.valueOf(imsDc.index), session);
                        callSession = session;
                        index = j;
                    }
                    if (index != -1) {
                        Log.d(TAG, "updateCurrentCalls pendingSession remove, index:" + imsDc.index);
                        this.mPendingSessionList.remove(index);
                    }
                }
            }
            if (callSession != null) {
                synchronized (this.mSessionList) {
                    callSession.updateFromDc(imsDc);
                }
            }
            if (imsDc.state != ImsDriverCall.State.DISCONNECTED) {
                validDriverCall.put(Integer.toString(imsDc.index), imsDc);
            }
        }
        removeInvalidSessionFromList(validDriverCall, null);
    }

    private void addSessionToList(Integer id, ImsCallSessionImpl session) {
        synchronized (this.mSessionList) {
            this.mSessionList.put(id.toString(), session);
        }
        notifySessionConnected(session);
    }

    private void handleMtCallSession(ImsCallSessionImpl mtCallSession, Map<String, ImsDriverCall> validDriverCall) {
        if (mtCallSession != null && mtCallSession.mImsDriverCall != null) {
            if (isNotHangUpMtCall(validDriverCall) && mtCallSession.mImsCallProfile != null) {
                mtCallSession.mImsCallProfile.setCallExtraBoolean("ims_call_extra_not_hangup_mt", true);
                Log.d(TAG, "handleMtCallSession set call extra: IMS_CALL_EXTRA_NOT_HANGUP_MT");
            }
            this.mImsServiceImpl.sendIncomingCallIntent(mtCallSession, Integer.toString(mtCallSession.mImsDriverCall.index), DBG_POLL, true);
        }
    }

    private boolean isNotHangUpMtCall(Map<String, ImsDriverCall> validDriverCall) {
        ImsCallSessionImpl session;
        synchronized (this.mPendingSessionList) {
            for (int i = 0; i < this.mPendingSessionList.size(); i++) {
                ImsCallSessionImpl pendingSession = this.mPendingSessionList.get(i);
                if (pendingSession != null && pendingSession.mImsDriverCall != null && validDriverCall.get(Integer.valueOf(pendingSession.mImsDriverCall.index)) == null && pendingSession.mImsDriverCall.state == ImsDriverCall.State.DIALING && PhoneNumberUtils.isEmergencyNumber(pendingSession.mImsDriverCall.number)) {
                    return true;
                }
            }
            synchronized (this.mSessionList) {
                for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                    if (validDriverCall.get(e.getValue().getCallId()) == null && (session = e.getValue()) != null && session.mImsDriverCall != null && session.mImsDriverCall.state == ImsDriverCall.State.DIALING && PhoneNumberUtils.isEmergencyNumber(session.mImsDriverCall.number)) {
                        return true;
                    }
                }
                return DBG_POLL;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:28:0x00b1 A[Catch: all -> 0x01f2, TryCatch #0 {, blocks: (B:5:0x0009, B:6:0x0011, B:8:0x0017, B:10:0x0033, B:12:0x0037, B:14:0x003b, B:16:0x003f, B:18:0x0045, B:20:0x0053, B:22:0x005d, B:24:0x0067, B:25:0x00a0, B:26:0x00ab, B:28:0x00b1, B:30:0x00c1, B:32:0x00cb, B:34:0x00cf, B:36:0x00d7, B:38:0x0101, B:39:0x010d, B:40:0x012a, B:44:0x0150, B:46:0x0154, B:48:0x015a, B:51:0x016c, B:56:0x01f0, B:53:0x017c, B:55:0x01b5), top: B:61:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:30:0x00c1 A[Catch: all -> 0x01f2, TryCatch #0 {, blocks: (B:5:0x0009, B:6:0x0011, B:8:0x0017, B:10:0x0033, B:12:0x0037, B:14:0x003b, B:16:0x003f, B:18:0x0045, B:20:0x0053, B:22:0x005d, B:24:0x0067, B:25:0x00a0, B:26:0x00ab, B:28:0x00b1, B:30:0x00c1, B:32:0x00cb, B:34:0x00cf, B:36:0x00d7, B:38:0x0101, B:39:0x010d, B:40:0x012a, B:44:0x0150, B:46:0x0154, B:48:0x015a, B:51:0x016c, B:56:0x01f0, B:53:0x017c, B:55:0x01b5), top: B:61:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x017c A[Catch: all -> 0x01f2, TryCatch #0 {, blocks: (B:5:0x0009, B:6:0x0011, B:8:0x0017, B:10:0x0033, B:12:0x0037, B:14:0x003b, B:16:0x003f, B:18:0x0045, B:20:0x0053, B:22:0x005d, B:24:0x0067, B:25:0x00a0, B:26:0x00ab, B:28:0x00b1, B:30:0x00c1, B:32:0x00cb, B:34:0x00cf, B:36:0x00d7, B:38:0x0101, B:39:0x010d, B:40:0x012a, B:44:0x0150, B:46:0x0154, B:48:0x015a, B:51:0x016c, B:56:0x01f0, B:53:0x017c, B:55:0x01b5), top: B:61:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:55:0x01b5 A[Catch: all -> 0x01f2, TryCatch #0 {, blocks: (B:5:0x0009, B:6:0x0011, B:8:0x0017, B:10:0x0033, B:12:0x0037, B:14:0x003b, B:16:0x003f, B:18:0x0045, B:20:0x0053, B:22:0x005d, B:24:0x0067, B:25:0x00a0, B:26:0x00ab, B:28:0x00b1, B:30:0x00c1, B:32:0x00cb, B:34:0x00cf, B:36:0x00d7, B:38:0x0101, B:39:0x010d, B:40:0x012a, B:44:0x0150, B:46:0x0154, B:48:0x015a, B:51:0x016c, B:56:0x01f0, B:53:0x017c, B:55:0x01b5), top: B:61:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x014b A[SYNTHETIC] */
    private void removeInvalidSessionFromList(Map<String, ImsDriverCall> validDriverCall, Map<String, ImsDriverCall> conferenceDcMap) {
        int changeSessionId;
        Iterator<Map.Entry<String, ImsCallSessionImpl>> it;
        int newHostId;
        Map.Entry<String, ImsCallSessionImpl> e;
        removePendingSessionList();
        synchronized (this.mSessionList) {
            if (conferenceDcMap != null) {
                Iterator<Map.Entry<String, ImsDriverCall>> it2 = conferenceDcMap.entrySet().iterator();
                while (it2.hasNext()) {
                    ImsDriverCall confDc = it2.next().getValue();
                    ImsCallSessionImpl callSession = this.mSessionList.get(Integer.toString(confDc.index));
                    if (callSession != null && callSession != this.mConferenceSession) {
                        callSession.disconnectForConferenceMember();
                    }
                }
                if (this.mConferenceSession != null && this.mConferenceSession.mImsDriverCall != null && !this.mSessionList.containsKey(this.mConferenceSession.getCallId()) && (this.mConferenceSession.getMergeState() == ImsCallSessionImpl.MergeStatus.MERGE_COMPLETED || this.mConferenceSession.getMergeState() == ImsCallSessionImpl.MergeStatus.MERGE_END)) {
                    addSessionToList(Integer.valueOf(this.mConferenceSession.mImsDriverCall.index), this.mConferenceSession);
                    Log.d(TAG, "removeInvalidSessionFromList: mConferenceSession:" + this.mConferenceSession + " index: " + this.mConferenceSession.mImsDriverCall.index);
                }
                changeSessionId = -1;
                it = this.mSessionList.entrySet().iterator();
                while (it.hasNext()) {
                    e = it.next();
                    if (validDriverCall.get(e.getKey()) == null) {
                        ImsCallSessionImpl session = e.getValue();
                        if (this.mConferenceSession == null && this.mConferenceSession == session) {
                            if (this.mConferenceSession.isConferenceAlive()) {
                                Log.d(TAG, "removeInvalidSessionFromList->conference call does not disconnected.host is disconnected id = " + this.mConferenceSession.getCallId());
                                if (!TextUtils.isEmpty(this.mConferenceSession.getCallId())) {
                                    changeSessionId = Integer.parseInt(this.mConferenceSession.getCallId());
                                }
                            } else {
                                Log.d(TAG, "removeInvalidSessionFromList->clear conference call." + this.mConferenceSession);
                                this.mConferenceSession = null;
                            }
                        }
                        it.remove();
                        Log.d(TAG, "removeInvalidSessionFromList: session: " + session);
                        session.notifySessionDisconnected();
                        notifySessionDisonnected(session);
                    }
                }
                if (changeSessionId == -1 || (this.mConferenceSession != null && this.mConferenceSession.mImsDriverCall != null && validDriverCall.get(Integer.toString(this.mConferenceSession.mImsDriverCall.index)) != null && conferenceDcMap != null && !conferenceDcMap.containsKey(Integer.toString(this.mConferenceSession.mImsDriverCall.index)))) {
                    this.mSessionList.remove(String.valueOf(changeSessionId));
                    newHostId = this.mConferenceSession.getOneConferenceMember();
                    Log.d(TAG, "removeInvalidSessionFromList->change mConferenceSession linked to new DriverCall. id = " + newHostId + ", old one is " + this.mConferenceSession.getCallId());
                    if (newHostId != -1) {
                        this.mSessionList.put(String.valueOf(newHostId), this.mConferenceSession);
                        this.mConferenceSession.mImsDriverCall = validDriverCall.get(String.valueOf(newHostId));
                        this.mConferenceSession.updateConferenceDriverCallChange(true);
                        Log.d(TAG, "removeInvalidSessionFromList->" + this.mConferenceSession.mImsDriverCall);
                    }
                }
            } else {
                changeSessionId = -1;
                it = this.mSessionList.entrySet().iterator();
                while (it.hasNext()) {
                    e = it.next();
                    if (validDriverCall.get(e.getKey()) == null) {
                        ImsCallSessionImpl session2 = e.getValue();
                        if (this.mConferenceSession == null) {
                        }
                        it.remove();
                        Log.d(TAG, "removeInvalidSessionFromList: session: " + session2);
                        session2.notifySessionDisconnected();
                        notifySessionDisonnected(session2);
                    }
                }
                if (changeSessionId == -1) {
                    this.mSessionList.remove(String.valueOf(changeSessionId));
                    newHostId = this.mConferenceSession.getOneConferenceMember();
                    Log.d(TAG, "removeInvalidSessionFromList->change mConferenceSession linked to new DriverCall. id = " + newHostId + ", old one is " + this.mConferenceSession.getCallId());
                    if (newHostId != -1) {
                        this.mSessionList.put(String.valueOf(newHostId), this.mConferenceSession);
                        this.mConferenceSession.mImsDriverCall = validDriverCall.get(String.valueOf(newHostId));
                        this.mConferenceSession.updateConferenceDriverCallChange(true);
                        Log.d(TAG, "removeInvalidSessionFromList->" + this.mConferenceSession.mImsDriverCall);
                    }
                } else {
                    this.mSessionList.remove(String.valueOf(changeSessionId));
                    newHostId = this.mConferenceSession.getOneConferenceMember();
                    Log.d(TAG, "removeInvalidSessionFromList->change mConferenceSession linked to new DriverCall. id = " + newHostId + ", old one is " + this.mConferenceSession.getCallId());
                    if (newHostId != -1) {
                        this.mSessionList.put(String.valueOf(newHostId), this.mConferenceSession);
                        this.mConferenceSession.mImsDriverCall = validDriverCall.get(String.valueOf(newHostId));
                        this.mConferenceSession.updateConferenceDriverCallChange(true);
                        Log.d(TAG, "removeInvalidSessionFromList->" + this.mConferenceSession.mImsDriverCall);
                    }
                }
            }
            throw th;
        }
    }

    private void removePendingSessionList() {
        synchronized (this.mPendingSessionList) {
            if (this.mPendingSessionList.size() > 0) {
                boolean isInCreateCallSession = (this.mInCreateCallSession && isAllCallsHolding()) ? true : DBG_POLL;
                for (int i = 0; i < this.mPendingSessionList.size(); i++) {
                    ImsCallSessionImpl session = this.mPendingSessionList.get(i);
                    Log.d(TAG, "removePendingSessionList remove Invalid Pending Session, index:" + i + " session:" + session);
                    if (isInCreateCallSession) {
                        Log.d(TAG, "removePendingSessionList: skip notifySessionDisconnected when creating callsession.");
                    } else {
                        synchronized (this.mSessionList) {
                            session.notifySessionDisconnected();
                        }
                        notifySessionDisonnected(session);
                    }
                }
                if (!isInCreateCallSession) {
                    this.mPendingSessionList.clear();
                }
            }
        }
    }

    private void removeDisconncetedSessionFromList(ImsCallSessionImpl session) {
        synchronized (this.mSessionList) {
            Iterator<Map.Entry<String, ImsCallSessionImpl>> it = this.mSessionList.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, ImsCallSessionImpl> e = it.next();
                if (e.getValue() == session) {
                    Log.i(TAG, "removeDisconncetedSessionFromList disconncetedSession:" + session);
                    it.remove();
                    if (this.mConferenceSession == session) {
                        this.mConferenceSession = null;
                        Log.d(TAG, "removeDisconncetedSessionFromList->clear conference call.");
                    }
                    notifySessionDisonnected(e.getValue());
                }
            }
        }
    }

    public void addListener(SessionListListener listener) {
        if (listener == null) {
            Log.w(TAG, "addListener-> listener is null!");
        } else if (!this.mSessionListListeners.contains(listener)) {
            this.mSessionListListeners.add(listener);
        } else {
            Log.w(TAG, "addListener-> listener already add!");
        }
    }

    public void removeListener(SessionListListener listener) {
        if (listener == null) {
            Log.w(TAG, "removeListener-> listener is null!");
        } else if (this.mSessionListListeners.contains(listener)) {
            this.mSessionListListeners.remove(listener);
        } else {
            Log.w(TAG, "removeListener-> listener already remove!");
        }
    }

    public void notifySessionConnected(ImsCallSessionImpl session) {
        for (SessionListListener listener : this.mSessionListListeners) {
            listener.onSessionConnected(session);
        }
    }

    private void notifySessionDisonnected(ImsCallSessionImpl session) {
        for (SessionListListener listener : this.mSessionListListeners) {
            Log.d(TAG, "notifySessionDisonnected -> listener=" + listener);
            listener.onSessionDisonnected(session);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUnsolExceptionEvents(AsyncResult ar) {
        if (ar == null) {
            Log.d(TAG, "handleUnsolExceptionEvents ar is null");
            return;
        }
        if (ar.exception != null) {
            if ((ar.exception instanceof CommandException) && ar.exception.getCommandError() == CommandException.Error.REQUEST_NOT_SUPPORTED) {
                bindRadioInteractorService();
                return;
            }
            return;
        }
        if (ar.exception == null && ImsCallParameterManager.getInstance() != null) {
            ImsCallParameterManager.getInstance().setAudioParameters(ar, this.mServiceId);
        }
    }

    public void onCallMergeStart(ImsCallSessionImpl mergeHost) {
        Log.d(TAG, "onCallMergeStart mMergeHost: " + this.mMergeHost);
        this.mMergeHost = mergeHost;
        if (this.mConferenceSession == null) {
            this.mConferenceSession = createConSession(mergeHost);
            this.mConferenceSession.setMergeState(ImsCallSessionImpl.MergeStatus.MERGE_START);
        }
        updateSessionMergeState(ImsCallSessionImpl.MergeStatus.MERGE_START);
    }

    public void onCallMergeComplete(ImsCallSessionImpl conferenceMember) {
        Log.d(TAG, "onCallMergeComplete mMergeHost: " + this.mMergeHost);
        this.mMergeHost.notifyMergeComplete();
        this.mConferenceSession.setMergeState(ImsCallSessionImpl.MergeStatus.MERGE_END);
        this.mMergeHost = null;
        updateSessionMergeState(ImsCallSessionImpl.MergeStatus.MERGE_END);
    }

    public void onCallMergeFailed(ImsCallSessionImpl mergeHost) {
        this.mMergeHost = null;
        if (this.mConferenceSession != null && !this.mConferenceSession.isConferenceAlive()) {
            this.mConferenceSession = null;
        }
        updateSessionMergeState(ImsCallSessionImpl.MergeStatus.MERGE_END);
    }

    public void updateSessionMergeState(ImsCallSessionImpl.MergeStatus mergeState) {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                e.getValue().setMergeState(mergeState);
            }
            if (this.mConferenceSession != null) {
                this.mConferenceSession.setMergeState(mergeState);
            }
        }
    }

    public void removeConferenceMemberSession(ImsCallSessionImpl conferenceMember) {
        Log.d(TAG, "removeConferenceMemberSession -> conferenceMember=" + conferenceMember);
        removeDisconncetedSessionFromList(conferenceMember);
    }

    public boolean hasConferenceSession() {
        if (this.mConferenceSession != null) {
            return true;
        }
        return DBG_POLL;
    }

    public int getServiceId() {
        return this.mServiceId;
    }

    public boolean isHasBackgroundCallAndActiveCall() {
        boolean flagActive = DBG_POLL;
        boolean flagHold = DBG_POLL;
        for (int i = 0; this.mImsDcList != null && i < this.mImsDcList.size(); i++) {
            ImsDriverCall.State state = this.mImsDcList.get(i).state;
            ImsDriverCall.State state2 = ImsDriverCall.State.ACTIVE;
            boolean z = DBG_POLL;
            flagActive |= state == state2;
            if (this.mImsDcList.get(i).state == ImsDriverCall.State.HOLDING) {
                z = true;
            }
            flagHold |= z;
        }
        return flagActive & flagHold;
    }

    public boolean isHasAnotherRTTCall() {
        boolean hasRttCall = DBG_POLL;
        for (int i = 0; this.mImsDcList != null && i < this.mImsDcList.size(); i++) {
            if (this.mImsDcList.get(i).isRttCall()) {
                hasRttCall = true;
            }
        }
        return hasRttCall;
    }

    public boolean hasRingingCall() {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                if (e.getValue().isRingingCall()) {
                    return true;
                }
            }
            return DBG_POLL;
        }
    }

    protected void finalize() throws Throwable {
        this.mContext.unregisterReceiver(this.mBroadcastReceiver);
        if (SystemProperties.getBoolean("persist.vendor.sys.qostest.enable", DBG_POLL)) {
            unRegisterRadioInteractor();
        }
        super.finalize();
    }

    public int getCurrentUserId() {
        return this.mCurrentUserId;
    }

    public boolean isSessionListEmpty() {
        boolean isEmpty;
        synchronized (this.mSessionList) {
            isEmpty = this.mSessionList.isEmpty();
        }
        return isEmpty;
    }

    public void setCallRatType(ImsService.CallRatState state) {
        String ratType;
        switch (state) {
            case CALL_VOLTE:
                ratType = String.valueOf(14);
                break;
            case CALL_VOWIFI:
                ratType = String.valueOf(18);
                break;
            default:
                ratType = "";
                break;
        }
        Log.d(TAG, "setCallRatType->ratType: " + ratType);
        if (TextUtils.equals(ratType, this.mCurRatType)) {
            return;
        }
        this.mCurRatType = ratType;
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                ImsCallSessionImpl session = e.getValue();
                session.updateCallRatType(state);
                Log.d(TAG, "setCallRatType->session: " + session);
            }
            if (this.mConferenceSession != null && !this.mSessionList.containsKey(this.mConferenceSession.getCallId())) {
                this.mConferenceSession.updateCallRatType(state);
            }
        }
    }

    public void terminateVolteCall(int reason) {
        synchronized (this.mPendingSessionList) {
            for (int i = 0; i < this.mPendingSessionList.size(); i++) {
                ImsCallSessionImpl session = this.mPendingSessionList.get(i);
                session.terminate(reason);
                Log.d(TAG, "terminateVolteCall mPendingSessionList -> reason: " + reason + ", session: " + session);
            }
        }
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                ImsCallSessionImpl session2 = e.getValue();
                session2.terminate(reason);
                Log.d(TAG, "terminateVolteCall mSessionList -> reason: " + reason + ", session: " + session2);
            }
        }
    }

    public boolean isHasInLocalConferenceSession() {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                if (e.getValue().isInLocalConference() && e.getValue().isActiveCall()) {
                    return true;
                }
            }
            return DBG_POLL;
        }
    }

    public boolean isAllCallsActive() {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                if (!e.getValue().isActiveCall()) {
                    return DBG_POLL;
                }
            }
            return true;
        }
    }

    public boolean isAllCallsHolding() {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                if (!e.getValue().isBackgroundCall()) {
                    return DBG_POLL;
                }
            }
            return true;
        }
    }

    private boolean isConferenceMember(ImsDriverCall dc) {
        if (this.mConferenceSession == null || !dc.isMpty) {
            return DBG_POLL;
        }
        boolean isSame = this.mConferenceSession.inSameConference(dc);
        Log.d(TAG, "isConferenceMember->isSame: " + isSame);
        return isSame;
    }

    private ImsCallSessionImpl getVideoCallSession() {
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                ImsCallSessionImpl session = e.getValue();
                ImsCallProfile imsCallProfile = session.getCallProfile();
                if (imsCallProfile != null && imsCallProfile.isVideoCall()) {
                    return session;
                }
            }
            return null;
        }
    }

    public ImsCallSessionImpl getAliveVideoCallSession(ImsCallSessionImpl imsCallSessionImpl) {
        ImsCallSessionImpl incomingImsCallSessionImpl = null;
        ImsCallSessionImpl backgroundImsCallSessionImpl = null;
        ImsCallSessionImpl activeImsCallSessionImpl = null;
        synchronized (this.mPendingSessionList) {
            for (int k = 0; k < this.mPendingSessionList.size(); k++) {
                ImsCallSessionImpl pendingSessionOther = this.mPendingSessionList.get(k);
                if (imsCallSessionImpl != pendingSessionOther && pendingSessionOther.getCallProfile() != null && pendingSessionOther.getCallProfile().isVideoCall()) {
                    activeImsCallSessionImpl = pendingSessionOther;
                }
            }
        }
        synchronized (this.mSessionList) {
            for (Map.Entry<String, ImsCallSessionImpl> e : this.mSessionList.entrySet()) {
                ImsCallSessionImpl sessionOther = e.getValue();
                if (imsCallSessionImpl != sessionOther && sessionOther.getCallProfile() != null && sessionOther.getCallProfile().isVideoCall()) {
                    ImsDriverCall.State callstate = sessionOther.mImsDriverCall.state;
                    if (callstate == ImsDriverCall.State.INCOMING) {
                        incomingImsCallSessionImpl = sessionOther;
                    } else if (callstate == ImsDriverCall.State.HOLDING) {
                        backgroundImsCallSessionImpl = sessionOther;
                    } else if (callstate == ImsDriverCall.State.DIALING || callstate == ImsDriverCall.State.ALERTING) {
                        activeImsCallSessionImpl = sessionOther;
                    } else if (activeImsCallSessionImpl == null && callstate == ImsDriverCall.State.ACTIVE) {
                        activeImsCallSessionImpl = sessionOther;
                    }
                }
            }
        }
        if (incomingImsCallSessionImpl != null) {
            return incomingImsCallSessionImpl;
        }
        if (activeImsCallSessionImpl != null) {
            return activeImsCallSessionImpl;
        }
        if (backgroundImsCallSessionImpl != null) {
            return backgroundImsCallSessionImpl;
        }
        return null;
    }

    public int getCurrentVideoState() {
        ImsCallProfile imsCallProfile;
        ImsCallSessionImpl session = getVideoCallSession();
        if (session == null || (imsCallProfile = session.getCallProfile()) == null) {
            return 0;
        }
        return ImsCallProfile.getVideoStateFromImsCallProfile(imsCallProfile);
    }

    public ImsCallSessionImpl getConSession() {
        return this.mConferenceSession;
    }

    private ImsCallSessionImpl createConSession(ImsCallSessionImpl session) {
        int serviceType;
        boolean isVideo = getVideoCallSession() != null;
        int callType = isVideo ? 4 : 2;
        if (session.getCallProfile() != null) {
            serviceType = session.getCallProfile().getServiceType();
        } else {
            serviceType = 1;
        }
        ImsCallProfile imsCallProfile = new ImsCallProfile(serviceType, callType);
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", true);
        imsCallProfile.setCallExtra("CallRadioTech", String.valueOf(this.mCurRatType));
        ImsCallSessionImpl newConfSession = new ImsCallSessionImpl(session.mImsDriverCall, imsCallProfile, null, this.mContext, this.mCi, this);
        newConfSession.createConferenceState();
        newConfSession.updateState(1);
        newConfSession.mImsCallProfile.mMediaProfile.mAudioDirection = session.mImsCallProfile.mMediaProfile.mAudioDirection;
        if (session.mImsDriverCall != null) {
            for (int i = 0; this.mImsDcList != null && i < this.mImsDcList.size(); i++) {
                if (session.mImsDriverCall.index == this.mImsDcList.get(i).index) {
                    newConfSession.updateConfHeldState(this.mImsDcList.get(i).state == ImsDriverCall.State.HOLDING);
                }
            }
        }
        Log.d(TAG, "createConSession: newConfSession: " + newConfSession);
        return newConfSession;
    }

    public boolean updateImsConferenceMember(Map<String, ImsDriverCall> conferenceDcMap) {
        boolean changes = DBG_POLL;
        boolean hasVideoMember = DBG_POLL;
        synchronized (this.mSessionList) {
            if (this.mConferenceSession.getParticipantsSize() != conferenceDcMap.size()) {
                changes = true;
            }
            Iterator<Map.Entry<String, ImsDriverCall>> it = conferenceDcMap.entrySet().iterator();
            while (true) {
                boolean z = true;
                if (!it.hasNext()) {
                    break;
                }
                Map.Entry<String, ImsDriverCall> e = it.next();
                ImsDriverCall imsDc = e.getValue();
                if (!this.mConferenceSession.updateImsConfrenceMember(imsDc) && !changes) {
                    z = DBG_POLL;
                }
                changes = z;
                ImsCallSessionImpl callSession = this.mSessionList.get(Integer.toString(imsDc.index));
                if (callSession != null && callSession != this.mConferenceSession) {
                    Log.d(TAG, "updateImsConfrenceMember disconnected session: " + callSession);
                    callSession.updateState(7);
                }
                if (this.mConferenceSession.inSameConference(imsDc) && imsDc.isVideoCall()) {
                    hasVideoMember = true;
                }
                if (this.mConferenceSession.mImsDriverCall == null) {
                    this.mConferenceSession.mImsDriverCall = imsDc;
                    Log.d(TAG, "updateImsConfrenceMember->imsDc: " + imsDc + " mConferenceSession.mImsDriverCall: " + this.mConferenceSession.mImsDriverCall);
                }
            }
        }
        if (!conferenceDcMap.isEmpty() && this.mConferenceSession.getImsVideoCallProvider() != null && this.mConferenceSession.getCallProfile() != null) {
            if (this.mConferenceSession.getImsVideoCallProvider().isVideoCall(this.mConferenceSession.getCallProfile().mCallType) && !hasVideoMember) {
                this.mConferenceSession.getCallProfile().mCallType = 1;
            } else if (!this.mConferenceSession.getImsVideoCallProvider().isVideoCall(this.mConferenceSession.getCallProfile().mCallType) && hasVideoMember) {
                this.mConferenceSession.getCallProfile().mCallType = 4;
            }
        }
        return changes;
    }

    private ImsDriverCall getOneValidConfMember(Map<String, ImsDriverCall> conferenceDcMap) {
        Iterator<Map.Entry<String, ImsDriverCall>> it = conferenceDcMap.entrySet().iterator();
        if (it.hasNext()) {
            Map.Entry<String, ImsDriverCall> e = it.next();
            ImsDriverCall imsDc = e.getValue();
            Log.d(TAG, "getOneValidConfMember-> imsDc.index : " + imsDc.index);
            return imsDc;
        }
        return null;
    }

    public boolean getVideoCapabilityEnabled() {
        if (this.mImsServiceImpl.hasVolteVideoCapabilities() || this.mImsServiceImpl.hasVowifiVideoCapabilities()) {
            return true;
        }
        return DBG_POLL;
    }

    public ImsService getService() {
        return this.mImsService;
    }

    private void setLocalTone(int localToneData) {
        if (!this.mHasSendTone && localToneData == 0) {
            this.mHasSendTone = true;
        } else if (this.mHasSendTone && localToneData == 1) {
            this.mHasSendTone = DBG_POLL;
        } else {
            return;
        }
        this.mCi.setLocalTone(localToneData, null);
    }

    private void bindRadioInteractorService() {
        ComponentName componentName = new ComponentName("com.android.unisoc.telephony.server", "com.android.unisoc.telephony.server.RadioInteractorService");
        this.mContext.bindService(new Intent().setComponent(componentName), new ServiceConnection() { // from class: com.spreadtrum.ims.ImsServiceCallTracker.2
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder service) {
                Log.d(ImsServiceCallTracker.TAG, "bindRadioInteractorService radioInteractor service connected");
                ImsServiceCallTracker.this.registerRadioInteractor();
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
                Log.d(ImsServiceCallTracker.TAG, "bindRadioInteractorService radioInteractor service disconnected");
                ImsServiceCallTracker.this.unRegisterRadioInteractor();
            }
        }, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerRadioInteractor() {
        Log.d(TAG, "registerRadioInteractor mRadioInteractor:" + this.mRadioInteractor);
        if (this.mRadioInteractor == null) {
            this.mRadioInteractor = new RadioInteractor(this.mContext);
        }
        Log.d(TAG, "registerRadioInteractor after mRadioInteractor:" + this.mRadioInteractor);
        this.mRadioInteractorListener = getRadioInteractorListener();
        Log.d(TAG, "registerRadioInteractor mRadioInteractorListener:" + this.mRadioInteractorListener);
        this.mRadioInteractor.listen(this.mRadioInteractorListener, RadioInteractorListener.LISTEN_UNSOL_EXCEPTION_EVENT, true);
        Log.d(TAG, "registerRadioInteractor end");
    }

    private RadioInteractorListener getRadioInteractorListener() {
        return new RadioInteractorListener(this.mServiceId - 1) { // from class: com.spreadtrum.ims.ImsServiceCallTracker.3
            @Override // com.android.unisoc.telephony.RadioInteractorListener
            public void onUnsolExceptionEvent(Object data) {
                if (ImsCallParameterManager.getInstance() != null) {
                    ImsCallParameterManager.getInstance().setAudioParameters(data, ImsServiceCallTracker.this.mServiceId);
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unRegisterRadioInteractor() {
        if (this.mRadioInteractor != null && this.mRadioInteractorListener != null) {
            this.mRadioInteractor.listen(this.mRadioInteractorListener, 0, DBG_POLL);
            this.mRadioInteractor = null;
            this.mRadioInteractorListener = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsCallTextInfoChanged(String[] data) {
        String picUrl;
        String callReason;
        if (data == null || data.length < 2) {
            Log.i(TAG, "handleImsCallTextInfoChanged: parameter error! data = " + data);
            return;
        }
        int tag = Integer.parseInt(data[1]);
        Log.i(TAG, "handleImsCallTextInfoChanged: tag = " + tag);
        if (tag == 8) {
            if (data.length >= 4) {
                int callId = Integer.parseInt(data[0]);
                int verSta = Integer.parseInt(data[2]);
                String callInfo = data[3];
                Log.i(TAG, "handleImsCallTextInfoChanged: callId = " + callId + ", verSta = " + verSta + ", callInfo = " + callInfo);
                Pattern picUrlPattern = Pattern.compile("<.*>");
                Matcher picUrlMatcher = picUrlPattern.matcher(callInfo);
                if (!picUrlMatcher.find()) {
                    picUrl = "";
                } else {
                    String picUrlInfo = picUrlMatcher.group();
                    int startIndex = picUrlInfo.indexOf("<");
                    String picUrl2 = picUrlInfo.substring(startIndex + 1, picUrlInfo.indexOf(">", startIndex));
                    picUrl = picUrl2;
                }
                Pattern callReasonPattern = Pattern.compile("call-reason=\".*\"");
                Matcher callReasonMatcher = callReasonPattern.matcher(callInfo);
                if (!callReasonMatcher.find()) {
                    callReason = "";
                } else {
                    String callReasonInfo = callReasonMatcher.group();
                    String callReason2 = callReasonInfo.substring(callReasonInfo.indexOf("\"") + 1, callReasonInfo.length() - 1);
                    callReason = callReason2;
                }
                Log.d(TAG, "handleImsCallTextInfoChanged: picUrl = " + picUrl + ", callReason = " + callReason);
                this.mEcnamInfos.put(String.valueOf(callId), new EcnamInfo(verSta, callInfo, picUrl, callReason));
                return;
            }
            Log.i(TAG, "handleImsCallTextInfoChanged: TAG_ECNAM parameter error!");
        }
    }

    public EcnamInfo getEcnamInfo(int index) {
        EcnamInfo ecnamInfo = this.mEcnamInfos.get(Integer.toString(index));
        return ecnamInfo;
    }

    public void removeEcnamInfo(int index) {
        this.mEcnamInfos.remove(String.valueOf(index));
    }

    public class EcnamInfo {
        public String mCallInfo;
        public String mCallReason;
        public String mPicUrl;
        public int mVerSta;

        public EcnamInfo(int verSta, String callInfo, String picUrl, String callReason) {
            this.mVerSta = verSta;
            this.mCallInfo = callInfo;
            this.mPicUrl = picUrl;
            this.mCallReason = callReason;
        }
    }
}
