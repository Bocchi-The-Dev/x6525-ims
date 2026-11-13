package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class CallInfo implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.CallInfo.1
        @Override // android.os.Parcelable.Creator
        public CallInfo createFromParcel(Parcel parcel) {
            return new CallInfo(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public CallInfo[] newArray(int i) {
            return new CallInfo[i];
        }
    };
    public int callType;
    public boolean confSub;
    public boolean crossSim;
    public int emergencyType;
    public boolean enabledConf;
    public boolean isConf;
    public boolean offline;
    public int ratType;
    public boolean rttCapable;
    public int serviceType;
    public boolean ussi;
    public boolean videoCapable;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public CallInfo(Parcel parcel) {
        readFromParcel(parcel);
    }

    public CallInfo(int i, int i2, boolean z) {
        this.serviceType = i;
        this.callType = i2;
        this.emergencyType = 0;
        this.offline = false;
        this.ussi = false;
        this.isConf = z;
        this.enabledConf = false;
        this.confSub = false;
        this.rttCapable = false;
        this.videoCapable = false;
        this.crossSim = false;
        this.ratType = 0;
        logLn("init");
    }

    public void logLn(String str) {
        ImsLog.i(str + " - serviceType : " + this.serviceType + " callType : " + this.callType + " emergencyType : " + this.emergencyType + " isConf : " + this.isConf + " enabledConf : " + this.enabledConf + " confSub : " + this.confSub + " rttCapable : " + this.rttCapable + " offline : " + this.offline + " ussi : " + this.ussi + " videoCapable : " + this.videoCapable + " crossSim : " + this.crossSim + " ratType : " + this.ratType);
    }

    public void readFromParcel(Parcel parcel) {
        this.serviceType = parcel.readInt();
        this.callType = parcel.readInt();
        this.emergencyType = parcel.readInt();
        this.offline = parcel.readInt() == 1;
        this.ussi = parcel.readInt() == 1;
        this.isConf = parcel.readInt() == 1;
        this.enabledConf = parcel.readInt() == 1;
        this.confSub = parcel.readInt() == 1;
        this.rttCapable = parcel.readInt() == 1;
        this.videoCapable = parcel.readInt() == 1;
        this.crossSim = parcel.readInt() == 1;
        this.ratType = parcel.readInt();
        logLn("read");
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        ImsLog.i("");
        parcel.writeInt(this.serviceType);
        parcel.writeInt(this.callType);
        parcel.writeInt(this.emergencyType);
        parcel.writeInt(this.offline ? 1 : 0);
        parcel.writeInt(this.ussi ? 1 : 0);
        parcel.writeInt(this.isConf ? 1 : 0);
        parcel.writeInt(this.enabledConf ? 1 : 0);
        parcel.writeInt(this.confSub ? 1 : 0);
        parcel.writeInt(this.rttCapable ? 1 : 0);
        parcel.writeInt(this.videoCapable ? 1 : 0);
        parcel.writeInt(this.crossSim ? 1 : 0);
        parcel.writeInt(this.ratType);
    }
}
