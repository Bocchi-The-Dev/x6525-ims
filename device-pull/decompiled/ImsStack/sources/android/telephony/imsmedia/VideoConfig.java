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

    VideoConfig(Builder builder) {
        super(1, builder);
        this.mVideoMode = builder.mVideoMode;
        this.mCodecType = builder.mCodecType;
        this.mFramerate = builder.mFramerate;
        this.mBitrate = builder.mBitrate;
        this.mMaxMtuBytes = builder.mMaxMtuBytes;
        this.mCodecProfile = builder.mCodecProfile;
        this.mCodecLevel = builder.mCodecLevel;
        this.mCodecSprop = builder.mCodecSprop;
        this.mIntraFrameIntervalSec = builder.mIntraFrameIntervalSec;
        this.mPacketizationMode = builder.mPacketizationMode;
        this.mCameraId = builder.mCameraId;
        this.mCameraZoom = builder.mCameraZoom;
        this.mResolutionWidth = builder.mResolutionWidth;
        this.mResolutionHeight = builder.mResolutionHeight;
        this.mPauseImagePath = builder.mPauseImagePath;
        this.mDeviceOrientationDegree = builder.mDeviceOrientationDegree;
        this.mCvoValue = builder.mCvoValue;
        this.mRtcpFbTypes = builder.mRtcpFbTypes;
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

    public final class Builder extends RtpConfig.AbstractBuilder {
        private int mBitrate;
        private int mCameraId;
        private int mCameraZoom;
        private int mCodecLevel;
        private int mCodecProfile;
        private String mCodecSprop = "";
        private int mCodecType;
        private int mCvoValue;
        private int mDeviceOrientationDegree;
        private int mFramerate;
        private int mIntraFrameIntervalSec;
        private int mMaxMtuBytes;
        private int mPacketizationMode;
        private String mPauseImagePath;
        private int mResolutionHeight;
        private int mResolutionWidth;
        private int mRtcpFbTypes;
        private int mVideoMode;

        /* JADX INFO: Access modifiers changed from: package-private */
        @Override // android.telephony.imsmedia.RtpConfig.AbstractBuilder
        public Builder self() {
            return this;
        }

        public Builder setCodecType(int i) {
            this.mCodecType = i;
            return this;
        }

        public Builder setFramerate(int i) {
            this.mFramerate = i;
            return this;
        }

        public Builder setBitrate(int i) {
            this.mBitrate = i;
            return this;
        }

        public Builder setCodecProfile(int i) {
            this.mCodecProfile = i;
            return this;
        }

        public Builder setCodecLevel(int i) {
            this.mCodecLevel = i;
            return this;
        }

        public Builder setCodecProfileLevelString(String str) {
            if (str != null && !str.isEmpty()) {
                this.mCodecProfile = parseProfile(str);
                this.mCodecLevel = parseLevel(str);
            }
            return this;
        }

        private int parseProfile(String str) {
            if (str == null || str.length() < 3) {
                return 0;
            }
            int iIntValue = Integer.valueOf(str.substring(0, 1), 16).intValue();
            int iIntValue2 = Integer.valueOf("" + str.charAt(2), 16).intValue();
            if (iIntValue == 66) {
                return (iIntValue2 & 4) != 0 ? 65536 : 1;
            }
            if (iIntValue == 77) {
                return (iIntValue2 & 8) != 0 ? 65536 : 2;
            }
            if (iIntValue != 88) {
                if (iIntValue != 100) {
                    return iIntValue;
                }
                return 8;
            }
            if ((iIntValue2 & 12) != 0) {
                return 65536;
            }
            return ((iIntValue2 & 8) == 0 || (iIntValue2 & 4) != 0) ? 3 : 2;
        }

        private int parseLevel(String str) {
            if (str.length() < 6) {
                return 12;
            }
            return Integer.valueOf(str.substring(4, 5), 16).intValue();
        }

        public Builder setResolutionWidth(int i) {
            this.mResolutionWidth = i;
            return this;
        }

        public Builder setResolutionHeight(int i) {
            this.mResolutionHeight = i;
            return this;
        }

        public VideoConfig build() {
            return new VideoConfig(this);
        }
    }
}
