package com.android.telephony.qns;

import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
class ThresholdGroup {
    private static final AtomicInteger sGid = new AtomicInteger();
    private final String mTag;
    private final List mThresholds;

    ThresholdGroup(List list) {
        int andIncrement = sGid.getAndIncrement();
        this.mThresholds = alignGroupId(andIncrement, list);
        this.mTag = ThresholdGroup.class.getSimpleName() + andIncrement;
    }

    private List alignGroupId(int i, List list) {
        if (list == null) {
            return new ArrayList();
        }
        ArrayList arrayList = new ArrayList(list);
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            ((Threshold) obj).setGroupId(i);
        }
        return arrayList;
    }

    boolean satisfiedByThreshold(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2, boolean z, boolean z2, int i) {
        List list = this.mThresholds;
        if (list == null || list.isEmpty()) {
            return false;
        }
        boolean z3 = true;
        for (Threshold threshold : this.mThresholds) {
            if (threshold.getAccessNetwork() == 5 && !satisfy(threshold, qualityMonitor, z, 5)) {
                return false;
            }
            if (threshold.getAccessNetwork() != 5) {
                if (!satisfy(threshold, qualityMonitor2, z2, i)) {
                    return false;
                }
                z3 = false;
            }
        }
        return !z3 || z2;
    }

    private boolean satisfy(Threshold threshold, QualityMonitor qualityMonitor, boolean z, int i) {
        if (threshold.getMeasurementType() == 128) {
            if (threshold.getThreshold() == 1 && z && i == threshold.getAccessNetwork()) {
                Log.d(this.mTag, "satisfy " + threshold.toShortString() + " currentQuality:Available");
                return true;
            }
            if (threshold.getThreshold() == 0 && (!z || i != threshold.getAccessNetwork())) {
                Log.d(this.mTag, "satisfy " + threshold.toShortString() + " currentQuality:Unavailable");
                return true;
            }
            Log.d(this.mTag, "not satisfy " + threshold.toShortString() + " available:" + z);
            return false;
        }
        if (threshold.getAccessNetwork() != i) {
            return false;
        }
        int currentQuality = qualityMonitor.getCurrentQuality(threshold.getAccessNetwork(), threshold.getMeasurementType());
        boolean zIsMatching = threshold.isMatching(currentQuality);
        String str = this.mTag;
        if (zIsMatching) {
            Log.d(str, "satisfy " + threshold.toShortString() + " currentQuality:" + currentQuality);
            return true;
        }
        Log.d(str, "not satisfy " + threshold.toShortString() + " currentQuality:" + currentQuality);
        return false;
    }

    List findUnmatchedThresholds(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2) {
        ArrayList arrayList = new ArrayList();
        List list = this.mThresholds;
        if (list != null && !list.isEmpty()) {
            for (Threshold threshold : this.mThresholds) {
                if (threshold.getMeasurementType() != 128) {
                    int currentQuality = (threshold.getAccessNetwork() == 5 ? qualityMonitor : qualityMonitor2).getCurrentQuality(threshold.getAccessNetwork(), threshold.getMeasurementType());
                    boolean zIsMatching = threshold.isMatching(currentQuality);
                    String str = this.mTag;
                    if (zIsMatching) {
                        Log.d(str, "Threshold " + threshold.toShortString() + " is matched. current:" + currentQuality);
                    } else {
                        Log.d(str, "Threshold " + threshold.toShortString() + " is not matched. current:" + currentQuality);
                        arrayList.add(threshold);
                    }
                }
            }
        }
        return arrayList;
    }

    boolean hasWifiThresholdWithoutCellularCondition() {
        List list = this.mThresholds;
        if (list != null && !list.isEmpty()) {
            boolean z = false;
            boolean z2 = false;
            for (Threshold threshold : this.mThresholds) {
                if (threshold.getMeasurementType() == 1 && threshold.getAccessNetwork() == 5) {
                    z = true;
                }
                if (threshold.getMeasurementType() == 128 && threshold.getThreshold() == 0 && threshold.getAccessNetwork() != 5) {
                    z2 = true;
                }
            }
            if (z && z2) {
                return true;
            }
        }
        return false;
    }

    List getThresholds(int i) {
        ArrayList arrayList = new ArrayList();
        for (Threshold threshold : this.mThresholds) {
            if (threshold.getAccessNetwork() == i) {
                arrayList.add(threshold);
            }
        }
        return arrayList;
    }

    String toShortString() {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        List list = this.mThresholds;
        if (list != null && list.size() > 0) {
            Iterator it = this.mThresholds.iterator();
            while (it.hasNext()) {
                sb.append(((Threshold) it.next()).toShortString());
                sb.append(",");
            }
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        sb.append(")");
        return sb.toString();
    }

    boolean identicalThreshold(List list) {
        List list2 = this.mThresholds;
        if (list2 == list) {
            return true;
        }
        if (list2 == null || list == null || list2.size() != list.size()) {
            return false;
        }
        for (Threshold threshold : this.mThresholds) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                if (threshold.identicalThreshold((Threshold) it.next())) {
                }
            }
            return false;
        }
        return true;
    }
}
