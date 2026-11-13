package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface NativeStateInterface extends IAgent {

    public interface Listener {
        void onNativeServiceReady();
    }

    void addListener(Listener listener);

    boolean isServiceReady();

    void removeListener(Listener listener);
}
