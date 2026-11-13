package com.spreadtrum.ims.gba;

import android.annotation.SystemApi;
import android.net.Uri;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.gba.GbaService;
import android.util.Log;
import com.android.ims.internal.GbaAuthResult;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.ImsManagerEx;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
@SystemApi
public class UnisocGbaService extends GbaService {
    private static final boolean DEBUG;
    private static final String TAG = "UnisocGbaService";
    private IImsServiceEx mImsServiceEx = ImsManagerEx.getIImsServiceEx();

    static {
        DEBUG = SystemProperties.getInt("ro.debuggable", 0) == 1;
    }

    public void onAuthenticationRequest(int subscriptionId, int token, int appType, Uri nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
        if (DEBUG) {
            Log.i(TAG, "onAuthenticationRequest subId = " + subscriptionId + " appType = " + appType + " nafUrl = " + nafUrl + " forceBootStrapping = " + forceBootStrapping + " token = " + token);
        }
        int phoneId = getPhoneId(subscriptionId);
        if (!SubscriptionManager.isValidPhoneId(phoneId)) {
            Log.e(TAG, "Invalid phoneId " + phoneId);
            reportAuthenFail(token, 0);
            return;
        }
        if (this.mImsServiceEx == null) {
            reportAuthenFail(token, 0);
            return;
        }
        try {
            if (DEBUG) {
                Log.e(TAG, "getGbaResult phoneId = " + phoneId + " token = " + token + " appType = " + appType + " nafUrl = " + nafUrl.toString() + "securityProtocol =  forceBootStrapping = " + forceBootStrapping);
            }
            GbaAuthResult gbaResult = this.mImsServiceEx.onAuthenticationRequest(phoneId, token, appType, nafUrl.toString(), securityProtocol, forceBootStrapping);
            Log.e(TAG, "gbaResult = " + gbaResult);
            if (gbaResult.getFailureReason() == -1) {
                reportAuthenSuccess(gbaResult.getToken(), gbaResult.getGbaKey(), gbaResult.getBtId());
            } else {
                reportAuthenFail(token, gbaResult.getFailureReason());
            }
        } catch (Exception e) {
            Log.e(TAG, "GBA fail e = " + e);
        }
    }

    public int getPhoneId(int subscriptionId) {
        return SubscriptionManager.getPhoneId(subscriptionId);
    }

    public void reportAuthenSuccess(int token, byte[] gbaKey, String transactionId) {
        reportKeysAvailable(token, gbaKey, transactionId);
    }

    public void reportAuthenFail(int token, int reason) {
        reportAuthenticationFailure(token, reason);
    }
}
