package com.android.imsstack.enabler.mtc;

/* JADX INFO: loaded from: classes.dex */
public final class MtcCallInfo {
    private final CallInfo mCallInfo;

    public MtcCallInfo(int i, int i2, boolean z) {
        this.mCallInfo = new CallInfo(i, i2, z);
    }

    public MtcCallInfo(CallInfo callInfo) {
        this.mCallInfo = callInfo;
    }

    public void copyFrom(CallInfo callInfo) {
        CallInfo callInfo2 = this.mCallInfo;
        callInfo2.serviceType = callInfo.serviceType;
        callInfo2.callType = callInfo.callType;
        callInfo2.emergencyType = callInfo.emergencyType;
        callInfo2.offline = callInfo.offline;
        callInfo2.ussi = callInfo.ussi;
        callInfo2.isConf = callInfo.isConf;
        callInfo2.enabledConf = callInfo.enabledConf;
        callInfo2.confSub = callInfo.confSub;
        callInfo2.rttCapable = callInfo.rttCapable;
        callInfo2.videoCapable = callInfo.videoCapable;
    }

    public CallInfo getCallInfo() {
        return this.mCallInfo;
    }

    public int getServiceType() {
        return getServiceType(this.mCallInfo);
    }

    public int getCallType() {
        return getCallType(this.mCallInfo);
    }

    public boolean isUssi() {
        return isUssi(this.mCallInfo);
    }

    public boolean isConference() {
        return isConference(this.mCallInfo);
    }

    public boolean isConferenceAvailable() {
        return isConferenceAvailable(this.mCallInfo);
    }

    public boolean isConferenceEventSupported() {
        return isConferenceEventSupported(this.mCallInfo);
    }

    public boolean isRttCapable() {
        return isRttCapable(this.mCallInfo);
    }

    public void setCallType(int i) {
        setCallType(this.mCallInfo, i);
    }

    public void setConference(boolean z) {
        setConference(this.mCallInfo, z);
    }

    public void setConferenceAvailable(boolean z) {
        setConferenceAvailable(this.mCallInfo, z);
    }

    public static int getServiceType(CallInfo callInfo) {
        return callInfo.serviceType;
    }

    public static int getCallType(CallInfo callInfo) {
        return callInfo.callType;
    }

    public static int getRatType(CallInfo callInfo) {
        return callInfo.ratType;
    }

    public static boolean isUssi(CallInfo callInfo) {
        return callInfo.ussi;
    }

    public static boolean isConference(CallInfo callInfo) {
        return callInfo.isConf;
    }

    public static boolean isConferenceAvailable(CallInfo callInfo) {
        return callInfo.enabledConf;
    }

    public static boolean isConferenceEventSupported(CallInfo callInfo) {
        return callInfo.confSub;
    }

    public static boolean isRttCapable(CallInfo callInfo) {
        return callInfo.rttCapable;
    }

    public static boolean isVideoCapable(CallInfo callInfo) {
        return callInfo.videoCapable;
    }

    public static boolean isCrossSim(CallInfo callInfo) {
        return callInfo.crossSim;
    }

    public static void setCallType(CallInfo callInfo, int i) {
        callInfo.callType = i;
    }

    public static void setConference(CallInfo callInfo, boolean z) {
        callInfo.isConf = z;
    }

    public static void setConferenceAvailable(CallInfo callInfo, boolean z) {
        callInfo.enabledConf = z;
    }
}
