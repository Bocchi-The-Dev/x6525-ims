package com.android.telephony.qns;

import android.util.Log;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executor;
import kotlin.ranges.IntProgression$$ExternalSyntheticBUOutline0;

/* JADX INFO: loaded from: classes.dex */
abstract class ThresholdCallback {
    static final String sLogTag = "ThresholdCallback";
    IThresholdListener mCallback;

    interface CellularThresholdListener {
        void onCellularThresholdChanged(Threshold[] thresholdArr);
    }

    interface WifiThresholdListener {
        void onWifiThresholdChanged(Threshold[] thresholdArr);
    }

    ThresholdCallback() {
    }

    void init(Executor executor) {
        if (executor == null) {
            IntProgression$$ExternalSyntheticBUOutline0.m("executor cannot be null");
        } else {
            this.mCallback = new ThresholdListener(executor, this);
        }
    }

    class ThresholdListener implements IThresholdListener {
        private Executor mExecutor;
        private WeakReference mThresholdCallbackWeakRef;

        ThresholdListener(Executor executor, ThresholdCallback thresholdCallback) {
            this.mExecutor = executor;
            this.mThresholdCallbackWeakRef = new WeakReference(thresholdCallback);
        }

        @Override // com.android.telephony.qns.IThresholdListener
        public void onWifiThresholdChanged(final Threshold[] thresholdArr) {
            final WifiThresholdListener wifiThresholdListener = (WifiThresholdListener) this.mThresholdCallbackWeakRef.get();
            if (wifiThresholdListener == null) {
                Log.w(ThresholdCallback.sLogTag, "Listener is null for wifi threshold notification");
            } else {
                this.mExecutor.execute(new Runnable() { // from class: com.android.telephony.qns.ThresholdCallback$ThresholdListener$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        wifiThresholdListener.onWifiThresholdChanged(thresholdArr);
                    }
                });
            }
        }

        @Override // com.android.telephony.qns.IThresholdListener
        public void onCellularThresholdChanged(final Threshold[] thresholdArr) {
            final CellularThresholdListener cellularThresholdListener = (CellularThresholdListener) this.mThresholdCallbackWeakRef.get();
            if (cellularThresholdListener == null) {
                Log.w(ThresholdCallback.sLogTag, "Listener is null for cellular threshold notification");
            } else {
                this.mExecutor.execute(new Runnable() { // from class: com.android.telephony.qns.ThresholdCallback$ThresholdListener$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        cellularThresholdListener.onCellularThresholdChanged(thresholdArr);
                    }
                });
            }
        }
    }
}
