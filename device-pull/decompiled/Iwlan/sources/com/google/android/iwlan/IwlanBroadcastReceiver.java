package com.google.android.iwlan;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class IwlanBroadcastReceiver extends BroadcastReceiver {
    private static IwlanBroadcastReceiver mInstance = null;
    private static boolean mIsReceiverRegistered = false;

    public static void startListening(Context context) {
        if (mIsReceiverRegistered) {
            Log.d("IwlanBroadcastReceiver", "startListening: Receiver already registered");
            return;
        }
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        intentFilter.addAction("android.intent.action.AIRPLANE_MODE");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        context.registerReceiver(getInstance(), intentFilter);
        mIsReceiverRegistered = true;
    }

    public static void stopListening(Context context) {
        if (!mIsReceiverRegistered) {
            Log.d("IwlanBroadcastReceiver", "stopListening: Receiver not registered!");
        } else {
            context.unregisterReceiver(getInstance());
            mIsReceiverRegistered = false;
        }
    }

    private static IwlanBroadcastReceiver getInstance() {
        if (mInstance == null) {
            mInstance = new IwlanBroadcastReceiver();
        }
        return mInstance;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d("IwlanBroadcastReceiver", "onReceive: " + action);
        action.hashCode();
        switch (action) {
            case "android.net.wifi.WIFI_STATE_CHANGED":
            case "android.intent.action.SCREEN_ON":
            case "android.intent.action.AIRPLANE_MODE":
                IwlanEventListener.onBroadcastReceived(intent);
                break;
        }
    }
}
