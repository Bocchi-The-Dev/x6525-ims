package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class RtpSessionParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.RtpSessionParams.1
        @Override // android.os.Parcelable.Creator
        public RtpSessionParams createFromParcel(Parcel parcel) {
            RtpSessionParams rtpSessionParams = new RtpSessionParams();
            rtpSessionParams.readFromParcel(parcel);
            return rtpSessionParams;
        }

        @Override // android.os.Parcelable.Creator
        public RtpSessionParams[] newArray(int i) {
            return new RtpSessionParams[i];
        }
    };
    public CodecParams codecParams;
    public DtmfParams dtmfParams;
    public byte pTimeMillis = 0;
    public int maxPtimeMillis = 0;
    public byte dscp = 0;

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeByte(this.pTimeMillis);
        parcel.writeInt(this.maxPtimeMillis);
        parcel.writeByte(this.dscp);
        parcel.writeTypedObject(this.dtmfParams, i);
        parcel.writeTypedObject(this.codecParams, i);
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
                this.pTimeMillis = parcel.readByte();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.maxPtimeMillis = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.dscp = parcel.readByte();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.dtmfParams = (DtmfParams) parcel.readTypedObject(DtmfParams.CREATOR);
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.codecParams = (CodecParams) parcel.readTypedObject(CodecParams.CREATOR);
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

    public String toString() {
        StringJoiner stringJoiner = new StringJoiner(", ", "{", "}");
        stringJoiner.add("pTimeMillis: " + ((int) this.pTimeMillis));
        stringJoiner.add("maxPtimeMillis: " + this.maxPtimeMillis);
        stringJoiner.add("dscp: " + ((int) this.dscp));
        stringJoiner.add("dtmfParams: " + Objects.toString(this.dtmfParams));
        stringJoiner.add("codecParams: " + Objects.toString(this.codecParams));
        return "RtpSessionParams" + stringJoiner.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return describeContents(this.codecParams) | describeContents(this.dtmfParams);
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }
}
