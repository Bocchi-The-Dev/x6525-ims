package com.android.imsstack.core.config;

import android.R;
import android.content.Context;
import android.os.PersistableBundle;
import android.os.SystemProperties;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class ServiceCaps {
    public static final String[] CARRIER_CONFIG_KEYS = {"carrier_volte_available_bool", "carrier_vt_available_bool", "carrier_wfc_ims_available_bool"};
    private static SparseArray sServiceCaps = new SparseArray();
    private boolean mVoLteEnabled;
    private boolean mVtEnabled;
    private boolean mWfcEnabled;

    public boolean isVoLteEnabled() {
        return this.mVoLteEnabled;
    }

    public boolean isVtEnabled() {
        return this.mVtEnabled;
    }

    public boolean isWfcEnabled() {
        return this.mWfcEnabled;
    }

    public String toString() {
        return "[ ServiceCaps :: VoLteEnabled=" + isVoLteEnabled() + ", VtEnabled=" + isVtEnabled() + ", WfcEnabled=" + isWfcEnabled() + " ]";
    }

    private void setCapabilities(boolean z, boolean z2, boolean z3) {
        this.mVoLteEnabled = z;
        this.mVtEnabled = z2;
        this.mWfcEnabled = z3;
    }

    public static ServiceCaps getServiceCaps(int i) {
        ServiceCaps serviceCaps = (ServiceCaps) sServiceCaps.get(i);
        if (serviceCaps != null) {
            return serviceCaps;
        }
        ServiceCaps serviceCaps2 = new ServiceCaps();
        sServiceCaps.put(i, serviceCaps2);
        return serviceCaps2;
    }

    public static void updateServiceCapabilities(Context context, int i, int i2) {
        PersistableBundle configForSubId = ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).getConfigForSubId(i2, CARRIER_CONFIG_KEYS);
        boolean z = false;
        boolean z2 = isVoLteEnabledByDevice(context, i) && configForSubId.getBoolean("carrier_volte_available_bool");
        boolean z3 = isVtEnabledByDevice(context, i) && configForSubId.getBoolean("carrier_vt_available_bool");
        if (isWfcEnabledByDevice(context, i) && configForSubId.getBoolean("carrier_wfc_ims_available_bool")) {
            z = true;
        }
        setServiceCapabilities(i, z2, z3, z);
    }

    public static void setServiceCapabilities(int i, boolean z, boolean z2, boolean z3) {
        ServiceCaps serviceCaps = getServiceCaps(i);
        serviceCaps.setCapabilities(z, z2, z3);
        ImsLog.i(i, serviceCaps.toString());
    }

    public static void clear() {
        sServiceCaps.clear();
    }

    public static boolean isVoLteEnabledByPlatform(int i) {
        return getServiceCaps(i).isVoLteEnabled();
    }

    public static boolean isVtEnabledByPlatform(int i) {
        return getServiceCaps(i).isVtEnabled();
    }

    public static boolean isWfcEnabledByPlatform(int i) {
        return getServiceCaps(i).isWfcEnabled();
    }

    public static boolean isVoLteEnabledByDevice(Context context, int i) {
        if (!context.getResources().getBoolean(R.bool.config_displayWhiteBalanceLightModeAllowed) && SystemProperties.getInt("persist.dbg.volte_avail_ovr", -1) != 1) {
            if (SystemProperties.getInt("persist.dbg.volte_avail_ovr" + Integer.toString(i), -1) != 1) {
                return false;
            }
        }
        return true;
    }

    public static boolean isVtEnabledByDevice(Context context, int i) {
        if (!context.getResources().getBoolean(R.bool.config_dockBigOverlayWindows) && SystemProperties.getInt("persist.dbg.vt_avail_ovr", -1) != 1) {
            if (SystemProperties.getInt("persist.dbg.vt_avail_ovr" + Integer.toString(i), -1) != 1) {
                return false;
            }
        }
        return true;
    }

    public static boolean isWfcEnabledByDevice(Context context, int i) {
        if (!context.getResources().getBoolean(R.bool.config_dockedStackDividerFreeSnapMode) && SystemProperties.getInt("persist.dbg.wfc_avail_ovr", -1) != 1) {
            if (SystemProperties.getInt("persist.dbg.wfc_avail_ovr" + Integer.toString(i), -1) != 1) {
                return false;
            }
        }
        return true;
    }
}
