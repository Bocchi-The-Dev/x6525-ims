package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface ImsRadioInterface extends IAgent {

    public interface ConnectionListener {
        void onConnectionFailed(int i, int i2, int i3);

        void onConnectionSetupPrepared();
    }

    boolean isImsTrafficAllowed(int i);

    void startImsTraffic(int i, int i2, int i3, int i4);

    void startImsTraffic(int i, int i2, int i3, ConnectionListener connectionListener);

    void stopImsTraffic(int i);

    void stopImsTraffic(ConnectionListener connectionListener);

    boolean triggerEpsFallback(int i);
}
