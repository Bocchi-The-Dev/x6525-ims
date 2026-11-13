package com.google.android.iwlan;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import com.google.android.iwlan.epdg.EpdgTunnelManager;
import com.google.android.iwlan.flags.FeatureFlags;
import com.google.android.iwlan.flags.FeatureFlagsImpl;

/* JADX INFO: loaded from: classes.dex */
public class IwlanSilentRestart extends ContentProvider {
    private static final String TAG = IwlanSilentRestart.class.getSimpleName();
    private final FeatureFlags mFeatureFlags = new FeatureFlagsImpl();
    private Handler mHandler;

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        Log.d(TAG, "onCreate");
        HandlerThread handlerThread = new HandlerThread("IwlanSilentRestartThread");
        handlerThread.start();
        this.mHandler = new Handler(handlerThread.getLooper());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearAndExit() {
        deinitService();
        Log.i(TAG, "Restart com.google.android.iwlan by killing it");
        System.exit(0);
    }

    private void deinitService() {
        EpdgTunnelManager.deinit();
    }

    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, String str3, Bundle bundle) {
        String str4 = TAG;
        Log.d(str4, "called " + str + " " + str2);
        if ("restart_iwlan".equals(str2)) {
            Context context = getContext();
            if (context == null) {
                Log.d(str4, "Cannot find context from the content provider");
                return null;
            }
            context.enforceCallingOrSelfPermission("android.iwlan.permission.RESTART_IWLAN", null);
            Log.i(str4, "Restart com.google.android.iwlan");
            this.mHandler.post(new Runnable() { // from class: com.google.android.iwlan.IwlanSilentRestart$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.clearAndExit();
                }
            });
        }
        return null;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }
}
