package com.android.imsstack.enabler.mtc;

/* JADX INFO: loaded from: classes.dex */
public interface CallTracker {
    default String createCallId() {
        return null;
    }

    int getActiveCalls();

    void updateCallState(Object obj, int i, Object obj2);
}
