package com.android.imsstack.imsservice.mmtel.internal;

import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class WfcSettingTracker {
    private final IBaseContext mContext;

    public void clear() {
    }

    public void init() {
    }

    public WfcSettingTracker(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
        init();
    }

    public void dispose() {
        clear();
    }

    public boolean isWfcAvailable() {
        if (isWfcSettingEditable()) {
            if (!isVoWiFiSettingEnabled()) {
                return false;
            }
            int voWiFiModeSetting = getVoWiFiModeSetting();
            return voWiFiModeSetting == 0 || voWiFiModeSetting == 2 || voWiFiModeSetting == 1;
        }
        return isWfcEnabled();
    }

    public boolean isWfcEnabled() {
        return ServiceCaps.isWfcEnabledByPlatform(this.mContext.getSlotId());
    }

    public boolean isWfcSettingEditable() {
        return isWfcEnabled();
    }

    private SystemServiceProxy.ImsMmTelManagerProxy getImsMmTelManagerProxy() {
        return ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getImsMmTelManagerProxy(MSimUtils.getSubId(this.mContext.getSlotId()));
    }

    private boolean isVoWiFiSettingEnabled() {
        SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = getImsMmTelManagerProxy();
        if (imsMmTelManagerProxy != null) {
            try {
                return imsMmTelManagerProxy.isVoWiFiSettingEnabled();
            } catch (Exception e) {
                ImsLog.e(this.mContext.getSlotId(), "isVoWiFiSettingEnabled: " + e.toString());
            }
        }
        return false;
    }

    private int getVoWiFiModeSetting() {
        SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = getImsMmTelManagerProxy();
        if (imsMmTelManagerProxy != null) {
            try {
                return imsMmTelManagerProxy.getVoWiFiModeSetting();
            } catch (Exception e) {
                ImsLog.e(this.mContext.getSlotId(), "getVoWiFiModeSetting: " + e.toString());
            }
        }
        return 2;
    }
}
