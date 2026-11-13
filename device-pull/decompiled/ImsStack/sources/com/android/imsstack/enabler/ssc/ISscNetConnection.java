package com.android.imsstack.enabler.ssc;

import android.os.Handler;

/* JADX INFO: loaded from: classes.dex */
public interface ISscNetConnection {
    void cleanup();

    boolean connect(long j);

    int getNetworkType();

    boolean isConnected();

    void refreshConnectionTimer();

    void setCallbackHandler(Handler handler);
}
