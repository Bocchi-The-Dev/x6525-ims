package com.android.imsstack.enabler.ssc;

import android.os.Handler;
import com.android.imsstack.core.agents.dcmif.EApnType;

/* JADX INFO: loaded from: classes.dex */
public interface ISscNetConnectionGov {
    void cleanup(int i);

    boolean connect(int i, long j);

    int getNetworkType(int i);

    void init(int i, EApnType eApnType);

    boolean isConnected(int i);

    void refreshConnectionTimer(int i);

    void setCallbackHandler(int i, Handler handler);
}
