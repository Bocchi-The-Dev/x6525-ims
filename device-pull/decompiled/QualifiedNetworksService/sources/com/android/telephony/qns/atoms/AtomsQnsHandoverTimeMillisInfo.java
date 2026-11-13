package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPulled;
import java.io.Serializable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQnsHandoverTimeMillisInfo extends AtomsPulled implements Serializable {
    private static final long serialVersionUID = 1379441656;
    private int mSlotIndex;
    private int mTimeForHoSuccess;

    @Override // com.android.telephony.statslib.AtomsPulled
    public int getStatsId() {
        return 10178;
    }

    public AtomsQnsHandoverTimeMillisInfo(int i, int i2) {
        this.mTimeForHoSuccess = i;
        this.mSlotIndex = i2;
    }

    public AtomsQnsHandoverTimeMillisInfo(AtomsQnsHandoverTimeMillisInfo atomsQnsHandoverTimeMillisInfo) {
        this.mTimeForHoSuccess = atomsQnsHandoverTimeMillisInfo.mTimeForHoSuccess;
        this.mSlotIndex = atomsQnsHandoverTimeMillisInfo.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void build(StatsEvent.Builder builder) {
        builder.writeInt(this.mTimeForHoSuccess);
        builder.writeInt(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public AtomsPulled copy() {
        return new AtomsQnsHandoverTimeMillisInfo(this);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public String getDimension() {
        return Integer.toString(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void accumulate(AtomsPulled atomsPulled) {
        if (atomsPulled instanceof AtomsQnsRatPreferenceMismatchInfo) {
            this.mTimeForHoSuccess += ((AtomsQnsHandoverTimeMillisInfo) atomsPulled).getTimeForHoSuccess();
        }
    }

    public int getTimeForHoSuccess() {
        return this.mTimeForHoSuccess;
    }

    public String toString() {
        return "AtomsQnsHandoverTimeMillisInfo{mTimeForHoSuccess=" + this.mTimeForHoSuccess + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQnsHandoverTimeMillisInfo)) {
            return false;
        }
        AtomsQnsHandoverTimeMillisInfo atomsQnsHandoverTimeMillisInfo = (AtomsQnsHandoverTimeMillisInfo) obj;
        return this.mTimeForHoSuccess == atomsQnsHandoverTimeMillisInfo.mTimeForHoSuccess && this.mSlotIndex == atomsQnsHandoverTimeMillisInfo.mSlotIndex;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mTimeForHoSuccess), Integer.valueOf(this.mSlotIndex));
    }
}
