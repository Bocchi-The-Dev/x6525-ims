package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class CallReasonInfo implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.CallReasonInfo.1
        @Override // android.os.Parcelable.Creator
        public CallReasonInfo createFromParcel(Parcel parcel) {
            return new CallReasonInfo(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public CallReasonInfo[] newArray(int i) {
            return new CallReasonInfo[i];
        }
    };
    public int mCode;
    public int mExtraCode;
    public String mExtraMessage;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public CallReasonInfo(CallReasonInfo callReasonInfo) {
        ImsLog.i("");
        this.mCode = callReasonInfo.mCode;
        this.mExtraCode = callReasonInfo.mExtraCode;
        this.mExtraMessage = callReasonInfo.mExtraMessage;
        logLn();
    }

    public CallReasonInfo(Parcel parcel) {
        readFromParcel(parcel);
    }

    public CallReasonInfo(int i, int i2, String str) {
        ImsLog.i("");
        this.mCode = i;
        this.mExtraCode = i2;
        this.mExtraMessage = str;
        logLn();
    }

    public void logLn() {
        ImsLog.i("mCode : " + this.mCode + " mExtraCode : " + this.mExtraCode + " mExtraMessage : " + this.mExtraMessage);
    }

    public void readFromParcel(Parcel parcel) {
        ImsLog.i("");
        this.mCode = parcel.readInt();
        this.mExtraCode = parcel.readInt();
        this.mExtraMessage = parcel.readString();
        logLn();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        ImsLog.i("");
        parcel.writeInt(this.mCode);
        parcel.writeInt(this.mExtraCode);
        parcel.writeString(this.mExtraMessage);
    }
}
