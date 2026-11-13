package com.android.imsstack.enabler.aos;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public interface IAosRegistration {
    void addListener(IAosRegistrationListener iAosRegistrationListener);

    void changeCapabilities(CapabilityPairs capabilityPairs);

    void controlRegistration(RequestType requestType, Pcscf pcscf, Cause cause);

    IAosRegistrationListener.RegistrationState getRegistrationState();

    void removeListener(IAosRegistrationListener iAosRegistrationListener);

    void triggerFullNetworkRegistration(int i, String str);

    void triggerSipDelegateDeregistration();

    void updateSipDelegateRegistration();

    public enum RequestType {
        START(0),
        REFRESH(1),
        STOP(2),
        START_IMS_EST_TIMER(3);

        private final int mValue;

        RequestType(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum Pcscf {
        FIRST(0),
        CURRENT(1),
        NEXT(2);

        private final int mValue;

        Pcscf(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }
    }

    public enum Cause {
        UNKNOWN(0),
        DATA(1),
        RADIO(2),
        IMS_SERVICE(3),
        IMS_SUBSCRIBER(4),
        DATA_CONNECTING(5),
        RADIO_SIM_REMOVED(11),
        RADIO_SIM_REFRESH(12),
        RADIO_ALLOWED_NETWORK_TYPES_CHANGED(13),
        RADIO_POWER_OFF(21),
        NON_IMS_CAPABLE_NETWORK(22),
        DATA_STALL(23),
        HANDOVER_FAILED(24),
        VOPS_NOT_SUPPORTED(25),
        WIFI_OFF(26);

        private final int mValue;

        Cause(int i) {
            this.mValue = i;
        }

        public int getValue() {
            return this.mValue;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name();
        }

        public static Cause of(final int i) {
            return (Cause) Arrays.stream(values()).filter(new Predicate() { // from class: com.android.imsstack.enabler.aos.IAosRegistration$Cause$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return IAosRegistration.Cause.m292$r8$lambda$ziAwyd9PptLd9UELYHRPjuok(i, (IAosRegistration.Cause) obj);
                }
            }).findFirst().orElse(UNKNOWN);
        }

        /* JADX INFO: renamed from: $r8$lambda$ziAwyd9PptLd9UELY--HR-Pjuok, reason: not valid java name */
        public static /* synthetic */ boolean m292$r8$lambda$ziAwyd9PptLd9UELYHRPjuok(int i, Cause cause) {
            return cause.mValue == i;
        }
    }

    public final class CapabilityPairs {
        private final Map mCapabilities;

        public CapabilityPairs() {
            this(null, null);
        }

        public CapabilityPairs(IAosRegistrationListener.NetworkType networkType, Integer num) {
            this.mCapabilities = new LinkedHashMap();
            if (networkType == null || num == null) {
                return;
            }
            addCapability(networkType, num);
        }

        public void addCapability(IAosRegistrationListener.NetworkType networkType, Integer num) {
            Map map = this.mCapabilities;
            map.put(networkType, Integer.valueOf(num.intValue() | ((Integer) map.getOrDefault(networkType, 0)).intValue()));
        }

        public Map getCapabilities() {
            return this.mCapabilities;
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj instanceof CapabilityPairs) {
                final CapabilityPairs capabilityPairs = (CapabilityPairs) obj;
                if (capabilityPairs.getCapabilities() != null && getCapabilities().size() == capabilityPairs.getCapabilities().size()) {
                    return getCapabilities().entrySet().stream().allMatch(new Predicate() { // from class: com.android.imsstack.enabler.aos.IAosRegistration$CapabilityPairs$$ExternalSyntheticLambda2
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj2) {
                            Map.Entry entry = (Map.Entry) obj2;
                            return ((Integer) entry.getValue()).equals(this.f$0.getCapabilities().get(entry.getKey()));
                        }
                    });
                }
                return false;
            }
            return false;
        }

        public int hashCode() {
            return getCapabilities().entrySet().stream().mapToInt(new ToIntFunction() { // from class: com.android.imsstack.enabler.aos.IAosRegistration$CapabilityPairs$$ExternalSyntheticLambda0
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    Map.Entry entry = (Map.Entry) obj;
                    return Objects.hash(entry.getKey(), entry.getValue());
                }
            }).sum();
        }

        public String toString() {
            return (String) getCapabilities().entrySet().stream().map(new Function() { // from class: com.android.imsstack.enabler.aos.IAosRegistration$CapabilityPairs$$ExternalSyntheticLambda1
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return IAosRegistration.CapabilityPairs.m291$r8$lambda$W23J63EPzJS3lmeOs4oN28k91w((Map.Entry) obj);
                }
            }).collect(Collectors.joining(", ", "{ Size=" + getCapabilities().size() + ", ", " }"));
        }

        /* JADX INFO: renamed from: $r8$lambda$W23J63EPzJS3lme-Os4oN28k91w, reason: not valid java name */
        public static /* synthetic */ String m291$r8$lambda$W23J63EPzJS3lmeOs4oN28k91w(Map.Entry entry) {
            return "(Network=" + entry.getKey() + ", Capabilities=" + IAosRegistrationListener.Capability.toString(((Integer) entry.getValue()).intValue()) + ")";
        }
    }
}
