package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Arrays;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class MediaQualityThreshold implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.MediaQualityThreshold.1
        @Override // android.os.Parcelable.Creator
        public MediaQualityThreshold createFromParcel(Parcel parcel) {
            MediaQualityThreshold mediaQualityThreshold = new MediaQualityThreshold();
            mediaQualityThreshold.readFromParcel(parcel);
            return mediaQualityThreshold;
        }

        @Override // android.os.Parcelable.Creator
        public MediaQualityThreshold[] newArray(int i) {
            return new MediaQualityThreshold[i];
        }
    };
    public int[] rtpInactivityTimerMillis;
    public int[] rtpJitterMillis;
    public int[] rtpPacketLossRate;
    public int rtcpInactivityTimerMillis = 0;
    public int rtpPacketLossDurationMillis = 0;
    public int rtpHysteresisTimeInMillis = 0;
    public boolean notifyCurrentStatus = false;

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
        parcel.writeIntArray(this.rtpInactivityTimerMillis);
        parcel.writeInt(this.rtcpInactivityTimerMillis);
        parcel.writeInt(this.rtpPacketLossDurationMillis);
        parcel.writeInt(this.rtpHysteresisTimeInMillis);
        parcel.writeIntArray(this.rtpPacketLossRate);
        parcel.writeIntArray(this.rtpJitterMillis);
        parcel.writeBoolean(this.notifyCurrentStatus);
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
                this.rtpInactivityTimerMillis = parcel.createIntArray();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.rtcpInactivityTimerMillis = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.rtpPacketLossDurationMillis = parcel.readInt();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.rtpHysteresisTimeInMillis = parcel.readInt();
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.rtpPacketLossRate = parcel.createIntArray();
                                if (parcel.dataPosition() - iDataPosition < i) {
                                    this.rtpJitterMillis = parcel.createIntArray();
                                    if (parcel.dataPosition() - iDataPosition < i) {
                                        this.notifyCurrentStatus = parcel.readBoolean();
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
        stringJoiner.add("rtpInactivityTimerMillis: " + Arrays.toString(this.rtpInactivityTimerMillis));
        stringJoiner.add("rtcpInactivityTimerMillis: " + this.rtcpInactivityTimerMillis);
        stringJoiner.add("rtpPacketLossDurationMillis: " + this.rtpPacketLossDurationMillis);
        stringJoiner.add("rtpHysteresisTimeInMillis: " + this.rtpHysteresisTimeInMillis);
        stringJoiner.add("rtpPacketLossRate: " + Arrays.toString(this.rtpPacketLossRate));
        stringJoiner.add("rtpJitterMillis: " + Arrays.toString(this.rtpJitterMillis));
        stringJoiner.add("notifyCurrentStatus: " + this.notifyCurrentStatus);
        return "MediaQualityThreshold" + stringJoiner.toString();
    }
}
