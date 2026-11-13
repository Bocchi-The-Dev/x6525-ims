package com.android.imsstack.imsservice.mmtel;

import android.os.Handler;
import android.telephony.ims.feature.MmTelFeature;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.AgentUtils;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.imsservice.mmtel.base.IMmTelFeatureCapabilityListener;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtServiceStateListener;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class ImsFeatureManager {
    private final IBaseContext mContext;
    private final IMmTelFeatureCapabilityListener mFeatureCapabilityListener;
    private ImsRegistrationTracker mRegTracker;
    private IUtInterface mUt;
    private final Object mLock = new Object();
    private MmTelFeature.MmTelCapabilities mMmTelCapabilities = new MmTelFeature.MmTelCapabilities(0);
    private IUtServiceStateListener mUtServiceStateListener = new IUtServiceStateListener() { // from class: com.android.imsstack.imsservice.mmtel.ImsFeatureManager.1
        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtServiceStateListener
        public void onServiceStateChanged() {
            ImsFeatureManager.logi("Ut service state changed");
            ImsFeatureManager.this.updateAndNotifyFeatureCapabilitiesIfChanged();
        }
    };
    private IRegistrationFeatureListener mRegFeatureListener = new IRegistrationFeatureListener() { // from class: com.android.imsstack.imsservice.mmtel.ImsFeatureManager.2
        @Override // com.android.imsstack.imsservice.mmtel.IRegistrationFeatureListener
        public void onRegistrationFeatureChanged() {
            ImsFeatureManager.this.updateAndNotifyFeatureCapabilitiesIfChanged();
        }

        @Override // com.android.imsstack.imsservice.mmtel.IRegistrationFeatureListener
        public void onAvailableFeatureChanged(int i, int i2) {
            ImsFeatureManager.this.updateAvailableFeatures(i, i2);
        }
    };
    private NetworkTracker mNetworkTracker = new NetworkTracker();

    public ImsFeatureManager(IBaseContext iBaseContext, IMmTelFeatureCapabilityListener iMmTelFeatureCapabilityListener) {
        this.mContext = iBaseContext;
        this.mFeatureCapabilityListener = iMmTelFeatureCapabilityListener;
    }

    public void dispose() {
        IUtInterface iUtInterface = this.mUt;
        if (iUtInterface != null) {
            iUtInterface.setServiceStateListener(null);
            this.mUt = null;
        }
        NetworkTracker networkTracker = this.mNetworkTracker;
        if (networkTracker != null) {
            networkTracker.clear();
            this.mNetworkTracker = null;
        }
    }

    public void setUtInterface(IUtInterface iUtInterface) {
        IUtInterface iUtInterface2 = this.mUt;
        if (iUtInterface2 != null) {
            iUtInterface2.setServiceStateListener(null);
        }
        this.mUt = iUtInterface;
        if (iUtInterface != null) {
            iUtInterface.setServiceStateListener(this.mUtServiceStateListener);
        }
    }

    public void setRegistrationTracker(ImsRegistrationTracker imsRegistrationTracker) {
        ImsRegistrationTracker imsRegistrationTracker2 = this.mRegTracker;
        if (imsRegistrationTracker2 != null) {
            imsRegistrationTracker2.setRegistrationFeatureListener(null);
        }
        this.mRegTracker = imsRegistrationTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.setRegistrationFeatureListener(this.mRegFeatureListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAndNotifyFeatureCapabilitiesIfChanged() {
        if (updateFeatures()) {
            logi("MmTel feature capabilities changed");
            this.mFeatureCapabilityListener.onFeatureCapabilityChanged(this.mMmTelCapabilities);
        }
    }

    private boolean updateFeatures() {
        boolean zIsCallVoiceRegistered;
        boolean zIsCallVideoRegistered;
        boolean zIsSmsRegistered;
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            zIsCallVoiceRegistered = imsRegistrationTracker.isCallVoiceRegistered();
            zIsCallVideoRegistered = this.mRegTracker.isCallVideoRegistered();
            zIsSmsRegistered = this.mRegTracker.isSmsRegistered();
        } else {
            zIsCallVoiceRegistered = false;
            zIsCallVideoRegistered = false;
            zIsSmsRegistered = false;
        }
        updateFeatureCapabilityForVoice(zIsCallVoiceRegistered);
        updateFeatureCapabilityForVideo(zIsCallVideoRegistered);
        updateFeatureCapabilityForSms(zIsSmsRegistered);
        updateFeatureCapabilityForUt();
        log("updateMmTelCapabilities: " + this.mMmTelCapabilities);
        return true;
    }

    public void updateFeaturesOnServiceUpDown(boolean z) {
        if (!z) {
            disableFeature(1);
            disableFeature(2);
            disableFeature(4);
            disableFeature(8);
            log("updateMmTelCapabilities: " + this.mMmTelCapabilities);
            this.mFeatureCapabilityListener.onFeatureCapabilityChanged(this.mMmTelCapabilities);
            return;
        }
        updateAndNotifyFeatureCapabilitiesIfChanged();
    }

    public void updateAvailableFeatures(int i, int i2) {
        enableFeature(i);
        disableFeature(i2);
        log("updateAvailableFeatures: " + this.mMmTelCapabilities);
        this.mFeatureCapabilityListener.onFeatureCapabilityChanged(this.mMmTelCapabilities);
    }

    private void disableFeature(int i) {
        synchronized (this.mLock) {
            this.mMmTelCapabilities.removeCapabilities(i);
        }
    }

    private void enableFeature(int i) {
        synchronized (this.mLock) {
            this.mMmTelCapabilities.addCapabilities(i);
        }
    }

    private void updateFeatureCapabilityForVideo(boolean z) {
        disableFeature(2);
        if (z) {
            enableFeature(2);
        }
    }

    private void updateFeatureCapabilityForSms(boolean z) {
        disableFeature(8);
        if (z) {
            enableFeature(8);
        }
    }

    private void updateFeatureCapabilityForVoice(boolean z) {
        disableFeature(1);
        if (z) {
            enableFeature(1);
        }
    }

    private void updateFeatureCapabilityForUt() {
        disableFeature(4);
        if (AgentUtils.isAllSimAbsent()) {
            log("Ut :: No SIM inserted");
            return;
        }
        IUtInterface iUtInterface = this.mUt;
        if (iUtInterface == null) {
            log("Ut :: mUt is null");
        } else if (iUtInterface.isUtAvailable()) {
            enableFeature(4);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static WifiInterface getWifiInterface() {
        return (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class NetworkTracker extends Handler implements WifiInterface.Listener, IDcNetWatcher.Listener {
        public NetworkTracker() {
            super(ImsFeatureManager.this.mContext.getDefaultLooper());
            init();
        }

        public void clear() {
            IDcNetWatcher dcNetWatcher = ImsFeatureManager.this.mContext.getDcNetWatcher();
            if (dcNetWatcher != null) {
                dcNetWatcher.removeListener(this);
            }
            WifiInterface wifiInterface = ImsFeatureManager.getWifiInterface();
            if (wifiInterface != null) {
                wifiInterface.removeListener(this);
            }
        }

        public void init() {
            IDcNetWatcher dcNetWatcher = ImsFeatureManager.this.mContext.getDcNetWatcher();
            if (dcNetWatcher != null) {
                dcNetWatcher.addListener(this);
            }
            WifiInterface wifiInterface = ImsFeatureManager.getWifiInterface();
            if (wifiInterface != null) {
                wifiInterface.addListener(this);
            }
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onDataNetworkTypeChanged() {
            post(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsFeatureManager$NetworkTracker$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDataNetworkTypeChanged$0();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onDataNetworkTypeChanged$0() {
            ImsFeatureManager.logi("Network Type changed");
            ImsFeatureManager.this.updateAndNotifyFeatureCapabilitiesIfChanged();
        }

        @Override // com.android.imsstack.core.agents.WifiInterface.Listener
        public void onWifiConnectionStateChanged() {
            post(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsFeatureManager$NetworkTracker$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onWifiConnectionStateChanged$1();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onWifiConnectionStateChanged$1() {
            ImsFeatureManager.logi("WiFi state changed");
            ImsFeatureManager.this.updateAndNotifyFeatureCapabilitiesIfChanged();
        }
    }
}
