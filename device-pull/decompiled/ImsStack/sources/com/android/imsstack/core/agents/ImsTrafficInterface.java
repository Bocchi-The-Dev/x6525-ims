package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface ImsTrafficInterface extends IAgent {

    public interface PriorityListener {
        void onTrafficPriorityChanged();
    }

    void addListener(PriorityListener priorityListener);

    boolean isAllowed(int i, int i2);

    void removeListener(PriorityListener priorityListener);

    void setSimultaneousCallingSupported(boolean z, int i);

    void setTrafficPriority(int i, int i2);

    void setWlan(boolean z, int i);
}
