package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class RtcpConfig implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.RtcpConfig.1
        @Override // android.os.Parcelable.Creator
        public RtcpConfig createFromParcel(Parcel parcel) {
            RtcpConfig rtcpConfig = new RtcpConfig();
            rtcpConfig.readFromParcel(parcel);
            return rtcpConfig;
        }

        @Override // android.os.Parcelable.Creator
        public RtcpConfig[] newArray(int i) {
            return new RtcpConfig[i];
        }
    };
    public String canonicalName;
    public int transmitPort = 0;
    public int transmitIntervalSec = 0;
    public int rtcpXrBlocks = 0;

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
        parcel.writeString(this.canonicalName);
        parcel.writeInt(this.transmitPort);
        parcel.writeInt(this.transmitIntervalSec);
        parcel.writeInt(this.rtcpXrBlocks);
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
                this.canonicalName = parcel.readString();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.transmitPort = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.transmitIntervalSec = parcel.readInt();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.rtcpXrBlocks = parcel.readInt();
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
        stringJoiner.add("canonicalName: " + Objects.toString(this.canonicalName));
        stringJoiner.add("transmitPort: " + this.transmitPort);
        stringJoiner.add("transmitIntervalSec: " + this.transmitIntervalSec);
        stringJoiner.add("rtcpXrBlocks: " + this.rtcpXrBlocks);
        return "RtcpConfig" + stringJoiner.toString();
    }
}
