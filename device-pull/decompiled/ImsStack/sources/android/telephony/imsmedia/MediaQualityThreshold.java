package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Arrays;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class MediaQualityThreshold implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.MediaQualityThreshold.1
        @Override // android.os.Parcelable.Creator
        public MediaQualityThreshold createFromParcel(Parcel parcel) {
            return new MediaQualityThreshold(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public MediaQualityThreshold[] newArray(int i) {
            return new MediaQualityThreshold[i];
        }
    };
    private final boolean mNotifyCurrentStatus;
    private final int mRtcpInactivityTimerMillis;
    private final int mRtpHysteresisTimeInMillis;
    private final int[] mRtpInactivityTimerMillis;
    private final int[] mRtpJitterMillis;
    private final int mRtpPacketLossDurationMillis;
    private final int[] mRtpPacketLossRate;
    private final int mVideoBitrateBps;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public MediaQualityThreshold(Parcel parcel) {
        int i = parcel.readInt();
        this.mRtpInactivityTimerMillis = new int[i];
        for (int i2 = 0; i2 < i; i2++) {
            this.mRtpInactivityTimerMillis[i2] = parcel.readInt();
        }
        this.mRtcpInactivityTimerMillis = parcel.readInt();
        this.mRtpHysteresisTimeInMillis = parcel.readInt();
        this.mRtpPacketLossDurationMillis = parcel.readInt();
        int i3 = parcel.readInt();
        this.mRtpPacketLossRate = new int[i3];
        for (int i4 = 0; i4 < i3; i4++) {
            this.mRtpPacketLossRate[i4] = parcel.readInt();
        }
        int i5 = parcel.readInt();
        this.mRtpJitterMillis = new int[i5];
        for (int i6 = 0; i6 < i5; i6++) {
            this.mRtpJitterMillis[i6] = parcel.readInt();
        }
        this.mNotifyCurrentStatus = parcel.readBoolean();
        this.mVideoBitrateBps = parcel.readInt();
    }

    public MediaQualityThreshold(Builder builder) {
        this.mRtpInactivityTimerMillis = Arrays.copyOf(builder.mRtpInactivityTimerMillis, builder.mRtpInactivityTimerMillis.length);
        this.mRtcpInactivityTimerMillis = builder.mRtcpInactivityTimerMillis;
        this.mRtpHysteresisTimeInMillis = builder.mRtpHysteresisTimeInMillis;
        this.mRtpPacketLossDurationMillis = builder.mRtpPacketLossDurationMillis;
        this.mRtpPacketLossRate = Arrays.copyOf(builder.mRtpPacketLossRate, builder.mRtpPacketLossRate.length);
        this.mRtpJitterMillis = Arrays.copyOf(builder.mRtpJitterMillis, builder.mRtpJitterMillis.length);
        this.mNotifyCurrentStatus = builder.mNotifyCurrentStatus;
        this.mVideoBitrateBps = builder.mVideoBitrateBps;
    }

    public int[] getRtpInactivityTimerMillis() {
        return this.mRtpInactivityTimerMillis;
    }

    public int getRtcpInactivityTimerMillis() {
        return this.mRtcpInactivityTimerMillis;
    }

    public String toString() {
        return "MediaQualityThreshold: {mRtpInactivityTimerMillis=" + Arrays.toString(this.mRtpInactivityTimerMillis) + ", mRtcpInactivityTimerMillis=" + this.mRtcpInactivityTimerMillis + ", mRtpHysteresisTimeInMillis =" + this.mRtpHysteresisTimeInMillis + ", mRtpPacketLossDurationMillis=" + this.mRtpPacketLossDurationMillis + ", mRtpPacketLossRate=" + Arrays.toString(this.mRtpPacketLossRate) + ", mRtpJitterMillis=" + Arrays.toString(this.mRtpJitterMillis) + ", mNotifyCurrentStatus=" + this.mNotifyCurrentStatus + ", mVideoBitrateBps=" + this.mVideoBitrateBps + " }";
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(Arrays.hashCode(this.mRtpInactivityTimerMillis)), Integer.valueOf(this.mRtcpInactivityTimerMillis), Integer.valueOf(this.mRtpHysteresisTimeInMillis), Integer.valueOf(this.mRtpPacketLossDurationMillis), Integer.valueOf(Arrays.hashCode(this.mRtpPacketLossRate)), Integer.valueOf(Arrays.hashCode(this.mRtpJitterMillis)), Boolean.valueOf(this.mNotifyCurrentStatus), Integer.valueOf(this.mVideoBitrateBps));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof MediaQualityThreshold)) {
            if (this == obj) {
                return true;
            }
            MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) obj;
            if (Arrays.equals(this.mRtpInactivityTimerMillis, mediaQualityThreshold.mRtpInactivityTimerMillis) && this.mRtcpInactivityTimerMillis == mediaQualityThreshold.mRtcpInactivityTimerMillis && this.mRtpHysteresisTimeInMillis == mediaQualityThreshold.mRtpHysteresisTimeInMillis && this.mRtpPacketLossDurationMillis == mediaQualityThreshold.mRtpPacketLossDurationMillis && Arrays.equals(this.mRtpPacketLossRate, mediaQualityThreshold.mRtpPacketLossRate) && Arrays.equals(this.mRtpJitterMillis, mediaQualityThreshold.mRtpJitterMillis) && this.mNotifyCurrentStatus == mediaQualityThreshold.mNotifyCurrentStatus && this.mVideoBitrateBps == mediaQualityThreshold.mVideoBitrateBps) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeIntArray(this.mRtpInactivityTimerMillis);
        parcel.writeInt(this.mRtcpInactivityTimerMillis);
        parcel.writeInt(this.mRtpHysteresisTimeInMillis);
        parcel.writeInt(this.mRtpPacketLossDurationMillis);
        parcel.writeIntArray(this.mRtpPacketLossRate);
        parcel.writeIntArray(this.mRtpJitterMillis);
        parcel.writeBoolean(this.mNotifyCurrentStatus);
        parcel.writeInt(this.mVideoBitrateBps);
    }

    public final class Builder {
        private boolean mNotifyCurrentStatus;
        private int[] mRtpInactivityTimerMillis = new int[0];
        private int mRtcpInactivityTimerMillis = 0;
        private int mRtpHysteresisTimeInMillis = 0;
        private int mRtpPacketLossDurationMillis = 0;
        private int[] mRtpPacketLossRate = new int[0];
        private int[] mRtpJitterMillis = new int[0];
        private int mVideoBitrateBps = 0;

        public Builder setRtpInactivityTimerMillis(int[] iArr) {
            this.mRtpInactivityTimerMillis = Arrays.copyOf(iArr, iArr.length);
            return this;
        }

        public Builder setRtcpInactivityTimerMillis(int i) {
            this.mRtcpInactivityTimerMillis = i;
            return this;
        }

        public Builder setRtpHysteresisTimeInMillis(int i) {
            this.mRtpHysteresisTimeInMillis = i;
            return this;
        }

        public Builder setRtpPacketLossDurationMillis(int i) {
            this.mRtpPacketLossDurationMillis = i;
            return this;
        }

        public Builder setRtpPacketLossRate(int[] iArr) {
            this.mRtpPacketLossRate = Arrays.copyOf(iArr, iArr.length);
            return this;
        }

        public Builder setRtpJitterMillis(int[] iArr) {
            this.mRtpJitterMillis = Arrays.copyOf(iArr, iArr.length);
            return this;
        }

        public Builder setNotifyCurrentStatus(boolean z) {
            this.mNotifyCurrentStatus = z;
            return this;
        }

        public MediaQualityThreshold build() {
            return new MediaQualityThreshold(this);
        }
    }
}
