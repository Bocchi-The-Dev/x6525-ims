package com.android.imsstack.enabler.aos;

import android.app.Activity;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface IAosDebug {
    public static final Set PRESERVED_KEYS = Set.of(DebugKey.SUB_ID, DebugKey.REGISTER, DebugKey.REGISTER_TIME, DebugKey.DEREGISTER_TIME, DebugKey.DEREGISTER_REASON, DebugKey.REGISTERED_NETWORK_TYPE, DebugKey.FEATURES, DebugKey.CAPABILITIES);

    String getDebugMessage();

    void notifyPermissionsResult(int i, String[] strArr, int[] iArr, Activity activity);

    void showOrDismissNotification(Activity activity);

    public enum DebugKey {
        SUB_ID(0),
        REGISTER(1),
        REGISTER_TIME(2),
        DEREGISTER_TIME(3),
        DEREGISTER_REASON(4),
        REGISTERED_NETWORK_TYPE(5),
        FEATURES(6),
        CAPABILITIES(7),
        DATA_CONNECTION_STATE(8),
        IP_ADDRESSES(9),
        INTERFACE_NAME(10),
        MTU(11),
        NETWORK_TYPE(12),
        APN_NAME(13),
        APN_TYPES(14),
        APN_ENTRY_NAME(15),
        PCSCF_ADDRESSES(16),
        SERVICE_STATE(17),
        DATA_REG_STATE(18),
        VOICE_RAT(19),
        CELLULAR_DATA_RAT(20),
        LTE_ATTACH_TYPE(21),
        ROAMING_STATE(22),
        VOICE_ROAMING_TYPE(23),
        DATA_ROAMING_TYPE(24),
        NETWORK_OPERATOR(25),
        NETWORK_OPERATOR_NUMERIC(26),
        NETWORK_SUPPORT_VOPS(27),
        NETWORK_SUPPORT_EMCBS(28),
        UTRAN_LEVEL(29),
        UTRAN_DBM(30),
        EUTRAN_RSRP(31),
        EUTRAN_RSRQ(32),
        NGRAN_SSRSRP(33),
        NGRAN_SSRSRQ(34),
        WIFI_CONNECTION_STATE(35),
        WIFI_ADDRESSES(36),
        WIFI_INTERFACE_NAME(37),
        WIFI_RSSI(38),
        WIFI_BSSID(39),
        WIFI_SSID(40),
        WIFI_MAC_ADDRESS(41);

        private final int mValue;

        DebugKey(int i) {
            this.mValue = i;
        }
    }

    public final class DebugData {
        private final Map mDebugData = new EnumMap(DebugKey.class);

        public DebugData() {
            for (DebugKey debugKey : DebugKey.values()) {
                this.mDebugData.put(debugKey, "_");
            }
            clear();
        }

        public void clear() {
            for (DebugKey debugKey : DebugKey.values()) {
                if (!IAosDebug.PRESERVED_KEYS.contains(debugKey)) {
                    this.mDebugData.put(debugKey, "_");
                }
            }
            this.mDebugData.put(DebugKey.DATA_CONNECTION_STATE, "DISCONNECTED");
            this.mDebugData.put(DebugKey.WIFI_CONNECTION_STATE, "DISCONNECTED");
        }

        public void put(DebugKey debugKey, String str) {
            Objects.requireNonNull(debugKey, "key must not be null");
            this.mDebugData.put(debugKey, str);
        }

        public void putInt(DebugKey debugKey, int i) {
            Objects.requireNonNull(debugKey, "key must not be null");
            this.mDebugData.put(debugKey, String.valueOf(i));
        }

        public String get(DebugKey debugKey) {
            Objects.requireNonNull(debugKey, "key must not be null");
            return (String) this.mDebugData.getOrDefault(debugKey, "_");
        }
    }
}
