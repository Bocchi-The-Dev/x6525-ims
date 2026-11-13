package com.android.imsstack.base;

import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public abstract class DeviceConfig {
    private static int sActiveSimCount = 1;
    private static int sSupportedSimCount = 1;

    public static void init(AppContext appContext) {
        TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) appContext.getSystemServiceProxy(TelephonyManagerProxy.class);
        sActiveSimCount = telephonyManagerProxy.getActiveModemCount();
        sSupportedSimCount = telephonyManagerProxy.getSupportedModemCount();
        Log.d(DeviceConfig.class, "DeviceConfig: activeSimCount=" + sActiveSimCount + ", supportedSimCount=" + sSupportedSimCount);
    }

    public static int getActiveSimCount() {
        return sActiveSimCount;
    }

    public static int getSupportedSimCount() {
        return sSupportedSimCount;
    }

    public static boolean isMultiSimEnabled() {
        return getActiveSimCount() > 1;
    }

    public static void setSimCount(int i, int i2) {
        sActiveSimCount = i;
        sSupportedSimCount = i2;
    }
}
