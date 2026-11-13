package com.android.imsstack.system;

/* JADX INFO: loaded from: classes.dex */
public interface ISystem {
    void notifyAirplaneModeChanged(int i);

    void notifyConfigurationChanged(int i);

    void notifyDataConnectionFailed(int i);

    void notifyDataConnectionIpcanChanged(int i, int i2);

    void notifyDataConnectionStateChanged(int i, int i2);

    void notifyEvent(int i, int i2, int i3);

    void notifyIsimAuthenticationResponse(int i, String str, long j);

    void notifyIsimState(int i, String str);

    void notifyLocationUpdateCompleted(int i);

    void notifyNetworkTypeChanged(int i);

    void notifyRadioConnectionFailed(int i, int i2, int i3, int i4, int i5);

    void notifyRadioConnectionSetupPrepared(int i, int i2);

    void notifyServiceStateChanged(int i);

    void notifySimultaneousCallingSupportChanged(int i, boolean z);

    void notifySsacInfo(int i, int i2, int i3, int i4, int i5);

    void notifyUsimAuthenticationResponse(int i, String str, long j);

    void notifyVoiceNetworkTypeChanged(int i);

    void setSystemCallInterface(SystemCallInterface systemCallInterface);
}
