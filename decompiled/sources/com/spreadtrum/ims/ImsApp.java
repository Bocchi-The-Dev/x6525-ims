package com.spreadtrum.ims;

import android.app.Application;
import android.app.BackgroundServiceStartNotAllowedException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.UserHandle;
import android.util.Log;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsApp extends Application {
    private static final String TAG = ImsApp.class.getSimpleName();
    private IMSLogController mIMSLogController;

    @Override // android.app.Application
    public void onCreate() throws PackageManager.NameNotFoundException {
        super.onCreate();
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String versionName = "";
        if (packageInfo != null) {
            versionName = " version:" + packageInfo.versionName;
        }
        this.mIMSLogController = new IMSLogController(getBaseContext());
        if (!getPackageManager().hasSystemFeature("android.hardware.telephony.ims")) {
            Log.w(TAG, "don't support telephony ims feature ");
            return;
        }
        Log.i(TAG, "ImsApp Boot Successfully." + versionName);
        if (!ImsConfigImpl.isImsEnabledBySystemProperties(this) && !ImsConfigImpl.isVoWiFiEnabledByBoard(this)) {
            Log.w(TAG, "Could Not Start Ims Service because volte disabled by system properties!");
            return;
        }
        if (UserHandle.myUserId() != 0) {
            return;
        }
        ComponentName comp = new ComponentName(getPackageName(), ImsAdapterService.class.getName());
        try {
            ComponentName service = startService(new Intent().setComponent(comp));
            if (service == null) {
                Log.w(TAG, "Could Not Start Service " + comp.toString());
            } else {
                Log.i(TAG, "ImsService Boot Successfully!");
            }
        } catch (BackgroundServiceStartNotAllowedException e2) {
            Log.w(TAG, "Background service start denied: " + e2.toString());
        }
    }
}
