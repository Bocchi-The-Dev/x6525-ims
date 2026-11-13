package com.android.imsstack.core.agents;

import android.telephony.BarringInfo;
import android.telephony.PreciseCallState;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface ImsPhoneStateListener {
    default void onBarringInfoChanged(BarringInfo barringInfo) {
    }

    default void onCallStateChanged(int i) {
    }

    default void onCellInfoChanged(List list) {
    }

    default void onPreciseCallStateChanged(PreciseCallState preciseCallState) {
    }

    default void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
    }

    default void onServiceStateChanged(ServiceState serviceState) {
    }

    default void onSignalStrengthsChanged(SignalStrength signalStrength) {
    }

    default void onSrvccStateChanged(int i) {
    }
}
