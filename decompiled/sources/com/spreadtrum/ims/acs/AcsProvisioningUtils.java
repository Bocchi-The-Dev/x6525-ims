package com.spreadtrum.ims.acs;

import java.util.Locale;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsProvisioningUtils {
    static final String ACTION_BINARY_SMS_RECEIVED = "android.intent.action.DATA_SMS_RECEIVED";
    static final int INPUT_MSISDN_TIMEOUT = 60000;
    static final String RESET_CONFIG_SUFFIX = "-rcscfg";
    static final int RETRY_AFTER_511_ERROR_MAX_COUNT = 5;
    static final int RETRY_AFTER_511_ERROR_TIMEOUT = 5000;
    static final int RETRY_BASE_TIMEOUT = 300000;
    static final int RETRY_MAX_COUNT = 5;

    static String getUserLanguage() {
        return Locale.getDefault().getLanguage() + "-" + Locale.getDefault().getCountry();
    }

    static String getRcsVersion() {
        return "5.1B";
    }

    static String getRcsProfile() {
        return "joyn_blackbird";
    }

    static String getEnrichCallingProfile() {
        return "enriched_call";
    }
}
