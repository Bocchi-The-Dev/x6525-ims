package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.telephony.TelephonyCallback;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.util.ImsLog;
import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class EmergencyStateAgent implements EmergencyStateInterface {
    private EmergencyModeListener mEmergencyModeListener;
    private Sim.Listener mSimListener;
    private final int mSlotId;
    private final Object mLock = new Object();
    private final Set mListeners = new CopyOnWriteArraySet();
    private final Set mEmergencyModes = new CopyOnWriteArraySet();
    private final Map mEmergencyCallbackModes = new HashMap();

    public EmergencyStateAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        EmergencyModeListener emergencyModeListener = new EmergencyModeListener(MSimUtils.getSubId(this.mSlotId));
        this.mEmergencyModeListener = emergencyModeListener;
        emergencyModeListener.registerCallbacks();
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.core.agents.EmergencyStateAgent.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                EmergencyStateAgent.this.handleSimStateChanged();
            }
        };
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        if (this.mSimListener != null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            if (simInterface != null) {
                simInterface.removeListener(this.mSimListener);
            }
            this.mSimListener = null;
        }
        this.mListeners.clear();
        EmergencyModeListener emergencyModeListener = this.mEmergencyModeListener;
        if (emergencyModeListener != null) {
            emergencyModeListener.unregisterCallbacks();
            this.mEmergencyModeListener.dispose();
            this.mEmergencyModeListener = null;
        }
        this.mEmergencyModes.clear();
        this.mEmergencyCallbackModes.clear();
    }

    @Override // com.android.imsstack.core.agents.EmergencyStateInterface
    public void addListener(EmergencyStateInterface.EmergencyStateListener emergencyStateListener) {
        if (this.mListeners.add(emergencyStateListener)) {
            notifyCurrentStateIfPresent(emergencyStateListener);
        }
    }

    @Override // com.android.imsstack.core.agents.EmergencyStateInterface
    public void removeListener(EmergencyStateInterface.EmergencyStateListener emergencyStateListener) {
        this.mListeners.remove(emergencyStateListener);
    }

    public boolean isInEmergencyMode(int i) {
        return this.mEmergencyModes.contains(Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isInEmergencyCallbackMode(int i) {
        return this.mEmergencyCallbackModes.containsKey(Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyEmergencyModeChanged(int i, boolean z) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((EmergencyStateInterface.EmergencyStateListener) it.next()).onEmergencyModeChanged(i, z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyEmergencyCallbackModeChanged(int i, EmergencyStateInterface.EmergencyCallbackModeState emergencyCallbackModeState, long j) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((EmergencyStateInterface.EmergencyStateListener) it.next()).onEmergencyCallbackModeChanged(i, emergencyCallbackModeState, j);
        }
    }

    private void notifyCurrentStateIfPresent(EmergencyStateInterface.EmergencyStateListener emergencyStateListener) {
        Iterator it = this.mEmergencyModes.iterator();
        while (it.hasNext()) {
            emergencyStateListener.onEmergencyModeChanged(((Integer) it.next()).intValue(), true);
        }
        for (Map.Entry entry : this.mEmergencyCallbackModes.entrySet()) {
            emergencyStateListener.onEmergencyCallbackModeChanged(((Integer) entry.getKey()).intValue(), EmergencyStateInterface.EmergencyCallbackModeState.START, ((Long) entry.getValue()).longValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimStateChanged() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null) {
            return;
        }
        synchronized (this.mLock) {
            try {
                int subId = simInterface.getSubId();
                int subId2 = this.mEmergencyModeListener.getSubId();
                int i = this.mSlotId;
                if (subId == subId2) {
                    ImsLog.w(this, i, "Subscription is not changed; subId=" + subId);
                    return;
                }
                ImsLog.i(this, i, "handleSimStateChanged: subId=" + subId);
                this.mEmergencyModeListener.unregisterCallbacks();
                this.mEmergencyModeListener.dispose();
                EmergencyModeListener emergencyModeListener = new EmergencyModeListener(subId);
                this.mEmergencyModeListener = emergencyModeListener;
                emergencyModeListener.registerCallbacks();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static TelephonyManagerProxy getTelephonyManagerProxy(int i) {
        if (!MSimUtils.isValidSubId(i)) {
            return (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
        }
        return AppContext.getTelephonyManagerProxy(i);
    }

    final class EmergencyModeListener extends Handler {
        private final DomainSelectionEmergencyModeListener mDomainSelectionListener;
        private final EmergencyCallbackModeListener mEmergencyCallbackModeListener;
        private final int mSubId;

        EmergencyModeListener(int i) {
            super(AppContext.getInstance().getMainLooper());
            this.mDomainSelectionListener = new DomainSelectionEmergencyModeListener();
            this.mEmergencyCallbackModeListener = new EmergencyCallbackModeListener();
            this.mSubId = i;
            ImsLog.d(this, EmergencyStateAgent.this.mSlotId, "EmergencyModeListener: subId=" + i);
        }

        public void dispose() {
            removeCallbacksAndMessages(null);
        }

        public int getSubId() {
            return this.mSubId;
        }

        public void registerCallbacks() {
            TelephonyManagerProxy telephonyManagerProxy = EmergencyStateAgent.getTelephonyManagerProxy(getSubId());
            telephonyManagerProxy.registerTelephonyCallback(new Executor() { // from class: com.android.imsstack.core.agents.EmergencyStateAgent$EmergencyModeListener$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Executor
                public final void execute(Runnable runnable) {
                    this.f$0.post(runnable);
                }
            }, this.mDomainSelectionListener);
            telephonyManagerProxy.registerTelephonyCallback(new Executor() { // from class: com.android.imsstack.core.agents.EmergencyStateAgent$EmergencyModeListener$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Executor
                public final void execute(Runnable runnable) {
                    this.f$0.post(runnable);
                }
            }, this.mEmergencyCallbackModeListener);
        }

        public void unregisterCallbacks() {
            TelephonyManagerProxy telephonyManagerProxy = EmergencyStateAgent.getTelephonyManagerProxy(getSubId());
            telephonyManagerProxy.unregisterTelephonyCallback(this.mDomainSelectionListener);
            telephonyManagerProxy.unregisterTelephonyCallback(this.mEmergencyCallbackModeListener);
        }

        final class DomainSelectionEmergencyModeListener extends TelephonyCallback implements TelephonyCallback.DomainSelectionEmergencyModeListener {
            private DomainSelectionEmergencyModeListener() {
            }

            public void onDomainSelectionEmergencyModeEntered(int i, int i2, int i3) {
                if (i2 != EmergencyStateAgent.this.mSlotId) {
                    return;
                }
                boolean zIsInEmergencyMode = EmergencyStateAgent.this.isInEmergencyMode(i);
                EmergencyModeListener emergencyModeListener = EmergencyModeListener.this;
                if (zIsInEmergencyMode) {
                    ImsLog.d(this, EmergencyStateAgent.this.mSlotId, "Same ECM state: type=" + i);
                    return;
                }
                ImsLog.i(this, EmergencyStateAgent.this.mSlotId, "onDomainSelectionEmergencyModeEntered: type=" + i + ", subId=" + i3);
                EmergencyStateAgent.this.mEmergencyModes.add(Integer.valueOf(i));
                EmergencyStateAgent.this.notifyEmergencyModeChanged(i, true);
            }

            public void onDomainSelectionEmergencyModeExited(int i, int i2, int i3) {
                if (i2 != EmergencyStateAgent.this.mSlotId) {
                    return;
                }
                boolean zIsInEmergencyMode = EmergencyStateAgent.this.isInEmergencyMode(i);
                EmergencyModeListener emergencyModeListener = EmergencyModeListener.this;
                if (!zIsInEmergencyMode) {
                    ImsLog.d(this, EmergencyStateAgent.this.mSlotId, "Same ECM state: type=" + i);
                    return;
                }
                ImsLog.i(this, EmergencyStateAgent.this.mSlotId, "onDomainSelectionEmergencyModeExited: type=" + i + ", subId=" + i3);
                EmergencyStateAgent.this.mEmergencyModes.remove(Integer.valueOf(i));
                EmergencyStateAgent.this.notifyEmergencyModeChanged(i, false);
            }
        }

        final class EmergencyCallbackModeListener extends TelephonyCallback implements TelephonyCallback.EmergencyCallbackModeListener {
            private EmergencyCallbackModeListener() {
            }

            public void onCallbackModeStarted(int i, Duration duration, int i2) {
                if (i2 == -1 || i2 == EmergencyModeListener.this.mSubId) {
                    boolean zIsInEmergencyCallbackMode = EmergencyStateAgent.this.isInEmergencyCallbackMode(i);
                    EmergencyModeListener emergencyModeListener = EmergencyModeListener.this;
                    if (zIsInEmergencyCallbackMode) {
                        ImsLog.d(this, EmergencyStateAgent.this.mSlotId, "Same ECBM state: type=" + i);
                        return;
                    }
                    ImsLog.i(this, EmergencyStateAgent.this.mSlotId, "onCallbackModeStarted() type: " + i);
                    long seconds = duration.toSeconds();
                    EmergencyStateAgent.this.mEmergencyCallbackModes.put(Integer.valueOf(i), Long.valueOf(seconds));
                    EmergencyStateAgent.this.notifyEmergencyCallbackModeChanged(i, EmergencyStateInterface.EmergencyCallbackModeState.START, seconds);
                }
            }

            public void onCallbackModeRestarted(int i, Duration duration, int i2) {
                if (i2 == -1 || i2 == EmergencyModeListener.this.mSubId) {
                    ImsLog.i(this, EmergencyStateAgent.this.mSlotId, "onCallbackModeRestarted() type: " + i);
                    EmergencyStateAgent.this.mEmergencyCallbackModes.put(Integer.valueOf(i), Long.valueOf(duration.toSeconds()));
                    EmergencyStateAgent.this.notifyEmergencyCallbackModeChanged(i, EmergencyStateInterface.EmergencyCallbackModeState.START, duration.toSeconds());
                }
            }

            public void onCallbackModeStopped(int i, int i2, int i3) {
                if (i3 == -1 || i3 == EmergencyModeListener.this.mSubId) {
                    ImsLog.i(this, EmergencyStateAgent.this.mSlotId, "onCallbackModeStopped() type: " + i + ",reason: " + i2);
                    EmergencyStateAgent.this.mEmergencyCallbackModes.remove(Integer.valueOf(i));
                    EmergencyStateInterface.EmergencyCallbackModeState emergencyCallbackModeState = EmergencyStateInterface.EmergencyCallbackModeState.STOP;
                    if (i2 == 3 || i2 == 4) {
                        emergencyCallbackModeState = EmergencyStateInterface.EmergencyCallbackModeState.STOP_BY_EMERGENCY;
                    }
                    EmergencyStateAgent.this.notifyEmergencyCallbackModeChanged(i, emergencyCallbackModeState, 0L);
                }
            }
        }
    }
}
