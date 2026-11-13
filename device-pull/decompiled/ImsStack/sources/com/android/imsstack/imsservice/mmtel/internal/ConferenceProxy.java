package com.android.imsstack.imsservice.mmtel.internal;

import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.CallReasonInfo;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.enabler.mtc.MtcConference;
import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public abstract class ConferenceProxy {
    private final ICallContext mCallContext;
    private DisposalCallback mDisposalCallback;
    protected final Set mListeners = new CopyOnWriteArraySet();
    private MtcCall mConfCall = null;
    private boolean mInitialConferenceExtension = false;
    private int mState = 0;
    private UsersInfo mConferenceParticipants = null;

    public interface DisposalCallback {
        void onConferenceProxyDisposed(ConferenceProxy conferenceProxy);
    }

    public void abort() {
    }

    public abstract boolean isConferenceExtensionRequestor(MtcCall mtcCall);

    public boolean isConferenceForCallMerge() {
        return false;
    }

    protected abstract boolean startInternal(boolean z);

    public class ListenerWrapper {
        public final MtcConference.Listener mConferenceListener;
        public final MtcCall.Listener mListener;

        public ListenerWrapper(MtcCall.Listener listener, MtcConference.Listener listener2) {
            this.mListener = listener;
            this.mConferenceListener = listener2;
        }

        public boolean equals(Object obj) {
            MtcConference.Listener listener;
            if (!(obj instanceof ListenerWrapper)) {
                return false;
            }
            ListenerWrapper listenerWrapper = (ListenerWrapper) obj;
            MtcCall.Listener listener2 = this.mListener;
            return listener2 != null && listener2.equals(listenerWrapper.mListener) && (listener = this.mConferenceListener) != null && listener.equals(listenerWrapper.mConferenceListener);
        }

        public int hashCode() {
            MtcCall.Listener listener = this.mListener;
            int iHashCode = ((527 + (listener == null ? 0 : 1)) * 31) + (this.mConferenceListener == null ? 0 : 1);
            if (listener != null) {
                iHashCode += listener.hashCode();
            }
            MtcConference.Listener listener2 = this.mConferenceListener;
            return listener2 != null ? iHashCode + listener2.hashCode() : iHashCode;
        }
    }

    public ConferenceProxy(ICallContext iCallContext) {
        this.mCallContext = iCallContext;
    }

    public void dispose() {
        abort();
        setConferenceCall(null);
    }

    public UsersInfo getConferenceParticipants() {
        return this.mConferenceParticipants;
    }

    public MtcCall getConferenceCall() {
        return this.mConfCall;
    }

    public int getState() {
        return this.mState;
    }

    public boolean isInitialConferenceExtension() {
        return this.mInitialConferenceExtension;
    }

    public final void addListener(MtcCall.Listener listener, MtcConference.Listener listener2) {
        this.mListeners.add(new ListenerWrapper(listener, listener2));
    }

    public final boolean hasListeners() {
        return !this.mListeners.isEmpty();
    }

    public final void removeListener(MtcCall.Listener listener, MtcConference.Listener listener2) {
        DisposalCallback disposalCallback;
        this.mListeners.remove(new ListenerWrapper(listener, listener2));
        if (hasListeners() || (disposalCallback = this.mDisposalCallback) == null) {
            return;
        }
        disposalCallback.onConferenceProxyDisposed(this);
    }

    public final void setDisposalCallback(DisposalCallback disposalCallback) {
        this.mDisposalCallback = disposalCallback;
    }

    public boolean start(MtcApp mtcApp, boolean z) {
        if (this.mConfCall == null) {
            MtcCall mtcCallCreateConferenceCall = createConferenceCall(mtcApp);
            this.mConfCall = mtcCallCreateConferenceCall;
            if (mtcCallCreateConferenceCall == null) {
                return false;
            }
        }
        return startInternal(z);
    }

    protected final ICallContext getCallContext() {
        return this.mCallContext;
    }

    protected void closeConferenceSession() {
        MtcCall mtcCall = this.mConfCall;
        if (mtcCall != null) {
            mtcCall.close();
            this.mConfCall = null;
        }
    }

    public boolean isVideoDirectionInactiveOnVideoCallHold() {
        return CallFeature.isVideoDirectionInactiveOnVideoCallHold(getCallContext().getSlotId());
    }

    public boolean isTextDirectionInactiveOnRttCallHold() {
        return CallFeature.isTextDirectionInactiveOnRttCallHold(getCallContext().getSlotId());
    }

    protected void executeHold(MtcCall mtcCall) {
        if (mtcCall == null) {
            return;
        }
        mtcCall.hold(MtcCallUtils.createHoldMedia(mtcCall.getCallInfo(), mtcCall.getMediaInfo(), isVideoDirectionInactiveOnVideoCallHold(), isTextDirectionInactiveOnRttCallHold()));
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            MtcCall.Listener listener = ((ListenerWrapper) it.next()).mListener;
            if (listener != null) {
                listener.onCallProxyHold(mtcCall);
            }
        }
    }

    protected void executeUnhold(MtcCall mtcCall) {
        if (mtcCall == null) {
            return;
        }
        mtcCall.resume(MtcCallUtils.createUnholdMedia(mtcCall.getCallInfo(), mtcCall.getMediaInfo(), isVideoDirectionInactiveOnVideoCallHold()));
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            MtcCall.Listener listener = ((ListenerWrapper) it.next()).mListener;
            if (listener != null) {
                listener.onCallProxyResume(mtcCall);
            }
        }
    }

    protected void notifySessionTerminated(MtcCall mtcCall, CallReasonInfo callReasonInfo) {
        try {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                MtcCall.Listener listener = ((ListenerWrapper) it.next()).mListener;
                if (listener != null) {
                    listener.onCallTerminated(mtcCall, callReasonInfo);
                }
            }
        } catch (Throwable th) {
            loge("notifySessionTerminated", th);
        }
    }

    protected final void setConferenceParticipants(UsersInfo usersInfo) {
        this.mConferenceParticipants = usersInfo;
    }

    protected final void setConferenceCall(MtcCall mtcCall) {
        this.mConfCall = mtcCall;
    }

    protected final void setInitialConferenceExtension(boolean z) {
        this.mInitialConferenceExtension = z;
    }

    protected void setState(int i) {
        if (this.mState != i) {
            logi("ConferenceProxy :: " + stateToString(this.mState) + " >> " + stateToString(i));
            this.mState = i;
        }
    }

    protected void terminateConferenceSession() {
        MtcCall mtcCall = this.mConfCall;
        if (mtcCall != null) {
            mtcCall.terminate(501);
        }
    }

    protected static MtcCall createConferenceCall(MtcApp mtcApp) {
        if (mtcApp == null) {
            return null;
        }
        MtcCall mtcCallCreateMtcCallAndAttach = mtcApp.createMtcCallAndAttach(18);
        if (mtcCallCreateMtcCallAndAttach != null) {
            mtcCallCreateMtcCallAndAttach.open(1, 0, false, false, false);
        }
        return mtcCallCreateMtcCallAndAttach;
    }

    protected static CallReasonInfo createUnspecifiedCallReasonInfo() {
        return new CallReasonInfo(0, 0, "");
    }

    protected static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    protected static void loge(String str, Throwable th) {
        if (th == null) {
            ImsLog.e("[ISIL] " + str);
        } else {
            ImsLog.e("[ISIL] " + str, th);
        }
    }

    protected static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    protected static String dbgLog(String[] strArr) {
        return ImsLog.hiddenString(strArr);
    }

    protected static String stateToString(int i) {
        switch (i) {
            case 0:
                return "IDLE";
            case 1:
                return "HOLDING";
            case 2:
                return "SWAP_HOLDING";
            case 3:
                return "UNHOLDING";
            case 4:
                return "MERGE_WAITING";
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return "MERGED";
            case 6:
                return "CONFERENCE_EXTENDING";
            case 7:
                return "CONFERENCE_EXTENDED";
            default:
                return "__UNKNOWN__";
        }
    }
}
