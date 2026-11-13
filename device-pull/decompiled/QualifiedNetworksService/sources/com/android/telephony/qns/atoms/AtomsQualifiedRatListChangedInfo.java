package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPushed;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQualifiedRatListChangedInfo extends AtomsPushed {
    private int mCellularNetworkType;
    private int mCurrentTransportType;
    private int mFirstQualifiedRat;
    private int mImsCallQuality;
    private int mImsCallType;
    private int mIwlanNetworkType;
    private int mIwlanSignalStrength;
    private int mNetCapability;
    private int mRestrictionsOnWlan;
    private int mRestrictionsOnWwan;
    private int mSecondQualifiedRat;
    private int mSignalNoise;
    private int mSignalQuality;
    private int mSignalStrength;
    private int mSlotIndex;
    private int mUpdateReason;
    private boolean mWfcEnabled;
    private int mWfcMode;

    @Override // com.android.telephony.statslib.AtomsPushed
    public int getStatsId() {
        return 634;
    }

    public AtomsQualifiedRatListChangedInfo(int i, int i2, int i3, int i4, boolean z, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17) {
        this.mNetCapability = i;
        this.mFirstQualifiedRat = i2;
        this.mSecondQualifiedRat = i3;
        this.mCurrentTransportType = i4;
        this.mWfcEnabled = z;
        this.mWfcMode = i5;
        this.mCellularNetworkType = i6;
        this.mIwlanNetworkType = i7;
        this.mRestrictionsOnWwan = i8;
        this.mRestrictionsOnWlan = i9;
        this.mSignalStrength = i10;
        this.mSignalQuality = i11;
        this.mSignalNoise = i12;
        this.mIwlanSignalStrength = i13;
        this.mUpdateReason = i14;
        this.mImsCallType = i15;
        this.mImsCallQuality = i16;
        this.mSlotIndex = i17;
    }

    public AtomsQualifiedRatListChangedInfo(AtomsQualifiedRatListChangedInfo atomsQualifiedRatListChangedInfo) {
        this.mNetCapability = atomsQualifiedRatListChangedInfo.mNetCapability;
        this.mFirstQualifiedRat = atomsQualifiedRatListChangedInfo.mFirstQualifiedRat;
        this.mSecondQualifiedRat = atomsQualifiedRatListChangedInfo.mSecondQualifiedRat;
        this.mCurrentTransportType = atomsQualifiedRatListChangedInfo.mCurrentTransportType;
        this.mWfcEnabled = atomsQualifiedRatListChangedInfo.mWfcEnabled;
        this.mWfcMode = atomsQualifiedRatListChangedInfo.mWfcMode;
        this.mCellularNetworkType = atomsQualifiedRatListChangedInfo.mCellularNetworkType;
        this.mIwlanNetworkType = atomsQualifiedRatListChangedInfo.mIwlanNetworkType;
        this.mRestrictionsOnWwan = atomsQualifiedRatListChangedInfo.mRestrictionsOnWwan;
        this.mRestrictionsOnWlan = atomsQualifiedRatListChangedInfo.mRestrictionsOnWlan;
        this.mSignalStrength = atomsQualifiedRatListChangedInfo.mSignalStrength;
        this.mSignalQuality = atomsQualifiedRatListChangedInfo.mSignalQuality;
        this.mSignalNoise = atomsQualifiedRatListChangedInfo.mSignalNoise;
        this.mIwlanSignalStrength = atomsQualifiedRatListChangedInfo.mIwlanSignalStrength;
        this.mUpdateReason = atomsQualifiedRatListChangedInfo.mUpdateReason;
        this.mImsCallType = atomsQualifiedRatListChangedInfo.mImsCallType;
        this.mImsCallQuality = atomsQualifiedRatListChangedInfo.mImsCallQuality;
        this.mSlotIndex = atomsQualifiedRatListChangedInfo.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public void build(StatsEvent.Builder builder) {
        builder.writeInt(this.mNetCapability);
        builder.writeInt(this.mFirstQualifiedRat);
        builder.writeInt(this.mSecondQualifiedRat);
        builder.writeInt(this.mCurrentTransportType);
        builder.writeBoolean(this.mWfcEnabled);
        builder.writeInt(this.mWfcMode);
        builder.writeInt(this.mCellularNetworkType);
        builder.writeInt(this.mIwlanNetworkType);
        builder.writeInt(this.mRestrictionsOnWwan);
        builder.writeInt(this.mRestrictionsOnWlan);
        builder.writeInt(this.mSignalStrength);
        builder.writeInt(this.mSignalQuality);
        builder.writeInt(this.mSignalNoise);
        builder.writeInt(this.mIwlanSignalStrength);
        builder.writeInt(this.mUpdateReason);
        builder.writeInt(this.mImsCallType);
        builder.writeInt(this.mImsCallQuality);
        builder.writeInt(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public AtomsPushed copy() {
        return new AtomsQualifiedRatListChangedInfo(this);
    }

    public String toString() {
        return "AtomsQualifiedRatListChangedInfo{mNetCapability=" + this.mNetCapability + ", mFirstQualifiedRat=" + this.mFirstQualifiedRat + ", mSecondQualifiedRat=" + this.mSecondQualifiedRat + ", mCurrentTransportType=" + this.mCurrentTransportType + ", mWfcEnabled=" + this.mWfcEnabled + ", mWfcMode=" + this.mWfcMode + ", mCellularNetworkType=" + this.mCellularNetworkType + ", mIwlanNetworkType=" + this.mIwlanNetworkType + ", mRestrictionsOnWwan=" + this.mRestrictionsOnWwan + ", mRestrictionsOnWlan=" + this.mRestrictionsOnWlan + ", mSignalStrength=" + this.mSignalStrength + ", mSignalQuality=" + this.mSignalQuality + ", mSignalNoise=" + this.mSignalNoise + ", mIwlanSignalStrength=" + this.mIwlanSignalStrength + ", mUpdateReason=" + this.mUpdateReason + ", mImsCallType=" + this.mImsCallType + ", mImsCallQuality=" + this.mImsCallQuality + ", mSlotIndex=" + this.mSlotIndex + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQualifiedRatListChangedInfo)) {
            return false;
        }
        AtomsQualifiedRatListChangedInfo atomsQualifiedRatListChangedInfo = (AtomsQualifiedRatListChangedInfo) obj;
        return this.mNetCapability == atomsQualifiedRatListChangedInfo.mNetCapability && this.mFirstQualifiedRat == atomsQualifiedRatListChangedInfo.mFirstQualifiedRat && this.mSecondQualifiedRat == atomsQualifiedRatListChangedInfo.mSecondQualifiedRat && this.mCurrentTransportType == atomsQualifiedRatListChangedInfo.mCurrentTransportType && this.mWfcEnabled == atomsQualifiedRatListChangedInfo.mWfcEnabled && this.mWfcMode == atomsQualifiedRatListChangedInfo.mWfcMode && this.mCellularNetworkType == atomsQualifiedRatListChangedInfo.mCellularNetworkType && this.mIwlanNetworkType == atomsQualifiedRatListChangedInfo.mIwlanNetworkType && this.mRestrictionsOnWwan == atomsQualifiedRatListChangedInfo.mRestrictionsOnWwan && this.mRestrictionsOnWlan == atomsQualifiedRatListChangedInfo.mRestrictionsOnWlan && this.mSignalStrength == atomsQualifiedRatListChangedInfo.mSignalStrength && this.mSignalQuality == atomsQualifiedRatListChangedInfo.mSignalQuality && this.mSignalNoise == atomsQualifiedRatListChangedInfo.mSignalNoise && this.mIwlanSignalStrength == atomsQualifiedRatListChangedInfo.mIwlanSignalStrength && this.mUpdateReason == atomsQualifiedRatListChangedInfo.mUpdateReason && this.mImsCallType == atomsQualifiedRatListChangedInfo.mImsCallType && this.mImsCallQuality == atomsQualifiedRatListChangedInfo.mImsCallQuality && this.mSlotIndex == atomsQualifiedRatListChangedInfo.mSlotIndex;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mNetCapability), Integer.valueOf(this.mFirstQualifiedRat), Integer.valueOf(this.mSecondQualifiedRat), Integer.valueOf(this.mCurrentTransportType), Boolean.valueOf(this.mWfcEnabled), Integer.valueOf(this.mWfcMode), Integer.valueOf(this.mCellularNetworkType), Integer.valueOf(this.mIwlanNetworkType), Integer.valueOf(this.mRestrictionsOnWwan), Integer.valueOf(this.mRestrictionsOnWlan), Integer.valueOf(this.mSignalStrength), Integer.valueOf(this.mSignalQuality), Integer.valueOf(this.mSignalNoise), Integer.valueOf(this.mIwlanSignalStrength), Integer.valueOf(this.mUpdateReason), Integer.valueOf(this.mImsCallType), Integer.valueOf(this.mImsCallQuality), Integer.valueOf(this.mSlotIndex));
    }
}
