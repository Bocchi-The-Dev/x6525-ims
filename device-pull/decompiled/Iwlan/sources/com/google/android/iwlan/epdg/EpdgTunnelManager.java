package com.google.android.iwlan.epdg;

import android.content.Context;
import android.net.ConnectivityDiagnosticsManager;
import android.net.ConnectivityManager;
import android.net.InetAddresses;
import android.net.IpPrefix;
import android.net.IpSecManager;
import android.net.IpSecTransform;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.eap.EapAkaInfo;
import android.net.eap.EapInfo;
import android.net.eap.EapSessionConfig;
import android.net.ipsec.ike.ChildSessionCallback;
import android.net.ipsec.ike.ChildSessionConfiguration;
import android.net.ipsec.ike.ChildSessionParams;
import android.net.ipsec.ike.IkeFqdnIdentification;
import android.net.ipsec.ike.IkeIdentification;
import android.net.ipsec.ike.IkeKeyIdIdentification;
import android.net.ipsec.ike.IkeRfc822AddrIdentification;
import android.net.ipsec.ike.IkeSession;
import android.net.ipsec.ike.IkeSessionCallback;
import android.net.ipsec.ike.IkeSessionConfiguration;
import android.net.ipsec.ike.IkeSessionConnectionInfo;
import android.net.ipsec.ike.IkeSessionParams;
import android.net.ipsec.ike.IkeTrafficSelector;
import android.net.ipsec.ike.TunnelModeChildSessionParams;
import android.net.ipsec.ike.exceptions.IkeException;
import android.net.ipsec.ike.exceptions.IkeIOException;
import android.net.ipsec.ike.exceptions.IkeProtocolException;
import android.net.ipsec.ike.ike3gpp.Ike3gppBackoffTimer;
import android.net.ipsec.ike.ike3gpp.Ike3gppExtension;
import android.net.ipsec.ike.ike3gpp.Ike3gppN1ModeInformation;
import android.net.ipsec.ike.ike3gpp.Ike3gppParams;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.system.OsConstants;
import android.telephony.TelephonyManager;
import android.telephony.data.NetworkSliceInfo;
import android.util.Log;
import com.google.android.iwlan.ErrorPolicyManager;
import com.google.android.iwlan.IwlanCarrierConfig;
import com.google.android.iwlan.IwlanError;
import com.google.android.iwlan.IwlanHelper;
import com.google.android.iwlan.TunnelMetricsInterface$OnClosedMetrics;
import com.google.android.iwlan.TunnelMetricsInterface$OnOpenedMetrics;
import com.google.android.iwlan.exceptions.IwlanSimNotReadyException;
import com.google.android.iwlan.flags.FeatureFlags;
import com.google.android.iwlan.flags.FeatureFlagsImpl;
import com.google.android.iwlan.proto.MetricsAtom;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public class EpdgTunnelManager {
    private final String TAG;
    private final Map mApnNameToCurrentToken;
    private final Map mApnNameToIpsecTransform;
    private final Map mApnNameToTunnelConfig;
    private ConnectivityDiagnosticsManager.ConnectivityDiagnosticsCallback mConnectivityDiagnosticsCallback;
    private final Context mContext;
    private Network mDefaultNetwork;
    protected EpdgMonitor mEpdgMonitor;
    private final EpdgSelector mEpdgSelector;
    private long mEpdgServerSelectionDuration;
    private long mEpdgServerSelectionStartTime;
    private final FeatureFlags mFeatureFlags;
    private Handler mHandler;
    private boolean mHasConnectedToEpdg;
    private final IkeSessionCreator mIkeSessionCreator;
    private Network mIkeSessionNetwork;
    private long mIkeTunnelEstablishmentStartTime;
    private final IpSecManager mIpSecManager;
    private final Map mMetricsAtomForNetwork;
    private byte[] mNextReauthId;
    private final Queue mPendingBringUpRequests;
    private final EpdgSelector.EpdgSelectorCallback mSelectorCallback;
    private final int mSlotId;
    private int mTransactionId;
    private static final int LIFETIME_MARGIN_SEC_MINIMUM = 60;
    private static final int IKE_RETRANS_TIMEOUT_MS_MAX = 1800000;
    private static long sLastUnderlyingNetworkValidationMs = 0;
    private static final Object sLastUnderlyingNetworkValidationLock = new Object();
    private static final InetAddress DUMMY_ADDR = InetAddresses.parseNumericAddress("192.0.2.0");
    private static final Map mTunnelManagerInstances = new ConcurrentHashMap();
    private static final Set VALID_ENCRYPTION_ALGOS = Set.of(12, 13);
    private static final Set VALID_AEAD_ALGOS = Set.of(18, 19, 20);

    private int getMetricsTriggerReason(int i) {
        if (i == 0) {
            return 1;
        }
        if (i != 1) {
            return i != 2 ? 0 : 3;
        }
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getMetricsValidationResult(int i) {
        if (i == 0) {
            return 1;
        }
        if (i == 1) {
            return 2;
        }
        if (i != 2) {
            return i != 3 ? 0 : 4;
        }
        return 3;
    }

    static boolean isValidApnProtocol(int i) {
        return i == 0 || i == 2 || i == 1;
    }

    boolean isUnderlyingNetworkValidationRequired(int i) {
        if (i == 4 || i == 8) {
            return true;
        }
        switch (i) {
            case 12:
            case 13:
            case 14:
                return true;
            default:
                return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String bringdownReasonToString(int i) {
        switch (i) {
            case 0:
                return "BRINGDOWN_REASON_UNKNOWN";
            case 1:
                return "BRINGDOWN_REASON_DISABLE_N1_MODE";
            case 2:
                return "BRINGDOWN_REASON_ENABLE_N1_MODE";
            case 3:
                return "BRINGDOWN_REASON_SERVICE_OUT_OF_SYNC";
            case 4:
                return "BRINGDOWN_REASON_IN_DEACTIVATING_STATE";
            case 5:
                return "BRINGDOWN_REASON_NETWORK_UPDATE_WHEN_TUNNEL_IN_BRINGUP";
            case 6:
                return "BRINGDOWN_REASON_DEACTIVATE_DATA_CALL";
            default:
                return "Unknown(" + i + ")";
        }
    }

    class TunnelConfig {
        private long mBackoffTime;
        private List mDnsAddrList;
        private final InetAddress mEpdgAddress;
        final EpdgTunnelCallback mEpdgTunnelCallback;
        IwlanError mError;
        private final IpSecManager.IpSecTunnelInterface mIface;
        final IkeSession mIkeSession;
        private IkeSessionState mIkeSessionState;
        private List mInternalAddrList;
        private boolean mIsBackoffTimeValid;
        private final boolean mIsEmergency;
        private List mPcscfAddrList;
        private NetworkSliceInfo mSliceInfo;
        private final InetAddress mSrcIpv6Address;
        private final int mSrcIpv6AddressPrefixLen;
        private Network mUnderlyingNetwork;

        public TunnelConfig(IkeSession ikeSession, EpdgTunnelCallback epdgTunnelCallback, IpSecManager.IpSecTunnelInterface ipSecTunnelInterface, InetAddress inetAddress, int i, boolean z, InetAddress inetAddress2, Network network) {
            List list = Collections.EMPTY_LIST;
            this.mPcscfAddrList = list;
            this.mDnsAddrList = list;
            this.mInternalAddrList = list;
            this.mIsBackoffTimeValid = false;
            this.mEpdgTunnelCallback = epdgTunnelCallback;
            this.mIkeSession = ikeSession;
            this.mError = new IwlanError(0);
            this.mSrcIpv6Address = inetAddress;
            this.mSrcIpv6AddressPrefixLen = i;
            this.mIface = ipSecTunnelInterface;
            setIkeSessionState(IkeSessionState.IKE_SESSION_INIT_IN_PROGRESS);
            this.mIsEmergency = z;
            this.mEpdgAddress = inetAddress2;
            this.mUnderlyingNetwork = network;
        }

        IkeSessionState getIkeSessionState() {
            return this.mIkeSessionState;
        }

        void setIkeSessionState(IkeSessionState ikeSessionState) {
            this.mIkeSessionState = ikeSessionState;
        }

        NetworkSliceInfo getSliceInfo() {
            return this.mSliceInfo;
        }

        void setSliceInfo(NetworkSliceInfo networkSliceInfo) {
            this.mSliceInfo = networkSliceInfo;
        }

        boolean isBackoffTimeValid() {
            return this.mIsBackoffTimeValid;
        }

        long getBackoffTime() {
            return this.mBackoffTime;
        }

        void setBackoffTime(long j) {
            this.mIsBackoffTimeValid = true;
            this.mBackoffTime = j;
        }

        EpdgTunnelCallback getEpdgTunnelCallback() {
            return this.mEpdgTunnelCallback;
        }

        List getPcscfAddrList() {
            return this.mPcscfAddrList;
        }

        void setPcscfAddrList(List list) {
            this.mPcscfAddrList = list;
        }

        List getDnsAddrList() {
            return this.mDnsAddrList;
        }

        void setDnsAddrList(List list) {
            this.mDnsAddrList = list;
        }

        List getInternalAddrList() {
            return this.mInternalAddrList;
        }

        boolean isPrefixSameAsSrcIP(LinkAddress linkAddress) {
            if (linkAddress.isIpv6() && linkAddress.getPrefixLength() == this.mSrcIpv6AddressPrefixLen) {
                return new IpPrefix(linkAddress.getAddress(), linkAddress.getPrefixLength()).equals(new IpPrefix(this.mSrcIpv6Address, this.mSrcIpv6AddressPrefixLen));
            }
            return false;
        }

        void setInternalAddrList(List list) {
            this.mInternalAddrList = new ArrayList(list);
            if (getSrcIpv6Address() != null) {
                Iterator it = list.iterator();
                while (it.hasNext()) {
                    LinkAddress linkAddress = (LinkAddress) it.next();
                    if (isPrefixSameAsSrcIP(linkAddress)) {
                        this.mInternalAddrList.remove(linkAddress);
                        this.mInternalAddrList.add(new LinkAddress(this.mSrcIpv6Address, this.mSrcIpv6AddressPrefixLen));
                        Log.d(EpdgTunnelManager.this.TAG, "Network assigned IP replaced OLD:" + list + " NEW:" + this.mInternalAddrList);
                        return;
                    }
                }
            }
        }

        IkeSession getIkeSession() {
            return this.mIkeSession;
        }

        IwlanError getError() {
            return this.mError;
        }

        void setError(IwlanError iwlanError) {
            this.mError = iwlanError;
        }

        IpSecManager.IpSecTunnelInterface getIface() {
            return this.mIface;
        }

        InetAddress getSrcIpv6Address() {
            return this.mSrcIpv6Address;
        }

        boolean isEmergency() {
            return this.mIsEmergency;
        }

        InetAddress getEpdgAddress() {
            return this.mEpdgAddress;
        }

        boolean hasTunnelOpened() {
            return (this.mInternalAddrList.isEmpty() || this.mIface == null) ? false : true;
        }

        public void setUnderlyingNetwork(Network network) {
            this.mUnderlyingNetwork = network;
        }

        public Network getUnderlyingNetwork() {
            return this.mUnderlyingNetwork;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("TunnelConfig { ");
            if (this.mSliceInfo != null) {
                sb.append("mSliceInfo: ");
                sb.append(this.mSliceInfo);
                sb.append(", ");
            }
            if (this.mIsBackoffTimeValid) {
                sb.append("mBackoffTime: ");
                sb.append(this.mBackoffTime);
                sb.append(", ");
            }
            sb.append(" }");
            return sb.toString();
        }
    }

    class TmIkeSessionCallback implements IkeSessionCallback {
        private final String mApnName;
        private final int mToken;

        TmIkeSessionCallback(String str, int i) {
            this.mApnName = str;
            this.mToken = i;
        }

        @Override // android.net.ipsec.ike.IkeSessionCallback
        public void onOpened(IkeSessionConfiguration ikeSessionConfiguration) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Ike session opened for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(10, new IkeSessionOpenedData(this.mApnName, this.mToken, ikeSessionConfiguration)).sendToTarget();
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // android.net.ipsec.ike.IkeSessionCallback
        public void onClosed() {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Ike session closed for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(5, new SessionClosedData(this.mApnName, this.mToken, null)).sendToTarget();
        }

        @Override // android.net.ipsec.ike.IkeSessionCallback
        public void onClosedWithException(IkeException ikeException) {
            EpdgTunnelManager.this.mNextReauthId = null;
            EpdgTunnelManager.this.onSessionClosedWithException(ikeException, this.mApnName, this.mToken, 5);
        }

        public void onError(IkeProtocolException ikeProtocolException) {
            Log.d(EpdgTunnelManager.this.TAG, "Ike session onError for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mNextReauthId = null;
            Log.d(EpdgTunnelManager.this.TAG, "ErrorType:" + ikeProtocolException.getErrorType() + " ErrorData:" + ikeProtocolException.getMessage());
        }

        public void onIkeSessionConnectionInfoChanged(IkeSessionConnectionInfo ikeSessionConnectionInfo) {
            if (EpdgTunnelManager.this.mHandler == null) {
                Log.d(EpdgTunnelManager.this.TAG, "Handler unavailable");
                return;
            }
            Network network = ikeSessionConnectionInfo.getNetwork();
            Log.d(EpdgTunnelManager.this.TAG, "Ike session connection info changed for apn: " + this.mApnName + " with token: " + this.mToken + " Network: " + network);
            EpdgTunnelManager.this.mHandler.obtainMessage(11, new IkeSessionConnectionInfoData(this.mApnName, this.mToken, ikeSessionConnectionInfo)).sendToTarget();
        }

        public void onLivenessStatusChanged(int i) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Ike liveness status changed for apn: " + this.mApnName + " with status: " + i);
            int i2 = 2;
            if (i != 0 && i != 1 && i != 2 && i != 3) {
                i2 = 4;
                if (i == 4 || i != 5) {
                    i2 = 3;
                }
            }
            EpdgTunnelManager.this.mHandler.obtainMessage(13, new IkeSessionValidationStatusData(this.mApnName, this.mToken, i2)).sendToTarget();
        }
    }

    class TmIke3gppCallback implements Ike3gppExtension.Ike3gppDataListener {
        private final String mApnName;
        private final int mToken;

        private TmIke3gppCallback(String str, int i) {
            this.mApnName = str;
            this.mToken = i;
        }

        public void onIke3gppDataReceived(List list) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
            } else {
                epdgTunnelManager.mHandler.obtainMessage(12, new Ike3gppDataReceived(this.mApnName, this.mToken, list)).sendToTarget();
            }
        }
    }

    class TmChildSessionCallback implements ChildSessionCallback {
        private final String mApnName;
        private final int mToken;

        TmChildSessionCallback(String str, int i) {
            this.mApnName = str;
            this.mToken = i;
        }

        @Override // android.net.ipsec.ike.ChildSessionCallback
        public void onOpened(ChildSessionConfiguration childSessionConfiguration) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "onOpened child session for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(2, new TunnelOpenedData(this.mApnName, this.mToken, childSessionConfiguration.getInternalDnsServers(), childSessionConfiguration.getInternalAddresses())).sendToTarget();
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // android.net.ipsec.ike.ChildSessionCallback
        public void onClosed() {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "onClosed child session for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(3, new SessionClosedData(this.mApnName, this.mToken, null)).sendToTarget();
        }

        @Override // android.net.ipsec.ike.ChildSessionCallback
        public void onClosedWithException(IkeException ikeException) {
            EpdgTunnelManager.this.onSessionClosedWithException(ikeException, this.mApnName, this.mToken, 3);
        }

        public void onIpSecTransformsMigrated(IpSecTransform ipSecTransform, IpSecTransform ipSecTransform2) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Transforms migrated for apn: " + this.mApnName + " with token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(7, new IpsecTransformData(ipSecTransform, 0, this.mApnName, this.mToken)).sendToTarget();
            EpdgTunnelManager.this.mHandler.obtainMessage(7, new IpsecTransformData(ipSecTransform2, 1, this.mApnName, this.mToken)).sendToTarget();
        }

        @Override // android.net.ipsec.ike.ChildSessionCallback
        public void onIpSecTransformCreated(IpSecTransform ipSecTransform, int i) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Transform created, direction: " + i + ", apn: " + this.mApnName + ", token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(7, new IpsecTransformData(ipSecTransform, i, this.mApnName, this.mToken)).sendToTarget();
        }

        @Override // android.net.ipsec.ike.ChildSessionCallback
        public void onIpSecTransformDeleted(IpSecTransform ipSecTransform, int i) {
            Handler handler = EpdgTunnelManager.this.mHandler;
            EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
            if (handler == null) {
                Log.d(epdgTunnelManager.TAG, "Handler unavailable");
                return;
            }
            Log.d(epdgTunnelManager.TAG, "Transform deleted, direction: " + i + ", apn: " + this.mApnName + ", token: " + this.mToken);
            EpdgTunnelManager.this.mHandler.obtainMessage(8, new IpsecTransformData(ipSecTransform, i, this.mApnName, this.mToken)).sendToTarget();
        }
    }

    private EpdgTunnelManager(Context context, int i, FeatureFlags featureFlags) {
        this(context, i, featureFlags, new IkeSessionCreator(), new EpdgSelector(context, i, featureFlags));
    }

    EpdgTunnelManager(Context context, int i, FeatureFlags featureFlags, IkeSessionCreator ikeSessionCreator, EpdgSelector epdgSelector) {
        this.mMetricsAtomForNetwork = new ConcurrentHashMap();
        this.mPendingBringUpRequests = new ArrayDeque();
        this.mTransactionId = 0;
        this.mApnNameToTunnelConfig = new ConcurrentHashMap();
        this.mApnNameToIpsecTransform = new ConcurrentHashMap();
        this.mApnNameToCurrentToken = new ConcurrentHashMap();
        this.mNextReauthId = null;
        this.mEpdgServerSelectionDuration = 0L;
        this.mEpdgServerSelectionStartTime = 0L;
        this.mIkeTunnelEstablishmentStartTime = 0L;
        this.mEpdgMonitor = new EpdgMonitor();
        this.mSelectorCallback = new EpdgSelector.EpdgSelectorCallback() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager.1
            @Override // com.google.android.iwlan.epdg.EpdgSelector.EpdgSelectorCallback
            public void onServerListChanged(int i2, List list) {
                EpdgTunnelManager.this.sendSelectionRequestComplete(list, new IwlanError(0), i2);
            }

            @Override // com.google.android.iwlan.epdg.EpdgSelector.EpdgSelectorCallback
            public void onError(int i2, IwlanError iwlanError) {
                EpdgTunnelManager.this.sendSelectionRequestComplete(null, iwlanError, i2);
            }
        };
        this.mContext = context;
        this.mSlotId = i;
        this.mFeatureFlags = featureFlags;
        this.mIkeSessionCreator = ikeSessionCreator;
        this.mIpSecManager = (IpSecManager) context.getSystemService(IpSecManager.class);
        this.mEpdgSelector = epdgSelector;
        this.TAG = EpdgTunnelManager.class.getSimpleName() + "[" + i + "]";
        initHandler();
        registerConnectivityDiagnosticsCallback();
    }

    private void registerConnectivityDiagnosticsCallback() {
        Context context = this.mContext;
        Objects.requireNonNull(context);
        ConnectivityDiagnosticsManager connectivityDiagnosticsManager = (ConnectivityDiagnosticsManager) context.getSystemService(ConnectivityDiagnosticsManager.class);
        NetworkRequest networkRequestBuild = new NetworkRequest.Builder().addTransportType(0).addTransportType(1).build();
        this.mConnectivityDiagnosticsCallback = new ConnectivityDiagnosticsManager.ConnectivityDiagnosticsCallback() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager.2
            @Override // android.net.ConnectivityDiagnosticsManager.ConnectivityDiagnosticsCallback
            public void onConnectivityReportAvailable(ConnectivityDiagnosticsManager.ConnectivityReport connectivityReport) {
                Network network = connectivityReport.getNetwork();
                int i = connectivityReport.getAdditionalInfo().getInt("networkValidationResult");
                if (EpdgTunnelManager.this.mMetricsAtomForNetwork.containsKey(network)) {
                    EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
                    epdgTunnelManager.reportValidationMetricsAtom(network, epdgTunnelManager.getMetricsValidationResult(i), true);
                }
            }
        };
        connectivityDiagnosticsManager.registerConnectivityDiagnosticsCallback(networkRequestBuild, new HandlerExecutor(this.mHandler), this.mConnectivityDiagnosticsCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportValidationMetricsAtom(Network network, int i, boolean z) {
        if (this.mMetricsAtomForNetwork.containsKey(network)) {
            MetricsAtom metricsAtom = (MetricsAtom) this.mMetricsAtomForNetwork.get(network);
            metricsAtom.setValidationResult(i);
            metricsAtom.setValidationTriggered(z);
            metricsAtom.setValidationDurationMills(z ? (int) (IwlanHelper.elapsedRealtime() - metricsAtom.getValidationStartTimeMills()) : 0);
            Log.d(this.TAG, "reportValidationMetricsAtom: reason=" + metricsAtom.getTriggerReason() + " validationResult=" + metricsAtom.getValidationResult() + " transportType=" + metricsAtom.getValidationTransportType() + " duration=" + metricsAtom.getValidationDurationMills() + " validationTriggered=" + metricsAtom.getValidationTriggered());
            metricsAtom.sendMetricsData();
            this.mMetricsAtomForNetwork.remove(network);
        }
    }

    MetricsAtom getValidationMetricsAtom(Network network) {
        return (MetricsAtom) this.mMetricsAtomForNetwork.get(network);
    }

    private void unregisterConnectivityDiagnosticsCallback() {
        Context context = this.mContext;
        Objects.requireNonNull(context);
        ConnectivityDiagnosticsManager connectivityDiagnosticsManager = (ConnectivityDiagnosticsManager) context.getSystemService(ConnectivityDiagnosticsManager.class);
        if (connectivityDiagnosticsManager != null) {
            connectivityDiagnosticsManager.unregisterConnectivityDiagnosticsCallback(this.mConnectivityDiagnosticsCallback);
        }
    }

    void initHandler() {
        this.mHandler = new TmHandler(getLooper());
    }

    Looper getLooper() {
        HandlerThread handlerThread = new HandlerThread("EpdgTunnelManagerThread");
        handlerThread.start();
        return handlerThread.getLooper();
    }

    public static EpdgTunnelManager getInstance(final Context context, final int i) {
        return (EpdgTunnelManager) mTunnelManagerInstances.computeIfAbsent(Integer.valueOf(i), new Function() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda3
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return EpdgTunnelManager.m102$r8$lambda$wFYvtbM6wRFr5Q14TOagQkBXpI(context, i, (Integer) obj);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$wFYvtbM6wRFr5Q14TOagQkB-XpI, reason: not valid java name */
    public static /* synthetic */ EpdgTunnelManager m102$r8$lambda$wFYvtbM6wRFr5Q14TOagQkBXpI(Context context, int i, Integer num) {
        return new EpdgTunnelManager(context, i, new FeatureFlagsImpl());
    }

    public static void resetAllInstances() {
        mTunnelManagerInstances.clear();
        sLastUnderlyingNetworkValidationMs = 0L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset() {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.getLooper().quit();
            this.mHandler = null;
        }
        this.mApnNameToTunnelConfig.forEach(new BiConsumer() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda5
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                this.f$0.lambda$reset$1((String) obj, (EpdgTunnelManager.TunnelConfig) obj2);
            }
        });
        this.mApnNameToTunnelConfig.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$reset$1(String str, TunnelConfig tunnelConfig) {
        tunnelConfig.getIkeSession().kill();
        IpSecManager.IpSecTunnelInterface iface = tunnelConfig.getIface();
        if (iface != null) {
            iface.close();
        }
        IpsecTransformData ipsecTransformData = (IpsecTransformData) this.mApnNameToIpsecTransform.get(str);
        if (ipsecTransformData != null) {
            ipsecTransformData.getTransform().close();
            this.mApnNameToIpsecTransform.remove(str);
        }
    }

    public static void deinit() {
        mTunnelManagerInstances.values().forEach(new Consumer() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((EpdgTunnelManager) obj).reset();
            }
        });
    }

    public void closeTunnel(String str, boolean z, EpdgTunnelCallback epdgTunnelCallback, int i) {
        this.mHandler.obtainMessage(1, new TunnelBringdownRequest(str, z, epdgTunnelCallback, i)).sendToTarget();
    }

    public void updateNetwork(Network network, LinkProperties linkProperties) {
        this.mHandler.obtainMessage(9, new UpdateNetworkWrapper(network, linkProperties)).sendToTarget();
    }

    public boolean bringUpTunnel(TunnelSetupRequest tunnelSetupRequest, EpdgTunnelCallback epdgTunnelCallback) {
        String strApnName = tunnelSetupRequest.apnName();
        if (getTunnelSetupRequestApnName(tunnelSetupRequest) == null) {
            Log.e(this.TAG, "APN is null.");
            return false;
        }
        if (isTunnelConfigContainExistApn(strApnName)) {
            Log.e(this.TAG, "Tunnel exists for apn:" + strApnName);
            return false;
        }
        if (!isValidApnProtocol(tunnelSetupRequest.apnIpProtocol())) {
            Log.e(this.TAG, "Invalid protocol for APN");
            return false;
        }
        int iPduSessionId = tunnelSetupRequest.pduSessionId();
        if (iPduSessionId < 0 || iPduSessionId > 15) {
            Log.e(this.TAG, "Invalid pduSessionId: " + iPduSessionId);
            return false;
        }
        this.mHandler.obtainMessage(0, new TunnelRequestWrapper(tunnelSetupRequest, epdgTunnelCallback)).sendToTarget();
        return true;
    }

    private IkeSessionParams tryBuildIkeSessionParams(TunnelSetupRequest tunnelSetupRequest, String str, int i, InetAddress inetAddress) {
        try {
            return buildIkeSessionParams(tunnelSetupRequest, str, i, inetAddress);
        } catch (IwlanSimNotReadyException unused) {
            return null;
        }
    }

    private IpSecManager.IpSecTunnelInterface tryCreateIpSecTunnelInterface() {
        try {
            IpSecManager ipSecManager = this.mIpSecManager;
            InetAddress inetAddress = DUMMY_ADDR;
            return ipSecManager.createIpSecTunnelInterface(inetAddress, inetAddress, this.mDefaultNetwork);
        } catch (IpSecManager.ResourceUnavailableException | IOException e) {
            Log.e(this.TAG, "Failed to create tunnel interface. " + e);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBringUpTunnel(TunnelRequestWrapper tunnelRequestWrapper, InetAddress inetAddress) {
        TunnelSetupRequest setupRequest = tunnelRequestWrapper.getSetupRequest();
        EpdgTunnelCallback epdgTunnelCallback = tunnelRequestWrapper.getEpdgTunnelCallback();
        String strApnName = setupRequest.apnName();
        Log.d(this.TAG, "Bringing up tunnel for apn: " + strApnName + " ePDG: " + inetAddress.getHostAddress());
        int iIncrementAndGetCurrentTokenForApn = incrementAndGetCurrentTokenForApn(strApnName);
        IkeSessionParams ikeSessionParamsTryBuildIkeSessionParams = tryBuildIkeSessionParams(setupRequest, strApnName, iIncrementAndGetCurrentTokenForApn, inetAddress);
        if (ikeSessionParamsTryBuildIkeSessionParams == null) {
            IwlanError iwlanError = new IwlanError(6);
            reportIwlanError(strApnName, iwlanError);
            epdgTunnelCallback.onClosed(strApnName, iwlanError, ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(strApnName)).build());
            return;
        }
        IpSecManager.IpSecTunnelInterface ipSecTunnelInterfaceTryCreateIpSecTunnelInterface = tryCreateIpSecTunnelInterface();
        if (ipSecTunnelInterfaceTryCreateIpSecTunnelInterface == null) {
            IwlanError iwlanError2 = new IwlanError(5);
            reportIwlanError(strApnName, iwlanError2);
            epdgTunnelCallback.onClosed(strApnName, iwlanError2, ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(strApnName)).build());
        } else {
            this.mIkeTunnelEstablishmentStartTime = System.currentTimeMillis();
            putApnNameToTunnelConfig(strApnName, getIkeSessionCreator().createIkeSession(this.mContext, ikeSessionParamsTryBuildIkeSessionParams, buildChildSessionParams(setupRequest), Executors.newSingleThreadExecutor(), getTmIkeSessionCallback(strApnName, iIncrementAndGetCurrentTokenForApn), new TmChildSessionCallback(strApnName, iIncrementAndGetCurrentTokenForApn)), epdgTunnelCallback, ipSecTunnelInterfaceTryCreateIpSecTunnelInterface, setupRequest.srcIpv6Address().isPresent() ? (InetAddress) setupRequest.srcIpv6Address().get() : null, setupRequest.srcIpv6AddressPrefixLength(), setupRequest.isEmergency(), inetAddress, ikeSessionParamsTryBuildIkeSessionParams.getNetwork());
        }
    }

    class IkeSessionCreator {
        IkeSessionCreator() {
        }

        public IkeSession createIkeSession(Context context, IkeSessionParams ikeSessionParams, ChildSessionParams childSessionParams, Executor executor, IkeSessionCallback ikeSessionCallback, ChildSessionCallback childSessionCallback) {
            return new IkeSession(context, ikeSessionParams, childSessionParams, executor, ikeSessionCallback, childSessionCallback);
        }
    }

    private ChildSessionParams buildChildSessionParams(TunnelSetupRequest tunnelSetupRequest) {
        int iApnIpProtocol = tunnelSetupRequest.apnIpProtocol();
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.child_sa_rekey_hard_timer_sec_int");
        int configInt2 = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.child_sa_rekey_soft_timer_sec_int");
        if (!isValidChildSessionLifetime(configInt, configInt2)) {
            if (configInt > 14400 && configInt2 > 120) {
                configInt2 = 14400 - LIFETIME_MARGIN_SEC_MINIMUM;
                configInt = 14400;
            } else {
                configInt = IwlanCarrierConfig.getDefaultConfigInt("iwlan.child_sa_rekey_hard_timer_sec_int");
                configInt2 = IwlanCarrierConfig.getDefaultConfigInt("iwlan.child_sa_rekey_soft_timer_sec_int");
            }
            Log.d(this.TAG, "Invalid child session lifetime values, set hard: " + configInt + ", soft: " + configInt2);
        }
        TunnelModeChildSessionParams.Builder lifetimeSeconds = new TunnelModeChildSessionParams.Builder().setLifetimeSeconds(configInt, configInt2);
        EpdgChildSaProposal epdgChildSaProposalCreateEpdgChildSaProposal = createEpdgChildSaProposal();
        if (IwlanCarrierConfig.getConfigBoolean(this.mContext, this.mSlotId, "iwlan.add_ke_to_child_session_rekey_bool")) {
            epdgChildSaProposalCreateEpdgChildSaProposal.enableAddChildSessionRekeyKePayload();
        }
        if (isChildSessionAeadAlgosAvailable()) {
            lifetimeSeconds.addChildSaProposal(epdgChildSaProposalCreateEpdgChildSaProposal.buildProposedChildSaAeadProposal());
        } else {
            lifetimeSeconds.addChildSaProposal(epdgChildSaProposalCreateEpdgChildSaProposal.buildProposedChildSaProposal());
        }
        if (IwlanCarrierConfig.getConfigBoolean(this.mContext, this.mSlotId, "iwlan.supports_child_session_multiple_sa_proposals_bool")) {
            if (isChildSessionAeadAlgosAvailable() && isChildSessionNonAeadAlgosAvailable()) {
                lifetimeSeconds.addChildSaProposal(epdgChildSaProposalCreateEpdgChildSaProposal.buildProposedChildSaProposal());
            }
            lifetimeSeconds.addChildSaProposal(epdgChildSaProposalCreateEpdgChildSaProposal.buildSupportedChildSaAeadProposal());
            lifetimeSeconds.addChildSaProposal(epdgChildSaProposalCreateEpdgChildSaProposal.buildSupportedChildSaProposal());
        }
        boolean zIsPresent = tunnelSetupRequest.srcIpv4Address().isPresent();
        boolean zIsPresent2 = tunnelSetupRequest.srcIpv6Address().isPresent();
        if (zIsPresent || zIsPresent2) {
            if (zIsPresent) {
                lifetimeSeconds.addInternalAddressRequest((Inet4Address) tunnelSetupRequest.srcIpv4Address().get());
                lifetimeSeconds.addInternalDnsServerRequest(OsConstants.AF_INET);
                lifetimeSeconds.addInboundTrafficSelectors(getDefaultTrafficSelectorIpv4());
                lifetimeSeconds.addOutboundTrafficSelectors(getDefaultTrafficSelectorIpv4());
            }
            if (zIsPresent2) {
                lifetimeSeconds.addInternalAddressRequest((Inet6Address) tunnelSetupRequest.srcIpv6Address().get(), tunnelSetupRequest.srcIpv6AddressPrefixLength());
                lifetimeSeconds.addInternalDnsServerRequest(OsConstants.AF_INET6);
                lifetimeSeconds.addInboundTrafficSelectors(getDefaultTrafficSelectorIpv6());
                lifetimeSeconds.addOutboundTrafficSelectors(getDefaultTrafficSelectorIpv6());
            }
        } else {
            if (iApnIpProtocol == 0 || iApnIpProtocol == 2) {
                int i = OsConstants.AF_INET;
                lifetimeSeconds.addInternalAddressRequest(i);
                lifetimeSeconds.addInternalDnsServerRequest(i);
                lifetimeSeconds.addInboundTrafficSelectors(getDefaultTrafficSelectorIpv4());
                lifetimeSeconds.addOutboundTrafficSelectors(getDefaultTrafficSelectorIpv4());
            }
            if (iApnIpProtocol == 1 || iApnIpProtocol == 2) {
                int i2 = OsConstants.AF_INET6;
                lifetimeSeconds.addInternalAddressRequest(i2);
                lifetimeSeconds.addInternalDnsServerRequest(i2);
                lifetimeSeconds.addInboundTrafficSelectors(getDefaultTrafficSelectorIpv6());
                lifetimeSeconds.addOutboundTrafficSelectors(getDefaultTrafficSelectorIpv6());
            }
        }
        return lifetimeSeconds.build();
    }

    private static IkeTrafficSelector getDefaultTrafficSelectorIpv4() {
        return new IkeTrafficSelector(0, 65535, InetAddresses.parseNumericAddress("0.0.0.0"), InetAddresses.parseNumericAddress("255.255.255.255"));
    }

    private static IkeTrafficSelector getDefaultTrafficSelectorIpv6() {
        return new IkeTrafficSelector(0, 65535, InetAddresses.parseNumericAddress("::"), InetAddresses.parseNumericAddress("ffff:ffff:ffff:ffff:ffff:ffff:ffff:ffff"));
    }

    private boolean needIncludeInitialContact(InetAddress inetAddress) {
        return !this.mEpdgMonitor.isConnectedEpdg(inetAddress);
    }

    private String getMobileDeviceIdentity() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        Objects.requireNonNull(telephonyManager);
        TelephonyManager telephonyManagerCreateForSubscriptionId = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId));
        if (telephonyManagerCreateForSubscriptionId == null) {
            return null;
        }
        String imei = telephonyManagerCreateForSubscriptionId.getImei();
        if (imei == null || imei.length() != 15) {
            Log.i(this.TAG, "Unable to query valid Mobile Device Identity (IMEI)!");
            return null;
        }
        String deviceSoftwareVersion = telephonyManagerCreateForSubscriptionId.getDeviceSoftwareVersion();
        return (deviceSoftwareVersion == null || deviceSoftwareVersion.length() != 2) ? imei : imei.substring(0, imei.length() - 1).concat(deviceSoftwareVersion);
    }

    private IkeSessionParams buildIkeSessionParams(TunnelSetupRequest tunnelSetupRequest, String str, int i, InetAddress inetAddress) {
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.ike_rekey_hard_timer_in_sec");
        int configInt2 = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.ike_rekey_soft_timer_sec_int");
        if (!isValidIkeSessionLifetime(configInt, configInt2)) {
            if (configInt > 86400 && configInt2 > 120) {
                configInt2 = 86400 - LIFETIME_MARGIN_SEC_MINIMUM;
                configInt = 86400;
            } else {
                configInt = IwlanCarrierConfig.getDefaultConfigInt("iwlan.ike_rekey_hard_timer_in_sec");
                configInt2 = IwlanCarrierConfig.getDefaultConfigInt("iwlan.ike_rekey_soft_timer_sec_int");
            }
            Log.d(this.TAG, "Invalid ike session lifetime values, set hard: " + configInt + ", soft: " + configInt2);
        }
        IkeSessionParams.Builder dpdDelaySeconds = new IkeSessionParams.Builder().setDscp(46).setServerHostname(inetAddress.getHostAddress()).setLocalIdentification(getLocalIdentification()).setRemoteIdentification(getId(tunnelSetupRequest.apnName(), false)).setAuthEap(null, getEapConfig()).setNetwork(this.mDefaultNetwork).addIkeOption(0).addIkeOption(2).addIkeOption(5).setLifetimeSeconds(configInt, configInt2).setRetransmissionTimeoutsMillis(getRetransmissionTimeoutsFromConfig()).setDpdDelaySeconds(getDpdDelayFromConfig());
        EpdgIkeSaProposal epdgIkeSaProposalCreateEpdgIkeSaProposal = createEpdgIkeSaProposal();
        if (isIkeSessionAeadAlgosAvailable()) {
            dpdDelaySeconds.addIkeSaProposal(epdgIkeSaProposalCreateEpdgIkeSaProposal.buildProposedIkeSaAeadProposal());
        } else {
            dpdDelaySeconds.addIkeSaProposal(epdgIkeSaProposalCreateEpdgIkeSaProposal.buildProposedIkeSaProposal());
        }
        if (IwlanCarrierConfig.getConfigBoolean(this.mContext, this.mSlotId, "iwlan.supports_ike_session_multiple_sa_proposals_bool")) {
            if (isIkeSessionAeadAlgosAvailable() && isIkeSessionNonAeadAlgosAvailable()) {
                dpdDelaySeconds.addIkeSaProposal(epdgIkeSaProposalCreateEpdgIkeSaProposal.buildProposedIkeSaProposal());
            }
            dpdDelaySeconds.addIkeSaProposal(epdgIkeSaProposalCreateEpdgIkeSaProposal.buildSupportedIkeSaAeadProposal());
            dpdDelaySeconds.addIkeSaProposal(epdgIkeSaProposalCreateEpdgIkeSaProposal.buildSupportedIkeSaProposal());
        }
        if (needIncludeInitialContact(inetAddress)) {
            dpdDelaySeconds.addIkeOption(4);
            Log.d(this.TAG, "IKE_OPTION_INITIAL_CONTACT");
        }
        if (IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_authentication_method_int") == 0) {
            dpdDelaySeconds.addIkeOption(1);
        }
        if (tunnelSetupRequest.requestPcscf()) {
            int iApnIpProtocol = tunnelSetupRequest.apnIpProtocol();
            if (iApnIpProtocol == 0 || iApnIpProtocol == 2) {
                dpdDelaySeconds.addPcscfServerRequest(OsConstants.AF_INET);
            }
            if (iApnIpProtocol == 1 || iApnIpProtocol == 2) {
                dpdDelaySeconds.addPcscfServerRequest(OsConstants.AF_INET6);
            }
        }
        if (inetAddress instanceof Inet6Address) {
            dpdDelaySeconds.removeIkeOption(2);
        }
        dpdDelaySeconds.setIke3gppExtension(buildIke3gppExtension(tunnelSetupRequest, str, i));
        int configInt3 = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.natt_keep_alive_timer_sec_int");
        if (configInt3 < 10 || configInt3 > 120) {
            Log.d(this.TAG, "Falling back to default natt keep alive timer" + configInt3);
            configInt3 = IwlanCarrierConfig.getDefaultConfigInt("iwlan.natt_keep_alive_timer_sec_int");
        }
        dpdDelaySeconds.setNattKeepAliveDelaySeconds(configInt3);
        return dpdDelaySeconds.build();
    }

    private Ike3gppExtension buildIke3gppExtension(TunnelSetupRequest tunnelSetupRequest, String str, int i) {
        String mobileDeviceIdentity;
        Ike3gppParams.Builder builder = new Ike3gppParams.Builder();
        if (IwlanCarrierConfig.getConfigBoolean(this.mContext, this.mSlotId, "iwlan.ike_device_identity_supported_bool") && (mobileDeviceIdentity = getMobileDeviceIdentity()) != null) {
            Log.d(this.TAG, "DEVICE_IDENTITY set in Ike3gppParams");
            builder.setMobileDeviceIdentity(mobileDeviceIdentity);
        }
        if (tunnelSetupRequest.pduSessionId() != 0) {
            builder.setPduSessionId((byte) tunnelSetupRequest.pduSessionId());
        }
        return new Ike3gppExtension(builder.build(), new TmIke3gppCallback(str, i));
    }

    private boolean isChildSessionAeadAlgosAvailable() {
        for (int i : IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_child_session_aead_algorithms_int_array")) {
            if (validateConfig(i, VALID_AEAD_ALGOS, "encryption algorithm")) {
                return true;
            }
        }
        return false;
    }

    private boolean isChildSessionNonAeadAlgosAvailable() {
        for (int i : IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_child_session_encryption_algorithms_int_array")) {
            if (validateConfig(i, VALID_ENCRYPTION_ALGOS, "encryption algorithm")) {
                return true;
            }
        }
        return false;
    }

    private boolean isIkeSessionAeadAlgosAvailable() {
        for (int i : IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_ike_session_aead_algorithms_int_array")) {
            if (validateConfig(i, VALID_AEAD_ALGOS, "encryption algorithm")) {
                return true;
            }
        }
        return false;
    }

    private boolean isIkeSessionNonAeadAlgosAvailable() {
        for (int i : IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_ike_session_encryption_algorithms_int_array")) {
            if (validateConfig(i, VALID_ENCRYPTION_ALGOS, "encryption algorithm")) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidChildSessionLifetime(int i, int i2) {
        return i >= 300 && i <= 14400 && i2 >= 120 && i - i2 >= LIFETIME_MARGIN_SEC_MINIMUM;
    }

    private boolean isValidIkeSessionLifetime(int i, int i2) {
        return i >= 300 && i <= 86400 && i2 >= 120 && i - i2 >= LIFETIME_MARGIN_SEC_MINIMUM;
    }

    private void createEpdgSaProposal(EpdgSaProposal epdgSaProposal, boolean z) {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        epdgSaProposal.addProposedDhGroups(IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.diffie_hellman_groups_int_array"));
        if (z) {
            str = "iwlan.supported_child_session_encryption_algorithms_int_array";
        } else {
            str = "iwlan.supported_ike_session_encryption_algorithms_int_array";
        }
        int[] configIntArray = IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, str);
        for (int i : configIntArray) {
            if (i == 12) {
                if (z) {
                    str5 = "iwlan.child_session_aes_cbc_key_size_int_array";
                } else {
                    str5 = "iwlan.ike_session_encryption_aes_cbc_key_size_int_array";
                }
                epdgSaProposal.addProposedEncryptionAlgorithm(i, IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, str5));
            }
            if (i == 13) {
                if (z) {
                    str4 = "iwlan.child_session_aes_ctr_key_size_int_array";
                } else {
                    str4 = "iwlan.ike_session_encryption_aes_ctr_key_size_int_array";
                }
                epdgSaProposal.addProposedEncryptionAlgorithm(i, IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, str4));
            }
        }
        if (configIntArray.length > 0) {
            epdgSaProposal.addProposedIntegrityAlgorithm(IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_integrity_algorithms_int_array"));
        }
        if (z) {
            str2 = "iwlan.supported_child_session_aead_algorithms_int_array";
        } else {
            str2 = "iwlan.supported_ike_session_aead_algorithms_int_array";
        }
        for (int i2 : IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, str2)) {
            if (validateConfig(i2, VALID_AEAD_ALGOS, "encryption algorithm") && (i2 == 18 || i2 == 19 || i2 == 20)) {
                if (z) {
                    str3 = "iwlan.child_session_aes_gcm_key_size_int_array";
                } else {
                    str3 = "iwlan.ike_session_encryption_aes_gcm_key_size_int_array";
                }
                epdgSaProposal.addProposedAeadAlgorithm(i2, IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, str3));
            }
        }
        if (IwlanCarrierConfig.getConfigBoolean(this.mContext, this.mSlotId, "iwlan.ike_sa_transforms_reorder_bool")) {
            epdgSaProposal.enableReorderingSaferProposals();
        }
    }

    private EpdgChildSaProposal createEpdgChildSaProposal() {
        EpdgChildSaProposal epdgChildSaProposal = new EpdgChildSaProposal();
        createEpdgSaProposal(epdgChildSaProposal, true);
        return epdgChildSaProposal;
    }

    private EpdgIkeSaProposal createEpdgIkeSaProposal() {
        EpdgIkeSaProposal epdgIkeSaProposal = new EpdgIkeSaProposal();
        createEpdgSaProposal(epdgIkeSaProposal, false);
        epdgIkeSaProposal.addProposedPrfAlgorithm(IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.supported_prf_algorithms_int_array"));
        return epdgIkeSaProposal;
    }

    private boolean validateConfig(int i, Set set, String str) {
        if (set.contains(Integer.valueOf(i))) {
            return true;
        }
        Log.e(this.TAG, "Invalid config value for " + str + ":" + i);
        return false;
    }

    private IkeIdentification getLocalIdentification() throws IwlanSimNotReadyException {
        String nai = IwlanHelper.getNai(this.mContext, this.mSlotId, this.mNextReauthId);
        if (nai == null) {
            throw new IwlanSimNotReadyException("Nai is null.");
        }
        Log.d(this.TAG, "getLocalIdentification: Nai: ".concat(nai));
        return getId(nai, true);
    }

    private IkeIdentification getId(String str, boolean z) {
        String str2;
        if (z) {
            str2 = "iwlan.ike_local_id_type_int";
        } else {
            str2 = "iwlan.ike_remote_id_type_int";
        }
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, str2);
        if (configInt == 2) {
            return new IkeFqdnIdentification(str);
        }
        if (configInt == 3) {
            return new IkeRfc822AddrIdentification(str);
        }
        if (configInt == 11) {
            return new IkeKeyIdIdentification(str.getBytes(StandardCharsets.US_ASCII));
        }
        throw new IllegalArgumentException("Invalid local Identity type: " + configInt);
    }

    private EapSessionConfig getEapConfig() throws IwlanSimNotReadyException {
        int subId = IwlanHelper.getSubId(this.mContext, this.mSlotId);
        String nai = IwlanHelper.getNai(this.mContext, this.mSlotId, null);
        if (nai == null) {
            throw new IwlanSimNotReadyException("Nai is null.");
        }
        EapSessionConfig.EapAkaOption eapAkaOptionBuild = this.mNextReauthId != null ? new EapSessionConfig.EapAkaOption.Builder().setReauthId(this.mNextReauthId).build() : null;
        Log.d(this.TAG, "getEapConfig: Nai: ".concat(nai));
        return new EapSessionConfig.Builder().setEapAkaConfig(subId, 2, eapAkaOptionBuild).setEapIdentity(nai.getBytes(StandardCharsets.US_ASCII)).build();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSessionClosedWithException(IkeException ikeException, String str, int i, int i2) {
        Log.e(this.TAG, "Closing tunnel with exception for apn: " + str + " with token: " + i + " sessionType:" + i2);
        ikeException.printStackTrace();
        this.mHandler.obtainMessage(i2, new SessionClosedData(str, i, ikeException)).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEpdgSelectionOrFirstTunnelBringUpInProgress() {
        return ((this.mHasConnectedToEpdg || this.mApnNameToTunnelConfig.isEmpty()) && this.mPendingBringUpRequests.isEmpty()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IwlanError getErrorFromIkeException(IkeException ikeException, IkeSessionState ikeSessionState) {
        IwlanError iwlanError;
        if (ikeException instanceof IkeIOException) {
            iwlanError = new IwlanError(ikeSessionState.getErrorType(), ikeException);
        } else {
            iwlanError = new IwlanError(ikeException);
        }
        Log.e(this.TAG, "Closing tunnel: error: " + iwlanError + " state: " + ikeSessionState);
        return iwlanError;
    }

    final class TmHandler extends Handler {
        TunnelLinkProperties buildTunnelLinkProperties(TunnelConfig tunnelConfig) {
            return TunnelLinkProperties.builder().setInternalAddresses(tunnelConfig.getInternalAddrList()).setDnsAddresses(tunnelConfig.getDnsAddrList()).setPcscfAddresses(tunnelConfig.getPcscfAddrList()).setIfaceName(tunnelConfig.getIface().getInterfaceName()).setSliceInfo(tunnelConfig.getSliceInfo()).setUnderlyingNetwork(tunnelConfig.getUnderlyingNetwork()).build();
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            IwlanError error;
            IwlanError epdgError;
            Log.d(EpdgTunnelManager.this.TAG, "msg.what = " + EpdgTunnelManager.eventToString(message.what));
            switch (message.what) {
                case 2:
                case 3:
                case 5:
                case 7:
                case 8:
                case 10:
                case 11:
                case 12:
                case 13:
                    IkeEventData ikeEventData = (IkeEventData) message.obj;
                    if (EpdgTunnelManager.this.isObsoleteToken(ikeEventData.mApnName, ikeEventData.mToken)) {
                        Log.d(EpdgTunnelManager.this.TAG, EpdgTunnelManager.eventToString(message.what) + " for obsolete token " + ikeEventData.mToken);
                        return;
                    }
                    break;
            }
            switch (message.what) {
                case 0:
                    handleTunnelBringUpRequest((TunnelRequestWrapper) message.obj);
                    return;
                case 1:
                    TunnelBringdownRequest tunnelBringdownRequest = (TunnelBringdownRequest) message.obj;
                    String str = tunnelBringdownRequest.mApnName;
                    boolean z = tunnelBringdownRequest.mForceClose;
                    int i = tunnelBringdownRequest.mBringDownReason;
                    TunnelConfig tunnelConfig = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str);
                    if (tunnelConfig == null) {
                        Log.w(EpdgTunnelManager.this.TAG, "Bringdown request: No tunnel exists for apn: " + str + ", forced: " + z + ", bringdown reason: " + EpdgTunnelManager.bringdownReasonToString(i));
                    } else if (z) {
                        tunnelConfig.getIkeSession().kill();
                    } else {
                        tunnelConfig.getIkeSession().close();
                    }
                    int iClosePendingRequestsForApn = EpdgTunnelManager.this.closePendingRequestsForApn(str);
                    if (iClosePendingRequestsForApn > 0) {
                        Log.d(EpdgTunnelManager.this.TAG, "Closed " + iClosePendingRequestsForApn + " pending requests for apn: " + str + ", bringdown reason: " + EpdgTunnelManager.bringdownReasonToString(i));
                    }
                    if (tunnelConfig == null && iClosePendingRequestsForApn == 0) {
                        IwlanError iwlanError = new IwlanError(9);
                        EpdgTunnelManager.this.reportIwlanError(str, iwlanError);
                        tunnelBringdownRequest.mEpdgTunnelCallback.onClosed(str, iwlanError, ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(str)).build());
                        return;
                    }
                    return;
                case 2:
                    TunnelOpenedData tunnelOpenedData = (TunnelOpenedData) message.obj;
                    String str2 = tunnelOpenedData.mApnName;
                    TunnelConfig tunnelConfig2 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str2);
                    tunnelConfig2.setDnsAddrList(tunnelOpenedData.mInternalDnsServers);
                    tunnelConfig2.setInternalAddrList(tunnelOpenedData.mInternalAddresses);
                    IpSecManager.IpSecTunnelInterface iface = tunnelConfig2.getIface();
                    for (LinkAddress linkAddress : tunnelConfig2.getInternalAddrList()) {
                        try {
                            iface.addAddress(linkAddress.getAddress(), linkAddress.getPrefixLength());
                        } catch (IOException unused) {
                            Log.e(EpdgTunnelManager.this.TAG, "Adding internal addresses to interface failed.");
                        }
                    }
                    long jCurrentTimeMillis = System.currentTimeMillis() - EpdgTunnelManager.this.mIkeTunnelEstablishmentStartTime;
                    EpdgTunnelManager.this.mIkeTunnelEstablishmentStartTime = 0L;
                    EpdgTunnelManager epdgTunnelManager = EpdgTunnelManager.this;
                    tunnelConfig2.getEpdgTunnelCallback().onOpened(str2, buildTunnelLinkProperties(tunnelConfig2), ((TunnelMetricsInterface$OnOpenedMetrics.Builder) ((TunnelMetricsInterface$OnOpenedMetrics.Builder) ((TunnelMetricsInterface$OnOpenedMetrics.Builder) ((TunnelMetricsInterface$OnOpenedMetrics.Builder) ((TunnelMetricsInterface$OnOpenedMetrics.Builder) new TunnelMetricsInterface$OnOpenedMetrics.Builder().setApnName(str2)).setEpdgServerAddress(tunnelConfig2.getEpdgAddress())).setEpdgServerSelectionDuration((int) EpdgTunnelManager.this.mEpdgServerSelectionDuration)).setIkeTunnelEstablishmentDuration((int) jCurrentTimeMillis)).setIsNetworkValidated(epdgTunnelManager.isUnderlyingNetworkValidated(epdgTunnelManager.mIkeSessionNetwork))).build());
                    EpdgTunnelManager.this.reportIwlanError(str2, new IwlanError(0));
                    EpdgTunnelManager.this.mEpdgSelector.onEpdgConnectedSuccessfully();
                    EpdgTunnelManager.this.mEpdgMonitor.onApnConnectToEpdg(str2, tunnelConfig2.getEpdgAddress());
                    EpdgTunnelManager.this.onConnectedToEpdg(true);
                    EpdgTunnelManager.this.printRequestQueue("EVENT_CHILD_SESSION_OPENED");
                    EpdgTunnelManager.this.serviceAllPendingRequests();
                    tunnelConfig2.setIkeSessionState(IkeSessionState.CHILD_SESSION_OPENED);
                    return;
                case 3:
                    SessionClosedData sessionClosedData = (SessionClosedData) message.obj;
                    String str3 = sessionClosedData.mApnName;
                    TunnelConfig tunnelConfig3 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str3);
                    if (tunnelConfig3 == null) {
                        Log.d(EpdgTunnelManager.this.TAG, "No tunnel callback for apn: " + str3);
                        return;
                    }
                    IkeException ikeException = sessionClosedData.mIkeException;
                    if (ikeException != null) {
                        tunnelConfig3.setError(EpdgTunnelManager.this.getErrorFromIkeException(ikeException, tunnelConfig3.getIkeSessionState()));
                    }
                    tunnelConfig3.getIkeSession().close();
                    return;
                case 4:
                default:
                    throw new IllegalStateException("Unexpected value: " + message.what);
                case 5:
                    EpdgTunnelManager.this.printRequestQueue("EVENT_IKE_SESSION_CLOSED");
                    SessionClosedData sessionClosedData2 = (SessionClosedData) message.obj;
                    String str4 = sessionClosedData2.mApnName;
                    TunnelConfig tunnelConfig4 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str4);
                    if (tunnelConfig4 == null) {
                        Log.e(EpdgTunnelManager.this.TAG, "No callback found for apn: " + str4);
                        return;
                    }
                    IkeException ikeException2 = sessionClosedData2.mIkeException;
                    if (ikeException2 != null) {
                        error = EpdgTunnelManager.this.getErrorFromIkeException(ikeException2, tunnelConfig4.getIkeSessionState());
                    } else if (!tunnelConfig4.hasTunnelOpened()) {
                        error = new IwlanError(7);
                    } else {
                        error = tunnelConfig4.getError();
                    }
                    IpSecManager.IpSecTunnelInterface iface2 = tunnelConfig4.getIface();
                    if (iface2 != null) {
                        iface2.close();
                    }
                    if (!tunnelConfig4.hasTunnelOpened()) {
                        boolean zIsBackoffTimeValid = tunnelConfig4.isBackoffTimeValid();
                        EpdgTunnelManager epdgTunnelManager2 = EpdgTunnelManager.this;
                        if (zIsBackoffTimeValid) {
                            epdgTunnelManager2.reportIwlanError(str4, error, tunnelConfig4.getBackoffTime());
                        } else {
                            epdgTunnelManager2.reportIwlanError(str4, error);
                        }
                        EpdgTunnelManager.this.mEpdgMonitor.onEpdgConnectionFailed(tunnelConfig4.isEmergency(), tunnelConfig4.getEpdgAddress());
                        if (sessionClosedData2.mIkeException != null) {
                            EpdgTunnelManager.this.mEpdgSelector.onEpdgConnectionFailed(tunnelConfig4.getEpdgAddress(), sessionClosedData2.mIkeException);
                        }
                    } else {
                        EpdgTunnelManager.this.triggerUnderlyingNetworkValidationOnError(error);
                    }
                    Log.d(EpdgTunnelManager.this.TAG, "Tunnel Closed: " + error);
                    tunnelConfig4.setIkeSessionState(IkeSessionState.NO_IKE_SESSION);
                    TunnelMetricsInterface$OnClosedMetrics.Builder builder = (TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(str4);
                    boolean zHasEpdgConnected = EpdgTunnelManager.this.mEpdgMonitor.hasEpdgConnected();
                    EpdgTunnelManager epdgTunnelManager3 = EpdgTunnelManager.this;
                    if (!zHasEpdgConnected) {
                        epdgTunnelManager3.failAllPendingRequests(error);
                    } else {
                        long jCurrentTimeMillis2 = epdgTunnelManager3.mIkeTunnelEstablishmentStartTime > 0 ? System.currentTimeMillis() - EpdgTunnelManager.this.mIkeTunnelEstablishmentStartTime : 0L;
                        EpdgTunnelManager.this.mIkeTunnelEstablishmentStartTime = 0L;
                        EpdgTunnelManager epdgTunnelManager4 = EpdgTunnelManager.this;
                        ((TunnelMetricsInterface$OnClosedMetrics.Builder) ((TunnelMetricsInterface$OnClosedMetrics.Builder) ((TunnelMetricsInterface$OnClosedMetrics.Builder) builder.setEpdgServerAddress(tunnelConfig4.getEpdgAddress())).setEpdgServerSelectionDuration((int) EpdgTunnelManager.this.mEpdgServerSelectionDuration)).setIkeTunnelEstablishmentDuration((int) jCurrentTimeMillis2)).setIsNetworkValidated(epdgTunnelManager4.isUnderlyingNetworkValidated(epdgTunnelManager4.mIkeSessionNetwork));
                    }
                    tunnelConfig4.getEpdgTunnelCallback().onClosed(str4, error, builder.build());
                    EpdgTunnelManager.this.mApnNameToTunnelConfig.remove(str4);
                    EpdgTunnelManager.this.mEpdgMonitor.onApnDisconnectFromEpdg(str4);
                    if (EpdgTunnelManager.this.mApnNameToTunnelConfig.isEmpty() && EpdgTunnelManager.this.mPendingBringUpRequests.isEmpty()) {
                        EpdgTunnelManager.this.onConnectedToEpdg(false);
                        return;
                    }
                    return;
                case 6:
                    EpdgSelectorResult epdgSelectorResult = (EpdgSelectorResult) message.obj;
                    EpdgTunnelManager.this.printRequestQueue("EVENT_EPDG_ADDRESS_SELECTION_REQUEST_COMPLETE");
                    int transactionId = epdgSelectorResult.getTransactionId();
                    int i2 = EpdgTunnelManager.this.mTransactionId;
                    EpdgTunnelManager epdgTunnelManager5 = EpdgTunnelManager.this;
                    if (transactionId != i2) {
                        Log.e(epdgTunnelManager5.TAG, "Mismatched transactionId");
                        return;
                    }
                    if (epdgTunnelManager5.mPendingBringUpRequests.isEmpty()) {
                        Log.d(EpdgTunnelManager.this.TAG, "Empty request queue");
                        return;
                    }
                    if (epdgSelectorResult.getEpdgError().getErrorType() == 0 && epdgSelectorResult.getValidIpList() != null) {
                        TunnelRequestWrapper tunnelRequestWrapper = (TunnelRequestWrapper) EpdgTunnelManager.this.mPendingBringUpRequests.remove();
                        EpdgTunnelManager epdgTunnelManager6 = EpdgTunnelManager.this;
                        epdgTunnelManager6.onBringUpTunnel(tunnelRequestWrapper, epdgTunnelManager6.validateAndSetEpdgAddress(epdgSelectorResult.getValidIpList()));
                        return;
                    } else {
                        if (epdgSelectorResult.getEpdgError().getErrorType() == 0) {
                            epdgError = new IwlanError(4);
                        } else {
                            epdgError = epdgSelectorResult.getEpdgError();
                        }
                        EpdgTunnelManager.this.failAllPendingRequests(epdgError);
                        return;
                    }
                case 7:
                    IpsecTransformData ipsecTransformData = (IpsecTransformData) message.obj;
                    String apnName = ipsecTransformData.getApnName();
                    TunnelConfig tunnelConfig5 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(apnName);
                    try {
                        EpdgTunnelManager.this.mIpSecManager.applyTunnelModeTransform(tunnelConfig5.getIface(), ipsecTransformData.getDirection(), ipsecTransformData.getTransform());
                        break;
                    } catch (IOException | IllegalArgumentException e) {
                        Log.e(EpdgTunnelManager.this.TAG, "Failed to apply tunnel transform." + e);
                        EpdgTunnelManager.this.closeIkeSession(apnName, new IwlanError(5));
                    }
                    EpdgTunnelManager.this.mApnNameToIpsecTransform.put(apnName, ipsecTransformData);
                    if (tunnelConfig5.getIkeSessionState() == IkeSessionState.IKE_MOBILITY_IN_PROGRESS) {
                        tunnelConfig5.setIkeSessionState(IkeSessionState.CHILD_SESSION_OPENED);
                        return;
                    }
                    return;
                case 8:
                    IpsecTransformData ipsecTransformData2 = (IpsecTransformData) message.obj;
                    ipsecTransformData2.getTransform().close();
                    EpdgTunnelManager.this.mApnNameToIpsecTransform.remove(ipsecTransformData2.getApnName());
                    return;
                case 9:
                    UpdateNetworkWrapper updateNetworkWrapper = (UpdateNetworkWrapper) message.obj;
                    EpdgTunnelManager.this.mDefaultNetwork = updateNetworkWrapper.getNetwork();
                    LinkProperties linkProperties = updateNetworkWrapper.getLinkProperties();
                    String str5 = "Network: " + EpdgTunnelManager.this.mDefaultNetwork;
                    if (EpdgTunnelManager.this.mEpdgMonitor.hasEpdgConnected()) {
                        if (EpdgTunnelManager.this.mDefaultNetwork == null) {
                            Log.w(EpdgTunnelManager.this.TAG, "The default network has been removed.");
                            for (Map.Entry entry : EpdgTunnelManager.this.mApnNameToTunnelConfig.entrySet()) {
                                String str6 = (String) entry.getKey();
                                TunnelConfig tunnelConfig6 = (TunnelConfig) entry.getValue();
                                tunnelConfig6.setUnderlyingNetwork(null);
                                if (tunnelConfig6.hasTunnelOpened()) {
                                    tunnelConfig6.getEpdgTunnelCallback().onTunnelLinkPropertiesChanged(str6, buildTunnelLinkProperties(tunnelConfig6));
                                }
                            }
                            return;
                        }
                        EpdgTunnelManager epdgTunnelManager7 = EpdgTunnelManager.this;
                        if (linkProperties == null) {
                            Log.w(epdgTunnelManager7.TAG, "The default network's LinkProperties is not ready .".concat(str5));
                            return;
                        }
                        boolean zEquals = Objects.equals(epdgTunnelManager7.mDefaultNetwork, EpdgTunnelManager.this.mIkeSessionNetwork);
                        EpdgTunnelManager epdgTunnelManager8 = EpdgTunnelManager.this;
                        if (zEquals) {
                            Log.w(epdgTunnelManager8.TAG, "The default network has not changed from the IKE session network. ".concat(str5));
                            return;
                        }
                        for (Map.Entry entry2 : epdgTunnelManager8.mApnNameToTunnelConfig.entrySet()) {
                            String str7 = (String) entry2.getKey();
                            TunnelConfig tunnelConfig7 = (TunnelConfig) entry2.getValue();
                            boolean zIsReachable = linkProperties.isReachable(tunnelConfig7.getEpdgAddress());
                            EpdgTunnelManager epdgTunnelManager9 = EpdgTunnelManager.this;
                            if (!zIsReachable) {
                                Log.w(epdgTunnelManager9.TAG, "The default network link " + linkProperties + " doesn't have a route to the ePDG " + tunnelConfig7.getEpdgAddress() + str5);
                            } else {
                                Log.d(epdgTunnelManager9.TAG, "The Underlying Network is updating for APN (+" + str7 + "). " + str5);
                                tunnelConfig7.getIkeSession().setNetwork(EpdgTunnelManager.this.mDefaultNetwork);
                                tunnelConfig7.setIkeSessionState(IkeSessionState.IKE_MOBILITY_IN_PROGRESS);
                                EpdgTunnelManager epdgTunnelManager10 = EpdgTunnelManager.this;
                                epdgTunnelManager10.mIkeSessionNetwork = epdgTunnelManager10.mDefaultNetwork;
                                tunnelConfig7.setUnderlyingNetwork(null);
                                if (tunnelConfig7.hasTunnelOpened()) {
                                    tunnelConfig7.getEpdgTunnelCallback().onTunnelLinkPropertiesChanged(str7, buildTunnelLinkProperties(tunnelConfig7));
                                }
                            }
                        }
                        return;
                    }
                    return;
                case 10:
                    IkeSessionOpenedData ikeSessionOpenedData = (IkeSessionOpenedData) message.obj;
                    String str8 = ikeSessionOpenedData.mApnName;
                    IkeSessionConfiguration ikeSessionConfiguration = ikeSessionOpenedData.mIkeSessionConfiguration;
                    ((TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str8)).setPcscfAddrList(ikeSessionConfiguration.getPcscfServers());
                    boolean configBoolean = IwlanCarrierConfig.getConfigBoolean(EpdgTunnelManager.this.mContext, EpdgTunnelManager.this.mSlotId, "iwlan.supports_eap_aka_fast_reauth_bool");
                    Log.d(EpdgTunnelManager.this.TAG, "CarrierConfigManager.Iwlan.KEY_SUPPORTS_EAP_AKA_FAST_REAUTH_BOOL " + configBoolean);
                    if (configBoolean) {
                        EapInfo eapInfo = ikeSessionConfiguration.getEapInfo();
                        if (eapInfo instanceof EapAkaInfo) {
                            EpdgTunnelManager.this.mNextReauthId = ((EapAkaInfo) eapInfo).getReauthId();
                            Log.d(EpdgTunnelManager.this.TAG, "Update ReauthId: " + Arrays.toString(EpdgTunnelManager.this.mNextReauthId));
                            return;
                        }
                        EpdgTunnelManager.this.mNextReauthId = null;
                        return;
                    }
                    return;
                case 11:
                    IkeSessionConnectionInfoData ikeSessionConnectionInfoData = (IkeSessionConnectionInfoData) message.obj;
                    Network network = ikeSessionConnectionInfoData.mIkeSessionConnectionInfo.getNetwork();
                    String str9 = ikeSessionConnectionInfoData.mApnName;
                    ConnectivityManager connectivityManager = (ConnectivityManager) EpdgTunnelManager.this.mContext.getSystemService(ConnectivityManager.class);
                    Objects.requireNonNull(connectivityManager);
                    LinkProperties linkProperties2 = connectivityManager.getLinkProperties(network);
                    EpdgTunnelManager epdgTunnelManager11 = EpdgTunnelManager.this;
                    if (linkProperties2 == null) {
                        Log.e(epdgTunnelManager11.TAG, "Network " + network + " has null LinkProperties!");
                        return;
                    }
                    TunnelConfig tunnelConfig8 = (TunnelConfig) epdgTunnelManager11.mApnNameToTunnelConfig.get(str9);
                    tunnelConfig8.setUnderlyingNetwork(network);
                    try {
                        tunnelConfig8.getIface().setUnderlyingNetwork(network);
                        break;
                    } catch (IOException | IllegalArgumentException e2) {
                        Log.e(EpdgTunnelManager.this.TAG, "Failed to update underlying network for apn: " + str9 + " exception: " + e2);
                    }
                    if (tunnelConfig8.hasTunnelOpened()) {
                        tunnelConfig8.getEpdgTunnelCallback().onTunnelLinkPropertiesChanged(str9, buildTunnelLinkProperties(tunnelConfig8));
                        return;
                    }
                    return;
                case 12:
                    Ike3gppDataReceived ike3gppDataReceived = (Ike3gppDataReceived) message.obj;
                    String str10 = ike3gppDataReceived.mApnName;
                    List<Ike3gppBackoffTimer> list = ike3gppDataReceived.mIke3gppData;
                    if (list != null && !list.isEmpty()) {
                        TunnelConfig tunnelConfig9 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str10);
                        for (Ike3gppBackoffTimer ike3gppBackoffTimer : list) {
                            if (ike3gppBackoffTimer.getDataType() == 1) {
                                Log.d(EpdgTunnelManager.this.TAG, "Got payload DATA_TYPE_NOTIFY_N1_MODE_INFORMATION");
                                NetworkSliceInfo sliceInfo = NetworkSliceSelectionAssistanceInformation.getSliceInfo(((Ike3gppN1ModeInformation) ike3gppBackoffTimer).getSnssai());
                                if (sliceInfo != null) {
                                    tunnelConfig9.setSliceInfo(sliceInfo);
                                    Log.d(EpdgTunnelManager.this.TAG, "SliceInfo: " + sliceInfo);
                                }
                            } else if (ike3gppBackoffTimer.getDataType() == 2) {
                                Log.d(EpdgTunnelManager.this.TAG, "Got payload DATA_TYPE_NOTIFY_BACKOFF_TIMER");
                                long jDecodeBackoffTime = EpdgTunnelManager.decodeBackoffTime(ike3gppBackoffTimer.getBackoffTimer());
                                if (jDecodeBackoffTime > 0) {
                                    tunnelConfig9.setBackoffTime(jDecodeBackoffTime);
                                    Log.d(EpdgTunnelManager.this.TAG, "Backoff Timer: " + jDecodeBackoffTime);
                                }
                            }
                        }
                        return;
                    }
                    Log.e(EpdgTunnelManager.this.TAG, "Null or empty payloads received:");
                    return;
                case 13:
                    IkeSessionValidationStatusData ikeSessionValidationStatusData = (IkeSessionValidationStatusData) message.obj;
                    int i3 = ikeSessionValidationStatusData.mStatus;
                    String str11 = ikeSessionValidationStatusData.mApnName;
                    TunnelConfig tunnelConfig10 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str11);
                    if (tunnelConfig10 == null) {
                        Log.e(EpdgTunnelManager.this.TAG, "No tunnel config found for apn: " + str11);
                        return;
                    }
                    tunnelConfig10.getEpdgTunnelCallback().onNetworkValidationStatusChanged(str11, i3);
                    return;
                case 14:
                    String str12 = (String) message.obj;
                    TunnelConfig tunnelConfig11 = (TunnelConfig) EpdgTunnelManager.this.mApnNameToTunnelConfig.get(str12);
                    if (tunnelConfig11 == null) {
                        Log.e(EpdgTunnelManager.this.TAG, "No tunnel config found for apn: " + str12);
                        return;
                    }
                    tunnelConfig11.getIkeSession().requestLivenessCheck();
                    return;
            }
        }

        private void handleTunnelBringUpRequest(TunnelRequestWrapper tunnelRequestWrapper) {
            TunnelSetupRequest setupRequest = tunnelRequestWrapper.getSetupRequest();
            String strApnName = setupRequest.apnName();
            IwlanError iwlanErrorCanBringUpTunnel = EpdgTunnelManager.this.canBringUpTunnel(strApnName, setupRequest.isEmergency());
            if (iwlanErrorCanBringUpTunnel != null) {
                tunnelRequestWrapper.getEpdgTunnelCallback().onClosed(strApnName, iwlanErrorCanBringUpTunnel, ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(strApnName)).build());
            } else {
                serviceTunnelBringUpRequest(tunnelRequestWrapper);
            }
        }

        private void serviceTunnelBringUpRequest(TunnelRequestWrapper tunnelRequestWrapper) {
            InetAddress inetAddressSelectConnectedEpdgForTunnelBringUp;
            if (EpdgTunnelManager.this.mEpdgMonitor.hasEpdgConnected() && (inetAddressSelectConnectedEpdgForTunnelBringUp = selectConnectedEpdgForTunnelBringUp(tunnelRequestWrapper)) != null) {
                EpdgTunnelManager.this.onBringUpTunnel(tunnelRequestWrapper, inetAddressSelectConnectedEpdgForTunnelBringUp);
                return;
            }
            if (!EpdgTunnelManager.this.isEpdgSelectionOrFirstTunnelBringUpInProgress()) {
                EpdgTunnelManager.this.selectEpdgAddress(tunnelRequestWrapper.getSetupRequest());
            }
            EpdgTunnelManager.this.mPendingBringUpRequests.add(tunnelRequestWrapper);
        }

        private InetAddress selectConnectedEpdgForTunnelBringUp(TunnelRequestWrapper tunnelRequestWrapper) {
            FeatureFlags unused = EpdgTunnelManager.this.mFeatureFlags;
            return EpdgTunnelManager.this.mEpdgMonitor.getEpdgAddressForNormalSession();
        }

        TmHandler(Looper looper) {
            super(looper);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeIkeSession(String str, IwlanError iwlanError) {
        TunnelConfig tunnelConfig = (TunnelConfig) this.mApnNameToTunnelConfig.get(str);
        tunnelConfig.setError(iwlanError);
        tunnelConfig.getIkeSession().close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:24:0x0074  */
    /* JADX WARN: Code duplicated, block: B:26:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:24:0x0074, please report this as an issue */
    public void selectEpdgAddress(TunnelSetupRequest tunnelSetupRequest) {
        int i;
        int i2;
        IwlanError validatedServerList;
        this.mTransactionId++;
        this.mEpdgServerSelectionStartTime = System.currentTimeMillis();
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_address_ip_type_preference_int");
        IpPreferenceConflict ipPreferenceConflictIsIpPreferenceConflictsWithNetwork = isIpPreferenceConflictsWithNetwork(configInt);
        if (ipPreferenceConflictIsIpPreferenceConflictsWithNetwork.mIsConflict) {
            sendSelectionRequestComplete(null, new IwlanError(ipPreferenceConflictIsIpPreferenceConflictsWithNetwork.mErrorType), this.mTransactionId);
            return;
        }
        if (configInt != 0) {
            if (configInt != 1) {
                if (configInt == 2) {
                    i2 = 0;
                } else if (configInt != 3) {
                    if (configInt != 4) {
                        Log.w(this.TAG, "Invalid Ip preference : " + configInt);
                    }
                    i2 = 2;
                    i = 2;
                } else {
                    i2 = 1;
                }
                i = 2;
            } else {
                i = 1;
            }
            validatedServerList = this.mEpdgSelector.getValidatedServerList(this.mTransactionId, i2, i, tunnelSetupRequest.isRoaming(), tunnelSetupRequest.isEmergency(), this.mDefaultNetwork, this.mSelectorCallback);
            if (validatedServerList.getErrorType() != 0) {
                Log.e(this.TAG, "Epdg address selection failed with error:" + validatedServerList);
                sendSelectionRequestComplete(null, validatedServerList, this.mTransactionId);
            }
        }
        i = 0;
        i2 = 2;
        validatedServerList = this.mEpdgSelector.getValidatedServerList(this.mTransactionId, i2, i, tunnelSetupRequest.isRoaming(), tunnelSetupRequest.isEmergency(), this.mDefaultNetwork, this.mSelectorCallback);
        if (validatedServerList.getErrorType() != 0) {
            Log.e(this.TAG, "Epdg address selection failed with error:" + validatedServerList);
            sendSelectionRequestComplete(null, validatedServerList, this.mTransactionId);
        }
    }

    int closePendingRequestsForApn(String str) {
        int size = this.mPendingBringUpRequests.size();
        if (size == 0) {
            return 0;
        }
        int i = 0;
        for (int i2 = 0; i2 < size; i2++) {
            TunnelRequestWrapper tunnelRequestWrapper = (TunnelRequestWrapper) this.mPendingBringUpRequests.remove();
            if (tunnelRequestWrapper.getSetupRequest().apnName().equals(str)) {
                tunnelRequestWrapper.getEpdgTunnelCallback().onClosed(str, new IwlanError(0), ((TunnelMetricsInterface$OnClosedMetrics.Builder) ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(str)).setEpdgServerAddress(null)).build());
                i++;
            } else {
                this.mPendingBringUpRequests.add(tunnelRequestWrapper);
            }
        }
        return i;
    }

    InetAddress validateAndSetEpdgAddress(List list) {
        if (this.mEpdgMonitor.hasEmergencyPdnFailedWithConnectedEpdg() && ((InetAddress) list.get(0)).equals(this.mEpdgMonitor.getEpdgAddressForNormalSession())) {
            List listSubList = list.subList(1, list.size());
            Log.d(this.TAG, "Selected separate ePDG address for emergency session " + listSubList.get(0) + " from available ePDG address list: " + Arrays.toString(list.toArray()));
            return (InetAddress) listSubList.get(0);
        }
        Log.d(this.TAG, "Selected first ePDG address " + list.get(0) + " from available ePDG address list: " + Arrays.toString(list.toArray()));
        return (InetAddress) list.get(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void serviceAllPendingRequests() {
        while (!this.mPendingBringUpRequests.isEmpty()) {
            Log.d(this.TAG, "serviceAllPendingRequests");
            onBringUpTunnel((TunnelRequestWrapper) this.mPendingBringUpRequests.remove(), this.mEpdgMonitor.getEpdgAddressForNormalSession());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void failAllPendingRequests(IwlanError iwlanError) {
        while (!this.mPendingBringUpRequests.isEmpty()) {
            Log.d(this.TAG, "failAllPendingRequests");
            TunnelRequestWrapper tunnelRequestWrapper = (TunnelRequestWrapper) this.mPendingBringUpRequests.remove();
            String strApnName = tunnelRequestWrapper.getSetupRequest().apnName();
            reportIwlanError(strApnName, iwlanError);
            tunnelRequestWrapper.getEpdgTunnelCallback().onClosed(strApnName, iwlanError, ((TunnelMetricsInterface$OnClosedMetrics.Builder) ((TunnelMetricsInterface$OnClosedMetrics.Builder) new TunnelMetricsInterface$OnClosedMetrics.Builder().setApnName(strApnName)).setEpdgServerAddress(null)).build());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void printRequestQueue(String str) {
        Log.d(this.TAG, str);
        Log.d(this.TAG, "mPendingBringUpRequests: " + Arrays.toString(this.mPendingBringUpRequests.toArray()));
    }

    final class UpdateNetworkWrapper {
        private final LinkProperties mLinkProperties;
        private final Network mNetwork;

        private UpdateNetworkWrapper(Network network, LinkProperties linkProperties) {
            this.mNetwork = network;
            this.mLinkProperties = linkProperties;
        }

        Network getNetwork() {
            return this.mNetwork;
        }

        LinkProperties getLinkProperties() {
            return this.mLinkProperties;
        }
    }

    final class TunnelRequestWrapper {
        private final EpdgTunnelCallback mEpdgTunnelCallback;
        private final TunnelSetupRequest mSetupRequest;

        private TunnelRequestWrapper(TunnelSetupRequest tunnelSetupRequest, EpdgTunnelCallback epdgTunnelCallback) {
            this.mEpdgTunnelCallback = epdgTunnelCallback;
            this.mSetupRequest = tunnelSetupRequest;
        }

        TunnelSetupRequest getSetupRequest() {
            return this.mSetupRequest;
        }

        EpdgTunnelCallback getEpdgTunnelCallback() {
            return this.mEpdgTunnelCallback;
        }
    }

    final class TunnelBringdownRequest {
        final String mApnName;
        final int mBringDownReason;
        final EpdgTunnelCallback mEpdgTunnelCallback;
        final boolean mForceClose;

        private TunnelBringdownRequest(String str, boolean z, EpdgTunnelCallback epdgTunnelCallback, int i) {
            this.mApnName = str;
            this.mForceClose = z;
            this.mEpdgTunnelCallback = epdgTunnelCallback;
            this.mBringDownReason = i;
        }
    }

    final class EpdgSelectorResult {
        private final IwlanError mEpdgError;
        private final int mTransactionId;
        private final List mValidIpList;

        List getValidIpList() {
            return this.mValidIpList;
        }

        IwlanError getEpdgError() {
            return this.mEpdgError;
        }

        int getTransactionId() {
            return this.mTransactionId;
        }

        private EpdgSelectorResult(List list, IwlanError iwlanError, int i) {
            this.mValidIpList = list;
            this.mEpdgError = iwlanError;
            this.mTransactionId = i;
        }
    }

    final class TunnelOpenedData extends IkeEventData {
        final List mInternalAddresses;
        final List mInternalDnsServers;

        private TunnelOpenedData(String str, int i, List list, List list2) {
            super(str, i);
            this.mInternalDnsServers = list;
            this.mInternalAddresses = list2;
        }
    }

    final class IkeSessionOpenedData extends IkeEventData {
        final IkeSessionConfiguration mIkeSessionConfiguration;

        private IkeSessionOpenedData(String str, int i, IkeSessionConfiguration ikeSessionConfiguration) {
            super(str, i);
            this.mIkeSessionConfiguration = ikeSessionConfiguration;
        }
    }

    final class IkeSessionConnectionInfoData extends IkeEventData {
        final IkeSessionConnectionInfo mIkeSessionConnectionInfo;

        private IkeSessionConnectionInfoData(String str, int i, IkeSessionConnectionInfo ikeSessionConnectionInfo) {
            super(str, i);
            this.mIkeSessionConnectionInfo = ikeSessionConnectionInfo;
        }
    }

    final class Ike3gppDataReceived extends IkeEventData {
        final List mIke3gppData;

        private Ike3gppDataReceived(String str, int i, List list) {
            super(str, i);
            this.mIke3gppData = list;
        }
    }

    final class SessionClosedData extends IkeEventData {
        final IkeException mIkeException;

        private SessionClosedData(String str, int i, IkeException ikeException) {
            super(str, i);
            this.mIkeException = ikeException;
        }
    }

    final class IkeSessionValidationStatusData extends IkeEventData {
        final int mStatus;

        private IkeSessionValidationStatusData(String str, int i, int i2) {
            super(str, i);
            this.mStatus = i2;
        }
    }

    final class IpsecTransformData extends IkeEventData {
        private final int mDirection;
        private final IpSecTransform mTransform;

        private IpsecTransformData(IpSecTransform ipSecTransform, int i, String str, int i2) {
            super(str, i2);
            this.mTransform = ipSecTransform;
            this.mDirection = i;
        }

        IpSecTransform getTransform() {
            return this.mTransform;
        }

        int getDirection() {
            return this.mDirection;
        }

        String getApnName() {
            return this.mApnName;
        }
    }

    abstract class IkeEventData {
        final String mApnName;
        final int mToken;

        private IkeEventData(String str, int i) {
            this.mApnName = str;
            this.mToken = i;
        }
    }

    class IpPreferenceConflict {
        final int mErrorType;
        final boolean mIsConflict;

        private IpPreferenceConflict(boolean z, int i) {
            this.mIsConflict = z;
            this.mErrorType = i;
        }

        private IpPreferenceConflict() {
            this.mIsConflict = false;
            this.mErrorType = 0;
        }
    }

    private int[] getRetransmissionTimeoutsFromConfig() {
        int[] configIntArray = IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.retransmit_timer_sec_int_array");
        boolean z = false;
        boolean z2 = (configIntArray == null || configIntArray.length == 0 || configIntArray.length > 10) ? false : true;
        Objects.requireNonNull(configIntArray);
        int[] iArr = configIntArray;
        int length = iArr.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                z = z2;
                break;
            }
            int i2 = iArr[i];
            if (i2 < 500 || i2 > IKE_RETRANS_TIMEOUT_MS_MAX) {
                break;
            }
            i++;
        }
        if (!z) {
            configIntArray = IwlanCarrierConfig.getDefaultConfigIntArray("iwlan.retransmit_timer_sec_int_array");
        }
        Log.d(this.TAG, "getRetransmissionTimeoutsFromConfig: " + Arrays.toString(configIntArray));
        return configIntArray;
    }

    private int getDpdDelayFromConfig() {
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.dpd_timer_sec_int");
        return (configInt < 20 || configInt > 1800) ? IwlanCarrierConfig.getDefaultConfigInt("iwlan.dpd_timer_sec_int") : configInt;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long decodeBackoffTime(byte b) {
        Long[] lArr = {600L, 3600L, 36000L, 2L, 30L, 60L, 3600L};
        long j = b & 31;
        int i = (b & 224) >> 5;
        if (i >= 7) {
            return -1L;
        }
        return j * lArr[i].longValue();
    }

    String getTunnelSetupRequestApnName(TunnelSetupRequest tunnelSetupRequest) {
        return tunnelSetupRequest.apnName();
    }

    void putApnNameToTunnelConfig(String str, IkeSession ikeSession, EpdgTunnelCallback epdgTunnelCallback, IpSecManager.IpSecTunnelInterface ipSecTunnelInterface, InetAddress inetAddress, int i, boolean z, InetAddress inetAddress2, Network network) {
        this.mApnNameToTunnelConfig.put(str, new TunnelConfig(ikeSession, epdgTunnelCallback, ipSecTunnelInterface, inetAddress, i, z, inetAddress2, network));
        Log.d(this.TAG, "Added APN: " + str + " to TunnelConfig");
    }

    int incrementAndGetCurrentTokenForApn(String str) {
        int iIntValue = ((Integer) this.mApnNameToCurrentToken.compute(str, new BiFunction() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda4
            @Override // java.util.function.BiFunction
            public final Object apply(Object obj, Object obj2) {
                Integer num = (Integer) obj2;
                return Integer.valueOf(num == null ? 0 : num.intValue() + 1);
            }
        })).intValue();
        Log.d(this.TAG, "Added token: " + iIntValue + " for apn: " + str);
        return iIntValue;
    }

    boolean isTunnelConfigContainExistApn(String str) {
        return this.mApnNameToTunnelConfig.containsKey(str);
    }

    List getAddressForNetwork(Network network) {
        return IwlanHelper.getAllAddressesForNetwork(this.mContext, network);
    }

    IkeSessionCreator getIkeSessionCreator() {
        return this.mIkeSessionCreator;
    }

    void sendSelectionRequestComplete(List list, IwlanError iwlanError, int i) {
        this.mEpdgServerSelectionDuration = System.currentTimeMillis() - this.mEpdgServerSelectionStartTime;
        this.mEpdgServerSelectionStartTime = 0L;
        this.mHandler.obtainMessage(6, new EpdgSelectorResult(list, iwlanError, i)).sendToTarget();
    }

    boolean isObsoleteToken(String str, int i) {
        return (this.mApnNameToCurrentToken.containsKey(str) && i == ((Integer) this.mApnNameToCurrentToken.get(str)).intValue()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String eventToString(int i) {
        switch (i) {
            case 0:
                return "EVENT_TUNNEL_BRINGUP_REQUEST";
            case 1:
                return "EVENT_TUNNEL_BRINGDOWN_REQUEST";
            case 2:
                return "EVENT_CHILD_SESSION_OPENED";
            case 3:
                return "EVENT_CHILD_SESSION_CLOSED";
            case 4:
            default:
                return "Unknown(" + i + ")";
            case 5:
                return "EVENT_IKE_SESSION_CLOSED";
            case 6:
                return "EVENT_EPDG_ADDRESS_SELECTION_REQUEST_COMPLETE";
            case 7:
                return "EVENT_IPSEC_TRANSFORM_CREATED";
            case 8:
                return "EVENT_IPSEC_TRANSFORM_DELETED";
            case 9:
                return "EVENT_UPDATE_NETWORK";
            case 10:
                return "EVENT_IKE_SESSION_OPENED";
            case 11:
                return "EVENT_IKE_SESSION_CONNECTION_INFO_CHANGED";
            case 12:
                return "EVENT_IKE_3GPP_DATA_RECEIVED";
            case 13:
                return "EVENT_IKE_LIVENESS_STATUS_CHANGED";
            case 14:
                return "EVENT_REQUEST_NETWORK_VALIDATION_CHECK";
        }
    }

    TmIkeSessionCallback getTmIkeSessionCallback(String str, int i) {
        return new TmIkeSessionCallback(str, i);
    }

    void onConnectedToEpdg(boolean z) {
        this.mHasConnectedToEpdg = z;
        if (z) {
            this.mIkeSessionNetwork = this.mDefaultNetwork;
        } else {
            this.mIkeSessionNetwork = null;
        }
    }

    TunnelConfig getTunnelConfigForApn(String str) {
        return (TunnelConfig) this.mApnNameToTunnelConfig.get(str);
    }

    int getCurrentTokenForApn(String str) {
        if (!this.mApnNameToCurrentToken.containsKey(str)) {
            throw new IllegalArgumentException("There is no token for apn: " + str);
        }
        return ((Integer) this.mApnNameToCurrentToken.get(str)).intValue();
    }

    long reportIwlanError(String str, IwlanError iwlanError) {
        triggerUnderlyingNetworkValidationOnError(iwlanError);
        return ErrorPolicyManager.getInstance(this.mContext, this.mSlotId).reportIwlanError(str, iwlanError);
    }

    long reportIwlanError(String str, IwlanError iwlanError, long j) {
        triggerUnderlyingNetworkValidationOnError(iwlanError);
        return ErrorPolicyManager.getInstance(this.mContext, this.mSlotId).reportIwlanError(str, iwlanError, j);
    }

    IwlanError getLastError(String str) {
        return ErrorPolicyManager.getInstance(this.mContext, this.mSlotId).getLastError(str);
    }

    IwlanError canBringUpTunnel(String str, boolean z) {
        if (IwlanHelper.getSubId(this.mContext, this.mSlotId) == -1) {
            Log.e(this.TAG, "SIM isn't ready");
            IwlanError iwlanError = new IwlanError(6);
            reportIwlanError(str, iwlanError);
            return iwlanError;
        }
        if (this.mDefaultNetwork == null) {
            Log.e(this.TAG, "The default network is not ready");
            IwlanError iwlanError2 = new IwlanError(2);
            reportIwlanError(str, iwlanError2);
            return iwlanError2;
        }
        if (z || ErrorPolicyManager.getInstance(this.mContext, this.mSlotId).canBringUpTunnel(str)) {
            return null;
        }
        Log.d(this.TAG, "Cannot bring up tunnel as retry time has not passed");
        return getLastError(str);
    }

    IpPreferenceConflict isIpPreferenceConflictsWithNetwork(int i) {
        List addressForNetwork = getAddressForNetwork(this.mDefaultNetwork);
        boolean z = true;
        if (addressForNetwork == null || addressForNetwork.size() == 0) {
            Log.e(this.TAG, "No local addresses available for Network " + this.mDefaultNetwork);
            return new IpPreferenceConflict(z, 4);
        }
        if (!IwlanHelper.hasIpv6Address(addressForNetwork) && i == 3) {
            Log.e(this.TAG, "ePDG IP preference: " + i + " conflicts with source IP type: 0");
            return new IpPreferenceConflict(z, 11);
        }
        if (!IwlanHelper.hasIpv4Address(addressForNetwork) && i == 2) {
            Log.e(this.TAG, "ePDG IP preference: " + i + " conflicts with source IP type: 1");
            return new IpPreferenceConflict(z, 10);
        }
        return new IpPreferenceConflict();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isUnderlyingNetworkValidated(Network network) {
        if (network == null) {
            return false;
        }
        Context context = this.mContext;
        Objects.requireNonNull(context);
        NetworkCapabilities networkCapabilities = ((ConnectivityManager) context.getSystemService(ConnectivityManager.class)).getNetworkCapabilities(network);
        return networkCapabilities != null && networkCapabilities.hasCapability(16);
    }

    void triggerUnderlyingNetworkValidationOnError(IwlanError iwlanError) {
        if (isUnderlyingNetworkValidationRequired(iwlanError.getErrorType())) {
            Log.d(this.TAG, "On triggering underlying network validation. Cause: " + iwlanError);
            validateUnderlyingNetwork(2);
        }
    }

    public void validateUnderlyingNetwork(final int i) {
        if (Arrays.stream(IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.underlying_network_validation_events_int_array")).noneMatch(new IntPredicate() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return EpdgTunnelManager.m100$r8$lambda$QLtxNdtI_sh5v5kpPK6nJ0pfS8(i, i2);
            }
        })) {
            return;
        }
        synchronized (sLastUnderlyingNetworkValidationLock) {
            try {
                long jElapsedRealtime = IwlanHelper.elapsedRealtime();
                if (jElapsedRealtime - sLastUnderlyingNetworkValidationMs > 10000) {
                    sLastUnderlyingNetworkValidationMs = jElapsedRealtime;
                    Log.d(this.TAG, "On triggering underlying network validation. Event: " + IwlanCarrierConfig.getUnderlyingNetworkValidationEventString(i));
                    this.mHandler.post(new Runnable() { // from class: com.google.android.iwlan.epdg.EpdgTunnelManager$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$validateUnderlyingNetwork$4(i);
                        }
                    });
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: renamed from: $r8$lambda$QLtxNdtI_sh5v5kp-PK6nJ0pfS8, reason: not valid java name */
    public static /* synthetic */ boolean m100$r8$lambda$QLtxNdtI_sh5v5kpPK6nJ0pfS8(int i, int i2) {
        return i2 == i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: onTriggerUnderlyingNetworkValidation, reason: merged with bridge method [inline-methods] */
    public void lambda$validateUnderlyingNetwork$4(int i) {
        Network network = this.mDefaultNetwork;
        if (network == null) {
            return;
        }
        setupValidationMetricsAtom(network, i);
        if (!isUnderlyingNetworkValidated(this.mDefaultNetwork)) {
            Log.d(this.TAG, "Network " + this.mDefaultNetwork + " is already not validated.");
            reportValidationMetricsAtom(this.mDefaultNetwork, 1, false);
            return;
        }
        Context context = this.mContext;
        Objects.requireNonNull(context);
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        Log.d(this.TAG, "Trigger underlying network validation on network: " + this.mDefaultNetwork);
        Objects.requireNonNull(connectivityManager);
        connectivityManager.reportNetworkConnectivity(this.mDefaultNetwork, false);
    }

    private void setupValidationMetricsAtom(Network network, int i) {
        MetricsAtom metricsAtom = new MetricsAtom();
        metricsAtom.setMessageId(923);
        metricsAtom.setTriggerReason(getMetricsTriggerReason(i));
        Context context = this.mContext;
        Objects.requireNonNull(context);
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        Objects.requireNonNull(connectivityManager);
        NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(this.mDefaultNetwork);
        int i2 = 0;
        if (networkCapabilities != null) {
            if (networkCapabilities.hasTransport(0)) {
                i2 = 1;
            } else if (networkCapabilities.hasTransport(1)) {
                i2 = 2;
            }
        }
        metricsAtom.setValidationTransportType(i2);
        metricsAtom.setValidationStartTimeMills(IwlanHelper.elapsedRealtime());
        this.mMetricsAtomForNetwork.put(network, metricsAtom);
    }

    public void requestNetworkValidationForApn(String str) {
        this.mHandler.obtainMessage(14, str).sendToTarget();
    }

    protected void removeApnNameInTunnelConfig(String str) {
        this.mApnNameToTunnelConfig.remove(str);
    }

    public void prefetchEpdgServerList(Network network, boolean z) {
        this.mEpdgSelector.getValidatedServerList(0, 2, 2, z, false, network, null);
        this.mEpdgSelector.getValidatedServerList(0, 2, 2, z, true, network, null);
    }

    public void close() {
        mTunnelManagerInstances.remove(Integer.valueOf(this.mSlotId));
        unregisterConnectivityDiagnosticsCallback();
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println("---- EpdgTunnelManager ----");
        printWriter.println("Has ePDG connected for normal session: " + this.mEpdgMonitor.hasEpdgConnectedForNormalSession());
        printWriter.println("Has Separate ePDG connected for emergency session: " + this.mEpdgMonitor.hasSeparateEpdgConnectedForEmergencySession());
        printWriter.println("mIkeSessionNetwork: " + this.mIkeSessionNetwork);
        if (this.mEpdgMonitor.getEpdgAddressForNormalSession() != null) {
            printWriter.println("EpdgAddressForNormalSession: " + this.mEpdgMonitor.getEpdgAddressForNormalSession());
        }
        if (this.mEpdgMonitor.getEpdgAddressForEmergencySession() != null) {
            printWriter.println("SeparateEpdgAddressForEmergencySession: " + this.mEpdgMonitor.getEpdgAddressForEmergencySession());
        }
        printWriter.println("mApnNameToTunnelConfig:\n");
        for (Map.Entry entry : this.mApnNameToTunnelConfig.entrySet()) {
            printWriter.println("APN: " + ((String) entry.getKey()));
            printWriter.println("TunnelConfig: " + entry.getValue());
            printWriter.println();
        }
        printWriter.println("---------------------------");
    }
}
