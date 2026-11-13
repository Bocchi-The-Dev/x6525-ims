package android.hardware.radio.ims.media;

import android.hardware.radio.AccessNetwork$$;
import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class RtpConfig implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.RtpConfig.1
        @Override // android.os.Parcelable.Creator
        public RtpConfig createFromParcel(Parcel parcel) {
            RtpConfig rtpConfig = new RtpConfig();
            rtpConfig.readFromParcel(parcel);
            return rtpConfig;
        }

        @Override // android.os.Parcelable.Creator
        public RtpConfig[] newArray(int i) {
            return new RtpConfig[i];
        }
    };
    public int accessNetwork;
    public AnbrMode anbrModeParams;
    public int direction = 0;
    public RtpAddress remoteAddress;
    public RtcpConfig rtcpConfig;
    public RtpSessionParams sessionParams;

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        int iDataPosition = parcel.dataPosition();
        parcel.writeInt(0);
        parcel.writeInt(this.direction);
        parcel.writeInt(this.accessNetwork);
        parcel.writeTypedObject(this.remoteAddress, i);
        parcel.writeTypedObject(this.sessionParams, i);
        parcel.writeTypedObject(this.rtcpConfig, i);
        parcel.writeTypedObject(this.anbrModeParams, i);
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
                this.direction = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.accessNetwork = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.remoteAddress = (RtpAddress) parcel.readTypedObject(RtpAddress.CREATOR);
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.sessionParams = (RtpSessionParams) parcel.readTypedObject(RtpSessionParams.CREATOR);
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.rtcpConfig = (RtcpConfig) parcel.readTypedObject(RtcpConfig.CREATOR);
                                if (parcel.dataPosition() - iDataPosition < i) {
                                    this.anbrModeParams = (AnbrMode) parcel.readTypedObject(AnbrMode.CREATOR);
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
        stringJoiner.add("direction: " + this.direction);
        stringJoiner.add("accessNetwork: " + AccessNetwork$$.toString(this.accessNetwork));
        stringJoiner.add("remoteAddress: " + Objects.toString(this.remoteAddress));
        stringJoiner.add("sessionParams: " + Objects.toString(this.sessionParams));
        stringJoiner.add("rtcpConfig: " + Objects.toString(this.rtcpConfig));
        stringJoiner.add("anbrModeParams: " + Objects.toString(this.anbrModeParams));
        return "RtpConfig" + stringJoiner.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return describeContents(this.anbrModeParams) | describeContents(this.remoteAddress) | describeContents(this.sessionParams) | describeContents(this.rtcpConfig);
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }
}
