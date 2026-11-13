package com.android.imsstack.core.agents.dcmif;

/* JADX INFO: loaded from: classes.dex */
public enum EIpVersion {
    IPV4(4),
    IPV6(6),
    IPV4V6(46),
    IPV6V4(64);

    private final int mVersion;

    EIpVersion(int i) {
        this.mVersion = i;
    }

    public int getInt() {
        return this.mVersion;
    }
}
