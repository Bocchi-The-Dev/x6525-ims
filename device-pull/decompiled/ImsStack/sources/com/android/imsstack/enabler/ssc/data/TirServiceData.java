package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class TirServiceData extends SscServiceData {
    private int mProvisionStatus;

    public TirServiceData(int i, ESsType eSsType, int i2, int i3, int i4, int i5) {
        super(i, eSsType, i2, i3, i4);
        this.mProvisionStatus = i5;
    }

    public int getProvisionStatus() {
        return this.mProvisionStatus;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        return super.toString() + ", Provision State : " + this.mProvisionStatus;
    }
}
