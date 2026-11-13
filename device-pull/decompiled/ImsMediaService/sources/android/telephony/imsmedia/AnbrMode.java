package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class AnbrMode implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.AnbrMode.1
        @Override // android.os.Parcelable.Creator
        public AnbrMode createFromParcel(Parcel parcel) {
            return new AnbrMode(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public AnbrMode[] newArray(int i) {
            return new AnbrMode[i];
        }
    };
    private int mAnbrDownlinkMode;
    private int mAnbrUplinkMode;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public AnbrMode(Parcel parcel) {
        this.mAnbrUplinkMode = parcel.readInt();
        this.mAnbrDownlinkMode = parcel.readInt();
    }

    AnbrMode(Builder builder) {
        this.mAnbrUplinkMode = builder.mAnbrUplinkMode;
        this.mAnbrDownlinkMode = builder.mAnbrDownlinkMode;
    }

    public int getAnbrUplinkCodecMode() {
        return this.mAnbrUplinkMode;
    }

    public int getAnbrDownlinkCodecMode() {
        return this.mAnbrDownlinkMode;
    }

    public String toString() {
        return "AnbrMode: {mAnbrUplinkMode =" + this.mAnbrUplinkMode + ", mAnbrDownlinkMode =" + this.mAnbrDownlinkMode + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mAnbrUplinkMode), Integer.valueOf(this.mAnbrDownlinkMode));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof AnbrMode) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            AnbrMode anbrMode = (AnbrMode) obj;
            if (this.mAnbrUplinkMode == anbrMode.mAnbrUplinkMode && this.mAnbrDownlinkMode == anbrMode.mAnbrDownlinkMode) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mAnbrUplinkMode);
        parcel.writeInt(this.mAnbrDownlinkMode);
    }

    public final class Builder {
        private int mAnbrDownlinkMode;
        private int mAnbrUplinkMode;

        public Builder setAnbrUplinkCodecMode(int i) {
            this.mAnbrUplinkMode = i;
            return this;
        }

        public Builder setAnbrDownlinkCodecMode(int i) {
            this.mAnbrDownlinkMode = i;
            return this;
        }

        public AnbrMode build() {
            return new AnbrMode(this);
        }
    }
}
