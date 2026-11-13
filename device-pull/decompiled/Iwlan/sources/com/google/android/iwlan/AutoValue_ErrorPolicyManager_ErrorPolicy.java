package com.google.android.iwlan;

import java.util.List;
import java.util.Optional;

/* JADX INFO: loaded from: classes.dex */
final class AutoValue_ErrorPolicyManager_ErrorPolicy extends ErrorPolicyManager.ErrorPolicy {
    private final List errorDetails;
    private final int errorType;
    private final Optional handoverAttemptCount;
    private final boolean infiniteRetriesWithLastRetryTime;
    private final Optional numAttemptsPerFqdn;
    private final List retryArray;
    private final List unthrottlingEvents;

    private AutoValue_ErrorPolicyManager_ErrorPolicy(int i, List list, List list2, boolean z, List list3, Optional optional, Optional optional2) {
        this.errorType = i;
        this.errorDetails = list;
        this.retryArray = list2;
        this.infiniteRetriesWithLastRetryTime = z;
        this.unthrottlingEvents = list3;
        this.numAttemptsPerFqdn = optional;
        this.handoverAttemptCount = optional2;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    int errorType() {
        return this.errorType;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    List errorDetails() {
        return this.errorDetails;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    List retryArray() {
        return this.retryArray;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    boolean infiniteRetriesWithLastRetryTime() {
        return this.infiniteRetriesWithLastRetryTime;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    List unthrottlingEvents() {
        return this.unthrottlingEvents;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    Optional numAttemptsPerFqdn() {
        return this.numAttemptsPerFqdn;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy
    Optional handoverAttemptCount() {
        return this.handoverAttemptCount;
    }

    public String toString() {
        return "ErrorPolicy{errorType=" + this.errorType + ", errorDetails=" + this.errorDetails + ", retryArray=" + this.retryArray + ", infiniteRetriesWithLastRetryTime=" + this.infiniteRetriesWithLastRetryTime + ", unthrottlingEvents=" + this.unthrottlingEvents + ", numAttemptsPerFqdn=" + this.numAttemptsPerFqdn + ", handoverAttemptCount=" + this.handoverAttemptCount + "}";
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof ErrorPolicyManager.ErrorPolicy) {
            ErrorPolicyManager.ErrorPolicy errorPolicy = (ErrorPolicyManager.ErrorPolicy) obj;
            if (this.errorType == errorPolicy.errorType() && this.errorDetails.equals(errorPolicy.errorDetails()) && this.retryArray.equals(errorPolicy.retryArray()) && this.infiniteRetriesWithLastRetryTime == errorPolicy.infiniteRetriesWithLastRetryTime() && this.unthrottlingEvents.equals(errorPolicy.unthrottlingEvents()) && this.numAttemptsPerFqdn.equals(errorPolicy.numAttemptsPerFqdn()) && this.handoverAttemptCount.equals(errorPolicy.handoverAttemptCount())) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.handoverAttemptCount.hashCode() ^ ((((((((((((this.errorType ^ 1000003) * 1000003) ^ this.errorDetails.hashCode()) * 1000003) ^ this.retryArray.hashCode()) * 1000003) ^ (this.infiniteRetriesWithLastRetryTime ? 1231 : 1237)) * 1000003) ^ this.unthrottlingEvents.hashCode()) * 1000003) ^ this.numAttemptsPerFqdn.hashCode()) * 1000003);
    }

    final class Builder extends ErrorPolicyManager.ErrorPolicy.Builder {
        private List errorDetails;
        private int errorType;
        private boolean infiniteRetriesWithLastRetryTime;
        private List retryArray;
        private byte set$0;
        private List unthrottlingEvents;
        private Optional numAttemptsPerFqdn = Optional.empty();
        private Optional handoverAttemptCount = Optional.empty();

        Builder() {
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setErrorType(int i) {
            this.errorType = i;
            this.set$0 = (byte) (this.set$0 | 1);
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setErrorDetails(List list) {
            if (list == null) {
                throw new NullPointerException("Null errorDetails");
            }
            this.errorDetails = list;
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setRetryArray(List list) {
            if (list == null) {
                throw new NullPointerException("Null retryArray");
            }
            this.retryArray = list;
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setInfiniteRetriesWithLastRetryTime(boolean z) {
            this.infiniteRetriesWithLastRetryTime = z;
            this.set$0 = (byte) (this.set$0 | 2);
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setUnthrottlingEvents(List list) {
            if (list == null) {
                throw new NullPointerException("Null unthrottlingEvents");
            }
            this.unthrottlingEvents = list;
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setNumAttemptsPerFqdn(Integer num) {
            this.numAttemptsPerFqdn = Optional.of(num);
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy.Builder setHandoverAttemptCount(Integer num) {
            this.handoverAttemptCount = Optional.of(num);
            return this;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorPolicy.Builder
        ErrorPolicyManager.ErrorPolicy build() {
            if (this.set$0 != 3 || this.errorDetails == null || this.retryArray == null || this.unthrottlingEvents == null) {
                StringBuilder sb = new StringBuilder();
                if ((this.set$0 & 1) == 0) {
                    sb.append(" errorType");
                }
                if (this.errorDetails == null) {
                    sb.append(" errorDetails");
                }
                if (this.retryArray == null) {
                    sb.append(" retryArray");
                }
                if ((this.set$0 & 2) == 0) {
                    sb.append(" infiniteRetriesWithLastRetryTime");
                }
                if (this.unthrottlingEvents == null) {
                    sb.append(" unthrottlingEvents");
                }
                throw new IllegalStateException("Missing required properties:" + ((Object) sb));
            }
            return new AutoValue_ErrorPolicyManager_ErrorPolicy(this.errorType, this.errorDetails, this.retryArray, this.infiniteRetriesWithLastRetryTime, this.unthrottlingEvents, this.numAttemptsPerFqdn, this.handoverAttemptCount);
        }
    }
}
