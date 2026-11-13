package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.util.ImsLog;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/* JADX INFO: loaded from: classes.dex */
public class DcSettings implements IDcSettings {
    private final int mSlotId;

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void init(Context context) {
    }

    public DcSettings(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isVopsIgnored() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        return carrierConfig == null || carrierConfig.getBoolean("imsvoice.ignore_vops_for_volte_enable_bool", true);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isImsPdnRequestWithoutMmtelRequired() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        return carrierConfig != null && carrierConfig.getBoolean("ims.request_ims_pdn_without_mmtel_bool", false);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public List getImsSupportedAccessNetworks() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig == null) {
            ImsLog.w(this.mSlotId, "config is null");
            return Collections.EMPTY_LIST;
        }
        int[] intArray = carrierConfig.getIntArray("ims.supported_rats_int_array");
        if (intArray == null) {
            ImsLog.w(this.mSlotId, "supportedRats is null");
            return Collections.EMPTY_LIST;
        }
        return IntStream.of(intArray).boxed().toList();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isCrossSimEnabledByPlatform() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig != null) {
            return carrierConfig.getBoolean("carrier_cross_sim_ims_available_bool", false);
        }
        return false;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isEmergencyCallbackModeSupported() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig != null) {
            return carrierConfig.getBoolean("imsemergency.emergency_callback_mode_supported_bool", false);
        }
        return false;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public int getPreferredIpVersion() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig != null) {
            return carrierConfig.getInt("ims.ims_preferred_iptype_int", 1);
        }
        return 1;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public int getEmergencyPreferredIpVersion() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig != null) {
            return carrierConfig.getInt("imsemergency.epdn_preferred_iptype_int", 1);
        }
        return 1;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isPermanentFailure(EApnType eApnType, int i) {
        int[] intArray;
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig != null && eApnType == EApnType.IMS && (intArray = carrierConfig.getIntArray("ims.permanent_pdn_failure_int_array")) != null) {
            for (int i2 : intArray) {
                if (i2 == i) {
                    ImsLog.w(this.mSlotId, "permanent failure cause " + i);
                    return true;
                }
            }
        }
        return false;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean isCrossStackRedialCause(EApnType eApnType, int i) {
        CarrierConfig carrierConfig;
        int[] intArray;
        if (eApnType != EApnType.EMERGENCY || (carrierConfig = getCarrierConfig(this.mSlotId)) == null || (intArray = carrierConfig.getIntArray("imsemergency.epdn_reject_causes_for_cross_stack_redial_int_array")) == null) {
            return false;
        }
        for (int i2 : intArray) {
            if (i2 == i) {
                ImsLog.w(this.mSlotId, "crossStackRedialCause " + i);
                return true;
            }
        }
        return false;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcSettings
    public boolean disableN1ModeOnImsPduEstablishFailure() {
        CarrierConfig carrierConfig = getCarrierConfig(this.mSlotId);
        if (carrierConfig == null) {
            return false;
        }
        return carrierConfig.getBoolean("ims.disable_n1_mode_on_ims_pdu_establish_failure_bool", false);
    }

    protected IDcNetWatcher getDcNetWatcher(int i) {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, i);
    }

    protected CarrierConfig getCarrierConfig(int i) {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        if (configInterface != null) {
            return configInterface.getCarrierConfig();
        }
        return null;
    }
}
