package com.android.telephony.qns;

import android.os.Handler;

/* JADX INFO: loaded from: classes.dex */
class CellularNetworkStatusTracker {
    private final String mLogTag;
    private final QnsTelephonyListener mQnsTelephonyListener;
    private final int mSlotIndex;

    public void close() {
    }

    CellularNetworkStatusTracker(QnsTelephonyListener qnsTelephonyListener, int i) {
        this.mSlotIndex = i;
        this.mLogTag = "QNS_" + CellularNetworkStatusTracker.class.getSimpleName() + "_" + i;
        this.mQnsTelephonyListener = qnsTelephonyListener;
    }

    void registerQnsTelephonyInfoChanged(int i, Handler handler, int i2) {
        this.mQnsTelephonyListener.registerQnsTelephonyInfoChanged(i, handler, i2, null, true);
    }

    void unregisterQnsTelephonyInfoChanged(int i, Handler handler) {
        this.mQnsTelephonyListener.unregisterQnsTelephonyInfoChanged(i, handler);
    }

    boolean isAirplaneModeEnabled() {
        return this.mQnsTelephonyListener.isAirplaneModeEnabled();
    }
}
