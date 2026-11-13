package com.spreadtrum.ims;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class OptionsResult implements Parcelable {
    public static final Parcelable.Creator<OptionsResult> CREATOR = new Parcelable.Creator<OptionsResult>() { // from class: com.spreadtrum.ims.OptionsResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public OptionsResult createFromParcel(Parcel in) {
            return new OptionsResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public OptionsResult[] newArray(int size) {
            return new OptionsResult[size];
        }
    };
    private int mErrorCode;
    private String mReason;
    private int mSipCode;
    private ArrayList<String> mTheirCaps;

    public OptionsResult() {
    }

    public OptionsResult(int errorCode, int sipCode, String reason, ArrayList<String> theirCaps) {
        this.mErrorCode = errorCode;
        this.mSipCode = sipCode;
        this.mReason = reason;
        this.mTheirCaps = theirCaps;
    }

    private OptionsResult(Parcel in) {
        this.mErrorCode = in.readInt();
        this.mSipCode = in.readInt();
        this.mReason = in.readString();
        this.mTheirCaps = in.createStringArrayList();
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

    public ArrayList<String> getTheirCaps() {
        return this.mTheirCaps;
    }

    public void setTheirCaps(ArrayList<String> theirCaps) {
        this.mTheirCaps = theirCaps;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mErrorCode);
        dest.writeInt(this.mSipCode);
        dest.writeString(this.mReason);
        dest.writeStringList(this.mTheirCaps);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public String toString() {
        return "OptionsResult (mErrorCode=" + this.mErrorCode + ", mSipCode=" + this.mSipCode + ", mReason=" + this.mReason + ", mTheirCaps=" + this.mTheirCaps + ")";
    }
}
