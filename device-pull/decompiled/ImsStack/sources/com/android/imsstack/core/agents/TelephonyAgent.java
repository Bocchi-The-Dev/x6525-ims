package com.android.imsstack.core.agents;

import android.content.Context;
import android.telephony.PhoneNumberUtils;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.util.ImsLog;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TelephonyAgent implements TelephonyInterface {
    private final int mSlotId;
    private final SparseArray mTelephonyManagerProxies = new SparseArray();

    public TelephonyAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        getTelephonyManagerProxy();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        this.mTelephonyManagerProxies.clear();
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public int getCsCallState() {
        PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mSlotId);
        if (phoneStateInterface != null) {
            return phoneStateInterface.getCsCallState();
        }
        return 0;
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public int getCsCallStateInOtherSlot() {
        int activeSimCount = DeviceConfig.getActiveSimCount();
        for (int i = 0; i < activeSimCount; i++) {
            if (this.mSlotId != i) {
                PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, i);
                int csCallState = phoneStateInterface != null ? phoneStateInterface.getCsCallState() : 0;
                if (csCallState != 0) {
                    return csCallState;
                }
            }
        }
        return 0;
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public int getNetworkType() {
        return getTelephonyManagerProxy().getDataNetworkType(this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public int getVoiceNetworkType() {
        return getTelephonyManagerProxy().getVoiceNetworkType(this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getImei() {
        return getTelephonyManagerProxy().getImei(this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getDeviceSoftwareVersion() {
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy();
        if (telephonyManagerProxy != null) {
            return telephonyManagerProxy.getDeviceSoftwareVersion(this.mSlotId);
        }
        return null;
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getPhoneNumber() {
        return ((SystemServiceProxy.SubscriptionManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.SubscriptionManagerProxy.class)).getPhoneNumber(MSimUtils.getSubId(this.mSlotId), 1);
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getSubscriberId() {
        return getTelephonyManagerProxy().getSubscriberId();
    }

    public String getSimOperator() {
        return getTelephonyManagerProxy().getSimOperator();
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getSimMcc() {
        return getMcc(getSimOperator());
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getSimMnc() {
        return getMnc(getSimOperator());
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getSimCountryIso() {
        return getTelephonyManagerProxy().getSimCountryIso();
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getNetworkOperator() {
        return getTelephonyManagerProxy().getNetworkOperator();
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getNetworkMnc() {
        return getMnc(getNetworkOperator());
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public String getNetworkCountryIso() {
        return getTelephonyManagerProxy().getNetworkCountryIso();
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public boolean isEmergencyNumber(String str) {
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy();
        String strStripSeparators = PhoneNumberUtils.stripSeparators(str);
        boolean zIsEmergencyNumber = telephonyManagerProxy.isEmergencyNumber(strStripSeparators);
        ImsLog.d(this, this.mSlotId, "isEmergencyNumber: " + zIsEmergencyNumber + " (number=" + str + ", eNumber=" + strStripSeparators + ")");
        return zIsEmergencyNumber;
    }

    @Override // com.android.imsstack.core.agents.TelephonyInterface
    public List getEmergencyNumberList() {
        return (List) getTelephonyManagerProxy().getEmergencyNumberList().getOrDefault(Integer.valueOf(MSimUtils.getSubId(this.mSlotId)), Collections.EMPTY_LIST);
    }

    private TelephonyManagerProxy getTelephonyManagerProxy() {
        int subId = MSimUtils.getSubId(this.mSlotId);
        if (MSimUtils.isValidSubId(subId)) {
            TelephonyManagerProxy telephonyManagerProxy = (TelephonyManagerProxy) this.mTelephonyManagerProxies.get(subId);
            if (telephonyManagerProxy != null) {
                return telephonyManagerProxy;
            }
            ImsLog.i(this, this.mSlotId, "TelephonyManager created for sub" + subId);
            TelephonyManagerProxy telephonyManagerProxy2 = AppContext.getTelephonyManagerProxy(subId);
            this.mTelephonyManagerProxies.put(subId, telephonyManagerProxy2);
            return telephonyManagerProxy2;
        }
        return (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
    }

    private static String getMcc(String str) {
        if (str == null || str.length() < 5) {
            return null;
        }
        return str.substring(0, 3);
    }

    private static String getMnc(String str) {
        if (str == null || str.length() < 5) {
            return null;
        }
        return str.substring(3);
    }
}
