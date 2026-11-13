package com.spreadtrum.ims;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class PublishAndSubscribeResult implements Parcelable {
    public static final Parcelable.Creator<PublishAndSubscribeResult> CREATOR = new Parcelable.Creator<PublishAndSubscribeResult>() { // from class: com.spreadtrum.ims.PublishAndSubscribeResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PublishAndSubscribeResult createFromParcel(Parcel in) {
            return new PublishAndSubscribeResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PublishAndSubscribeResult[] newArray(int size) {
            return new PublishAndSubscribeResult[size];
        }
    };
    private int mErrorCode;
    private String mReason;
    private int mReasonHeaderCause;
    private String mReasonHeaderText;
    private int mSipCode;

    public PublishAndSubscribeResult() {
    }

    public PublishAndSubscribeResult(int errorCode, int sipCode, String reason, int reasonHeaderCause, String reasonHeaderText) {
        this.mErrorCode = errorCode;
        this.mSipCode = sipCode;
        this.mReason = reason;
        this.mReasonHeaderCause = reasonHeaderCause;
        this.mReasonHeaderText = reasonHeaderText;
    }

    private PublishAndSubscribeResult(Parcel in) {
        this.mErrorCode = in.readInt();
        this.mSipCode = in.readInt();
        this.mReason = in.readString();
        this.mReasonHeaderCause = in.readInt();
        this.mReasonHeaderText = in.readString();
    }

    public int getErrorCode() {
        return this.mErrorCode;
    }

    public void setErrorCode(int errorCode) {
        this.mErrorCode = errorCode;
    }

    public int getSipCode() {
        return this.mSipCode;
    }

    public void setSipCode(int sipCode) {
        this.mSipCode = sipCode;
    }

    public String getReason() {
        return this.mReason;
    }

    public void setReason(String reason) {
        this.mReason = reason;
    }

    public int getReasonHeaderCause() {
        return this.mReasonHeaderCause;
    }

    public void setReasonHeaderCause(int reasonHeaderCause) {
        this.mReasonHeaderCause = reasonHeaderCause;
    }

    public String getReasonHeaderText() {
        return this.mReasonHeaderText;
    }

    public void setReasonHeaderCause(String reasonHeaderText) {
        this.mReasonHeaderText = reasonHeaderText;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mErrorCode);
        dest.writeInt(this.mSipCode);
        dest.writeString(this.mReason);
        dest.writeInt(this.mReasonHeaderCause);
        dest.writeString(this.mReasonHeaderText);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public String toString() {
        return "PublishAndSubscribeResult (mErrorCode=" + this.mErrorCode + ", mSipCode=" + this.mSipCode + ", mReason=" + this.mReason + ", mReasonHeaderCause=" + this.mReasonHeaderCause + ", mReasonHeaderText=" + this.mReasonHeaderText + ")";
    }
}
