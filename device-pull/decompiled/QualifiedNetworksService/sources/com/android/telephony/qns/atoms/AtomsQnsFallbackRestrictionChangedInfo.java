package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPushed;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQnsFallbackRestrictionChangedInfo extends AtomsPushed {
    private int mCarrierId;
    private boolean mRestrictionOnWlanByImsRegistrationFailed;
    private boolean mRestrictionOnWlanByRtpThresholdBreached;
    private boolean mRestrictionOnWlanByWifiBackhaulProblem;
    private boolean mRestrictionOnWwanByRtpThresholdBreached;
    private int mSlotIndex;

    @Override // com.android.telephony.statslib.AtomsPushed
    public int getStatsId() {
        return 636;
    }

    public AtomsQnsFallbackRestrictionChangedInfo(boolean z, boolean z2, boolean z3, boolean z4, int i, int i2) {
        this.mRestrictionOnWlanByRtpThresholdBreached = z;
        this.mRestrictionOnWwanByRtpThresholdBreached = z2;
        this.mRestrictionOnWlanByImsRegistrationFailed = z3;
        this.mRestrictionOnWlanByWifiBackhaulProblem = z4;
        this.mCarrierId = i;
        this.mSlotIndex = i2;
    }

    public AtomsQnsFallbackRestrictionChangedInfo(AtomsQnsFallbackRestrictionChangedInfo atomsQnsFallbackRestrictionChangedInfo) {
        this.mRestrictionOnWlanByRtpThresholdBreached = atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByRtpThresholdBreached;
        this.mRestrictionOnWwanByRtpThresholdBreached = atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWwanByRtpThresholdBreached;
        this.mRestrictionOnWlanByImsRegistrationFailed = atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByImsRegistrationFailed;
        this.mRestrictionOnWlanByWifiBackhaulProblem = atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByWifiBackhaulProblem;
        this.mCarrierId = atomsQnsFallbackRestrictionChangedInfo.mCarrierId;
        this.mSlotIndex = atomsQnsFallbackRestrictionChangedInfo.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public void build(StatsEvent.Builder builder) {
        builder.writeBoolean(this.mRestrictionOnWlanByRtpThresholdBreached);
        builder.writeBoolean(this.mRestrictionOnWwanByRtpThresholdBreached);
        builder.writeBoolean(this.mRestrictionOnWlanByImsRegistrationFailed);
        builder.writeBoolean(this.mRestrictionOnWlanByWifiBackhaulProblem);
        builder.writeInt(this.mCarrierId);
        builder.writeInt(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPushed
    public AtomsPushed copy() {
        return new AtomsQnsFallbackRestrictionChangedInfo(this);
    }

    public String toString() {
        return "AtomsQnsFallbackRestrictionChangedInfo{mRestrictionWlanRtpThresholdBreached=" + this.mRestrictionOnWlanByRtpThresholdBreached + ", mRestrictionWwanRtpThresholdBreached=" + this.mRestrictionOnWwanByRtpThresholdBreached + ", mRestrictionWwanImsRegiFail=" + this.mRestrictionOnWlanByImsRegistrationFailed + ", mRestrictionWwanWifiBackhaulProblem=" + this.mRestrictionOnWlanByWifiBackhaulProblem + ", mCarrierId=" + this.mCarrierId + ", mSlotIndex=" + this.mSlotIndex + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQnsFallbackRestrictionChangedInfo)) {
            return false;
        }
        AtomsQnsFallbackRestrictionChangedInfo atomsQnsFallbackRestrictionChangedInfo = (AtomsQnsFallbackRestrictionChangedInfo) obj;
        return this.mRestrictionOnWlanByRtpThresholdBreached == atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByRtpThresholdBreached && this.mRestrictionOnWwanByRtpThresholdBreached == atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWwanByRtpThresholdBreached && this.mRestrictionOnWlanByImsRegistrationFailed == atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByImsRegistrationFailed && this.mRestrictionOnWlanByWifiBackhaulProblem == atomsQnsFallbackRestrictionChangedInfo.mRestrictionOnWlanByWifiBackhaulProblem && this.mCarrierId == atomsQnsFallbackRestrictionChangedInfo.mCarrierId && this.mSlotIndex == atomsQnsFallbackRestrictionChangedInfo.mSlotIndex;
    }

    public int hashCode() {
        return Objects.hash(Boolean.valueOf(this.mRestrictionOnWlanByRtpThresholdBreached), Boolean.valueOf(this.mRestrictionOnWwanByRtpThresholdBreached), Boolean.valueOf(this.mRestrictionOnWlanByImsRegistrationFailed), Boolean.valueOf(this.mRestrictionOnWlanByWifiBackhaulProblem), Integer.valueOf(this.mCarrierId), Integer.valueOf(this.mSlotIndex));
    }
}
