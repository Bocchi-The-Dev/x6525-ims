package com.android.telephony.statslib;

import android.util.StatsEvent;

/* JADX INFO: loaded from: classes.dex */
public abstract class AtomsPulled {
    public abstract void accumulate(AtomsPulled atomsPulled);

    public abstract void build(StatsEvent.Builder builder);

    public abstract AtomsPulled copy();

    public abstract String getDimension();

    public abstract int getStatsId();
}
