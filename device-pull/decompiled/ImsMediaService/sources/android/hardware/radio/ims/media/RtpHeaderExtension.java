package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Arrays;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class RtpHeaderExtension implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.RtpHeaderExtension.1
        @Override // android.os.Parcelable.Creator
        public RtpHeaderExtension createFromParcel(Parcel parcel) {
            RtpHeaderExtension rtpHeaderExtension = new RtpHeaderExtension();
            rtpHeaderExtension.readFromParcel(parcel);
            return rtpHeaderExtension;
        }

        @Override // android.os.Parcelable.Creator
        public RtpHeaderExtension[] newArray(int i) {
            return new RtpHeaderExtension[i];
        }
    };
    public byte[] data;
    public int localId = 0;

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
        parcel.writeInt(this.localId);
        parcel.writeByteArray(this.data);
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
                this.localId = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.data = parcel.createByteArray();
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
        stringJoiner.add("localId: " + this.localId);
        stringJoiner.add("data: " + Arrays.toString(this.data));
        return "RtpHeaderExtension" + stringJoiner.toString();
    }
}
