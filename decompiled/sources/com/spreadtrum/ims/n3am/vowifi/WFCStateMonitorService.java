package com.spreadtrum.ims.n3am.vowifi;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.SystemProperties;
import android.util.Log;
import com.android.ims.ImsManager;
import com.spreadtrum.ims.n3am.util.Utils;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class WFCStateMonitorService extends Service {
    private static final String PROP_KEY_CP_VOWIFI = "persist.vendor.sys.single.imsstack";
    private static final String TAG = Utils.getTag(WFCStateMonitorService.class.getSimpleName());
    private static final ArrayList<Class<?>> sVoWiFiServices = new ArrayList<>();
    private boolean mRegisterReceiver = false;
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.n3am.vowifi.WFCStateMonitorService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Log.d(WFCStateMonitorService.TAG, "Receive the carrier config changed intent: " + intent.toString());
            if ("android.telephony.action.CARRIER_CONFIG_CHANGED".equals(intent.getAction())) {
                int phoneId = intent.getIntExtra("android.telephony.extra.SLOT_INDEX", -1);
                WFCStateMonitorService.this.checkWFCState(phoneId, false);
            }
        }
    };

    static {
        sVoWiFiServices.add(RequestResolver.class);
        sVoWiFiServices.add(PhoneStateMonitor.class);
        sVoWiFiServices.add(VideoStateNotifyService.class);
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        if (SystemProperties.getBoolean("persist.vendor.sys.single.imsstack", false)) {
            init(Utilities.isSupportDualVoWifi());
            Log.d(TAG, "WFCStateMonitorService create.");
        } else {
            Log.w(TAG, "As CP VoWifi disabled, needn't start vowifi monitor.");
            stopSelf();
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        clearReceiver();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    private synchronized void clearReceiver() {
        if (this.mRegisterReceiver && this.mReceiver != null) {
            unregisterReceiver(this.mReceiver);
            this.mReceiver = null;
        }
    }

    void init(boolean dualVoWiFiEnabled) {
        if (dualVoWiFiEnabled) {
            int phoneCount = Utils.getPhoneCount(this);
            for (int phoneId = 0; phoneId < phoneCount; phoneId++) {
                checkWFCState(phoneId, true);
            }
            return;
        }
        int primaryCard = Utils.getPrimaryCard(this);
        checkWFCState(primaryCard, true);
        Log.d(TAG, "Monitor the WFC mode for primary card: " + primaryCard);
    }

    synchronized void checkWFCState(int phoneId, boolean needMonitor) {
        boolean wfcEnabled = phoneId < 0 ? false : ImsManager.getInstance(this, phoneId).isWfcEnabledByPlatform();
        Log.d(TAG, "Check the WFC enabled: wfcEnabled[" + wfcEnabled + "] for the phone[" + phoneId + "]");
        if (wfcEnabled) {
            if (this.mRegisterReceiver && this.mReceiver != null) {
                unregisterReceiver(this.mReceiver);
                this.mReceiver = null;
            }
            for (Class<?> cls : sVoWiFiServices) {
                ComponentName comp = new ComponentName("com.spreadtrum.ims", cls.getName());
                startService(new Intent().setComponent(comp));
                Log.d(TAG, "Start service: " + cls.getSimpleName());
            }
        } else if (needMonitor && this.mReceiver != null && !this.mRegisterReceiver) {
            this.mRegisterReceiver = true;
            registerReceiver(this.mReceiver, new IntentFilter("android.telephony.action.CARRIER_CONFIG_CHANGED"));
        }
    }
}
