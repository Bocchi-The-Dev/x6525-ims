package com.android.telephony.qns;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.util.Log;
import android.util.SparseArray;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
class QnsEventDispatcher {
    private static Boolean sIsAirplaneModeOn = null;
    private static int sWiFiState = 4;
    private final Context mContext;
    private Uri mCrossSimCallingUri;
    final BroadcastReceiver mIntentReceiver;
    private QnsProvisioningListener.QnsProvisioningInfo mLastProvisioningInfo;
    private final String mLogTag;
    final QnsEventDispatcherHandler mQnsEventDispatcherHandler;
    protected final QnsImsManager mQnsImsManager;
    protected final QnsProvisioningListener mQnsProvisioningListener;
    private final int mSlotIndex;
    private int mSubId;
    private HandlerThread mUserSettingHandlerThread;
    UserSettingObserver mUserSettingObserver;
    final BroadcastReceiver mWfcActivationIntentReceiver;
    private Uri mWfcEnabledUri;
    private Uri mWfcModeUri;
    private Uri mWfcRoamingEnabledUri;
    private Uri mWfcRoamingModeUri;
    SparseArray mEventHandlers = new SparseArray();
    boolean mLastWfcEnabledByPlatform = false;
    boolean mLastCrossSimCallingEnabled = false;
    boolean mLastWfcEnabled = false;
    int mLastWfcMode = 1;
    boolean mLastWfcRoamingEnabled = false;
    int mLastWfcModeRoaming = 2;

    QnsEventDispatcher(Context context, QnsProvisioningListener qnsProvisioningListener, QnsImsManager qnsImsManager, int i) {
        BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: com.android.telephony.qns.QnsEventDispatcher.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                int i2;
                String action = intent.getAction();
                Log.d(QnsEventDispatcher.this.mLogTag, "onReceive: " + action);
                action.hashCode();
                switch (action) {
                    case "android.intent.action.EMERGENCY_CALLBACK_MODE_CHANGED":
                        int i3 = intent.getBooleanExtra("android.telephony.extra.PHONE_IN_ECM_STATE", false) ? 19 : 20;
                        if (QnsEventDispatcher.this.mSlotIndex == intent.getIntExtra("android.telephony.extra.SLOT_INDEX", 0)) {
                            QnsEventDispatcher.this.updateHandlers(i3);
                            break;
                        }
                        break;
                    case "android.net.wifi.WIFI_STATE_CHANGED":
                        int intExtra = intent.getIntExtra("wifi_state", 4);
                        if (intExtra != QnsEventDispatcher.sWiFiState) {
                            QnsEventDispatcher.sWiFiState = intExtra;
                            if (intExtra != 0) {
                                i2 = intExtra == 3 ? 25 : 3;
                            }
                            QnsEventDispatcher.this.updateHandlers(i2);
                            break;
                        }
                        break;
                    case "android.telephony.action.SIM_APPLICATION_STATE_CHANGED":
                    case "android.telephony.action.SIM_CARD_STATE_CHANGED":
                        QnsEventDispatcher.this.onSimStateChanged(intent.getIntExtra("android.telephony.extra.SLOT_INDEX", -1), intent.getIntExtra("android.telephony.extra.SIM_STATE", 0));
                        break;
                    case "android.telephony.action.CARRIER_CONFIG_CHANGED":
                        QnsEventDispatcher.this.onCarrierConfigChanged(context2, intent.getIntExtra("android.telephony.extra.SLOT_INDEX", -1), intent.getIntExtra("android.telephony.extra.CARRIER_ID", -1));
                        break;
                    case "android.intent.action.AIRPLANE_MODE":
                        Boolean boolValueOf = Boolean.valueOf(intent.getBooleanExtra("state", false));
                        if (QnsEventDispatcher.sIsAirplaneModeOn == null || !QnsEventDispatcher.sIsAirplaneModeOn.equals(boolValueOf)) {
                            QnsEventDispatcher.sIsAirplaneModeOn = boolValueOf;
                            QnsEventDispatcher.this.updateHandlers(QnsEventDispatcher.sIsAirplaneModeOn.booleanValue() ? 6 : 5);
                            break;
                        }
                        break;
                }
            }
        };
        this.mIntentReceiver = broadcastReceiver;
        BroadcastReceiver broadcastReceiver2 = new BroadcastReceiver() { // from class: com.android.telephony.qns.QnsEventDispatcher.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                String action = intent.getAction();
                Log.d(QnsEventDispatcher.this.mLogTag, "mWfcActivationIntentReceiver onReceive: " + action);
                action.hashCode();
                if (action.equals("com.android.qns.wfcactivation.TRY_WFC_CONNECTION")) {
                    int intExtra = intent.getIntExtra("SUB_ID", -1);
                    if (intExtra != QnsEventDispatcher.this.mSubId) {
                        Log.d(QnsEventDispatcher.this.mLogTag, "Intent subId: " + intExtra + ", mSubId: " + QnsEventDispatcher.this.mSubId);
                        return;
                    }
                    QnsEventDispatcher.this.updateHandlers(intent.getIntExtra("TRY_STATUS", 0) == 1 ? 100 : 101);
                }
            }
        };
        this.mWfcActivationIntentReceiver = broadcastReceiver2;
        this.mContext = context;
        this.mSlotIndex = i;
        String str = QnsEventDispatcher.class.getSimpleName() + "[" + i + "]";
        this.mLogTag = str;
        this.mSubId = -1;
        this.mQnsProvisioningListener = qnsProvisioningListener;
        this.mQnsImsManager = qnsImsManager;
        sIsAirplaneModeOn = Boolean.valueOf(Settings.Global.getInt(context.getContentResolver(), "airplane_mode_on", 0) == 1);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.telephony.action.CARRIER_CONFIG_CHANGED");
        intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        intentFilter.addAction("android.intent.action.AIRPLANE_MODE");
        intentFilter.addAction("android.intent.action.EMERGENCY_CALLBACK_MODE_CHANGED");
        intentFilter.addAction("android.telephony.action.SIM_CARD_STATE_CHANGED");
        intentFilter.addAction("android.telephony.action.SIM_APPLICATION_STATE_CHANGED");
        context.registerReceiver(broadcastReceiver, intentFilter);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction("com.android.qns.wfcactivation.TRY_WFC_CONNECTION");
        context.registerReceiver(broadcastReceiver2, intentFilter2, 4);
        HandlerThread handlerThread = new HandlerThread(str);
        handlerThread.start();
        QnsEventDispatcherHandler qnsEventDispatcherHandler = new QnsEventDispatcherHandler(handlerThread.getLooper());
        this.mQnsEventDispatcherHandler = qnsEventDispatcherHandler;
        qnsEventDispatcherHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsEventDispatcher$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0();
            }
        });
        this.mLastProvisioningInfo = new QnsProvisioningListener.QnsProvisioningInfo();
        qnsProvisioningListener.registerProvisioningItemInfoChanged(qnsEventDispatcherHandler, 200, null, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0() {
        loadAndNotifyWfcSettings(this.mContext, this.mSlotIndex);
    }

    private synchronized void loadAndNotifyWfcSettings(Context context, int i) {
        try {
            int subId = QnsUtils.getSubId(context, i);
            Log.d(this.mLogTag, "loadAndNotifyWfcSettings for sub:" + subId);
            if (subId != this.mSubId) {
                unregisterContentObserver();
                this.mSubId = subId;
                registerContentObserver();
            }
            notifyWfcEnabledByPlatform();
            notifyCurrentSetting(this.mCrossSimCallingUri, true);
            notifyCurrentSetting(this.mWfcEnabledUri, true);
            notifyCurrentSetting(this.mWfcModeUri, true);
            notifyCurrentSetting(this.mWfcRoamingEnabledUri, true);
            notifyCurrentSetting(this.mWfcRoamingModeUri, true);
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onCarrierConfigChanged(Context context, int i, int i2) {
        if (i != this.mSlotIndex) {
            return;
        }
        Log.d(this.mLogTag, "onCarrierConfigChanged");
        loadAndNotifyWfcSettings(context, i);
        updateHandlers(i2 != -1 ? 1 : 2);
    }

    synchronized void registerEvent(List list, Handler handler) {
        try {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                int iIntValue = ((Integer) it.next()).intValue();
                if (this.mEventHandlers.contains(iIntValue)) {
                    ((Set) this.mEventHandlers.get(iIntValue)).add(handler);
                } else {
                    HashSet hashSet = new HashSet();
                    hashSet.add(handler);
                    this.mEventHandlers.append(iIntValue, hashSet);
                }
            }
            notifyImmediately(list, handler);
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSimStateChanged(int i, int i2) {
        if (i != this.mSlotIndex) {
            return;
        }
        if (i2 == 1) {
            updateHandlers(23);
        } else if (i2 == 10) {
            updateHandlers(24);
        }
    }

    private synchronized void notifyImmediately(List list, Handler handler) {
        try {
            Iterator it = list.iterator();
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = false;
            boolean z5 = false;
            boolean z6 = false;
            while (it.hasNext()) {
                switch (((Integer) it.next()).intValue()) {
                    case 7:
                    case 8:
                        z2 = true;
                        break;
                    case 9:
                    case 10:
                    case 11:
                        z3 = true;
                        break;
                    case 12:
                    case 13:
                        z4 = true;
                        break;
                    case 14:
                    case 15:
                    case 16:
                        z5 = true;
                        break;
                    case 17:
                    case 18:
                        z6 = true;
                        break;
                    case 21:
                    case 22:
                        z = true;
                        break;
                }
            }
            if (z) {
                if (this.mLastWfcEnabledByPlatform) {
                    updateHandler(handler, 21);
                } else {
                    updateHandler(handler, 22);
                }
                notifyWfcEnabledByPlatform();
            }
            if (z2) {
                if (this.mLastWfcEnabled) {
                    updateHandler(handler, 7);
                } else {
                    updateHandler(handler, 8);
                }
                notifyCurrentSetting(this.mWfcEnabledUri, false);
            }
            if (z3) {
                int i = this.mLastWfcMode;
                if (i == 0) {
                    updateHandler(handler, 9);
                } else if (i == 1) {
                    updateHandler(handler, 10);
                } else if (i == 2) {
                    updateHandler(handler, 11);
                }
                notifyCurrentSetting(this.mWfcModeUri, false);
            }
            if (z4) {
                if (this.mLastWfcRoamingEnabled) {
                    updateHandler(handler, 12);
                } else {
                    updateHandler(handler, 13);
                }
                notifyCurrentSetting(this.mWfcRoamingEnabledUri, false);
            }
            if (z5) {
                int i2 = this.mLastWfcModeRoaming;
                if (i2 == 0) {
                    updateHandler(handler, 14);
                } else if (i2 == 1) {
                    updateHandler(handler, 15);
                } else if (i2 == 2) {
                    updateHandler(handler, 16);
                }
                notifyCurrentSetting(this.mWfcRoamingModeUri, false);
            }
            if (z6) {
                if (this.mLastCrossSimCallingEnabled) {
                    updateHandler(handler, 17);
                } else {
                    updateHandler(handler, 18);
                }
                notifyCurrentSetting(this.mCrossSimCallingUri, false);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    synchronized void unregisterEvent(Handler handler) {
        SparseArray sparseArray;
        int i = 0;
        while (true) {
            try {
                int size = this.mEventHandlers.size();
                sparseArray = this.mEventHandlers;
                if (i >= size) {
                    break;
                }
                Set set = (Set) sparseArray.valueAt(i);
                set.remove(handler);
                if (set.isEmpty()) {
                    SparseArray sparseArray2 = this.mEventHandlers;
                    sparseArray2.delete(sparseArray2.keyAt(i));
                    i--;
                }
                i++;
            } catch (Throwable th) {
                throw th;
            }
        }
        if (sparseArray.size() == 0) {
            close();
        }
    }

    public void close() {
        try {
            this.mContext.unregisterReceiver(this.mIntentReceiver);
        } catch (IllegalArgumentException unused) {
        }
        if (this.mUserSettingObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mUserSettingObserver);
        }
        HandlerThread handlerThread = this.mUserSettingHandlerThread;
        if (handlerThread != null) {
            handlerThread.quit();
        }
        QnsProvisioningListener qnsProvisioningListener = this.mQnsProvisioningListener;
        if (qnsProvisioningListener != null) {
            qnsProvisioningListener.unregisterProvisioningItemInfoChanged(this.mQnsEventDispatcherHandler);
        }
    }

    private synchronized void unregisterContentObserver() {
        try {
            if (this.mUserSettingObserver != null) {
                this.mContext.getContentResolver().unregisterContentObserver(this.mUserSettingObserver);
            }
            this.mCrossSimCallingUri = null;
            this.mWfcEnabledUri = null;
            this.mWfcModeUri = null;
            this.mWfcRoamingEnabledUri = null;
            this.mWfcRoamingModeUri = null;
        } catch (Throwable th) {
            throw th;
        }
    }

    private void registerContentObserver() {
        if (this.mUserSettingObserver == null) {
            Log.d(this.mLogTag, "create mUserSettingObserver");
            HandlerThread handlerThread = new HandlerThread(QnsEventDispatcher.class.getSimpleName());
            this.mUserSettingHandlerThread = handlerThread;
            handlerThread.start();
            this.mUserSettingObserver = new UserSettingObserver(new Handler(this.mUserSettingHandlerThread.getLooper()));
            this.mLastWfcEnabledByPlatform = QnsUtils.isWfcEnabledByPlatform(this.mQnsImsManager);
            this.mLastCrossSimCallingEnabled = QnsUtils.isCrossSimCallingEnabled(this.mQnsImsManager);
            this.mLastWfcEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, false);
            this.mLastWfcMode = QnsUtils.getWfcMode(this.mQnsImsManager, false);
            this.mLastWfcRoamingEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, true);
            this.mLastWfcModeRoaming = QnsUtils.getWfcMode(this.mQnsImsManager, true);
        }
        if (this.mSubId == -1) {
            return;
        }
        StringBuilder sb = new StringBuilder("registerContentObserver subId:");
        sb.append(this.mSubId);
        ContentResolver contentResolver = this.mContext.getContentResolver();
        Uri uri = getUri(SubscriptionManager.CROSS_SIM_ENABLED_CONTENT_URI, this.mSubId);
        if (!uri.equals(this.mCrossSimCallingUri)) {
            this.mCrossSimCallingUri = uri;
            sb.append(" crossSimCallingUri/");
            sb.append(this.mSubId);
            contentResolver.registerContentObserver(this.mCrossSimCallingUri, true, this.mUserSettingObserver);
        }
        Uri uri2 = getUri(SubscriptionManager.WFC_ENABLED_CONTENT_URI, this.mSubId);
        if (!uri2.equals(this.mWfcEnabledUri)) {
            this.mWfcEnabledUri = uri2;
            sb.append(" wfcEnabledUri/");
            sb.append(this.mSubId);
            contentResolver.registerContentObserver(this.mWfcEnabledUri, true, this.mUserSettingObserver);
        }
        Uri uri3 = getUri(SubscriptionManager.WFC_MODE_CONTENT_URI, this.mSubId);
        if (!uri3.equals(this.mWfcModeUri)) {
            this.mWfcModeUri = uri3;
            sb.append(" wfcModeUri/");
            sb.append(this.mSubId);
            contentResolver.registerContentObserver(this.mWfcModeUri, true, this.mUserSettingObserver);
        }
        Uri uri4 = getUri(SubscriptionManager.WFC_ROAMING_ENABLED_CONTENT_URI, this.mSubId);
        if (!uri4.equals(this.mWfcRoamingEnabledUri)) {
            this.mWfcRoamingEnabledUri = uri4;
            sb.append(" wfcRoamEnabledUri/");
            sb.append(this.mSubId);
            contentResolver.registerContentObserver(this.mWfcRoamingEnabledUri, true, this.mUserSettingObserver);
        }
        Uri uri5 = getUri(SubscriptionManager.WFC_ROAMING_MODE_CONTENT_URI, this.mSubId);
        if (!uri5.equals(this.mWfcRoamingModeUri)) {
            this.mWfcRoamingModeUri = uri5;
            sb.append(" wfcRoamingModeUri/");
            sb.append(this.mSubId);
            contentResolver.registerContentObserver(this.mWfcRoamingModeUri, true, this.mUserSettingObserver);
        }
        Log.d(this.mLogTag, sb.toString());
    }

    private Uri getUri(Uri uri, int i) {
        return Uri.withAppendedPath(uri, String.valueOf(i));
    }

    void notifyCurrentSetting(Uri uri, boolean z) {
        if (uri == null) {
            return;
        }
        try {
            String path = uri.getPath();
            int slotIndex = SubscriptionManager.getSlotIndex(Integer.parseInt(path.substring(path.lastIndexOf(47) + 1)));
            if (slotIndex == -1) {
                Log.e(this.mLogTag, "Invalid slot index: " + slotIndex);
                return;
            }
            StringBuilder sb = new StringBuilder("notifyCurrentSetting, bForceUpdate:");
            sb.append(z);
            Log.d(this.mLogTag, "CrossSimCallingUri:" + this.mCrossSimCallingUri);
            Log.d(this.mLogTag, "mWfcEnabledUri:" + this.mWfcEnabledUri);
            Log.d(this.mLogTag, "mWfcModeUri:" + this.mWfcModeUri);
            Log.d(this.mLogTag, "mWfcRoamingEnabledUri:" + this.mWfcRoamingEnabledUri);
            Log.d(this.mLogTag, "mWfcRoamingModeUri:" + this.mWfcRoamingModeUri);
            if (uri.equals(this.mCrossSimCallingUri)) {
                boolean zIsCrossSimCallingEnabled = QnsUtils.isCrossSimCallingEnabled(this.mQnsImsManager);
                if (this.mLastCrossSimCallingEnabled != zIsCrossSimCallingEnabled || z) {
                    int i = zIsCrossSimCallingEnabled ? 17 : 18;
                    this.mLastCrossSimCallingEnabled = zIsCrossSimCallingEnabled;
                    sb.append(", isCrossSimCallingEnabled:");
                    sb.append(zIsCrossSimCallingEnabled);
                    Log.d(this.mLogTag, sb.toString());
                    updateHandlers(i);
                    return;
                }
                return;
            }
            int i2 = 0;
            if (uri.equals(this.mWfcEnabledUri)) {
                boolean zIsWfcEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, false);
                if (this.mLastWfcEnabled != zIsWfcEnabled || z) {
                    int i3 = zIsWfcEnabled ? 7 : 8;
                    this.mLastWfcEnabled = zIsWfcEnabled;
                    sb.append(", isWfcEnabled:");
                    sb.append(zIsWfcEnabled);
                    Log.d(this.mLogTag, sb.toString());
                    updateHandlers(i3);
                    return;
                }
                return;
            }
            if (uri.equals(this.mWfcModeUri)) {
                int wfcMode = QnsUtils.getWfcMode(this.mQnsImsManager, false);
                if (this.mLastWfcMode != wfcMode || z) {
                    if (wfcMode == 0) {
                        i2 = 9;
                    } else if (wfcMode == 1) {
                        i2 = 10;
                    } else if (wfcMode == 2) {
                        i2 = 11;
                    }
                    this.mLastWfcMode = wfcMode;
                    sb.append(", wfcMode:");
                    sb.append(wfcMode);
                    Log.d(this.mLogTag, sb.toString());
                    updateHandlers(i2);
                    return;
                }
                return;
            }
            if (uri.equals(this.mWfcRoamingEnabledUri)) {
                boolean zIsWfcEnabled2 = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, true);
                if (this.mLastWfcRoamingEnabled != zIsWfcEnabled2 || z) {
                    int i4 = zIsWfcEnabled2 ? 12 : 13;
                    this.mLastWfcRoamingEnabled = zIsWfcEnabled2;
                    sb.append(", isWfcRoamingEnabled:");
                    sb.append(zIsWfcEnabled2);
                    Log.d(this.mLogTag, sb.toString());
                    updateHandlers(i4);
                    return;
                }
                return;
            }
            if (uri.equals(this.mWfcRoamingModeUri)) {
                int wfcMode2 = QnsUtils.getWfcMode(this.mQnsImsManager, true);
                if (this.mLastWfcModeRoaming == wfcMode2 && !z) {
                    return;
                }
                if (wfcMode2 == 0) {
                    i2 = 14;
                } else if (wfcMode2 == 1) {
                    i2 = 15;
                } else if (wfcMode2 == 2) {
                    i2 = 16;
                }
                this.mLastWfcModeRoaming = wfcMode2;
                sb.append(", wfcModeRoaming:");
                sb.append(wfcMode2);
                Log.d(this.mLogTag, sb.toString());
                updateHandlers(i2);
                return;
            }
            Log.e(this.mLogTag, "Unknown Uri : " + uri);
        } catch (Exception e) {
            Log.e(this.mLogTag, "notifyCurrentSetting got exception:" + e);
            e.printStackTrace();
        }
    }

    void notifyWfcEnabledByPlatform() {
        boolean zIsWfcEnabledByPlatform = QnsUtils.isWfcEnabledByPlatform(this.mQnsImsManager);
        if (this.mLastWfcEnabledByPlatform != zIsWfcEnabledByPlatform) {
            this.mLastWfcEnabledByPlatform = zIsWfcEnabledByPlatform;
            Log.d(this.mLogTag, "notifyWfcEnabledByPlatform:" + zIsWfcEnabledByPlatform);
            if (zIsWfcEnabledByPlatform) {
                updateHandlers(21);
            } else {
                updateHandlers(22);
            }
        }
    }

    private synchronized void updateHandler(Handler handler, int i) {
        try {
            if (((Set) this.mEventHandlers.get(i)).contains(handler)) {
                Log.d(this.mLogTag, "Updating handler for the event: " + i);
                handler.obtainMessage(i).sendToTarget();
            }
        } catch (Exception e) {
            Log.e(this.mLogTag, "updateHandler got exception e:" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateHandlers(int i) {
        if (this.mEventHandlers.contains(i)) {
            Log.d(this.mLogTag, "Updating handlers for the event: " + i);
            Iterator it = ((Set) this.mEventHandlers.get(i)).iterator();
            while (it.hasNext()) {
                ((Handler) it.next()).obtainMessage(i).sendToTarget();
            }
        }
    }

    class UserSettingObserver extends ContentObserver {
        UserSettingObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            Log.d(QnsEventDispatcher.this.mLogTag, "onUserSettingChanged");
            QnsEventDispatcher.this.onUserSettingChanged(uri);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onUserSettingChanged(Uri uri) {
        try {
            if (this.mCrossSimCallingUri.equals(uri)) {
                notifyCurrentSetting(uri, false);
            } else if (this.mWfcEnabledUri.equals(uri)) {
                notifyWfcEnabledByPlatform();
                notifyCurrentSetting(uri, false);
            } else if (this.mWfcModeUri.equals(uri)) {
                notifyCurrentSetting(uri, false);
            } else if (this.mWfcRoamingEnabledUri.equals(uri)) {
                notifyWfcEnabledByPlatform();
                notifyCurrentSetting(uri, false);
            } else if (this.mWfcRoamingModeUri.equals(uri)) {
                notifyCurrentSetting(uri, false);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    class QnsEventDispatcherHandler extends Handler {
        QnsEventDispatcherHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(QnsEventDispatcher.this.mLogTag, "handleMessage msg=" + message.what);
            QnsAsyncResult qnsAsyncResult = (QnsAsyncResult) message.obj;
            if (message.what != 200) {
                return;
            }
            QnsEventDispatcher.this.onProvisioningInfoChanged((QnsProvisioningListener.QnsProvisioningInfo) qnsAsyncResult.mResult);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onProvisioningInfoChanged(QnsProvisioningListener.QnsProvisioningInfo qnsProvisioningInfo) {
        try {
            Log.d(this.mLogTag, "onProvisioningInfoChanged info:" + qnsProvisioningInfo);
            if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 26)) {
                Log.d(this.mLogTag, "onProvisioningInfoChanged, KEY_VOICE_OVER_WIFI_ROAMING_ENABLED_OVERRIDE(26) is provisioned to " + qnsProvisioningInfo.getIntegerItem(26));
                notifyWfcEnabledByPlatform();
                notifyCurrentSetting(this.mWfcRoamingEnabledUri, false);
            }
            if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 27)) {
                Log.d(this.mLogTag, "onProvisioningInfoChanged, KEY_VOICE_OVER_WIFI_MODE_OVERRIDE(27) is provisioned to " + qnsProvisioningInfo.getIntegerItem(27));
                notifyCurrentSetting(this.mWfcModeUri, false);
            }
            if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 28)) {
                Log.d(this.mLogTag, "onProvisioningInfoChanged, KEY_VOICE_OVER_WIFI_ENABLED_OVERRIDE(28) is provisioned to " + qnsProvisioningInfo.getIntegerItem(28));
                notifyWfcEnabledByPlatform();
                notifyCurrentSetting(this.mWfcEnabledUri, false);
            }
            this.mLastProvisioningInfo = qnsProvisioningInfo;
        } catch (Throwable th) {
            throw th;
        }
    }

    boolean isAirplaneModeToggleOn() {
        return sIsAirplaneModeOn.booleanValue();
    }
}
