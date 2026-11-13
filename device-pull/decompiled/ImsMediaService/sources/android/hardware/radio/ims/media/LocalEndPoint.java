package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class LocalEndPoint implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.LocalEndPoint.1
        @Override // android.os.Parcelable.Creator
        public LocalEndPoint createFromParcel(Parcel parcel) {
            LocalEndPoint localEndPoint = new LocalEndPoint();
            localEndPoint.readFromParcel(parcel);
            return localEndPoint;
        }

        @Override // android.os.Parcelable.Creator
        public LocalEndPoint[] newArray(int i) {
            return new LocalEndPoint[i];
        }
    };
    public int modemId = 0;
    public ParcelFileDescriptor rtcpFd;
    public ParcelFileDescriptor rtpFd;

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeTypedObject(this.rtpFd, i);
        parcel.writeTypedObject(this.rtcpFd, i);
        parcel.writeInt(this.modemId);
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
                Parcelable.Creator creator = ParcelFileDescriptor.CREATOR;
                this.rtpFd = (ParcelFileDescriptor) parcel.readTypedObject(creator);
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.rtcpFd = (ParcelFileDescriptor) parcel.readTypedObject(creator);
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.modemId = parcel.readInt();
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
        stringJoiner.add("rtpFd: " + Objects.toString(this.rtpFd));
        stringJoiner.add("rtcpFd: " + Objects.toString(this.rtcpFd));
        stringJoiner.add("modemId: " + this.modemId);
        return "LocalEndPoint" + stringJoiner.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return describeContents(this.rtcpFd) | describeContents(this.rtpFd);
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }
}
