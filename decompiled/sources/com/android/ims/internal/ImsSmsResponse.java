package com.android.ims.internal;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public final class ImsSmsResponse {
    private final String mAckPDU;
    private final int mErrorCode;
    private final int mMessageRef;

    public ImsSmsResponse(int i, String str, int i2) {
        this.mMessageRef = i;
        this.mAckPDU = str;
        this.mErrorCode = i2;
    }

    public String getAckPDU() {
        return this.mAckPDU;
    }

    public int getErrorCode() {
        return this.mErrorCode;
    }

    public int getMessageRef() {
        return this.mMessageRef;
    }
}
