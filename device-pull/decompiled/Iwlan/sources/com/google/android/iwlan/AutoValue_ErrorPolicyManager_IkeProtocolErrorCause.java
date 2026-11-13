package com.google.android.iwlan;

/* JADX INFO: loaded from: classes.dex */
final class AutoValue_ErrorPolicyManager_IkeProtocolErrorCause extends ErrorPolicyManager.IkeProtocolErrorCause {
    private final int ikeProtocolErrorType;

    AutoValue_ErrorPolicyManager_IkeProtocolErrorCause(int i) {
        this.ikeProtocolErrorType = i;
    }

    @Override // com.google.android.iwlan.ErrorPolicyManager.IkeProtocolErrorCause
    int ikeProtocolErrorType() {
        return this.ikeProtocolErrorType;
    }

    public String toString() {
        return "IkeProtocolErrorCause{ikeProtocolErrorType=" + this.ikeProtocolErrorType + "}";
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        return (obj instanceof ErrorPolicyManager.IkeProtocolErrorCause) && this.ikeProtocolErrorType == ((ErrorPolicyManager.IkeProtocolErrorCause) obj).ikeProtocolErrorType();
    }

    public int hashCode() {
        return this.ikeProtocolErrorType ^ 1000003;
    }
}
