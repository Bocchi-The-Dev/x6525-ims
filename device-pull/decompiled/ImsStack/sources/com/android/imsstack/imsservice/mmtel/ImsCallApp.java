package com.android.imsstack.imsservice.mmtel;

import android.content.Context;
import android.telephony.ims.ImsCallProfile;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcStateUtils;
import com.android.imsstack.imsservice.base.ImsContext;
import com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener;
import com.android.imsstack.imsservice.mmtel.base.IMmTelFeatureCapabilityListener;
import com.android.imsstack.imsservice.mmtel.base.ImsApp;
import com.android.imsstack.imsservice.mmtel.base.TtyModeTracker;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsCallApp extends ImsApp {
    private final ImsCallContext mCallContext;
    private ImsCallManager mCallManager;
    private ImsEcbmImpl mEcbm;
    private ImsFeatureManager mFeatureManager;
    private boolean mInitCompleted;
    private final Object mLock;
    private ImsMultiEndpointImpl mMultiEndpoint;
    private final ImsRegistrationTracker mRegTracker;
    private ImsSmsImpl mSms;
    private ImsUtImpl mUt;

    public ImsCallApp(ImsContext imsContext, ImsRegistrationTracker imsRegistrationTracker, IMmTelFeatureCapabilityListener iMmTelFeatureCapabilityListener, IMmTelCallListener iMmTelCallListener) {
        super(imsContext.getPhoneId());
        this.mLock = new Object();
        this.mFeatureManager = null;
        this.mCallManager = null;
        this.mEcbm = null;
        this.mSms = null;
        this.mMultiEndpoint = null;
        this.mUt = null;
        this.mInitCompleted = false;
        ImsCallContext imsCallContext = new ImsCallContext(imsContext.getContext(), imsContext.getExecutor(), imsContext.getLooper(), this);
        this.mCallContext = imsCallContext;
        this.mRegTracker = imsRegistrationTracker;
        this.mFeatureManager = new ImsFeatureManager(imsCallContext, iMmTelFeatureCapabilityListener);
        this.mCallManager = new ImsCallManager(imsCallContext, imsCallContext.getMtcApp(), iMmTelCallListener);
        getUtInterface();
        this.mFeatureManager.setRegistrationTracker(imsRegistrationTracker);
        this.mFeatureManager.updateFeaturesOnServiceUpDown(true);
        this.mInitCompleted = true;
    }

    public ImsCallApp(int i, Context context, Executor executor, ImsRegistrationTracker imsRegistrationTracker, IMmTelFeatureCapabilityListener iMmTelFeatureCapabilityListener, IMmTelCallListener iMmTelCallListener, ImsCallContext imsCallContext, ImsCallManager imsCallManager, ImsFeatureManager imsFeatureManager) {
        super(i);
        this.mLock = new Object();
        this.mEcbm = null;
        this.mSms = null;
        this.mMultiEndpoint = null;
        this.mUt = null;
        this.mCallContext = imsCallContext;
        this.mRegTracker = imsRegistrationTracker;
        this.mFeatureManager = imsFeatureManager;
        this.mCallManager = imsCallManager;
        this.mInitCompleted = true;
    }

    public void close() {
        ImsApp.logi("close :: phoneId=" + getPhoneId());
        ImsEcbmImpl imsEcbmImpl = this.mEcbm;
        if (imsEcbmImpl != null) {
            imsEcbmImpl.dispose();
            this.mEcbm = null;
        }
        ImsSmsImpl imsSmsImpl = this.mSms;
        if (imsSmsImpl != null) {
            imsSmsImpl.dispose();
            this.mSms = null;
        }
        ImsMultiEndpointImpl imsMultiEndpointImpl = this.mMultiEndpoint;
        if (imsMultiEndpointImpl != null) {
            imsMultiEndpointImpl.dispose();
            this.mMultiEndpoint = null;
        }
        ImsUtImpl imsUtImpl = this.mUt;
        if (imsUtImpl != null) {
            try {
                imsUtImpl.dispose();
            } catch (Throwable th) {
                ImsLog.e("UtInterface Exception: " + th.toString());
            }
            this.mFeatureManager.setUtInterface(null);
            this.mUt = null;
        }
        ImsCallManager imsCallManager = this.mCallManager;
        if (imsCallManager != null) {
            imsCallManager.dispose();
            this.mCallManager = null;
        }
        ImsFeatureManager imsFeatureManager = this.mFeatureManager;
        if (imsFeatureManager != null) {
            imsFeatureManager.setRegistrationTracker(null);
            this.mFeatureManager.dispose();
            this.mFeatureManager = null;
        }
        this.mCallContext.dispose();
        this.mInitCompleted = false;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ImsApp
    public boolean isConnected(int i, int i2) {
        if (i != 1) {
            return false;
        }
        if (i2 <= 0) {
            return this.mRegTracker.isCallRegistered();
        }
        if (i2 == 1) {
            return this.mRegTracker.isCallVoiceAndVideoRegistered();
        }
        if (i2 == 2) {
            return this.mRegTracker.isCallVoiceRegistered() || this.mRegTracker.isCallVoiceAndVideoRegistered();
        }
        if (i2 == 3) {
            return this.mRegTracker.isCallVoiceAndVideoRegistered();
        }
        return (i2 == 4 || i2 == 5 || i2 == 6 || i2 == 7) && this.mRegTracker.isCallVideoRegistered();
    }

    public void onBinderDied() {
        ImsApp.logi("ImsCallApp :: onBinderDied");
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallApp.1
            @Override // java.lang.Runnable
            public void run() {
                if (ImsCallApp.this.mCallManager != null) {
                    ImsCallApp.this.mCallManager.closeAllSessions();
                }
            }
        });
        initializeImsStates(3);
    }

    public void bindCallApp() {
        synchronized (this.mLock) {
            try {
                if (this.mInitCompleted) {
                    ImsApp.logi("ImsCallApp - already binded; phoneId=" + getPhoneId());
                    this.mRegTracker.refreshCallRegistrationState();
                    return;
                }
                this.mRegTracker.refreshCallRegistrationState();
                ImsUtImpl imsUtImpl = this.mUt;
                if (imsUtImpl != null) {
                    imsUtImpl.init();
                }
                this.mCallContext.init();
                this.mCallManager.init();
                ImsEcbmImpl imsEcbmImpl = this.mEcbm;
                if (imsEcbmImpl != null) {
                    imsEcbmImpl.init();
                }
                ImsSmsImpl imsSmsImpl = this.mSms;
                if (imsSmsImpl != null) {
                    imsSmsImpl.init();
                }
                this.mFeatureManager.updateFeaturesOnServiceUpDown(true);
                this.mInitCompleted = true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void unbindCallApp() {
        synchronized (this.mLock) {
            try {
                if (!this.mInitCompleted) {
                    ImsApp.logi("ImsCallApp - already unbinded; phoneId=" + getPhoneId());
                    initializeImsStates(3);
                    return;
                }
                ImsEcbmImpl imsEcbmImpl = this.mEcbm;
                if (imsEcbmImpl != null) {
                    imsEcbmImpl.clear();
                }
                ImsSmsImpl imsSmsImpl = this.mSms;
                if (imsSmsImpl != null) {
                    imsSmsImpl.clear();
                }
                ImsUtImpl imsUtImpl = this.mUt;
                if (imsUtImpl != null) {
                    imsUtImpl.clear();
                }
                initializeImsStates(3);
                this.mFeatureManager.updateFeaturesOnServiceUpDown(false);
                this.mCallManager.clear();
                this.mCallContext.clear();
                this.mInitCompleted = false;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public ImsCallProfile createCallProfile(int i, int i2) {
        if (ImsCallUtils.isVoiceCall(i2)) {
            return createCallProfileForVoiceCall(i, i2);
        }
        if (ImsCallUtils.isVideoCall(i2)) {
            return createCallProfileForVideoCall(i, i2);
        }
        return ImsCallUtils.createCallProfile(i, i2, 0, -1, 0, -1, 0);
    }

    public ImsCallSessionImpl createCallSession(ImsCallProfile imsCallProfile) {
        return this.mCallManager.createSession(imsCallProfile);
    }

    public boolean takeCallSession(ImsCallSessionImpl imsCallSessionImpl) {
        return this.mCallManager.takeSession(imsCallSessionImpl);
    }

    public ImsCallManager getCallManager() {
        return this.mCallManager;
    }

    public ImsEcbmImpl getEcbmInterface() {
        if (this.mEcbm == null) {
            this.mEcbm = new ImsEcbmImpl();
        }
        return this.mEcbm;
    }

    public ImsSmsImpl getSmsInterface() {
        if (this.mSms == null) {
            this.mSms = new ImsSmsImpl(this.mCallContext);
        }
        return this.mSms;
    }

    public ImsMultiEndpointImpl getMultiEndpointInterface() {
        if (this.mMultiEndpoint == null) {
            this.mMultiEndpoint = new ImsMultiEndpointImpl(this.mCallContext);
        }
        return this.mMultiEndpoint;
    }

    public ImsUtImpl getUtInterface() {
        if (this.mUt == null) {
            ImsUtImpl imsUtImpl = new ImsUtImpl(this.mCallContext);
            this.mUt = imsUtImpl;
            this.mFeatureManager.setUtInterface(imsUtImpl.getUtInterface());
        }
        return this.mUt;
    }

    public void setTtyMode(int i) {
        TtyModeTracker ttyModeTracker = this.mCallContext.getTtyModeTracker();
        if (ttyModeTracker != null) {
            ttyModeTracker.setTtyMode(i);
        }
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("MmTel:");
        indentingPrintWriter.increaseIndent();
        MtcApp mtcApp = this.mCallContext.getMtcApp();
        if (mtcApp != null) {
            mtcApp.dump(indentingPrintWriter);
        }
        ImsSmsImpl imsSmsImpl = this.mSms;
        if (imsSmsImpl != null) {
            imsSmsImpl.dump(indentingPrintWriter);
        }
        indentingPrintWriter.decreaseIndent();
    }

    private ImsCallProfile createCallProfileForVideoCall(int i, int i2) {
        int audioHDQuality;
        int videoHDQuality;
        int videoDirectionFromCallType;
        int i3;
        int i4;
        int i5;
        if (i == 0 || i == 2 || this.mRegTracker.isCallVideoRegistered() || this.mRegTracker.isCallVoiceAndVideoRegistered()) {
            if (this.mCallContext.hasAccessBearerCapabilitiesForHDCall() || isAccessBearerUnknown()) {
                audioHDQuality = this.mCallContext.getAudioHDQuality();
                videoHDQuality = this.mCallContext.getVideoHDQuality();
            } else {
                audioHDQuality = this.mCallContext.getAudioHDQuality();
                videoHDQuality = 4;
            }
            i2 = getCallTypeByImsState(i, i2);
            videoDirectionFromCallType = ImsCallMediaUtils.getVideoDirectionFromCallType(i2);
            i3 = audioHDQuality;
            i4 = videoHDQuality;
            i5 = 3;
        } else {
            i3 = 0;
            i4 = 0;
            i5 = -1;
            videoDirectionFromCallType = -1;
        }
        return ImsCallUtils.createCallProfile(i, i2, i3, i5, i4, videoDirectionFromCallType);
    }

    private ImsCallProfile createCallProfileForVoiceCall(int i, int i2) {
        return ImsCallUtils.createCallProfile(i, getCallTypeByImsState(i, i2), (i != 0 ? !(i == 2 || ((this.mCallContext.hasAccessBearerCapabilitiesForHDCall() || isAccessBearerUnknown()) && (this.mRegTracker.isCallVoiceRegistered() || this.mRegTracker.isCallVoiceAndVideoRegistered()))) : !(this.mCallContext.hasAccessBearerCapabilitiesForHDCall() || isAccessBearerUnknown())) ? 0 : this.mCallContext.getAudioHDQuality(), 3, 0, -1);
    }

    private int getCallTypeByImsState(int i, int i2) {
        if (i2 == 1) {
            if (i == 2) {
                return 2;
            }
            if (this.mRegTracker.isCallVoiceRegistered() && !this.mRegTracker.isCallVoiceAndVideoRegistered()) {
                return 2;
            }
        } else if (i2 == 3) {
            if (i == 0) {
                if (hasAccessBearerCapabilitiesForNonHDCall()) {
                    return 4;
                }
            } else if (!this.mRegTracker.isCallVoiceAndVideoRegistered()) {
                return 4;
            }
        }
        return i2;
    }

    private boolean hasAccessBearerCapabilitiesForNonHDCall() {
        IDcNetWatcher dcNetWatcher = this.mCallContext.getDcNetWatcher();
        return dcNetWatcher != null && dcNetWatcher.is3G();
    }

    private boolean isAccessBearerUnknown() {
        IDcNetWatcher dcNetWatcher = this.mCallContext.getDcNetWatcher();
        return dcNetWatcher != null && dcNetWatcher.getNetworkType() == 0;
    }

    private void initializeImsStates(int i) {
        MtcStateUtils.initializeImsState(this.mCallContext.getContext(), DeviceConfig.isMultiSimEnabled() ? getPhoneId() : 0, i);
    }

    private void postAndRunTask(Runnable runnable) {
        this.mCallContext.getExecutor().execute(runnable);
    }
}
