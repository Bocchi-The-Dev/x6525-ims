package com.google.android.iwlan;

/* JADX INFO: loaded from: classes.dex */
final class AutoValue_ErrorPolicyManager_NonIkeProtocolErrorCause extends ErrorPolicyManager.NonIkeProtocolErrorCause {
    private final int iwlanErrorType;

    AutoValue_ErrorPolicyManager_NonIkeProtocolErrorCause(int i) {
        this.iwlanErrorType = i;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.ErrorCause
    public int iwlanErrorType() {
        return this.iwlanErrorType;
    }

    public String toString() {
        return "NonIkeProtocolErrorCause{iwlanErrorType=" + this.iwlanErrorType + "}";
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        return (obj instanceof ErrorPolicyManager.NonIkeProtocolErrorCause) && this.iwlanErrorType == ((ErrorPolicyManager.NonIkeProtocolErrorCause) obj).iwlanErrorType();
    }

    public int hashCode() {
        return this.iwlanErrorType ^ 1000003;
    }
}
