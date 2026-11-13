package com.android.imsstack.enabler.uce.impl.define;

/* JADX INFO: loaded from: classes.dex */
public class UceResponseData {
    private String mReason;
    private int mResponseCode;
    private int mReasonHeaderCause = 0;
    private String mReasonHeaderText = "";
    private String mEtag = "";
    private long mCapability = 0;
    private int mNeedToRetry = 0;

    public UceResponseData(int i, String str) {
        this.mResponseCode = i;
        this.mReason = str;
    }

    public void setReasonHeaderCause(int i) {
        this.mReasonHeaderCause = i;
    }

    public void setReasonHeaderText(String str) {
        this.mReasonHeaderText = str;
    }

    public void setEtag(String str) {
        this.mEtag = str;
    }

    public void setCapability(long j) {
        this.mCapability = j;
    }

    public void setNeedToRetry(int i) {
        this.mNeedToRetry = i;
    }

    public int getResponseCode() {
        return this.mResponseCode;
    }

    public String getReason() {
        return this.mReason;
    }

    public int getReasonHeaderCause() {
        return this.mReasonHeaderCause;
    }

    public String getReasonHeaderText() {
        return this.mReasonHeaderText;
    }

    public String getEtag() {
        return this.mEtag;
    }

    public long getCapability() {
        return this.mCapability;
    }

    public int getNeedToRetry() {
        return this.mNeedToRetry;
    }
}
