package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPulled;
import java.io.Serializable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQnsRatPreferenceMismatchInfo extends AtomsPulled implements Serializable {
    private static final long serialVersionUID = 1913485192;
    private int mCarrierId;
    private int mDurationOfMismatch;
    private int mHandoverFailCount;
    private int mNetCapability;
    private int mSlotIndex;

    @Override // com.android.telephony.statslib.AtomsPulled
    public int getStatsId() {
        return 10177;
    }

    public AtomsQnsRatPreferenceMismatchInfo(int i, int i2, int i3, int i4, int i5) {
        this.mNetCapability = i;
        this.mHandoverFailCount = i2;
        this.mDurationOfMismatch = i3;
        this.mCarrierId = i4;
        this.mSlotIndex = i5;
    }

    public AtomsQnsRatPreferenceMismatchInfo(AtomsQnsRatPreferenceMismatchInfo atomsQnsRatPreferenceMismatchInfo) {
        this.mNetCapability = atomsQnsRatPreferenceMismatchInfo.mNetCapability;
        this.mHandoverFailCount = atomsQnsRatPreferenceMismatchInfo.mHandoverFailCount;
        this.mDurationOfMismatch = atomsQnsRatPreferenceMismatchInfo.mDurationOfMismatch;
        this.mCarrierId = atomsQnsRatPreferenceMismatchInfo.mCarrierId;
        this.mSlotIndex = atomsQnsRatPreferenceMismatchInfo.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void build(StatsEvent.Builder builder) {
        builder.writeInt(this.mNetCapability);
        builder.writeInt(this.mHandoverFailCount);
        builder.writeInt(this.mDurationOfMismatch);
        builder.writeInt(this.mCarrierId);
        builder.writeInt(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public AtomsPulled copy() {
        return new AtomsQnsRatPreferenceMismatchInfo(this);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public String getDimension() {
        return this.mNetCapability + "_" + this.mCarrierId + "_" + this.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void accumulate(AtomsPulled atomsPulled) {
        if (atomsPulled instanceof AtomsQnsRatPreferenceMismatchInfo) {
            AtomsQnsRatPreferenceMismatchInfo atomsQnsRatPreferenceMismatchInfo = (AtomsQnsRatPreferenceMismatchInfo) atomsPulled;
            this.mDurationOfMismatch += atomsQnsRatPreferenceMismatchInfo.getDurationOfMismatch();
            this.mHandoverFailCount += atomsQnsRatPreferenceMismatchInfo.getHandoverFailCount();
        }
    }

    public int getHandoverFailCount() {
        return this.mHandoverFailCount;
    }

    public int getDurationOfMismatch() {
        return this.mDurationOfMismatch;
    }

    public String toString() {
        return "AtomsQnsRatPreferenceMismatchInfo{mNetCapability=" + this.mNetCapability + ", mHandoverFailCount=" + this.mHandoverFailCount + ", mDurationOfMismatch=" + this.mDurationOfMismatch + ", mCarrierId=" + this.mCarrierId + ", mSlotIndex=" + this.mSlotIndex + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQnsRatPreferenceMismatchInfo)) {
            return false;
        }
        AtomsQnsRatPreferenceMismatchInfo atomsQnsRatPreferenceMismatchInfo = (AtomsQnsRatPreferenceMismatchInfo) obj;
        return this.mNetCapability == atomsQnsRatPreferenceMismatchInfo.mNetCapability && this.mHandoverFailCount == atomsQnsRatPreferenceMismatchInfo.mHandoverFailCount && this.mDurationOfMismatch == atomsQnsRatPreferenceMismatchInfo.mDurationOfMismatch && this.mCarrierId == atomsQnsRatPreferenceMismatchInfo.mCarrierId && this.mSlotIndex == atomsQnsRatPreferenceMismatchInfo.mSlotIndex;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mNetCapability), Integer.valueOf(this.mHandoverFailCount), Integer.valueOf(this.mDurationOfMismatch), Integer.valueOf(this.mCarrierId), Integer.valueOf(this.mSlotIndex));
    }
}
