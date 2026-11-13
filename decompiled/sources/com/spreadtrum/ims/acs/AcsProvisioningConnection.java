package com.spreadtrum.ims.acs;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import java.io.IOException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsProvisioningConnection {
    private static final String LOG_TAG = "AcsProvisioningConnection";
    private ConnectivityManager mConnectionManager;
    private final Context mContext;
    private BroadcastReceiver mNetworkStateListener;
    private AcsProvisioningManager mProvisioningManager;
    private BroadcastReceiver mWifiDisablingListener;

    public AcsProvisioningConnection(AcsProvisioningManager provisioningManager, Context context) {
        this.mProvisioningManager = provisioningManager;
        this.mContext = context;
        this.mConnectionManager = (ConnectivityManager) context.getSystemService("connectivity");
    }

    public ConnectivityManager getConnectionMngr() {
        return this.mConnectionManager;
    }

    public void registerNetworkStateListener() {
        if (this.mNetworkStateListener != null) {
            log("Network state listener already registered");
            return;
        }
        log("Registering network state listener");
        this.mNetworkStateListener = new BroadcastReceiver() { // from class: com.spreadtrum.ims.acs.AcsProvisioningConnection.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, final Intent intent) {
                AcsProvisioningConnection.this.mProvisioningManager.scheduleProvisioningOperation(new Runnable() { // from class: com.spreadtrum.ims.acs.AcsProvisioningConnection.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String action = intent.getAction();
                        try {
                            AcsProvisioningConnection.this.log("Network state listener - Received broadcast: " + action);
                            AcsProvisioningConnection.this.mProvisioningManager.connectionEvent(action);
                        } catch (IOException e) {
                            AcsProvisioningConnection.this.log("Unable to handle connection event for intent action: " + action + ", Message=" + e.getMessage());
                            if (AcsProvisioningConnection.this.mProvisioningManager.isFirstProvisioningAfterBoot()) {
                                AcsProvisioningConnection.this.log("Initial provisioning failed!");
                                AcsProvisioningConnection.this.mProvisioningManager.provisioningFails();
                                AcsProvisioningConnection.this.mProvisioningManager.retry();
                            }
                        } catch (RuntimeException e2) {
                            AcsProvisioningConnection.this.log("Unable to handle connection event for intent action: " + action + e2);
                        }
                    }
                });
            }
        };
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        this.mContext.registerReceiver(this.mNetworkStateListener, intentFilter);
    }

    protected void unregisterNetworkStateListener() {
        if (this.mNetworkStateListener != null) {
            log("Unregistering network state listener");
            this.mContext.unregisterReceiver(this.mNetworkStateListener);
            this.mNetworkStateListener = null;
        }
    }

    public void registerWifiDisablingListener() {
        if (this.mWifiDisablingListener != null) {
            log("WIFI disabling listener already registered");
            return;
        }
        log("Registering WIFI disabling listener");
        this.mWifiDisablingListener = new BroadcastReceiver() { // from class: com.spreadtrum.ims.acs.AcsProvisioningConnection.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, final Intent intent) {
                AcsProvisioningConnection.this.mProvisioningManager.scheduleProvisioningOperation(new Runnable() { // from class: com.spreadtrum.ims.acs.AcsProvisioningConnection.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            AcsProvisioningConnection.this.log("Wifi disabling listener - Received broadcast: " + intent.toString());
                            if (intent.getIntExtra("wifi_state", 4) == 1) {
                                AcsProvisioningConnection.this.mProvisioningManager.resetCounters();
                                AcsProvisioningConnection.this.registerNetworkStateListener();
                                AcsProvisioningConnection.this.unregisterWifiDisablingListener();
                            }
                        } catch (RuntimeException e) {
                            AcsProvisioningConnection.this.log("Unable to handle wifi state change event" + e);
                        }
                    }
                });
            }
        };
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        this.mContext.registerReceiver(this.mWifiDisablingListener, intentFilter);
    }

    public void unregisterWifiDisablingListener() {
        if (this.mWifiDisablingListener != null) {
            log("Unregistering WIFI disabling listener");
            try {
                this.mContext.unregisterReceiver(this.mWifiDisablingListener);
            } catch (IllegalArgumentException e) {
            }
            this.mWifiDisablingListener = null;
        }
    }

    public NetworkInfo getActiveNetworkInfo() {
        return this.mConnectionManager.getActiveNetworkInfo();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String info) {
        Log.i(LOG_TAG, info);
    }
}
