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

    private RtpReceptionStats(int i, int i2, long j, int i3, int i4) {
        this.mRtpTimestamp = i;
        this.mRtcpSrTimestamp = i2;
        this.mRtcpSrNtpTimestamp = j;
        this.mJitterBufferMs = i3;
        this.mRoundTripTimeMs = i4;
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

    public final class Builder {
        private int mJitterBufferMs;
        private int mRoundTripTimeMs;
        private long mRtcpSrNtpTimestamp;
        private int mRtcpSrTimestamp;
        private int mRtpTimestamp;

        public Builder setRtpTimestamp(int i) {
            this.mRtpTimestamp = i;
            return this;
        }

        public Builder setRtcpSrTimestamp(int i) {
            this.mRtcpSrTimestamp = i;
            return this;
        }

        public Builder setRtcpSrNtpTimestamp(long j) {
            this.mRtcpSrNtpTimestamp = j;
            return this;
        }

        public Builder setJitterBufferMs(int i) {
            this.mJitterBufferMs = i;
            return this;
        }

        public Builder setRoundTripTimeMs(int i) {
            this.mRoundTripTimeMs = i;
            return this;
        }

        public RtpReceptionStats build() {
            return new RtpReceptionStats(this.mRtpTimestamp, this.mRtcpSrTimestamp, this.mRtcpSrNtpTimestamp, this.mJitterBufferMs, this.mRoundTripTimeMs);
        }
    }
}
