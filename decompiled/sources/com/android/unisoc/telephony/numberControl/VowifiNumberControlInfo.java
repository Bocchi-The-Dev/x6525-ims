package com.android.unisoc.telephony.numberControl;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class VowifiNumberControlInfo implements Parcelable {
    public static final Parcelable.Creator<VowifiNumberControlInfo> CREATOR = new Parcelable.Creator<VowifiNumberControlInfo>() { // from class: com.android.unisoc.telephony.numberControl.VowifiNumberControlInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VowifiNumberControlInfo createFromParcel(Parcel in) {
            return new VowifiNumberControlInfo(in, null);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VowifiNumberControlInfo[] newArray(int size) {
            return new VowifiNumberControlInfo[size];
        }
    };
    private String mAlphaData;
    private int mAlphaLen;
    private int mCtrlResult;
    private int mCurrentCallType;
    private int mIsAlphaId;
    private int mLastCallType;
    private String mModifyData;
    private int mModifyLen;
    private int mNpi;
    private int mTon;

    /* synthetic */ VowifiNumberControlInfo(Parcel parcel, VowifiNumberControlInfo-IA r2) {
        this(parcel);
    }

    public VowifiNumberControlInfo() {
    }

    public VowifiNumberControlInfo(int currentCallType, int ctrlResult, int isAlphaId, int alphaLen, String alphaData, int lastCallType, int ton, int npi, int modifyLen, String modifyData) {
        this.mCurrentCallType = currentCallType;
        this.mCtrlResult = ctrlResult;
        this.mIsAlphaId = isAlphaId;
        this.mAlphaLen = alphaLen;
        this.mAlphaData = alphaData;
        this.mLastCallType = lastCallType;
        this.mTon = ton;
        this.mNpi = npi;
        this.mModifyLen = modifyLen;
        this.mModifyData = modifyData;
    }

    public int getCurrentCallType() {
        return this.mCurrentCallType;
    }

    public int getCtrlResult() {
        return this.mCtrlResult;
    }

    public int getIsAlphaId() {
        return this.mIsAlphaId;
    }

    public int getAlphaLen() {
        return this.mAlphaLen;
    }

    public String getAlphaData() {
        return this.mAlphaData;
    }

    public int getLastCallType() {
        return this.mLastCallType;
    }

    public int getTon() {
        return this.mTon;
    }

    public int getNpi() {
        return this.mNpi;
    }

    public int getModifyLen() {
        return this.mModifyLen;
    }

    public String getModifyData() {
        return this.mModifyData;
    }

    public void setCurrentCallType(int currentCallType) {
        this.mCurrentCallType = currentCallType;
    }

    public void setCtrlResult(int ctrlResult) {
        this.mCtrlResult = ctrlResult;
    }

    public void setIsAlphaId(int isAlphaId) {
        this.mIsAlphaId = isAlphaId;
    }

    public void setAlphaLen(int alphaLen) {
        this.mAlphaLen = alphaLen;
    }

    public void setAlphaData(String alphaData) {
        this.mAlphaData = alphaData;
    }

    public void setLastCallType(int lastCallType) {
        this.mLastCallType = lastCallType;
    }

    public void setTon(int ton) {
        this.mTon = ton;
    }

    public void setNpi(int npi) {
        this.mNpi = npi;
    }

    public void setModifyLen(int modifyLen) {
        this.mModifyLen = modifyLen;
    }

    public void setModifyData(String modifyData) {
        this.mModifyData = modifyData;
    }

    private VowifiNumberControlInfo(Parcel in) {
        this.mCurrentCallType = in.readInt();
        this.mCtrlResult = in.readInt();
        this.mIsAlphaId = in.readInt();
        this.mAlphaLen = in.readInt();
        this.mAlphaData = in.readString();
        this.mLastCallType = in.readInt();
        this.mTon = in.readInt();
        this.mNpi = in.readInt();
        this.mModifyLen = in.readInt();
        this.mModifyData = in.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mCurrentCallType);
        dest.writeInt(this.mCtrlResult);
        dest.writeInt(this.mIsAlphaId);
        dest.writeInt(this.mAlphaLen);
        dest.writeString(this.mAlphaData);
        dest.writeInt(this.mLastCallType);
        dest.writeInt(this.mTon);
        dest.writeInt(this.mNpi);
        dest.writeInt(this.mModifyLen);
        dest.writeString(this.mModifyData);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        VowifiNumberControlInfo that = (VowifiNumberControlInfo) obj;
        if (!TextUtils.equals(this.mAlphaData, that.mAlphaData) || !TextUtils.equals(this.mModifyData, that.mModifyData)) {
            return false;
        }
        if (this.mCurrentCallType == that.mCurrentCallType && this.mCtrlResult == that.mCtrlResult && this.mIsAlphaId == that.mIsAlphaId && this.mAlphaLen == that.mAlphaLen && this.mLastCallType == that.mLastCallType && this.mTon == that.mTon && this.mNpi == that.mNpi && this.mModifyLen == that.mModifyLen) {
            return true;
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mCurrentCallType), Integer.valueOf(this.mCtrlResult), Integer.valueOf(this.mIsAlphaId), Integer.valueOf(this.mAlphaLen), this.mAlphaData, Integer.valueOf(this.mLastCallType), Integer.valueOf(this.mTon), Integer.valueOf(this.mNpi), Integer.valueOf(this.mModifyLen), this.mModifyData);
    }

    public String toString() {
        return "VowifiNumberControlInfo (mCurrentCallType=" + this.mCurrentCallType + ", mCtrlResult=" + this.mCtrlResult + ", mIsAlphaId=" + this.mIsAlphaId + ", mAlphaLen=" + this.mAlphaLen + ", mAlphaData=" + this.mAlphaData + ", mLastCallType=" + this.mLastCallType + ", mTon=" + this.mTon + ", mNpi=" + this.mNpi + ", mModifyLen=" + this.mModifyLen + ", mModifyData=" + this.mModifyData + ")";
    }
}
