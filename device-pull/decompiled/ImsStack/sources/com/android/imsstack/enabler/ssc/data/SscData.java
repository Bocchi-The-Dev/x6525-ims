package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public abstract class SscData {
    protected int mEventNum;
    protected int mResponseCode;
    protected int mServiceClass;
    protected int mSlotId;
    protected ESsType mSsType;
    protected int mTransactionId;

    public SscData(int i, ESsType eSsType, int i2, int i3, int i4) {
        this.mSlotId = -1;
        ESsType eSsType2 = ESsType.NONE;
        this.mResponseCode = -1;
        this.mSlotId = i;
        this.mSsType = eSsType;
        this.mEventNum = i2;
        this.mTransactionId = i3;
        this.mServiceClass = i4;
    }

    public int getSlotId() {
        return this.mSlotId;
    }

    public ESsType getSsType() {
        return this.mSsType;
    }

    public void setEventNumber(int i) {
        this.mEventNum = i;
    }

    public int getEventNumber() {
        return this.mEventNum;
    }

    public int getTransactionId() {
        return this.mTransactionId;
    }

    public int getServiceClass() {
        return this.mServiceClass;
    }

    public int getResponseCode() {
        return this.mResponseCode;
    }

    public void setResponseCode(int i) {
        this.mResponseCode = i;
    }
}
