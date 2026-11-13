package com.android.imsstack.enabler.ssc.data;

import java.util.ArrayDeque;

/* JADX INFO: loaded from: classes.dex */
public class SscRequestData {
    private final int mTransactionId;
    private int mRetryCount = 0;
    private int mPreconditionFailedCount = 0;
    private final ArrayDeque mSscDataDeque = new ArrayDeque();

    public SscRequestData(int i) {
        this.mTransactionId = i;
    }

    public int getTransactionId() {
        return this.mTransactionId;
    }

    public void increaseRetryCount() {
        this.mRetryCount++;
    }

    public int getRetryCount() {
        return this.mRetryCount;
    }

    public void increasePreconditionFailedCount() {
        this.mPreconditionFailedCount++;
    }

    public int getPreconditionFailedCount() {
        return this.mPreconditionFailedCount;
    }

    public void resetPreconditionFailedCount() {
        this.mPreconditionFailedCount = 0;
    }

    public void offerSscDataFirst(SscData sscData) {
        this.mSscDataDeque.offerFirst(sscData);
    }

    public void offerSscData(SscData sscData) {
        this.mSscDataDeque.offerLast(sscData);
    }

    public SscData peakSscData() {
        return (SscData) this.mSscDataDeque.peekFirst();
    }

    public SscData pollSscData() {
        return (SscData) this.mSscDataDeque.pollFirst();
    }
}
