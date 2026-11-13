package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class AudioCodecAttributes implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.AudioCodecAttributes.1
        @Override // android.os.Parcelable.Creator
        public AudioCodecAttributes createFromParcel(Parcel parcel) {
            return new AudioCodecAttributes(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public AudioCodecAttributes[] newArray(int i) {
            return new AudioCodecAttributes[i];
        }
    };
    public float mBandwidthEndKhz;
    public float mBandwidthKhz;
    public float mBandwidthStartKhz;
    public float mBitrateEndKbps;
    public float mBitrateKbps;
    public float mBitrateStartKbps;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public AudioCodecAttributes(Parcel parcel) {
        this.mBitrateKbps = parcel.readFloat();
        this.mBitrateStartKbps = parcel.readFloat();
        this.mBitrateEndKbps = parcel.readFloat();
        this.mBandwidthKhz = parcel.readFloat();
        this.mBandwidthStartKhz = parcel.readFloat();
        this.mBandwidthEndKhz = parcel.readFloat();
    }

    public String toString() {
        return "AudioCodecAttributes: mBitrateKbps: " + this.mBitrateKbps + " mBitrateStartKbps: " + this.mBitrateStartKbps + " mBitrateEndKbps: " + this.mBitrateEndKbps + " mBandwidthKhz: " + this.mBandwidthKhz + " mBandwidthStartKhz: " + this.mBandwidthStartKhz + " mBandwidthEndKhz: " + this.mBandwidthEndKhz + "}";
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeFloat(this.mBitrateKbps);
        parcel.writeFloat(this.mBitrateStartKbps);
        parcel.writeFloat(this.mBitrateEndKbps);
        parcel.writeFloat(this.mBandwidthKhz);
        parcel.writeFloat(this.mBandwidthStartKhz);
        parcel.writeFloat(this.mBandwidthEndKhz);
    }
}
