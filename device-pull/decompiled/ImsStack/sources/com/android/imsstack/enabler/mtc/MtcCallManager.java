package com.android.imsstack.enabler.mtc;

import android.content.Context;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker;
import com.android.imsstack.imsservice.mmtel.ImsServiceManager;
import com.android.imsstack.imsservice.mmtel.ImsServiceRecord;
import com.android.imsstack.internal.enabler.ImsStateStore;
import com.android.imsstack.internal.enabler.MtcCallRegistry;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public final class MtcCallManager implements ICallStateTracker, IMtcCallManager {
    private static int sNextCallIndex = 1;
    private final IBaseContext mContext;
    private CallStateNotifier mCallStateNotifier = new CallStateNotifier();
    private List mCallNodes = new ArrayList();
    private List mPendingCallNodes = new ArrayList();
    private MtcCallTracker mCT = new MtcCallTracker();
    private int mCallStateVoLte = 0;
    private int mCallStateVt = 0;

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public ICallStateTracker getCallStateTracker() {
        return this;
    }

    public MtcCallManager(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public void dispose() {
        log("dispose");
        clear();
        this.mCallStateNotifier = null;
        this.mCT = null;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public void init() {
        log("init");
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public void clear() {
        log("clear");
        this.mPendingCallNodes.clear();
        this.mCallNodes.clear();
    }

    @Override // com.android.imsstack.enabler.mtc.ICallStateTracker
    public void addListener(CallStateListener callStateListener) {
        this.mCallStateNotifier.addListener(callStateListener);
    }

    @Override // com.android.imsstack.enabler.mtc.ICallStateTracker
    public void removeListener(CallStateListener callStateListener) {
        this.mCallStateNotifier.removeListener(callStateListener);
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public void attachCall(Call call) {
        if (call == null) {
            return;
        }
        this.mCallNodes.add(new CallNode(call));
        this.mCallStateNotifier.onCallCreated(call);
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public void attachPreIncomingCall(Call call) {
        if (call == null) {
            return;
        }
        this.mPendingCallNodes.add(new CallNode(call));
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public CallTracker getCallTracker() {
        return this.mCT;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public Call getCall(long j) {
        CallNode callNode = getCallNode(j);
        if (callNode != null) {
            return callNode.mCall;
        }
        return null;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public Call getPendingCall(long j) {
        CallNode pendingCallNode = getPendingCallNode(j);
        if (pendingCallNode != null) {
            return pendingCallNode.mCall;
        }
        return null;
    }

    public boolean hasAtLeastOneEstablishedCall() {
        if (this.mCallNodes.isEmpty()) {
            return false;
        }
        for (CallNode callNode : this.mCallNodes) {
            if (callNode.mCall != null && callNode.getCallState() == 2) {
                return true;
            }
        }
        return false;
    }

    public boolean hasCalls() {
        return !this.mCallNodes.isEmpty();
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcCallManager
    public int getNextCallIndex() {
        if (sNextCallIndex >= 1000) {
            sNextCallIndex = 1;
        }
        int i = sNextCallIndex;
        sNextCallIndex = i + 1;
        return i;
    }

    private void doCallStateChanged() {
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.1
            @Override // java.lang.Runnable
            public void run() {
                MtcCallManager.this.updateCallState();
                MtcCallManager.this.updateTelephonyCallState();
            }
        });
    }

    private CallNode getCallNode(long j) {
        for (CallNode callNode : this.mCallNodes) {
            if (callNode.mCall != null && callNode.mCall.getNativeCallId() == j) {
                return callNode;
            }
        }
        return null;
    }

    private CallNode getPendingCallNode(long j) {
        for (CallNode callNode : this.mPendingCallNodes) {
            if (callNode.mCall != null && callNode.mCall.getNativeCallId() == j) {
                return callNode;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getActiveCallCount() {
        int i = 0;
        if (this.mCallNodes.isEmpty()) {
            return 0;
        }
        for (CallNode callNode : this.mCallNodes) {
            if (callNode.mCall != null && callNode.getCallState() == 2) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallCreate(Call call) {
        CallNode callNode = new CallNode(call);
        if (call.isConference() && call.isInCall()) {
            callNode.setCallState(2);
        }
        this.mCallNodes.add(callNode);
        doCallStateChanged();
        this.mCallStateNotifier.onCallCreated(call);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallEstablishing(Call call) {
        CallNode callNode = getCallNode(call.getNativeCallId());
        if (callNode != null) {
            callNode.setCallState(3);
            doCallStateChanged();
            this.mCallStateNotifier.onCallEstablishing(call);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallRinging(Call call) {
        this.mCallStateNotifier.onCallRinging(call);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallAccept(Call call) {
        CallNode callNode = getCallNode(call.getNativeCallId());
        if (callNode != null) {
            callNode.setCallState(2);
            doCallStateChanged();
            this.mCallStateNotifier.onCallAccepted(call);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallEstablished(Call call) {
        CallNode callNode = getCallNode(call.getNativeCallId());
        if (callNode != null) {
            callNode.setCallState(2);
        }
        doCallStateChanged();
        this.mCallStateNotifier.onCallEstablished(call);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallUpdated(Call call) {
        doCallStateChanged();
        this.mCallStateNotifier.onCallUpdated(call);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallTerminating(Call call) {
        this.mCallStateNotifier.onCallTerminating(call);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallTerminated(Call call) {
        CallNode pendingCallNode = getPendingCallNode(call.getNativeCallId());
        if (pendingCallNode != null) {
            log("onCallTerminated :: A pending call is terminated; call=" + Long.toHexString(call.getNativeCallId()));
            pendingCallNode.setCallState(0);
            doCallStateChanged();
            this.mCallStateNotifier.onCallTerminated(call);
            return;
        }
        CallNode callNode = getCallNode(call.getNativeCallId());
        if (callNode != null) {
            log("onCallTerminated :: An active call is terminated; call=" + Long.toHexString(call.getNativeCallId()));
            callNode.setCallState(0);
            doCallStateChanged();
            this.mCallStateNotifier.onCallTerminated(call);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallDestroy(Call call) {
        CallNode pendingCallNode = getPendingCallNode(call.getNativeCallId());
        if (pendingCallNode != null) {
            this.mPendingCallNodes.remove(pendingCallNode);
            if (!call.isOnPreIncoming()) {
                doCallStateChanged();
                this.mCallStateNotifier.onCallDestroyed(call);
            }
            logi("onCallDestroyed :: pendingCalls=" + this.mPendingCallNodes.size());
            return;
        }
        CallNode callNode = getCallNode(call.getNativeCallId());
        if (callNode != null) {
            this.mCallNodes.remove(callNode);
            doCallStateChanged();
            this.mCallStateNotifier.onCallDestroyed(call);
            logi("onCallDestroyed :: activeCalls=" + this.mCallNodes.size());
            return;
        }
        log("onCallDestroyed :: call not found - call=" + Long.toHexString(call.getNativeCallId()) + ", activeCalls=" + this.mCallNodes.size() + ", pendingCalls=" + this.mPendingCallNodes.size());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallIncomingReceived(Call call) {
        CallNode pendingCallNode = getPendingCallNode(call.getNativeCallId());
        if (pendingCallNode != null) {
            this.mPendingCallNodes.remove(pendingCallNode);
            this.mCallNodes.add(pendingCallNode);
            pendingCallNode.setCallState(1);
            doCallStateChanged();
            this.mCallStateNotifier.onCallCreated(call);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postAndRunTask(Runnable runnable) {
        this.mContext.getExecutor().execute(runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int updateCallState() {
        int i = 0;
        int i2 = 0;
        for (CallNode callNode : this.mPendingCallNodes) {
            if (callNode.mCall != null) {
                if (MtcCallUtils.hasVideo(callNode.mCall.getCallType())) {
                    i2 = 1;
                } else {
                    i = 1;
                }
            }
        }
        for (CallNode callNode2 : this.mCallNodes) {
            if (callNode2.mCall != null) {
                if (MtcCallUtils.hasVideo(callNode2.mCall.getCallType())) {
                    i2 = 1;
                } else {
                    i = 1;
                }
            }
        }
        int i3 = (i == 1 || i2 == 1) ? 2 : 0;
        updateCallStateInternal(i, i2);
        return i3;
    }

    private void updateCallStateInternal(int i, int i2) {
        if (updateCallStateForVoLte(i) || updateCallStateForVt(i2)) {
            Context context = this.mContext.getContext();
            int slotId = this.mContext.getSlotId();
            if (this.mCallStateVoLte == 1 || this.mCallStateVt == 1) {
                MtcStateUtils.updateCallState(context, slotId, 1);
            } else {
                MtcStateUtils.updateCallState(context, slotId, 0);
            }
        }
    }

    private boolean updateCallStateForVoLte(int i) {
        if (this.mCallStateVoLte == i) {
            return false;
        }
        if (i != 1 && i != 0) {
            return false;
        }
        this.mCallStateVoLte = i;
        return true;
    }

    private boolean updateCallStateForVt(int i) {
        if (this.mCallStateVt == i) {
            return false;
        }
        if (i != 1 && i != 0) {
            return false;
        }
        this.mCallStateVt = i;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:10:0x0027  */
    public void updateTelephonyCallState() {
        boolean z;
        if (this.mPendingCallNodes.isEmpty()) {
            z = false;
        } else {
            List list = this.mPendingCallNodes;
            CallNode callNode = (CallNode) list.get(list.size() - 1);
            if (callNode != null) {
                if (callNode.mCall != null) {
                    callNode.mCall.getCallerId();
                }
                z = true;
            } else {
                z = false;
            }
        }
        if (z || this.mCallNodes.isEmpty()) {
            return;
        }
        List list2 = this.mCallNodes;
        CallNode callNode2 = (CallNode) list2.get(list2.size() - 1);
        if (callNode2 == null || callNode2.getCallState() != 1 || callNode2.mCall == null) {
            return;
        }
        callNode2.mCall.getCallerId();
    }

    private boolean isImsRegisteredOnWifi() {
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
        ImsRegistrationTracker registrationTracker = serviceRecord != null ? serviceRecord.getRegistrationTracker() : null;
        return registrationTracker != null && registrationTracker.isCallRegistered() && registrationTracker.getRegisteredNetworkType() == IAosRegistrationListener.NetworkType.IWLAN;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConnectedCallOnWifi(Call call, int i, String str) {
        if (call == null || !call.getCallExtraBoolean("e_call", false) || call.getCallExtraBoolean("wifi_e_call", false)) {
            if (i == 0) {
                if (hasCalls() && hasAtLeastOneEstablishedCall()) {
                    return;
                }
            } else if (!isImsRegisteredOnWifi()) {
                return;
            }
            logi("updateConnectedCallOnWifi :: state=" + i + ", " + str);
            ImsStateStore.getCallState(this.mContext.getPhoneId()).setConnectedCallOnWifi(i);
        }
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class CallNode {
        private Call mCall;
        private int mCallState = 0;

        public CallNode(Call call) {
            this.mCall = call;
        }

        public int getCallState() {
            return this.mCallState;
        }

        public void setCallState(int i) {
            this.mCallState = i;
        }
    }

    class MtcCallTracker implements CallTracker {
        private MtcCallTracker() {
        }

        @Override // com.android.imsstack.enabler.mtc.CallTracker
        public int getActiveCalls() {
            return MtcCallManager.this.getActiveCallCount();
        }

        @Override // com.android.imsstack.enabler.mtc.CallTracker
        public void updateCallState(Object obj, int i, Object obj2) {
            if (obj != null && (obj instanceof Call)) {
                switch (i) {
                    case 1:
                        MtcCallManager.this.onCallCreate((Call) obj);
                        break;
                    case 2:
                        MtcCallManager.this.onCallEstablishing((Call) obj);
                        break;
                    case 3:
                        MtcCallManager.this.onCallRinging((Call) obj);
                        break;
                    case 4:
                        MtcCallManager.this.onCallAccept((Call) obj);
                        break;
                    case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                        MtcCallManager.this.onCallEstablished((Call) obj);
                        break;
                    case 6:
                        MtcCallManager.this.onCallUpdated((Call) obj);
                        break;
                    case 7:
                        MtcCallManager.this.onCallTerminating((Call) obj);
                        break;
                    case 8:
                        MtcCallManager.this.onCallTerminated((Call) obj);
                        break;
                    case 9:
                        MtcCallManager.this.onCallDestroy((Call) obj);
                        break;
                    case 10:
                        MtcCallManager.this.onCallIncomingReceived((Call) obj);
                        break;
                }
            }
        }
    }

    class CallStateNotifier {
        private final Set mListeners = new CopyOnWriteArraySet();

        public CallStateNotifier() {
        }

        public void addListener(CallStateListener callStateListener) {
            this.mListeners.add(callStateListener);
        }

        public void removeListener(CallStateListener callStateListener) {
            this.mListeners.remove(callStateListener);
        }

        public void onCallCreated(final Call call) {
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.1
                @Override // java.lang.Runnable
                public void run() {
                    MtcCallRegistry.getInstance(MtcCallManager.this.mContext.getSlotId()).notifyCallCreated(call);
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallCreated(call);
                    }
                }
            });
        }

        public void onCallDestroyed(final Call call) {
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.2
                @Override // java.lang.Runnable
                public void run() {
                    MtcCallManager.this.updateConnectedCallOnWifi(call, 0, "onCallDestroyed");
                    MtcCallRegistry.getInstance(MtcCallManager.this.mContext.getSlotId()).notifyCallDestroyed(call);
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallDestroyed(call);
                    }
                }
            });
        }

        public void onCallEstablishing(final Call call) {
            if (this.mListeners.isEmpty()) {
                return;
            }
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.3
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallEstablishing(call);
                    }
                }
            });
        }

        public void onCallRinging(final Call call) {
            if (this.mListeners.isEmpty()) {
                return;
            }
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.4
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallRinging(call);
                    }
                }
            });
        }

        public void onCallAccepted(final Call call) {
            boolean zIsEmpty = this.mListeners.isEmpty();
            MtcCallManager mtcCallManager = MtcCallManager.this;
            if (zIsEmpty) {
                mtcCallManager.updateConnectedCallOnWifi(call, 1, "onCallAccepted");
            } else {
                mtcCallManager.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.5
                    @Override // java.lang.Runnable
                    public void run() {
                        MtcCallManager.this.updateConnectedCallOnWifi(call, 1, "onCallAccepted");
                        Iterator it = CallStateNotifier.this.mListeners.iterator();
                        while (it.hasNext()) {
                            ((CallStateListener) it.next()).onCallAccepted(call);
                        }
                    }
                });
            }
        }

        public void onCallEstablished(final Call call) {
            boolean zIsEmpty = this.mListeners.isEmpty();
            MtcCallManager mtcCallManager = MtcCallManager.this;
            if (zIsEmpty) {
                mtcCallManager.updateConnectedCallOnWifi(call, 1, "onCallEstablished");
            } else {
                mtcCallManager.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.6
                    @Override // java.lang.Runnable
                    public void run() {
                        MtcCallManager.this.updateConnectedCallOnWifi(call, 1, "onCallEstablished");
                        Iterator it = CallStateNotifier.this.mListeners.iterator();
                        while (it.hasNext()) {
                            ((CallStateListener) it.next()).onCallEstablished(call);
                        }
                    }
                });
            }
        }

        public void onCallUpdated(final Call call) {
            if (this.mListeners.isEmpty()) {
                return;
            }
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.7
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallUpdated(call);
                    }
                }
            });
        }

        public void onCallTerminating(final Call call) {
            if (this.mListeners.isEmpty()) {
                return;
            }
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.8
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallTerminating(call);
                    }
                }
            });
        }

        public void onCallTerminated(final Call call) {
            if (this.mListeners.isEmpty()) {
                return;
            }
            MtcCallManager.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.mtc.MtcCallManager.CallStateNotifier.9
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = CallStateNotifier.this.mListeners.iterator();
                    while (it.hasNext()) {
                        ((CallStateListener) it.next()).onCallTerminated(call);
                    }
                }
            });
        }
    }
}
