package com.android.imsstack.enabler.ssc.data;

import com.android.imsstack.enabler.ssc.ESsType;

/* JADX INFO: loaded from: classes.dex */
public class ErrorResponseData extends SscServiceData {
    protected int mErrorCode;
    protected String mErrorPhrase;

    public ErrorResponseData(int i, ESsType eSsType, int i2, int i3, int i4, int i5, String str) {
        super(i, eSsType, i2, i3, i4);
        this.mErrorCode = i5;
        this.mErrorPhrase = str;
    }

    public int getErrorCode() {
        return this.mErrorCode;
    }

    public String getErrorPhrase() {
        return this.mErrorPhrase;
    }

    @Override // com.android.imsstack.enabler.ssc.data.SscServiceData
    public String toString() {
        return super.toString() + "\nErrorCode : " + this.mErrorCode + "\nErrorPhrase : " + this.mErrorPhrase + "\n";
    }
}
