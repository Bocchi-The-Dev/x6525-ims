package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class RtpReceptionStats implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.RtpReceptionStats.1
        @Override // android.os.Parcelable.Creator
        public RtpReceptionStats createFromParcel(Parcel parcel) {
            return new RtpReceptionStats(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public RtpReceptionStats[] newArray(int i) {
            return new RtpReceptionStats[i];
        }
    };
    private int mJitterBufferMs;
    private int mRoundTripTimeMs;
    private long mRtcpSrNtpTimestamp;
    private int mRtcpSrTimestamp;
    private int mRtpTimestamp;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public RtpReceptionStats(Parcel parcel) {
        this.mRtpTimestamp = parcel.readInt();
        this.mRtcpSrTimestamp = parcel.readInt();
        this.mRtcpSrNtpTimestamp = parcel.readLong();
        this.mJitterBufferMs = parcel.readInt();
        this.mRoundTripTimeMs = parcel.readInt();
    }

    public int getRtpTimestamp() {
        return this.mRtpTimestamp;
    }

    public int getRtcpSrTimestamp() {
        return this.mRtcpSrTimestamp;
    }

    public long getRtcpSrNtpTimestamp() {
        return this.mRtcpSrNtpTimestamp;
    }

    public int getJitterBufferMs() {
        return this.mJitterBufferMs;
    }

    public String toString() {
        return "RtpReceptionStats: {mRtpTimestamp=" + this.mRtpTimestamp + ", mRtcpSrTimestamp=" + this.mRtcpSrTimestamp + ", mRtcpSrNtpTimestamp=" + this.mRtcpSrNtpTimestamp + ", mJitterBufferMs=" + this.mJitterBufferMs + ", mRoundTripTimeMs=" + this.mRoundTripTimeMs + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mRtpTimestamp), Integer.valueOf(this.mRtcpSrTimestamp), Long.valueOf(this.mRtcpSrNtpTimestamp), Integer.valueOf(this.mJitterBufferMs), Integer.valueOf(this.mRoundTripTimeMs));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof RtpReceptionStats) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            RtpReceptionStats rtpReceptionStats = (RtpReceptionStats) obj;
            if (this.mRtpTimestamp == rtpReceptionStats.mRtpTimestamp && this.mRtcpSrTimestamp == rtpReceptionStats.mRtcpSrTimestamp && this.mRtcpSrNtpTimestamp == rtpReceptionStats.mRtcpSrNtpTimestamp && this.mJitterBufferMs == rtpReceptionStats.mJitterBufferMs && this.mRoundTripTimeMs == rtpReceptionStats.mRoundTripTimeMs) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mRtpTimestamp);
        parcel.writeInt(this.mRtcpSrTimestamp);
        parcel.writeLong(this.mRtcpSrNtpTimestamp);
        parcel.writeInt(this.mJitterBufferMs);
        parcel.writeInt(this.mRoundTripTimeMs);
    }
}
