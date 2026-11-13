package com.google.android.iwlan;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.os.Handler;
import android.os.HandlerThread;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsManager;
import android.telephony.ims.ImsMmTelManager;
import android.util.Log;
import android.util.SparseArray;
import com.google.android.iwlan.flags.FeatureFlags;
import com.google.android.iwlan.flags.FeatureFlagsImpl;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
public class IwlanEventListener {
    private static final String LOG_TAG = "IwlanEventListener";
    private static final Map mInstances = new ConcurrentHashMap();
    private static Boolean sIsAirplaneModeOn = null;
    private static String sWifiSSID = "";
    private final String SUB_TAG;
    private final Context mContext;
    private Uri mCrossSimCallingUri;
    private final int mSlotId;
    private RadioInfoTelephonyCallback mTelephonyCallback;
    private UserSettingContentObserver mUserSettingContentObserver;
    private Uri mWfcEnabledUri;
    SparseArray eventHandlers = new SparseArray();
    private int mSubId = -1;

    class UserSettingContentObserver extends ContentObserver {
        UserSettingContentObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            Objects.requireNonNull(IwlanEventListener.this.mCrossSimCallingUri, "CrossSimCallingUri must not be null");
            Objects.requireNonNull(IwlanEventListener.this.mWfcEnabledUri, "WfcEnabledUri must not be null");
            boolean zEquals = IwlanEventListener.this.mCrossSimCallingUri.equals(uri);
            IwlanEventListener iwlanEventListener = IwlanEventListener.this;
            if (zEquals) {
                iwlanEventListener.notifyCurrentSetting(uri);
            } else if (iwlanEventListener.mWfcEnabledUri.equals(uri)) {
                IwlanEventListener.this.notifyCurrentSetting(uri);
            }
        }
    }

    class RadioInfoTelephonyCallback extends TelephonyCallback implements TelephonyCallback.CellInfoListener, TelephonyCallback.CallStateListener, TelephonyCallback.AllowedNetworkTypesListener {
        private RadioInfoTelephonyCallback() {
        }

        @Override // android.telephony.TelephonyCallback.CellInfoListener
        public void onCellInfoChanged(List list) {
            Log.d(IwlanEventListener.LOG_TAG, "Cellinfo changed");
            Iterator it = IwlanEventListener.mInstances.entrySet().iterator();
            while (it.hasNext()) {
                IwlanEventListener iwlanEventListener = (IwlanEventListener) ((Map.Entry) it.next()).getValue();
                if (iwlanEventListener != null) {
                    iwlanEventListener.updateHandlers(list);
                }
            }
        }

        @Override // android.telephony.TelephonyCallback.CallStateListener
        public void onCallStateChanged(int i) {
            Log.d(IwlanEventListener.LOG_TAG, "Call state changed to " + IwlanEventListener.this.callStateToString(i) + " for slot " + IwlanEventListener.this.mSlotId);
            IwlanEventListener iwlanEventListener = (IwlanEventListener) IwlanEventListener.mInstances.get(Integer.valueOf(IwlanEventListener.this.mSlotId));
            if (iwlanEventListener != null) {
                iwlanEventListener.updateHandlers(12, i);
            }
        }

        public void onAllowedNetworkTypesChanged(int i, long j) {
            IwlanEventListener iwlanEventListener;
            if (i == 0 && (iwlanEventListener = (IwlanEventListener) IwlanEventListener.mInstances.get(Integer.valueOf(IwlanEventListener.this.mSlotId))) != null) {
                iwlanEventListener.updateHandlers(13, j);
            }
        }
    }

    public static IwlanEventListener getInstance(final Context context, final int i) {
        return (IwlanEventListener) mInstances.computeIfAbsent(Integer.valueOf(i), new Function() { // from class: com.google.android.iwlan.IwlanEventListener$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return IwlanEventListener.m66$r8$lambda$Es4r_KHxb3__MNdctHecsotfyk(context, i, (Integer) obj);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$Es4r_K-Hxb3__MNdctHecsotfyk, reason: not valid java name */
    public static /* synthetic */ IwlanEventListener m66$r8$lambda$Es4r_KHxb3__MNdctHecsotfyk(Context context, int i, Integer num) {
        return new IwlanEventListener(context, i, new FeatureFlagsImpl());
    }

    public static void resetAllInstances() {
        mInstances.clear();
    }

    public synchronized void addEventListener(List list, Handler handler) {
        try {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                int iIntValue = ((Integer) it.next()).intValue();
                if (this.eventHandlers.contains(iIntValue)) {
                    ((Set) this.eventHandlers.get(iIntValue)).add(handler);
                } else {
                    HashSet hashSet = new HashSet();
                    hashSet.add(handler);
                    this.eventHandlers.append(iIntValue, hashSet);
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void removeEventListener(List list, Handler handler) {
        try {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                int iIntValue = ((Integer) it.next()).intValue();
                if (this.eventHandlers.contains(iIntValue)) {
                    Set set = (Set) this.eventHandlers.get(iIntValue);
                    set.remove(handler);
                    if (set.isEmpty()) {
                        this.eventHandlers.delete(iIntValue);
                    }
                }
            }
            if (this.eventHandlers.size() == 0) {
                mInstances.remove(Integer.valueOf(this.mSlotId), this);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void removeEventListener(Handler handler) {
        SparseArray sparseArray;
        int i = 0;
        while (true) {
            try {
                int size = this.eventHandlers.size();
                sparseArray = this.eventHandlers;
                if (i >= size) {
                    break;
                }
                Set set = (Set) sparseArray.valueAt(i);
                set.remove(handler);
                if (set.isEmpty()) {
                    SparseArray sparseArray2 = this.eventHandlers;
                    sparseArray2.delete(sparseArray2.keyAt(i));
                    i--;
                }
                i++;
            } catch (Throwable th) {
                throw th;
            }
        }
        if (sparseArray.size() == 0) {
            mInstances.remove(Integer.valueOf(this.mSlotId), this);
        }
    }

    public static synchronized void onBroadcastReceived(Intent intent) {
        try {
            String action = intent.getAction();
            int iHashCode = action.hashCode();
            int i = 4;
            if (iHashCode != -1875733435) {
                if (iHashCode != -1454123155) {
                    if (iHashCode == -1076576821 && action.equals("android.intent.action.AIRPLANE_MODE")) {
                        Boolean boolValueOf = Boolean.valueOf(intent.getBooleanExtra("state", false));
                        Boolean bool = sIsAirplaneModeOn;
                        if (bool == null || !bool.equals(boolValueOf)) {
                            sIsAirplaneModeOn = boolValueOf;
                            if (!boolValueOf.booleanValue()) {
                                i = 3;
                            }
                            Iterator it = mInstances.entrySet().iterator();
                            while (it.hasNext()) {
                                ((IwlanEventListener) ((Map.Entry) it.next()).getValue()).updateHandlers(i);
                            }
                        }
                    }
                } else if (action.equals("android.intent.action.SCREEN_ON")) {
                    mInstances.values().forEach(new Consumer() { // from class: com.google.android.iwlan.IwlanEventListener$$ExternalSyntheticLambda1
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((IwlanEventListener) obj).updateHandlers(14);
                        }
                    });
                }
            } else if (action.equals("android.net.wifi.WIFI_STATE_CHANGED") && intent.getIntExtra("wifi_state", 4) == 1) {
                Iterator it2 = mInstances.entrySet().iterator();
                while (it2.hasNext()) {
                    ((IwlanEventListener) ((Map.Entry) it2.next()).getValue()).updateHandlers(2);
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public static void onWifiConnected(WifiInfo wifiInfo) {
        if (wifiInfo == null) {
            Log.e(LOG_TAG, "wifiInfo is null");
            return;
        }
        String ssid = wifiInfo.getSSID();
        if (ssid.equals("<unknown ssid>")) {
            Log.e(LOG_TAG, "Could not get Wifi SSID");
            return;
        }
        if (!sWifiSSID.isEmpty() && !sWifiSSID.equals(ssid)) {
            Log.d(LOG_TAG, "Wifi SSID changed");
            Iterator it = mInstances.entrySet().iterator();
            while (it.hasNext()) {
                IwlanEventListener iwlanEventListener = (IwlanEventListener) ((Map.Entry) it.next()).getValue();
                if (iwlanEventListener != null) {
                    iwlanEventListener.updateHandlers(5);
                }
            }
        }
        sWifiSSID = ssid;
    }

    public static synchronized void onCarrierConfigChanged(Context context, int i, int i2, int i3) {
        getInstance(context, i).onCarrierConfigChanged(i2, i3);
    }

    public static int getUnthrottlingEvent(String str) {
        str.hashCode();
        switch (str) {
            case "WIFI_CALLING_ENABLE_EVENT":
                return 6;
            case "CROSS_SIM_CALLING_DISABLE_EVENT":
                return 9;
            case "APM_DISABLE_EVENT":
                return 3;
            case "PREFERRED_NETWORK_TYPE_CHANGED_EVENT":
                return 13;
            case "WIFI_DISABLE_EVENT":
                return 2;
            case "CARRIER_CONFIG_CHANGED_EVENT":
                return 1;
            case "CELLINFO_CHANGED_EVENT":
                return 11;
            case "CARRIER_CONFIG_UNKNOWN_CARRIER_EVENT":
                return 10;
            case "WIFI_CALLING_DISABLE_EVENT":
                return 7;
            case "APM_ENABLE_EVENT":
                return 4;
            case "WIFI_AP_CHANGED_EVENT":
                return 5;
            case "CROSS_SIM_CALLING_ENABLE_EVENT":
                return 8;
            default:
                return -1;
        }
    }

    IwlanEventListener(Context context, int i, FeatureFlags featureFlags) {
        this.mContext = context;
        this.mSlotId = i;
        this.SUB_TAG = IwlanEventListener.class.getSimpleName() + "[" + i + "]";
    }

    private void onCarrierConfigChanged(int i, int i2) {
        int i3;
        Log.d(this.SUB_TAG, "onCarrierConfigChanged");
        if (i != this.mSubId) {
            unregisterContentObserver();
            this.mSubId = i;
            registerContentObserver();
        }
        notifyCurrentSetting(this.mCrossSimCallingUri);
        notifyCurrentSetting(this.mWfcEnabledUri);
        if (i2 != -1) {
            registerTelephonyCallback();
            i3 = 1;
        } else {
            i3 = 10;
        }
        updateHandlers(i3);
    }

    void unregisterContentObserver() {
        if (this.mUserSettingContentObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mUserSettingContentObserver);
        }
        this.mCrossSimCallingUri = null;
        this.mWfcEnabledUri = null;
    }

    private void registerContentObserver() {
        if (this.mUserSettingContentObserver == null) {
            HandlerThread handlerThread = new HandlerThread(IwlanNetworkService.class.getSimpleName());
            handlerThread.start();
            this.mUserSettingContentObserver = new UserSettingContentObserver(new Handler(handlerThread.getLooper()));
        }
        if (this.mSubId == -1) {
            return;
        }
        ContentResolver contentResolver = this.mContext.getContentResolver();
        Uri uriWithAppendedPath = Uri.withAppendedPath(SubscriptionManager.CROSS_SIM_ENABLED_CONTENT_URI, String.valueOf(this.mSubId));
        this.mCrossSimCallingUri = uriWithAppendedPath;
        contentResolver.registerContentObserver(uriWithAppendedPath, true, this.mUserSettingContentObserver);
        Uri uriWithAppendedPath2 = Uri.withAppendedPath(SubscriptionManager.WFC_ENABLED_CONTENT_URI, String.valueOf(this.mSubId));
        this.mWfcEnabledUri = uriWithAppendedPath2;
        contentResolver.registerContentObserver(uriWithAppendedPath2, true, this.mUserSettingContentObserver);
    }

    void notifyCurrentSetting(Uri uri) {
        boolean zIsVoWiFiSettingEnabled;
        if (uri == null) {
            return;
        }
        String path = uri.getPath();
        int i = Integer.parseInt(path.substring(path.lastIndexOf(47) + 1));
        int slotIndex = SubscriptionManager.getSlotIndex(i);
        if (slotIndex == -1) {
            Log.e(this.SUB_TAG, "Invalid slot index: " + slotIndex);
            return;
        }
        if (uri.equals(this.mCrossSimCallingUri)) {
            getInstance(this.mContext, slotIndex).updateHandlers(IwlanHelper.isCrossSimCallingEnabled(this.mContext, slotIndex) ? 8 : 9);
            return;
        }
        if (uri.equals(this.mWfcEnabledUri)) {
            ImsManager imsManager = (ImsManager) this.mContext.getSystemService(ImsManager.class);
            if (imsManager == null) {
                Log.e(this.SUB_TAG, "Could not find  ImsManager");
                return;
            }
            ImsMmTelManager imsMmTelManager = imsManager.getImsMmTelManager(i);
            if (imsMmTelManager == null) {
                Log.e(this.SUB_TAG, "Could not find  ImsMmTelManager");
                return;
            }
            try {
                zIsVoWiFiSettingEnabled = imsMmTelManager.isVoWiFiSettingEnabled();
            } catch (IllegalArgumentException e) {
                Log.w(this.SUB_TAG, e.getMessage());
                zIsVoWiFiSettingEnabled = false;
            }
            getInstance(this.mContext, slotIndex).updateHandlers(zIsVoWiFiSettingEnabled ? 6 : 7);
            return;
        }
        Log.e(this.SUB_TAG, "Unknown Uri : " + uri);
    }

    void registerTelephonyCallback() {
        Log.d(this.SUB_TAG, "registerTelephonyCallback");
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        Objects.requireNonNull(telephonyManager);
        TelephonyManager telephonyManagerCreateForSubscriptionId = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId));
        this.mTelephonyCallback = new RadioInfoTelephonyCallback();
        telephonyManagerCreateForSubscriptionId.registerTelephonyCallback(new IwlanEventListener$$ExternalSyntheticLambda2(), this.mTelephonyCallback);
    }

    void setCrossSimCallingUri(Uri uri) {
        this.mCrossSimCallingUri = uri;
    }

    void setWfcEnabledUri(Uri uri) {
        this.mWfcEnabledUri = uri;
    }

    RadioInfoTelephonyCallback getTelephonyCallback() {
        return this.mTelephonyCallback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateHandlers(int i) {
        if (this.eventHandlers.contains(i)) {
            Log.d(this.SUB_TAG, "Updating handlers for the event: " + i);
            Iterator it = ((Set) this.eventHandlers.get(i)).iterator();
            while (it.hasNext()) {
                ((Handler) it.next()).obtainMessage(i, this.mSlotId, 0).sendToTarget();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateHandlers(List list) {
        if (this.eventHandlers.contains(11)) {
            Log.d(this.SUB_TAG, "Updating handlers for the event: 11");
            Iterator it = ((Set) this.eventHandlers.get(11)).iterator();
            while (it.hasNext()) {
                ((Handler) it.next()).obtainMessage(11, this.mSlotId, 0, list).sendToTarget();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateHandlers(int i, int i2) {
        if (this.eventHandlers.contains(i)) {
            Log.d(this.SUB_TAG, "Updating handlers for the event: " + i);
            Iterator it = ((Set) this.eventHandlers.get(i)).iterator();
            while (it.hasNext()) {
                ((Handler) it.next()).obtainMessage(i, this.mSlotId, i2).sendToTarget();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateHandlers(int i, long j) {
        if (this.eventHandlers.contains(i)) {
            Log.d(this.SUB_TAG, "Updating handlers for the event: " + i);
            Iterator it = ((Set) this.eventHandlers.get(i)).iterator();
            while (it.hasNext()) {
                ((Handler) it.next()).obtainMessage(i, this.mSlotId, 0, Long.valueOf(j)).sendToTarget();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String callStateToString(int i) {
        if (i == 0) {
            return "CALL_STATE_IDLE";
        }
        if (i == 1) {
            return "CALL_STATE_RINGING";
        }
        if (i == 2) {
            return "CALL_STATE_OFFHOOK";
        }
        return "Unknown Call State (" + i + ")";
    }
}
