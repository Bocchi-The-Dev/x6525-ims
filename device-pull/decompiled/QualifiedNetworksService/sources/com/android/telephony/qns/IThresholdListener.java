package com.android.telephony.qns;

/* JADX INFO: loaded from: classes.dex */
public interface IThresholdListener {
    void onCellularThresholdChanged(Threshold[] thresholdArr);

    void onWifiThresholdChanged(Threshold[] thresholdArr);
}
