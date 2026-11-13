package com.android.imsstack.imsservice.mmtel;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsCallSessionListener;
import android.telephony.ims.MediaThreshold;
import android.telephony.ims.feature.CapabilityChangeRequest;
import android.telephony.ims.feature.ImsFeature;
import android.telephony.ims.feature.MmTelFeature;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import android.telephony.ims.stub.ImsEcbmImplBase;
import android.telephony.ims.stub.ImsMultiEndpointImplBase;
import android.telephony.ims.stub.ImsSmsImplBase;
import android.telephony.ims.stub.ImsUtImplBase;
import androidx.emoji2.text.ConcurrencyHelpers$$ExternalSyntheticLambda0;
import com.android.imsstack.imsservice.base.ImsContext;
import com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener;
import com.android.imsstack.imsservice.mmtel.base.IMmTelFeatureCapabilityListener;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.LocalLog;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import kotlin.ranges.IntProgression$$ExternalSyntheticBUOutline0;

/* JADX INFO: loaded from: classes.dex */
public class ImsMmTelService extends MmTelFeature implements ImsServiceRecord.Listener, ImsRegistrationTracker.CapabilityUpdateListener {
    private static final Map STATE_TO_STRING = Map.of(0, "UNAVAILABLE", 1, "INITIALIZING", 2, "READY");
    protected final MmTelCallListener mCallListener;
    private ImsFeature.CapabilityCallbackProxy mCapabilityCallback;
    private final MmTelFeatureCapabilityListener mFeatureCapabilityListener;
    private final ImsContext mImsContext;
    private final LocalLog mLocalLog;
    private final MmTelFeatureRegistry mMmTelFeatureRegistry;
    private boolean mReady;
    private ImsRegistrationTracker mRegTracker;
    private final ImsServiceRegistry mServiceRegistry;

    public ImsMmTelService(ImsContext imsContext) {
        this(imsContext, ImsServiceRegistry.getInstance(imsContext.getPhoneId()));
    }

    public ImsMmTelService(ImsContext imsContext, ImsServiceRegistry imsServiceRegistry) {
        super(imsContext.getExecutor());
        this.mFeatureCapabilityListener = new MmTelFeatureCapabilityListener();
        this.mCallListener = new MmTelCallListener();
        this.mReady = false;
        this.mLocalLog = new LocalLog(50);
        this.mImsContext = imsContext;
        this.mServiceRegistry = imsServiceRegistry;
        this.mMmTelFeatureRegistry = ImsServiceRegistry.getInstance(imsContext.getSlotId()).getMmTelFeatureRegistry();
        initialize(imsContext.getContext(), imsContext.getSlotId());
        setFeatureState(1);
    }

    public void start() {
        logi("ImsMmTelService starts - slotId=" + this.mImsContext.getSlotId());
        synchronized (this) {
            this.mReady = true;
        }
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mImsContext.getPhoneId());
        if (serviceRecord != null) {
            serviceRecord.setListener(this);
            if (serviceRecord.isServiceUp()) {
                createCallApp();
                setFeatureState(2);
                this.mServiceRegistry.setMmTelFeature(this);
            }
            ImsRegistrationTracker registrationTracker = serviceRecord.getRegistrationTracker();
            this.mRegTracker = registrationTracker;
            registrationTracker.setCapabilityUpdateListener(this);
        }
    }

    public void binderDied() {
        logi("ImsMmTelService :: binderDied - slotId=" + this.mImsContext.getSlotId());
        this.mLocalLog.log("binderDied");
        if (isReady()) {
            this.mServiceRegistry.setMmTelFeature(null);
            ImsCallApp callApp = getCallApp();
            if (callApp != null) {
                callApp.onBinderDied();
            }
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker.CapabilityUpdateListener
    public void onCapabilitiesUpdateFailed(int i, int i2, int i3) {
        ImsFeature.CapabilityCallbackProxy capabilityCallbackProxy = this.mCapabilityCallback;
        if (capabilityCallbackProxy != null) {
            capabilityCallbackProxy.onChangeCapabilityConfigurationError(i, i2, i3);
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.ImsServiceRecord.Listener
    public void onServiceRecordStateChanged() {
        int phoneId = this.mImsContext.getPhoneId();
        logi("onServiceRecordStateChanged :: slotId=" + phoneId);
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(phoneId);
        if (serviceRecord != null) {
            int featureState = getFeatureState();
            int i = serviceRecord.isServiceUp() ? 2 : 0;
            if (i != featureState) {
                if (i == 2) {
                    createCallApp();
                    this.mServiceRegistry.setMmTelFeature(this);
                } else if (i == 0) {
                    this.mServiceRegistry.setMmTelFeature(null);
                }
            }
            setFeatureState(i);
        }
    }

    public boolean queryCapabilityConfiguration(int i, int i2) {
        logi("queryCapabilityConfiguration :: capability=" + i + ", radioTech=" + i2);
        if (i2 == -1) {
            return false;
        }
        if (i != 1) {
            return i == 2 && i2 == 0;
        }
        return i2 == 0;
    }

    public void changeEnabledCapabilities(CapabilityChangeRequest capabilityChangeRequest, ImsFeature.CapabilityCallbackProxy capabilityCallbackProxy) {
        if (capabilityChangeRequest == null || capabilityCallbackProxy == null) {
            loge("changeEnabledCapabilities :: Illegal arguments");
            return;
        }
        List capabilitiesToEnable = capabilityChangeRequest.getCapabilitiesToEnable();
        List capabilitiesToDisable = capabilityChangeRequest.getCapabilitiesToDisable();
        this.mCapabilityCallback = capabilityCallbackProxy;
        this.mRegTracker.changeCapabilities(capabilitiesToEnable, capabilitiesToDisable);
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            callApp.getUtInterface().changeCapabilities(capabilitiesToEnable, capabilitiesToDisable);
        }
        this.mLocalLog.log("changeEnabledCapabilities: " + capabilitiesToEnable + ", " + capabilitiesToDisable);
    }

    public ImsCallProfile createCallProfile(int i, int i2) {
        if (!isReady()) {
            log("Service not ready - createCallProfile");
            return null;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.createCallProfile(i, i2);
        }
        return null;
    }

    public ImsCallSessionImplBase createCallSession(ImsCallProfile imsCallProfile) {
        if (!isReady()) {
            log("Service not ready - createCallSession");
            return null;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.createCallSession(imsCallProfile);
        }
        return null;
    }

    public int shouldProcessCall(String[] strArr) {
        return super.shouldProcessCall(strArr);
    }

    public ImsUtImplBase getUt() {
        if (!isReady()) {
            log("Service not ready - getUtInterface");
            return null;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.getUtInterface();
        }
        return null;
    }

    public ImsEcbmImplBase getEcbm() {
        if (!isReady()) {
            log("Service not ready - getEcbmInterface");
            return null;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.getEcbmInterface();
        }
        return null;
    }

    public ImsMultiEndpointImplBase getMultiEndpoint() {
        if (!isReady()) {
            log("Service not ready - getMultiEndpointInterface");
            return super.getMultiEndpoint();
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.getMultiEndpointInterface();
        }
        return null;
    }

    public void setUiTtyMode(int i, Message message) {
        log("setUiTtyMode :: ttyMode=" + i);
        this.mMmTelFeatureRegistry.setTtyMode(i);
        if (!isReady()) {
            log("Service not ready - setUiTtyMode");
            return;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            callApp.setTtyMode(i);
        }
    }

    public ImsSmsImplBase getSmsImplementation() {
        if (!isReady()) {
            log("Service not ready - getSmsImplementation");
            return null;
        }
        ImsCallApp callApp = getCallApp();
        if (callApp != null) {
            return callApp.getSmsInterface();
        }
        return null;
    }

    public void onFeatureRemoved() {
        if (!isReady()) {
            log("Service not ready - onFeatureRemoved");
            return;
        }
        logi("onFeatureRemoved");
        this.mLocalLog.log("onFeatureRemoved");
        int phoneId = this.mImsContext.getPhoneId();
        ImsServiceManager imsServiceManager = ImsServiceManager.getDefault();
        ImsCallApp callApp = imsServiceManager.getCallApp(phoneId);
        this.mServiceRegistry.setMmTelFeature(null);
        if (callApp != null) {
            imsServiceManager.destroyCallApp(phoneId);
            logi("MmTel - phoneId=" + phoneId + ", appCount=" + imsServiceManager.getCallAppCount());
        }
    }

    public void onFeatureReady() {
        logi("onFeatureReady");
        this.mLocalLog.log("onFeatureReady");
        ImsCallApp callApp = ImsServiceManager.getDefault().getCallApp(this.mImsContext.getPhoneId());
        if (!isReady() || callApp == null) {
            createCallApp();
        }
        this.mServiceRegistry.setMmTelFeature(this);
    }

    public void setTerminalBasedCallWaitingStatus(boolean z) {
        this.mMmTelFeatureRegistry.setTerminalBasedCallWaitingStatus(z);
    }

    public void notifySrvccStarted(Consumer consumer) {
        this.mMmTelFeatureRegistry.setSrvccState(0);
        consumer.accept(getCallApp().getCallManager().getSrvccCalls());
    }

    public void notifySrvccCompleted() {
        this.mMmTelFeatureRegistry.setSrvccState(1);
    }

    public void notifySrvccFailed() {
        this.mMmTelFeatureRegistry.setSrvccState(2);
    }

    public void notifySrvccCanceled() {
        this.mMmTelFeatureRegistry.setSrvccState(3);
    }

    public void setMediaThreshold(int i, MediaThreshold mediaThreshold) {
        logi("setMediaThreshold=" + mediaThreshold);
        this.mServiceRegistry.getMmTelMediaRegistry().setMediaThreshold(i, mediaThreshold);
    }

    public void clearMediaThreshold(int i) {
        logi("clearMediaThreshold=" + i);
        this.mServiceRegistry.getMmTelMediaRegistry().setMediaThreshold(i, null);
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("MmTelFeature:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("featureState=" + ((String) STATE_TO_STRING.get(Integer.valueOf(getFeatureState()))));
        indentingPrintWriter.println("Most recent logs:");
        indentingPrintWriter.increaseIndent();
        this.mLocalLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.decreaseIndent();
    }

    protected ImsCallApp createCallApp() {
        return ImsServiceManager.getDefault().createCallApp(this.mImsContext, this.mFeatureCapabilityListener, this.mCallListener);
    }

    protected ImsCallApp getCallApp() {
        return ImsServiceManager.getDefault().getCallApp(this.mImsContext.getPhoneId());
    }

    private boolean isReady() {
        boolean z;
        synchronized (this) {
            z = this.mReady;
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postAndRunTask(Runnable runnable) {
        this.mImsContext.getExecutor().execute(runnable);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    public IMmTelFeatureCapabilityListener getMmTelFeatureCapabilityListener() {
        return this.mFeatureCapabilityListener;
    }

    class MmTelFeatureCapabilityListener implements IMmTelFeatureCapabilityListener {
        private MmTelFeatureCapabilityListener() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.base.IMmTelFeatureCapabilityListener
        public void onFeatureCapabilityChanged(MmTelFeature.MmTelCapabilities mmTelCapabilities) {
            postAndNotifyCapabilities(mmTelCapabilities, "Direct");
            if (ImsMmTelService.this.mRegTracker == null || !ImsMmTelService.this.mRegTracker.isRegistered()) {
                return;
            }
            postAndNotifyCapabilities(mmTelCapabilities, "Correction");
        }

        private void postAndNotifyCapabilities(final MmTelFeature.MmTelCapabilities mmTelCapabilities, final String str) {
            ImsMmTelService.this.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsMmTelService$MmTelFeatureCapabilityListener$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$postAndNotifyCapabilities$0(str, mmTelCapabilities);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$postAndNotifyCapabilities$0(String str, MmTelFeature.MmTelCapabilities mmTelCapabilities) {
            try {
                ImsMmTelService.logi("onFeatureCapabilityChanged (" + str + ") :: phoneId=" + ImsMmTelService.this.mImsContext.getPhoneId() + ", " + mmTelCapabilities.toString());
                ImsMmTelService.this.notifyCapabilitiesStatusChanged(mmTelCapabilities);
            } catch (IllegalStateException e) {
                ImsMmTelService.loge("onFeatureCapabilityChanged Exception: " + e.toString());
            }
        }
    }

    public class MmTelCallListener implements IMmTelCallListener {
        protected MmTelCallListener() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener
        public void onIncomingCallReceived(ImsCallSessionImplBase imsCallSessionImplBase) {
            final ImsCallSessionImpl imsCallSessionImpl = (ImsCallSessionImpl) imsCallSessionImplBase;
            if (imsCallSessionImpl == null) {
                IntProgression$$ExternalSyntheticBUOutline0.m("ImsCallSessionImplBase is null");
                return;
            }
            ImsCallApp callApp = ImsMmTelService.this.getCallApp();
            if (callApp == null) {
                IntProgression$$ExternalSyntheticBUOutline0.m("ImsCallApp is null");
                return;
            }
            callApp.takeCallSession(imsCallSessionImpl);
            final Bundle bundle = new Bundle();
            if ("true".equals(imsCallSessionImplBase.getProperty("ussd"))) {
                bundle.putBoolean("android.telephony.ims.feature.extra.IS_USSD", true);
            }
            Handler defaultHandler = ImsMmTelService.this.mImsContext.getDefaultHandler();
            Objects.requireNonNull(defaultHandler);
            ConcurrencyHelpers$$ExternalSyntheticLambda0 concurrencyHelpers$$ExternalSyntheticLambda0 = new ConcurrencyHelpers$$ExternalSyntheticLambda0(defaultHandler);
            Handler callHandler = imsCallSessionImpl.getCallHandler();
            Objects.requireNonNull(callHandler);
            CompletableFuture.supplyAsync(new Supplier() { // from class: com.android.imsstack.imsservice.mmtel.ImsMmTelService$MmTelCallListener$$ExternalSyntheticLambda0
                @Override // java.util.function.Supplier
                public final Object get() {
                    return this.f$0.lambda$onIncomingCallReceived$0(imsCallSessionImpl, bundle);
                }
            }, concurrencyHelpers$$ExternalSyntheticLambda0).whenCompleteAsync(new BiConsumer() { // from class: com.android.imsstack.imsservice.mmtel.ImsMmTelService$MmTelCallListener$$ExternalSyntheticLambda1
                @Override // java.util.function.BiConsumer
                public final void accept(Object obj, Object obj2) {
                    imsCallSessionImpl.onIncomingcallNotified(((Throwable) obj2) == null && ((ImsCallSessionListener) obj) != null);
                }
            }, (Executor) new ConcurrencyHelpers$$ExternalSyntheticLambda0(callHandler));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ ImsCallSessionListener lambda$onIncomingCallReceived$0(ImsCallSessionImpl imsCallSessionImpl, Bundle bundle) {
            return ImsMmTelService.this.notifyIncomingCall(imsCallSessionImpl, imsCallSessionImpl.getCallId(), bundle);
        }

        @Override // com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener
        public void onImsExternalCallStateChanged(List list) {
            ImsCallApp callApp = ImsMmTelService.this.getCallApp();
            ImsMultiEndpointImpl multiEndpointInterface = callApp != null ? callApp.getMultiEndpointInterface() : null;
            if (multiEndpointInterface != null) {
                multiEndpointInterface.updateDialogState(list);
            }
        }
    }
}
