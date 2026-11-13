package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPushed;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQnsImsCallDropStats extends AtomsPushed {
    private int mCellularNetworkType;
    private int mIwlanSignalStrength;
    private int mRestrictionsOnOtherTransportType;
    private boolean mRtpThresholdBreached;
    private int mSignalNoise;
    private int mSignalQuality;
    private int mSignalStrength;
    private int mSlotIndex;
    private int mTransportTypeCallDropped;

    @Override // com.android.telephony.statslib.AtomsPushed
    public int getStatsId() {
        return 635;
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public void build(StatsEvent.Builder builder) {
        builder.writeInt(this.mTransportTypeCallDropped);
        builder.writeBoolean(this.mRtpThresholdBreached);
        builder.writeInt(this.mRestrictionsOnOtherTransportType);
        builder.writeInt(this.mSignalStrength);
        builder.writeInt(this.mSignalQuality);
        builder.writeInt(this.mSignalNoise);
        builder.writeInt(this.mIwlanSignalStrength);
        builder.writeInt(this.mSlotIndex);
        builder.writeInt(this.mCellularNetworkType);
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public AtomsPushed copy() {
        return new AtomsQnsImsCallDropStats(this);
    }

    public AtomsQnsImsCallDropStats(int i, boolean z, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.mTransportTypeCallDropped = i;
        this.mRtpThresholdBreached = z;
        this.mRestrictionsOnOtherTransportType = i2;
        this.mSignalStrength = i3;
        this.mSignalQuality = i4;
        this.mSignalNoise = i5;
        this.mIwlanSignalStrength = i6;
        this.mSlotIndex = i7;
        this.mCellularNetworkType = i8;
    }

    public AtomsQnsImsCallDropStats(AtomsQnsImsCallDropStats atomsQnsImsCallDropStats) {
        this.mTransportTypeCallDropped = atomsQnsImsCallDropStats.mTransportTypeCallDropped;
        this.mRtpThresholdBreached = atomsQnsImsCallDropStats.mRtpThresholdBreached;
        this.mRestrictionsOnOtherTransportType = atomsQnsImsCallDropStats.mRestrictionsOnOtherTransportType;
        this.mSignalStrength = atomsQnsImsCallDropStats.mSignalStrength;
        this.mSignalQuality = atomsQnsImsCallDropStats.mSignalQuality;
        this.mSignalNoise = atomsQnsImsCallDropStats.mSignalNoise;
        this.mIwlanSignalStrength = atomsQnsImsCallDropStats.mIwlanSignalStrength;
        this.mSlotIndex = atomsQnsImsCallDropStats.mSlotIndex;
        this.mCellularNetworkType = atomsQnsImsCallDropStats.mCellularNetworkType;
    }

    public String toString() {
        return "AtomsQnsImsCallDropStats{mTransportTypeCallDropped=" + this.mTransportTypeCallDropped + ", mRtpThresholdBreached=" + this.mRtpThresholdBreached + ", mRestrictionsOnOtherTransportType=" + this.mRestrictionsOnOtherTransportType + ", mSignalStrength=" + this.mSignalStrength + ", mSignalQuality=" + this.mSignalQuality + ", mSignalNoise=" + this.mSignalNoise + ", mIwlanSignalStrength=" + this.mIwlanSignalStrength + ", mSlotIndex=" + this.mSlotIndex + ", mCellularNetworkType=" + this.mCellularNetworkType + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQnsImsCallDropStats)) {
            return false;
        }
        AtomsQnsImsCallDropStats atomsQnsImsCallDropStats = (AtomsQnsImsCallDropStats) obj;
        return this.mTransportTypeCallDropped == atomsQnsImsCallDropStats.mTransportTypeCallDropped && this.mRtpThresholdBreached == atomsQnsImsCallDropStats.mRtpThresholdBreached && this.mRestrictionsOnOtherTransportType == atomsQnsImsCallDropStats.mRestrictionsOnOtherTransportType && this.mSignalStrength == atomsQnsImsCallDropStats.mSignalStrength && this.mSignalQuality == atomsQnsImsCallDropStats.mSignalQuality && this.mSignalNoise == atomsQnsImsCallDropStats.mSignalNoise && this.mIwlanSignalStrength == atomsQnsImsCallDropStats.mIwlanSignalStrength && this.mSlotIndex == atomsQnsImsCallDropStats.mSlotIndex && this.mCellularNetworkType == atomsQnsImsCallDropStats.mCellularNetworkType;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mTransportTypeCallDropped), Boolean.valueOf(this.mRtpThresholdBreached), Integer.valueOf(this.mRestrictionsOnOtherTransportType), Integer.valueOf(this.mSignalStrength), Integer.valueOf(this.mSignalQuality), Integer.valueOf(this.mSignalNoise), Integer.valueOf(this.mIwlanSignalStrength), Integer.valueOf(this.mSlotIndex), Integer.valueOf(this.mCellularNetworkType));
    }
}
