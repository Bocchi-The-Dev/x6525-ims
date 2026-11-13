package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class CbServiceUpdateData extends SscServiceData {
    private String[] mBarrList;
    private String mPassword;

    public CbServiceUpdateData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, String[] strArr, int i6, String str) {
        super(i, eSsType, i2, i3, i4, i6);
        this.mCondition = i5;
        this.mBarrList = strArr;
        this.mPassword = str;
    }

    public String getPassword() {
        return this.mPassword;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        return super.toString() + ", Condition : " + this.mCondition + ", Barring List : " + Arrays.toString(this.mBarrList);
    }
}
