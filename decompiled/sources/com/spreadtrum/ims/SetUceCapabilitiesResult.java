package com.spreadtrum.ims;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SetUceCapabilitiesResult implements Parcelable {
    public static final Parcelable.Creator<SetUceCapabilitiesResult> CREATOR = new Parcelable.Creator<SetUceCapabilitiesResult>() { // from class: com.spreadtrum.ims.SetUceCapabilitiesResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SetUceCapabilitiesResult createFromParcel(Parcel in) {
            return new SetUceCapabilitiesResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SetUceCapabilitiesResult[] newArray(int size) {
            return new SetUceCapabilitiesResult[size];
        }
    };
    private int mCapabilities;
    private int mRadioTech;
    private int mReason;

    public SetUceCapabilitiesResult() {
    }

    public SetUceCapabilitiesResult(int radioTech, int capabilities, int reason) {
        this.mRadioTech = radioTech;
        this.mCapabilities = capabilities;
        this.mReason = reason;
    }

    private SetUceCapabilitiesResult(Parcel in) {
        this.mRadioTech = in.readInt();
        this.mCapabilities = in.readInt();
        this.mReason = in.readInt();
    }

    public int getRadioTech() {
        return this.mRadioTech;
    }

    public void setRadioTech(int radioTech) {
        this.mRadioTech = radioTech;
    }

    public int getCapabilities() {
        return this.mCapabilities;
    }

    public void setCapabilities(int capabilities) {
        this.mCapabilities = capabilities;
    }

    public int getReason() {
        return this.mReason;
    }

    public void setReason(int reason) {
        this.mReason = reason;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mRadioTech);
        dest.writeInt(this.mCapabilities);
        dest.writeInt(this.mReason);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public String toString() {
        return "SetUceCapabilitiesResult (mRadioTech=" + this.mRadioTech + ", mCapabilities=" + this.mCapabilities + ", mReason=" + this.mReason + ")";
    }
}
