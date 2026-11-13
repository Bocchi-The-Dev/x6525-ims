package com.android.imsstack.core.agents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public final class SimAgent implements SimInterface {
    static final int NOTIFICATION_ISIM_AUTH = 102;
    static final int NOTIFICATION_ISIM_STATE_CHANGED = 101;
    static final int NOTIFICATION_USIM_AUTH = 201;
    private String mIsimDomain;
    private String mIsimImpi;
    private final List mIsimImpu;
    private byte[] mIsimIst;
    private final Set mIsimListeners;
    private IsimLoadedState mIsimLoadedState;
    private final List mIsimPcscf;
    private int mIsimState;
    private final Set mListeners;
    private NativeStateInterface.Listener mNativeStateListener;
    private int mSimCardState;
    private final Handler mSimHandler;
    private int mSimState;
    private final SimStateReceiver mSimStateReceiver;
    private final int mSlotId;
    private int mSubId;
    private Set mUiccIari;
    private final UsatAgent mUsatAgent;
    private byte[] mUst;

    private static int getIsimStateFromSimState(int i) {
        if (i == 0 || i == 1) {
            return 0;
        }
        return i != 10 ? 1 : 2;
    }

    final class AuthEvent {
        public int appType;
        public String nonce;
        public long owner;

        AuthEvent(int i, String str, long j) {
            this.appType = i;
            this.nonce = str;
            this.owner = j;
        }
    }

    final class IsimLoadedState implements Runnable {
        public static final int MAX_DELAY_MS = 1000;
        public static final int MAX_RETRY_COUNTER = 5;
        private int mRetryCounter = 0;
        private final int mState;

        IsimLoadedState(int i) {
            this.mState = i;
        }

        @Override // java.lang.Runnable
        public void run() {
            SimAgent.this.loadIsimRecords();
            boolean zIsMandatoryIsimRecordsLoaded = SimAgent.this.isMandatoryIsimRecordsLoaded();
            int i = this.mRetryCounter;
            if (zIsMandatoryIsimRecordsLoaded) {
                if (i > 0) {
                    SimAgent.this.logi(this, "IsimRecords: Mandatory ISIM records are fully loaded (retry:" + this.mRetryCounter + ")");
                }
                SimAgent.this.notifyIsimStateChanged(this.mState);
                SimAgent.this.clearIsimLoadedState();
                return;
            }
            if (i < 5) {
                SimAgent.this.mSimHandler.postDelayed(this, Math.min(1000L, (long) (Math.pow(2.0d, i) * 100.0d)));
                this.mRetryCounter++;
            } else {
                SimAgent.this.logw(this, "IsimRecords: Mandatory ISIM records are not fully loaded");
                SimAgent.this.notifyIsimStateChanged(this.mState);
                SimAgent.this.clearIsimLoadedState();
            }
        }

        public void processPendingState() {
            SimAgent.this.logi(this, "Pending LOADED state is processing");
            SimAgent.this.mSimHandler.removeCallbacks(this);
            SimAgent.this.notifyIsimStateChanged(this.mState);
            SimAgent.this.clearIsimLoadedState();
        }
    }

    public SimAgent(int i) {
        this(i, AppContext.getInstance().getMainLooper());
    }

    public SimAgent(int i, Looper looper) {
        this.mSubId = -1;
        this.mSimCardState = 0;
        this.mSimState = 0;
        this.mUst = new byte[0];
        this.mListeners = new CopyOnWriteArraySet();
        this.mIsimState = -1;
        this.mIsimIst = new byte[0];
        this.mIsimImpu = new ArrayList();
        this.mIsimListeners = new CopyOnWriteArraySet();
        this.mIsimPcscf = new ArrayList();
        this.mUiccIari = new HashSet();
        this.mSlotId = i;
        this.mSimHandler = new Handler(looper);
        this.mSimStateReceiver = new SimStateReceiver();
        this.mUsatAgent = new UsatAgent(this);
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mSubId = MSimUtils.getSubId(getSlotId());
        this.mSimStateReceiver.register();
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, getSlotId());
        if (nativeStateInterface != null) {
            NativeStateInterface.Listener listener = new NativeStateInterface.Listener() { // from class: com.android.imsstack.core.agents.SimAgent.1
                @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
                public void onNativeServiceReady() {
                    SimAgent.this.logi(this, "Native service ready.");
                    SimAgent.this.handleNativeServiceReady();
                }
            };
            this.mNativeStateListener = listener;
            nativeStateInterface.addListener(listener);
        }
        updateSimState();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        ISystem system = getSystem(getSlotId());
        if (system != null) {
            system.notifyIsimState(NOTIFICATION_ISIM_STATE_CHANGED, Sim.isimStateToString(5));
        }
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, getSlotId());
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        this.mSimStateReceiver.unregister();
        this.mSimHandler.removeCallbacksAndMessages(null);
        this.mSubId = -1;
        this.mSimCardState = 0;
        this.mSimState = 0;
        clearSimRecords();
        this.mListeners.clear();
        this.mIsimState = -1;
        clearIsimRecords();
        this.mIsimListeners.clear();
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public int getSlotId() {
        return this.mSlotId;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public int getSubId() {
        return this.mSubId;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public int getSimCardState() {
        return this.mSimCardState;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public int getSimState() {
        return this.mSimState;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public boolean isSimLoaded() {
        return this.mSimState == 10;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public boolean isSimLoadCompleted() {
        int i = this.mSimState;
        return i == 10 || i == 21 || i == 1;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public byte[] getUsimServiceTable() {
        return this.mUst;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public void addListener(Sim.Listener listener) {
        this.mListeners.add(listener);
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public void removeListener(Sim.Listener listener) {
        this.mListeners.remove(listener);
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public UsatInterface getUsatInterface() {
        return this.mUsatAgent;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public int getIsimState() {
        return this.mIsimState;
    }

    public boolean isIsimLoaded() {
        return this.mIsimState == 2;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public byte[] getIsimServiceTable() {
        return this.mIsimIst;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public String getIsimImpi() {
        return this.mIsimImpi;
    }

    public String getIsimDomain() {
        return this.mIsimDomain;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public List getIsimImpu() {
        return this.mIsimImpu;
    }

    public List getIsimPcscf() {
        return this.mIsimPcscf;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public Set getUiccIari() {
        return this.mUiccIari;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public boolean isGbaAvailable() {
        byte[] bArr = this.mIsimIst;
        return bArr.length > 0 && (bArr[0] & 2) != 0;
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public void addIsimListener(Sim.IsimListener isimListener) {
        this.mIsimListeners.add(isimListener);
    }

    @Override // com.android.imsstack.core.agents.SimInterface
    public void removeIsimListener(Sim.IsimListener isimListener) {
        this.mIsimListeners.remove(isimListener);
    }

    public String getIsimStateString() {
        return Sim.isimStateToString(getIsimState());
    }

    public void requestSimAuthentication(int i, String str, long j) {
        final AuthEvent authEvent = new AuthEvent(i, str, j);
        this.mSimHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.SimAgent$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$requestSimAuthentication$0(authEvent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleRequestSimAuthentication, reason: merged with bridge method [inline-methods] */
    public void lambda$requestSimAuthentication$0(AuthEvent authEvent) {
        String iccAuthentication;
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(getSlotId(), getSubId());
        if (telephonyManagerProxy == null) {
            iccAuthentication = "";
        } else {
            iccAuthentication = telephonyManagerProxy.getIccAuthentication(authEvent.appType, 129, authEvent.nonce);
        }
        logi(this, "Auth - appType=" + authEvent.appType + ", nonce=" + authEvent.nonce + ", owner=" + authEvent.owner + ", response=" + iccAuthentication);
        ISystem system = getSystem(getSlotId());
        if (system != null) {
            int i = authEvent.appType;
            if (i == 5) {
                system.notifyIsimAuthenticationResponse(NOTIFICATION_ISIM_AUTH, iccAuthentication, authEvent.owner);
            } else if (i == 2) {
                system.notifyUsimAuthenticationResponse(NOTIFICATION_USIM_AUTH, iccAuthentication, authEvent.owner);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNativeServiceReady() {
        if (isSimLoaded()) {
            logd(this, "SIM is already loaded");
        } else {
            updateSimState();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimApplicationStateChanged(int i, int i2, int i3) {
        int simStateFromTelephonySimState;
        logi(this, "handleSimApplicationStateChanged - slotId=" + i + ", subId=" + i2 + ", newState=" + Sim.stateToString(i3) + ", state=" + Sim.stateToString(getSimState()) + ", isimState=" + Sim.isimStateToString(getIsimState()));
        if (this.mSlotId != i || (simStateFromTelephonySimState = Sim.getSimStateFromTelephonySimState(i3)) == -1) {
            return;
        }
        int iRefineSimState = refineSimState(simStateFromTelephonySimState);
        boolean zIsSimLoaded = isSimLoaded();
        setSubId(i2);
        setSimState(iRefineSimState);
        updateIsimStateOnSimStateChanged(zIsSimLoaded, isSimLoaded());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimCardStateChanged(int i, int i2, int i3) {
        int simCardStateFromTelephonySimState;
        logi(this, "handleSimCardStateChanged - slotId=" + i + ", subId=" + i2 + ", newState=" + Sim.stateToString(i3) + ", state=" + Sim.stateToString(getSimCardState()));
        if (this.mSlotId != i || (simCardStateFromTelephonySimState = Sim.getSimCardStateFromTelephonySimState(i3)) == -1) {
            return;
        }
        setSubId(i2);
        setSimCardState(simCardStateFromTelephonySimState);
    }

    private void setSubId(int i) {
        if (this.mSubId != i) {
            logi(this, "setSubId: " + this.mSubId + " >> " + i);
            this.mSubId = i;
        }
    }

    private void notifySimCardStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Sim.Listener) it.next()).onSimCardStateChanged();
        }
    }

    private void setSimCardState(int i) {
        if (this.mSimCardState != i) {
            logi(this, "SimCardState: " + Sim.stateToString(this.mSimCardState) + " >> " + Sim.stateToString(i));
            this.mSimCardState = i;
            notifySimCardStateChanged();
        }
    }

    private void clearSimRecords() {
        this.mUst = new byte[0];
    }

    private void loadSimRecords() {
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(getSlotId(), getSubId());
        if (telephonyManagerProxy != null) {
            this.mUst = telephonyManagerProxy.getSimServiceTable(2);
            logi(this, "SimRecords: ust=" + ImsUtils.bytesToHexString(this.mUst));
        }
    }

    private void notifySimStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Sim.Listener) it.next()).onSimStateChanged();
        }
    }

    private int refineSimState(int i) {
        if (i == 0 && getSimCardState() == 1) {
            return 1;
        }
        return i;
    }

    private void setSimState(int i) {
        if (this.mSimState != i) {
            logi(this, "SimState: " + Sim.stateToString(this.mSimState) + " >> " + Sim.stateToString(i));
            this.mSimState = i;
            if (isSimLoaded()) {
                loadSimRecords();
            } else {
                int i2 = this.mSimState;
                if (i2 == 0 || i2 == 1) {
                    clearSimRecords();
                }
            }
            notifySimStateChanged();
        }
    }

    void updateSimState() {
        int simApplicationState;
        int simCardState;
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(getSlotId(), getSubId());
        if (telephonyManagerProxy != null) {
            simCardState = telephonyManagerProxy.getSimCardState();
            simApplicationState = telephonyManagerProxy.getSimApplicationState();
        } else {
            simApplicationState = -1;
            simCardState = -1;
        }
        int simCardStateFromTelephonySimState = Sim.getSimCardStateFromTelephonySimState(simCardState);
        int simStateFromTelephonySimState = Sim.getSimStateFromTelephonySimState(simApplicationState);
        logd(this, "updateSimState: cardState=" + Sim.stateToString(simCardStateFromTelephonySimState) + ", simState=" + Sim.stateToString(simStateFromTelephonySimState));
        if (simCardStateFromTelephonySimState != -1) {
            setSimCardState(simCardStateFromTelephonySimState);
        }
        if (simStateFromTelephonySimState != -1) {
            int iRefineSimState = refineSimState(simStateFromTelephonySimState);
            boolean zIsSimLoaded = isSimLoaded();
            int simState = getSimState();
            setSimState(iRefineSimState);
            int simState2 = getSimState();
            logd(this, "updateSimState: " + Sim.stateToString(simState) + " >> " + Sim.stateToString(simState2));
            if (simState != simState2) {
                updateIsimStateOnSimStateChanged(zIsSimLoaded, isSimLoaded());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearIsimLoadedState() {
        if (this.mIsimLoadedState != null) {
            logd(this, "Clear IsimLoadedState");
            this.mIsimLoadedState = null;
        }
    }

    private void clearIsimRecords() {
        this.mIsimIst = new byte[0];
        this.mIsimImpi = null;
        this.mIsimDomain = null;
        this.mIsimImpu.clear();
        this.mIsimPcscf.clear();
        this.mUiccIari.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isMandatoryIsimRecordsLoaded() {
        return (this.mIsimDomain == null || this.mIsimImpi == null || this.mIsimImpu.isEmpty()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadIsimRecords() {
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(getSlotId(), getSubId());
        if (telephonyManagerProxy != null) {
            this.mIsimIst = telephonyManagerProxy.getSimServiceTable(5);
            this.mIsimDomain = telephonyManagerProxy.getIsimDomain();
            try {
                this.mIsimImpi = telephonyManagerProxy.getImsPrivateUserIdentity();
            } catch (RuntimeException e) {
                logw(this, "Reading IMPI failed: " + e.toString());
                this.mIsimImpi = null;
            }
            List imsPublicUserIdentities = Collections.EMPTY_LIST;
            try {
                imsPublicUserIdentities = telephonyManagerProxy.getImsPublicUserIdentities();
            } catch (RuntimeException e2) {
                logw(this, "Reading IMPU failed: " + e2.toString());
            }
            this.mIsimImpu.clear();
            Iterator it = imsPublicUserIdentities.iterator();
            while (it.hasNext()) {
                this.mIsimImpu.add(((Uri) it.next()).toString());
            }
            this.mIsimPcscf.clear();
            if (isIsimPcscfAvailable()) {
                List imsPcscfAddresses = Collections.EMPTY_LIST;
                try {
                    imsPcscfAddresses = telephonyManagerProxy.getImsPcscfAddresses();
                } catch (RuntimeException e3) {
                    logw(this, "Reading P-CSCF failed: " + e3.toString());
                }
                this.mIsimPcscf.addAll(imsPcscfAddresses);
            }
            this.mUiccIari.clear();
            if (this.mUsatAgent.isUiccImsAccessEnabled()) {
                try {
                    this.mUiccIari.addAll(telephonyManagerProxy.requestUiccIari());
                } catch (RuntimeException e4) {
                    logw(this, "Reading IARI failed: " + e4.toString());
                }
            }
            logi(this, "IsimRecords: ist=" + ImsUtils.bytesToHexString(this.mIsimIst) + ", impi=" + ImsLog.hiddenString(this.mIsimImpi) + ", domain=" + ImsLog.hiddenString(this.mIsimDomain) + ", impu=" + ImsLog.hiddenString((String[]) this.mIsimImpu.toArray(new String[0])) + ", pcscf=" + ImsLog.hiddenString((String[]) this.mIsimPcscf.toArray(new String[0])) + ", iari=" + ImsLog.hiddenString((String[]) this.mUiccIari.toArray(new String[0])));
        }
    }

    private void notifyIsimStateChanged() {
        Iterator it = this.mIsimListeners.iterator();
        while (it.hasNext()) {
            ((Sim.IsimListener) it.next()).onIsimStateChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyIsimStateChanged(int i) {
        ISystem system = getSystem(getSlotId());
        if (system != null) {
            system.notifyIsimState(NOTIFICATION_ISIM_STATE_CHANGED, Sim.isimStateToString(i));
        }
        notifyIsimStateChanged();
    }

    private void setIsimState(int i) {
        if (this.mIsimState != i) {
            int i2 = i == 4 ? 2 : i;
            logi(this, "IsimState: " + Sim.isimStateToString(this.mIsimState) + " >> " + Sim.isimStateToString(i2));
            this.mIsimState = i2;
            if (isIsimLoaded()) {
                IsimLoadedState isimLoadedState = new IsimLoadedState(i);
                this.mIsimLoadedState = isimLoadedState;
                isimLoadedState.run();
                return;
            }
            int i3 = this.mIsimState;
            if (i3 == -1 || i3 == 0 || i3 == 1 || i3 == 3) {
                clearIsimRecords();
            }
            IsimLoadedState isimLoadedState2 = this.mIsimLoadedState;
            if (isimLoadedState2 != null) {
                isimLoadedState2.processPendingState();
            }
            notifyIsimStateChanged(i);
        }
    }

    private void updateIsimStateOnSimStateChanged(boolean z, boolean z2) {
        int isimState = getIsimState();
        int isimStateFromSimState = getIsimStateFromSimState(getSimState());
        if (!z || z2) {
            if (z2) {
                if (isimState == 3) {
                    isimStateFromSimState = 4;
                } else {
                    TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(getSlotId(), getSubId());
                    isimStateFromSimState = (telephonyManagerProxy == null || !telephonyManagerProxy.isApplicationOnUicc(5)) ? 0 : 2;
                }
            }
        } else if (isimState == 2 || isimState == 3) {
            isimStateFromSimState = 3;
        }
        setIsimState(isimStateFromSimState);
    }

    private boolean isIsimPcscfAvailable() {
        byte[] bArr = this.mIsimIst;
        return bArr.length > 0 && (bArr[0] & 1) != 0;
    }

    private void logd(Object obj, String str) {
        ImsLog.d(obj, getSlotId(), "SIM: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logi(Object obj, String str) {
        ImsLog.i(obj, getSlotId(), "SIM: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logw(Object obj, String str) {
        ImsLog.w(obj, getSlotId(), "SIM: " + str);
    }

    final class SimStateReceiver extends BroadcastReceiver {
        private SimStateReceiver() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter("android.telephony.action.SIM_APPLICATION_STATE_CHANGED");
            intentFilter.addAction("android.telephony.action.SIM_CARD_STATE_CHANGED");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter, SimAgent.this.mSimHandler);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            SimAgent.this.logi(this, ImsLog.lastSubString(action, "."));
            if ("android.telephony.action.SIM_APPLICATION_STATE_CHANGED".equals(action)) {
                SimAgent.this.handleSimApplicationStateChanged(Sim.getExtraSlotIndex(intent), Sim.getExtraSubscriptionIndex(intent), Sim.getExtraSimState(intent));
            } else if ("android.telephony.action.SIM_CARD_STATE_CHANGED".equals(action)) {
                SimAgent.this.handleSimCardStateChanged(Sim.getExtraSlotIndex(intent), Sim.getExtraSubscriptionIndex(intent), Sim.getExtraSimState(intent));
            }
        }
    }

    private static TelephonyManagerProxy getTelephonyManagerProxy(int i, int i2) {
        if (!MSimUtils.isValidSubId(i2)) {
            i2 = MSimUtils.getSubId(i);
        }
        if (MSimUtils.isValidSubId(i2)) {
            return AppContext.getTelephonyManagerProxy(i2);
        }
        return null;
    }

    private static ISystem getSystem(int i) {
        return SystemInterface.getInstance().getSystem(i);
    }
}
