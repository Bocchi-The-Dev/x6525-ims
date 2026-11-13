package com.android.imsstack.enabler.ssc.data;

/* JADX INFO: loaded from: classes.dex */
public class SscRequestResult {
    private int mCode;
    private int mExtraCode;
    private int mResultState;
    private int mSlotId;
    private SscServiceData mSscServiceData = null;
    private int mTransactionId;

    public SscRequestResult(int i, int i2, int i3, int i4, int i5) {
        this.mSlotId = i;
        this.mTransactionId = i2;
        this.mResultState = i3;
        this.mCode = i4;
        this.mExtraCode = i5;
    }

    public int getTransactionId() {
        return this.mTransactionId;
    }

    public int getResultState() {
        return this.mResultState;
    }

    public int getCode() {
        return this.mCode;
    }

    public void setSscServiceData(SscServiceData sscServiceData) {
        this.mSscServiceData = sscServiceData;
    }

    public SscServiceData getSscServiceData() {
        return this.mSscServiceData;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("TransactionId : ");
        sb.append(this.mTransactionId);
        sb.append("\nResultState : ");
        sb.append(this.mResultState);
        sb.append("\nCode : ");
        sb.append(this.mCode);
        sb.append("\nExtraCode : ");
        sb.append(this.mExtraCode);
        String str = "\n";
        sb.append("\n");
        if (getSscServiceData() != null) {
            str = "\n" + getSscServiceData().toString();
        }
        sb.append(str);
        return sb.toString();
    }
}
