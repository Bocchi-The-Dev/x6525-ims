package com.spreadtrum.ims.acs;

import android.content.Context;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsUtils {
    public static final String ACS_PREFS_NAME = "acs.preference";
    public static final String CONFIG_CLIENT_VENDOR = "client_vendor";
    public static final String CONFIG_CLIENT_VERSION = "client_version";
    public static final String ICC_ID = "icc_id";
    private static final String LOG_TAG = "AcsUtils";
    public static final String RCS_PROFILE = "rcs_profile";
    public static final String RCS_VERSION = "rcs_version";

    public static int getSubIdByPhoneId(int phoneId) {
        int[] subIds = SubscriptionManager.getSubId(phoneId);
        if (subIds != null && subIds.length > 0) {
            return subIds[0];
        }
        return -1;
    }

    public static String getMccmnc(int phoneId, Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService("phone");
        return tm.getSimOperator(getSubIdByPhoneId(phoneId));
    }

    public static String getAcsServer(int phoneId, Context context) {
        String mccmnc = getMccmnc(phoneId, context);
        int tmpmcc = 0;
        int tmpmnc = 0;
        try {
            tmpmcc = Integer.parseInt(mccmnc.substring(0, 3));
            tmpmnc = Integer.parseInt(mccmnc.substring(3));
        } catch (Exception e) {
            log("getMccMnc: invalid string" + mccmnc);
        }
        String mnc = String.format(Locale.US, "%03d", Integer.valueOf(tmpmnc));
        String mcc = String.format(Locale.US, "%03d", Integer.valueOf(tmpmcc));
        String acsServer = "config.rcs.mnc" + mnc + ".mcc" + mcc + ".pub.3gppnetwork.org";
        return acsServer;
    }

    public static byte[] toByteArray(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        while (true) {
            int n = input.read(buffer);
            if (-1 != n) {
                output.write(buffer, 0, n);
            } else {
                return output.toByteArray();
            }
        }
    }

    public static void log(String info) {
        Log.i(LOG_TAG, info);
    }
}
