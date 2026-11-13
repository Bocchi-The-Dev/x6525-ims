package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface TimerInterface extends IAgent {

    public interface Listener {
        void onTimerExpired(long j);
    }

    long startTimer(long j, Listener listener);

    void stopTimer(long j);
}
