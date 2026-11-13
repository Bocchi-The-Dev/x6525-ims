package com.android.telephony.statslib;

import android.util.StatsEvent;

/* JADX INFO: loaded from: classes.dex */
public abstract class AtomsPushed {
    public abstract void build(StatsEvent.Builder builder);

    public abstract AtomsPushed copy();

    public abstract int getStatsId();
}
