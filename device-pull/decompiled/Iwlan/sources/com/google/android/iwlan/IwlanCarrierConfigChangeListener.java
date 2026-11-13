package com.google.android.iwlan;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.telephony.CarrierConfigManager;
import android.util.Log;
import java.util.Objects;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class IwlanCarrierConfigChangeListener implements CarrierConfigManager.CarrierConfigChangeListener {
    private static HandlerThread mHandlerThread = null;
    private static IwlanCarrierConfigChangeListener mInstance = null;
    private static boolean mIsListenerRegistered = false;
    private final Handler mHandler;

    public static void startListening(Context context) {
        if (mIsListenerRegistered) {
            Log.d("IwlanCarrierConfig", "startListening: Listener already registered");
            return;
        }
        CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        if (carrierConfigManager != null) {
            final Handler handler = getInstance().getHandler();
            Objects.requireNonNull(handler);
            carrierConfigManager.registerCarrierConfigChangeListener(new Executor() { // from class: com.google.android.iwlan.IwlanCarrierConfigChangeListener$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Executor
                public final void execute(Runnable runnable) {
                    handler.post(runnable);
                }
            }, getInstance());
            mIsListenerRegistered = true;
        }
    }

    public static void stopListening(Context context) {
        if (!mIsListenerRegistered) {
            Log.d("IwlanCarrierConfig", "stopListening: Listener not registered!");
            return;
        }
        CarrierConfigManager carrierConfigManager = (CarrierConfigManager) context.getSystemService(CarrierConfigManager.class);
        if (carrierConfigManager != null) {
            carrierConfigManager.unregisterCarrierConfigChangeListener(getInstance());
            mIsListenerRegistered = false;
        }
    }

    private static IwlanCarrierConfigChangeListener getInstance() {
        if (mInstance == null) {
            HandlerThread handlerThread = new HandlerThread("IwlanCarrierConfigChangeListenerThread");
            mHandlerThread = handlerThread;
            handlerThread.start();
            mInstance = new IwlanCarrierConfigChangeListener(mHandlerThread.getLooper());
        }
        return mInstance;
    }

    IwlanCarrierConfigChangeListener(Looper looper) {
        this.mHandler = new Handler(looper);
    }

    private Handler getHandler() {
        return this.mHandler;
    }

    @Override // android.telephony.CarrierConfigManager.CarrierConfigChangeListener
    public void onCarrierConfigChanged(int i, int i2, int i3, int i4) {
        Context context = IwlanDataService.getContext();
        if (context != null) {
            IwlanEventListener.onCarrierConfigChanged(context, i, i2, i3);
        }
    }
}
