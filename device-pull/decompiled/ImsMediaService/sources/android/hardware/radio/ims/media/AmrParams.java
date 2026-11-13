package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class AmrParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.AmrParams.1
        @Override // android.os.Parcelable.Creator
        public AmrParams createFromParcel(Parcel parcel) {
            AmrParams amrParams = new AmrParams();
            amrParams.readFromParcel(parcel);
            return amrParams;
        }

        @Override // android.os.Parcelable.Creator
        public AmrParams[] newArray(int i) {
            return new AmrParams[i];
        }
    };
    public int amrMode;
    public boolean octetAligned = false;
    public int maxRedundancyMillis = 0;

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
        parcel.writeInt(this.amrMode);
        parcel.writeBoolean(this.octetAligned);
        parcel.writeInt(this.maxRedundancyMillis);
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
                this.amrMode = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.octetAligned = parcel.readBoolean();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.maxRedundancyMillis = parcel.readInt();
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
        stringJoiner.add("amrMode: " + AmrMode$$.toString(this.amrMode));
        stringJoiner.add("octetAligned: " + this.octetAligned);
        stringJoiner.add("maxRedundancyMillis: " + this.maxRedundancyMillis);
        return "AmrParams" + stringJoiner.toString();
    }
}
