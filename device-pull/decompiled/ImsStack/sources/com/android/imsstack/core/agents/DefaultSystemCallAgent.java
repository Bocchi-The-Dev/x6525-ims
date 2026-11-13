package com.android.imsstack.core.agents;

import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.system.DefaultSystemCallInterface;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsUtils;
import com.android.imsstack.util.IndentingPrintWriter;

/* JADX INFO: loaded from: classes.dex */
public final class DefaultSystemCallAgent implements DefaultSystemCallInterface {
    public DefaultSystemCallAgent() {
        SystemInterface.getInstance().setSystemCallInterface(this);
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public void acquireWakeLock(int i) {
        WakeLockInterface wakeLockInterface = (WakeLockInterface) AgentFactory.getInstance().getAgent(WakeLockInterface.class);
        if (wakeLockInterface != null) {
            wakeLockInterface.acquireForNative(i);
        }
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public boolean startTimer(long j, long j2) {
        TimerAgent timerAgent = (TimerAgent) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerAgent != null) {
            return timerAgent.startNativeTimer(j, j2);
        }
        return false;
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public void stopTimer(long j) {
        TimerAgent timerAgent = (TimerAgent) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerAgent != null) {
            timerAgent.stopNativeTimer(j);
        }
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public int getBatteryLevel() {
        BatteryStateInterface batteryStateInterface = (BatteryStateInterface) AgentFactory.getInstance().getAgent(BatteryStateInterface.class);
        if (batteryStateInterface != null) {
            return batteryStateInterface.getBatteryLevel();
        }
        return -1;
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public WifiInterface getWifiInterface() {
        return (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public String getDeviceName() {
        return AppContext.getInstance().getDeviceName();
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public String getExternalStoragePath() {
        return AppContext.getExternalStoragePath();
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public String getUuid(int i, String str) {
        if (i == 1) {
            WifiInterface wifiInterface = getWifiInterface();
            return ImsUtils.getUuid1(wifiInterface != null ? wifiInterface.getMacAddress() : null);
        }
        if (i == 3) {
            return ImsUtils.getUuid3(str);
        }
        if (i == 4) {
            return ImsUtils.getUuid4();
        }
        return null;
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public String getPreference(String str, String str2, int i) {
        PreferenceInterface preferenceInterface = (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class);
        if (preferenceInterface != null) {
            return preferenceInterface.getString(str, str2, i);
        }
        return null;
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public boolean setPreference(String str, String str2, String str3, int i) {
        PreferenceInterface preferenceInterface = (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class);
        if (preferenceInterface != null) {
            return preferenceInterface.putString(str, str2, str3, i);
        }
        return false;
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public void setTrafficPriority(int i, int i2) {
        ImsTrafficInterface imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class);
        if (imsTrafficInterface != null) {
            imsTrafficInterface.setTrafficPriority(i, i2);
        }
    }

    @Override // com.android.imsstack.system.DefaultSystemCallInterface
    public boolean isCrossSimRedialingAvailable(int i) {
        int simState;
        TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
        for (int i2 = 0; i2 < telephonyManagerProxy.getActiveModemCount(); i2++) {
            if (i2 != i && ((simState = telephonyManagerProxy.getSimState(i2)) == 5 || simState == 11)) {
                return true;
            }
        }
        return false;
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        SystemInterface.getInstance().dump(indentingPrintWriter);
    }
}
