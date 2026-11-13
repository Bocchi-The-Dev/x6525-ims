package com.newcalllib.datachannel.V1_0;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IAudioCallParameter implements Parcelable {
    public static final Parcelable.Creator<IAudioCallParameter> CREATOR = new Parcelable.Creator<IAudioCallParameter>() { // from class: com.newcalllib.datachannel.V1_0.IAudioCallParameter.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IAudioCallParameter createFromParcel(Parcel source) {
            return new IAudioCallParameter(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IAudioCallParameter[] newArray(int size) {
            return new IAudioCallParameter[size];
        }
    };
    String codecFormat;
    int downLinkBitRate;
    int downLinkLossRate;
    int fractionLost;
    int mJitter;
    int mRTT;
    int targetBitRate;
    int upLinkBitRate;

    public String toString() {
        return "IAudioCallParameter{codecFormat='" + this.codecFormat + "', targetBitRate=" + this.targetBitRate + ", downLinkBitRate=" + this.downLinkBitRate + ", upLinkBitRate=" + this.upLinkBitRate + ", downLinkLossRate=" + this.downLinkLossRate + ", mRTT=" + this.mRTT + ", mJitter=" + this.mJitter + ", fractionLost=" + this.fractionLost + '}';
    }

    public String getCodecFormat() {
        return this.codecFormat;
    }

    public void setCodecFormat(String codecFormat) {
        this.codecFormat = codecFormat;
    }

    public int getTargetBitRate() {
        return this.targetBitRate;
    }

    public void setTargetBitRate(int targetBitRate) {
        this.targetBitRate = targetBitRate;
    }

    public int getDownLinkBitRate() {
        return this.downLinkBitRate;
    }

    public void setDownLinkBitRate(int downLinkBitRate) {
        this.downLinkBitRate = downLinkBitRate;
    }

    public int getUpLinkBitRate() {
        return this.upLinkBitRate;
    }

    public void setUpLinkBitRate(int upLinkBitRate) {
        this.upLinkBitRate = upLinkBitRate;
    }

    public int getDownLinkLossRate() {
        return this.downLinkLossRate;
    }

    public void setDownLinkLossRate(int downLinkLossRate) {
        this.downLinkLossRate = downLinkLossRate;
    }

    public int getmRTT() {
        return this.mRTT;
    }

    public void setmRTT(int mRTT) {
        this.mRTT = mRTT;
    }

    public int getmJitter() {
        return this.mJitter;
    }

    public void setmJitter(int mJitter) {
        this.mJitter = mJitter;
    }

    public int getFractionLost() {
        return this.fractionLost;
    }

    public void setFractionLost(int fractionLost) {
        this.fractionLost = fractionLost;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.codecFormat);
        dest.writeInt(this.targetBitRate);
        dest.writeInt(this.downLinkBitRate);
        dest.writeInt(this.upLinkBitRate);
        dest.writeInt(this.downLinkLossRate);
        dest.writeInt(this.mRTT);
        dest.writeInt(this.mJitter);
        dest.writeInt(this.fractionLost);
    }

    public void readFromParcel(Parcel source) {
        this.codecFormat = source.readString();
        this.targetBitRate = source.readInt();
        this.downLinkBitRate = source.readInt();
        this.upLinkBitRate = source.readInt();
        this.downLinkLossRate = source.readInt();
        this.mRTT = source.readInt();
        this.mJitter = source.readInt();
        this.fractionLost = source.readInt();
    }

    public IAudioCallParameter() {
    }

    protected IAudioCallParameter(Parcel in) {
        this.codecFormat = in.readString();
        this.targetBitRate = in.readInt();
        this.downLinkBitRate = in.readInt();
        this.upLinkBitRate = in.readInt();
        this.downLinkLossRate = in.readInt();
        this.mRTT = in.readInt();
        this.mJitter = in.readInt();
        this.fractionLost = in.readInt();
    }
}
