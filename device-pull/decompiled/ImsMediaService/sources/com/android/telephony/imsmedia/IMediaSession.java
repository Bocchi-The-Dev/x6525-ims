package com.android.telephony.imsmedia;

/* JADX INFO: loaded from: classes.dex */
interface IMediaSession {
    void onOpenSessionFailure(int i);

    void onOpenSessionSuccess(Object obj);

    void onSessionClosed();

    void openSession(Utils.OpenSessionParams openSessionParams);
}
