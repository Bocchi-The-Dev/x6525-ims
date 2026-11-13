package com.android.imsstack.imsservice.mmtel;

import android.os.PowerManager;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.SrvccCall;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.enabler.mtc.CallTracker;
import com.android.imsstack.enabler.mtc.ConferenceInfoHelper;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.enabler.mtc.externalcalls.ExternalCalls;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener;
import com.android.imsstack.imsservice.mmtel.internal.SrvccStateTracker;
import com.android.imsstack.internal.enabler.ImsStateStore;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsWakeLock;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class ImsCallManager {
    private final ICallContext mCallContext;
    private final IMmTelCallListener mMmTelCallListener;
    private final MtcApp mMtcApp;
    protected final ConcurrentHashMap mSessions = new ConcurrentHashMap(8, 0.9f, 1);
    protected final ConcurrentHashMap mPendingSessions = new ConcurrentHashMap(4, 0.9f, 1);
    private int mCallId = 1;
    private ImsCallTracker mCT = new ImsCallTracker();
    private MtcAppCallListenerProxy mCallListener = new MtcAppCallListenerProxy();
    protected WifiCallWakeLock mWifiCallWakeLock = null;

    public ImsCallManager(ICallContext iCallContext, MtcApp mtcApp, IMmTelCallListener iMmTelCallListener) {
        this.mCallContext = iCallContext;
        this.mMtcApp = mtcApp;
        this.mMmTelCallListener = iMmTelCallListener;
        init();
    }

    public ImsCallSessionImpl createImsCallSession(ICallContext iCallContext, CallTracker callTracker, MtcCall mtcCall, String str, ImsCallProfile imsCallProfile, boolean z) {
        ImsCallSessionImpl imsCallSessionImpl = new ImsCallSessionImpl(this.mCallContext, callTracker, mtcCall, str, imsCallProfile, z);
        imsCallSessionImpl.getMtcCall().getMediaSession().setMediaQualityReporter(ImsServiceRegistry.getInstance(iCallContext.getSlotId()).createMediaQualityReporter(str));
        return imsCallSessionImpl;
    }

    public void dispose() {
        logi("dispose :: phoneId=" + getPhoneId());
        clear();
    }

    public void init() {
        log("init");
        this.mMtcApp.setCallListener(this.mCallListener);
        if (isCallOverWifiSupported()) {
            this.mWifiCallWakeLock = new WifiCallWakeLock();
        }
    }

    public void clear() {
        log("clear");
        this.mMtcApp.setCallListener(null);
        closeAllSessions();
        WifiCallWakeLock wifiCallWakeLock = this.mWifiCallWakeLock;
        if (wifiCallWakeLock != null) {
            wifiCallWakeLock.clear();
            this.mWifiCallWakeLock = null;
        }
    }

    public void closeAllSessions() {
        terminateAllPendingSessions();
        terminateAllSessions(0);
        removePendingSessions();
        destroyAllSessions();
        this.mPendingSessions.clear();
        this.mSessions.clear();
    }

    public ImsCallSessionImpl createSession(ImsCallProfile imsCallProfile) {
        boolean z;
        int i;
        if (imsCallProfile.getServiceType() == 2) {
            i = String.valueOf(18).equals(ImsCallUtils.getCallExtraFromOemExtras(imsCallProfile, "CallRadioTech", "")) ? 21 : 17;
            z = false;
        } else {
            z = imsCallProfile.getServiceType() == 1 && imsCallProfile.getCallExtraInt("dialstring", -1) == 2;
            i = 16;
        }
        if (ImsCallUtils.isVideoCall(imsCallProfile.getCallType())) {
            i |= 8;
        }
        if (imsCallProfile.getMediaProfile().isRttCall()) {
            i |= 32;
        }
        MtcCall mtcCallCreateMtcCallAndAttach = this.mMtcApp.createMtcCallAndAttach(i);
        String strCreateCallId = createCallId();
        if (mtcCallCreateMtcCallAndAttach == null) {
            loge("Creating a MtcCall failed", null);
            return createImsCallSession(this.mCallContext, this.mCT, null, strCreateCallId, imsCallProfile, true);
        }
        ImsCallSessionImpl imsCallSessionImplCreateImsCallSession = createImsCallSession(this.mCallContext, this.mCT, mtcCallCreateMtcCallAndAttach, strCreateCallId, imsCallProfile, true);
        onCallCreate(imsCallSessionImplCreateImsCallSession);
        updateImsCallState(2);
        int newId = ImsCallConnectionIds.getNewId(this.mCallContext.getSlotId());
        imsCallSessionImplCreateImsCallSession.setCallConnectionId(newId);
        ImsCallConnectionIds.add(this.mCallContext.getSlotId(), newId);
        if (!mtcCallCreateMtcCallAndAttach.isEmergencyCall()) {
            mtcCallCreateMtcCallAndAttach.open(1, 0, false, z, false);
        }
        return imsCallSessionImplCreateImsCallSession;
    }

    public boolean takeSession(ImsCallSessionImpl imsCallSessionImpl) {
        log("takeSession :: callId=" + imsCallSessionImpl.getCallId() + ", pendingSessions=" + this.mPendingSessions.size());
        ImsCallSessionImpl imsCallSessionImpl2 = (ImsCallSessionImpl) this.mPendingSessions.get(imsCallSessionImpl.getCallId());
        if (imsCallSessionImpl2 != null) {
            onCallCreate(imsCallSessionImpl2);
            updateImsCallState(2);
            int newId = ImsCallConnectionIds.getNewId(this.mCallContext.getSlotId());
            imsCallSessionImpl2.setCallConnectionId(newId);
            ImsCallConnectionIds.add(this.mCallContext.getSlotId(), newId);
            imsCallSessionImpl2.takeCall();
        }
        if (imsCallSessionImpl2 == null) {
            return false;
        }
        removePendingSession(imsCallSessionImpl2);
        this.mMtcApp.onIncomingCallTaken(imsCallSessionImpl2.getMtcCall());
        return true;
    }

    public ImsCallSessionImpl getConnectingSession() {
        if (!this.mSessions.isEmpty()) {
            for (Map.Entry entry : this.mSessions.entrySet()) {
                MtcCall mtcCall = ((ImsCallSessionImpl) entry.getValue()).getMtcCall();
                if (mtcCall != null && !mtcCall.isInCall() && !mtcCall.isOnHold()) {
                    return (ImsCallSessionImpl) entry.getValue();
                }
            }
        }
        if (this.mPendingSessions.isEmpty()) {
            return null;
        }
        for (Map.Entry entry2 : this.mPendingSessions.entrySet()) {
            if (((ImsCallSessionImpl) entry2.getValue()).getMtcCall() != null) {
                return (ImsCallSessionImpl) entry2.getValue();
            }
        }
        return null;
    }

    public ImsCallSessionImpl getActiveSession() {
        if (this.mSessions.isEmpty()) {
            return null;
        }
        for (Map.Entry entry : this.mSessions.entrySet()) {
            MtcCall mtcCall = ((ImsCallSessionImpl) entry.getValue()).getMtcCall();
            if (mtcCall != null && mtcCall.isInCall() && !mtcCall.isOnHold()) {
                return (ImsCallSessionImpl) entry.getValue();
            }
        }
        return null;
    }

    public ImsCallSessionImpl getHoldSession() {
        if (this.mSessions.isEmpty()) {
            return null;
        }
        for (Map.Entry entry : this.mSessions.entrySet()) {
            MtcCall mtcCall = ((ImsCallSessionImpl) entry.getValue()).getMtcCall();
            if (mtcCall != null && mtcCall.isOnHold()) {
                return (ImsCallSessionImpl) entry.getValue();
            }
        }
        return null;
    }

    public int getPhoneId() {
        return this.mCallContext.getPhoneId();
    }

    public MtcApp getMtcApp() {
        return this.mMtcApp;
    }

    public List getSrvccCalls() {
        ArrayList arrayList = new ArrayList();
        Set setEntrySet = !this.mSessions.isEmpty() ? this.mSessions.entrySet() : null;
        Set setEntrySet2 = this.mPendingSessions.isEmpty() ? null : this.mPendingSessions.entrySet();
        if (setEntrySet != null) {
            addSrvccCall(setEntrySet, arrayList);
        }
        if (setEntrySet2 != null) {
            addSrvccCall(setEntrySet2, arrayList);
        }
        return arrayList;
    }

    private void addSrvccCall(Set set, List list) {
        Iterator it = set.iterator();
        while (it.hasNext()) {
            ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) ((Map.Entry) it.next()).getValue();
            String callId = imsCallSessionImpl.getCallId();
            int preciseState = imsCallSessionImpl.getPreciseState();
            log("addSrvccCall: callSession=" + imsCallSessionImpl + ", callId=" + callId + ", preciseState=" + preciseState);
            list.add(new SrvccCall(callId, preciseState, imsCallSessionImpl.getCallProfile()));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String createCallId() {
        String strValueOf;
        int i;
        do {
            int i2 = this.mCallId;
            int i3 = i2 + 1;
            this.mCallId = i3;
            if (i3 == Integer.MAX_VALUE) {
                this.mCallId = 1;
            }
            strValueOf = String.valueOf(i2);
            i = 0;
            if (this.mSessions.get(strValueOf) != null) {
                log("createCallId: collision in active sessions - newId=" + strValueOf);
                i2 = 0;
            }
            if (this.mPendingSessions.get(strValueOf) != null) {
                log("createCallId: collision in pending sessions - newId=" + strValueOf);
            } else {
                i = i2;
            }
        } while (i == 0);
        return strValueOf;
    }

    protected boolean isCallOverWifiSupported() {
        return ServiceCaps.isWfcEnabledByPlatform(this.mCallContext.getSlotId());
    }

    private void updateImsCallState(int i) {
        PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mCallContext.getSlotId());
        if (phoneStateInterface != null) {
            phoneStateInterface.setImsCallState(i);
        }
    }

    private void addPendingSession(ImsCallSessionImpl imsCallSessionImpl) {
        this.mPendingSessions.put(imsCallSessionImpl.getCallId(), imsCallSessionImpl);
        log("pendingSessions=" + this.mPendingSessions.size() + ", session=" + imsCallSessionImpl.getCallId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removePendingSession(ImsCallSessionImpl imsCallSessionImpl) {
        String callId = imsCallSessionImpl.getCallId();
        ImsCallSessionImpl imsCallSessionImpl2 = (ImsCallSessionImpl) this.mPendingSessions.remove(callId);
        if (imsCallSessionImpl2 == null || imsCallSessionImpl2 == imsCallSessionImpl) {
            return;
        }
        log("removePendingSession :: " + imsCallSessionImpl + " is not associated with key(" + callId + ")");
        this.mPendingSessions.put(callId, imsCallSessionImpl2);
        for (Map.Entry entry : this.mPendingSessions.entrySet()) {
            if (entry.getValue() == imsCallSessionImpl2) {
                this.mPendingSessions.remove(entry.getKey());
            }
        }
    }

    private void removePendingSessions() {
        if (this.mPendingSessions.isEmpty()) {
            return;
        }
        for (Map.Entry entry : this.mPendingSessions.entrySet()) {
            if (((ImsCallSessionImpl) entry.getValue()).getState() != 2) {
                this.mPendingSessions.remove(entry.getKey());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallCreate(ImsCallSessionImpl imsCallSessionImpl) {
        SrvccStateTracker srvccStateTracker;
        this.mSessions.put(imsCallSessionImpl.getCallId(), imsCallSessionImpl);
        if (this.mSessions.size() == 1 && (srvccStateTracker = (SrvccStateTracker) this.mCallContext.getSrvccStateTracker()) != null) {
            srvccStateTracker.start();
        }
        logi("onCallCreate :: sessions=" + this.mSessions.size() + ", session=" + imsCallSessionImpl.getCallId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallDestroy(ImsCallSessionImpl imsCallSessionImpl) {
        String callId = imsCallSessionImpl.getCallId();
        if (this.mPendingSessions.containsKey(callId)) {
            removePendingSession(imsCallSessionImpl);
            return;
        }
        ImsCallSessionImpl imsCallSessionImpl2 = (ImsCallSessionImpl) this.mSessions.remove(callId);
        if (imsCallSessionImpl2 != null && imsCallSessionImpl2 != imsCallSessionImpl) {
            log("onCallDestroy :: " + imsCallSessionImpl + " is not associated with key(" + callId + ")");
            this.mSessions.put(callId, imsCallSessionImpl2);
            for (Map.Entry entry : this.mSessions.entrySet()) {
                if (entry.getValue() == imsCallSessionImpl2) {
                    this.mSessions.remove(entry.getKey());
                }
            }
        }
        if (this.mSessions.isEmpty()) {
            updateImsCallState(0);
            ConferenceInfoHelper.destroyAllConferenceInfos();
            ImsGarbageCalls imsGarbageCalls = ImsGarbageCalls.getInstance();
            if (imsGarbageCalls.getCount(this.mCallContext.getSlotId()) >= 3) {
                imsGarbageCalls.removeAll(this.mCallContext.getSlotId());
            }
            SrvccStateTracker srvccStateTracker = (SrvccStateTracker) this.mCallContext.getSrvccStateTracker();
            if (srvccStateTracker != null) {
                srvccStateTracker.stop();
            }
            ImsCallConnectionIds.removeAll(this.mCallContext.getSlotId());
            WifiCallWakeLock wifiCallWakeLock = this.mWifiCallWakeLock;
            if (wifiCallWakeLock != null) {
                wifiCallWakeLock.clearLock();
            }
        }
        logi("onCallDestroy :: sessions=" + this.mSessions.size() + ", session=" + imsCallSessionImpl.getCallId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallPreIncomingReceived(ImsCallSessionImpl imsCallSessionImpl) {
        if (this.mMmTelCallListener == null) {
            rejectAndDestroyCall(imsCallSessionImpl, false);
            return;
        }
        addPendingSession(imsCallSessionImpl);
        logi("onCallPreIncomingReceived :: callId=" + imsCallSessionImpl.getCallId() + ", phoneId=" + getPhoneId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallIncomingReceived(final ImsCallSessionImpl imsCallSessionImpl) {
        PhoneStateInterface phoneStateInterface;
        if (this.mMmTelCallListener == null) {
            rejectAndDestroyCall(imsCallSessionImpl, true);
            return;
        }
        try {
            if (imsCallSessionImpl.getMtcCall().isTerminatedByAutoRejectedCall() && (phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mCallContext.getSlotId())) != null && phoneStateInterface.getCsCallState() != 0) {
                log("Not notify auto rejected call if CS call exists.");
                postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallManager.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            imsCallSessionImpl.close();
                            ImsCallManager.this.onCallDestroy(imsCallSessionImpl);
                        } catch (Throwable th) {
                            ImsCallManager.loge("Exception: " + th.toString(), th);
                        }
                    }
                });
                return;
            }
            logi("onCallIncomingReceived :: callId=" + imsCallSessionImpl.getCallId() + ", phoneId=" + getPhoneId());
            this.mMmTelCallListener.onIncomingCallReceived(imsCallSessionImpl);
        } catch (Throwable th) {
            loge("onCallIncomingReceived :: exception occurred, drop the incoming call" + th.getMessage(), th);
            rejectAndDestroyCall(imsCallSessionImpl, true);
        }
    }

    private void postAndRunTask(Runnable runnable) {
        this.mCallContext.getExecutor().execute(runnable);
    }

    private void rejectAndDestroyCall(final ImsCallSessionImpl imsCallSessionImpl, boolean z) {
        postAndRunTask(new Runnable(this) { // from class: com.android.imsstack.imsservice.mmtel.ImsCallManager.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    imsCallSessionImpl.reject(131);
                } catch (Throwable th) {
                    ImsCallManager.loge("Exception: " + th.toString(), th);
                }
            }
        });
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallManager.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    imsCallSessionImpl.close();
                    ImsCallManager.this.onCallDestroy(imsCallSessionImpl);
                } catch (Throwable th) {
                    ImsCallManager.loge("Exception: " + th.toString(), th);
                }
            }
        });
        if (z) {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallManager.4
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        imsCallSessionImpl.close();
                        ImsCallManager.this.removePendingSession(imsCallSessionImpl);
                    } catch (Throwable th) {
                        ImsCallManager.loge("Exception: " + th.toString(), th);
                    }
                }
            });
        }
    }

    private void destroyAllSessions() {
        if (this.mSessions.isEmpty()) {
            return;
        }
        Iterator it = this.mSessions.entrySet().iterator();
        while (it.hasNext()) {
            onCallDestroy((ImsCallSessionImpl) ((Map.Entry) it.next()).getValue());
        }
    }

    private void terminateAllSessions(int i) {
        if (this.mSessions.isEmpty()) {
            return;
        }
        Iterator it = this.mSessions.entrySet().iterator();
        int i2 = 0;
        while (it.hasNext()) {
            ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) ((Map.Entry) it.next()).getValue();
            imsCallSessionImpl.notifyCallTerminatedByServiceUnavailable();
            try {
                imsCallSessionImpl.close();
                i2++;
            } catch (Throwable th) {
                loge("terminateAllSessions Exception" + th.getMessage(), th);
            }
        }
        log("terminateAllSessions :: closed=" + i2);
    }

    private void terminateAllPendingSessions() {
        if (this.mPendingSessions.isEmpty()) {
            return;
        }
        Iterator it = this.mPendingSessions.entrySet().iterator();
        int i = 0;
        while (it.hasNext()) {
            ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) ((Map.Entry) it.next()).getValue();
            if (imsCallSessionImpl.getState() == 0) {
                try {
                    imsCallSessionImpl.close();
                    i++;
                } catch (Throwable th) {
                    loge("terminateAllPendingSessions exception:" + th.getMessage(), th);
                }
            }
        }
        log("terminateAllPendingSessions :: closed=" + i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getActiveSessionCount() {
        int i = 0;
        if (this.mSessions.size() == 0) {
            return 0;
        }
        Iterator it = this.mSessions.entrySet().iterator();
        while (it.hasNext()) {
            ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) ((Map.Entry) it.next()).getValue();
            if (imsCallSessionImpl != null && imsCallSessionImpl.isInCall()) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str, Throwable th) {
        if (th == null) {
            ImsLog.e("[ISIL] " + str);
        } else {
            ImsLog.e("[ISIL] " + str, th);
        }
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    public class WifiCallWakeLock implements ImsStateStore.Listener {
        private int mCallState;
        protected ImsWakeLock mWakeLock;

        public WifiCallWakeLock(ImsWakeLock imsWakeLock) {
            this.mCallState = 0;
            this.mWakeLock = imsWakeLock;
        }

        public WifiCallWakeLock() {
            this.mCallState = 0;
            this.mWakeLock = null;
            init();
        }

        public void clear() {
            ImsStateStore.getCallState(ImsCallManager.this.mCallContext.getPhoneId()).removeListener(this);
            clearLock();
            this.mWakeLock = null;
        }

        public void clearLock() {
            ImsWakeLock imsWakeLock = this.mWakeLock;
            if (imsWakeLock != null) {
                imsWakeLock.release(this);
            }
        }

        public void init() {
            this.mCallState = 0;
            createLock();
            ImsStateStore.getCallState(ImsCallManager.this.mCallContext.getPhoneId()).addListener(this);
        }

        @Override // com.android.imsstack.internal.enabler.ImsStateStore.Listener
        public void onStateChanged() {
            int connectedCallOnWifi = ImsStateStore.getCallState(ImsCallManager.this.mCallContext.getPhoneId()).getConnectedCallOnWifi();
            if (this.mCallState != connectedCallOnWifi) {
                this.mCallState = connectedCallOnWifi;
                ImsWakeLock imsWakeLock = this.mWakeLock;
                if (imsWakeLock != null) {
                    if (connectedCallOnWifi != 1) {
                        imsWakeLock.release(this);
                    } else {
                        imsWakeLock.acquire(this);
                    }
                }
            }
        }

        private void createLock() {
            if (this.mWakeLock == null) {
                this.mWakeLock = new ImsWakeLock((PowerManager) ImsCallManager.this.mCallContext.getContext().getSystemService(PowerManager.class), WifiCallWakeLock.class.getSimpleName());
            }
        }
    }

    public class ImsCallTracker implements CallTracker {
        protected ImsCallTracker() {
        }

        @Override // com.android.imsstack.enabler.mtc.CallTracker
        public String createCallId() {
            return ImsCallManager.this.createCallId();
        }

        @Override // com.android.imsstack.enabler.mtc.CallTracker
        public int getActiveCalls() {
            return ImsCallManager.this.getActiveSessionCount();
        }

        @Override // com.android.imsstack.enabler.mtc.CallTracker
        public void updateCallState(Object obj, int i, Object obj2) {
            if (obj != null && (obj instanceof ImsCallSessionImpl)) {
                if (i == 1) {
                    ImsCallManager.this.onCallCreate((ImsCallSessionImpl) obj);
                } else if (i == 9) {
                    ImsCallManager.this.onCallDestroy((ImsCallSessionImpl) obj);
                } else {
                    if (i != 10) {
                        return;
                    }
                    ImsCallManager.this.onCallIncomingReceived((ImsCallSessionImpl) obj);
                }
            }
        }
    }

    public class MtcAppCallListenerProxy extends MtcApp.CallListener {
        protected MtcAppCallListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mtc.MtcApp.CallListener
        public void onExternalCallStateChanged(MtcApp mtcApp, ExternalCalls externalCalls) {
            ImsCallManager.this.mMmTelCallListener.onImsExternalCallStateChanged(externalCalls.getImsExternalCallStates());
        }

        @Override // com.android.imsstack.enabler.mtc.MtcApp.CallListener
        public void onPreIncomingCallReceived(MtcApp mtcApp, long j) {
            ImsCallManager.log("onPreIncomingCallReceived");
            MtcCall pendingCall = ImsCallManager.this.mMtcApp.getPendingCall(j);
            if (pendingCall == null) {
                return;
            }
            ImsCallProfile imsCallProfile = new ImsCallProfile();
            String strCreateCallId = ImsCallManager.this.createCallId();
            ImsCallManager imsCallManager = ImsCallManager.this;
            ImsCallManager.this.onCallPreIncomingReceived(imsCallManager.createImsCallSession(imsCallManager.mCallContext, ImsCallManager.this.mCT, pendingCall, strCreateCallId, imsCallProfile, false));
        }
    }

    static {
        ImsSuppInfoUtils.init();
    }
}
