package com.android.imsstack.imsservice.mmtel;

import android.database.ContentObserver;
import android.net.Uri;
import android.telephony.ims.feature.CapabilityChangeRequest;
import android.util.ArraySet;
import android.util.Pair;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.Usat$CommandResponse;
import com.android.imsstack.core.agents.Usat$Listener;
import com.android.imsstack.core.agents.Usat$RegEventDownloadCommand;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.IContext;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.aos.IAosRegistration;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.imsservice.mmtel.config.base.ConfigUtils;
import com.android.imsstack.imsservice.mmtel.config.base.ConfigurationListener;
import com.android.imsstack.internal.ImsStackRegistry;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.LocalLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class ImsRegistrationTracker {
    private final IContext mContext;
    private IDcNetWatcher.Listener mNetWatcherListener;
    private final ImsRegistrationImpl mRegImpl;
    private final LocalLog mLocalLog = new LocalLog(50);
    private ConfigListener mConfigListener = null;
    private ContentObserver mDataRoamingSettingObserver = null;
    private MmTelFeatureListener mMmTelFeatureListener = null;
    private CarrierConfigListener mCarrierConfigListener = null;
    private boolean mIsVtSupportedByPlatform = false;
    private IRegistrationFeatureListener mFeatureListener = null;
    private int mFeatures = 0;
    private RegTracker mRegTracker = new RegTracker();
    private List mCapabilities = new ArrayList();

    public interface CapabilityUpdateListener {
        void onCapabilitiesUpdateFailed(int i, int i2, int i3);
    }

    private int convertToAosCapability(int i) {
        if (i == 1) {
            return 1;
        }
        if (i == 2) {
            return 2;
        }
        if (i == 4) {
            return 4;
        }
        if (i == 8) {
            return 8;
        }
        if (i != 16) {
            return i != 32 ? 0 : 32;
        }
        return 16;
    }

    class ConfigListener extends ConfigurationListener {
        private ConfigListener() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.config.base.ConfigurationListener
        public void onImsConfigurationChanged(int i) {
            if (i == 26 || i == 27 || i == 66) {
                if (i == 66 || ImsRegistrationTracker.this.isVoWifiCapabilitySupportedWhenWifiOnlyOrPreferredInRoaming()) {
                    ImsRegistrationTracker.logi("onImsConfigurationChanged:: changed item" + i);
                    ImsRegistrationTracker.this.mLocalLog.log("ImsConfiguration Changed=" + ConfigUtils.getProvisioningItem(i));
                    IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = ImsRegistrationTracker.this.createCapabilityPairsFromCapabilities();
                    if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
                        ImsRegistrationTracker.this.mRegTracker.changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
                    }
                }
            }
        }
    }

    public ImsRegistrationTracker(IContext iContext, ImsRegistrationImpl imsRegistrationImpl) {
        this.mContext = iContext;
        this.mRegImpl = imsRegistrationImpl;
        imsRegistrationImpl.setRegistrationTracker(this);
        initialize();
    }

    public IAosRegistrationListener.NetworkType getRegisteredNetworkType() {
        RegTracker regTracker = this.mRegTracker;
        if (regTracker != null) {
            return regTracker.getNetworkType();
        }
        return IAosRegistrationListener.NetworkType.NONE;
    }

    public void setCapabilityUpdateListener(CapabilityUpdateListener capabilityUpdateListener) {
        this.mRegTracker.setListener(capabilityUpdateListener);
    }

    public boolean isRegistered() {
        return this.mFeatures != 0;
    }

    public boolean isCallRegistered() {
        return isCallVoiceRegistered() || isCallVideoRegistered();
    }

    public boolean isCallVideoRegistered() {
        return (this.mFeatures & 2) != 0;
    }

    public boolean isCallVoiceRegistered() {
        return (this.mFeatures & 1) != 0;
    }

    public boolean isSmsRegistered() {
        return (this.mFeatures & 32) != 0;
    }

    public boolean isCallVoiceAndVideoRegistered() {
        return isCallVoiceRegistered() && isCallVideoRegistered();
    }

    public void refreshCallRegistrationState() {
        this.mRegTracker.clear();
        cleanup();
        initialize();
        this.mRegTracker.init();
    }

    public void setRegistrationFeatureListener(IRegistrationFeatureListener iRegistrationFeatureListener) {
        synchronized (this) {
            if (iRegistrationFeatureListener != null) {
                try {
                    this.mFeatureListener = iRegistrationFeatureListener;
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFeatureCapabilities() {
        synchronized (this) {
            try {
                IRegistrationFeatureListener iRegistrationFeatureListener = this.mFeatureListener;
                if (iRegistrationFeatureListener != null) {
                    iRegistrationFeatureListener.onRegistrationFeatureChanged();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAvailableCapabilities(int i) {
        int i2;
        int i3 = 0;
        if (isCallVoiceRegistered()) {
            i2 = 1;
            if ((i & 1) == 0) {
                i2 = 0;
                i3 = 1;
            }
        } else {
            i2 = 0;
        }
        if (isCallVideoRegistered()) {
            if ((i & 2) != 0) {
                i2 |= 2;
            } else {
                i3 |= 2;
            }
        }
        if (isSmsRegistered()) {
            if ((i & 32) != 0) {
                i2 |= 8;
            } else {
                i3 |= 8;
            }
        }
        if (i2 == 0 && i3 == 0) {
            return;
        }
        synchronized (this) {
            try {
                IRegistrationFeatureListener iRegistrationFeatureListener = this.mFeatureListener;
                if (iRegistrationFeatureListener != null) {
                    iRegistrationFeatureListener.onAvailableFeatureChanged(i2, i3);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void updateSipDelegateRegistration() {
        this.mRegTracker.updateSipDelegateRegistration();
    }

    public void triggerSipDelegateDeregistration() {
        this.mRegTracker.triggerSipDelegateDeregistration();
    }

    public void triggerFullNetworkRegistration(int i, String str) {
        this.mRegTracker.triggerFullNetworkRegistration(i, str);
    }

    public void changeCapabilities(List list, List list2) {
        logi("changeCapabilities::enabledCaps " + list + " disabledCaps " + list2);
        if (list2 != null) {
            for (int i = 0; i < list2.size(); i++) {
                CapabilityChangeRequest.CapabilityPair capabilityPair = (CapabilityChangeRequest.CapabilityPair) list2.get(i);
                for (int i2 = 0; i2 < this.mCapabilities.size(); i2++) {
                    Pair pair = (Pair) this.mCapabilities.get(i2);
                    if (((Integer) pair.first).intValue() == capabilityPair.getRadioTech() && ((Integer) pair.second).intValue() == capabilityPair.getCapability()) {
                        logi("Remove disabledCapabilities::NetworkType " + capabilityPair.getRadioTech() + " Capability " + capabilityPair.getCapability());
                        this.mCapabilities.remove(pair);
                        break;
                    }
                }
            }
        }
        if (list != null) {
            for (int i3 = 0; i3 < list.size(); i3++) {
                CapabilityChangeRequest.CapabilityPair capabilityPair2 = (CapabilityChangeRequest.CapabilityPair) list.get(i3);
                boolean z = false;
                for (int i4 = 0; i4 < this.mCapabilities.size(); i4++) {
                    Pair pair2 = (Pair) this.mCapabilities.get(i4);
                    if (((Integer) pair2.first).intValue() == capabilityPair2.getRadioTech() && ((Integer) pair2.second).intValue() == capabilityPair2.getCapability()) {
                        z = true;
                    }
                }
                if (!z) {
                    this.mCapabilities.add(new Pair(Integer.valueOf(capabilityPair2.getRadioTech()), Integer.valueOf(capabilityPair2.getCapability())));
                }
            }
        }
        IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = createCapabilityPairsFromCapabilities();
        RegTracker regTracker = this.mRegTracker;
        if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
            regTracker.changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
        } else {
            regTracker.changeCapabilities(new IAosRegistration.CapabilityPairs());
        }
        IDcNetWatcher dcNetWatcher = getDcNetWatcher(this.mContext.getSlotId());
        if (dcNetWatcher != null) {
            dcNetWatcher.notifyImsCapabilities(this.mCapabilities);
        }
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("Registration:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("registered=" + IAosRegistrationListener.FeatureTagMask.toString(this.mFeatures));
        indentingPrintWriter.println("networkType=" + getRegisteredNetworkType());
        indentingPrintWriter.println("Most recent logs:");
        indentingPrintWriter.increaseIndent();
        this.mLocalLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        AosFactory.getInstance().dump(this.mContext.getSlotId(), indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
    }

    protected IAosRegistration getIAosRegistration(int i) {
        return AosFactory.getInstance().getAosRegistration(i);
    }

    protected ConfigInterface getConfigInterface(int i) {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
    }

    protected IDcNetWatcher getDcNetWatcher(int i) {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, i);
    }

    protected ImsStackRegistry.ImsServiceListener getImsServiceListener() {
        return this.mRegTracker;
    }

    protected MmTelFeatureRegistry getMmTelFeatureRegistry(int i) {
        return ImsServiceRegistry.getInstance(i).getMmTelFeatureRegistry();
    }

    protected void updateFeatures(int i) {
        this.mRegTracker.updateFeatures(i);
    }

    protected void updateNetworkType(IAosRegistrationListener.NetworkType networkType) {
        this.mRegTracker.updateNetworkType(networkType);
    }

    protected IAosRegistration.CapabilityPairs createCapabilityPairsFromCapabilities() {
        IAosRegistration.CapabilityPairs capabilityPairsCreateSmsCapabilityPairs = createSmsCapabilityPairs();
        if (this.mCapabilities.isEmpty() && capabilityPairsCreateSmsCapabilityPairs == null) {
            return null;
        }
        if (capabilityPairsCreateSmsCapabilityPairs == null) {
            capabilityPairsCreateSmsCapabilityPairs = new IAosRegistration.CapabilityPairs();
        }
        boolean booleanCarrierConfig = getBooleanCarrierConfig("ignore_data_enabled_changed_for_video_calls");
        for (int i = 0; i < this.mCapabilities.size(); i++) {
            Pair pair = (Pair) this.mCapabilities.get(i);
            IAosRegistrationListener.NetworkType networkTypeConvertToAosNetworkType = convertToAosNetworkType(((Integer) pair.first).intValue());
            int iConvertToAosCapability = convertToAosCapability(((Integer) pair.second).intValue());
            IAosRegistrationListener.NetworkType networkType = IAosRegistrationListener.NetworkType.IWLAN;
            if (networkTypeConvertToAosNetworkType != networkType || iConvertToAosCapability != 1 || !isVoWifiCapabilitySupportedWhenWifiOnlyOrPreferredInRoaming() || !isVoiceRoaming() || !isCellularPreferredMode()) {
                if (!booleanCarrierConfig && !isMobileDataEnabled() && iConvertToAosCapability == 2 && networkTypeConvertToAosNetworkType != networkType) {
                    logi("Mobile data is off :: ignoring video capability");
                } else {
                    capabilityPairsCreateSmsCapabilityPairs.addCapability(networkTypeConvertToAosNetworkType, Integer.valueOf(iConvertToAosCapability));
                    if (iConvertToAosCapability == 1 && isRttSupported()) {
                        ImsLog.d("Add text Capability");
                        capabilityPairsCreateSmsCapabilityPairs.addCapability(networkTypeConvertToAosNetworkType, 2048);
                    }
                }
            }
        }
        if (getBooleanCarrierConfig("imswfc.video_over_wifi_supported_without_voice_bool") && isVtEnabled()) {
            ImsLog.d("Add Capability - IWLAN-VIDEO when WFC-OFF");
            capabilityPairsCreateSmsCapabilityPairs.addCapability(IAosRegistrationListener.NetworkType.IWLAN, 2);
        }
        logi("Final Capabilities" + capabilityPairsCreateSmsCapabilityPairs);
        return capabilityPairsCreateSmsCapabilityPairs;
    }

    protected void initialize() {
        MmTelFeatureRegistry mmTelFeatureRegistry;
        if (this.mConfigListener == null) {
            ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
            ImsConfigImpl config = serviceRecord != null ? serviceRecord.getConfig() : null;
            if (config != null) {
                ConfigListener configListener = new ConfigListener();
                this.mConfigListener = configListener;
                config.addListener(configListener);
            }
        }
        addNetWatcherListener();
        if (!getBooleanCarrierConfig("ignore_data_enabled_changed_for_video_calls")) {
            registerDataRoamingSettingObserver();
        }
        if (getBooleanCarrierConfig("imswfc.video_over_wifi_supported_without_voice_bool")) {
            if (this.mMmTelFeatureListener == null && (mmTelFeatureRegistry = getMmTelFeatureRegistry(this.mContext.getSlotId())) != null) {
                MmTelFeatureListener mmTelFeatureListener = new MmTelFeatureListener();
                this.mMmTelFeatureListener = mmTelFeatureListener;
                mmTelFeatureRegistry.addListener(mmTelFeatureListener);
            }
            if (this.mCarrierConfigListener == null) {
                ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
                if (configInterface != null) {
                    CarrierConfigListener carrierConfigListener = new CarrierConfigListener();
                    this.mCarrierConfigListener = carrierConfigListener;
                    configInterface.addListener(carrierConfigListener);
                }
                queryVtEnabledByPlatform();
            }
        }
    }

    protected void cleanup() {
        if (this.mConfigListener != null) {
            ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
            ImsConfigImpl config = serviceRecord != null ? serviceRecord.getConfig() : null;
            if (config != null) {
                config.removeListener(this.mConfigListener);
            }
            this.mConfigListener = null;
        }
        removeNetWatcherListener();
        if (this.mDataRoamingSettingObserver != null) {
            AppContext.getInstance().getContentProviderProxy().getGlobalSettings().unregisterContentObserver(this.mDataRoamingSettingObserver);
            this.mDataRoamingSettingObserver = null;
        }
        if (this.mMmTelFeatureListener != null) {
            MmTelFeatureRegistry mmTelFeatureRegistry = getMmTelFeatureRegistry(this.mContext.getSlotId());
            if (mmTelFeatureRegistry != null) {
                mmTelFeatureRegistry.removeListener(this.mMmTelFeatureListener);
            }
            this.mMmTelFeatureListener = null;
        }
        if (this.mCarrierConfigListener != null) {
            ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
            if (configInterface != null) {
                configInterface.removeListener(this.mCarrierConfigListener);
            }
            this.mCarrierConfigListener = null;
        }
    }

    private IAosRegistration.CapabilityPairs createSmsCapabilityPairs() {
        if (!getBooleanCarrierConfig("imssms.sms_over_ims_supported_bool")) {
            return null;
        }
        int[] smsSupportedRats = getSmsSupportedRats();
        if (smsSupportedRats.length <= 0) {
            return null;
        }
        IAosRegistration.CapabilityPairs capabilityPairs = new IAosRegistration.CapabilityPairs();
        for (int i : smsSupportedRats) {
            if (i == 3) {
                capabilityPairs.addCapability(IAosRegistrationListener.NetworkType.LTE, 8);
            } else if (i == 2) {
                capabilityPairs.addCapability(IAosRegistrationListener.NetworkType.UTRAN, 8);
            } else if (i == 6) {
                capabilityPairs.addCapability(IAosRegistrationListener.NetworkType.NR, 8);
            } else if (i == 5 && (!isRoaming() || getBooleanCarrierConfig("imssms.support_sms_capability_in_wifi_roaming_bool"))) {
                capabilityPairs.addCapability(IAosRegistrationListener.NetworkType.IWLAN, 8);
            }
        }
        logi("createSmsCapabilityPairs" + capabilityPairs);
        return capabilityPairs;
    }

    private boolean getBooleanCarrierConfig(String str) {
        ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        return carrierConfig != null && carrierConfig.getBoolean(str);
    }

    private boolean isVtEnabled() {
        return this.mIsVtSupportedByPlatform && isVtEnabledByUser();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queryVtEnabledByPlatform() {
        this.mContext.getDefaultHandler().post(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$queryVtEnabledByPlatform$2();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$queryVtEnabledByPlatform$2() {
        SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getImsMmTelManagerProxy(MSimUtils.getSubId(this.mContext.getSlotId()));
        if (imsMmTelManagerProxy == null) {
            return;
        }
        imsMmTelManagerProxy.isSupported(2, 2, new Executor() { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                this.f$0.lambda$queryVtEnabledByPlatform$0(runnable);
            }
        }, new Consumer() { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$queryVtEnabledByPlatform$1((Boolean) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$queryVtEnabledByPlatform$0(Runnable runnable) {
        this.mContext.getDefaultHandler().post(runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$queryVtEnabledByPlatform$1(Boolean bool) {
        boolean z = bool != null && bool.booleanValue();
        if (this.mIsVtSupportedByPlatform == z) {
            return;
        }
        logi("VtSupportedByPlatform changed to: " + z);
        this.mIsVtSupportedByPlatform = z;
    }

    private boolean isVtEnabledByUser() {
        MmTelFeatureRegistry mmTelFeatureRegistry = getMmTelFeatureRegistry(this.mContext.getSlotId());
        if (mmTelFeatureRegistry != null) {
            return mmTelFeatureRegistry.isVtSettingEnabled();
        }
        return false;
    }

    private boolean isRttSupported() {
        ImsConfigImpl config;
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
        if (serviceRecord == null || (config = serviceRecord.getConfig()) == null || config.getConfigInt(66) != 1) {
            return false;
        }
        if (isRoaming()) {
            return getBooleanCarrierConfig("rtt_supported_while_roaming_bool");
        }
        return true;
    }

    private boolean isCellularPreferredMode() {
        ImsConfigImpl config;
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
        if (serviceRecord == null || (config = serviceRecord.getConfig()) == null) {
            return false;
        }
        return config.getConfigInt(26) == 0 || config.getConfigInt(27) == 1;
    }

    private boolean isMobileDataEnabled() {
        TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(this.mContext.getSubId());
        if (isRoaming()) {
            return telephonyManagerProxy.isDataRoamingEnabled() && telephonyManagerProxy.isDataEnabled();
        }
        return telephonyManagerProxy.isDataEnabled();
    }

    private boolean isVoiceRoaming() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher(this.mContext.getSlotId());
        if (dcNetWatcher != null) {
            return dcNetWatcher.isVoiceRoaming();
        }
        return false;
    }

    private boolean isRoaming() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher(this.mContext.getSlotId());
        if (dcNetWatcher != null) {
            return dcNetWatcher.isRoaming();
        }
        return false;
    }

    private int[] getSmsSupportedRats() {
        ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        int[] intArray = carrierConfig != null ? carrierConfig.getIntArray("imssms.sms_over_ims_supported_rats_int_array") : null;
        return intArray != null ? intArray : new int[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isVoWifiCapabilitySupportedWhenWifiOnlyOrPreferredInRoaming() {
        ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        return carrierConfig != null && carrierConfig.getBoolean("imswfc.support_vowifi_capability_when_wifi_only_or_preferred_in_roaming_bool");
    }

    private void registerDataRoamingSettingObserver() {
        if (this.mDataRoamingSettingObserver != null) {
            return;
        }
        this.mDataRoamingSettingObserver = new ContentObserver(this.mContext.getDefaultHandler()) { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                ImsRegistrationTracker.this.mLocalLog.log("DataRoamingSetting changed=" + z);
                IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = ImsRegistrationTracker.this.createCapabilityPairsFromCapabilities();
                if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
                    ImsRegistrationTracker.this.mRegTracker.changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
                }
            }
        };
        AppContext.getInstance().getContentProviderProxy().getGlobalSettings().registerContentObserver("data_roaming", this.mDataRoamingSettingObserver);
    }

    public void onDeregistrationTriggered(int i) {
        logi("DeregistrationTriggered :: request from framework" + i);
        this.mLocalLog.log("DeregistrationTriggered :: request from framework=" + IAosRegistration.Cause.of(i));
        this.mRegTracker.controlRegistration(i);
    }

    private IAosRegistrationListener.NetworkType convertToAosNetworkType(int i) {
        if (i == 0) {
            return IAosRegistrationListener.NetworkType.LTE;
        }
        if (i == 1) {
            return IAosRegistrationListener.NetworkType.IWLAN;
        }
        if (i == 2) {
            return IAosRegistrationListener.NetworkType.CROSS_SIM;
        }
        if (i == 3) {
            return IAosRegistrationListener.NetworkType.NR;
        }
        return IAosRegistrationListener.NetworkType.NONE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    private void addNetWatcherListener() {
        IDcNetWatcher dcNetWatcher;
        if (this.mNetWatcherListener != null || (dcNetWatcher = getDcNetWatcher(this.mContext.getSlotId())) == null) {
            return;
        }
        NetWatcherListener netWatcherListener = new NetWatcherListener();
        this.mNetWatcherListener = netWatcherListener;
        dcNetWatcher.addListener(netWatcherListener);
    }

    private void removeNetWatcherListener() {
        if (this.mNetWatcherListener != null) {
            IDcNetWatcher dcNetWatcher = getDcNetWatcher(this.mContext.getSlotId());
            if (dcNetWatcher != null) {
                dcNetWatcher.removeListener(this.mNetWatcherListener);
            }
            this.mNetWatcherListener = null;
        }
    }

    class CarrierConfigListener implements ConfigInterface.Listener {
        private CarrierConfigListener() {
        }

        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsRegistrationTracker.this.queryVtEnabledByPlatform();
        }
    }

    class MmTelFeatureListener implements MmTelFeatureRegistry.Listener {
        private MmTelFeatureListener() {
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onVtSettingChanged() {
            ImsRegistrationTracker.this.mContext.getDefaultHandler().post(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$MmTelFeatureListener$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onVtSettingChanged$0();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onVtSettingChanged$0() {
            IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = ImsRegistrationTracker.this.createCapabilityPairsFromCapabilities();
            if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
                ImsRegistrationTracker.this.mRegTracker.changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
            }
        }
    }

    class NetWatcherListener implements IDcNetWatcher.Listener {
        private NetWatcherListener() {
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onRoamingStateChanged(final boolean z) {
            ImsRegistrationTracker.this.mContext.getDefaultHandler().post(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$NetWatcherListener$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRoamingStateChanged$0(z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onRoamingStateChanged$0(boolean z) {
            ImsRegistrationTracker.this.mLocalLog.log("RoamingStateChanged: roaming=" + z);
            IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = ImsRegistrationTracker.this.createCapabilityPairsFromCapabilities();
            if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
                ImsRegistrationTracker.this.mRegTracker.changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
            }
        }
    }

    class RegTracker implements IAosRegistrationListener, ImsStackRegistry.ImsServiceListener {
        private SparseArray mFeatureTags;
        private IAosRegistrationListener.NetworkType mNetworkType;
        private CapabilityUpdateListener mListener = null;
        private IAosRegistration mAosReg = null;

        private int convertToTelephonyCapability(int i) {
            if (i == 1) {
                return 1;
            }
            if (i == 2) {
                return 2;
            }
            if (i == 4) {
                return 4;
            }
            if (i == 8) {
                return 8;
            }
            if (i != 16) {
                return i != 32 ? 0 : 32;
            }
            return 16;
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdated(IAosRegistration.CapabilityPairs capabilityPairs) {
        }

        public RegTracker() {
            init();
        }

        public void clear() {
            this.mNetworkType = IAosRegistrationListener.NetworkType.LTE;
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration != null) {
                iAosRegistration.removeListener(this);
            }
            ImsStackRegistry.removeImsServiceListener(this);
        }

        public void init() {
            this.mNetworkType = IAosRegistrationListener.NetworkType.LTE;
            ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
            this.mAosReg = imsRegistrationTracker.getIAosRegistration(imsRegistrationTracker.mContext.getSlotId());
            ImsStackRegistry.addImsServiceListener(this);
            initFeatureTags();
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration == null) {
                ImsRegistrationTracker.logi("ImsRegistrationTracker AosReg null");
            } else {
                iAosRegistration.addListener(this);
            }
        }

        public void setListener(CapabilityUpdateListener capabilityUpdateListener) {
            this.mListener = capabilityUpdateListener;
        }

        public IAosRegistrationListener.NetworkType getNetworkType() {
            return this.mNetworkType;
        }

        public boolean updateNetworkType(IAosRegistrationListener.NetworkType networkType) {
            if (this.mNetworkType == networkType) {
                return false;
            }
            ImsRegistrationTracker.logi("RegTracker :: networkType - " + this.mNetworkType.toString() + " >> " + networkType.toString() + "; phoneId=" + ImsRegistrationTracker.this.mContext.getPhoneId());
            this.mNetworkType = networkType;
            return true;
        }

        public boolean updateFeatures(int i) {
            if (ImsRegistrationTracker.this.mFeatures == i) {
                return false;
            }
            ImsRegistrationTracker.logi("RegTracker :: Features - " + ImsRegistrationTracker.this.mFeatures + String.format("0x%08X", Integer.valueOf(i)) + "; phoneId=" + ImsRegistrationTracker.this.mContext.getPhoneId());
            ImsRegistrationTracker.this.mFeatures = i;
            return true;
        }

        public void updateSipDelegateRegistration() {
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration != null) {
                iAosRegistration.updateSipDelegateRegistration();
            }
        }

        public void triggerSipDelegateDeregistration() {
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration != null) {
                iAosRegistration.triggerSipDelegateDeregistration();
            }
        }

        public void triggerFullNetworkRegistration(int i, String str) {
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration != null) {
                iAosRegistration.triggerFullNetworkRegistration(i, str);
            }
        }

        public void changeCapabilities(IAosRegistration.CapabilityPairs capabilityPairs) {
            IAosRegistration iAosRegistration = this.mAosReg;
            if (iAosRegistration != null) {
                iAosRegistration.changeCapabilities(capabilityPairs);
            }
        }

        public void controlRegistration(int i) {
            this.mAosReg.controlRegistration(IAosRegistration.RequestType.STOP, IAosRegistration.Pcscf.CURRENT, IAosRegistration.Cause.of(i));
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistered(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
            ImsRegistrationTracker.logi("ImsRegistrationTracker notifyRegistered");
            int iConvertToTelephonyNetworkType = convertToTelephonyNetworkType(networkType);
            boolean zIsEmpty = set.isEmpty();
            ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
            if (zIsEmpty) {
                imsRegistrationTracker.mRegImpl.notifyRegistered(i, iConvertToTelephonyNetworkType, makeFeatureTags(i2));
            } else {
                imsRegistrationTracker.mRegImpl.notifyRegistered(i, iConvertToTelephonyNetworkType, set);
            }
            if (i == 0) {
                boolean zUpdateNetworkType = updateNetworkType(networkType);
                boolean zUpdateFeatures = updateFeatures(i2);
                if (zUpdateNetworkType || zUpdateFeatures) {
                    ImsRegistrationTracker.this.updateFeatureCapabilities();
                }
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistering(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
            ImsRegistrationTracker.logi("ImsRegistrationTracker notifyRegistering");
            int iConvertToTelephonyNetworkType = convertToTelephonyNetworkType(networkType);
            boolean zIsEmpty = set.isEmpty();
            ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
            if (zIsEmpty) {
                imsRegistrationTracker.mRegImpl.notifyRegistering(i, iConvertToTelephonyNetworkType, makeFeatureTags(i2));
            } else {
                imsRegistrationTracker.mRegImpl.notifyRegistering(i, iConvertToTelephonyNetworkType, set);
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistered(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str, int i2) {
            ImsRegistrationTracker.logi("ImsRegistrationTracker notifyDeregistered - type=" + i + ", network=" + networkType.toString() + ", reason =" + reasonCode.toString() + ", message =" + str + ", dataFailCause =" + i2);
            ImsRegistrationTracker.this.mRegImpl.notifyDeregistered(i, convertToTelephonyNetworkType(networkType), reasonCode, str, i2);
            if (i == 0) {
                boolean zUpdateNetworkType = updateNetworkType(IAosRegistrationListener.NetworkType.NONE);
                boolean zUpdateFeatures = updateFeatures(0);
                if (zUpdateNetworkType || zUpdateFeatures) {
                    ImsRegistrationTracker.this.updateFeatureCapabilities();
                }
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistering(int i) {
            if (i != 0) {
                ImsRegistrationTracker.logi("notifyDeregistering is ignored");
            } else if (updateFeatures(0)) {
                ImsRegistrationTracker.this.updateFeatureCapabilities();
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyTechnologyChangeFailed(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str) {
            ImsRegistrationTracker.this.mRegImpl.notifyTechnologyChangeFailed(i, convertToTelephonyNetworkType(networkType), reasonCode, str);
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyAssociatedUriChanged(Uri[] uriArr) {
            ImsRegistrationTracker.this.mRegImpl.notifyAssociatedUriChanged(uriArr);
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdateFailed(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
            if (this.mListener != null) {
                int iConvertToTelephonyNetworkType = convertToTelephonyNetworkType(networkType);
                this.mListener.onCapabilitiesUpdateFailed(convertToTelephonyCapability(i), iConvertToTelephonyNetworkType, -1);
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyImsFeatureChanged(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
            ImsRegistrationTracker.logi("notifyImsFeatureChanged: type=" + i + ", network=" + networkType.toString() + ", features=" + i2);
            if (i == 0 && ImsRegistrationTracker.this.mFeatures != i2 && networkType.equals(this.mNetworkType)) {
                ImsRegistrationTracker.this.updateAvailableCapabilities(i2);
            }
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegEventStateChanged(int i, Set set) {
            ImsRegistrationTracker.logi("notifyRegEventStateChanged: statusCode=" + i + ", size of impus=" + set.size());
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, ImsRegistrationTracker.this.mContext.getSlotId());
            UsatInterface usatInterface = simInterface != null ? simInterface.getUsatInterface() : null;
            if (usatInterface == null || !isUsatRegEventDownloadRequired(simInterface, usatInterface)) {
                return;
            }
            UsatBasedRegEvent usatBasedRegEvent = new UsatBasedRegEvent(this);
            Usat$RegEventDownloadCommand usat$RegEventDownloadCommandCreateRegEventDownloadCommand = usatInterface.createRegEventDownloadCommand(i, set, usatBasedRegEvent);
            usatBasedRegEvent.mRegEventDownloadCmd = usat$RegEventDownloadCommandCreateRegEventDownloadCommand;
            usatInterface.sendCommand(usat$RegEventDownloadCommandCreateRegEventDownloadCommand);
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStarted(int i) {
            ImsRegistrationTracker.logi("onImsServiceStarted: slotId=" + i + ", mySlotId=" + ImsRegistrationTracker.this.mContext.getSlotId());
            if (i != ImsRegistrationTracker.this.mContext.getSlotId()) {
                return;
            }
            ImsRegistrationTracker.this.initialize();
            if (this.mAosReg == null) {
                ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
                IAosRegistration iAosRegistration = imsRegistrationTracker.getIAosRegistration(imsRegistrationTracker.mContext.getSlotId());
                this.mAosReg = iAosRegistration;
                if (iAosRegistration != null) {
                    iAosRegistration.addListener(this);
                    IAosRegistration.CapabilityPairs capabilityPairsCreateCapabilityPairsFromCapabilities = ImsRegistrationTracker.this.createCapabilityPairsFromCapabilities();
                    if (capabilityPairsCreateCapabilityPairsFromCapabilities != null) {
                        changeCapabilities(capabilityPairsCreateCapabilityPairsFromCapabilities);
                    }
                }
            }
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStopped(int i) {
            ImsRegistrationTracker.logi("onImsServiceStopped: slotId=" + i);
            if (i != ImsRegistrationTracker.this.mContext.getSlotId()) {
                return;
            }
            if (ImsRegistrationTracker.this.isRegistered()) {
                notifyDeregistered();
            }
            ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
            if (imsRegistrationTracker.getIAosRegistration(imsRegistrationTracker.mContext.getSlotId()) != null) {
                this.mAosReg.removeListener(this);
            }
            this.mAosReg = null;
            ImsRegistrationTracker.this.cleanup();
        }

        private void notifyDeregistered() {
            ImsRegistrationTracker.logi("notifyDeregistered: slotId=" + ImsRegistrationTracker.this.mContext.getSlotId());
            ImsRegistrationTracker.this.mRegImpl.notifyDeregistered(0, convertToTelephonyNetworkType(getNetworkType()), IAosRegistrationListener.ReasonCode.UNSPECIFIED, null, 0);
            updateNetworkType(IAosRegistrationListener.NetworkType.NONE);
            updateFeatures(0);
        }

        private boolean isUsatRegEventDownloadRequired(SimInterface simInterface, UsatInterface usatInterface) {
            int i;
            ImsRegistrationTracker imsRegistrationTracker = ImsRegistrationTracker.this;
            ConfigInterface configInterface = imsRegistrationTracker.getConfigInterface(imsRegistrationTracker.mContext.getSlotId());
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            if (carrierConfig == null || (i = carrierConfig.getInt("ims.usat_reg_event_download_policy_int")) == 0) {
                return false;
            }
            if (i == 1) {
                return true;
            }
            if (i != 2) {
                return i == 3 && usatInterface.isInSetupEventList(23) && !simInterface.getUiccIari().isEmpty();
            }
            return usatInterface.isInSetupEventList(23);
        }

        private int convertToTelephonyNetworkType(IAosRegistrationListener.NetworkType networkType) {
            int i = AnonymousClass2.$SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[networkType.ordinal()];
            if (i == 1) {
                return 0;
            }
            if (i == 2) {
                return 1;
            }
            if (i != 3) {
                return i != 4 ? -1 : 3;
            }
            return 2;
        }

        private Set makeFeatureTags(int i) {
            ImsRegistrationTracker.logi("ImsRegistrationTracker makeFeatureTags: ".concat(String.format("0x%08X", Integer.valueOf(i))));
            ArraySet arraySet = new ArraySet();
            for (int i2 = 0; i2 < this.mFeatureTags.size(); i2++) {
                if ((this.mFeatureTags.keyAt(i2) & i) != 0) {
                    arraySet.add((String) this.mFeatureTags.valueAt(i2));
                }
            }
            return arraySet;
        }

        private void initFeatureTags() {
            SparseArray sparseArray = new SparseArray();
            this.mFeatureTags = sparseArray;
            sparseArray.put(1, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.mmtel\"");
            this.mFeatureTags.put(2, "video");
            this.mFeatureTags.put(4, "text");
            this.mFeatureTags.put(8, "+g.3gpp.nw-init-ussi");
            this.mFeatureTags.put(16, "+g.3gpp.verstat");
            this.mFeatureTags.put(32, "+g.3gpp.smsip");
            this.mFeatureTags.put(64, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.msg,urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.largemsg,urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.deferred\";+g.gsma.rcs.cpm.pager-large");
            this.mFeatureTags.put(128, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcse.im\"");
            this.mFeatureTags.put(256, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.session\"");
            this.mFeatureTags.put(512, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.fthttp\"");
            this.mFeatureTags.put(1024, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.ftsms\"");
            this.mFeatureTags.put(2048, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.callcomposer\"");
            this.mFeatureTags.put(4096, "+g.gsma.callcomposer");
            this.mFeatureTags.put(8192, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.callunanswered\"");
            this.mFeatureTags.put(16384, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.sharedmap\"");
            this.mFeatureTags.put(32768, "+g.3gpp.icsi-ref=\"urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.sharedsketch\"");
            this.mFeatureTags.put(65536, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.geopush\"");
            this.mFeatureTags.put(131072, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.geosms\"");
            this.mFeatureTags.put(262144, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.chatbot\"");
            this.mFeatureTags.put(524288, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.chatbot.sa\"");
            this.mFeatureTags.put(1048576, "+g.gsma.rcs.botversion=\"#=1\"");
            this.mFeatureTags.put(2097152, "+g.gsma.rcs.botversion=\"#=1,#=2\"");
            this.mFeatureTags.put(4194304, "+g.gsma.rcs.isbot");
            this.mFeatureTags.put(8388608, "+g.3gpp.iari-ref=\"urn%3Aurn-7%3A3gpp-application.ims.iari.rcse.dp\"");
        }

        class UsatBasedRegEvent implements Usat$Listener {
            public Usat$RegEventDownloadCommand mRegEventDownloadCmd = null;

            @Override // com.android.imsstack.core.agents.Usat$Listener
            public void onCommandResponse(Usat$CommandResponse usat$CommandResponse) {
            }

            UsatBasedRegEvent(RegTracker regTracker) {
            }
        }
    }

    /* JADX INFO: renamed from: com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker$2, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType;

        static {
            int[] iArr = new int[IAosRegistrationListener.NetworkType.values().length];
            $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType = iArr;
            try {
                iArr[IAosRegistrationListener.NetworkType.LTE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[IAosRegistrationListener.NetworkType.IWLAN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[IAosRegistrationListener.NetworkType.CROSS_SIM.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[IAosRegistrationListener.NetworkType.NR.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[IAosRegistrationListener.NetworkType.UTRAN.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$NetworkType[IAosRegistrationListener.NetworkType.NONE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }
}
