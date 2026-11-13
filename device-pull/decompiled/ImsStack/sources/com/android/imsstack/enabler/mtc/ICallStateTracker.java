package com.android.imsstack.enabler.mtc;

/* JADX INFO: loaded from: classes.dex */
public interface ICallStateTracker {
    void addListener(CallStateListener callStateListener);

    void removeListener(CallStateListener callStateListener);
}
