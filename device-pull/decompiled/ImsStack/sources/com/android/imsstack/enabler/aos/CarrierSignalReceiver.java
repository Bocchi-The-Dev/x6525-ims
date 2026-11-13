package com.android.imsstack.enabler.aos;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class CarrierSignalReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        IAosInfo aosInfo;
        String action = intent.getAction();
        int slotId = getSlotId(intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", -1));
        ImsLog.i("[" + slotId + "]" + ImsLog.lastSubString(action, "."));
        if ("android.telephony.action.CARRIER_SIGNAL_PCO_VALUE".equals(action) && (aosInfo = AosFactory.getInstance().getAosInfo(slotId)) != null) {
            aosInfo.notifyCarrierSignalPcoValueChanged(intent);
        }
    }

    int getSlotId(int i) {
        return MSimUtils.getSlotId(i);
    }
}
