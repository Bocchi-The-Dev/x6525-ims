package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface BatteryStateInterface extends IAgent {
    int getBatteryLevel();

    void notifyLowBatteryState(int i);
}
