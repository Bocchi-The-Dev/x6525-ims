package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class VideoConfig extends RtpConfig {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.VideoConfig.1
        @Override // android.os.Parcelable.Creator
        public VideoConfig createFromParcel(Parcel parcel) {
            parcel.readInt();
            return new VideoConfig(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public VideoConfig[] newArray(int i) {
            return new VideoConfig[i];
        }
    };
    private final int mBitrate;
    private final int mCameraId;
    private final int mCameraZoom;
    private final int mCodecLevel;
    private final int mCodecProfile;
    private final String mCodecSprop;
    private final int mCodecType;
    private final int mCvoValue;
    private final int mDeviceOrientationDegree;
    private final int mFramerate;
    private final int mIntraFrameIntervalSec;
    private final int mMaxMtuBytes;
    private final int mPacketizationMode;
    private final String mPauseImagePath;
    private final int mResolutionHeight;
    private final int mResolutionWidth;
    private final int mRtcpFbTypes;
    private final int mVideoMode;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    VideoConfig(Parcel parcel) {
        super(1, parcel);
        this.mVideoMode = parcel.readInt();
        this.mCodecType = parcel.readInt();
        this.mFramerate = parcel.readInt();
        this.mBitrate = parcel.readInt();
        this.mMaxMtuBytes = parcel.readInt();
        this.mCodecProfile = parcel.readInt();
        this.mCodecLevel = parcel.readInt();
        this.mIntraFrameIntervalSec = parcel.readInt();
        this.mPacketizationMode = parcel.readInt();
        this.mCameraId = parcel.readInt();
        this.mCameraZoom = parcel.readInt();
        this.mResolutionWidth = parcel.readInt();
        this.mResolutionHeight = parcel.readInt();
        this.mPauseImagePath = parcel.readString();
        this.mDeviceOrientationDegree = parcel.readInt();
        this.mCvoValue = parcel.readInt();
        this.mRtcpFbTypes = parcel.readInt();
        this.mCodecSprop = parcel.readString();
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public String toString() {
        return super.toString() + " VideoConfig: {mVideoMode=" + this.mVideoMode + ", mCodecType=" + this.mCodecType + ", mFramerate=" + this.mFramerate + ", mBitrate=" + this.mBitrate + ", mMaxMtuBytes=" + this.mMaxMtuBytes + ", mCodecProfile=" + this.mCodecProfile + ", mCodecLevel=" + this.mCodecLevel + ", mCodecSprop=" + this.mCodecSprop + ", mIntraFrameIntervalSec=" + this.mIntraFrameIntervalSec + ", mPacketizationMode=" + this.mPacketizationMode + ", mCameraId=" + this.mCameraId + ", mCameraZoom=" + this.mCameraZoom + ", mResolutionWidth=" + this.mResolutionWidth + ", mResolutionHeight=" + this.mResolutionHeight + ", mPauseImagePath=" + this.mPauseImagePath + ", mDeviceOrientationDegree=" + this.mDeviceOrientationDegree + ", mCvoValue=" + this.mCvoValue + ", rtcpFb=" + this.mRtcpFbTypes + " }";
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public int hashCode() {
        return Objects.hash(Integer.valueOf(super.hashCode()), Integer.valueOf(this.mVideoMode), Integer.valueOf(this.mCodecType), Integer.valueOf(this.mFramerate), Integer.valueOf(this.mBitrate), Integer.valueOf(this.mMaxMtuBytes), Integer.valueOf(this.mCodecProfile), Integer.valueOf(this.mCodecLevel), this.mCodecSprop, Integer.valueOf(this.mIntraFrameIntervalSec), Integer.valueOf(this.mPacketizationMode), Integer.valueOf(this.mCameraId), Integer.valueOf(this.mCameraZoom), Integer.valueOf(this.mResolutionWidth), Integer.valueOf(this.mResolutionHeight), this.mPauseImagePath, Integer.valueOf(this.mDeviceOrientationDegree), Integer.valueOf(this.mCvoValue), Integer.valueOf(this.mRtcpFbTypes));
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof VideoConfig) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            VideoConfig videoConfig = (VideoConfig) obj;
            if (super.equals(videoConfig) && this.mVideoMode == videoConfig.mVideoMode && this.mCodecType == videoConfig.mCodecType && this.mFramerate == videoConfig.mFramerate && this.mBitrate == videoConfig.mBitrate && this.mMaxMtuBytes == videoConfig.mMaxMtuBytes && this.mCodecProfile == videoConfig.mCodecProfile && this.mCodecLevel == videoConfig.mCodecLevel && this.mCodecSprop.equals(videoConfig.mCodecSprop) && this.mIntraFrameIntervalSec == videoConfig.mIntraFrameIntervalSec && this.mPacketizationMode == videoConfig.mPacketizationMode && this.mCameraId == videoConfig.mCameraId && this.mCameraZoom == videoConfig.mCameraZoom && this.mResolutionWidth == videoConfig.mResolutionWidth && this.mResolutionHeight == videoConfig.mResolutionHeight && Objects.equals(this.mPauseImagePath, videoConfig.mPauseImagePath) && this.mDeviceOrientationDegree == videoConfig.mDeviceOrientationDegree && this.mCvoValue == videoConfig.mCvoValue && this.mRtcpFbTypes == videoConfig.mRtcpFbTypes) {
                return true;
            }
        }
        return false;
    }

    @Override // android.telephony.imsmedia.RtpConfig, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, 1);
        parcel.writeInt(this.mVideoMode);
        parcel.writeInt(this.mCodecType);
        parcel.writeInt(this.mFramerate);
        parcel.writeInt(this.mBitrate);
        parcel.writeInt(this.mMaxMtuBytes);
        parcel.writeInt(this.mCodecProfile);
        parcel.writeInt(this.mCodecLevel);
        parcel.writeInt(this.mIntraFrameIntervalSec);
        parcel.writeInt(this.mPacketizationMode);
        parcel.writeInt(this.mCameraId);
        parcel.writeInt(this.mCameraZoom);
        parcel.writeInt(this.mResolutionWidth);
        parcel.writeInt(this.mResolutionHeight);
        parcel.writeString(this.mPauseImagePath);
        parcel.writeInt(this.mDeviceOrientationDegree);
        parcel.writeInt(this.mCvoValue);
        parcel.writeInt(this.mRtcpFbTypes);
        parcel.writeString(this.mCodecSprop);
    }
}
