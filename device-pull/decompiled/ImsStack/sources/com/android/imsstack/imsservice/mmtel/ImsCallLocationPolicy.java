package com.android.imsstack.imsservice.mmtel;

import android.content.Context;
import android.telephony.ims.ImsCallProfile;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy;
import com.android.imsstack.util.ImsLog;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class ImsCallLocationPolicy implements ICallLocationPolicy {
    private final IBaseContext mContext;
    private int mFlags = 2;
    private long mValidityPeriod = 1800000000000L;
    private long mWaitingTimeForLocationFix = 10000;
    private int mDebugLog = 0;
    private Set mNumberSet = new HashSet();

    public ImsCallLocationPolicy(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
        init();
        logi("LocationPolicy :: slotId=" + iBaseContext.getSlotId() + ", flags=0x" + Integer.toHexString(this.mFlags));
    }

    public static boolean isLocationRequired(Context context, int i) {
        return (getGeolocationPolicy(i) & 1) == 1;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy
    public boolean isLocationRequired(String str, ImsCallProfile imsCallProfile) {
        this.mDebugLog = 0;
        if (!isLocationRequiredInternal(str, imsCallProfile)) {
            return false;
        }
        displayConditionsForLocationRequired();
        return true;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy
    public boolean isPositionInfoRequired() {
        return hasFlag(2);
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy
    public long getValidityPeriod() {
        return this.mValidityPeriod;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy
    public long getWaitingTimeForLocationFix() {
        return this.mWaitingTimeForLocationFix;
    }

    private void init() {
        int slotId = this.mContext.getSlotId();
        int geolocationPolicy = getGeolocationPolicy(slotId);
        setFlag(geolocationPolicy);
        int[] locationBasedNumbersFromConfig = getLocationBasedNumbersFromConfig(slotId);
        logi("Location based number String= " + Arrays.toString(locationBasedNumbersFromConfig) + ", GeolocationPolicy=" + geolocationPolicy + ", flags=0x" + Integer.toHexString(this.mFlags));
        if (locationBasedNumbersFromConfig != null) {
            for (int i : locationBasedNumbersFromConfig) {
                this.mNumberSet.add(Integer.toString(i));
            }
        }
        this.mValidityPeriod = 86400000000000L;
        this.mWaitingTimeForLocationFix = 5000L;
    }

    private static int[] getLocationBasedNumbersFromConfig(int i) {
        return getConfigInterface(i).getCarrierConfig().getIntArray("imsvoice.location_based_number_list_int_array");
    }

    private static int getGeolocationPolicy(int i) {
        return getConfigInterface(i).getCarrierConfig().getInt("ims.geolocation_policy_for_location_based_call_int");
    }

    private boolean isLocationRequiredForECallOnly() {
        return hasFlag(4);
    }

    private boolean isLocationRequiredForWifiCallOnly() {
        return hasFlag(8);
    }

    private boolean isLocationRequiredForNumberListAndECall() {
        return hasFlag(16);
    }

    private boolean isLocationRequiredFromCallInfo(ImsCallProfile imsCallProfile) {
        if (isLocationRequiredForECallOnly() && isLocationRequiredForWifiCallOnly()) {
            this.mDebugLog |= 3;
            return isEmergencyCall(imsCallProfile) && isWifiCall(this.mContext);
        }
        if (isLocationRequiredForECallOnly() && !isLocationRequiredForNumberListAndECall()) {
            this.mDebugLog |= 1;
            return isEmergencyCall(imsCallProfile);
        }
        if (!isLocationRequiredForWifiCallOnly()) {
            return true;
        }
        this.mDebugLog |= 2;
        return isWifiCall(this.mContext);
    }

    private boolean isLocationRequiredInternal(String str, ImsCallProfile imsCallProfile) {
        if (!isLocationRequired(this.mContext.getContext(), this.mContext.getSlotId())) {
            return false;
        }
        if (this.mNumberSet.isEmpty()) {
            return isLocationRequiredFromCallInfo(imsCallProfile);
        }
        if (this.mNumberSet.contains(str)) {
            this.mDebugLog |= 4;
            return isLocationRequiredFromCallInfo(imsCallProfile);
        }
        if (!isLocationRequiredForNumberListAndECall()) {
            return false;
        }
        boolean zIsLocationRequiredForWifiCallOnly = isLocationRequiredForWifiCallOnly();
        int i = this.mDebugLog;
        if (zIsLocationRequiredForWifiCallOnly) {
            this.mDebugLog = i | 3;
            return isWifiCall(this.mContext) && isEmergencyCall(imsCallProfile);
        }
        this.mDebugLog = i | 1;
        return isEmergencyCall(imsCallProfile);
    }

    private boolean hasFlag(int i) {
        return (this.mFlags & i) == i;
    }

    private void setFlag(int i) {
        this.mFlags = i | this.mFlags;
    }

    private void displayConditionsForLocationRequired() {
        if (ImsLog.isDebuggable()) {
            StringBuilder sb = new StringBuilder("LocationPolicy :: e-call=");
            sb.append((this.mDebugLog & 1) != 0 ? "true" : "false");
            sb.append(", wifi-call=");
            sb.append((this.mDebugLog & 2) != 0 ? "true" : "false");
            sb.append(", number-list=");
            sb.append((this.mDebugLog & 4) != 0 ? "true" : "false");
            logi(sb.toString());
        }
    }

    private static boolean isEmergencyCall(ImsCallProfile imsCallProfile) {
        return imsCallProfile.getServiceType() == 2 || imsCallProfile.getCallExtraBoolean("e_call", false);
    }

    private static boolean isWifiCall(IBaseContext iBaseContext) {
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(iBaseContext.getPhoneId());
        ImsRegistrationTracker registrationTracker = serviceRecord != null ? serviceRecord.getRegistrationTracker() : null;
        return registrationTracker != null && registrationTracker.isCallRegistered() && registrationTracker.getRegisteredNetworkType() == IAosRegistrationListener.NetworkType.IWLAN;
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    public Set getNumberSet() {
        return this.mNumberSet;
    }

    private static ConfigInterface getConfigInterface(int i) {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
    }
}
