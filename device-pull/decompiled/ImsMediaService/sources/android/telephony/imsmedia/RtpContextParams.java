package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class RtpContextParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.RtpContextParams.1
        @Override // android.os.Parcelable.Creator
        public RtpContextParams createFromParcel(Parcel parcel) {
            return new RtpContextParams(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public RtpContextParams[] newArray(int i) {
            return new RtpContextParams[i];
        }
    };
    private final int mSequenceNumber;
    private final long mSsrc;
    private final long mTimestamp;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public RtpContextParams(Parcel parcel) {
        this.mSsrc = parcel.readLong();
        this.mTimestamp = parcel.readLong();
        this.mSequenceNumber = parcel.readInt();
    }

    public String toString() {
        return "RtpContextParams: {mSsrc=" + Long.toHexString(this.mSsrc) + ", mTimestamp=" + Long.toHexString(this.mTimestamp) + ", mSequenceNumber=" + Integer.toHexString(this.mSequenceNumber) + " }";
    }

    public int hashCode() {
        return Objects.hash(Long.valueOf(this.mSsrc), Long.valueOf(this.mTimestamp), Integer.valueOf(this.mSequenceNumber));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof RtpContextParams) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            RtpContextParams rtpContextParams = (RtpContextParams) obj;
            if (this.mSsrc == rtpContextParams.mSsrc && this.mTimestamp == rtpContextParams.mTimestamp && this.mSequenceNumber == rtpContextParams.mSequenceNumber) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(this.mSsrc);
        parcel.writeLong(this.mTimestamp);
        parcel.writeInt(this.mSequenceNumber);
    }
}
