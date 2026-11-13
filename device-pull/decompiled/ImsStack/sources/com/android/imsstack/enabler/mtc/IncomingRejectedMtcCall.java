package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class IncomingRejectedMtcCall extends IncomingMtcCall implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.IncomingRejectedMtcCall.1
        @Override // android.os.Parcelable.Creator
        public IncomingRejectedMtcCall createFromParcel(Parcel parcel) {
            return new IncomingRejectedMtcCall(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public IncomingRejectedMtcCall[] newArray(int i) {
            return new IncomingRejectedMtcCall[i];
        }
    };

    @Override // com.android.imsstack.enabler.mtc.IncomingMtcCall
    public boolean isAutoRejectedCall() {
        return true;
    }

    public IncomingRejectedMtcCall(Parcel parcel) {
        super(parcel);
    }

    @Override // com.android.imsstack.enabler.mtc.IncomingMtcCall
    public void readFromParcel(Parcel parcel) {
        this.callInfo = new CallInfo(parcel);
        this.mediaInfo = new MediaInfo(parcel);
        this.OIPType = parcel.readInt();
        this.callerPartyNum = parcel.readString();
        this.suppInfo = new SuppInfo(parcel);
        this.rejectedReason = parcel.readInt();
        parcel.readInt();
        parcel.readString();
        ImsLog.d("callType  : " + this.callInfo.callType + " OIPType : " + this.OIPType + " callerPartyNum : " + this.callerPartyNum + " rejectedReason : " + this.rejectedReason);
    }
}
