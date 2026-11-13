package com.android.telephony.statslib;

import android.app.StatsManager;
import android.content.Context;
import android.util.Log;
import android.util.StatsEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
class StatsLibPulledAtomCallback implements StatsManager.StatsPullAtomCallback {
    private static final String LOG_TAG = StatsLibPulledAtomCallback.class.getSimpleName();
    private static final StatsManager.PullAtomMetadata POLICY_PULL_DAILY = new StatsManager.PullAtomMetadata.Builder().setCoolDownMillis(5).setTimeoutMillis(2).build();
    private final HashMap mRegisteredCallback = new HashMap();
    private final StatsLibStorage mStatsLibStorage;
    private final StatsManager mStatsManager;

    StatsLibPulledAtomCallback(Context context) {
        this.mStatsLibStorage = new StatsLibStorage(context);
        this.mStatsManager = (StatsManager) context.getSystemService(StatsManager.class);
        log("created StatsLibPulledAtomCallback.");
    }

    StatsLibStorage getStatsLibStorage() {
        return this.mStatsLibStorage;
    }

    private void log(String str) {
        Log.d(LOG_TAG, str);
    }

    void registerAtom(int i) {
        registerAtom(i, new EmptyCallback());
    }

    void registerAtom(int i, PulledCallback pulledCallback) {
        if (this.mRegisteredCallback.containsKey(Integer.valueOf(i))) {
            return;
        }
        this.mStatsLibStorage.init(i);
        this.mStatsLibStorage.loadFromFile(i);
        this.mStatsManager.setPullAtomCallback(i, POLICY_PULL_DAILY, new MetricExecutor(), this);
        this.mRegisteredCallback.put(Integer.valueOf(i), pulledCallback);
    }

    boolean isRegisteredAtom(int i) {
        return this.mRegisteredCallback.containsKey(Integer.valueOf(i));
    }

    public int onPullAtom(int i, List list) {
        log("onPullAtom: atomTag:" + i);
        for (AtomsPulled atomsPulled : getStatsLibStorage().popPulledAtoms(i)) {
            StatsEvent.Builder builderNewBuilder = StatsEvent.newBuilder();
            builderNewBuilder.setAtomId(atomsPulled.getStatsId());
            atomsPulled.build(builderNewBuilder);
            list.add(builderNewBuilder.build());
        }
        PulledCallback pulledCallback = (PulledCallback) this.mRegisteredCallback.get(Integer.valueOf(i));
        if (pulledCallback == null) {
            return 0;
        }
        ArrayList arrayList = new ArrayList();
        pulledCallback.onPulledCallback(i, arrayList);
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            AtomsPulled atomsPulled2 = (AtomsPulled) obj;
            StatsEvent.Builder builderNewBuilder2 = StatsEvent.newBuilder();
            builderNewBuilder2.setAtomId(atomsPulled2.getStatsId());
            atomsPulled2.build(builderNewBuilder2);
            list.add(builderNewBuilder2.build());
        }
        return 0;
    }

    class MetricExecutor implements Executor {
        private MetricExecutor() {
        }

        @Override // java.util.concurrent.Executor
        public void execute(Runnable runnable) {
            runnable.run();
        }

        public String toString() {
            return "METRIC_EXECUTOR";
        }
    }

    class EmptyCallback implements PulledCallback {
        @Override // com.android.telephony.statslib.PulledCallback
        public void onPulledCallback(int i, List list) {
        }

        EmptyCallback() {
        }
    }
}
