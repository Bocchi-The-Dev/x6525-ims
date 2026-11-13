package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface WakeLockInterface extends IAgent {
    void acquire(int i);

    void acquireForNative(int i);
}
