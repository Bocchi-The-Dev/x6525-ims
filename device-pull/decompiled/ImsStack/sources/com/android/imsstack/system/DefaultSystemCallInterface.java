package com.android.imsstack.system;

import com.android.imsstack.core.agents.WifiInterface;

/* JADX INFO: loaded from: classes.dex */
public interface DefaultSystemCallInterface {
    void acquireWakeLock(int i);

    int getBatteryLevel();

    String getDeviceName();

    String getExternalStoragePath();

    String getPreference(String str, String str2, int i);

    String getUuid(int i, String str);

    WifiInterface getWifiInterface();

    boolean isCrossSimRedialingAvailable(int i);

    boolean setPreference(String str, String str2, String str3, int i);

    void setTrafficPriority(int i, int i2);

    boolean startTimer(long j, long j2);

    void stopTimer(long j);
}
