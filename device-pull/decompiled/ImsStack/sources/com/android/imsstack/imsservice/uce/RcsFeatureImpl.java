package com.android.imsstack.imsservice.uce;

import android.os.PersistableBundle;
import android.telephony.ims.feature.CapabilityChangeRequest;
import android.telephony.ims.feature.ImsFeature;
import android.telephony.ims.feature.RcsFeature;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.enabler.IContext;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class RcsFeatureImpl extends RcsFeature {
    private final Executor mCallbackExecutor;
    private final IContext mIContext;

    public RcsFeatureImpl(IContext iContext) {
        super(iContext.getExecutor());
        this.mCallbackExecutor = Executors.newSingleThreadExecutor();
        this.mIContext = iContext;
    }

    public void onFeatureReady() {
        logi("RCS:onFeatureReady");
        super.onFeatureReady();
    }

    public RcsCapabilityExchangeImplBase createCapabilityExchangeImpl(CapabilityExchangeEventListener capabilityExchangeEventListener) {
        logi("createCapabilityExchangeImpl");
        return new RcsCapExchangeImpl(capabilityExchangeEventListener, this.mIContext.getSlotId(), this.mIContext.getContext(), this.mIContext.getExecutor(), this.mCallbackExecutor);
    }

    public void destroyCapabilityExchangeImpl(RcsCapabilityExchangeImplBase rcsCapabilityExchangeImplBase) {
        logi("destroyCapabilityExchangeImpl");
        super.destroyCapabilityExchangeImpl(rcsCapabilityExchangeImplBase);
    }

    public void onFeatureRemoved() {
        logi("RCS:onFeatureRemoved");
        super.onFeatureRemoved();
    }

    public boolean queryCapabilityConfiguration(int i, int i2) {
        logi("queryCapabilityConfiguration");
        if (i2 == -1) {
            return false;
        }
        if (i == 1) {
            logi("queryCapabilityConfiguration option" + i2 + "capability:" + i);
            return i2 == 0;
        }
        if (i == 2) {
            logi("queryCapabilityConfiguration presence" + i2 + "capability:" + i);
            return i2 == 0;
        }
        logi("Default case radioTech" + i2 + "capability:" + i);
        return false;
    }

    public void changeEnabledCapabilities(CapabilityChangeRequest capabilityChangeRequest, ImsFeature.CapabilityCallbackProxy capabilityCallbackProxy) {
        logi("changeEnabledCapabilities");
        if (capabilityChangeRequest == null) {
            logi("changeEnabledCapabilities :: request is null ");
            return;
        }
        int capabilities = getCapabilities();
        for (CapabilityChangeRequest.CapabilityPair capabilityPair : capabilityChangeRequest.getCapabilitiesToEnable()) {
            int radioTech = capabilityPair.getRadioTech();
            if (radioTech == 0) {
                notifyCapabilitiesStatusChanged(new RcsFeature.RcsImsCapabilities(capabilities));
                logi("notifyCapabilitiesStatusChanged for radio LTE");
                return;
            } else {
                if (radioTech == 1 || radioTech == 3) {
                    logi("RadioTech" + capabilityPair.getRadioTech());
                    return;
                }
                logi("Default case RadioTech" + capabilityPair.getRadioTech());
            }
        }
        if (capabilityCallbackProxy == null) {
            logi("changeEnabledCapabilities :: callback is null");
            return;
        }
        for (CapabilityChangeRequest.CapabilityPair capabilityPair2 : capabilityChangeRequest.getCapabilitiesToDisable()) {
            capabilityCallbackProxy.onChangeCapabilityConfigurationError(capabilityPair2.getCapability(), capabilityPair2.getRadioTech(), -1);
            logi("onChangeCapabilityConfigurationError error  disable is sent");
        }
    }

    public void start() {
        logi("start");
        setFeatureState(2);
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("RcsFeature:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("featureState=" + getFeatureState());
        indentingPrintWriter.decreaseIndent();
    }

    private int getCapabilities() {
        PersistableBundle configForSubId = ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).getConfigForSubId(this.mIContext.getSubId(), "ims.enable_presence_capability_exchange_bool", "use_rcs_sip_options_bool");
        if (configForSubId.getBoolean("ims.enable_presence_capability_exchange_bool")) {
            logi("getCapabilities presence");
            return 2;
        }
        if (!configForSubId.getBoolean("use_rcs_sip_options_bool")) {
            return 0;
        }
        logi("getCapabilities Option");
        return 1;
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
