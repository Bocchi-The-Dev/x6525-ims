package com.android.telephony.qns;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.PreciseDataConnectionState;
import android.telephony.data.ApnSetting;
import android.util.Log;
import android.util.SparseArray;

/* JADX INFO: loaded from: classes.dex */
class DataConnectionStatusTracker {
    private int mDataConnectionFailCause;
    private final QnsRegistrantList mDataConnectionStatusRegistrants;
    protected final Handler mHandler;
    private DataConnectionChangedInfo mLastUpdatedDcChangedInfo;
    private final String mLogTag;
    private final int mNetCapability;
    private final QnsTelephonyListener mQnsTelephonyListener;
    protected final int mSlotIndex;
    private int mState = 0;
    private int mTransportType = -1;
    private SparseArray mLastApnSettings = new SparseArray();

    DataConnectionStatusTracker(QnsTelephonyListener qnsTelephonyListener, Looper looper, int i, int i2) {
        this.mLogTag = "QNS_" + DataConnectionStatusTracker.class.getSimpleName() + "_" + i + "_" + QnsUtils.getNameOfNetCapability(i2);
        this.mSlotIndex = i;
        this.mNetCapability = i2;
        DataConnectionStatusTrackerHandler dataConnectionStatusTrackerHandler = new DataConnectionStatusTrackerHandler(looper);
        this.mHandler = dataConnectionStatusTrackerHandler;
        this.mDataConnectionStatusRegistrants = new QnsRegistrantList();
        this.mQnsTelephonyListener = qnsTelephonyListener;
        qnsTelephonyListener.registerPreciseDataConnectionStateChanged(i2, dataConnectionStatusTrackerHandler, 11001, null, true);
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    boolean isInactiveState() {
        return this.mState == 0;
    }

    boolean isActiveState() {
        int i = this.mState;
        return i == 2 || i == 3;
    }

    boolean isHandoverState() {
        return this.mState == 3;
    }

    boolean isConnectionInProgress() {
        int i = this.mState;
        return i == 1 || i == 3;
    }

    int getLastTransportType() {
        return this.mTransportType;
    }

    ApnSetting getLastApnSetting(int i) {
        try {
            return (ApnSetting) this.mLastApnSettings.get(i);
        } catch (Exception unused) {
            return null;
        }
    }

    void registerDataConnectionStatusChanged(Handler handler, int i) {
        if (handler != null) {
            this.mDataConnectionStatusRegistrants.addUnique(handler, i, null);
        }
        if (this.mLastUpdatedDcChangedInfo != null) {
            new QnsRegistrant(handler, i, null).notifyResult(this.mLastUpdatedDcChangedInfo);
        }
    }

    void unRegisterDataConnectionStatusChanged(Handler handler) {
        if (handler != null) {
            this.mDataConnectionStatusRegistrants.remove(handler);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
        int transportType = preciseDataConnectionState.getTransportType();
        int state = preciseDataConnectionState.getState();
        this.mDataConnectionFailCause = preciseDataConnectionState.getLastCauseCode();
        log("onDataConnectionChanged transportType:" + QnsConstants.transportTypeToString(transportType) + " state:" + QnsConstants.dataStateToString(preciseDataConnectionState.getState()) + " cause:" + preciseDataConnectionState.getLastCauseCode());
        if (state == 0) {
            int i = this.mState;
            if (i == 2 || i == 3) {
                this.mState = 0;
                this.mTransportType = -1;
                log("Connection Disconnected");
                notifyDataConnectionStatusChangedEvent(0);
            } else if (i == 1) {
                this.mState = 0;
                this.mTransportType = -1;
                log("Initial connect failed");
                notifyDataConnectionFailed(transportType);
            }
        } else if (state != 1) {
            if (state == 2) {
                int i2 = this.mState;
                if (i2 == 1 || i2 == 0) {
                    this.mState = 2;
                    this.mTransportType = transportType;
                    log("Data Connected Transport: " + QnsConstants.transportTypeToString(this.mTransportType));
                    notifyDataConnectionStatusChangedEvent(2);
                } else if (i2 == 3 && this.mTransportType != transportType) {
                    this.mState = 2;
                    this.mTransportType = transportType;
                    log("Handover completed to: " + QnsConstants.transportTypeToString(this.mTransportType));
                    notifyDataConnectionStatusChangedEvent(5);
                } else if (i2 == 3 && this.mTransportType == transportType) {
                    this.mState = 2;
                    log("Handover failed and return to: " + QnsConstants.transportTypeToString(this.mTransportType));
                    notifyDataConnectionStatusChangedEvent(6);
                }
            } else if (state != 3) {
                if (state == 5) {
                    if (this.mState == 2 && this.mTransportType == transportType) {
                        this.mState = 3;
                        log("Handover initiated from " + QnsConstants.transportTypeToString(transportType));
                        notifyDataConnectionStatusChangedEvent(4);
                    } else {
                        log("Ignore STATE_HANDOVER since request is not for Src TransportType: " + QnsConstants.transportTypeToString(this.mTransportType));
                    }
                }
            } else if (this.mState == 3 && this.mTransportType != transportType) {
                this.mState = 2;
                this.mTransportType = transportType;
                log("QNS assumes Handover completed to: " + QnsConstants.transportTypeToString(this.mTransportType));
                notifyDataConnectionStatusChangedEvent(5);
            }
        } else if (this.mState == 0) {
            this.mState = 1;
            log("Initial Connect inited transport: " + QnsConstants.transportTypeToString(transportType));
            notifyDataConnectionStarted(transportType);
        }
        this.mLastApnSettings.put(this.mTransportType, preciseDataConnectionState.getApnSetting());
    }

    private void notifyDataConnectionStarted(int i) {
        DataConnectionChangedInfo dataConnectionChangedInfo = new DataConnectionChangedInfo(1, this.mState, i);
        this.mLastUpdatedDcChangedInfo = dataConnectionChangedInfo;
        this.mDataConnectionStatusRegistrants.notifyResult(dataConnectionChangedInfo);
    }

    private void notifyDataConnectionFailed(int i) {
        DataConnectionChangedInfo dataConnectionChangedInfo = new DataConnectionChangedInfo(3, this.mState, i);
        this.mLastUpdatedDcChangedInfo = dataConnectionChangedInfo;
        this.mDataConnectionStatusRegistrants.notifyResult(dataConnectionChangedInfo);
    }

    private void notifyDataConnectionStatusChangedEvent(int i) {
        DataConnectionChangedInfo dataConnectionChangedInfo = new DataConnectionChangedInfo(i, this.mState, this.mTransportType);
        this.mLastUpdatedDcChangedInfo = dataConnectionChangedInfo;
        this.mDataConnectionStatusRegistrants.notifyResult(dataConnectionChangedInfo);
    }

    void close() {
        this.mQnsTelephonyListener.unregisterPreciseDataConnectionStateChanged(this.mNetCapability, this.mHandler);
        this.mDataConnectionStatusRegistrants.removeAll();
    }

    static String stateToString(int i) {
        if (i == 0) {
            return "STATE_INCATIVE";
        }
        if (i == 1) {
            return "STATE_CONNCTING";
        }
        if (i == 2) {
            return "STATE_CONNECTED";
        }
        if (i == 3) {
            return "STATE_HANDOVER";
        }
        return "INVALID";
    }

    static String eventToString(int i) {
        switch (i) {
            case 0:
                return "EVENT_DATA_CONNECTION_DISCONNECTED";
            case 1:
                return "EVENT_DATA_CONNECTION_STARTED";
            case 2:
                return "EVENT_DATA_CONNECTION_CONNECTED";
            case 3:
                return "EVENT_DATA_CONNECTION_FAILED";
            case 4:
                return "EVENT_DATA_CONNECTION_HANDOVER_STARTED";
            case 5:
                return "EVENT_DATA_CONNECTION_HANDOVER_SUCCESS";
            case 6:
                return "EVENT_DATA_CONNECTION_HANDOVER_FAILED";
            default:
                return "INVALID";
        }
    }

    class DataConnectionChangedInfo {
        private final int mCurrentTransportType;
        private final int mEvent;
        private final int mState;

        public String toString() {
            return "DataConnectionChangedInfo{mEvent=" + DataConnectionStatusTracker.eventToString(this.mEvent) + ", mState=" + DataConnectionStatusTracker.stateToString(this.mState) + ", mCurrentTransportType=" + QnsConstants.transportTypeToString(this.mCurrentTransportType) + '}';
        }

        DataConnectionChangedInfo(int i, int i2, int i3) {
            this.mEvent = i;
            this.mState = i2;
            this.mCurrentTransportType = i3;
        }

        int getState() {
            return this.mState;
        }

        int getEvent() {
            return this.mEvent;
        }

        int getTransportType() {
            return this.mCurrentTransportType;
        }
    }

    class DataConnectionStatusTrackerHandler extends Handler {
        DataConnectionStatusTrackerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            DataConnectionStatusTracker.this.log("handleMessage msg=" + message.what);
            QnsAsyncResult qnsAsyncResult = (QnsAsyncResult) message.obj;
            int i = message.what;
            DataConnectionStatusTracker dataConnectionStatusTracker = DataConnectionStatusTracker.this;
            if (i == 11001) {
                dataConnectionStatusTracker.onDataConnectionStateChanged((PreciseDataConnectionState) qnsAsyncResult.mResult);
                return;
            }
            dataConnectionStatusTracker.log("never reach here msg=" + message.what);
        }
    }
}
