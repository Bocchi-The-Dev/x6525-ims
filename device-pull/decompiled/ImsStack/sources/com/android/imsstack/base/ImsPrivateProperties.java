package com.android.imsstack.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsPrivateProperties {
    public static String getSimCountry(int i) {
        try {
            return Persistent.get(AppContext.getInstance(), "sim_country", "", i);
        } catch (Throwable th) {
            th.printStackTrace();
            return "";
        }
    }

    public static String getSimOperator(int i) {
        try {
            return Persistent.get(AppContext.getInstance(), "sim_operator", "", i);
        } catch (Throwable th) {
            th.printStackTrace();
            return "";
        }
    }

    public abstract class Ephemeral {
        public static String get(String str, String str2, int i) {
            return getSharedPreferences(i).getString(str, str2);
        }

        public static void set(String str, String str2, int i) {
            SharedPreferences.Editor editorEdit = getSharedPreferences(i).edit();
            editorEdit.putString(str, str2);
            editorEdit.commit();
        }

        public static void removeAll(int i) {
            SharedPreferences.Editor editorEdit = getSharedPreferences(i).edit();
            editorEdit.clear();
            editorEdit.commit();
        }

        private static SharedPreferences getSharedPreferences(int i) {
            return AppContext.getInstance().getSharedPreferences(String.format(Locale.US, "%s_%d", "ephemeral_prop", Integer.valueOf(i)), 0);
        }
    }

    public abstract class Persistent {
        public static final String[] CONFIG_PROPERTIES = {"config_pcscf_address_list", "config_impi", "config_impu_list", "config_home_domain_name"};
        public static final String[] TEST_PROPERTIES = {"wifi_test", "test_simulated_ims_hal", "test_ims_disabled", "test_debug_enabled", "test_debug_screen_enabled", "test_testmode_enabled", "use_predefined_ua_string", "config_nr_duplex_mode", "test_carrier_id", "test_specific_carrier_id", "test_log_options"};

        public static boolean isConfigProperty(String str) {
            for (String str2 : CONFIG_PROPERTIES) {
                if (str2.equals(str)) {
                    return true;
                }
            }
            return false;
        }

        public static String get(String str, int i) {
            return get(str, null, i);
        }

        public static boolean getBoolean(String str, int i) {
            return getBoolean(str, false, i);
        }

        public static int getInt(String str, int i) {
            return getInt(str, -1, i);
        }

        public static String get(String str, String str2, int i) {
            return get(AppContext.getInstance(), str, str2, i);
        }

        public static String get(Context context, String str, String str2, int i) {
            SharedPreferences sharedPreferences = getSharedPreferences(context, i);
            return sharedPreferences != null ? sharedPreferences.getString(str, str2) : str2;
        }

        public static boolean getBoolean(String str, boolean z, int i) {
            return Boolean.valueOf(get(str, String.valueOf(z), i)).booleanValue();
        }

        public static int getInt(String str, int i, int i2) {
            String str2 = get(str, String.valueOf(i), i2);
            return TextUtils.isEmpty(str2) ? i : Integer.valueOf(str2).intValue();
        }

        public static void set(String str, String str2, int i) {
            set(AppContext.getInstance(), str, str2, i);
        }

        public static void set(Context context, String str, String str2, int i) {
            SharedPreferences sharedPreferences;
            if (context == null || (sharedPreferences = getSharedPreferences(context, i)) == null) {
                return;
            }
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.putString(str, str2);
            editorEdit.commit();
        }

        public static void setBoolean(String str, boolean z, int i) {
            set(str, String.valueOf(z), i);
        }

        public static void setInt(String str, int i, int i2) {
            set(str, String.valueOf(i), i2);
        }

        public static void remove(String str, int i) {
            SharedPreferences.Editor editorEdit = getSharedPreferences(AppContext.getInstance(), i).edit();
            editorEdit.remove(str);
            editorEdit.commit();
        }

        public static void removeTestProperties(int i) {
            SharedPreferences.Editor editorEdit = getSharedPreferences(AppContext.getInstance(), i).edit();
            for (String str : TEST_PROPERTIES) {
                editorEdit.remove(str);
            }
            editorEdit.commit();
        }

        private static SharedPreferences getSharedPreferences(Context context, int i) {
            return context.getSharedPreferences(String.format(Locale.US, "%s_%d", "persistent_prop", Integer.valueOf(i)), 0);
        }
    }
}
