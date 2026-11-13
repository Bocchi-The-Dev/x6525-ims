package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class CfServiceUpdateData extends SscServiceData {
    private String mForwardToNumber;
    private int mNoReplyTimer;

    public CfServiceUpdateData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, String str, int i6, int i7) {
        super(i, eSsType, i2, i3, i4, i7);
        this.mCondition = i5;
        this.mForwardToNumber = str;
        this.mNoReplyTimer = i6;
    }

    public String getForwardToNumber() {
        return this.mForwardToNumber;
    }

    public int getReplyTimer() {
        return this.mNoReplyTimer;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        return super.toString() + "\nCondition :" + this.mCondition + "\nForwardTo :" + this.mForwardToNumber + "\nNoReplyTimer :" + this.mNoReplyTimer;
    }
}
