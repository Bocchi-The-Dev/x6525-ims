package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.TelephonyNetworkSpecifier;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.PreciseDataConnectionState;
import android.telephony.data.ApnSetting;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.ImsTrafficInterface;
import com.android.imsstack.core.agents.MsgProcInterface;
import com.android.imsstack.core.agents.dcmif.EApnReqState;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.EIpVersion;
import com.android.imsstack.core.agents.dcmif.IApn;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public abstract class Apn extends Handler implements IApn {
    protected static final LinkedHashMap sEventToString;
    protected EApnReqState mAPNState;
    protected int mApnProtocol;
    protected String mApnString;
    protected ConfigInterface.Listener mConfigListener;
    protected Context mContext;
    protected int mDataState;
    protected IDcApn mDcApn;
    protected IDcNetWatcher mDcNetWatcher;
    protected IDcSettings mDcSettings;
    protected int mIpcanCategory;
    protected boolean mIsMonitoringCallbackRegistered;
    protected Set mListeners;
    protected final LinkedHashMap mMapMsgHandler;
    protected ImsNetworkCallback mNetworkCallback;
    protected ImsNetworkCallback mNetworkMonitoringCallback;
    protected int mNetworkType;
    protected int mPreciseDcState;
    protected final int mSlotId;
    protected int mSubId;
    protected ISystem mSystem;
    protected EApnType mType;

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public boolean connect() {
        return false;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public boolean disconnect() {
        return false;
    }

    protected int getIpcanCategory(int i) {
        return i == 18 ? 1 : 0;
    }

    protected void updateCrossSimStatus(int i, int i2) {
    }

    static {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        sEventToString = linkedHashMap;
        linkedHashMap.put(101, "NETWORK_AVAILABLE");
        linkedHashMap.put(102, "NETWORK_BLOCKED_STATUS_CHANGED");
        linkedHashMap.put(103, "NETWORK_CAPABILITIES_CHANGED");
        linkedHashMap.put(104, "NETWORK_LINK_PROPERTIES_CHANGED");
        linkedHashMap.put(105, "NETWORK_LOSING");
        linkedHashMap.put(106, "NETWORK_UNAVAILABLE");
        linkedHashMap.put(107, "NETWORK_LOST");
        linkedHashMap.put(108, "NETWORK_SUSPENDED");
        linkedHashMap.put(1001, "IP_CHANGED");
        linkedHashMap.put(1002, "PCSCF_CHANGED");
        linkedHashMap.put(1003, "WAITING_IPV6_ADDRESS");
        linkedHashMap.put(1004, "NOTIFY_DATA_STATE_CHANGED");
        linkedHashMap.put(1005, "PRECISE_DATA_CONNECTION_STATE_CHANGED");
        linkedHashMap.put(1006, "DATA_CONNECTION_FAILED");
        linkedHashMap.put(1007, "DEFAULT_NETWORK_STATUS_CHANGED");
        linkedHashMap.put(1008, "DELAYED_DISCONNECT");
        linkedHashMap.put(1009, "CALL_CREATED");
        linkedHashMap.put(1010, "CALL_DESTROYED");
        linkedHashMap.put(1011, "TRANSPORT_TYPE_CHANGED");
        linkedHashMap.put(2001, "AIRPLANE_MODE_CHANGED");
    }

    /* JADX WARN: Illegal instructions before constructor call */
    protected Apn(Context context, int i, EApnType eApnType) {
        Looper looperMyLooper = Looper.myLooper();
        Objects.requireNonNull(looperMyLooper);
        super(looperMyLooper);
        this.mAPNState = EApnReqState.APN_REQUEST_IDLE;
        this.mDataState = 0;
        this.mApnString = null;
        this.mApnProtocol = 2;
        this.mNetworkType = 0;
        this.mPreciseDcState = -1;
        this.mIpcanCategory = 0;
        this.mMapMsgHandler = new LinkedHashMap();
        this.mNetworkCallback = null;
        this.mNetworkMonitoringCallback = null;
        this.mIsMonitoringCallbackRegistered = false;
        this.mSubId = -1;
        this.mListeners = new CopyOnWriteArraySet();
        this.mContext = context;
        this.mSlotId = i;
        this.mType = eApnType;
        this.mDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, i);
        this.mDcSettings = (IDcSettings) DcFactory.getDcAgent(IDcSettings.class, i);
        this.mDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, i);
        this.mSystem = SystemInterface.getInstance().getSystem(i);
        registerHandler(1004, new HandleDataStateChanged());
        registerHandler(1011, new HandleTransportTypeChanged());
        registerHandler(1005, new HandlePreciseDataConnectionStateChanged());
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public void cleanup() {
        ImsLog.d(this.mSlotId, "clean up");
        unregisterConfigListener();
        unregisterCallback();
        if (this.mAPNState == EApnReqState.APN_REQUEST_DONE) {
            releaseNetwork();
            this.mAPNState = EApnReqState.APN_REQUEST_IDLE;
        }
        ImsNetworkCallback imsNetworkCallback = this.mNetworkCallback;
        if (imsNetworkCallback != null) {
            imsNetworkCallback.cleanUp();
            this.mNetworkCallback = null;
        }
        ImsNetworkCallback imsNetworkCallback2 = this.mNetworkMonitoringCallback;
        if (imsNetworkCallback2 != null) {
            imsNetworkCallback2.cleanUp();
            this.mNetworkMonitoringCallback = null;
        }
        Message messageObtain = Message.obtain();
        messageObtain.what = 1004;
        messageObtain.arg1 = this.mType.getType();
        messageObtain.arg2 = EDataState.DATA_STATE_DISCONNECTED.getState();
        handleMessage(messageObtain);
        removeCallbacksAndMessages(null);
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        MsgProcInterface msgProcInterface = (MsgProcInterface) this.mMapMsgHandler.get(Integer.valueOf(message.what));
        if (msgProcInterface != null) {
            ImsLog.i(this.mSlotId, "Apn :: apn=" + this.mType + ", msg=" + message.what + ", proc=" + ((String) sEventToString.get(Integer.valueOf(message.what))));
            msgProcInterface.procMsg(message);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public void addListener(IApn.Listener listener) {
        this.mListeners.add(listener);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public void removeListener(IApn.Listener listener) {
        this.mListeners.remove(listener);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public String getApn() {
        String str = this.mApnString;
        return str != null ? str : this.mType.getString();
    }

    public boolean isConnected() {
        int i = this.mPreciseDcState;
        return (i == -1 || i == 0 || i == 1) ? false : true;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public int getDataState() {
        return this.mDataState;
    }

    protected void setDataState(int i) {
        if (this.mDataState != i) {
            this.mDataState = i;
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public int getIpcanCategory() {
        return this.mIpcanCategory;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public int getIpVersion() {
        if (isConnected()) {
            int i = this.mApnProtocol;
            if (i == 0) {
                return EIpVersion.IPV4V6.getInt();
            }
            if (i == 1) {
                return EIpVersion.IPV6V4.getInt();
            }
        }
        if (this.mDcSettings != null) {
            if (this.mType.getType() == 9 && this.mDcSettings.getEmergencyPreferredIpVersion() == 0) {
                return EIpVersion.IPV4V6.getInt();
            }
            if (this.mType.getType() == 1 && this.mDcSettings.getPreferredIpVersion() == 0) {
                return EIpVersion.IPV4V6.getInt();
            }
        }
        return EIpVersion.IPV6V4.getInt();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IApn
    public Network getCachedNetwork() {
        ImsNetworkCallback imsNetworkCallback = this.mNetworkCallback;
        if (imsNetworkCallback != null) {
            return imsNetworkCallback.getCachedNetwork();
        }
        ImsNetworkCallback imsNetworkCallback2 = this.mNetworkMonitoringCallback;
        if (imsNetworkCallback2 != null) {
            return imsNetworkCallback2.getCachedNetwork();
        }
        return null;
    }

    @Override // android.os.Handler
    public String toString() {
        return ", ApnType= " + this.mType + ", DataState= " + this.mDataState + ", APNState= " + this.mAPNState;
    }

    protected void registerCallback(int i) {
        NetworkRequest networkRequestBuild;
        ImsLog.i(this.mSlotId, "Apn=" + this.mType.getString() + ", events=" + i);
        if (i == 0) {
            return;
        }
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        NetworkRequest.Builder builderAddTransportType = new NetworkRequest.Builder().addTransportType(0);
        if (DeviceConfig.isMultiSimEnabled()) {
            this.mSubId = MSimUtils.getSubId(this.mSlotId);
            registerConfigListener();
            builderAddTransportType.setNetworkSpecifier(new TelephonyNetworkSpecifier.Builder().setSubscriptionId(this.mSubId).build());
        }
        if (this.mType.getType() == 1) {
            networkRequestBuild = builderAddTransportType.addCapability(4).build();
        } else if (this.mType.getType() == 2) {
            networkRequestBuild = builderAddTransportType.addCapability(12).build();
        } else if (this.mType.getType() == 3) {
            networkRequestBuild = builderAddTransportType.addCapability(9).build();
        } else {
            networkRequestBuild = this.mType.getType() == 9 ? builderAddTransportType.addCapability(10).build() : null;
        }
        ImsNetworkCallback imsNetworkCallback = this.mNetworkMonitoringCallback;
        if (imsNetworkCallback == null) {
            ImsNetworkCallback imsNetworkCallback2 = new ImsNetworkCallback(this.mType.getType(), i, this);
            this.mNetworkMonitoringCallback = imsNetworkCallback2;
            imsNetworkCallback2.setSlotId(this.mSlotId);
        } else {
            imsNetworkCallback.setEvents(i);
        }
        if (networkRequestBuild != null) {
            connectivityManagerProxy.registerNetworkCallback(networkRequestBuild, this.mNetworkMonitoringCallback, this);
            this.mIsMonitoringCallbackRegistered = true;
        }
    }

    protected void unregisterCallback() {
        ImsLog.i(this.mSlotId, "Apn=" + this.mType.getString());
        if (this.mNetworkMonitoringCallback != null) {
            this.mIsMonitoringCallbackRegistered = false;
            try {
                getConnectivityManagerProxy().unregisterNetworkCallback(this.mNetworkMonitoringCallback);
            } catch (IllegalArgumentException e) {
                ImsLog.e("" + e);
            }
        }
    }

    protected void requestNetwork() {
        NetworkRequest networkRequestBuild;
        ImsLog.i(this.mSlotId, "Apn=" + this.mType.getString());
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        NetworkRequest.Builder builderAddTransportType = new NetworkRequest.Builder().addTransportType(0);
        if (DeviceConfig.isMultiSimEnabled()) {
            int subId = MSimUtils.getSubId(this.mSlotId);
            if (this.mType.getType() != 9 || MSimUtils.isValidSubId(subId)) {
                builderAddTransportType.setNetworkSpecifier(new TelephonyNetworkSpecifier.Builder().setSubscriptionId(subId).build());
            }
        }
        if (this.mType.getType() == 1) {
            if (!this.mDcSettings.isImsPdnRequestWithoutMmtelRequired()) {
                builderAddTransportType.addCapability(33);
            }
            networkRequestBuild = builderAddTransportType.addCapability(4).build();
        } else if (this.mType.getType() == 2) {
            networkRequestBuild = builderAddTransportType.addCapability(12).build();
        } else if (this.mType.getType() == 3) {
            networkRequestBuild = builderAddTransportType.addCapability(9).build();
        } else {
            networkRequestBuild = this.mType.getType() == 9 ? builderAddTransportType.addCapability(10).build() : null;
        }
        if (this.mNetworkCallback == null) {
            ImsNetworkCallback imsNetworkCallback = new ImsNetworkCallback(this.mType.getType(), this);
            this.mNetworkCallback = imsNetworkCallback;
            imsNetworkCallback.setSlotId(this.mSlotId);
        }
        if (networkRequestBuild != null) {
            connectivityManagerProxy.requestNetwork(networkRequestBuild, this.mNetworkCallback, this);
        }
    }

    protected void releaseNetwork() {
        ImsLog.d(this.mSlotId, "Apn=" + this.mType.getString());
        if (this.mNetworkCallback != null) {
            try {
                getConnectivityManagerProxy().unregisterNetworkCallback(this.mNetworkCallback);
            } catch (IllegalArgumentException e) {
                ImsLog.e("" + e);
            }
            this.mNetworkCallback.cleanUp();
            this.mNetworkCallback = null;
        }
    }

    protected final void registerHandler(int i, MsgProcInterface msgProcInterface) {
        this.mMapMsgHandler.put(Integer.valueOf(i), msgProcInterface);
    }

    protected void setApnReqState(EApnReqState eApnReqState) {
        this.mAPNState = eApnReqState;
    }

    protected void registerConfigListener() {
        if (this.mConfigListener == null) {
            this.mConfigListener = new ConfigInterface.Listener() { // from class: com.android.imsstack.core.agents.dcm.Apn.1
                @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
                public void onCarrierConfigChanged(int i, int i2) {
                    Apn.this.handleCarrierConfigChanged(i, i2);
                }
            };
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
            if (configInterface != null) {
                configInterface.addListener(this.mConfigListener);
            }
        }
    }

    protected void unregisterConfigListener() {
        if (this.mConfigListener != null) {
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
            if (configInterface != null) {
                configInterface.removeListener(this.mConfigListener);
            }
            this.mConfigListener = null;
        }
    }

    protected boolean notifyDataConnectionIpcanChanged(int i) {
        int ipcanCategory = getIpcanCategory(i);
        if (this.mIpcanCategory == ipcanCategory) {
            return false;
        }
        ImsLog.i(this.mSlotId, "type = " + this.mType.getString() + " , old cat = " + this.mIpcanCategory + " , curr cat = " + ipcanCategory);
        this.mIpcanCategory = ipcanCategory;
        ISystem iSystem = this.mSystem;
        if (iSystem == null) {
            return true;
        }
        iSystem.notifyDataConnectionIpcanChanged(this.mType.getType(), this.mIpcanCategory);
        return true;
    }

    protected void notifyPdnConnectionFailed(EApnType eApnType, int i) {
        ImsLog.i(this.mSlotId, "apnType : " + eApnType + ", smCause : " + i);
        IDcNetWatcher iDcNetWatcher = this.mDcNetWatcher;
        if (iDcNetWatcher != null) {
            iDcNetWatcher.notifyPdnConnectionFailed(eApnType, i);
        }
    }

    protected boolean hasLocalAddress(int i) {
        IDcApn iDcApn = this.mDcApn;
        return (iDcApn == null || iDcApn.getLocalAddress(this.mType.getType(), i) == null) ? false : true;
    }

    protected boolean isIpChanged() {
        IDcApn iDcApn = this.mDcApn;
        if (iDcApn != null) {
            String cachedLocalAddress = iDcApn.getCachedLocalAddress(this.mType.getType());
            String localAddress = this.mDcApn.getLocalAddress(this.mType.getType(), 0);
            if (cachedLocalAddress != null && localAddress != null) {
                return !cachedLocalAddress.equals(localAddress);
            }
        }
        return true;
    }

    protected void sendDataStateUpdateMessage(EApnType eApnType, EDataState eDataState) {
        ImsLog.i(this.mSlotId, "apnType : " + eApnType + ", state : " + eDataState);
        IDcNetWatcher iDcNetWatcher = this.mDcNetWatcher;
        if (iDcNetWatcher != null) {
            iDcNetWatcher.notifyDataConnectionState(eApnType, eDataState);
        }
        Message messageObtain = Message.obtain();
        messageObtain.what = 1004;
        messageObtain.arg1 = eApnType.getType();
        messageObtain.arg2 = eDataState.getState();
        sendMessage(messageObtain);
    }

    protected void handleIpcanCategory(LinkProperties linkProperties) {
        if (this.mType.getType() == 1 || this.mType.getType() == 9 || this.mType.getType() == 3) {
            removeMessages(1011);
            if (linkProperties != null && linkProperties.getInterfaceName() != null && (this.mNetworkCallback == null || linkProperties.getInterfaceName().equals(this.mNetworkCallback.getActiveIfaceName()))) {
                sendEmptyMessage(1011);
            } else {
                sendEmptyMessageDelayed(1011, 300L);
            }
        }
    }

    protected void handleCarrierConfigChanged(int i, int i2) {
        if (i2 == this.mSubId) {
            return;
        }
        ImsLog.d("onCarrierConfigChanged :: subId=" + this.mSubId + "->" + i2 + ", slotId=" + i);
        if (this.mIsMonitoringCallbackRegistered) {
            unregisterCallback();
            registerCallback(this.mNetworkMonitoringCallback.getEvents());
        }
    }

    protected void notifyIpcanCategoryChanged(int i) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IApn.Listener) it.next()).onIpcanCategoryChanged(this.mType.getType(), i);
        }
    }

    protected void notifyHandoverStateChanged(int i, int i2, int i3) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IApn.Listener) it.next()).onHandoverStateChanged(i, i2, i3);
        }
    }

    protected void notifyConnectionStateChanged(int i, int i2, int i3) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IApn.Listener) it.next()).onPreciseDataConnectionStateChanged(this.mType.getType(), i, i2, i3);
        }
    }

    protected static SystemServiceProxy.ConnectivityManagerProxy getConnectivityManagerProxy() {
        return (SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class);
    }

    public class ImsNetworkCallback extends ConnectivityManager.NetworkCallback {
        protected String mActiveIfaceName;
        protected LinkProperties mCachedLinkProperties;
        private int mEvents;
        protected boolean mIsPendingOnAvailable;
        protected Network mNetwork;
        private int mSlotId;
        private Handler mTarget;
        private final int mType;

        ImsNetworkCallback(int i, Handler handler) {
            this(i, 65535, handler);
        }

        ImsNetworkCallback(int i, int i2, Handler handler) {
            this.mNetwork = null;
            this.mCachedLinkProperties = null;
            this.mIsPendingOnAvailable = false;
            this.mActiveIfaceName = null;
            this.mType = i;
            this.mEvents = i2;
            this.mTarget = handler;
        }

        public void cleanUp() {
            this.mEvents = 0;
            Handler handler = this.mTarget;
            if (handler != null) {
                handler.removeCallbacksAndMessages(null);
                this.mTarget = null;
            }
        }

        public int getType() {
            return this.mType;
        }

        public Network getCachedNetwork() {
            return this.mNetwork;
        }

        public int getEvents() {
            return this.mEvents;
        }

        public String getActiveIfaceName() {
            return this.mActiveIfaceName;
        }

        public void setEvents(int i) {
            this.mEvents = i;
        }

        public void setSlotId(int i) {
            this.mSlotId = i;
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            Network network2 = this.mNetwork;
            if (network2 != null && !network2.equals(network)) {
                onLost(this.mNetwork);
            }
            cacheLinkProperties(network);
            this.mNetwork = network;
            if (isEventSet(1)) {
                ImsLog.i(this.mSlotId, "network=" + network + ", type=" + this.mType);
                if (this.mCachedLinkProperties == null) {
                    ImsLog.w(this.mSlotId, "no LinkProperties");
                    this.mIsPendingOnAvailable = true;
                } else {
                    Handler handler = this.mTarget;
                    if (handler != null) {
                        Message.obtain(handler, 101).sendToTarget();
                    }
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLosing(Network network, int i) {
            if (isEventSet(2)) {
                ImsLog.i(this.mSlotId, "network=" + network + ", maxMsToLive=" + i);
                Handler handler = this.mTarget;
                if (handler != null) {
                    Message.obtain(handler, 105, i, 0).sendToTarget();
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            clearLinkProperties();
            this.mNetwork = null;
            if (isEventSet(4)) {
                ImsLog.i(this.mSlotId, "ImsNetworkCallback :: onLost=" + network + ", Type=" + this.mType);
                Handler handler = this.mTarget;
                if (handler != null) {
                    Message.obtain(handler, 107).sendToTarget();
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onUnavailable() {
            clearLinkProperties();
            if (isEventSet(8)) {
                ImsLog.i(this.mSlotId, "network is unavailable");
                Handler handler = this.mTarget;
                if (handler != null) {
                    Message.obtain(handler, 106).sendToTarget();
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            if (this.mIsPendingOnAvailable) {
                ImsLog.w(this.mSlotId, "network is connected");
                this.mIsPendingOnAvailable = false;
                onAvailable(network);
            }
            if (isEventSet(16)) {
                boolean z = ImsLog.DBG;
                int i = this.mSlotId;
                if (z) {
                    ImsLog.d(i, "network=" + network + ", capabilities=" + networkCapabilities);
                } else {
                    ImsLog.i(i, "network=" + network);
                }
                Handler handler = this.mTarget;
                if (handler != null) {
                    Message.obtain(handler, 103).sendToTarget();
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            boolean zIsIpChanged = isIpChanged(linkProperties);
            boolean zIsPcscfChanged = isPcscfChanged(linkProperties);
            this.mActiveIfaceName = linkProperties.getInterfaceName();
            if (zIsIpChanged || zIsPcscfChanged) {
                cacheLinkProperties(network);
            }
            if (isEventSet(128) || isEventSet(64)) {
                boolean z = ImsLog.DBG;
                int i = this.mSlotId;
                if (z) {
                    ImsLog.d(i, "network=" + network + ", linkProperties=" + linkProperties + ", ipChanged=" + zIsIpChanged);
                } else {
                    ImsLog.i(i, "network=" + network + ", ipChanged=" + zIsIpChanged);
                }
                Handler handler = this.mTarget;
                if (handler == null) {
                    return;
                }
                if (handler.hasMessages(1011)) {
                    this.mTarget.removeMessages(1011);
                    Message.obtain(this.mTarget, 1011).sendToTarget();
                }
                if (isEventSet(64) && zIsIpChanged) {
                    Message.obtain(this.mTarget, 1001).sendToTarget();
                }
                if (isEventSet(128) && zIsPcscfChanged) {
                    Message.obtain(this.mTarget, 1002).sendToTarget();
                }
            }
        }

        protected void cacheLinkProperties(Network network) {
            this.mCachedLinkProperties = Apn.getConnectivityManagerProxy().getLinkProperties(network);
        }

        protected void clearLinkProperties() {
            this.mCachedLinkProperties = null;
        }

        protected boolean isEventSet(int i) {
            return (this.mEvents & i) != 0;
        }

        protected boolean isIpChanged(LinkProperties linkProperties) {
            String[] ipAddress;
            LinkProperties linkProperties2 = this.mCachedLinkProperties;
            if (linkProperties2 == null || linkProperties == null || isIdenticalAddresses(linkProperties2, linkProperties)) {
                return false;
            }
            LinkProperties linkProperties3 = this.mCachedLinkProperties;
            if (linkProperties3 != null) {
                List<LinkAddress> linkAddresses = linkProperties3.getLinkAddresses();
                if (linkAddresses.isEmpty()) {
                    ImsLog.w(this.mSlotId, "cached LinkAddresses is empty, ");
                    if (linkProperties.getLinkAddresses().isEmpty()) {
                        return false;
                    }
                    ImsLog.w(this.mSlotId, "new LinkAddresses is not empty");
                    return true;
                }
                ipAddress = getIpAddress(linkAddresses);
            } else {
                ipAddress = null;
            }
            List<LinkAddress> linkAddresses2 = linkProperties.getLinkAddresses();
            if (linkAddresses2.isEmpty()) {
                ImsLog.w(this.mSlotId, "new LinkAddresses is empty, ");
                return false;
            }
            String[] ipAddress2 = getIpAddress(linkAddresses2);
            if (ipAddress != null && ipAddress2 != null) {
                printAddress("cached ip address", ipAddress);
                printAddress("new ip address", ipAddress2);
                if (ipAddress.length != ipAddress2.length) {
                    return true;
                }
                return !new HashSet(Arrays.asList(ipAddress)).equals(new HashSet(Arrays.asList(ipAddress2)));
            }
            return false;
        }

        protected boolean isPcscfChanged(LinkProperties linkProperties) {
            LinkProperties linkProperties2;
            if (getType() == 1 && (linkProperties2 = this.mCachedLinkProperties) != null && linkProperties != null) {
                List pcscfServers = linkProperties2.getPcscfServers();
                if (pcscfServers.isEmpty()) {
                    ImsLog.d(this.mSlotId, "cached Pcscf Server is empty");
                    if (linkProperties.getPcscfServers().isEmpty()) {
                        return false;
                    }
                    ImsLog.d(this.mSlotId, "new Pcscf Server is not empty");
                    return true;
                }
                List pcscfServers2 = linkProperties.getPcscfServers();
                if (pcscfServers2.isEmpty()) {
                    ImsLog.d(this.mSlotId, "new Pcscf Server is empty");
                    return false;
                }
                String[] pcscfAddress = getPcscfAddress(pcscfServers);
                String[] pcscfAddress2 = getPcscfAddress(pcscfServers2);
                if (pcscfAddress != null && pcscfAddress2 != null) {
                    printAddress("cached pcscf", pcscfAddress);
                    printAddress("new pcscf", pcscfAddress2);
                    if (pcscfAddress.length != pcscfAddress2.length) {
                        return true;
                    }
                    int length = pcscfAddress2.length;
                    for (int i = 0; i < length; i++) {
                        if (!pcscfAddress[i].equals(pcscfAddress2[i])) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        private String[] getIpAddress(Collection collection) {
            if (collection == null) {
                return null;
            }
            HashSet hashSet = new HashSet();
            Iterator it = collection.iterator();
            while (it.hasNext()) {
                LinkAddress linkAddress = (LinkAddress) it.next();
                if (linkAddress == null) {
                    ImsLog.w(this.mSlotId, "linkAddress is null");
                } else {
                    InetAddress address = linkAddress.getAddress();
                    if (address == null) {
                        ImsLog.w(this.mSlotId, "Resolving InetAddress failed - " + linkAddress);
                    } else if (address.isAnyLocalAddress() || address.isLinkLocalAddress() || address.isLoopbackAddress()) {
                        ImsLog.w(this.mSlotId, "Invalid InetAddress - " + linkAddress);
                    } else if ((address instanceof Inet4Address) || (address instanceof Inet6Address)) {
                        String hostAddress = address.getHostAddress();
                        hashSet.add(hostAddress);
                        String str = address instanceof Inet6Address ? "IPv6" : "IPv4";
                        ImsLog.i(this.mSlotId, "Saving valid " + str + " address: " + hostAddress);
                    }
                }
            }
            return (String[]) hashSet.toArray(new String[0]);
        }

        private String[] getPcscfAddress(Collection collection) {
            if (collection == null) {
                return null;
            }
            HashSet hashSet = new HashSet();
            Iterator it = collection.iterator();
            while (it.hasNext()) {
                InetAddress inetAddress = (InetAddress) it.next();
                if (inetAddress != null && !inetAddress.isAnyLocalAddress() && !inetAddress.isLinkLocalAddress() && !inetAddress.isLoopbackAddress() && ((inetAddress instanceof Inet4Address) || (inetAddress instanceof Inet6Address))) {
                    hashSet.add(inetAddress.getHostAddress());
                }
            }
            return (String[]) hashSet.toArray(new String[0]);
        }

        private boolean isIdenticalAddresses(LinkProperties linkProperties, LinkProperties linkProperties2) {
            List addresses = linkProperties.getAddresses();
            List addresses2 = linkProperties2.getAddresses();
            return addresses.size() == addresses2.size() && addresses.containsAll(addresses2);
        }

        private void printAddress(String str, String[] strArr) {
            StringBuilder sb = new StringBuilder();
            sb.append(str);
            sb.append(" : ");
            for (String str2 : strArr) {
                sb.append(str2);
                sb.append(" / ");
            }
            ImsLog.d(this.mSlotId, sb.toString());
        }
    }

    public class HandleDataStateChanged implements MsgProcInterface {
        protected HandleDataStateChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            if (Apn.this.mSystem == null) {
                return;
            }
            int i = message.arg1;
            int i2 = message.arg2;
            int state = EDataState.DATA_STATE_CONNECT_FAILED.getState();
            Apn apn = Apn.this;
            if (i2 == state) {
                ImsLog.w(apn.mSlotId, "Data Connection failed : apnType=" + i);
                Apn.this.mSystem.notifyDataConnectionFailed(i);
                return;
            }
            ImsLog.i(apn.mSlotId, "apnType=" + i + ", dataState=" + i2);
            Apn.this.mSystem.notifyDataConnectionStateChanged(i, i2);
        }
    }

    public class HandleTransportTypeChanged implements MsgProcInterface {
        protected HandleTransportTypeChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsTrafficInterface imsTrafficInterface;
            ImsLog.i(Apn.this.mSlotId, "HandleTransportTypeChanged");
            Apn apn = Apn.this;
            if (apn.notifyDataConnectionIpcanChanged(apn.mNetworkType)) {
                Apn apn2 = Apn.this;
                apn2.notifyIpcanCategoryChanged(apn2.mIpcanCategory);
                if (Apn.this.mType.getType() != 1 || (imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class)) == null) {
                    return;
                }
                Apn apn3 = Apn.this;
                imsTrafficInterface.setWlan(apn3.mIpcanCategory == 1, apn3.mSlotId);
            }
        }
    }

    public class HandlePreciseDataConnectionStateChanged implements MsgProcInterface {
        protected HandlePreciseDataConnectionStateChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            int protocol;
            Object obj = message.obj;
            if (obj == null) {
                ImsLog.w(Apn.this.mSlotId, "msg.obj is null");
                return;
            }
            PreciseDataConnectionState preciseDataConnectionState = (PreciseDataConnectionState) obj;
            ApnSetting apnSetting = preciseDataConnectionState.getApnSetting();
            int state = preciseDataConnectionState.getState();
            int networkType = preciseDataConnectionState.getNetworkType();
            int lastCauseCode = preciseDataConnectionState.getLastCauseCode();
            if (state == 0) {
                if (Apn.this.mPreciseDcState == 1 && lastCauseCode != 0) {
                    handleInitialConnectionFailure(lastCauseCode);
                }
                Apn apn = Apn.this;
                apn.mNetworkType = 0;
                apn.updateCrossSimStatus(state, 0);
            } else if (state == 5) {
                handleHandoverStart(networkType);
            } else if (state == 2) {
                Apn apn2 = Apn.this;
                if (networkType == 0) {
                    ImsLog.w(apn2.mSlotId, "Unknown network type");
                    return;
                }
                if (apn2.mPreciseDcState == 5) {
                    if (isIpcanChanged(networkType)) {
                        handleHandoverSuccess(networkType);
                    } else {
                        handleHandoverFailure(networkType, lastCauseCode);
                    }
                } else if (apnSetting != null) {
                    String apnName = apnSetting.getApnName();
                    if (apnName != null && !apnName.equals("(null)")) {
                        Apn.this.mApnString = apnName;
                    }
                    Apn apn3 = Apn.this;
                    IDcNetWatcher iDcNetWatcher = apn3.mDcNetWatcher;
                    if (iDcNetWatcher != null) {
                        if (iDcNetWatcher.isDataNetworkRoaming()) {
                            protocol = apnSetting.getRoamingProtocol();
                        } else {
                            protocol = apnSetting.getProtocol();
                        }
                        apn3.mApnProtocol = protocol;
                    }
                }
                Apn.this.updateCrossSimStatus(state, networkType);
                int i = Apn.this.mNetworkType;
                if (i != networkType) {
                    if (i == 0 || isIpcanChanged(networkType)) {
                        Apn.this.handleIpcanCategory(preciseDataConnectionState.getLinkProperties());
                    }
                    ImsLog.i(Apn.this.mSlotId, "network type :: " + Apn.this.mNetworkType + " >> " + networkType);
                    Apn.this.mNetworkType = networkType;
                }
            } else if (state == 3) {
                Apn apn4 = Apn.this;
                apn4.updateCrossSimStatus(state, apn4.mNetworkType);
                handleNetworkSuspended();
            }
            Apn apn5 = Apn.this;
            if (apn5.mPreciseDcState != state) {
                apn5.mPreciseDcState = state;
                ImsLog.i(apn5.mSlotId, "notifyConnectionStateChanged : apnType=" + Apn.this.mType.getString() + ", dataState=" + state);
                Apn.this.notifyConnectionStateChanged(state, lastCauseCode, networkType);
            }
        }

        private void handleHandoverStart(int i) {
            Apn.this.notifyHandoverStateChanged(11, i, 0);
        }

        private void handleHandoverSuccess(int i) {
            Apn.this.notifyHandoverStateChanged(12, i, 0);
        }

        private void handleHandoverFailure(int i, int i2) {
            Apn.this.notifyHandoverStateChanged(13, i, i2);
        }

        private void handleInitialConnectionFailure(int i) {
            ImsLog.i(Apn.this.mSlotId, "handleInitialConnectionFailed");
            Message messageObtain = Message.obtain();
            messageObtain.what = 1006;
            messageObtain.obj = Integer.valueOf(i);
            Apn.this.sendMessage(messageObtain);
        }

        private boolean handleNetworkSuspended() {
            if (Apn.this.mMapMsgHandler.get(108) == null) {
                return false;
            }
            ImsLog.i(Apn.this.mSlotId, "handleNetworkSuspended");
            Message messageObtain = Message.obtain();
            messageObtain.what = 108;
            Apn.this.sendMessage(messageObtain);
            return true;
        }

        private boolean isIpcanChanged(int i) {
            return (Apn.this.mNetworkType == 18) != (i == 18);
        }
    }
}
