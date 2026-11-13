package com.android.imsstack.system;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class IpSecSaPolicy implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.system.IpSecSaPolicy.1
        @Override // android.os.Parcelable.Creator
        public IpSecSaPolicy createFromParcel(Parcel parcel) {
            return new IpSecSaPolicy(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public IpSecSaPolicy[] newArray(int i) {
            return new IpSecSaPolicy[i];
        }
    };
    private final int mDirection;
    private final String mLocalIp;
    private final int mMode;
    private final String mRemoteIp;
    private final int mSpi;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    IpSecSaPolicy(Parcel parcel) {
        this.mSpi = parcel.readInt();
        this.mDirection = parcel.readInt();
        this.mMode = parcel.readInt();
        this.mLocalIp = parcel.readString();
        this.mRemoteIp = parcel.readString();
    }

    public int getSpi() {
        return this.mSpi;
    }

    public int getDirection() {
        return this.mDirection;
    }

    public int getMode() {
        return this.mMode;
    }

    public String getLocalIp() {
        return this.mLocalIp;
    }

    public String getRemoteIp() {
        return this.mRemoteIp;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[ spi=0x");
        sb.append(Integer.toHexString(this.mSpi));
        sb.append("(");
        sb.append(Integer.toUnsignedString(this.mSpi, 10));
        sb.append("), direction=");
        sb.append(this.mDirection == 0 ? "IN" : "OUT");
        sb.append(", mode=");
        sb.append(this.mMode == 0 ? "transport" : "tunnel");
        sb.append(", localIp=");
        sb.append(this.mLocalIp);
        sb.append(", remoteIp=");
        sb.append(Log.pii(this.mRemoteIp));
        sb.append(" ]");
        return sb.toString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mSpi);
        parcel.writeInt(this.mDirection);
        parcel.writeInt(this.mMode);
        parcel.writeString(this.mLocalIp);
        parcel.writeString(this.mRemoteIp);
    }
}
