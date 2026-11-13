package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class AmrParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.AmrParams.1
        @Override // android.os.Parcelable.Creator
        public AmrParams createFromParcel(Parcel parcel) {
            return new AmrParams(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public AmrParams[] newArray(int i) {
            return new AmrParams[i];
        }
    };
    private final int amrMode;
    private final int maxRedundancyMillis;
    private final boolean octetAligned;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public AmrParams(Parcel parcel) {
        this.amrMode = parcel.readInt();
        this.octetAligned = parcel.readBoolean();
        this.maxRedundancyMillis = parcel.readInt();
    }

    public int getAmrMode() {
        return this.amrMode;
    }

    public String toString() {
        return "AmrParams: {amrMode=" + this.amrMode + ", octetAligned=" + this.octetAligned + ", maxRedundancyMillis=" + this.maxRedundancyMillis + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.amrMode), Boolean.valueOf(this.octetAligned), Integer.valueOf(this.maxRedundancyMillis));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof AmrParams) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            AmrParams amrParams = (AmrParams) obj;
            if (this.amrMode == amrParams.amrMode && this.octetAligned == amrParams.octetAligned && this.maxRedundancyMillis == amrParams.maxRedundancyMillis) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.amrMode);
        parcel.writeBoolean(this.octetAligned);
        parcel.writeInt(this.maxRedundancyMillis);
    }
}
