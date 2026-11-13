package com.android.imsstack.imsservice.mmtel;

import android.location.Location;
import android.os.Bundle;
import android.telephony.ims.ImsCallProfile;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.enabler.mtc.SuppServiceUtils;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsSuppInfoUtils {
    public static String getCallExtraNameForBoolean(ICallContext iCallContext, int i) {
        return null;
    }

    public static String getCallExtraNameForInt(ICallContext iCallContext, int i) {
        return null;
    }

    public static String getCallExtraNameForString(ICallContext iCallContext, int i) {
        return null;
    }

    public static void init() {
    }

    public static void addCallExtraForApp(ICallContext iCallContext, SuppInfo suppInfo, ImsCallProfile imsCallProfile) {
        if (getConfigInterface(iCallContext.getSlotId()).getCarrierConfig().getBoolean("imsvoice.suppinfo_cdiv_cause_required_bool")) {
            setCallExtraInt(suppInfo, 2, "cdiv_cause", imsCallProfile);
        }
    }

    public static void addSuppInfoForIms(ICallContext iCallContext, ImsCallProfile imsCallProfile, SuppInfo suppInfo) {
        Bundle callExtras = imsCallProfile.getCallExtras();
        if (hasCallExtra(callExtras, "geolocation")) {
            suppInfo.addServiceBool(9, getCallExtraBoolean(callExtras, "geolocation", true));
        }
    }

    public static void addCallExtraForCallComposer(SuppInfo suppInfo, ImsCallProfile imsCallProfile) {
        SuppServiceUtils.SuppService service = suppInfo.getService(11);
        if (service != null) {
            imsCallProfile.setCallExtraInt("android.telephony.ims.extra.PRIORITY", service.intValue);
        }
        SuppServiceUtils.SuppService service2 = suppInfo.getService(12);
        if (service2 != null) {
            imsCallProfile.setCallExtra("android.telephony.ims.extra.CALL_SUBJECT", service2.strValue);
        }
        SuppServiceUtils.SuppService service3 = suppInfo.getService(15);
        if (service3 != null) {
            imsCallProfile.setCallExtra("android.telephony.ims.extra.PICTURE_URL", service3.strValue);
        }
        SuppServiceUtils.SuppService service4 = suppInfo.getService(16);
        if (service4 != null) {
            imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.IS_BUSINESS_CALL", service4.boolValue);
        }
        SuppServiceUtils.SuppService service5 = suppInfo.getService(13);
        SuppServiceUtils.SuppService service6 = suppInfo.getService(14);
        if (service5 == null || service6 == null) {
            return;
        }
        try {
            double d = Double.parseDouble(service5.strValue);
            double d2 = Double.parseDouble(service6.strValue);
            Location location = new Location("");
            location.setLatitude(d);
            location.setLongitude(d2);
            imsCallProfile.setCallExtraParcelable("android.telephony.ims.extra.LOCATION", location);
        } catch (NumberFormatException unused) {
            ImsLog.e("Location parsing error: " + service5.strValue + ", " + service6.strValue);
        }
    }

    public static void addSuppInfoForCallComposer(ImsCallProfile imsCallProfile, SuppInfo suppInfo) {
        int callExtraInt = imsCallProfile.getCallExtraInt("android.telephony.ims.extra.PRIORITY");
        if (callExtraInt >= 0) {
            suppInfo.addServiceInt(11, callExtraInt);
        }
        String callExtra = imsCallProfile.getCallExtra("android.telephony.ims.extra.CALL_SUBJECT");
        if (callExtra.length() > 0) {
            suppInfo.addServiceStr(12, callExtra);
        }
        String callExtra2 = imsCallProfile.getCallExtra("android.telephony.ims.extra.PICTURE_URL");
        if (callExtra2.length() > 0) {
            suppInfo.addServiceStr(15, callExtra2);
        }
        Location location = (Location) imsCallProfile.getCallExtraParcelable("android.telephony.ims.extra.LOCATION");
        if (location != null) {
            suppInfo.addServiceStr(13, String.valueOf(location.getLatitude()));
            suppInfo.addServiceStr(14, String.valueOf(location.getLongitude()));
        }
    }

    private static boolean getCallExtraBoolean(Bundle bundle, String str, boolean z) {
        return bundle == null ? z : bundle.getBoolean(str, z);
    }

    private static boolean hasCallExtra(Bundle bundle, String str) {
        if (bundle == null) {
            return false;
        }
        return bundle.containsKey(str);
    }

    private static void setCallExtraInt(SuppInfo suppInfo, int i, String str, ImsCallProfile imsCallProfile) {
        SuppServiceUtils.SuppService service = suppInfo.getService(i);
        if (service != null) {
            imsCallProfile.setCallExtraInt(str, service.intValue);
        } else if (imsCallProfile.getCallExtras() != null) {
            imsCallProfile.getCallExtras().remove(str);
        }
    }

    private static ConfigInterface getConfigInterface(int i) {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
    }
}
