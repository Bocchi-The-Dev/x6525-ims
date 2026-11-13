package com.spreadtrum.ims.acs;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.util.Log;
import com.android.internal.util.ArrayUtils;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsController {
    private static final String LOG_TAG = "AcsController";
    private AcsProvisioningManager mAcsProvisioningManager;
    private boolean mCarrierConfigLoaded;
    private Context mContext;
    private int mPhoneId;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.acs.AcsController.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AcsController.this.log("onReceive action = " + intent.getAction());
            String action = intent.getAction();
            if ("android.intent.action.SIM_STATE_CHANGED".equals(action)) {
                AcsController.this.handleSimStateChanged(intent);
            } else if (action.equals("android.telephony.action.CARRIER_CONFIG_CHANGED")) {
                AcsController.this.handleCarrierConfigChanged(intent);
            } else if (action.equals(AcsProvisioningManager.ACTION_RETRY + AcsController.this.mPhoneId)) {
                AcsController.this.mAcsProvisioningManager.scheduleProvisioningOperation();
            }
        }
    };
    private boolean mSimLoaded;
    private boolean mSimSwap;
    private boolean mSupportAcs;

    public AcsController(Context context, int phoneId) {
        this.mPhoneId = phoneId;
        this.mContext = context;
        this.mAcsProvisioningManager = new AcsProvisioningManager(context, phoneId, this, true);
        this.mAcsProvisioningManager.initialize();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SIM_STATE_CHANGED");
        filter.addAction("android.telephony.action.CARRIER_CONFIG_CHANGED");
        filter.addAction(AcsProvisioningManager.ACTION_RETRY + this.mPhoneId);
        context.registerReceiver(this.mReceiver, filter, 4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCarrierConfigChanged(Intent intent) {
        int phoneId = intent.getIntExtra("android.telephony.extra.SLOT_INDEX", -1);
        if (this.mPhoneId != phoneId || intent.getBooleanExtra("android.telephony.extra.REBROADCAST_ON_UNLOCK", false)) {
            return;
        }
        int subId = intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", -1);
        if (SubscriptionManager.isValidSubscriptionId(subId)) {
            updateCarrierConfig();
        }
    }

    public void handleSimStateChanged(Intent intent) {
        log("handleSimStateChanged");
        int phoneId = intent.getIntExtra("phone", -1);
        log("phoneId = " + phoneId + " mPhoneId = " + this.mPhoneId);
        if (this.mPhoneId != phoneId) {
            return;
        }
        String simState = intent.getStringExtra("ss");
        log("simState = " + simState);
        if ("ABSENT".equals(simState)) {
            this.mSupportAcs = false;
            this.mSimLoaded = false;
            this.mCarrierConfigLoaded = false;
        } else if ("LOADED".equals(simState)) {
            this.mSimLoaded = true;
            if (isIccCardChanged()) {
                this.mSimSwap = true;
                getProvisioningIfNecessary(false);
            } else {
                this.mSimSwap = false;
            }
        }
    }

    public String getIccId() {
        SubscriptionManager subManager = SubscriptionManager.from(this.mContext);
        SubscriptionInfo subInfo = subManager.getActiveSubscriptionInfoForSimSlotIndex(this.mPhoneId);
        if (subInfo != null) {
            return subInfo.getIccId();
        }
        return null;
    }

    public boolean isIccCardChanged() {
        SharedPreferences preferences = this.mContext.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
        String lastIccId = preferences.getString(AcsUtils.ICC_ID + this.mPhoneId, null);
        String newIccId = getIccId();
        if (TextUtils.equals(lastIccId, newIccId)) {
            return false;
        }
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(AcsUtils.ICC_ID + this.mPhoneId, newIccId);
        editor.commit();
        return true;
    }

    public boolean isCarrierConfigApplied() {
        PersistableBundle b;
        int[] subIds = SubscriptionManager.getSubId(this.mPhoneId);
        if (ArrayUtils.isEmpty(subIds)) {
            log("unable to get SubId");
            return false;
        }
        int subId = subIds[0];
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (configManager == null || (b = configManager.getConfigForSubId(subId)) == null) {
            return false;
        }
        return CarrierConfigManager.isConfigForIdentifiedCarrier(b);
    }

    private void updateCarrierConfig() {
        if (!isCarrierConfigApplied()) {
            return;
        }
        this.mCarrierConfigLoaded = true;
        this.mSupportAcs = getCarrierConfigBoolean("use_acs_for_rcs_bool", false);
        getProvisioningIfNecessary(false);
    }

    public boolean getCarrierConfigBoolean(String tag, boolean value) {
        PersistableBundle b;
        int[] subIds = SubscriptionManager.getSubId(this.mPhoneId);
        if (ArrayUtils.isEmpty(subIds)) {
            log("unable to get SubId");
            return value;
        }
        int subId = subIds[0];
        CarrierConfigManager configManager = (CarrierConfigManager) this.mContext.getSystemService("carrier_config");
        if (configManager != null && (b = configManager.getConfigForSubId(subId)) != null) {
            return b.getBoolean(tag);
        }
        return value;
    }

    public void triggerReconfiguration() {
        getProvisioningIfNecessary(true);
    }

    private void getProvisioningIfNecessary(boolean forceRconfig) {
        log("getProvisioningIfNecessary mCarrierConfigLoaded " + this.mCarrierConfigLoaded + " and mSimLoaded = " + this.mSimLoaded + " and reconfig = " + forceRconfig + " and mSupportAcs = " + this.mSupportAcs);
        if (!this.mSupportAcs || !this.mCarrierConfigLoaded || !this.mSimLoaded) {
            return;
        }
        if (this.mSimSwap || forceRconfig) {
            this.mAcsProvisioningManager.scheduleProvisioningOperation();
        }
    }

    public void cancelRetryAlarm(Context context, PendingIntent intent) {
        log("Stop retry configuration update");
        AlarmManager am = (AlarmManager) context.getSystemService("alarm");
        am.cancel(intent);
    }

    public static void startRetryAlarm(Context context, PendingIntent intent, long delay) {
        AlarmManager am = (AlarmManager) context.getSystemService("alarm");
        am.setExact(0, System.currentTimeMillis() + delay, intent);
    }

    public int getServiceId() {
        return this.mPhoneId + 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String info) {
        Log.i(LOG_TAG, this + " [" + getServiceId() + "]:" + info);
    }
}
