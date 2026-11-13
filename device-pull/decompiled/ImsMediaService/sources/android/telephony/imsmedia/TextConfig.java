package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class TextConfig extends RtpConfig {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.TextConfig.1
        @Override // android.os.Parcelable.Creator
        public TextConfig createFromParcel(Parcel parcel) {
            parcel.readInt();
            return new TextConfig(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public TextConfig[] newArray(int i) {
            return new TextConfig[i];
        }
    };
    private final int mBitrate;
    private final int mCodecType;
    private final boolean mKeepRedundantLevel;
    private final byte mRedundantLevel;
    private final byte mRedundantPayload;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    TextConfig(Parcel parcel) {
        super(2, parcel);
        this.mCodecType = parcel.readInt();
        this.mBitrate = parcel.readInt();
        this.mRedundantPayload = parcel.readByte();
        this.mRedundantLevel = parcel.readByte();
        this.mKeepRedundantLevel = parcel.readBoolean();
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public String toString() {
        return super.toString() + " TextConfig: {mCodecType=" + this.mCodecType + ", mBitrate=" + this.mBitrate + ", mRedundantPayload =" + ((int) this.mRedundantPayload) + ", mRedundantLevel =" + ((int) this.mRedundantLevel) + ", mKeepRedundantLevel =" + this.mKeepRedundantLevel + " }";
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public int hashCode() {
        return Objects.hash(Integer.valueOf(super.hashCode()), Integer.valueOf(this.mCodecType), Integer.valueOf(this.mBitrate), Byte.valueOf(this.mRedundantPayload), Byte.valueOf(this.mRedundantLevel), Boolean.valueOf(this.mKeepRedundantLevel));
    }

    @Override // android.telephony.imsmedia.RtpConfig
    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof TextConfig) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            TextConfig textConfig = (TextConfig) obj;
            if (super.equals(textConfig) && this.mCodecType == textConfig.mCodecType && this.mBitrate == textConfig.mBitrate && this.mRedundantPayload == textConfig.mRedundantPayload && this.mRedundantLevel == textConfig.mRedundantLevel && this.mKeepRedundantLevel == textConfig.mKeepRedundantLevel) {
                return true;
            }
        }
        return false;
    }

    @Override // android.telephony.imsmedia.RtpConfig, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, 2);
        parcel.writeInt(this.mCodecType);
        parcel.writeInt(this.mBitrate);
        parcel.writeByte(this.mRedundantPayload);
        parcel.writeByte(this.mRedundantLevel);
        parcel.writeBoolean(this.mKeepRedundantLevel);
    }
}
