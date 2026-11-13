package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class MediaQualityStatus implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.MediaQualityStatus.1
        @Override // android.os.Parcelable.Creator
        public MediaQualityStatus createFromParcel(Parcel parcel) {
            MediaQualityStatus mediaQualityStatus = new MediaQualityStatus();
            mediaQualityStatus.readFromParcel(parcel);
            return mediaQualityStatus;
        }

        @Override // android.os.Parcelable.Creator
        public MediaQualityStatus[] newArray(int i) {
            return new MediaQualityStatus[i];
        }
    };
    public int rtpInactivityTimeMillis = 0;
    public int rtcpInactivityTimeMillis = 0;
    public int rtpPacketLossRate = 0;
    public int rtpJitterMillis = 0;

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
        parcel.writeInt(this.rtpInactivityTimeMillis);
        parcel.writeInt(this.rtcpInactivityTimeMillis);
        parcel.writeInt(this.rtpPacketLossRate);
        parcel.writeInt(this.rtpJitterMillis);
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
                this.rtpInactivityTimeMillis = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.rtcpInactivityTimeMillis = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.rtpPacketLossRate = parcel.readInt();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.rtpJitterMillis = parcel.readInt();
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
        stringJoiner.add("rtpInactivityTimeMillis: " + this.rtpInactivityTimeMillis);
        stringJoiner.add("rtcpInactivityTimeMillis: " + this.rtcpInactivityTimeMillis);
        stringJoiner.add("rtpPacketLossRate: " + this.rtpPacketLossRate);
        stringJoiner.add("rtpJitterMillis: " + this.rtpJitterMillis);
        return "MediaQualityStatus" + stringJoiner.toString();
    }
}
