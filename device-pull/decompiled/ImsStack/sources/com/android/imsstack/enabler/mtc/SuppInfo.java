package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class SuppInfo implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.SuppInfo.1
        @Override // android.os.Parcelable.Creator
        public SuppInfo createFromParcel(Parcel parcel) {
            return new SuppInfo(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public SuppInfo[] newArray(int i) {
            return new SuppInfo[i];
        }
    };
    private List mSuppServices = new ArrayList();

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public SuppInfo() {
    }

    public SuppInfo(Parcel parcel) {
        readFromParcel(parcel);
    }

    public void logLn(String str) {
        ImsLog.i(str + " - size[" + this.mSuppServices.size() + "]");
        for (int i = 0; i < this.mSuppServices.size(); i++) {
            SuppServiceUtils.SuppService suppService = (SuppServiceUtils.SuppService) this.mSuppServices.get(i);
            ImsLog.i("[" + i + "] type : " + suppService.type + " strValue : " + ImsLog.hiddenString(suppService.strValue) + " intValue : " + suppService.intValue + " boolValue : " + suppService.boolValue);
        }
    }

    public void addServiceStr(int i, String str) {
        SuppServiceUtils.addServiceStr(this.mSuppServices, i, str);
    }

    public void addServiceInt(int i, int i2) {
        SuppServiceUtils.addServiceInt(this.mSuppServices, i, i2);
    }

    public void addServiceBool(int i, boolean z) {
        SuppServiceUtils.addServiceBool(this.mSuppServices, i, z);
    }

    public void addService(int i, boolean z, int i2, String str) {
        SuppServiceUtils.addService(this.mSuppServices, i, z, i2, str);
    }

    public List getServices() {
        return this.mSuppServices;
    }

    public int getServicesSize() {
        return this.mSuppServices.size();
    }

    public SuppServiceUtils.SuppService getService(int i) {
        return SuppServiceUtils.getService(this.mSuppServices, i);
    }

    public void readFromParcel(Parcel parcel) {
        SuppServiceUtils.readSuppFromParcel(this.mSuppServices, parcel);
        logLn("read");
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        logLn("write");
        SuppServiceUtils.writeSuppToParcel(this.mSuppServices, parcel);
    }
}
