package com.android.imsstack.enabler.ssc;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.TelephonyCallback;
import android.telephony.ims.feature.CapabilityChangeRequest;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.TimerInterface;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.aos.IAosRegistration;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.imsservice.mmtel.ut.UtFactory;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.util.ImsLog;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public class SscServiceState {
    protected static final int EVENT_AIRPLANE_MODE_CHANGED = 2000;
    protected static final int EVENT_CROSS_SIM_DATA_STATE_CHANGED = 2004;
    protected static final int EVENT_DATA_NETWORK_TYPE_CHANGED = 2002;
    protected static final int EVENT_DATA_ROAMING_STATE_CHANGED = 2003;
    protected static final int EVENT_DATA_SERVICE_STATE_CHANGED = 2001;
    protected static final int EVENT_UT_CAPABILITY_CHANGED = 1000;
    final SscCarrierConfigListener mCarrierConfigListener;
    final SscServiceStateHandler mHandler;
    final IDcNetWatcher.Listener mNetWatcherListener;
    final SscSimStateListener mSimStateListener;
    private final int mSlotId;
    final SscTimerListener mTimerListener;
    SscWifiListener mWifiListener;
    private int mSubId = -1;
    SscRegiStateListener mRegiStateListener = null;
    SscMobileDataStateListener mMobileDataStateListener = null;
    SscCrossSimDataStateListener mCrossSimDataStateListener = null;
    private boolean mIsInitialized = false;
    boolean mIsUtFeatureEnabled = true;
    boolean mIsCrossSimFeatureEnabled = false;
    boolean mUtAvailability = false;
    private long mUtBlockTimerId = -1;
    int mUtBlockReason = 0;

    SscServiceState(int i, Looper looper) {
        this.mSlotId = i;
        this.mHandler = new SscServiceStateHandler(looper);
        this.mSimStateListener = new SscSimStateListener();
        this.mCarrierConfigListener = new SscCarrierConfigListener();
        this.mTimerListener = new SscTimerListener();
        this.mNetWatcherListener = new NetWatcherListener();
    }

    protected void init() {
        ImsLog.d(this.mSlotId, "");
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            dcNetWatcher.addListener(this.mNetWatcherListener);
        }
        SimInterface simInterface = getSimInterface();
        if (simInterface != null) {
            this.mSubId = simInterface.getSubId();
            simInterface.addListener(this.mSimStateListener);
        }
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.addListener(this.mCarrierConfigListener);
        }
        registerWifiConnectionStateChangedEvent();
        registerImsRegistrationStateListener();
        registerMobileDataStateListener(this.mSubId);
        registerCrossSimDataStateListener();
        this.mIsInitialized = true;
        handleUtFeatureCapabilityChanged();
    }

    protected void deInit() {
        ImsLog.d(this.mSlotId, "");
        if (this.mHandler.hasMessagesOrCallbacks()) {
            ImsLog.w(this.mSlotId, "removeMessages");
            this.mHandler.removeCallbacksAndMessages(null);
        }
        resetAllUtStatus();
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            dcNetWatcher.removeListener(this.mNetWatcherListener);
        }
        SimInterface simInterface = getSimInterface();
        if (simInterface != null) {
            simInterface.removeListener(this.mSimStateListener);
        }
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.removeListener(this.mCarrierConfigListener);
        }
        unregisterWifiConnectionStateChangedEvent();
        unregisterImsRegistrationStateListener();
        unregisterMobileDataStateListener(this.mSubId);
        unregisterCrossSimDataStateListener();
        this.mIsInitialized = false;
        notifyUtFeatureCapabilityChanged();
    }

    protected boolean isUtAvailable() {
        ImsLog.i(this.mSlotId, "isUtAvailable : " + this.mUtAvailability);
        return this.mUtAvailability;
    }

    protected void changeCapabilities(List list, List list2) {
        boolean zAnyMatch = list.stream().anyMatch(new Predicate() { // from class: com.android.imsstack.enabler.ssc.SscServiceState$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SscServiceState.m522$r8$lambda$9Kn8e7qkDs5dkaRLALNQyK33SA((CapabilityChangeRequest.CapabilityPair) obj);
            }
        });
        boolean zAnyMatch2 = list2.stream().anyMatch(new Predicate() { // from class: com.android.imsstack.enabler.ssc.SscServiceState$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SscServiceState.m523$r8$lambda$dk8_sJsdrpE9MG593O3gl_kl0((CapabilityChangeRequest.CapabilityPair) obj);
            }
        });
        if (zAnyMatch) {
            ImsLog.d(this.mSlotId, "Ut enabled");
            this.mIsUtFeatureEnabled = true;
        } else if (zAnyMatch2) {
            ImsLog.d(this.mSlotId, "Ut Disabled");
            this.mIsUtFeatureEnabled = false;
        }
        boolean zAnyMatch3 = list.stream().anyMatch(new Predicate() { // from class: com.android.imsstack.enabler.ssc.SscServiceState$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SscServiceState.$r8$lambda$S1xU2JYoeJdHQoRg4XW5fz5IYls((CapabilityChangeRequest.CapabilityPair) obj);
            }
        });
        boolean zAnyMatch4 = list2.stream().anyMatch(new Predicate() { // from class: com.android.imsstack.enabler.ssc.SscServiceState$$ExternalSyntheticLambda3
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SscServiceState.$r8$lambda$Pspy3ztBKCnISuOObaCD4eklZm8((CapabilityChangeRequest.CapabilityPair) obj);
            }
        });
        if (zAnyMatch3) {
            ImsLog.d(this.mSlotId, "CrossSim enabled");
            this.mIsCrossSimFeatureEnabled = true;
        } else if (zAnyMatch4) {
            ImsLog.d(this.mSlotId, "CrossSim disabled");
            this.mIsCrossSimFeatureEnabled = false;
        }
        handleUtFeatureCapabilityChanged();
    }

    /* JADX INFO: renamed from: $r8$lambda$9Kn8e7qkDs5dkaRLALNQyK33S-A, reason: not valid java name */
    public static /* synthetic */ boolean m522$r8$lambda$9Kn8e7qkDs5dkaRLALNQyK33SA(CapabilityChangeRequest.CapabilityPair capabilityPair) {
        return capabilityPair.getCapability() == 4;
    }

    /* JADX INFO: renamed from: $r8$lambda$dk8_sJsdrpE9MG59-3-O3gl_kl0, reason: not valid java name */
    public static /* synthetic */ boolean m523$r8$lambda$dk8_sJsdrpE9MG593O3gl_kl0(CapabilityChangeRequest.CapabilityPair capabilityPair) {
        return capabilityPair.getCapability() == 4;
    }

    public static /* synthetic */ boolean $r8$lambda$S1xU2JYoeJdHQoRg4XW5fz5IYls(CapabilityChangeRequest.CapabilityPair capabilityPair) {
        return capabilityPair.getCapability() == 1 && capabilityPair.getRadioTech() == 2;
    }

    public static /* synthetic */ boolean $r8$lambda$Pspy3ztBKCnISuOObaCD4eklZm8(CapabilityChangeRequest.CapabilityPair capabilityPair) {
        return capabilityPair.getCapability() == 1 && capabilityPair.getRadioTech() == 2;
    }

    protected void setErrorResponseCode(int i) {
        if (SscConfig.isPermanentErrorCode(this.mSlotId, i)) {
            setUtBlockReason(131072);
        } else if (SscConfig.isTemporaryErrorCode(this.mSlotId, i)) {
            setUtBlockReason(32);
        }
    }

    protected void setPdnConnectionFailed(int i) {
        if (SscConfig.isPermanentBlockSmCause(this.mSlotId, i)) {
            setUtBlockReason(65536);
        } else if (SscConfig.isTemporaryBlockSmCause(this.mSlotId, i)) {
            setUtBlockReason(16);
        }
    }

    protected void setDnsQueryFailed(boolean z) {
        if (z) {
            setUtBlockReason(2);
        } else {
            resetUtBlockReason(2);
        }
    }

    protected void setGbaRequestFailed(boolean z) {
        if (z) {
            setUtBlockReason(1);
        } else {
            resetUtBlockReason(1);
        }
    }

    protected void setPdnConnectionTimeout(boolean z) {
        if (z) {
            setUtBlockReason(8);
        } else {
            resetUtBlockReason(8);
        }
    }

    protected void setSocketConnectionExpired(boolean z) {
        if (z) {
            setUtBlockReason(4);
        } else {
            resetUtBlockReason(4);
        }
    }

    protected void resetAllUtStatus() {
        ImsLog.d("");
        this.mUtBlockReason = 0;
        ISscAuthAgent sscAuthAgent = SscAuthAgent.getInstance(this.mSlotId);
        sscAuthAgent.setIsCredentialInfoUpdated(false);
        sscAuthAgent.setETag("");
        sscAuthAgent.setLastSuccessfulGbaMode(0);
        stopUtBlockTimer();
    }

    private boolean getCurrentUtAvailability() {
        SscRegiStateListener sscRegiStateListener;
        SscMobileDataStateListener sscMobileDataStateListener;
        if (!SscConfig.isUtSupported(this.mSlotId)) {
            ImsLog.i(this.mSlotId, "Ut not supported");
            return false;
        }
        if (!this.mIsInitialized) {
            ImsLog.i(this.mSlotId, "Not initialized");
            return false;
        }
        boolean z = this.mIsUtFeatureEnabled;
        int i = this.mSlotId;
        if (!z) {
            ImsLog.i(i, "Ut feature disabled");
            return false;
        }
        if (!SscConfig.isUtSupportedWhenPsDataOff(i) && (sscMobileDataStateListener = this.mMobileDataStateListener) != null && !sscMobileDataStateListener.getUserMobileDataState()) {
            ImsLog.d(this.mSlotId, "PS Data off");
            return false;
        }
        if (SscConfig.isImsRegistrationRequired(this.mSlotId) && (sscRegiStateListener = this.mRegiStateListener) != null && !sscRegiStateListener.getImsRegistrationState()) {
            ImsLog.d(this.mSlotId, "Ims not registered");
            return false;
        }
        if (this.mUtBlockReason != 0) {
            ImsLog.d(this.mSlotId, "mUtBlockReason = " + getBlockedReasonString(this.mUtBlockReason));
            return false;
        }
        boolean zIsValidNetwork = isValidNetwork();
        int i2 = this.mSlotId;
        if (!zIsValidNetwork) {
            ImsLog.d(i2, "invalid network");
            return false;
        }
        ImsLog.i(i2, "Ut is available now");
        return true;
    }

    private boolean isValidNetwork() {
        SscCrossSimDataStateListener sscCrossSimDataStateListener;
        if (SscConfig.isSupportedNetwork(this.mSlotId, 5)) {
            WifiInterface wifiInterface = getWifiInterface();
            if (wifiInterface != null && wifiInterface.isWifiConnected()) {
                ImsLog.d(this.mSlotId, "support Ut over wifi");
                return true;
            }
            if (this.mIsCrossSimFeatureEnabled && (sscCrossSimDataStateListener = this.mCrossSimDataStateListener) != null && sscCrossSimDataStateListener.getCrossSimDataState()) {
                ImsLog.d(this.mSlotId, "support Ut over cross SIM");
                return true;
            }
        }
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher == null) {
            ImsLog.d(this.mSlotId, "DcNetWatcher is null");
            return false;
        }
        if (dcNetWatcher.getDataServiceState() != 0) {
            ImsLog.d(this.mSlotId, "Out of service");
            return false;
        }
        if (dcNetWatcher.isRoaming() && !SscConfig.isUtSupportedWhenRoaming(this.mSlotId)) {
            ImsLog.d(this.mSlotId, "Ut not supported when roaming");
            return false;
        }
        int iConvertToAccessNetworkType = SscUtils.convertToAccessNetworkType(dcNetWatcher.getNetworkType());
        ImsLog.d(this.mSlotId, "accessNetworkType : " + iConvertToAccessNetworkType);
        return SscConfig.isSupportedNetwork(this.mSlotId, iConvertToAccessNetworkType);
    }

    private void setUtBlockReason(int i) {
        if ((this.mUtBlockReason & i) > 0) {
            return;
        }
        ImsLog.d(this.mSlotId, "SetReason : " + getBlockedReasonString(i));
        if (SscConfig.isCsfbSupported(this.mSlotId) || i == 65536 || i == 32 || i == 131072) {
            if (i == 1 || i == 2 || i == 4 || i == 8) {
                long timerForTempBlockWithAnyReason = SscConfig.getTimerForTempBlockWithAnyReason(this.mSlotId);
                if (timerForTempBlockWithAnyReason > 0) {
                    startUtBlockTimer(timerForTempBlockWithAnyReason);
                    this.mUtBlockReason = i | this.mUtBlockReason;
                    notifyUtFeatureCapabilityChanged();
                    return;
                }
                return;
            }
            if (i == 16 || i == 32) {
                long timerForTempBlock = SscConfig.getTimerForTempBlock(this.mSlotId);
                if (timerForTempBlock > 0) {
                    startUtBlockTimer(timerForTempBlock);
                    this.mUtBlockReason = i | this.mUtBlockReason;
                    notifyUtFeatureCapabilityChanged();
                    return;
                }
                return;
            }
            if (i == 65536 || i == 131072) {
                this.mUtBlockReason = i | this.mUtBlockReason;
                notifyUtFeatureCapabilityChanged();
            } else {
                ImsLog.e(this.mSlotId, "wrong block reason");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetUtBlockReason(int i) {
        if ((this.mUtBlockReason & i) == 0) {
            return;
        }
        ImsLog.d(this.mSlotId, "ResetReason : " + getBlockedReasonString(i));
        this.mUtBlockReason = (~i) & this.mUtBlockReason;
        notifyUtFeatureCapabilityChanged();
    }

    private void startUtBlockTimer(long j) {
        TimerInterface timerInterface = getTimerInterface();
        if (timerInterface == null) {
            ImsLog.e(this.mSlotId, "TimerInterface is null");
            return;
        }
        stopUtBlockTimer();
        long jStartTimer = timerInterface.startTimer(j, this.mTimerListener);
        this.mUtBlockTimerId = jStartTimer;
        int i = this.mSlotId;
        if (jStartTimer == -1) {
            ImsLog.e(i, "Starting Ut block timer failed");
            return;
        }
        ImsLog.i(i, "Ut block timer is started :: tid[" + this.mUtBlockTimerId + "], duration[" + j + "]");
    }

    private void stopUtBlockTimer() {
        if (this.mUtBlockTimerId == -1) {
            return;
        }
        TimerInterface timerInterface = getTimerInterface();
        if (timerInterface != null) {
            timerInterface.stopTimer(this.mUtBlockTimerId);
        }
        this.mUtBlockTimerId = -1L;
    }

    private TimerInterface getTimerInterface() {
        return (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
    }

    private WifiInterface getWifiInterface() {
        return (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public SimInterface getSimInterface() {
        return (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
    }

    private ConfigInterface getConfigInterface() {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
    }

    private IAosRegistration getAosRegistration() {
        return AosFactory.getInstance().getAosRegistration(this.mSlotId);
    }

    private IDcNetWatcher getDcNetWatcher() {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerWifiConnectionStateChangedEvent() {
        if (SscConfig.isSupportedNetwork(this.mSlotId, 5)) {
            if (this.mWifiListener == null) {
                this.mWifiListener = new SscWifiListener();
            }
            WifiInterface wifiInterface = getWifiInterface();
            if (wifiInterface != null) {
                wifiInterface.addListener(this.mWifiListener);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterWifiConnectionStateChangedEvent() {
        if (this.mWifiListener != null) {
            WifiInterface wifiInterface = getWifiInterface();
            if (wifiInterface != null) {
                wifiInterface.removeListener(this.mWifiListener);
            }
            this.mWifiListener = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerImsRegistrationStateListener() {
        IAosRegistration aosRegistration;
        if (SscConfig.isImsRegistrationRequired(this.mSlotId) && (aosRegistration = getAosRegistration()) != null) {
            SscRegiStateListener sscRegiStateListener = new SscRegiStateListener(aosRegistration.getRegistrationState() == IAosRegistrationListener.RegistrationState.REGISTERED);
            this.mRegiStateListener = sscRegiStateListener;
            aosRegistration.addListener(sscRegiStateListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterImsRegistrationStateListener() {
        IAosRegistration aosRegistration;
        if (this.mRegiStateListener == null || (aosRegistration = getAosRegistration()) == null) {
            return;
        }
        aosRegistration.removeListener(this.mRegiStateListener);
        this.mRegiStateListener = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerMobileDataStateListener(int i) {
        if (SscConfig.isUtSupportedWhenPsDataOff(this.mSlotId) || i == -1) {
            return;
        }
        TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(i);
        this.mMobileDataStateListener = new SscMobileDataStateListener();
        telephonyManagerProxy.registerTelephonyCallback(AppContext.getInstance().getMainExecutor(), this.mMobileDataStateListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterMobileDataStateListener(int i) {
        if (this.mMobileDataStateListener == null || i == -1) {
            return;
        }
        AppContext.getTelephonyManagerProxy(i).unregisterTelephonyCallback(this.mMobileDataStateListener);
        this.mMobileDataStateListener = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerCrossSimDataStateListener() {
        if (SscConfig.isCrossSimFeatureEnabled(this.mSlotId)) {
            SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = (SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class);
            try {
                SscCrossSimDataStateListener sscCrossSimDataStateListener = new SscCrossSimDataStateListener();
                this.mCrossSimDataStateListener = sscCrossSimDataStateListener;
                connectivityManagerProxy.registerSystemDefaultNetworkCallback(sscCrossSimDataStateListener, this.mHandler);
            } catch (Exception e) {
                ImsLog.e(this.mSlotId, e.toString());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterCrossSimDataStateListener() {
        if (this.mCrossSimDataStateListener == null) {
            return;
        }
        try {
            ((SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class)).unregisterNetworkCallback(this.mCrossSimDataStateListener);
            this.mCrossSimDataStateListener = null;
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, e.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateSubscription(int i) {
        ImsLog.d(this.mSlotId, "old subId = " + this.mSubId + ", new subId = " + i);
        int i2 = this.mSubId;
        if (i2 != i && i != -1) {
            unregisterMobileDataStateListener(i2);
            this.mSubId = i;
            registerMobileDataStateListener(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAirplaneModeChanged() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher == null || !dcNetWatcher.isAirplaneMode()) {
            return;
        }
        resetUtBlockReason(65536);
        resetUtBlockReason(16);
        resetUtBlockReason(131072);
        handleUtFeatureCapabilityChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUtFeatureCapabilityChanged() {
        if (this.mHandler.hasMessages(1000)) {
            this.mHandler.removeMessages(1000);
        }
        this.mHandler.sendEmptyMessageDelayed(1000, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyUtFeatureCapabilityChanged() {
        boolean currentUtAvailability = getCurrentUtAvailability();
        if (this.mUtAvailability == currentUtAvailability) {
            return;
        }
        this.mUtAvailability = currentUtAvailability;
        IUtInterface utInterface = UtFactory.getInstance().getUtInterface(this.mSlotId);
        if (utInterface != null) {
            utInterface.onServiceStateChanged();
        }
    }

    class SscServiceStateHandler extends Handler {
        SscServiceStateHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message == null) {
            }
            ImsLog.d(SscServiceState.this.mSlotId, "Message : " + message.what);
            int i = message.what;
            if (i == 1000) {
                SscServiceState.this.notifyUtFeatureCapabilityChanged();
                return;
            }
            switch (i) {
                case SscServiceState.EVENT_AIRPLANE_MODE_CHANGED /* 2000 */:
                    SscServiceState.this.handleAirplaneModeChanged();
                    break;
                case SscServiceState.EVENT_DATA_SERVICE_STATE_CHANGED /* 2001 */:
                case SscServiceState.EVENT_DATA_NETWORK_TYPE_CHANGED /* 2002 */:
                case SscServiceState.EVENT_DATA_ROAMING_STATE_CHANGED /* 2003 */:
                case SscServiceState.EVENT_CROSS_SIM_DATA_STATE_CHANGED /* 2004 */:
                    SscServiceState.this.handleUtFeatureCapabilityChanged();
                    break;
                default:
                    ImsLog.e(SscServiceState.this.mSlotId, "Invalid Message");
                    break;
            }
        }
    }

    final class SscTimerListener implements TimerInterface.Listener {
        private SscTimerListener() {
        }

        @Override // com.android.imsstack.core.agents.TimerInterface.Listener
        public void onTimerExpired(final long j) {
            SscServiceState.this.mHandler.post(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceState$SscTimerListener$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onTimerExpired$0(j);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onTimerExpired$0(long j) {
            if (j == SscServiceState.this.mUtBlockTimerId) {
                SscServiceState.this.resetUtBlockReason(63);
            }
        }
    }

    final class SscSimStateListener implements Sim.Listener {
        private SscSimStateListener() {
        }

        @Override // com.android.imsstack.core.agents.Sim.Listener
        public void onSimCardStateChanged() {
            SimInterface simInterface = SscServiceState.this.getSimInterface();
            if (simInterface != null) {
                int simCardState = simInterface.getSimCardState();
                ImsLog.d(SscServiceState.this.mSlotId, Sim.stateToString(simCardState));
                if (simCardState == 1) {
                    SscServiceState.this.resetAllUtStatus();
                    SscServiceState.this.handleUtFeatureCapabilityChanged();
                } else if (simCardState == 10) {
                    SscServiceState.this.updateSubscription(simInterface.getSubId());
                    SscServiceState.this.handleUtFeatureCapabilityChanged();
                }
            }
        }
    }

    final class SscCarrierConfigListener implements ConfigInterface.Listener {
        private SscCarrierConfigListener() {
        }

        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsLog.d(SscServiceState.this.mSlotId, "slotId : " + i + ", subId : " + i2);
            SscServiceState.this.unregisterWifiConnectionStateChangedEvent();
            SscServiceState.this.unregisterImsRegistrationStateListener();
            SscServiceState sscServiceState = SscServiceState.this;
            sscServiceState.unregisterMobileDataStateListener(sscServiceState.mSubId);
            SscServiceState.this.unregisterCrossSimDataStateListener();
            SscServiceState.this.registerWifiConnectionStateChangedEvent();
            SscServiceState.this.registerImsRegistrationStateListener();
            SscServiceState sscServiceState2 = SscServiceState.this;
            sscServiceState2.registerMobileDataStateListener(sscServiceState2.mSubId);
            SscServiceState.this.registerCrossSimDataStateListener();
            SscServiceState.this.handleUtFeatureCapabilityChanged();
        }
    }

    final class SscWifiListener implements WifiInterface.Listener {
        private SscWifiListener() {
        }

        @Override // com.android.imsstack.core.agents.WifiInterface.Listener
        public void onWifiConnectionStateChanged() {
            SscServiceState.this.handleUtFeatureCapabilityChanged();
        }
    }

    final class SscRegiStateListener implements IAosRegistrationListener {
        boolean mImsRegistrationState;

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyAssociatedUriChanged(Uri[] uriArr) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdateFailed(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdated(IAosRegistration.CapabilityPairs capabilityPairs) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistering(int i) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyImsFeatureChanged(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegEventStateChanged(int i, Set set) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistering(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyTechnologyChangeFailed(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str) {
        }

        SscRegiStateListener(boolean z) {
            this.mImsRegistrationState = z;
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistered(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
            if (i != 0) {
                return;
            }
            ImsLog.d(SscServiceState.this.mSlotId, "Registered : network = " + networkType.toString());
            if (this.mImsRegistrationState) {
                return;
            }
            this.mImsRegistrationState = true;
            SscServiceState.this.handleUtFeatureCapabilityChanged();
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistered(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str, int i2) {
            if (i != 0) {
                return;
            }
            ImsLog.d(SscServiceState.this.mSlotId, "Deregistered : reason = " + reasonCode.toString());
            if (this.mImsRegistrationState) {
                this.mImsRegistrationState = false;
                SscServiceState.this.handleUtFeatureCapabilityChanged();
            }
        }

        public boolean getImsRegistrationState() {
            return this.mImsRegistrationState;
        }
    }

    final class SscMobileDataStateListener extends TelephonyCallback implements TelephonyCallback.UserMobileDataStateListener {
        boolean mMobileDataState = false;

        SscMobileDataStateListener() {
        }

        @Override // android.telephony.TelephonyCallback.UserMobileDataStateListener
        public void onUserMobileDataStateChanged(boolean z) {
            ImsLog.d(SscServiceState.this.mSlotId, "Mobile Data switch = " + z);
            if (this.mMobileDataState == z) {
                return;
            }
            this.mMobileDataState = z;
            SscServiceState.this.handleUtFeatureCapabilityChanged();
        }

        public boolean getUserMobileDataState() {
            return this.mMobileDataState;
        }
    }

    final class SscCrossSimDataStateListener extends ConnectivityManager.NetworkCallback {
        boolean mCrossSimDataAvailable = false;

        SscCrossSimDataStateListener() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            if (this.mCrossSimDataAvailable) {
                ImsLog.d(SscServiceState.this.mSlotId, "Cross SIM data not available : " + network);
                this.mCrossSimDataAvailable = false;
                SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_CROSS_SIM_DATA_STATE_CHANGED);
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            boolean zIsCrossSimDataAvailable = isCrossSimDataAvailable(networkCapabilities);
            if (this.mCrossSimDataAvailable == zIsCrossSimDataAvailable) {
                return;
            }
            ImsLog.d(SscServiceState.this.mSlotId, "network = " + network + ", capabilities = " + networkCapabilities);
            this.mCrossSimDataAvailable = zIsCrossSimDataAvailable;
            SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_CROSS_SIM_DATA_STATE_CHANGED);
        }

        private boolean isCrossSimDataAvailable(NetworkCapabilities networkCapabilities) {
            if (!networkCapabilities.hasTransport(0)) {
                return false;
            }
            NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
            if (!(networkSpecifier instanceof TelephonyNetworkSpecifier) || ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId() == SscServiceState.this.mSubId) {
                return false;
            }
            ImsLog.d(SscServiceState.this.mSlotId, "Cross SIM data available");
            return true;
        }

        public boolean getCrossSimDataState() {
            return this.mCrossSimDataAvailable;
        }
    }

    final class NetWatcherListener implements IDcNetWatcher.Listener {
        private NetWatcherListener() {
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onDataServiceStateChanged(int i) {
            SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_DATA_SERVICE_STATE_CHANGED);
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onDataNetworkTypeChanged() {
            SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_DATA_NETWORK_TYPE_CHANGED);
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onRoamingStateChanged(boolean z) {
            if (SscConfig.isUtSupportedWhenRoaming(SscServiceState.this.mSlotId)) {
                return;
            }
            SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_DATA_ROAMING_STATE_CHANGED);
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onAirplaneModeChanged(boolean z) {
            SscServiceState.this.mHandler.sendEmptyMessage(SscServiceState.EVENT_AIRPLANE_MODE_CHANGED);
        }
    }

    private String getBlockedReasonString(long j) {
        String strConcat;
        if ((1 & j) <= 0) {
            strConcat = "";
        } else {
            strConcat = " BLOCK_REASON_GBA_FAILURE";
        }
        if ((2 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_DNS_QUERY_FAILURE");
        }
        if ((4 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_SOCKET_CONNECTION_TIMEOUT");
        }
        if ((8 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_PDN_CONNECTION_TIMEOUT");
        }
        if ((16 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_PDN_CONNECTION_FAILURE_TEMP");
        }
        if ((32 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_BY_RESPONSE_CODE_TEMP");
        }
        if ((65536 & j) > 0) {
            strConcat = strConcat.concat(" BLOCK_REASON_PDN_CONNECTION_FAILURE_PERM");
        }
        return (j & 131072) > 0 ? strConcat.concat(" BLOCK_REASON_BY_RESPONSE_CODE_PERM") : strConcat;
    }
}
