package com.android.imsstack.core.config;

import android.os.PersistableBundle;
import android.util.ArrayMap;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public abstract class FeatureConfig {
    private static SparseArray sFeatures = new SparseArray();

    public static synchronized boolean isEnabled(int i, String str) {
        ArrayMap arrayMap = (ArrayMap) sFeatures.get(i);
        boolean z = false;
        if (arrayMap == null) {
            return false;
        }
        Integer num = (Integer) arrayMap.get(str);
        if (num != null && num.intValue() == 1) {
            z = true;
        }
        return z;
    }

    public static synchronized void init(int i) {
        PersistableBundle configForSubId = ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).getConfigForSubId(MSimUtils.getSubId(i), "carrier_volte_available_bool", "carrier_vt_available_bool", "carrier_wfc_ims_available_bool", "imssms.sms_over_ims_supported_bool", "ims.enable_presence_publish_bool", "use_rcs_sip_options_bool");
        ArrayMap arrayMap = new ArrayMap();
        StringBuilder sb = new StringBuilder("[ ");
        boolean z = configForSubId.getBoolean("carrier_volte_available_bool");
        arrayMap.put("VOLTE", Integer.valueOf(z ? 1 : 0));
        sb.append("volte=");
        sb.append(z ? 1 : 0);
        boolean z2 = configForSubId.getBoolean("carrier_vt_available_bool");
        arrayMap.put("VT", Integer.valueOf(z2 ? 1 : 0));
        sb.append(", vt=");
        sb.append(z2 ? 1 : 0);
        boolean z3 = configForSubId.getBoolean("carrier_wfc_ims_available_bool");
        arrayMap.put("VOWIFI", Integer.valueOf(z3 ? 1 : 0));
        sb.append(", wfc=");
        sb.append(z3 ? 1 : 0);
        boolean z4 = configForSubId.getBoolean("imssms.sms_over_ims_supported_bool");
        arrayMap.put("SMS", Integer.valueOf(z4 ? 1 : 0));
        sb.append(", sms=");
        sb.append(z4 ? 1 : 0);
        int i2 = (configForSubId.getBoolean("ims.enable_presence_publish_bool") ? 1 : 0) | (configForSubId.getBoolean("use_rcs_sip_options_bool") ? 1 : 0);
        arrayMap.put("UCE", Integer.valueOf(i2));
        sb.append(", uce=");
        sb.append(i2);
        sb.append(" ]");
        sFeatures.put(i, arrayMap);
        ImsLog.i(i, "FeatureConfig=".concat(sb.toString()));
    }
}
