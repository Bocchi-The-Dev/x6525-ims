package com.android.telephony.qns;

import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class AnspImsPreferModePolicyBuilder extends AccessNetworkSelectionPolicyBuilder {
    static final HashMap sImsPreferModePolicyMap;

    AnspImsPreferModePolicyBuilder(QnsCarrierConfigManager qnsCarrierConfigManager, int i) {
        super(qnsCarrierConfigManager, i);
        this.mLogTag = "QnsAnspImsPrefBuilder";
    }

    static {
        HashMap map = new HashMap();
        sImsPreferModePolicyMap = map;
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 0, 2), new String[]{"Condition:WIFI_AVAILABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 0, 2), new String[]{"Condition:EUTRAN_TOLERABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 1, 2), new String[]{"Condition:WIFI_GOOD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 1, 2), new String[]{"Condition:WIFI_BAD,EUTRAN_TOLERABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 2, 2), new String[]{"Condition:WIFI_GOOD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 2, 2), new String[]{"Condition:WIFI_BAD,EUTRAN_TOLERABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 0, 1, 1), new String[]{"Condition:WIFI_GOOD,CELLULAR_BAD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 0, 1, 1), new String[]{"Condition:CELLULAR_GOOD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 1, 1, 1), new String[]{"Condition:WIFI_GOOD,CELLULAR_BAD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 1, 1, 1), new String[]{"Condition:WIFI_BAD,EUTRAN_TOLERABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 2, 1, 1), new String[]{"Condition:WIFI_GOOD,CELLULAR_BAD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 2, 1, 1), new String[]{"Condition:WIFI_BAD,EUTRAN_TOLERABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 0, 1, 0), new String[]{"Condition:WIFI_GOOD,EUTRAN_BAD", "Condition:WIFI_GOOD,UTRAN_AVAILABLE", "Condition:WIFI_GOOD,GERAN_AVAILABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 0, 1, 0), new String[]{"Condition:EUTRAN_GOOD", "Condition:WIFI_BAD,EUTRAN_TOLERABLE", "Condition:WIFI_BAD,UTRAN_GOOD", "Condition:WIFI_BAD,GERAN_GOOD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 1, 1, 0), new String[]{"Condition:WIFI_GOOD,EUTRAN_BAD", "Condition:WIFI_GOOD,UTRAN_AVAILABLE", "Condition:WIFI_GOOD,GERAN_AVAILABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 1, 1, 0), new String[]{"Condition:EUTRAN_GOOD", "Condition:WIFI_BAD,EUTRAN_TOLERABLE", "Condition:WIFI_BAD,UTRAN_GOOD", "Condition:WIFI_BAD,GERAN_GOOD"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(1, 2, 1, 0), new String[]{"Condition:WIFI_GOOD,EUTRAN_BAD", "Condition:WIFI_GOOD,UTRAN_AVAILABLE", "Condition:WIFI_GOOD,GERAN_AVAILABLE"});
        map.put(new AccessNetworkSelectionPolicyBuilder.AnspKey(0, 2, 1, 0), new String[]{"Condition:EUTRAN_GOOD", "Condition:WIFI_BAD,EUTRAN_TOLERABLE", "Condition:WIFI_BAD,UTRAN_GOOD", "Condition:WIFI_BAD,GERAN_GOOD"});
    }

    @Override // com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder
    protected String[] getPolicyInMap(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        if (preCondition.getPreference() == 2) {
            return (String[]) sImsPreferModePolicyMap.get(new AccessNetworkSelectionPolicyBuilder.AnspKey(i, preCondition.getCallType(), preCondition.getPreference()));
        }
        return (String[]) sImsPreferModePolicyMap.get(new AccessNetworkSelectionPolicyBuilder.AnspKey(i, preCondition.getCallType(), preCondition.getPreference(), preCondition.getCoverage()));
    }

    @Override // com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder
    protected List getSupportAccessNetworkTypes() {
        return List.of(3, 2, 1, 5);
    }
}
