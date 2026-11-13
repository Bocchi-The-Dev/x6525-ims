package android.telephony.imsmedia;

import android.net.InetAddresses;
import android.os.Parcel;
import android.os.Parcelable;
import java.net.InetSocketAddress;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public abstract class RtpConfig implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.RtpConfig.1
        @Override // android.os.Parcelable.Creator
        public RtpConfig createFromParcel(Parcel parcel) {
            int i = parcel.readInt();
            if (i == 0) {
                return new AudioConfig(parcel);
            }
            if (i == 1) {
                return new VideoConfig(parcel);
            }
            if (i == 2) {
                return new TextConfig(parcel);
            }
            throw new IllegalArgumentException("Bad Type Parcel");
        }

        @Override // android.os.Parcelable.Creator
        public RtpConfig[] newArray(int i) {
            return new RtpConfig[i];
        }
    };
    private int mAccessNetwork;
    private AnbrMode mAnbrMode;
    private int mDirection;
    private byte mDscp;
    private InetSocketAddress mRemoteRtpAddress;
    private RtcpConfig mRtcpConfig;
    private RtpContextParams mRtpContextParams;
    private byte mRxPayloadTypeNumber;
    private byte mSamplingRateKHz;
    private byte mTxPayloadTypeNumber;
    private final int mType;

    RtpConfig(int i, Parcel parcel) {
        this.mType = i;
        this.mDirection = parcel.readInt();
        this.mAccessNetwork = parcel.readInt();
        this.mRemoteRtpAddress = readSocketAddress(parcel);
        this.mRtcpConfig = (RtcpConfig) parcel.readParcelable(RtcpConfig.class.getClassLoader(), RtcpConfig.class);
        this.mDscp = parcel.readByte();
        this.mRxPayloadTypeNumber = parcel.readByte();
        this.mTxPayloadTypeNumber = parcel.readByte();
        this.mSamplingRateKHz = parcel.readByte();
        this.mRtpContextParams = (RtpContextParams) parcel.readParcelable(RtpContextParams.class.getClassLoader(), RtpContextParams.class);
        this.mAnbrMode = (AnbrMode) parcel.readParcelable(AnbrMode.class.getClassLoader(), AnbrMode.class);
    }

    RtpConfig(int i, AbstractBuilder abstractBuilder) {
        this.mType = i;
        this.mDirection = abstractBuilder.mDirection;
        this.mAccessNetwork = abstractBuilder.mAccessNetwork;
        this.mRemoteRtpAddress = abstractBuilder.mRemoteRtpAddress;
        this.mRtcpConfig = abstractBuilder.mRtcpConfig;
        this.mDscp = abstractBuilder.mDscp;
        this.mRxPayloadTypeNumber = abstractBuilder.mRxPayloadTypeNumber;
        this.mTxPayloadTypeNumber = abstractBuilder.mTxPayloadTypeNumber;
        this.mSamplingRateKHz = abstractBuilder.mSamplingRateKHz;
        this.mRtpContextParams = abstractBuilder.mRtpContextParams;
        this.mAnbrMode = abstractBuilder.mAnbrMode;
    }

    private InetSocketAddress readSocketAddress(Parcel parcel) {
        String string = parcel.readString();
        int i = parcel.readInt();
        if (string == null || i == -1) {
            return null;
        }
        return new InetSocketAddress(InetAddresses.parseNumericAddress(string), i);
    }

    public int getMediaDirection() {
        return this.mDirection;
    }

    public int getAccessNetwork() {
        return this.mAccessNetwork;
    }

    public InetSocketAddress getRemoteRtpAddress() {
        return this.mRemoteRtpAddress;
    }

    public RtcpConfig getRtcpConfig() {
        return this.mRtcpConfig;
    }

    public byte getDscp() {
        return this.mDscp;
    }

    public void setDscp(byte b) {
        this.mDscp = b;
    }

    public byte getRxPayloadTypeNumber() {
        return this.mRxPayloadTypeNumber;
    }

    public void setRxPayloadTypeNumber(byte b) {
        this.mRxPayloadTypeNumber = b;
    }

    public byte getTxPayloadTypeNumber() {
        return this.mTxPayloadTypeNumber;
    }

    public void setTxPayloadTypeNumber(byte b) {
        this.mTxPayloadTypeNumber = b;
    }

    public byte getSamplingRateKHz() {
        return this.mSamplingRateKHz;
    }

    public void setSamplingRateKHz(byte b) {
        this.mSamplingRateKHz = b;
    }

    public AnbrMode getAnbrMode() {
        return this.mAnbrMode;
    }

    public String toString() {
        return "RtpConfig: {mDirection=" + this.mDirection + ", mAccessNetwork=" + this.mAccessNetwork + ", mRemoteRtpAddress=" + this.mRemoteRtpAddress + ", mRtcpConfig=" + this.mRtcpConfig + ", mDscp=" + ((int) this.mDscp) + ", mRxPayloadTypeNumber=" + ((int) this.mRxPayloadTypeNumber) + ", mTxPayloadTypeNumber=" + ((int) this.mTxPayloadTypeNumber) + ", mSamplingRateKHz=" + ((int) this.mSamplingRateKHz) + ", mRtpContextParams=" + this.mRtpContextParams + ", mAnbrMode=" + this.mAnbrMode + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mDirection), Integer.valueOf(this.mAccessNetwork), this.mRemoteRtpAddress, this.mRtcpConfig, Byte.valueOf(this.mDscp), Byte.valueOf(this.mRxPayloadTypeNumber), Byte.valueOf(this.mTxPayloadTypeNumber), Byte.valueOf(this.mSamplingRateKHz), this.mRtpContextParams, this.mAnbrMode);
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof RtpConfig) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            RtpConfig rtpConfig = (RtpConfig) obj;
            if (this.mDirection == rtpConfig.mDirection && this.mAccessNetwork == rtpConfig.mAccessNetwork && Objects.equals(this.mRemoteRtpAddress, rtpConfig.mRemoteRtpAddress) && Objects.equals(this.mRtcpConfig, rtpConfig.mRtcpConfig) && this.mDscp == rtpConfig.mDscp && this.mRxPayloadTypeNumber == rtpConfig.mRxPayloadTypeNumber && this.mTxPayloadTypeNumber == rtpConfig.mTxPayloadTypeNumber && this.mSamplingRateKHz == rtpConfig.mSamplingRateKHz && Objects.equals(this.mRtpContextParams, rtpConfig.mRtpContextParams) && Objects.equals(this.mAnbrMode, rtpConfig.mAnbrMode)) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(i);
        parcel.writeInt(this.mDirection);
        parcel.writeInt(this.mAccessNetwork);
        InetSocketAddress inetSocketAddress = this.mRemoteRtpAddress;
        if (inetSocketAddress == null) {
            parcel.writeString(null);
            parcel.writeInt(-1);
        } else {
            parcel.writeString(inetSocketAddress.getAddress().getHostAddress());
            parcel.writeInt(this.mRemoteRtpAddress.getPort());
        }
        parcel.writeParcelable(this.mRtcpConfig, 0);
        parcel.writeByte(this.mDscp);
        parcel.writeByte(this.mRxPayloadTypeNumber);
        parcel.writeByte(this.mTxPayloadTypeNumber);
        parcel.writeByte(this.mSamplingRateKHz);
        parcel.writeParcelable(this.mRtpContextParams, 0);
        parcel.writeParcelable(this.mAnbrMode, 0);
    }

    public abstract class AbstractBuilder {
        private int mAccessNetwork;
        private AnbrMode mAnbrMode;
        private int mDirection;
        private byte mDscp;
        private InetSocketAddress mRemoteRtpAddress;
        private RtcpConfig mRtcpConfig;
        private RtpContextParams mRtpContextParams;
        private byte mRxPayloadTypeNumber;
        private byte mSamplingRateKHz;
        private byte mTxPayloadTypeNumber;

        abstract AbstractBuilder self();

        AbstractBuilder() {
        }

        public AbstractBuilder setMediaDirection(int i) {
            this.mDirection = i;
            return self();
        }

        public AbstractBuilder setAccessNetwork(int i) {
            this.mAccessNetwork = i;
            return self();
        }

        public AbstractBuilder setRemoteRtpAddress(InetSocketAddress inetSocketAddress) {
            this.mRemoteRtpAddress = inetSocketAddress;
            return self();
        }

        public AbstractBuilder setRtcpConfig(RtcpConfig rtcpConfig) {
            this.mRtcpConfig = rtcpConfig;
            return self();
        }

        public AbstractBuilder setAnbrMode(AnbrMode anbrMode) {
            this.mAnbrMode = anbrMode;
            return self();
        }
    }
}
