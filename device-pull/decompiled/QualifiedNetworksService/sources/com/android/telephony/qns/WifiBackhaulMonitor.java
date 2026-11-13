package com.android.telephony.qns;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class WifiBackhaulMonitor {
    private final QnsCarrierConfigManager mConfigManager;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private final Handler mHandler;
    private final HandlerThread mHandlerThread;
    private final ConnectivityManager.NetworkCallback mNetworkCallback;
    private final QnsImsManager mQnsImsManager;
    private final QnsTimer mQnsTimer;
    private final QnsRegistrantList mRegistrantList;
    private final int mSlotIndex;
    private final String mTag;
    private boolean mRttResult = false;
    ArrayList mValidIpList = new ArrayList();
    private boolean mIsCallbackRegistered = false;
    private boolean mIsRttScheduled = false;
    private boolean mIsCellularAvailable = false;
    private boolean mIsIwlanConnected = false;
    private boolean mIsRttRunning = false;
    private String mInterfaceName = null;
    private int mRttTimerId = -1;

    class BackhaulHandler extends Handler {
        BackhaulHandler() {
            super(WifiBackhaulMonitor.this.mHandlerThread.getLooper());
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            WifiBackhaulMonitor.this.log("handleMessage what = " + message.what);
            int i = message.what;
            if (i == 1) {
                WifiBackhaulMonitor.this.onRttCheckStarted();
                return;
            }
            if (i == 2) {
                WifiBackhaulMonitor.this.onImsRegistrationStateChanged((QnsImsManager.ImsRegistrationState) ((QnsAsyncResult) message.obj).mResult);
            } else {
                WifiBackhaulMonitor.this.log("Invalid event = " + message.what);
            }
        }
    }

    class WiFiStatusCallback extends ConnectivityManager.NetworkCallback {
        private WiFiStatusCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            LinkProperties linkProperties;
            super.onAvailable(network);
            if (network == null || (linkProperties = WifiBackhaulMonitor.this.mConnectivityManager.getLinkProperties(network)) == null || !linkProperties.getInterfaceName().contains("wlan")) {
                return;
            }
            WifiBackhaulMonitor.this.mInterfaceName = linkProperties.getInterfaceName();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            super.onLost(network);
            WifiBackhaulMonitor.this.stopRttSchedule();
            WifiBackhaulMonitor.this.mInterfaceName = null;
            WifiBackhaulMonitor.this.mRttResult = false;
        }
    }

    WifiBackhaulMonitor(Context context, QnsCarrierConfigManager qnsCarrierConfigManager, QnsImsManager qnsImsManager, QnsTimer qnsTimer, int i) {
        this.mSlotIndex = i;
        String str = WifiBackhaulMonitor.class.getSimpleName() + "[" + i + "]";
        this.mTag = str;
        this.mContext = context;
        this.mConnectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        this.mConfigManager = qnsCarrierConfigManager;
        this.mQnsImsManager = qnsImsManager;
        this.mQnsTimer = qnsTimer;
        this.mNetworkCallback = new WiFiStatusCallback();
        this.mRegistrantList = new QnsRegistrantList();
        HandlerThread handlerThread = new HandlerThread(str);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        this.mHandler = new BackhaulHandler();
    }

    boolean isRttCheckEnabled() {
        return this.mConfigManager.getWlanRttServerAddressConfig() != null;
    }

    void registerForRttStatusChange(Handler handler, int i) {
        this.mRegistrantList.addUnique(handler, i, null);
        if (this.mIsCallbackRegistered) {
            return;
        }
        this.mQnsImsManager.registerImsRegistrationStatusChanged(this.mHandler, 2);
        this.mConnectivityManager.registerNetworkCallback(new NetworkRequest.Builder().clearCapabilities().addCapability(12).addTransportType(1).build(), this.mNetworkCallback);
        this.mIsCallbackRegistered = true;
    }

    void unRegisterForRttStatusChange(Handler handler) {
        this.mRegistrantList.remove(handler);
        if (this.mRegistrantList.size() == 0) {
            clearAll();
        }
    }

    void requestRttCheck() {
        if (!this.mIsRttRunning) {
            int i = this.mRttTimerId;
            if (i != -1) {
                this.mQnsTimer.unregisterTimer(i);
                this.mRttTimerId = -1;
            }
            this.mHandler.sendEmptyMessage(1);
            return;
        }
        log("RTT check is already running");
    }

    void setCellularAvailable(boolean z) {
        if (this.mIsCellularAvailable != z) {
            this.mIsCellularAvailable = z;
            if (z) {
                startRttSchedule();
            } else {
                stopRttSchedule();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRttCheckStarted() {
        this.mIsRttRunning = true;
        boolean zStartRttCheck = startRttCheck();
        this.mRttResult = zStartRttCheck;
        if (this.mIsRttScheduled && zStartRttCheck) {
            this.mIsRttScheduled = false;
            startRttSchedule();
        }
        this.mIsRttRunning = false;
        notifyRttResult();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onImsRegistrationStateChanged(QnsImsManager.ImsRegistrationState imsRegistrationState) {
        if (imsRegistrationState.getTransportType() == 2) {
            if (imsRegistrationState.getEvent() == 2) {
                this.mIsIwlanConnected = true;
                startRttSchedule();
                return;
            } else {
                if (imsRegistrationState.getEvent() == 0) {
                    this.mIsIwlanConnected = false;
                    stopRttSchedule();
                    return;
                }
                return;
            }
        }
        if (imsRegistrationState.getTransportType() == 1 && imsRegistrationState.getEvent() == 2) {
            this.mIsIwlanConnected = false;
            stopRttSchedule();
        }
    }

    private void startRttSchedule() {
        int i;
        if (this.mIsRttScheduled || !this.mIsCellularAvailable || !this.mIsIwlanConnected || (i = this.mConfigManager.getWlanRttOtherConfigs()[4]) <= 0) {
            return;
        }
        startRttSchedule(i);
    }

    private void startRttSchedule(int i) {
        log("start RTT schedule for " + i);
        this.mRttTimerId = this.mQnsTimer.registerTimer(Message.obtain(this.mHandler, 1), (long) i);
        this.mIsRttScheduled = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopRttSchedule() {
        if (this.mIsRttScheduled) {
            log("stop RTT schedule");
            this.mQnsTimer.unregisterTimer(this.mRttTimerId);
            this.mRttTimerId = -1;
            this.mIsRttScheduled = false;
        }
    }

    private void notifyRttResult() {
        this.mRegistrantList.notifyResult(Boolean.valueOf(this.mRttResult));
        this.mValidIpList.clear();
    }

    private boolean startRttCheck() {
        int i;
        if (this.mInterfaceName == null) {
            log("Wifi interface is not set for RTT check");
            return false;
        }
        int[] wlanRttOtherConfigs = this.mConfigManager.getWlanRttOtherConfigs();
        boolean z = true;
        if (wlanRttOtherConfigs == null || wlanRttOtherConfigs.length == 0) {
            log("No configurations are set for RTT check");
            return true;
        }
        int i2 = wlanRttOtherConfigs[0];
        int iMax = Math.max(wlanRttOtherConfigs[1], 200);
        int i3 = 2;
        int i4 = wlanRttOtherConfigs[2];
        int i5 = wlanRttOtherConfigs[3];
        String wlanRttServerAddressConfig = this.mConfigManager.getWlanRttServerAddressConfig();
        try {
            List[] hostAddresses = getHostAddresses(wlanRttServerAddressConfig);
            Runtime runtime = Runtime.getRuntime();
            String[] strArr = {"ping", "ping6"};
            int i6 = 0;
            int i7 = 0;
            boolean z2 = true;
            while (i6 < i3) {
                String str = strArr[i6];
                boolean z3 = z2;
                for (String str2 : hostAddresses[i7]) {
                    StringBuilder sb = new StringBuilder(str);
                    boolean z4 = z;
                    sb.append(" -I ");
                    sb.append(this.mInterfaceName);
                    sb.append(" -i ");
                    sb.append(iMax / 1000.0f);
                    sb.append(" -s ");
                    sb.append(i4);
                    sb.append(" -c ");
                    sb.append(i2);
                    sb.append(" ");
                    sb.append(str2);
                    try {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(runtime.exec(sb.toString()).getInputStream()));
                        while (true) {
                            String line = bufferedReader.readLine();
                            if (line == null) {
                                i = i3;
                                break;
                            }
                            if (line.contains("/avg/")) {
                                int iIndexOf = line.indexOf("/", line.indexOf("="));
                                i = i3;
                                try {
                                    z3 = Float.parseFloat(line.substring(iIndexOf + 1, line.indexOf("/", iIndexOf + 2))) <= ((float) i5) ? z4 : false;
                                    if (z3) {
                                        log("RTT check is success.");
                                        return z4;
                                    }
                                    i3 = i;
                                } catch (IOException | NumberFormatException e) {
                                    e = e;
                                }
                            }
                            e.printStackTrace();
                        }
                    } catch (IOException | NumberFormatException e2) {
                        e = e2;
                        i = i3;
                    }
                    z = z4;
                    i3 = i;
                }
                i7++;
                i6++;
                z2 = z3;
            }
            log("RTT Result: " + z2);
            return z2;
        } catch (UnknownHostException unused) {
            log("Host not found for " + wlanRttServerAddressConfig);
            return true;
        }
    }

    private List[] getHostAddresses(String str) throws UnknownHostException {
        List[] listArr = {new ArrayList(), new ArrayList()};
        for (InetAddress inetAddress : InetAddress.getAllByName(str)) {
            if (inetAddress instanceof Inet4Address) {
                listArr[0].add(inetAddress.getHostAddress());
            } else {
                listArr[1].add(inetAddress.getHostAddress());
            }
        }
        return listArr;
    }

    void close() {
        this.mHandlerThread.quit();
        clearAll();
    }

    void clearAll() {
        stopRttSchedule();
        this.mRegistrantList.removeAll();
        if (this.mIsCallbackRegistered) {
            this.mConnectivityManager.unregisterNetworkCallback(this.mNetworkCallback);
            this.mQnsImsManager.unregisterImsRegistrationStatusChanged(this.mHandler);
            this.mIsCallbackRegistered = false;
        }
        this.mIsRttRunning = false;
        this.mIsCellularAvailable = false;
        this.mIsIwlanConnected = false;
        this.mIsRttScheduled = false;
    }

    int getRttTimerId() {
        return this.mRttTimerId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String str) {
        Log.d(this.mTag, str);
    }
}
