package com.android.imsstack.enabler.uce.interf;

/* JADX INFO: loaded from: classes.dex */
public interface PublishResponse {
    void onCommandError(int i);

    void onNetworkResponse(int i, String str);

    void onNetworkResponse(int i, String str, int i2, String str2);
}
