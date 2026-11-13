package com.android.telephony.qns.wfc;

import android.content.Intent;
import android.telephony.SubscriptionManager;
import android.telephony.ims.ImsMmTelManager;
import android.util.Log;
import androidx.activity.result.ActivityResultLauncher;

/* JADX INFO: loaded from: classes.dex */
public abstract class WfcUtils {
    private static ActivityResultLauncher mWebViewResultsLauncher;
    private static WfcActivationHelper mWfcActivationHelper;

    public static boolean isActivationFlow(Intent intent) {
        int launchIntention = getLaunchIntention(intent);
        Log.d("QNS-WfcActivationActivity", "Start Activity intention : " + launchIntention);
        return launchIntention == 0;
    }

    public static int getLaunchIntention(Intent intent) {
        if (intent == null) {
            return 0;
        }
        return intent.getIntExtra("EXTRA_LAUNCH_CARRIER_APP", 0);
    }

    public static int getSubId(Intent intent) {
        if (intent == null) {
            return SubscriptionManager.getDefaultDataSubscriptionId();
        }
        int intExtra = intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", SubscriptionManager.getDefaultDataSubscriptionId());
        Log.d("QNS-WfcActivationActivity", "Start Activity with subId : " + intExtra);
        return intExtra;
    }

    public static ImsMmTelManager getImsMmTelManager(int i) {
        if (!SubscriptionManager.isValidSubscriptionId(i)) {
            return null;
        }
        try {
            return ImsMmTelManager.createForSubscriptionId(i);
        } catch (IllegalArgumentException unused) {
            Log.e("QNS-WfcActivationActivity", "Can't get ImsMmTelManager, IllegalArgumentException: subId = " + i);
            return null;
        }
    }

    public static void setWfcActivationHelper(WfcActivationHelper wfcActivationHelper) {
        mWfcActivationHelper = wfcActivationHelper;
    }

    public static void setWebviewResultLauncher(ActivityResultLauncher activityResultLauncher) {
        mWebViewResultsLauncher = activityResultLauncher;
    }

    public static WfcActivationHelper getWfcActivationHelper() {
        return mWfcActivationHelper;
    }

    public static ActivityResultLauncher getWebviewResultLauncher() {
        return mWebViewResultsLauncher;
    }
}
