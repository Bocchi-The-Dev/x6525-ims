package com.android.imsstack.enabler.mtc.reg;

/* JADX INFO: loaded from: classes.dex */
public class MtcServiceState {
    public int mExtraState;
    public int mReason;
    public int mServiceType;

    public MtcServiceState(int i) {
        this.mExtraState = -1;
        this.mReason = 0;
        this.mServiceType = i;
    }

    public MtcServiceState(int i, int i2, int i3) {
        this(i);
        this.mExtraState = i2;
        this.mReason = i3;
    }

    public String toString() {
        return "[ MtcServiceState: serviceType=" + this.mServiceType + ", extraState=" + this.mExtraState + ", reason=" + this.mReason + " ]";
    }
}
