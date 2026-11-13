package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class CbServiceQueryData extends SscServiceQueryData {
    public CbServiceQueryData(int i, ESsType eSsType, int i2, int i3, int i4, int i5) {
        super(i, eSsType, i2, i3, i5);
        this.mCondition = i4;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceQueryData
    public String toString() {
        return super.toString() + ", mCondition : " + this.mCondition;
    }
}
