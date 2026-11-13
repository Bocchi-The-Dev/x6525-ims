package com.spreadtrum.ims;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsUtils {
    private static final String GOOGLE_DIALER_PACKAGE = "com.google.android.dialer";
    private static final String TAG = ImsUtils.class.getSimpleName();

    public static boolean isGoogleDialer(Context context) {
        if (context == null) {
            return false;
        }
        Intent intent = new Intent("android.intent.action.DIAL");
        ResolveInfo defaultInfo = context.getPackageManager().resolveActivity(intent, 0);
        if (defaultInfo == null || defaultInfo.activityInfo == null) {
            return false;
        }
        return "com.google.android.dialer".equals(defaultInfo.activityInfo.packageName);
    }
}
