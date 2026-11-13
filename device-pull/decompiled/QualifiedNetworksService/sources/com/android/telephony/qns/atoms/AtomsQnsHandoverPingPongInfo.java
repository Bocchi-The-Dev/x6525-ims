package com.android.telephony.qns.atoms;

import android.util.StatsEvent;
import com.android.telephony.statslib.AtomsPulled;
import java.io.Serializable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class AtomsQnsHandoverPingPongInfo extends AtomsPulled implements Serializable {
    public static long PING_PONG_TIME_IN_MILLIS = 5000;
    private static final long serialVersionUID = 815898959;
    private int mCarrierId;
    private int mCountHandoverPingPong;
    private int mSlotIndex;

    @Override // com.android.telephony.statslib.AtomsPulled
    public int getStatsId() {
        return 10179;
    }

    public AtomsQnsHandoverPingPongInfo(int i, int i2, int i3) {
        this.mCountHandoverPingPong = i;
        this.mCarrierId = i2;
        this.mSlotIndex = i3;
    }

    public AtomsQnsHandoverPingPongInfo(AtomsQnsHandoverPingPongInfo atomsQnsHandoverPingPongInfo) {
        this.mCountHandoverPingPong = atomsQnsHandoverPingPongInfo.mCountHandoverPingPong;
        this.mCarrierId = atomsQnsHandoverPingPongInfo.mCarrierId;
        this.mSlotIndex = atomsQnsHandoverPingPongInfo.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void build(StatsEvent.Builder builder) {
        builder.writeInt(this.mCountHandoverPingPong);
        builder.writeInt(this.mCarrierId);
        builder.writeInt(this.mSlotIndex);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public AtomsPulled copy() {
        return new AtomsQnsHandoverPingPongInfo(this);
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public String getDimension() {
        return this.mCarrierId + "_" + this.mSlotIndex;
    }

    @Override // com.android.telephony.statslib.AtomsPulled
    public void accumulate(AtomsPulled atomsPulled) {
        if (atomsPulled instanceof AtomsQnsHandoverPingPongInfo) {
            this.mCountHandoverPingPong += ((AtomsQnsHandoverPingPongInfo) atomsPulled).getCountHandoverPingPong();
        }
    }

    public int getCountHandoverPingPong() {
        return this.mCountHandoverPingPong;
    }

    public String toString() {
        return "AtomsQnsHandoverPingPongInfo{mCountHandoverPingPong=" + this.mCountHandoverPingPong + ", mCarrierId=" + this.mCarrierId + ", mSlotIndex=" + this.mSlotIndex + '}';
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomsQnsHandoverPingPongInfo)) {
            return false;
        }
        AtomsQnsHandoverPingPongInfo atomsQnsHandoverPingPongInfo = (AtomsQnsHandoverPingPongInfo) obj;
        return this.mCountHandoverPingPong == atomsQnsHandoverPingPongInfo.mCountHandoverPingPong && this.mCarrierId == atomsQnsHandoverPingPongInfo.mCarrierId && this.mSlotIndex == atomsQnsHandoverPingPongInfo.mSlotIndex;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mCountHandoverPingPong), Integer.valueOf(this.mCarrierId), Integer.valueOf(this.mSlotIndex));
    }
}
