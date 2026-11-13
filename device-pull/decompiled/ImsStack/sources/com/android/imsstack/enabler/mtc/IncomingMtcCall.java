package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class IncomingMtcCall implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.IncomingMtcCall.1
        @Override // android.os.Parcelable.Creator
        public IncomingMtcCall createFromParcel(Parcel parcel) {
            return new IncomingMtcCall(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public IncomingMtcCall[] newArray(int i) {
            return new IncomingMtcCall[i];
        }
    };
    public int OIPType;
    public CallInfo callInfo;
    public int callKey;
    public String calleePartyNum;
    public String callerPartyNum;
    public MediaInfo mediaInfo;
    public int rejectedReason;
    public SuppInfo suppInfo;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean isAutoRejectedCall() {
        return false;
    }

    public IncomingMtcCall(Parcel parcel) {
        readFromParcel(parcel);
    }

    public void readFromParcel(Parcel parcel) {
        this.callKey = parcel.readInt();
        this.callInfo = new CallInfo(parcel);
        this.mediaInfo = new MediaInfo(parcel);
        this.OIPType = parcel.readInt();
        this.calleePartyNum = parcel.readString();
        this.callerPartyNum = parcel.readString();
        this.suppInfo = new SuppInfo(parcel);
        ImsLog.d("callKey : " + this.callKey + " OIPType : " + this.OIPType + " calleePartyNum : " + this.calleePartyNum + " callerPartyNum : " + this.callerPartyNum);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        ImsLog.i("");
        parcel.writeInt(this.callKey);
        this.callInfo.writeToParcel(parcel, 1);
        this.mediaInfo.writeToParcel(parcel, 1);
        parcel.writeInt(this.OIPType);
        parcel.writeString(this.calleePartyNum);
        parcel.writeString(this.callerPartyNum);
        this.suppInfo.writeToParcel(parcel, 1);
    }
}
