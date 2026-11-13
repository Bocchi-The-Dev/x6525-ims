package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import com.android.internal.util.State;
import com.android.internal.util.StateMachine;
import com.android.telephony.qns.atoms.AtomsQnsFallbackRestrictionChangedInfo;
import com.android.telephony.qns.atoms.AtomsQnsHandoverPingPongInfo;
import com.android.telephony.qns.atoms.AtomsQnsHandoverTimeMillisInfo;
import com.android.telephony.qns.atoms.AtomsQnsImsCallDropStats;
import com.android.telephony.qns.atoms.AtomsQnsRatPreferenceMismatchInfo;
import com.android.telephony.qns.atoms.AtomsQualifiedRatListChangedInfo;
import com.android.telephony.statslib.StatsLib;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
class QnsMetrics {
    static final HashMap sAtomRestrictionsMap;
    private final Handler mHandler;
    private final HandlerThread mHandlerThread;
    private StatsLib mStats;
    private final String mLogTag = QnsMetrics.class.getSimpleName();
    private final ConcurrentHashMap mHandoverTimeMap = new ConcurrentHashMap();
    private final ConcurrentHashMap mPingPongTime = new ConcurrentHashMap();
    private final ConcurrentHashMap mRatMismatchTime = new ConcurrentHashMap();
    private final ConcurrentHashMap mRtpCallDrop = new ConcurrentHashMap();

    private int getIwlanNetworkType(boolean z, boolean z2) {
        if (z) {
            return z2 ? 2 : 1;
        }
        return -1;
    }

    private boolean getWfcEnabled(int i, boolean z, boolean z2) {
        return i == 0 ? z : z2;
    }

    private int getWfcMode(int i, int i2, int i3) {
        return i == 0 ? i2 : i3;
    }

    QnsMetrics(Context context) {
        this.mStats = new StatsLib(context);
        HandlerThread handlerThread = new HandlerThread(QnsMetrics.class.getSimpleName());
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        this.mHandler = new Handler(handlerThread.getLooper());
    }

    QnsMetrics(StatsLib statsLib) {
        this.mStats = statsLib;
        HandlerThread handlerThread = new HandlerThread(QnsMetrics.class.getSimpleName());
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        this.mHandler = new Handler(handlerThread.getLooper());
    }

    Handler getHandler() {
        return this.mHandler;
    }

    public void close() {
        this.mStats = null;
        this.mHandlerThread.quitSafely();
    }

    public void reportAtomForQualifiedNetworks(final QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo, final int i, final int i2, final int i3, final boolean z, final boolean z2, final int i4, final int i5, final int i6, final boolean z3, final boolean z4, final RestrictManager restrictManager, final QualityMonitor qualityMonitor, final QualityMonitor qualityMonitor2, final int i7) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForQualifiedNetworks$0(qualifiedNetworksInfo, i);
            }
        });
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForQualifiedNetworks$1(qualifiedNetworksInfo, i, i2, i3, z, z2, i4, i5, i6, z3, z4, restrictManager, qualityMonitor, qualityMonitor2, i7);
            }
        });
    }

    public void reportAtomForDataConnectionChanged(final int i, final int i2, final DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo, final int i3) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForDataConnectionChanged$2(i, i2, dataConnectionChangedInfo);
            }
        });
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForDataConnectionChanged$3(i, i2, dataConnectionChangedInfo, i3);
            }
        });
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForDataConnectionChanged$4(i, i2, dataConnectionChangedInfo, i3);
            }
        });
    }

    public void reportAtomForRestrictions(final int i, final int i2, final List list, final List list2, final int i3) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForRestrictions$5(i, i2, list, list2, i3);
            }
        });
    }

    public void reportAtomForCallTypeChanged(final int i, final int i2, final int i3, final int i4, final RestrictManager restrictManager, final int i5) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForCallTypeChanged$6(i, i2, i3, i4, restrictManager, i5);
            }
        });
    }

    public void reportAtomForImsCallDropStats(final int i, final int i2, final RestrictManager restrictManager, final QualityMonitor qualityMonitor, final QualityMonitor qualityMonitor2, final int i3, final int i4) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsMetrics$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAtomForImsCallDropStats$7(i, i2, restrictManager, qualityMonitor, qualityMonitor2, i3, i4);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procQualifiedRatListChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForQualifiedNetworks$1(QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo, int i, int i2, int i3, boolean z, boolean z2, int i4, int i5, int i6, boolean z3, boolean z4, RestrictManager restrictManager, QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2, int i7) {
        writeQualifiedRatListChangedInfo(qualifiedNetworksInfo.getNetCapability(), i, getQualifiedAccessNetwork(qualifiedNetworksInfo, 0), getQualifiedAccessNetwork(qualifiedNetworksInfo, 1), i2, getWfcEnabled(i3, z, z2), getWfcMode(i3, i4, i5), i6, getIwlanNetworkType(z3, z4), getRestrictionsBitmask(1, restrictManager), getRestrictionsBitmask(2, restrictManager), getSignalStrength(qualityMonitor, i6), getSignalQuality(qualityMonitor, i6), getSignalNoise(qualityMonitor, i6), getSignalStrength(qualityMonitor2, 5), 0, i7, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procQualifiedNetworksForHandoverTime, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForQualifiedNetworks$0(QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo, int i) {
        if (qualifiedNetworksInfo.getNetCapability() != 4) {
            return;
        }
        HandoverTimeStateMachine handoverTimeStateMachine = (HandoverTimeStateMachine) this.mHandoverTimeMap.get(Integer.valueOf(i));
        if (handoverTimeStateMachine == null) {
            handoverTimeStateMachine = new HandoverTimeStateMachine(qualifiedNetworksInfo.getNetCapability(), i, this.mHandler);
            this.mHandoverTimeMap.put(Integer.valueOf(i), handoverTimeStateMachine);
        }
        handoverTimeStateMachine.sendQualifiedRatChanged(qualifiedNetworksInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procDataConnectionChangedForHandoverTime, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForDataConnectionChanged$2(int i, int i2, DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
        if (i != 4) {
            return;
        }
        HandoverTimeStateMachine handoverTimeStateMachine = (HandoverTimeStateMachine) this.mHandoverTimeMap.get(Integer.valueOf(i2));
        if (handoverTimeStateMachine == null) {
            handoverTimeStateMachine = new HandoverTimeStateMachine(i, i2, this.mHandler);
            this.mHandoverTimeMap.put(Integer.valueOf(i2), handoverTimeStateMachine);
        }
        handoverTimeStateMachine.sendDataStateChanged(dataConnectionChangedInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procDataConnectionChangedForHandoverPingPong, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForDataConnectionChanged$3(int i, int i2, DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo, int i3) {
        if (i != 4) {
            return;
        }
        PingPongTime pingPongTime = (PingPongTime) this.mPingPongTime.get(Integer.valueOf(i2));
        if (pingPongTime == null) {
            pingPongTime = new PingPongTime();
            this.mPingPongTime.put(Integer.valueOf(i2), pingPongTime);
        }
        int state = dataConnectionChangedInfo.getState();
        boolean z = (state == 0 || state == 1) ? false : true;
        int event = dataConnectionChangedInfo.getEvent();
        if (event == 2) {
            pingPongTime.mSuccessTime = QnsUtils.getSystemElapsedRealTime();
            pingPongTime.mHandoverCount = 0;
        } else if (event == 4) {
            pingPongTime.mStartTime = QnsUtils.getSystemElapsedRealTime();
        } else if (event == 5) {
            pingPongTime.mHandoverCount++;
            pingPongTime.mSuccessTime = QnsUtils.getSystemElapsedRealTime();
        }
        long j = pingPongTime.mStartTime;
        if (j != 0) {
            long j2 = pingPongTime.mSuccessTime;
            if (j2 != 0) {
                long j3 = AtomsQnsHandoverPingPongInfo.PING_PONG_TIME_IN_MILLIS;
                long j4 = j2 > j ? j2 - j : j - j2;
                if (pingPongTime.mHandoverCount > 0) {
                    log("HandoverPingPong elapsed:" + j4 + " ping-pong count:" + (pingPongTime.mHandoverCount / 2));
                }
                if (j4 > j3 || !z) {
                    int i4 = pingPongTime.mHandoverCount;
                    if (i4 > 1) {
                        writeQnsHandoverPingPong(i2, i4 / 2, i3);
                    }
                    pingPongTime.mHandoverCount = 0;
                    pingPongTime.mStartTime = 0L;
                    pingPongTime.mSuccessTime = 0L;
                    lambda$reportAtomForDataConnectionChanged$3(i, i2, dataConnectionChangedInfo, i3);
                }
            }
        }
        if (z) {
            return;
        }
        pingPongTime.mHandoverCount = 0;
        pingPongTime.mStartTime = 0L;
        pingPongTime.mSuccessTime = 0L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procRestrictionsForFallback, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForRestrictions$5(int i, int i2, List list, List list2, int i3) {
        if (i != 4 || list == null || list2 == null) {
            return;
        }
        boolean zContains = list.contains(5);
        boolean zContains2 = list2.contains(5);
        boolean zContains3 = list.contains(8);
        boolean zContains4 = list.contains(10);
        if (zContains || zContains2 || zContains3 || zContains4) {
            writeQnsFallbackRestrictionChangedInfo(zContains, zContains2, zContains3, zContains4, i3, i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procDataConnectionChangedForRatMismatch, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForDataConnectionChanged$4(int i, int i2, DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo, int i3) {
        RatMismatchTime ratMismatchTime = (RatMismatchTime) this.mRatMismatchTime.get(Integer.valueOf(i2));
        if (ratMismatchTime == null) {
            ratMismatchTime = new RatMismatchTime();
            this.mRatMismatchTime.put(Integer.valueOf(i2), ratMismatchTime);
        }
        int event = dataConnectionChangedInfo.getEvent();
        if (event == 4) {
            if (ratMismatchTime.mCount == 0) {
                ratMismatchTime.mStartTime = QnsUtils.getSystemElapsedRealTime();
                return;
            }
            return;
        }
        int i4 = ratMismatchTime.mCount;
        if (event == 6) {
            ratMismatchTime.mCount = i4 + 1;
        } else if (i4 > 0) {
            writeQnsRatPreferenceMismatchInfo(i, ratMismatchTime.mCount, (int) (QnsUtils.getSystemElapsedRealTime() - ratMismatchTime.mStartTime), i3, i2);
            ratMismatchTime.mCount = 0;
            ratMismatchTime.mStartTime = 0L;
        }
    }

    private void writeQualifiedRatListChangedInfo(int i, int i2, int i3, int i4, int i5, boolean z, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17) {
        this.mStats.write(new AtomsQualifiedRatListChangedInfo(i, i3, i4, i5, z, i6, i7, i8, i9, i10, i11, i12, i13, i14, i15, i16, i17, i2));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void writeQnsHandoverTimeMillisInfo(long j, int i) {
        this.mStats.append(new AtomsQnsHandoverTimeMillisInfo((int) j, i));
    }

    private void writeQnsHandoverPingPong(int i, int i2, int i3) {
        this.mStats.append(new AtomsQnsHandoverPingPongInfo(i2, i3, i));
    }

    private void writeQnsFallbackRestrictionChangedInfo(boolean z, boolean z2, boolean z3, boolean z4, int i, int i2) {
        this.mStats.write(new AtomsQnsFallbackRestrictionChangedInfo(z, z2, z3, z4, i, i2));
    }

    private void writeQnsRatPreferenceMismatchInfo(int i, int i2, int i3, int i4, int i5) {
        this.mStats.append(new AtomsQnsRatPreferenceMismatchInfo(i, i2, i3, i4, i5));
    }

    class HandoverTimeStateMachine extends StateMachine {
        private final ConnectedState mConnectedState;
        int mDataTransportType;
        private final HandoverInProgressState mHandoverInProgressState;
        private final HandoverRequestedState mHandoverRequestedState;
        long mHandoverRequestedTime;
        private final IdleState mIdleState;
        private final int mNetCapability;
        private final int mSlotId;

        HandoverTimeStateMachine(int i, int i2, Handler handler) {
            super(QnsMetrics.this.mLogTag + "_" + HandoverTimeStateMachine.class.getSimpleName() + "_" + i2 + "_" + QnsUtils.getNameOfNetCapability(i), handler);
            IdleState idleState = new IdleState();
            this.mIdleState = idleState;
            ConnectedState connectedState = new ConnectedState();
            this.mConnectedState = connectedState;
            HandoverRequestedState handoverRequestedState = new HandoverRequestedState();
            this.mHandoverRequestedState = handoverRequestedState;
            HandoverInProgressState handoverInProgressState = new HandoverInProgressState();
            this.mHandoverInProgressState = handoverInProgressState;
            this.mNetCapability = i;
            this.mSlotId = i2;
            this.mDataTransportType = -1;
            this.mHandoverRequestedTime = 0L;
            addState(idleState);
            addState(connectedState);
            addState(handoverRequestedState);
            addState(handoverInProgressState);
            setInitialState(idleState);
            start();
        }

        public void sendDataStateChanged(DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
            sendMessage(0, dataConnectionChangedInfo);
        }

        public void sendQualifiedRatChanged(QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo) {
            sendMessage(1, qualifiedNetworksInfo);
        }

        final class IdleState extends State {
            private IdleState() {
            }

            public void enter() {
                HandoverTimeStateMachine.this.log("IdleState");
                HandoverTimeStateMachine handoverTimeStateMachine = HandoverTimeStateMachine.this;
                handoverTimeStateMachine.mDataTransportType = -1;
                handoverTimeStateMachine.mHandoverRequestedTime = 0L;
            }

            public boolean processMessage(Message message) {
                HandoverTimeStateMachine.this.log("IdleState processMessage=" + message.what);
                if (message.what == 0) {
                    DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo = (DataConnectionStatusTracker.DataConnectionChangedInfo) message.obj;
                    int state = dataConnectionChangedInfo.getState();
                    if (state == 2) {
                        HandoverTimeStateMachine.this.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine.transitionTo(handoverTimeStateMachine.mConnectedState);
                        return true;
                    }
                    if (state == 3) {
                        HandoverTimeStateMachine.this.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine2 = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine2.transitionTo(handoverTimeStateMachine2.mConnectedState);
                    }
                }
                return super.processMessage(message);
            }

            public void exit() {
                super.exit();
            }
        }

        final class ConnectedState extends State {
            private ConnectedState() {
            }

            public void enter() {
                HandoverTimeStateMachine.this.log("ConnectedState");
                HandoverTimeStateMachine.this.mHandoverRequestedTime = 0L;
            }

            public boolean processMessage(Message message) {
                HandoverTimeStateMachine.this.log("ConnectedState processMessage=" + message.what);
                int i = message.what;
                if (i == 0) {
                    DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo = (DataConnectionStatusTracker.DataConnectionChangedInfo) message.obj;
                    int state = dataConnectionChangedInfo.getState();
                    if (state == 0 || state == 1) {
                        HandoverTimeStateMachine handoverTimeStateMachine = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine.transitionTo(handoverTimeStateMachine.mIdleState);
                    } else if (state == 2 || state == 3) {
                        HandoverTimeStateMachine.this.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                        return true;
                    }
                } else if (i == 1) {
                    QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo = (QualifiedNetworksServiceImpl.QualifiedNetworksInfo) message.obj;
                    if (HandoverTimeStateMachine.this.mNetCapability == qualifiedNetworksInfo.getNetCapability() && qualifiedNetworksInfo.getAccessNetworkTypes().stream().anyMatch(new Predicate() { // from class: com.android.telephony.qns.QnsMetrics$HandoverTimeStateMachine$ConnectedState$$ExternalSyntheticLambda0
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj) {
                            return this.f$0.lambda$processMessage$0((Integer) obj);
                        }
                    })) {
                        HandoverTimeStateMachine.this.mHandoverRequestedTime = QnsUtils.getSystemElapsedRealTime();
                        HandoverTimeStateMachine handoverTimeStateMachine2 = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine2.transitionTo(handoverTimeStateMachine2.mHandoverRequestedState);
                        return true;
                    }
                }
                return super.processMessage(message);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ boolean lambda$processMessage$0(Integer num) {
                return QnsUtils.getTransportTypeFromAccessNetwork(num.intValue()) != HandoverTimeStateMachine.this.mDataTransportType;
            }

            public void exit() {
                super.exit();
            }
        }

        final class HandoverRequestedState extends State {
            private HandoverRequestedState() {
            }

            public void enter() {
                HandoverTimeStateMachine.this.log("HandoverRequestedState");
            }

            public boolean processMessage(Message message) {
                HandoverTimeStateMachine.this.log("HandoverRequestedState processMessage=" + message.what);
                int i = message.what;
                if (i == 0) {
                    DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo = (DataConnectionStatusTracker.DataConnectionChangedInfo) message.obj;
                    int state = dataConnectionChangedInfo.getState();
                    if (state == 0 || state == 1) {
                        HandoverTimeStateMachine handoverTimeStateMachine = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine.transitionTo(handoverTimeStateMachine.mIdleState);
                    } else if (state == 2) {
                        int transportType = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine2 = HandoverTimeStateMachine.this;
                        if (transportType != handoverTimeStateMachine2.mDataTransportType) {
                            handoverTimeStateMachine2.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                            HandoverTimeStateMachine handoverTimeStateMachine3 = HandoverTimeStateMachine.this;
                            handoverTimeStateMachine3.transitionTo(handoverTimeStateMachine3.mConnectedState);
                        }
                    } else if (state == 3) {
                        int transportType2 = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine4 = HandoverTimeStateMachine.this;
                        if (transportType2 != handoverTimeStateMachine4.mDataTransportType) {
                            handoverTimeStateMachine4.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                            HandoverTimeStateMachine handoverTimeStateMachine5 = HandoverTimeStateMachine.this;
                            handoverTimeStateMachine5.transitionTo(handoverTimeStateMachine5.mConnectedState);
                        }
                        HandoverTimeStateMachine handoverTimeStateMachine6 = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine6.transitionTo(handoverTimeStateMachine6.mHandoverInProgressState);
                    }
                } else if (i == 1) {
                    QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo = (QualifiedNetworksServiceImpl.QualifiedNetworksInfo) message.obj;
                    if (HandoverTimeStateMachine.this.mNetCapability == qualifiedNetworksInfo.getNetCapability() && qualifiedNetworksInfo.getAccessNetworkTypes().stream().noneMatch(new Predicate() { // from class: com.android.telephony.qns.QnsMetrics$HandoverTimeStateMachine$HandoverRequestedState$$ExternalSyntheticLambda0
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj) {
                            return this.f$0.lambda$processMessage$0((Integer) obj);
                        }
                    })) {
                        HandoverTimeStateMachine handoverTimeStateMachine7 = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine7.transitionTo(handoverTimeStateMachine7.mConnectedState);
                        return true;
                    }
                }
                return super.processMessage(message);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ boolean lambda$processMessage$0(Integer num) {
                return QnsUtils.getTransportTypeFromAccessNetwork(num.intValue()) != HandoverTimeStateMachine.this.mDataTransportType;
            }

            public void exit() {
                super.exit();
            }
        }

        final class HandoverInProgressState extends State {
            private HandoverInProgressState() {
            }

            public void enter() {
                HandoverTimeStateMachine.this.log("HandoverInProgressState");
            }

            public boolean processMessage(Message message) {
                HandoverTimeStateMachine.this.log("HandoverInProgressState processMessage=" + message.what);
                int i = message.what;
                if (i == 0) {
                    DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo = (DataConnectionStatusTracker.DataConnectionChangedInfo) message.obj;
                    int state = dataConnectionChangedInfo.getState();
                    if (state == 0 || state == 1) {
                        HandoverTimeStateMachine handoverTimeStateMachine = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine.transitionTo(handoverTimeStateMachine.mIdleState);
                    } else if (state == 2) {
                        int transportType = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine2 = HandoverTimeStateMachine.this;
                        if (transportType == handoverTimeStateMachine2.mDataTransportType) {
                            handoverTimeStateMachine2.transitionTo(handoverTimeStateMachine2.mHandoverRequestedState);
                        } else if (handoverTimeStateMachine2.mHandoverRequestedTime != 0) {
                            long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
                            HandoverTimeStateMachine handoverTimeStateMachine3 = HandoverTimeStateMachine.this;
                            QnsMetrics.this.writeQnsHandoverTimeMillisInfo(systemElapsedRealTime - handoverTimeStateMachine3.mHandoverRequestedTime, handoverTimeStateMachine3.mSlotId);
                            HandoverTimeStateMachine.this.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                            HandoverTimeStateMachine handoverTimeStateMachine4 = HandoverTimeStateMachine.this;
                            handoverTimeStateMachine4.mHandoverRequestedTime = 0L;
                            handoverTimeStateMachine4.transitionTo(handoverTimeStateMachine4.mConnectedState);
                        }
                    } else if (state == 3) {
                        int transportType2 = dataConnectionChangedInfo.getTransportType();
                        HandoverTimeStateMachine handoverTimeStateMachine5 = HandoverTimeStateMachine.this;
                        if (transportType2 != handoverTimeStateMachine5.mDataTransportType) {
                            handoverTimeStateMachine5.mDataTransportType = dataConnectionChangedInfo.getTransportType();
                            HandoverTimeStateMachine handoverTimeStateMachine6 = HandoverTimeStateMachine.this;
                            handoverTimeStateMachine6.transitionTo(handoverTimeStateMachine6.mConnectedState);
                        }
                    }
                } else if (i == 1) {
                    QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo = (QualifiedNetworksServiceImpl.QualifiedNetworksInfo) message.obj;
                    if (HandoverTimeStateMachine.this.mNetCapability == qualifiedNetworksInfo.getNetCapability() && qualifiedNetworksInfo.getAccessNetworkTypes().stream().noneMatch(new Predicate() { // from class: com.android.telephony.qns.QnsMetrics$HandoverTimeStateMachine$HandoverInProgressState$$ExternalSyntheticLambda0
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj) {
                            return this.f$0.lambda$processMessage$0((Integer) obj);
                        }
                    })) {
                        HandoverTimeStateMachine handoverTimeStateMachine7 = HandoverTimeStateMachine.this;
                        handoverTimeStateMachine7.transitionTo(handoverTimeStateMachine7.mConnectedState);
                        return true;
                    }
                }
                return super.processMessage(message);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ boolean lambda$processMessage$0(Integer num) {
                return QnsUtils.getTransportTypeFromAccessNetwork(num.intValue()) != HandoverTimeStateMachine.this.mDataTransportType;
            }

            public void exit() {
                super.exit();
            }
        }
    }

    class PingPongTime {
        int mHandoverCount;
        long mStartTime;
        long mSuccessTime;

        private PingPongTime() {
            this.mHandoverCount = 0;
            this.mStartTime = 0L;
            this.mSuccessTime = 0L;
        }
    }

    class RatMismatchTime {
        int mCount;
        long mStartTime;

        private RatMismatchTime() {
            this.mCount = 0;
            this.mStartTime = 0L;
        }
    }

    class RtpCallDrop {
        int mRestrictionsOnOtherTransportType;
        boolean mRtpThresholdBreached;

        private RtpCallDrop() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procCallTypeChangedForImsCallDrop, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForCallTypeChanged$6(int i, int i2, int i3, int i4, RestrictManager restrictManager, int i5) {
        if (i != 4) {
            return;
        }
        RtpCallDrop rtpCallDrop = (RtpCallDrop) this.mRtpCallDrop.get(Integer.valueOf(i2));
        if (rtpCallDrop == null) {
            rtpCallDrop = new RtpCallDrop();
            this.mRtpCallDrop.put(Integer.valueOf(i2), rtpCallDrop);
        }
        if (i4 == 0 && i3 != 0) {
            rtpCallDrop.mRtpThresholdBreached = restrictManager.hasRestrictionType(i5, 5);
            rtpCallDrop.mRestrictionsOnOtherTransportType = getRestrictionsBitmask(i5 == 2 ? 1 : 2, restrictManager);
        } else {
            rtpCallDrop.mRtpThresholdBreached = false;
            rtpCallDrop.mRestrictionsOnOtherTransportType = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: procCallDroppedForImsCallDrop, reason: merged with bridge method [inline-methods] */
    public void lambda$reportAtomForImsCallDropStats$7(int i, int i2, RestrictManager restrictManager, QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2, int i3, int i4) {
        if (i != 4) {
            return;
        }
        RtpCallDrop rtpCallDrop = (RtpCallDrop) this.mRtpCallDrop.get(Integer.valueOf(i2));
        if (rtpCallDrop == null) {
            rtpCallDrop = new RtpCallDrop();
            this.mRtpCallDrop.put(Integer.valueOf(i2), rtpCallDrop);
        }
        if (!rtpCallDrop.mRtpThresholdBreached || rtpCallDrop.mRestrictionsOnOtherTransportType == 0) {
            rtpCallDrop.mRtpThresholdBreached = restrictManager.hasRestrictionType(i3, 5);
            rtpCallDrop.mRestrictionsOnOtherTransportType = getRestrictionsBitmask(i3 == 2 ? 1 : 2, restrictManager);
        }
        writeQnsImsCallDropStats(i3, rtpCallDrop.mRtpThresholdBreached, rtpCallDrop.mRestrictionsOnOtherTransportType, getSignalStrength(qualityMonitor, i4), getSignalQuality(qualityMonitor, i4), getSignalNoise(qualityMonitor, i4), getSignalStrength(qualityMonitor2, 5), i4, i2);
    }

    private void writeQnsImsCallDropStats(int i, boolean z, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.mStats.write(new AtomsQnsImsCallDropStats(i, z, i2, i3, i4, i5, i6, i8, i7));
    }

    private int getQualifiedAccessNetwork(QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo, int i) {
        List accessNetworkTypes = qualifiedNetworksInfo.getAccessNetworkTypes();
        if (accessNetworkTypes == null || i >= accessNetworkTypes.size()) {
            return -1;
        }
        return ((Integer) accessNetworkTypes.get(i)).intValue();
    }

    static {
        HashMap map = new HashMap();
        sAtomRestrictionsMap = map;
        map.put(1, 1);
        map.put(2, 2);
        map.put(3, 4);
        map.put(4, 8);
        map.put(5, 16);
        map.put(6, 32);
        map.put(7, 64);
        map.put(8, 128);
        map.put(9, 256);
        map.put(10, 512);
    }

    private int getRestrictionsBitmask(int i, RestrictManager restrictManager) {
        int iIntValue = 0;
        for (Integer num : sAtomRestrictionsMap.keySet()) {
            if (restrictManager.hasRestrictionType(i, num.intValue())) {
                iIntValue |= ((Integer) sAtomRestrictionsMap.get(num)).intValue();
            }
        }
        return iIntValue;
    }

    private int getSignalStrength(QualityMonitor qualityMonitor, int i) {
        if (i != 1) {
            if (i == 2) {
                return qualityMonitor.getCurrentQuality(i, 2);
            }
            if (i == 3) {
                return qualityMonitor.getCurrentQuality(i, 3);
            }
            if (i != 5) {
                if (i != 6) {
                    return 0;
                }
                return qualityMonitor.getCurrentQuality(i, 6);
            }
        }
        return qualityMonitor.getCurrentQuality(i, 1);
    }

    private int getSignalQuality(QualityMonitor qualityMonitor, int i) {
        if (i == 3) {
            return qualityMonitor.getCurrentQuality(i, 4);
        }
        if (i != 6) {
            return 0;
        }
        return qualityMonitor.getCurrentQuality(i, 7);
    }

    private int getSignalNoise(QualityMonitor qualityMonitor, int i) {
        if (i == 3) {
            return qualityMonitor.getCurrentQuality(i, 5);
        }
        if (i != 6) {
            return 0;
        }
        return qualityMonitor.getCurrentQuality(i, 8);
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }
}
