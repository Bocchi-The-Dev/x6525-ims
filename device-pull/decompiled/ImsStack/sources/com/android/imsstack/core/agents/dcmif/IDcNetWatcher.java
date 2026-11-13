package com.android.imsstack.core.agents.dcmif;

import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IDcNetWatcher extends IDc {

    public interface Listener {
        default void onAirplaneModeChanged(boolean z) {
        }

        default void onDataConnectionStateChanged(EApnType eApnType, EDataState eDataState) {
        }

        default void onDataNetworkTypeChanged() {
        }

        default void onDataServiceStateChanged(int i) {
        }

        default void onNetworkOperatorChanged(String str) {
        }

        default void onNetworkRegistrationStateChanged(int i) {
        }

        default void onPdnConnectionFailed(EApnType eApnType, int i) {
        }

        default void onRoamingStateChanged(boolean z) {
        }

        default void onVoiceNetworkTypeChanged() {
        }

        default void onVopsStateChanged(int i, String str) {
        }
    }

    void addListener(Listener listener);

    void clearNetworkRegistrationRejectCause();

    int getCellularDataServiceState();

    int getDataRoamingType();

    int getDataServiceState();

    int getNetworkRegistrationRejectCause();

    int getNetworkType();

    int getVoiceNetworkType();

    int getVoiceRoamingType();

    int getVoiceServiceState();

    boolean is3G();

    boolean is4G();

    boolean is5G();

    boolean isAirplaneMode();

    boolean isCrossSimCapabilityEnabled();

    boolean isDataNetworkRoaming();

    boolean isEmergencyOnly();

    boolean isEmergencyServiceSupported();

    boolean isRoaming();

    boolean isVoiceRoaming();

    boolean isVopsSupported();

    void notifyDataConnectionState(EApnType eApnType, EDataState eDataState);

    void notifyImsCapabilities(List list);

    void notifyPdnConnectionFailed(EApnType eApnType, int i);

    void removeListener(Listener listener);
}
