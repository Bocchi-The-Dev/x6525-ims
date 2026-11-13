package com.android.telephony.qns;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.CallQuality;
import android.telephony.CallState;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ims.MediaQualityStatus;
import android.util.Log;
import android.util.SparseArray;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class QnsCallStatusTracker {
    private ActiveCallTracker mActiveCallTracker;
    private List mCallStates;
    private Consumer mCallStatesConsumer;
    private QnsRegistrant mCallTypeChangedEventListener;
    private QnsCarrierConfigManager mConfigManager;
    private QnsRegistrant mEmergencyCallTypeChangedEventListener;
    private boolean mEmergencyOverIms;
    private int mLastEmergencyCallType;
    private int mLastNormalCallType;
    private final String mLogTag;
    private Consumer mMediaQualityStatusConsumer;
    private final QnsTimer mQnsTimer;
    private Consumer mSrvccStateConsumer;
    private QnsTelephonyListener mTelephonyListener;

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1(Integer num) {
        onSrvccStateChangedInternal(num.intValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$2(MediaQualityStatus mediaQualityStatus) {
        this.mActiveCallTracker.onMediaQualityStatusChanged(mediaQualityStatus);
    }

    class CallQualityBlock {
        long mCreatedElapsedTime;
        int mDownLinkLevel;
        long mDurationMillis;
        int mUpLinkLevel;

        CallQualityBlock(int i, int i2, long j) {
            this.mUpLinkLevel = i;
            this.mDownLinkLevel = i2;
            this.mCreatedElapsedTime = j;
        }

        long getUpLinkQualityVolume() {
            long j = this.mDurationMillis;
            if (j > 0) {
                return ((long) this.mUpLinkLevel) * j;
            }
            return (QnsUtils.getSystemElapsedRealTime() - this.mCreatedElapsedTime) * ((long) this.mUpLinkLevel);
        }

        long getDownLinkQualityVolume() {
            long j = this.mDurationMillis;
            if (j > 0) {
                return ((long) this.mDownLinkLevel) * j;
            }
            return (QnsUtils.getSystemElapsedRealTime() - this.mCreatedElapsedTime) * ((long) this.mDownLinkLevel);
        }
    }

    class ActiveCallTracker {
        private ActiveCallTrackerHandler mActiveCallHandler;
        private HandlerThread mHandlerThread;
        private String mLogTag;
        private MediaLowQualityHandler mLowQualityHandler;
        private int mCallType = 0;
        private int mNetCapability = -1;
        private QnsRegistrantList mLowMediaQualityListeners = new QnsRegistrantList();
        private int mAccessNetwork = 0;
        private int mTransportType = -1;
        private SparseArray mCallQualities = new SparseArray();
        private SparseArray mTransportQualityArray = new SparseArray();
        private boolean mWwanAvailable = false;
        private boolean mWlanAvailable = false;
        private boolean mMediaThresholdBreached = false;

        class ActiveCallTrackerHandler extends Handler {
            ActiveCallTrackerHandler(Looper looper) {
                super(looper);
            }

            @Override // android.os.Handler
            public void handleMessage(Message message) {
                Log.d(ActiveCallTracker.this.mLogTag, "handleMessage : " + message.what);
                if (message.what == 3300) {
                    ActiveCallTracker.this.onDataConnectionStatusChanged((PreciseDataConnectionState) ((QnsAsyncResult) message.obj).mResult);
                } else {
                    Log.d(ActiveCallTracker.this.mLogTag, "unHandleMessage : " + message.what);
                }
            }
        }

        class MediaLowQualityHandler extends Handler {
            private int mHysteresisTimerId;
            private MediaQualityStatus mMediaQualityStatus;
            private int mPacketLossTimerId;
            private int mPollingCheckTimerId;
            private int mState;
            private String mTag;

            MediaLowQualityHandler(Looper looper) {
                super(looper);
                this.mState = 0;
                this.mPacketLossTimerId = -1;
                this.mHysteresisTimerId = -1;
                this.mPollingCheckTimerId = -1;
                this.mTag = ActiveCallTracker.this.mLogTag + "_LQH";
            }

            @Override // android.os.Handler
            public void handleMessage(Message message) {
                Log.d(this.mTag, "handleMessage : " + message.what);
                switch (message.what) {
                    case 3401:
                        onMediaQualityChanged((MediaQualityStatus) message.obj);
                        break;
                    case 3402:
                        onPacketLossTimerExpired(message.arg1);
                        break;
                    case 3403:
                        exitLowQualityState();
                        break;
                    case 3404:
                        checkLowQuality();
                        break;
                    default:
                        Log.d(ActiveCallTracker.this.mLogTag, "unHandleMessage : " + message.what);
                        break;
                }
            }

            private void onMediaQualityChanged(MediaQualityStatus mediaQualityStatus) {
                Log.d(this.mTag, "onMediaQualityChanged " + mediaQualityStatus);
                int iThresholdBreached = ActiveCallTracker.this.thresholdBreached(mediaQualityStatus);
                boolean z = false;
                if (iThresholdBreached == 0) {
                    this.mMediaQualityStatus = mediaQualityStatus;
                    if (this.mState == 0) {
                        Log.d(this.mTag, "keeps normal quality.");
                        this.mMediaQualityStatus = mediaQualityStatus;
                        return;
                    }
                    this.mHysteresisTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(Message.obtain(this, 3403), 3000L);
                } else {
                    QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mHysteresisTimerId);
                    this.mHysteresisTimerId = -1;
                    int i = this.mState;
                    if (i == 0 || i == 1) {
                        ActiveCallTracker activeCallTracker = ActiveCallTracker.this;
                        if (iThresholdBreached == 4) {
                            int i2 = QnsCallStatusTracker.this.mConfigManager.getRTPMetricsData().mPktLossTime;
                            if (i2 > 0) {
                                if (this.mState == 0) {
                                    enterSuspectLowQualityState(i2);
                                }
                            } else if (i2 == 0) {
                            }
                        } else {
                            QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPacketLossTimerId);
                            this.mPacketLossTimerId = -1;
                            enterLowQualityState(mediaQualityStatus);
                        }
                        z = true;
                    } else if (i == 2 && this.mMediaQualityStatus.getTransportType() == mediaQualityStatus.getTransportType() && ActiveCallTracker.this.thresholdBreached(this.mMediaQualityStatus) != ActiveCallTracker.this.thresholdBreached(mediaQualityStatus)) {
                        z = true;
                    }
                    this.mMediaQualityStatus = mediaQualityStatus;
                }
                if (z) {
                    enterLowQualityState(mediaQualityStatus);
                    notifyLowMediaQuality(iThresholdBreached);
                }
            }

            void enterLowQualityState(MediaQualityStatus mediaQualityStatus) {
                Log.d(this.mTag, "enterLowQualityState " + mediaQualityStatus);
                this.mState = 2;
                this.mPollingCheckTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(Message.obtain(this, 3404), 15000L);
            }

            void enterSuspectLowQualityState(int i) {
                Log.d(this.mTag, "enterSuspectLowQualityState.");
                QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPacketLossTimerId);
                Log.d(this.mTag, "Packet loss timer start. " + i);
                this.mPacketLossTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(obtainMessage(3402, ActiveCallTracker.this.mTransportType, 0), (long) i);
                this.mState = 1;
            }

            void exitLowQualityState() {
                this.mState = 0;
                removeCallbacksAndMessages(null);
                QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPacketLossTimerId);
                QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mHysteresisTimerId);
                QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPollingCheckTimerId);
                this.mPacketLossTimerId = -1;
                this.mHysteresisTimerId = -1;
                this.mPollingCheckTimerId = -1;
                notifyLowMediaQuality(0);
            }

            void checkLowQuality() {
                int i = this.mState;
                String str = this.mTag;
                if (i == 0) {
                    Log.w(str, "checkLowQuality on unexpected state(normal state).");
                    return;
                }
                Log.d(str, "checkLowQuality");
                if (ActiveCallTracker.this.thresholdBreached(this.mMediaQualityStatus) > 0) {
                    notifyLowMediaQuality(ActiveCallTracker.this.thresholdBreached(this.mMediaQualityStatus));
                } else if (this.mHysteresisTimerId != -1) {
                    this.mPollingCheckTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(Message.obtain(this, 3404), 3000L);
                } else {
                    Log.w(this.mTag, "Unexpected case.");
                }
            }

            void updateForHandover(int i) {
                if (this.mState == 1) {
                    QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPacketLossTimerId);
                    this.mPacketLossTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(obtainMessage(3402, i, 0), QnsCallStatusTracker.this.mConfigManager.getRTPMetricsData().mPktLossTime);
                }
                if (this.mHysteresisTimerId != -1) {
                    QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mHysteresisTimerId);
                    this.mHysteresisTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(Message.obtain(this, 3403), 3000L);
                }
                if (this.mState == 2) {
                    QnsCallStatusTracker.this.mQnsTimer.unregisterTimer(this.mPollingCheckTimerId);
                    this.mPollingCheckTimerId = QnsCallStatusTracker.this.mQnsTimer.registerTimer(Message.obtain(this, 3404), 3000L);
                }
            }

            private void onPacketLossTimerExpired(int i) {
                if (ActiveCallTracker.this.mTransportType != i) {
                    Log.d(this.mTag, "onPacketLossTimerExpired transport type mismatched.");
                    if (this.mState == 1) {
                        this.mState = 0;
                        return;
                    }
                    return;
                }
                if (ActiveCallTracker.this.thresholdBreached(this.mMediaQualityStatus) == 4) {
                    enterLowQualityState(this.mMediaQualityStatus);
                    notifyLowMediaQuality(4);
                }
            }

            private void notifyLowMediaQuality(int i) {
                long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
                ActiveCallTracker activeCallTracker = ActiveCallTracker.this;
                TransportQuality lastTransportQuality = activeCallTracker.getLastTransportQuality(activeCallTracker.mTransportType);
                if (lastTransportQuality != null) {
                    if (i > 0) {
                        lastTransportQuality.mLowRtpQualityReportedTime = systemElapsedRealTime;
                    } else {
                        lastTransportQuality.mLowRtpQualityReportedTime = -1L;
                    }
                }
                Log.d(this.mTag, "notifyLowMediaQuality reason:" + i + " transport type:" + QnsConstants.transportTypeToString(ActiveCallTracker.this.mTransportType));
                ActiveCallTracker.this.mLowMediaQualityListeners.notifyResult(Integer.valueOf(i));
            }
        }

        class TransportQuality {
            int mTransportType;
            long mLowRtpQualityReportedTime = -1;
            List mCallQualityBlockList = new ArrayList();

            TransportQuality(ActiveCallTracker activeCallTracker, int i) {
                this.mTransportType = i;
            }

            CallQualityBlock getLastCallQualityBlock() {
                int size = this.mCallQualityBlockList.size();
                if (size > 0) {
                    return (CallQualityBlock) this.mCallQualityBlockList.get(size - 1);
                }
                return null;
            }
        }

        ActiveCallTracker(int i, Looper looper) {
            this.mLogTag = ActiveCallTracker.class.getSimpleName() + "_" + i;
            if (looper == null) {
                HandlerThread handlerThread = new HandlerThread(ActiveCallTracker.class.getSimpleName());
                this.mHandlerThread = handlerThread;
                handlerThread.start();
                this.mActiveCallHandler = new ActiveCallTrackerHandler(this.mHandlerThread.getLooper());
                this.mLowQualityHandler = new MediaLowQualityHandler(this.mHandlerThread.getLooper());
            } else {
                this.mActiveCallHandler = new ActiveCallTrackerHandler(looper);
                this.mLowQualityHandler = new MediaLowQualityHandler(looper);
            }
            QnsCallStatusTracker.this.mTelephonyListener.addMediaQualityStatusCallback(QnsCallStatusTracker.this.mMediaQualityStatusConsumer);
            this.mTransportQualityArray.put(2, new ArrayList());
            this.mTransportQualityArray.put(1, new ArrayList());
        }

        void close() {
            QnsCallStatusTracker.this.mTelephonyListener.removeMediaQualityStatusCallback(QnsCallStatusTracker.this.mMediaQualityStatusConsumer);
            if (this.mNetCapability != -1) {
                QnsCallStatusTracker.this.mTelephonyListener.unregisterPreciseDataConnectionStateChanged(this.mNetCapability, this.mActiveCallHandler);
                this.mNetCapability = -1;
            }
            HandlerThread handlerThread = this.mHandlerThread;
            if (handlerThread != null) {
                handlerThread.quitSafely();
            }
        }

        void onDataConnectionStatusChanged(PreciseDataConnectionState preciseDataConnectionState) {
            if (preciseDataConnectionState == null) {
                Log.d(this.mLogTag, "onDataConnectionStatusChanged with null info");
                return;
            }
            if (preciseDataConnectionState.getState() == 2) {
                int transportType = preciseDataConnectionState.getTransportType();
                if (transportType == -1) {
                    Log.w(this.mLogTag, "Unexpected transport type on connected DataNetwork.");
                    return;
                }
                int i = this.mTransportType;
                if (i == -1) {
                    Log.d(this.mLogTag, "Call started with " + QnsConstants.transportTypeToString(transportType));
                    this.mTransportType = transportType;
                    startTrackingTransportQuality(transportType);
                    return;
                }
                if (i != transportType) {
                    Log.d(this.mLogTag, "Call Handed over to " + QnsConstants.transportTypeToString(transportType));
                    this.mTransportType = transportType;
                    onHandoverCompleted(transportType);
                }
            }
        }

        private void onHandoverCompleted(int i) {
            long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
            TransportQuality lastTransportQuality = getLastTransportQuality(QnsUtils.getOtherTransportType(i));
            CallQualityBlock lastCallQualityBlock = lastTransportQuality != null ? lastTransportQuality.getLastCallQualityBlock() : null;
            ((List) this.mTransportQualityArray.get(i)).add(new TransportQuality(this, i));
            TransportQuality lastTransportQuality2 = getLastTransportQuality(i);
            if (lastCallQualityBlock != null) {
                lastCallQualityBlock.mDurationMillis = systemElapsedRealTime - lastCallQualityBlock.mCreatedElapsedTime;
                lastTransportQuality2.mCallQualityBlockList.add(new CallQualityBlock(lastCallQualityBlock.mUpLinkLevel, lastCallQualityBlock.mDownLinkLevel, systemElapsedRealTime));
            }
            this.mLowQualityHandler.updateForHandover(i);
        }

        private void startTrackingTransportQuality(int i) {
            ((List) this.mTransportQualityArray.get(2)).clear();
            ((List) this.mTransportQualityArray.get(1)).clear();
            ((List) this.mTransportQualityArray.get(i)).add(new TransportQuality(this, i));
        }

        void callStarted(int i, int i2) {
            int i3 = this.mCallType;
            if (i3 != 0) {
                if (i3 != i) {
                    callTypeUpdated(i);
                } else {
                    Log.w(this.mLogTag, "call type:" + i + " already started.");
                }
            }
            Log.d(this.mLogTag, "callStarted callType: " + i + " netCapa:" + QnsUtils.getNameOfNetCapability(i2));
            this.mCallType = i;
            this.mNetCapability = i2;
            PreciseDataConnectionState lastPreciseDataConnectionState = QnsCallStatusTracker.this.mTelephonyListener.getLastPreciseDataConnectionState(i2);
            if (lastPreciseDataConnectionState != null && lastPreciseDataConnectionState.getTransportType() != -1) {
                int transportType = lastPreciseDataConnectionState.getTransportType();
                this.mTransportType = transportType;
                startTrackingTransportQuality(transportType);
            }
            QnsCallStatusTracker.this.mTelephonyListener.registerPreciseDataConnectionStateChanged(this.mNetCapability, this.mActiveCallHandler, 3300, null, true);
        }

        private void callTypeUpdated(int i) {
            Log.d(this.mLogTag, "callTypeUpdated from " + this.mCallType + " to " + i);
            this.mCallType = i;
        }

        void callEnded() {
            this.mLowQualityHandler.exitLowQualityState();
            long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
            TransportQuality lastTransportQuality = getLastTransportQuality(this.mTransportType);
            CallQualityBlock lastCallQualityBlock = lastTransportQuality != null ? lastTransportQuality.getLastCallQualityBlock() : null;
            if (lastCallQualityBlock != null) {
                lastCallQualityBlock.mDurationMillis = systemElapsedRealTime - lastCallQualityBlock.mCreatedElapsedTime;
            }
            long upLinkQualityLevelDuringCall = QnsCallStatusTracker.this.mActiveCallTracker.getUpLinkQualityLevelDuringCall(1);
            long upLinkQualityLevelDuringCall2 = QnsCallStatusTracker.this.mActiveCallTracker.getUpLinkQualityLevelDuringCall(2);
            long downLinkQualityLevelDuringCall = QnsCallStatusTracker.this.mActiveCallTracker.getDownLinkQualityLevelDuringCall(1);
            long downLinkQualityLevelDuringCall2 = QnsCallStatusTracker.this.mActiveCallTracker.getDownLinkQualityLevelDuringCall(2);
            StringBuilder sb = new StringBuilder("CallQuality [WWAN:");
            if (upLinkQualityLevelDuringCall == -1 || downLinkQualityLevelDuringCall == -1) {
                sb.append("Not available] ");
            } else {
                sb.append("upLinkQualityOverWwan = ");
                sb.append(upLinkQualityLevelDuringCall);
                sb.append(", downLinkQualityOverWwan = ");
                sb.append(downLinkQualityLevelDuringCall);
                sb.append("] ");
            }
            sb.append("[WLAN:");
            if (upLinkQualityLevelDuringCall2 == -1 || downLinkQualityLevelDuringCall2 == -1) {
                sb.append("Not available] ");
            } else {
                sb.append("upLinkQualityOverWlan = ");
                sb.append(upLinkQualityLevelDuringCall);
                sb.append(", downLinkQualityOverWlan = ");
                sb.append(downLinkQualityLevelDuringCall);
                sb.append("] ");
            }
            Log.d(this.mLogTag, "callEnded callType: " + this.mCallType + " netCapa:" + QnsUtils.getNameOfNetCapability(this.mNetCapability) + " " + sb.toString());
            this.mCallType = 0;
            QnsCallStatusTracker.this.mTelephonyListener.unregisterPreciseDataConnectionStateChanged(this.mNetCapability, this.mActiveCallHandler);
            this.mNetCapability = -1;
            this.mAccessNetwork = 0;
            this.mTransportType = -1;
        }

        void onMediaQualityStatusChanged(MediaQualityStatus mediaQualityStatus) {
            if (mediaQualityStatus == null) {
                Log.e(this.mLogTag, "null MediaQualityStatus received.");
            } else {
                this.mLowQualityHandler.sendMessage(this.mLowQualityHandler.obtainMessage(3401, mediaQualityStatus));
            }
        }

        int getCallType() {
            return this.mCallType;
        }

        TransportQuality getLastTransportQuality(int i) {
            if (i == -1) {
                Log.w(this.mLogTag, "getLastTransportQuality with invalid transport type.");
                return null;
            }
            int size = ((List) this.mTransportQualityArray.get(i)).size();
            if (size > 0) {
                return (TransportQuality) ((List) this.mTransportQualityArray.get(i)).get(size - 1);
            }
            return null;
        }

        List getTransportQualityList(int i) {
            return (List) this.mTransportQualityArray.get(i);
        }

        long getUpLinkQualityLevelDuringCall(int i) {
            List transportQualityList = getTransportQualityList(i);
            long j = 0;
            long upLinkQualityVolume = 0;
            for (int i2 = 0; i2 < transportQualityList.size(); i2++) {
                List list = ((TransportQuality) transportQualityList.get(i2)).mCallQualityBlockList;
                for (int i3 = 0; i3 < list.size(); i3++) {
                    CallQualityBlock callQualityBlock = (CallQualityBlock) list.get(i3);
                    upLinkQualityVolume += callQualityBlock.getUpLinkQualityVolume();
                    long systemElapsedRealTime = callQualityBlock.mDurationMillis;
                    if (i2 == transportQualityList.size() - 1 && i3 == list.size() - 1 && systemElapsedRealTime == 0) {
                        systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime() - callQualityBlock.mCreatedElapsedTime;
                    }
                    if (systemElapsedRealTime <= 0) {
                        return -1L;
                    }
                    j += systemElapsedRealTime;
                }
            }
            if (j <= 0) {
                return -1L;
            }
            long j2 = upLinkQualityVolume / j;
            Log.d(this.mLogTag, "getUplinkQualityLevel for [" + QnsConstants.transportTypeToString(i) + "] totalQualityVolume: " + upLinkQualityVolume + ", totalDuration: " + j + " level:" + j2);
            return j2;
        }

        long getDownLinkQualityLevelDuringCall(int i) {
            List transportQualityList = getTransportQualityList(i);
            long j = 0;
            long downLinkQualityVolume = 0;
            for (int i2 = 0; i2 < transportQualityList.size(); i2++) {
                List list = ((TransportQuality) transportQualityList.get(i2)).mCallQualityBlockList;
                for (int i3 = 0; i3 < list.size(); i3++) {
                    CallQualityBlock callQualityBlock = (CallQualityBlock) list.get(i3);
                    downLinkQualityVolume += callQualityBlock.getDownLinkQualityVolume();
                    long systemElapsedRealTime = callQualityBlock.mDurationMillis;
                    if (i2 == transportQualityList.size() - 1 && i3 == list.size() - 1 && systemElapsedRealTime == 0) {
                        systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime() - callQualityBlock.mCreatedElapsedTime;
                    }
                    if (systemElapsedRealTime <= 0) {
                        return -1L;
                    }
                    j += systemElapsedRealTime;
                }
            }
            if (j <= 0) {
                return -1L;
            }
            long j2 = downLinkQualityVolume / j;
            Log.d(this.mLogTag, "getDownLinkQualityLevel for [" + QnsConstants.transportTypeToString(i) + "] totalQualityVolume: " + downLinkQualityVolume + ", totalDuration: " + j + " level:" + j2);
            return j2;
        }

        void updateCallQuality(CallState callState) {
            if (callState == null) {
                Log.w(this.mLogTag, "updateCallQuality Null CallState.");
                return;
            }
            final CallQuality callQuality = callState.getCallQuality();
            if (callQuality == null || isDummyCallQuality(callQuality)) {
                return;
            }
            this.mActiveCallHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsCallStatusTracker$ActiveCallTracker$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateCallQuality$0(callQuality);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX INFO: renamed from: onUpdateCallQuality, reason: merged with bridge method [inline-methods] */
        public void lambda$updateCallQuality$0(CallQuality callQuality) {
            TransportQuality lastTransportQuality = getLastTransportQuality(this.mTransportType);
            if (lastTransportQuality != null) {
                long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
                CallQualityBlock lastCallQualityBlock = lastTransportQuality.getLastCallQualityBlock();
                if (lastCallQualityBlock != null) {
                    lastCallQualityBlock.mDurationMillis = systemElapsedRealTime - lastCallQualityBlock.mCreatedElapsedTime;
                }
                lastTransportQuality.mCallQualityBlockList.add(new CallQualityBlock(callQuality.getUplinkCallQualityLevel(), callQuality.getDownlinkCallQualityLevel(), systemElapsedRealTime));
            }
        }

        private boolean isDummyCallQuality(CallQuality callQuality) {
            return callQuality.getNumRtpPacketsTransmitted() == 0 && callQuality.getNumRtpPacketsReceived() == 0 && callQuality.getUplinkCallQualityLevel() == 0 && callQuality.getDownlinkCallQualityLevel() == 0;
        }

        void registerLowMediaQualityListener(Handler handler, int i, Object obj) {
            Log.d(this.mLogTag, "registerLowMediaQualityListener");
            if (handler != null) {
                this.mLowMediaQualityListeners.add(new QnsRegistrant(handler, i, obj));
            }
        }

        void unregisterLowMediaQualityListener(Handler handler) {
            if (handler != null) {
                this.mLowMediaQualityListeners.remove(handler);
            }
        }

        int thresholdBreached(MediaQualityStatus mediaQualityStatus) {
            QnsCarrierConfigManager.RtpMetricsConfig rTPMetricsData = QnsCallStatusTracker.this.mConfigManager.getRTPMetricsData();
            int i = (mediaQualityStatus.getRtpPacketLossRate() <= 0 || mediaQualityStatus.getRtpPacketLossRate() < rTPMetricsData.mPktLossRate) ? 0 : 4;
            if (mediaQualityStatus.getRtpJitterMillis() > 0 && mediaQualityStatus.getRtpJitterMillis() >= rTPMetricsData.mJitter) {
                i |= 2;
            }
            return (mediaQualityStatus.getRtpInactivityMillis() <= 0 || mediaQualityStatus.getRtpInactivityMillis() < ((long) rTPMetricsData.mNoRtpInterval)) ? i : i | 8;
        }
    }

    QnsCallStatusTracker(QnsTelephonyListener qnsTelephonyListener, QnsCarrierConfigManager qnsCarrierConfigManager, QnsTimer qnsTimer, int i) {
        this(qnsTelephonyListener, qnsCarrierConfigManager, qnsTimer, i, null);
    }

    QnsCallStatusTracker(QnsTelephonyListener qnsTelephonyListener, QnsCarrierConfigManager qnsCarrierConfigManager, QnsTimer qnsTimer, int i, Looper looper) {
        this.mCallStates = new ArrayList();
        this.mLastNormalCallType = 0;
        this.mLastEmergencyCallType = 0;
        this.mCallStatesConsumer = new Consumer() { // from class: com.android.telephony.qns.QnsCallStatusTracker$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$0((List) obj);
            }
        };
        this.mSrvccStateConsumer = new Consumer() { // from class: com.android.telephony.qns.QnsCallStatusTracker$$ExternalSyntheticLambda1
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$1((Integer) obj);
            }
        };
        this.mMediaQualityStatusConsumer = new Consumer() { // from class: com.android.telephony.qns.QnsCallStatusTracker$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$2((MediaQualityStatus) obj);
            }
        };
        this.mLogTag = QnsCallStatusTracker.class.getSimpleName() + "_" + i;
        this.mTelephonyListener = qnsTelephonyListener;
        this.mConfigManager = qnsCarrierConfigManager;
        this.mQnsTimer = qnsTimer;
        this.mActiveCallTracker = new ActiveCallTracker(i, looper);
        this.mTelephonyListener.addCallStatesChangedCallback(this.mCallStatesConsumer);
        this.mTelephonyListener.addSrvccStateChangedCallback(this.mSrvccStateConsumer);
    }

    void close() {
        this.mTelephonyListener.removeCallStatesChangedCallback(this.mCallStatesConsumer);
        this.mTelephonyListener.removeSrvccStateChangedCallback(this.mSrvccStateConsumer);
        ActiveCallTracker activeCallTracker = this.mActiveCallTracker;
        if (activeCallTracker != null) {
            activeCallTracker.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX INFO: renamed from: updateCallState, reason: merged with bridge method [inline-methods] */
    public void lambda$new$0(List list) {
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder("");
        if (list.size() > 0) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                CallState callState = (CallState) it.next();
                if (callState.getImsCallServiceType() != 0 || callState.getImsCallType() != 0) {
                    if (callState.getCallState() != 7) {
                        arrayList.add(callState);
                        sb.append("{" + callState + "}");
                    }
                }
            }
        }
        int size = arrayList.size();
        this.mCallStates = arrayList;
        Log.d(this.mLogTag, "updateCallState callNum:(" + size + "): [" + ((Object) sb) + "]");
        int size2 = arrayList.size();
        int i = this.mLastNormalCallType;
        if (size2 == 0) {
            if (i != 0) {
                this.mLastNormalCallType = 0;
                notifyCallType(4, 0);
            }
            if (this.mLastEmergencyCallType != 0) {
                this.mLastEmergencyCallType = 0;
                if (this.mEmergencyOverIms) {
                    this.mEmergencyOverIms = false;
                    notifyCallType(4, 0);
                    return;
                } else {
                    notifyCallType(10, 0);
                    return;
                }
            }
            return;
        }
        if (i != 0 && !hasVideoCall() && !hasVoiceCall()) {
            this.mLastNormalCallType = 0;
            notifyCallType(4, 0);
        }
        if (this.mLastEmergencyCallType != 0 && !hasEmergencyCall()) {
            this.mLastEmergencyCallType = 0;
            if (this.mEmergencyOverIms) {
                this.mEmergencyOverIms = false;
                notifyCallType(4, 0);
            } else {
                notifyCallType(10, 0);
            }
        }
        if (hasEmergencyCall()) {
            if (this.mLastEmergencyCallType != 3) {
                this.mLastEmergencyCallType = 3;
                if (!isDataNetworkConnected(10) && isDataNetworkConnected(4)) {
                    notifyCallType(4, this.mLastEmergencyCallType);
                    this.mEmergencyOverIms = true;
                } else {
                    notifyCallType(10, this.mLastEmergencyCallType);
                }
            }
        } else if (hasVideoCall()) {
            if (this.mLastNormalCallType != 2) {
                this.mLastNormalCallType = 2;
                notifyCallType(4, 2);
            }
        } else if (hasVoiceCall() && this.mLastNormalCallType != 1) {
            this.mLastNormalCallType = 1;
            notifyCallType(4, 1);
        }
        if (this.mActiveCallTracker.getCallType() != 0) {
            this.mActiveCallTracker.updateCallQuality(getActiveCall());
        }
    }

    private void notifyCallType(int i, int i2) {
        QnsRegistrant qnsRegistrant;
        QnsRegistrant qnsRegistrant2;
        Log.d(this.mLogTag, "notifyCallType for " + QnsUtils.getNameOfNetCapability(i) + ", callType:" + i2);
        if (i == 4 && (qnsRegistrant2 = this.mCallTypeChangedEventListener) != null) {
            qnsRegistrant2.notifyResult(Integer.valueOf(i2));
        } else if (i == 10 && (qnsRegistrant = this.mEmergencyCallTypeChangedEventListener) != null) {
            qnsRegistrant.notifyResult(Integer.valueOf(i2));
        }
        ActiveCallTracker activeCallTracker = this.mActiveCallTracker;
        if (i2 == 0) {
            activeCallTracker.callEnded();
        } else {
            activeCallTracker.callStarted(i2, i);
        }
        this.mQnsTimer.updateCallState(i2);
    }

    boolean isCallIdle() {
        return this.mCallStates.size() == 0;
    }

    boolean isCallIdle(int i) {
        if (this.mCallStates.size() == 0) {
            return true;
        }
        if (i == 4) {
            return (this.mLastNormalCallType != 0 || this.mLastEmergencyCallType == 0 || this.mEmergencyOverIms) ? false : true;
        }
        if (i == 10) {
            return this.mLastEmergencyCallType == 0 || this.mEmergencyOverIms;
        }
        return false;
    }

    boolean hasEmergencyCall() {
        for (CallState callState : this.mCallStates) {
            if (callState.getImsCallServiceType() == 2 && callState.getCallState() == 1) {
                return true;
            }
        }
        return false;
    }

    CallState getActiveCall() {
        for (CallState callState : this.mCallStates) {
            if (callState.getCallState() == 1) {
                return callState;
            }
        }
        return null;
    }

    boolean hasVideoCall() {
        for (CallState callState : this.mCallStates) {
            if (callState.getImsCallServiceType() == 1 && callState.getImsCallType() == 4 && (callState.getCallState() == 8 || callState.getCallState() == 2 || callState.getCallState() == 1)) {
                return true;
            }
        }
        return false;
    }

    boolean hasVoiceCall() {
        for (CallState callState : this.mCallStates) {
            if (callState.getImsCallServiceType() == 1 && callState.getImsCallType() == 2) {
                return true;
            }
        }
        return false;
    }

    void registerCallTypeChangedListener(int i, Handler handler, int i2, Object obj) {
        if (i != 4 && i != 10) {
            Log.d(this.mLogTag, "registerCallTypeChangedListener : wrong netCapability");
            return;
        }
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i2, obj);
            if (i == 4) {
                this.mCallTypeChangedEventListener = qnsRegistrant;
                return;
            } else {
                if (i == 10) {
                    this.mEmergencyCallTypeChangedEventListener = qnsRegistrant;
                    return;
                }
                return;
            }
        }
        Log.d(this.mLogTag, "registerCallTypeChangedListener : Handler is Null");
    }

    void unregisterCallTypeChangedListener(int i, Handler handler) {
        if (i != 4 && i != 10) {
            Log.d(this.mLogTag, "unregisterCallTypeChangedListener : wrong netCapability");
            return;
        }
        if (handler == null) {
            Log.d(this.mLogTag, "unregisterCallTypeChangedListener : Handler is Null");
        } else if (i == 4) {
            this.mCallTypeChangedEventListener = null;
        } else if (i == 10) {
            this.mEmergencyCallTypeChangedEventListener = null;
        }
    }

    ActiveCallTracker getActiveCallTracker() {
        return this.mActiveCallTracker;
    }

    void onSrvccStateChangedInternal(int i) {
        if (i == 1) {
            this.mCallStates.clear();
            if (this.mLastNormalCallType != 0) {
                this.mLastNormalCallType = 0;
                QnsRegistrant qnsRegistrant = this.mCallTypeChangedEventListener;
                if (qnsRegistrant != null) {
                    qnsRegistrant.notifyResult(0);
                }
            }
            if (this.mLastEmergencyCallType != 0) {
                this.mLastEmergencyCallType = 0;
                if (this.mEmergencyOverIms) {
                    this.mEmergencyOverIms = false;
                    QnsRegistrant qnsRegistrant2 = this.mCallTypeChangedEventListener;
                    if (qnsRegistrant2 != null) {
                        qnsRegistrant2.notifyResult(0);
                        return;
                    }
                    return;
                }
                QnsRegistrant qnsRegistrant3 = this.mEmergencyCallTypeChangedEventListener;
                if (qnsRegistrant3 != null) {
                    qnsRegistrant3.notifyResult(0);
                }
            }
        }
    }

    private boolean isDataNetworkConnected(int i) {
        PreciseDataConnectionState lastPreciseDataConnectionState = this.mTelephonyListener.getLastPreciseDataConnectionState(i);
        if (lastPreciseDataConnectionState == null) {
            return false;
        }
        int state = lastPreciseDataConnectionState.getState();
        return state == 2 || state == 5 || state == 3;
    }
}
