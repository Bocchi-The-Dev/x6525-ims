package com.android.imsstack.enabler.mtc;

import com.android.imsstack.enabler.mtc.reg.MtcServiceState;

/* JADX INFO: loaded from: classes.dex */
public interface IServiceStateTracker {

    public interface Listener {
        void onEmergencyServiceStateChanged(MtcServiceState mtcServiceState);

        void onNormalServiceStateChanged(MtcServiceState mtcServiceState);
    }

    void addListener(Listener listener);

    void handleEmergencyCallDestroyed();

    boolean isServiceRegistered(int i);

    void removeListener(Listener listener);
}
