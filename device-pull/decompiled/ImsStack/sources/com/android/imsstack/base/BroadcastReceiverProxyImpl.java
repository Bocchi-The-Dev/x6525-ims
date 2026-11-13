package com.android.imsstack.base;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;

/* JADX INFO: loaded from: classes.dex */
public class BroadcastReceiverProxyImpl implements BroadcastReceiverProxy {
    private final Context mContext;
    private final Handler mScheduler;

    BroadcastReceiverProxyImpl(Context context, Handler handler) {
        this.mContext = context;
        this.mScheduler = handler;
    }

    @Override // com.android.imsstack.base.BroadcastReceiverProxy
    public Intent registerReceiver(BroadcastReceiver broadcastReceiver, IntentFilter intentFilter) {
        return registerReceiver(broadcastReceiver, intentFilter, this.mScheduler);
    }

    @Override // com.android.imsstack.base.BroadcastReceiverProxy
    public Intent registerReceiver(BroadcastReceiver broadcastReceiver, IntentFilter intentFilter, Handler handler) {
        return this.mContext.registerReceiver(broadcastReceiver, intentFilter, null, handler, 2);
    }

    @Override // com.android.imsstack.base.BroadcastReceiverProxy
    public void unregisterReceiver(BroadcastReceiver broadcastReceiver) {
        this.mContext.unregisterReceiver(broadcastReceiver);
    }
}
