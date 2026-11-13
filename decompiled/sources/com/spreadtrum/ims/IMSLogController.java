package com.spreadtrum.ims;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.provider.Settings;
import android.util.Log;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IMSLogController {
    public static boolean CALL_DEBUG = false;
    public static boolean IMS_DEBUG = false;
    private static final String TAG = "IMSLogController";
    private int CALL_DEBUG_INT = 64;
    private int IMS_DEBUG_INT = 128;
    private Context mContext;
    private ContentResolver mResolver;
    private TelephonyLogFlagObserver mTelephonyLogFlagObserver;

    public IMSLogController(Context context) {
        Log.d(TAG, "IMSLogController init");
        this.mContext = context;
        this.mResolver = this.mContext.getContentResolver();
        this.mTelephonyLogFlagObserver = new TelephonyLogFlagObserver();
        this.mTelephonyLogFlagObserver.register();
        updateDebugState();
    }

    private void unRegister() {
        this.mTelephonyLogFlagObserver.unregister();
    }

    private void updateDebugState() {
        int currentState = Settings.Global.getInt(this.mResolver, "telephony_activity_debug_config", 0);
        matchResult(currentState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void matchResult(int type) {
        CALL_DEBUG = (this.CALL_DEBUG_INT & type) == this.CALL_DEBUG_INT;
        IMS_DEBUG = (this.IMS_DEBUG_INT & type) == this.IMS_DEBUG_INT;
        Log.d(TAG, "CALL_DEBUG = " + CALL_DEBUG + ",IMS_DEBUG = " + IMS_DEBUG);
    }

    private class TelephonyLogFlagObserver extends ContentObserver {
        public TelephonyLogFlagObserver() {
            super(null);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            int telephonyLogFlag = Settings.Global.getInt(IMSLogController.this.mResolver, "telephony_activity_debug_config", 0);
            Log.d(IMSLogController.TAG, "telephonyLogFlag = " + telephonyLogFlag);
            IMSLogController.this.matchResult(telephonyLogFlag);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void register() {
            Log.d(IMSLogController.TAG, "TelephonyLogFlagObserver is registered");
            IMSLogController.this.mResolver.registerContentObserver(Settings.Global.getUriFor("telephony_activity_debug_config"), true, this);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void unregister() {
            Log.d(IMSLogController.TAG, "TelephonyLogFlagObserver is unregistered");
            IMSLogController.this.mResolver.unregisterContentObserver(this);
        }
    }
}
