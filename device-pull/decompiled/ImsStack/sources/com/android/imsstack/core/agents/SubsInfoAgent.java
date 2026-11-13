package com.android.imsstack.core.agents;

import android.content.Context;
import com.android.imsstack.base.ImsPrivateProperties;

/* JADX INFO: loaded from: classes.dex */
public class SubsInfoAgent implements SubsInfoInterface {
    private final int mSlotId;

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
    }

    public SubsInfoAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.SubsInfoInterface
    public boolean isImsEnabled() {
        return !ImsPrivateProperties.Persistent.getBoolean("test_ims_disabled", this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.SubsInfoInterface
    public boolean isIsimEnabled() {
        return ImsPrivateProperties.Persistent.getBoolean("isim_enabled", this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.SubsInfoInterface
    public boolean isTestModeEnabled() {
        return ImsPrivateProperties.Persistent.getBoolean("test_testmode_enabled", this.mSlotId);
    }
}
