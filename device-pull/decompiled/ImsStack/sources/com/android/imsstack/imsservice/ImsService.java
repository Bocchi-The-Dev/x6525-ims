package com.android.imsstack.imsservice;

import android.telephony.ims.feature.MmTelFeature;
import android.telephony.ims.feature.RcsFeature;
import android.telephony.ims.stub.ImsConfigImplBase;
import android.telephony.ims.stub.ImsFeatureConfiguration;
import android.telephony.ims.stub.ImsRegistrationImplBase;
import android.telephony.ims.stub.SipTransportImplBase;
import androidx.profileinstaller.ProfileInstallReceiver$$ExternalSyntheticLambda0;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.imsservice.mmtel.ImsServiceManager;
import com.android.imsstack.imsservice.mmtel.ImsServiceRecord;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsService extends android.telephony.ims.ImsService {
    public void onCreate() {
        super.onCreate();
        logi(this, "onCreate");
        ImsServiceController.create(getApplicationContext());
    }

    public void onDestroy() {
        logi(this, "onDestroy");
        ImsServiceController.destroy(getApplicationContext());
        super.onDestroy();
    }

    protected boolean isImsControllerReady() {
        return ImsServiceController.isReady();
    }

    public ImsFeatureConfiguration querySupportedImsFeatures() {
        if (!isImsControllerReady()) {
            logi(this, "querySupportedImsFeatures: not-ready");
            return super.querySupportedImsFeatures();
        }
        logi(this, "querySupportedImsFeatures");
        ImsFeatureConfiguration.Builder builder = new ImsFeatureConfiguration.Builder();
        int activeSimCount = DeviceConfig.getActiveSimCount();
        for (int i = 0; i < activeSimCount; i++) {
            builder.addFeature(i, 1);
            builder.addFeature(i, 0);
            builder.addFeature(i, 2);
        }
        return builder.build();
    }

    public long getImsServiceCapabilities() {
        logi(this, "getImsServiceCapabilities");
        return super.getImsServiceCapabilities() | MmTelFeatureRegistry.getTerminalBasedServiceCapabilities() | MmTelFeatureRegistry.getSimultaneousCallingCapabilities();
    }

    public void readyForFeatureCreation() {
        logi(this, "readyForFeatureCreation");
    }

    public void enableIms(int i) {
        if (!ImsServiceController.isReady()) {
            logi(this, "enableIms: not-ready, slotId=" + i);
            return;
        }
        logi(this, "enableIms: slotId=" + i);
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
        if (serviceRecord != null) {
            serviceRecord.enableIms();
        }
    }

    public void disableIms(int i) {
        if (!ImsServiceController.isReady()) {
            logi(this, "disableIms: not-ready, slotId=" + i);
            return;
        }
        logi(this, "disableIms: slotId=" + i);
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
        if (serviceRecord != null) {
            serviceRecord.disableIms();
        }
    }

    public MmTelFeature createMmTelFeature(int i) {
        logi(this, "createMmTelFeature: slotId=" + i);
        ImsServiceController imsServiceController = ImsServiceController.getInstance();
        if (imsServiceController == null) {
            logi(this, "No ISC");
            return null;
        }
        return imsServiceController.getMmTelService(i);
    }

    public RcsFeature createRcsFeature(int i) {
        logi(this, "createRcsFeature for slot" + i);
        ImsServiceController imsServiceController = ImsServiceController.getInstance();
        if (imsServiceController == null) {
            logi(this, "No ISC");
            return null;
        }
        return imsServiceController.getRcsFeature(i);
    }

    public ImsConfigImplBase getConfig(int i) {
        if (!ImsServiceController.isReady()) {
            logi(this, "getConfig: not-ready, slotId=" + i);
            return null;
        }
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
        if (serviceRecord == null) {
            logi(this, "getConfig: Service is down for phone" + i);
            return null;
        }
        return serviceRecord.getConfig();
    }

    public ImsRegistrationImplBase getRegistration(int i) {
        if (!ImsServiceController.isReady()) {
            logi(this, "getRegistration: not-ready, slotId=" + i);
            return null;
        }
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
        if (serviceRecord == null) {
            logi(this, "getRegistration: Service is down for phone" + i);
            return null;
        }
        return serviceRecord.getRegistration();
    }

    public SipTransportImplBase getSipTransport(int i) {
        logi(this, "getSipTransport: slotId=" + i + ", not-support");
        return null;
    }

    public Executor getExecutor() {
        Executor executor = ImsServiceController.getInstance().getExecutor();
        return executor != null ? executor : new ProfileInstallReceiver$$ExternalSyntheticLambda0();
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("supportedSimCount=" + DeviceConfig.getSupportedSimCount());
        printWriter.println("activeSimCount=" + DeviceConfig.getActiveSimCount());
        printWriter.println();
        printWriter.println("### IMS Services");
        ImsServiceController imsServiceController = ImsServiceController.getInstance();
        if (imsServiceController != null) {
            imsServiceController.dump(printWriter);
        }
        printWriter.println();
        printWriter.println("### Data Networks");
        DcFactory.dump(printWriter);
        printWriter.println();
        printWriter.println("### Core Agents");
        AgentFactory.getInstance().dump(printWriter);
        printWriter.println();
    }

    private static void logi(Object obj, String str) {
        Log.i(obj, "[ISIL] " + str);
    }
}
