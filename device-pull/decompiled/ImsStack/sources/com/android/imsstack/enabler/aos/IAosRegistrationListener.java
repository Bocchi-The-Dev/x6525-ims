package com.android.imsstack.enabler.aos;

import android.net.Uri;
import android.util.Pair;
import com.android.imsstack.core.agents.SimAgent;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public interface IAosRegistrationListener {
    void notifyAssociatedUriChanged(Uri[] uriArr);

    void notifyCapabilitiesUpdateFailed(int i, NetworkType networkType, int i2);

    void notifyCapabilitiesUpdated(IAosRegistration.CapabilityPairs capabilityPairs);

    void notifyDeregistered(int i, NetworkType networkType, ReasonCode reasonCode, String str, int i2);

    void notifyDeregistering(int i);

    void notifyImsFeatureChanged(int i, NetworkType networkType, int i2);

    void notifyRegEventStateChanged(int i, Set set);

    void notifyRegistered(int i, NetworkType networkType, int i2, Set set);

    void notifyRegistering(int i, NetworkType networkType, int i2, Set set);

    void notifyTechnologyChangeFailed(int i, NetworkType networkType, ReasonCode reasonCode, String str);

    public enum RegistrationState {
        DEREGISTERED(0),
        REGISTERING(1),
        REGISTERED(2);

        private final int mValue;

        RegistrationState(int i) {
            this.mValue = i;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase(Locale.US);
        }
    }

    public abstract class RegistrationType {
        public static int of(int i) {
            if (i == 0 || i == 1 || i == 2) {
                return i;
            }
            return 0;
        }

        public static String toString(int i) {
            if (i == 0) {
                return "NORMAL";
            }
            if (i == 1) {
                return "EMERGENCY";
            }
            if (i == 2) {
                return "FAKE";
            }
            return "NONE";
        }
    }

    public enum NetworkType {
        NONE(-1),
        LTE(0),
        IWLAN(1),
        CROSS_SIM(2),
        NR(3),
        UTRAN(4);

        private final int mValue;

        NetworkType(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }

        public static NetworkType of(final int i) {
            return (NetworkType) Arrays.stream(values()).filter(new Predicate() { // from class: com.android.imsstack.enabler.aos.IAosRegistrationListener$NetworkType$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return IAosRegistrationListener.NetworkType.$r8$lambda$j2xqqv3DPR7IwTj_NigIn8FePRo(i, (IAosRegistrationListener.NetworkType) obj);
                }
            }).findFirst().orElse(NONE);
        }

        public static /* synthetic */ boolean $r8$lambda$j2xqqv3DPR7IwTj_NigIn8FePRo(int i, NetworkType networkType) {
            return networkType.mValue == i;
        }
    }

    public abstract class Capability {
        public static String toString(int i) {
            StringBuilder sb = new StringBuilder("[");
            IAosRegistrationListener.appendToken(sb, i, 1, "voice");
            IAosRegistrationListener.appendToken(sb, i, 2, "video");
            IAosRegistrationListener.appendToken(sb, i, 4, "ut");
            IAosRegistrationListener.appendToken(sb, i, 8, "sms");
            IAosRegistrationListener.appendToken(sb, i, 16, "call_composer");
            IAosRegistrationListener.appendToken(sb, i, 32, "call_composer_business_only");
            IAosRegistrationListener.appendToken(sb, i, 64, "options_uce");
            IAosRegistrationListener.appendToken(sb, i, 128, "presence_uce");
            IAosRegistrationListener.appendToken(sb, i, 2048, "text");
            sb.append("]");
            return sb.toString();
        }
    }

    public abstract class FeatureTagMask {
        public static String toString(int i) {
            StringBuilder sb = new StringBuilder("[");
            IAosRegistrationListener.appendToken(sb, i, 1, "mmtel");
            IAosRegistrationListener.appendToken(sb, i, 2, "video");
            IAosRegistrationListener.appendToken(sb, i, 4, "text");
            IAosRegistrationListener.appendToken(sb, i, 8, "ussi");
            IAosRegistrationListener.appendToken(sb, i, 16, "verstat");
            IAosRegistrationListener.appendToken(sb, i, 32, "smsip");
            IAosRegistrationListener.appendToken(sb, i, 64, "standalone_msg");
            IAosRegistrationListener.appendToken(sb, i, 128, "chat_im");
            IAosRegistrationListener.appendToken(sb, i, 256, "chat_session");
            IAosRegistrationListener.appendToken(sb, i, 512, "file_transfer");
            IAosRegistrationListener.appendToken(sb, i, 1024, "file_transfer_via_sms");
            IAosRegistrationListener.appendToken(sb, i, 2048, "call_composer_enriched_calling");
            IAosRegistrationListener.appendToken(sb, i, 4096, "call_composer_via_telephony");
            IAosRegistrationListener.appendToken(sb, i, 8192, "post_call");
            IAosRegistrationListener.appendToken(sb, i, 16384, "shared_map");
            IAosRegistrationListener.appendToken(sb, i, 32768, "shared_sketch");
            IAosRegistrationListener.appendToken(sb, i, 65536, "geo_push");
            IAosRegistrationListener.appendToken(sb, i, 131072, "geo_push_via_sms");
            IAosRegistrationListener.appendToken(sb, i, 262144, "chatbot_communication_using_session");
            IAosRegistrationListener.appendToken(sb, i, 524288, "chatbot_communication_using_standalone_msg");
            IAosRegistrationListener.appendToken(sb, i, 1048576, "chatbot_version_supported");
            IAosRegistrationListener.appendToken(sb, i, 2097152, "chatbot_version_v2_supported");
            IAosRegistrationListener.appendToken(sb, i, 4194304, "chatbot_role");
            IAosRegistrationListener.appendToken(sb, i, 8388608, "presence");
            sb.append("]");
            return sb.toString();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static void appendToken(StringBuilder sb, int i, int i2, String str) {
        if ((i & i2) != 0) {
            sb.append(str);
            sb.append(" ");
        }
    }

    public enum ReasonCode {
        UNSPECIFIED(0, 0),
        REGISTRATION_ERROR(0, 1),
        POWER_OFF(0, 2),
        LOW_BATTERY(0, 3),
        NETWORK_NO_SERVICE(0, 4),
        NETWORK_NO_LTE_COVERAGE(0, 5),
        NETWORK_ROAMING(0, 6),
        NETWORK_IP_CHANGED(0, 7),
        SERVICE_UNAVAILABLE(0, 8),
        NOT_REGISTERED(0, 9),
        USIM_AUTHENTICATION_FAILURES(0, 10),
        INTERNAL_ERROR(0, 11),
        NETWORK_TRIGGERED_DEREGISTER(0, 12),
        NORMAL_DEREGISTRATION(0, 13),
        PLMN_BLOCK(2000, 0),
        PLMN_BLOCK_WITH_TIMEOUT(2000, 1),
        RAT_BLOCK(2000, 2),
        CLEAR_RAT_BLOCKS(2000, 3),
        PLMN_BLOCK_WITH_TIMEOUT_BY_VOPS_NOT_SUPPORTED(2000, 4),
        PLMN_BLOCK_WITH_TIMEOUT_BY_SSAC_BARRED(2000, 5),
        DATA_DISCONNECTED(3000, 0),
        DATA_EPDG_TUNNEL_IKEV2_AUTH_FAILURE(3000, 1),
        REG_RESP_403(14000, 403),
        REG_RESP_NETWORK_TIMEOUT(17000, 0),
        WFC_REG_RESP_403(24000, 403),
        WFC_REG_RESP_500(25000, 500),
        WFC_REG_RESP_403_NOT_SUPPORTED_COUNTRY(27000, 0),
        WFC_REG_RESP_OTHER_FAILURES(27000, 1),
        WFC_SUB_RESP_403(27000, 2),
        WFC_SUB_NOTIFY_TERMINATED(27000, 3);

        private static final int BASE_COMMON_OTHER = 4000;
        private static final int BASE_RESP_3XX = 13000;
        private static final int BASE_RESP_5XX = 15000;
        private static final int BASE_RESP_6XX = 16000;
        private static final int BASE_RESP_WFC_3XX = 23000;
        private static final int BASE_RESP_WFC_6XX = 26000;
        private final int mValue;

        ReasonCode(int i, int i2) {
            this.mValue = i + i2;
        }

        public int getValue() {
            return this.mValue;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name();
        }

        public static ReasonCode of(final int i) {
            return (ReasonCode) Arrays.stream(values()).filter(new Predicate() { // from class: com.android.imsstack.enabler.aos.IAosRegistrationListener$ReasonCode$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return IAosRegistrationListener.ReasonCode.$r8$lambda$TzkirfCDVdfzX7sz7Sh4vBiyw2c(i, (IAosRegistrationListener.ReasonCode) obj);
                }
            }).findFirst().orElse(UNSPECIFIED);
        }

        public static /* synthetic */ boolean $r8$lambda$TzkirfCDVdfzX7sz7Sh4vBiyw2c(int i, ReasonCode reasonCode) {
            return reasonCode.mValue == i;
        }
    }

    public abstract class ReasonCodeMap {
        private static final Map REASON_MAP;

        static {
            ReasonCode reasonCode = ReasonCode.REG_RESP_403;
            Integer numValueOf = Integer.valueOf(SimAgent.IsimLoadedState.MAX_DELAY_MS);
            REASON_MAP = Map.ofEntries(Map.entry(reasonCode, Pair.create(numValueOf, 332)), Map.entry(ReasonCode.WFC_REG_RESP_403, Pair.create(numValueOf, 332)), Map.entry(ReasonCode.WFC_REG_RESP_403_NOT_SUPPORTED_COUNTRY, Pair.create(numValueOf, 332)), Map.entry(ReasonCode.REG_RESP_NETWORK_TIMEOUT, Pair.create(numValueOf, 1503)), Map.entry(ReasonCode.INTERNAL_ERROR, Pair.create(132, 1502)), Map.entry(ReasonCode.WFC_SUB_RESP_403, Pair.create(numValueOf, 1626)), Map.entry(ReasonCode.WFC_SUB_NOTIFY_TERMINATED, Pair.create(numValueOf, 1626)), Map.entry(ReasonCode.USIM_AUTHENTICATION_FAILURES, Pair.create(132, 1501)), Map.entry(ReasonCode.NORMAL_DEREGISTRATION, Pair.create(132, 1001)), Map.entry(ReasonCode.WFC_REG_RESP_500, Pair.create(numValueOf, 352)), Map.entry(ReasonCode.DATA_EPDG_TUNNEL_IKEV2_AUTH_FAILURE, Pair.create(1408, 1400)), Map.entry(ReasonCode.NETWORK_TRIGGERED_DEREGISTER, Pair.create(numValueOf, 1513)), Map.entry(ReasonCode.PLMN_BLOCK, Pair.create(numValueOf, numValueOf)), Map.entry(ReasonCode.PLMN_BLOCK_WITH_TIMEOUT, Pair.create(numValueOf, numValueOf)), Map.entry(ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_VOPS_NOT_SUPPORTED, Pair.create(numValueOf, 1518)), Map.entry(ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_SSAC_BARRED, Pair.create(numValueOf, 1519)));
        }

        public static Pair getImsReasonPair(ReasonCode reasonCode, int i) {
            if (reasonCode == ReasonCode.DATA_DISCONNECTED) {
                return Pair.create(121, Integer.valueOf(i));
            }
            return (Pair) REASON_MAP.getOrDefault(reasonCode, Pair.create(Integer.valueOf(SimAgent.IsimLoadedState.MAX_DELAY_MS), 0));
        }
    }

    public abstract class CapabilityReason {
        public static String toString(int i) {
            if (i == -1) {
                return "ERROR_GENERIC";
            }
            if (i == 0) {
                return "SUCCESS";
            }
            return "UNKNOWN(" + i + ")";
        }
    }
}
