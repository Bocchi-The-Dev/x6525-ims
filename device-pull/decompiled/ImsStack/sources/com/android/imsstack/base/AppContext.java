package com.android.imsstack.base;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;
import com.android.imsstack.util.MessageExecutor;
import java.util.Objects;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public final class AppContext extends ContextWrapper {
    private static AppContext sAppContext;
    private BroadcastReceiverProxy mBroadcastReceiverProxy;
    private ContentProviderProxy mContentProviderProxy;
    private final MessageExecutor mMainExecutor;
    private final Handler mMainHandler;
    private SystemServiceProxy mSystemServiceProxy;

    AppContext(Context context, Looper looper) {
        super(context);
        Handler handler = new Handler(looper);
        this.mMainHandler = handler;
        this.mMainExecutor = new MessageExecutor(looper);
        this.mBroadcastReceiverProxy = new BroadcastReceiverProxyImpl(context, handler);
        this.mContentProviderProxy = new ContentProviderProxyImpl(context);
        this.mSystemServiceProxy = new SystemServiceProxyImpl(context);
    }

    public static void init(Context context) {
        if (sAppContext == null) {
            HandlerThread handlerThread = new HandlerThread(AppContext.class.getSimpleName());
            handlerThread.start();
            sAppContext = new AppContext(context, handlerThread.getLooper());
        }
    }

    public static void runTask(Runnable runnable, long j) {
        Objects.requireNonNull(runnable, "task must not be null");
        AppContext appContext = sAppContext;
        if (appContext == null) {
            runnable.run();
        } else {
            appContext.runTaskAsync(runnable, j);
        }
    }

    public static AppContext getInstance() {
        AppContext appContext = sAppContext;
        if (appContext != null) {
            return appContext;
        }
        Recreator$$ExternalSyntheticBUOutline1.m("AppContext is not initialized!");
        return null;
    }

    public static TelephonyManagerProxy getTelephonyManagerProxy(int i) {
        return ((TelephonyManagerProxy) getInstance().getSystemServiceProxy(TelephonyManagerProxy.class)).createForSubscriptionId(i);
    }

    public static SystemServiceProxy.SmsManagerProxy getSmsManagerProxy(int i) {
        return ((SystemServiceProxy.SmsManagerProxy) getInstance().getSystemServiceProxy(SystemServiceProxy.SmsManagerProxy.class)).createForSubscriptionId(i);
    }

    public Object getSystemServiceProxy(Class cls) {
        return this.mSystemServiceProxy.getSystemService(cls);
    }

    public BroadcastReceiverProxy getBroadcastReceiverProxy() {
        return this.mBroadcastReceiverProxy;
    }

    public ContentProviderProxy getContentProviderProxy() {
        return this.mContentProviderProxy;
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public Executor getMainExecutor() {
        return this.mMainExecutor;
    }

    public Handler getMainHandler() {
        return this.mMainHandler;
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public Looper getMainLooper() {
        return this.mMainHandler.getLooper();
    }

    public void runTaskAsync(Runnable runnable, long j) {
        Objects.requireNonNull(runnable, "task must not be null");
        Handler handler = this.mMainHandler;
        if (j > 0) {
            handler.postDelayed(runnable, j);
        } else {
            handler.post(runnable);
        }
    }

    public void setBroadcastReceiverProxy(BroadcastReceiverProxy broadcastReceiverProxy) {
        this.mBroadcastReceiverProxy = broadcastReceiverProxy;
    }

    public void setContentProviderProxy(ContentProviderProxy contentProviderProxy) {
        this.mContentProviderProxy = contentProviderProxy;
    }

    public void setSystemServiceProxy(SystemServiceProxy systemServiceProxy) {
        this.mSystemServiceProxy = systemServiceProxy;
    }

    public String getDeviceName() {
        return getContentProviderProxy().getGlobalSettings().getString("device_name", "");
    }

    public static String getExternalStoragePath() {
        if (!"mounted".equalsIgnoreCase(Environment.getExternalStorageState())) {
            return "";
        }
        return Environment.getExternalStorageDirectory().getAbsolutePath();
    }
}
