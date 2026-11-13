package android.telephony.imsmedia;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class RtcpConfig implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.telephony.imsmedia.RtcpConfig.1
        @Override // android.os.Parcelable.Creator
        public RtcpConfig createFromParcel(Parcel parcel) {
            return new RtcpConfig(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public RtcpConfig[] newArray(int i) {
            return new RtcpConfig[i];
        }
    };
    private final String canonicalName;
    private final int intervalSec;
    private final int rtcpXrBlockTypes;
    private final int transmitPort;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    private RtcpConfig(Parcel parcel) {
        this.canonicalName = parcel.readString();
        this.transmitPort = parcel.readInt();
        this.intervalSec = parcel.readInt();
        this.rtcpXrBlockTypes = parcel.readInt();
    }

    public String toString() {
        return "RtcpConfig: {canonicalName=" + this.canonicalName + ", transmitPort=" + this.transmitPort + ", intervalSec=" + this.intervalSec + ", rtcpXrBlockTypes=" + this.rtcpXrBlockTypes + " }";
    }

    public int hashCode() {
        return Objects.hash(this.canonicalName, Integer.valueOf(this.transmitPort), Integer.valueOf(this.intervalSec), Integer.valueOf(this.rtcpXrBlockTypes));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof RtcpConfig) && hashCode() == obj.hashCode()) {
            if (this == obj) {
                return true;
            }
            RtcpConfig rtcpConfig = (RtcpConfig) obj;
            if (Objects.equals(this.canonicalName, rtcpConfig.canonicalName) && this.transmitPort == rtcpConfig.transmitPort && this.intervalSec == rtcpConfig.intervalSec && this.rtcpXrBlockTypes == rtcpConfig.rtcpXrBlockTypes) {
                return true;
            }
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.canonicalName);
        parcel.writeInt(this.transmitPort);
        parcel.writeInt(this.intervalSec);
        parcel.writeInt(this.rtcpXrBlockTypes);
    }
}
