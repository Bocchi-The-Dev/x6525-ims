package com.android.imsstack;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.carrier.CarrierInfo;
import com.android.imsstack.core.carrier.ImsCarrierResolver;
import com.android.imsstack.core.carrier.SimCarrierId;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.imsservice.ImsServiceController;
import com.android.imsstack.test.ImsTestHelper;
import com.android.imsstack.test.ImsTestMode;
import com.android.imsstack.util.ImsUtils;
import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ImsStackMain {
    private IntentReceiver mIntentReceiver;
    private final ServiceLoader mServiceLoader = new ServiceLoader();
    private final SparseArray mSlotState = new SparseArray(2);
    private int mActiveSimCount = 2;

    public void start(Context context) {
        AppContext.init(context);
        Log.init(ImsUtils.hexStringToInt(ImsPrivateProperties.Persistent.get("test_log_options", ImsUtils.IS_USER ? "0x0001000E" : "0x0001000F", 0)), ImsPrivateProperties.Persistent.getBoolean("test_debug_enabled", 0));
        Log.i(this, "start");
        DeviceConfig.init(AppContext.getInstance());
        this.mActiveSimCount = DeviceConfig.getActiveSimCount();
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        for (int i = 0; i < supportedSimCount; i++) {
            ImsPrivateProperties.Ephemeral.removeAll(i);
        }
        IntentReceiver intentReceiver = new IntentReceiver();
        this.mIntentReceiver = intentReceiver;
        intentReceiver.startListening();
        for (int i2 = 0; i2 < supportedSimCount; i2++) {
            this.mSlotState.put(i2, new SlotState(i2));
        }
        AppContext.runTask(new Runnable() { // from class: com.android.imsstack.ImsStackMain$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$start$0();
            }
        }, 0L);
    }

    public void stop() {
        IntentReceiver intentReceiver = this.mIntentReceiver;
        if (intentReceiver != null) {
            intentReceiver.stopListening();
        }
    }

    private SlotState getSlotState(int i) {
        return (SlotState) this.mSlotState.get(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onStart, reason: merged with bridge method [inline-methods] */
    public void lambda$start$0() {
        Log.setDebuggable();
        Log.i(this, "onStart");
        for (int i = 0; i < this.mActiveSimCount; i++) {
            int subId = MSimUtils.getSubId(i);
            int iRefineSimState = refineSimState(getSimState(i, subId));
            if (iRefineSimState == 10 || iRefineSimState == 21 || iRefineSimState == 1) {
                Log.d(this, "SimState: onStart");
                processSimState(i, subId, iRefineSimState);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSimStateChanged(Intent intent) {
        boolean booleanExtra = intent.getBooleanExtra("rebroadcastOnUnlock", false);
        int extraSlotIndex = Sim.getExtraSlotIndex(intent, DeviceConfig.isMultiSimEnabled() ? -1 : 0);
        int extraSubscriptionIndex = Sim.getExtraSubscriptionIndex(intent);
        int simStateFromTelephonySimState = Sim.getSimStateFromTelephonySimState(Sim.getExtraSimState(intent));
        Log.w(this, "handleSimStateChanged: state=" + Sim.stateToString(simStateFromTelephonySimState) + ", slotId=" + extraSlotIndex + ", subId=" + extraSubscriptionIndex + ", userUnlocked=" + booleanExtra);
        if (extraSlotIndex == -1) {
            Log.e(this, "Invalid slotId!!!");
            return;
        }
        int iRefineSimState = refineSimState(simStateFromTelephonySimState);
        if (iRefineSimState == 1 || iRefineSimState == 10 || iRefineSimState == 21) {
            processSimState(extraSlotIndex, extraSubscriptionIndex, iRefineSimState);
            processSimStateForOtherSlots(extraSlotIndex);
        }
    }

    private void processSimStateForOtherSlots(int i) {
        if (this.mActiveSimCount > 1) {
            for (int i2 = 0; i2 < this.mActiveSimCount; i2++) {
                if (i2 != i) {
                    int subId = MSimUtils.getSubId(i2);
                    processSimState(i2, subId, getSimState(i, subId));
                }
            }
        }
    }

    private void processSimState(int i, int i2, int i3) {
        SlotState slotState = getSlotState(i);
        int simState = slotState.getSimState();
        slotState.setSimState(i3);
        if (i3 == 10) {
            if (!isCarrierConfigLoaded(i2)) {
                Log.d(this, "SimState: wait for CarrierConfigChanged on LOADED in slot" + i);
                return;
            }
        } else if (i3 == 1) {
            if (simState == 21 || simState == 10) {
                Log.d(this, "SimState: wait for CarrierConfigChanged on ABSENT in slot" + i);
                return;
            } else {
                String simOperator = ImsPrivateProperties.getSimOperator(i);
                String simCountry = ImsPrivateProperties.getSimCountry(i);
                if (simOperator.isEmpty() || simCountry.isEmpty()) {
                    CarrierInfo.setSimOperatorCountry("OPEN", "", "COM", i);
                }
            }
        }
        boolean zUpdateCarrierId = CarrierInfo.getInstance().updateCarrierId(i);
        Log.i(this, "SimState: carrierChanged=" + zUpdateCarrierId + ", " + slotState.toString());
        AppContext appContext = AppContext.getInstance();
        if (!zUpdateCarrierId) {
            if (slotState.isServiceStarted()) {
                if (slotState.isCarrierConfigChanged()) {
                    Log.d(this, "SimState: carrier-config is changed while running.");
                    ServiceCaps.updateServiceCapabilities(appContext, i, i2);
                    ServiceLoader.updateCarrierConfig(i);
                    ServiceLoader.initUserSettings(i);
                    return;
                }
                return;
            }
            ServiceCaps.updateServiceCapabilities(appContext, i, i2);
            loadConfigAndStartServices(i);
            slotState.setServiceStarted(true);
            return;
        }
        if (slotState.isServiceStarted()) {
            SimCarrierId carrierId = CarrierInfo.getInstance().getCarrierId(i);
            if (i3 == 1 && carrierId.isSimAbsent()) {
                Log.i(this, "SimState: Postpone service restart until SIM is reinserted.");
                return;
            }
            stopServices(i);
        }
        ServiceCaps.updateServiceCapabilities(appContext, i, i2);
        loadConfigAndStartServices(i);
        slotState.setServiceStarted(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCarrierConfigChanged(int i, int i2, int i3, int i4) {
        Log.d(this, "handleCarrierConfigChanged :: slotId=" + i + ", subId=" + i2 + ", carrierId=" + i3 + ", specificCarrierId=" + i4);
        ImsCarrierResolver.Carrier carrierResolveImsCarrier = resolveImsCarrier(i, i3, i4);
        CarrierInfo.setSimOperatorCountry(carrierResolveImsCarrier.getOperator(), carrierResolveImsCarrier.getOperatorSub(), carrierResolveImsCarrier.getCountry(), i);
        if (i == -1) {
            return;
        }
        displayCarrierConfigs(i, i2);
        SlotState slotState = getSlotState(i);
        slotState.setCarrierConfigChanged(true);
        processCarrierConfigState(i, i2);
        slotState.setCarrierConfigChanged(false);
        processCarrierConfigStateForOtherSlots(i);
    }

    private void processCarrierConfigState(int i, int i2) {
        processSimState(i, i2, getSlotState(i).getSimState());
    }

    private void processCarrierConfigStateForOtherSlots(int i) {
        if (this.mActiveSimCount > 1) {
            for (int i2 = 0; i2 < this.mActiveSimCount; i2++) {
                if (i2 != i) {
                    int subId = MSimUtils.getSubId(i2);
                    displayCarrierConfigs(i2, subId);
                    processCarrierConfigState(i2, subId);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMultiSimConfigChanged(Intent intent) {
        int intExtra = intent.getIntExtra("android.telephony.extra.ACTIVE_SIM_SUPPORTED_COUNT", 0);
        Log.d(this, "handleMultiSimConfigChanged :: " + this.mActiveSimCount + " >> " + intExtra);
        if (intExtra > 0) {
            this.mActiveSimCount = intExtra;
        }
    }

    private void loadConfigAndStartServices(int i) {
        if (!this.mServiceLoader.isInitialized()) {
            this.mServiceLoader.initJni();
            this.mServiceLoader.init();
            this.mServiceLoader.start(i);
            startVoLteService(i);
            this.mServiceLoader.startNativeEnabler(i);
            return;
        }
        startServices(i);
    }

    private void startServices(int i) {
        this.mServiceLoader.start(i);
        startVoLteService(i);
        this.mServiceLoader.startNativeEnabler(i);
    }

    private void stopServices(int i) {
        stopVoLteService(i);
        this.mServiceLoader.stop(i);
        this.mServiceLoader.stopNativeEnabler(i);
    }

    private void startVoLteService(int i) {
        Log.i(this, "startVoLteService(" + i + ")");
        ImsServiceController.start(AppContext.getInstance(), i);
        if (ImsTestMode.getInstance().getTestMode(i).isGenericTestMode()) {
            ImsTestHelper.getInstance().init();
        }
    }

    private void stopVoLteService(int i) {
        Log.i(this, "stopVoLteService(" + i + ")");
        if (ImsTestMode.getInstance().getTestMode(i).isGenericTestMode()) {
            ImsTestHelper.getInstance().cleanup();
        }
    }

    private void displayCarrierConfigs(int i, int i2) {
        SystemServiceProxy.CarrierConfigManagerProxy carrierConfigManagerProxy = (SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class);
        PersistableBundle configForSubId = carrierConfigManagerProxy.getConfigForSubId(i2, "carrier_volte_available_bool", "carrier_vt_available_bool", "carrier_wfc_ims_available_bool");
        boolean z = configForSubId.getBoolean("carrier_volte_available_bool");
        boolean z2 = configForSubId.getBoolean("carrier_vt_available_bool");
        boolean z3 = configForSubId.getBoolean("carrier_wfc_ims_available_bool");
        Resources resources = AppContext.getInstance().getResources();
        boolean z4 = resources.getBoolean(android.R.bool.config_displayWhiteBalanceLightModeAllowed);
        boolean z5 = resources.getBoolean(android.R.bool.config_dockBigOverlayWindows);
        boolean z6 = resources.getBoolean(android.R.bool.config_dockedStackDividerFreeSnapMode);
        Log.i(this, "CarrierConfig(" + i + ") - voLteEnabled=" + z + ", vtEnabled=" + z2 + ", wfcEnabled=" + z3 + ", identifiedCarrier=" + carrierConfigManagerProxy.isConfigForIdentifiedCarrier(configForSubId));
        StringBuilder sb = new StringBuilder("Device(");
        sb.append(i);
        sb.append(") - voLteEnabled=");
        sb.append(z4);
        sb.append(", vtEnabled=");
        sb.append(z5);
        sb.append(", wfcEnabled=");
        sb.append(z6);
        Log.i(this, sb.toString());
    }

    private boolean isCarrierConfigLoaded(int i) {
        SystemServiceProxy.CarrierConfigManagerProxy carrierConfigManagerProxy = (SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class);
        return carrierConfigManagerProxy.isConfigForIdentifiedCarrier(carrierConfigManagerProxy.getConfigForSubId(i, "carrier_config_applied_bool"));
    }

    private ImsCarrierResolver.Carrier resolveImsCarrier(int i, int i2, int i3) {
        int i4 = ImsPrivateProperties.Persistent.getInt("test_carrier_id", i);
        int i5 = ImsPrivateProperties.Persistent.getInt("test_specific_carrier_id", i);
        if (i4 > 0) {
            Log.d(this, "resolveImsCarrier: testCarrierId=" + i4 + ", carrierId=" + i2);
            i2 = i4;
        }
        if (i5 > 0) {
            Log.d(this, "resolveImsCarrier: testSpecificCarrierId=" + i5 + ", specificCarrierId=" + i3);
            i3 = i5;
        }
        ImsCarrierResolver.Carrier carrierFromCarrierId = ImsCarrierResolver.getCarrierFromCarrierId(new SimCarrierId.Builder().setCarrierId(i2).setSpecificCarrierId(i3).build());
        Log.d(this, "resolveImsCarrier: " + carrierFromCarrierId.toString());
        return carrierFromCarrierId;
    }

    private static int getSimState(int i, int i2) {
        if (!MSimUtils.isUsableSubId(i2)) {
            i2 = MSimUtils.getSubId(i);
        }
        return Sim.getSimStateFromTelephonySimState(AppContext.getTelephonyManagerProxy(i2).getSimApplicationState());
    }

    private static int refineSimState(int i) {
        if (Sim.getSimCardStateFromTelephonySimState(i) == 1) {
            return 1;
        }
        return i;
    }

    final class SlotState {
        private boolean mCarrierConfigChanged;
        private boolean mServiceStarted;
        private final int mSlotId;
        private int mSimState = -1;
        private int mOldSimState = -1;

        SlotState(int i) {
            this.mSlotId = i;
        }

        public boolean isServiceStarted() {
            return this.mServiceStarted;
        }

        public void setServiceStarted(boolean z) {
            this.mServiceStarted = z;
        }

        public boolean isCarrierConfigChanged() {
            return this.mCarrierConfigChanged;
        }

        public void setCarrierConfigChanged(boolean z) {
            this.mCarrierConfigChanged = z;
        }

        public int getSimState() {
            return this.mSimState;
        }

        public void setSimState(int i) {
            int i2 = this.mSimState;
            if (i2 != i) {
                this.mOldSimState = i2;
                this.mSimState = i;
            }
        }

        public String toString() {
            return "[ SlotState :: slotId=" + this.mSlotId + ", serviceStarted=" + this.mServiceStarted + ", carrierConfigChanged=" + this.mCarrierConfigChanged + ", simState=" + Sim.stateToString(this.mSimState) + ", oldSimState=" + Sim.stateToString(this.mOldSimState) + " ]";
        }
    }

    final class IntentReceiver extends BroadcastReceiver implements CarrierConfigManager.CarrierConfigChangeListener {
        private IntentReceiver() {
        }

        public void startListening() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.telephony.action.SIM_APPLICATION_STATE_CHANGED");
            intentFilter.addAction("android.telephony.action.MULTI_SIM_CONFIG_CHANGED");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter);
            ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).registerCarrierConfigChangeListener(AppContext.getInstance().getMainExecutor(), this);
        }

        public void stopListening() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
            ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).unregisterCarrierConfigChangeListener(this);
        }

        @Override // android.telephony.CarrierConfigManager.CarrierConfigChangeListener
        public void onCarrierConfigChanged(int i, int i2, int i3, int i4) {
            ImsStackMain.this.handleCarrierConfigChanged(i, i2, i3, i4);
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.d(this, "ImsStackApp: " + Log.lastSubString(action, "."));
            if ("android.telephony.action.SIM_APPLICATION_STATE_CHANGED".equals(action)) {
                ImsStackMain.this.handleSimStateChanged(intent);
            } else if ("android.telephony.action.MULTI_SIM_CONFIG_CHANGED".equals(action)) {
                ImsStackMain.this.handleMultiSimConfigChanged(intent);
            }
        }
    }
}
