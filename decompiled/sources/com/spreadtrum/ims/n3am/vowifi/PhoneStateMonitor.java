package com.spreadtrum.ims.n3am.vowifi;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import com.android.ims.ImsManager;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.IWifiIPStateListener;
import com.android.ims.internal.ImsManagerEx;
import com.spreadtrum.ims.ImsConfigImpl;
import com.spreadtrum.ims.n3am.util.Utils;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;
import java.util.HashMap;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class PhoneStateMonitor extends Service {
    public static final int BAND_5_GHZ_END_FREQ_MHZ = 5885;
    public static final int BAND_5_GHZ_START_FREQ_MHZ = 5160;
    private static final int MSG_GET_WIFI_IP_STATE_TIMEOUT = 2;
    private static final int MSG_GET_WIFI_STATUS = 3;
    private static final int MSG_RECONNECT_WIFI = 4;
    private static final int MSG_SEND_NOTIFY = 1;
    private static final int NOTIFY_WIFI_IP_STATE_TIMEOUT = 5000;
    private static final String TAG = Utils.getTag(PhoneStateMonitor.class.getSimpleName());
    private TelephonyManager mTelephonyManager;
    private int mPrimaryCardId = -1;
    private int mPhoneCount = 0;
    private int mAirplaneMode = -1;
    private int mWifiStatus = -1;
    private int mWifiIPAddr = -1;
    private int mWifiEnabledState = -1;
    private boolean mSupportDualVoWifi = false;
    private boolean mIsWifiRoaming = false;
    private boolean mIsWifiIPStateRegistered = false;
    private HashMap<Integer, SimCardAttr> mSimAttrs = new HashMap<>();
    private WifiManager mWifiMgr = null;
    private ConnectivityManager mConnMgr = null;
    private MyHandler mHandler = null;
    private SrmiServiceProxy.SrmiChannel mCmChannel = null;
    private CmMsgReceiver mCmMsgReceiver = null;
    private LinkProperties mLinkProperties = null;
    private boolean mIsWifiIPAvailable = false;
    private boolean mIsPendingNotifyWifiState = false;
    SubStateObserver mSubObserver = null;
    WifiStateObserver mWifiObserver = null;
    PhoneStateChangedReceiver mReceiver = null;
    private IWifiIPStateListener.Stub mWifiIPStateListenerBinder = new IWifiIPStateListener.Stub() { // from class: com.spreadtrum.ims.n3am.vowifi.PhoneStateMonitor.1
        @Override // com.android.ims.internal.IWifiIPStateListener
        public void onWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) {
            Log.d(PhoneStateMonitor.TAG, "onWifiIPStateChange, isWifiConnected:" + isWifiConnected + " isWifiIPAvailable:" + isWifiIPAvailable + " mIsPendingNotifyWifiState:" + PhoneStateMonitor.this.mIsPendingNotifyWifiState);
            PhoneStateMonitor.this.mIsWifiIPAvailable = isWifiIPAvailable;
            if (isWifiConnected && PhoneStateMonitor.this.mIsWifiIPAvailable && PhoneStateMonitor.this.mIsPendingNotifyWifiState) {
                PhoneStateMonitor.this.mIsPendingNotifyWifiState = false;
                PhoneStateMonitor.this.mHandler.removeMessages(2);
                PhoneStateMonitor.this.onWifiStatusChanged(1);
            }
        }
    };

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.i(PhoneStateMonitor.TAG, "Handle the message: " + msg.what);
            if (msg.what == 1) {
                if (msg.obj != null && (msg.obj instanceof SrmiServiceProxy.SrmiMsg)) {
                    SrmiServiceProxy.SrmiMsg srmiMsg = (SrmiServiceProxy.SrmiMsg) msg.obj;
                    srmiMsg.sendout();
                    return;
                } else {
                    Log.e(PhoneStateMonitor.TAG, "Failed to send the notify as there isn't srmi message.");
                    return;
                }
            }
            if (msg.what == 2) {
                Log.e(PhoneStateMonitor.TAG, "Failed to notify wifi IP state and message is timeout.");
                PhoneStateMonitor.this.mIsPendingNotifyWifiState = false;
                PhoneStateMonitor.this.onWifiStatusChanged(1);
            } else if (msg.what == 3) {
                PhoneStateMonitor.this.setWifiStatus(-1);
                PhoneStateMonitor.this.onWifiStatusChanged(PhoneStateMonitor.this.getCurWifiState());
            } else if (msg.what == 4) {
                PhoneStateMonitor.this.handleWifiReconnectRequest();
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mSupportDualVoWifi = Utilities.isSupportDualVoWifi();
        this.mCmChannel = SrmiServiceProxy.getSrmiChannel(this, Constants.SRMI_NAME_CM, 0);
        this.mCmMsgReceiver = new CmMsgReceiver();
        this.mCmChannel.registerRequestMsgReceiver(this.mCmMsgReceiver);
        this.mTelephonyManager = (TelephonyManager) getSystemService("phone");
        if (this.mTelephonyManager != null) {
            this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        } else {
            Log.d(TAG, "mTelephonyManager is null, can't getActiveModemCount");
        }
        for (int phoneId = 0; phoneId < this.mPhoneCount; phoneId++) {
            this.mSimAttrs.put(Integer.valueOf(phoneId), new SimCardAttr(this, phoneId));
        }
        HandlerThread thread = new HandlerThread("PhoneStateMonitor");
        thread.start();
        Looper looper = thread.getLooper();
        this.mHandler = new MyHandler(looper);
        tryRegisterWifiIPStateListener();
        this.mSubObserver = new SubStateObserver(this.mHandler);
        getContentResolver().registerContentObserver(SubscriptionManager.CONTENT_URI, false, this.mSubObserver);
        this.mWifiMgr = (WifiManager) getSystemService("wifi");
        this.mConnMgr = (ConnectivityManager) getSystemService("connectivity");
        this.mWifiObserver = new WifiStateObserver();
        NetworkRequest networkRequest = new NetworkRequest.Builder().addTransportType(1).addCapability(12).build();
        this.mConnMgr.registerNetworkCallback(networkRequest, this.mWifiObserver);
        this.mReceiver = new PhoneStateChangedReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SIM_STATE_CHANGED");
        filter.addAction("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED");
        filter.addAction("android.intent.action.AIRPLANE_MODE");
        filter.addAction("android.intent.action.ACTION_SHUTDOWN");
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        filter.addAction("android.intent.action.SCREEN_OFF");
        filter.addAction("android.intent.action.SCREEN_ON");
        filter.addAction("android.telephony.action.CARRIER_CONFIG_CHANGED");
        registerReceiver(this.mReceiver, filter);
        init();
        Log.d(TAG, "Start phone state monitor.");
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (this.mSubObserver != null) {
            getContentResolver().unregisterContentObserver(this.mSubObserver);
        }
        if (this.mConnMgr != null && this.mWifiObserver != null) {
            this.mConnMgr.unregisterNetworkCallback(this.mWifiObserver);
        }
        if (this.mReceiver != null) {
            unregisterReceiver(this.mReceiver);
        }
        tryUnregisterWifiIPStateListener();
        if (this.mCmChannel != null && this.mCmMsgReceiver != null) {
            this.mCmChannel.unregisterRequestMsgReceiver(this.mCmMsgReceiver);
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void init() {
        this.mPrimaryCardId = getPrimaryCardId();
        onAirplaneModeChanged(getAirplaneMode());
        onWifiStatusChanged(getCurWifiState());
        notifyAllSimStates();
    }

    synchronized void maybeWFCEnabledChanged() {
        Log.i(TAG, "Maybe WFC enabled state changed.");
        for (int phoneId = 0; phoneId < this.mPhoneCount; phoneId++) {
            SimCardAttr attr = this.mSimAttrs.get(Integer.valueOf(phoneId));
            boolean changed = attr.mWFCEnabled.updateValue(Integer.valueOf(getWFCEnabled(phoneId)));
            if (changed) {
                Log.d(TAG, "The phone[" + phoneId + "] changed the WFC enabled state.");
                attr.notifyWFCEnabledState();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void maybeWFCPreferModeChanged() {
        Log.i(TAG, "Maybe WFC mode changed.");
        for (int phoneId = 0; phoneId < this.mPhoneCount; phoneId++) {
            SimCardAttr attr = this.mSimAttrs.get(Integer.valueOf(phoneId));
            boolean changed = attr.mWFCPrefMode.updateValue(Integer.valueOf(getWFCPrefMode(phoneId, false))) || 0 != 0;
            boolean changed2 = attr.mWFCPrefModeRoaming.updateValue(Integer.valueOf(getWFCPrefMode(phoneId, true))) || changed;
            if (changed2) {
                Log.d(TAG, "The phone[" + phoneId + "] changed the WFC pref mode.");
                attr.notifyWFCPrefModeState();
            }
        }
    }

    synchronized void maybeVoLTEEnabledChanged() {
        Log.i(TAG, "Maybe VoLTE enabled state changed.");
        for (int phoneId = 0; phoneId < this.mPhoneCount; phoneId++) {
            SimCardAttr attr = this.mSimAttrs.get(Integer.valueOf(phoneId));
            boolean changed = attr.mVoLTEEnabled.updateValue(Integer.valueOf(getVoLTEEnabled(phoneId)));
            if (changed) {
                Log.d(TAG, "The phone[" + phoneId + "] changed the VoLTE enabled state.");
                attr.notifyVoLTEEnabledState();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleLinkPropertiesChanged(LinkProperties newLp) {
        if (!newLp.equals(this.mLinkProperties)) {
            Log.i(TAG, "New wifi link properties is updated.");
            this.mLinkProperties = newLp;
            if (this.mWifiStatus == 1) {
                WifiInfo wifiInfo = this.mWifiMgr.getConnectionInfo();
                int newIPAddr = wifiInfo != null ? wifiInfo.getIpAddress() : -1;
                if (newIPAddr != this.mWifiIPAddr) {
                    this.mIsWifiRoaming = true;
                    if (isWifiIPAvailable() && this.mIsWifiIPAvailable) {
                        Log.d(TAG, "New wifi link properties, wifi IP is ready.");
                        onWifiStatusChanged(1);
                    } else {
                        Log.d(TAG, "New wifi link properties, wifi IP is not notified.");
                        if (!this.mHandler.hasMessages(2) && !this.mIsPendingNotifyWifiState) {
                            Message timeoutMsg = this.mHandler.obtainMessage(2, null);
                            this.mHandler.sendMessageDelayed(timeoutMsg, 5000L);
                            this.mIsPendingNotifyWifiState = true;
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onWifiStatusChanged(int newStatus) {
        Log.i(TAG, "Wifi status changed. new status: " + newStatus);
        if (this.mWifiStatus != -1 && this.mWifiStatus == newStatus && !this.mIsWifiRoaming) {
            Log.d(TAG, "The new wifi status(" + newStatus + ") is same as the old, and wifi is not in roaming status.");
            return;
        }
        this.mWifiStatus = newStatus;
        Utilities.CmMsgWifiStatus msgWifiStatus = new Utilities.CmMsgWifiStatus();
        msgWifiStatus.setChannel(this.mCmChannel);
        msgWifiStatus.addAttr(new Utilities.CmAttrWifiStatus(Integer.valueOf(this.mWifiStatus)));
        if (this.mWifiStatus == 1) {
            WifiInfo wifiInfo = this.mWifiMgr.getConnectionInfo();
            if (wifiInfo != null && wifiInfo.getNetworkId() != -1) {
                int newIPAddr = wifiInfo.getIpAddress();
                String bssid = wifiInfo.getBSSID() == null ? "" : wifiInfo.getBSSID().replaceAll(":", "");
                int ipAddrSameAsOld = this.mWifiIPAddr == newIPAddr ? 1 : 0;
                msgWifiStatus.addAttr(new Utilities.CmAttrWifiSameAddr(Integer.valueOf(ipAddrSameAsOld)));
                msgWifiStatus.addAttr(new Utilities.CmAttrWifiBSSID(bssid));
                msgWifiStatus.addAttr(new Utilities.CmAttrWifiStandard(Integer.valueOf(getWifiStandard())));
                msgWifiStatus.addAttr(new Utilities.CmAttrWifiSSID(getWifiSSID()));
                this.mIsWifiRoaming = false;
                this.mWifiIPAddr = newIPAddr;
                this.mIsWifiIPAvailable = false;
            }
            Log.w(TAG, "Failed to get valid wifi info, as it is: " + wifiInfo);
            return;
        }
        if (this.mWifiStatus == 0) {
            msgWifiStatus.addAttr(new Utilities.CmAttrWifiDisabled(this.mWifiMgr.isWifiEnabled() ? 0 : 1));
        }
        this.mHandler.sendMessage(this.mHandler.obtainMessage(1, msgWifiStatus));
    }

    private synchronized int getWifiStatus() {
        return this.mWifiStatus;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void setWifiStatus(int status) {
        this.mWifiStatus = status;
    }

    private synchronized void setWifiEnabledStatus() {
        this.mWifiEnabledState = 3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized boolean isWifiNetworkConnectedActually() {
        if (this.mConnMgr == null) {
            Log.e(TAG, " isWifiNetworkConnectedActually failed: ConnectivityManager is null");
            return false;
        }
        Network[] networks = this.mConnMgr.getAllNetworks();
        for (Network network : networks) {
            NetworkInfo networkInfo = this.mConnMgr.getNetworkInfo(network);
            if (networkInfo == null) {
                Log.e(TAG, " isWifiNetworkConnectedActually: NetworkInfo is null, skip");
            } else if (networkInfo.isConnected() && networkInfo.getType() == 1) {
                Log.d(TAG, " isWifiNetworkConnectedActually: true");
                return true;
            }
        }
        return false;
    }

    private synchronized boolean isWifiConnected() {
        if (this.mWifiMgr == null) {
            Log.e(TAG, " isWifiConnected failed: WifiManager is null");
            return false;
        }
        WifiInfo wifiInfo = this.mWifiMgr.getConnectionInfo();
        if (wifiInfo == null || wifiInfo.getNetworkId() == -1) {
            return false;
        }
        Log.d(TAG, "Wifi is connected with id " + wifiInfo.getNetworkId());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleWifiReconnectRequest() {
        Log.i(TAG, "Handle wifi reconnect request.");
        if (isWifiConnected() && getCurWifiState() != 1 && !this.mIsPendingNotifyWifiState && this.mAirplaneMode == 1) {
            Log.d(TAG, "Re-connect wifi.");
            this.mWifiMgr.disconnect();
            this.mWifiMgr.reconnect();
        }
    }

    private synchronized void onWifiEnabledStateChanged(int newValue) {
        Log.i(TAG, "Wifi enabled state changed. wifi enabled state: " + newValue);
        if (this.mWifiEnabledState != -1 && this.mWifiEnabledState == newValue) {
            Log.d(TAG, "The wifi enbaled state(" + newValue + ") is same as the old.");
            return;
        }
        this.mWifiEnabledState = newValue;
        Utilities.CmMsgWifiStatus msgWifiStatus = new Utilities.CmMsgWifiStatus();
        msgWifiStatus.setChannel(this.mCmChannel);
        msgWifiStatus.addAttr(new Utilities.CmAttrWifiStatus(Integer.valueOf(convertWifiState(this.mWifiEnabledState))));
        msgWifiStatus.addAttr(new Utilities.CmAttrWifiDisabled(isWifiEnabled(this.mWifiEnabledState) ? 0 : 1));
        this.mHandler.sendMessage(this.mHandler.obtainMessage(1, msgWifiStatus));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onAirplaneModeChanged(int newValue) {
        Log.i(TAG, "Airplane mode changed. new airplane mode: " + newValue);
        if (this.mAirplaneMode != -1 && this.mAirplaneMode == newValue) {
            Log.d(TAG, "The new airplane mode(" + newValue + ") is same as the old.");
            return;
        }
        this.mAirplaneMode = newValue;
        Utilities.CmMsgAirplaneMode msgAirplaneMode = new Utilities.CmMsgAirplaneMode();
        msgAirplaneMode.setChannel(this.mCmChannel);
        msgAirplaneMode.addAttr(new Utilities.CmAttrAirplaneMode(Integer.valueOf(this.mAirplaneMode)));
        this.mHandler.sendMessage(this.mHandler.obtainMessage(1, msgAirplaneMode));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleWifiStateChangeBroadCast(Intent intent) {
        int newState = intent.getIntExtra("wifi_state", 1);
        if (newState == 1) {
            Log.d(TAG, "WiFi switch is disabled.");
            onWifiEnabledStateChanged(newState);
            this.mHandler.removeMessages(2);
            this.mIsWifiIPAvailable = false;
            this.mIsPendingNotifyWifiState = false;
            return;
        }
        if (newState == 3) {
            Log.d(TAG, "WiFi switch is enabled, wifi state is " + getCurWifiState());
            setWifiEnabledStatus();
            if (getWifiStatus() == 1 && getCurWifiState() == 1) {
                setWifiStatus(-1);
                if (!isWifiIPAvailable() && !this.mIsWifiIPAvailable) {
                    Message timeoutMsg = this.mHandler.obtainMessage(2, null);
                    this.mHandler.sendMessageDelayed(timeoutMsg, 5000L);
                    this.mIsPendingNotifyWifiState = true;
                    Log.d(TAG, "Wifi is connected, but wifi IP is not available.");
                    return;
                }
                Log.d(TAG, "Wifi is connected, wifi IP is available.");
                onWifiStatusChanged(getCurWifiState());
                return;
            }
            return;
        }
        if (newState == 0) {
            Log.d(TAG, "WiFi switch is disabling.");
            if (getWifiStatus() == 1) {
                onWifiEnabledStateChanged(1);
                this.mHandler.removeMessages(2);
                this.mIsWifiIPAvailable = false;
                this.mIsPendingNotifyWifiState = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPowerOff() {
        Log.i(TAG, "Power off, notify the event.");
        Utilities.CmMsgPowerOff msgPowerOff = new Utilities.CmMsgPowerOff();
        msgPowerOff.setChannel(this.mCmChannel);
        this.mHandler.sendMessage(this.mHandler.obtainMessage(1, msgPowerOff));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onScreenStateChanged(int newValue) {
        Utilities.CmMsgScreenState msgScreenState = new Utilities.CmMsgScreenState();
        msgScreenState.setChannel(this.mCmChannel);
        msgScreenState.addAttr(new Utilities.CmAttrScreenState(Integer.valueOf(newValue)));
        this.mHandler.sendMessage(this.mHandler.obtainMessage(1, msgScreenState));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCarrierConfigChanged() {
        maybeWFCEnabledChanged();
        maybeWFCPreferModeChanged();
        maybeVoLTEEnabledChanged();
    }

    private int convertWifiState(int wifiEnabledState) {
        switch (wifiEnabledState) {
            case 0:
                return 3;
            case 1:
                return 0;
            case 2:
                return 2;
            case 3:
                return 1;
            default:
                return -1;
        }
    }

    private int getWifiStandard() {
        WifiInfo wifiInfo = this.mWifiMgr.getConnectionInfo();
        if (wifiInfo == null) {
            return 1;
        }
        int wifiStandard = wifiInfo.getWifiStandard();
        switch (wifiStandard) {
            case 1:
                int frequency = wifiInfo.getFrequency();
                if (!is5GHz(frequency)) {
                    return 1;
                }
                return 2;
            case 2:
            case 3:
            default:
                return 1;
            case 4:
                return 5;
            case 5:
                return 6;
        }
    }

    private String getWifiSSID() {
        WifiInfo wifiInfo = this.mWifiMgr.getConnectionInfo();
        if (wifiInfo == null) {
            return "<unknown ssid>";
        }
        return wifiInfo.getSSID();
    }

    private boolean is5GHz(int freqMhz) {
        return freqMhz >= 5160 && freqMhz <= 5885;
    }

    private boolean isWifiEnabled(int wifiEnabledState) {
        return wifiEnabledState == 3;
    }

    int getPrimaryCardId() {
        int subId = SubscriptionManager.getDefaultDataSubscriptionId();
        if (subId < 0) {
            Log.w(TAG, "Failed to get the primary card as there isn't valid sub id.");
            return -1;
        }
        int slotId = SubscriptionManager.getSlotIndex(subId);
        int simState = TelephonyManager.getSimStateForSlotIndex(slotId);
        if (simState != 5 && simState != 10) {
            Log.w(TAG, "Failed to get the primary card as current sub[" + subId + "] isn't ready. state: " + simState);
            return -1;
        }
        return SubscriptionManager.getPhoneId(subId);
    }

    int getWFCEnabled(int i) {
        if (i == -1) {
            return 0;
        }
        return ImsManager.getInstance(this, i).isWfcEnabledByUser() ? 1 : 0;
    }

    int getWFCPrefMode(int phoneId, boolean isRoaming) {
        if (phoneId == -1) {
            return 1;
        }
        int mode = ImsManager.getInstance(this, phoneId).getWfcMode(isRoaming);
        switch (mode) {
            case 0:
                return 0;
            case 1:
                return 1;
            case 2:
                return 2;
            case 3:
                return 3;
            default:
                Log.e(TAG, "Failed to get the primary card(" + phoneId + ") WFC mode. mode: " + mode);
                return 1;
        }
    }

    int getVoLTEEnabled(int phoneId) {
        if (phoneId == -1) {
            return 0;
        }
        boolean enabled = ImsManager.getInstance(this, phoneId).isEnhanced4gLteModeSettingEnabledByUser() && ImsConfigImpl.isVolteEnabledBySystemProperties();
        return enabled ? 1 : 0;
    }

    int getAirplaneMode() {
        return Utils.isAirplaneModeOff(this) ? 0 : 1;
    }

    int getCurWifiState() {
        NetworkInfo info;
        ConnectivityManager connMgr = (ConnectivityManager) getSystemService("connectivity");
        Network[] networks = connMgr.getAllNetworks();
        if (networks == null || networks.length < 1) {
            return 0;
        }
        for (Network net : networks) {
            if (net != null && (info = connMgr.getNetworkInfo(net)) != null && info.getType() == 1) {
                return getWifiState(info.getState());
            }
        }
        Log.w(TAG, "There isn't any network. Handle as wifi disconnect.");
        return 0;
    }

    int getWifiState(NetworkInfo.State networkState) {
        if (networkState == NetworkInfo.State.CONNECTED) {
            return 1;
        }
        return (networkState != NetworkInfo.State.DISCONNECTED && networkState == NetworkInfo.State.CONNECTING) ? 2 : 0;
    }

    void notifyAllSimStates() {
        int i = 0;
        while (i < this.mPhoneCount) {
            SimCardAttr attr = this.mSimAttrs.get(Integer.valueOf(i));
            this.mPrimaryCardId = getPrimaryCardId();
            attr.mIsPrimaryCard.updateValue(Integer.valueOf(i == this.mPrimaryCardId ? 1 : 0));
            if (simStateIsReady(i)) {
                attr.mSimReady.updateValue(1);
            } else {
                attr.mSimReady.updateValue(0);
            }
            attr.mWFCEnabled.updateValue(Integer.valueOf(getWFCEnabled(i)));
            attr.mWFCPrefMode.updateValue(Integer.valueOf(getWFCPrefMode(i, false)));
            attr.mWFCPrefModeRoaming.updateValue(Integer.valueOf(getWFCPrefMode(i, true)));
            attr.mVoLTEEnabled.updateValue(Integer.valueOf(getVoLTEEnabled(i)));
            attr.notifyAllState();
            i++;
        }
    }

    boolean simStateIsReady(int phoneId) {
        int simState = TelephonyManager.getSimStateForSlotIndex(phoneId);
        if (simState == 10) {
            return true;
        }
        return false;
    }

    void notifySimStates(int phoneId) {
        boolean changed;
        if (phoneId == -1) {
            Log.d(TAG, "The phone id is invalid, needn't notify the phone state.");
            return;
        }
        SimCardAttr attr = this.mSimAttrs.get(Integer.valueOf(phoneId));
        this.mPrimaryCardId = getPrimaryCardId();
        boolean z = true;
        if (simStateIsReady(phoneId)) {
            changed = attr.mSimReady.updateValue(1) || 0 != 0;
        } else {
            changed = attr.mSimReady.updateValue(0) || 0 != 0;
        }
        boolean changed2 = attr.mIsPrimaryCard.updateValue(Integer.valueOf(phoneId == this.mPrimaryCardId ? 1 : 0)) || changed;
        boolean changed3 = attr.mWFCEnabled.updateValue(Integer.valueOf(getWFCEnabled(phoneId))) || changed2;
        boolean changed4 = attr.mWFCPrefMode.updateValue(Integer.valueOf(getWFCPrefMode(phoneId, false))) || changed3;
        boolean changed5 = attr.mWFCPrefModeRoaming.updateValue(Integer.valueOf(getWFCPrefMode(phoneId, true))) || changed4;
        if (!attr.mVoLTEEnabled.updateValue(Integer.valueOf(getVoLTEEnabled(phoneId))) && !changed5) {
            z = false;
        }
        boolean changed6 = z;
        if (changed6) {
            attr.notifyAllState();
        }
    }

    class PhoneStateChangedReceiver extends BroadcastReceiver {
        PhoneStateChangedReceiver() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:36:0x0091  */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            byte b;
            if (intent == null || intent.getAction() == null) {
                Log.d(PhoneStateMonitor.TAG, "The received intent or action is null ");
                return;
            }
            Log.i(PhoneStateMonitor.TAG, "Receive the intent: " + intent.getAction());
            String action = intent.getAction();
            switch (action.hashCode()) {
                case -2128145023:
                    if (!action.equals("android.intent.action.SCREEN_OFF")) {
                        b = -1;
                    } else {
                        b = 6;
                    }
                    break;
                case -1875733435:
                    if (!action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                        b = -1;
                    } else {
                        b = 5;
                    }
                    break;
                case -1454123155:
                    if (!action.equals("android.intent.action.SCREEN_ON")) {
                        b = -1;
                    } else {
                        b = 7;
                    }
                    break;
                case -1172645946:
                    if (!action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                        b = -1;
                    } else {
                        b = 4;
                    }
                    break;
                case -1138588223:
                    if (!action.equals("android.telephony.action.CARRIER_CONFIG_CHANGED")) {
                        b = -1;
                    } else {
                        b = 8;
                    }
                    break;
                case -1076576821:
                    if (!action.equals("android.intent.action.AIRPLANE_MODE")) {
                        b = -1;
                    } else {
                        b = 2;
                    }
                    break;
                case -229777127:
                    if (!action.equals("android.intent.action.SIM_STATE_CHANGED")) {
                        b = -1;
                    } else {
                        b = 0;
                    }
                    break;
                case -25388475:
                    if (!action.equals("android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED")) {
                        b = -1;
                    } else {
                        b = 1;
                    }
                    break;
                case 1947666138:
                    if (!action.equals("android.intent.action.ACTION_SHUTDOWN")) {
                        b = -1;
                    } else {
                        b = 3;
                    }
                    break;
                default:
                    b = -1;
                    break;
            }
            switch (b) {
                case 0:
                case 1:
                    int phoneId = intent.getIntExtra("phone", 0);
                    PhoneStateMonitor.this.notifySimStates(phoneId);
                    Log.d(PhoneStateMonitor.TAG, "notifySimStates phoneId : " + phoneId);
                    break;
                case 2:
                    PhoneStateMonitor.this.onAirplaneModeChanged(PhoneStateMonitor.this.getAirplaneMode());
                    break;
                case 3:
                    PhoneStateMonitor.this.onPowerOff();
                    break;
                case 4:
                    PhoneStateMonitor.this.handleWifiConnectivityChangeBroadCast(intent);
                    break;
                case 5:
                    Log.d(PhoneStateMonitor.TAG, "WIFI_STATE_CHANGED_ACTION");
                    PhoneStateMonitor.this.handleWifiStateChangeBroadCast(intent);
                    break;
                case 6:
                    Log.d(PhoneStateMonitor.TAG, "Screen is off.");
                    PhoneStateMonitor.this.onScreenStateChanged(0);
                    break;
                case 7:
                    Log.d(PhoneStateMonitor.TAG, "Screen is on.");
                    PhoneStateMonitor.this.onScreenStateChanged(1);
                    break;
                case 8:
                    PhoneStateMonitor.this.onCarrierConfigChanged();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleWifiConnectivityChangeBroadCast(Intent intent) {
        int networkType = intent.getIntExtra("networkType", 0);
        if (networkType != 1) {
            Log.d(TAG, "Connectivity changed, but not wifi.");
            return;
        }
        Log.d(TAG, "WIFI connectivity changed.");
        NetworkInfo netInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo");
        if (netInfo == null) {
            Log.d(TAG, "Connectivity changed, but network info is null.");
            return;
        }
        NetworkInfo.State state = netInfo.getState();
        if (NetworkInfo.State.CONNECTING.equals(state)) {
            onWifiStatusChanged(2);
            return;
        }
        if (NetworkInfo.State.CONNECTED.equals(state)) {
            if (isWifiIPAvailable() || this.mIsWifiIPAvailable) {
                Log.d(TAG, "Wifi is connected, wifi IP is available.");
                onWifiStatusChanged(1);
                return;
            } else {
                Log.d(TAG, "Wifi is connected, wifi IP is not available.");
                Message timeoutMsg = this.mHandler.obtainMessage(2, null);
                this.mHandler.sendMessageDelayed(timeoutMsg, 5000L);
                this.mIsPendingNotifyWifiState = true;
                return;
            }
        }
        if (NetworkInfo.State.DISCONNECTED.equals(state)) {
            if (!isWifiNetworkConnectedActually() || getCurrentActiveNetwork() != 1) {
                Log.d(TAG, "Wifi state is disconnected or active network is not wifi.");
                onWifiStatusChanged(0);
                this.mHandler.removeMessages(2);
                this.mIsWifiIPAvailable = false;
                this.mIsPendingNotifyWifiState = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized boolean isWifiIPAvailable() throws RemoteException {
        boolean wifiIPAvailable;
        IImsServiceEx imsServiceEx = ImsManagerEx.getIImsServiceEx();
        wifiIPAvailable = false;
        if (imsServiceEx != null) {
            try {
                wifiIPAvailable = imsServiceEx.isWifiIPAvailable();
            } catch (RemoteException e) {
                Log.e(TAG, "Ger wifi IP available with exception: " + e);
            }
        }
        return wifiIPAvailable;
    }

    private synchronized void tryRegisterWifiIPStateListener() {
        IImsServiceEx imsServiceEx = ImsManagerEx.getIImsServiceEx();
        if (imsServiceEx != null) {
            try {
                if (!this.mIsWifiIPStateRegistered) {
                    this.mIsWifiIPStateRegistered = true;
                    imsServiceEx.registerWifiIPStateListener(this.mWifiIPStateListenerBinder);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Regiseter wifi IP state with exception: " + e);
            }
        }
    }

    private synchronized void tryUnregisterWifiIPStateListener() {
        IImsServiceEx imsServiceEx = ImsManagerEx.getIImsServiceEx();
        if (imsServiceEx != null) {
            try {
                if (this.mIsWifiIPStateRegistered) {
                    this.mIsWifiIPStateRegistered = false;
                    imsServiceEx.unregisterWifiIPStateListener(this.mWifiIPStateListenerBinder);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "finalize: " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleWifiNetworkValidation(Network network, NetworkCapabilities netCap) {
        try {
            if (netCap == null) {
                Log.d(TAG, "Network capability is null");
                return;
            }
            if (this.mConnMgr == null) {
                Log.d(TAG, "Connectivity manager is null");
                return;
            }
            Network activeNetwork = this.mConnMgr.getActiveNetwork();
            if (activeNetwork == null) {
                Log.d(TAG, "Active network is null");
                return;
            }
            NetworkCapabilities networkCapabilities = this.mConnMgr.getNetworkCapabilities(activeNetwork);
            if (networkCapabilities == null) {
                Log.d(TAG, "Active network capability is null");
                return;
            }
            if (networkCapabilities.hasTransport(0) && !netCap.hasCapability(16)) {
                Log.d(TAG, "Wifi network " + network + " validated fail, active network is cellular.");
                this.mLinkProperties = null;
                this.mHandler.removeMessages(2);
                this.mIsWifiIPAvailable = false;
                this.mIsPendingNotifyWifiState = false;
                onWifiStatusChanged(0);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    class SubStateObserver extends ContentObserver {
        public SubStateObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            Log.i(PhoneStateMonitor.TAG, "Content changed, check states.");
            PhoneStateMonitor.this.maybeWFCEnabledChanged();
            PhoneStateMonitor.this.maybeWFCPreferModeChanged();
            PhoneStateMonitor.this.maybeVoLTEEnabledChanged();
        }
    }

    class WifiStateObserver extends ConnectivityManager.NetworkCallback {
        WifiStateObserver() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            Log.d(PhoneStateMonitor.TAG, "Available network: " + network + ", handle as wifi connect.");
            if (PhoneStateMonitor.this.isWifiIPAvailable() || PhoneStateMonitor.this.mIsWifiIPAvailable) {
                Log.d(PhoneStateMonitor.TAG, "Available network , wifi IP is available.");
                PhoneStateMonitor.this.onWifiStatusChanged(1);
            } else {
                Log.d(PhoneStateMonitor.TAG, "Available network , wifi IP is not available.");
                Message timeoutMsg = PhoneStateMonitor.this.mHandler.obtainMessage(2, null);
                PhoneStateMonitor.this.mHandler.sendMessageDelayed(timeoutMsg, 5000L);
                PhoneStateMonitor.this.mIsPendingNotifyWifiState = true;
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            Log.d(PhoneStateMonitor.TAG, "Lost network: " + network + ", handle as wifi disconnect.");
            if (!PhoneStateMonitor.this.isWifiNetworkConnectedActually()) {
                PhoneStateMonitor.this.mLinkProperties = null;
                PhoneStateMonitor.this.mHandler.removeMessages(2);
                PhoneStateMonitor.this.mIsWifiIPAvailable = false;
                PhoneStateMonitor.this.mIsPendingNotifyWifiState = false;
                PhoneStateMonitor.this.onWifiStatusChanged(0);
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties newLp) {
            Log.d(PhoneStateMonitor.TAG, "onLinkPropertiesChanged network: " + network);
            PhoneStateMonitor.this.handleLinkPropertiesChanged(newLp);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities netCap) {
            Log.d(PhoneStateMonitor.TAG, "onCapabilitiesChanged network: " + network);
            PhoneStateMonitor.this.handleWifiNetworkValidation(network, netCap);
        }
    }

    private int getCurrentActiveNetwork() {
        if (this.mConnMgr == null) {
            Log.d(TAG, "ConnectivityManager is null");
            return -1;
        }
        Network currentActiveNetwork = this.mConnMgr.getActiveNetwork();
        NetworkInfo networkInfo = this.mConnMgr.getNetworkInfo(currentActiveNetwork);
        if (networkInfo == null) {
            Log.d(TAG, "networkInfo is null");
            return -1;
        }
        return networkInfo.getType();
    }

    private class SimCardAttr {
        public final SrmiServiceProxy.SrmiChannel mCmSimChannel;
        public Utilities.CmAttrPrimaryPhone mIsPrimaryCard;
        public final int mPhoneId;
        public Utilities.CmAttrSimReady mSimReady;
        public Utilities.CmAttrVoLTEEnabled mVoLTEEnabled;
        public Utilities.CmAttrWFCEnabled mWFCEnabled;
        public Utilities.CmAttrWFCPrefMode mWFCPrefMode;
        public Utilities.CmAttrWFCPrefModeRoaming mWFCPrefModeRoaming;

        public SimCardAttr(Context context, int phoneId) {
            this.mPhoneId = phoneId;
            if (this.mPhoneId == 0) {
                this.mCmSimChannel = SrmiServiceProxy.getSrmiChannel(context, Constants.SRMI_NAME_CM_SIM1, 0);
            } else if (this.mPhoneId == 1) {
                this.mCmSimChannel = SrmiServiceProxy.getSrmiChannel(context, Constants.SRMI_NAME_CM_SIM2, 0);
            } else {
                Log.e(PhoneStateMonitor.TAG, "Do not support TSTS now!!!");
                this.mCmSimChannel = null;
            }
            this.mSimReady = new Utilities.CmAttrSimReady(0);
            this.mIsPrimaryCard = new Utilities.CmAttrPrimaryPhone(0);
            this.mWFCEnabled = new Utilities.CmAttrWFCEnabled(0);
            this.mWFCPrefMode = new Utilities.CmAttrWFCPrefMode(1);
            this.mWFCPrefModeRoaming = new Utilities.CmAttrWFCPrefModeRoaming(2);
            this.mVoLTEEnabled = new Utilities.CmAttrVoLTEEnabled(1);
        }

        public void notifyAllState() {
            Utilities.CmMsgCardInfo msgCardInfo = new Utilities.CmMsgCardInfo();
            msgCardInfo.setChannel(this.mCmSimChannel);
            msgCardInfo.addAttr(this.mSimReady);
            msgCardInfo.addAttr(this.mIsPrimaryCard);
            msgCardInfo.addAttr(this.mWFCEnabled);
            msgCardInfo.addAttr(this.mWFCPrefMode);
            msgCardInfo.addAttr(this.mWFCPrefModeRoaming);
            msgCardInfo.addAttr(this.mVoLTEEnabled);
            notifyState(msgCardInfo);
        }

        public void notifyWFCEnabledState() {
            Utilities.CmMsgWFCEnabled msgWFCEnabled = new Utilities.CmMsgWFCEnabled();
            msgWFCEnabled.setChannel(this.mCmSimChannel);
            msgWFCEnabled.addAttr(this.mWFCEnabled);
            notifyState(msgWFCEnabled);
        }

        public void notifyWFCPrefModeState() {
            Utilities.CmMsgWFCPreferMode msgWFCPrefMode = new Utilities.CmMsgWFCPreferMode();
            msgWFCPrefMode.setChannel(this.mCmSimChannel);
            msgWFCPrefMode.addAttr(this.mWFCPrefMode);
            msgWFCPrefMode.addAttr(this.mWFCPrefModeRoaming);
            notifyState(msgWFCPrefMode);
        }

        public void notifyVoLTEEnabledState() {
            Utilities.CmMsgVoLTEEnabled msgVoLTEEnabled = new Utilities.CmMsgVoLTEEnabled();
            msgVoLTEEnabled.setChannel(this.mCmSimChannel);
            msgVoLTEEnabled.addAttr(this.mVoLTEEnabled);
            notifyState(msgVoLTEEnabled);
        }

        private void notifyState(SrmiServiceProxy.SrmiMsg msg) {
            if (this.mCmSimChannel == null) {
                Log.w(PhoneStateMonitor.TAG, "Failed to notify sim relate state as channel is null. Msg: " + msg.toString());
            } else if (!PhoneStateMonitor.this.mSupportDualVoWifi && this.mPhoneId != PhoneStateMonitor.this.mPrimaryCardId) {
                Log.w(PhoneStateMonitor.TAG, "Do not support dual vowifi, needn't notify the phone[" + this.mPhoneId + "] state.");
            } else {
                PhoneStateMonitor.this.mHandler.sendMessage(PhoneStateMonitor.this.mHandler.obtainMessage(1, msg));
            }
        }

        public String toString() {
            return "SimCardAttr[PhoneId:" + this.mPhoneId + ", SimReady:" + this.mSimReady.getValue() + ", IsPrimaryCard:" + this.mIsPrimaryCard.getValue() + ", WFCEnabled:" + this.mWFCEnabled.getValue() + ", WFCPreferredMode:" + this.mWFCPrefMode.getValue() + ", WFCPreferredModeRoaming:" + this.mWFCPrefModeRoaming.getValue() + ", VoLTEEnabled:" + this.mVoLTEEnabled + "]";
        }
    }

    private class CmMsgReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        public CmMsgReceiver() {
            super(Constants.CmMsgId.NOTIFY_WIFI_STATUS_REQ, Constants.CmMsgId.NOTIFY_RECONNECT_WIFI_REQ);
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            Log.i(PhoneStateMonitor.TAG, "CmMsgReceiver recieve the message: " + msgId);
            switch (msgId) {
                case Constants.CmMsgId.NOTIFY_WIFI_STATUS_REQ /* 131 */:
                    PhoneStateMonitor.this.mHandler.sendMessage(PhoneStateMonitor.this.mHandler.obtainMessage(3));
                    Log.d(PhoneStateMonitor.TAG, "Wifi status request.");
                    break;
                case Constants.CmMsgId.NOTIFY_RECONNECT_WIFI_REQ /* 132 */:
                    PhoneStateMonitor.this.mHandler.sendMessage(PhoneStateMonitor.this.mHandler.obtainMessage(4));
                    Log.d(PhoneStateMonitor.TAG, "Re-connect wifi request.");
                    break;
            }
        }
    }
}
