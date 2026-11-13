package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface IPhoneStateNotifier {
    int getEvents();

    void setEvents(int i);

    void setListener(ImsPhoneStateListener imsPhoneStateListener);
}
