package com.android.imsstack.enabler.aos;

import android.os.Handler;
import android.os.Looper;
import android.telephony.SecurityAlgorithmUpdate;
import android.telephony.TelephonyCallback;
import android.telephony.emergency.EmergencyNumber;
import androidx.emoji2.text.ConcurrencyHelpers$$ExternalSyntheticLambda0;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.util.ImsLog;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AosTelephonyCallbackTracker {
    protected AllowedNetworkTypesListener mAllowedNetworkTypesListener;
    protected CallStateListener mCallStateListener;
    protected EmergencyCallListener mEmergencyCallListener;
    private Handler mHandler;
    protected SecurityAlgorithmsListener mSecurityAlgorithmsListener;
    private Sim.Listener mSimListener;
    private final int mSlotId;
    private final Object mLock = new Object();
    private int mSubId = -1;
    private boolean mNullIntegrityAlgorithm = false;
    private int mCallState = 0;
    private long mNetworkTypesBitMask = 0;

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isAllowedNetworkTypesChangedByUser(int i) {
        return i == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isConnectionEventForNas(int i) {
        return i == 4 || i == 10;
    }

    private boolean isNullIntegrityAlgorithm(int i) {
        return i == 41 || i == 55;
    }

    AosTelephonyCallbackTracker(int i) {
        this.mSlotId = i;
    }

    public void init() {
        this.mHandler = new Handler(Looper.myLooper());
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.enabler.aos.AosTelephonyCallbackTracker.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                AosTelephonyCallbackTracker.this.handleSimStateChanged();
            }
        };
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
        int subId = MSimUtils.getSubId(this.mSlotId);
        this.mSubId = subId;
        if (subId != -1) {
            registerForEmergencyCall();
            registerForAllowedNetworkTypes();
        }
    }

    public void cleanup() {
        if (this.mSimListener != null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            if (simInterface != null) {
                simInterface.removeListener(this.mSimListener);
            }
            this.mSimListener = null;
        }
        unregisterTelephonyCallbacks();
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.mHandler = null;
        }
        this.mNullIntegrityAlgorithm = false;
        this.mCallState = 0;
        this.mNetworkTypesBitMask = 0L;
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
                ImsLog.i(this, this.mSlotId, "handleSimStateChanged: subId=" + subId);
                if (this.mSubId != subId && subId != -1) {
                    this.mSubId = subId;
                    registerForEmergencyCall();
                    if (this.mSecurityAlgorithmsListener != null) {
                        unregisterForSecurityAlgorithms();
                        registerForSecurityAlgorithms();
                    }
                    if (this.mAllowedNetworkTypesListener != null) {
                        unregisterForAllowedNetworkTypes();
                        registerForAllowedNetworkTypes();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleIdleCallState() {
        unregisterForCallState();
        unregisterForSecurityAlgorithms();
        IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(this.mSlotId);
        if (aosInfo != null) {
            aosInfo.notifyNasSecurityAlgorithmChanged(false);
            this.mNullIntegrityAlgorithm = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOutgoingEmergencyCall() {
        if (isNasSecurityAlgorithmNotificationRequired() && MSimUtils.isValidSubId(this.mSubId)) {
            registerForCallState();
            registerForSecurityAlgorithms();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSecurityAlgorithmsChanged(int i) {
        boolean zIsNullIntegrityAlgorithm;
        IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(this.mSlotId);
        if (aosInfo == null || this.mNullIntegrityAlgorithm == (zIsNullIntegrityAlgorithm = isNullIntegrityAlgorithm(i))) {
            return;
        }
        aosInfo.notifyNasSecurityAlgorithmChanged(zIsNullIntegrityAlgorithm);
        this.mNullIntegrityAlgorithm = zIsNullIntegrityAlgorithm;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAllowedNetworkTypesChanged(long j) {
        IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(this.mSlotId);
        if (aosInfo == null || this.mNetworkTypesBitMask == j) {
            return;
        }
        aosInfo.notifyAllowedNetworkTypesChanged(j);
        this.mNetworkTypesBitMask = j;
    }

    private boolean isNasSecurityAlgorithmNotificationRequired() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        return carrierConfig != null && carrierConfig.getBoolean("imsemergency.support_ereg_when_eattach_with_valid_sim_bool");
    }

    protected void registerForCallState() {
        if (this.mCallStateListener == null) {
            CallStateListener callStateListener = new CallStateListener();
            this.mCallStateListener = callStateListener;
            callStateListener.register();
        }
    }

    private void unregisterForCallState() {
        CallStateListener callStateListener = this.mCallStateListener;
        if (callStateListener != null) {
            callStateListener.unregister();
            this.mCallStateListener = null;
        }
    }

    protected void registerForEmergencyCall() {
        if (this.mEmergencyCallListener == null) {
            EmergencyCallListener emergencyCallListener = new EmergencyCallListener();
            this.mEmergencyCallListener = emergencyCallListener;
            emergencyCallListener.register();
        }
    }

    private void unregisterForEmergencyCall() {
        EmergencyCallListener emergencyCallListener = this.mEmergencyCallListener;
        if (emergencyCallListener != null) {
            emergencyCallListener.unregister();
            this.mEmergencyCallListener = null;
        }
    }

    protected void registerForSecurityAlgorithms() {
        if (this.mSecurityAlgorithmsListener == null) {
            SecurityAlgorithmsListener securityAlgorithmsListener = new SecurityAlgorithmsListener(this.mSubId);
            this.mSecurityAlgorithmsListener = securityAlgorithmsListener;
            securityAlgorithmsListener.register();
        }
    }

    private void unregisterForSecurityAlgorithms() {
        SecurityAlgorithmsListener securityAlgorithmsListener = this.mSecurityAlgorithmsListener;
        if (securityAlgorithmsListener != null) {
            securityAlgorithmsListener.unregister();
            this.mSecurityAlgorithmsListener = null;
        }
    }

    protected void createDummyForAllowedNetworkTypes() {
        this.mAllowedNetworkTypesListener = new AllowedNetworkTypesListener(this.mSubId);
    }

    protected void registerForAllowedNetworkTypes() {
        if (this.mAllowedNetworkTypesListener == null) {
            AllowedNetworkTypesListener allowedNetworkTypesListener = new AllowedNetworkTypesListener(this.mSubId);
            this.mAllowedNetworkTypesListener = allowedNetworkTypesListener;
            allowedNetworkTypesListener.register();
        }
    }

    private void unregisterForAllowedNetworkTypes() {
        AllowedNetworkTypesListener allowedNetworkTypesListener = this.mAllowedNetworkTypesListener;
        if (allowedNetworkTypesListener != null) {
            allowedNetworkTypesListener.unregister();
            this.mAllowedNetworkTypesListener = null;
        }
    }

    private void unregisterTelephonyCallbacks() {
        unregisterForCallState();
        unregisterForEmergencyCall();
        unregisterForSecurityAlgorithms();
        unregisterForAllowedNetworkTypes();
    }

    protected CarrierConfig getCarrierConfig(int i) {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        if (configInterface != null) {
            return configInterface.getCarrierConfig();
        }
        return null;
    }

    final class CallStateListener extends TelephonyCallback implements TelephonyCallback.CallStateListener {
        private CallStateListener() {
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
            Handler handler = AosTelephonyCallbackTracker.this.mHandler;
            Objects.requireNonNull(handler);
            telephonyManagerProxy.registerTelephonyCallback(new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        public void unregister() {
            ((TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class)).unregisterTelephonyCallback(this);
        }

        @Override // android.telephony.TelephonyCallback.CallStateListener
        public void onCallStateChanged(int i) {
            ImsLog.i(this, AosTelephonyCallbackTracker.this.mSlotId, "onCallStateChanged: " + TelephonyInterface.callStateToString(AosTelephonyCallbackTracker.this.mCallState) + " -> " + TelephonyInterface.callStateToString(i));
            if (AosTelephonyCallbackTracker.this.mCallState == i) {
                return;
            }
            AosTelephonyCallbackTracker.this.mCallState = i;
            if (i == 0) {
                AosTelephonyCallbackTracker.this.handleIdleCallState();
            }
        }
    }

    class EmergencyCallListener extends TelephonyCallback implements TelephonyCallback.OutgoingEmergencyCallListener {
        private EmergencyCallListener() {
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
            Handler handler = AosTelephonyCallbackTracker.this.mHandler;
            Objects.requireNonNull(handler);
            telephonyManagerProxy.registerTelephonyCallback(new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        public void unregister() {
            ((TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class)).unregisterTelephonyCallback(this);
        }

        public void onOutgoingEmergencyCall(EmergencyNumber emergencyNumber, int i) {
            ImsLog.d(this, AosTelephonyCallbackTracker.this.mSlotId, "onOutgoingEmergencyCall: subId=" + i);
            if (i == -1 || AosTelephonyCallbackTracker.this.mSlotId != MSimUtils.getSlotId(i) || AosTelephonyCallbackTracker.this.mSubId == -1) {
                return;
            }
            AosTelephonyCallbackTracker.this.handleOutgoingEmergencyCall();
        }
    }

    final class SecurityAlgorithmsListener extends TelephonyCallback implements TelephonyCallback.SecurityAlgorithmsListener {
        private final int mSubId;

        SecurityAlgorithmsListener(int i) {
            this.mSubId = i;
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(this.mSubId);
            Handler handler = AosTelephonyCallbackTracker.this.mHandler;
            Objects.requireNonNull(handler);
            telephonyManagerProxy.registerTelephonyCallback(new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        public void unregister() {
            AppContext.getTelephonyManagerProxy(this.mSubId).unregisterTelephonyCallback(this);
        }

        public void onSecurityAlgorithmsChanged(SecurityAlgorithmUpdate securityAlgorithmUpdate) {
            ImsLog.i(this, AosTelephonyCallbackTracker.this.mSlotId, "onSecurityAlgorithmsChanged: sa=" + securityAlgorithmUpdate);
            if (AosTelephonyCallbackTracker.this.isConnectionEventForNas(securityAlgorithmUpdate.getConnectionEvent())) {
                AosTelephonyCallbackTracker.this.handleSecurityAlgorithmsChanged(securityAlgorithmUpdate.getIntegrity());
            }
        }
    }

    final class AllowedNetworkTypesListener extends TelephonyCallback implements TelephonyCallback.AllowedNetworkTypesListener {
        private final int mSubId;

        AllowedNetworkTypesListener(int i) {
            this.mSubId = i;
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(this.mSubId);
            Handler handler = AosTelephonyCallbackTracker.this.mHandler;
            Objects.requireNonNull(handler);
            telephonyManagerProxy.registerTelephonyCallback(new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        public void unregister() {
            AppContext.getTelephonyManagerProxy(this.mSubId).unregisterTelephonyCallback(this);
        }

        public void onAllowedNetworkTypesChanged(int i, long j) {
            ImsLog.i(this, AosTelephonyCallbackTracker.this.mSlotId, "onAllowedNetworkTypesChanged: reason=" + i + " , network=" + j);
            if (AosTelephonyCallbackTracker.this.isAllowedNetworkTypesChangedByUser(i)) {
                AosTelephonyCallbackTracker.this.handleAllowedNetworkTypesChanged(j);
            }
        }
    }
}
