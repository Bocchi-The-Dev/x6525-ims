package com.google.android.iwlan;

import android.content.Context;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;

/* JADX INFO: loaded from: classes.dex */
public abstract class IwlanCarrierConfig {
    private static PersistableBundle sHiddenBundle;
    public static final int[] DEFAULT_UNDERLYING_NETWORK_VALIDATION_EVENTS_INT_ARRAY = new int[0];
    private static final PersistableBundle sTestBundle = new PersistableBundle();

    static {
        sHiddenBundle = new PersistableBundle();
        sHiddenBundle = createHiddenDefaultConfig();
    }

    private static PersistableBundle createHiddenDefaultConfig() {
        PersistableBundle persistableBundle = new PersistableBundle();
        persistableBundle.putInt("iwlan.handover_to_wwan_release_delay_second_int", 0);
        persistableBundle.putBoolean("iwlan.n1_mode_exclusion_for_emergency_session_bool", false);
        persistableBundle.putBoolean("iwlan.update_n1_mode_on_ui_change_bool", false);
        persistableBundle.putBoolean("iwlan.distinct_epdg_for_emergency_allowed_bool", false);
        persistableBundle.putBoolean("iwlan.ike_device_identity_supported_bool", false);
        persistableBundle.putBoolean("iwlan.ike_sa_transforms_reorder_bool", false);
        persistableBundle.putIntArray("iwlan.underlying_network_validation_events_int_array", DEFAULT_UNDERLYING_NETWORK_VALIDATION_EVENTS_INT_ARRAY);
        persistableBundle.putString("iwlan.key_error_policy_config_string", "[{\n\"ApnName\": \"*\",\n\"ErrorTypes\": [{\n    \"ErrorType\": \"*\",\n    \"ErrorDetails\": [\"*\"],\n    \"RetryArray\": [\"1\",\"2\",\"2\",\"10\",\"20\",\"40\",\"80\",\"160\",\n                    \"320\",\"640\",\"1280\",\"1800\",\"3600\",\"-1\"],\n    \"UnthrottlingEvents\": [\"APM_ENABLE_EVENT\",\"APM_DISABLE_EVENT\",\n                            \"WIFI_DISABLE_EVENT\",\"WIFI_AP_CHANGED_EVENT\"]},{\n    \"ErrorType\": \"GENERIC_ERROR_TYPE\",\n    \"ErrorDetails\": [\"IO_EXCEPTION\"],\n    \"RetryArray\": [\"0\",\"0\",\"0\",\"30\",\"60+r15\",\"120\",\"-1\"],\n    \"UnthrottlingEvents\": [\"APM_ENABLE_EVENT\",\"APM_DISABLE_EVENT\",\n                            \"WIFI_DISABLE_EVENT\",\"WIFI_AP_CHANGED_EVENT\"]},{\n    \"ErrorType\": \"IKE_PROTOCOL_ERROR_TYPE\",\n    \"ErrorDetails\": [\"*\"],\n    \"RetryArray\": [\"5\",\"10\",\"10\",\"20\",\"40\",\"80\",\"160\",\n                    \"320\",\"640\",\"1280\",\"1800\",\"3600\",\"-1\"],\n    \"UnthrottlingEvents\": [\"APM_ENABLE_EVENT\",\"WIFI_DISABLE_EVENT\",\n                            \"WIFI_CALLING_DISABLE_EVENT\"]},{\n    \"ErrorType\": \"IKE_PROTOCOL_ERROR_TYPE\",\n    \"ErrorDetails\": [\"36\"],\n    \"RetryArray\": [\"0\",\"0\",\"0\",\"10\",\"20\",\"40\",\"80\",\"160\",\n                    \"320\",\"640\",\"1280\",\"1800\",\"3600\",\"-1\"],\n    \"UnthrottlingEvents\": [\"APM_ENABLE_EVENT\",\"WIFI_DISABLE_EVENT\",\n                            \"WIFI_CALLING_DISABLE_EVENT\"],\n    \"HandoverAttemptCount\": \"3\"}]\n}]\n");
        return persistableBundle;
    }

    private static PersistableBundle getConfig(Context context, int i, String str) {
        PersistableBundle persistableBundle = sTestBundle;
        if (persistableBundle.containsKey(str)) {
            return persistableBundle;
        }
        CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        if (carrierConfigManager == null) {
            return getDefaultConfig(str);
        }
        int subId = IwlanHelper.getSubId(context, i);
        if (subId == -1) {
            return getDefaultConfig(str);
        }
        try {
            PersistableBundle configForSubId = carrierConfigManager.getConfigForSubId(subId, str);
            return configForSubId.containsKey(str) ? configForSubId : getDefaultConfig(str);
        } catch (IllegalStateException unused) {
            return getDefaultConfig(str);
        }
    }

    private static PersistableBundle getDefaultConfig(String str) {
        PersistableBundle defaultConfig = CarrierConfigManager.getDefaultConfig();
        if (defaultConfig.containsKey(str)) {
            return defaultConfig;
        }
        if (sHiddenBundle.containsKey(str)) {
            return sHiddenBundle;
        }
        throw new IllegalArgumentException("Default config not found for key: " + str);
    }

    static boolean isCarrierConfigLoaded(Context context, int i) {
        PersistableBundle persistableBundle;
        int subId = IwlanHelper.getSubId(context, i);
        if (subId == -1) {
            return false;
        }
        CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        try {
            if (carrierConfigManager != null) {
                persistableBundle = carrierConfigManager.getConfigForSubId(subId, "carrier_config_applied_bool");
            } else {
                persistableBundle = new PersistableBundle();
            }
        } catch (Exception unused) {
            persistableBundle = new PersistableBundle();
        }
        return CarrierConfigManager.isConfigForIdentifiedCarrier(persistableBundle);
    }

    public static int getConfigInt(Context context, int i, String str) {
        return getConfig(context, i, str).getInt(str);
    }

    public static boolean getConfigBoolean(Context context, int i, String str) {
        return getConfig(context, i, str).getBoolean(str);
    }

    public static String getConfigString(Context context, int i, String str) {
        return getConfig(context, i, str).getString(str);
    }

    public static int[] getConfigIntArray(Context context, int i, String str) {
        return getConfig(context, i, str).getIntArray(str);
    }

    public static String[] getConfigStringArray(Context context, int i, String str) {
        return getConfig(context, i, str).getStringArray(str);
    }

    public static int getDefaultConfigInt(String str) {
        return getDefaultConfig(str).getInt(str);
    }

    public static String getDefaultConfigString(String str) {
        return getDefaultConfig(str).getString(str);
    }

    public static int[] getDefaultConfigIntArray(String str) {
        return getDefaultConfig(str).getIntArray(str);
    }

    public static void putTestConfigBundle(PersistableBundle persistableBundle) {
        sTestBundle.putAll(persistableBundle);
    }

    public static void putTestConfigInt(String str, int i) {
        sTestBundle.putInt(str, i);
    }

    public static void putTestConfigLong(String str, long j) {
        sTestBundle.putLong(str, j);
    }

    public static void putTestConfigDouble(String str, double d) {
        sTestBundle.putDouble(str, d);
    }

    public static void putTestConfigBoolean(String str, boolean z) {
        sTestBundle.putBoolean(str, z);
    }

    public static void putTestConfigString(String str, String str2) {
        sTestBundle.putString(str, str2);
    }

    public static void putTestConfigIntArray(String str, int[] iArr) {
        sTestBundle.putIntArray(str, iArr);
    }

    public static void putTestConfigLongArray(String str, long[] jArr) {
        sTestBundle.putLongArray(str, jArr);
    }

    public static void putTestConfigDoubleArray(String str, double[] dArr) {
        sTestBundle.putDoubleArray(str, dArr);
    }

    public static void putTestConfigBooleanArray(String str, boolean[] zArr) {
        sTestBundle.putBooleanArray(str, zArr);
    }

    public static void putTestConfigStringArray(String str, String[] strArr) {
        sTestBundle.putStringArray(str, strArr);
    }

    public static void resetTestConfig() {
        sTestBundle.clear();
    }

    public static String getUnderlyingNetworkValidationEventString(int i) {
        if (i == 0) {
            return "MAKING_CALL";
        }
        if (i == 1) {
            return "SCREEN_ON";
        }
        if (i == 2) {
            return "NO_RESPONSE";
        }
        return "UNKNOWN";
    }
}
