package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class EvsParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.EvsParams.1
        @Override // android.os.Parcelable.Creator
        public EvsParams createFromParcel(Parcel parcel) {
            EvsParams evsParams = new EvsParams();
            evsParams.readFromParcel(parcel);
            return evsParams;
        }

        @Override // android.os.Parcelable.Creator
        public EvsParams[] newArray(int i) {
            return new EvsParams[i];
        }
    };
    public int bandwidth;
    public int evsMode;
    public byte channelAwareMode = 0;
    public boolean useHeaderFullOnly = false;
    public boolean useEvsModeSwitch = false;
    public byte codecModeRequest = 0;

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
        parcel.writeInt(this.bandwidth);
        parcel.writeInt(this.evsMode);
        parcel.writeByte(this.channelAwareMode);
        parcel.writeBoolean(this.useHeaderFullOnly);
        parcel.writeBoolean(this.useEvsModeSwitch);
        parcel.writeByte(this.codecModeRequest);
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
                this.bandwidth = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.evsMode = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.channelAwareMode = parcel.readByte();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.useHeaderFullOnly = parcel.readBoolean();
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.useEvsModeSwitch = parcel.readBoolean();
                                if (parcel.dataPosition() - iDataPosition < i) {
                                    this.codecModeRequest = parcel.readByte();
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
        stringJoiner.add("bandwidth: " + EvsBandwidth$$.toString(this.bandwidth));
        stringJoiner.add("evsMode: " + EvsMode$$.toString(this.evsMode));
        stringJoiner.add("channelAwareMode: " + ((int) this.channelAwareMode));
        stringJoiner.add("useHeaderFullOnly: " + this.useHeaderFullOnly);
        stringJoiner.add("useEvsModeSwitch: " + this.useEvsModeSwitch);
        stringJoiner.add("codecModeRequest: " + ((int) this.codecModeRequest));
        return "EvsParams" + stringJoiner.toString();
    }
}
