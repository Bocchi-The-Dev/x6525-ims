package com.android.telephony.qns;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringTokenizer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
class AccessNetworkSelectionPolicyBuilder {
    static final HashMap sPolicyMap;
    protected final QnsCarrierConfigManager mConfig;
    protected String mLogTag = "QnsAnspBuilder";
    protected final int mNetCapability;

    static {
        HashMap map = new HashMap();
        sPolicyMap = map;
        map.put(new AnspKey(1, 2), new String[]{"Condition:WIFI_GOOD"});
        map.put(new AnspKey(0, 2), new String[]{"Condition:WIFI_BAD"});
        map.put(new AnspKey(1, 1), new String[]{"Condition:WIFI_GOOD,CELLULAR_BAD"});
        map.put(new AnspKey(0, 1), new String[]{"Condition:CELLULAR_GOOD", "Condition:WIFI_BAD,CELLULAR_TOLERABLE"});
    }

    protected String[] getPolicyInMap(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return (String[]) sPolicyMap.get(new AnspKey(i, preCondition.getPreference()));
    }

    protected String[] getPolicyInInternal(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return this.mConfig.getPolicy(i, preCondition);
    }

    protected String[] getPolicy(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        String[] policyInInternal = getPolicyInInternal(i, preCondition);
        if (policyInInternal != null) {
            return policyInInternal;
        }
        if (this.mConfig.isTransportTypeSelWithoutSSInRoamSupported() && preCondition.getCoverage() == 1) {
            if (this.mConfig.allowImsOverIwlanCellularLimitedCase()) {
                List supportAccessNetworkTypes = getSupportAccessNetworkTypes();
                ArrayList arrayList = new ArrayList();
                Iterator it = supportAccessNetworkTypes.iterator();
                while (it.hasNext()) {
                    int iIntValue = ((Integer) it.next()).intValue();
                    if (iIntValue != 5) {
                        if (this.mConfig.isAccessNetworkAllowed(iIntValue, this.mNetCapability)) {
                            if (preCondition.getPreference() == 1 && i == 0) {
                                arrayList.add("Condition:WIFI_AVAILABLE,".concat(QnsConstants.accessNetworkTypeToString(iIntValue) + "_AVAILABLE"));
                            } else if (preCondition.getPreference() == 2 && i == 1) {
                                arrayList.add("Condition:WIFI_AVAILABLE,".concat(QnsConstants.accessNetworkTypeToString(iIntValue) + "_AVAILABLE"));
                            }
                        } else if (preCondition.getPreference() == 1 && i == 1) {
                            arrayList.add("Condition:WIFI_AVAILABLE,".concat(QnsConstants.accessNetworkTypeToString(iIntValue) + "_AVAILABLE"));
                        } else if (preCondition.getPreference() == 2 && i == 1) {
                            arrayList.add("Condition:WIFI_AVAILABLE,".concat(QnsConstants.accessNetworkTypeToString(iIntValue) + "_AVAILABLE"));
                        }
                    }
                }
                return (String[]) arrayList.toArray(new IntFunction() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$$ExternalSyntheticLambda2
                    @Override // java.util.function.IntFunction
                    public final Object apply(int i2) {
                        return AccessNetworkSelectionPolicyBuilder.$r8$lambda$goxnwlCnYlqCuDOpLBSSwx5A57c(i2);
                    }
                });
            }
            if (preCondition.getPreference() == 1 && i == 0) {
                return new String[]{"Condition:WIFI_AVAILABLE"};
            }
            if (preCondition.getPreference() == 2 && i == 1) {
                return new String[]{"Condition:WIFI_AVAILABLE"};
            }
            return new String[]{"Condition:"};
        }
        if (this.mConfig.isCurrentTransportTypeInVoiceCallSupported() && i == 0 && preCondition.getCallType() == 1 && preCondition.getPreference() == 1) {
            return new String[]{"Condition:WIFI_BAD"};
        }
        if (this.mConfig.isChooseWfcPreferredTransportInBothBadCondition(preCondition.getPreference())) {
            if (i == 0 && preCondition.getPreference() == 1) {
                return new String[]{"Condition:WIFI_BAD", "Condition:CELLULAR_GOOD"};
            }
            if (i == 1 && preCondition.getPreference() == 2) {
                return new String[]{"Condition:WIFI_GOOD", "Condition:CELLULAR_BAD"};
            }
        }
        return getPolicyInMap(i, preCondition);
    }

    public static /* synthetic */ String[] $r8$lambda$goxnwlCnYlqCuDOpLBSSwx5A57c(int i) {
        return new String[i];
    }

    protected List getSupportAccessNetworkTypes() {
        return List.of(6, 3, 2, 1, 5);
    }

    public static synchronized Map build(QnsCarrierConfigManager qnsCarrierConfigManager, int i) {
        AccessNetworkSelectionPolicyBuilder accessNetworkSelectionPolicyBuilder;
        try {
            if (qnsCarrierConfigManager.isOverrideImsPreferenceSupported()) {
                accessNetworkSelectionPolicyBuilder = new AnspImsPreferModePolicyBuilder(qnsCarrierConfigManager, i);
            } else {
                accessNetworkSelectionPolicyBuilder = new AccessNetworkSelectionPolicyBuilder(qnsCarrierConfigManager, i);
            }
        } catch (Throwable th) {
            throw th;
        }
        return accessNetworkSelectionPolicyBuilder.buildAnsp();
    }

    AccessNetworkSelectionPolicyBuilder(QnsCarrierConfigManager qnsCarrierConfigManager, int i) {
        this.mConfig = qnsCarrierConfigManager;
        this.mNetCapability = i;
    }

    protected Map buildAnsp() {
        List list;
        List list2;
        int i = 1;
        List listOf = List.of(1, 0);
        List listOf2 = List.of(0, 1, 2);
        List listOf3 = List.of(2, 1);
        List listOf4 = List.of(0, 1);
        List listOf5 = List.of(0, 1, 2);
        HashMap map = new HashMap();
        boolean zHasThresholdGapWithGuardTimer = this.mConfig.hasThresholdGapWithGuardTimer();
        Iterator it = listOf4.iterator();
        while (it.hasNext()) {
            int iIntValue = ((Integer) it.next()).intValue();
            Iterator it2 = listOf3.iterator();
            while (it2.hasNext()) {
                int iIntValue2 = ((Integer) it2.next()).intValue();
                Iterator it3 = listOf2.iterator();
                while (it3.hasNext()) {
                    int iIntValue3 = ((Integer) it3.next()).intValue();
                    Iterator it4 = listOf.iterator();
                    while (it4.hasNext()) {
                        int iIntValue4 = ((Integer) it4.next()).intValue();
                        if (zHasThresholdGapWithGuardTimer) {
                            Iterator it5 = listOf5.iterator();
                            while (it5.hasNext()) {
                                listOf5 = listOf5;
                                int iIntValue5 = ((Integer) it5.next()).intValue();
                                if (iIntValue4 == i && iIntValue5 == i) {
                                    listOf5 = listOf5;
                                } else {
                                    if (iIntValue4 != 0 || iIntValue5 != 2) {
                                        AccessNetworkSelectionPolicy accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy = buildAccessNetworkSelectionPolicy(iIntValue4, new AccessNetworkSelectionPolicy.GuardingPreCondition(iIntValue3, iIntValue2, iIntValue, iIntValue5));
                                        map.computeIfAbsent(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy.getPreCondition(), new Function() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$$ExternalSyntheticLambda0
                                            @Override // java.util.function.Function
                                            public final Object apply(Object obj) {
                                                return AccessNetworkSelectionPolicyBuilder.$r8$lambda$lXyjDb5KD4CHwt8ZFvjGSj7Y6OM((AccessNetworkSelectionPolicy.PreCondition) obj);
                                            }
                                        });
                                        ((List) map.get(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy.getPreCondition())).add(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy);
                                        listOf = listOf;
                                    }
                                    i = 1;
                                }
                            }
                            list = listOf5;
                            list2 = listOf;
                        } else {
                            list = listOf5;
                            list2 = listOf;
                            AccessNetworkSelectionPolicy accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy2 = buildAccessNetworkSelectionPolicy(iIntValue4, new AccessNetworkSelectionPolicy.PreCondition(iIntValue3, iIntValue2, iIntValue));
                            map.computeIfAbsent(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy2.getPreCondition(), new Function() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$$ExternalSyntheticLambda1
                                @Override // java.util.function.Function
                                public final Object apply(Object obj) {
                                    return AccessNetworkSelectionPolicyBuilder.m55$r8$lambda$fWuWfS1wguH53MOHqXzIro3MdE((AccessNetworkSelectionPolicy.PreCondition) obj);
                                }
                            });
                            ((List) map.get(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy2.getPreCondition())).add(accessNetworkSelectionPolicyBuildAccessNetworkSelectionPolicy2);
                        }
                        listOf5 = list;
                        listOf = list2;
                        i = 1;
                    }
                }
            }
        }
        return map;
    }

    public static /* synthetic */ List $r8$lambda$lXyjDb5KD4CHwt8ZFvjGSj7Y6OM(AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return new ArrayList();
    }

    /* JADX INFO: renamed from: $r8$lambda$fWuWfS1wguH53MOHqXzIr-o3MdE, reason: not valid java name */
    public static /* synthetic */ List m55$r8$lambda$fWuWfS1wguH53MOHqXzIro3MdE(AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return new ArrayList();
    }

    protected AccessNetworkSelectionPolicy buildAccessNetworkSelectionPolicy(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return new AccessNetworkSelectionPolicy(this.mNetCapability, i == 1 ? 2 : 1, preCondition, makeThresholdGroups(i, preCondition));
    }

    protected List makeThresholdGroups(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        String[] policy = getPolicy(i, preCondition);
        ArrayList arrayList = new ArrayList();
        if (policy != null) {
            for (String str : policy) {
                addThresholdGroup(arrayList, parseCondition(str, preCondition), i, preCondition);
            }
            List listMakeThresholdsWifiWithoutCellular = makeThresholdsWifiWithoutCellular(i, preCondition);
            if (!listMakeThresholdsWifiWithoutCellular.isEmpty()) {
                addThresholdGroup(arrayList, listMakeThresholdsWifiWithoutCellular);
            }
        }
        return arrayList;
    }

    protected List parseCondition(String str, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        List<AnspItem> toPrimitives = AnspItem.parseToPrimitives(str);
        List supportAccessNetworkTypes = getSupportAccessNetworkTypes();
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        Iterator it = supportAccessNetworkTypes.iterator();
        while (it.hasNext()) {
            int iIntValue = ((Integer) it.next()).intValue();
            boolean z = false;
            boolean z2 = false;
            for (AnspItem anspItem : toPrimitives) {
                if (iIntValue == anspItem.getAccessNetwork()) {
                    if (hasThreshold(anspItem, preCondition)) {
                        if (iIntValue == 5) {
                            arrayList.add(anspItem);
                        } else {
                            arrayList2.add(anspItem);
                        }
                        z = true;
                    } else {
                        z2 = true;
                    }
                }
            }
            if (!z && z2) {
                String str2 = QnsConstants.accessNetworkTypeToString(iIntValue) + "_AVAILABLE";
                if (iIntValue == 5) {
                    arrayList3.add(AnspItem.find(str2));
                } else {
                    arrayList4.add(AnspItem.find(str2));
                }
            }
        }
        if (!arrayList.isEmpty() && !arrayList4.isEmpty()) {
            arrayList2.addAll(arrayList4);
        }
        if (!arrayList2.isEmpty() && !arrayList3.isEmpty()) {
            arrayList.addAll(arrayList3);
        }
        arrayList.addAll(arrayList2);
        return arrayList;
    }

    protected void addThresholdGroup(List list, List list2) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            if (((ThresholdGroup) it.next()).identicalThreshold(list2)) {
                return;
            }
        }
        list.add(new ThresholdGroup(list2));
    }

    protected void addThresholdGroup(List list, List list2, int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        if (list2 == null || list2.isEmpty()) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        List supportAccessNetworkTypes = getSupportAccessNetworkTypes();
        Iterator it = list2.iterator();
        while (it.hasNext()) {
            AnspItem anspItem = (AnspItem) it.next();
            if (anspItem.getAccessNetwork() == 5) {
                arrayList.add(anspItem);
            } else {
                arrayList2.add(anspItem);
            }
        }
        if (i == 1) {
            if (!arrayList.isEmpty() && !arrayList2.isEmpty()) {
                int size = arrayList.size();
                int i2 = 0;
                while (i2 < size) {
                    Object obj = arrayList.get(i2);
                    i2++;
                    AnspItem anspItem2 = (AnspItem) obj;
                    int size2 = arrayList2.size();
                    int i3 = 0;
                    while (i3 < size2) {
                        Object obj2 = arrayList2.get(i3);
                        i3++;
                        addThresholdGroup(list, List.of(makeThreshold(anspItem2, i, preCondition), makeThreshold((AnspItem) obj2, i, preCondition)));
                    }
                }
                return;
            }
            int size3 = arrayList2.size();
            int i4 = 0;
            while (i4 < size3) {
                Object obj3 = arrayList2.get(i4);
                i4++;
                addThresholdGroup(list, List.of(makeThreshold((AnspItem) obj3, i, preCondition)));
            }
            int size4 = arrayList.size();
            int i5 = 0;
            while (i5 < size4) {
                Object obj4 = arrayList.get(i5);
                i5++;
                addThresholdGroup(list, List.of(makeThreshold((AnspItem) obj4, i, preCondition)));
            }
            return;
        }
        Iterator it2 = supportAccessNetworkTypes.iterator();
        while (it2.hasNext()) {
            int iIntValue = ((Integer) it2.next()).intValue();
            if (iIntValue != 5) {
                ArrayList arrayList3 = new ArrayList();
                int size5 = arrayList.size();
                int i6 = 0;
                while (i6 < size5) {
                    Object obj5 = arrayList.get(i6);
                    i6++;
                    arrayList3.add(makeThreshold((AnspItem) obj5, i, preCondition));
                }
                if (!arrayList2.isEmpty()) {
                    int size6 = arrayList2.size();
                    boolean z = false;
                    int i7 = 0;
                    while (i7 < size6) {
                        Object obj6 = arrayList2.get(i7);
                        i7++;
                        AnspItem anspItem3 = (AnspItem) obj6;
                        if (anspItem3.getAccessNetwork() == iIntValue) {
                            arrayList3.add(makeThreshold(anspItem3, i, preCondition));
                            z = true;
                        }
                    }
                    if (!z) {
                    }
                }
                if (!arrayList3.isEmpty()) {
                    addThresholdGroup(list, arrayList3);
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:9:0x0020  */
    private Threshold makeThreshold(AnspItem anspItem, int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        int thresholdGapWithGuardTimer;
        if (preCondition instanceof AccessNetworkSelectionPolicy.GuardingPreCondition) {
            AccessNetworkSelectionPolicy.GuardingPreCondition guardingPreCondition = (AccessNetworkSelectionPolicy.GuardingPreCondition) preCondition;
            if (i == 1 && guardingPreCondition.getGuarding() == 2) {
                thresholdGapWithGuardTimer = this.mConfig.getThresholdGapWithGuardTimer(anspItem.getAccessNetwork(), anspItem.getMeasurementType());
            } else {
                thresholdGapWithGuardTimer = 0;
            }
        } else {
            thresholdGapWithGuardTimer = 0;
        }
        return new Threshold(anspItem.getAccessNetwork(), anspItem.getMeasurementType(), getThreshold(anspItem, preCondition) + thresholdGapWithGuardTimer, anspItem.getMatchType(), getBackHaulTimer(anspItem.getAccessNetwork()));
    }

    protected boolean hasThreshold(AnspItem anspItem, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        return getThreshold(anspItem, preCondition) != 65535;
    }

    protected int getThreshold(AnspItem anspItem, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        if (anspItem.getMeasurementType() == 128) {
            if (anspItem.getQualityType() == 1 || anspItem.getQualityType() == 0) {
                return anspItem.getQualityType();
            }
            return 65535;
        }
        QnsCarrierConfigManager.QnsConfigArray thresholdByPref = this.mConfig.getThresholdByPref(anspItem.getAccessNetwork(), preCondition.getCallType(), anspItem.getMeasurementType(), preCondition.getPreference());
        if (thresholdByPref == null) {
            return 65535;
        }
        int qualityType = anspItem.getQualityType();
        if (qualityType == 0) {
            return thresholdByPref.mGood;
        }
        if (qualityType == 1) {
            return thresholdByPref.mBad;
        }
        if (qualityType != 2) {
            return 65535;
        }
        int i = thresholdByPref.mWorst;
        return i != 65535 ? i : thresholdByPref.mBad;
    }

    protected Threshold makeUnavailableThreshold(int i) {
        return new Threshold(i, 128, 0, 0, getBackHaulTimer(i));
    }

    protected List makeThresholdsWifiWithoutCellular(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        ArrayList arrayList = new ArrayList();
        int backHaulTimer = getBackHaulTimer(5);
        QnsCarrierConfigManager.QnsConfigArray wifiRssiThresholdWithoutCellular = this.mConfig.getWifiRssiThresholdWithoutCellular(preCondition.getCallType());
        if (wifiRssiThresholdWithoutCellular != null) {
            if (wifiRssiThresholdWithoutCellular.mGood != 65535 && i == 1) {
                arrayList.add(new Threshold(5, 1, wifiRssiThresholdWithoutCellular.mGood, 1, backHaulTimer));
            }
            if (wifiRssiThresholdWithoutCellular.mBad != 65535 && i == 0) {
                arrayList.add(new Threshold(5, 1, wifiRssiThresholdWithoutCellular.mBad, 2, backHaulTimer));
            }
            if (!arrayList.isEmpty()) {
                Iterator it = getSupportAccessNetworkTypes().iterator();
                while (it.hasNext()) {
                    int iIntValue = ((Integer) it.next()).intValue();
                    if (iIntValue != 5) {
                        arrayList.add(makeUnavailableThreshold(iIntValue));
                    }
                }
            }
        }
        return arrayList;
    }

    private int getBackHaulTimer(int i) {
        QnsCarrierConfigManager qnsCarrierConfigManager = this.mConfig;
        if (i == 5) {
            return qnsCarrierConfigManager.getWIFIRssiBackHaulTimer();
        }
        return qnsCarrierConfigManager.getCellularSSBackHaulTimer();
    }

    /* JADX WARN: Enum visitor error
    jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'IWLAN_GOOD' uses external variables
    	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:485)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:399)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:364)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:349)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:284)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:315)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:288)
    	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:153)
    	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:102)
     */
    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    final class AnspItem {
        private static final /* synthetic */ AnspItem[] $VALUES;
        public static final AnspItem CELLULAR_AVAILABLE;
        public static final AnspItem CELLULAR_BAD;
        public static final AnspItem CELLULAR_GOOD;
        public static final AnspItem CELLULAR_TOLERABLE;
        public static final AnspItem CELLULAR_UNAVAILABLE;
        public static final AnspItem EUTRAN_AVAILABLE;
        public static final AnspItem EUTRAN_BAD;
        public static final AnspItem EUTRAN_GOOD;
        public static final AnspItem EUTRAN_RSRP_BAD;
        public static final AnspItem EUTRAN_RSRP_GOOD;
        public static final AnspItem EUTRAN_RSRP_TOLERABLE;
        public static final AnspItem EUTRAN_RSRQ_BAD;
        public static final AnspItem EUTRAN_RSRQ_GOOD;
        public static final AnspItem EUTRAN_RSRQ_TOLERABLE;
        public static final AnspItem EUTRAN_RSSNR_BAD;
        public static final AnspItem EUTRAN_RSSNR_GOOD;
        public static final AnspItem EUTRAN_RSSNR_TOLERABLE;
        public static final AnspItem EUTRAN_TOLERABLE;
        public static final AnspItem EUTRAN_UNAVAILABLE;
        public static final AnspItem GERAN_AVAILABLE;
        public static final AnspItem GERAN_BAD;
        public static final AnspItem GERAN_GOOD;
        public static final AnspItem GERAN_RSSI_BAD;
        public static final AnspItem GERAN_RSSI_GOOD;
        public static final AnspItem GERAN_RSSI_TOLERABLE;
        public static final AnspItem GERAN_TOLERABLE;
        public static final AnspItem GERAN_UNAVAILABLE;
        public static final AnspItem IWLAN_AVAILABLE;
        public static final AnspItem IWLAN_BAD;
        public static final AnspItem IWLAN_GOOD;
        public static final AnspItem IWLAN_RSSI_BAD;
        public static final AnspItem IWLAN_RSSI_GOOD;
        public static final AnspItem IWLAN_UNAVAILABLE;
        public static final AnspItem NGRAN_AVAILABLE;
        public static final AnspItem NGRAN_BAD;
        public static final AnspItem NGRAN_GOOD;
        public static final AnspItem NGRAN_SSRSRP_BAD;
        public static final AnspItem NGRAN_SSRSRP_GOOD;
        public static final AnspItem NGRAN_SSRSRP_TOLERABLE;
        public static final AnspItem NGRAN_SSRSRQ_BAD;
        public static final AnspItem NGRAN_SSRSRQ_GOOD;
        public static final AnspItem NGRAN_SSRSRQ_TOLERABLE;
        public static final AnspItem NGRAN_SSSINR_BAD;
        public static final AnspItem NGRAN_SSSINR_GOOD;
        public static final AnspItem NGRAN_SSSINR_TOLERABLE;
        public static final AnspItem NGRAN_TOLERABLE;
        public static final AnspItem NGRAN_UNAVAILABLE;
        public static final AnspItem UTRAN_AVAILABLE;
        public static final AnspItem UTRAN_BAD;
        public static final AnspItem UTRAN_ECNO_BAD;
        public static final AnspItem UTRAN_ECNO_GOOD;
        public static final AnspItem UTRAN_ECNO_TOLERABLE;
        public static final AnspItem UTRAN_GOOD;
        public static final AnspItem UTRAN_RSCP_BAD;
        public static final AnspItem UTRAN_RSCP_GOOD;
        public static final AnspItem UTRAN_RSCP_TOLERABLE;
        public static final AnspItem UTRAN_TOLERABLE;
        public static final AnspItem UTRAN_UNAVAILABLE;
        public static final AnspItem WIFI_AVAILABLE;
        public static final AnspItem WIFI_BAD;
        public static final AnspItem WIFI_GOOD;
        public static final AnspItem WIFI_UNAVAILABLE;
        private static final Map sAnspItemMap;
        private final int mAccessNetwork;
        private final AnspItem[] mAnspItems;
        private final int mMatchType;
        private final int mMeasurementType;
        private final String mName;
        private final int mQualityType;

        /* JADX INFO: renamed from: $r8$lambda$L0mZ_EhIChbfVZ5cqcGopDq5-RY, reason: not valid java name */
        public static /* synthetic */ AnspItem m56$r8$lambda$L0mZ_EhIChbfVZ5cqcGopDq5RY(AnspItem anspItem, AnspItem anspItem2) {
            return anspItem2;
        }

        public static /* synthetic */ AnspItem $r8$lambda$v9mhCj8Miqc545U4Yy8yddIsyeg(AnspItem anspItem) {
            return anspItem;
        }

        private static /* synthetic */ AnspItem[] $values() {
            return new AnspItem[]{IWLAN_AVAILABLE, IWLAN_UNAVAILABLE, IWLAN_RSSI_GOOD, IWLAN_RSSI_BAD, NGRAN_AVAILABLE, NGRAN_UNAVAILABLE, NGRAN_SSRSRP_GOOD, NGRAN_SSRSRP_BAD, NGRAN_SSRSRP_TOLERABLE, NGRAN_SSRSRQ_GOOD, NGRAN_SSRSRQ_BAD, NGRAN_SSRSRQ_TOLERABLE, NGRAN_SSSINR_GOOD, NGRAN_SSSINR_BAD, NGRAN_SSSINR_TOLERABLE, EUTRAN_AVAILABLE, EUTRAN_UNAVAILABLE, EUTRAN_RSRP_GOOD, EUTRAN_RSRP_BAD, EUTRAN_RSRP_TOLERABLE, EUTRAN_RSRQ_GOOD, EUTRAN_RSRQ_BAD, EUTRAN_RSRQ_TOLERABLE, EUTRAN_RSSNR_GOOD, EUTRAN_RSSNR_BAD, EUTRAN_RSSNR_TOLERABLE, UTRAN_AVAILABLE, UTRAN_UNAVAILABLE, UTRAN_RSCP_GOOD, UTRAN_RSCP_BAD, UTRAN_RSCP_TOLERABLE, UTRAN_ECNO_GOOD, UTRAN_ECNO_BAD, UTRAN_ECNO_TOLERABLE, GERAN_AVAILABLE, GERAN_UNAVAILABLE, GERAN_RSSI_GOOD, GERAN_RSSI_BAD, GERAN_RSSI_TOLERABLE, IWLAN_GOOD, IWLAN_BAD, WIFI_AVAILABLE, WIFI_UNAVAILABLE, WIFI_GOOD, WIFI_BAD, NGRAN_GOOD, NGRAN_BAD, NGRAN_TOLERABLE, EUTRAN_GOOD, EUTRAN_BAD, EUTRAN_TOLERABLE, UTRAN_GOOD, UTRAN_BAD, UTRAN_TOLERABLE, GERAN_GOOD, GERAN_BAD, GERAN_TOLERABLE, CELLULAR_AVAILABLE, CELLULAR_UNAVAILABLE, CELLULAR_GOOD, CELLULAR_BAD, CELLULAR_TOLERABLE};
        }

        public static AnspItem valueOf(String str) {
            return (AnspItem) Enum.valueOf(AnspItem.class, str);
        }

        public static AnspItem[] values() {
            return (AnspItem[]) $VALUES.clone();
        }

        static {
            AnspItem anspItem = new AnspItem("IWLAN_AVAILABLE", 0, "IWLAN_AVAILABLE", 5, 128, 0, 1);
            IWLAN_AVAILABLE = anspItem;
            AnspItem anspItem2 = new AnspItem("IWLAN_UNAVAILABLE", 1, "IWLAN_UNAVAILABLE", 5, 128, 0, 0);
            IWLAN_UNAVAILABLE = anspItem2;
            AnspItem anspItem3 = new AnspItem("IWLAN_RSSI_GOOD", 2, "IWLAN_RSSI_GOOD", 5, 1, 1, 0);
            IWLAN_RSSI_GOOD = anspItem3;
            AnspItem anspItem4 = new AnspItem("IWLAN_RSSI_BAD", 3, "IWLAN_RSSI_BAD", 5, 1, 2, 1);
            IWLAN_RSSI_BAD = anspItem4;
            AnspItem anspItem5 = new AnspItem("NGRAN_AVAILABLE", 4, "NGRAN_AVAILABLE", 6, 128, 0, 1);
            NGRAN_AVAILABLE = anspItem5;
            AnspItem anspItem6 = new AnspItem("NGRAN_UNAVAILABLE", 5, "NGRAN_UNAVAILABLE", 6, 128, 0, 0);
            NGRAN_UNAVAILABLE = anspItem6;
            AnspItem anspItem7 = new AnspItem("NGRAN_SSRSRP_GOOD", 6, "NGRAN_SSRSRP_GOOD", 6, 6, 1, 0);
            NGRAN_SSRSRP_GOOD = anspItem7;
            AnspItem anspItem8 = new AnspItem("NGRAN_SSRSRP_BAD", 7, "NGRAN_SSRSRP_BAD", 6, 6, 2, 1);
            NGRAN_SSRSRP_BAD = anspItem8;
            AnspItem anspItem9 = new AnspItem("NGRAN_SSRSRP_TOLERABLE", 8, "NGRAN_SSRSRP_TOLERABLE", 6, 6, 1, 2);
            NGRAN_SSRSRP_TOLERABLE = anspItem9;
            AnspItem anspItem10 = new AnspItem("NGRAN_SSRSRQ_GOOD", 9, "NGRAN_SSRSRQ_GOOD", 6, 7, 1, 0);
            NGRAN_SSRSRQ_GOOD = anspItem10;
            AnspItem anspItem11 = new AnspItem("NGRAN_SSRSRQ_BAD", 10, "NGRAN_SSRSRQ_BAD", 6, 7, 2, 1);
            NGRAN_SSRSRQ_BAD = anspItem11;
            AnspItem anspItem12 = new AnspItem("NGRAN_SSRSRQ_TOLERABLE", 11, "NGRAN_SSRSRQ_TOLERABLE", 6, 7, 1, 2);
            NGRAN_SSRSRQ_TOLERABLE = anspItem12;
            AnspItem anspItem13 = new AnspItem("NGRAN_SSSINR_GOOD", 12, "NGRAN_SSSINR_GOOD", 6, 8, 1, 0);
            NGRAN_SSSINR_GOOD = anspItem13;
            AnspItem anspItem14 = new AnspItem("NGRAN_SSSINR_BAD", 13, "NGRAN_SSSINR_BAD", 6, 8, 2, 1);
            NGRAN_SSSINR_BAD = anspItem14;
            AnspItem anspItem15 = new AnspItem("NGRAN_SSSINR_TOLERABLE", 14, "NGRAN_SSSINR_TOLERABLE", 6, 8, 1, 2);
            NGRAN_SSSINR_TOLERABLE = anspItem15;
            AnspItem anspItem16 = new AnspItem("EUTRAN_AVAILABLE", 15, "EUTRAN_AVAILABLE", 3, 128, 0, 1);
            EUTRAN_AVAILABLE = anspItem16;
            AnspItem anspItem17 = new AnspItem("EUTRAN_UNAVAILABLE", 16, "EUTRAN_UNAVAILABLE", 3, 128, 0, 0);
            EUTRAN_UNAVAILABLE = anspItem17;
            AnspItem anspItem18 = new AnspItem("EUTRAN_RSRP_GOOD", 17, "EUTRAN_RSRP_GOOD", 3, 3, 1, 0);
            EUTRAN_RSRP_GOOD = anspItem18;
            AnspItem anspItem19 = new AnspItem("EUTRAN_RSRP_BAD", 18, "EUTRAN_RSRP_BAD", 3, 3, 2, 1);
            EUTRAN_RSRP_BAD = anspItem19;
            AnspItem anspItem20 = new AnspItem("EUTRAN_RSRP_TOLERABLE", 19, "EUTRAN_RSRP_TOLERABLE", 3, 3, 1, 2);
            EUTRAN_RSRP_TOLERABLE = anspItem20;
            AnspItem anspItem21 = new AnspItem("EUTRAN_RSRQ_GOOD", 20, "EUTRAN_RSRQ_GOOD", 3, 4, 1, 0);
            EUTRAN_RSRQ_GOOD = anspItem21;
            AnspItem anspItem22 = new AnspItem("EUTRAN_RSRQ_BAD", 21, "EUTRAN_RSRQ_BAD", 3, 4, 2, 1);
            EUTRAN_RSRQ_BAD = anspItem22;
            AnspItem anspItem23 = new AnspItem("EUTRAN_RSRQ_TOLERABLE", 22, "EUTRAN_RSRQ_TOLERABLE", 3, 4, 1, 2);
            EUTRAN_RSRQ_TOLERABLE = anspItem23;
            AnspItem anspItem24 = new AnspItem("EUTRAN_RSSNR_GOOD", 23, "EUTRAN_RSSNR_GOOD", 3, 5, 1, 0);
            EUTRAN_RSSNR_GOOD = anspItem24;
            AnspItem anspItem25 = new AnspItem("EUTRAN_RSSNR_BAD", 24, "EUTRAN_RSSNR_BAD", 3, 5, 2, 1);
            EUTRAN_RSSNR_BAD = anspItem25;
            AnspItem anspItem26 = new AnspItem("EUTRAN_RSSNR_TOLERABLE", 25, "EUTRAN_RSSNR_TOLERABLE", 3, 5, 1, 2);
            EUTRAN_RSSNR_TOLERABLE = anspItem26;
            AnspItem anspItem27 = new AnspItem("UTRAN_AVAILABLE", 26, "UTRAN_AVAILABLE", 2, 128, 0, 1);
            UTRAN_AVAILABLE = anspItem27;
            AnspItem anspItem28 = new AnspItem("UTRAN_UNAVAILABLE", 27, "UTRAN_UNAVAILABLE", 2, 128, 0, 0);
            UTRAN_UNAVAILABLE = anspItem28;
            AnspItem anspItem29 = new AnspItem("UTRAN_RSCP_GOOD", 28, "UTRAN_RSCP_GOOD", 2, 2, 1, 0);
            UTRAN_RSCP_GOOD = anspItem29;
            AnspItem anspItem30 = new AnspItem("UTRAN_RSCP_BAD", 29, "UTRAN_RSCP_BAD", 2, 2, 2, 1);
            UTRAN_RSCP_BAD = anspItem30;
            AnspItem anspItem31 = new AnspItem("UTRAN_RSCP_TOLERABLE", 30, "UTRAN_RSCP_TOLERABLE", 2, 2, 1, 2);
            UTRAN_RSCP_TOLERABLE = anspItem31;
            AnspItem anspItem32 = new AnspItem("UTRAN_ECNO_GOOD", 31, "UTRAN_ECNO_GOOD", 2, 9, 1, 0);
            UTRAN_ECNO_GOOD = anspItem32;
            AnspItem anspItem33 = new AnspItem("UTRAN_ECNO_BAD", 32, "UTRAN_ECNO_BAD", 2, 9, 2, 1);
            UTRAN_ECNO_BAD = anspItem33;
            AnspItem anspItem34 = new AnspItem("UTRAN_ECNO_TOLERABLE", 33, "UTRAN_ECNO_TOLERABLE", 2, 9, 1, 2);
            UTRAN_ECNO_TOLERABLE = anspItem34;
            AnspItem anspItem35 = new AnspItem("GERAN_AVAILABLE", 34, "GERAN_AVAILABLE", 1, 128, 0, 1);
            GERAN_AVAILABLE = anspItem35;
            AnspItem anspItem36 = new AnspItem("GERAN_UNAVAILABLE", 35, "GERAN_UNAVAILABLE", 1, 128, 0, 0);
            GERAN_UNAVAILABLE = anspItem36;
            AnspItem anspItem37 = new AnspItem("GERAN_RSSI_GOOD", 36, "GERAN_RSSI_GOOD", 1, 1, 1, 0);
            GERAN_RSSI_GOOD = anspItem37;
            AnspItem anspItem38 = new AnspItem("GERAN_RSSI_BAD", 37, "GERAN_RSSI_BAD", 1, 1, 2, 1);
            GERAN_RSSI_BAD = anspItem38;
            AnspItem anspItem39 = new AnspItem("GERAN_RSSI_TOLERABLE", 38, "GERAN_RSSI_TOLERABLE", 1, 1, 1, 2);
            GERAN_RSSI_TOLERABLE = anspItem39;
            AnspItem anspItem40 = new AnspItem("IWLAN_GOOD", 39, "IWLAN_GOOD", new AnspItem[]{anspItem3});
            IWLAN_GOOD = anspItem40;
            AnspItem anspItem41 = new AnspItem("IWLAN_BAD", 40, "IWLAN_BAD", new AnspItem[]{anspItem4});
            IWLAN_BAD = anspItem41;
            WIFI_AVAILABLE = new AnspItem("WIFI_AVAILABLE", 41, "WIFI_AVAILABLE", new AnspItem[]{anspItem});
            WIFI_UNAVAILABLE = new AnspItem("WIFI_UNAVAILABLE", 42, "WIFI_UNAVAILABLE", new AnspItem[]{anspItem2});
            WIFI_GOOD = new AnspItem("WIFI_GOOD", 43, "WIFI_GOOD", new AnspItem[]{anspItem40});
            WIFI_BAD = new AnspItem("WIFI_BAD", 44, "WIFI_BAD", new AnspItem[]{anspItem41});
            AnspItem anspItem42 = new AnspItem("NGRAN_GOOD", 45, "NGRAN_GOOD", new AnspItem[]{anspItem7, anspItem10, anspItem13});
            NGRAN_GOOD = anspItem42;
            AnspItem anspItem43 = new AnspItem("NGRAN_BAD", 46, "NGRAN_BAD", new AnspItem[]{anspItem8, anspItem11, anspItem14});
            NGRAN_BAD = anspItem43;
            AnspItem anspItem44 = new AnspItem("NGRAN_TOLERABLE", 47, "NGRAN_TOLERABLE", new AnspItem[]{anspItem9, anspItem12, anspItem15});
            NGRAN_TOLERABLE = anspItem44;
            AnspItem anspItem45 = new AnspItem("EUTRAN_GOOD", 48, "EUTRAN_GOOD", new AnspItem[]{anspItem18, anspItem21, anspItem24});
            EUTRAN_GOOD = anspItem45;
            AnspItem anspItem46 = new AnspItem("EUTRAN_BAD", 49, "EUTRAN_BAD", new AnspItem[]{anspItem19, anspItem22, anspItem25});
            EUTRAN_BAD = anspItem46;
            AnspItem anspItem47 = new AnspItem("EUTRAN_TOLERABLE", 50, "EUTRAN_TOLERABLE", new AnspItem[]{anspItem20, anspItem23, anspItem26});
            EUTRAN_TOLERABLE = anspItem47;
            AnspItem anspItem48 = new AnspItem("UTRAN_GOOD", 51, "UTRAN_GOOD", new AnspItem[]{anspItem29, anspItem32});
            UTRAN_GOOD = anspItem48;
            AnspItem anspItem49 = new AnspItem("UTRAN_BAD", 52, "UTRAN_BAD", new AnspItem[]{anspItem30, anspItem33});
            UTRAN_BAD = anspItem49;
            AnspItem anspItem50 = new AnspItem("UTRAN_TOLERABLE", 53, "UTRAN_TOLERABLE", new AnspItem[]{anspItem31, anspItem34});
            UTRAN_TOLERABLE = anspItem50;
            AnspItem anspItem51 = new AnspItem("GERAN_GOOD", 54, "GERAN_GOOD", new AnspItem[]{anspItem37});
            GERAN_GOOD = anspItem51;
            AnspItem anspItem52 = new AnspItem("GERAN_BAD", 55, "GERAN_BAD", new AnspItem[]{anspItem38});
            GERAN_BAD = anspItem52;
            AnspItem anspItem53 = new AnspItem("GERAN_TOLERABLE", 56, "GERAN_TOLERABLE", new AnspItem[]{anspItem39});
            GERAN_TOLERABLE = anspItem53;
            CELLULAR_AVAILABLE = new AnspItem("CELLULAR_AVAILABLE", 57, "CELLULAR_AVAILABLE", new AnspItem[]{anspItem5, anspItem16, anspItem27, anspItem35});
            CELLULAR_UNAVAILABLE = new AnspItem("CELLULAR_UNAVAILABLE", 58, "CELLULAR_UNAVAILABLE", new AnspItem[]{anspItem6, anspItem17, anspItem28, anspItem36});
            CELLULAR_GOOD = new AnspItem("CELLULAR_GOOD", 59, "CELLULAR_GOOD", new AnspItem[]{anspItem42, anspItem45, anspItem48, anspItem51});
            CELLULAR_BAD = new AnspItem("CELLULAR_BAD", 60, "CELLULAR_BAD", new AnspItem[]{anspItem43, anspItem46, anspItem49, anspItem52});
            CELLULAR_TOLERABLE = new AnspItem("CELLULAR_TOLERABLE", 61, "CELLULAR_TOLERABLE", new AnspItem[]{anspItem44, anspItem47, anspItem50, anspItem53});
            $VALUES = $values();
            sAnspItemMap = Collections.unmodifiableMap((Map) Arrays.stream(values()).collect(Collectors.toMap(new Function() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$AnspItem$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return ((AccessNetworkSelectionPolicyBuilder.AnspItem) obj).getName();
                }
            }, new Function() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$AnspItem$$ExternalSyntheticLambda1
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return AccessNetworkSelectionPolicyBuilder.AnspItem.$r8$lambda$v9mhCj8Miqc545U4Yy8yddIsyeg((AccessNetworkSelectionPolicyBuilder.AnspItem) obj);
                }
            }, new BinaryOperator() { // from class: com.android.telephony.qns.AccessNetworkSelectionPolicyBuilder$AnspItem$$ExternalSyntheticLambda2
                @Override // java.util.function.BiFunction
                public final Object apply(Object obj, Object obj2) {
                    return AccessNetworkSelectionPolicyBuilder.AnspItem.m56$r8$lambda$L0mZ_EhIChbfVZ5cqcGopDq5RY((AccessNetworkSelectionPolicyBuilder.AnspItem) obj, (AccessNetworkSelectionPolicyBuilder.AnspItem) obj2);
                }
            })));
        }

        private AnspItem(String str, int i, String str2, AnspItem[] anspItemArr) {
            super(str, i);
            this.mName = str2;
            this.mAnspItems = anspItemArr;
            this.mAccessNetwork = -1;
            this.mMeasurementType = -1;
            this.mMatchType = -1;
            this.mQualityType = -1;
        }

        private AnspItem(String str, int i, String str2, int i2, int i3, int i4, int i5) {
            super(str, i);
            this.mName = str2;
            this.mAnspItems = null;
            this.mAccessNetwork = i2;
            this.mMeasurementType = i3;
            this.mMatchType = i4;
            this.mQualityType = i5;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getName() {
            return this.mName;
        }

        static AnspItem find(String str) {
            return (AnspItem) sAnspItemMap.get(str);
        }

        static List parseToPrimitives(String str) {
            ArrayList arrayList = new ArrayList();
            if (str != null && str.startsWith("Condition:")) {
                StringTokenizer stringTokenizer = new StringTokenizer(str, ":,");
                stringTokenizer.nextToken();
                while (stringTokenizer.hasMoreTokens()) {
                    arrayList.addAll(find(stringTokenizer.nextToken()).toPrimitives());
                }
            }
            return arrayList;
        }

        private Collection toPrimitives() {
            if (isPrimitive()) {
                return List.of(this);
            }
            ArrayList arrayList = new ArrayList();
            for (AnspItem anspItem : this.mAnspItems) {
                arrayList.addAll(anspItem.toPrimitives());
            }
            return arrayList;
        }

        boolean isPrimitive() {
            return this.mAnspItems == null;
        }

        int getAccessNetwork() {
            return this.mAccessNetwork;
        }

        int getMeasurementType() {
            return this.mMeasurementType;
        }

        int getMatchType() {
            return this.mMatchType;
        }

        int getQualityType() {
            return this.mQualityType;
        }
    }

    class AnspKey {
        int mKey1;
        int mKey2;
        int mKey3;
        int mKey4;

        AnspKey(int i, int i2) {
            this.mKey1 = i;
            this.mKey2 = i2;
            this.mKey3 = 65535;
            this.mKey4 = 65535;
        }

        AnspKey(int i, int i2, int i3) {
            this.mKey1 = i;
            this.mKey2 = i2;
            this.mKey3 = i3;
            this.mKey4 = 65535;
        }

        AnspKey(int i, int i2, int i3, int i4) {
            this.mKey1 = i;
            this.mKey2 = i2;
            this.mKey3 = i3;
            this.mKey4 = i4;
        }

        public String toString() {
            return "MultiKey{mKey1=" + this.mKey1 + ", mKey2=" + this.mKey2 + ", mKey3=" + this.mKey3 + ", mKey4=" + this.mKey4 + '}';
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof AnspKey)) {
                return false;
            }
            AnspKey anspKey = (AnspKey) obj;
            return this.mKey1 == anspKey.mKey1 && this.mKey2 == anspKey.mKey2 && this.mKey3 == anspKey.mKey3 && this.mKey4 == anspKey.mKey4;
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.mKey1), Integer.valueOf(this.mKey2), Integer.valueOf(this.mKey3), Integer.valueOf(this.mKey4));
        }
    }
}
