package com.spreadtrum.ims;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsServiceState {
    public boolean mImsRegistered;
    public int mRegState;
    public int mSrvccState = -1;

    public ImsServiceState(boolean imsRegistered, int regState) {
        this.mImsRegistered = false;
        this.mRegState = -1;
        this.mImsRegistered = imsRegistered;
        this.mRegState = regState;
    }
}
