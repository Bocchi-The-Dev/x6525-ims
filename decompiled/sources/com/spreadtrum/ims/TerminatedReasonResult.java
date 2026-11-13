package com.spreadtrum.ims;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class TerminatedReasonResult implements Parcelable {
    public static final Parcelable.Creator<TerminatedReasonResult> CREATOR = new Parcelable.Creator<TerminatedReasonResult>() { // from class: com.spreadtrum.ims.TerminatedReasonResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TerminatedReasonResult createFromParcel(Parcel in) {
            return new TerminatedReasonResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TerminatedReasonResult[] newArray(int size) {
            return new TerminatedReasonResult[size];
        }
    };
    private String mReason;
    private String mUriString;

    public TerminatedReasonResult() {
    }

    public TerminatedReasonResult(String uri, String reason) {
        this.mUriString = uri;
        this.mReason = reason;
    }

    private TerminatedReasonResult(Parcel in) {
        this.mUriString = in.readString();
        this.mReason = in.readString();
    }

    public Uri getUri() {
        return Uri.parse(this.mUriString);
    }

    public void setUri(String uri) {
        this.mUriString = uri;
    }

    public String getReason() {
        return this.mReason;
    }

    public void setReason(String reason) {
        this.mReason = reason;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mUriString);
        dest.writeString(this.mUriString);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public String toString() {
        return "TerminatedReasonResult (mUri=" + this.mUriString + ", mReason=" + this.mReason + ")";
    }
}
