package com.android.telephony.qns;

import android.content.Context;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
abstract class QualityMonitor {
    protected Context mContext;
    private final String mTag;
    protected final HashMap mThresholdCallbackMap = new HashMap();
    protected final ConcurrentHashMap mThresholdsList = new ConcurrentHashMap();
    protected final HashMap mWaitingThresholds = new HashMap();

    abstract int getCurrentQuality(int i, int i2);

    protected QualityMonitor(String str) {
        this.mTag = str;
    }

    void registerThresholdChange(ThresholdCallback thresholdCallback, int i, Threshold[] thresholdArr, int i2) {
        String key = getKey(i, i2);
        Log.d(this.mTag, "Registering for slotIndex=[" + i2 + "], key=[" + key + "]");
        this.mThresholdCallbackMap.put(key, thresholdCallback.mCallback);
    }

    void unregisterThresholdChange(int i, int i2) {
        String key = getKey(i, i2);
        Log.d(this.mTag, "Unregister threshold change for key=[" + key + "]");
        this.mThresholdCallbackMap.remove(key);
        this.mThresholdsList.remove(key);
        this.mWaitingThresholds.remove(key);
    }

    void updateThresholdsForNetCapability(int i, int i2, Threshold[] thresholdArr) {
        String key = getKey(i, i2);
        if (this.mThresholdCallbackMap.get(key) == null) {
            throw new IllegalStateException("For the netCapability = " + i + "[" + i2 + "], no callback is registered");
        }
        if (thresholdArr == null || thresholdArr.length == 0) {
            this.mThresholdsList.remove(key);
            this.mWaitingThresholds.remove(key);
        } else {
            this.mThresholdsList.put(key, new ArrayList(List.of((Object[]) thresholdArr)));
        }
        Log.d(this.mTag, "Thresholds stored: " + this.mThresholdsList);
    }

    protected String getKey(int i, int i2) {
        return i + "_" + i2;
    }

    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "mThresholdCallbackMap=" + this.mThresholdCallbackMap);
        printWriter.println(str + "mThresholdsList=" + this.mThresholdsList);
        printWriter.println(str + "mWaitingThresholds=" + this.mWaitingThresholds);
    }
}
