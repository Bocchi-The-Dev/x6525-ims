package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class CodecParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.CodecParams.1
        @Override // android.os.Parcelable.Creator
        public CodecParams createFromParcel(Parcel parcel) {
            CodecParams codecParams = new CodecParams();
            codecParams.readFromParcel(parcel);
            return codecParams;
        }

        @Override // android.os.Parcelable.Creator
        public CodecParams[] newArray(int i) {
            return new CodecParams[i];
        }
    };
    public CodecSpecificParams codecSpecificParams;
    public int codecType;
    public byte rxPayloadTypeNumber = 0;
    public byte txPayloadTypeNumber = 0;
    public byte samplingRateKHz = 0;
    public boolean dtxEnabled = false;

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeInt(this.codecType);
        parcel.writeByte(this.rxPayloadTypeNumber);
        parcel.writeByte(this.txPayloadTypeNumber);
        parcel.writeByte(this.samplingRateKHz);
        parcel.writeBoolean(this.dtxEnabled);
        parcel.writeTypedObject(this.codecSpecificParams, i);
        int iDataPosition2 = parcel.dataPosition();
        parcel.setDataPosition(iDataPosition);
        parcel.writeInt(iDataPosition2 - iDataPosition);
        parcel.setDataPosition(iDataPosition2);
    }

    public final void readFromParcel(Parcel parcel) {
        int iDataPosition = parcel.dataPosition();
        int i = parcel.readInt();
        try {
            if (i < 4) {
                throw new BadParcelableException("Parcelable too small");
            }
            if (parcel.dataPosition() - iDataPosition < i) {
                this.codecType = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.rxPayloadTypeNumber = parcel.readByte();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.txPayloadTypeNumber = parcel.readByte();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.samplingRateKHz = parcel.readByte();
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.dtxEnabled = parcel.readBoolean();
                                if (parcel.dataPosition() - iDataPosition < i) {
                                    this.codecSpecificParams = (CodecSpecificParams) parcel.readTypedObject(CodecSpecificParams.CREATOR);
                                    if (iDataPosition > Integer.MAX_VALUE - i) {
                                        AnbrMode$$ExternalSyntheticBUOutline0.m();
                                        return;
                                    }
                                } else if (iDataPosition > Integer.MAX_VALUE - i) {
                                    AnbrMode$$ExternalSyntheticBUOutline0.m();
                                    return;
                                }
                            } else if (iDataPosition > Integer.MAX_VALUE - i) {
                                AnbrMode$$ExternalSyntheticBUOutline0.m();
                                return;
                            }
                        } else if (iDataPosition > Integer.MAX_VALUE - i) {
                            AnbrMode$$ExternalSyntheticBUOutline0.m();
                            return;
                        }
                    } else if (iDataPosition > Integer.MAX_VALUE - i) {
                        AnbrMode$$ExternalSyntheticBUOutline0.m();
                        return;
                    }
                } else if (iDataPosition > Integer.MAX_VALUE - i) {
                    AnbrMode$$ExternalSyntheticBUOutline0.m();
                    return;
                }
            } else if (iDataPosition > Integer.MAX_VALUE - i) {
                AnbrMode$$ExternalSyntheticBUOutline0.m();
                return;
            }
            parcel.setDataPosition(iDataPosition + i);
        } catch (Throwable th) {
            if (iDataPosition > Integer.MAX_VALUE - i) {
                AnbrMode$$ExternalSyntheticBUOutline0.m();
            } else {
                parcel.setDataPosition(iDataPosition + i);
                throw th;
            }
        }
    }

    public String toString() {
        StringJoiner stringJoiner = new StringJoiner(", ", "{", "}");
        stringJoiner.add("codecType: " + CodecType$$.toString(this.codecType));
        stringJoiner.add("rxPayloadTypeNumber: " + ((int) this.rxPayloadTypeNumber));
        stringJoiner.add("txPayloadTypeNumber: " + ((int) this.txPayloadTypeNumber));
        stringJoiner.add("samplingRateKHz: " + ((int) this.samplingRateKHz));
        stringJoiner.add("dtxEnabled: " + this.dtxEnabled);
        stringJoiner.add("codecSpecificParams: " + Objects.toString(this.codecSpecificParams));
        return "CodecParams" + stringJoiner.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return describeContents(this.codecSpecificParams);
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }
}
