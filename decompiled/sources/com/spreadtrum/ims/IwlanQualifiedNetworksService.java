package com.spreadtrum.ims;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.data.QualifiedNetworksService;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.internal.IImsRegisterListener;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.IIwlanMmsActionListener;
import com.android.ims.internal.IVoWiFiAvailabilityCallback;
import com.android.ims.internal.ImsManagerEx;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IwlanQualifiedNetworksService extends QualifiedNetworksService {
    private static final boolean DBG = true;
    private static final int EVENT_ON_IWLAN_AVAILABLE = 1001;
    private static final int EVENT_ON_IWLAN_MMS_STATE_CHANGED = 1004;
    private static final int EVENT_ON_IWLAN_REGISTER_STATE_CHANGED = 1003;
    private static final int EVENT_ON_IWLAN_UNAVAILABLE = 1002;
    private static final String TAG = IwlanQualifiedNetworksService.class.getSimpleName();
    private IImsServiceEx mIImsServiceEx;
    private boolean mIsImsListenerRegistered;
    public boolean[] mIsIwlanAvailable;
    public boolean[] mIsIwlanRegistered;
    public boolean[] mIsMmsRetrySend;
    private TelephonyManager mTelephonyManager;
    private final QualifiedNetworksServiceHandler mHandler = new QualifiedNetworksServiceHandler(this);
    public SparseArray<IwlanNetworkAvailabilityProvider> mIwlanProviderArray = new SparseArray<>();
    private int mPhoneCount = 2;
    private BroadcastReceiver mImsIntentReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.IwlanQualifiedNetworksService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            IwlanQualifiedNetworksService.this.tryRegisterImsListener();
        }
    };
    private IVoWiFiAvailabilityCallback.Stub mImsListenerBinder = new IVoWiFiAvailabilityCallback.Stub() { // from class: com.spreadtrum.ims.IwlanQualifiedNetworksService.2
        @Override // com.android.ims.internal.IVoWiFiAvailabilityCallback
        public void onVoWiFiAvailable(int slotId) {
            if (!SubscriptionManager.isValidSlotIndex(slotId)) {
                IwlanQualifiedNetworksService.this.log("onVoWiFiAvailable, invalid slotId:" + slotId);
                return;
            }
            boolean isVoWiFiRegistered = IwlanQualifiedNetworksService.this.isVoWiFiRegisteredForPhone(slotId);
            IwlanQualifiedNetworksService.this.log("onVoWiFiAvailable, slot:" + slotId + " isVoWiFiRegistered:" + isVoWiFiRegistered);
            if (!IwlanQualifiedNetworksService.this.mIsIwlanAvailable[slotId]) {
                IwlanQualifiedNetworksService.this.mIsIwlanAvailable[slotId] = true;
                IwlanQualifiedNetworksService.this.mHandler.sendMessage(IwlanQualifiedNetworksService.this.mHandler.obtainMessage(1001, slotId, -1));
            }
        }

        @Override // com.android.ims.internal.IVoWiFiAvailabilityCallback
        public void onVoWiFiUnavailable(int slotId) {
            if (!SubscriptionManager.isValidSlotIndex(slotId)) {
                IwlanQualifiedNetworksService.this.log("onVoWiFiAvailable, invalid slotId:" + slotId);
                return;
            }
            boolean isVoWiFiRegistered = IwlanQualifiedNetworksService.this.isVoWiFiRegisteredForPhone(slotId);
            if (IwlanQualifiedNetworksService.this.mIsIwlanAvailable[slotId]) {
                IwlanQualifiedNetworksService.this.log("onVoWiFiUnavailable, slot:" + slotId + " isVoWiFiRegistered:" + isVoWiFiRegistered);
                IwlanQualifiedNetworksService.this.mIsIwlanAvailable[slotId] = false;
                IwlanQualifiedNetworksService.this.mHandler.sendMessage(IwlanQualifiedNetworksService.this.mHandler.obtainMessage(1002, slotId, -1));
            }
        }
    };
    private IImsRegisterListener.Stub mImsRegisterListenerBinder = new IImsRegisterListener.Stub() { // from class: com.spreadtrum.ims.IwlanQualifiedNetworksService.3
        @Override // com.android.ims.internal.IImsRegisterListener
        public void imsRegisterStateChange(boolean isRegistered) {
            for (int i = 0; i < IwlanQualifiedNetworksService.this.mPhoneCount; i++) {
                boolean isVoWifiRegistered = IwlanQualifiedNetworksService.this.isVoWiFiRegisteredForPhone(i);
                if (IwlanQualifiedNetworksService.this.mIsIwlanRegistered[i] != isVoWifiRegistered) {
                    IwlanQualifiedNetworksService.this.log("imsRegisterStateChange, slot:" + i + " vowifi:" + isVoWifiRegistered);
                    IwlanQualifiedNetworksService.this.mIsIwlanRegistered[i] = isVoWifiRegistered;
                    IwlanQualifiedNetworksService.this.mHandler.sendMessage(IwlanQualifiedNetworksService.this.mHandler.obtainMessage(1003, i, -1));
                }
            }
        }
    };
    private IIwlanMmsActionListener.Stub mIwlanMmsStateListenerBinder = new IIwlanMmsActionListener.Stub() { // from class: com.spreadtrum.ims.IwlanQualifiedNetworksService.4
        @Override // com.android.ims.internal.IIwlanMmsActionListener
        public void onMmsTransportStateChange(int slot, boolean isRetrySend) {
            if (!SubscriptionManager.isValidSlotIndex(slot)) {
                IwlanQualifiedNetworksService.this.log("onMmsTransportStateChange with invalid slotId " + slot);
                return;
            }
            IwlanQualifiedNetworksService.this.log("onMmsTransportStateChange, slot:" + slot + " isRetrySend:" + isRetrySend);
            IwlanQualifiedNetworksService.this.mIsMmsRetrySend[slot] = isRetrySend;
            IwlanQualifiedNetworksService.this.mHandler.sendMessage(IwlanQualifiedNetworksService.this.mHandler.obtainMessage(1004, slot, -1));
        }
    };

    public void onCreate() {
        log("IWLAN Qualified Networks Service onCreate.");
        super.onCreate();
        this.mTelephonyManager = (TelephonyManager) getApplicationContext().getSystemService("phone");
        this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        this.mIsIwlanAvailable = new boolean[this.mPhoneCount];
        this.mIsIwlanRegistered = new boolean[this.mPhoneCount];
        this.mIsMmsRetrySend = new boolean[this.mPhoneCount];
        for (int i = 0; i < this.mPhoneCount; i++) {
            this.mIwlanProviderArray.put(i, new IwlanNetworkAvailabilityProvider(i));
            this.mIsIwlanAvailable[i] = false;
        }
        tryRegisterImsListener();
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.android.ims.IMS_SERVICE_UP");
        getApplicationContext().registerReceiver(this.mImsIntentReceiver, filter);
    }

    public IBinder onBind(Intent intent) {
        if (intent != null && intent.hasCategory("com.unisoc.ims.tests")) {
            log("onBind for test");
        }
        return super.onBind(intent);
    }

    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    public void onDestroy() {
        super.onDestroy();
        tryUnregisterImsListener();
        getApplicationContext().unregisterReceiver(this.mImsIntentReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void tryRegisterImsListener() {
        try {
            this.mIImsServiceEx = ImsManagerEx.getIImsServiceEx();
            if (this.mIImsServiceEx != null) {
                try {
                    if (!this.mIsImsListenerRegistered) {
                        this.mIsImsListenerRegistered = true;
                        this.mIImsServiceEx.registerforVoWiFiAvailabilityChanged(this.mImsListenerBinder);
                        this.mIImsServiceEx.registerforImsRegisterStateChanged(this.mImsRegisterListenerBinder);
                        this.mIImsServiceEx.registerIwlanMmsActionListener(this.mIwlanMmsStateListenerBinder);
                    }
                } catch (RemoteException e) {
                    Log.e(TAG, "regiseterforImsException: " + e);
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    private synchronized void tryUnregisterImsListener() {
        try {
            if (this.mIsImsListenerRegistered) {
                this.mIsImsListenerRegistered = false;
                this.mIImsServiceEx.unregisterVoWiFiAvailabilityChanged(this.mImsListenerBinder);
                this.mIImsServiceEx.unregisterforImsRegisterStateChanged(this.mImsRegisterListenerBinder);
                this.mIImsServiceEx.unregisterIwlanMmsActionListener(this.mIwlanMmsStateListenerBinder);
            }
        } catch (RemoteException e) {
            Log.e(TAG, "finalize: " + e);
        }
    }

    public boolean isVoWiFiRegisteredForPhone(int phoneId) {
        boolean zEndsWith;
        String voWifiState = SystemProperties.get("gsm.sys.vowifi.state");
        if (voWifiState == null) {
            return false;
        }
        if (phoneId == 0) {
            zEndsWith = voWifiState.startsWith("1");
        } else {
            zEndsWith = phoneId == 1 ? voWifiState.endsWith(",1") : false;
        }
        boolean isVoWifiRegistered = zEndsWith;
        return isVoWifiRegistered;
    }

    private static class QualifiedNetworksServiceHandler extends Handler {
        WeakReference<IwlanQualifiedNetworksService> IwlanQualifiedNetworksServiceWR;

        QualifiedNetworksServiceHandler(IwlanQualifiedNetworksService outerIwlanQualifiedNetworksService) {
            this.IwlanQualifiedNetworksServiceWR = new WeakReference<>(outerIwlanQualifiedNetworksService);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            IwlanQualifiedNetworksService iwlanQualifiedNetworksService = this.IwlanQualifiedNetworksServiceWR.get();
            if (iwlanQualifiedNetworksService == null) {
                Log.e(IwlanQualifiedNetworksService.TAG, "handleMessage->outer reference is null. msg drop:" + message.what);
            }
            iwlanQualifiedNetworksService.log("handleMessage:" + message.what);
            switch (message.what) {
                case 1001:
                case 1002:
                    iwlanQualifiedNetworksService.notifyIwlanQualifiedNetworkChanged(message.arg1);
                    break;
                case 1003:
                    int slotIndex = message.arg1;
                    iwlanQualifiedNetworksService.notifyIwlanQualifiedNetworkChanged(slotIndex);
                    iwlanQualifiedNetworksService.notifyMmsQualifiedNetworkChanged(slotIndex);
                    break;
                case 1004:
                    iwlanQualifiedNetworksService.notifyMmsQualifiedNetworkChanged(message.arg1);
                    break;
            }
        }
    }

    public void notifyIwlanQualifiedNetworkChanged(int slot) {
        IwlanNetworkAvailabilityProvider provider = this.mIwlanProviderArray.get(new Integer(slot).intValue());
        if (provider == null) {
            log("NotifyIwlanQualifiedNetworkChanged this is null provider, slotId:" + slot);
            return;
        }
        List<Integer> qualifiedNetworkTypes = new ArrayList<>();
        if (this.mIsIwlanAvailable[slot]) {
            qualifiedNetworkTypes.add(5);
            provider.updateQualifiedNetworkTypes(64, qualifiedNetworkTypes);
        } else {
            qualifiedNetworkTypes.add(3);
            provider.updateQualifiedNetworkTypes(64, qualifiedNetworkTypes);
        }
    }

    public void notifyMmsQualifiedNetworkChanged(int slot) {
        IwlanNetworkAvailabilityProvider provider = this.mIwlanProviderArray.get(new Integer(slot).intValue());
        if (provider == null) {
            log("null Provider:" + slot);
            return;
        }
        List<Integer> qualifiedNetworkTypes = new ArrayList<>();
        if (this.mIsIwlanRegistered[slot] && !this.mIsMmsRetrySend[slot] && isSupportVoWifiMms(slot)) {
            log("notifyMmsQualifiedNetworkChanged with wlan mms");
            qualifiedNetworkTypes.add(5);
        } else {
            log("notifyMmsQualifiedNetworkChanged with wwan mms");
            qualifiedNetworkTypes.add(3);
        }
        provider.updateQualifiedNetworkTypes(2, qualifiedNetworkTypes);
    }

    private synchronized boolean isSupportVoWifiMms(int slotId) throws RemoteException {
        boolean isSuportVoWifiMms;
        isSuportVoWifiMms = false;
        this.mIImsServiceEx = ImsManagerEx.getIImsServiceEx();
        if (this.mIImsServiceEx != null) {
            try {
                isSuportVoWifiMms = this.mIImsServiceEx.isSupportVoWifiMms(slotId);
            } catch (RemoteException e) {
                log("isSupportVoWifiMms: " + e);
            }
        }
        return isSuportVoWifiMms;
    }

    public QualifiedNetworksService.NetworkAvailabilityProvider onCreateNetworkAvailabilityProvider(int slotIndex) {
        log("onCreateNetworkAvailabilityProvider for slot " + slotIndex);
        if (SubscriptionManager.isValidSlotIndex(slotIndex)) {
            return this.mIwlanProviderArray.get(slotIndex);
        }
        return null;
    }

    public class IwlanNetworkAvailabilityProvider extends QualifiedNetworksService.NetworkAvailabilityProvider {
        public IwlanNetworkAvailabilityProvider(int slotIndex) {
            super(IwlanQualifiedNetworksService.this, slotIndex);
        }

        public void close() {
            IwlanQualifiedNetworksService.this.log("IwlanNetworkAvailabilityProvider close, slot:" + getSlotIndex());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void log(String s) {
        Log.d(TAG, s);
    }
}
