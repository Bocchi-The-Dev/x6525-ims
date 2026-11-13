package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.telephony.BarringInfo;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.PreciseCallState;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import android.telephony.TelephonyCallback;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.internal.PhoneStateEvents;
import com.android.imsstack.core.agents.internal.PhoneStateNotifier;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class PhoneStateAgent implements PhoneStateInterface, PhoneStateNotifier.EventObserver {
    private BarringInfo mBarringInfo;
    private PhoneStateListener mPhoneStateListener;
    private ServiceState mServiceState;
    private Sim.Listener mSimListener;
    private final int mSlotId;
    private final Object mLock = new Object();
    private final Set mPhoneStateNotifiers = new CopyOnWriteArraySet();
    private final PhoneStateEvents mEvents = new PhoneStateEvents();
    private int mCallState = 0;
    private int mCsCallState = 0;
    private final AtomicInteger mImsCallState = new AtomicInteger(0);
    private int mCellularDataNetworkType = 0;
    private int mCsNetworkRegistrationState = 0;

    public PhoneStateAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        PhoneStateListener phoneStateListener = new PhoneStateListener(MSimUtils.getSubId(this.mSlotId));
        this.mPhoneStateListener = phoneStateListener;
        phoneStateListener.registerCallbacks(this.mEvents.getEvents());
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.core.agents.PhoneStateAgent.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                PhoneStateAgent.this.handleSimStateChanged();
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
        this.mPhoneStateNotifiers.clear();
        PhoneStateListener phoneStateListener = this.mPhoneStateListener;
        if (phoneStateListener != null) {
            phoneStateListener.unregisterCallbacks();
            this.mPhoneStateListener.dispose();
            this.mPhoneStateListener = null;
        }
        this.mServiceState = null;
        this.mBarringInfo = null;
        this.mCsCallState = 0;
        this.mImsCallState.set(0);
        this.mCellularDataNetworkType = 0;
        this.mCsNetworkRegistrationState = 0;
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public IPhoneStateNotifier createNotifier(ImsPhoneStateListener imsPhoneStateListener, Looper looper) {
        PhoneStateNotifier phoneStateNotifier = new PhoneStateNotifier(looper, this);
        phoneStateNotifier.setListener(imsPhoneStateListener);
        return phoneStateNotifier;
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public void addNotifier(IPhoneStateNotifier iPhoneStateNotifier) {
        if (!this.mPhoneStateNotifiers.add((PhoneStateNotifier) iPhoneStateNotifier) || iPhoneStateNotifier == null || iPhoneStateNotifier.getEvents() == 0) {
            return;
        }
        updatePhoneStateEvents(iPhoneStateNotifier, iPhoneStateNotifier.getEvents(), iPhoneStateNotifier.getEvents());
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public void removeNotifier(IPhoneStateNotifier iPhoneStateNotifier) {
        if (!this.mPhoneStateNotifiers.remove((PhoneStateNotifier) iPhoneStateNotifier) || iPhoneStateNotifier == null || iPhoneStateNotifier.getEvents() == 0) {
            return;
        }
        updatePhoneStateEvents(iPhoneStateNotifier, 0, 0);
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public int getCsNetworkRegistrationState() {
        return this.mCsNetworkRegistrationState;
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public int getCsCallState() {
        return this.mCsCallState;
    }

    @Override // com.android.imsstack.core.agents.PhoneStateInterface
    public void setImsCallState(int i) {
        if (this.mImsCallState.get() != i) {
            ImsLog.i(this, this.mSlotId, "IMS call state: " + TelephonyInterface.callStateToString(this.mImsCallState.get()) + " -> " + TelephonyInterface.callStateToString(i));
            this.mImsCallState.set(i);
            if (i != 0) {
                updateCsCallState(0);
            }
        }
    }

    @Override // com.android.imsstack.core.agents.internal.PhoneStateNotifier.EventObserver
    public void onPhoneStateEventChanged(IPhoneStateNotifier iPhoneStateNotifier, int i, int i2) {
        if (this.mPhoneStateNotifiers.contains((PhoneStateNotifier) iPhoneStateNotifier)) {
            updatePhoneStateEvents(iPhoneStateNotifier, i, i2);
        }
    }

    public PhoneStateEvents getPhoneStateEvents() {
        return this.mEvents;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCsCallState(int i) {
        if (this.mImsCallState.get() != 0) {
            if (this.mCsCallState == 0) {
                return;
            } else {
                i = 0;
            }
        }
        if ((i == 0 || MSimUtils.isValidSubId(this.mPhoneStateListener.getSubId()) || AgentUtils.isAllSimAbsent()) && this.mCsCallState != i) {
            ImsLog.i(this, this.mSlotId, "CS call state: " + TelephonyInterface.callStateToString(this.mCsCallState) + " -> " + TelephonyInterface.callStateToString(i));
            this.mCsCallState = i;
            ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
            if (system != null) {
                system.notifyEvent(2, this.mCsCallState, 0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCallState(int i) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyCallState(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCellInfo(List list) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyCellInfo(list);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyPreciseCallState(PreciseCallState preciseCallState) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyPreciseCallState(preciseCallState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyServiceState(ServiceState serviceState) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyServiceState(serviceState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySignalStrengths(SignalStrength signalStrength) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifySignalStrengths(signalStrength);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySrvccState(int i) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifySrvccState(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyPreciseDataConnectionState(PreciseDataConnectionState preciseDataConnectionState) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyPreciseDataConnectionState(preciseDataConnectionState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyBarringInfo(BarringInfo barringInfo) {
        Iterator it = this.mPhoneStateNotifiers.iterator();
        while (it.hasNext()) {
            ((PhoneStateNotifier) it.next()).notifyBarringInfo(barringInfo);
        }
    }

    private void notifyCurrentStateIfPresent(IPhoneStateNotifier iPhoneStateNotifier, int i) {
        BarringInfo barringInfo;
        ServiceState serviceState;
        if (PhoneStateEvents.isEventSet(i, 1) && (serviceState = this.mServiceState) != null) {
            ((PhoneStateNotifier) iPhoneStateNotifier).notifyServiceState(serviceState);
        }
        if (PhoneStateEvents.isEventSet(i, 2)) {
            ((PhoneStateNotifier) iPhoneStateNotifier).notifyCallState(this.mCallState);
        }
        if (!PhoneStateEvents.isEventSet(i, 128) || (barringInfo = this.mBarringInfo) == null) {
            return;
        }
        ((PhoneStateNotifier) iPhoneStateNotifier).notifyBarringInfo(barringInfo);
    }

    private void listenForPhoneStateEventChanged() {
        synchronized (this.mLock) {
            try {
                if (this.mPhoneStateListener != null) {
                    ImsLog.i(this, this.mSlotId, "listenForPhoneStateEventChanged: subId=" + this.mPhoneStateListener.getSubId());
                    this.mPhoneStateListener.registerCallbacks(this.mEvents.getEvents());
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimStateChanged() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null || !simInterface.isSimLoadCompleted()) {
            return;
        }
        synchronized (this.mLock) {
            try {
                int subId = simInterface.getSubId();
                int subId2 = this.mPhoneStateListener.getSubId();
                int i = this.mSlotId;
                if (subId == subId2) {
                    ImsLog.w(this, i, "Subscription is not changed; subId=" + subId);
                    return;
                }
                ImsLog.i(this, i, "handleSimStateChanged: subId=" + subId);
                this.mPhoneStateListener.unregisterCallbacks();
                this.mPhoneStateListener.dispose();
                PhoneStateListener phoneStateListener = new PhoneStateListener(subId);
                this.mPhoneStateListener = phoneStateListener;
                phoneStateListener.registerCallbacks(this.mEvents.getEvents());
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void updatePhoneStateEvents(IPhoneStateNotifier iPhoneStateNotifier, int i, int i2) {
        if (this.mEvents.updateEvents(i, iPhoneStateNotifier)) {
            listenForPhoneStateEventChanged();
        } else if (i2 > 0) {
            notifyCurrentStateIfPresent(iPhoneStateNotifier, i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static TelephonyManagerProxy getTelephonyManagerProxy(int i) {
        if (!MSimUtils.isValidSubId(i)) {
            return (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
        }
        return AppContext.getTelephonyManagerProxy(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getDataAccessNetworkTechnology(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getAccessNetworkTechnology();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getVoiceAccessNetworkTechnology(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getAccessNetworkTechnology();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getDataRegistrationState(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getNetworkRegistrationState();
        }
        return 0;
    }

    final class PhoneStateListener extends Handler {
        private final SparseArray mRegisteredTelephonyCallbacks;
        private final int mSubId;
        private final SparseArray mTelephonyCallbacks;

        PhoneStateListener(int i) {
            super(AppContext.getInstance().getMainLooper());
            SparseArray sparseArray = new SparseArray(8);
            this.mTelephonyCallbacks = sparseArray;
            this.mRegisteredTelephonyCallbacks = new SparseArray(8);
            this.mSubId = i;
            ImsLog.i(this, PhoneStateAgent.this.mSlotId, "PhoneStateListener: subId=" + i);
            sparseArray.put(1, new ServiceStateListener());
            sparseArray.put(2, new CallStateListener());
            sparseArray.put(4, new PreciseCallStateListener());
            sparseArray.put(8, new SrvccStateListener());
            sparseArray.put(16, new CellInfoListener());
            sparseArray.put(32, new SignalStrengthsListener());
            sparseArray.put(64, new PreciseDataConnectionStateListener());
            sparseArray.put(128, new BarringInfoListener());
        }

        public void dispose() {
            removeCallbacksAndMessages(null);
            this.mTelephonyCallbacks.clear();
            this.mRegisteredTelephonyCallbacks.clear();
            PhoneStateAgent.this.mServiceState = null;
            PhoneStateAgent.this.mBarringInfo = null;
            PhoneStateAgent.this.mCallState = 0;
            PhoneStateAgent.this.mCellularDataNetworkType = 0;
            PhoneStateAgent.this.mCsNetworkRegistrationState = 0;
        }

        public int getSubId() {
            return this.mSubId;
        }

        public void registerCallbacks(int i) {
            TelephonyManagerProxy telephonyManagerProxy = PhoneStateAgent.getTelephonyManagerProxy(getSubId());
            for (int i2 = 0; i2 < this.mTelephonyCallbacks.size(); i2++) {
                int iKeyAt = this.mTelephonyCallbacks.keyAt(i2);
                TelephonyCallback telephonyCallback = (TelephonyCallback) this.mRegisteredTelephonyCallbacks.get(iKeyAt);
                if (telephonyCallback != null) {
                    telephonyManagerProxy.unregisterTelephonyCallback(telephonyCallback);
                    this.mRegisteredTelephonyCallbacks.remove(iKeyAt);
                }
                if (PhoneStateEvents.isEventSet(i, iKeyAt)) {
                    TelephonyCallback telephonyCallback2 = (TelephonyCallback) this.mTelephonyCallbacks.valueAt(i2);
                    this.mRegisteredTelephonyCallbacks.put(iKeyAt, telephonyCallback2);
                    telephonyManagerProxy.registerTelephonyCallback(new Executor() { // from class: com.android.imsstack.core.agents.PhoneStateAgent$PhoneStateListener$$ExternalSyntheticLambda0
                        @Override // java.util.concurrent.Executor
                        public final void execute(Runnable runnable) {
                            this.f$0.post(runnable);
                        }
                    }, telephonyCallback2);
                }
            }
        }

        public void unregisterCallbacks() {
            TelephonyManagerProxy telephonyManagerProxy = PhoneStateAgent.getTelephonyManagerProxy(getSubId());
            int i = 0;
            while (true) {
                int size = this.mRegisteredTelephonyCallbacks.size();
                SparseArray sparseArray = this.mRegisteredTelephonyCallbacks;
                if (i < size) {
                    TelephonyCallback telephonyCallback = (TelephonyCallback) sparseArray.valueAt(i);
                    if (telephonyCallback != null) {
                        telephonyManagerProxy.unregisterTelephonyCallback(telephonyCallback);
                    }
                    i++;
                } else {
                    sparseArray.clear();
                    return;
                }
            }
        }

        final class CallStateListener extends TelephonyCallback implements TelephonyCallback.CallStateListener {
            private CallStateListener() {
            }

            @Override // android.telephony.TelephonyCallback.CallStateListener
            public void onCallStateChanged(int i) {
                ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onCallStateChanged: " + TelephonyInterface.callStateToString(PhoneStateAgent.this.mCallState) + " -> " + TelephonyInterface.callStateToString(i));
                if (PhoneStateAgent.this.mCallState != i && i == 0) {
                    PhoneStateAgent.this.setImsCallState(i);
                }
                PhoneStateAgent.this.updateCsCallState(i);
                PhoneStateAgent.this.mCallState = i;
                PhoneStateAgent.this.notifyCallState(i);
            }
        }

        final class CellInfoListener extends TelephonyCallback implements TelephonyCallback.CellInfoListener {
            private CellInfoListener() {
            }

            @Override // android.telephony.TelephonyCallback.CellInfoListener
            public void onCellInfoChanged(List list) {
                if (ImsLog.isDebuggable()) {
                    ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onCellInfoChanged");
                }
                PhoneStateAgent.this.notifyCellInfo(list);
            }
        }

        final class PreciseCallStateListener extends TelephonyCallback implements TelephonyCallback.PreciseCallStateListener {
            private PreciseCallStateListener() {
            }

            public void onPreciseCallStateChanged(PreciseCallState preciseCallState) {
                if (ImsLog.isDebuggable()) {
                    ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onPreciseCallStateChanged: cs=" + preciseCallState);
                }
                PhoneStateAgent.this.notifyPreciseCallState(preciseCallState);
            }
        }

        final class ServiceStateListener extends TelephonyCallback implements TelephonyCallback.ServiceStateListener {
            private ServiceStateListener() {
            }

            @Override // android.telephony.TelephonyCallback.ServiceStateListener
            public void onServiceStateChanged(ServiceState serviceState) {
                int i = PhoneStateAgent.this.mSlotId;
                StringBuilder sb = new StringBuilder("onServiceStateChanged: ss=");
                sb.append(serviceState);
                sb.append(", changed(operator|roaming|data_rat|data_reg|voice_rat|voice_reg)=");
                PhoneStateListener phoneStateListener = PhoneStateListener.this;
                sb.append(Integer.toHexString(phoneStateListener.getChangedStates(PhoneStateAgent.this.mServiceState, serviceState)));
                ImsLog.i(this, i, sb.toString());
                PhoneStateAgent.this.mServiceState = serviceState;
                PhoneStateListener.this.updateCellularDataNetworkType(serviceState);
                PhoneStateListener.this.updateCsNetworkRegistrationState(serviceState);
                PhoneStateAgent.this.notifyServiceState(serviceState);
            }
        }

        final class SignalStrengthsListener extends TelephonyCallback implements TelephonyCallback.SignalStrengthsListener {
            private SignalStrengthsListener() {
            }

            @Override // android.telephony.TelephonyCallback.SignalStrengthsListener
            public void onSignalStrengthsChanged(SignalStrength signalStrength) {
                if (ImsLog.isDebuggable()) {
                    ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onSignalStrengthsChanged: ss=" + signalStrength);
                }
                PhoneStateAgent.this.notifySignalStrengths(signalStrength);
            }
        }

        public final class SrvccStateListener extends TelephonyCallback implements TelephonyCallback.SrvccStateListener {
            public SrvccStateListener() {
            }

            public void onSrvccStateChanged(int i) {
                ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onSrvccStateChanged: state=" + i);
                PhoneStateAgent.this.notifySrvccState(i);
            }
        }

        final class PreciseDataConnectionStateListener extends TelephonyCallback implements TelephonyCallback.PreciseDataConnectionStateListener {
            private PreciseDataConnectionStateListener() {
            }

            @Override // android.telephony.TelephonyCallback.PreciseDataConnectionStateListener
            public void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
                if (ImsLog.isDebuggable()) {
                    ImsLog.i(this, PhoneStateAgent.this.mSlotId, "onPreciseDataConnectionStateChanged: dcs=" + preciseDataConnectionState);
                }
                PhoneStateAgent.this.notifyPreciseDataConnectionState(preciseDataConnectionState);
            }
        }

        final class BarringInfoListener extends TelephonyCallback implements TelephonyCallback.BarringInfoListener {
            private BarringInfoListener() {
            }

            @Override // android.telephony.TelephonyCallback.BarringInfoListener
            public void onBarringInfoChanged(BarringInfo barringInfo) {
                PhoneStateAgent.this.mBarringInfo = barringInfo;
                PhoneStateAgent.this.notifyBarringInfo(barringInfo);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getChangedStates(ServiceState serviceState, ServiceState serviceState2) {
            if (serviceState == null) {
                return 1118481;
            }
            int i = serviceState.getState() != serviceState2.getState() ? 1 : 0;
            if (PhoneStateAgent.getVoiceAccessNetworkTechnology(serviceState) != PhoneStateAgent.getVoiceAccessNetworkTechnology(serviceState2)) {
                i |= 16;
            }
            if (PhoneStateAgent.getDataRegistrationState(serviceState) != PhoneStateAgent.getDataRegistrationState(serviceState2)) {
                i |= 256;
            }
            if (PhoneStateAgent.getDataAccessNetworkTechnology(serviceState) != PhoneStateAgent.getDataAccessNetworkTechnology(serviceState2)) {
                i |= 4096;
            }
            if (serviceState.getRoaming() != serviceState2.getRoaming()) {
                i |= 65536;
            }
            return !Objects.equals(serviceState.getOperatorNumeric(), serviceState2.getOperatorNumeric()) ? i | 1048576 : i;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateCellularDataNetworkType(ServiceState serviceState) {
            NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
            PhoneStateAgent.this.mCellularDataNetworkType = networkRegistrationInfo != null ? networkRegistrationInfo.getAccessNetworkTechnology() : 0;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateCsNetworkRegistrationState(ServiceState serviceState) {
            NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
            PhoneStateAgent.this.mCsNetworkRegistrationState = networkRegistrationInfo != null ? networkRegistrationInfo.getNetworkRegistrationState() : 0;
        }
    }
}
