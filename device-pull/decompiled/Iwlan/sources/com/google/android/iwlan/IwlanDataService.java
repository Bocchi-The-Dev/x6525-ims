package com.google.android.iwlan;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;
import android.net.TransportInfo;
import android.net.vcn.VcnTransportInfo;
import android.net.vcn.VcnUtils;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoNr;
import android.telephony.CellInfoWcdma;
import android.telephony.PreciseDataConnectionState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.data.ApnSetting;
import android.telephony.data.DataCallResponse;
import android.telephony.data.DataProfile;
import android.telephony.data.DataService;
import android.telephony.data.DataServiceCallback;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.util.Log;
import com.google.android.iwlan.epdg.EpdgTunnelCallback;
import com.google.android.iwlan.epdg.EpdgTunnelManager;
import com.google.android.iwlan.epdg.TunnelLinkProperties;
import com.google.android.iwlan.epdg.TunnelSetupRequest;
import com.google.android.iwlan.proto.MetricsAtom;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public class IwlanDataService extends DataService {
    private static Context mContext;
    private static NetworkCapabilities sNetworkCapabilities;
    private ConnectivityManager mConnectivityManager;
    Handler mHandler;
    private HandlerThread mHandlerThread;
    private boolean mIs5GEnabledOnUi;
    private IwlanNetworkMonitorCallback mNetworkMonitorCallback;
    private TelephonyManager mTelephonyManager;
    private static final String TAG = IwlanDataService.class.getSimpleName();
    private static boolean sNetworkConnected = false;
    private static boolean sVcn = false;
    private static Network sNetwork = null;
    private static LinkProperties sLinkProperties = null;
    private static final Map sDataServiceProviders = new ConcurrentHashMap();
    private static int mConnectedDataSub = -1;
    private static Transport sDefaultDataTransport = Transport.UNSPECIFIED_NETWORK;

    enum Transport {
        UNSPECIFIED_NETWORK,
        MOBILE,
        WIFI
    }

    boolean hasApnTypes(int i, int i2) {
        return (i & i2) != 0;
    }

    class IwlanNetworkMonitorCallback extends ConnectivityManager.NetworkCallback {
        IwlanNetworkMonitorCallback() {
            super(1);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            Log.d(IwlanDataService.TAG, "onAvailable: " + network);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLosing(Network network, int i) {
            Log.d(IwlanDataService.TAG, "onLosing: maxMsToLive: " + i + " network: " + network);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            Log.d(IwlanDataService.TAG, "onLost: " + network);
            IwlanDataService.setConnectedDataSub(-1);
            IwlanDataService.setNetworkConnected(false, network, Transport.UNSPECIFIED_NETWORK);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            Log.d(IwlanDataService.TAG, "onLinkPropertiesChanged: " + linkProperties);
            if (!network.equals(IwlanDataService.sNetwork)) {
                Log.d(IwlanDataService.TAG, "Ignore LinkProperties changes for unused Network.");
                return;
            }
            if (linkProperties.equals(IwlanDataService.sLinkProperties)) {
                return;
            }
            for (IwlanDataServiceProvider iwlanDataServiceProvider : IwlanDataService.sDataServiceProviders.values()) {
                iwlanDataServiceProvider.dnsPrefetchCheck();
                IwlanDataService.sLinkProperties = linkProperties;
                iwlanDataServiceProvider.updateNetwork(network, linkProperties);
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onBlockedStatusChanged(Network network, boolean z) {
            Log.d(IwlanDataService.TAG, "onBlockedStatusChanged: " + network + " BLOCKED:" + z);
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            Log.d(IwlanDataService.TAG, "onCapabilitiesChanged: " + network + " " + networkCapabilities);
            if (networkCapabilities != null) {
                if (networkCapabilities.hasTransport(0)) {
                    Log.d(IwlanDataService.TAG, "Network " + network + " connected using transport MOBILE");
                    IwlanDataService.setConnectedDataSub(IwlanDataService.getConnectedDataSub((ConnectivityManager) IwlanDataService.mContext.getSystemService(ConnectivityManager.class), networkCapabilities));
                    IwlanDataService.setNetworkConnected(true, network, Transport.MOBILE);
                    return;
                }
                if (networkCapabilities.hasTransport(1)) {
                    Log.d(IwlanDataService.TAG, "Network " + network + " connected using transport WIFI");
                    IwlanDataService.setConnectedDataSub(-1);
                    IwlanDataService.setNetworkCapabilities(networkCapabilities);
                    IwlanDataService.setNetworkConnected(true, network, Transport.WIFI);
                    return;
                }
                Log.w(IwlanDataService.TAG, "Network does not have cellular or wifi capability");
            }
        }
    }

    class IwlanDataServiceProvider extends DataService.DataServiceProvider {
        private final String SUB_TAG;
        private Calendar mCalendar;
        private int mCallState;
        private boolean mCarrierConfigReady;
        private CellInfo mCellInfo;
        private final EpdgTunnelManager mEpdgTunnelManager;
        private final IwlanTunnelCallback mIwlanTunnelCallback;
        private final Map mMetricsAtomForApn;
        private long mProcessingStartTime;
        private final Map mTunnelStateForApn;
        private final IwlanDataTunnelStats mTunnelStats;
        private boolean mWfcEnabled;

        class TunnelState {
            private DataServiceCallback dataServiceCallback;
            private int mApnTypeBitmask;
            private boolean mIsDataCallWithN1;
            private boolean mIsHandover;
            private boolean mIsImsOrEmergency;
            private int mPduSessionId;
            private DeactivateDataCallData mPendingDeactivateDataCallData;
            private int mProtocolType;
            private TunnelLinkProperties mTunnelLinkProperties;
            private Date mBringUpStateTime = null;
            private Date mUpStateTime = null;
            private int mNetworkValidationStatus = 3;
            private int mState = 1;

            public boolean getIsDataCallWithN1() {
                return this.mIsDataCallWithN1;
            }

            public void setIsDataCallWithN1(boolean z) {
                this.mIsDataCallWithN1 = z;
            }

            public int getPduSessionId() {
                return this.mPduSessionId;
            }

            public void setPduSessionId(int i) {
                this.mPduSessionId = i;
            }

            public int getLinkMtu() {
                return (IwlanDataService.sDefaultDataTransport == Transport.MOBILE && IwlanDataService.sVcn && IwlanDataService.sNetworkConnected) ? 1200 : 1280;
            }

            public int getRequestedProtocolType() {
                return this.mProtocolType;
            }

            public void setProtocolType(int i) {
                this.mProtocolType = i;
            }

            public TunnelLinkProperties getTunnelLinkProperties() {
                return this.mTunnelLinkProperties;
            }

            public void setTunnelLinkProperties(TunnelLinkProperties tunnelLinkProperties) {
                this.mTunnelLinkProperties = tunnelLinkProperties;
            }

            public DataServiceCallback getDataServiceCallback() {
                return this.dataServiceCallback;
            }

            public void setDataServiceCallback(DataServiceCallback dataServiceCallback) {
                this.dataServiceCallback = dataServiceCallback;
            }

            public TunnelState(DataServiceCallback dataServiceCallback) {
                this.dataServiceCallback = dataServiceCallback;
            }

            public int getState() {
                return this.mState;
            }

            public DeactivateDataCallData getPendingDeactivateDataCallData() {
                return this.mPendingDeactivateDataCallData;
            }

            public boolean hasPendingDeactivateDataCallData() {
                return this.mPendingDeactivateDataCallData != null;
            }

            public void setState(int i) {
                this.mState = i;
                if (i == 2) {
                    this.mBringUpStateTime = IwlanDataServiceProvider.this.mCalendar.getTime();
                }
                if (this.mState == 3) {
                    this.mUpStateTime = IwlanDataServiceProvider.this.mCalendar.getTime();
                }
            }

            public void setIsHandover(boolean z) {
                this.mIsHandover = z;
            }

            public boolean getIsHandover() {
                return this.mIsHandover;
            }

            public Date getBringUpStateTime() {
                return this.mBringUpStateTime;
            }

            public Date getUpStateTime() {
                return this.mUpStateTime;
            }

            public Date getCurrentTime() {
                return IwlanDataServiceProvider.this.mCalendar.getTime();
            }

            public boolean getIsImsOrEmergency() {
                return this.mIsImsOrEmergency;
            }

            public void setIsImsOrEmergency(boolean z) {
                this.mIsImsOrEmergency = z;
            }

            public void setPendingDeactivateDataCallData(DeactivateDataCallData deactivateDataCallData) {
                this.mPendingDeactivateDataCallData = deactivateDataCallData;
            }

            public void setNetworkValidationStatus(int i) {
                this.mNetworkValidationStatus = i;
            }

            public int getNetworkValidationStatus() {
                return this.mNetworkValidationStatus;
            }

            public void setApnTypeBitmask(int i) {
                this.mApnTypeBitmask = i;
            }

            public boolean hasApnType(int i) {
                return (this.mApnTypeBitmask & i) != 0;
            }

            public String toString() {
                String str;
                StringBuilder sb = new StringBuilder("\tCurrent State of this tunnel: ");
                int i = this.mState;
                if (i == 1) {
                    str = "DOWN";
                } else if (i == 2) {
                    str = "IN BRINGUP";
                } else if (i == 3) {
                    str = "UP";
                } else if (i == 4) {
                    str = "IN BRINGDOWN";
                } else if (i == 5) {
                    str = "IN FORCE CLEAN WAS IN BRINGUP";
                } else {
                    str = "UNKNOWN";
                }
                sb.append(i);
                sb.append(" ");
                sb.append(str);
                sb.append("\n\tTunnel state is in Handover: ");
                sb.append(this.mIsHandover);
                if (this.mBringUpStateTime != null) {
                    sb.append("\n\tTunnel bring up initiated at: ");
                    sb.append(this.mBringUpStateTime);
                } else {
                    sb.append("\n\tPotential leak. Null mBringUpStateTime");
                }
                if (this.mUpStateTime != null) {
                    sb.append("\n\tTunnel is up at: ");
                    sb.append(this.mUpStateTime);
                }
                Date date = this.mUpStateTime;
                if (date != null && this.mBringUpStateTime != null) {
                    long time = date.getTime() - this.mBringUpStateTime.getTime();
                    sb.append("\n\tTime taken for the tunnel to come up in ms: ");
                    sb.append(time);
                }
                sb.append("\n\tCurrent network validation status: ");
                sb.append(this.mNetworkValidationStatus);
                return sb.toString();
            }
        }

        class IwlanTunnelCallback implements EpdgTunnelCallback {
            IwlanDataServiceProvider mIwlanDataServiceProvider;

            public IwlanTunnelCallback(IwlanDataServiceProvider iwlanDataServiceProvider) {
                this.mIwlanDataServiceProvider = iwlanDataServiceProvider;
            }

            @Override // com.google.android.iwlan.epdg.EpdgTunnelCallback
            public void onOpened(final String str, final TunnelLinkProperties tunnelLinkProperties, final TunnelMetricsInterface$OnOpenedMetrics tunnelMetricsInterface$OnOpenedMetrics) {
                IwlanDataService.this.postToHandler(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$IwlanTunnelCallback$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onOpened$0(str, tunnelLinkProperties, tunnelMetricsInterface$OnOpenedMetrics);
                    }
                });
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ void lambda$onOpened$0(String str, TunnelLinkProperties tunnelLinkProperties, TunnelMetricsInterface$OnOpenedMetrics tunnelMetricsInterface$OnOpenedMetrics) {
                IwlanDataService.this.handleTunnelOpened(str, tunnelLinkProperties, this.mIwlanDataServiceProvider, tunnelMetricsInterface$OnOpenedMetrics);
            }

            @Override // com.google.android.iwlan.epdg.EpdgTunnelCallback
            public void onClosed(final String str, final IwlanError iwlanError, final TunnelMetricsInterface$OnClosedMetrics tunnelMetricsInterface$OnClosedMetrics) {
                Log.d(IwlanDataServiceProvider.this.SUB_TAG, "Tunnel closed! APN: " + str + ", Error: " + iwlanError);
                IwlanDataService.this.postToHandler(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$IwlanTunnelCallback$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onClosed$1(str, iwlanError, tunnelMetricsInterface$OnClosedMetrics);
                    }
                });
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ void lambda$onClosed$1(String str, IwlanError iwlanError, TunnelMetricsInterface$OnClosedMetrics tunnelMetricsInterface$OnClosedMetrics) {
                IwlanDataService.this.handleTunnelClosed(str, iwlanError, this.mIwlanDataServiceProvider, tunnelMetricsInterface$OnClosedMetrics);
            }

            @Override // com.google.android.iwlan.epdg.EpdgTunnelCallback
            public void onNetworkValidationStatusChanged(String str, int i) {
                Log.d(IwlanDataServiceProvider.this.SUB_TAG, "Liveness status changed. APN: " + str + ", status: " + PreciseDataConnectionState.networkValidationStatusToString(i));
                IwlanDataService.this.getHandler().obtainMessage(111, new TunnelValidationStatusData(str, i, this.mIwlanDataServiceProvider)).sendToTarget();
            }

            @Override // com.google.android.iwlan.epdg.EpdgTunnelCallback
            public void onTunnelLinkPropertiesChanged(final String str, final TunnelLinkProperties tunnelLinkProperties) {
                IwlanDataService.this.postToHandler(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$IwlanTunnelCallback$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onTunnelLinkPropertiesChanged$2(str, tunnelLinkProperties);
                    }
                });
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ void lambda$onTunnelLinkPropertiesChanged$2(String str, TunnelLinkProperties tunnelLinkProperties) {
                IwlanDataService.this.handleTunnelPropertiesChanged(str, tunnelLinkProperties, this.mIwlanDataServiceProvider);
            }
        }

        class IwlanDataTunnelStats {
            private Date mStartTime;
            Map mTunnelSetupSuccessStats = new HashMap();
            Map mTunnelSetupFailureCounts = new HashMap();
            Map mUnsolTunnelDownCounts = new HashMap();
            Map mTunnelUpStats = new HashMap();
            private final long COUNT_MAX = 1000;
            private long statCount = 0;

            public IwlanDataTunnelStats() {
                this.mStartTime = IwlanDataServiceProvider.this.mCalendar.getTime();
            }

            public void reportTunnelSetupSuccess(String str, TunnelState tunnelState) {
                if (this.statCount > 1000 || maxApnReached()) {
                    reset();
                }
                this.statCount++;
                Date bringUpStateTime = tunnelState.getBringUpStateTime();
                Date upStateTime = tunnelState.getUpStateTime();
                if (bringUpStateTime == null || upStateTime == null) {
                    return;
                }
                long time = upStateTime.getTime() - bringUpStateTime.getTime();
                if (!this.mTunnelSetupSuccessStats.containsKey(str)) {
                    this.mTunnelSetupSuccessStats.put(str, new LongSummaryStatistics());
                }
                LongSummaryStatistics longSummaryStatistics = (LongSummaryStatistics) this.mTunnelSetupSuccessStats.get(str);
                longSummaryStatistics.accept(time);
                this.mTunnelSetupSuccessStats.put(str, longSummaryStatistics);
            }

            public void reportTunnelDown(String str, TunnelState tunnelState) {
                if (this.statCount > 1000 || maxApnReached()) {
                    reset();
                }
                this.statCount++;
                if (tunnelState.getState() == 2) {
                    if (!this.mTunnelSetupFailureCounts.containsKey(str)) {
                        this.mTunnelSetupFailureCounts.put(str, 0L);
                    }
                    this.mTunnelSetupFailureCounts.put(str, Long.valueOf(((Long) this.mTunnelSetupFailureCounts.get(str)).longValue() + 1));
                    return;
                }
                if (tunnelState.getState() == 3) {
                    if (!this.mUnsolTunnelDownCounts.containsKey(str)) {
                        this.mUnsolTunnelDownCounts.put(str, 0L);
                    }
                    this.mUnsolTunnelDownCounts.put(str, Long.valueOf(((Long) this.mUnsolTunnelDownCounts.get(str)).longValue() + 1));
                }
                Date currentTime = tunnelState.getCurrentTime();
                Date upStateTime = tunnelState.getUpStateTime();
                if (upStateTime != null) {
                    if (!this.mTunnelUpStats.containsKey(str)) {
                        this.mTunnelUpStats.put(str, new LongSummaryStatistics());
                    }
                    LongSummaryStatistics longSummaryStatistics = (LongSummaryStatistics) this.mTunnelUpStats.get(str);
                    longSummaryStatistics.accept(currentTime.getTime() - upStateTime.getTime());
                    this.mTunnelUpStats.put(str, longSummaryStatistics);
                }
            }

            boolean maxApnReached() {
                return this.mTunnelSetupSuccessStats.size() >= 10 || this.mTunnelSetupFailureCounts.size() >= 10 || this.mUnsolTunnelDownCounts.size() >= 10 || this.mTunnelUpStats.size() >= 10;
            }

            public String toString() {
                StringBuilder sb = new StringBuilder("IwlanDataTunnelStats:\n\tmStartTime: ");
                sb.append(this.mStartTime);
                sb.append("\n\ttunnelSetupSuccessStats:");
                for (Map.Entry entry : this.mTunnelSetupSuccessStats.entrySet()) {
                    sb.append("\n\t  Apn: ");
                    sb.append((String) entry.getKey());
                    sb.append("\n\t  ");
                    sb.append(entry.getValue());
                }
                sb.append("\n\ttunnelUpStats:");
                for (Map.Entry entry2 : this.mTunnelUpStats.entrySet()) {
                    sb.append("\n\t  Apn: ");
                    sb.append((String) entry2.getKey());
                    sb.append("\n\t  ");
                    sb.append(entry2.getValue());
                }
                sb.append("\n\ttunnelSetupFailureCounts: ");
                for (Map.Entry entry3 : this.mTunnelSetupFailureCounts.entrySet()) {
                    sb.append("\n\t  Apn: ");
                    sb.append((String) entry3.getKey());
                    sb.append("\n\t  counts: ");
                    sb.append(entry3.getValue());
                }
                sb.append("\n\tunsolTunnelDownCounts: ");
                for (Map.Entry entry4 : this.mTunnelSetupFailureCounts.entrySet()) {
                    sb.append("\n\t  Apn: ");
                    sb.append((String) entry4.getKey());
                    sb.append("\n\t  counts: ");
                    sb.append(entry4.getValue());
                }
                sb.append("\n\tendTime: ");
                sb.append(IwlanDataServiceProvider.this.mCalendar.getTime());
                return sb.toString();
            }

            private void reset() {
                this.mStartTime = IwlanDataServiceProvider.this.mCalendar.getTime();
                this.mTunnelSetupSuccessStats = new HashMap();
                this.mTunnelUpStats = new HashMap();
                this.mTunnelSetupFailureCounts = new HashMap();
                this.mUnsolTunnelDownCounts = new HashMap();
                this.statCount = 0L;
            }
        }

        public IwlanDataServiceProvider(int i) {
            super(IwlanDataService.this, i);
            this.mWfcEnabled = false;
            this.mCarrierConfigReady = false;
            this.mCellInfo = null;
            this.mCallState = 0;
            this.mProcessingStartTime = 0L;
            this.mTunnelStateForApn = new ConcurrentHashMap();
            this.mMetricsAtomForApn = new ConcurrentHashMap();
            this.SUB_TAG = IwlanDataService.TAG + "[" + i + "]";
            this.mIwlanTunnelCallback = new IwlanTunnelCallback(this);
            this.mEpdgTunnelManager = EpdgTunnelManager.getInstance(IwlanDataService.mContext, i);
            this.mCalendar = Calendar.getInstance();
            this.mTunnelStats = new IwlanDataTunnelStats();
            this.mWfcEnabled = IwlanHelper.isWfcEnabled(IwlanDataService.mContext, i);
            this.mCarrierConfigReady = IwlanCarrierConfig.isCarrierConfigLoaded(IwlanDataService.mContext, i);
            ArrayList arrayList = new ArrayList();
            arrayList.add(1);
            arrayList.add(10);
            arrayList.add(6);
            arrayList.add(7);
            arrayList.add(8);
            arrayList.add(11);
            arrayList.add(12);
            arrayList.add(13);
            arrayList.add(14);
            IwlanEventListener.getInstance(IwlanDataService.mContext, i).addEventListener(arrayList, IwlanDataService.this.getHandler());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public DataCallResponse apnTunnelStateToDataCallResponse(String str) {
            TunnelState tunnelState = (TunnelState) this.mTunnelStateForApn.get(str);
            if (tunnelState == null) {
                return null;
            }
            final DataCallResponse.Builder builder = new DataCallResponse.Builder();
            int state = tunnelState.getState();
            TunnelLinkProperties tunnelLinkProperties = tunnelState.getTunnelLinkProperties();
            if (tunnelLinkProperties == null) {
                Log.d(IwlanDataService.TAG, "PDN with empty linkProperties. TunnelState : " + state);
                return builder.build();
            }
            builder.setId(str.hashCode()).setProtocolType(tunnelLinkProperties.getProtocolType()).setCause(0).setLinkStatus(state == 3 ? 2 : 0);
            final SubscriptionManager subscriptionManager = (SubscriptionManager) IwlanDataService.mContext.getSystemService(SubscriptionManager.class);
            NetworkCapabilities networkCapabilities = IwlanDataService.this.mConnectivityManager.getNetworkCapabilities(tunnelLinkProperties.underlyingNetwork());
            if (networkCapabilities == null) {
                Log.w(IwlanDataService.TAG, "Network capabilities are null for underlying network.");
            } else if (networkCapabilities.hasTransport(1)) {
                builder.setPhysicalNetworkTransportType(2);
            } else if (networkCapabilities.hasTransport(0)) {
                builder.setPhysicalNetworkTransportType(1);
                networkCapabilities.getSubscriptionIds().stream().findFirst().ifPresent(new Consumer() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda1
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        DataCallResponse.Builder builder2 = builder;
                        SubscriptionManager subscriptionManager2 = subscriptionManager;
                        builder2.setPhysicalNetworkSlotIndex(SubscriptionManager.getSlotIndex(((Integer) obj).intValue()));
                    }
                });
            }
            ArrayList arrayList = new ArrayList();
            List listInternalAddresses = tunnelLinkProperties.internalAddresses();
            if (listInternalAddresses.stream().anyMatch(new IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda2())) {
                try {
                    arrayList.add(Inet4Address.getByName("0.0.0.0"));
                } catch (UnknownHostException unused) {
                }
            }
            if (listInternalAddresses.stream().anyMatch(new IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda3())) {
                try {
                    arrayList.add(Inet6Address.getByName("::"));
                } catch (UnknownHostException unused2) {
                }
            }
            if (tunnelLinkProperties.sliceInfo().isPresent()) {
                builder.setSliceInfo((NetworkSliceInfo) tunnelLinkProperties.sliceInfo().get());
            }
            return builder.setAddresses(listInternalAddresses).setDnsAddresses(tunnelLinkProperties.dnsAddresses()).setPcscfAddresses(tunnelLinkProperties.pcscfAddresses()).setInterfaceName(tunnelLinkProperties.ifaceName()).setGatewayAddresses(arrayList).setMtuV4(tunnelState.getLinkMtu()).setMtuV6(tunnelState.getLinkMtu()).setPduSessionId(tunnelState.getPduSessionId()).setNetworkValidationStatus(tunnelState.getNetworkValidationStatus()).build();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public List getCallList() {
            ArrayList arrayList = new ArrayList();
            for (String str : this.mTunnelStateForApn.keySet()) {
                DataCallResponse dataCallResponseApnTunnelStateToDataCallResponse = apnTunnelStateToDataCallResponse(str);
                if (dataCallResponseApnTunnelStateToDataCallResponse != null) {
                    Log.d(this.SUB_TAG, "Apn: " + str + "Link state: " + dataCallResponseApnTunnelStateToDataCallResponse.getLinkStatus());
                    arrayList.add(dataCallResponseApnTunnelStateToDataCallResponse);
                }
            }
            return arrayList;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void deliverCallback(int i, int i2, DataServiceCallback dataServiceCallback, DataCallResponse dataCallResponse) {
            String str = this.SUB_TAG;
            if (dataServiceCallback == null) {
                Log.d(str, "deliverCallback: callback is null.  callbackType:" + i);
                return;
            }
            Log.d(str, "Delivering callbackType:" + i + " result:" + i2 + " rsp:" + dataCallResponse);
            if (i == 1) {
                if (i2 == 0 && dataCallResponse == null) {
                    Log.d(this.SUB_TAG, "Warning: null rsp for success case");
                }
                dataServiceCallback.onSetupDataCallComplete(i2, dataCallResponse);
                notifyDataCallListChanged(getCallList());
                return;
            }
            if (i == 2) {
                dataServiceCallback.onDeactivateDataCallComplete(i2);
                notifyDataCallListChanged(getCallList());
            } else {
                if (i != 3) {
                    return;
                }
                dataServiceCallback.onRequestDataCallListComplete(i2, getCallList());
            }
        }

        public void setupDataCall(final int i, final DataProfile dataProfile, final boolean z, boolean z2, final int i2, final LinkProperties linkProperties, final int i3, NetworkSliceInfo networkSliceInfo, TrafficDescriptor trafficDescriptor, boolean z3, final DataServiceCallback dataServiceCallback) {
            int i4;
            this.mProcessingStartTime = System.currentTimeMillis();
            Log.d(this.SUB_TAG, "Setup data call with network: " + i + ", reason: " + IwlanDataService.this.requestReasonToString(i2) + ", pduSessionId: " + i3 + ", DataProfile: " + dataProfile + ", isRoaming:" + z + ", allowRoaming: " + z2 + ", linkProperties: " + linkProperties);
            if (IwlanDataService.sDefaultDataTransport == Transport.MOBILE) {
                i4 = 0;
            } else {
                i4 = IwlanDataService.sDefaultDataTransport == Transport.WIFI ? 1 : -1;
            }
            if (dataProfile != null) {
                ApnSetting apnSetting = dataProfile.getApnSetting();
                setMetricsAtom(apnSetting != null ? apnSetting.getApnName() : "", apnSetting != null ? apnSetting.getApnTypeBitmask() : 0, i2 == 3, getCurrentCellularRat(), z, IwlanDataService.sNetworkConnected, i4);
            }
            IwlanDataService.this.postToHandler(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setupDataCall$1(i, dataProfile, z, i2, linkProperties, i3, dataServiceCallback);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$setupDataCall$1(int i, DataProfile dataProfile, boolean z, int i2, LinkProperties linkProperties, int i3, DataServiceCallback dataServiceCallback) {
            IwlanDataService.this.handleSetupDataCall(i, dataProfile, z, i2, linkProperties, i3, dataServiceCallback, this);
        }

        public void deactivateDataCall(int i, int i2, DataServiceCallback dataServiceCallback) {
            Log.d(this.SUB_TAG, "Deactivate data call with reason: " + IwlanDataService.this.requestReasonToString(i2) + ", cid: " + i + ", callback: " + dataServiceCallback);
            int configInt = i2 == 3 ? IwlanCarrierConfig.getConfigInt(IwlanDataService.mContext, getSlotIndex(), "iwlan.handover_to_wwan_release_delay_second_int") : 0;
            IwlanDataService.this.getHandler().obtainMessage(configInt > 0 ? 110 : 103, new DeactivateDataCallData(i, i2, dataServiceCallback, this, configInt)).sendToTarget();
        }

        public void requestNetworkValidation(int i, Executor executor, Consumer consumer) {
            Objects.requireNonNull(executor, "executor cannot be null");
            Objects.requireNonNull(consumer, "resultCodeCallback cannot be null");
            Log.d(IwlanDataService.TAG, "request Network Validation: " + i);
            IwlanDataService.this.getHandler().obtainMessage(112, new NetworkValidationInfo(i, executor, consumer, this)).sendToTarget();
        }

        public void forceCloseTunnelsInDeactivatingState() {
            for (Map.Entry entry : this.mTunnelStateForApn.entrySet()) {
                if (((TunnelState) entry.getValue()).getState() == 4) {
                    this.mEpdgTunnelManager.closeTunnel((String) entry.getKey(), true, getIwlanTunnelCallback(), 4);
                }
            }
        }

        void forceCloseTunnels(int i) {
            Iterator it = this.mTunnelStateForApn.entrySet().iterator();
            while (it.hasNext()) {
                this.mEpdgTunnelManager.closeTunnel((String) ((Map.Entry) it.next()).getKey(), true, getIwlanTunnelCallback(), i);
            }
        }

        public void requestDataCallList(DataServiceCallback dataServiceCallback) {
            IwlanDataService.this.getHandler().obtainMessage(104, new DataCallRequestData(dataServiceCallback, this)).sendToTarget();
        }

        protected void setTunnelState(DataProfile dataProfile, DataServiceCallback dataServiceCallback, int i, TunnelLinkProperties tunnelLinkProperties, boolean z, int i2, boolean z2, boolean z3) {
            TunnelState tunnelState = new TunnelState(dataServiceCallback);
            tunnelState.setState(i);
            tunnelState.setProtocolType(dataProfile.getApnSetting().getProtocol());
            tunnelState.setTunnelLinkProperties(tunnelLinkProperties);
            tunnelState.setIsHandover(z);
            tunnelState.setPduSessionId(i2);
            tunnelState.setIsImsOrEmergency(z2);
            tunnelState.setIsDataCallWithN1(z3);
            this.mTunnelStateForApn.put(dataProfile.getApnSetting().getApnName(), tunnelState);
            tunnelState.setApnTypeBitmask(dataProfile.getApnSetting().getApnTypeBitmask());
        }

        void setMetricsAtom(String str, int i, boolean z, int i2, boolean z2, boolean z3, int i3) {
            MetricsAtom metricsAtom = new MetricsAtom();
            metricsAtom.setApnType(i);
            metricsAtom.setIsHandover(z);
            metricsAtom.setSourceRat(i2);
            metricsAtom.setIsCellularRoaming(z2);
            metricsAtom.setIsNetworkConnected(z3);
            metricsAtom.setTransportType(i3);
            this.mMetricsAtomForApn.put(str, metricsAtom);
        }

        public MetricsAtom getMetricsAtomByApn(String str) {
            return (MetricsAtom) this.mMetricsAtomForApn.get(str);
        }

        public IwlanTunnelCallback getIwlanTunnelCallback() {
            return this.mIwlanTunnelCallback;
        }

        IwlanDataTunnelStats getTunnelStats() {
            return this.mTunnelStats;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateNetwork(Network network, LinkProperties linkProperties) {
            boolean zIsNetworkConnected = IwlanDataService.isNetworkConnected(IwlanDataService.isActiveDataOnOtherSub(getSlotIndex()), IwlanHelper.isCrossSimCallingEnabled(IwlanDataService.mContext, getSlotIndex()));
            EpdgTunnelManager epdgTunnelManager = this.mEpdgTunnelManager;
            if (zIsNetworkConnected) {
                epdgTunnelManager.updateNetwork(network, linkProperties);
            } else {
                epdgTunnelManager.updateNetwork(null, null);
            }
            if (Objects.equals(network, IwlanDataService.sNetwork)) {
                return;
            }
            for (Map.Entry entry : this.mTunnelStateForApn.entrySet()) {
                TunnelState tunnelState = (TunnelState) entry.getValue();
                if (tunnelState.getState() == 2) {
                    tunnelState.setState(5);
                    this.mEpdgTunnelManager.closeTunnel((String) entry.getKey(), true, getIwlanTunnelCallback(), 5);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isRegisteredCellInfoChanged(List list) {
            CellInfo cellInfo;
            Iterator it = list.iterator();
            while (it.hasNext()) {
                CellInfo cellInfo2 = (CellInfo) it.next();
                if (cellInfo2.isRegistered() && ((cellInfo = this.mCellInfo) == null || !cellInfo.equals(cellInfo2))) {
                    this.mCellInfo = cellInfo2;
                    Log.d(IwlanDataService.TAG, " Update cached cellinfo");
                    return true;
                }
            }
            return false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void dnsPrefetchCheck() {
            if (IwlanDataService.isNetworkConnected(IwlanDataService.isActiveDataOnOtherSub(getSlotIndex()), IwlanHelper.isCrossSimCallingEnabled(IwlanDataService.mContext, getSlotIndex())) && this.mCarrierConfigReady && this.mWfcEnabled && this.mTunnelStateForApn.isEmpty()) {
                boolean zIsNetworkRoaming = ((TelephonyManager) IwlanDataService.mContext.getSystemService(TelephonyManager.class)).createForSubscriptionId(IwlanHelper.getSubId(IwlanDataService.mContext, getSlotIndex())).isNetworkRoaming();
                Log.d(IwlanDataService.TAG, "Trigger EPDG prefetch. Roaming=" + zIsNetworkRoaming);
                this.mEpdgTunnelManager.prefetchEpdgServerList(IwlanDataService.sNetwork, zIsNetworkRoaming);
            }
        }

        private int getCurrentCellularRat() {
            List<CellInfo> allCellInfo = ((TelephonyManager) IwlanDataService.mContext.getSystemService(TelephonyManager.class)).createForSubscriptionId(IwlanHelper.getSubId(IwlanDataService.mContext, getSlotIndex())).getAllCellInfo();
            if (allCellInfo == null) {
                Log.e(IwlanDataService.TAG, "cellInfoList is NULL");
                return 0;
            }
            for (CellInfo cellInfo : allCellInfo) {
                if (cellInfo.isRegistered()) {
                    if (cellInfo instanceof CellInfoGsm) {
                        return 16;
                    }
                    if (cellInfo instanceof CellInfoWcdma) {
                        return 3;
                    }
                    if (cellInfo instanceof CellInfoLte) {
                        return 13;
                    }
                    if (cellInfo instanceof CellInfoNr) {
                        return 20;
                    }
                }
            }
            return 0;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isOnCall() {
            return this.mCallState != 0;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean shouldRetryWithInitialAttachForHandoverRequest(String str, TunnelState tunnelState) {
            return tunnelState.getIsHandover() && !(tunnelState.getIsImsOrEmergency() && isOnCall()) && ErrorPolicyManager.getInstance(IwlanDataService.mContext, getSlotIndex()).shouldRetryWithInitialAttach(str);
        }

        public void close() {
            IwlanEventListener iwlanEventListener = IwlanEventListener.getInstance(IwlanDataService.mContext, getSlotIndex());
            iwlanEventListener.removeEventListener(IwlanDataService.this.getHandler());
            iwlanEventListener.unregisterContentObserver();
            this.mEpdgTunnelManager.close();
        }

        public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
            printWriter.println("---- IwlanDataServiceProvider[" + getSlotIndex() + "] ----");
            boolean zIsDefaultDataSlot = IwlanHelper.isDefaultDataSlot(IwlanDataService.mContext, getSlotIndex());
            boolean zIsCrossSimCallingEnabled = IwlanHelper.isCrossSimCallingEnabled(IwlanDataService.mContext, getSlotIndex());
            printWriter.println("isDefaultDataSlot: " + zIsDefaultDataSlot + "subID: " + IwlanHelper.getSubId(IwlanDataService.mContext, getSlotIndex()) + " mConnectedDataSub: " + IwlanDataService.mConnectedDataSub + " isCrossSimEnabled: " + zIsCrossSimCallingEnabled);
            StringBuilder sb = new StringBuilder("isNetworkConnected: ");
            sb.append(IwlanDataService.isNetworkConnected(IwlanDataService.isActiveDataOnOtherSub(getSlotIndex()), zIsCrossSimCallingEnabled));
            sb.append(" Wfc enabled: ");
            sb.append(this.mWfcEnabled);
            printWriter.println(sb.toString());
            for (Map.Entry entry : this.mTunnelStateForApn.entrySet()) {
                printWriter.println("Tunnel state for APN: " + ((String) entry.getKey()));
                printWriter.println(entry.getValue());
            }
            printWriter.println(this.mTunnelStats);
            this.mEpdgTunnelManager.dump(printWriter);
            ErrorPolicyManager.getInstance(IwlanDataService.mContext, getSlotIndex()).dump(printWriter);
            printWriter.println("-------------------------------------");
        }

        public void setCalendar(Calendar calendar) {
            this.mCalendar = calendar;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isPdnReestablishNeededOnIdleN1Update() {
            return isN1ModeSupported() && needIncludeN1ModeCapability() != IwlanDataService.this.mIs5GEnabledOnUi;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void disconnectPdnForN1ModeUpdate() {
            if (hasActiveOrInitiatingDataCall()) {
                Log.d(IwlanDataService.TAG, "Disconnect PDNs for N1 mode update");
                forceCloseTunnels(IwlanDataService.this.mIs5GEnabledOnUi ? 2 : 1);
            }
        }

        private boolean hasActiveOrInitiatingDataCall() {
            return this.mTunnelStateForApn.values().stream().anyMatch(new Predicate() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda5
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return IwlanDataService.IwlanDataServiceProvider.$r8$lambda$sobPgOG8pwrQ2Gh6rGy84ZU9ZLE((IwlanDataService.IwlanDataServiceProvider.TunnelState) obj);
                }
            });
        }

        public static /* synthetic */ boolean $r8$lambda$sobPgOG8pwrQ2Gh6rGy84ZU9ZLE(TunnelState tunnelState) {
            return tunnelState.getState() == 3 || tunnelState.getState() == 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean needIncludeN1ModeCapability() {
            if (!IwlanCarrierConfig.getConfigBoolean(IwlanDataService.mContext, getSlotIndex(), "iwlan.update_n1_mode_on_ui_change_bool")) {
                return isN1ModeSupported();
            }
            if (isN1ModeSupported()) {
                return hasActiveOrInitiatingDataCall() ? isDataCallSetupWithN1() : IwlanDataService.this.mIs5GEnabledOnUi;
            }
            return false;
        }

        private boolean isDataCallSetupWithN1() {
            return this.mTunnelStateForApn.values().stream().anyMatch(new Predicate() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda6
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return ((IwlanDataService.IwlanDataServiceProvider.TunnelState) obj).getIsDataCallWithN1();
                }
            });
        }

        protected boolean isN1ModeSupported() {
            int[] configIntArray = IwlanCarrierConfig.getConfigIntArray(IwlanDataService.mContext, getSlotIndex(), "carrier_nr_availabilities_int_array");
            Log.d(IwlanDataService.TAG, "KEY_CARRIER_NR_AVAILABILITIES_INT_ARRAY : " + Arrays.toString(configIntArray));
            return Arrays.stream(configIntArray).anyMatch(new IntPredicate() { // from class: com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda4
                @Override // java.util.function.IntPredicate
                public final boolean test(int i) {
                    return IwlanDataService.IwlanDataServiceProvider.$r8$lambda$A3oRf6hrOIMjgEEykV9QQlu3E1Y(i);
                }
            });
        }

        public static /* synthetic */ boolean $r8$lambda$A3oRf6hrOIMjgEEykV9QQlu3E1Y(int i) {
            return i == 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void recordAndSendTunnelOpenedMetrics(TunnelMetricsInterface$OnOpenedMetrics tunnelMetricsInterface$OnOpenedMetrics) {
            MetricsAtom metricsAtom = (MetricsAtom) this.mMetricsAtomForApn.get(tunnelMetricsInterface$OnOpenedMetrics.getApnName());
            metricsAtom.setSetupRequestResult(0);
            metricsAtom.setIwlanError(0);
            metricsAtom.setDataCallFailCause(0);
            metricsAtom.setHandoverFailureMode(-1);
            metricsAtom.setRetryDurationMillis(0);
            metricsAtom.setMessageId(519);
            metricsAtom.setEpdgServerAddress(tunnelMetricsInterface$OnOpenedMetrics.getEpdgServerAddress());
            metricsAtom.setProcessingDurationMillis((int) (System.currentTimeMillis() - this.mProcessingStartTime));
            metricsAtom.setEpdgServerSelectionDurationMillis(tunnelMetricsInterface$OnOpenedMetrics.getEpdgServerSelectionDuration());
            metricsAtom.setIkeTunnelEstablishmentDurationMillis(tunnelMetricsInterface$OnOpenedMetrics.getIkeTunnelEstablishmentDuration());
            metricsAtom.setIsNetworkValidated(tunnelMetricsInterface$OnOpenedMetrics.isNetworkValidated());
            metricsAtom.sendMetricsData();
            metricsAtom.setMessageId(MetricsAtom.INVALID_MESSAGE_ID);
        }
    }

    final class IwlanDataServiceHandler extends Handler {
        private final String TAG;

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(this.TAG, "msg.what = " + IwlanDataService.eventToString(message.what));
            int i = message.what;
            if (i == 1) {
                IwlanDataServiceProvider iwlanDataServiceProvider = (IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1);
                iwlanDataServiceProvider.mCarrierConfigReady = true;
                iwlanDataServiceProvider.dnsPrefetchCheck();
                return;
            }
            if (i == 6) {
                IwlanDataServiceProvider iwlanDataServiceProvider2 = (IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1);
                iwlanDataServiceProvider2.mWfcEnabled = true;
                iwlanDataServiceProvider2.dnsPrefetchCheck();
                return;
            }
            if (i == 7) {
                ((IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1)).mWfcEnabled = false;
                return;
            }
            if (i != 8) {
                switch (i) {
                    case 10:
                        ((IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1)).mCarrierConfigReady = false;
                        return;
                    case 11:
                        List list = (List) message.obj;
                        IwlanDataServiceProvider iwlanDataServiceProvider3 = (IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1);
                        if (list == null || !iwlanDataServiceProvider3.isRegisteredCellInfoChanged(list)) {
                            return;
                        }
                        for (int i2 : IwlanCarrierConfig.getConfigIntArray(IwlanDataService.mContext, iwlanDataServiceProvider3.getSlotIndex(), "iwlan.epdg_address_priority_int_array")) {
                            if (i2 == 3) {
                                iwlanDataServiceProvider3.dnsPrefetchCheck();
                            }
                        }
                        return;
                    case 12:
                        IwlanDataServiceProvider iwlanDataServiceProvider4 = (IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1);
                        int i3 = iwlanDataServiceProvider4.mCallState;
                        int i4 = message.arg2;
                        iwlanDataServiceProvider4.mCallState = i4;
                        if (i3 == 0 && i4 == 2) {
                            iwlanDataServiceProvider4.mEpdgTunnelManager.validateUnderlyingNetwork(0);
                        }
                        if (IwlanCarrierConfig.getConfigBoolean(IwlanDataService.mContext, iwlanDataServiceProvider4.getSlotIndex(), "iwlan.update_n1_mode_on_ui_change_bool") && i3 != i4 && i4 == 0 && iwlanDataServiceProvider4.isPdnReestablishNeededOnIdleN1Update()) {
                            iwlanDataServiceProvider4.disconnectPdnForN1ModeUpdate();
                            return;
                        }
                        return;
                    case 13:
                        IwlanDataServiceProvider iwlanDataServiceProvider5 = (IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1);
                        if (IwlanCarrierConfig.getConfigBoolean(IwlanDataService.mContext, iwlanDataServiceProvider5.getSlotIndex(), "iwlan.update_n1_mode_on_ui_change_bool")) {
                            IwlanDataService.this.onPreferredNetworkTypeChanged(iwlanDataServiceProvider5, ((Long) message.obj).longValue());
                            return;
                        }
                        return;
                    case 14:
                        ((IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1)).mEpdgTunnelManager.validateUnderlyingNetwork(1);
                        return;
                    default:
                        switch (i) {
                            case 103:
                                IwlanDataService.this.handleDeactivateDataCall((DeactivateDataCallData) message.obj);
                                return;
                            case 104:
                                DataCallRequestData dataCallRequestData = (DataCallRequestData) message.obj;
                                dataCallRequestData.mIwlanDataServiceProvider.deliverCallback(3, 0, dataCallRequestData.mCallback, null);
                                return;
                            case 105:
                                Iterator it = IwlanDataService.sDataServiceProviders.values().iterator();
                                while (it.hasNext()) {
                                    ((IwlanDataServiceProvider) it.next()).forceCloseTunnels(0);
                                }
                                return;
                            default:
                                switch (i) {
                                    case 110:
                                        IwlanDataService.this.handleDeactivateDataCallWithDelay((DeactivateDataCallData) message.obj);
                                        return;
                                    case 111:
                                        IwlanDataService.handleLivenessStatusChange((TunnelValidationStatusData) message.obj);
                                        return;
                                    case 112:
                                        IwlanDataService.handleNetworkValidationRequest((NetworkValidationInfo) message.obj);
                                        return;
                                    default:
                                        throw new IllegalStateException("Unexpected value: " + message.what);
                                }
                        }
                }
            }
            ((IwlanDataServiceProvider) IwlanDataService.getDataServiceProvider(message.arg1)).updateNetwork(IwlanDataService.sNetwork, IwlanDataService.sLinkProperties);
        }

        IwlanDataServiceHandler(Looper looper) {
            super(looper);
            this.TAG = IwlanDataServiceHandler.class.getSimpleName();
        }
    }

    final class TunnelValidationStatusData {
        final String mApnName;
        final IwlanDataServiceProvider mIwlanDataServiceProvider;
        final int mStatus;

        private TunnelValidationStatusData(String str, int i, IwlanDataServiceProvider iwlanDataServiceProvider) {
            this.mApnName = str;
            this.mStatus = i;
            this.mIwlanDataServiceProvider = iwlanDataServiceProvider;
        }
    }

    final class NetworkValidationInfo {
        final int mCid;
        final Executor mExecutor;
        final IwlanDataServiceProvider mIwlanDataServiceProvider;
        final Consumer mResultCodeCallback;

        private NetworkValidationInfo(int i, Executor executor, Consumer consumer, IwlanDataServiceProvider iwlanDataServiceProvider) {
            this.mCid = i;
            this.mExecutor = executor;
            this.mResultCodeCallback = consumer;
            this.mIwlanDataServiceProvider = iwlanDataServiceProvider;
        }
    }

    final class DeactivateDataCallData {
        final DataServiceCallback mCallback;
        final int mCid;
        final int mDelayTimeSeconds;
        final IwlanDataServiceProvider mIwlanDataServiceProvider;
        final int mReason;

        private DeactivateDataCallData(int i, int i2, DataServiceCallback dataServiceCallback, IwlanDataServiceProvider iwlanDataServiceProvider, int i3) {
            this.mCid = i;
            this.mReason = i2;
            this.mCallback = dataServiceCallback;
            this.mIwlanDataServiceProvider = iwlanDataServiceProvider;
            this.mDelayTimeSeconds = i3;
        }
    }

    final class DataCallRequestData {
        final DataServiceCallback mCallback;
        final IwlanDataServiceProvider mIwlanDataServiceProvider;

        private DataCallRequestData(DataServiceCallback dataServiceCallback, IwlanDataServiceProvider iwlanDataServiceProvider) {
            this.mCallback = dataServiceCallback;
            this.mIwlanDataServiceProvider = iwlanDataServiceProvider;
        }
    }

    static int getConnectedDataSub(ConnectivityManager connectivityManager, NetworkCapabilities networkCapabilities) {
        NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
        TransportInfo transportInfo = networkCapabilities.getTransportInfo();
        sVcn = false;
        if (networkSpecifier instanceof TelephonyNetworkSpecifier) {
            return ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId();
        }
        if (!(transportInfo instanceof VcnTransportInfo)) {
            return -1;
        }
        int subIdFromVcnCaps = VcnUtils.getSubIdFromVcnCaps(connectivityManager, networkCapabilities);
        sVcn = true;
        return subIdFromVcnCaps;
    }

    static void setConnectedDataSub(int i) {
        mConnectedDataSub = i;
    }

    static boolean isActiveDataOnOtherSub(int i) {
        int subId = IwlanHelper.getSubId(mContext, i);
        int i2 = mConnectedDataSub;
        return (i2 == -1 || subId == i2) ? false : true;
    }

    static boolean isNetworkConnected(boolean z, boolean z2) {
        if (!z || !z2) {
            return sDefaultDataTransport == Transport.WIFI && sNetworkConnected;
        }
        if (sNetworkConnected && sDefaultDataTransport != Transport.MOBILE) {
            Log.e(TAG, "Internet is on other slot, but default transport is not MOBILE!");
        }
        return sNetworkConnected;
    }

    static void setNetworkConnected(boolean z, Network network, Transport transport) {
        boolean z2;
        boolean z3;
        if (sNetworkConnected == z && network.equals(sNetwork) && sDefaultDataTransport == transport) {
            return;
        }
        if (z && transport == Transport.UNSPECIFIED_NETWORK) {
            Log.e(TAG, "setNetworkConnected: Network connected but transport unspecified");
            return;
        }
        boolean z4 = true;
        if (network.equals(sNetwork)) {
            z2 = false;
        } else {
            Log.e(TAG, "System default network changed from: " + sNetwork + " TO: " + network);
            z2 = true;
        }
        if (transport != sDefaultDataTransport) {
            Log.d(TAG, "Transport was changed from " + sDefaultDataTransport.name() + " to " + transport.name());
            z3 = true;
        } else {
            z3 = false;
        }
        if (sNetworkConnected != z) {
            Log.d(TAG, "Network connected state change from " + sNetworkConnected + " to " + z);
        } else {
            z4 = false;
        }
        sDefaultDataTransport = transport;
        sNetworkConnected = z;
        if (z) {
            if (z3) {
                Iterator it = sDataServiceProviders.values().iterator();
                while (it.hasNext()) {
                    ((IwlanDataServiceProvider) it.next()).forceCloseTunnelsInDeactivatingState();
                }
            }
            if (transport == Transport.WIFI && z4) {
                IwlanEventListener.onWifiConnected(getWifiInfo(sNetworkCapabilities));
            }
            if (z2) {
                LinkProperties linkProperties = ((ConnectivityManager) mContext.getSystemService(ConnectivityManager.class)).getLinkProperties(network);
                sLinkProperties = linkProperties;
                for (IwlanDataServiceProvider iwlanDataServiceProvider : sDataServiceProviders.values()) {
                    iwlanDataServiceProvider.dnsPrefetchCheck();
                    iwlanDataServiceProvider.updateNetwork(network, linkProperties);
                }
                IwlanHelper.updateCountryCodeWhenNetworkConnected();
            }
        } else {
            for (IwlanDataServiceProvider iwlanDataServiceProvider2 : sDataServiceProviders.values()) {
                iwlanDataServiceProvider2.forceCloseTunnelsInDeactivatingState();
                iwlanDataServiceProvider2.updateNetwork(null, null);
            }
        }
        sNetwork = network;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setNetworkCapabilities(NetworkCapabilities networkCapabilities) {
        sNetworkCapabilities = networkCapabilities;
    }

    public static DataService.DataServiceProvider getDataServiceProvider(int i) {
        return (DataService.DataServiceProvider) sDataServiceProviders.get(Integer.valueOf(i));
    }

    public static Context getContext() {
        return mContext;
    }

    public DataService.DataServiceProvider onCreateDataServiceProvider(int i) {
        String str = TAG;
        Log.d(str, "Creating DataServiceProvider for " + i);
        Map map = sDataServiceProviders;
        IwlanDataServiceProvider iwlanDataServiceProvider = (IwlanDataServiceProvider) map.get(Integer.valueOf(i));
        if (iwlanDataServiceProvider != null) {
            Log.w(str, "DataServiceProvider already exists for slot " + i + ". Closing and recreating.");
            iwlanDataServiceProvider.close();
        }
        IwlanDataServiceProvider iwlanDataServiceProvider2 = new IwlanDataServiceProvider(i);
        map.put(Integer.valueOf(i), iwlanDataServiceProvider2);
        return iwlanDataServiceProvider2;
    }

    void deinitNetworkCallback() {
        this.mConnectivityManager.unregisterNetworkCallback(this.mNetworkMonitorCallback);
        this.mNetworkMonitorCallback = null;
    }

    void setAppContext(Context context) {
        mContext = context;
    }

    Handler getHandler() {
        if (this.mHandler == null) {
            this.mHandler = new IwlanDataServiceHandler(getLooper());
        }
        return this.mHandler;
    }

    Looper getLooper() {
        HandlerThread handlerThread = new HandlerThread("IwlanDataServiceThread");
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        return this.mHandlerThread.getLooper();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String eventToString(int i) {
        if (i == 1) {
            return "CARRIER_CONFIG_CHANGED_EVENT";
        }
        if (i == 6) {
            return "WIFI_CALLING_ENABLE_EVENT";
        }
        if (i == 7) {
            return "WIFI_CALLING_DISABLE_EVENT";
        }
        if (i != 8) {
            switch (i) {
                case 10:
                    return "CARRIER_CONFIG_UNKNOWN_CARRIER_EVENT";
                case 11:
                    return "CELLINFO_CHANGED_EVENT";
                case 12:
                    return "CALL_STATE_CHANGED_EVENT";
                case 13:
                    return "PREFERRED_NETWORK_TYPE_CHANGED_EVENT";
                case 14:
                    return "SCREEN_ON_EVENT";
                default:
                    switch (i) {
                        case 103:
                            return "EVENT_DEACTIVATE_DATA_CALL";
                        case 104:
                            return "EVENT_DATA_CALL_LIST_REQUEST";
                        case 105:
                            return "EVENT_FORCE_CLOSE_TUNNEL";
                        case 106:
                            return "EVENT_ADD_DATA_SERVICE_PROVIDER";
                        case 107:
                            return "EVENT_REMOVE_DATA_SERVICE_PROVIDER";
                        default:
                            switch (i) {
                                case 110:
                                    return "EVENT_DEACTIVATE_DATA_CALL_WITH_DELAY";
                                case 111:
                                    return "EVENT_ON_LIVENESS_STATUS_CHANGED";
                                case 112:
                                    return "EVENT_REQUEST_NETWORK_VALIDATION";
                                default:
                                    return "Unknown(" + i + ")";
                            }
                    }
            }
        }
        return "CROSS_SIM_CALLING_ENABLE_EVENT";
    }

    private void initAllowedNetworkType() {
        this.mIs5GEnabledOnUi = (this.mTelephonyManager.getAllowedNetworkTypesBitmask() & 524288) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPreferredNetworkTypeChanged(IwlanDataServiceProvider iwlanDataServiceProvider, long j) {
        boolean z = (j & 524288) != 0;
        boolean z2 = this.mIs5GEnabledOnUi;
        this.mIs5GEnabledOnUi = z;
        if (!iwlanDataServiceProvider.isN1ModeSupported() || z2 == z || iwlanDataServiceProvider.isOnCall()) {
            return;
        }
        iwlanDataServiceProvider.disconnectPdnForN1ModeUpdate();
    }

    private static WifiInfo getWifiInfo(NetworkCapabilities networkCapabilities) {
        if (networkCapabilities == null) {
            Log.d(TAG, "Cannot obtain wifi info, networkCapabilities is null");
            return null;
        }
        TransportInfo transportInfo = networkCapabilities.getTransportInfo();
        if (transportInfo instanceof WifiInfo) {
            return (WifiInfo) transportInfo;
        }
        return null;
    }

    void registerServices(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        this.mConnectivityManager = connectivityManager;
        Objects.requireNonNull(connectivityManager);
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(TelephonyManager.class);
        this.mTelephonyManager = telephonyManager;
        Objects.requireNonNull(telephonyManager);
        IwlanNetworkMonitorCallback iwlanNetworkMonitorCallback = new IwlanNetworkMonitorCallback();
        this.mNetworkMonitorCallback = iwlanNetworkMonitorCallback;
        this.mConnectivityManager.registerSystemDefaultNetworkCallback(iwlanNetworkMonitorCallback, getHandler());
        IwlanBroadcastReceiver.startListening(context);
        IwlanCarrierConfigChangeListener.startListening(context);
        IwlanHelper.startCountryDetector(context);
        initAllowedNetworkType();
    }

    void unregisterServices() {
        IwlanCarrierConfigChangeListener.stopListening(mContext);
        IwlanBroadcastReceiver.stopListening(mContext);
        deinitNetworkCallback();
    }

    public void onCreate() {
        Context contextCreateAttributionContext = getApplicationContext().createAttributionContext("IWLAN");
        setAppContext(contextCreateAttributionContext);
        registerServices(contextCreateAttributionContext);
    }

    public void onDestroy() {
        unregisterServices();
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        Log.d(TAG, "IwlanDataService onBind");
        return super.onBind(intent);
    }

    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "IwlanDataService onUnbind");
        getHandler().obtainMessage(105).sendToTarget();
        return super.onUnbind(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean postToHandler(Runnable runnable) {
        return this.mHandler.post(runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTunnelOpened(String str, TunnelLinkProperties tunnelLinkProperties, IwlanDataServiceProvider iwlanDataServiceProvider, TunnelMetricsInterface$OnOpenedMetrics tunnelMetricsInterface$OnOpenedMetrics) {
        Log.d(iwlanDataServiceProvider.SUB_TAG, "Tunnel opened! APN: " + str + ", linkProperties: " + tunnelLinkProperties);
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(str);
        tunnelState.setTunnelLinkProperties(tunnelLinkProperties);
        tunnelState.setState(3);
        iwlanDataServiceProvider.mTunnelStats.reportTunnelSetupSuccess(str, tunnelState);
        iwlanDataServiceProvider.recordAndSendTunnelOpenedMetrics(tunnelMetricsInterface$OnOpenedMetrics);
        iwlanDataServiceProvider.deliverCallback(1, 0, tunnelState.getDataServiceCallback(), iwlanDataServiceProvider.apnTunnelStateToDataCallResponse(str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTunnelClosed(String str, IwlanError iwlanError, IwlanDataServiceProvider iwlanDataServiceProvider, TunnelMetricsInterface$OnClosedMetrics tunnelMetricsInterface$OnClosedMetrics) {
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(str);
        if (tunnelState == null) {
            if (iwlanError.getErrorType() != 9) {
                Log.w(TAG, "Tunnel state does not exist! Unexpected IwlanError: " + iwlanError);
                return;
            }
            return;
        }
        if (tunnelState.hasPendingDeactivateDataCallData()) {
            DeactivateDataCallData pendingDeactivateDataCallData = tunnelState.getPendingDeactivateDataCallData();
            Handler handler = getHandler();
            if (handler.hasMessages(103, pendingDeactivateDataCallData)) {
                handler.removeMessages(103, pendingDeactivateDataCallData);
            }
        }
        iwlanDataServiceProvider.mTunnelStats.reportTunnelDown(str, tunnelState);
        iwlanDataServiceProvider.mTunnelStateForApn.remove(str);
        MetricsAtom metricsAtom = (MetricsAtom) iwlanDataServiceProvider.mMetricsAtomForApn.get(str);
        if (tunnelState.getState() == 2 || tunnelState.getState() == 5) {
            DataCallResponse.Builder builder = new DataCallResponse.Builder();
            builder.setId(str.hashCode()).setProtocolType(tunnelState.getRequestedProtocolType());
            if (iwlanDataServiceProvider.shouldRetryWithInitialAttachForHandoverRequest(str, tunnelState)) {
                builder.setHandoverFailureMode(3);
                metricsAtom.setHandoverFailureMode(3);
            } else if (tunnelState.getIsHandover()) {
                builder.setHandoverFailureMode(2);
                metricsAtom.setHandoverFailureMode(2);
            }
            int dataFailCause = ErrorPolicyManager.getInstance(mContext, iwlanDataServiceProvider.getSlotIndex()).getDataFailCause(str);
            if (dataFailCause != 0) {
                builder.setCause(dataFailCause);
                metricsAtom.setDataCallFailCause(dataFailCause);
                int millis = (int) ErrorPolicyManager.getInstance(mContext, iwlanDataServiceProvider.getSlotIndex()).getRemainingBackoffDuration(str).toMillis();
                if (!tunnelState.getIsHandover() && tunnelState.hasApnType(512)) {
                    millis = -1;
                }
                builder.setRetryDurationMillis(millis);
                metricsAtom.setRetryDurationMillis(millis);
            } else {
                builder.setCause(10500);
                metricsAtom.setDataCallFailCause(10500);
                builder.setRetryDurationMillis(5000L);
                metricsAtom.setRetryDurationMillis(5000);
            }
            metricsAtom.setSetupRequestResult(0);
            metricsAtom.setIwlanError(iwlanError.getErrorType());
            metricsAtom.setIwlanErrorWrappedClassnameAndStack(iwlanError);
            metricsAtom.setMessageId(519);
            metricsAtom.setErrorCountOfSameCause(ErrorPolicyManager.getInstance(mContext, iwlanDataServiceProvider.getSlotIndex()).getLastErrorCountOfSameCause(str));
            metricsAtom.setEpdgServerAddress(tunnelMetricsInterface$OnClosedMetrics.getEpdgServerAddress());
            metricsAtom.setProcessingDurationMillis(iwlanDataServiceProvider.mProcessingStartTime > 0 ? (int) (System.currentTimeMillis() - iwlanDataServiceProvider.mProcessingStartTime) : 0);
            metricsAtom.setEpdgServerSelectionDurationMillis(tunnelMetricsInterface$OnClosedMetrics.getEpdgServerSelectionDuration());
            metricsAtom.setIkeTunnelEstablishmentDurationMillis(tunnelMetricsInterface$OnClosedMetrics.getIkeTunnelEstablishmentDuration());
            metricsAtom.setIsNetworkValidated(tunnelMetricsInterface$OnClosedMetrics.isNetworkValidated());
            metricsAtom.sendMetricsData();
            metricsAtom.setMessageId(MetricsAtom.INVALID_MESSAGE_ID);
            iwlanDataServiceProvider.mMetricsAtomForApn.remove(str);
            iwlanDataServiceProvider.deliverCallback(1, 0, tunnelState.getDataServiceCallback(), builder.build());
            return;
        }
        if (tunnelState.getState() == 4) {
            if (iwlanError.getErrorType() != 0 && iwlanError.getErrorType() != 2) {
                Log.e(TAG, "Unexpected error during tunnel bring down: " + iwlanError);
            }
            iwlanDataServiceProvider.deliverCallback(2, 0, tunnelState.getDataServiceCallback(), null);
            return;
        }
        iwlanDataServiceProvider.notifyDataCallListChanged(iwlanDataServiceProvider.getCallList());
        metricsAtom.setDataCallFailCause(ErrorPolicyManager.getInstance(mContext, iwlanDataServiceProvider.getSlotIndex()).getDataFailCause(str));
        if (((WifiManager) mContext.getSystemService(WifiManager.class)) == null) {
            Log.e(TAG, "Could not find wifiManager");
            return;
        }
        WifiInfo wifiInfo = getWifiInfo(sNetworkCapabilities);
        if (wifiInfo == null) {
            Log.e(TAG, "wifiInfo is null");
        } else {
            metricsAtom.setWifiSignalValue(wifiInfo.getRssi());
            metricsAtom.setMessageId(520);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetupDataCall(int i, DataProfile dataProfile, boolean z, int i2, LinkProperties linkProperties, int i3, DataServiceCallback dataServiceCallback, IwlanDataServiceProvider iwlanDataServiceProvider) {
        int protocol;
        if (i != 5 || dataProfile == null || dataProfile.getApnSetting() == null || (linkProperties == null && i2 == 3)) {
            iwlanDataServiceProvider.deliverCallback(1, 2, dataServiceCallback, null);
            return;
        }
        int slotIndex = iwlanDataServiceProvider.getSlotIndex();
        boolean zIsCrossSimCallingEnabled = IwlanHelper.isCrossSimCallingEnabled(mContext, slotIndex);
        boolean zIsNetworkConnected = isNetworkConnected(isActiveDataOnOtherSub(slotIndex), zIsCrossSimCallingEnabled);
        StringBuilder sb = new StringBuilder();
        String str = TAG;
        sb.append(str);
        sb.append("[");
        sb.append(slotIndex);
        sb.append("]");
        Log.d(sb.toString(), "isDds: " + IwlanHelper.isDefaultDataSlot(mContext, slotIndex) + ", isActiveDataOnOtherSub: " + isActiveDataOnOtherSub(slotIndex) + ", isCstEnabled: " + zIsCrossSimCallingEnabled + ", transport: " + sDefaultDataTransport);
        if (!zIsNetworkConnected) {
            iwlanDataServiceProvider.deliverCallback(1, 5, dataServiceCallback, null);
            return;
        }
        iwlanDataServiceProvider.mEpdgTunnelManager.updateNetwork(sNetwork, sLinkProperties);
        Log.d(str, "Update Network for SetupDataCall request");
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(dataProfile.getApnSetting().getApnName());
        if (tunnelState != null) {
            if (tunnelState.getPduSessionId() == i3 && tunnelState.getState() == 3) {
                Log.w(str + "[" + slotIndex + "]", "The tunnel for " + dataProfile.getApnSetting().getApnName() + " already exists.");
                iwlanDataServiceProvider.deliverCallback(1, 0, dataServiceCallback, iwlanDataServiceProvider.apnTunnelStateToDataCallResponse(dataProfile.getApnSetting().getApnName()));
                return;
            }
            Log.e(str + "[" + slotIndex + "]", "Force close the existing PDN. pduSessionId = " + tunnelState.getPduSessionId() + " Tunnel State = " + tunnelState.getState());
            iwlanDataServiceProvider.mEpdgTunnelManager.closeTunnel(dataProfile.getApnSetting().getApnName(), true, iwlanDataServiceProvider.getIwlanTunnelCallback(), 3);
            iwlanDataServiceProvider.deliverCallback(1, 5, dataServiceCallback, null);
            return;
        }
        int apnTypeBitmask = dataProfile.getApnSetting().getApnTypeBitmask();
        boolean zHasApnTypes = hasApnTypes(apnTypeBitmask, 64);
        boolean zHasApnTypes2 = hasApnTypes(apnTypeBitmask, 512);
        boolean zNeedIncludeN1ModeCapability = iwlanDataServiceProvider.needIncludeN1ModeCapability();
        if (IwlanCarrierConfig.getConfigBoolean(mContext, slotIndex, "iwlan.n1_mode_exclusion_for_emergency_session_bool") && zHasApnTypes2) {
            zNeedIncludeN1ModeCapability = false;
        }
        TunnelSetupRequest.Builder pduSessionId = TunnelSetupRequest.builder().setApnName(dataProfile.getApnSetting().getApnName()).setIsRoaming(z).setPduSessionId(zNeedIncludeN1ModeCapability ? i3 : 0);
        if (z) {
            protocol = dataProfile.getApnSetting().getRoamingProtocol();
        } else {
            protocol = dataProfile.getApnSetting().getProtocol();
        }
        TunnelSetupRequest.Builder isEmergency = pduSessionId.setApnIpProtocol(protocol).setRequestPcscf(zHasApnTypes || zHasApnTypes2).setIsEmergency(zHasApnTypes2);
        int i4 = 3;
        if (i2 == 3) {
            for (LinkAddress linkAddress : linkProperties.getLinkAddresses()) {
                if (linkAddress.isIpv4()) {
                    isEmergency.setSrcIpv4Address(linkAddress.getAddress());
                } else if (linkAddress.isIpv6()) {
                    isEmergency.setSrcIpv6Address(linkAddress.getAddress());
                    isEmergency.setSrcIpv6AddressPrefixLength(linkAddress.getPrefixLength());
                }
            }
            i4 = 3;
        }
        iwlanDataServiceProvider.setTunnelState(dataProfile, dataServiceCallback, 2, null, i2 == i4, i3, zHasApnTypes || zHasApnTypes2, zNeedIncludeN1ModeCapability);
        boolean zBringUpTunnel = iwlanDataServiceProvider.mEpdgTunnelManager.bringUpTunnel(isEmergency.build(), iwlanDataServiceProvider.getIwlanTunnelCallback());
        Log.d(TAG + "[" + slotIndex + "]", "bringup Tunnel with result:" + zBringUpTunnel);
        if (zBringUpTunnel) {
            return;
        }
        iwlanDataServiceProvider.mTunnelStateForApn.remove(dataProfile.getApnSetting().getApnName());
        iwlanDataServiceProvider.deliverCallback(1, 2, dataServiceCallback, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeactivateDataCall(DeactivateDataCallData deactivateDataCallData) {
        handleDeactivateDataCall(deactivateDataCallData, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeactivateDataCallWithDelay(DeactivateDataCallData deactivateDataCallData) {
        handleDeactivateDataCall(deactivateDataCallData, true);
    }

    private void handleDeactivateDataCall(DeactivateDataCallData deactivateDataCallData, boolean z) {
        IwlanDataServiceProvider iwlanDataServiceProvider = deactivateDataCallData.mIwlanDataServiceProvider;
        String strFindMatchingApn = findMatchingApn(iwlanDataServiceProvider, deactivateDataCallData.mCid);
        if (strFindMatchingApn == null) {
            deliverDeactivationError(iwlanDataServiceProvider, deactivateDataCallData.mCallback);
        } else if (z) {
            Log.d(TAG, "Delaying deactivation for APN: ".concat(strFindMatchingApn));
            scheduleDelayedDeactivateDataCall(iwlanDataServiceProvider, deactivateDataCallData, strFindMatchingApn);
        } else {
            Log.d(TAG, "Processing deactivation for APN: ".concat(strFindMatchingApn));
            processDeactivateDataCall(iwlanDataServiceProvider, deactivateDataCallData, strFindMatchingApn);
        }
    }

    private static String findMatchingApn(IwlanDataServiceProvider iwlanDataServiceProvider, final int i) {
        return (String) iwlanDataServiceProvider.mTunnelStateForApn.keySet().stream().filter(new Predicate() { // from class: com.google.android.iwlan.IwlanDataService$$ExternalSyntheticLambda3
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return IwlanDataService.m16$r8$lambda$qqXV2wBY8i2mnZv6NBnfOgaM9Q(i, (String) obj);
            }
        }).findFirst().orElse(null);
    }

    /* JADX INFO: renamed from: $r8$lambda$qqXV2-wBY8i2mnZv6NBnfOgaM9Q, reason: not valid java name */
    public static /* synthetic */ boolean m16$r8$lambda$qqXV2wBY8i2mnZv6NBnfOgaM9Q(int i, String str) {
        return str.hashCode() == i;
    }

    private static void deliverDeactivationError(IwlanDataServiceProvider iwlanDataServiceProvider, DataServiceCallback dataServiceCallback) {
        iwlanDataServiceProvider.deliverCallback(2, 2, dataServiceCallback, null);
    }

    private void scheduleDelayedDeactivateDataCall(IwlanDataServiceProvider iwlanDataServiceProvider, DeactivateDataCallData deactivateDataCallData, String str) {
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(str);
        tunnelState.setPendingDeactivateDataCallData(deactivateDataCallData);
        tunnelState.setState(4);
        Handler handler = getHandler();
        handler.sendMessageDelayed(handler.obtainMessage(103, deactivateDataCallData), ((long) deactivateDataCallData.mDelayTimeSeconds) * 1000);
    }

    private static void processDeactivateDataCall(IwlanDataServiceProvider iwlanDataServiceProvider, DeactivateDataCallData deactivateDataCallData, String str) {
        int slotIndex = iwlanDataServiceProvider.getSlotIndex();
        boolean zIsNetworkConnected = isNetworkConnected(isActiveDataOnOtherSub(slotIndex), IwlanHelper.isCrossSimCallingEnabled(mContext, slotIndex));
        boolean z = deactivateDataCallData.mReason == 3;
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(str);
        tunnelState.setState(4);
        tunnelState.setDataServiceCallback(deactivateDataCallData.mCallback);
        iwlanDataServiceProvider.mEpdgTunnelManager.closeTunnel(str, !zIsNetworkConnected || z, iwlanDataServiceProvider.getIwlanTunnelCallback(), 6);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleNetworkValidationRequest(NetworkValidationInfo networkValidationInfo) {
        IwlanDataServiceProvider iwlanDataServiceProvider = networkValidationInfo.mIwlanDataServiceProvider;
        int i = networkValidationInfo.mCid;
        Executor executor = networkValidationInfo.mExecutor;
        final Consumer consumer = networkValidationInfo.mResultCodeCallback;
        String strFindMatchingApn = findMatchingApn(iwlanDataServiceProvider, i);
        if (strFindMatchingApn == null) {
            Log.w(TAG, "handleNetworkValidationRequest: No APN for CID: " + i);
            executor.execute(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    consumer.accept(4);
                }
            });
            return;
        }
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(strFindMatchingApn);
        if (tunnelState == null) {
            Log.e(TAG, "handleNetworkValidationRequest: No tunnel state for APN: ".concat(strFindMatchingApn));
            executor.execute(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    consumer.accept(4);
                }
            });
        } else {
            Log.d(TAG, "handleNetworkValidationRequest: Validating network for APN: ".concat(strFindMatchingApn));
            executor.execute(new Runnable() { // from class: com.google.android.iwlan.IwlanDataService$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    consumer.accept(0);
                }
            });
            iwlanDataServiceProvider.mEpdgTunnelManager.requestNetworkValidationForApn(strFindMatchingApn);
            tunnelState.setNetworkValidationStatus(2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleLivenessStatusChange(TunnelValidationStatusData tunnelValidationStatusData) {
        IwlanDataServiceProvider iwlanDataServiceProvider = tunnelValidationStatusData.mIwlanDataServiceProvider;
        IwlanDataServiceProvider.TunnelState tunnelState = (IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(tunnelValidationStatusData.mApnName);
        if (tunnelState == null) {
            Log.w(TAG, "EVENT_ON_LIVENESS_STATUS_CHANGED: tunnel state is null.");
        } else {
            tunnelState.setNetworkValidationStatus(tunnelValidationStatusData.mStatus);
            iwlanDataServiceProvider.notifyDataCallListChanged(iwlanDataServiceProvider.getCallList());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTunnelPropertiesChanged(String str, TunnelLinkProperties tunnelLinkProperties, IwlanDataServiceProvider iwlanDataServiceProvider) {
        ((IwlanDataServiceProvider.TunnelState) iwlanDataServiceProvider.mTunnelStateForApn.get(str)).setTunnelLinkProperties(tunnelLinkProperties);
        iwlanDataServiceProvider.notifyDataCallListChanged(iwlanDataServiceProvider.getCallList());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String requestReasonToString(int i) {
        if (i == 0) {
            return "UNKNOWN";
        }
        if (i == 1) {
            return "NORMAL";
        }
        if (i == 2) {
            return "SHUTDOWN";
        }
        if (i == 3) {
            return "HANDOVER";
        }
        return "UNKNOWN(" + i + ")";
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        String str;
        if (sDefaultDataTransport == Transport.MOBILE) {
            str = "CELLULAR";
        } else if (sDefaultDataTransport != Transport.WIFI) {
            str = "UNSPECIFIED";
        } else {
            str = "WIFI";
        }
        printWriter.println("Default transport: ".concat(str));
        for (IwlanDataServiceProvider iwlanDataServiceProvider : sDataServiceProviders.values()) {
            printWriter.println();
            iwlanDataServiceProvider.dump(fileDescriptor, printWriter, strArr);
            printWriter.println();
            printWriter.println();
        }
    }
}
