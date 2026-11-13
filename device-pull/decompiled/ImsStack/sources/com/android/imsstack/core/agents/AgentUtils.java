package com.android.imsstack.core.agents;

import com.android.imsstack.base.DeviceConfig;

/* JADX INFO: loaded from: classes.dex */
public abstract class AgentUtils {
    public static boolean isAllSimAbsent() {
        int activeSimCount = DeviceConfig.getActiveSimCount();
        for (int i = 0; i < activeSimCount; i++) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, i);
            if ((simInterface != null ? simInterface.getSimCardState() : 1) == 11) {
                if ((simInterface != null ? simInterface.getSimState() : 1) != 1) {
                    return false;
                }
            }
        }
        return true;
    }
}
