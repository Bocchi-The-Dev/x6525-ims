package com.android.imsstack.core.agents;

import android.os.Looper;

/* JADX INFO: loaded from: classes.dex */
public interface PhoneStateInterface extends IAgent {
    void addNotifier(IPhoneStateNotifier iPhoneStateNotifier);

    IPhoneStateNotifier createNotifier(ImsPhoneStateListener imsPhoneStateListener, Looper looper);

    int getCsCallState();

    int getCsNetworkRegistrationState();

    void removeNotifier(IPhoneStateNotifier iPhoneStateNotifier);

    void setImsCallState(int i);
}
