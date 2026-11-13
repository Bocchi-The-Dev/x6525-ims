package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class AnbrMode implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.AnbrMode.1
        @Override // android.os.Parcelable.Creator
        public AnbrMode createFromParcel(Parcel parcel) {
            AnbrMode anbrMode = new AnbrMode();
            anbrMode.readFromParcel(parcel);
            return anbrMode;
        }

        @Override // android.os.Parcelable.Creator
        public AnbrMode[] newArray(int i) {
            return new AnbrMode[i];
        }
    };
    public CodecMode anbrDownlinkMode;
    public CodecMode anbrUplinkMode;

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeTypedObject(this.anbrUplinkMode, i);
        parcel.writeTypedObject(this.anbrDownlinkMode, i);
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
                Parcelable.Creator creator = CodecMode.CREATOR;
                this.anbrUplinkMode = (CodecMode) parcel.readTypedObject(creator);
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.anbrDownlinkMode = (CodecMode) parcel.readTypedObject(creator);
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
        stringJoiner.add("anbrUplinkMode: " + Objects.toString(this.anbrUplinkMode));
        stringJoiner.add("anbrDownlinkMode: " + Objects.toString(this.anbrDownlinkMode));
        return "AnbrMode" + stringJoiner.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return describeContents(this.anbrDownlinkMode) | describeContents(this.anbrUplinkMode);
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }
}
