package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
abstract class QnsUtils {
    static int getOtherTransportType(int i) {
        if (i == 2) {
            return 1;
        }
        return i == 1 ? 2 : -1;
    }

    static int getTransportTypeFromAccessNetwork(int i) {
        if (i == 5) {
            return 2;
        }
        return i != 0 ? 1 : -1;
    }

    static List getApnTypes(int i) {
        ArrayList arrayList = new ArrayList();
        if ((i & 17) == 17) {
            arrayList.add(17);
            i &= -18;
        }
        while (i != 0) {
            int iHighestOneBit = Integer.highestOneBit(i);
            arrayList.add(Integer.valueOf(iHighestOneBit));
            i &= ~iHighestOneBit;
        }
        return arrayList;
    }

    static String getStringAccessNetworkTypes(List list) {
        if (list == null || list.size() == 0) {
            return "[empty]";
        }
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(QnsConstants.accessNetworkTypeToString(((Integer) it.next()).intValue()));
        }
        return TextUtils.join("|", arrayList);
    }

    static int getSubId(Context context, int i) {
        try {
            return getSubscriptionInfo(context, i).getSubscriptionId();
        } catch (IllegalStateException unused) {
            return -1;
        }
    }

    static boolean isValidSlotIndex(Context context, int i) {
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(TelephonyManager.class);
        return i >= 0 && telephonyManager != null && i < telephonyManager.getActiveModemCount();
    }

    static boolean isDefaultDataSubs(int i) {
        int slotIndex = SubscriptionManager.getSlotIndex(SubscriptionManager.getDefaultDataSubscriptionId());
        return slotIndex != -1 && slotIndex == i;
    }

    static long getSystemElapsedRealTime() {
        return SystemClock.elapsedRealtime();
    }

    private static SubscriptionInfo getSubscriptionInfo(Context context, int i) {
        SubscriptionInfo activeSubscriptionInfoForSimSlotIndex = ((SubscriptionManager) context.getSystemService(SubscriptionManager.class)).getActiveSubscriptionInfoForSimSlotIndex(i);
        if (activeSubscriptionInfoForSimSlotIndex != null) {
            return activeSubscriptionInfoForSimSlotIndex;
        }
        Recreator$$ExternalSyntheticBUOutline1.m("Subscription info is null.");
        return null;
    }

    public static boolean isCrossSimCallingEnabled(QnsImsManager qnsImsManager) {
        try {
            return qnsImsManager.isCrossSimCallingEnabled();
        } catch (Exception unused) {
            return false;
        }
    }

    public static boolean isWfcEnabled(QnsImsManager qnsImsManager, QnsProvisioningListener qnsProvisioningListener, boolean z) {
        boolean zIsWfcEnabledByUser;
        try {
            boolean zIsWfcEnabledByPlatform = qnsImsManager.isWfcEnabledByPlatform();
            boolean zIsWfcProvisionedOnDevice = qnsImsManager.isWfcProvisionedOnDevice();
            if (z) {
                zIsWfcEnabledByUser = qnsImsManager.isWfcRoamingEnabledByUser();
                try {
                    zIsWfcEnabledByUser = zIsWfcEnabledByUser && qnsProvisioningListener.getLastProvisioningWfcRoamingEnabledInfo();
                } catch (Exception e) {
                    log("got exception e:" + e);
                }
            } else {
                zIsWfcEnabledByUser = qnsImsManager.isWfcEnabledByUser();
            }
            log("isWfcEnabled slot:" + qnsImsManager.getSlotIndex() + " byUser:" + zIsWfcEnabledByUser + " byPlatform:" + zIsWfcEnabledByPlatform + " ProvisionedOnDevice:" + zIsWfcProvisionedOnDevice + " roam:" + z);
            return zIsWfcEnabledByUser && zIsWfcEnabledByPlatform && zIsWfcProvisionedOnDevice;
        } catch (Exception e2) {
            loge("isWfcEnabled exception:" + e2);
            return false;
        }
    }

    public static boolean isWfcEnabledByPlatform(QnsImsManager qnsImsManager) {
        try {
            boolean zIsWfcEnabledByPlatform = qnsImsManager.isWfcEnabledByPlatform();
            log("isWfcEnabledByPlatform:" + zIsWfcEnabledByPlatform + " slot:" + qnsImsManager.getSlotIndex());
            return zIsWfcEnabledByPlatform;
        } catch (Exception e) {
            loge("isWfcEnabledByPlatform exception:" + e);
            return false;
        }
    }

    public static int getWfcMode(QnsImsManager qnsImsManager, boolean z) {
        try {
            int wfcMode = qnsImsManager.getWfcMode(z);
            log("getWfcMode slot:" + qnsImsManager.getSlotIndex() + " wfcMode:" + wfcMode + " roaming:" + z);
            return wfcMode;
        } catch (Exception unused) {
            return z ? 2 : 1;
        }
    }

    static int getCellularAccessNetworkType(int i, int i2) {
        if (i == 0) {
            return QnsConstants.networkTypeToAccessNetworkType(i2);
        }
        return 0;
    }

    static Set getNetworkCapabilitiesFromString(String str) {
        if (!str.matches("(\\s*[a-zA-Z]+\\s*)(\\|\\s*[a-zA-Z]+\\s*)*")) {
            return Collections.singleton(-1);
        }
        return (Set) Arrays.stream(str.split("\\s*\\|\\s*")).map(new QnsCarrierConfigManager$HandoverRule$$ExternalSyntheticLambda1()).map(new Function() { // from class: com.android.telephony.qns.QnsUtils$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Integer.valueOf(QnsUtils.getNetworkCapabilityFromString((String) obj));
            }
        }).collect(Collectors.toSet());
    }

    static String networkCapabilitiesToString(Collection collection) {
        if (collection == null || collection.isEmpty()) {
            return "";
        }
        return "[" + ((String) collection.stream().map(new Function() { // from class: com.android.telephony.qns.QnsUtils$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return QnsUtils.networkCapabilityToString(((Integer) obj).intValue());
            }
        }).collect(Collectors.joining("|"))) + "]";
    }

    static String networkCapabilityToString(int i) {
        switch (i) {
            case 0:
                return "MMS";
            case 1:
                return "SUPL";
            case 2:
                return "DUN";
            case 3:
                return "FOTA";
            case 4:
                return "IMS";
            case 5:
                return "CBS";
            case 6:
                return "WIFI_P2P";
            case 7:
                return "IA";
            case 8:
                return "RCS";
            case 9:
                return "XCAP";
            case 10:
                return "EIMS";
            case 11:
                return "NOT_METERED";
            case 12:
                return "INTERNET";
            case 13:
                return "NOT_RESTRICTED";
            case 14:
                return "TRUSTED";
            case 15:
                return "NOT_VPN";
            case 16:
                return "VALIDATED";
            case 17:
                return "CAPTIVE_PORTAL";
            case 18:
                return "NOT_ROAMING";
            case 19:
                return "FOREGROUND";
            case 20:
                return "NOT_CONGESTED";
            case 21:
                return "NOT_SUSPENDED";
            case 22:
                return "OEM_PAID";
            case 23:
                return "MCX";
            case 24:
                return "PARTIAL_CONNECTIVITY";
            case 25:
                return "TEMPORARILY_NOT_METERED";
            case 26:
                return "OEM_PRIVATE";
            case 27:
                return "VEHICLE_INTERNAL";
            case 28:
                return "NOT_VCN_MANAGED";
            case 29:
                return "ENTERPRISE";
            case 30:
                return "VSIM";
            case 31:
                return "BIP";
            case 32:
                return "HEAD_UNIT";
            case 33:
                return "MMTEL";
            case 34:
                return "PRIORITIZE_LATENCY";
            case 35:
                return "PRIORITIZE_BANDWIDTH";
            default:
                return "Unknown(" + i + ")";
        }
    }

    static int getNetworkCapabilityFromString(String str) {
        String upperCase = str.toUpperCase(Locale.ROOT);
        upperCase.hashCode();
        switch (upperCase) {
            case "PRIORITIZE_BANDWIDTH":
                return 35;
            case "ENTERPRISE":
                return 29;
            case "BIP":
                return 31;
            case "CBS":
                return 5;
            case "DUN":
                return 2;
            case "IMS":
                return 4;
            case "MCX":
                return 23;
            case "MMS":
                return 0;
            case "EIMS":
                return 10;
            case "FOTA":
                return 3;
            case "SUPL":
                return 1;
            case "VSIM":
                return 30;
            case "XCAP":
                return 9;
            case "PRIORITIZE_LATENCY":
                return 34;
            case "INTERNET":
                return 12;
            default:
                return -1;
        }
    }

    static int getNetCapabilityFromApnType(int i) {
        if (i == 2) {
            return 0;
        }
        if (i == 64) {
            return 4;
        }
        if (i == 128) {
            return 5;
        }
        if (i == 512) {
            return 10;
        }
        if (i == 2048) {
            return 9;
        }
        QnsUtils$$ExternalSyntheticBUOutline0.m("Unsupported apnType: ", i);
        return 0;
    }

    static int getApnTypeFromNetCapability(int i) {
        if (i == 0) {
            return 2;
        }
        if (i == 4) {
            return 64;
        }
        if (i == 5) {
            return 128;
        }
        if (i == 9) {
            return 2048;
        }
        if (i == 10) {
            return 512;
        }
        QnsUtils$$ExternalSyntheticBUOutline0.m("Unsupported netCapability: ", i);
        return 0;
    }

    static String getNameOfNetCapability(int i) {
        if (i == 0) {
            return "mms";
        }
        if (i == 4) {
            return "ims";
        }
        if (i == 5) {
            return "cbs";
        }
        if (i == 9) {
            return "xcap";
        }
        if (i == 10) {
            return "eims";
        }
        QnsUtils$$ExternalSyntheticBUOutline0.m("Unsupported netCapability: ", i);
        return null;
    }

    static List getNetCapabilitiesFromApnTypeBitmask(int i) {
        ArrayList arrayList = new ArrayList();
        Iterator it = getApnTypes(i).iterator();
        while (it.hasNext()) {
            try {
                arrayList.add(Integer.valueOf(getNetCapabilityFromApnType(((Integer) it.next()).intValue())));
            } catch (IllegalArgumentException unused) {
            }
        }
        return arrayList;
    }

    static PersistableBundle readQnsDefaultConfigFromAssets(Context context, int i) {
        if (i == -1) {
            return null;
        }
        return readConfigFromAssets(context, "carrier_config_carrierid_" + i + "_");
    }

    static synchronized Object getConfig(PersistableBundle persistableBundle, PersistableBundle persistableBundle2, String str) {
        if (persistableBundle != null) {
            if (persistableBundle.get(str) != null) {
                return persistableBundle.get(str);
            }
        }
        log("key not set in pb file: " + str);
        if (persistableBundle2 != null && persistableBundle2.get(str) != null) {
            return persistableBundle2.get(str);
        }
        return getDefaultValueForKey(str);
    }

    /* JADX WARN: Code restructure failed: missing block: B:116:0x017a, code lost:
    
        if (r10.equals("qns.video_geran_rssi_int_array") != false) goto L117;
     */
    /* JADX WARN: Code restructure failed: missing block: B:130:0x01a0, code lost:
    
        if (r10.equals("imsvoice.rtp_packet_loss_rate_threshold_int") != false) goto L131;
     */
    /* JADX WARN: Code restructure failed: missing block: B:150:0x01d7, code lost:
    
        if (r10.equals("qns.idle_eutran_rsrp_int_array") != false) goto L151;
     */
    /* JADX WARN: Code restructure failed: missing block: B:155:0x01e7, code lost:
    
        if (r10.equals("qns.xcap_rat_preference_int") != false) goto L156;
     */
    /* JADX WARN: Code restructure failed: missing block: B:169:0x020e, code lost:
    
        if (r10.equals("qns.ims_wwan_hysteresis_timer_ms_int_array") != false) goto L170;
     */
    /* JADX WARN: Code restructure failed: missing block: B:190:0x024d, code lost:
    
        if (r10.equals("qns.non_ims_wlan_hysteresis_timer_ms_int_array") != false) goto L191;
     */
    /* JADX WARN: Code restructure failed: missing block: B:198:0x0264, code lost:
    
        if (r10.equals("qns.allow_video_over_iwlan_with_cellular_limited_case_bool") != false) goto L199;
     */
    /* JADX WARN: Code restructure failed: missing block: B:206:0x0279, code lost:
    
        if (r10.equals("qns.override_wifi_pref_voice_wifi_rssi_int_array") != false) goto L207;
     */
    /* JADX WARN: Code restructure failed: missing block: B:211:0x0285, code lost:
    
        if (r10.equals("qns.block_ipv6_only_wifi_bool") != false) goto L212;
     */
    /* JADX WARN: Code restructure failed: missing block: B:221:0x02a2, code lost:
    
        if (r10.equals("qns.voice_wifi_rssi_int_array") != false) goto L222;
     */
    /* JADX WARN: Code restructure failed: missing block: B:226:0x02b4, code lost:
    
        if (r10.equals("qns.voice_ngran_ssrsrp_int_array") != false) goto L227;
     */
    /* JADX WARN: Code restructure failed: missing block: B:236:0x02d4, code lost:
    
        if (r10.equals("qns.sos_transport_type_int") != false) goto L237;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x0093, code lost:
    
        if (r10.equals("qns.video_utran_rscp_int_array") != false) goto L44;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static synchronized java.lang.Object getDefaultValueForKey(java.lang.String r10) {
        /*
            Method dump skipped, instruction units count: 980
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.telephony.qns.QnsUtils.getDefaultValueForKey(java.lang.String):java.lang.Object");
    }

    private static String getAssetFileName(Context context, String str) {
        try {
            for (String str2 : context.getAssets().list("")) {
                if (str2.startsWith(str)) {
                    log("matched file: " + str2);
                    return str2;
                }
            }
            return null;
        } catch (Exception unused) {
            loge("getFileName, can't find " + str + " asset");
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r10v0, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r10v1 */
    /* JADX WARN: Type inference failed for: r10v11 */
    /* JADX WARN: Type inference failed for: r10v13, types: [java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r10v2 */
    /* JADX WARN: Type inference failed for: r10v3 */
    /* JADX WARN: Type inference failed for: r10v4, types: [java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r10v7, types: [java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v11, types: [java.io.ByteArrayInputStream, java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r6v12 */
    /* JADX WARN: Type inference failed for: r6v13 */
    /* JADX WARN: Type inference failed for: r6v14 */
    /* JADX WARN: Type inference failed for: r6v2, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r6v3, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v5 */
    /* JADX WARN: Type inference failed for: r6v6 */
    private static PersistableBundle readConfigFromAssets(Context context, String str) throws Throwable {
        StringBuilder sb;
        PersistableBundle persistableBundle = new PersistableBundle();
        ?? byteArrayInputStream = 0;
        byteArrayInputStream = 0;
        byteArrayInputStream = 0;
        byteArrayInputStream = 0;
        try {
            try {
                context = context.getAssets().open(getAssetFileName(context, str));
                try {
                    InputStreamReader inputStreamReader = new InputStreamReader(context);
                    try {
                        String str2 = (String) new BufferedReader(inputStreamReader).lines().collect(Collectors.joining());
                        byteArrayInputStream = new ByteArrayInputStream(("<" + str2.substring(str2.indexOf("carrier_config"), str2.lastIndexOf("carrier_config") + 14) + ">").getBytes());
                        persistableBundle = PersistableBundle.readFromStream(byteArrayInputStream);
                        log("bundleFromAssets created : " + persistableBundle);
                        try {
                            inputStreamReader.close();
                        } catch (Exception e) {
                            loge("inputStreamReader.close e:" + e);
                        }
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (Exception e2) {
                                e = e2;
                                sb = new StringBuilder("inputStream.close e:");
                                sb.append(e);
                                loge(sb.toString());
                            }
                        }
                    } catch (Exception e3) {
                        e = e3;
                        byteArrayInputStream = inputStreamReader;
                        loge("readConfigFromAssets, e: " + e);
                        if (byteArrayInputStream != 0) {
                            try {
                                byteArrayInputStream.close();
                            } catch (Exception e4) {
                                loge("inputStreamReader.close e:" + e4);
                            }
                        }
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (Exception e5) {
                                e = e5;
                                sb = new StringBuilder("inputStream.close e:");
                                sb.append(e);
                                loge(sb.toString());
                            }
                        }
                    } catch (Throwable th) {
                        th = th;
                        byteArrayInputStream = inputStreamReader;
                        if (byteArrayInputStream != 0) {
                            try {
                                byteArrayInputStream.close();
                            } catch (Exception e6) {
                                loge("inputStreamReader.close e:" + e6);
                            }
                        }
                        if (context != 0) {
                            try {
                                context.close();
                                throw th;
                            } catch (Exception e7) {
                                loge("inputStream.close e:" + e7);
                                throw th;
                            }
                        }
                        throw th;
                    }
                } catch (Exception e8) {
                    e = e8;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e9) {
            e = e9;
            context = 0;
        } catch (Throwable th3) {
            th = th3;
            context = 0;
        }
        return persistableBundle;
    }

    protected static void loge(String str) {
        Log.e(QnsUtils.class.getSimpleName(), str);
    }

    protected static void log(String str) {
        Log.d(QnsUtils.class.getSimpleName(), str);
    }

    public class QnsExecutor implements Executor {
        private final Handler mHandler;

        QnsExecutor(Handler handler) {
            this.mHandler = handler;
        }

        @Override // java.util.concurrent.Executor
        public void execute(Runnable runnable) {
            if (this.mHandler.post(runnable)) {
                return;
            }
            throw new RejectedExecutionException(this.mHandler + " is shutting down");
        }
    }
}
