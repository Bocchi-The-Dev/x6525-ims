package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class DtmfParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.DtmfParams.1
        @Override // android.os.Parcelable.Creator
        public DtmfParams createFromParcel(Parcel parcel) {
            DtmfParams dtmfParams = new DtmfParams();
            dtmfParams.readFromParcel(parcel);
            return dtmfParams;
        }

        @Override // android.os.Parcelable.Creator
        public DtmfParams[] newArray(int i) {
            return new DtmfParams[i];
        }
    };
    public byte rxPayloadTypeNumber = 0;
    public byte txPayloadTypeNumber = 0;
    public byte samplingRateKHz = 0;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeByte(this.rxPayloadTypeNumber);
        parcel.writeByte(this.txPayloadTypeNumber);
        parcel.writeByte(this.samplingRateKHz);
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
                this.rxPayloadTypeNumber = parcel.readByte();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.txPayloadTypeNumber = parcel.readByte();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.samplingRateKHz = parcel.readByte();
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
        stringJoiner.add("rxPayloadTypeNumber: " + ((int) this.rxPayloadTypeNumber));
        stringJoiner.add("txPayloadTypeNumber: " + ((int) this.txPayloadTypeNumber));
        stringJoiner.add("samplingRateKHz: " + ((int) this.samplingRateKHz));
        return "DtmfParams" + stringJoiner.toString();
    }
}
