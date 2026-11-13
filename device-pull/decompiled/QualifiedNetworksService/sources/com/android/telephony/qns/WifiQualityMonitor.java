package com.android.telephony.qns;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class WifiQualityMonitor extends QualityMonitor {
    private final NetworkRequest.Builder mBuilder;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    Handler mHandler;
    private boolean mIsBackhaulRunning;
    private boolean mIsRegistered;
    private final QnsTimer mQnsTimer;
    private int mRegisteredThreshold;
    private final String mTag;
    private final List mTimerIds;
    private final WiFiThresholdCallback mWiFiThresholdCallback;
    private final WifiManager mWifiManager;
    private int mWifiRssi;

    class WiFiThresholdCallback extends ConnectivityManager.NetworkCallback {
        private WiFiThresholdCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            super.onCapabilitiesChanged(network, networkCapabilities);
            Log.d(WifiQualityMonitor.this.mTag, "onCapabilitiesChanged wlan network=" + network + ", capabilities=" + networkCapabilities);
            if (networkCapabilities != null) {
                WifiQualityMonitor.this.mWifiRssi = networkCapabilities.getSignalStrength();
                Log.d(WifiQualityMonitor.this.mTag, "onCapabilitiesChanged_rssi: " + WifiQualityMonitor.this.mWifiRssi);
                WifiQualityMonitor wifiQualityMonitor = WifiQualityMonitor.this;
                wifiQualityMonitor.validateWqmStatus(wifiQualityMonitor.mWifiRssi);
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            super.onLost(network);
            WifiQualityMonitor wifiQualityMonitor = WifiQualityMonitor.this;
            wifiQualityMonitor.mWifiRssi = wifiQualityMonitor.getCurrentQuality(1);
            Log.d(WifiQualityMonitor.this.mTag, "onLost_rssi=" + WifiQualityMonitor.this.mWifiRssi);
            WifiQualityMonitor wifiQualityMonitor2 = WifiQualityMonitor.this;
            wifiQualityMonitor2.validateWqmStatus(wifiQualityMonitor2.mWifiRssi);
        }
    }

    synchronized void validateWqmStatus(int i) {
        try {
            boolean zIsWifiRssiValid = isWifiRssiValid(i);
            String str = this.mTag;
            if (zIsWifiRssiValid) {
                Log.d(str, "Registered Threshold @ Wqm Status check =" + this.mRegisteredThreshold);
                this.mHandler.obtainMessage(1002, i, 0).sendToTarget();
            } else {
                Log.d(str, "Cancel backhaul if running for invalid SS received");
                clearBackHaulTimer();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isWifiRssiValid(int i) {
        if (this.mRegisteredThreshold == Integer.MIN_VALUE || i >= 0 || i <= Integer.MIN_VALUE || i == -127) {
            return false;
        }
        Log.d(this.mTag, "rssi under check is valid");
        return true;
    }

    private void clearBackHaulTimer() {
        Log.d(this.mTag, "Stop all active backhaul timers");
        Iterator it = this.mTimerIds.iterator();
        while (it.hasNext()) {
            this.mQnsTimer.unregisterTimer(((Integer) it.next()).intValue());
        }
        this.mTimerIds.clear();
        this.mWaitingThresholds.clear();
    }

    WifiQualityMonitor(Context context, QnsTimer qnsTimer) {
        super(QualityMonitor.class.getSimpleName().concat("-I"));
        this.mRegisteredThreshold = Integer.MIN_VALUE;
        this.mIsRegistered = false;
        String strConcat = WifiQualityMonitor.class.getSimpleName().concat("-I");
        this.mTag = strConcat;
        this.mContext = context;
        this.mQnsTimer = qnsTimer;
        this.mTimerIds = new ArrayList();
        HandlerThread handlerThread = new HandlerThread(strConcat);
        handlerThread.start();
        this.mHandler = new WiFiEventsHandler(handlerThread.getLooper());
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        this.mConnectivityManager = connectivityManager;
        WifiManager wifiManager = (WifiManager) context.getSystemService(WifiManager.class);
        this.mWifiManager = wifiManager;
        if (connectivityManager == null) {
            Log.e(strConcat, "Failed to get Connectivity Service");
        }
        if (wifiManager == null) {
            Log.e(strConcat, "Failed to get WiFi Service");
        }
        this.mWiFiThresholdCallback = new WiFiThresholdCallback();
        this.mBuilder = new NetworkRequest.Builder().addCapability(12).addCapability(13).addTransportType(1);
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized int getCurrentQuality(int i, int i2) {
        return getCurrentQuality(i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getCurrentQuality(int i) {
        return this.mWifiManager.getConnectionInfo().getRssi();
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void registerThresholdChange(ThresholdCallback thresholdCallback, int i, Threshold[] thresholdArr, int i2) {
        Log.d(this.mTag, "registerThresholds for netCapability=" + QnsUtils.getNameOfNetCapability(i));
        super.registerThresholdChange(thresholdCallback, i, thresholdArr, i2);
        updateThresholdsForNetCapability(i, i2, thresholdArr);
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void unregisterThresholdChange(int i, int i2) {
        super.unregisterThresholdChange(i, i2);
        checkForThresholdRegistration();
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void updateThresholdsForNetCapability(int i, int i2, Threshold[] thresholdArr) {
        super.updateThresholdsForNetCapability(i, i2, thresholdArr);
        checkForThresholdRegistration();
    }

    protected void notifyThresholdChange(String str, Threshold[] thresholdArr) {
        IThresholdListener iThresholdListener = (IThresholdListener) this.mThresholdCallbackMap.get(str);
        Log.d(this.mTag, "Notify Threshold Change to listener = " + iThresholdListener);
        if (iThresholdListener != null) {
            iThresholdListener.onWifiThresholdChanged(thresholdArr);
        }
    }

    private void checkForThresholdRegistration() {
        Iterator it = this.mThresholdsList.entrySet().iterator();
        int threshold = Integer.MIN_VALUE;
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            for (Threshold threshold2 : (List) ((Map.Entry) it.next()).getValue()) {
                if (threshold2.getMeasurementType() == 1) {
                    if (threshold2.getMatchType() == 1) {
                        if (threshold > threshold2.getThreshold() || threshold == Integer.MIN_VALUE) {
                            threshold = threshold2.getThreshold();
                        }
                    } else if (threshold < threshold2.getThreshold()) {
                        threshold = threshold2.getThreshold();
                    }
                }
            }
        }
        Log.d(this.mTag, "Registered threshold = " + this.mRegisteredThreshold + ", new threshold = " + threshold);
        if (threshold != this.mRegisteredThreshold) {
            this.mRegisteredThreshold = threshold;
            updateRequest(threshold != Integer.MIN_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void validateForWifiBackhaul(int i) {
        this.mIsBackhaulRunning = false;
        for (Map.Entry entry : this.mThresholdsList.entrySet()) {
            if (!((Boolean) this.mWaitingThresholds.getOrDefault(entry.getKey(), Boolean.FALSE)).booleanValue()) {
                for (Threshold threshold : (List) entry.getValue()) {
                    if (threshold.isMatching(i)) {
                        Log.d(this.mTag, "RSSI matched for threshold = " + threshold);
                        handleMatchingThreshold((String) entry.getKey(), threshold, i);
                    }
                }
            }
        }
    }

    private void handleMatchingThreshold(String str, Threshold threshold, int i) {
        int waitTime = threshold.getWaitTime();
        if (waitTime < 0 && threshold.getMatchType() != 2) {
            waitTime = 3000;
        }
        if (waitTime > 0) {
            this.mWaitingThresholds.put(str, Boolean.TRUE);
            Log.d(this.mTag, "Starting backhaul timer = " + waitTime);
            if (this.mIsBackhaulRunning) {
                return;
            }
            this.mTimerIds.add(Integer.valueOf(this.mQnsTimer.registerTimer(Message.obtain(this.mHandler, 1004), waitTime)));
            this.mIsBackhaulRunning = true;
            return;
        }
        Log.d(this.mTag, "Notify for RSSI Threshold Registered w/o Backhaul = " + waitTime);
        checkAndNotifySignalStrength(str, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void validateThresholdsAfterBackHaul(int i) {
        this.mWaitingThresholds.clear();
        Iterator it = this.mThresholdsList.entrySet().iterator();
        while (it.hasNext()) {
            checkAndNotifySignalStrength((String) ((Map.Entry) it.next()).getKey(), i);
        }
    }

    private void checkAndNotifySignalStrength(String str, int i) {
        List<Threshold> list = (List) this.mThresholdsList.get(str);
        if (list == null) {
            return;
        }
        Log.d(this.mTag, "checkAndNotifySignalStrength for " + list);
        ArrayList arrayList = new ArrayList();
        for (Threshold threshold : list) {
            if (threshold.isMatching(i)) {
                Threshold thresholdCopy = threshold.copy();
                thresholdCopy.setThreshold(i);
                arrayList.add(thresholdCopy);
            }
        }
        if (arrayList.size() > 0) {
            notifyThresholdChange(str, (Threshold[]) arrayList.toArray(new Threshold[0]));
        }
    }

    private void updateRequest(boolean z) {
        if (!z) {
            unregisterCallback();
            if (this.mThresholdsList.isEmpty()) {
                clearBackHaulTimer();
                return;
            }
            return;
        }
        Log.d(this.mTag, "Listening to threshold = " + this.mRegisteredThreshold);
        this.mBuilder.setSignalStrength(this.mRegisteredThreshold);
        registerCallback();
    }

    private void unregisterCallback() {
        if (this.mIsRegistered) {
            Log.d(this.mTag, "Unregister callbacks");
            this.mIsRegistered = false;
            this.mConnectivityManager.unregisterNetworkCallback(this.mWiFiThresholdCallback);
        }
    }

    private void registerCallback() {
        unregisterCallback();
        if (this.mIsRegistered) {
            return;
        }
        Log.d(this.mTag, "Register callbacks");
        this.mConnectivityManager.registerNetworkCallback(this.mBuilder.build(), this.mWiFiThresholdCallback);
        this.mIsRegistered = true;
    }

    int getRegisteredThreshold() {
        return this.mRegisteredThreshold;
    }

    class WiFiEventsHandler extends Handler {
        WiFiEventsHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(WifiQualityMonitor.this.mTag, "handleMessage what = " + message.what);
            int i = message.what;
            if (i == 1002) {
                Log.d(WifiQualityMonitor.this.mTag, "start validating for rssi = " + message.arg1);
                WifiQualityMonitor.this.validateForWifiBackhaul(message.arg1);
                return;
            }
            WifiQualityMonitor wifiQualityMonitor = WifiQualityMonitor.this;
            if (i == 1004) {
                wifiQualityMonitor.mWifiRssi = wifiQualityMonitor.getCurrentQuality(1);
                Log.d(WifiQualityMonitor.this.mTag, "Backhaul timer expired, wifi rssi = " + WifiQualityMonitor.this.mWifiRssi);
                WifiQualityMonitor wifiQualityMonitor2 = WifiQualityMonitor.this;
                if (wifiQualityMonitor2.isWifiRssiValid(wifiQualityMonitor2.mWifiRssi)) {
                    WifiQualityMonitor wifiQualityMonitor3 = WifiQualityMonitor.this;
                    wifiQualityMonitor3.validateThresholdsAfterBackHaul(wifiQualityMonitor3.mWifiRssi);
                    return;
                }
                return;
            }
            Log.d(wifiQualityMonitor.mTag, "Not Handled !");
        }
    }

    public void close() {
        unregisterCallback();
        this.mWifiRssi = Integer.MIN_VALUE;
        this.mIsRegistered = false;
        this.mRegisteredThreshold = Integer.MIN_VALUE;
        Log.d(this.mTag, "closed WifiQualityMonitor");
    }

    @Override // com.android.telephony.qns.QualityMonitor
    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "WifiQualityMonitor:");
        super.dump(printWriter, str);
        printWriter.println(str + ", mIsRegistered=" + this.mIsRegistered + ", mIsBackhaulRunning=" + this.mIsBackhaulRunning);
        printWriter.println(str + "mWifiRssi=" + this.mWifiRssi + ", mRegisteredThreshold=" + this.mRegisteredThreshold);
    }
}
