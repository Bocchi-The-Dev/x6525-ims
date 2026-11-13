package com.spreadtrum.ims.n3am.util;

import android.content.Context;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Utils {
    public static final boolean DEBUG = true;
    private static final String TAG = getTag(Utils.class.getSimpleName());

    public static String getTag(String tag) {
        return "[N3AM]" + tag;
    }

    public static boolean isAirplaneModeOff(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), "airplane_mode_on", 0) == 0;
    }

    public static int getPhoneCount(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService("phone");
        return tm.getActiveModemCount();
    }

    public static int getDefaultSubId(Context context) {
        return SubscriptionManager.getDefaultDataSubscriptionId();
    }

    public static int getPrimaryCard(Context context) {
        return getPrimaryCard(context, getDefaultSubId(context));
    }

    public static int getPrimaryCard(Context context, int defaultSubId) {
        if (defaultSubId < 0) {
            Log.w(TAG, "Do not find the default data sub.");
            return -1;
        }
        return SubscriptionManager.getPhoneId(defaultSubId);
    }

    public static int getSubId(int phoneId) {
        int[] subId = SubscriptionManager.getSubId(phoneId);
        if (subId == null || subId.length == 0) {
            Log.e(TAG, "Can not get the sub id from the phone id: " + phoneId);
            return -1;
        }
        return subId[0];
    }
}
