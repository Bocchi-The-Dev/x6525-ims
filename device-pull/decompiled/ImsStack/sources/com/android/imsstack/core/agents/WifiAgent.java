package com.android.imsstack.core.agents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiInfo;
import android.os.Handler;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.dcmif.EIpVersion;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.io.FileDescriptor;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class WifiAgent implements WifiInterface {
    private WifiBroadcastReceiver mBroadcastReceiver;
    private Handler mHandler;
    private boolean mIsWifiConnected;
    private boolean mIsWifiEnabled;
    private boolean mIsWifiServiceRequested;
    private LinkProperties mLinkProperties;
    private final Set mListeners = new CopyOnWriteArraySet();
    private Network mNetwork;
    private ConnectivityManager.NetworkCallback mNetworkCallback;
    private WifiInfo mWifiInfo;

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mHandler = new Handler(AppContext.getInstance().getMainLooper());
        WifiBroadcastReceiver wifiBroadcastReceiver = new WifiBroadcastReceiver();
        this.mBroadcastReceiver = wifiBroadcastReceiver;
        wifiBroadcastReceiver.register();
        registerNetworkCallback();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        unregisterNetworkCallback();
        WifiBroadcastReceiver wifiBroadcastReceiver = this.mBroadcastReceiver;
        if (wifiBroadcastReceiver != null) {
            wifiBroadcastReceiver.unregister();
            this.mBroadcastReceiver = null;
        }
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.mHandler = null;
        }
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public boolean isWifiEnabled() {
        return this.mIsWifiEnabled;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public boolean isWifiConnected() {
        return this.mIsWifiConnected;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public Network getNetwork() {
        return this.mNetwork;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public int getIfaceId() {
        Network network = this.mNetwork;
        if (network == null) {
            logw(this, "Network is not available.");
            return -1;
        }
        return network.getNetId();
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String getIfaceName() {
        LinkProperties linkProperties = this.mLinkProperties;
        if (linkProperties != null) {
            return linkProperties.getInterfaceName();
        }
        return null;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public int getMtu() {
        LinkProperties linkProperties = this.mLinkProperties;
        if (linkProperties != null) {
            return linkProperties.getMtu();
        }
        return 0;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String getLocalAddress(int i) {
        String hostAddress;
        String hostAddress2;
        LinkProperties linkProperties = this.mLinkProperties;
        List<InetAddress> addresses = linkProperties != null ? linkProperties.getAddresses() : null;
        if (addresses != null) {
            hostAddress = null;
            hostAddress2 = null;
            for (InetAddress inetAddress : addresses) {
                if (inetAddress != null && !inetAddress.isAnyLocalAddress() && !inetAddress.isLinkLocalAddress() && !inetAddress.isLoopbackAddress()) {
                    if (inetAddress instanceof Inet6Address) {
                        if (hostAddress2 == null) {
                            hostAddress2 = inetAddress.getHostAddress();
                        }
                    } else if ((inetAddress instanceof Inet4Address) && hostAddress == null) {
                        hostAddress = inetAddress.getHostAddress();
                    }
                }
            }
        } else {
            hostAddress = null;
            hostAddress2 = null;
        }
        logd(this, "ipVersion=" + i + ", ipv4=" + hostAddress + ", ipv6=" + hostAddress2);
        if (i != EIpVersion.IPV6.getInt()) {
            if (i != EIpVersion.IPV4.getInt()) {
                if (i != EIpVersion.IPV6V4.getInt()) {
                    if (i != EIpVersion.IPV4V6.getInt()) {
                        return null;
                    }
                    if (hostAddress != null) {
                        return hostAddress;
                    }
                } else if (hostAddress2 != null) {
                    return hostAddress2;
                }
            }
            return hostAddress;
        }
        return hostAddress2;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String[] getHostByName(int i, String str) {
        InetAddress[] allByName;
        Network network = this.mNetwork;
        if (network == null) {
            logw(this, "Network is not available.");
            return null;
        }
        try {
            allByName = network.getAllByName(str);
        } catch (UnknownHostException e) {
            loge(this, "UnknownHostException:" + e.toString());
            allByName = null;
        }
        if (allByName == null || allByName.length == 0) {
            logw(this, "InetAddress[] is null or zero-length.");
            return null;
        }
        ArrayList arrayList = new ArrayList();
        int i2 = 0;
        if (i == EIpVersion.IPV4.getInt()) {
            while (i2 < allByName.length) {
                InetAddress inetAddress = allByName[i2];
                if (inetAddress instanceof Inet4Address) {
                    arrayList.add(inetAddress.getHostAddress());
                }
                i2++;
            }
        } else {
            while (i2 < allByName.length) {
                InetAddress inetAddress2 = allByName[i2];
                if (inetAddress2 instanceof Inet6Address) {
                    arrayList.add(inetAddress2.getHostAddress());
                }
                i2++;
            }
        }
        logi(this, "getHostByName - ipVersion=" + i + ", size=" + arrayList.size());
        if (arrayList.isEmpty()) {
            return null;
        }
        return (String[]) arrayList.toArray(new String[arrayList.size()]);
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String getBssId() {
        WifiInfo wifiInfo = this.mWifiInfo;
        if (wifiInfo != null) {
            return wifiInfo.getBSSID();
        }
        return null;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String getSsId() {
        WifiInfo wifiInfo = this.mWifiInfo;
        String ssid = wifiInfo != null ? wifiInfo.getSSID() : null;
        return (ssid != null && ssid.startsWith("\"") && ssid.endsWith("\"")) ? ssid.substring(1, ssid.length() - 1) : ssid;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public String getMacAddress() {
        WifiInfo wifiInfo = this.mWifiInfo;
        String macAddress = wifiInfo != null ? wifiInfo.getMacAddress() : null;
        if (macAddress == null || "02:00:00:00:00:00".equals(macAddress)) {
            return null;
        }
        return macAddress;
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public void addListener(WifiInterface.Listener listener) {
        this.mListeners.add(listener);
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public void removeListener(WifiInterface.Listener listener) {
        this.mListeners.remove(listener);
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public boolean bindSocket(FileDescriptor fileDescriptor) {
        logd(this, "bindSocket - network=" + this.mNetwork);
        Network network = this.mNetwork;
        if (network == null || fileDescriptor == null) {
            return false;
        }
        try {
            network.bindSocket(fileDescriptor);
            return true;
        } catch (IOException e) {
            loge(this, "bindSocket - " + e.toString());
            return false;
        }
    }

    @Override // com.android.imsstack.core.agents.WifiInterface
    public void requestWifiService(final boolean z) {
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.WifiAgent$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$requestWifiService$0(z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$requestWifiService$0(boolean z) {
        setWifiServiceRequested(z);
        if (isWifiServiceRequested()) {
            SystemInterface.getInstance().notifyWifiStateChanged(isWifiEnabled() ? 1 : 0);
            SystemInterface.getInstance().notifyWifiConnectionStateChanged(isWifiConnected() ? 1 : 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setWifiEnabled(boolean z) {
        if (this.mIsWifiEnabled != z) {
            logd(this, "setWifiEnabled: " + this.mIsWifiEnabled + " >> " + z);
            this.mIsWifiEnabled = z;
            if (isWifiServiceRequested()) {
                SystemInterface.getInstance().notifyWifiStateChanged(this.mIsWifiEnabled ? 1 : 0);
            }
            notifyWifiStateChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setWifiConnected(boolean z) {
        if (this.mIsWifiConnected != z) {
            logd(this, "setWifiConnected: " + this.mIsWifiConnected + " >> " + z);
            this.mIsWifiConnected = z;
            if (isWifiServiceRequested()) {
                SystemInterface.getInstance().notifyWifiConnectionStateChanged(this.mIsWifiConnected ? 1 : 0);
            }
            notifyWifiConnectionStateChanged();
        }
    }

    private boolean isWifiServiceRequested() {
        return this.mIsWifiServiceRequested;
    }

    private void setWifiServiceRequested(boolean z) {
        logd(this, "setWifiServiceRequested: " + z);
        this.mIsWifiServiceRequested = z;
    }

    private void notifyWifiStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((WifiInterface.Listener) it.next()).onWifiStateChanged();
        }
    }

    private void notifyWifiConnectionStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((WifiInterface.Listener) it.next()).onWifiConnectionStateChanged();
        }
    }

    private void registerNetworkCallback() {
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        int i = 1;
        if (this.mNetworkCallback == null) {
            this.mNetworkCallback = new ConnectivityManager.NetworkCallback(i) { // from class: com.android.imsstack.core.agents.WifiAgent.1
                @Override // android.net.ConnectivityManager.NetworkCallback
                public void onLost(Network network) {
                    WifiAgent.logi(this, "onLost - network=" + network);
                    WifiAgent.this.setWifiConnected(false);
                    WifiAgent.this.mNetwork = null;
                    WifiAgent.this.mLinkProperties = null;
                    WifiAgent.this.mWifiInfo = null;
                }

                @Override // android.net.ConnectivityManager.NetworkCallback
                public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
                    WifiAgent.logi(this, "onLinkPropertiesChanged - network=" + network);
                    WifiAgent.this.mNetwork = network;
                    WifiAgent.this.mLinkProperties = linkProperties;
                    WifiAgent.this.setWifiConnected(true);
                }

                @Override // android.net.ConnectivityManager.NetworkCallback
                public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                    WifiAgent.logd(this, "onCapabilitiesChanged - network=" + network);
                    WifiAgent.this.mWifiInfo = (WifiInfo) networkCapabilities.getTransportInfo();
                }
            };
        }
        connectivityManagerProxy.registerNetworkCallback(new NetworkRequest.Builder().addTransportType(1).addCapability(12).build(), this.mNetworkCallback, this.mHandler);
    }

    private void unregisterNetworkCallback() {
        if (this.mNetworkCallback != null) {
            getConnectivityManagerProxy().unregisterNetworkCallback(this.mNetworkCallback);
            this.mNetworkCallback = null;
        }
        setWifiConnected(false);
        this.mNetwork = null;
        this.mLinkProperties = null;
        this.mWifiInfo = null;
    }

    private static SystemServiceProxy.ConnectivityManagerProxy getConnectivityManagerProxy() {
        return (SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logd(Object obj, String str) {
        ImsLog.d(obj, "Wifi: " + str);
    }

    private static void loge(Object obj, String str) {
        ImsLog.e(obj, "Wifi: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(Object obj, String str) {
        ImsLog.i(obj, "Wifi: " + str);
    }

    private static void logw(Object obj, String str) {
        ImsLog.w(obj, "Wifi: " + str);
    }

    class WifiBroadcastReceiver extends BroadcastReceiver {
        private WifiBroadcastReceiver() {
        }

        public void register() {
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, new IntentFilter("android.net.wifi.WIFI_STATE_CHANGED"), WifiAgent.this.mHandler);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            try {
                String action = intent.getAction();
                WifiAgent.logi(this, ImsLog.lastSubString(action, "."));
                if ("android.net.wifi.WIFI_STATE_CHANGED".equals(action)) {
                    int intExtra = intent.getIntExtra("wifi_state", 4);
                    WifiAgent wifiAgent = WifiAgent.this;
                    if (intExtra == 3) {
                        wifiAgent.setWifiEnabled(true);
                    } else {
                        wifiAgent.setWifiEnabled(false);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
