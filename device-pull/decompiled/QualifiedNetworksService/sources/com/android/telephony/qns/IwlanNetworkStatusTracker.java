package com.android.telephony.qns;

import android.content.Context;
import android.location.Country;
import android.location.CountryDetector;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;
import android.net.vcn.VcnTransportInfo;
import android.net.vcn.VcnUtils;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import java.io.PrintWriter;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
class IwlanNetworkStatusTracker {
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private CountryDetector mCountryDetector;
    private DefaultNetworkCallback mDefaultNetworkCallback;
    private final HandlerThread mHandlerThread;
    private String mLastKnownCountryCode;
    private Handler mNetCbHandler;
    private final TelephonyManager mTelephonyManager;
    private static final Boolean DBG = Boolean.TRUE;
    private static final String sLogTag = IwlanNetworkStatusTracker.class.getSimpleName();
    private static LinkProtocolType sLinkProtocolType = LinkProtocolType.UNKNOWN;
    private final Map mIwlanNetworkListenersArray = new ConcurrentHashMap();
    private final SparseArray mQnsConfigManagers = new SparseArray();
    private final SparseArray mQnsEventDispatchers = new SparseArray();
    private final SparseArray mQnsImsManagers = new SparseArray();
    private final SparseArray mQnsTelephonyListeners = new SparseArray();
    private boolean mWifiAvailable = false;
    private boolean mWifiToggleOn = false;
    private Map mIwlanRegistered = new ConcurrentHashMap();
    private int mConnectedDataSub = -1;
    SparseArray mHandlerSparseArray = new SparseArray();
    SparseArray mLastIwlanAvailabilityInfo = new SparseArray();

    enum LinkProtocolType {
        UNKNOWN,
        IPV4,
        IPV6,
        IPV4V6
    }

    class IwlanEventHandler extends Handler {
        private final int mSlotIndex;

        IwlanEventHandler(int i, Looper looper) {
            super(looper);
            this.mSlotIndex = i;
            ArrayList arrayList = new ArrayList();
            arrayList.add(17);
            arrayList.add(18);
            arrayList.add(3);
            arrayList.add(25);
            ((QnsEventDispatcher) IwlanNetworkStatusTracker.this.mQnsEventDispatchers.get(i)).registerEvent(arrayList, this);
            ((QnsTelephonyListener) IwlanNetworkStatusTracker.this.mQnsTelephonyListeners.get(i)).registerIwlanServiceStateListener(this, 1000, null);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(IwlanNetworkStatusTracker.sLogTag, "handleMessage msg=" + message.what);
            int i = message.what;
            if (i == 3) {
                IwlanNetworkStatusTracker.this.onWifiDisabling();
                return;
            }
            if (i == 25) {
                IwlanNetworkStatusTracker.this.onWifiEnabled();
                return;
            }
            if (i == 1000) {
                IwlanNetworkStatusTracker.this.onIwlanServiceStateChanged(this.mSlotIndex, ((Boolean) ((QnsAsyncResult) message.obj).mResult).booleanValue());
            } else if (i == 17) {
                IwlanNetworkStatusTracker.this.onCrossSimEnabledEvent(true, this.mSlotIndex);
            } else if (i == 18) {
                IwlanNetworkStatusTracker.this.onCrossSimEnabledEvent(false, this.mSlotIndex);
            } else {
                Log.d(IwlanNetworkStatusTracker.sLogTag, "Unknown message received!");
            }
        }
    }

    IwlanNetworkStatusTracker(Context context) {
        this.mContext = context;
        HandlerThread handlerThread = new HandlerThread(IwlanNetworkStatusTracker.class.getSimpleName());
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        this.mNetCbHandler = new Handler(handlerThread.getLooper());
        this.mConnectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        this.mTelephonyManager = (TelephonyManager) context.getSystemService(TelephonyManager.class);
        this.mLastIwlanAvailabilityInfo.clear();
        registerDefaultNetworkCb();
        Log.d(sLogTag, "Registered with Connectivity Service");
        startCountryDetector();
    }

    void initBySlotIndex(QnsCarrierConfigManager qnsCarrierConfigManager, QnsEventDispatcher qnsEventDispatcher, QnsImsManager qnsImsManager, QnsTelephonyListener qnsTelephonyListener, int i) {
        this.mQnsConfigManagers.put(i, qnsCarrierConfigManager);
        this.mQnsEventDispatchers.put(i, qnsEventDispatcher);
        this.mQnsImsManagers.put(i, qnsImsManager);
        this.mQnsTelephonyListeners.put(i, qnsTelephonyListener);
        this.mHandlerSparseArray.put(i, new IwlanEventHandler(i, this.mHandlerThread.getLooper()));
    }

    void closeBySlotIndex(int i) {
        IwlanEventHandler iwlanEventHandler = (IwlanEventHandler) this.mHandlerSparseArray.get(i);
        ((QnsEventDispatcher) this.mQnsEventDispatchers.get(i)).unregisterEvent(iwlanEventHandler);
        ((QnsTelephonyListener) this.mQnsTelephonyListeners.get(i)).unregisterIwlanServiceStateChanged(iwlanEventHandler);
        this.mIwlanNetworkListenersArray.remove(Integer.valueOf(i));
        this.mQnsConfigManagers.remove(i);
        this.mQnsEventDispatchers.remove(i);
        this.mQnsImsManagers.remove(i);
        this.mQnsTelephonyListeners.remove(i);
        this.mHandlerSparseArray.remove(i);
    }

    void onCrossSimEnabledEvent(boolean z, int i) {
        NetworkCapabilities networkCapabilities;
        int subscriptionId;
        Log.d(sLogTag, "onCrossSimEnabledEvent enabled:" + z + " slotIndex:" + i);
        if (z) {
            Network activeNetwork = this.mConnectivityManager.getActiveNetwork();
            if (activeNetwork != null && (networkCapabilities = this.mConnectivityManager.getNetworkCapabilities(activeNetwork)) != null && networkCapabilities.hasTransport(0)) {
                NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
                if (networkCapabilities.getTransportInfo() instanceof VcnTransportInfo) {
                    subscriptionId = VcnUtils.getSubIdFromVcnCaps(this.mConnectivityManager, networkCapabilities);
                } else {
                    subscriptionId = networkSpecifier instanceof TelephonyNetworkSpecifier ? ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId() : -1;
                }
                if (subscriptionId != -1 && subscriptionId != this.mConnectedDataSub) {
                    this.mConnectedDataSub = subscriptionId;
                }
            }
            lambda$registerIwlanNetworksChanged$0();
            return;
        }
        notifyIwlanNetworkStatus(true);
    }

    void onWifiEnabled() {
        this.mWifiToggleOn = true;
        if (this.mWifiAvailable) {
            return;
        }
        for (Integer num : this.mIwlanNetworkListenersArray.keySet()) {
            if (!isCrossSimCallingCondition(num.intValue()) && this.mIwlanRegistered.containsKey(num) && ((Boolean) this.mIwlanRegistered.get(num)).booleanValue()) {
                this.mWifiAvailable = true;
                notifyIwlanNetworkStatus(num.intValue(), false);
            }
        }
    }

    void onWifiDisabling() {
        this.mWifiToggleOn = false;
        if (this.mWifiAvailable) {
            this.mWifiAvailable = false;
            notifyIwlanNetworkStatus(true);
        }
    }

    void onIwlanServiceStateChanged(int i, boolean z) {
        this.mIwlanRegistered.put(Integer.valueOf(i), Boolean.valueOf(z));
        notifyIwlanNetworkStatus(i, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: notifyIwlanNetworkStatusToRegister, reason: merged with bridge method [inline-methods] */
    public void lambda$registerIwlanNetworksChanged$1(int i, QnsRegistrant qnsRegistrant) {
        if (DBG.booleanValue()) {
            Log.d(sLogTag, "notifyIwlanNetworkStatusToRegister");
        }
        IwlanAvailabilityInfo iwlanAvailabilityInfoMakeIwlanAvailabilityInfo = (IwlanAvailabilityInfo) this.mLastIwlanAvailabilityInfo.get(i);
        if (iwlanAvailabilityInfoMakeIwlanAvailabilityInfo == null) {
            iwlanAvailabilityInfoMakeIwlanAvailabilityInfo = makeIwlanAvailabilityInfo(i);
            this.mLastIwlanAvailabilityInfo.put(i, iwlanAvailabilityInfoMakeIwlanAvailabilityInfo);
        }
        qnsRegistrant.notifyResult(iwlanAvailabilityInfoMakeIwlanAvailabilityInfo);
    }

    private void registerDefaultNetworkCb() {
        if (this.mDefaultNetworkCallback == null) {
            DefaultNetworkCallback defaultNetworkCallback = new DefaultNetworkCallback();
            this.mDefaultNetworkCallback = defaultNetworkCallback;
            this.mConnectivityManager.registerDefaultNetworkCallback(defaultNetworkCallback, this.mNetCbHandler);
        }
    }

    private void unregisterDefaultNetworkCb() {
        DefaultNetworkCallback defaultNetworkCallback = this.mDefaultNetworkCallback;
        if (defaultNetworkCallback != null) {
            this.mConnectivityManager.unregisterNetworkCallback(defaultNetworkCallback);
            this.mDefaultNetworkCallback = null;
        }
    }

    protected void close() {
        this.mNetCbHandler.post(new Runnable() { // from class: com.android.telephony.qns.IwlanNetworkStatusTracker$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.onClose();
            }
        });
        this.mHandlerThread.quitSafely();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClose() {
        unregisterDefaultNetworkCb();
        this.mLastIwlanAvailabilityInfo.clear();
        this.mIwlanNetworkListenersArray.clear();
        this.mIwlanRegistered.clear();
        this.mCountryDetector.unregisterCountryDetectorCallback(new IwlanNetworkStatusTracker$$ExternalSyntheticLambda0(this));
        Log.d(sLogTag, "closed IwlanNetworkStatusTracker");
    }

    public void registerIwlanNetworksChanged(final int i, Handler handler, int i2) {
        if (handler == null || !this.mHandlerThread.isAlive()) {
            return;
        }
        final QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i2, null);
        if (this.mIwlanNetworkListenersArray.get(Integer.valueOf(i)) == null) {
            this.mIwlanNetworkListenersArray.put(Integer.valueOf(i), new QnsRegistrantList());
        }
        ((QnsRegistrantList) this.mIwlanNetworkListenersArray.get(Integer.valueOf(i))).add(qnsRegistrant);
        IwlanEventHandler iwlanEventHandler = (IwlanEventHandler) this.mHandlerSparseArray.get(i);
        if (iwlanEventHandler != null) {
            IwlanAvailabilityInfo iwlanAvailabilityInfo = (IwlanAvailabilityInfo) this.mLastIwlanAvailabilityInfo.get(i);
            IwlanAvailabilityInfo iwlanAvailabilityInfoMakeIwlanAvailabilityInfo = makeIwlanAvailabilityInfo(i);
            if (iwlanAvailabilityInfo == null || !iwlanAvailabilityInfo.equals(iwlanAvailabilityInfoMakeIwlanAvailabilityInfo)) {
                iwlanEventHandler.post(new Runnable() { // from class: com.android.telephony.qns.IwlanNetworkStatusTracker$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$registerIwlanNetworksChanged$0();
                    }
                });
            } else {
                iwlanEventHandler.post(new Runnable() { // from class: com.android.telephony.qns.IwlanNetworkStatusTracker$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$registerIwlanNetworksChanged$1(i, qnsRegistrant);
                    }
                });
            }
        }
    }

    void unregisterIwlanNetworksChanged(int i, Handler handler) {
        if (this.mIwlanNetworkListenersArray.get(Integer.valueOf(i)) != null) {
            ((QnsRegistrantList) this.mIwlanNetworkListenersArray.get(Integer.valueOf(i))).remove(handler);
        }
    }

    private IwlanAvailabilityInfo makeIwlanAvailabilityInfo(int i) {
        boolean z = false;
        boolean zBlockIpv6OnlyWifi = this.mQnsConfigManagers.contains(i) ? ((QnsCarrierConfigManager) this.mQnsConfigManagers.get(i)).blockIpv6OnlyWifi() : false;
        LinkProtocolType linkProtocolType = sLinkProtocolType;
        boolean zBooleanValue = this.mIwlanRegistered.containsKey(Integer.valueOf(i)) ? ((Boolean) this.mIwlanRegistered.get(Integer.valueOf(i))).booleanValue() : false;
        boolean z2 = true;
        if (this.mWifiAvailable) {
            z2 = false;
            z = !(zBlockIpv6OnlyWifi && (linkProtocolType == LinkProtocolType.UNKNOWN || linkProtocolType == LinkProtocolType.IPV6)) && zBooleanValue;
        } else if (isCrossSimCallingCondition(i) && zBooleanValue) {
            z = true;
        } else {
            z2 = false;
        }
        if (DBG.booleanValue()) {
            if (QnsUtils.isCrossSimCallingEnabled((QnsImsManager) this.mQnsImsManagers.get(i))) {
                Log.d(sLogTag, "makeIwlanAvailabilityInfo(slot:" + i + ") mWifiAvailable:" + this.mWifiAvailable + " mConnectedDataSub:" + this.mConnectedDataSub + " isRegistered:" + zBooleanValue + " subId:" + QnsUtils.getSubId(this.mContext, i) + " isDDS:" + QnsUtils.isDefaultDataSubs(i) + " iwlanEnable:" + z + " isCrossWfc:" + z2);
            } else {
                Log.d(sLogTag, "makeIwlanAvailabilityInfo(slot:" + i + ") mWifiAvailable:" + this.mWifiAvailable + " isRegistered:" + zBooleanValue + " iwlanEnable:" + z + "  isCrossWfc:" + z2 + " isBlockIpv6OnlyWifi:" + zBlockIpv6OnlyWifi + " linkProtocolType:" + linkProtocolType);
            }
        }
        return new IwlanAvailabilityInfo(this, z, z2);
    }

    private boolean isCrossSimCallingCondition(int i) {
        if (!QnsUtils.isCrossSimCallingEnabled((QnsImsManager) this.mQnsImsManagers.get(i))) {
            return false;
        }
        int subId = QnsUtils.getSubId(this.mContext, i);
        int i2 = this.mConnectedDataSub;
        return (subId == i2 || i2 == -1) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: notifyIwlanNetworkStatus, reason: merged with bridge method [inline-methods] */
    public void lambda$registerIwlanNetworksChanged$0() {
        notifyIwlanNetworkStatus(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyIwlanNetworkStatus(boolean z) {
        Iterator it = this.mIwlanNetworkListenersArray.keySet().iterator();
        while (it.hasNext()) {
            notifyIwlanNetworkStatus(((Integer) it.next()).intValue(), z);
        }
    }

    private void notifyIwlanNetworkStatus(int i, boolean z) {
        String str = sLogTag;
        Log.d(str, "notifyIwlanNetworkStatus for slot: " + i);
        IwlanAvailabilityInfo iwlanAvailabilityInfoMakeIwlanAvailabilityInfo = makeIwlanAvailabilityInfo(i);
        if (!iwlanAvailabilityInfoMakeIwlanAvailabilityInfo.getIwlanAvailable() && z) {
            Log.d(str, "setNotifyIwlanDisabled for slot: " + i);
            iwlanAvailabilityInfoMakeIwlanAvailabilityInfo.setNotifyIwlanDisabled();
        }
        if (iwlanAvailabilityInfoMakeIwlanAvailabilityInfo.equals((IwlanAvailabilityInfo) this.mLastIwlanAvailabilityInfo.get(i))) {
            return;
        }
        Log.d(str, "notify updated info for slot: " + i);
        if (this.mIwlanNetworkListenersArray.get(Integer.valueOf(i)) != null) {
            ((QnsRegistrantList) this.mIwlanNetworkListenersArray.get(Integer.valueOf(i))).notifyResult(iwlanAvailabilityInfoMakeIwlanAvailabilityInfo);
        }
        this.mLastIwlanAvailabilityInfo.put(i, iwlanAvailabilityInfoMakeIwlanAvailabilityInfo);
    }

    class IwlanAvailabilityInfo {
        private boolean mIsCrossWfc;
        private boolean mIwlanAvailable;
        private boolean mNotifyIwlanDisabled = false;

        IwlanAvailabilityInfo(IwlanNetworkStatusTracker iwlanNetworkStatusTracker, boolean z, boolean z2) {
            this.mIwlanAvailable = z;
            this.mIsCrossWfc = z2;
        }

        void setNotifyIwlanDisabled() {
            this.mNotifyIwlanDisabled = true;
        }

        boolean getIwlanAvailable() {
            return this.mIwlanAvailable;
        }

        boolean isCrossWfc() {
            return this.mIsCrossWfc;
        }

        boolean getNotifyIwlanDisabled() {
            return this.mNotifyIwlanDisabled;
        }

        boolean equals(IwlanAvailabilityInfo iwlanAvailabilityInfo) {
            if (iwlanAvailabilityInfo == null) {
                Log.d(IwlanNetworkStatusTracker.sLogTag, " equals info is null");
                return false;
            }
            Log.d(IwlanNetworkStatusTracker.sLogTag, "equals() IwlanAvailable: " + this.mIwlanAvailable + "/" + iwlanAvailabilityInfo.mIwlanAvailable + " IsCrossWfc: " + this.mIsCrossWfc + "/" + iwlanAvailabilityInfo.mIsCrossWfc + " NotifyIwlanDisabled: " + this.mNotifyIwlanDisabled + "/" + iwlanAvailabilityInfo.mNotifyIwlanDisabled);
            return this.mIwlanAvailable == iwlanAvailabilityInfo.mIwlanAvailable && this.mIsCrossWfc == iwlanAvailabilityInfo.mIsCrossWfc && this.mNotifyIwlanDisabled == iwlanAvailabilityInfo.mNotifyIwlanDisabled;
        }
    }

    final class DefaultNetworkCallback extends ConnectivityManager.NetworkCallback {
        DefaultNetworkCallback() {
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            NetworkCapabilities networkCapabilities;
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onAvailable: " + network);
            if (IwlanNetworkStatusTracker.this.mConnectivityManager == null || (networkCapabilities = IwlanNetworkStatusTracker.this.mConnectivityManager.getNetworkCapabilities(network)) == null) {
                return;
            }
            if (networkCapabilities.hasTransport(1)) {
                IwlanNetworkStatusTracker.this.mWifiToggleOn = true;
                IwlanNetworkStatusTracker.this.mWifiAvailable = true;
                IwlanNetworkStatusTracker.this.mConnectedDataSub = -1;
                IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
                return;
            }
            if (networkCapabilities.hasTransport(0)) {
                NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
                if (networkCapabilities.getTransportInfo() instanceof VcnTransportInfo) {
                    IwlanNetworkStatusTracker iwlanNetworkStatusTracker = IwlanNetworkStatusTracker.this;
                    iwlanNetworkStatusTracker.mConnectedDataSub = VcnUtils.getSubIdFromVcnCaps(iwlanNetworkStatusTracker.mConnectivityManager, networkCapabilities);
                } else if (networkSpecifier instanceof TelephonyNetworkSpecifier) {
                    IwlanNetworkStatusTracker.this.mConnectedDataSub = ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId();
                }
                IwlanNetworkStatusTracker.this.mWifiAvailable = false;
                IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLosing(Network network, int i) {
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onLosing: maxMsToLive: " + i + " network: " + network);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onLost: " + network);
            if (IwlanNetworkStatusTracker.this.mWifiAvailable) {
                IwlanNetworkStatusTracker.this.mWifiAvailable = false;
            }
            if (IwlanNetworkStatusTracker.this.mConnectedDataSub != -1) {
                IwlanNetworkStatusTracker.this.mConnectedDataSub = -1;
            }
            IwlanNetworkStatusTracker.sLinkProtocolType = LinkProtocolType.UNKNOWN;
            IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onLinkPropertiesChanged: " + linkProperties);
            if (IwlanNetworkStatusTracker.this.mWifiAvailable) {
                LinkProtocolType linkProtocolType = IwlanNetworkStatusTracker.sLinkProtocolType;
                IwlanNetworkStatusTracker.this.checkWifiLinkProtocolType(linkProperties);
                LinkProtocolType linkProtocolType2 = LinkProtocolType.IPV6;
                if (linkProtocolType != linkProtocolType2 && IwlanNetworkStatusTracker.sLinkProtocolType == linkProtocolType2) {
                    IwlanNetworkStatusTracker.this.notifyIwlanNetworkStatus(true);
                } else if (linkProtocolType != IwlanNetworkStatusTracker.sLinkProtocolType) {
                    IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onBlockedStatusChanged(Network network, boolean z) {
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onBlockedStatusChanged:  BLOCKED:" + z);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            int subscriptionId;
            Log.d(IwlanNetworkStatusTracker.sLogTag, "onCapabilitiesChanged: " + network);
            if (networkCapabilities != null) {
                if (networkCapabilities.hasTransport(1)) {
                    if (!IwlanNetworkStatusTracker.this.mWifiAvailable && IwlanNetworkStatusTracker.this.mWifiToggleOn) {
                        IwlanNetworkStatusTracker.this.mWifiAvailable = true;
                        IwlanNetworkStatusTracker.this.mConnectedDataSub = -1;
                        IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
                        return;
                    }
                    Log.d(IwlanNetworkStatusTracker.sLogTag, "OnCapability : Wifi Available already true");
                    return;
                }
                if (networkCapabilities.hasTransport(0)) {
                    IwlanNetworkStatusTracker.this.mWifiAvailable = false;
                    NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
                    if (networkCapabilities.getTransportInfo() instanceof VcnTransportInfo) {
                        subscriptionId = VcnUtils.getSubIdFromVcnCaps(IwlanNetworkStatusTracker.this.mConnectivityManager, networkCapabilities);
                    } else {
                        subscriptionId = networkSpecifier instanceof TelephonyNetworkSpecifier ? ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId() : -1;
                    }
                    if (subscriptionId == -1 || subscriptionId == IwlanNetworkStatusTracker.this.mConnectedDataSub) {
                        return;
                    }
                    IwlanNetworkStatusTracker.this.mConnectedDataSub = subscriptionId;
                    IwlanNetworkStatusTracker.this.lambda$registerIwlanNetworksChanged$0();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkWifiLinkProtocolType(LinkProperties linkProperties) {
        Iterator<LinkAddress> it = linkProperties.getLinkAddresses().iterator();
        boolean z = false;
        boolean z2 = false;
        while (it.hasNext()) {
            InetAddress address = it.next().getAddress();
            if (address instanceof Inet4Address) {
                z = true;
            } else if (address instanceof Inet6Address) {
                z2 = true;
            }
        }
        if (z && z2) {
            sLinkProtocolType = LinkProtocolType.IPV4V6;
        } else if (z) {
            sLinkProtocolType = LinkProtocolType.IPV4;
        } else if (z2) {
            sLinkProtocolType = LinkProtocolType.IPV6;
        }
    }

    boolean isInternationalRoaming(int i) {
        String simCountryIso = this.mTelephonyManager.createForSubscriptionId(i).getSimCountryIso();
        if (TextUtils.isEmpty(simCountryIso) || TextUtils.isEmpty(this.mLastKnownCountryCode)) {
            return false;
        }
        Log.d(sLogTag, "SIM country = " + simCountryIso + ", current country = " + this.mLastKnownCountryCode);
        return !simCountryIso.equalsIgnoreCase(this.mLastKnownCountryCode);
    }

    private void startCountryDetector() {
        CountryDetector countryDetector = (CountryDetector) this.mContext.getSystemService(CountryDetector.class);
        this.mCountryDetector = countryDetector;
        if (countryDetector != null) {
            countryDetector.registerCountryDetectorCallback(new QnsUtils.QnsExecutor(this.mNetCbHandler), new IwlanNetworkStatusTracker$$ExternalSyntheticLambda0(this));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCountryCode(Country country) {
        if (country == null) {
            return;
        }
        if (country.getSource() == 0 || country.getSource() == 1) {
            String countryCode = country.getCountryCode();
            if (TextUtils.isEmpty(countryCode)) {
                return;
            }
            if (TextUtils.isEmpty(this.mLastKnownCountryCode) || !this.mLastKnownCountryCode.equalsIgnoreCase(countryCode)) {
                this.mLastKnownCountryCode = countryCode;
                Log.d(sLogTag, "Update the last known country code = " + this.mLastKnownCountryCode);
            }
        }
    }

    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "IwlanNetworkStatusTracker:");
        printWriter.println(str + "mWifiAvailable=" + this.mWifiAvailable + ", mWifiToggleOn=" + this.mWifiToggleOn + ", mConnectedDataSub=" + this.mConnectedDataSub + ", mIwlanRegistered=" + this.mIwlanRegistered);
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("sLinkProtocolType=");
        sb.append(sLinkProtocolType);
        printWriter.println(sb.toString());
        StringBuilder sb2 = new StringBuilder();
        sb2.append(str);
        sb2.append("mLastKnownCountryCode=");
        sb2.append(this.mLastKnownCountryCode);
        printWriter.println(sb2.toString());
    }
}
