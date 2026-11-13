package com.android.imsstack.core.carrier;

import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final class CarrierInfo {
    private static CarrierInfo sCarrierInfo;
    private final SparseArray mSimCarrierIds;

    CarrierInfo() {
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        this.mSimCarrierIds = new SparseArray(supportedSimCount);
        for (int i = 0; i < supportedSimCount; i++) {
            this.mSimCarrierIds.put(i, new SimCarrierId.Builder().build());
        }
    }

    public static CarrierInfo getInstance() {
        if (sCarrierInfo == null) {
            sCarrierInfo = new CarrierInfo();
        }
        return sCarrierInfo;
    }

    public static void clear() {
        sCarrierInfo = null;
    }

    public SimCarrierId getCarrierId(int i) {
        return (SimCarrierId) this.mSimCarrierIds.get(i);
    }

    public boolean updateCarrierId(int i) {
        SimCarrierId simCarrierId = (SimCarrierId) this.mSimCarrierIds.get(i);
        if (simCarrierId == null) {
            Log.e(this, "Invalid slot: " + i);
            return false;
        }
        SimCarrierId carrierIdFromSim = getCarrierIdFromSim(i);
        Log.i(this, "CarrierId: old=" + simCarrierId + ", new=" + carrierIdFromSim);
        this.mSimCarrierIds.put(i, carrierIdFromSim);
        return (simCarrierId.getCarrierId() == carrierIdFromSim.getCarrierId() && simCarrierId.getSpecificCarrierId() == carrierIdFromSim.getSpecificCarrierId()) ? false : true;
    }

    public static SimCarrierId getCarrierIdFromSim(int i) {
        SimCarrierId.Builder builder = new SimCarrierId.Builder();
        TelephonyManagerProxy telephonyManagerProxy = getTelephonyManagerProxy(i);
        if (telephonyManagerProxy != null) {
            int simStateFromTelephonySimState = Sim.getSimStateFromTelephonySimState(telephonyManagerProxy.getSimApplicationState());
            if (simStateFromTelephonySimState == 21) {
                builder.setIccId(telephonyManagerProxy.getSimSerialNumber());
                builder.setSimState(1);
            } else if (simStateFromTelephonySimState == 10) {
                int i2 = ImsPrivateProperties.Persistent.getInt("test_carrier_id", i);
                int simSpecificCarrierId = ImsPrivateProperties.Persistent.getInt("test_specific_carrier_id", i);
                if (i2 > 0) {
                    builder.setCarrierId(i2);
                    if (simSpecificCarrierId <= 0) {
                        simSpecificCarrierId = -1;
                    }
                    builder.setSpecificCarrierId(simSpecificCarrierId);
                } else {
                    builder.setCarrierId(telephonyManagerProxy.getSimCarrierId());
                    if (simSpecificCarrierId <= 0) {
                        simSpecificCarrierId = telephonyManagerProxy.getSimSpecificCarrierId();
                    }
                    builder.setSpecificCarrierId(simSpecificCarrierId);
                }
                String simOperator = telephonyManagerProxy.getSimOperator();
                if (simOperator != null && simOperator.length() >= 3) {
                    builder.setMcc(emptyIfNull(simOperator.substring(0, 3)));
                    builder.setMnc(emptyIfNull(simOperator.substring(3)));
                }
                builder.setImsi(emptyIfNull(telephonyManagerProxy.getSubscriberId()));
                builder.setGid1(emptyIfNull(telephonyManagerProxy.getGroupIdLevel1()));
                builder.setSpn(emptyIfNull(telephonyManagerProxy.getSimOperatorName()));
                builder.setIccId(emptyIfNull(telephonyManagerProxy.getSimSerialNumber()));
                builder.setSimState(2);
            }
        }
        return builder.build();
    }

    public static void setSimOperatorCountry(String str, String str2, String str3, int i) {
        Log.i(CarrierInfo.class, "CarrierInfo(" + i + "): op=" + str + ", opSub=" + str2 + ", co=" + str3);
        String strEmptyIfNull = emptyIfNull(str);
        String strEmptyIfNull2 = emptyIfNull(str2);
        String strEmptyIfNull3 = emptyIfNull(str3);
        ImsPrivateProperties.Persistent.set("sim_operator", strEmptyIfNull, i);
        ImsPrivateProperties.Persistent.set("sim_operator_sub", strEmptyIfNull2, i);
        ImsPrivateProperties.Persistent.set("sim_country", strEmptyIfNull3, i);
    }

    private static TelephonyManagerProxy getTelephonyManagerProxy(int i) {
        if (DeviceConfig.isMultiSimEnabled()) {
            int subId = MSimUtils.getSubId(i);
            if (MSimUtils.isValidSubId(subId)) {
                return AppContext.getTelephonyManagerProxy(subId);
            }
            return null;
        }
        return (TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class);
    }

    private static String emptyIfNull(String str) {
        return str == null ? "" : str;
    }
}
