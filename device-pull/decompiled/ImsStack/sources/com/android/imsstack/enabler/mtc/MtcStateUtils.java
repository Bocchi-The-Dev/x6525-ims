package com.android.imsstack.enabler.mtc;

import android.content.Context;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.internal.enabler.ImsStateStore;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public abstract class MtcStateUtils {
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v1 */
    /* JADX WARN: Type inference failed for: r3v2 */
    /* JADX WARN: Type inference failed for: r3v3, types: [int] */
    /* JADX WARN: Type inference failed for: r3v4, types: [boolean] */
    /* JADX WARN: Type inference failed for: r8v2 */
    /* JADX WARN: Type inference failed for: r8v3 */
    /* JADX WARN: Type inference failed for: r8v4, types: [int] */
    /* JADX WARN: Type inference failed for: r8v7 */
    /* JADX WARN: Type inference failed for: r9v1, types: [com.android.imsstack.internal.enabler.ImsStateStore$MmTelState] */
    public static void initializeState(Context context, int i) {
        ?? r8;
        boolean zIsVoLteProvisioned;
        ImsStateStore.init(i);
        boolean zIsVoLteEnabledByPlatform = ServiceCaps.isVoLteEnabledByPlatform(i);
        boolean zIsWfcEnabledByPlatform = ServiceCaps.isWfcEnabledByPlatform(i);
        boolean zIsVtEnabledByPlatform = ServiceCaps.isVtEnabledByPlatform(i);
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        ?? IsVtProvisioned = 0;
        boolean zIsVoLteProvisioningRequired = carrierConfig != null ? carrierConfig.isVoLteProvisioningRequired() : false;
        boolean z = zIsVoLteProvisioningRequired || zIsVoLteProvisioningRequired;
        logi("initializeState :: slotId=" + i + ", voLteEnabled=" + zIsVoLteEnabledByPlatform + ", wfcEnabled=" + zIsWfcEnabledByPlatform + ", vtEnabled=" + zIsVtEnabledByPlatform + ", voLteProvisioningRequired=" + zIsVoLteProvisioningRequired + ", vtProvisioningRequired=" + zIsVoLteProvisioningRequired);
        ?? mmTelState = ImsStateStore.getMmTelState(i);
        if (zIsVoLteProvisioningRequired) {
            zIsVoLteProvisioned = mmTelState.isVoLteProvisioned();
        } else {
            r8 = zIsVoLteEnabledByPlatform ? 1 : 0;
        }
        if (zIsVoLteProvisioningRequired) {
            r8 = zIsVoLteProvisioned;
            IsVtProvisioned = mmTelState.isVtProvisioned();
        } else if (zIsVtEnabledByPlatform) {
            IsVtProvisioned = 1;
        }
        mmTelState.setProvisioned(r8, IsVtProvisioned, zIsWfcEnabledByPlatform ? 1 : 0);
        if (z) {
            logi("initializeState :: ImsStateSyncRequired");
        }
    }

    public static void initializeImsState(Context context, int i, int i2) {
        if (i >= 0) {
            initializeImsStateInternal(i, i2);
            return;
        }
        if (DeviceConfig.isMultiSimEnabled()) {
            int activeSimCount = DeviceConfig.getActiveSimCount();
            for (int i3 = 0; i3 < activeSimCount; i3++) {
                initializeImsStateInternal(i3, i2);
            }
            return;
        }
        initializeImsStateInternal(0, i2);
    }

    public static int getRegisteredServiceType(Context context, int i) {
        return ImsStateStore.getMmTelState(i).getRegisteredServiceType();
    }

    public static boolean isVtProvisioned(Context context, int i) {
        return ImsStateStore.getMmTelState(i).isVtProvisioned();
    }

    public static void updateCallState(Context context, int i, int i2) {
        logi("updateCallState :: state=" + i2 + ", slotId=" + i);
        ImsStateStore.getCallState(i).setState(i2);
    }

    public static void updateRegState(Context context, int i, int i2) {
        logi("updateRegState :: state=" + i2 + ", slotId=" + i);
        ImsStateStore.getMmTelState(i).setRegisteredServiceType(i2);
    }

    private static void initializeImsStateInternal(int i, int i2) {
        if ((i2 & 2) != 0) {
            ImsStateStore.getCallState(i).init();
        }
        if ((i2 & 1) != 0) {
            ImsStateStore.getRegState(i).init();
            ImsStateStore.getMmTelState(i).setRegisteredServiceType(0);
        }
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
