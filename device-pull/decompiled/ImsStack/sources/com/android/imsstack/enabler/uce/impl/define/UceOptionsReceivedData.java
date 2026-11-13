package com.android.imsstack.enabler.uce.impl.define;

/* JADX INFO: loaded from: classes.dex */
public class UceOptionsReceivedData {
    private long mRemoteCaps;
    private String mRemoteUri;

    public UceOptionsReceivedData(String str, long j) {
        this.mRemoteUri = str;
        this.mRemoteCaps = j;
    }

    public String getRemoteUri() {
        return this.mRemoteUri;
    }

    public long getRemoteCaps() {
        return this.mRemoteCaps;
    }
}
