package com.google.android.iwlan;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Country;
import android.location.CountryDetector;
import android.location.CountryListener;
import android.net.ConnectivityManager;
import android.net.IpPrefix;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Looper;
import android.os.SystemClock;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsManager;
import android.telephony.ims.ImsMmTelManager;
import android.text.TextUtils;
import android.util.Log;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class IwlanHelper {
    private static final String TAG = "IwlanHelper";
    private static CountryDetector mCountryDetector;
    private static IpPrefix mNat64Prefix = new IpPrefix("64:ff9b::/96");

    public static String getNai(Context context, int i, byte[] bArr) {
        if (bArr != null) {
            return new String(bArr, StandardCharsets.UTF_8);
        }
        StringBuilder sb = new StringBuilder("0");
        TelephonyManager telephonyManagerCreateForSubscriptionId = ((TelephonyManager) context.getSystemService(TelephonyManager.class)).createForSubscriptionId(getSubId(context, i));
        try {
            SubscriptionInfo subInfo = getSubInfo(context, i);
            String mncString = subInfo.getMncString();
            if (mncString.length() == 2) {
                mncString = "0".concat(mncString);
            }
            sb.append(telephonyManagerCreateForSubscriptionId.getSubscriberId());
            sb.append("@nai.epc.mnc");
            sb.append(mncString);
            sb.append(".mcc");
            sb.append(subInfo.getMccString());
            sb.append(".3gppnetwork.org");
            return sb.toString();
        } catch (IllegalStateException unused) {
            return null;
        }
    }

    public static int getSubId(Context context, int i) {
        try {
            return getSubInfo(context, i).getSubscriptionId();
        } catch (IllegalStateException unused) {
            return -1;
        }
    }

    public static int getCarrierId(Context context, int i) {
        return ((TelephonyManager) context.getSystemService(TelephonyManager.class)).createForSubscriptionId(getSubId(context, i)).getSimCarrierId();
    }

    private static SubscriptionInfo getSubInfo(Context context, int i) {
        SubscriptionInfo activeSubscriptionInfoForSimSlotIndex = ((SubscriptionManager) context.getSystemService(SubscriptionManager.class)).getActiveSubscriptionInfoForSimSlotIndex(i);
        if (activeSubscriptionInfoForSimSlotIndex != null) {
            return activeSubscriptionInfoForSimSlotIndex;
        }
        throw new IllegalStateException("Subscription info is null.");
    }

    public static List getAllAddressesForNetwork(Context context, Network network) {
        LinkProperties linkProperties;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(ConnectivityManager.class);
        ArrayList arrayList = new ArrayList();
        if (network != null && (linkProperties = connectivityManager.getLinkProperties(network)) != null) {
            Iterator it = linkProperties.getAllLinkAddresses().iterator();
            while (it.hasNext()) {
                InetAddress address = ((LinkAddress) it.next()).getAddress();
                if (!address.isLoopbackAddress() && !address.isLinkLocalAddress()) {
                    arrayList.add(address);
                }
            }
            if (linkProperties.getNat64Prefix() != null) {
                mNat64Prefix = linkProperties.getNat64Prefix();
            }
        }
        return arrayList;
    }

    public static boolean isIpv4EmbeddedIpv6Address(InetAddress inetAddress) {
        return (inetAddress instanceof Inet6Address) && mNat64Prefix.contains(inetAddress);
    }

    public static boolean hasIpv6Address(List list) {
        if (list == null) {
            return false;
        }
        Iterator it = list.iterator();
        while (it.hasNext()) {
            if (((InetAddress) it.next()) instanceof Inet6Address) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasIpv4Address(List list) {
        if (list == null) {
            return false;
        }
        Iterator it = list.iterator();
        while (it.hasNext()) {
            if (((InetAddress) it.next()) instanceof Inet4Address) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDefaultDataSlot(Context context, int i) {
        int slotIndex = SubscriptionManager.getSlotIndex(SubscriptionManager.getDefaultDataSubscriptionId());
        return slotIndex != -1 && slotIndex == i;
    }

    static boolean isWfcEnabled(Context context, int i) {
        ImsManager imsManager;
        int subId = getSubId(context, i);
        if (subId == -1 || (imsManager = (ImsManager) context.getSystemService(ImsManager.class)) != null) {
            return false;
        }
        try {
            return imsManager.getImsMmTelManager(subId).isVoWiFiSettingEnabled();
        } catch (Exception unused) {
            Log.e(TAG, "Fail to query Wi-Fi calling setting");
            return false;
        }
    }

    public static boolean isCrossSimCallingEnabled(Context context, int i) {
        ImsManager imsManager;
        ImsMmTelManager imsMmTelManager;
        int subId = getSubId(context, i);
        if (subId != -1 && (imsManager = (ImsManager) context.getSystemService(ImsManager.class)) != null && (imsMmTelManager = imsManager.getImsMmTelManager(subId)) != null) {
            try {
                return imsMmTelManager.isCrossSimCallingEnabled();
            } catch (Exception unused) {
            }
        }
        return false;
    }

    public static void startCountryDetector(Context context) {
        CountryDetector countryDetector = (CountryDetector) context.getSystemService(CountryDetector.class);
        mCountryDetector = countryDetector;
        if (countryDetector != null) {
            updateCountryCodeFromCountryDetector(countryDetector.detectCountry());
            mCountryDetector.addCountryListener(new CountryListener() { // from class: com.google.android.iwlan.IwlanHelper$$ExternalSyntheticLambda0
                public final void onCountryDetected(Country country) {
                    IwlanHelper.updateCountryCodeFromCountryDetector(country);
                }
            }, (Looper) null);
        }
    }

    public static String getLastKnownCountryCode(Context context) {
        return context.getSharedPreferences("last_known_country_code", 0).getString("last_known_country_code", "");
    }

    public static void updateCountryCodeWhenNetworkConnected() {
        CountryDetector countryDetector = mCountryDetector;
        if (countryDetector != null) {
            updateCountryCodeFromCountryDetector(countryDetector.detectCountry());
        }
    }

    private static void updateLastKnownCountryCode(String str) {
        SharedPreferences.Editor editorEdit = IwlanDataService.getContext().getSharedPreferences("last_known_country_code", 0).edit();
        editorEdit.putString("last_known_country_code", str);
        editorEdit.commit();
        Log.d(TAG, "Update the last known country code in sharedPrefs " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateCountryCodeFromCountryDetector(Country country) {
        if (country == null) {
            return;
        }
        if (country.getSource() == 0 || country.getSource() == 1) {
            Context context = IwlanDataService.getContext();
            String countryIso = country.getCountryIso();
            String lastKnownCountryCode = getLastKnownCountryCode(context);
            if (TextUtils.isEmpty(countryIso)) {
                return;
            }
            if (TextUtils.isEmpty(lastKnownCountryCode) || !lastKnownCountryCode.equalsIgnoreCase(countryIso)) {
                updateLastKnownCountryCode(countryIso);
            }
        }
    }

    public static long elapsedRealtime() {
        return SystemClock.elapsedRealtime();
    }
}
