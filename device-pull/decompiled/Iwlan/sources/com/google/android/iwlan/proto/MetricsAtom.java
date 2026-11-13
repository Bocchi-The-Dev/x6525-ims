package com.google.android.iwlan.proto;

import android.net.ipsec.ike.exceptions.IkeIOException;
import android.net.ipsec.ike.exceptions.IkeInternalException;
import android.util.Log;
import com.google.android.iwlan.IwlanError;
import com.google.android.iwlan.IwlanStatsLog;

/* JADX INFO: loaded from: classes.dex */
public class MetricsAtom {
    public static int INVALID_MESSAGE_ID = -1;
    private int mApnType;
    private int mDataCallFailCause;
    private String mEpdgServerAddress;
    private int mEpdgServerSelectionDurationMillis;
    private int mErrorCountOfSameCause;
    private int mHandoverFailureMode;
    private int mIkeTunnelEstablishmentDurationMillis;
    private boolean mIsCellularRoaming;
    private boolean mIsHandover;
    private boolean mIsNetworkConnected;
    private boolean mIsNetworkValidated;
    private int mIwlanError;
    private String mIwlanErrorWrappedClassname;
    private String mIwlanErrorWrappedStackFirstFrame;
    private int mMessageId;
    private int mProcessingDurationMillis;
    private int mRetryDurationMillis;
    private int mSetupRequestResult;
    private int mSourceRat;
    private int mTransportType;
    private int mTriggerReason;
    private int mTunnelState;
    private int mValidationDurationMills;
    private int mValidationResult;
    private long mValidationStartTimeMills;
    private int mValidationTransportType;
    private boolean mValidationTriggered;
    private int mWifiSignalValue;

    public void setMessageId(int i) {
        this.mMessageId = i;
    }

    public void setApnType(int i) {
        this.mApnType = i;
    }

    public void setIsHandover(boolean z) {
        this.mIsHandover = z;
    }

    public void setEpdgServerAddress(String str) {
        this.mEpdgServerAddress = str;
    }

    public void setSourceRat(int i) {
        this.mSourceRat = i;
    }

    public void setIsCellularRoaming(boolean z) {
        this.mIsCellularRoaming = z;
    }

    public void setIsNetworkConnected(boolean z) {
        this.mIsNetworkConnected = z;
    }

    public void setTransportType(int i) {
        this.mTransportType = i;
    }

    public void setSetupRequestResult(int i) {
        this.mSetupRequestResult = i;
    }

    public void setIwlanError(int i) {
        this.mIwlanError = i;
    }

    public void setDataCallFailCause(int i) {
        this.mDataCallFailCause = i;
    }

    public void setProcessingDurationMillis(int i) {
        this.mProcessingDurationMillis = i;
    }

    public void setEpdgServerSelectionDurationMillis(int i) {
        this.mEpdgServerSelectionDurationMillis = i;
    }

    public void setIkeTunnelEstablishmentDurationMillis(int i) {
        this.mIkeTunnelEstablishmentDurationMillis = i;
    }

    public void setHandoverFailureMode(int i) {
        this.mHandoverFailureMode = i;
    }

    public void setRetryDurationMillis(int i) {
        this.mRetryDurationMillis = i;
    }

    public void setWifiSignalValue(int i) {
        this.mWifiSignalValue = i;
    }

    public void setIwlanErrorWrappedClassnameAndStack(IwlanError iwlanError) {
        Throwable exception = iwlanError.getException();
        if ((exception instanceof IkeInternalException) || (exception instanceof IkeIOException)) {
            exception = exception.getCause();
        }
        if (exception == null) {
            this.mIwlanErrorWrappedClassname = null;
            this.mIwlanErrorWrappedStackFirstFrame = null;
        } else {
            this.mIwlanErrorWrappedClassname = exception.getClass().getCanonicalName();
            StackTraceElement[] stackTrace = exception.getStackTrace();
            this.mIwlanErrorWrappedStackFirstFrame = stackTrace.length != 0 ? stackTrace[0].toString() : null;
        }
    }

    public void setErrorCountOfSameCause(int i) {
        this.mErrorCountOfSameCause = i;
    }

    public void setIsNetworkValidated(boolean z) {
        this.mIsNetworkValidated = z;
    }

    public void setTriggerReason(int i) {
        this.mTriggerReason = i;
    }

    public int getTriggerReason() {
        return this.mTriggerReason;
    }

    public void setValidationResult(int i) {
        this.mValidationResult = i;
    }

    public int getValidationResult() {
        return this.mValidationResult;
    }

    public void setValidationTransportType(int i) {
        this.mValidationTransportType = i;
    }

    public int getValidationTransportType() {
        return this.mValidationTransportType;
    }

    public void setValidationDurationMills(int i) {
        this.mValidationDurationMills = i;
    }

    public int getValidationDurationMills() {
        return this.mValidationDurationMills;
    }

    public void setValidationStartTimeMills(long j) {
        this.mValidationStartTimeMills = j;
    }

    public long getValidationStartTimeMills() {
        return this.mValidationStartTimeMills;
    }

    public boolean getValidationTriggered() {
        return this.mValidationTriggered;
    }

    public void setValidationTriggered(boolean z) {
        this.mValidationTriggered = z;
    }

    public void sendMetricsData() {
        int i = this.mMessageId;
        if (i == 519) {
            Log.d("IwlanMetrics", "Send metrics data IWLAN_SETUP_DATA_CALL_RESULT_REPORTED");
            IwlanStatsLog.write(this.mMessageId, this.mApnType, this.mIsHandover, this.mEpdgServerAddress, this.mSourceRat, this.mIsCellularRoaming, this.mIsNetworkConnected, this.mTransportType, this.mSetupRequestResult, this.mIwlanError, this.mDataCallFailCause, this.mProcessingDurationMillis, this.mEpdgServerSelectionDurationMillis, this.mIkeTunnelEstablishmentDurationMillis, this.mTunnelState, this.mHandoverFailureMode, this.mRetryDurationMillis, this.mIwlanErrorWrappedClassname, this.mIwlanErrorWrappedStackFirstFrame, this.mErrorCountOfSameCause, this.mIsNetworkValidated);
            return;
        }
        if (i == 520) {
            Log.d("IwlanMetrics", "Send metrics data IWLAN_PDN_DISCONNECTED_REASON_REPORTED");
            IwlanStatsLog.write(this.mMessageId, this.mDataCallFailCause, this.mIsNetworkConnected, this.mTransportType, this.mWifiSignalValue);
        } else if (i == 923) {
            Log.d("IwlanMetrics", "Send metrics data IWLAN_UNDERLYING_NETWORK_VALIDATION_RESULT_REPORTED");
            IwlanStatsLog.write(this.mMessageId, this.mTriggerReason, this.mValidationResult, this.mValidationTransportType, this.mValidationDurationMills, this.mValidationTriggered);
        } else {
            Log.d("IwlanMetrics", "Invalid Message ID: " + this.mMessageId);
        }
    }
}
