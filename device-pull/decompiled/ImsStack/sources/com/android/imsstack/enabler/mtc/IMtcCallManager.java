package com.android.imsstack.enabler.mtc;

/* JADX INFO: loaded from: classes.dex */
public interface IMtcCallManager {
    void attachCall(Call call);

    void attachPreIncomingCall(Call call);

    void clear();

    void dispose();

    Call getCall(long j);

    ICallStateTracker getCallStateTracker();

    CallTracker getCallTracker();

    int getNextCallIndex();

    Call getPendingCall(long j);

    void init();
}
