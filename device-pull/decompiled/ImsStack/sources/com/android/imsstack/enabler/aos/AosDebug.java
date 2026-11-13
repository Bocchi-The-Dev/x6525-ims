package com.android.imsstack.enabler.aos;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.icu.text.SimpleDateFormat;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.CellSignalStrength;
import android.telephony.CellSignalStrengthCdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthNr;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.DataSpecificRegistrationInfo;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import android.telephony.TelephonyCallback;
import android.telephony.VopsSupportInfo;
import android.telephony.data.ApnSetting;
import android.widget.Toast;
import com.android.imsstack.R;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import com.android.imsstack.core.agents.ImsPhoneStateListener;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.core.carrier.CarrierInfo;
import com.android.imsstack.core.carrier.ImsCarrierResolver;
import com.android.imsstack.core.carrier.SimCarrierId;
import com.android.imsstack.test.DebugScreen;
import com.android.imsstack.util.ImsLog;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class AosDebug implements IAosDebug {
    static final int DEBUG_AIRPLANE_MODE_CHANGED = 1000;
    static final int DEBUG_NOTIFY_CAPABILITIES_UPDATED = 1008;
    static final int DEBUG_NOTIFY_DEREGISTERED = 1007;
    static final int DEBUG_NOTIFY_REGISTERED = 1006;
    static final int DEBUG_PRECISE_DATA_CONNECTION_CHANGED = 1005;
    static final int DEBUG_SERVICE_STATE_CHANGED = 1004;
    static final int DEBUG_SIGNALSTRENGTHS_CHANGED = 1002;
    static final int DEBUG_SUBSCRIPTION_CHANGED = 1001;
    static final int DEBUG_WIFI_CONNECTIVITY_CHANGED = 1003;
    IAosRegistration mAosRegistration;
    ConnectivityCallback mConnectivityCallback;
    Context mContext;
    DebugBroadcastReceiver mDebugBroadcastReceiver;
    IAosDebug.DebugData mDebugData;
    DebugHandler mHandler;
    DebugImsPhoneStateListener mImsPhoneStateListener;
    NativeStateListener mNativeStateListener;
    NotificationManager mNotificationManager;
    RegistrationListener mRegistrationListener;
    SignalStrengthsListener mSignalStrengthsListener;
    Sim.Listener mSimListener;
    private final int mSlotId;
    int mSubId = -1;
    String mOperator = "_";
    String mCountry = "_";

    public AosDebug(int i) {
        this.mSlotId = i;
    }

    public void init() {
        logi(this.mSlotId, "init");
        this.mContext = AppContext.getInstance();
        this.mNotificationManager = getNotificationManager();
        this.mDebugData = createDebugData();
        updateCarrierInfo();
        this.mHandler = createDebugHandler();
        NativeStateListener nativeStateListenerCreateNativeStateListener = createNativeStateListener();
        this.mNativeStateListener = nativeStateListenerCreateNativeStateListener;
        nativeStateListenerCreateNativeStateListener.register();
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.enabler.aos.AosDebug.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_SUBSCRIPTION_CHANGED).sendToTarget();
            }
        };
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
        IAosRegistration aosRegistration = AosFactory.getInstance().getAosRegistration(this.mSlotId);
        this.mAosRegistration = aosRegistration;
        if (aosRegistration != null) {
            RegistrationListener registrationListenerCreateRegistrationListener = createRegistrationListener();
            this.mRegistrationListener = registrationListenerCreateRegistrationListener;
            this.mAosRegistration.addListener(registrationListenerCreateRegistrationListener);
        }
        DebugBroadcastReceiver debugBroadcastReceiverCreateDebugBroadcastReceiver = createDebugBroadcastReceiver();
        this.mDebugBroadcastReceiver = debugBroadcastReceiverCreateDebugBroadcastReceiver;
        debugBroadcastReceiverCreateDebugBroadcastReceiver.register();
        int subId = MSimUtils.getSubId(this.mSlotId);
        this.mSubId = subId;
        this.mDebugData.putInt(IAosDebug.DebugKey.SUB_ID, subId);
        SignalStrengthsListener signalStrengthsListenerCreateSignalStrengthsListener = createSignalStrengthsListener();
        this.mSignalStrengthsListener = signalStrengthsListenerCreateSignalStrengthsListener;
        signalStrengthsListenerCreateSignalStrengthsListener.register();
        ConnectivityCallback connectivityCallbackCreateConnectivityCallback = createConnectivityCallback();
        this.mConnectivityCallback = connectivityCallbackCreateConnectivityCallback;
        connectivityCallbackCreateConnectivityCallback.register();
        DebugImsPhoneStateListener debugImsPhoneStateListenerCreateDebugImsPhoneStateListener = createDebugImsPhoneStateListener();
        this.mImsPhoneStateListener = debugImsPhoneStateListenerCreateDebugImsPhoneStateListener;
        debugImsPhoneStateListenerCreateDebugImsPhoneStateListener.setListener();
    }

    public void cleanup() {
        logi(this.mSlotId, "cleanup");
        DebugImsPhoneStateListener debugImsPhoneStateListener = this.mImsPhoneStateListener;
        if (debugImsPhoneStateListener != null) {
            debugImsPhoneStateListener.removeListener();
            this.mImsPhoneStateListener = null;
        }
        ConnectivityCallback connectivityCallback = this.mConnectivityCallback;
        if (connectivityCallback != null) {
            connectivityCallback.unregister();
            this.mConnectivityCallback = null;
        }
        SignalStrengthsListener signalStrengthsListener = this.mSignalStrengthsListener;
        if (signalStrengthsListener != null) {
            signalStrengthsListener.unregister();
            this.mSignalStrengthsListener = null;
        }
        DebugBroadcastReceiver debugBroadcastReceiver = this.mDebugBroadcastReceiver;
        if (debugBroadcastReceiver != null) {
            debugBroadcastReceiver.unregister();
            this.mDebugBroadcastReceiver = null;
        }
        IAosRegistration iAosRegistration = this.mAosRegistration;
        if (iAosRegistration != null) {
            RegistrationListener registrationListener = this.mRegistrationListener;
            if (registrationListener != null) {
                iAosRegistration.removeListener(registrationListener);
                this.mRegistrationListener = null;
            }
            this.mAosRegistration = null;
        }
        if (this.mSimListener != null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            if (simInterface != null) {
                simInterface.removeListener(this.mSimListener);
            }
            this.mSimListener = null;
        }
        NativeStateListener nativeStateListener = this.mNativeStateListener;
        if (nativeStateListener != null) {
            nativeStateListener.unregister();
            this.mNativeStateListener = null;
        }
        DebugHandler debugHandler = this.mHandler;
        if (debugHandler != null) {
            debugHandler.removeCallbacksAndMessages(null);
            this.mHandler.getLooper().quit();
            this.mHandler = null;
        }
        this.mDebugData = null;
        this.mNotificationManager = null;
        this.mContext = null;
    }

    @Override // com.android.imsstack.enabler.aos.IAosDebug
    public void showOrDismissNotification(Activity activity) {
        boolean zIsDebugScreenEnabled = isDebugScreenEnabled();
        logi(this.mSlotId, "showOrDismissNotification - is enabled: " + zIsDebugScreenEnabled);
        if (!zIsDebugScreenEnabled) {
            dismissNotification();
        } else if (activity == null || checkPermission()) {
            createNotificationChannel();
            sendNotification();
        } else {
            requestPermission(activity);
        }
    }

    boolean isDebugScreenEnabled() {
        return ImsPrivateProperties.Persistent.getBoolean("test_debug_screen_enabled", this.mSlotId);
    }

    private void dismissNotification() {
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(this.mSlotId);
            this.mNotificationManager.deleteNotificationChannel("notification_channel_id_debug" + this.mSlotId);
        }
    }

    @Override // com.android.imsstack.enabler.aos.IAosDebug
    public void notifyPermissionsResult(int i, String[] strArr, int[] iArr, Activity activity) {
        logi(this.mSlotId, "notifyPermissionsResult");
        if (i != 1 || iArr.length <= 0) {
            return;
        }
        if (iArr[0] == 0) {
            handlePermissionGranted();
        } else {
            handlePermissionDenied(activity);
        }
    }

    private void handlePermissionGranted() {
        createNotificationChannel();
        sendNotification();
    }

    void handlePermissionDenied(Activity activity) {
        Toast.makeText(activity, "Notification permission was denied!", 0).show();
        ImsPrivateProperties.Persistent.setBoolean("test_debug_screen_enabled", false, this.mSlotId);
    }

    @Override // com.android.imsstack.enabler.aos.IAosDebug
    public String getDebugMessage() {
        StringBuilder sb = new StringBuilder(512);
        appendMessage(sb, "Last Update Time", getCurrentTime() + "\n");
        appendMessage(sb, "SlotId/SubId", this.mSlotId + "/" + this.mDebugData.get(IAosDebug.DebugKey.SUB_ID));
        appendMessage(sb, "Operator/Country", this.mOperator + "/" + this.mCountry);
        boolean zEquals = "REGISTERED".equals(this.mDebugData.get(IAosDebug.DebugKey.REGISTER));
        IAosDebug.DebugData debugData = this.mDebugData;
        if (zEquals) {
            appendMessage(sb, "IMS Status", "REGISTERED(" + debugData.get(IAosDebug.DebugKey.REGISTER_TIME) + ")");
            appendMessage(sb, "Registered FeatureTag", this.mDebugData.get(IAosDebug.DebugKey.FEATURES));
        } else {
            appendMessage(sb, "IMS Status", "DEREGISTERED(" + debugData.get(IAosDebug.DebugKey.DEREGISTER_TIME) + ")");
            appendMessage(sb, "Deregistered Reason", this.mDebugData.get(IAosDebug.DebugKey.DEREGISTER_REASON));
        }
        appendMessage(sb, "Registered Network", this.mDebugData.get(IAosDebug.DebugKey.REGISTERED_NETWORK_TYPE));
        appendMessage(sb, "Capabilities", "");
        sb.append(this.mDebugData.get(IAosDebug.DebugKey.CAPABILITIES));
        sb.append("\n");
        sb.append(" # Data Connection #\n");
        String str = this.mDebugData.get(IAosDebug.DebugKey.DATA_CONNECTION_STATE);
        appendMessage(sb, "Connection State", str);
        if (!str.equals(getDataStateToString(0)) && !str.equals("_")) {
            appendMessage(sb, "Network Type", this.mDebugData.get(IAosDebug.DebugKey.NETWORK_TYPE));
            appendMessage(sb, "IP Addresses", "");
            sb.append(" -");
            sb.append(this.mDebugData.get(IAosDebug.DebugKey.IP_ADDRESSES));
            sb.append("\n");
            appendMessage(sb, "Interface Name", this.mDebugData.get(IAosDebug.DebugKey.INTERFACE_NAME));
            appendMessage(sb, "MTU", this.mDebugData.get(IAosDebug.DebugKey.MTU));
            appendMessage(sb, "APN Name/Entry", this.mDebugData.get(IAosDebug.DebugKey.APN_NAME) + "/" + this.mDebugData.get(IAosDebug.DebugKey.APN_ENTRY_NAME));
            appendMessage(sb, "APN Types", this.mDebugData.get(IAosDebug.DebugKey.APN_TYPES));
            appendMessage(sb, "P-CSCF", this.mDebugData.get(IAosDebug.DebugKey.PCSCF_ADDRESSES));
            appendMessage(sb, "Reg State (Voice/Data)", this.mDebugData.get(IAosDebug.DebugKey.SERVICE_STATE) + "/" + this.mDebugData.get(IAosDebug.DebugKey.DATA_REG_STATE));
            String str2 = this.mDebugData.get(IAosDebug.DebugKey.CELLULAR_DATA_RAT);
            if (str2.equals(getNetworkTypeToString(13))) {
                appendMessage(sb, "LTE Attach Type", this.mDebugData.get(IAosDebug.DebugKey.LTE_ATTACH_TYPE));
            }
            appendMessage(sb, "Roaming State", this.mDebugData.get(IAosDebug.DebugKey.ROAMING_STATE));
            appendMessage(sb, "Roaming Type(Voice/Data)", this.mDebugData.get(IAosDebug.DebugKey.VOICE_ROAMING_TYPE) + "/" + this.mDebugData.get(IAosDebug.DebugKey.DATA_ROAMING_TYPE));
            appendMessage(sb, "RAT (Voice/Data)", this.mDebugData.get(IAosDebug.DebugKey.VOICE_RAT) + "/" + str2);
            appendMessage(sb, "Network Operator", this.mDebugData.get(IAosDebug.DebugKey.NETWORK_OPERATOR) + "(" + this.mDebugData.get(IAosDebug.DebugKey.NETWORK_OPERATOR_NUMERIC) + ")");
            appendMessage(sb, "VOPS", this.mDebugData.get(IAosDebug.DebugKey.NETWORK_SUPPORT_VOPS));
            appendMessage(sb, "EMCBS", this.mDebugData.get(IAosDebug.DebugKey.NETWORK_SUPPORT_EMCBS));
            StringBuilder sb2 = new StringBuilder();
            String str3 = this.mDebugData.get(IAosDebug.DebugKey.UTRAN_LEVEL);
            String str4 = this.mDebugData.get(IAosDebug.DebugKey.UTRAN_DBM);
            String str5 = this.mDebugData.get(IAosDebug.DebugKey.EUTRAN_RSRP);
            String str6 = this.mDebugData.get(IAosDebug.DebugKey.EUTRAN_RSRQ);
            String str7 = this.mDebugData.get(IAosDebug.DebugKey.NGRAN_SSRSRP);
            String str8 = this.mDebugData.get(IAosDebug.DebugKey.NGRAN_SSRSRQ);
            if (!str3.equals("_") || !str4.equals("_")) {
                appendMessage(sb2, " -UTRAN(Level/dbm)", str3 + " / " + str4 + " dBm");
            }
            if (!str5.equals("_") || !str6.equals("_")) {
                appendMessage(sb2, " -EUTRN(RSRP/RSRQ)", str5 + " dBm/" + str6 + " dB");
            }
            if (!str7.equals("_") || !str8.equals("_")) {
                appendMessage(sb2, " -NGRAN(SSRSRP/SSRSRQ)", str7 + " dBm/" + str8 + " dB");
            }
            if (sb2.length() > 0) {
                sb.append(" Signal Strength\n");
                sb.append((CharSequence) sb2);
            }
        }
        sb.append("\n# WiFi #\n");
        String str9 = this.mDebugData.get(IAosDebug.DebugKey.WIFI_CONNECTION_STATE);
        appendMessage(sb, "Connection State", str9);
        if (str9.equals("CONNECTED")) {
            appendMessage(sb, "Addresses", this.mDebugData.get(IAosDebug.DebugKey.WIFI_ADDRESSES));
            appendMessage(sb, "Interface name", this.mDebugData.get(IAosDebug.DebugKey.WIFI_INTERFACE_NAME));
            appendMessage(sb, "RSSI", this.mDebugData.get(IAosDebug.DebugKey.WIFI_RSSI));
            appendMessage(sb, "BSSID/SSID", this.mDebugData.get(IAosDebug.DebugKey.WIFI_BSSID) + "/" + this.mDebugData.get(IAosDebug.DebugKey.WIFI_SSID));
            appendMessage(sb, "MAC Address", this.mDebugData.get(IAosDebug.DebugKey.WIFI_MAC_ADDRESS));
        }
        return sb.toString();
    }

    private void appendMessage(StringBuilder sb, String str, String str2) {
        sb.append(" ");
        sb.append(str);
        sb.append(": ");
        sb.append(str2);
        sb.append("\n");
    }

    void updateCarrierInfo() {
        SimCarrierId carrierId = getCarrierId();
        if (carrierId != null) {
            ImsCarrierResolver.Carrier carrierFromCarrierId = ImsCarrierResolver.getCarrierFromCarrierId(carrierId);
            this.mOperator = carrierFromCarrierId.getOperator();
            this.mCountry = carrierFromCarrierId.getCountry();
        }
    }

    boolean checkPermission() {
        return this.mContext.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
    }

    private void createNotificationChannel() {
        if (this.mNotificationManager != null) {
            NotificationChannel notificationChannel = new NotificationChannel("notification_channel_id_debug" + this.mSlotId, "Register Notification", 4);
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(-65536);
            notificationChannel.enableVibration(true);
            notificationChannel.setDescription("ImsStack debug channel");
            this.mNotificationManager.createNotificationChannel(notificationChannel);
        }
    }

    void sendNotification() {
        if (this.mNotificationManager != null) {
            Notification.Builder notificationBuilder = getNotificationBuilder();
            this.mNotificationManager.notify(this.mSlotId, notificationBuilder.build());
        }
    }

    Notification.Builder getNotificationBuilder() {
        String str;
        updateCarrierInfo();
        Intent intent = new Intent(this.mContext, (Class<?>) DebugScreen.class);
        intent.setFlags(67108864);
        intent.putExtra("SLOT_ID", this.mSlotId);
        PendingIntent activity = PendingIntent.getActivity(this.mContext, this.mSlotId, intent, 201326592);
        if (this.mDebugData.get(IAosDebug.DebugKey.REGISTER).equals("REGISTERED")) {
            str = "REGISTERED-" + this.mDebugData.get(IAosDebug.DebugKey.REGISTERED_NETWORK_TYPE) + "\n" + this.mDebugData.get(IAosDebug.DebugKey.FEATURES);
        } else {
            str = "DEREGISTERED";
        }
        return new Notification.Builder(this.mContext, "notification_channel_id_debug" + this.mSlotId).setContentTitle("[" + (this.mSlotId + 1) + "]" + this.mOperator + "/" + this.mCountry).setContentText(str).setSmallIcon(R.drawable.ic_notification_ims).setOngoing(true).setContentIntent(activity);
    }

    void requestPermission(Activity activity) {
        if (activity != null) {
            activity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    String getCurrentTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Long.valueOf(System.currentTimeMillis()));
    }

    String getCapabilitiesListToString(IAosRegistration.CapabilityPairs capabilityPairs) {
        if (capabilityPairs == null) {
            return "_";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry entry : capabilityPairs.getCapabilities().entrySet()) {
            sb.append("  -");
            sb.append(((IAosRegistrationListener.NetworkType) entry.getKey()).toString());
            sb.append(": ");
            sb.append(IAosRegistrationListener.Capability.toString(((Integer) entry.getValue()).intValue()));
            sb.append("\n");
        }
        return sb.toString();
    }

    private void updateNetworkType(IAosRegistrationListener.NetworkType networkType) {
        this.mDebugData.put(IAosDebug.DebugKey.REGISTERED_NETWORK_TYPE, networkType.toString());
    }

    void updateRegisteredData(IAosRegistrationListener.NetworkType networkType, int i) {
        this.mDebugData.put(IAosDebug.DebugKey.REGISTER, "REGISTERED");
        this.mDebugData.put(IAosDebug.DebugKey.REGISTER_TIME, getCurrentTime());
        updateNetworkType(networkType);
        this.mDebugData.put(IAosDebug.DebugKey.FEATURES, IAosRegistrationListener.FeatureTagMask.toString(i));
        showOrDismissNotification(null);
    }

    void updateDeregisterData(IAosRegistrationListener.NetworkType networkType, int i) {
        this.mDebugData.put(IAosDebug.DebugKey.REGISTER, "DEREGISTERED");
        this.mDebugData.put(IAosDebug.DebugKey.DEREGISTER_TIME, getCurrentTime());
        updateNetworkType(networkType);
        this.mDebugData.put(IAosDebug.DebugKey.FEATURES, IAosRegistrationListener.FeatureTagMask.toString(0));
        this.mDebugData.put(IAosDebug.DebugKey.DEREGISTER_REASON, IAosRegistrationListener.ReasonCode.of(i).toString());
        showOrDismissNotification(null);
    }

    void selfCheckDebugNotification() {
        logi(this.mSlotId, "selfCheckDebugNotification");
        showOrDismissNotification(null);
    }

    void updateSubscription() {
        int subId;
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null || !simInterface.isSimLoadCompleted() || this.mSubId == (subId = simInterface.getSubId())) {
            return;
        }
        this.mSubId = subId;
        logd(this.mSlotId, "updateSubscription :: subId=" + subId);
        this.mDebugData.putInt(IAosDebug.DebugKey.SUB_ID, this.mSubId);
        this.mSignalStrengthsListener.unregister();
        this.mSignalStrengthsListener.register();
    }

    void updateSignalStrengthData(CellSignalStrength cellSignalStrength, int i) {
        if (i == 2) {
            IAosDebug.DebugData debugData = this.mDebugData;
            IAosDebug.DebugKey debugKey = IAosDebug.DebugKey.UTRAN_LEVEL;
            debugData.put(debugKey, getSignalStrength(debugKey, cellSignalStrength));
            IAosDebug.DebugData debugData2 = this.mDebugData;
            IAosDebug.DebugKey debugKey2 = IAosDebug.DebugKey.UTRAN_DBM;
            debugData2.put(debugKey2, getSignalStrength(debugKey2, cellSignalStrength));
            return;
        }
        if (i == 3) {
            IAosDebug.DebugData debugData3 = this.mDebugData;
            IAosDebug.DebugKey debugKey3 = IAosDebug.DebugKey.EUTRAN_RSRP;
            debugData3.put(debugKey3, getSignalStrength(debugKey3, cellSignalStrength));
            IAosDebug.DebugData debugData4 = this.mDebugData;
            IAosDebug.DebugKey debugKey4 = IAosDebug.DebugKey.EUTRAN_RSRQ;
            debugData4.put(debugKey4, getSignalStrength(debugKey4, cellSignalStrength));
            return;
        }
        if (i == 6) {
            IAosDebug.DebugData debugData5 = this.mDebugData;
            IAosDebug.DebugKey debugKey5 = IAosDebug.DebugKey.NGRAN_SSRSRP;
            debugData5.put(debugKey5, getSignalStrength(debugKey5, cellSignalStrength));
            IAosDebug.DebugData debugData6 = this.mDebugData;
            IAosDebug.DebugKey debugKey6 = IAosDebug.DebugKey.NGRAN_SSRSRQ;
            debugData6.put(debugKey6, getSignalStrength(debugKey6, cellSignalStrength));
            return;
        }
        logd(this.mSlotId, "Network = " + i + " not handled.");
    }

    private String getSignalStrength(IAosDebug.DebugKey debugKey, CellSignalStrength cellSignalStrength) {
        int ssRsrq;
        IAosDebug.DebugKey debugKey2;
        IAosDebug.DebugKey debugKey3;
        IAosDebug.DebugKey debugKey4;
        if ((cellSignalStrength instanceof CellSignalStrengthWcdma) && (debugKey == (debugKey4 = IAosDebug.DebugKey.UTRAN_LEVEL) || debugKey == IAosDebug.DebugKey.UTRAN_DBM)) {
            ssRsrq = debugKey == debugKey4 ? ((CellSignalStrengthWcdma) cellSignalStrength).getLevel() : cellSignalStrength.getDbm();
        } else if ((cellSignalStrength instanceof CellSignalStrengthLte) && (debugKey == (debugKey3 = IAosDebug.DebugKey.EUTRAN_RSRP) || debugKey == IAosDebug.DebugKey.EUTRAN_RSRQ)) {
            if (debugKey == debugKey3) {
                ssRsrq = ((CellSignalStrengthLte) cellSignalStrength).getRsrp();
            } else {
                ssRsrq = ((CellSignalStrengthLte) cellSignalStrength).getRsrq();
            }
        } else if (!(cellSignalStrength instanceof CellSignalStrengthNr) || (debugKey != (debugKey2 = IAosDebug.DebugKey.NGRAN_SSRSRP) && debugKey != IAosDebug.DebugKey.NGRAN_SSRSRQ)) {
            ssRsrq = Integer.MAX_VALUE;
        } else if (debugKey == debugKey2) {
            ssRsrq = ((CellSignalStrengthNr) cellSignalStrength).getSsRsrp();
        } else {
            ssRsrq = ((CellSignalStrengthNr) cellSignalStrength).getSsRsrq();
        }
        return ssRsrq != Integer.MAX_VALUE ? String.valueOf(ssRsrq) : "_";
    }

    void updateServiceState(int i) {
        String str;
        if (i == 0) {
            str = "In Service";
        } else if (i == 1) {
            str = "Out of Service";
        } else if (i == 2) {
            str = "Emergency call only";
        } else if (i == 3) {
            str = "Radio off";
        } else {
            str = "_";
        }
        this.mDebugData.put(IAosDebug.DebugKey.SERVICE_STATE, str);
    }

    void updateVoiceRat(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        this.mDebugData.put(IAosDebug.DebugKey.VOICE_RAT, getNetworkTypeToString(networkRegistrationInfo == null ? 0 : networkRegistrationInfo.getAccessNetworkTechnology()));
    }

    void updateDataRegState(ServiceState serviceState) {
        String str;
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 2);
        NetworkRegistrationInfo networkRegistrationInfo2 = serviceState.getNetworkRegistrationInfo(2, 1);
        int networkRegistrationState = 0;
        if (networkRegistrationInfo == null || !networkRegistrationInfo.isNetworkRegistered()) {
            if (networkRegistrationInfo2 != null) {
                networkRegistrationState = networkRegistrationInfo2.getNetworkRegistrationState();
            }
        } else if (networkRegistrationInfo2 != null && !networkRegistrationInfo2.isNetworkRegistered()) {
            networkRegistrationState = networkRegistrationInfo.getNetworkRegistrationState();
        } else if (networkRegistrationInfo2 != null) {
            networkRegistrationState = networkRegistrationInfo2.getNetworkRegistrationState();
        }
        if (serviceState.getState() == 3) {
            str = "Radio off";
        } else if (networkRegistrationState == 1 || networkRegistrationState == 5) {
            str = "In Service";
        } else if (networkRegistrationInfo2 != null && networkRegistrationInfo2.isEmergencyEnabled()) {
            str = "Emergency call only";
        } else {
            str = "_";
        }
        this.mDebugData.put(IAosDebug.DebugKey.DATA_REG_STATE, str);
    }

    void updateCellularDataRat() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        this.mDebugData.put(IAosDebug.DebugKey.CELLULAR_DATA_RAT, getNetworkTypeToString(telephonyInterface != null ? telephonyInterface.getNetworkType() : 0));
    }

    void updateNetworkOperator(ServiceState serviceState) {
        this.mDebugData.put(IAosDebug.DebugKey.NETWORK_OPERATOR, serviceState.getOperatorAlphaLong());
    }

    void updateOperatorNumeric(ServiceState serviceState) {
        this.mDebugData.put(IAosDebug.DebugKey.NETWORK_OPERATOR_NUMERIC, serviceState.getOperatorNumeric());
    }

    void updateRoamingState(ServiceState serviceState) {
        this.mDebugData.put(IAosDebug.DebugKey.ROAMING_STATE, serviceState.getRoaming() ? "Roaming" : "Not Roaming");
    }

    void updateVoiceRoamingType(ServiceState serviceState) {
        String roamingTypeToString;
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        IAosDebug.DebugData debugData = this.mDebugData;
        IAosDebug.DebugKey debugKey = IAosDebug.DebugKey.VOICE_ROAMING_TYPE;
        if (networkRegistrationInfo == null) {
            roamingTypeToString = getRoamingTypeToString(0);
        } else {
            roamingTypeToString = getRoamingTypeToString(networkRegistrationInfo.getRoamingType());
        }
        debugData.put(debugKey, roamingTypeToString);
    }

    void updateDataRoamingType(ServiceState serviceState) {
        String roamingTypeToString;
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        IAosDebug.DebugData debugData = this.mDebugData;
        IAosDebug.DebugKey debugKey = IAosDebug.DebugKey.DATA_ROAMING_TYPE;
        if (networkRegistrationInfo == null) {
            roamingTypeToString = getRoamingTypeToString(0);
        } else {
            roamingTypeToString = getRoamingTypeToString(networkRegistrationInfo.getRoamingType());
        }
        debugData.put(debugKey, roamingTypeToString);
    }

    void updateNetworkFeature(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo == null) {
            this.mDebugData.put(IAosDebug.DebugKey.NETWORK_SUPPORT_VOPS, "_");
            this.mDebugData.put(IAosDebug.DebugKey.NETWORK_SUPPORT_EMCBS, "_");
            this.mDebugData.put(IAosDebug.DebugKey.LTE_ATTACH_TYPE, "_");
            return;
        }
        DataSpecificRegistrationInfo dataSpecificInfo = networkRegistrationInfo.getDataSpecificInfo();
        if (dataSpecificInfo != null) {
            VopsSupportInfo vopsSupportInfo = dataSpecificInfo.getVopsSupportInfo();
            if (vopsSupportInfo != null) {
                this.mDebugData.put(IAosDebug.DebugKey.NETWORK_SUPPORT_VOPS, vopsSupportInfo.isVopsSupported() ? "Support" : "Not Support");
                this.mDebugData.put(IAosDebug.DebugKey.NETWORK_SUPPORT_EMCBS, vopsSupportInfo.isEmergencyServiceSupported() ? "Support" : "Not Support");
            }
            this.mDebugData.put(IAosDebug.DebugKey.LTE_ATTACH_TYPE, dataSpecificInfo.getLteAttachResultType() == 2 ? "Combined" : "EPS Only");
        }
    }

    void updatePreciseDataConnectionState(PreciseDataConnectionState preciseDataConnectionState) {
        String apnTypesToString;
        String entryName;
        String string;
        String interfaceName;
        String strValueOf;
        this.mDebugData.put(IAosDebug.DebugKey.DATA_CONNECTION_STATE, getDataStateToString(preciseDataConnectionState.getState()));
        this.mDebugData.put(IAosDebug.DebugKey.NETWORK_TYPE, getNetworkTypeToString(preciseDataConnectionState.getNetworkType()));
        ApnSetting apnSetting = preciseDataConnectionState.getApnSetting();
        String string2 = "_";
        this.mDebugData.put(IAosDebug.DebugKey.APN_NAME, apnSetting != null ? apnSetting.getApnName() : "_");
        IAosDebug.DebugData debugData = this.mDebugData;
        IAosDebug.DebugKey debugKey = IAosDebug.DebugKey.APN_TYPES;
        if (apnSetting == null) {
            apnTypesToString = "_";
        } else {
            apnTypesToString = getApnTypesToString(apnSetting.getApnTypeBitmask());
        }
        debugData.put(debugKey, apnTypesToString);
        IAosDebug.DebugData debugData2 = this.mDebugData;
        IAosDebug.DebugKey debugKey2 = IAosDebug.DebugKey.APN_ENTRY_NAME;
        if (apnSetting == null) {
            entryName = "_";
        } else {
            entryName = apnSetting.getEntryName();
        }
        debugData2.put(debugKey2, entryName);
        LinkProperties linkProperties = preciseDataConnectionState.getLinkProperties();
        IAosDebug.DebugData debugData3 = this.mDebugData;
        IAosDebug.DebugKey debugKey3 = IAosDebug.DebugKey.IP_ADDRESSES;
        if (linkProperties == null) {
            string = "_";
        } else {
            string = linkProperties.getAddresses().toString();
        }
        debugData3.put(debugKey3, string);
        IAosDebug.DebugData debugData4 = this.mDebugData;
        IAosDebug.DebugKey debugKey4 = IAosDebug.DebugKey.INTERFACE_NAME;
        if (linkProperties == null) {
            interfaceName = "_";
        } else {
            interfaceName = linkProperties.getInterfaceName();
        }
        debugData4.put(debugKey4, interfaceName);
        IAosDebug.DebugData debugData5 = this.mDebugData;
        IAosDebug.DebugKey debugKey5 = IAosDebug.DebugKey.MTU;
        if (linkProperties == null) {
            strValueOf = "_";
        } else {
            strValueOf = String.valueOf(linkProperties.getMtu());
        }
        debugData5.put(debugKey5, strValueOf);
        IAosDebug.DebugData debugData6 = this.mDebugData;
        IAosDebug.DebugKey debugKey6 = IAosDebug.DebugKey.PCSCF_ADDRESSES;
        if (linkProperties != null) {
            string2 = linkProperties.getPcscfServers().toString();
        }
        debugData6.put(debugKey6, string2);
    }

    private String getApnTypesToString(int i) {
        StringBuilder sb = new StringBuilder("[");
        String[] strArr = {"DEFAULT", "MMS", "SUPL", "IMS", "EMERGENCY", "XCAP", "RCS"};
        int[] iArr = {17, 2, 4, 64, 512, 2048, 32768};
        for (int i2 = 0; i2 < 7; i2++) {
            if ((iArr[i2] & i) != 0) {
                sb.append(" ");
                sb.append(strArr[i2]);
                sb.append(" ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    static String getNetworkTypeToString(int i) {
        if (i == 1) {
            return "GPRS";
        }
        if (i == 2) {
            return "EDGE";
        }
        if (i == 3) {
            return "UMTS";
        }
        if (i != 13) {
            switch (i) {
                case 8:
                    return "HSDPA";
                case 9:
                    return "HSUPA";
                case 10:
                    return "HSPA";
                default:
                    switch (i) {
                        case 15:
                            return "HSPA+";
                        case 16:
                            return "GSM";
                        case 17:
                            return "TD_SCDMA";
                        case 18:
                            return "IWLAN";
                        case 19:
                            return "LTE_CA";
                        case 20:
                            return "NR";
                        default:
                            return "_";
                    }
            }
        }
        return "LTE";
    }

    static String getDataStateToString(int i) {
        if (i == 0) {
            return "DISCONNECTED";
        }
        if (i == 1) {
            return "CONNECTING";
        }
        if (i == 2) {
            return "CONNECTED";
        }
        if (i == 3) {
            return "SUSPENDED";
        }
        if (i == 4) {
            return "DISCONNECTING";
        }
        if (i == 5) {
            return "HANDOVER IN PROGRESS";
        }
        return "_";
    }

    static String getRoamingTypeToString(int i) {
        if (i == 0) {
            return "Not Roaming";
        }
        if (i == 2) {
            return "Domestic";
        }
        if (i == 3) {
            return "International";
        }
        return "_";
    }

    int getAccessNetworkType(CellSignalStrength cellSignalStrength) {
        if (cellSignalStrength instanceof CellSignalStrengthNr) {
            return 6;
        }
        if (cellSignalStrength instanceof CellSignalStrengthLte) {
            return 3;
        }
        if (cellSignalStrength instanceof CellSignalStrengthWcdma) {
            return 2;
        }
        if (cellSignalStrength instanceof CellSignalStrengthCdma) {
            return 4;
        }
        return cellSignalStrength instanceof CellSignalStrengthGsm ? 1 : 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(int i, String str) {
        ImsLog.i(i, "[Debug] " + str);
    }

    private static void logd(int i, String str) {
        ImsLog.d(i, "[Debug] " + str);
    }

    NotificationManager getNotificationManager() {
        return (NotificationManager) this.mContext.getSystemService(NotificationManager.class);
    }

    SimCarrierId getCarrierId() {
        return CarrierInfo.getInstance().getCarrierId(this.mSlotId);
    }

    WifiInfo getWifiInfo(NetworkCapabilities networkCapabilities) {
        return (WifiInfo) networkCapabilities.getTransportInfo();
    }

    IAosDebug.DebugData createDebugData() {
        return new IAosDebug.DebugData();
    }

    DebugHandler createDebugHandler() {
        HandlerThread handlerThread = new HandlerThread(AosDebug.class.getName());
        handlerThread.start();
        return new DebugHandler(handlerThread.getLooper());
    }

    NativeStateListener createNativeStateListener() {
        return new NativeStateListener();
    }

    RegistrationListener createRegistrationListener() {
        return new RegistrationListener();
    }

    DebugBroadcastReceiver createDebugBroadcastReceiver() {
        return new DebugBroadcastReceiver();
    }

    SignalStrengthsListener createSignalStrengthsListener() {
        return new SignalStrengthsListener();
    }

    ConnectivityCallback createConnectivityCallback() {
        return new ConnectivityCallback();
    }

    DebugImsPhoneStateListener createDebugImsPhoneStateListener() {
        return new DebugImsPhoneStateListener();
    }

    int getSlotId(int i) {
        return MSimUtils.getSlotId(i);
    }

    class NativeStateListener implements NativeStateInterface.Listener {
        NativeStateListener() {
        }

        @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
        public void onNativeServiceReady() {
            AosDebug.logi(AosDebug.this.mSlotId, "NativeState: service ready.");
            AosDebug.this.selfCheckDebugNotification();
        }

        public void register() {
            NativeStateInterface nativeStateInterface = getNativeStateInterface();
            if (nativeStateInterface != null) {
                nativeStateInterface.addListener(this);
            }
        }

        public void unregister() {
            NativeStateInterface nativeStateInterface = getNativeStateInterface();
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this);
            }
        }

        private NativeStateInterface getNativeStateInterface() {
            return (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, AosDebug.this.mSlotId);
        }
    }

    class DebugImsPhoneStateListener implements ImsPhoneStateListener {
        private IPhoneStateNotifier mNotifier;
        private PhoneStateInterface mPhoneState;

        DebugImsPhoneStateListener() {
        }

        public void removeListener() {
            IPhoneStateNotifier iPhoneStateNotifier = this.mNotifier;
            if (iPhoneStateNotifier != null) {
                PhoneStateInterface phoneStateInterface = this.mPhoneState;
                if (phoneStateInterface != null) {
                    phoneStateInterface.removeNotifier(iPhoneStateNotifier);
                }
                this.mNotifier.setListener(null);
                this.mNotifier = null;
                this.mPhoneState = null;
            }
        }

        public void setListener() {
            PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, AosDebug.this.mSlotId);
            this.mPhoneState = phoneStateInterface;
            if (phoneStateInterface != null) {
                IPhoneStateNotifier iPhoneStateNotifierCreateNotifier = phoneStateInterface.createNotifier(this, AosDebug.this.mHandler.getLooper());
                this.mNotifier = iPhoneStateNotifierCreateNotifier;
                iPhoneStateNotifierCreateNotifier.setEvents(65);
                this.mPhoneState.addNotifier(this.mNotifier);
            }
        }

        @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
        public void onServiceStateChanged(ServiceState serviceState) {
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_SERVICE_STATE_CHANGED, serviceState).sendToTarget();
        }

        @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
        public void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_PRECISE_DATA_CONNECTION_CHANGED, preciseDataConnectionState).sendToTarget();
        }
    }

    class ConnectivityCallback extends ConnectivityManager.NetworkCallback {
        private boolean mIsConnected = false;
        private LinkProperties mLinkProperties;
        private NetworkCapabilities mNetworkCapabilities;

        ConnectivityCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            this.mIsConnected = true;
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_WIFI_CONNECTIVITY_CHANGED, network).sendToTarget();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_WIFI_CONNECTIVITY_CHANGED, null).sendToTarget();
            ImsLog.i("Wifi#onLost: network=" + network);
            removeConnectivityInfo();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            this.mLinkProperties = linkProperties;
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_WIFI_CONNECTIVITY_CHANGED, network).sendToTarget();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            this.mNetworkCapabilities = networkCapabilities;
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_WIFI_CONNECTIVITY_CHANGED, network).sendToTarget();
        }

        public LinkProperties getLinkProperties() {
            return this.mLinkProperties;
        }

        public NetworkCapabilities getNetworkCapabilities() {
            return this.mNetworkCapabilities;
        }

        public boolean isConnected() {
            return this.mIsConnected;
        }

        private void removeConnectivityInfo() {
            this.mIsConnected = false;
            this.mLinkProperties = null;
            this.mNetworkCapabilities = null;
        }

        public void register() {
            ((SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class)).registerNetworkCallback(new NetworkRequest.Builder().addTransportType(1).addCapability(12).build(), this, AosDebug.this.mHandler);
        }

        public void unregister() {
            ((SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class)).unregisterNetworkCallback(this);
        }
    }

    class SignalStrengthsListener extends TelephonyCallback implements TelephonyCallback.SignalStrengthsListener {
        SignalStrengthsListener() {
        }

        @Override // android.telephony.TelephonyCallback.SignalStrengthsListener
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_SIGNALSTRENGTHS_CHANGED, signalStrength).sendToTarget();
        }

        public void register() {
            int i = AosDebug.this.mSubId;
            if (i == -1) {
                return;
            }
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(i);
            final DebugHandler debugHandler = AosDebug.this.mHandler;
            Objects.requireNonNull(debugHandler);
            telephonyManagerProxy.registerTelephonyCallback(new Executor() { // from class: com.android.imsstack.enabler.aos.AosDebug$SignalStrengthsListener$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Executor
                public final void execute(Runnable runnable) {
                    debugHandler.post(runnable);
                }
            }, this);
        }

        public void unregister() {
            AppContext.getTelephonyManagerProxy(AosDebug.this.mSubId).unregisterTelephonyCallback(this);
        }
    }

    class DebugBroadcastReceiver extends BroadcastReceiver {
        public DebugBroadcastReceiver() {
        }

        public void register() {
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, new IntentFilter("android.intent.action.AIRPLANE_MODE"), AosDebug.this.mHandler);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            AosDebug.logi(AosDebug.this.mSlotId, ImsLog.lastSubString(action, "."));
            if ("android.intent.action.AIRPLANE_MODE".equals(action)) {
                Message.obtain(AosDebug.this.mHandler, 1000, intent).sendToTarget();
            }
        }
    }

    class RegistrationListener implements IAosRegistrationListener {
        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyAssociatedUriChanged(Uri[] uriArr) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdateFailed(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistering(int i) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyImsFeatureChanged(int i, IAosRegistrationListener.NetworkType networkType, int i2) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegEventStateChanged(int i, Set set) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistering(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyTechnologyChangeFailed(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str) {
        }

        RegistrationListener() {
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyRegistered(int i, IAosRegistrationListener.NetworkType networkType, int i2, Set set) {
            AosDebug.logi(AosDebug.this.mSlotId, "notifyRegistered - regType:" + i + ", networkType:" + networkType + ", featureTagBits:" + i2 + ", featureTags:" + set);
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_NOTIFY_REGISTERED, networkType.getValue(), i2).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyDeregistered(int i, IAosRegistrationListener.NetworkType networkType, IAosRegistrationListener.ReasonCode reasonCode, String str, int i2) {
            AosDebug.logi(AosDebug.this.mSlotId, "notifyDeregistered - regType:" + i + ", networkType:" + networkType + ", reason:" + reasonCode.toString() + "message:" + str + ", dataFailCause:" + i2);
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_NOTIFY_DEREGISTERED, networkType.getValue(), reasonCode.getValue()).sendToTarget();
        }

        @Override // com.android.imsstack.enabler.aos.IAosRegistrationListener
        public void notifyCapabilitiesUpdated(IAosRegistration.CapabilityPairs capabilityPairs) {
            Message.obtain(AosDebug.this.mHandler, AosDebug.DEBUG_NOTIFY_CAPABILITIES_UPDATED, capabilityPairs).sendToTarget();
        }
    }

    final class DebugHandler extends Handler {
        private DebugHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message != null) {
                AosDebug.logi(AosDebug.this.mSlotId, "handleMessage :: msg= " + message.what);
                switch (message.what) {
                    case 1000:
                        handleAirplaneModeChanged(message);
                        break;
                    case AosDebug.DEBUG_SUBSCRIPTION_CHANGED /* 1001 */:
                        handleSubscriptionChanged();
                        break;
                    case AosDebug.DEBUG_SIGNALSTRENGTHS_CHANGED /* 1002 */:
                        handleSignalStrengthsChanged(message);
                        break;
                    case AosDebug.DEBUG_WIFI_CONNECTIVITY_CHANGED /* 1003 */:
                        handleWifiConnectivityChanged(message);
                        break;
                    case AosDebug.DEBUG_SERVICE_STATE_CHANGED /* 1004 */:
                        handleServiceStateChanged(message);
                        break;
                    case AosDebug.DEBUG_PRECISE_DATA_CONNECTION_CHANGED /* 1005 */:
                        handlePreciseDataConnectionChanged(message);
                        break;
                    case AosDebug.DEBUG_NOTIFY_REGISTERED /* 1006 */:
                        handleNotifyRegistered(message);
                        break;
                    case AosDebug.DEBUG_NOTIFY_DEREGISTERED /* 1007 */:
                        handleNotifyDeregistered(message);
                        break;
                    case AosDebug.DEBUG_NOTIFY_CAPABILITIES_UPDATED /* 1008 */:
                        handleNotifyCapabilitiesUpdated(message);
                        break;
                }
            }
        }

        private void handleAirplaneModeChanged(Message message) {
            if (((Intent) message.obj).getBooleanExtra("state", false)) {
                AosDebug.this.mDebugData.clear();
            }
        }

        private void handleSubscriptionChanged() {
            AosDebug.this.updateSubscription();
            AosDebug.this.updateCarrierInfo();
            AosDebug.this.selfCheckDebugNotification();
        }

        private void handleSignalStrengthsChanged(Message message) {
            for (CellSignalStrength cellSignalStrength : ((SignalStrength) message.obj).getCellSignalStrengths()) {
                AosDebug aosDebug = AosDebug.this;
                aosDebug.updateSignalStrengthData(cellSignalStrength, aosDebug.getAccessNetworkType(cellSignalStrength));
            }
        }

        protected void handleWifiConnectivityChanged(Message message) {
            String interfaceName;
            String ssid;
            if (message == null || !AosDebug.this.mConnectivityCallback.isConnected()) {
                clearWifiConnectivityData();
                return;
            }
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_CONNECTION_STATE, "CONNECTED");
            LinkProperties linkProperties = AosDebug.this.mConnectivityCallback.getLinkProperties();
            String string = linkProperties != null ? linkProperties.getAddresses().toString() : "_";
            if (linkProperties == null) {
                interfaceName = "_";
            } else {
                interfaceName = linkProperties.getInterfaceName();
            }
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_ADDRESSES, string);
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_INTERFACE_NAME, interfaceName);
            NetworkCapabilities networkCapabilities = AosDebug.this.mConnectivityCallback.getNetworkCapabilities();
            if (networkCapabilities != null) {
                WifiInfo wifiInfo = AosDebug.this.getWifiInfo(networkCapabilities);
                int rssi = wifiInfo != null ? wifiInfo.getRssi() : -127;
                String macAddress = "";
                String bssid = wifiInfo != null ? wifiInfo.getBSSID() : "";
                if (wifiInfo == null) {
                    ssid = "";
                } else {
                    ssid = wifiInfo.getSSID();
                }
                if (wifiInfo != null) {
                    macAddress = wifiInfo.getMacAddress();
                }
                AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_RSSI, rssi + " dBm");
                IAosDebug.DebugData debugData = AosDebug.this.mDebugData;
                IAosDebug.DebugKey debugKey = IAosDebug.DebugKey.WIFI_BSSID;
                if (bssid.length() == 0) {
                    bssid = "_";
                }
                debugData.put(debugKey, bssid);
                IAosDebug.DebugData debugData2 = AosDebug.this.mDebugData;
                IAosDebug.DebugKey debugKey2 = IAosDebug.DebugKey.WIFI_SSID;
                if (ssid.length() == 0) {
                    ssid = "_";
                }
                debugData2.put(debugKey2, ssid);
                AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_MAC_ADDRESS, macAddress.length() != 0 ? macAddress : "_");
            }
        }

        private void clearWifiConnectivityData() {
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_CONNECTION_STATE, "DISCONNECTED");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_ADDRESSES, "_");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_INTERFACE_NAME, "_");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_RSSI, "-127 dBm");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_BSSID, "_");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_SSID, "_");
            AosDebug.this.mDebugData.put(IAosDebug.DebugKey.WIFI_MAC_ADDRESS, "_");
        }

        private void handleServiceStateChanged(Message message) {
            ServiceState serviceState = (ServiceState) message.obj;
            AosDebug.this.updateServiceState(serviceState.getState());
            AosDebug.this.updateVoiceRat(serviceState);
            AosDebug.this.updateDataRegState(serviceState);
            AosDebug.this.updateCellularDataRat();
            AosDebug.this.updateNetworkOperator(serviceState);
            AosDebug.this.updateOperatorNumeric(serviceState);
            AosDebug.this.updateRoamingState(serviceState);
            AosDebug.this.updateVoiceRoamingType(serviceState);
            AosDebug.this.updateDataRoamingType(serviceState);
            AosDebug.this.updateNetworkFeature(serviceState);
        }

        private void handlePreciseDataConnectionChanged(Message message) {
            AosDebug.this.updatePreciseDataConnectionState((PreciseDataConnectionState) message.obj);
        }

        private void handleNotifyRegistered(Message message) {
            AosDebug.this.updateRegisteredData(IAosRegistrationListener.NetworkType.of(message.arg1), message.arg2);
        }

        private void handleNotifyDeregistered(Message message) {
            AosDebug.this.updateDeregisterData(IAosRegistrationListener.NetworkType.of(message.arg1), message.arg2);
        }

        private void handleNotifyCapabilitiesUpdated(Message message) {
            AosDebug aosDebug = AosDebug.this;
            aosDebug.mDebugData.put(IAosDebug.DebugKey.CAPABILITIES, aosDebug.getCapabilitiesListToString((IAosRegistration.CapabilityPairs) message.obj));
        }
    }
}
