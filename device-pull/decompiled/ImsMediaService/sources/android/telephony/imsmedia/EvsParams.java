package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class EvsParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.EvsParams.1
        @Override // android.os.Parcelable.Creator
        public EvsParams createFromParcel(Parcel parcel) {
            return new EvsParams(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public EvsParams[] newArray(int i) {
            return new EvsParams[i];
        }
    };
    private final byte channelAwareMode;
    private final int evsBandwidth;
    private final int evsMode;
    private final byte mCodecModeRequest;
    private final boolean mUseHeaderFullOnly;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public EvsParams(Parcel parcel) {
        this.evsBandwidth = parcel.readInt();
        this.evsMode = parcel.readInt();
        this.channelAwareMode = parcel.readByte();
        this.mUseHeaderFullOnly = parcel.readBoolean();
        this.mCodecModeRequest = parcel.readByte();
    }

    private EvsParams(int i, int i2, byte b, boolean z, byte b2) {
        this.evsBandwidth = i;
        this.evsMode = i2;
        this.channelAwareMode = b;
        this.mUseHeaderFullOnly = z;
        this.mCodecModeRequest = b2;
    }

    public int getEvsBandwidth() {
        return this.evsBandwidth;
    }

    public int getEvsMode() {
        return this.evsMode;
    }

    public byte getChannelAwareMode() {
        return this.channelAwareMode;
    }

    public boolean getUseHeaderFullOnly() {
        return this.mUseHeaderFullOnly;
    }

    public byte getCodecModeRequest() {
        return this.mCodecModeRequest;
    }

    public String toString() {
        return "EvsParams: {evsBandwidth=" + this.evsBandwidth + ", evsMode=" + this.evsMode + ", channelAwareMode=" + ((int) this.channelAwareMode) + ", mUseHeaderFullOnly=" + this.mUseHeaderFullOnly + ", mCodecModeRequest=" + ((int) this.mCodecModeRequest) + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.evsBandwidth), Integer.valueOf(this.evsMode), Byte.valueOf(this.channelAwareMode), Boolean.valueOf(this.mUseHeaderFullOnly), Byte.valueOf(this.mCodecModeRequest));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof EvsParams) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            EvsParams evsParams = (EvsParams) obj;
            if (this.evsBandwidth == evsParams.evsBandwidth && this.evsMode == evsParams.evsMode && this.channelAwareMode == evsParams.channelAwareMode && this.mUseHeaderFullOnly == evsParams.mUseHeaderFullOnly && this.mCodecModeRequest == evsParams.mCodecModeRequest) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.evsBandwidth);
        parcel.writeInt(this.evsMode);
        parcel.writeByte(this.channelAwareMode);
        parcel.writeBoolean(this.mUseHeaderFullOnly);
        parcel.writeByte(this.mCodecModeRequest);
    }

    public final class Builder {
        private byte channelAwareMode;
        private int evsBandwidth;
        private int evsMode;
        private byte mCodecModeRequest;
        private boolean mUseHeaderFullOnly;

        public Builder setEvsbandwidth(int i) {
            this.evsBandwidth = i;
            return this;
        }

        public Builder setEvsMode(int i) {
            this.evsMode = i;
            return this;
        }

        public Builder setChannelAwareMode(byte b) {
            this.channelAwareMode = b;
            return this;
        }

        public Builder setHeaderFullOnly(boolean z) {
            this.mUseHeaderFullOnly = z;
            return this;
        }

        public Builder setCodecModeRequest(byte b) {
            this.mCodecModeRequest = b;
            return this;
        }

        public EvsParams build() {
            return new EvsParams(this.evsBandwidth, this.evsMode, this.channelAwareMode, this.mUseHeaderFullOnly, this.mCodecModeRequest);
        }
    }
}
