package com.android.imsstack.core;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class StkSetupEventReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int[] intArrayExtra;
        ImsLog.d("onReceive: " + intent);
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, MSimUtils.getSlotId(intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_ID", -1)));
        UsatInterface usatInterface = simInterface != null ? simInterface.getUsatInterface() : null;
        if (usatInterface == null || (intArrayExtra = intent.getIntArrayExtra("android.telephony.extra.SETUP_EVENT_LIST")) == null) {
            return;
        }
        usatInterface.updateSetupEventList(intArrayExtra);
    }
}
