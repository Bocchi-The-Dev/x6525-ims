package com.android.imsstack.imsservice;

import android.content.Context;
import android.telephony.ims.feature.RcsFeature;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.imsservice.base.ImsContext;
import com.android.imsstack.imsservice.mmtel.ImsMmTelService;
import com.android.imsstack.imsservice.mmtel.ImsServiceManager;
import com.android.imsstack.imsservice.mmtel.ImsServiceRecord;
import com.android.imsstack.imsservice.uce.RcsFeatureImpl;
import com.android.imsstack.internal.imsservice.ProvisioningStatusTracker;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.Log;
import com.android.imsstack.util.MessageExecutor;
import java.io.PrintWriter;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsServiceController {
    private static ImsServiceController sImsServiceController;
    private final ImsMmTelService[] mMmTelServices;
    private final RcsFeatureImpl[] mRcsFeature;
    private final MessageExecutor mExecutor = new MessageExecutor(ImsServiceController.class.getSimpleName());
    private boolean mReady = false;
    private boolean mStarted = false;

    private ImsServiceController(Context context) {
        logi(this, "+ISC");
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        this.mMmTelServices = new ImsMmTelService[supportedSimCount];
        this.mRcsFeature = new RcsFeatureImpl[supportedSimCount];
        for (int i = 0; i < supportedSimCount; i++) {
            this.mMmTelServices[i] = new ImsMmTelService(new ImsContext(context, this.mExecutor, i));
            this.mRcsFeature[i] = new RcsFeatureImpl(new ImsContext(context, this.mExecutor, i));
        }
    }

    public static synchronized void create(Context context) {
        try {
            if (sImsServiceController == null) {
                sImsServiceController = new ImsServiceController(context);
            }
            ImsServiceController imsServiceController = sImsServiceController;
            if (!imsServiceController.mReady) {
                logi(imsServiceController, "ISC: create");
                sImsServiceController.mReady = true;
                ImsServiceManager.setDefault(new ImsServiceManager(context, sImsServiceController.mExecutor));
            } else {
                logi(imsServiceController, "ISC: already created");
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public static synchronized void destroy(Context context) {
        ImsServiceController imsServiceController = sImsServiceController;
        if (imsServiceController != null && imsServiceController.mReady) {
            imsServiceController.binderDied();
        }
    }

    public static synchronized void start(Context context, int i) {
        boolean z;
        try {
            if (sImsServiceController == null) {
                sImsServiceController = new ImsServiceController(context);
            }
            logi(sImsServiceController, "ISC: start - s" + i);
            ImsServiceController imsServiceController = sImsServiceController;
            if (imsServiceController.mReady) {
                z = true;
            } else {
                imsServiceController.mReady = true;
                ImsServiceManager.setDefault(new ImsServiceManager(context, sImsServiceController.mExecutor));
                z = false;
            }
            ProvisioningStatusTracker.getInstance(i).start();
            ImsServiceController imsServiceController2 = sImsServiceController;
            if (!imsServiceController2.mStarted) {
                imsServiceController2.mStarted = true;
                ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
                if (serviceRecord != null) {
                    serviceRecord.broadcastServiceUp();
                    if (z) {
                        serviceRecord.reconfigure();
                    }
                }
                sImsServiceController.startMmTelServices();
                sImsServiceController.startRcsServices();
            } else {
                ImsServiceRecord serviceRecord2 = ImsServiceManager.getServiceRecord(i);
                if (serviceRecord2 != null) {
                    serviceRecord2.broadcastServiceUp();
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public static synchronized ImsServiceController getInstance() {
        return sImsServiceController;
    }

    public static synchronized boolean isReady() {
        ImsServiceController imsServiceController = sImsServiceController;
        if (imsServiceController == null) {
            return false;
        }
        return imsServiceController.mReady;
    }

    private void binderDied() {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.ImsServiceController$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$binderDied$0();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$binderDied$0() {
        int i = 0;
        while (true) {
            ImsMmTelService[] imsMmTelServiceArr = this.mMmTelServices;
            if (i >= imsMmTelServiceArr.length) {
                return;
            }
            imsMmTelServiceArr[i].binderDied();
            i++;
        }
    }

    public ImsMmTelService getMmTelService(int i) {
        if (i < 0) {
            return null;
        }
        ImsMmTelService[] imsMmTelServiceArr = this.mMmTelServices;
        if (i < imsMmTelServiceArr.length) {
            return imsMmTelServiceArr[i];
        }
        return null;
    }

    private void startMmTelServices() {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.ImsServiceController$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startMmTelServices$1();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$startMmTelServices$1() {
        int i = 0;
        while (true) {
            ImsMmTelService[] imsMmTelServiceArr = this.mMmTelServices;
            if (i >= imsMmTelServiceArr.length) {
                return;
            }
            imsMmTelServiceArr[i].start();
            i++;
        }
    }

    private void startRcsServices() {
        this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.ImsServiceController$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startRcsServices$2();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$startRcsServices$2() {
        for (RcsFeatureImpl rcsFeatureImpl : this.mRcsFeature) {
            rcsFeatureImpl.start();
        }
    }

    public Executor getExecutor() {
        return this.mExecutor;
    }

    private static void logi(Object obj, String str) {
        Log.i(obj, "[ISIL] " + str);
    }

    public RcsFeature getRcsFeature(int i) {
        logi(this, "getRcsFeature: slotId=" + i + ", features=" + this.mRcsFeature.length);
        if (i < 0) {
            return null;
        }
        RcsFeatureImpl[] rcsFeatureImplArr = this.mRcsFeature;
        if (i < rcsFeatureImplArr.length) {
            return rcsFeatureImplArr[i];
        }
        return null;
    }

    public void dump(PrintWriter printWriter) {
        IndentingPrintWriter indentingPrintWriter = new IndentingPrintWriter(printWriter, "  ");
        for (int i = 0; i < this.mMmTelServices.length; i++) {
            indentingPrintWriter.printf("Slot%d:\n", Integer.valueOf(i));
            indentingPrintWriter.increaseIndent();
            this.mMmTelServices[i].dump(indentingPrintWriter);
            this.mRcsFeature[i].dump(indentingPrintWriter);
            ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(i);
            if (serviceRecord != null) {
                serviceRecord.dump(indentingPrintWriter);
            }
            indentingPrintWriter.decreaseIndent();
        }
    }
}
