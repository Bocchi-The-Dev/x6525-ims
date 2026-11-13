package com.android.imsstack.enabler.uce.interf;

import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface SubscribeResponse {
    void onCommandError(int i);

    void onNetworkResponse(int i, String str);

    void onNetworkResponse(int i, String str, int i2, String str2);

    void onNotifyCapabilitiesUpdate(List list);

    void onResourceTerminated(List list);

    void onTerminated(String str, long j);
}
