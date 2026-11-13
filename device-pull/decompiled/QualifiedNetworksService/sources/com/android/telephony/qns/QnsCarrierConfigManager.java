package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;
import androidx.fragment.app.FragmentManager$$ExternalSyntheticBUOutline0;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
class QnsCarrierConfigManager {
    private String[] mAccessNetworkMeasurementHysteresisDb;
    private int[] mAllowMaxIwlanHoCountOnReason;
    private final QnsCarrierAnspSupportConfig mAnspConfigMgr;
    private int mCbsRatPreference;
    private int mCellularThresBackHaulTimer;
    private final Context mContext;
    protected int mCurrCarrierId;
    private String[] mFallbackOnInitialConnectionFailure;
    final Handler mHandler;
    private int[] mHoRestrictTimeOnRtpQuality;
    private String[] mImsAllowedRats;
    private boolean mIsAllowImsOverIwlanCellularLimitedCase;
    private boolean mIsBlockIpv6OnlyWifi;
    private boolean mIsBlockIwlanInInternationalRoamWithoutWwan;
    private boolean mIsHoGuardOnPreferenceSupport;
    private boolean mIsInCallHoDecisionWlanToWwanWithoutVopsConditionSupported;
    private int[] mIsMmtelCapabilityRequired;
    private boolean mIsRoveOutWifiBadGuardTimerConditionsSupported;
    private boolean mIsServiceBarringCheckSupport;
    private boolean mIsVideoOverIWLANWithCellularCheckSupport;
    private boolean mIsVolteRoamingSupported;
    private boolean mIsWfcInAirplaneModeOnSupport;
    private int[] mIsWfcPreferredTransportRequired;
    private final String mLogTag;
    private int mMinimumHandoverGuardingTimer;
    private int mMmsRatPreference;
    private int mNetworkEnableHysteresisTimer;
    private int[] mNonImsWlanHysteresisTimer;
    private int[] mNonImsWwanHysteresisTimer;
    private int mQnsCbsTransportType;
    private final QnsEventDispatcher mQnsEventDispatcher;
    private int mQnsImsTransportType;
    private int mQnsMmsTransportType;
    private int mQnsSosTransportType;
    private int[] mQnsXcapSupportedAccessNetworkTypes;
    private String[] mRoveInGuardTimerConditionThresholdGaps;
    private int mSipDialogSessionPolicy;
    private final int mSlotIndex;
    private int mSosRatPreference;
    protected int mSubId;
    private int mVowifiRegistrationTimerForVowifiActivation;
    private int[] mWaitingTimerForPreferredTransport;
    private int mWifiThresBackHaulTimer;
    private int[] mWlanHysteresisTimer;
    private String mWlanRttBackhaulCheckConfigsOnPing;
    private int[] mWwanHysteresisTimer;
    private int mXcapRatPreference;
    private static final Map sAccessNetworkMap = Map.of(3, "eutran", 2, "utran", 6, "ngran", 1, "geran", 5, "wifi");
    private static final Map sMeasTypeMap = Map.of(3, "rsrp", 4, "rsrq", 5, "rssnr", 6, "ssrsrp", 7, "ssrsrq", 8, "sssinr", 2, "rscp", 1, "rssi", 9, "ecno");
    private static final Map sCallTypeMap = Map.of(0, "idle", 1, "voice", 2, "video");
    private static final Map sRatStringMatcher = Map.of(3, "LTE", 6, "NR", 2, "3G", 1, "2G");
    private boolean mIsConfigLoaded = false;
    private final boolean[] mAnspSupportConfigArray = new boolean[3];
    private int[] mRTPMetricsData = new int[4];
    private final List mFallbackWwanRuleWithImsUnregistered = new ArrayList();
    private final List mFallbackWwanRuleWithImsHoRegisterFail = new ArrayList();
    private List mHandoverRuleList = new ArrayList();
    protected QnsRegistrantList mQnsCarrierConfigLoadedRegistrants = new QnsRegistrantList();
    protected QnsRegistrantList mQnsCarrierConfigChangedRegistrants = new QnsRegistrantList();
    protected QnsProvisioningListener.QnsProvisioningInfo mQnsProvisioningInfo = new QnsProvisioningListener.QnsProvisioningInfo();

    void setQnsProvisioningInfo(QnsProvisioningListener.QnsProvisioningInfo qnsProvisioningInfo) {
        this.mQnsProvisioningInfo = qnsProvisioningInfo;
    }

    private QnsConfigArray applyProvisioningInfo(QnsConfigArray qnsConfigArray, int i, int i2, int i3) {
        if (this.mQnsProvisioningInfo.hasItem(56) && qnsConfigArray.mBad != 65535 && i == 3 && i2 == 3) {
            int iIntValue = this.mQnsProvisioningInfo.getIntegerItem(56).intValue();
            Log.d(this.mLogTag, "provisioning bad THLTE1 old:" + qnsConfigArray.mBad + " new:" + iIntValue);
            qnsConfigArray.mBad = iIntValue;
        }
        if (this.mQnsProvisioningInfo.hasItem(57) && qnsConfigArray.mWorst != 65535 && i == 3 && i2 == 3) {
            int iIntValue2 = this.mQnsProvisioningInfo.getIntegerItem(57).intValue();
            Log.d(this.mLogTag, "provisioning worst THLTE2 old:" + qnsConfigArray.mWorst + " new:" + iIntValue2);
            qnsConfigArray.mWorst = iIntValue2;
        }
        if (this.mQnsProvisioningInfo.hasItem(58) && qnsConfigArray.mGood != 65535 && i == 3 && i2 == 3) {
            int iIntValue3 = this.mQnsProvisioningInfo.getIntegerItem(58).intValue();
            Log.d(this.mLogTag, "provisioning good THLTE3 old:" + qnsConfigArray.mGood + " new:" + iIntValue3);
            qnsConfigArray.mGood = iIntValue3;
        }
        if (this.mQnsProvisioningInfo.hasItem(60) && qnsConfigArray.mGood != 65535 && i == 5 && i2 == 1) {
            int iIntValue4 = this.mQnsProvisioningInfo.getIntegerItem(60).intValue();
            Log.d(this.mLogTag, "provisioning good VOWT_A old:" + qnsConfigArray.mGood + " new:" + iIntValue4);
            qnsConfigArray.mGood = iIntValue4;
        }
        if (this.mQnsProvisioningInfo.hasItem(61) && qnsConfigArray.mBad != 65535 && i == 5 && i2 == 1) {
            int iIntValue5 = this.mQnsProvisioningInfo.getIntegerItem(61).intValue();
            Log.d(this.mLogTag, "provisioning bad VOWT_B old:" + qnsConfigArray.mBad + " new:" + iIntValue5);
            qnsConfigArray.mBad = iIntValue5;
            if (getCarrierId() == 1839 && i3 == 2) {
                qnsConfigArray.mBad = iIntValue5 + 5;
            }
        }
        return qnsConfigArray;
    }

    class FallbackRule {
        final int mBackoffTimeMillis;
        final int mPreferenceMode;
        final Set mReasons;

        FallbackRule(Set set, int i, int i2) {
            this.mReasons = set;
            this.mBackoffTimeMillis = i;
            this.mPreferenceMode = i2;
        }

        int getFallBackTime(int i) {
            if (this.mReasons.contains(Integer.valueOf(i))) {
                return this.mBackoffTimeMillis;
            }
            return 0;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("FallbackRule time:");
            sb.append(this.mBackoffTimeMillis);
            int i = this.mPreferenceMode;
            if (i == -1) {
                sb.append(" ");
            } else if (i == 1) {
                sb.append(" CELL_PREF_MODE");
            } else if (i == 2) {
                sb.append(" WIFI_PREF_MODE");
            }
            sb.append(" reasons:");
            Iterator it = this.mReasons.iterator();
            while (it.hasNext()) {
                sb.append((Integer) it.next());
                sb.append(" ");
            }
            return sb.toString();
        }
    }

    class HandoverRule {
        final int mHandoverRuleType;
        final boolean mIsOnlyForRoaming;
        final Set mNetworkCapabilities;
        final Set mSourceAccessNetworks;
        final Set mTargetAccessNetworks;

        HandoverRule(String str) {
            char c = 0;
            if (TextUtils.isEmpty(str)) {
                throw new IllegalArgumentException("illegal rule " + str);
            }
            Set networkCapabilitiesFromString = Collections.EMPTY_SET;
            String lowerCase = str.trim().toLowerCase(Locale.ROOT);
            String[] strArrSplit = lowerCase.split("\\s*,\\s*");
            int length = strArrSplit.length;
            int i = 0;
            int i2 = 0;
            boolean z = false;
            Set set = null;
            Set set2 = null;
            while (i < length) {
                char c2 = c;
                String[] strArrSplit2 = strArrSplit[i].trim().split("\\s*=\\s*");
                if (strArrSplit2.length != 2) {
                    throw new IllegalArgumentException("illegal rule " + lowerCase + ", tokens=" + Arrays.toString(strArrSplit2));
                }
                String strTrim = strArrSplit2[c2].trim();
                String strTrim2 = strArrSplit2[1].trim();
                try {
                    switch (strTrim.hashCode()) {
                        case -1487597642:
                            if (!strTrim.equals("capabilities")) {
                                throw new IllegalArgumentException("unexpected key " + strTrim);
                            }
                            networkCapabilitiesFromString = QnsUtils.getNetworkCapabilitiesFromString(strTrim2);
                            i++;
                            c = c2;
                            break;
                            break;
                        case -896505829:
                            if (!strTrim.equals("source")) {
                                throw new IllegalArgumentException("unexpected key " + strTrim);
                            }
                            set = (Set) Arrays.stream(strTrim2.split("\\s*\\|\\s*")).map(new QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda1()).map(new Function() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda2
                                @Override // java.util.function.Function
                                public final Object apply(Object obj) {
                                    return Integer.valueOf(QnsConstants.accessNetworkTypeFromString((String) obj));
                                }
                            }).collect(Collectors.toSet());
                            i++;
                            c = c2;
                            break;
                            break;
                        case -880905839:
                            if (!strTrim.equals("target")) {
                                throw new IllegalArgumentException("unexpected key " + strTrim);
                            }
                            set2 = (Set) Arrays.stream(strTrim2.split("\\s*\\|\\s*")).map(new QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda1()).map(new Function() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda2
                                @Override // java.util.function.Function
                                public final Object apply(Object obj) {
                                    return Integer.valueOf(QnsConstants.accessNetworkTypeFromString((String) obj));
                                }
                            }).collect(Collectors.toSet());
                            i++;
                            c = c2;
                            break;
                            break;
                        case 3575610:
                            if (!strTrim.equals("type")) {
                                throw new IllegalArgumentException("unexpected key " + strTrim);
                            }
                            Locale locale = Locale.ROOT;
                            if (strTrim2.toLowerCase(locale).equals("allowed")) {
                                i2 = 1;
                            } else {
                                if (!strTrim2.toLowerCase(locale).equals("disallowed")) {
                                    throw new IllegalArgumentException("unexpected rule type " + strTrim2);
                                }
                                i2 = 2;
                            }
                            i++;
                            c = c2;
                            break;
                            break;
                        case 1366973465:
                            if (!strTrim.equals("roaming")) {
                                throw new IllegalArgumentException("unexpected key " + strTrim);
                            }
                            z = Boolean.parseBoolean(strTrim2);
                            i++;
                            c = c2;
                            break;
                            break;
                        default:
                            throw new IllegalArgumentException("unexpected key " + strTrim);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    FragmentManager$$ExternalSyntheticBUOutline0.m("illegal rule \"", lowerCase, "\", e=", e);
                    throw null;
                }
            }
            if (set == null || set2 == null || set.isEmpty() || set2.isEmpty()) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("Need to specify both source and target. \"", lowerCase);
                throw null;
            }
            if (set.contains(0) && i2 != 2) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("Unknown access network can be only specified in the disallowed rule. \"", lowerCase);
                throw null;
            }
            if (set2.contains(0)) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("Target access networks contains unknown. \"", lowerCase);
                throw null;
            }
            if (i2 == 0) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("Rule type is not specified correctly. \"", lowerCase);
                throw null;
            }
            if (networkCapabilitiesFromString != null && networkCapabilitiesFromString.contains(-1)) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("Network capabilities contains unknown. \"", lowerCase);
                throw null;
            }
            if (!set.contains(5) && !set2.contains(5)) {
                QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticBUOutline0.m("IWLAN must be specified in either source or target access networks.\"", lowerCase);
                throw null;
            }
            this.mSourceAccessNetworks = set;
            this.mTargetAccessNetworks = set2;
            this.mHandoverRuleType = i2;
            this.mNetworkCapabilities = networkCapabilitiesFromString;
            this.mIsOnlyForRoaming = z;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[HandoverRule: type=");
            sb.append(this.mHandoverRuleType == 1 ? "allowed" : "disallowed");
            sb.append(", source=");
            sb.append((String) this.mSourceAccessNetworks.stream().map(new Function() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda3
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return QnsConstants.accessNetworkTypeToString(((Integer) obj).intValue());
                }
            }).collect(Collectors.joining("|")));
            sb.append(", target=");
            sb.append((String) this.mTargetAccessNetworks.stream().map(new Function() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda3
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return QnsConstants.accessNetworkTypeToString(((Integer) obj).intValue());
                }
            }).collect(Collectors.joining("|")));
            sb.append(", isRoaming=");
            sb.append(this.mIsOnlyForRoaming);
            sb.append(", capabilities=");
            sb.append(QnsUtils.networkCapabilitiesToString(this.mNetworkCapabilities));
            sb.append("]");
            return sb.toString();
        }
    }

    class QnsCarrierConfigChangeHandler extends Handler {
        QnsCarrierConfigChangeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 1) {
                return;
            }
            Log.d(QnsCarrierConfigManager.this.mLogTag, "Event received QNS_EVENT_CARRIER_CONFIG_CHANGED");
            if (SubscriptionManager.isValidSubscriptionId(QnsCarrierConfigManager.this.getSubId())) {
                int carrierId = QnsCarrierConfigManager.this.getCarrierId();
                Log.d(QnsCarrierConfigManager.this.mLogTag, "Carrier Id: current=" + QnsCarrierConfigManager.this.mCurrCarrierId + ", new=" + carrierId);
                if (carrierId == 0 || carrierId == -1) {
                    return;
                }
                QnsCarrierConfigManager qnsCarrierConfigManager = QnsCarrierConfigManager.this;
                if (qnsCarrierConfigManager.mCurrCarrierId != carrierId) {
                    qnsCarrierConfigManager.mCurrCarrierId = carrierId;
                    qnsCarrierConfigManager.loadQnsConfigurations();
                    QnsCarrierConfigManager.this.mIsConfigLoaded = true;
                    QnsCarrierConfigManager.this.notifyLoadQnsConfigurationsCompleted();
                    return;
                }
                if (qnsCarrierConfigManager.isQnsConfigChanged()) {
                    Log.d(QnsCarrierConfigManager.this.mLogTag, "Qns Carrier config updated found");
                    QnsCarrierConfigManager.this.notifyQnsConfigurationsChanged();
                }
            }
        }
    }

    QnsCarrierConfigManager(Context context, QnsEventDispatcher qnsEventDispatcher, int i) {
        this.mSlotIndex = i;
        this.mContext = context;
        String str = "QNS_" + QnsCarrierConfigManager.class.getSimpleName() + "_" + i;
        this.mLogTag = str;
        this.mQnsEventDispatcher = qnsEventDispatcher;
        this.mAnspConfigMgr = new QnsCarrierAnspSupportConfig(i);
        HandlerThread handlerThread = new HandlerThread(str);
        handlerThread.start();
        QnsCarrierConfigChangeHandler qnsCarrierConfigChangeHandler = new QnsCarrierConfigChangeHandler(handlerThread.getLooper());
        this.mHandler = qnsCarrierConfigChangeHandler;
        ArrayList arrayList = new ArrayList();
        arrayList.add(1);
        qnsEventDispatcher.registerEvent(arrayList, qnsCarrierConfigChangeHandler);
        qnsCarrierConfigChangeHandler.sendEmptyMessage(1);
    }

    void close() {
        Handler handler = this.mHandler;
        if (handler != null) {
            this.mQnsEventDispatcher.unregisterEvent(handler);
        }
    }

    synchronized PersistableBundle readFromCarrierConfigManager(Context context) {
        CarrierConfigManager carrierConfigManager;
        carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        if (carrierConfigManager == null) {
            throw new IllegalStateException("Carrier config manager is null.");
        }
        return carrierConfigManager.getConfigForSubId(getSubId());
    }

    synchronized PersistableBundle readFromAssets(Context context) {
        PersistableBundle qnsDefaultConfigFromAssets;
        qnsDefaultConfigFromAssets = QnsUtils.readQnsDefaultConfigFromAssets(context, this.mCurrCarrierId);
        if (qnsDefaultConfigFromAssets == null) {
            throw new IllegalStateException("Carrier config manager is null.");
        }
        return qnsDefaultConfigFromAssets;
    }

    void loadQnsConfigurations() {
        PersistableBundle fromCarrierConfigManager = readFromCarrierConfigManager(this.mContext);
        Log.d(this.mLogTag, "CarrierConfig Bundle for Slot: " + this.mSlotIndex + fromCarrierConfigManager);
        PersistableBundle fromAssets = readFromAssets(this.mContext);
        Log.d(this.mLogTag, "AssetConfig Bundle for Slot: " + this.mSlotIndex + fromAssets);
        loadQnsAneSupportConfigurations(fromCarrierConfigManager, fromAssets);
        loadAnspCarrierSupportConfigs(fromCarrierConfigManager, fromAssets);
        this.mAnspConfigMgr.loadQnsAnspSupportArray(fromCarrierConfigManager, fromAssets);
        loadDirectFromCarrierConfigManagerKey(fromCarrierConfigManager);
        loadWfcConfigurations(fromCarrierConfigManager, fromAssets);
        loadMediaThreshold(fromCarrierConfigManager, fromAssets);
    }

    void loadDirectFromCarrierConfigManagerKey(PersistableBundle persistableBundle) {
        loadHandoverRules(persistableBundle, null, "iwlan_handover_policy_string_array");
        loadCarrierConfig(persistableBundle);
    }

    synchronized boolean isQnsConfigChanged() {
        boolean zCheckThresholdConfigChange;
        boolean zCheckHandoverRuleConfigChange;
        PersistableBundle fromCarrierConfigManager = readFromCarrierConfigManager(this.mContext);
        Log.d(this.mLogTag, "Check carrier config for Qns item changefor_slot: " + this.mSlotIndex + "_" + fromCarrierConfigManager);
        PersistableBundle fromAssets = readFromAssets(this.mContext);
        Log.d(this.mLogTag, "Check Asset config for Qns item changefor_slot: " + this.mSlotIndex + "_" + fromAssets);
        zCheckThresholdConfigChange = checkThresholdConfigChange(fromCarrierConfigManager, fromAssets);
        zCheckHandoverRuleConfigChange = checkHandoverRuleConfigChange(fromCarrierConfigManager, null, "iwlan_handover_policy_string_array");
        Log.d(this.mLogTag, "Threshold config changed = " + zCheckThresholdConfigChange + ", IMS handover rule changed = " + zCheckHandoverRuleConfigChange);
        return zCheckThresholdConfigChange || zCheckHandoverRuleConfigChange;
    }

    synchronized boolean checkHandoverRuleConfigChange(PersistableBundle persistableBundle, PersistableBundle persistableBundle2, String str) {
        List listUpdateHandoverRules = updateHandoverRules(persistableBundle, persistableBundle2, str);
        Log.d(this.mLogTag, "New rule:" + listUpdateHandoverRules.toString());
        Log.d(this.mLogTag, "Existing rule:" + this.mHandoverRuleList.toString());
        if (!this.mHandoverRuleList.toString().equals(listUpdateHandoverRules.toString()) && !listUpdateHandoverRules.isEmpty() && !this.mHandoverRuleList.isEmpty()) {
            this.mHandoverRuleList = new ArrayList(listUpdateHandoverRules);
            Log.d(this.mLogTag, "New rule Updated:" + this.mHandoverRuleList);
            listUpdateHandoverRules.clear();
            return true;
        }
        listUpdateHandoverRules.clear();
        return false;
    }

    synchronized boolean checkThresholdConfigChange(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        return this.mAnspConfigMgr.checkQnsAnspConfigChange(persistableBundle, persistableBundle2);
    }

    void loadQnsAneSupportConfigurations(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        this.mIsWfcInAirplaneModeOnSupport = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.support_wfc_during_airplane_mode_bool")).booleanValue();
        this.mIsInCallHoDecisionWlanToWwanWithoutVopsConditionSupported = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.in_call_ho_decision_wlan_to_wwan_without_vops_condition_bool")).booleanValue();
        this.mIsHoGuardOnPreferenceSupport = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.ho_guarding_by_preference_bool")).booleanValue();
        this.mIsServiceBarringCheckSupport = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.support_service_barring_check_bool")).booleanValue();
        this.mIsVideoOverIWLANWithCellularCheckSupport = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.allow_video_over_iwlan_with_cellular_limited_case_bool")).booleanValue();
        this.mIsRoveOutWifiBadGuardTimerConditionsSupported = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.rove_out_policy_with_wifi_bad_guardtimer_conditions_bool")).booleanValue();
        this.mIsAllowImsOverIwlanCellularLimitedCase = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.allow_ims_over_iwlan_cellular_limited_case_bool")).booleanValue();
        this.mIsBlockIwlanInInternationalRoamWithoutWwan = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.block_iwlan_in_international_roaming_without_wwan_bool")).booleanValue();
        this.mIsBlockIpv6OnlyWifi = ((Boolean) getConfig(persistableBundle, persistableBundle2, "qns.block_ipv6_only_wifi_bool")).booleanValue();
        this.mWifiThresBackHaulTimer = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.wifi_rssi_thresholdbackhaul_timer_int")).intValue();
        this.mCellularThresBackHaulTimer = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.cellular_ss_thresholdbackhaul_timer_int")).intValue();
        this.mQnsImsTransportType = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.ims_transport_type_int")).intValue();
        this.mQnsSosTransportType = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.sos_transport_type_int")).intValue();
        this.mQnsMmsTransportType = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.mms_transport_type_int")).intValue();
        this.mQnsXcapSupportedAccessNetworkTypes = (int[]) getConfig(persistableBundle, persistableBundle2, "imsss.xcap_over_ut_supported_rats_int_array");
        this.mQnsCbsTransportType = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.cbs_transport_type_int")).intValue();
        this.mQnsCbsTransportType = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.cbs_transport_type_int")).intValue();
        this.mXcapRatPreference = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.xcap_rat_preference_int")).intValue();
        this.mSosRatPreference = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.sos_rat_preference_int")).intValue();
        this.mMmsRatPreference = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.mms_rat_preference_int")).intValue();
        this.mCbsRatPreference = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.cbs_rat_preference_int")).intValue();
        this.mNetworkEnableHysteresisTimer = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.ims_network_enable_hysteresis_timer_int")).intValue();
        this.mWwanHysteresisTimer = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.ims_wwan_hysteresis_timer_ms_int_array");
        this.mWlanHysteresisTimer = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.ims_wlan_hysteresis_timer_ms_int_array");
        this.mNonImsWwanHysteresisTimer = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.non_ims_wwan_hysteresis_timer_ms_int_array");
        this.mNonImsWlanHysteresisTimer = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.non_ims_wlan_hysteresis_timer_ms_int_array");
        this.mMinimumHandoverGuardingTimer = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.minimum_handover_guarding_timer_ms_int")).intValue();
        this.mWaitingTimerForPreferredTransport = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.waiting_time_for_preferred_transport_when_power_on_int_array");
        this.mAllowMaxIwlanHoCountOnReason = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.in_call_rovein_allowed_and_fallback_reason_int_array");
        this.mHoRestrictTimeOnRtpQuality = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.ho_restrict_time_with_low_rtp_quality_int_array");
        this.mWlanRttBackhaulCheckConfigsOnPing = (String) getConfig(persistableBundle, persistableBundle2, "qns.wlan_rtt_backhaul_check_on_icmp_ping_string");
        this.mFallbackOnInitialConnectionFailure = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.fallback_on_initial_connection_failure_string_array");
        this.mImsAllowedRats = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.ims_cellular_allowed_rat_string_array");
        this.mRoveInGuardTimerConditionThresholdGaps = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.rove_in_threshold_gap_with_guard_timer_string_array");
        this.mSipDialogSessionPolicy = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.sip_dialog_session_policy_int")).intValue();
        this.mAccessNetworkMeasurementHysteresisDb = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.cellular_signal_strength_hysteresis_db_string_array");
        loadFallbackPolicyWithImsRegiFail(persistableBundle, persistableBundle2);
    }

    void loadWfcConfigurations(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        this.mVowifiRegistrationTimerForVowifiActivation = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.vowifi_registation_timer_for_vowifi_activation_int")).intValue();
    }

    void loadFallbackPolicyWithImsRegiFail(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        synchronized (this) {
            try {
                this.mFallbackWwanRuleWithImsUnregistered.clear();
                String[] strArr = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.fallback_wwan_ims_unregistration_reason_string_array");
                String str = this.mLogTag;
                if (strArr != null) {
                    Log.d(str, "loadFallbackPolicyWithImsRegiFail" + strArr.length);
                    int length = strArr.length;
                    for (int i = 0; i < length; i++) {
                        String str2 = strArr[i];
                        Log.d(this.mLogTag, " ruleString1:" + str2);
                        FallbackRule fallbackRule = parseFallbackRule(str2);
                        if (fallbackRule != null) {
                            this.mFallbackWwanRuleWithImsUnregistered.add(fallbackRule);
                        }
                    }
                } else {
                    Log.d(str, "Config FallbackWwanRuleWithImsUnregistered is null");
                }
                this.mFallbackWwanRuleWithImsHoRegisterFail.clear();
                String[] strArr2 = (String[]) getConfig(persistableBundle, persistableBundle2, "qns.fallback_wwan_ims_ho_register_fail_reason_string_array");
                String str3 = this.mLogTag;
                if (strArr2 != null) {
                    Log.d(str3, "loadFallbackPolicyWithImsRegiFail2:" + strArr2.length);
                    for (String str4 : strArr2) {
                        Log.d(this.mLogTag, " ruleString2:" + str4);
                        FallbackRule fallbackRule2 = parseFallbackRule(str4);
                        if (fallbackRule2 != null) {
                            this.mFallbackWwanRuleWithImsHoRegisterFail.add(fallbackRule2);
                        }
                    }
                } else {
                    Log.d(str3, "Config mFallbackWwanRuleWithImsHoRegisterFail is null");
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private FallbackRule parseFallbackRule(String str) {
        String strTrim;
        if (TextUtils.isEmpty(str)) {
            throw new IllegalArgumentException("illegal rule " + str);
        }
        ArraySet arraySet = new ArraySet();
        String lowerCase = str.trim().toLowerCase(Locale.ROOT);
        String[] strArrSplit = lowerCase.split("\\s*,\\s*");
        int length = strArrSplit.length;
        int i = 0;
        int i2 = -1;
        int i3 = 0;
        int i4 = 0;
        while (true) {
            if (i3 < length) {
                String[] strArrSplit2 = strArrSplit[i3].trim().split("\\s*=\\s*");
                if (strArrSplit2.length != 2) {
                    throw new IllegalArgumentException("illegal rule " + lowerCase + ", tokens=" + Arrays.toString(strArrSplit2));
                }
                strTrim = strArrSplit2[i].trim();
                String strTrim2 = strArrSplit2[1].trim();
                try {
                    int iHashCode = strTrim.hashCode();
                    if (iHashCode == -1459831589) {
                        if (!strTrim.equals("preference")) {
                            break;
                        }
                        if (strTrim2.equals("cell")) {
                            i2 = 1;
                        } else if (strTrim2.equals("wifi")) {
                            i2 = 2;
                        }
                        i3++;
                        i = 0;
                    } else if (iHashCode == 3560141) {
                        if (!strTrim.equals("time")) {
                            break;
                        }
                        i4 = Integer.parseInt(strTrim2);
                        i3++;
                        i = 0;
                    } else {
                        if (iHashCode != 94434409 || !strTrim.equals("cause")) {
                            break;
                        }
                        String[] strArrSplit3 = strTrim2.trim().split("\\s*\\|\\s*");
                        int length2 = strArrSplit3.length;
                        int i5 = i;
                        while (i5 < length2) {
                            String str2 = strArrSplit3[i5];
                            if (!str2.contains("~")) {
                                arraySet.add(Integer.valueOf(Integer.parseInt(str2)));
                            } else {
                                String[] strArrSplit4 = str2.trim().split("\\s*~\\s*");
                                int i6 = Integer.parseInt(strArrSplit4[1]);
                                for (int i7 = Integer.parseInt(strArrSplit4[i]); i7 <= i6; i7++) {
                                    arraySet.add(Integer.valueOf(i7));
                                }
                            }
                            i5++;
                            i = 0;
                        }
                        i3++;
                        i = 0;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    FragmentManager$$ExternalSyntheticBUOutline0.m("illegal rule \"", lowerCase, "\", e=", e);
                    return null;
                }
            } else {
                if (arraySet.size() > 0) {
                    return new FallbackRule(arraySet, i4, i2);
                }
                return null;
            }
        }
        throw new IllegalArgumentException("unexpected key " + strTrim);
    }

    private synchronized Object getConfig(PersistableBundle persistableBundle, PersistableBundle persistableBundle2, String str) {
        return QnsUtils.getConfig(persistableBundle, persistableBundle2, str);
    }

    void loadHandoverRules(PersistableBundle persistableBundle, PersistableBundle persistableBundle2, String str) {
        synchronized (this) {
            this.mHandoverRuleList.clear();
            String[] strArr = (String[]) getConfig(persistableBundle, persistableBundle2, str);
            if (strArr != null) {
                for (String str2 : strArr) {
                    Log.d(this.mLogTag, "loadHandoverRules: " + str2);
                    try {
                        this.mHandoverRuleList.add(new HandoverRule(str2));
                    } catch (IllegalArgumentException e) {
                        Log.d(this.mLogTag, "loadHandoverRules: " + e.getMessage());
                    }
                }
            }
        }
    }

    void loadMediaThreshold(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        this.mRTPMetricsData[0] = ((Integer) getConfig(persistableBundle, null, "imsvoice.rtp_jitter_threshold_millis_int")).intValue();
        this.mRTPMetricsData[1] = ((Integer) getConfig(persistableBundle, null, "imsvoice.rtp_packet_loss_rate_threshold_int")).intValue();
        long jLongValue = ((Long) getConfig(persistableBundle, null, "imsvoice.rtp_inactivity_time_threshold_millis_long")).longValue();
        int[] iArr = this.mRTPMetricsData;
        iArr[3] = (int) jLongValue;
        iArr[2] = ((Integer) getConfig(persistableBundle, persistableBundle2, "qns.media_threshold_rtp_packet_loss_time_millis")).intValue();
    }

    List updateHandoverRules(PersistableBundle persistableBundle, PersistableBundle persistableBundle2, String str) {
        ArrayList arrayList = new ArrayList();
        synchronized (this) {
            String[] strArr = (String[]) getConfig(persistableBundle, persistableBundle2, str);
            if (strArr != null) {
                for (String str2 : strArr) {
                    Log.d(this.mLogTag, "UpdateHandoverRules: " + str2);
                    try {
                        Log.d(this.mLogTag, "Rule Updated");
                        arrayList.add(new HandoverRule(str2));
                    } catch (IllegalArgumentException e) {
                        Log.d(this.mLogTag, "UpdateHandoverRules: " + e.getMessage());
                    }
                }
            }
        }
        return arrayList;
    }

    void loadCarrierConfig(PersistableBundle persistableBundle) {
        this.mIsMmtelCapabilityRequired = (int[]) getConfig(persistableBundle, null, "ims.ims_pdn_enabled_in_no_vops_support_int_array");
        this.mIsVolteRoamingSupported = ((Boolean) getConfig(persistableBundle, null, "imsvoice.carrier_volte_roaming_available_bool")).booleanValue();
    }

    int getCarrierId() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        if (telephonyManager != null) {
            return telephonyManager.createForSubscriptionId(QnsUtils.getSubId(this.mContext, this.mSlotIndex)).getSimCarrierId();
        }
        return 0;
    }

    int getSubId() {
        int subId = QnsUtils.getSubId(this.mContext, this.mSlotIndex);
        this.mSubId = subId;
        return subId;
    }

    protected void notifyLoadQnsConfigurationsCompleted() {
        QnsRegistrantList qnsRegistrantList = this.mQnsCarrierConfigLoadedRegistrants;
        if (qnsRegistrantList != null) {
            qnsRegistrantList.notifyRegistrants();
        } else {
            Log.d(this.mLogTag, "notifyLoadQnsConfigurationsCompleted. no Registrant.");
        }
    }

    protected void notifyQnsConfigurationsChanged() {
        QnsRegistrantList qnsRegistrantList = this.mQnsCarrierConfigChangedRegistrants;
        if (qnsRegistrantList != null) {
            qnsRegistrantList.notifyRegistrants();
        } else {
            Log.d(this.mLogTag, "notifyQnsConfigurationsChanged. no Registrant.");
        }
    }

    void registerForConfigurationLoaded(Handler handler, int i) {
        this.mQnsCarrierConfigLoadedRegistrants.addUnique(handler, i, null);
        if (this.mIsConfigLoaded) {
            handler.sendEmptyMessage(i);
        }
    }

    void registerForConfigurationChanged(Handler handler, int i) {
        this.mQnsCarrierConfigChangedRegistrants.addUnique(handler, i, null);
    }

    void unregisterForConfigurationLoaded(Handler handler) {
        this.mQnsCarrierConfigLoadedRegistrants.remove(handler);
    }

    void unregisterForConfigurationChanged(Handler handler) {
        this.mQnsCarrierConfigChangedRegistrants.remove(handler);
    }

    boolean allowWFCOnAirplaneModeOn() {
        return this.mIsWfcInAirplaneModeOnSupport;
    }

    boolean isInCallHoDecisionWlanToWwanWithoutVopsCondition() {
        return this.mIsInCallHoDecisionWlanToWwanWithoutVopsConditionSupported;
    }

    boolean isMmtelCapabilityRequired(int i) {
        int[] iArr = this.mIsMmtelCapabilityRequired;
        if (iArr != null && iArr.length != 0) {
            for (int i2 : iArr) {
                if ((i2 == 0 && i == 0) || (i2 == 1 && i == 1)) {
                    return false;
                }
            }
        }
        return true;
    }

    boolean isVolteRoamingSupported(int i) {
        if (i == 1) {
            return this.mIsVolteRoamingSupported;
        }
        return true;
    }

    boolean allowVideoOverIWLANWithCellularLimitedCase() {
        return this.mIsVideoOverIWLANWithCellularCheckSupport;
    }

    boolean isHandoverAllowedByPolicy(int i, int i2, int i3, int i4) {
        Log.d(this.mLogTag, "isHandoverAllowedByPolicy netCapability: " + QnsUtils.getNameOfNetCapability(i) + " srcAccessNetwork:" + QnsConstants.accessNetworkTypeToString(i2) + " destAccessNetwork:" + QnsConstants.accessNetworkTypeToString(i3) + "  " + QnsConstants.coverageToString(i4));
        for (HandoverRule handoverRule : this.mHandoverRuleList) {
            if (!handoverRule.mIsOnlyForRoaming || i4 == 1) {
                if (handoverRule.mSourceAccessNetworks.contains(Integer.valueOf(i2)) && handoverRule.mTargetAccessNetworks.contains(Integer.valueOf(i3)) && (handoverRule.mNetworkCapabilities.isEmpty() || handoverRule.mNetworkCapabilities.contains(Integer.valueOf(i)))) {
                    int i5 = handoverRule.mHandoverRuleType;
                    String str = this.mLogTag;
                    if (i5 == 2) {
                        Log.d(str, "isHandoverAllowedByPolicy:Not allowed by policy " + handoverRule);
                        return false;
                    }
                    Log.d(str, "isHandoverAllowedByPolicy: allowed by policy " + handoverRule);
                    return true;
                }
            }
        }
        Log.d(this.mLogTag, "isHandoverAllowedByPolicy: Did not find matching rule. ");
        return i == 4;
    }

    boolean isServiceBarringCheckSupported() {
        return this.mIsServiceBarringCheckSupport;
    }

    boolean isGuardTimerHysteresisOnPrefSupported() {
        return this.mIsHoGuardOnPreferenceSupport;
    }

    boolean isHysteresisTimerEnabled(int i) {
        int i2 = this.mNetworkEnableHysteresisTimer;
        return i2 == 2 || i2 == i;
    }

    boolean isTransportTypeSelWithoutSSInRoamSupported() {
        return this.mAnspSupportConfigArray[0];
    }

    boolean isCurrentTransportTypeInVoiceCallSupported() {
        return this.mAnspSupportConfigArray[1];
    }

    boolean isOverrideImsPreferenceSupported() {
        return this.mAnspSupportConfigArray[2];
    }

    boolean isChooseWfcPreferredTransportInBothBadCondition(int i) {
        int[] iArr = this.mIsWfcPreferredTransportRequired;
        if (iArr != null && iArr.length != 0) {
            for (int i2 : iArr) {
                if (i == i2) {
                    return true;
                }
            }
        }
        return false;
    }

    int getWaitingTimerForPreferredTransportOnPowerOn(int i) {
        if (i == 1) {
            return this.mWaitingTimerForPreferredTransport[0];
        }
        if (i == 2) {
            return this.mWaitingTimerForPreferredTransport[1];
        }
        Log.d(this.mLogTag, "Invalid transport type, return the default timer.");
        return 0;
    }

    int getWIFIRssiBackHaulTimer() {
        return this.mWifiThresBackHaulTimer;
    }

    int getCellularSSBackHaulTimer() {
        return this.mCellularThresBackHaulTimer;
    }

    int getHoRestrictedTimeOnLowRTPQuality(int i) {
        if (i == 2) {
            return this.mHoRestrictTimeOnRtpQuality[0];
        }
        if (i == 1) {
            return this.mHoRestrictTimeOnRtpQuality[1];
        }
        return 0;
    }

    int getQnsSupportedTransportType(int i) {
        if (i == 4) {
            return this.mQnsImsTransportType;
        }
        if (i == 10) {
            return this.mQnsSosTransportType;
        }
        if (i == 0) {
            return this.mQnsMmsTransportType;
        }
        if (i != 9) {
            if (i == 5) {
                return this.mQnsCbsTransportType;
            }
            return -1;
        }
        final HashSet hashSet = new HashSet();
        int[] iArr = this.mQnsXcapSupportedAccessNetworkTypes;
        if (iArr != null) {
            Arrays.stream(iArr).forEach(new IntConsumer() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$$ExternalSyntheticLambda3
                @Override // java.util.function.IntConsumer
                public final void accept(int i2) {
                    hashSet.add(Integer.valueOf(QnsUtils.getTransportTypeFromAccessNetwork(i2)));
                }
            });
        }
        if (hashSet.contains(2)) {
            return hashSet.contains(1) ? 2 : 1;
        }
        return 0;
    }

    int getWwanHysteresisTimer(int i, int i2) {
        if (this.mQnsProvisioningInfo.hasItem(62)) {
            return this.mQnsProvisioningInfo.getIntegerItem(62).intValue();
        }
        if (i != 0) {
            if (i != 4) {
                if (i != 5 && i != 9) {
                    if (i != 10) {
                        return 0;
                    }
                }
            }
            if (i2 == 0) {
                return this.mWwanHysteresisTimer[0];
            }
            if (i2 == 1) {
                return this.mWwanHysteresisTimer[1];
            }
            if (i2 == 2) {
                return this.mWwanHysteresisTimer[2];
            }
            return 0;
        }
        int[] iArr = this.mNonImsWwanHysteresisTimer;
        if (i2 == 0) {
            return iArr[0];
        }
        return iArr[1];
    }

    int getWlanHysteresisTimer(int i, int i2) {
        if (this.mQnsProvisioningInfo.hasItem(63)) {
            return this.mQnsProvisioningInfo.getIntegerItem(63).intValue();
        }
        if (i != 0) {
            if (i != 4) {
                if (i != 5 && i != 9) {
                    if (i != 10) {
                        return 0;
                    }
                }
            }
            if (i2 == 0) {
                return this.mWlanHysteresisTimer[0];
            }
            if (i2 == 1) {
                return this.mWlanHysteresisTimer[1];
            }
            if (i2 == 2) {
                return this.mWlanHysteresisTimer[2];
            }
            return 0;
        }
        int[] iArr = this.mNonImsWlanHysteresisTimer;
        if (i2 == 0) {
            return iArr[0];
        }
        return iArr[1];
    }

    int getMinimumHandoverGuardingTimer() {
        int i = this.mMinimumHandoverGuardingTimer;
        if (i <= 0) {
            return 0;
        }
        if (i >= 5000) {
            return 5000;
        }
        return i;
    }

    int getThresholdGapWithGuardTimer(int i, int i2) {
        return getValueForMeasurementType(i, i2, this.mRoveInGuardTimerConditionThresholdGaps);
    }

    public int getWwanHysteresisDbLevel(int i, int i2) {
        int valueForMeasurementType = getValueForMeasurementType(i, i2, this.mAccessNetworkMeasurementHysteresisDb);
        if (valueForMeasurementType >= 0) {
            return valueForMeasurementType;
        }
        return 0;
    }

    private int getValueForMeasurementType(int i, int i2, String[] strArr) {
        int i3 = 0;
        if (strArr == null) {
            return 0;
        }
        for (String str : strArr) {
            if (str != null && !str.isEmpty()) {
                String[] strArrSplit = str.split(":");
                String str2 = (String) sAccessNetworkMap.get(Integer.valueOf(i));
                String str3 = (String) sMeasTypeMap.get(Integer.valueOf(i2));
                try {
                    if (strArrSplit.length == 3 && strArrSplit[i3].equalsIgnoreCase(str2) && strArrSplit[1].equalsIgnoreCase(str3)) {
                        return Integer.parseInt(strArrSplit[2]);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return i3;
    }

    boolean hasThresholdGapWithGuardTimer() {
        return this.mRoveInGuardTimerConditionThresholdGaps != null;
    }

    QnsConfigArray getThresholdByPref(int i, int i2, int i3, int i4) {
        int[] anspCarrierThreshold = null;
        if (i == 0 || i3 == 0) {
            return null;
        }
        String str = (String) sAccessNetworkMap.get(Integer.valueOf(i));
        String str2 = (String) sMeasTypeMap.get(Integer.valueOf(i3));
        String str3 = (String) sCallTypeMap.get(Integer.valueOf(i2));
        if (str == null || str2 == null || str3 == null) {
            return new QnsConfigArray(65535, 65535, 65535);
        }
        if (i == 5 && i4 == 2) {
            anspCarrierThreshold = this.mAnspConfigMgr.getAnspCarrierThreshold("qns.override_wifi_pref_" + str3 + "_" + str + "_" + str2 + "_int_array");
        }
        if (anspCarrierThreshold == null || anspCarrierThreshold.length < 2) {
            anspCarrierThreshold = this.mAnspConfigMgr.getAnspCarrierThreshold("qns." + str3 + "_" + str + "_" + str2 + "_int_array");
        }
        if (anspCarrierThreshold == null || anspCarrierThreshold.length < 2) {
            return new QnsConfigArray(65535, 65535, 65535);
        }
        if (5 == i || anspCarrierThreshold.length == 2) {
            return applyProvisioningInfo(new QnsConfigArray(anspCarrierThreshold[0], anspCarrierThreshold[1]), i, i3, i2);
        }
        return applyProvisioningInfo(new QnsConfigArray(anspCarrierThreshold[0], anspCarrierThreshold[1], anspCarrierThreshold[2]), i, i3, i2);
    }

    QnsConfigArray getWifiRssiThresholdWithoutCellular(int i) {
        String str = (String) sCallTypeMap.get(Integer.valueOf(i));
        if (str == null) {
            return new QnsConfigArray(65535, 65535, 65535);
        }
        int[] anspCarrierThreshold = this.mAnspConfigMgr.getAnspCarrierThreshold("qns." + str + "_wifi_rssi_without_cellular_int_array");
        if (anspCarrierThreshold == null || anspCarrierThreshold.length < 2) {
            return new QnsConfigArray(65535, 65535, 65535);
        }
        return new QnsConfigArray(anspCarrierThreshold[0], anspCarrierThreshold[1]);
    }

    String[] getPolicy(int i, AccessNetworkSelectionPolicy.PreCondition preCondition) {
        String str = "qns.condition_" + QnsConstants.directionToString(i).toLowerCase() + "_" + QnsConstants.callTypeToString(preCondition.getCallType()).toLowerCase() + "_" + QnsConstants.preferenceToString(preCondition.getPreference()).toLowerCase() + "_" + QnsConstants.coverageToString(preCondition.getCoverage()).toLowerCase() + "_";
        if (preCondition instanceof AccessNetworkSelectionPolicy.GuardingPreCondition) {
            String[] anspCarrierPolicy = this.mAnspConfigMgr.getAnspCarrierPolicy(str + QnsConstants.guardingToString(((AccessNetworkSelectionPolicy.GuardingPreCondition) preCondition).getGuarding()).toLowerCase() + "_string_array");
            if (anspCarrierPolicy != null) {
                return anspCarrierPolicy;
            }
        }
        return this.mAnspConfigMgr.getAnspCarrierPolicy(str.concat("string_array"));
    }

    RtpMetricsConfig getRTPMetricsData() {
        int[] iArr = this.mRTPMetricsData;
        return new RtpMetricsConfig(iArr[0], iArr[1], iArr[2], iArr[3]);
    }

    int getFallbackTimeImsUnregistered(int i, int i2) {
        int i3;
        Log.d(this.mLogTag, "getFallbackTimeImsUnregistered reason:" + i + " prefMode:" + i2);
        for (FallbackRule fallbackRule : this.mFallbackWwanRuleWithImsUnregistered) {
            Log.d(this.mLogTag, fallbackRule.toString());
            if (i2 != 0 && ((i3 = fallbackRule.mPreferenceMode) == -1 || i3 == i2)) {
                int fallBackTime = fallbackRule.getFallBackTime(i);
                if (fallBackTime > 0) {
                    Log.d(this.mLogTag, "getFallbackTimeImsUnregistered fallbackTime:" + fallBackTime);
                    return fallBackTime;
                }
            }
        }
        Log.d(this.mLogTag, "getFallbackTimeImsUnregistered fallbackTime:0");
        return 0;
    }

    int getFallbackTimeImsHoRegisterFailed(int i, int i2) {
        int i3;
        Log.d(this.mLogTag, "getFallbackTimeImsHoRegisterFailed reason:" + i + " prefMode:" + i2);
        for (FallbackRule fallbackRule : this.mFallbackWwanRuleWithImsHoRegisterFail) {
            if (i2 != 0 && ((i3 = fallbackRule.mPreferenceMode) == -1 || i3 == i2)) {
                Log.d(this.mLogTag, fallbackRule.toString());
                int fallBackTime = fallbackRule.getFallBackTime(i);
                Log.d(this.mLogTag, "getFallbackTimeImsHoRegisterFailed fallback time: " + fallBackTime);
                if (fallBackTime > 0) {
                    return fallBackTime;
                }
            }
        }
        Log.d(this.mLogTag, "getFallbackTimeImsHoRegisterFailed fallback time: 0");
        return 0;
    }

    void loadAnspCarrierSupportConfigs(PersistableBundle persistableBundle, PersistableBundle persistableBundle2) {
        String[] strArr = {"qns.roam_transport_type_selection_without_signal_strength_bool", "qns.prefer_current_transport_type_in_voice_call_bool", "qns.override_cell_pref_to_ims_pref_home"};
        int i = 0;
        for (int i2 = 0; i2 < 3; i2++) {
            this.mAnspSupportConfigArray[i] = ((Boolean) getConfig(persistableBundle, persistableBundle2, strArr[i2])).booleanValue();
            i++;
        }
        this.mIsWfcPreferredTransportRequired = (int[]) getConfig(persistableBundle, persistableBundle2, "qns.choose_wfc_preferred_transport_in_both_bad_condition_int_array");
    }

    List getQnsSupportedNetCapabilities() {
        ArrayList arrayList = new ArrayList();
        int i = this.mQnsImsTransportType;
        if (i == 1 || i == 2) {
            arrayList.add(4);
        }
        int i2 = this.mQnsSosTransportType;
        if (i2 == 1 || i2 == 2) {
            arrayList.add(10);
        }
        int i3 = this.mQnsMmsTransportType;
        if (i3 == 1 || i3 == 2) {
            arrayList.add(0);
        }
        int[] iArr = this.mQnsXcapSupportedAccessNetworkTypes;
        if (iArr != null && Arrays.stream(iArr).anyMatch(new IntPredicate() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$$ExternalSyntheticLambda2
            @Override // java.util.function.IntPredicate
            public final boolean test(int i4) {
                return QnsCarrierConfigManager.$r8$lambda$7MJUmw2MJCFydVsaVAgsqAdxIWY(i4);
            }
        })) {
            arrayList.add(9);
        }
        int i4 = this.mQnsCbsTransportType;
        if (i4 != 1 && i4 != 2) {
            return arrayList;
        }
        arrayList.add(5);
        return arrayList;
    }

    public static /* synthetic */ boolean $r8$lambda$7MJUmw2MJCFydVsaVAgsqAdxIWY(int i) {
        return QnsUtils.getTransportTypeFromAccessNetwork(i) == 2;
    }

    boolean isAccessNetworkAllowed(final int i, int i2) {
        if (i2 != 4) {
            if (i2 == 9) {
                int[] iArr = this.mQnsXcapSupportedAccessNetworkTypes;
                return iArr != null && Arrays.stream(iArr).anyMatch(new IntPredicate() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$$ExternalSyntheticLambda1
                    @Override // java.util.function.IntPredicate
                    public final boolean test(int i3) {
                        return QnsCarrierConfigManager.$r8$lambda$4mpEFIWQBQzRqCnrNu6hblUegIo(i, i3);
                    }
                });
            }
            if (i2 != 10) {
                return false;
            }
        }
        final String str = (String) sRatStringMatcher.get(Integer.valueOf(i));
        String[] strArr = this.mImsAllowedRats;
        return (strArr == null || str == null || !Arrays.stream(strArr).anyMatch(new Predicate() { // from class: com.android.telephony.qns.QnsCarrierConfigManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return TextUtils.equals((String) obj, str);
            }
        })) ? false : true;
    }

    public static /* synthetic */ boolean $r8$lambda$4mpEFIWQBQzRqCnrNu6hblUegIo(int i, int i2) {
        return i == i2;
    }

    int getQnsMaxIwlanHoCountDuringCall() {
        int[] iArr = this.mAllowMaxIwlanHoCountOnReason;
        if (iArr[0] <= 0) {
            iArr[0] = -1;
        }
        return iArr[0];
    }

    int getQnsIwlanHoRestrictReason() {
        int[] iArr = this.mAllowMaxIwlanHoCountOnReason;
        if (iArr[1] <= 0) {
            iArr[1] = -1;
        }
        return iArr[1];
    }

    boolean allowImsOverIwlanCellularLimitedCase() {
        return this.mIsAllowImsOverIwlanCellularLimitedCase;
    }

    boolean blockIwlanInInternationalRoamWithoutWwan() {
        return this.mIsBlockIwlanInInternationalRoamWithoutWwan;
    }

    boolean blockIpv6OnlyWifi() {
        return this.mIsBlockIpv6OnlyWifi;
    }

    int getVowifiRegistrationTimerForVowifiActivation() {
        return this.mVowifiRegistrationTimerForVowifiActivation;
    }

    int getRatPreference(int i) {
        if (i == 0) {
            return this.mMmsRatPreference;
        }
        if (i == 5) {
            return this.mCbsRatPreference;
        }
        if (i == 9) {
            return this.mXcapRatPreference;
        }
        if (i != 10) {
            return 0;
        }
        return this.mSosRatPreference;
    }

    String getWlanRttServerAddressConfig() {
        String str;
        String[] wlanRttPingConfigs = getWlanRttPingConfigs();
        if (wlanRttPingConfigs == null || (str = wlanRttPingConfigs[0]) == null || str.isEmpty()) {
            return null;
        }
        return wlanRttPingConfigs[0];
    }

    int[] getWlanRttOtherConfigs() {
        int[] iArr = new int[5];
        String[] wlanRttPingConfigs = getWlanRttPingConfigs();
        if (wlanRttPingConfigs != null && !wlanRttPingConfigs[0].isEmpty()) {
            for (int i = 1; i < 6; i++) {
                String str = wlanRttPingConfigs[i];
                if (str != null) {
                    iArr[i - 1] = Integer.parseInt(str);
                }
            }
        }
        return iArr;
    }

    int getWlanRttFallbackHystTimer() {
        String str;
        String[] wlanRttPingConfigs = getWlanRttPingConfigs();
        if (wlanRttPingConfigs == null || wlanRttPingConfigs[0].isEmpty() || (str = wlanRttPingConfigs[6]) == null) {
            return 0;
        }
        return Integer.parseInt(str);
    }

    private String[] getWlanRttPingConfigs() {
        String str = this.mWlanRttBackhaulCheckConfigsOnPing;
        if (str == null) {
            return null;
        }
        return str.split(",");
    }

    int[] getInitialDataConnectionFallbackConfig(int i) {
        String str;
        String str2;
        String str3;
        String str4;
        int[] iArr = new int[4];
        String[] fallbackConfigForNetCapability = getFallbackConfigForNetCapability(i);
        if (fallbackConfigForNetCapability != null && (str = fallbackConfigForNetCapability[0]) != null && str.length() > 0) {
            iArr[0] = 1;
            if (fallbackConfigForNetCapability.length > 1 && (str4 = fallbackConfigForNetCapability[1]) != null && !str4.isEmpty()) {
                iArr[1] = Integer.parseInt(fallbackConfigForNetCapability[1]);
            }
            if (fallbackConfigForNetCapability.length > 2 && (str3 = fallbackConfigForNetCapability[2]) != null && !str3.isEmpty()) {
                iArr[2] = Integer.parseInt(fallbackConfigForNetCapability[2]);
            }
            if (fallbackConfigForNetCapability.length > 4 && (str2 = fallbackConfigForNetCapability[4]) != null && !str2.isEmpty()) {
                iArr[3] = Integer.parseInt(fallbackConfigForNetCapability[4]);
            }
        }
        return iArr;
    }

    int getFallbackGuardTimerOnInitialConnectionFail(int i) {
        String str;
        String str2;
        String str3;
        String str4;
        String[] fallbackConfigForNetCapability = getFallbackConfigForNetCapability(i);
        if (fallbackConfigForNetCapability == null || (str = fallbackConfigForNetCapability[0]) == null || str.length() <= 0 || (((fallbackConfigForNetCapability.length <= 1 || (str4 = fallbackConfigForNetCapability[1]) == null || str4.isEmpty()) && (fallbackConfigForNetCapability.length <= 2 || (str2 = fallbackConfigForNetCapability[2]) == null || str2.isEmpty())) || fallbackConfigForNetCapability.length <= 3 || (str3 = fallbackConfigForNetCapability[3]) == null || str3.isEmpty())) {
            return 0;
        }
        return Integer.parseInt(fallbackConfigForNetCapability[3]);
    }

    private String[] getFallbackConfigForNetCapability(int i) {
        String[] strArr = this.mFallbackOnInitialConnectionFailure;
        if (strArr == null || strArr.length <= 0) {
            return null;
        }
        String nameOfNetCapability = QnsUtils.getNameOfNetCapability(i);
        for (String str : this.mFallbackOnInitialConnectionFailure) {
            Log.d(this.mLogTag, "Fallback On Initial Failure enabled for " + str);
            if (str.contains(nameOfNetCapability)) {
                return str.split(":");
            }
        }
        return null;
    }

    int getSipDialogSessionPolicy() {
        return this.mSipDialogSessionPolicy;
    }

    class QnsConfigArray {
        int mGood = 65535;
        int mBad = 65535;
        int mWorst = 65535;

        QnsConfigArray(int i, int i2, int i3) {
            set(i, i2, i3);
        }

        QnsConfigArray(int i, int i2) {
            set(i, i2, 65535);
        }

        void set(int i, int i2, int i3) {
            this.mGood = i;
            this.mBad = i2;
            this.mWorst = i3;
        }

        public String toString() {
            return "QnsConfigArray{Good=" + this.mGood + ", Bad=" + this.mBad + ", Worst=" + this.mWorst + '}';
        }
    }

    class RtpMetricsConfig {
        final int mJitter;
        final int mNoRtpInterval;
        final int mPktLossRate;
        final int mPktLossTime;

        RtpMetricsConfig(int i, int i2, int i3, int i4) {
            this.mJitter = i;
            this.mPktLossRate = i2;
            this.mPktLossTime = i3;
            this.mNoRtpInterval = i4;
        }

        public String toString() {
            return "RtpMetricsConfig{mJitter=" + this.mJitter + ", mPktLossRate=" + this.mPktLossRate + ", mPktLossTime=" + this.mPktLossTime + ", mNoRtpInterval=" + this.mNoRtpInterval + '}';
        }
    }

    QnsCarrierAnspSupportConfig getQnsCarrierAnspSupportConfig() {
        return this.mAnspConfigMgr;
    }
}
