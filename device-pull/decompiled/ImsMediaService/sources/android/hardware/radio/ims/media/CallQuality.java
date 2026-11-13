package android.hardware.radio.ims.media;

import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.StringJoiner;

/* JADX INFO: loaded from: classes.dex */
public class CallQuality implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.CallQuality.1
        @Override // android.os.Parcelable.Creator
        public CallQuality createFromParcel(Parcel parcel) {
            CallQuality callQuality = new CallQuality();
            callQuality.readFromParcel(parcel);
            return callQuality;
        }

        @Override // android.os.Parcelable.Creator
        public CallQuality[] newArray(int i) {
            return new CallQuality[i];
        }
    };
    public int downlinkCallQualityLevel = 0;
    public int uplinkCallQualityLevel = 0;
    public int callDuration = 0;
    public int numRtpPacketsTransmitted = 0;
    public int numRtpPacketsReceived = 0;
    public int numRtpPacketsTransmittedLost = 0;
    public int numRtpPacketsNotReceived = 0;
    public int averageRelativeJitter = 0;
    public int maxRelativeJitter = 0;
    public int averageRoundTripTime = 0;
    public int codecType = 0;
    public boolean rtpInactivityDetected = false;
    public boolean rxSilenceDetected = false;
    public boolean txSilenceDetected = false;
    public int numVoiceFrames = 0;
    public int numNoDataFrames = 0;
    public int numDroppedRtpPackets = 0;
    public long minPlayoutDelayMillis = 0;
    public long maxPlayoutDelayMillis = 0;
    public int numRtpSidPacketsReceived = 0;
    public int numRtpDuplicatePackets = 0;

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
        parcel.writeInt(this.downlinkCallQualityLevel);
        parcel.writeInt(this.uplinkCallQualityLevel);
        parcel.writeInt(this.callDuration);
        parcel.writeInt(this.numRtpPacketsTransmitted);
        parcel.writeInt(this.numRtpPacketsReceived);
        parcel.writeInt(this.numRtpPacketsTransmittedLost);
        parcel.writeInt(this.numRtpPacketsNotReceived);
        parcel.writeInt(this.averageRelativeJitter);
        parcel.writeInt(this.maxRelativeJitter);
        parcel.writeInt(this.averageRoundTripTime);
        parcel.writeInt(this.codecType);
        parcel.writeBoolean(this.rtpInactivityDetected);
        parcel.writeBoolean(this.rxSilenceDetected);
        parcel.writeBoolean(this.txSilenceDetected);
        parcel.writeInt(this.numVoiceFrames);
        parcel.writeInt(this.numNoDataFrames);
        parcel.writeInt(this.numDroppedRtpPackets);
        parcel.writeLong(this.minPlayoutDelayMillis);
        parcel.writeLong(this.maxPlayoutDelayMillis);
        parcel.writeInt(this.numRtpSidPacketsReceived);
        parcel.writeInt(this.numRtpDuplicatePackets);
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
                this.downlinkCallQualityLevel = parcel.readInt();
                if (parcel.dataPosition() - iDataPosition < i) {
                    this.uplinkCallQualityLevel = parcel.readInt();
                    if (parcel.dataPosition() - iDataPosition < i) {
                        this.callDuration = parcel.readInt();
                        if (parcel.dataPosition() - iDataPosition < i) {
                            this.numRtpPacketsTransmitted = parcel.readInt();
                            if (parcel.dataPosition() - iDataPosition < i) {
                                this.numRtpPacketsReceived = parcel.readInt();
                                if (parcel.dataPosition() - iDataPosition < i) {
                                    this.numRtpPacketsTransmittedLost = parcel.readInt();
                                    if (parcel.dataPosition() - iDataPosition < i) {
                                        this.numRtpPacketsNotReceived = parcel.readInt();
                                        if (parcel.dataPosition() - iDataPosition < i) {
                                            this.averageRelativeJitter = parcel.readInt();
                                            if (parcel.dataPosition() - iDataPosition < i) {
                                                this.maxRelativeJitter = parcel.readInt();
                                                if (parcel.dataPosition() - iDataPosition < i) {
                                                    this.averageRoundTripTime = parcel.readInt();
                                                    if (parcel.dataPosition() - iDataPosition < i) {
                                                        this.codecType = parcel.readInt();
                                                        if (parcel.dataPosition() - iDataPosition < i) {
                                                            this.rtpInactivityDetected = parcel.readBoolean();
                                                            if (parcel.dataPosition() - iDataPosition < i) {
                                                                this.rxSilenceDetected = parcel.readBoolean();
                                                                if (parcel.dataPosition() - iDataPosition < i) {
                                                                    this.txSilenceDetected = parcel.readBoolean();
                                                                    if (parcel.dataPosition() - iDataPosition < i) {
                                                                        this.numVoiceFrames = parcel.readInt();
                                                                        if (parcel.dataPosition() - iDataPosition < i) {
                                                                            this.numNoDataFrames = parcel.readInt();
                                                                            if (parcel.dataPosition() - iDataPosition < i) {
                                                                                this.numDroppedRtpPackets = parcel.readInt();
                                                                                if (parcel.dataPosition() - iDataPosition < i) {
                                                                                    this.minPlayoutDelayMillis = parcel.readLong();
                                                                                    if (parcel.dataPosition() - iDataPosition < i) {
                                                                                        this.maxPlayoutDelayMillis = parcel.readLong();
                                                                                        if (parcel.dataPosition() - iDataPosition < i) {
                                                                                            this.numRtpSidPacketsReceived = parcel.readInt();
                                                                                            if (parcel.dataPosition() - iDataPosition < i) {
                                                                                                this.numRtpDuplicatePackets = parcel.readInt();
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
        stringJoiner.add("downlinkCallQualityLevel: " + this.downlinkCallQualityLevel);
        stringJoiner.add("uplinkCallQualityLevel: " + this.uplinkCallQualityLevel);
        stringJoiner.add("callDuration: " + this.callDuration);
        stringJoiner.add("numRtpPacketsTransmitted: " + this.numRtpPacketsTransmitted);
        stringJoiner.add("numRtpPacketsReceived: " + this.numRtpPacketsReceived);
        stringJoiner.add("numRtpPacketsTransmittedLost: " + this.numRtpPacketsTransmittedLost);
        stringJoiner.add("numRtpPacketsNotReceived: " + this.numRtpPacketsNotReceived);
        stringJoiner.add("averageRelativeJitter: " + this.averageRelativeJitter);
        stringJoiner.add("maxRelativeJitter: " + this.maxRelativeJitter);
        stringJoiner.add("averageRoundTripTime: " + this.averageRoundTripTime);
        stringJoiner.add("codecType: " + this.codecType);
        stringJoiner.add("rtpInactivityDetected: " + this.rtpInactivityDetected);
        stringJoiner.add("rxSilenceDetected: " + this.rxSilenceDetected);
        stringJoiner.add("txSilenceDetected: " + this.txSilenceDetected);
        stringJoiner.add("numVoiceFrames: " + this.numVoiceFrames);
        stringJoiner.add("numNoDataFrames: " + this.numNoDataFrames);
        stringJoiner.add("numDroppedRtpPackets: " + this.numDroppedRtpPackets);
        stringJoiner.add("minPlayoutDelayMillis: " + this.minPlayoutDelayMillis);
        stringJoiner.add("maxPlayoutDelayMillis: " + this.maxPlayoutDelayMillis);
        stringJoiner.add("numRtpSidPacketsReceived: " + this.numRtpSidPacketsReceived);
        stringJoiner.add("numRtpDuplicatePackets: " + this.numRtpDuplicatePackets);
        return "CallQuality" + stringJoiner.toString();
    }
}
