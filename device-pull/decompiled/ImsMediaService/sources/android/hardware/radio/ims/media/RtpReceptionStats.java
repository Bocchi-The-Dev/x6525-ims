package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class RtpReceptionStats implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.RtpReceptionStats.1
        @Override // android.os.Parcelable.Creator
        public RtpReceptionStats createFromParcel(Parcel parcel) {
            RtpReceptionStats rtpReceptionStats = new RtpReceptionStats();
            rtpReceptionStats.readFromParcel(parcel);
            return rtpReceptionStats;
        }

        @Override // android.os.Parcelable.Creator
        public RtpReceptionStats[] newArray(int i) {
            return new RtpReceptionStats[i];
        }
    };
    public int rtpTimestamp = 0;
    public int rtcpSrTimestamp = 0;
    public long rtcpSrNtpTimestamp = 0;
    public int jitterBufferMs = 0;
    public int roundTripTimeMs = 0;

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
        parcel.writeInt(this.rtpTimestamp);
        parcel.writeInt(this.rtcpSrTimestamp);
        parcel.writeLong(this.rtcpSrNtpTimestamp);
        parcel.writeInt(this.jitterBufferMs);
        parcel.writeInt(this.roundTripTimeMs);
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
                this.rtpTimestamp = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.rtcpSrTimestamp = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.rtcpSrNtpTimestamp = parcel.readLong();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.jitterBufferMs = parcel.readInt();
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.roundTripTimeMs = parcel.readInt();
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
}
