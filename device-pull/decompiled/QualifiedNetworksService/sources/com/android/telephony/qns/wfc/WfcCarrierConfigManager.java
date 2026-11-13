package com.android.telephony.qns.wfc;

import android.content.Context;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.util.Log;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;

/* JADX INFO: loaded from: classes.dex */
public class WfcCarrierConfigManager {
    private final Context mContext;
    private boolean mIsJsCallbackForVowifiPortal;
    private boolean mIsShowVowifiPortalAfterTimeout;
    private final int mSubId;
    private String mVowifiEntitlementServerUrl;
    private int mVowifiRegistrationTimerForVowifiActivation;

    WfcCarrierConfigManager(Context context, int i) {
        this.mSubId = i;
        this.mContext = context;
    }

    private static boolean getDefaultBooleanValueForKey(String str) {
        Log.d("QNS-WfcActivationActivity", "Use default value for key: " + str);
        str.hashCode();
        return str.equals("qns.show_vowifi_portal_after_timeout_bool");
    }

    private static String getDefaultStringValueForKey(String str) {
        Log.d("QNS-WfcActivationActivity", "Use default value for key: " + str);
        str.hashCode();
        return "";
    }

    private static int getDefaultIntValueForKey(String str) {
        Log.d("QNS-WfcActivationActivity", "Use default value for key: " + str);
        str.hashCode();
        return !str.equals("qns.vowifi_registation_timer_for_vowifi_activation_int") ? 0 : 120000;
    }

    private PersistableBundle readFromCarrierConfigManager(Context context) {
        CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        if (carrierConfigManager == null) {
            Recreator$$ExternalSyntheticBUOutline1.m("Carrier config manager is null.");
            return null;
        }
        return carrierConfigManager.getConfigForSubId(this.mSubId);
    }

    void loadConfigurations() {
        PersistableBundle fromCarrierConfigManager = readFromCarrierConfigManager(this.mContext);
        Log.d("QNS-WfcActivationActivity", "CarrierConfig Bundle for subId: " + this.mSubId + fromCarrierConfigManager);
        loadConfigurationsFromCarrierConfig(fromCarrierConfigManager);
    }

    void loadConfigurationsFromCarrierConfig(PersistableBundle persistableBundle) {
        this.mVowifiEntitlementServerUrl = getStringConfig(persistableBundle, "qns.vowifi_entitlement_server_url_string");
        this.mVowifiRegistrationTimerForVowifiActivation = getIntConfig(persistableBundle, "qns.vowifi_registation_timer_for_vowifi_activation_int");
        this.mIsShowVowifiPortalAfterTimeout = getBooleanConfig(persistableBundle, "qns.show_vowifi_portal_after_timeout_bool");
        this.mIsJsCallbackForVowifiPortal = getBooleanConfig(persistableBundle, "qns.js_callback_for_vowifi_portal_bool");
    }

    private boolean getBooleanConfig(PersistableBundle persistableBundle, String str) {
        if (persistableBundle == null || persistableBundle.get(str) == null) {
            return getDefaultBooleanValueForKey(str);
        }
        return persistableBundle.getBoolean(str);
    }

    private int getIntConfig(PersistableBundle persistableBundle, String str) {
        if (persistableBundle == null || persistableBundle.get(str) == null) {
            return getDefaultIntValueForKey(str);
        }
        return persistableBundle.getInt(str);
    }

    private String getStringConfig(PersistableBundle persistableBundle, String str) {
        if (persistableBundle == null || persistableBundle.get(str) == null) {
            return getDefaultStringValueForKey(str);
        }
        return persistableBundle.getString(str);
    }

    String getVowifiEntitlementServerUrl() {
        return this.mVowifiEntitlementServerUrl;
    }

    int getVowifiRegistrationTimerForVowifiActivation() {
        return this.mVowifiRegistrationTimerForVowifiActivation;
    }

    boolean isShowVowifiPortalAfterTimeout() {
        return this.mIsShowVowifiPortalAfterTimeout;
    }

    boolean supportJsCallbackForVowifiPortal() {
        return this.mIsJsCallbackForVowifiPortal;
    }
}
