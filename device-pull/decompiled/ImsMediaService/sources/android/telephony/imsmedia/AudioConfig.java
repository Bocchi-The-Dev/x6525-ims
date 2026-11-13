package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class AudioConfig extends RtpConfig {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.AudioConfig.1
        @Override // android.os.Parcelable.Creator
        public AudioConfig createFromParcel(Parcel parcel) {
            parcel.readInt();
            return new AudioConfig(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public AudioConfig[] newArray(int i) {
            return new AudioConfig[i];
        }
    };
    private AmrParams amrParams;
    private int codecType;
    private byte dtmfSamplingRateKHz;
    private boolean dtxEnabled;
    private EvsParams evsParams;
    private byte mDtmfRxPayloadTypeNumber;
    private byte mDtmfTxPayloadTypeNumber;
    private int maxPtimeMillis;
    private byte pTimeMillis;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    AudioConfig(Parcel parcel) {
        super(0, parcel);
        this.pTimeMillis = parcel.readByte();
        this.maxPtimeMillis = parcel.readInt();
        this.dtxEnabled = parcel.readBoolean();
        this.codecType = parcel.readInt();
        this.mDtmfTxPayloadTypeNumber = parcel.readByte();
        this.mDtmfRxPayloadTypeNumber = parcel.readByte();
        this.dtmfSamplingRateKHz = parcel.readByte();
        this.amrParams = (AmrParams) parcel.readParcelable(AmrParams.class.getClassLoader(), AmrParams.class);
        this.evsParams = (EvsParams) parcel.readParcelable(EvsParams.class.getClassLoader(), EvsParams.class);
    }

    AudioConfig(Builder builder) {
        super(0, builder);
        this.pTimeMillis = builder.pTimeMillis;
        this.maxPtimeMillis = builder.maxPtimeMillis;
        this.dtxEnabled = builder.dtxEnabled;
        this.codecType = builder.codecType;
        this.mDtmfTxPayloadTypeNumber = builder.mDtmfTxPayloadTypeNumber;
        this.mDtmfRxPayloadTypeNumber = builder.mDtmfRxPayloadTypeNumber;
        this.dtmfSamplingRateKHz = builder.dtmfSamplingRateKHz;
        this.amrParams = builder.amrParams;
        this.evsParams = builder.evsParams;
    }

    public byte getPtimeMillis() {
        return this.pTimeMillis;
    }

    public void setPtimeMillis(byte b) {
        this.pTimeMillis = b;
    }

    public int getMaxPtimeMillis() {
        return this.maxPtimeMillis;
    }

    public void setMaxPtimeMillis(int i) {
        this.maxPtimeMillis = i;
    }

    public boolean getDtxEnabled() {
        return this.dtxEnabled;
    }

    public void setDtxEnabled(boolean z) {
        this.dtxEnabled = z;
    }

    public int getCodecType() {
        return this.codecType;
    }

    public void setCodecType(int i) {
        this.codecType = i;
    }

    public byte getTxDtmfPayloadTypeNumber() {
        return this.mDtmfTxPayloadTypeNumber;
    }

    public byte getRxDtmfPayloadTypeNumber() {
        return this.mDtmfRxPayloadTypeNumber;
    }

    public void setTxDtmfPayloadTypeNumber(byte b) {
        this.mDtmfTxPayloadTypeNumber = b;
    }

    public void setRxDtmfPayloadTypeNumber(byte b) {
        this.mDtmfRxPayloadTypeNumber = b;
    }

    public byte getDtmfSamplingRateKHz() {
        return this.dtmfSamplingRateKHz;
    }

    public void setDtmfSamplingRateKHz(byte b) {
        this.dtmfSamplingRateKHz = b;
    }

    public AmrParams getAmrParams() {
        return this.amrParams;
    }

    public EvsParams getEvsParams() {
        return this.evsParams;
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public String toString() {
        return super.toString() + " AudioConfig: {pTimeMillis=" + ((int) this.pTimeMillis) + ", maxPtimeMillis=" + this.maxPtimeMillis + ", dtxEnabled=" + this.dtxEnabled + ", codecType=" + this.codecType + ", mDtmfTxPayloadTypeNumber=" + ((int) this.mDtmfTxPayloadTypeNumber) + ", mDtmfRxPayloadTypeNumber=" + ((int) this.mDtmfRxPayloadTypeNumber) + ", dtmfSamplingRateKHz=" + ((int) this.dtmfSamplingRateKHz) + ", amrParams=" + this.amrParams + ", evsParams=" + this.evsParams + " }";
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public int hashCode() {
        return Objects.hash(Integer.valueOf(super.hashCode()), Byte.valueOf(this.pTimeMillis), Integer.valueOf(this.maxPtimeMillis), Boolean.valueOf(this.dtxEnabled), Integer.valueOf(this.codecType), Byte.valueOf(this.mDtmfTxPayloadTypeNumber), Byte.valueOf(this.mDtmfRxPayloadTypeNumber), Byte.valueOf(this.dtmfSamplingRateKHz), this.amrParams, this.evsParams);
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof AudioConfig) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            AudioConfig audioConfig = (AudioConfig) obj;
            if (super.equals(audioConfig) && this.pTimeMillis == audioConfig.pTimeMillis && this.maxPtimeMillis == audioConfig.maxPtimeMillis && this.dtxEnabled == audioConfig.dtxEnabled && this.codecType == audioConfig.codecType && this.mDtmfTxPayloadTypeNumber == audioConfig.mDtmfTxPayloadTypeNumber && this.mDtmfRxPayloadTypeNumber == audioConfig.mDtmfRxPayloadTypeNumber && this.dtmfSamplingRateKHz == audioConfig.dtmfSamplingRateKHz && Objects.equals(this.amrParams, audioConfig.amrParams) && Objects.equals(this.evsParams, audioConfig.evsParams)) {
                return true;
            }
        }
        return false;
    }

    @Override // android.telephony.imsmedia.RtpConfig, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, 0);
        parcel.writeByte(this.pTimeMillis);
        parcel.writeInt(this.maxPtimeMillis);
        parcel.writeBoolean(this.dtxEnabled);
        parcel.writeInt(this.codecType);
        parcel.writeByte(this.mDtmfTxPayloadTypeNumber);
        parcel.writeByte(this.mDtmfRxPayloadTypeNumber);
        parcel.writeByte(this.dtmfSamplingRateKHz);
        parcel.writeParcelable(this.amrParams, 0);
        parcel.writeParcelable(this.evsParams, 0);
    }

    public final class Builder extends RtpConfig.AbstractBuilder {
        private AmrParams amrParams;
        private int codecType;
        private byte dtmfSamplingRateKHz;
        private boolean dtxEnabled;
        private EvsParams evsParams;
        private byte mDtmfRxPayloadTypeNumber;
        private byte mDtmfTxPayloadTypeNumber;
        private int maxPtimeMillis;
        private byte pTimeMillis;

        /* JADX INFO: Access modifiers changed from: package-private */
        @Override // android.telephony.imsmedia.RtpConfig.AbstractBuilder
        public Builder self() {
            return this;
        }

        public Builder setAmrParams(AmrParams amrParams) {
            this.amrParams = amrParams;
            return this;
        }

        public Builder setEvsParams(EvsParams evsParams) {
            this.evsParams = evsParams;
            return this;
        }

        public AudioConfig build() {
            return new AudioConfig(this);
        }
    }
}
