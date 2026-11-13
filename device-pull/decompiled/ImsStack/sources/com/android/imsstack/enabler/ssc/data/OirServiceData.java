package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class OirServiceData extends SscServiceData {
    private int mOutgoingState;
    private int mProvisionStatus;

    public OirServiceData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, int i6) {
        super(i, eSsType, i2, i3, i4);
        this.mProvisionStatus = i5;
        this.mOutgoingState = i6;
    }

    public int getProvisionStatus() {
        return this.mProvisionStatus;
    }

    public int getOutgoingState() {
        return this.mOutgoingState;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        return super.toString() + ", Provision State : " + this.mProvisionStatus;
    }
}
