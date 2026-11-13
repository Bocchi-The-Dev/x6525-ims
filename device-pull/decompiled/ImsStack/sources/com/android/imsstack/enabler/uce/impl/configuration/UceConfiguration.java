package com.android.imsstack.enabler.uce.impl.configuration;

import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class UceConfiguration {
    private CarrierConfig mCarrierConfig;
    private int mSlotId;

    public UceConfiguration(int i) {
        this.mSlotId = i;
    }

    public void init() {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null) {
            CarrierConfig carrierConfig = configInterface.getCarrierConfig();
            this.mCarrierConfig = carrierConfig;
            if (carrierConfig == null) {
                ImsLog.w(this.mSlotId, "mCarrierConfig is null");
                return;
            }
            return;
        }
        ImsLog.w(this.mSlotId, "config is null");
    }

    public boolean isUseExpiredEtag() {
        CarrierConfig carrierConfig = this.mCarrierConfig;
        if (carrierConfig == null) {
            return false;
        }
        return carrierConfig.getBoolean("imsuce.use_expired_etag_bool", false);
    }
}
