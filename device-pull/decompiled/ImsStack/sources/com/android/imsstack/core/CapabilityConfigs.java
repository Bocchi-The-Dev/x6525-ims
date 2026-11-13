package com.android.imsstack.core;

import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.config.CarrierConfig;
import java.util.Arrays;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public abstract class CapabilityConfigs {
    public static boolean isNgranSupported(int i) {
        int[] intArray;
        CarrierConfig carrierConfig = getCarrierConfig(i);
        if (carrierConfig == null || (intArray = carrierConfig.getIntArray("ims.supported_rats_int_array")) == null) {
            return false;
        }
        return Arrays.stream(intArray).anyMatch(new IntPredicate() { // from class: com.android.imsstack.core.CapabilityConfigs$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return CapabilityConfigs.$r8$lambda$Wpb_jgbr6Ph2Pz6MKHI_ICBhKpY(i2);
            }
        });
    }

    public static /* synthetic */ boolean $r8$lambda$Wpb_jgbr6Ph2Pz6MKHI_ICBhKpY(int i) {
        return i == 6;
    }

    private static CarrierConfig getCarrierConfig(int i) {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        if (configInterface != null) {
            return configInterface.getCarrierConfig();
        }
        return null;
    }
}
