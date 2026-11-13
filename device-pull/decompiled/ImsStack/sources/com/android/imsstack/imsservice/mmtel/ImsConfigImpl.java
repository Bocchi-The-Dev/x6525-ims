package com.android.imsstack.imsservice.mmtel;

import android.os.PersistableBundle;
import android.telephony.ims.RcsClientConfiguration;
import android.telephony.ims.stub.ImsConfigImplBase;
import com.android.imsstack.enabler.IContext;
import com.android.imsstack.imsservice.mmtel.config.base.ConfigProxy;
import com.android.imsstack.imsservice.mmtel.config.base.ConfigurationListener;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ImsConfigImpl extends ImsConfigImplBase {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final ConfigProxy mConfigProxy;
    private final int mSlotId;

    public void notifyRcsAutoConfigurationReceived(byte[] bArr, boolean z) {
    }

    public void notifyRcsAutoConfigurationRemoved() {
    }

    public void setRcsClientConfiguration(RcsClientConfiguration rcsClientConfiguration) {
    }

    public void triggerAutoConfiguration() {
    }

    public ImsConfigImpl(IContext iContext) {
        int slotId = iContext.getSlotId();
        this.mSlotId = slotId;
        this.mConfigProxy = new ConfigProxy(iContext, this);
        ImsServiceRegistry.getInstance(slotId).setImsConfig(this);
        init();
    }

    public void init() {
        this.mConfigProxy.init();
    }

    public void clear() {
        this.mConfigProxy.clear();
    }

    public void addListener(ConfigurationListener configurationListener) {
        this.mConfigProxy.addListener(configurationListener);
    }

    public void removeListener(ConfigurationListener configurationListener) {
        this.mConfigProxy.removeListener(configurationListener);
    }

    public int getConfigInt(int i) {
        if (DBG) {
            log("getConfigInt :: item=" + i);
        }
        return this.mConfigProxy.getValueInt(i);
    }

    public String getConfigString(int i) {
        if (DBG) {
            log("getConfigString :: item=" + i);
        }
        return this.mConfigProxy.getValueString(i);
    }

    public int setConfig(int i, int i2) {
        if (DBG) {
            log("setConfig :: item=" + i + ", value=" + i2);
        }
        return this.mConfigProxy.setValueInt(i, i2) ? 0 : 1;
    }

    public int setConfig(int i, String str) {
        if (DBG) {
            log("setConfig :: item=" + i + ", value=" + str);
        }
        return this.mConfigProxy.setValueString(i, str) ? 0 : 1;
    }

    public void updateImsCarrierConfigs(PersistableBundle persistableBundle) {
        this.mConfigProxy.updateCarrierConfigData(persistableBundle);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }
}
