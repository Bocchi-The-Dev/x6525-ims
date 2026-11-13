package com.android.telephony.qns;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
class Threshold {
    private static final AtomicInteger sTid = new AtomicInteger();
    private int mAccessNetwork;
    private int mGroupId;
    private int mMatchType;
    private int mMeasurementType;
    private int mThreshold;
    private int mThresholdId;
    private int mWaitTime;

    Threshold(int i, int i2, int i3, int i4, int i5) {
        this.mThresholdId = sTid.getAndIncrement();
        this.mGroupId = -1;
        this.mAccessNetwork = i;
        this.mMeasurementType = i2;
        this.mThreshold = i3;
        this.mMatchType = i4;
        this.mWaitTime = i5;
    }

    private Threshold(int i, int i2, Threshold threshold) {
        this.mThresholdId = i;
        this.mGroupId = i2;
        this.mAccessNetwork = threshold.mAccessNetwork;
        this.mMeasurementType = threshold.mMeasurementType;
        this.mThreshold = threshold.mThreshold;
        this.mMatchType = threshold.mMatchType;
        this.mWaitTime = threshold.mWaitTime;
    }

    Threshold copy() {
        return new Threshold(this.mThresholdId, this.mGroupId, this);
    }

    int getGroupId() {
        return this.mGroupId;
    }

    void setGroupId(int i) {
        this.mGroupId = i;
    }

    int getAccessNetwork() {
        return this.mAccessNetwork;
    }

    int getMeasurementType() {
        return this.mMeasurementType;
    }

    int getThreshold() {
        return this.mThreshold;
    }

    void setThreshold(int i) {
        this.mThreshold = i;
    }

    int getMatchType() {
        return this.mMatchType;
    }

    int getWaitTime() {
        return this.mWaitTime;
    }

    boolean isMatching(int i) {
        if (i != Integer.MAX_VALUE) {
            int i2 = this.mMatchType;
            if (i2 != 0) {
                if (i2 != 1) {
                    return i2 == 2 && this.mThreshold >= i;
                }
                return this.mThreshold <= i;
            }
            if (this.mThreshold == i) {
                return true;
            }
        }
        return false;
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Threshold)) {
            return false;
        }
        Threshold threshold = (Threshold) obj;
        return this.mThresholdId == threshold.mThresholdId && this.mGroupId == threshold.mGroupId && this.mAccessNetwork == threshold.mAccessNetwork && this.mMeasurementType == threshold.mMeasurementType && this.mThreshold == threshold.mThreshold && this.mMatchType == threshold.mMatchType && this.mWaitTime == threshold.mWaitTime;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mThresholdId), Integer.valueOf(this.mGroupId), Integer.valueOf(this.mAccessNetwork), Integer.valueOf(this.mMeasurementType), Integer.valueOf(this.mThreshold), Integer.valueOf(this.mMatchType), Integer.valueOf(this.mWaitTime));
    }

    public String toString() {
        return "Threshold {thresholdId=" + this.mThresholdId + ", groupId=" + this.mGroupId + ", accessNetwork=" + this.mAccessNetwork + ", measurementType=" + this.mMeasurementType + ", threshold=" + this.mThreshold + ", matchType=" + this.mMatchType + ", waitTime=" + this.mWaitTime + '}';
    }

    String toShortString() {
        StringBuilder sb = new StringBuilder();
        sb.append(QnsConstants.accessNetworkTypeToString(this.mAccessNetwork));
        sb.append(".");
        int i = this.mMeasurementType;
        if (i != 128) {
            switch (i) {
                case 0:
                    sb.append("UNKNOWN");
                    break;
                case 1:
                    sb.append("RSSI");
                    break;
                case 2:
                    sb.append("RSSCP");
                    break;
                case 3:
                    sb.append("RSRP");
                    break;
                case 4:
                    sb.append("RSRQ");
                    break;
                case 5:
                    sb.append("RSSNR");
                    break;
                case 6:
                    sb.append("SSRSRP");
                    break;
                case 7:
                    sb.append("SSRSRQ");
                    break;
                case 8:
                    sb.append("SSSINR");
                    break;
                case 9:
                    sb.append("ECNO");
                    break;
            }
        } else {
            sb.append("AVAIL");
        }
        int i2 = this.mMatchType;
        if (i2 == 1) {
            sb.append(">=");
        } else if (i2 == 2) {
            sb.append("<=");
        } else if (i2 == 0) {
            sb.append("==");
        }
        sb.append(this.mThreshold);
        return sb.toString();
    }

    boolean identicalThreshold(Threshold threshold) {
        if (this == threshold) {
            return true;
        }
        return threshold != null && this.mAccessNetwork == threshold.mAccessNetwork && this.mMeasurementType == threshold.mMeasurementType && this.mThreshold == threshold.mThreshold && this.mMatchType == threshold.mMatchType && this.mWaitTime == threshold.mWaitTime;
    }
}
