package com.google.android.iwlan;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;
import android.net.TransportInfo;
import android.net.vcn.VcnTransportInfo;
import android.net.vcn.VcnUtils;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.NetworkService;
import android.telephony.NetworkServiceCallback;
import android.telephony.SubscriptionManager;
import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class IwlanNetworkService extends NetworkService {
    private static final String TAG = IwlanNetworkService.class.getSimpleName();
    private Context mContext;
    private boolean mIsNetworkConnected;
    private Handler mIwlanNetworkServiceHandler;
    private HandlerThread mIwlanNetworkServiceHandlerThread;
    private IwlanNetworkMonitorCallback mNetworkMonitorCallback;
    private IwlanOnSubscriptionsChangedListener mSubsChangeListener;
    private final Map mIwlanNetworkServiceProviders = new ConcurrentHashMap();
    private int mConnectedDataSub = -1;
    private Transport mDefaultDataTransport = Transport.UNSPECIFIED_NETWORK;
    private Dependencies mDependencies = new DefaultDependencies();

    interface Dependencies {
        Looper getLooper();
    }

    enum Transport {
        UNSPECIFIED_NETWORK,
        MOBILE,
        WIFI
    }

    class DefaultDependencies implements Dependencies {
        private DefaultDependencies() {
        }

        @Override // com.google.android.iwlan.IwlanNetworkService.Dependencies
        public Looper getLooper() {
            IwlanNetworkService.this.mIwlanNetworkServiceHandlerThread = new HandlerThread("IwlanNetworkServiceThread");
            IwlanNetworkService.this.mIwlanNetworkServiceHandlerThread.start();
            return IwlanNetworkService.this.mIwlanNetworkServiceHandlerThread.getLooper();
        }
    }

    final class IwlanNetworkMonitorCallback extends ConnectivityManager.NetworkCallback {
        private IwlanNetworkMonitorCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            Log.d(IwlanNetworkService.TAG, "onAvailable: " + network);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLosing(Network network, int i) {
            Log.d(IwlanNetworkService.TAG, "onLosing: maxMsToLive: " + i + " network: " + network);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            Log.d(IwlanNetworkService.TAG, "onLost: " + network);
            IwlanNetworkService.this.updateNetworkStateAndNotifyIfChanged(false, Transport.UNSPECIFIED_NETWORK, -1);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            Log.d(IwlanNetworkService.TAG, "onLinkPropertiesChanged: " + linkProperties);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onBlockedStatusChanged(Network network, boolean z) {
            Log.d(IwlanNetworkService.TAG, "onBlockedStatusChanged:  BLOCKED:" + z);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            Log.d(IwlanNetworkService.TAG, "onCapabilitiesChanged: " + network);
            if (networkCapabilities != null) {
                if (networkCapabilities.hasTransport(0)) {
                    IwlanNetworkService iwlanNetworkService = IwlanNetworkService.this;
                    iwlanNetworkService.updateNetworkStateAndNotifyIfChanged(true, Transport.MOBILE, iwlanNetworkService.getConnectedDataSub((ConnectivityManager) iwlanNetworkService.mContext.getSystemService(ConnectivityManager.class), networkCapabilities));
                } else if (networkCapabilities.hasTransport(1)) {
                    IwlanNetworkService.this.updateNetworkStateAndNotifyIfChanged(true, Transport.WIFI, -1);
                } else {
                    Log.w(IwlanNetworkService.TAG, "Network does not have cellular or wifi capability");
                }
            }
        }
    }

    final class IwlanOnSubscriptionsChangedListener extends SubscriptionManager.OnSubscriptionsChangedListener {
        private IwlanOnSubscriptionsChangedListener() {
        }

        @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
        public void onSubscriptionsChanged() {
            Iterator it = IwlanNetworkService.this.mIwlanNetworkServiceProviders.values().iterator();
            while (it.hasNext()) {
                ((IwlanNetworkServiceProvider) it.next()).subscriptionChanged();
            }
        }
    }

    class IwlanNetworkServiceProvider extends NetworkService.NetworkServiceProvider {
        private final String SUB_TAG;
        private boolean mIsSubActive;

        public IwlanNetworkServiceProvider(int i) {
            super(IwlanNetworkService.this, i);
            this.mIsSubActive = false;
            this.SUB_TAG = IwlanNetworkService.TAG + "[" + i + "]";
            ArrayList arrayList = new ArrayList();
            arrayList.add(8);
            arrayList.add(9);
            IwlanEventListener.getInstance(IwlanNetworkService.this.mContext, i).addEventListener(arrayList, IwlanNetworkService.this.getIwlanNetworkServiceHandler());
        }

        public void requestNetworkRegistrationInfo(final int i, final NetworkServiceCallback networkServiceCallback) {
            IwlanNetworkService.this.getIwlanNetworkServiceHandler().post(new Runnable() { // from class: com.google.android.iwlan.IwlanNetworkService$IwlanNetworkServiceProvider$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$requestNetworkRegistrationInfo$0(i, networkServiceCallback);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$requestNetworkRegistrationInfo$0(int i, NetworkServiceCallback networkServiceCallback) {
            IwlanNetworkService.this.handleRequestNetworkRegistrationInfo(i, networkServiceCallback, this);
        }

        public void close() {
            IwlanNetworkService.this.removeNetworkServiceProvider(this);
            IwlanEventListener.getInstance(IwlanNetworkService.this.mContext, getSlotIndex()).removeEventListener(IwlanNetworkService.this.getIwlanNetworkServiceHandler());
        }

        void subscriptionChanged() {
            boolean z = IwlanNetworkService.this.getSubscriptionManager().getActiveSubscriptionInfoForSimSlotIndex(getSlotIndex()) != null;
            if (z == this.mIsSubActive) {
                return;
            }
            this.mIsSubActive = z;
            String str = this.SUB_TAG;
            if (z) {
                Log.d(str, "sub changed from not_ready --> ready");
            } else {
                Log.d(str, "sub changed from ready --> not_ready");
            }
            notifyNetworkRegistrationInfoChanged();
        }
    }

    final class IwlanNetworkServiceHandler extends Handler {
        private final String TAG;

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(this.TAG, "msg.what = " + IwlanNetworkService.eventToString(message.what));
            int i = message.what;
            if (i == 8 || i == 9) {
                ((IwlanNetworkServiceProvider) IwlanNetworkService.this.mIwlanNetworkServiceProviders.get(Integer.valueOf(message.arg1))).notifyNetworkRegistrationInfoChanged();
                return;
            }
            throw new IllegalStateException("Unexpected value: " + message.what);
        }

        IwlanNetworkServiceHandler(Looper looper) {
            super(looper);
            this.TAG = IwlanNetworkServiceHandler.class.getSimpleName();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRequestNetworkRegistrationInfo(int i, NetworkServiceCallback networkServiceCallback, IwlanNetworkServiceProvider iwlanNetworkServiceProvider) {
        if (networkServiceCallback == null) {
            Log.d(TAG, "Error: callback is null. returning");
            return;
        }
        if (i != 2) {
            networkServiceCallback.onRequestNetworkRegistrationInfoComplete(1, (NetworkRegistrationInfo) null);
            return;
        }
        NetworkRegistrationInfo.Builder builder = new NetworkRegistrationInfo.Builder();
        builder.setAvailableServices(List.of(2)).setTransportType(2).setEmergencyOnly(!iwlanNetworkServiceProvider.mIsSubActive).setDomain(2);
        int slotIndex = iwlanNetworkServiceProvider.getSlotIndex();
        if (!isNetworkConnected(isActiveDataOnOtherSub(slotIndex), IwlanHelper.isCrossSimCallingEnabled(this.mContext, slotIndex))) {
            builder.setRegistrationState(2).setAccessNetworkTechnology(0);
            Log.d(TAG + "[" + slotIndex + "]", ": reg state REGISTRATION_STATE_NOT_REGISTERED_SEARCHING");
        } else {
            builder.setRegistrationState(1).setAccessNetworkTechnology(18);
            Log.d(TAG + "[" + slotIndex + "]", ": reg state REGISTRATION_STATE_HOME");
        }
        networkServiceCallback.onRequestNetworkRegistrationInfoComplete(0, builder.build());
    }

    public NetworkService.NetworkServiceProvider onCreateNetworkServiceProvider(int i) {
        Log.d(TAG, "onCreateNetworkServiceProvider: slotidx:" + i);
        final IwlanNetworkServiceProvider iwlanNetworkServiceProvider = new IwlanNetworkServiceProvider(i);
        getIwlanNetworkServiceHandler().post(new Runnable() { // from class: com.google.android.iwlan.IwlanNetworkService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onCreateNetworkServiceProvider$0(iwlanNetworkServiceProvider);
            }
        });
        return iwlanNetworkServiceProvider;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getConnectedDataSub(ConnectivityManager connectivityManager, NetworkCapabilities networkCapabilities) {
        NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
        TransportInfo transportInfo = networkCapabilities.getTransportInfo();
        if (networkSpecifier instanceof TelephonyNetworkSpecifier) {
            return ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId();
        }
        if (transportInfo instanceof VcnTransportInfo) {
            return VcnUtils.getSubIdFromVcnCaps(connectivityManager, networkCapabilities);
        }
        return -1;
    }

    private boolean isActiveDataOnOtherSub(int i) {
        int subId = IwlanHelper.getSubId(this.mContext, i);
        int i2 = this.mConnectedDataSub;
        return (i2 == -1 || subId == i2) ? false : true;
    }

    private boolean isNetworkConnected(boolean z, boolean z2) {
        if (!z || !z2) {
            return this.mDefaultDataTransport == Transport.WIFI && this.mIsNetworkConnected;
        }
        if (this.mIsNetworkConnected && this.mDefaultDataTransport != Transport.MOBILE) {
            Log.e(TAG, "Internet is on other slot, but default transport is not MOBILE!");
        }
        return this.mIsNetworkConnected;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNetworkStateAndNotifyIfChanged(boolean z, Transport transport, int i) {
        if (z && transport == Transport.UNSPECIFIED_NETWORK) {
            return;
        }
        boolean z2 = this.mConnectedDataSub != i;
        boolean z3 = this.mIsNetworkConnected != z;
        boolean z4 = this.mDefaultDataTransport != transport;
        if (z2) {
            this.mConnectedDataSub = i;
        }
        if (z3) {
            this.mIsNetworkConnected = z;
        }
        if (z4) {
            this.mDefaultDataTransport = transport;
        }
        if (z2 || z3 || z4) {
            notifyRegistrationInfoChanged();
        }
    }

    private void notifyRegistrationInfoChanged() {
        Iterator it = this.mIwlanNetworkServiceProviders.values().iterator();
        while (it.hasNext()) {
            ((IwlanNetworkServiceProvider) it.next()).notifyNetworkRegistrationInfoChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleNetworkServiceProviderCreated, reason: merged with bridge method [inline-methods] */
    public void lambda$onCreateNetworkServiceProvider$0(IwlanNetworkServiceProvider iwlanNetworkServiceProvider) {
        if (this.mIwlanNetworkServiceProviders.isEmpty()) {
            initCallback();
        }
        addIwlanNetworkServiceProvider(iwlanNetworkServiceProvider);
    }

    void addIwlanNetworkServiceProvider(IwlanNetworkServiceProvider iwlanNetworkServiceProvider) {
        int slotIndex = iwlanNetworkServiceProvider.getSlotIndex();
        if (this.mIwlanNetworkServiceProviders.containsKey(Integer.valueOf(slotIndex))) {
            throw new IllegalStateException("NetworkServiceProvider already exists for slot " + slotIndex);
        }
        this.mIwlanNetworkServiceProviders.put(Integer.valueOf(slotIndex), iwlanNetworkServiceProvider);
    }

    void removeNetworkServiceProvider(final IwlanNetworkServiceProvider iwlanNetworkServiceProvider) {
        getIwlanNetworkServiceHandler().post(new Runnable() { // from class: com.google.android.iwlan.IwlanNetworkService$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$removeNetworkServiceProvider$1(iwlanNetworkServiceProvider);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleRemoveNetworkServiceProvider, reason: merged with bridge method [inline-methods] */
    public void lambda$removeNetworkServiceProvider$1(IwlanNetworkServiceProvider iwlanNetworkServiceProvider) {
        int slotIndex = iwlanNetworkServiceProvider.getSlotIndex();
        if (((IwlanNetworkServiceProvider) this.mIwlanNetworkServiceProviders.remove(Integer.valueOf(slotIndex))) == null) {
            Log.w(TAG + "[" + slotIndex + "]", "No NetworkServiceProvider exists for slot!");
            return;
        }
        if (this.mIwlanNetworkServiceProviders.isEmpty()) {
            deinitCallback();
        }
    }

    void initCallback() {
        this.mNetworkMonitorCallback = new IwlanNetworkMonitorCallback();
        getConnectivityManager().registerDefaultNetworkCallback(this.mNetworkMonitorCallback, getIwlanNetworkServiceHandler());
        String str = TAG;
        Log.d(str, "Registered with Connectivity Service");
        this.mSubsChangeListener = new IwlanOnSubscriptionsChangedListener();
        getSubscriptionManager().addOnSubscriptionsChangedListener(new HandlerExecutor(getIwlanNetworkServiceHandler()), this.mSubsChangeListener);
        Log.d(str, "Registered with Subscription Service");
    }

    private void deinitCallback() {
        getConnectivityManager().unregisterNetworkCallback(this.mNetworkMonitorCallback);
        this.mNetworkMonitorCallback = null;
        getSubscriptionManager().removeOnSubscriptionsChangedListener(this.mSubsChangeListener);
        this.mSubsChangeListener = null;
        HandlerThread handlerThread = this.mIwlanNetworkServiceHandlerThread;
        if (handlerThread != null) {
            handlerThread.quit();
            this.mIwlanNetworkServiceHandlerThread = null;
        }
        this.mIwlanNetworkServiceHandler = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Handler getIwlanNetworkServiceHandler() {
        if (this.mIwlanNetworkServiceHandler == null) {
            this.mIwlanNetworkServiceHandler = new IwlanNetworkServiceHandler(this.mDependencies.getLooper());
        }
        return this.mIwlanNetworkServiceHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String eventToString(int i) {
        if (i == 8) {
            return "CROSS_SIM_CALLING_ENABLE_EVENT";
        }
        if (i == 9) {
            return "CROSS_SIM_CALLING_DISABLE_EVENT";
        }
        return "Unknown(" + i + ")";
    }

    public void onCreate() {
        this.mContext = getApplicationContext();
    }

    public IBinder onBind(Intent intent) {
        Log.d(TAG, "IwlanNetworkService onBind");
        return super.onBind(intent);
    }

    private ConnectivityManager getConnectivityManager() {
        ConnectivityManager connectivityManager = (ConnectivityManager) this.mContext.getSystemService(ConnectivityManager.class);
        Objects.requireNonNull(connectivityManager);
        return connectivityManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public SubscriptionManager getSubscriptionManager() {
        SubscriptionManager subscriptionManager = (SubscriptionManager) this.mContext.getSystemService(SubscriptionManager.class);
        Objects.requireNonNull(subscriptionManager);
        return subscriptionManager;
    }
}
