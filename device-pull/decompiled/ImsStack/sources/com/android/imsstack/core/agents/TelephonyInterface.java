package com.android.imsstack.core.agents;

import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface TelephonyInterface extends IAgent {
    int getCsCallState();

    int getCsCallStateInOtherSlot();

    String getDeviceSoftwareVersion();

    List getEmergencyNumberList();

    String getImei();

    String getNetworkCountryIso();

    String getNetworkMnc();

    String getNetworkOperator();

    int getNetworkType();

    String getPhoneNumber();

    String getSimCountryIso();

    String getSimMcc();

    String getSimMnc();

    String getSubscriberId();

    int getVoiceNetworkType();

    boolean isEmergencyNumber(String str);

    static String callStateToString(int i) {
        if (i == 1) {
            return "RINGING";
        }
        if (i == 2) {
            return "OFFHOOK";
        }
        return "IDLE";
    }
}
