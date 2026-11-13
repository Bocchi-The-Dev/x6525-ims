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
import android.telephony.NetworkRegistrationInfo;
import android.telephony.NetworkService;
import android.telephony.NetworkServiceCallback;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.ImsManager;
import com.android.ims.internal.IImsRegisterListener;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.ImsManagerEx;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IwlanNetworkService extends NetworkService {
    private static final int IWLAN_REGISTRATION_STATE_CHANGED = 1001;
    private static final String TAG = IwlanNetworkService.class.getSimpleName();
    private IImsServiceEx mIImsServiceEx;
    private boolean mIsImsListenerRegistered;
    private boolean[] mIsIwlanRegistered;
    private TelephonyManager mTelephonyManager;
    private final NetworkServiceHandler mHandler = new NetworkServiceHandler(this);
    private SparseArray<IwlanNetworkServiceProvider> mIwlanProviderArray = new SparseArray<>();
    private int mPhoneCount = 2;
    private BroadcastReceiver mImsIntentReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.IwlanNetworkService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            IwlanNetworkService.this.tryRegisterImsListener();
        }
    };
    private IImsRegisterListener.Stub mImsListenerBinder = new IImsRegisterListener.Stub() { // from class: com.spreadtrum.ims.IwlanNetworkService.2
        @Override // com.android.ims.internal.IImsRegisterListener
        public void imsRegisterStateChange(boolean isRegistered) {
            for (int i = 0; i < IwlanNetworkService.this.mPhoneCount; i++) {
                boolean isVoWifiRegistered = IwlanNetworkService.this.isVoWiFiRegisteredForPhone(i);
                if (IwlanNetworkService.this.mIsIwlanRegistered[i] != isVoWifiRegistered) {
                    IwlanNetworkService.this.log("imsRegisterStateChange, slot:" + i + " vowifi:" + isVoWifiRegistered);
                    IwlanNetworkService.this.mIsIwlanRegistered[i] = isVoWifiRegistered;
                    IwlanNetworkService.this.mHandler.sendMessage(IwlanNetworkService.this.mHandler.obtainMessage(1001, i, -1));
                }
            }
        }
    };

    public void onCreate() {
        log("IWLAN Service onCreate.");
        super.onCreate();
        this.mTelephonyManager = (TelephonyManager) getApplicationContext().getSystemService("phone");
        this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        this.mIsIwlanRegistered = new boolean[this.mPhoneCount];
        for (int i = 0; i < this.mPhoneCount; i++) {
            this.mIwlanProviderArray.put(i, new IwlanNetworkServiceProvider(i));
            this.mIsIwlanRegistered[i] = false;
        }
        tryRegisterImsListener();
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.android.ims.IMS_SERVICE_UP");
        getApplicationContext().registerReceiver(this.mImsIntentReceiver, filter);
    }

    class IwlanNetworkServiceProvider extends NetworkService.NetworkServiceProvider {
        ImsManager mImsManager;

        public IwlanNetworkServiceProvider(int slotIndex) {
            super(IwlanNetworkService.this, slotIndex);
            this.mImsManager = ImsManager.getInstance(IwlanNetworkService.this.getApplicationContext(), slotIndex);
        }

        public void requestNetworkRegistrationInfo(int domain, NetworkServiceCallback callback) {
            int i;
            IwlanNetworkService.this.log("requestNetworkRegistrationInfo,domain:" + domain + " callback:" + callback);
            List<Integer> availableServices = new ArrayList<>();
            int i2 = 1;
            availableServices.add(1);
            availableServices.add(3);
            availableServices.add(5);
            if (this.mImsManager != null && this.mImsManager.isVtEnabledByUser() && this.mImsManager.isVtEnabledByPlatform()) {
                availableServices.add(4);
            }
            NetworkRegistrationInfo.Builder transportType = new NetworkRegistrationInfo.Builder().setTransportType(2);
            if (IwlanNetworkService.this.mIsIwlanRegistered[getSlotIndex()]) {
                i = 18;
            } else {
                i = 0;
            }
            NetworkRegistrationInfo.Builder availableServices2 = transportType.setAccessNetworkTechnology(i).setAvailableServices(availableServices);
            if (!IwlanNetworkService.this.mIsIwlanRegistered[getSlotIndex()]) {
                i2 = 0;
            }
            NetworkRegistrationInfo info = availableServices2.setRegistrationState(i2).setDomain(2).build();
            callback.onRequestNetworkRegistrationInfoComplete(0, info);
        }

        public void close() {
            IwlanNetworkService.this.log("Provider:" + getSlotIndex() + " close!");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void tryRegisterImsListener() {
        try {
            this.mIImsServiceEx = ImsManagerEx.getIImsServiceEx();
            if (this.mIImsServiceEx != null) {
                try {
                    if (!this.mIsImsListenerRegistered) {
                        this.mIsImsListenerRegistered = true;
                        this.mIImsServiceEx.registerforImsRegisterStateChanged(this.mImsListenerBinder);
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
                this.mIImsServiceEx.unregisterforImsRegisterStateChanged(this.mImsListenerBinder);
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

    private static class NetworkServiceHandler extends Handler {
        WeakReference<IwlanNetworkService> IwlanNetworkServiceWR;

        NetworkServiceHandler(IwlanNetworkService outerIwlanNetworkService) {
            this.IwlanNetworkServiceWR = new WeakReference<>(outerIwlanNetworkService);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            IwlanNetworkService iwlanNetworkService = this.IwlanNetworkServiceWR.get();
            if (iwlanNetworkService == null) {
                Log.e(IwlanNetworkService.TAG, "handleMessage->outer reference is null. msg drop:" + message.what);
            }
            iwlanNetworkService.log("handleMessage:" + message.what);
            switch (message.what) {
                case 1001:
                    int slotIndex = message.arg1;
                    iwlanNetworkService.notifyVoWiFiRegistrationChanged(slotIndex);
                    break;
            }
        }
    }

    public void notifyVoWiFiRegistrationChanged(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= this.mPhoneCount) {
            log("notifyVoWiFiRegistrationChanged, invalid slotIndex:" + slotIndex);
            return;
        }
        log("notifyVoWiFiRegistrationChanged, valid slotIndex:" + slotIndex);
        IwlanNetworkServiceProvider provider = this.mIwlanProviderArray.get(slotIndex);
        provider.notifyNetworkRegistrationInfoChanged();
    }

    public NetworkService.NetworkServiceProvider onCreateNetworkServiceProvider(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= this.mPhoneCount) {
            log("onCreateNetworkServiceProvider, invalid slotIndex:" + slotIndex);
            return null;
        }
        log("onCreateNetworkServiceProvider, valid slotIndex:" + slotIndex);
        return this.mIwlanProviderArray.get(slotIndex);
    }

    public IBinder onBind(Intent intent) {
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
    public final void log(String s) {
        Log.d(TAG, s);
    }

    private final void loge(String s) {
        Log.e(TAG, s);
    }
}
