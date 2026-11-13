package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class SscServiceQueryData extends SscData {
    protected int mCondition;

    public SscServiceQueryData(int i, ESsType eSsType, int i2, int i3, int i4) {
        super(i, eSsType, i2, i3, i4);
        this.mCondition = -1;
    }

    public int getCondition() {
        return this.mCondition;
    }

    public String toString() {
        return "SlotId : " + this.mSlotId + ", SStype : " + this.mSsType + ", EventNum : " + this.mEventNum + ", TransactionId : " + this.mTransactionId;
    }
}
