package com.android.imsstack.imsservice.mmtel.internal;

import com.android.imsstack.enabler.mtc.CallInfo;
import com.android.imsstack.enabler.mtc.CallReasonInfo;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.enabler.mtc.MtcConference;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import java.util.Arrays;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class ConferenceExtensionProxy extends ConferenceProxy {
    private MtcConferenceListenerProxy mConferenceListenerProxy;
    private MtcCall mForegroundCall;
    private MtcCallListenerProxy mListenerProxy;
    private String[] mParticipants;

    public ConferenceExtensionProxy(ICallContext iCallContext, MtcCall mtcCall, String[] strArr) {
        super(iCallContext);
        this.mListenerProxy = new MtcCallListenerProxy();
        this.mConferenceListenerProxy = new MtcConferenceListenerProxy();
        this.mForegroundCall = mtcCall;
        this.mParticipants = (String[]) Arrays.copyOf(strArr, strArr.length);
        setInitialConferenceExtension(true);
        ConferenceProxy.log("ConferenceExtensionProxy :: fg=" + mtcCall + ", participants=" + ConferenceProxy.dbgLog(strArr));
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public void abort() {
        int state = getState();
        if (isInitialConferenceExtension() && getConferenceCall() != null && state != 7) {
            closeConferenceSession();
        }
        super.abort();
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public void dispose() {
        this.mForegroundCall = null;
        super.dispose();
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public boolean isConferenceExtensionRequestor(MtcCall mtcCall) {
        MtcCall mtcCall2 = this.mForegroundCall;
        return mtcCall2 != null && mtcCall2.equals(mtcCall);
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    protected boolean startInternal(boolean z) {
        MtcCall conferenceCall = getConferenceCall();
        if (conferenceCall == null) {
            return false;
        }
        conferenceCall.setListener(this.mListenerProxy);
        MtcCall.setListener(conferenceCall, this.mConferenceListenerProxy);
        this.mForegroundCall.setListener(this.mListenerProxy);
        MtcCall.setListener(this.mForegroundCall, this.mConferenceListenerProxy);
        if (z) {
            setState(1);
            executeHold(this.mForegroundCall);
        } else {
            setState(6);
            executeConferenceExtension();
        }
        return true;
    }

    public MtcCallListenerProxy getMtcCallListener() {
        return this.mListenerProxy;
    }

    public MtcConferenceListenerProxy getMtcConferenceListener() {
        return this.mConferenceListenerProxy;
    }

    private UsersInfo createUsersInfo() {
        MtcCall mtcCall;
        MtcCall conferenceCall = getConferenceCall();
        UsersInfo usersInfo = new UsersInfo();
        if (conferenceCall != null && (mtcCall = this.mForegroundCall) != null) {
            MtcCallUtils.addUser(usersInfo, mtcCall.getNativeCallId(), "");
            if (this.mParticipants != null) {
                int i = 0;
                while (true) {
                    String[] strArr = this.mParticipants;
                    if (i >= strArr.length) {
                        break;
                    }
                    MtcCallUtils.addUser(usersInfo, 0L, strArr[i]);
                    i++;
                }
            }
        }
        return usersInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeConferenceExtension() {
        MtcCall conferenceCall = getConferenceCall();
        if (conferenceCall == null) {
            return;
        }
        MtcCall.extendToConference(conferenceCall, createUsersInfo());
        for (ConferenceProxy.ListenerWrapper listenerWrapper : this.mListeners) {
            if (listenerWrapper.mListener != null) {
                listenerWrapper.mConferenceListener.onCallProxyExtendToConference(MtcCall.getConference(conferenceCall), MtcCall.getConference(this.mForegroundCall), this.mParticipants);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyConferenceFailed() {
        notifySessionConferenceExtendFailed(ConferenceProxy.createUnspecifiedCallReasonInfo());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionConferenceExtended(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        CallInfo callInfo2;
        MediaInfo mediaInfo2;
        SuppInfo suppInfo2;
        try {
            MtcCall conferenceCall = getConferenceCall();
            if (conferenceCall == null) {
                return;
            }
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcConference.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mConferenceListener;
                if (listener != null) {
                    callInfo2 = callInfo;
                    mediaInfo2 = mediaInfo;
                    suppInfo2 = suppInfo;
                    listener.onCallConferenceExtended(MtcCall.getConference(this.mForegroundCall), conferenceCall.getNativeCallId(), callInfo2, mediaInfo2, suppInfo2);
                } else {
                    callInfo2 = callInfo;
                    mediaInfo2 = mediaInfo;
                    suppInfo2 = suppInfo;
                }
                callInfo = callInfo2;
                mediaInfo = mediaInfo2;
                suppInfo = suppInfo2;
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionConferenceExtended", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionConferenceExtendFailed(CallReasonInfo callReasonInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcConference.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mConferenceListener;
                if (listener != null) {
                    listener.onCallConferenceExtendFailed(MtcCall.getConference(this.mForegroundCall), callReasonInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionConferenceExtendFailed", th);
        }
    }

    class MtcCallListenerProxy extends MtcCall.Listener {
        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        }

        private MtcCallListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            boolean zEquals = mtcCall.equals(ConferenceExtensionProxy.this.getConferenceCall());
            ConferenceExtensionProxy conferenceExtensionProxy = ConferenceExtensionProxy.this;
            if (zEquals) {
                conferenceExtensionProxy.notifyConferenceFailed();
                return;
            }
            conferenceExtensionProxy.notifySessionTerminated(mtcCall, callReasonInfo);
            int state = ConferenceExtensionProxy.this.getState();
            if (state == 1) {
                ConferenceExtensionProxy.this.notifyConferenceFailed();
            } else {
                if (MtcCallUtils.isCallTerminatedByJoiningConference(callReasonInfo.mCode) || state != 6) {
                    return;
                }
                ConferenceExtensionProxy.this.notifyConferenceFailed();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHeld(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcCall.equals(ConferenceExtensionProxy.this.mForegroundCall) && ConferenceExtensionProxy.this.getState() == 1) {
                ConferenceExtensionProxy.this.setState(6);
                ConferenceExtensionProxy.this.executeConferenceExtension();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            if (mtcCall.equals(ConferenceExtensionProxy.this.mForegroundCall)) {
                ConferenceExtensionProxy.this.notifySessionConferenceExtendFailed(callReasonInfo);
            }
        }
    }

    class MtcConferenceListenerProxy extends MtcConference.Listener {
        private MtcConferenceListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceExtended(MtcConference mtcConference, long j, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ConferenceExtensionProxy.this.getConferenceCall()))) {
                ConferenceExtensionProxy.this.setState(7);
                ConferenceExtensionProxy.this.notifySessionConferenceExtended(callInfo, mediaInfo, suppInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceExtendFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(ConferenceExtensionProxy.this.getConferenceCall()))) {
                ConferenceExtensionProxy.this.notifySessionConferenceExtendFailed(callReasonInfo);
            }
        }
    }
}
