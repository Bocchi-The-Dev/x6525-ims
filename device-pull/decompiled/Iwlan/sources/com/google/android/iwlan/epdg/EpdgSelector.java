package com.google.android.iwlan.epdg;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.DnsResolver;
import android.net.InetAddresses;
import android.net.LinkProperties;
import android.net.Network;
import android.net.ipsec.ike.exceptions.IkeException;
import android.net.ipsec.ike.exceptions.IkeIOException;
import android.net.ipsec.ike.exceptions.IkeProtocolException;
import android.telephony.CellIdentityNr;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoNr;
import android.telephony.CellInfoTdscdma;
import android.telephony.CellInfoWcdma;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import com.google.android.iwlan.ErrorPolicyManager;
import com.google.android.iwlan.IwlanCarrierConfig;
import com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda2;
import com.google.android.iwlan.IwlanError;
import com.google.android.iwlan.IwlanEventListener$$ExternalSyntheticLambda2;
import com.google.android.iwlan.IwlanHelper;
import com.google.android.iwlan.flags.FeatureFlags;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public class EpdgSelector {
    private static final Pattern PLMN_PATTERN = Pattern.compile("\\d{5,6}");
    BlockingQueue dnsResolutionQueue;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    Future mDnsPrefetchFuture;
    Executor mDnsResolutionExecutor;
    ExecutorService mEpdgSelectionExecutor;
    private final ErrorPolicyManager mErrorPolicyManager;
    private final int mSlotId;
    Future mSosDnsPrefetchFuture;
    ExecutorService mSosEpdgSelectionExecutor;
    private final Set mTemporaryExcludedAddresses;
    private int mV4PcoId = -1;
    private int mV6PcoId = -1;
    private final List mV4PcoData = new ArrayList();
    private final List mV6PcoData = new ArrayList();
    final Comparator inetAddressComparator = new Comparator() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda1
        @Override // java.util.Comparator
        public final int compare(Object obj, Object obj2) {
            return EpdgSelector.$r8$lambda$IxoYJ2YZco_qamwb8b5ktTZZHAE((InetAddress) obj, (InetAddress) obj2);
        }
    };

    public interface EpdgSelectorCallback {
        void onError(int i, IwlanError iwlanError);

        void onServerListChanged(int i, List list);
    }

    public static /* synthetic */ int $r8$lambda$IxoYJ2YZco_qamwb8b5ktTZZHAE(InetAddress inetAddress, InetAddress inetAddress2) {
        if ((inetAddress instanceof Inet4Address) && (inetAddress2 instanceof Inet6Address)) {
            return -1;
        }
        return ((inetAddress instanceof Inet6Address) && (inetAddress2 instanceof Inet4Address)) ? 1 : 0;
    }

    EpdgSelector(Context context, int i, FeatureFlags featureFlags) {
        this.mContext = context;
        this.mSlotId = i;
        this.mConnectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        this.mErrorPolicyManager = ErrorPolicyManager.getInstance(context, i);
        registerBroadcastReceiver();
        this.mTemporaryExcludedAddresses = new HashSet();
        initializeExecutors();
    }

    private void registerBroadcastReceiver() {
        this.mContext.registerReceiver(new BroadcastReceiver() { // from class: com.google.android.iwlan.epdg.EpdgSelector.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                Log.d("EpdgSelector", "onReceive: " + action);
                if (Objects.equals(action, "android.telephony.action.CARRIER_SIGNAL_PCO_VALUE")) {
                    EpdgSelector.this.processCarrierSignalPcoValue(intent);
                }
            }
        }, new IntentFilter("android.telephony.action.CARRIER_SIGNAL_PCO_VALUE"), 2);
    }

    private void initializeExecutors() {
        this.dnsResolutionQueue = new ArrayBlockingQueue(150);
        BlockingQueue blockingQueue = this.dnsResolutionQueue;
        TimeUnit timeUnit = TimeUnit.SECONDS;
        this.mDnsResolutionExecutor = new ThreadPoolExecutor(0, 25, 60L, timeUnit, blockingQueue);
        this.mEpdgSelectionExecutor = new ThreadPoolExecutor(0, 3, 60L, timeUnit, new SynchronousQueue());
        this.mSosEpdgSelectionExecutor = new ThreadPoolExecutor(0, 3, 60L, timeUnit, new SynchronousQueue());
    }

    private void clearPcoData() {
        Log.d("EpdgSelector", "Clear PCO data");
        this.mV4PcoId = -1;
        this.mV6PcoId = -1;
        this.mV4PcoData.clear();
        this.mV6PcoData.clear();
    }

    void onEpdgConnectedSuccessfully() {
        clearExcludedIpAddresses();
    }

    void onEpdgConnectionFailed(InetAddress inetAddress, IkeException ikeException) {
        if ((ikeException instanceof IkeProtocolException) || (ikeException instanceof IkeIOException)) {
            excludeIpAddress(inetAddress);
        }
    }

    private void excludeIpAddress(InetAddress inetAddress) {
        Log.d("EpdgSelector", "Added " + inetAddress + " into temporary excluded addresses");
        this.mTemporaryExcludedAddresses.add(inetAddress);
    }

    private void clearExcludedIpAddresses() {
        Log.d("EpdgSelector", "Cleared temporary excluded addresses");
        this.mTemporaryExcludedAddresses.clear();
    }

    private boolean isInExcludedIpAddresses(InetAddress inetAddress) {
        return this.mTemporaryExcludedAddresses.contains(inetAddress);
    }

    private CompletableFuture submitDnsResolverQuery(final String str, Network network, int i, Executor executor) {
        final CompletableFuture completableFuture = new CompletableFuture();
        DnsResolver.getInstance().query(network, str, i, 0, executor, null, new DnsResolver.Callback(this) { // from class: com.google.android.iwlan.epdg.EpdgSelector.2
            @Override // android.net.DnsResolver.Callback
            public void onAnswer(List list, int i2) {
                if (i2 != 0) {
                    Log.e("EpdgSelector", "DnsResolver Response Code = " + i2 + " for domain " + str);
                }
                completableFuture.complete(Map.entry(str, list));
            }

            @Override // android.net.DnsResolver.Callback
            public void onError(DnsResolver.DnsException dnsException) {
                Log.e("EpdgSelector", "Resolve DNS with error: " + dnsException + " for domain: " + str);
                completableFuture.complete(null);
            }
        });
        return completableFuture;
    }

    private List v4v6ProtocolFilter(List list, int i) {
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            InetAddress inetAddress = (InetAddress) it.next();
            if (!IwlanHelper.isIpv4EmbeddedIpv6Address(inetAddress)) {
                if (i != 0) {
                    if (i != 1) {
                        if (i == 2) {
                            arrayList.add(inetAddress);
                        } else {
                            Log.d("EpdgSelector", "Invalid ProtoFilter : " + i);
                        }
                    } else if (inetAddress instanceof Inet6Address) {
                        arrayList.add(inetAddress);
                    }
                } else if (inetAddress instanceof Inet4Address) {
                    arrayList.add(inetAddress);
                }
            }
        }
        return arrayList;
    }

    private CompletableFuture allOf(final List list) {
        return CompletableFuture.allOf((CompletableFuture[]) list.toArray(new CompletableFuture[0])).thenApply(new Function() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda9
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return EpdgSelector.$r8$lambda$0U9ZYb0v42zJSlpVvqWcPj5jpOQ(list, (Void) obj);
            }
        });
    }

    public static /* synthetic */ List $r8$lambda$0U9ZYb0v42zJSlpVvqWcPj5jpOQ(List list, Void r1) {
        return (List) list.stream().map(new Function() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda10
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((CompletableFuture) obj).join();
            }
        }).filter(new Predicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda11
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return Objects.nonNull(obj);
            }
        }).collect(Collectors.toList());
    }

    private boolean hasLocalIpv4Address(Network network) {
        LinkProperties linkProperties = this.mConnectivityManager.getLinkProperties(network);
        return linkProperties != null && linkProperties.getAllLinkAddresses().stream().anyMatch(new IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda2());
    }

    private boolean hasLocalIpv6Address(Network network) {
        LinkProperties linkProperties = this.mConnectivityManager.getLinkProperties(network);
        return linkProperties != null && linkProperties.hasGlobalIpv6Address();
    }

    private void printParallelDnsResult(Map map) {
        Log.d("EpdgSelector", "Parallel DNS resolution result:");
        for (String str : map.keySet()) {
            Log.d("EpdgSelector", str + ": " + map.get(str));
        }
    }

    private List filterExcludedAddresses(List list) {
        if (this.mTemporaryExcludedAddresses.containsAll(list)) {
            Log.d("EpdgSelector", "All valid ip are tried and excluded, clear all excluded address and retry entire list again");
            clearExcludedIpAddresses();
        }
        List list2 = list.stream().filter(new Predicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda7
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return this.f$0.lambda$filterExcludedAddresses$2((InetAddress) obj);
            }
        }).toList();
        int size = list2.size() - list.size();
        if (size > 0) {
            Log.d("EpdgSelector", "Excluded " + size + " out of " + list.size() + " addresses from the list due to recent failures");
        }
        return list2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$filterExcludedAddresses$2(InetAddress inetAddress) {
        return !isInExcludedIpAddresses(inetAddress);
    }

    private Map getIP(List list, int i, Network network, long j) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (!hasLocalIpv6Address(network)) {
            i = 0;
        }
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            String str = (String) it.next();
            if (InetAddresses.isNumericAddress(str)) {
                Log.d("EpdgSelector", str + " is a numeric IP address!");
                linkedHashMap.put("NO_DOMAIN", new ArrayList(List.of(InetAddresses.parseNumericAddress(str))));
            } else {
                linkedHashMap.put(str, new ArrayList());
                if (hasLocalIpv4Address(network)) {
                    arrayList.add(submitDnsResolverQuery(str, network, 1, this.mDnsResolutionExecutor));
                }
                if (hasLocalIpv6Address(network)) {
                    arrayList.add(submitDnsResolverQuery(str, network, 28, this.mDnsResolutionExecutor));
                }
            }
        }
        try {
            try {
                try {
                    try {
                        List<Map.Entry> list2 = (List) allOf(arrayList).get(j, TimeUnit.SECONDS);
                        if (list2 == null) {
                            Log.w("EpdgSelector", "No IP addresses in parallel DNS query!");
                            return linkedHashMap;
                        }
                        for (Map.Entry entry : list2) {
                            String str2 = (String) entry.getKey();
                            List listV4v6ProtocolFilter = v4v6ProtocolFilter((List) entry.getValue(), i);
                            if (linkedHashMap.containsKey(str2)) {
                                ((List) linkedHashMap.get(str2)).addAll(listV4v6ProtocolFilter);
                            } else {
                                Log.w("EpdgSelector", "Unexpected domain name in DnsResolver result: " + str2);
                            }
                        }
                        return linkedHashMap;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        Log.e("EpdgSelector", "InterruptedException: ", e);
                        Log.w("EpdgSelector", "No IP addresses in parallel DNS query!");
                    }
                } catch (ExecutionException e2) {
                    Log.e("EpdgSelector", "Cause of ExecutionException: ", e2.getCause());
                    Log.w("EpdgSelector", "No IP addresses in parallel DNS query!");
                }
            } catch (TimeoutException e3) {
                Log.e("EpdgSelector", "TimeoutException: ", e3);
                Log.w("EpdgSelector", "No IP addresses in parallel DNS query!");
            }
        } catch (Throwable th) {
            Log.w("EpdgSelector", "No IP addresses in parallel DNS query!");
            throw th;
        }
    }

    private void getIP(String str, int i, List list, Network network) {
        ArrayList arrayList = new ArrayList();
        Log.d("EpdgSelector", "Input domainName : " + str);
        if (InetAddresses.isNumericAddress(str)) {
            Log.d("EpdgSelector", str + " is a numeric IP address!");
            arrayList.add(InetAddresses.parseNumericAddress(str));
        } else {
            try {
                final CompletableFuture completableFuture = new CompletableFuture();
                DnsResolver.getInstance().query(network, str, 0, new IwlanEventListener$$ExternalSyntheticLambda2(), null, new DnsResolver.Callback(this) { // from class: com.google.android.iwlan.epdg.EpdgSelector.3
                    @Override // android.net.DnsResolver.Callback
                    public void onAnswer(List list2, int i2) {
                        if (i2 != 0) {
                            Log.e("EpdgSelector", "DnsResolver Response Code = " + i2);
                        }
                        completableFuture.complete(list2);
                    }

                    @Override // android.net.DnsResolver.Callback
                    public void onError(DnsResolver.DnsException dnsException) {
                        Log.e("EpdgSelector", "Resolve DNS with error : " + dnsException);
                        completableFuture.completeExceptionally(dnsException);
                    }
                });
                arrayList = new ArrayList((Collection) completableFuture.get(6L, TimeUnit.SECONDS));
            } catch (InterruptedException e) {
                Thread threadCurrentThread = Thread.currentThread();
                if (Thread.interrupted()) {
                    threadCurrentThread.interrupt();
                }
                Log.e("EpdgSelector", "InterruptedException: ", e);
            } catch (ExecutionException e2) {
                Log.e("EpdgSelector", "Cause of ExecutionException: ", e2.getCause());
            } catch (TimeoutException e3) {
                Log.e("EpdgSelector", "TimeoutException: ", e3);
            }
        }
        list.addAll(v4v6ProtocolFilter(arrayList, i));
    }

    private String[] getPlmnList() {
        List plmnsFromCarrierConfig = getPlmnsFromCarrierConfig();
        Log.d("EpdgSelector", "plmnsFromCarrierConfig:" + plmnsFromCarrierConfig);
        SubscriptionManager subscriptionManager = (SubscriptionManager) this.mContext.getSystemService(SubscriptionManager.class);
        if (subscriptionManager == null) {
            Log.e("EpdgSelector", "SubscriptionManager is NULL");
            return (String[]) plmnsFromCarrierConfig.toArray(new String[0]);
        }
        SubscriptionInfo activeSubscriptionInfoForSimSlotIndex = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(this.mSlotId);
        if (activeSubscriptionInfoForSimSlotIndex == null) {
            Log.e("EpdgSelector", "SubscriptionInfo is NULL");
            return (String[]) plmnsFromCarrierConfig.toArray(new String[0]);
        }
        String str = activeSubscriptionInfoForSimSlotIndex.getMccString() + activeSubscriptionInfoForSimSlotIndex.getMncString();
        int[] configIntArray = IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.epdg_plmn_priority_int_array");
        List ehplmns = getEhplmns();
        String registeredPlmn = getRegisteredPlmn();
        ArrayList arrayList = new ArrayList();
        for (int i : configIntArray) {
            if (i != 0) {
                if (i == 1) {
                    arrayList.add(str);
                } else if (i == 2) {
                    arrayList.addAll(getEhplmns());
                } else if (i != 3) {
                    Log.e("EpdgSelector", "Unknown PLMN type: " + i);
                } else if (!ehplmns.isEmpty()) {
                    arrayList.add((String) ehplmns.getFirst());
                }
            } else if (isInEpdgSelectionInfo(registeredPlmn)) {
                arrayList.add(registeredPlmn);
            }
        }
        List list = arrayList.stream().distinct().filter(new Predicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda5
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return EpdgSelector.isValidPlmn((String) obj);
            }
        }).map(new Function() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda6
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return new StringBuilder((String) obj).insert(3, "-").toString();
            }
        }).toList();
        Log.d("EpdgSelector", "Final plmn list:" + list);
        return (String[]) list.toArray(new String[0]);
    }

    private List getPlmnsFromCarrierConfig() {
        return Arrays.asList(IwlanCarrierConfig.getConfigStringArray(this.mContext, this.mSlotId, "iwlan.mcc_mncs_string_array"));
    }

    private boolean isInEpdgSelectionInfo(String str) {
        if (isValidPlmn(str)) {
            return getPlmnsFromCarrierConfig().contains(new StringBuilder(str).insert(3, "-").toString());
        }
        return false;
    }

    private List removeLoopbackAddress(List list) {
        return (List) list.stream().filter(new Predicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda4
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return EpdgSelector.m98$r8$lambda$EIvx8hZRepil6mAs5L2cmrYT08((InetAddress) obj);
            }
        }).collect(Collectors.toList());
    }

    /* JADX INFO: renamed from: $r8$lambda$EIvx8hZ-Repil6mAs5L2cmrYT08, reason: not valid java name */
    public static /* synthetic */ boolean m98$r8$lambda$EIvx8hZRepil6mAs5L2cmrYT08(InetAddress inetAddress) {
        return !inetAddress.isLoopbackAddress();
    }

    private List removeDuplicateIp(List list) {
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            InetAddress inetAddress = (InetAddress) it.next();
            if (!arrayList.contains(inetAddress)) {
                arrayList.add(inetAddress);
            }
        }
        return arrayList;
    }

    private List prioritizeIp(List list, int i) {
        if (i == 0) {
            return list.stream().sorted(this.inetAddressComparator).toList();
        }
        if (i == 1) {
            return list.stream().sorted(this.inetAddressComparator.reversed()).toList();
        }
        if (i != 2) {
            Log.w("EpdgSelector", "Invalid EpdgAddressOrder : " + i);
        }
        return list;
    }

    private String[] splitMccMnc(String str) {
        String[] strArrSplit = str.split("-");
        strArrSplit[1] = String.format("%03d", Integer.valueOf(Integer.parseInt(strArrSplit[1])));
        return strArrSplit;
    }

    private String getRegisteredPlmn() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        if (telephonyManager == null) {
            Log.e("EpdgSelector", "TelephonyManager is NULL");
            return null;
        }
        String networkOperator = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId)).getNetworkOperator();
        if (networkOperator.isEmpty()) {
            return null;
        }
        return networkOperator;
    }

    private List getEhplmns() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        Objects.requireNonNull(telephonyManager);
        TelephonyManager telephonyManagerCreateForSubscriptionId = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId));
        if (telephonyManagerCreateForSubscriptionId == null) {
            Log.e("EpdgSelector", "TelephonyManager is NULL");
            return new ArrayList();
        }
        return telephonyManagerCreateForSubscriptionId.getEquivalentHomePlmns();
    }

    private void resolveByStaticMethod(int i, List list, Network network) {
        Log.d("EpdgSelector", "STATIC Method");
        String[] domainNames = isInVisitingCountry() ? getDomainNames("iwlan.epdg_static_address_roaming_string") : null;
        if (domainNames == null && (domainNames = getDomainNames("iwlan.epdg_static_address_string")) == null) {
            Log.d("EpdgSelector", "Static address string is null");
            return;
        }
        Log.d("EpdgSelector", "Static Domain Names: " + Arrays.toString(domainNames));
        Map ip = getIP(Arrays.asList(domainNames), i, network, 6L);
        printParallelDnsResult(ip);
        Collection collectionValues = ip.values();
        Objects.requireNonNull(list);
        collectionValues.forEach(new EpdgSelector$$ExternalSyntheticLambda8(list));
    }

    private String[] getDomainNames(String str) {
        String configString = IwlanCarrierConfig.getConfigString(this.mContext, this.mSlotId, str);
        if (configString == null || configString.isEmpty()) {
            Log.d("EpdgSelector", str + " string is null");
            return null;
        }
        return configString.split(",");
    }

    private boolean isInVisitingCountry() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        Objects.requireNonNull(telephonyManager);
        TelephonyManager telephonyManagerCreateForSubscriptionId = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId));
        if (telephonyManagerCreateForSubscriptionId != null) {
            String simCountryIso = telephonyManagerCreateForSubscriptionId.getSimCountryIso();
            String lastKnownCountryCode = IwlanHelper.getLastKnownCountryCode(this.mContext);
            if (!TextUtils.isEmpty(simCountryIso) && !TextUtils.isEmpty(lastKnownCountryCode)) {
                Log.d("EpdgSelector", "simCountry = " + simCountryIso + ", currentCountry = " + lastKnownCountryCode);
                return !simCountryIso.equalsIgnoreCase(lastKnownCountryCode);
            }
        }
        return true;
    }

    private Map resolveByPlmnBasedFqdn(int i, List list, boolean z, Network network) {
        Log.d("EpdgSelector", "PLMN Method");
        String[] plmnList = getPlmnList();
        ArrayList arrayList = new ArrayList();
        for (String str : plmnList) {
            String[] strArrSplitMccMnc = splitMccMnc(str);
            if (z) {
                arrayList.add("sos.epdg.epc.mnc" + strArrSplitMccMnc[1] + ".mcc" + strArrSplitMccMnc[0] + ".pub.3gppnetwork.org");
            }
            arrayList.add("epdg.epc.mnc" + strArrSplitMccMnc[1] + ".mcc" + strArrSplitMccMnc[0] + ".pub.3gppnetwork.org");
        }
        Map ip = getIP(arrayList, i, network, 20L);
        printParallelDnsResult(ip);
        Collection collectionValues = ip.values();
        Objects.requireNonNull(list);
        collectionValues.forEach(new EpdgSelector$$ExternalSyntheticLambda8(list));
        return ip;
    }

    private void resolveByTaiBasedFqdn(int i, List list, boolean z, Network network) {
        Log.d("EpdgSelector", "CELLULAR_LOC Method");
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager == null) {
            Log.e("EpdgSelector", "TelephonyManager is NULL");
            return;
        }
        List<CellInfo> allCellInfo = telephonyManager.getAllCellInfo();
        if (allCellInfo == null) {
            Log.e("EpdgSelector", "cellInfoList is NULL");
            return;
        }
        for (CellInfo cellInfo : allCellInfo) {
            if (cellInfo.isRegistered()) {
                if (cellInfo instanceof CellInfoGsm) {
                    handleGsmCellInfo((CellInfoGsm) cellInfo, i, list, z, network);
                } else if (cellInfo instanceof CellInfoWcdma) {
                    handleWcdmaCellInfo((CellInfoWcdma) cellInfo, i, list, z, network);
                } else if (cellInfo instanceof CellInfoLte) {
                    handleLteCellInfo((CellInfoLte) cellInfo, i, list, z, network);
                } else if (cellInfo instanceof CellInfoNr) {
                    handleNrCellInfo((CellInfoNr) cellInfo, i, list, z, network);
                } else {
                    Log.d("EpdgSelector", "This cell doesn't contain LAC/TAC info");
                }
            }
        }
    }

    private void handleGsmCellInfo(CellInfoGsm cellInfoGsm, int i, List list, boolean z, Network network) {
        lacDomainNameResolution(i, list, String.format("%04x", Integer.valueOf(cellInfoGsm.getCellIdentity().getLac())), z, network);
    }

    private void handleWcdmaCellInfo(CellInfoWcdma cellInfoWcdma, int i, List list, boolean z, Network network) {
        lacDomainNameResolution(i, list, String.format("%04x", Integer.valueOf(cellInfoWcdma.getCellIdentity().getLac())), z, network);
    }

    private void handleLteCellInfo(CellInfoLte cellInfoLte, int i, List list, boolean z, Network network) {
        String[] plmnList = getPlmnList();
        String str = String.format("%04x", Integer.valueOf(cellInfoLte.getCellIdentity().getTac()));
        List listOf = List.of(str.substring(0, 2), str.substring(2));
        for (String str2 : plmnList) {
            String[] strArrSplitMccMnc = splitMccMnc(str2);
            StringBuilder sb = new StringBuilder("tac-lb");
            sb.append((String) listOf.get(1));
            sb.append(".tac-hb");
            sb.append((String) listOf.getFirst());
            sb.append(z ? ".tac.sos.epdg.epc.mnc" : ".tac.epdg.epc.mnc");
            sb.append(strArrSplitMccMnc[1]);
            sb.append(".mcc");
            sb.append(strArrSplitMccMnc[0]);
            sb.append(".pub.3gppnetwork.org");
            getIP(sb.toString(), i, list, network);
        }
    }

    private void handleNrCellInfo(CellInfoNr cellInfoNr, int i, List list, boolean z, Network network) {
        String str = String.format("%06x", Integer.valueOf(((CellIdentityNr) cellInfoNr.getCellIdentity()).getTac()));
        List listOf = List.of(str.substring(0, 2), str.substring(2, 4), str.substring(4));
        for (String str2 : getPlmnList()) {
            String[] strArrSplitMccMnc = splitMccMnc(str2);
            StringBuilder sb = new StringBuilder("tac-lb");
            sb.append((String) listOf.get(2));
            sb.append(".tac-mb");
            sb.append((String) listOf.get(1));
            sb.append(".tac-hb");
            sb.append((String) listOf.getFirst());
            sb.append(z ? ".5gstac.sos.epdg.epc.mnc" : ".5gstac.epdg.epc.mnc");
            sb.append(strArrSplitMccMnc[1]);
            sb.append(".mcc");
            sb.append(strArrSplitMccMnc[0]);
            sb.append(".pub.3gppnetwork.org");
            getIP(sb.toString(), i, list, network);
        }
    }

    private TelephonyManager getTelephonyManager() {
        TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        Objects.requireNonNull(telephonyManager);
        TelephonyManager telephonyManagerCreateForSubscriptionId = telephonyManager.createForSubscriptionId(IwlanHelper.getSubId(this.mContext, this.mSlotId));
        if (telephonyManagerCreateForSubscriptionId != null) {
            return telephonyManagerCreateForSubscriptionId;
        }
        Log.e("EpdgSelector", "TelephonyManager is NULL");
        return null;
    }

    private void lacDomainNameResolution(int i, List list, String str, boolean z, Network network) {
        for (String str2 : getPlmnList()) {
            String[] strArrSplitMccMnc = splitMccMnc(str2);
            StringBuilder sb = new StringBuilder("lac");
            sb.append(str);
            sb.append(z ? ".sos.epdg.epc.mnc" : ".epdg.epc.mnc");
            sb.append(strArrSplitMccMnc[1]);
            sb.append(".mcc");
            sb.append(strArrSplitMccMnc[0]);
            sb.append(".pub.3gppnetwork.org");
            getIP(sb.toString(), i, list, network);
        }
    }

    private void resolveByPcoMethod(int i, List list) {
        Log.d("EpdgSelector", "PCO Method");
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_pco_id_ipv6_int");
        int configInt2 = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_pco_id_ipv4_int");
        if (i == 0) {
            if (this.mV4PcoId != configInt2) {
                clearPcoData();
                return;
            } else {
                getInetAddressWithPcoData(this.mV4PcoData, list);
                return;
            }
        }
        if (i == 1) {
            if (this.mV6PcoId != configInt) {
                clearPcoData();
                return;
            } else {
                getInetAddressWithPcoData(this.mV6PcoData, list);
                return;
            }
        }
        if (i == 2) {
            if (this.mV4PcoId != configInt2 || this.mV6PcoId != configInt) {
                clearPcoData();
                return;
            } else {
                getInetAddressWithPcoData(this.mV4PcoData, list);
                getInetAddressWithPcoData(this.mV6PcoData, list);
                return;
            }
        }
        Log.d("EpdgSelector", "Invalid ProtoFilter : " + i);
    }

    private void getInetAddressWithPcoData(List list, List list2) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            byte[] bArr = (byte[]) it.next();
            int length = bArr.length > 3 ? bArr.length - 3 : 0;
            if (length == 4 || length == 16) {
                byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, 3, bArr.length);
                try {
                    list2.add(InetAddress.getByAddress(bArrCopyOfRange));
                } catch (UnknownHostException e) {
                    Log.e("EpdgSelector", "Exception when querying IP address(" + Arrays.toString(bArrCopyOfRange) + "): " + e);
                }
            } else {
                Log.e("EpdgSelector", "Invalid PCO data:" + Arrays.toString(bArr));
            }
        }
    }

    private String composeFqdnWithMccMnc(String str, String str2, boolean z) {
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "sos." : "");
        sb.append("epdg.epc.mnc");
        sb.append(str2);
        sb.append(".mcc");
        sb.append(str);
        sb.append(".pub.3gppnetwork.org");
        return sb.toString();
    }

    private boolean isRegisteredWith3GPP(TelephonyManager telephonyManager) {
        List<CellInfo> allCellInfo = telephonyManager.getAllCellInfo();
        if (allCellInfo == null) {
            Log.e("EpdgSelector", "cellInfoList is NULL");
            return false;
        }
        for (CellInfo cellInfo : allCellInfo) {
            if (cellInfo.isRegistered() && ((cellInfo instanceof CellInfoGsm) || (cellInfo instanceof CellInfoTdscdma) || (cellInfo instanceof CellInfoWcdma) || (cellInfo instanceof CellInfoLte) || (cellInfo instanceof CellInfoNr))) {
                return true;
            }
        }
        return false;
    }

    private void processNaptrResponse(int i, List list, boolean z, Network network, boolean z2, List list2, Set set, String str) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator it = list2.iterator();
        while (it.hasNext()) {
            NaptrDnsResolver.NaptrTarget naptrTarget = (NaptrDnsResolver.NaptrTarget) it.next();
            Log.d("EpdgSelector", "NaptrTarget - name: " + naptrTarget.mName);
            Log.d("EpdgSelector", "NaptrTarget - type: " + naptrTarget.mType);
            if (naptrTarget.mType == 0) {
                linkedHashSet.add(naptrTarget.mName);
            }
        }
        if (z2 && linkedHashSet.contains(str)) {
            getIP(str, i, list, network);
            linkedHashSet.remove(str);
        }
        Iterator it2 = set.iterator();
        while (it2.hasNext()) {
            String[] strArrSplitMccMnc = splitMccMnc((String) it2.next());
            String strComposeFqdnWithMccMnc = composeFqdnWithMccMnc(strArrSplitMccMnc[0], strArrSplitMccMnc[1], z);
            if (linkedHashSet.contains(strComposeFqdnWithMccMnc)) {
                getIP(strComposeFqdnWithMccMnc, i, list, network);
                linkedHashSet.remove(strComposeFqdnWithMccMnc);
            }
        }
        Iterator it3 = linkedHashSet.iterator();
        while (it3.hasNext()) {
            getIP((String) it3.next(), i, list, network);
        }
    }

    private void resolveMethodVisitedCountry(int i, List list, boolean z, Network network) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager == null) {
            return;
        }
        boolean zIsRegisteredWith3GPP = isRegisteredWith3GPP(telephonyManager);
        LinkedHashSet linkedHashSet = new LinkedHashSet(Arrays.asList(IwlanCarrierConfig.getConfigStringArray(this.mContext, this.mSlotId, "iwlan.mcc_mncs_string_array")));
        String strSubstring = telephonyManager.getNetworkOperator().substring(0, 3);
        String strSubstring2 = telephonyManager.getNetworkOperator().substring(3);
        String str = strSubstring + "-" + strSubstring2;
        String strComposeFqdnWithMccMnc = composeFqdnWithMccMnc(strSubstring, strSubstring2, z);
        if (zIsRegisteredWith3GPP && linkedHashSet.contains(str)) {
            getIP(strComposeFqdnWithMccMnc, i, list, network);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(z ? "sos." : "");
        sb.append("epdg.epc.mcc");
        sb.append(strSubstring);
        sb.append(".visited-country.pub.3gppnetwork.org");
        String string = sb.toString();
        Log.d("EpdgSelector", "Visited Country FQDN with ".concat(string));
        final CompletableFuture completableFuture = new CompletableFuture();
        NaptrDnsResolver.query(network, string, new IwlanEventListener$$ExternalSyntheticLambda2(), null, new DnsResolver.Callback(this) { // from class: com.google.android.iwlan.epdg.EpdgSelector.4
            @Override // android.net.DnsResolver.Callback
            public void onAnswer(List list2, int i2) {
                if (i2 == 0 && !list2.isEmpty()) {
                    completableFuture.complete(list2);
                } else {
                    completableFuture.completeExceptionally(new UnknownHostException());
                }
            }

            @Override // android.net.DnsResolver.Callback
            public void onError(DnsResolver.DnsException dnsException) {
                completableFuture.completeExceptionally(dnsException);
            }
        });
        try {
            List list2 = (List) completableFuture.get(6L, TimeUnit.SECONDS);
            if (list2 == null || list2.isEmpty()) {
                return;
            }
            processNaptrResponse(i, list, z, network, zIsRegisteredWith3GPP, list2, linkedHashSet, strComposeFqdnWithMccMnc);
        } catch (InterruptedException e) {
            Thread threadCurrentThread = Thread.currentThread();
            if (Thread.interrupted()) {
                threadCurrentThread.interrupt();
            }
            Log.e("EpdgSelector", "InterruptedException: ", e);
        } catch (ExecutionException e2) {
            Log.e("EpdgSelector", "Cause of ExecutionException: ", e2.getCause());
        } catch (TimeoutException e3) {
            Log.e("EpdgSelector", "TimeoutException: ", e3);
        }
    }

    protected void trySubmitEpdgSelectionExecutor(Runnable runnable, boolean z, boolean z2) {
        if (z2) {
            if (z) {
                Future future = this.mSosDnsPrefetchFuture;
                if (future == null || future.isDone()) {
                    this.mSosDnsPrefetchFuture = this.mSosEpdgSelectionExecutor.submit(runnable);
                    return;
                }
                return;
            }
            this.mSosEpdgSelectionExecutor.execute(runnable);
            return;
        }
        if (z) {
            Future future2 = this.mDnsPrefetchFuture;
            if (future2 == null || future2.isDone()) {
                this.mDnsPrefetchFuture = this.mEpdgSelectionExecutor.submit(runnable);
                return;
            }
            return;
        }
        this.mEpdgSelectionExecutor.execute(runnable);
    }

    public IwlanError getValidatedServerList(final int i, final int i2, final int i3, final boolean z, final boolean z2, final Network network, final EpdgSelectorCallback epdgSelectorCallback) {
        trySubmitEpdgSelectionExecutor(new Runnable() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$getValidatedServerList$6(i, z2, z, i2, network, epdgSelectorCallback, i3);
            }
        }, epdgSelectorCallback == null, z2);
        return new IwlanError(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$getValidatedServerList$6(int i, boolean z, boolean z2, int i2, Network network, EpdgSelectorCallback epdgSelectorCallback, int i3) {
        List arrayList = new ArrayList();
        Log.d("EpdgSelector", "Processing request with transactionId: " + i + ", for slotID: " + this.mSlotId + ", isEmergency: " + z);
        int[] configIntArray = IwlanCarrierConfig.getConfigIntArray(this.mContext, this.mSlotId, "iwlan.epdg_address_priority_int_array");
        boolean zAnyMatch = Arrays.stream(configIntArray).anyMatch(new IntPredicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda2
            @Override // java.util.function.IntPredicate
            public final boolean test(int i4) {
                return EpdgSelector.$r8$lambda$dfBp30keD8KyUQFQ9NdFd3b8ZuU(i4);
            }
        });
        if (z2 && isInVisitingCountry() && zAnyMatch) {
            resolveMethodVisitedCountry(i2, arrayList, z, network);
        }
        Map mapResolveByPlmnBasedFqdn = null;
        for (int i4 : configIntArray) {
            if (i4 == 0) {
                resolveByStaticMethod(i2, arrayList, network);
            } else if (i4 == 1) {
                mapResolveByPlmnBasedFqdn = resolveByPlmnBasedFqdn(i2, arrayList, z, network);
            } else if (i4 == 2) {
                resolveByPcoMethod(i2, arrayList);
            } else if (i4 == 3) {
                resolveByTaiBasedFqdn(i2, arrayList, z, network);
            } else {
                Log.d("EpdgSelector", "Incorrect address resolution method " + i4);
            }
        }
        if (epdgSelectorCallback != null) {
            if (this.mErrorPolicyManager.getMostRecentDataFailCause() == 15500) {
                Objects.requireNonNull(mapResolveByPlmnBasedFqdn);
                mapResolveByPlmnBasedFqdn.values().removeIf(new Predicate() { // from class: com.google.android.iwlan.epdg.EpdgSelector$$ExternalSyntheticLambda3
                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        return ((List) obj).isEmpty();
                    }
                });
                int size = mapResolveByPlmnBasedFqdn.size();
                int currentFqdnIndex = this.mErrorPolicyManager.getCurrentFqdnIndex(size);
                if (currentFqdnIndex >= 0 && currentFqdnIndex < size) {
                    arrayList = (List) mapResolveByPlmnBasedFqdn.get((String) mapResolveByPlmnBasedFqdn.keySet().toArray()[currentFqdnIndex]);
                } else {
                    Log.w("EpdgSelector", "CONGESTION error handling- invalid index: " + currentFqdnIndex + " number of PLMN FQDNs: " + size);
                }
            }
            if (!arrayList.isEmpty()) {
                arrayList = removeLoopbackAddress(arrayList);
            }
            if (!arrayList.isEmpty()) {
                epdgSelectorCallback.onServerListChanged(i, prioritizeIp(filterExcludedAddresses(removeDuplicateIp(arrayList)), i3));
            } else {
                epdgSelectorCallback.onError(i, new IwlanError(4));
            }
        }
    }

    public static /* synthetic */ boolean $r8$lambda$dfBp30keD8KyUQFQ9NdFd3b8ZuU(int i) {
        return i == 4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isValidPlmn(String str) {
        return str != null && PLMN_PATTERN.matcher(str).matches();
    }

    void processCarrierSignalPcoValue(Intent intent) {
        int intExtra = intent.getIntExtra("android.telephony.extra.APN_TYPE", 0);
        int intExtra2 = intent.getIntExtra("android.telephony.extra.PCO_ID", 0);
        byte[] byteArrayExtra = intent.getByteArrayExtra("android.telephony.extra.PCO_VALUE");
        if ((intExtra & 64) == 0) {
            Log.d("EpdgSelector", "Unwanted ApnType for PCO: " + intExtra);
            return;
        }
        if (byteArrayExtra == null) {
            Log.e("EpdgSelector", "PCO data unavailable");
            return;
        }
        Log.d("EpdgSelector", "Received PCO ID:" + String.format("0x%04x", Integer.valueOf(intExtra2)) + ", PcoData:" + Arrays.toString(byteArrayExtra));
        int configInt = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_pco_id_ipv6_int");
        int configInt2 = IwlanCarrierConfig.getConfigInt(this.mContext, this.mSlotId, "iwlan.epdg_pco_id_ipv4_int");
        Log.d("EpdgSelector", "PCO_ID_IPv6:" + String.format("0x%04x", Integer.valueOf(configInt)) + ", PCO_ID_IPv4:" + String.format("0x%04x", Integer.valueOf(configInt2)));
        if (intExtra2 == configInt2) {
            this.mV4PcoId = intExtra2;
            this.mV4PcoData.add(byteArrayExtra);
        } else if (intExtra2 == configInt) {
            this.mV6PcoId = intExtra2;
            this.mV6PcoData.add(byteArrayExtra);
        } else {
            Log.d("EpdgSelector", "Unwanted PcoID " + intExtra2);
        }
    }
}
