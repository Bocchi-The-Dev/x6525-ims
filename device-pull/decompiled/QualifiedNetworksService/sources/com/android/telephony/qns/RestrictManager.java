package com.android.telephony.qns;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import android.util.Pair;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
class RestrictManager {
    static final int GUARDING_TIMER_HANDOVER_INIT = 30000;
    private QnsCallStatusTracker.ActiveCallTracker mActiveCallTracker;
    private int mCallState;
    int mCellularAccessNetwork;
    int mCellularCoverage;
    private CellularNetworkStatusTracker mCellularNetworkStatusTracker;
    private int mCounterForIwlanRestrictionInCall;
    private DataConnectionStatusTracker mDataConnectionStatusTracker;
    private int mFallbackCounterOnDataConnectionFail;
    Handler mHandler;
    private int mImsCallType;
    private int mLastDataConnectionTransportType;
    private final String mLogTag;
    private int mNetCapability;
    private QnsCallStatusTracker mQnsCallStatusTracker;
    private QnsCarrierConfigManager mQnsCarrierConfigManager;
    private QnsEventDispatcher mQnsEventDispatcher;
    private QnsImsManager mQnsImsManager;
    private QnsMetrics mQnsMetrics;
    private QnsTimer mQnsTimer;
    QnsRegistrant mRestrictInfoRegistrant;
    private int mRetryCounterOnDataConnectionFail;
    private int mSlotId;
    private QnsTelephonyListener mTelephonyListener;
    private int mWfcPreference;
    private int mWfcRoamingPreference;
    private WifiBackhaulMonitor mWifiBackhaulMonitor;
    static final Map sReleaseEventMap = Map.ofEntries(Map.entry(1, new int[]{1, 3}), Map.entry(5, new int[]{4, 2}), Map.entry(6, new int[]{4}), Map.entry(8, new int[]{1, 5}), Map.entry(9, new int[]{1, 2, 3, 5}), Map.entry(10, new int[]{1, 2, 5}));
    private static final int[] ignorableRestrictionsOnSingleRat = {1, 2, 5, 6, 8, 9, 10};
    private final boolean mDebugFlag = true;
    private int mTransportType = -1;
    private int mLastEvaluatedTransportType = -1;
    private boolean mIsRttStatusCheckRegistered = false;
    private int mFallbackTimerId = -1;
    private boolean mIsTimerRunningOnDataConnectionFail = false;
    private Pair mDeferredThrottlingEvent = null;
    private Map mRestrictInfos = new ConcurrentHashMap();
    private Map mRestrictionTimers = new ConcurrentHashMap();

    class RestrictManagerHandler extends Handler {
        RestrictManagerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(RestrictManager.this.mLogTag, "handleMessage : " + message.what);
            int i = message.what;
            if (i != 3 && i != 6) {
                if (i == 3006) {
                    int iIntValue = ((Integer) ((QnsAsyncResult) message.obj).mResult).intValue();
                    Log.d(RestrictManager.this.mLogTag, "EVENT_LOW_RTP_QUALITY_REPORTED reason: " + iIntValue);
                    RestrictManager.this.onLowRtpQualityEvent(iIntValue);
                    return;
                }
                switch (i) {
                    case 8:
                        break;
                    case 9:
                        RestrictManager.this.onWfcModeChanged(0, 0);
                        break;
                    case 10:
                        RestrictManager.this.onWfcModeChanged(1, 0);
                        break;
                    case 11:
                        RestrictManager.this.onWfcModeChanged(2, 0);
                        break;
                    default:
                        switch (i) {
                            case 14:
                                RestrictManager.this.onWfcModeChanged(0, 1);
                                break;
                            case 15:
                                RestrictManager.this.onWfcModeChanged(1, 1);
                                break;
                            case 16:
                                RestrictManager.this.onWfcModeChanged(2, 1);
                                break;
                            default:
                                switch (i) {
                                    case 3001:
                                        RestrictManager.this.onDataConnectionChanged((DataConnectionStatusTracker.DataConnectionChangedInfo) ((QnsAsyncResult) message.obj).mResult);
                                        break;
                                    case 3002:
                                        int iIntValue2 = ((Integer) ((QnsAsyncResult) message.obj).mResult).intValue();
                                        RestrictManager restrictManager = RestrictManager.this;
                                        restrictManager.onCallStateChanged(iIntValue2, restrictManager.mTransportType, RestrictManager.this.mCellularAccessNetwork);
                                        break;
                                    case 3003:
                                        RestrictManager.this.onSrvccStateChanged(((Integer) ((QnsAsyncResult) message.obj).mResult).intValue());
                                        break;
                                    case 3004:
                                        RestrictManager.this.onImsRegistrationStateChanged((QnsImsManager.ImsRegistrationState) ((QnsAsyncResult) message.obj).mResult);
                                        break;
                                    default:
                                        switch (i) {
                                            case 3008:
                                                int i2 = message.arg1;
                                                Restriction restriction = (Restriction) message.obj;
                                                Log.d(RestrictManager.this.mLogTag, "EVENT_RELEASE_RESTRICTION : " + QnsConstants.transportTypeToString(i2) + " " + RestrictManager.restrictTypeToString(restriction.mRestrictType));
                                                if (restriction == ((RestrictInfo) RestrictManager.this.mRestrictInfos.get(Integer.valueOf(i2))).getRestrictionMap().get(Integer.valueOf(restriction.mRestrictType))) {
                                                    RestrictManager.this.releaseRestriction(i2, restriction.mRestrictType);
                                                    RestrictManager.this.mQnsTimer.unregisterTimer(((Integer) RestrictManager.this.mRestrictionTimers.getOrDefault(restriction, -1)).intValue());
                                                    RestrictManager.this.mRestrictionTimers.remove(restriction);
                                                }
                                                break;
                                            case 3009:
                                                Log.d(RestrictManager.this.mLogTag, "Initial Data Connection fail timer expired" + RestrictManager.this.mIsTimerRunningOnDataConnectionFail);
                                                RestrictManager.this.mQnsTimer.unregisterTimer(RestrictManager.this.mFallbackTimerId);
                                                if (RestrictManager.this.mIsTimerRunningOnDataConnectionFail) {
                                                    RestrictManager.this.fallbackToOtherTransportOnDataConnectionFail(message.arg1);
                                                }
                                                break;
                                            case 3010:
                                                if (!((Boolean) ((QnsAsyncResult) message.obj).mResult).booleanValue()) {
                                                    Log.d(RestrictManager.this.mLogTag, "Rtt check status received:Fail");
                                                    RestrictManager.this.onWlanRttFail();
                                                }
                                                break;
                                        }
                                        break;
                                }
                                break;
                        }
                        break;
                }
                return;
            }
            if (RestrictManager.this.mFallbackCounterOnDataConnectionFail > 0) {
                Log.d(RestrictManager.this.mLogTag, "Reset Fallback Counter on APM On/WFC off/Wifi Off");
                RestrictManager.this.mFallbackCounterOnDataConnectionFail = 0;
            }
            if (RestrictManager.this.mNetCapability == 4 && RestrictManager.this.hasRestrictionType(2, 10)) {
                RestrictManager.this.releaseRestriction(2, 10);
            }
        }
    }

    class LowRtpQualityRestriction extends Restriction {
        private int mReason;

        LowRtpQualityRestriction(RestrictManager restrictManager, int i, int[] iArr, long j, int i2) {
            super(i, iArr, j);
            this.mReason = i2;
        }

        int getReason() {
            return this.mReason;
        }
    }

    class Restriction {
        final ArrayList mReleaseEventList;
        long mReleaseTime;
        private final int mRestrictType;

        Restriction(int i, int[] iArr, long j) {
            this.mRestrictType = i;
            if (j == 0) {
                this.mReleaseTime = 0L;
            } else {
                long jElapsedRealtime = j + SystemClock.elapsedRealtime();
                this.mReleaseTime = jElapsedRealtime;
                if (j > 0 && jElapsedRealtime < 0) {
                    this.mReleaseTime = Long.MAX_VALUE;
                }
            }
            if (iArr != null && iArr.length > 0) {
                this.mReleaseEventList = new ArrayList();
                for (int i2 : iArr) {
                    this.mReleaseEventList.add(Integer.valueOf(i2));
                }
                return;
            }
            this.mReleaseEventList = null;
        }

        boolean needRelease(int i) {
            ArrayList arrayList = this.mReleaseEventList;
            if (arrayList == null) {
                return false;
            }
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                Object obj = arrayList.get(i2);
                i2++;
                if (i == ((Integer) obj).intValue()) {
                    return true;
                }
            }
            return false;
        }

        void updateRestrictTime(long j) {
            long jElapsedRealtime = SystemClock.elapsedRealtime() + j;
            this.mReleaseTime = jElapsedRealtime;
            if (j <= 0 || jElapsedRealtime >= 0) {
                return;
            }
            this.mReleaseTime = Long.MAX_VALUE;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public boolean isRestrictionExpired(long j) {
            long j2 = this.mReleaseTime;
            if (j2 == 0 || j2 - j >= 0) {
                return false;
            }
            Log.d(RestrictManager.this.mLogTag, RestrictManager.restrictTypeToString(this.mRestrictType) + " was expired.release time:" + this.mReleaseTime + ", now:" + j);
            return true;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[RESTRICTION type:");
            sb.append(RestrictManager.restrictTypeToString(this.mRestrictType));
            sb.append(" releaseEvents:( ");
            ArrayList arrayList = this.mReleaseEventList;
            if (arrayList != null) {
                int size = arrayList.size();
                int i = 0;
                while (i < size) {
                    Object obj = arrayList.get(i);
                    i++;
                    sb.append((Integer) obj);
                    sb.append(" ");
                }
            }
            sb.append(") remainedTimeMillis:");
            long j = this.mReleaseTime;
            if (j == 0) {
                sb.append("N/A");
            } else {
                sb.append(j - SystemClock.elapsedRealtime());
            }
            sb.append("]");
            return sb.toString();
        }
    }

    class RestrictInfo {
        private Map mRestrictionMap = new ConcurrentHashMap();
        private int mTransportMode;

        RestrictInfo(RestrictManager restrictManager, int i) {
            this.mTransportMode = i;
        }

        Map getRestrictionMap() {
            return this.mRestrictionMap;
        }

        boolean isRestricted() {
            checkUpExpirationTime();
            return this.mRestrictionMap.size() != 0;
        }

        private void checkUpExpirationTime() {
            if (this.mRestrictionMap.size() > 0) {
                final long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
                this.mRestrictionMap.entrySet().removeIf(new Predicate() { // from class: com.android.telephony.qns.RestrictManager$RestrictInfo$$ExternalSyntheticLambda0
                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        return ((RestrictManager.Restriction) ((Map.Entry) obj).getValue()).isRestrictionExpired(systemElapsedRealTime);
                    }
                });
            }
        }

        boolean hasRestrictionType(int i) {
            return this.mRestrictionMap.get(Integer.valueOf(i)) != null;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("RestrictInfo[");
            sb.append(QnsConstants.transportTypeToString(this.mTransportMode));
            sb.append("] : ");
            if (isRestricted()) {
                Iterator it = this.mRestrictionMap.values().iterator();
                while (it.hasNext()) {
                    sb.append(((Restriction) it.next()).toString());
                    sb.append(" ");
                }
            } else {
                sb.append("No restriction");
            }
            return sb.toString();
        }
    }

    RestrictManager(QnsComponents qnsComponents, Looper looper, int i, DataConnectionStatusTracker dataConnectionStatusTracker, int i2) {
        this.mRestrictInfos.put(1, new RestrictInfo(this, 1));
        this.mRestrictInfos.put(2, new RestrictInfo(this, 2));
        this.mSlotId = i2;
        this.mLogTag = RestrictManager.class.getSimpleName() + "_" + this.mSlotId + "_" + QnsUtils.getNameOfNetCapability(i);
        this.mTelephonyListener = qnsComponents.getQnsTelephonyListener(this.mSlotId);
        this.mQnsEventDispatcher = qnsComponents.getQnsEventDispatcher(this.mSlotId);
        this.mQnsCarrierConfigManager = qnsComponents.getQnsCarrierConfigManager(this.mSlotId);
        this.mQnsTimer = qnsComponents.getQnsTimer();
        this.mHandler = new RestrictManagerHandler(looper);
        this.mNetCapability = i;
        this.mDataConnectionStatusTracker = dataConnectionStatusTracker;
        this.mQnsCallStatusTracker = qnsComponents.getQnsCallStatusTracker(this.mSlotId);
        this.mActiveCallTracker = qnsComponents.getQnsCallStatusTracker(this.mSlotId).getActiveCallTracker();
        this.mQnsMetrics = qnsComponents.getQnsMetrics();
        this.mDataConnectionStatusTracker.registerDataConnectionStatusChanged(this.mHandler, 3001);
        if (this.mNetCapability == 4) {
            this.mTelephonyListener.registerCallStateListener(this.mHandler, 3002, null, true);
            this.mTelephonyListener.registerSrvccStateListener(this.mHandler, 3003, null);
        }
        if (this.mNetCapability == 4) {
            QnsImsManager qnsImsManager = qnsComponents.getQnsImsManager(this.mSlotId);
            this.mQnsImsManager = qnsImsManager;
            qnsImsManager.registerImsRegistrationStatusChanged(this.mHandler, 3004);
            this.mWifiBackhaulMonitor = qnsComponents.getWifiBackhaulMonitor(this.mSlotId);
        }
        this.mWfcPreference = QnsUtils.getWfcMode(qnsComponents.getQnsImsManager(this.mSlotId), false);
        this.mWfcRoamingPreference = QnsUtils.getWfcMode(qnsComponents.getQnsImsManager(this.mSlotId), true);
        ArrayList arrayList = new ArrayList();
        arrayList.add(9);
        arrayList.add(10);
        arrayList.add(11);
        arrayList.add(14);
        arrayList.add(15);
        arrayList.add(16);
        arrayList.add(6);
        arrayList.add(8);
        arrayList.add(3);
        this.mQnsEventDispatcher.registerEvent(arrayList, this.mHandler);
        this.mCellularNetworkStatusTracker = qnsComponents.getCellularNetworkStatusTracker(this.mSlotId);
        restrictNonPreferredTransport();
    }

    void clearRestrictions() {
        ((RestrictInfo) this.mRestrictInfos.get(1)).getRestrictionMap().clear();
        ((RestrictInfo) this.mRestrictInfos.get(2)).getRestrictionMap().clear();
    }

    void close() {
        QnsCallStatusTracker.ActiveCallTracker activeCallTracker;
        this.mDataConnectionStatusTracker.unRegisterDataConnectionStatusChanged(this.mHandler);
        if (this.mIsRttStatusCheckRegistered && this.mNetCapability == 4) {
            this.mIsRttStatusCheckRegistered = false;
            this.mWifiBackhaulMonitor.unRegisterForRttStatusChange(this.mHandler);
        }
        if (this.mNetCapability == 4) {
            this.mTelephonyListener.unregisterCallStateChanged(this.mHandler);
            this.mTelephonyListener.unregisterSrvccStateChanged(this.mHandler);
        }
        this.mQnsEventDispatcher.unregisterEvent(this.mHandler);
        int i = this.mNetCapability;
        if ((i == 4 || i == 10) && (activeCallTracker = this.mActiveCallTracker) != null) {
            activeCallTracker.unregisterLowMediaQualityListener(this.mHandler);
        }
        if (this.mNetCapability == 4) {
            this.mQnsImsManager.unregisterImsRegistrationStatusChanged(this.mHandler);
        }
        this.mRestrictionTimers.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onWfcModeChanged(int i, int i2) {
        Log.d(this.mLogTag, "onWfcModeChanged  prefMode :" + i + "  coverage:" + i2);
        if (i2 == 0) {
            this.mWfcPreference = i;
        } else if (i2 == 1) {
            this.mWfcRoamingPreference = i;
        }
        if (this.mCellularCoverage == i2) {
            if (i == 1) {
                processReleaseEvent(1, 3);
            }
            if (i == 2 || i == 0) {
                processReleaseEvent(2, 3);
            }
        }
        checkIfCancelNonPreferredRestriction(getPreferredTransportType());
    }

    void restrictNonPreferredTransport() {
        if (this.mNetCapability != 4 || this.mCellularNetworkStatusTracker.isAirplaneModeEnabled()) {
            return;
        }
        Log.d(this.mLogTag, "Restrict non-preferred transport at power up");
        int preferredTransportType = getPreferredTransportType();
        int waitingTimerForPreferredTransportOnPowerOn = this.mQnsCarrierConfigManager.getWaitingTimerForPreferredTransportOnPowerOn(preferredTransportType);
        if (waitingTimerForPreferredTransportOnPowerOn != 0) {
            int otherTransportType = QnsUtils.getOtherTransportType(preferredTransportType);
            Log.d(this.mLogTag, "prevent " + QnsConstants.transportTypeToString(otherTransportType) + " " + waitingTimerForPreferredTransportOnPowerOn + " milli seconds");
            addRestriction(otherTransportType, 4, (int[]) sReleaseEventMap.get(4), (long) waitingTimerForPreferredTransportOnPowerOn);
        }
    }

    private void checkIfCancelNonPreferredRestriction(int i) {
        if (this.mNetCapability == 4) {
            releaseRestriction(i, 4);
        }
    }

    private int getPreferredTransportType() {
        int i = this.mWfcPreference;
        if (this.mCellularCoverage == 1) {
            i = this.mWfcRoamingPreference;
        }
        return (i == 2 || i == 0) ? 2 : 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCallStateChanged(int i, int i2, int i3) {
        Log.d(this.mLogTag, "onCallStateChanged :" + i + " transport:" + i2 + " cellularAN:" + i3);
        this.mCallState = i;
        if (i == 0) {
            releaseRestriction(2, 7);
        } else {
            if (i2 == 2 || i3 == 3 || i3 == 6) {
                return;
            }
            onCsCallStarted();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSrvccStateChanged(int i) {
        Log.d(this.mLogTag, "onSrvccStateChanged :" + i);
        if (this.mImsCallType != 0 && i == 0) {
            addRestriction(2, 7, (int[]) sReleaseEventMap.get(7), 0L);
        } else if (this.mCallState == 0 || i == 3 || i == 2) {
            releaseRestriction(2, 7);
        }
    }

    private void onCsCallStarted() {
        if (this.mQnsCarrierConfigManager.allowImsOverIwlanCellularLimitedCase()) {
            return;
        }
        addRestriction(2, 7, (int[]) sReleaseEventMap.get(7), 0L);
    }

    void onLowRtpQualityEvent(int i) {
        int hoRestrictedTimeOnLowRTPQuality = this.mQnsCarrierConfigManager.getHoRestrictedTimeOnLowRTPQuality(this.mTransportType);
        int i2 = this.mTransportType;
        if ((i2 == 2 || i2 == 1) && hoRestrictedTimeOnLowRTPQuality > 0) {
            int i3 = this.mImsCallType;
            if (i3 == 1 || i3 == 3) {
                if (i > 0) {
                    long j = hoRestrictedTimeOnLowRTPQuality;
                    LowRtpQualityRestriction lowRtpQualityRestriction = new LowRtpQualityRestriction(this, 5, (int[]) sReleaseEventMap.get(5), j, i);
                    if ((i & 8) != 0) {
                        releaseRestriction(QnsUtils.getOtherTransportType(this.mTransportType), 1, true);
                        Restriction restriction = (Restriction) ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(QnsUtils.getOtherTransportType(this.mTransportType)))).getRestrictionMap().get(5);
                        if (restriction != null && (restriction instanceof LowRtpQualityRestriction) && (((LowRtpQualityRestriction) restriction).getReason() & 8) == 0) {
                            releaseRestriction(QnsUtils.getOtherTransportType(this.mTransportType), 5, true);
                        }
                    }
                    addRestriction(this.mTransportType, lowRtpQualityRestriction, j);
                    if (this.mTransportType == 2) {
                        int qnsIwlanHoRestrictReason = this.mQnsCarrierConfigManager.getQnsIwlanHoRestrictReason();
                        if (qnsIwlanHoRestrictReason == 2 || qnsIwlanHoRestrictReason == 0) {
                            increaseCounterToRestrictIwlanInCall();
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (hasRestrictionType(i2, 5)) {
                    releaseRestriction(this.mTransportType, 5);
                }
            }
        }
    }

    void onDataConnectionChanged(DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
        int state = dataConnectionChangedInfo.getState();
        if (state == 2 || state == 3) {
            this.mTransportType = dataConnectionChangedInfo.getTransportType();
        } else {
            this.mTransportType = -1;
        }
        Log.d(this.mLogTag, "onDataConnectionChanged transportType:" + dataConnectionChangedInfo);
        switch (dataConnectionChangedInfo.getEvent()) {
            case 0:
                processDataConnectionDisconnected();
                break;
            case 1:
                processDataConnectionStarted(dataConnectionChangedInfo.getTransportType());
                break;
            case 2:
                processDataConnectionConnected(this.mTransportType);
                break;
            case 3:
                processDataConnectionFailed(dataConnectionChangedInfo.getTransportType());
                break;
            case 4:
                processDataConnectionHandoverStarted();
                break;
            case 5:
                processDataConnectionHandoverSuccess();
                break;
            case 6:
                processDataConnectionHandoverFailed(this.mTransportType);
                break;
            default:
                Log.d(this.mLogTag, "unknown DataConnectionChangedEvent:");
                break;
        }
    }

    private void processDataConnectionConnected(int i) {
        checkToCancelInitialPdnConnectionFailFallback();
        clearInitialPdnConnectionFailFallbackRestriction();
        checkIfCancelNonPreferredRestriction(QnsUtils.getOtherTransportType(i));
        releaseRestriction(i, 2, true);
        if (this.mNetCapability == 4) {
            int i2 = this.mLastEvaluatedTransportType;
            if (i2 == -1 || i == i2) {
                processHandoverGuardingOperation(i);
            } else {
                Log.d(this.mLogTag, "DataConnectionConnected, but transport type is different, Handover init may follow");
            }
        }
    }

    private void clearInitialPdnConnectionFailFallbackRestriction() {
        this.mFallbackCounterOnDataConnectionFail = 0;
        if (hasRestrictionType(1, 9)) {
            releaseRestriction(1, 9);
        }
        if (hasRestrictionType(2, 9)) {
            releaseRestriction(2, 9);
        }
    }

    private void checkToCancelInitialPdnConnectionFailFallback() {
        Log.d(this.mLogTag, "clear Initial PDN Connection fail Timer checks");
        this.mIsTimerRunningOnDataConnectionFail = false;
        this.mRetryCounterOnDataConnectionFail = 0;
        this.mQnsTimer.unregisterTimer(this.mFallbackTimerId);
    }

    private void processDataConnectionDisconnected() {
        RestrictManager restrictManager;
        processReleaseEvent(1, 1);
        processReleaseEvent(2, 1);
        this.mCounterForIwlanRestrictionInCall = 0;
        Pair pair = this.mDeferredThrottlingEvent;
        if (pair != null) {
            long jLongValue = ((Long) pair.second).longValue() - QnsUtils.getSystemElapsedRealTime();
            if (jLongValue > 0) {
                Log.d(this.mLogTag, "onDisconnected, process deferred Throttling event");
                restrictManager = this;
                restrictManager.addRestriction(((Integer) this.mDeferredThrottlingEvent.first).intValue(), 2, (int[]) sReleaseEventMap.get(2), jLongValue);
            } else {
                restrictManager = this;
            }
            restrictManager.mDeferredThrottlingEvent = null;
        }
    }

    private void processDataConnectionStarted(int i) {
        if (this.mLastDataConnectionTransportType != i) {
            Log.d(this.mLogTag, "clear Initial PDN Connection fallback checks for last transport type:" + this.mLastDataConnectionTransportType);
            checkToCancelInitialPdnConnectionFailFallback();
            if (hasRestrictionType(this.mLastDataConnectionTransportType, 9)) {
                Log.d(this.mLogTag, "PreIncrement_Fallback Counter : " + this.mFallbackCounterOnDataConnectionFail);
                this.mFallbackCounterOnDataConnectionFail = this.mFallbackCounterOnDataConnectionFail + 1;
            }
            this.mLastDataConnectionTransportType = i;
        }
    }

    private void processDataConnectionHandoverStarted() {
        int i = this.mTransportType;
        if (i == -1 || hasRestrictionType(i, 1)) {
            return;
        }
        startGuarding(GUARDING_TIMER_HANDOVER_INIT, this.mTransportType);
    }

    private void processDataConnectionHandoverSuccess() {
        processHandoverGuardingOperation(this.mTransportType);
        int i = this.mTransportType;
        if (i == 2 || i == 1) {
            releaseRestriction(i, 5);
        }
    }

    private void processDataConnectionHandoverFailed(int i) {
        cancelGuarding(i);
    }

    private void processHandoverGuardingOperation(int i) {
        int otherTransportType = QnsUtils.getOtherTransportType(i);
        int guardingTimeMillis = getGuardingTimeMillis(otherTransportType, this.mImsCallType);
        int minimumHandoverGuardingTimer = this.mQnsCarrierConfigManager.getMinimumHandoverGuardingTimer();
        if (guardingTimeMillis == 0 && minimumHandoverGuardingTimer > 0) {
            guardingTimeMillis = minimumHandoverGuardingTimer;
        }
        if (guardingTimeMillis > 0) {
            startGuarding(guardingTimeMillis, otherTransportType);
        } else {
            cancelGuarding(otherTransportType);
        }
    }

    private void processDataConnectionFailed(int i) {
        CellularNetworkStatusTracker cellularNetworkStatusTracker = this.mCellularNetworkStatusTracker;
        if (cellularNetworkStatusTracker != null && !cellularNetworkStatusTracker.isAirplaneModeEnabled()) {
            Log.d(this.mLogTag, "Initiate data connection fail Fallback support check");
            checkFallbackOnDataConnectionFail(i);
        } else {
            checkToCancelInitialPdnConnectionFailFallback();
        }
    }

    private void checkFallbackOnDataConnectionFail(int i) {
        int[] initialDataConnectionFallbackConfig = this.mQnsCarrierConfigManager.getInitialDataConnectionFallbackConfig(this.mNetCapability);
        Log.d(this.mLogTag, "FallbackConfig set is :" + initialDataConnectionFallbackConfig[0] + ":" + initialDataConnectionFallbackConfig[1] + ":" + initialDataConnectionFallbackConfig[2]);
        if (initialDataConnectionFallbackConfig[0] != 1 || hasRestrictionType(i, 9)) {
            return;
        }
        int i2 = initialDataConnectionFallbackConfig[3];
        if (i2 == 0 || this.mFallbackCounterOnDataConnectionFail < i2) {
            Log.d(this.mLogTag, "FallbackCount: " + initialDataConnectionFallbackConfig[3] + "_" + this.mFallbackCounterOnDataConnectionFail);
            enableFallbackRetryCountCheckOnInitialPdnFail(i, initialDataConnectionFallbackConfig[1]);
            enableFallbackRetryTimerCheckOnInitialPdnFail(i, initialDataConnectionFallbackConfig[2]);
        }
    }

    private void enableFallbackRetryTimerCheckOnInitialPdnFail(int i, int i2) {
        Log.d(this.mLogTag, "Start Initial Data Connection fail retry_timer On TransportType" + i2 + "_" + QnsConstants.transportTypeToString(i));
        if (i2 <= 0 || this.mIsTimerRunningOnDataConnectionFail) {
            return;
        }
        this.mFallbackTimerId = this.mQnsTimer.registerTimer(this.mHandler.obtainMessage(3009, i, 0, null), i2);
        this.mIsTimerRunningOnDataConnectionFail = true;
    }

    private void enableFallbackRetryCountCheckOnInitialPdnFail(int i, int i2) {
        Log.d(this.mLogTag, "Start Initial Data Connection fail retry_count On TransportType" + i2 + "_" + this.mRetryCounterOnDataConnectionFail + "_" + QnsConstants.transportTypeToString(i));
        if (i2 > 0) {
            int i3 = this.mRetryCounterOnDataConnectionFail;
            if (i3 == i2) {
                fallbackToOtherTransportOnDataConnectionFail(i);
            } else {
                this.mRetryCounterOnDataConnectionFail = i3 + 1;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fallbackToOtherTransportOnDataConnectionFail(int i) {
        checkToCancelInitialPdnConnectionFailFallback();
        addRestriction(i, 9, (int[]) sReleaseEventMap.get(9), this.mQnsCarrierConfigManager.getFallbackGuardTimerOnInitialConnectionFail(this.mNetCapability));
    }

    void onImsRegistrationStateChanged(QnsImsManager.ImsRegistrationState imsRegistrationState) {
        int i;
        Log.d(this.mLogTag, "onImsRegistrationStateChanged[" + QnsConstants.transportTypeToString(this.mTransportType) + "] transportType[" + QnsConstants.transportTypeToString(imsRegistrationState.getTransportType()) + "] RegistrationState[" + QnsConstants.imsRegistrationEventToString(imsRegistrationState.getEvent()) + "]");
        if (this.mCellularCoverage == 0) {
            i = this.mWfcPreference;
        } else {
            i = this.mWfcRoamingPreference;
        }
        registerRttStatusCheckEvent();
        int event = imsRegistrationState.getEvent();
        if (event == 0) {
            onImsUnregistered(imsRegistrationState, this.mTransportType, i);
            return;
        }
        if (event == 1) {
            onImsHoRegisterFailed(imsRegistrationState, this.mTransportType, i);
            return;
        }
        if (event != 2) {
            return;
        }
        Log.d(this.mLogTag, "On Ims Registered: " + QnsConstants.transportTypeToString(imsRegistrationState.getTransportType()));
        if (imsRegistrationState.getTransportType() == 2 && hasRestrictionType(2, 8)) {
            releaseRestriction(2, 8);
        }
    }

    private void registerRttStatusCheckEvent() {
        if (this.mNetCapability == 4) {
            boolean zIsRttCheckEnabled = this.mWifiBackhaulMonitor.isRttCheckEnabled();
            boolean z = this.mIsRttStatusCheckRegistered;
            if (zIsRttCheckEnabled) {
                if (z) {
                    return;
                }
                this.mIsRttStatusCheckRegistered = true;
                this.mWifiBackhaulMonitor.registerForRttStatusChange(this.mHandler, 3010);
                return;
            }
            if (z) {
                this.mIsRttStatusCheckRegistered = false;
                this.mWifiBackhaulMonitor.unRegisterForRttStatusChange(this.mHandler);
            }
        }
    }

    private void onImsUnregistered(QnsImsManager.ImsRegistrationState imsRegistrationState, int i, int i2) {
        int fallbackTimeImsUnregistered;
        if (i == 2 && (fallbackTimeImsUnregistered = this.mQnsCarrierConfigManager.getFallbackTimeImsUnregistered(imsRegistrationState.getReasonInfo().getCode(), i2)) > 0 && this.mQnsCarrierConfigManager.isAccessNetworkAllowed(this.mCellularAccessNetwork, 4)) {
            fallbackToWwanForImsRegistration(fallbackTimeImsUnregistered);
        }
    }

    private void onImsHoRegisterFailed(QnsImsManager.ImsRegistrationState imsRegistrationState, int i, int i2) {
        int fallbackTimeImsHoRegisterFailed;
        if (i == 2 && i == imsRegistrationState.getTransportType() && (fallbackTimeImsHoRegisterFailed = this.mQnsCarrierConfigManager.getFallbackTimeImsHoRegisterFailed(imsRegistrationState.getReasonInfo().getCode(), i2)) > 0 && this.mQnsCarrierConfigManager.isAccessNetworkAllowed(this.mCellularAccessNetwork, 4)) {
            fallbackToWwanForImsRegistration(fallbackTimeImsHoRegisterFailed);
        }
    }

    protected void onWlanRttFail() {
        Log.d(this.mLogTag, "start RTT Fallback:");
        int wlanRttFallbackHystTimer = this.mQnsCarrierConfigManager.getWlanRttFallbackHystTimer();
        if (wlanRttFallbackHystTimer <= 0 || !this.mQnsCarrierConfigManager.isAccessNetworkAllowed(this.mCellularAccessNetwork, 4)) {
            return;
        }
        fallbackToWwanForImsRegistration(2, 10, wlanRttFallbackHystTimer);
    }

    private void fallbackToWwanForImsRegistration(int i) {
        fallbackToWwanForImsRegistration(2, 8, i);
    }

    private void fallbackToWwanForImsRegistration(int i, int i2, int i3) {
        Log.d(this.mLogTag, "release ignorable restrictions on WWAN to fallback.");
        for (int i4 : ignorableRestrictionsOnSingleRat) {
            releaseRestriction(QnsUtils.getOtherTransportType(i), i4, false);
        }
        addRestriction(i, i2, (int[]) sReleaseEventMap.get(Integer.valueOf(i2)), i3);
    }

    void updateLastNotifiedTransportType(int i) {
        Log.d(this.mLogTag, "updateLastEvaluatedTransportType: " + QnsConstants.transportTypeToString(i));
        this.mLastEvaluatedTransportType = i;
        if (!this.mDataConnectionStatusTracker.isActiveState() || this.mTransportType == i) {
            return;
        }
        startGuarding(GUARDING_TIMER_HANDOVER_INIT, QnsUtils.getOtherTransportType(i));
    }

    void setCellularCoverage(int i) {
        Log.d(this.mLogTag, "setCellularCoverage:" + QnsConstants.coverageToString(i));
        this.mCellularCoverage = i;
        checkIfCancelNonPreferredRestriction(getPreferredTransportType());
    }

    protected void setQnsCallType(int i) {
        int i2 = this.mImsCallType;
        if (i != i2) {
            updateGuardingTimerConditionOnCallState(i2, i);
        }
        this.mImsCallType = i;
        Log.d(this.mLogTag, "setQnsCallType: " + QnsConstants.callTypeToString(i));
        if (i == 0) {
            Log.d(this.mLogTag, "Call end. init mCounterForIwlanRestrictionInCall");
            this.mCounterForIwlanRestrictionInCall = 0;
            processReleaseEvent(2, 4);
            processReleaseEvent(1, 4);
            unregisterLowRtpQualityEvent();
            return;
        }
        registerLowRtpQualityEvent();
    }

    private void updateGuardingTimerConditionOnCallState(int i, int i2) {
        Restriction restriction;
        int guardingTimeMillis;
        int guardingTimeMillis2;
        int otherTransportType = QnsUtils.getOtherTransportType(this.mTransportType);
        if (this.mRestrictInfos.get(Integer.valueOf(otherTransportType)) == null || (restriction = (Restriction) ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(otherTransportType))).getRestrictionMap().get(1)) == null || (guardingTimeMillis = getGuardingTimeMillis(otherTransportType, i)) == 0 || (guardingTimeMillis2 = getGuardingTimeMillis(otherTransportType, i2)) == guardingTimeMillis) {
            return;
        }
        if (guardingTimeMillis2 != 0) {
            long jElapsedRealtime = restriction.mReleaseTime - SystemClock.elapsedRealtime();
            int i3 = guardingTimeMillis - ((int) jElapsedRealtime);
            int i4 = guardingTimeMillis2 - i3;
            Log.d(this.mLogTag, "Prev Call Type Guarding millis:" + guardingTimeMillis + "Prev Call type remaining millis:" + jElapsedRealtime + "New Call type Guarding millis:" + guardingTimeMillis2 + "Guard timer Elapsed:" + i3 + "New Guard timer to set:" + i4);
            if (i4 > 0) {
                startGuarding(i4, otherTransportType);
                return;
            }
        }
        cancelGuarding(otherTransportType);
    }

    void setCellularAccessNetwork(int i) {
        this.mCellularAccessNetwork = i;
        Log.d(this.mLogTag, "Current Cellular Network:" + this.mCellularAccessNetwork);
        int i2 = this.mNetCapability;
        if (i2 != 4 || this.mQnsCarrierConfigManager.isAccessNetworkAllowed(i, i2)) {
            return;
        }
        processReleaseEvent(2, 5);
    }

    void addRestriction(int i, Restriction restriction, long j) {
        Map restrictionMap = ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap();
        Restriction restriction2 = (Restriction) restrictionMap.get(Integer.valueOf(restriction.mRestrictType));
        String str = this.mLogTag;
        StringBuilder sb = new StringBuilder("addRestriction[");
        sb.append(QnsConstants.transportTypeToString(i));
        sb.append("] ");
        sb.append(restrictTypeToString(restriction.mRestrictType));
        sb.append(" was restrict:");
        boolean z = true;
        sb.append(restriction2 != null);
        sb.append(" timeMillis:");
        sb.append(j);
        Log.d(str, sb.toString());
        if (restriction2 == null) {
            restrictionMap.put(Integer.valueOf(restriction.mRestrictType), restriction);
            Log.d(this.mLogTag, "addRestriction[" + QnsConstants.transportTypeToString(i) + "] " + restriction);
        } else {
            if (j > 0) {
                restriction2.updateRestrictTime(j);
                removeReleaseRestrictionMessage(restriction2);
            }
            Log.d(this.mLogTag, "updateRestriction[" + QnsConstants.transportTypeToString(i) + "] " + restriction2);
            restriction = restriction2;
            z = false;
        }
        if (j > 0) {
            sendReleaseRestrictionMessage(i, restriction);
        }
        if (z) {
            notifyRestrictInfoChanged();
        }
    }

    void addRestriction(int i, int i2, int[] iArr, long j) {
        Map restrictionMap = ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap();
        Restriction restriction = (Restriction) restrictionMap.get(Integer.valueOf(i2));
        String str = this.mLogTag;
        StringBuilder sb = new StringBuilder("addRestriction[");
        sb.append(QnsConstants.transportTypeToString(i));
        sb.append("] ");
        sb.append(restrictTypeToString(i2));
        sb.append(" was restrict:");
        boolean z = true;
        sb.append(restriction != null);
        sb.append(" timeMillis:");
        sb.append(j);
        Log.d(str, sb.toString());
        if (restriction == null) {
            restriction = new Restriction(i2, iArr, j);
            restrictionMap.put(Integer.valueOf(i2), restriction);
            Log.d(this.mLogTag, "addRestriction[" + QnsConstants.transportTypeToString(i) + "] " + restriction);
        } else {
            if (j > 0) {
                restriction.updateRestrictTime(j);
                removeReleaseRestrictionMessage(restriction);
            }
            Log.d(this.mLogTag, "updateRestriction[" + QnsConstants.transportTypeToString(i) + "] " + restriction);
            z = false;
        }
        if (j > 0) {
            sendReleaseRestrictionMessage(i, restriction);
        }
        if (z) {
            notifyRestrictInfoChanged();
        }
    }

    void releaseRestriction(int i, int i2) {
        releaseRestriction(i, i2, false);
    }

    void releaseRestriction(int i, int i2, boolean z) {
        Map restrictionMap = ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap();
        Restriction restriction = (Restriction) restrictionMap.get(Integer.valueOf(i2));
        String str = this.mLogTag;
        StringBuilder sb = new StringBuilder("releaseRestriction[");
        sb.append(QnsConstants.transportTypeToString(i));
        sb.append("] ");
        sb.append(restrictTypeToString(i2));
        sb.append(" was restrict:");
        sb.append(restriction != null);
        Log.d(str, sb.toString());
        if (restriction == null) {
            Log.d(this.mLogTag, "no restriction to release " + restrictTypeToString(i2) + " " + i2);
            return;
        }
        if (restriction.mReleaseTime > 0) {
            removeReleaseRestrictionMessage(restriction);
        }
        restrictionMap.remove(Integer.valueOf(restriction.mRestrictType));
        this.mRestrictionTimers.remove(restriction);
        if (z) {
            return;
        }
        notifyRestrictInfoChanged();
    }

    void processReleaseEvent(int i, int i2) {
        ArrayList arrayList = new ArrayList();
        Map restrictionMap = ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap();
        Log.d(this.mLogTag, "processReleaseEvent[" + QnsConstants.transportTypeToString(i) + "] " + i2);
        for (Integer num : restrictionMap.keySet()) {
            if (((Restriction) restrictionMap.get(num)).needRelease(i2)) {
                arrayList.add(num);
            }
        }
        int size = arrayList.size();
        int i3 = 0;
        while (i3 < size) {
            Object obj = arrayList.get(i3);
            i3++;
            releaseRestriction(i, ((Integer) obj).intValue());
        }
    }

    private void sendReleaseRestrictionMessage(int i, Restriction restriction) {
        if (restriction == null) {
            Log.e(this.mLogTag, "sendReleaseRestrictionMessage restriction is null");
            return;
        }
        Message messageObtainMessage = this.mHandler.obtainMessage(3008, i, 0, restriction);
        long jElapsedRealtime = restriction.mReleaseTime - SystemClock.elapsedRealtime();
        this.mRestrictionTimers.put(restriction, Integer.valueOf(this.mQnsTimer.registerTimer(messageObtainMessage, jElapsedRealtime)));
        Log.d(this.mLogTag, restrictTypeToString(restriction.mRestrictType) + " will be released after " + jElapsedRealtime + " millisecs");
    }

    private void removeReleaseRestrictionMessage(Restriction restriction) {
        if (restriction == null) {
            Log.e(this.mLogTag, "removeReleaseRestrictionMessage restriction is null");
        } else {
            this.mQnsTimer.unregisterTimer(((Integer) this.mRestrictionTimers.getOrDefault(restriction, -1)).intValue());
            this.mRestrictionTimers.remove(restriction);
        }
    }

    void registerRestrictInfoChanged(Handler handler, int i) {
        this.mRestrictInfoRegistrant = new QnsRegistrant(handler, i, null);
    }

    void unRegisterRestrictInfoChanged(Handler handler) {
        this.mRestrictInfoRegistrant = null;
    }

    boolean isRestricted(int i) {
        if (this.mRestrictInfos.isEmpty() || this.mRestrictInfos.get(Integer.valueOf(i)) == null) {
            return false;
        }
        return ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).isRestricted();
    }

    boolean isRestrictedExceptGuarding(int i) {
        try {
            RestrictInfo restrictInfo = (RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i));
            int size = restrictInfo.getRestrictionMap().size();
            if (restrictInfo.hasRestrictionType(1)) {
                size--;
            }
            return size > 0;
        } catch (Exception unused) {
        }
    }

    boolean hasRestrictionType(int i, int i2) {
        try {
            Map map = this.mRestrictInfos;
            if (map != null) {
                return ((RestrictInfo) map.get(Integer.valueOf(i))).hasRestrictionType(i2);
            }
            return false;
        } catch (Exception unused) {
            return false;
        }
    }

    protected long getRemainingGuardTimer(int i) {
        return ((Restriction) ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap().get(1)).mReleaseTime - SystemClock.elapsedRealtime();
    }

    boolean isAllowedOnSingleTransport(int i) {
        if (this.mRestrictInfos.isEmpty()) {
            return false;
        }
        Log.d(this.mLogTag, "isAllowedOnSingleTransport (" + QnsConstants.transportTypeToString(i) + ")  restriction :" + ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).toString());
        int[] iArr = ignorableRestrictionsOnSingleRat;
        int length = iArr.length;
        int i2 = 0;
        for (int i3 = 0; i3 < length; i3++) {
            if (((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).hasRestrictionType(iArr[i3])) {
                i2++;
            }
        }
        return ((RestrictInfo) this.mRestrictInfos.get(Integer.valueOf(i))).getRestrictionMap().size() == i2;
    }

    void increaseCounterToRestrictIwlanInCall() {
        this.mCounterForIwlanRestrictionInCall++;
        int qnsMaxIwlanHoCountDuringCall = this.mQnsCarrierConfigManager.getQnsMaxIwlanHoCountDuringCall();
        if (qnsMaxIwlanHoCountDuringCall <= 0 || this.mCounterForIwlanRestrictionInCall != qnsMaxIwlanHoCountDuringCall) {
            return;
        }
        Log.d(this.mLogTag, "reached maxAllowedRoveOutByLowRtpQuality");
        addRestriction(2, 6, (int[]) sReleaseEventMap.get(6), 0L);
    }

    private void notifyRestrictInfoChanged() {
        Log.d(this.mLogTag, "notifyRestrictInfoChanged");
        QnsRegistrant qnsRegistrant = this.mRestrictInfoRegistrant;
        if (qnsRegistrant != null) {
            qnsRegistrant.notifyResult(this.mRestrictInfos);
            sendRestrictionsForMetrics();
        } else {
            Log.d(this.mLogTag, "notifyRestrictInfoChanged. no Registrant.");
        }
    }

    private void registerLowRtpQualityEvent() {
        int i = this.mImsCallType;
        if (i == 1 || i == 3) {
            int i2 = this.mTransportType;
            if ((i2 == 2 || i2 == 1) && this.mActiveCallTracker != null && this.mQnsCarrierConfigManager.getHoRestrictedTimeOnLowRTPQuality(i2) > 0) {
                Log.d(this.mLogTag, "registerLowRtpQualityEvent");
                this.mActiveCallTracker.registerLowMediaQualityListener(this.mHandler, 3006, null);
            }
        }
    }

    private void unregisterLowRtpQualityEvent() {
        QnsCallStatusTracker.ActiveCallTracker activeCallTracker;
        int i = this.mNetCapability;
        if ((i == 4 || i == 10) && (activeCallTracker = this.mActiveCallTracker) != null) {
            activeCallTracker.unregisterLowMediaQualityListener(this.mHandler);
        }
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0017  */
    /* JADX WARN: Code duplicated, block: B:15:0x0021  */
    /* JADX WARN: Code duplicated, block: B:17:0x003b  */
    /* JADX WARN: Code duplicated, block: B:19:0x003f  */
    /* JADX WARN: Code duplicated, block: B:20:0x0046  */
    /* JADX WARN: Code duplicated, block: B:33:0x0076  */
    /* JADX WARN: Code duplicated, block: B:34:0x0078  */
    /* JADX WARN: Code duplicated, block: B:36:0x0081  */
    /* JADX WARN: Code duplicated, block: B:37:0x008a A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:38:0x008c  */
    /* JADX WARN: Instruction removed from duplicated block: B:15:0x0021, please report this as an issue */
    private int getGuardingTimeMillis(int i, int i2) {
        QnsCarrierConfigManager qnsCarrierConfigManager;
        int wlanHysteresisTimer;
        int i3 = this.mNetCapability;
        int wlanHysteresisTimer2 = 0;
        if (i3 == 0) {
            i2 = !this.mQnsCallStatusTracker.isCallIdle() ? 1 : 0;
            if (i == 1) {
                wlanHysteresisTimer2 = this.mQnsCarrierConfigManager.getWwanHysteresisTimer(this.mNetCapability, i2);
            } else if (i == 2) {
                wlanHysteresisTimer2 = this.mQnsCarrierConfigManager.getWlanHysteresisTimer(this.mNetCapability, i2);
            }
        } else if (i3 == 4) {
            if (!this.mQnsCarrierConfigManager.isHysteresisTimerEnabled(this.mCellularCoverage)) {
                Log.d(this.mLogTag, "getGuardingTimeMillis: handover guarding timer is not enabled at " + QnsConstants.coverageToString(this.mCellularCoverage));
                return 0;
            }
            qnsCarrierConfigManager = this.mQnsCarrierConfigManager;
            if (i == 1) {
                wlanHysteresisTimer = qnsCarrierConfigManager.getWwanHysteresisTimer(this.mNetCapability, i2);
            } else {
                wlanHysteresisTimer = qnsCarrierConfigManager.getWlanHysteresisTimer(this.mNetCapability, i2);
            }
            if (wlanHysteresisTimer > 0 || !this.mQnsCarrierConfigManager.isGuardTimerHysteresisOnPrefSupported()) {
                wlanHysteresisTimer2 = wlanHysteresisTimer;
            } else {
                int i4 = this.mWfcPreference;
                if (this.mCellularCoverage == 1) {
                    i4 = this.mWfcRoamingPreference;
                }
                if (i4 == 1 && i == 2) {
                    Log.d(this.mLogTag, "getGuardingTimeMillis: cellular preferred case, don't guard handover to WLAN");
                } else if (i4 == 2 && i == 1) {
                    Log.d(this.mLogTag, "getGuardingTimeMillis: wifi preferred case, don't guard handover to WWAN");
                } else {
                    wlanHysteresisTimer2 = wlanHysteresisTimer;
                }
            }
        } else if (i3 == 5 || i3 == 9) {
            i2 = !this.mQnsCallStatusTracker.isCallIdle() ? 1 : 0;
            if (i == 1) {
                wlanHysteresisTimer2 = this.mQnsCarrierConfigManager.getWwanHysteresisTimer(this.mNetCapability, i2);
            } else if (i == 2) {
                wlanHysteresisTimer2 = this.mQnsCarrierConfigManager.getWlanHysteresisTimer(this.mNetCapability, i2);
            }
        } else if (i3 == 10) {
            if (!this.mQnsCarrierConfigManager.isHysteresisTimerEnabled(this.mCellularCoverage)) {
                Log.d(this.mLogTag, "getGuardingTimeMillis: handover guarding timer is not enabled at " + QnsConstants.coverageToString(this.mCellularCoverage));
                return 0;
            }
            qnsCarrierConfigManager = this.mQnsCarrierConfigManager;
            if (i == 1) {
                wlanHysteresisTimer = qnsCarrierConfigManager.getWwanHysteresisTimer(this.mNetCapability, i2);
            } else {
                wlanHysteresisTimer = qnsCarrierConfigManager.getWlanHysteresisTimer(this.mNetCapability, i2);
            }
            if (wlanHysteresisTimer > 0) {
                wlanHysteresisTimer2 = wlanHysteresisTimer;
            } else {
                wlanHysteresisTimer2 = wlanHysteresisTimer;
            }
        }
        Log.d(this.mLogTag, "getGuardingTimeMillis: timer = " + wlanHysteresisTimer2 + " for transport type = " + QnsConstants.transportTypeToString(i) + " in " + QnsConstants.callTypeToString(i2) + " state.");
        return wlanHysteresisTimer2;
    }

    void startGuarding(int i, int i2) {
        if (i2 != -1 && hasRestrictionType(QnsUtils.getOtherTransportType(i2), 1)) {
            Log.d(this.mLogTag, "RESTRICT_TYPE_GUARDING cleared from Guarding for:" + QnsConstants.transportTypeToString(this.mTransportType));
            releaseRestriction(QnsUtils.getOtherTransportType(i2), 1, true);
        }
        addRestriction(i2, 1, (int[]) sReleaseEventMap.get(1), i);
    }

    private void cancelGuarding(int i) {
        releaseRestriction(i, 1);
    }

    protected void notifyThrottling(boolean z, long j, int i) {
        Log.d(this.mLogTag, "notifyThrottling throttle:" + z + "  throttleTime:" + j + "  transportType:" + QnsConstants.transportTypeToString(i));
        if (!z) {
            releaseRestriction(i, 2);
            if (this.mDeferredThrottlingEvent != null) {
                this.mDeferredThrottlingEvent = null;
                return;
            }
            return;
        }
        if (j < 0) {
            return;
        }
        long jElapsedRealtime = j - SystemClock.elapsedRealtime();
        if (jElapsedRealtime > 0) {
            if (this.mDataConnectionStatusTracker.isActiveState()) {
                Log.d(this.mLogTag, "Defer Throttling event during active state transportType:" + i + " ThrottleTime:" + j);
                this.mDeferredThrottlingEvent = new Pair(Integer.valueOf(i), Long.valueOf(j));
                return;
            }
            addRestriction(i, 2, (int[]) sReleaseEventMap.get(2), (j == Long.MAX_VALUE || j == 2147483647L) ? 0L : jElapsedRealtime);
        }
    }

    static String restrictTypeToString(int i) {
        switch (i) {
            case 1:
                return "RESTRICT_TYPE_GUARDING";
            case 2:
                return "RESTRICT_TYPE_THROTTLING";
            case 3:
                return "RESTRICT_TYPE_HO_NOT_ALLOWED";
            case 4:
                return "RESTRICT_TYPE_NON_PREFERRED_TRANSPORT";
            case 5:
                return "RESTRICT_TYPE_RTP_LOW_QUALITY";
            case 6:
                return "RESTRICT_TYPE_RESTRICT_IWLAN_IN_CALL";
            case 7:
                return "RESTRICT_TYPE_RESTRICT_IWLAN_CS_CALL";
            case 8:
                return "RESTRICT_TYPE_FALLBACK_TO_WWAN_IMS_REGI_FAIL";
            case 9:
                return "RESTRICT_TYPE_FALLBACK_ON_DATA_CONNECTION_FAIL";
            case 10:
                return "RESTRICT_TYPE_FALLBACK_TO_WWAN_RTT_BACKHAUL_FAIL";
            default:
                return "";
        }
    }

    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "RestrictManager[" + QnsUtils.getNameOfNetCapability(this.mNetCapability) + "_" + this.mSlotId + "]:");
        printWriter.println(str + "mTransportType=" + QnsConstants.transportTypeToString(this.mTransportType) + ", mLastEvaluatedTransportType=" + QnsConstants.transportTypeToString(this.mLastEvaluatedTransportType) + ", mLastDataConnectionTransportType=" + QnsConstants.transportTypeToString(this.mLastDataConnectionTransportType));
        printWriter.println(str + "mCounterForIwlanRestrictionInCall=" + this.mCounterForIwlanRestrictionInCall + ", mRetryCounterOnDataConnectionFail=" + this.mRetryCounterOnDataConnectionFail + ", mFallbackCounterOnDataConnectionFail=" + this.mFallbackCounterOnDataConnectionFail);
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("mImsCallType=");
        sb.append(QnsConstants.callTypeToString(this.mImsCallType));
        sb.append(", mCallState=");
        sb.append(QnsConstants.callStateToString(this.mCallState));
        printWriter.println(sb.toString());
        printWriter.println(str + "mRestrictInfos=" + this.mRestrictInfos);
    }

    private void sendRestrictionsForMetrics() {
        if (this.mNetCapability != 4) {
            return;
        }
        this.mQnsMetrics.reportAtomForRestrictions(this.mNetCapability, this.mSlotId, new ArrayList(((RestrictInfo) this.mRestrictInfos.get(2)).getRestrictionMap().keySet()), new ArrayList(((RestrictInfo) this.mRestrictInfos.get(2)).getRestrictionMap().keySet()), this.mQnsCarrierConfigManager.getCarrierId());
    }
}
