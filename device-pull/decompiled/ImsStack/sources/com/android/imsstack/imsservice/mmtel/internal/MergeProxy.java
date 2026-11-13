package com.android.imsstack.imsservice.mmtel.internal;

import android.telephony.CallQuality;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.CallInfo;
import com.android.imsstack.enabler.mtc.CallReasonInfo;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.enabler.mtc.MtcConference;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class MergeProxy extends ConferenceProxy {
    private MtcCall mBackgroundCall;
    private int mCallRecoveryRequired;
    private MtcConferenceListenerProxy mConferenceListenerProxy;
    private MtcCall mForegroundCall;
    private MtcCallListenerProxy mListenerProxy;
    private CallReasonInfo mMergeFailedReason;

    public MergeProxy(ICallContext iCallContext, MtcCall mtcCall, MtcCall mtcCall2) {
        super(iCallContext);
        this.mListenerProxy = new MtcCallListenerProxy();
        this.mConferenceListenerProxy = new MtcConferenceListenerProxy();
        this.mCallRecoveryRequired = 0;
        this.mMergeFailedReason = null;
        this.mForegroundCall = mtcCall;
        this.mBackgroundCall = mtcCall2;
        if (mtcCall.isConference()) {
            setConferenceCall(mtcCall);
        } else if (mtcCall2.isConference()) {
            setConferenceCall(mtcCall2);
        } else {
            setInitialConferenceExtension(true);
        }
        ConferenceProxy.log("MergeProxy :: fg=" + mtcCall + ", bg=" + mtcCall2);
    }

    public MtcCallListenerProxy getMtcCallListener() {
        return this.mListenerProxy;
    }

    public MtcConferenceListenerProxy getMtcConferenceListener() {
        return this.mConferenceListenerProxy;
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public void abort() {
        int state = getState();
        if (isInitialConferenceExtension() && getConferenceCall() != null && state != 5) {
            terminateConferenceSession();
            closeConferenceSession();
        }
        super.abort();
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public void dispose() {
        this.mForegroundCall = null;
        this.mBackgroundCall = null;
        super.dispose();
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public boolean isConferenceExtensionRequestor(MtcCall mtcCall) {
        MtcCall mtcCall2 = this.mForegroundCall;
        return mtcCall2 != null && mtcCall2.equals(mtcCall);
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    public boolean isConferenceForCallMerge() {
        return this.mBackgroundCall != null;
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy
    protected boolean startInternal(boolean z) {
        MtcCall conferenceCall = getConferenceCall();
        if (conferenceCall == null) {
            return false;
        }
        if (isInitialConferenceExtension()) {
            conferenceCall.setListener(this.mListenerProxy);
            MtcCall.setListener(conferenceCall, this.mConferenceListenerProxy);
        }
        this.mForegroundCall.setListener(this.mListenerProxy);
        MtcCall.setListener(this.mForegroundCall, this.mConferenceListenerProxy);
        this.mBackgroundCall.setListener(this.mListenerProxy);
        MtcCall.setListener(this.mBackgroundCall, this.mConferenceListenerProxy);
        if (isInitialConferenceExtension() && z) {
            setState(1);
            executeHold(this.mForegroundCall);
        } else if (conferenceCall.isOnHold() && !CallFeature.isCallMergeableOnConferenceOnHold(getCallContext().getSlotId())) {
            setState(2);
            executeHold(this.mForegroundCall);
        } else {
            setState(4);
            executeMerge();
        }
        return true;
    }

    private UsersInfo createUsersInfo() {
        MtcCall conferenceCall = getConferenceCall();
        UsersInfo usersInfo = new UsersInfo();
        if (conferenceCall != null && this.mForegroundCall != null && this.mBackgroundCall != null) {
            boolean zIsInitialConferenceExtension = isInitialConferenceExtension();
            MtcCall mtcCall = this.mForegroundCall;
            if (zIsInitialConferenceExtension) {
                MtcCallUtils.addUser(usersInfo, mtcCall.getCallConnectionId(), "");
                MtcCallUtils.addUser(usersInfo, this.mBackgroundCall.getCallConnectionId(), "");
                return usersInfo;
            }
            if (conferenceCall.equals(mtcCall)) {
                MtcCallUtils.addUser(usersInfo, this.mBackgroundCall.getCallConnectionId(), "");
                return usersInfo;
            }
            MtcCallUtils.addUser(usersInfo, this.mForegroundCall.getCallConnectionId(), "");
        }
        return usersInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeMerge() {
        MtcCall conferenceCall = getConferenceCall();
        if (conferenceCall == null) {
            return;
        }
        MtcCall.merge(conferenceCall, createUsersInfo());
        for (ConferenceProxy.ListenerWrapper listenerWrapper : this.mListeners) {
            if (listenerWrapper.mConferenceListener != null) {
                boolean zEquals = conferenceCall.equals(this.mBackgroundCall);
                MtcConference.Listener listener = listenerWrapper.mConferenceListener;
                if (zEquals) {
                    listener.onCallProxyMerge(MtcCall.getConference(conferenceCall), MtcCall.getConference(this.mBackgroundCall), MtcCall.getConference(this.mForegroundCall));
                } else {
                    listener.onCallProxyMerge(MtcCall.getConference(conferenceCall), MtcCall.getConference(this.mForegroundCall), MtcCall.getConference(this.mBackgroundCall));
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyConferenceFailed() {
        notifySessionMergeFailed(ConferenceProxy.createUnspecifiedCallReasonInfo());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallHoldReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionHoldReceived", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionResumeReceived", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionAutoUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallAutoUpdated(mtcCall, callInfo, mediaInfo, suppInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionAutoUpdated", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionUpdateReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallUpdateReceived(mtcCall, callInfo, mediaInfo, suppInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionUpdateReceived", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionInfoUpdated(MtcCall mtcCall, int i, String str, int i2, boolean z) {
        MtcCall mtcCall2;
        int i3;
        String str2;
        int i4;
        boolean z2;
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    mtcCall2 = mtcCall;
                    i3 = i;
                    str2 = str;
                    i4 = i2;
                    z2 = z;
                    listener.onCallInfoUpdated(mtcCall2, i3, str2, i4, z2);
                } else {
                    mtcCall2 = mtcCall;
                    i3 = i;
                    str2 = str;
                    i4 = i2;
                    z2 = z;
                }
                mtcCall = mtcCall2;
                i = i3;
                str = str2;
                i2 = i4;
                z = z2;
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionInfoUpdated", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionMerged(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo, UsersInfo usersInfo) {
        CallInfo callInfo2;
        MediaInfo mediaInfo2;
        SuppInfo suppInfo2;
        UsersInfo usersInfo2;
        try {
            MtcCall conferenceCall = getConferenceCall();
            if (conferenceCall == null) {
                return;
            }
            boolean zEquals = conferenceCall.equals(this.mBackgroundCall);
            Set set = this.mListeners;
            if (zEquals) {
                Iterator it = set.iterator();
                while (it.hasNext()) {
                    MtcConference.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mConferenceListener;
                    if (listener != null) {
                        CallInfo callInfo3 = callInfo;
                        MediaInfo mediaInfo3 = mediaInfo;
                        SuppInfo suppInfo3 = suppInfo;
                        UsersInfo usersInfo3 = usersInfo;
                        listener.onCallMerged(MtcCall.getConference(this.mForegroundCall), callInfo3, mediaInfo3, suppInfo3, usersInfo3);
                        suppInfo2 = suppInfo3;
                        usersInfo2 = usersInfo3;
                        callInfo2 = callInfo3;
                        mediaInfo2 = mediaInfo3;
                    } else {
                        callInfo2 = callInfo;
                        mediaInfo2 = mediaInfo;
                        suppInfo2 = suppInfo;
                        usersInfo2 = usersInfo;
                    }
                    callInfo = callInfo2;
                    mediaInfo = mediaInfo2;
                    suppInfo = suppInfo2;
                    usersInfo = usersInfo2;
                }
                CallInfo callInfo4 = callInfo;
                MediaInfo mediaInfo4 = mediaInfo;
                SuppInfo suppInfo4 = suppInfo;
                UsersInfo usersInfo4 = usersInfo;
                Iterator it2 = this.mListeners.iterator();
                while (it2.hasNext()) {
                    MtcConference.Listener listener2 = ((ConferenceProxy.ListenerWrapper) it2.next()).mConferenceListener;
                    if (listener2 != null) {
                        listener2.onCallMerged(MtcCall.getConference(this.mBackgroundCall), callInfo4, mediaInfo4, suppInfo4, usersInfo4);
                    }
                }
                return;
            }
            Iterator it3 = set.iterator();
            while (it3.hasNext()) {
                MtcConference.Listener listener3 = ((ConferenceProxy.ListenerWrapper) it3.next()).mConferenceListener;
                if (listener3 != null) {
                    listener3.onCallMerged(MtcCall.getConference(this.mBackgroundCall), callInfo, mediaInfo, suppInfo, usersInfo);
                }
            }
            Iterator it4 = this.mListeners.iterator();
            while (it4.hasNext()) {
                MtcConference.Listener listener4 = ((ConferenceProxy.ListenerWrapper) it4.next()).mConferenceListener;
                if (listener4 != null) {
                    listener4.onCallMerged(MtcCall.getConference(this.mForegroundCall), callInfo, mediaInfo, suppInfo, usersInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionMerged", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionMergeFailed(CallReasonInfo callReasonInfo) {
        MtcCall mtcCall = this.mBackgroundCall;
        MtcCall mtcCall2 = this.mForegroundCall;
        if (mtcCall != null && mtcCall.isConference()) {
            mtcCall = this.mForegroundCall;
            mtcCall2 = this.mBackgroundCall;
        }
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcConference.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mConferenceListener;
                if (listener != null) {
                    listener.onCallMergeFailed(MtcCall.getConference(mtcCall), callReasonInfo);
                }
            }
            Iterator it2 = this.mListeners.iterator();
            while (it2.hasNext()) {
                MtcConference.Listener listener2 = ((ConferenceProxy.ListenerWrapper) it2.next()).mConferenceListener;
                if (listener2 != null) {
                    listener2.onCallMergeFailed(MtcCall.getConference(mtcCall2), callReasonInfo);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifySessionMergeFailed", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySessionMergeStarted(CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
        CallInfo callInfo2;
        MediaInfo mediaInfo2;
        SuppInfo suppInfo2;
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcConference.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mConferenceListener;
                if (listener != null) {
                    callInfo2 = callInfo;
                    mediaInfo2 = mediaInfo;
                    suppInfo2 = suppInfo;
                    listener.onCallMergeStarted(MtcCall.getConference(this.mForegroundCall), MtcCall.getConference(getConferenceCall()), callInfo2, mediaInfo2, suppInfo2);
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
            ConferenceProxy.loge("notifySessionMergeStarted", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAudioSessionOpened(MtcCall mtcCall) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onAudioSessionOpened(mtcCall);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifyAudioSessionOpened", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallQualityChanged(MtcCall mtcCall, CallQuality callQuality) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallQualityChanged(mtcCall, callQuality);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifyCallQualityChanged", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyTriggerAnbrQueryReceived(MtcCall mtcCall, int i, int i2, int i3) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onTriggerAnbrQueryReceived(mtcCall, i, i2, i3);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifyTriggerAnbrQueryReceived", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyIncomingDtmfReceived(MtcCall mtcCall, int i) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onNotifyIncomingDtmfReceived(mtcCall, i);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifyIncomingDtmfReceived", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAudioSessionClosed(MtcCall mtcCall) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ConferenceProxy.ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onAudioSessionClosed(mtcCall);
                }
            }
        } catch (Throwable th) {
            ConferenceProxy.loge("notifyAudioSessionClosed", th);
        }
    }

    protected boolean isBackgroundCallRecoveryRequired() {
        return (this.mCallRecoveryRequired & 2) != 0;
    }

    protected boolean isForegroundCallRecoveryRequired() {
        return (this.mCallRecoveryRequired & 1) != 0;
    }

    protected void setBackgroundCallRecovery(boolean z) {
        ConferenceProxy.log("BackgroundCallRecoveryRequired=" + z);
        int i = this.mCallRecoveryRequired;
        if (z) {
            this.mCallRecoveryRequired = i | 2;
        } else {
            this.mCallRecoveryRequired = i & (-3);
        }
    }

    protected void setForegroundCallRecovery(boolean z) {
        ConferenceProxy.log("BackgroundCallRecoveryRequired=" + z);
        int i = this.mCallRecoveryRequired;
        if (z) {
            this.mCallRecoveryRequired = i | 1;
        } else {
            this.mCallRecoveryRequired = i & (-2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean recoverForegroundCall(CallReasonInfo callReasonInfo) {
        boolean zIsForegroundCallRecoveryRequired = isForegroundCallRecoveryRequired();
        MtcCall mtcCall = this.mForegroundCall;
        if (zIsForegroundCallRecoveryRequired) {
            if (!mtcCall.isOnHold() || this.mForegroundCall.isTerminated() || this.mMergeFailedReason != null) {
                return false;
            }
            executeUnhold(this.mForegroundCall);
            if (callReasonInfo != null) {
                this.mMergeFailedReason = callReasonInfo;
            }
            return true;
        }
        if (!mtcCall.isOnHold() || this.mForegroundCall.isTerminated()) {
            return false;
        }
        setForegroundCallRecovery(true);
        MtcCall mtcCall2 = this.mBackgroundCall;
        if (mtcCall2 != null && mtcCall2.isConference() && !this.mBackgroundCall.isTerminated() && isBackgroundCallRecoveryRequired()) {
            executeUnholdImmediatelyOrDelayed(this.mForegroundCall);
        } else {
            executeUnhold(this.mForegroundCall);
        }
        if (callReasonInfo != null) {
            this.mMergeFailedReason = callReasonInfo;
        }
        return true;
    }

    private void executeUnholdImmediatelyOrDelayed(MtcCall mtcCall) {
        executeUnhold(mtcCall);
    }

    class MtcCallListenerProxy extends MtcCall.Listener {
        private MtcCallListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            ConferenceProxy.logi("onCallTerminated");
            int state = MergeProxy.this.getState();
            boolean zEquals = mtcCall.equals(MergeProxy.this.getConferenceCall());
            MergeProxy mergeProxy = MergeProxy.this;
            if (zEquals) {
                if (!mergeProxy.isInitialConferenceExtension()) {
                    MergeProxy.this.notifySessionTerminated(mtcCall, callReasonInfo);
                }
                if ((state == 4 || state == 2) && !MergeProxy.this.isInitialConferenceExtension() && mtcCall.equals(MergeProxy.this.mBackgroundCall) && MergeProxy.this.mForegroundCall.isInCall() && !MergeProxy.this.mForegroundCall.isTerminated()) {
                    MergeProxy.this.setForegroundCallRecovery(true);
                    MergeProxy.this.mMergeFailedReason = callReasonInfo;
                    if (state == 4) {
                        MergeProxy mergeProxy2 = MergeProxy.this;
                        mergeProxy2.executeUnhold(mergeProxy2.mForegroundCall);
                        return;
                    }
                    return;
                }
                MergeProxy.this.notifyConferenceFailed();
                return;
            }
            mergeProxy.notifySessionTerminated(mtcCall, callReasonInfo);
            if (state == 1 || state == 2) {
                boolean zEquals2 = mtcCall.equals(MergeProxy.this.mForegroundCall);
                MergeProxy mergeProxy3 = MergeProxy.this;
                if (zEquals2) {
                    mergeProxy3.notifyConferenceFailed();
                } else {
                    mergeProxy3.setForegroundCallRecovery(true);
                    MergeProxy.this.mMergeFailedReason = ConferenceProxy.createUnspecifiedCallReasonInfo();
                }
            } else if (!MtcCallUtils.isCallTerminatedByJoiningConference(callReasonInfo.mCode) && state == 4) {
                if (MergeProxy.this.isInitialConferenceExtension() && mtcCall.equals(MergeProxy.this.mBackgroundCall) && MergeProxy.this.mForegroundCall.isInCall() && !MergeProxy.this.mForegroundCall.isTerminated()) {
                    MergeProxy.this.setForegroundCallRecovery(true);
                    return;
                } else if (!MtcCallUtils.isCallTerminatedByJoiningConference(callReasonInfo.mExtraCode)) {
                    MergeProxy.this.notifyConferenceFailed();
                }
            }
            if (MergeProxy.this.isForegroundCallRecoveryRequired() && mtcCall.equals(MergeProxy.this.mForegroundCall)) {
                MergeProxy.this.setForegroundCallRecovery(false);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHeld(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            boolean zEquals = mtcCall.equals(MergeProxy.this.mForegroundCall);
            MergeProxy mergeProxy = MergeProxy.this;
            if (!zEquals) {
                if (mtcCall.equals(mergeProxy.mBackgroundCall) && MergeProxy.this.isBackgroundCallRecoveryRequired()) {
                    if (!MergeProxy.this.recoverForegroundCall(null) && MergeProxy.this.mForegroundCall.isTerminated()) {
                        if (MergeProxy.this.mMergeFailedReason == null) {
                            MergeProxy.this.mMergeFailedReason = ConferenceProxy.createUnspecifiedCallReasonInfo();
                        }
                        MergeProxy mergeProxy2 = MergeProxy.this;
                        mergeProxy2.notifySessionMergeFailed(mergeProxy2.mMergeFailedReason);
                    }
                    MergeProxy.this.setBackgroundCallRecovery(false);
                    return;
                }
                return;
            }
            int state = mergeProxy.getState();
            if (state == 1) {
                boolean zIsForegroundCallRecoveryRequired = MergeProxy.this.isForegroundCallRecoveryRequired();
                MergeProxy mergeProxy3 = MergeProxy.this;
                if (zIsForegroundCallRecoveryRequired) {
                    mergeProxy3.executeUnhold(mtcCall);
                    return;
                } else {
                    mergeProxy3.setState(4);
                    MergeProxy.this.executeMerge();
                    return;
                }
            }
            if (state == 2 && MergeProxy.this.isForegroundCallRecoveryRequired()) {
                MergeProxy.this.executeUnhold(mtcCall);
            } else if (MergeProxy.this.mBackgroundCall != null) {
                MergeProxy.this.setState(3);
                MergeProxy mergeProxy4 = MergeProxy.this;
                mergeProxy4.executeUnhold(mergeProxy4.mBackgroundCall);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            boolean zEquals = mtcCall.equals(MergeProxy.this.mForegroundCall);
            MergeProxy mergeProxy = MergeProxy.this;
            if (!zEquals) {
                if (mtcCall.equals(mergeProxy.mBackgroundCall) && MergeProxy.this.isBackgroundCallRecoveryRequired()) {
                    MergeProxy.this.setBackgroundCallRecovery(false);
                    if (MergeProxy.this.recoverForegroundCall(null) || !MergeProxy.this.mForegroundCall.isTerminated()) {
                        return;
                    }
                    MergeProxy mergeProxy2 = MergeProxy.this;
                    if (mergeProxy2.mMergeFailedReason != null) {
                        callReasonInfo = MergeProxy.this.mMergeFailedReason;
                    }
                    mergeProxy2.notifySessionMergeFailed(callReasonInfo);
                    return;
                }
                return;
            }
            if (mergeProxy.isForegroundCallRecoveryRequired() && MergeProxy.this.mMergeFailedReason != null) {
                MergeProxy.this.setForegroundCallRecovery(false);
                MergeProxy mergeProxy3 = MergeProxy.this;
                mergeProxy3.notifySessionMergeFailed(mergeProxy3.mMergeFailedReason);
                return;
            }
            MergeProxy.this.notifySessionMergeFailed(callReasonInfo);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallHoldReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ConferenceProxy.logi("onCallHoldReceived");
            if (mtcCall.equals(MergeProxy.this.mForegroundCall) || mtcCall.equals(MergeProxy.this.mBackgroundCall)) {
                MergeProxy.this.notifySessionHoldReceived(mtcCall, callInfo, mediaInfo, suppInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumed(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            boolean zEquals = mtcCall.equals(MergeProxy.this.mBackgroundCall);
            MergeProxy mergeProxy = MergeProxy.this;
            if (!zEquals) {
                if (mtcCall.equals(mergeProxy.mForegroundCall) && MergeProxy.this.isForegroundCallRecoveryRequired() && MergeProxy.this.mMergeFailedReason != null) {
                    MergeProxy.this.setForegroundCallRecovery(false);
                    MergeProxy mergeProxy2 = MergeProxy.this;
                    mergeProxy2.notifySessionMergeFailed(mergeProxy2.mMergeFailedReason);
                    return;
                }
                return;
            }
            if (mergeProxy.getState() == 3) {
                MergeProxy.this.setState(4);
                MergeProxy.this.executeMerge();
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumeFailed(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
            boolean zEquals = mtcCall.equals(MergeProxy.this.mBackgroundCall);
            MergeProxy mergeProxy = MergeProxy.this;
            if (!zEquals) {
                if (mtcCall.equals(mergeProxy.mForegroundCall) && MergeProxy.this.isForegroundCallRecoveryRequired() && MergeProxy.this.mMergeFailedReason != null) {
                    MergeProxy.this.setForegroundCallRecovery(false);
                    MergeProxy mergeProxy2 = MergeProxy.this;
                    mergeProxy2.notifySessionMergeFailed(mergeProxy2.mMergeFailedReason);
                    return;
                }
                return;
            }
            int state = mergeProxy.getState();
            MergeProxy mergeProxy3 = MergeProxy.this;
            if (state == 3) {
                mergeProxy3.setForegroundCallRecovery(true);
                MergeProxy mergeProxy4 = MergeProxy.this;
                mergeProxy4.executeUnhold(mergeProxy4.mForegroundCall);
                MergeProxy.this.mMergeFailedReason = callReasonInfo;
                return;
            }
            mergeProxy3.notifySessionMergeFailed(callReasonInfo);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallResumeReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ConferenceProxy.log("onCallResumeReceived");
            if (mtcCall.equals(MergeProxy.this.mForegroundCall) || mtcCall.equals(MergeProxy.this.mBackgroundCall)) {
                MergeProxy.this.notifySessionResumeReceived(mtcCall, callInfo, mediaInfo, suppInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallAutoUpdated(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ConferenceProxy.log("onCallAutoUpdated");
            if (mtcCall.equals(MergeProxy.this.mForegroundCall) || mtcCall.equals(MergeProxy.this.mBackgroundCall)) {
                MergeProxy.this.notifySessionAutoUpdated(mtcCall, callInfo, mediaInfo, suppInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallUpdateReceived(MtcCall mtcCall, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo) {
            ConferenceProxy.log("onCallUpdateReceived");
            if (!mtcCall.equals(MergeProxy.this.mForegroundCall) || MergeProxy.this.getState() > 2) {
                return;
            }
            MergeProxy.this.notifySessionUpdateReceived(mtcCall, callInfo, mediaInfo, suppInfo);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallInfoUpdated(MtcCall mtcCall, int i, String str, int i2, boolean z) {
            ConferenceProxy.log("onCallInfoUpdated");
            if (mtcCall.equals(MergeProxy.this.mForegroundCall) || mtcCall.equals(MergeProxy.this.mBackgroundCall)) {
                MergeProxy.this.notifySessionInfoUpdated(mtcCall, i, str, i2, z);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onAudioSessionOpened(MtcCall mtcCall) {
            ConferenceProxy.logi("onAudioSessionOpened");
            MergeProxy.this.notifyAudioSessionOpened(mtcCall);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onCallQualityChanged(MtcCall mtcCall, CallQuality callQuality) {
            ConferenceProxy.logi("onCallQualityChanged");
            if (mtcCall.equals(MergeProxy.this.getConferenceCall())) {
                mtcCall = MergeProxy.this.mForegroundCall;
            }
            MergeProxy.this.notifyCallQualityChanged(mtcCall, callQuality);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onTriggerAnbrQueryReceived(MtcCall mtcCall, int i, int i2, int i3) {
            ConferenceProxy.logi("onTriggerAnbrQueryReceived");
            if (mtcCall.equals(MergeProxy.this.getConferenceCall())) {
                mtcCall = MergeProxy.this.mForegroundCall;
            }
            MergeProxy.this.notifyTriggerAnbrQueryReceived(mtcCall, i, i2, i3);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onNotifyIncomingDtmfReceived(MtcCall mtcCall, int i) {
            ConferenceProxy.logi("onNotifyIncomingDtmfReceived");
            if (mtcCall.equals(MergeProxy.this.getConferenceCall())) {
                mtcCall = MergeProxy.this.mForegroundCall;
            }
            MergeProxy.this.notifyIncomingDtmfReceived(mtcCall, i);
        }

        @Override // com.android.imsstack.enabler.mtc.MtcCall.Listener
        public void onAudioSessionClosed(MtcCall mtcCall) {
            ConferenceProxy.logi("onAudioSessionClosed");
            MergeProxy.this.notifyAudioSessionClosed(mtcCall);
        }
    }

    class MtcConferenceListenerProxy extends MtcConference.Listener {
        private MtcConferenceListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallMerged(MtcConference mtcConference, CallInfo callInfo, MediaInfo mediaInfo, SuppInfo suppInfo, UsersInfo usersInfo) {
            MtcCall conferenceCall = MergeProxy.this.getConferenceCall();
            if (mtcConference.isSameCall(MtcCall.getConference(conferenceCall))) {
                MergeProxy.this.setState(5);
                if (conferenceCall != null && !conferenceCall.equals(MergeProxy.this.mForegroundCall) && !conferenceCall.equals(MergeProxy.this.mBackgroundCall)) {
                    MergeProxy.this.notifySessionMergeStarted(callInfo, mediaInfo, suppInfo);
                }
                MergeProxy.this.notifySessionMerged(callInfo, mediaInfo, suppInfo, usersInfo);
                if (CallFeature.isCallMergeableOnConferenceOnHold(MergeProxy.this.getCallContext().getSlotId()) && MergeProxy.this.mBackgroundCall.isConference()) {
                    MergeProxy mergeProxy = MergeProxy.this;
                    mergeProxy.executeUnhold(mergeProxy.mBackgroundCall);
                }
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallMergeFailed(MtcConference mtcConference, CallReasonInfo callReasonInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(MergeProxy.this.getConferenceCall()))) {
                if (MergeProxy.this.mBackgroundCall != null && MergeProxy.this.mBackgroundCall.equals(MergeProxy.this.getConferenceCall()) && !MergeProxy.this.mBackgroundCall.isOnHold() && !MergeProxy.this.mBackgroundCall.isTerminated()) {
                    MergeProxy.this.setBackgroundCallRecovery(true);
                    MergeProxy mergeProxy = MergeProxy.this;
                    mergeProxy.executeHold(mergeProxy.mBackgroundCall);
                    MergeProxy.this.mMergeFailedReason = callReasonInfo;
                    return;
                }
                if (MergeProxy.this.recoverForegroundCall(callReasonInfo)) {
                    return;
                }
                MergeProxy.this.notifySessionMergeFailed(callReasonInfo);
            }
        }

        @Override // com.android.imsstack.enabler.mtc.MtcConference.Listener
        public void onCallConferenceStateUpdated(MtcConference mtcConference, UsersInfo usersInfo) {
            if (mtcConference.isSameCall(MtcCall.getConference(MergeProxy.this.getConferenceCall()))) {
                ConferenceProxy.log("onCallConferenceStateUpdated");
                MergeProxy.this.setConferenceParticipants(usersInfo);
            }
        }
    }
}
