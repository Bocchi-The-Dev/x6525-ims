package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class SscServiceData extends SscData {
    protected int mCondition;
    protected int mServiceState;

    public SscServiceData(int i, ESsType eSsType, int i2, int i3, int i4) {
        super(i, eSsType, i2, i3, 0);
        this.mCondition = -1;
        this.mServiceState = i4;
    }

    public SscServiceData(int i, ESsType eSsType, int i2, int i3, int i4, int i5) {
        super(i, eSsType, i2, i3, i5);
        this.mCondition = -1;
        this.mServiceState = i4;
    }

    public int getState() {
        return this.mServiceState;
    }

    public int getCondition() {
        return this.mCondition;
    }

    public String toString() {
        return "SlotId : " + this.mSlotId + ", SStype : " + this.mSsType + ", EventNum : " + this.mEventNum + ", Transaction Id : " + this.mTransactionId + ", Service State : " + this.mServiceState;
    }
}
