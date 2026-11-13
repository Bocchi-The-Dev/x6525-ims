package com.newcalllib.datachannel.V1_0;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IVideoCallParameter implements Parcelable {
    public static final Parcelable.Creator<IVideoCallParameter> CREATOR = new Parcelable.Creator<IVideoCallParameter>() { // from class: com.newcalllib.datachannel.V1_0.IVideoCallParameter.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IVideoCallParameter createFromParcel(Parcel source) {
            return new IVideoCallParameter(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public IVideoCallParameter[] newArray(int size) {
            return new IVideoCallParameter[size];
        }
    };
    String codecFormat;
    int downLinkBitRate;
    float downLinkLossRate;
    int fractionLost;
    int mJitter;
    int mRTT;
    int recvFrameRate;
    int recvResolutionHeight;
    int recvResolutionWidth;
    int sendFrameRate;
    int sendResolutionHeight;
    int sendResolutionWidth;
    int targetBitRate;
    int targetFrameRate;
    int targetResolutionHeight;
    int targetResolutionWidth;
    int upLinkBitRate;

    public String toString() {
        return "IVideoCallParameter{codecFormat='" + this.codecFormat + "', targetBitRate=" + this.targetBitRate + ", targetResolutionWidth=" + this.targetResolutionWidth + ", targetResolutionHeight=" + this.targetResolutionHeight + ", targetFrameRate=" + this.targetFrameRate + ", sendResolutionWidth=" + this.sendResolutionWidth + ", recvResolutionWidth=" + this.recvResolutionWidth + ", sendResolutionHeight=" + this.sendResolutionHeight + ", recvResolutionHeight=" + this.recvResolutionHeight + ", sendFrameRate=" + this.sendFrameRate + ", recvFrameRate=" + this.recvFrameRate + ", downLinkBitRate=" + this.downLinkBitRate + ", upLinkBitRate=" + this.upLinkBitRate + ", downLinkLossRate=" + this.downLinkLossRate + ", mRTT=" + this.mRTT + ", mJitter=" + this.mJitter + ", fractionLost=" + this.fractionLost + '}';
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

    public int getTargetResolutionWidth() {
        return this.targetResolutionWidth;
    }

    public void setTargetResolutionWidth(int targetResolutionWidth) {
        this.targetResolutionWidth = targetResolutionWidth;
    }

    public int getTargetResolutionHeight() {
        return this.targetResolutionHeight;
    }

    public void setTargetResolutionHeight(int targetResolutionHeight) {
        this.targetResolutionHeight = targetResolutionHeight;
    }

    public int getTargetFrameRate() {
        return this.targetFrameRate;
    }

    public void setTargetFrameRate(int targetFrameRate) {
        this.targetFrameRate = targetFrameRate;
    }

    public int getSendResolutionWidth() {
        return this.sendResolutionWidth;
    }

    public void setSendResolutionWidth(int sendResolutionWidth) {
        this.sendResolutionWidth = sendResolutionWidth;
    }

    public int getRecvResolutionWidth() {
        return this.recvResolutionWidth;
    }

    public void setRecvResolutionWidth(int recvResolutionWidth) {
        this.recvResolutionWidth = recvResolutionWidth;
    }

    public int getSendResolutionHeight() {
        return this.sendResolutionHeight;
    }

    public void setSendResolutionHeight(int sendResolutionHeight) {
        this.sendResolutionHeight = sendResolutionHeight;
    }

    public int getRecvResolutionHeight() {
        return this.recvResolutionHeight;
    }

    public void setRecvResolutionHeight(int recvResolutionHeight) {
        this.recvResolutionHeight = recvResolutionHeight;
    }

    public int getSendFrameRate() {
        return this.sendFrameRate;
    }

    public void setSendFrameRate(int sendFrameRate) {
        this.sendFrameRate = sendFrameRate;
    }

    public int getRecvFrameRate() {
        return this.recvFrameRate;
    }

    public void setRecvFrameRate(int recvFrameRate) {
        this.recvFrameRate = recvFrameRate;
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

    public float getDownLinkLossRate() {
        return this.downLinkLossRate;
    }

    public void setDownLinkLossRate(float downLinkLossRate) {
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
        dest.writeInt(this.targetResolutionWidth);
        dest.writeInt(this.targetResolutionHeight);
        dest.writeInt(this.targetFrameRate);
        dest.writeInt(this.sendResolutionWidth);
        dest.writeInt(this.recvResolutionWidth);
        dest.writeInt(this.sendResolutionHeight);
        dest.writeInt(this.recvResolutionHeight);
        dest.writeInt(this.sendFrameRate);
        dest.writeInt(this.recvFrameRate);
        dest.writeInt(this.downLinkBitRate);
        dest.writeInt(this.upLinkBitRate);
        dest.writeFloat(this.downLinkLossRate);
        dest.writeInt(this.mRTT);
        dest.writeInt(this.mJitter);
        dest.writeInt(this.fractionLost);
    }

    public void readFromParcel(Parcel source) {
        this.codecFormat = source.readString();
        this.targetBitRate = source.readInt();
        this.targetResolutionWidth = source.readInt();
        this.targetResolutionHeight = source.readInt();
        this.targetFrameRate = source.readInt();
        this.sendResolutionWidth = source.readInt();
        this.recvResolutionWidth = source.readInt();
        this.sendResolutionHeight = source.readInt();
        this.recvResolutionHeight = source.readInt();
        this.sendFrameRate = source.readInt();
        this.recvFrameRate = source.readInt();
        this.downLinkBitRate = source.readInt();
        this.upLinkBitRate = source.readInt();
        this.downLinkLossRate = source.readFloat();
        this.mRTT = source.readInt();
        this.mJitter = source.readInt();
        this.fractionLost = source.readInt();
    }

    public IVideoCallParameter() {
    }

    protected IVideoCallParameter(Parcel in) {
        this.codecFormat = in.readString();
        this.targetBitRate = in.readInt();
        this.targetResolutionWidth = in.readInt();
        this.targetResolutionHeight = in.readInt();
        this.targetFrameRate = in.readInt();
        this.sendResolutionWidth = in.readInt();
        this.recvResolutionWidth = in.readInt();
        this.sendResolutionHeight = in.readInt();
        this.recvResolutionHeight = in.readInt();
        this.sendFrameRate = in.readInt();
        this.recvFrameRate = in.readInt();
        this.downLinkBitRate = in.readInt();
        this.upLinkBitRate = in.readInt();
        this.downLinkLossRate = in.readFloat();
        this.mRTT = in.readInt();
        this.mJitter = in.readInt();
        this.fractionLost = in.readInt();
    }
}
