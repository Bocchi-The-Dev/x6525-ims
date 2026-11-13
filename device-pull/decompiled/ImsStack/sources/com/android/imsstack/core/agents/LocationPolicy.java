package com.android.imsstack.core.agents;

import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class LocationPolicy {
    private int mPolicy = 0;
    private int mDefaultUpdateInterval = 600;
    private int mSearchDurationNlp = 20;
    private int mSearchDurationGps = 30;
    private int mSearchDurationFlp = 30;
    private int mDefaultAddressResolutionTime = 2000;
    private int mFixedUpdateInterval = 0;
    private long mValidityPeriod = 0;
    private int mCachedAddressTolerableDistance = 0;
    private long mAddressValidityPeriod = 0;
    private int mRecentLocationValidPeriod = 120;
    private String mShape = "Circle";

    public LocationPolicy() {
    }

    public LocationPolicy(LocationPolicy locationPolicy) {
        Objects.requireNonNull(locationPolicy, "lp must not be null");
        set(locationPolicy);
    }

    public void reset() {
        this.mPolicy = 0;
        this.mDefaultUpdateInterval = 600;
        this.mSearchDurationNlp = 20;
        this.mSearchDurationGps = 30;
        this.mSearchDurationFlp = 30;
        this.mDefaultAddressResolutionTime = 2000;
        this.mFixedUpdateInterval = 0;
        this.mValidityPeriod = 0L;
        this.mAddressValidityPeriod = 0L;
        this.mCachedAddressTolerableDistance = 0;
        this.mRecentLocationValidPeriod = 120;
        this.mShape = "Circle";
    }

    public void set(LocationPolicy locationPolicy) {
        Objects.requireNonNull(locationPolicy, "lp must not be null");
        this.mPolicy = locationPolicy.mPolicy;
        this.mDefaultUpdateInterval = locationPolicy.mDefaultUpdateInterval;
        this.mSearchDurationNlp = locationPolicy.mSearchDurationNlp;
        this.mSearchDurationGps = locationPolicy.mSearchDurationGps;
        this.mSearchDurationFlp = locationPolicy.mSearchDurationFlp;
        this.mDefaultAddressResolutionTime = locationPolicy.mDefaultAddressResolutionTime;
        this.mFixedUpdateInterval = locationPolicy.mFixedUpdateInterval;
        this.mValidityPeriod = locationPolicy.mValidityPeriod;
        this.mAddressValidityPeriod = locationPolicy.mAddressValidityPeriod;
        this.mCachedAddressTolerableDistance = locationPolicy.mCachedAddressTolerableDistance;
        this.mRecentLocationValidPeriod = locationPolicy.mRecentLocationValidPeriod;
        this.mShape = locationPolicy.mShape;
    }

    public boolean hasPolicy(int i) {
        return (this.mPolicy & i) == i;
    }

    public void setPolicy(int i) {
        this.mPolicy = i | this.mPolicy;
    }

    public int getDefaultUpdateInterval() {
        return this.mDefaultUpdateInterval;
    }

    public void setDefaultUpdateInterval(int i) {
        this.mDefaultUpdateInterval = i;
    }

    public int getSearchDurationForNlp() {
        return this.mSearchDurationNlp;
    }

    public int getSearchDurationForGps() {
        return this.mSearchDurationGps;
    }

    public void setSearchDurationForGps(int i) {
        this.mSearchDurationGps = i;
    }

    public int getSearchDurationForFlp() {
        return this.mSearchDurationFlp;
    }

    public int getFixedUpdateInterval() {
        return this.mFixedUpdateInterval;
    }

    public long getValidityPeriod() {
        return this.mValidityPeriod;
    }

    public void setValidityPeriod(long j) {
        this.mValidityPeriod = j;
    }

    public long getAddressValidityPeriod() {
        return this.mAddressValidityPeriod;
    }

    public void setAddressValidityPeriod(long j) {
        this.mAddressValidityPeriod = j;
    }

    public int getAddressTolerableDistance() {
        return this.mCachedAddressTolerableDistance;
    }

    public void setAddressTolerableDistance(int i) {
        this.mCachedAddressTolerableDistance = i;
    }

    public int getDefaultAddressResolutionTime() {
        return this.mDefaultAddressResolutionTime;
    }

    public void setDefaultAddressResolutionTime(int i) {
        this.mDefaultAddressResolutionTime = i;
    }

    public int getRecentLocationValidPeriod() {
        return this.mRecentLocationValidPeriod;
    }

    public String getShape() {
        return this.mShape;
    }

    public void setShape(String str) {
        this.mShape = str;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof LocationPolicy)) {
            return false;
        }
        LocationPolicy locationPolicy = (LocationPolicy) obj;
        return this.mPolicy == locationPolicy.mPolicy && this.mDefaultUpdateInterval == locationPolicy.mDefaultUpdateInterval && this.mSearchDurationNlp == locationPolicy.mSearchDurationNlp && this.mSearchDurationGps == locationPolicy.mSearchDurationGps && this.mSearchDurationFlp == locationPolicy.mSearchDurationFlp && this.mDefaultAddressResolutionTime == locationPolicy.mDefaultAddressResolutionTime && this.mFixedUpdateInterval == locationPolicy.mFixedUpdateInterval && this.mValidityPeriod == locationPolicy.mValidityPeriod && this.mCachedAddressTolerableDistance == locationPolicy.mCachedAddressTolerableDistance && this.mAddressValidityPeriod == locationPolicy.mAddressValidityPeriod && this.mRecentLocationValidPeriod == locationPolicy.mRecentLocationValidPeriod && Objects.equals(this.mShape, locationPolicy.mShape);
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mPolicy), Integer.valueOf(this.mDefaultUpdateInterval), Integer.valueOf(this.mSearchDurationNlp), Integer.valueOf(this.mSearchDurationGps), Integer.valueOf(this.mSearchDurationFlp), Integer.valueOf(this.mDefaultAddressResolutionTime), Integer.valueOf(this.mFixedUpdateInterval), Long.valueOf(this.mValidityPeriod), Integer.valueOf(this.mCachedAddressTolerableDistance), Long.valueOf(this.mAddressValidityPeriod), Integer.valueOf(this.mRecentLocationValidPeriod), this.mShape);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("LocationPolicy: [ ");
        sb.append("policy=" + Integer.toHexString(this.mPolicy));
        sb.append(", defaultUpdateInterval=" + this.mDefaultUpdateInterval);
        sb.append(", searchDurationNlp=" + this.mSearchDurationNlp);
        sb.append(", searchDurationGps=" + this.mSearchDurationGps);
        sb.append(", searchDurationFlp=" + this.mSearchDurationFlp);
        sb.append(", fixedUpdateInterval=" + this.mFixedUpdateInterval);
        sb.append(", validityPeriod=" + this.mValidityPeriod);
        sb.append(", addressValidityPeriod=" + this.mAddressValidityPeriod);
        sb.append(", cachedAddressTolerableDistance=" + this.mCachedAddressTolerableDistance);
        sb.append(", mDefaultAddressResolutionTime=" + this.mDefaultAddressResolutionTime);
        sb.append(", mRecentLocationValidPeriod=" + this.mRecentLocationValidPeriod);
        sb.append(", mShape=" + this.mShape);
        sb.append(" ]");
        return sb.toString();
    }
}
