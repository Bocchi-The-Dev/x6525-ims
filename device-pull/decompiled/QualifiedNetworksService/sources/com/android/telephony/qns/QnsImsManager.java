package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PersistableBundle;
import android.os.SystemProperties;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsException;
import android.telephony.ims.ImsManager;
import android.telephony.ims.ImsMmTelManager;
import android.telephony.ims.ImsRcsManager;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsRegistrationAttributes;
import android.telephony.ims.ImsStateCallback;
import android.telephony.ims.ProvisioningManager;
import android.telephony.ims.RegistrationManager;
import android.telephony.ims.SipDelegateManager;
import android.telephony.ims.SipDialogState;
import android.telephony.ims.SipDialogStateCallback;
import android.util.Log;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
class QnsImsManager {
    private CarrierConfigManager mConfigManager;
    private final Context mContext;
    private final Executor mExecutor;
    private final Handler mHandler;
    private final HandlerThread mHandlerThread;
    private ImsManager mImsManager;
    private ImsMmTelManager mImsMmTelManager;
    private ImsRcsManager mImsRcsManager;
    private final String mLogTag;
    final QnsRegistrantList mMmTelImsRegistrationListener;
    final QnsRegistrantList mMmTelImsStateListener;
    QnsImsStateCallback mMmTelStateCallback;
    QnsImsRegistrationCallback mMmtelImsRegistrationCallback;
    private boolean mQnsImsManagerInitialized;
    QnsImsRegistrationCallback mRcsImsRegistrationCallback;
    final QnsRegistrantList mRcsImsRegistrationListener;
    final QnsRegistrantList mRcsImsStateListener;
    QnsSipDialogStateCallback mRcsSipDialogSessionStateCallback;
    final QnsRegistrantList mRcsSipDialogSessionStateListener;
    QnsImsStateCallback mRcsStateCallback;
    private SipDelegateManager mSipDelegateManager;
    private final int mSlotId;
    private int mSubId = -1;
    private final SubscriptionManager mSubscriptionManager;
    final SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionsChangeListener;

    QnsImsManager(Context context, int i) {
        this.mSlotId = i;
        String str = QnsImsManager.class.getSimpleName() + "_" + i;
        this.mLogTag = str;
        this.mContext = context;
        this.mExecutor = new QnsImsManagerExecutor();
        HandlerThread handlerThread = new HandlerThread(str);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        Handler handler = new Handler(handlerThread.getLooper());
        this.mHandler = handler;
        this.mMmTelImsStateListener = new QnsRegistrantList();
        this.mRcsImsStateListener = new QnsRegistrantList();
        this.mMmTelImsRegistrationListener = new QnsRegistrantList();
        this.mRcsImsRegistrationListener = new QnsRegistrantList();
        this.mRcsSipDialogSessionStateListener = new QnsRegistrantList();
        initQnsImsManager();
        SubscriptionManager subscriptionManager = (SubscriptionManager) context.getSystemService(SubscriptionManager.class);
        this.mSubscriptionManager = subscriptionManager;
        QnsSubscriptionsChangedListener qnsSubscriptionsChangedListener = new QnsSubscriptionsChangedListener();
        this.mSubscriptionsChangeListener = qnsSubscriptionsChangedListener;
        if (subscriptionManager != null) {
            subscriptionManager.addOnSubscriptionsChangedListener(new QnsUtils.QnsExecutor(handler), qnsSubscriptionsChangedListener);
        }
    }

    class QnsSubscriptionsChangedListener extends SubscriptionManager.OnSubscriptionsChangedListener {
        QnsSubscriptionsChangedListener() {
        }

        @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
        public void onSubscriptionsChanged() {
            int subId = QnsUtils.getSubId(QnsImsManager.this.mContext, QnsImsManager.this.mSlotId);
            if (subId != QnsImsManager.this.mSubId) {
                QnsImsManager.this.mSubId = subId;
                int i = QnsImsManager.this.mSubId;
                QnsImsManager qnsImsManager = QnsImsManager.this;
                if (i == -1) {
                    qnsImsManager.clearQnsImsManager();
                } else {
                    qnsImsManager.clearQnsImsManager();
                    QnsImsManager.this.initQnsImsManager();
                }
            }
        }
    }

    protected synchronized void initQnsImsManager() {
        if (this.mQnsImsManagerInitialized) {
            return;
        }
        log("initQnsImsManager.");
        if (this.mConfigManager == null) {
            CarrierConfigManager carrierConfigManager = (CarrierConfigManager) this.mContext.getSystemService(CarrierConfigManager.class);
            this.mConfigManager = carrierConfigManager;
            if (carrierConfigManager == null) {
                loge("initQnsImsManager: couldn't initialize. failed to get CarrierConfigManager.");
                clearQnsImsManager();
                return;
            }
        }
        if (this.mImsManager == null) {
            ImsManager imsManager = (ImsManager) this.mContext.getSystemService(ImsManager.class);
            this.mImsManager = imsManager;
            if (imsManager == null) {
                loge("initQnsImsManager: couldn't initialize. failed to get ImsManager.");
                clearQnsImsManager();
                return;
            }
        }
        int subId = getSubId();
        if (SubscriptionManager.isValidSubscriptionId(subId)) {
            ImsMmTelManager imsMmTelManager = this.mImsManager.getImsMmTelManager(subId);
            this.mImsMmTelManager = imsMmTelManager;
            if (imsMmTelManager == null) {
                loge("initQnsImsManager: couldn't initialize. failed to get ImsMmTelManager.");
                clearQnsImsManager();
                return;
            }
            ImsRcsManager imsRcsManager = this.mImsManager.getImsRcsManager(subId);
            this.mImsRcsManager = imsRcsManager;
            if (imsRcsManager == null) {
                loge("initQnsImsManager: couldn't initialize. failed to get ImsRcsManager.");
                clearQnsImsManager();
                return;
            }
            SipDelegateManager sipDelegateManager = this.mImsManager.getSipDelegateManager(subId);
            this.mSipDelegateManager = sipDelegateManager;
            if (sipDelegateManager == null) {
                loge("initQnsImsManager: couldn't initialize. failed to get mSipDelegateManager.");
                clearQnsImsManager();
                return;
            }
            this.mQnsImsManagerInitialized = true;
            startTrackingImsState(1);
            startTrackingImsState(2);
            startTrackingImsRegistration(1);
            startTrackingImsRegistration(2);
            startTrackingSipDialogSessionState(2);
        }
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0036  */
    /* JADX WARN: Code duplicated, block: B:18:0x0039 A[Catch: all -> 0x0024, TryCatch #1 {, blocks: (B:6:0x0008, B:8:0x000c, B:10:0x0010, B:15:0x0027, B:18:0x0039, B:20:0x003d, B:22:0x0041, B:25:0x0056), top: B:32:0x0008, inners: #0, #2 }] */
    protected synchronized void startTrackingImsState(int i) {
        if (i == 1) {
            if (this.mImsMmTelManager != null && this.mMmTelStateCallback == null) {
                try {
                    QnsImsStateCallback qnsImsStateCallback = new QnsImsStateCallback(i);
                    this.mImsMmTelManager.registerImsStateCallback(this.mExecutor, qnsImsStateCallback);
                    log("startTrackingImsState: registered ImsFeature.MMTEL State Callback.");
                    this.mMmTelStateCallback = qnsImsStateCallback;
                } catch (ImsException e) {
                    loge("startTrackingImsState: couldn't register MMTEL state callback, " + e);
                }
                if (i == 2) {
                    QnsImsStateCallback qnsImsStateCallback2 = new QnsImsStateCallback(i);
                    this.mImsRcsManager.registerImsStateCallback(this.mExecutor, qnsImsStateCallback2);
                    log("startTrackingImsState: registered ImsFeature.RCS State Callback.");
                    this.mRcsStateCallback = qnsImsStateCallback2;
                }
            } else if (i == 2 && this.mImsRcsManager != null && this.mRcsStateCallback == null) {
                try {
                    QnsImsStateCallback qnsImsStateCallback3 = new QnsImsStateCallback(i);
                    this.mImsRcsManager.registerImsStateCallback(this.mExecutor, qnsImsStateCallback3);
                    log("startTrackingImsState: registered ImsFeature.RCS State Callback.");
                    this.mRcsStateCallback = qnsImsStateCallback3;
                } catch (ImsException e2) {
                    loge("startTrackingImsState: couldn't register RCS state callback, " + e2);
                }
            }
        } else if (i == 2) {
            QnsImsStateCallback qnsImsStateCallback4 = new QnsImsStateCallback(i);
            this.mImsRcsManager.registerImsStateCallback(this.mExecutor, qnsImsStateCallback4);
            log("startTrackingImsState: registered ImsFeature.RCS State Callback.");
            this.mRcsStateCallback = qnsImsStateCallback4;
        }
        throw th;
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0036  */
    /* JADX WARN: Code duplicated, block: B:18:0x0039 A[Catch: all -> 0x0024, TryCatch #1 {, blocks: (B:6:0x0008, B:8:0x000c, B:10:0x0010, B:15:0x0027, B:18:0x0039, B:20:0x003d, B:22:0x0041, B:25:0x0056), top: B:32:0x0008, inners: #0, #2 }] */
    protected synchronized void startTrackingImsRegistration(int i) {
        if (i == 1) {
            if (this.mImsMmTelManager != null && this.mMmtelImsRegistrationCallback == null) {
                try {
                    QnsImsRegistrationCallback qnsImsRegistrationCallback = new QnsImsRegistrationCallback(i);
                    this.mImsMmTelManager.registerImsRegistrationCallback(this.mExecutor, qnsImsRegistrationCallback);
                    log("startTrackingImsRegistration: registered MMTEL registration callback");
                    this.mMmtelImsRegistrationCallback = qnsImsRegistrationCallback;
                } catch (ImsException e) {
                    loge("registerImsRegistrationCallback: couldn't register MMTEL callback, " + e);
                }
                if (i == 2) {
                    QnsImsRegistrationCallback qnsImsRegistrationCallback2 = new QnsImsRegistrationCallback(i);
                    this.mImsRcsManager.registerImsRegistrationCallback(this.mExecutor, qnsImsRegistrationCallback2);
                    log("startTrackingImsRegistration: registered RCS registration callback");
                    this.mRcsImsRegistrationCallback = qnsImsRegistrationCallback2;
                }
            } else if (i == 2 && this.mImsRcsManager != null && this.mRcsImsRegistrationCallback == null) {
                try {
                    QnsImsRegistrationCallback qnsImsRegistrationCallback3 = new QnsImsRegistrationCallback(i);
                    this.mImsRcsManager.registerImsRegistrationCallback(this.mExecutor, qnsImsRegistrationCallback3);
                    log("startTrackingImsRegistration: registered RCS registration callback");
                    this.mRcsImsRegistrationCallback = qnsImsRegistrationCallback3;
                } catch (ImsException e2) {
                    loge("startTrackingImsRegistration: couldn't register RCS callback, " + e2);
                }
            }
        } else if (i == 2) {
            QnsImsRegistrationCallback qnsImsRegistrationCallback4 = new QnsImsRegistrationCallback(i);
            this.mImsRcsManager.registerImsRegistrationCallback(this.mExecutor, qnsImsRegistrationCallback4);
            log("startTrackingImsRegistration: registered RCS registration callback");
            this.mRcsImsRegistrationCallback = qnsImsRegistrationCallback4;
        }
        throw th;
    }

    protected synchronized void startTrackingSipDialogSessionState(int i) {
        QnsImsStateCallback qnsImsStateCallback;
        if (i == 2) {
            if (this.mImsRcsManager != null && (qnsImsStateCallback = this.mRcsStateCallback) != null && qnsImsStateCallback.isImsAvailable() && this.mRcsSipDialogSessionStateCallback == null) {
                try {
                    QnsSipDialogStateCallback qnsSipDialogStateCallback = new QnsSipDialogStateCallback();
                    this.mSipDelegateManager.registerSipDialogStateCallback(this.mExecutor, qnsSipDialogStateCallback);
                    log("startTrackingSipDialogSessionState: registered SipDialogState callback.");
                    this.mRcsSipDialogSessionStateCallback = qnsSipDialogStateCallback;
                } catch (ImsException e) {
                    loge("startTrackingSipDialogSessionState: couldn't register callback, " + e);
                } catch (UnsupportedOperationException e2) {
                    loge("registerSipDialogStateCallback: couldn't register callback, " + e2);
                }
            }
        }
    }

    protected synchronized void stopTrackingImsState(int i) {
        QnsImsStateCallback qnsImsStateCallback;
        ImsRcsManager imsRcsManager;
        QnsImsStateCallback qnsImsStateCallback2;
        if (i == 1) {
            ImsMmTelManager imsMmTelManager = this.mImsMmTelManager;
            if (imsMmTelManager != null && (qnsImsStateCallback = this.mMmTelStateCallback) != null) {
                try {
                    imsMmTelManager.unregisterImsStateCallback(qnsImsStateCallback);
                } catch (Exception unused) {
                }
            }
            if (i == 2 && (imsRcsManager = this.mImsRcsManager) != null && (qnsImsStateCallback2 = this.mRcsStateCallback) != null) {
                try {
                    imsRcsManager.unregisterImsStateCallback(qnsImsStateCallback2);
                } catch (Exception unused2) {
                }
            }
        } else if (i == 2) {
            imsRcsManager.unregisterImsStateCallback(qnsImsStateCallback2);
        }
        throw th;
    }

    protected synchronized void stopTrackingImsRegistration(int i) {
        QnsImsRegistrationCallback qnsImsRegistrationCallback;
        ImsRcsManager imsRcsManager;
        QnsImsRegistrationCallback qnsImsRegistrationCallback2;
        if (i == 1) {
            ImsMmTelManager imsMmTelManager = this.mImsMmTelManager;
            if (imsMmTelManager != null && (qnsImsRegistrationCallback = this.mMmtelImsRegistrationCallback) != null) {
                try {
                    imsMmTelManager.unregisterImsRegistrationCallback(qnsImsRegistrationCallback);
                } catch (Exception unused) {
                }
            }
            if (i == 2 && (imsRcsManager = this.mImsRcsManager) != null && (qnsImsRegistrationCallback2 = this.mRcsImsRegistrationCallback) != null) {
                try {
                    imsRcsManager.unregisterImsRegistrationCallback(qnsImsRegistrationCallback2);
                } catch (Exception unused2) {
                }
            }
        } else if (i == 2) {
            imsRcsManager.unregisterImsRegistrationCallback(qnsImsRegistrationCallback2);
        }
        throw th;
    }

    protected synchronized void stopTrackingSipDialogSessionState(int i) {
        QnsSipDialogStateCallback qnsSipDialogStateCallback;
        if (i == 2) {
            SipDelegateManager sipDelegateManager = this.mSipDelegateManager;
            if (sipDelegateManager != null && (qnsSipDialogStateCallback = this.mRcsSipDialogSessionStateCallback) != null) {
                try {
                    sipDelegateManager.unregisterSipDialogStateCallback(qnsSipDialogStateCallback);
                } catch (Exception unused) {
                }
            }
        }
    }

    protected synchronized void clearQnsImsManager() {
        log("clearQnsImsManager");
        stopTrackingImsState(1);
        stopTrackingImsState(2);
        stopTrackingImsRegistration(1);
        stopTrackingImsRegistration(2);
        stopTrackingSipDialogSessionState(2);
        this.mImsManager = null;
        this.mImsMmTelManager = null;
        this.mImsRcsManager = null;
        this.mSipDelegateManager = null;
        this.mMmTelStateCallback = null;
        this.mMmtelImsRegistrationCallback = null;
        this.mRcsStateCallback = null;
        this.mRcsImsRegistrationCallback = null;
        this.mRcsSipDialogSessionStateCallback = null;
        this.mQnsImsManagerInitialized = false;
    }

    protected synchronized void close() {
        try {
            SubscriptionManager subscriptionManager = this.mSubscriptionManager;
            if (subscriptionManager != null) {
                subscriptionManager.removeOnSubscriptionsChangedListener(this.mSubscriptionsChangeListener);
            }
            this.mHandlerThread.quitSafely();
            clearQnsImsManager();
            this.mMmTelImsStateListener.removeAll();
            this.mRcsImsStateListener.removeAll();
            this.mMmTelImsRegistrationListener.removeAll();
            this.mRcsImsRegistrationListener.removeAll();
            this.mRcsSipDialogSessionStateListener.removeAll();
        } catch (Throwable th) {
            throw th;
        }
    }

    int getSlotIndex() {
        return this.mSlotId;
    }

    private synchronized ImsMmTelManager getImsMmTelManagerOrThrowExceptionIfNotReady() {
        ImsMmTelManager imsMmTelManager;
        initQnsImsManager();
        if (this.mImsManager == null || (imsMmTelManager = this.mImsMmTelManager) == null || this.mMmTelStateCallback == null) {
            throw new ImsException("IMS service is down.", 106);
        }
        return imsMmTelManager;
    }

    private boolean getBooleanCarrierConfig(String str) {
        CarrierConfigManager carrierConfigManager = this.mConfigManager;
        PersistableBundle configForSubId = carrierConfigManager != null ? carrierConfigManager.getConfigForSubId(getSubId()) : null;
        if (configForSubId != null) {
            return configForSubId.getBoolean(str);
        }
        return CarrierConfigManager.getDefaultConfig().getBoolean(str);
    }

    private int getIntCarrierConfig(String str) {
        CarrierConfigManager carrierConfigManager = this.mConfigManager;
        PersistableBundle configForSubId = carrierConfigManager != null ? carrierConfigManager.getConfigForSubId(getSubId()) : null;
        if (configForSubId != null) {
            return configForSubId.getInt(str);
        }
        return CarrierConfigManager.getDefaultConfig().getInt(str);
    }

    private boolean isCrossSimCallingEnabledByUser() {
        boolean zIsCrossSimCallingEnabled;
        try {
            zIsCrossSimCallingEnabled = getImsMmTelManagerOrThrowExceptionIfNotReady().isCrossSimCallingEnabled();
        } catch (Exception unused) {
            zIsCrossSimCallingEnabled = false;
        }
        log("isCrossSimCallingEnabledByUser:" + zIsCrossSimCallingEnabled);
        return zIsCrossSimCallingEnabled;
    }

    private boolean isGbaValid() {
        boolean z = true;
        if (getBooleanCarrierConfig("carrier_ims_gba_required_bool")) {
            TelephonyManager telephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
            if (telephonyManager == null) {
                loge("isGbaValid: TelephonyManager is null, returning false.");
                return false;
            }
            String isimIst = telephonyManager.createForSubscriptionId(getSubId()).getIsimIst();
            if (isimIst == null) {
                loge("isGbaValid - ISF is NULL");
                return true;
            }
            z = isimIst.length() > 1 && (((byte) isimIst.charAt(1)) & 2) != 0;
            log("isGbaValid - GBA capable=" + z + ", ISF=" + isimIst);
        }
        return z;
    }

    private boolean isCrossSimEnabledByPlatform() {
        if (isWfcEnabledByPlatform()) {
            return getBooleanCarrierConfig("carrier_cross_sim_ims_available_bool");
        }
        return false;
    }

    private boolean isVolteProvisionedOnDevice() {
        if (isMmTelProvisioningRequired(0)) {
            return isVolteProvisioned();
        }
        return true;
    }

    private boolean isVolteProvisioned() {
        return getImsProvisionedBoolNoException(0);
    }

    private boolean isWfcProvisioned() {
        return getImsProvisionedBoolNoException(1);
    }

    private boolean isMmTelProvisioningRequired(int i) {
        boolean zIsProvisioningRequiredForCapability = false;
        if (!SubscriptionManager.isValidSubscriptionId(getSubId())) {
            return false;
        }
        try {
            zIsProvisioningRequiredForCapability = ProvisioningManager.createForSubscriptionId(getSubId()).isProvisioningRequiredForCapability(1, i);
        } catch (RuntimeException e) {
            loge("isMmTelProvisioningRequired, tech:" + i + ". e:" + e);
        }
        log("isMmTelProvisioningRequired " + zIsProvisioningRequiredForCapability + " for tech:" + i);
        return zIsProvisioningRequiredForCapability;
    }

    private boolean getImsProvisionedBoolNoException(int i) {
        boolean provisioningStatusForCapability = false;
        if (!SubscriptionManager.isValidSubscriptionId(getSubId())) {
            return false;
        }
        try {
            provisioningStatusForCapability = ProvisioningManager.createForSubscriptionId(getSubId()).getProvisioningStatusForCapability(1, i);
        } catch (RuntimeException e) {
            loge("getImsProvisionedBoolNoException, tech:" + i + ". e:" + e);
        }
        log("getImsProvisionedBoolNoException " + provisioningStatusForCapability + " for tech:" + i);
        return provisioningStatusForCapability;
    }

    private int getSubId() {
        return QnsUtils.getSubId(this.mContext, this.mSlotId);
    }

    class QnsImsManagerExecutor implements Executor {
        private Executor mExecutor;

        private QnsImsManagerExecutor() {
        }

        @Override // java.util.concurrent.Executor
        public void execute(Runnable runnable) {
            startExecutorIfNeeded();
            this.mExecutor.execute(runnable);
        }

        private synchronized void startExecutorIfNeeded() {
            if (this.mExecutor != null) {
                return;
            }
            this.mExecutor = Executors.newSingleThreadExecutor();
        }
    }

    class QnsImsStateCallback extends ImsStateCallback {
        boolean mImsAvailable;
        int mImsFeature;

        public boolean isImsAvailable() {
            return this.mImsAvailable;
        }

        QnsImsStateCallback(int i) {
            this.mImsFeature = i;
        }

        @Override // android.telephony.ims.ImsStateCallback
        public void onUnavailable(int i) {
            changeImsState(false);
        }

        @Override // android.telephony.ims.ImsStateCallback
        public void onAvailable() {
            changeImsState(true);
        }

        @Override // android.telephony.ims.ImsStateCallback
        public void onError() {
            changeImsState(false);
        }

        private void changeImsState(boolean z) {
            if (this.mImsAvailable != z) {
                this.mImsAvailable = z;
                QnsImsManager.this.onImsStateChanged(this.mImsFeature, z);
            }
        }
    }

    class ImsState {
        private final boolean mImsAvailable;

        ImsState(boolean z) {
            this.mImsAvailable = z;
        }

        boolean isImsAvailable() {
            return this.mImsAvailable;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onImsStateChanged(int i, boolean z) {
        if (i == 1) {
            log("onImsStateChanged ImsFeature.MMTEL:" + z);
        }
        if (i == 2) {
            log("onImsStateChanged ImsFeature.RCS:" + z);
        }
        if (z) {
            startTrackingImsRegistration(i);
            if (i == 2) {
                startTrackingSipDialogSessionState(i);
            }
        }
        notifyImsStateChanged(i, new ImsState(z));
    }

    void registerImsStateChanged(Handler handler, int i) {
        this.mMmTelImsStateListener.add(new QnsRegistrant(handler, i, null));
    }

    void unregisterImsStateChanged(Handler handler) {
        this.mMmTelImsStateListener.remove(handler);
    }

    protected void notifyImsStateChanged(int i, ImsState imsState) {
        if (i == 1) {
            this.mMmTelImsStateListener.notifyResult(imsState);
        } else if (i == 2) {
            this.mRcsImsStateListener.notifyResult(imsState);
        }
    }

    class StateConsumer extends Semaphore implements Consumer {
        private final AtomicInteger mValue;

        StateConsumer() {
            super(0);
            this.mValue = new AtomicInteger();
        }

        int getOrTimeOut() {
            if (tryAcquire(2000L, TimeUnit.MILLISECONDS)) {
                return this.mValue.get();
            }
            return 0;
        }

        @Override // java.util.function.Consumer
        public void accept(Integer num) {
            if (num != null) {
                this.mValue.set(num.intValue());
            }
            release();
        }
    }

    class QnsImsRegistrationCallback extends RegistrationManager.RegistrationCallback {
        int mImsFeature;
        ImsRegistrationState mImsRegistrationState = null;

        QnsImsRegistrationCallback(int i) {
            this.mImsFeature = i;
        }

        @Override // android.telephony.ims.RegistrationManager.RegistrationCallback
        public void onRegistered(ImsRegistrationAttributes imsRegistrationAttributes) {
            int transportType = imsRegistrationAttributes.getTransportType();
            QnsImsManager.this.log("on IMS registered on :" + QnsConstants.transportTypeToString(transportType));
            ImsRegistrationState imsRegistrationState = new ImsRegistrationState(2, transportType, null);
            this.mImsRegistrationState = imsRegistrationState;
            QnsImsManager.this.notifyImsRegistrationChangedEvent(this.mImsFeature, new ImsRegistrationState(imsRegistrationState));
        }

        @Override // android.telephony.ims.RegistrationManager.RegistrationCallback
        public void onTechnologyChangeFailed(int i, ImsReasonInfo imsReasonInfo) {
            QnsImsManager.this.log("onTechnologyChangeFailed[" + QnsConstants.transportTypeToString(i) + "] " + imsReasonInfo.toString());
            ImsRegistrationState imsRegistrationState = new ImsRegistrationState(1, i, imsReasonInfo);
            this.mImsRegistrationState = imsRegistrationState;
            QnsImsManager.this.notifyImsRegistrationChangedEvent(this.mImsFeature, new ImsRegistrationState(imsRegistrationState));
        }

        @Override // android.telephony.ims.RegistrationManager.RegistrationCallback
        public void onUnregistered(ImsReasonInfo imsReasonInfo) {
            QnsImsManager.this.log("onUnregistered " + imsReasonInfo.toString());
            ImsRegistrationState imsRegistrationState = new ImsRegistrationState(0, -1, imsReasonInfo);
            this.mImsRegistrationState = imsRegistrationState;
            QnsImsManager.this.notifyImsRegistrationChangedEvent(this.mImsFeature, new ImsRegistrationState(imsRegistrationState));
        }
    }

    class QnsSipDialogStateCallback extends SipDialogStateCallback {
        boolean mIsActive;

        private QnsSipDialogStateCallback() {
        }

        public void onActiveSipDialogsChanged(List list) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                if (((SipDialogState) it.next()).getState() == 1) {
                    if (this.mIsActive) {
                        return;
                    }
                    this.mIsActive = true;
                    QnsImsManager.this.notifySipDialogSessionStateChanged(true);
                    return;
                }
            }
            if (this.mIsActive) {
                this.mIsActive = false;
                QnsImsManager.this.notifySipDialogSessionStateChanged(false);
            }
        }

        public void onError() {
            this.mIsActive = false;
            QnsImsManager.this.notifySipDialogSessionStateChanged(false);
        }
    }

    class ImsRegistrationState {
        private final int mEvent;
        private final ImsReasonInfo mReasonInfo;
        private final int mTransportType;

        ImsRegistrationState(int i, int i2, ImsReasonInfo imsReasonInfo) {
            this.mEvent = i;
            this.mTransportType = i2;
            this.mReasonInfo = imsReasonInfo;
        }

        ImsRegistrationState(ImsRegistrationState imsRegistrationState) {
            this.mEvent = imsRegistrationState.mEvent;
            this.mTransportType = imsRegistrationState.mTransportType;
            this.mReasonInfo = imsRegistrationState.mReasonInfo;
        }

        int getEvent() {
            return this.mEvent;
        }

        int getTransportType() {
            return this.mTransportType;
        }

        ImsReasonInfo getReasonInfo() {
            return this.mReasonInfo;
        }

        public String toString() {
            String string = getReasonInfo() == null ? "null" : this.mReasonInfo.toString();
            String string2 = Integer.toString(this.mEvent);
            int i = this.mEvent;
            if (i == 0) {
                string2 = "IMS_UNREGISTERED";
            } else if (i == 1) {
                string2 = "IMS_ACCESS_NETWORK_CHANGE_FAILED";
            } else if (i == 2) {
                string2 = "IMS_REGISTERED";
            }
            return "ImsRegistrationState[" + QnsConstants.transportTypeToString(this.mTransportType) + "] Event:" + string2 + " reason:" + string;
        }
    }

    boolean isImsRegistered(int i) {
        ImsRegistrationState imsRegistrationState;
        QnsImsRegistrationCallback qnsImsRegistrationCallback = this.mMmtelImsRegistrationCallback;
        return qnsImsRegistrationCallback != null && (imsRegistrationState = qnsImsRegistrationCallback.mImsRegistrationState) != null && imsRegistrationState.getTransportType() == i && imsRegistrationState.getEvent() == 2;
    }

    void registerImsRegistrationStatusChanged(Handler handler, int i) {
        this.mMmTelImsRegistrationListener.add(new QnsRegistrant(handler, i, null));
    }

    void unregisterImsRegistrationStatusChanged(Handler handler) {
        this.mMmTelImsRegistrationListener.remove(handler);
    }

    protected void notifyImsRegistrationChangedEvent(int i, ImsRegistrationState imsRegistrationState) {
        if (i == 1) {
            this.mMmTelImsRegistrationListener.notifyResult(imsRegistrationState);
        } else if (i == 2) {
            this.mRcsImsRegistrationListener.notifyResult(imsRegistrationState);
        }
    }

    void registerSipDialogSessionStateChanged(Handler handler, int i) {
        this.mRcsSipDialogSessionStateListener.add(new QnsRegistrant(handler, i, null));
    }

    void unregisterSipDialogSessionStateChanged(Handler handler) {
        this.mRcsSipDialogSessionStateListener.remove(handler);
    }

    protected void notifySipDialogSessionStateChanged(boolean z) {
        this.mRcsSipDialogSessionStateListener.notifyResult(Boolean.valueOf(z));
    }

    private static boolean isImsSupportedOnDevice(Context context) {
        return context.getPackageManager().hasSystemFeature("android.hardware.telephony.ims");
    }

    int getImsServiceState() throws ImsException {
        if (!isImsSupportedOnDevice(this.mContext)) {
            throw new ImsException("IMS not supported on device.", 150);
        }
        ImsMmTelManager imsMmTelManagerOrThrowExceptionIfNotReady = getImsMmTelManagerOrThrowExceptionIfNotReady();
        StateConsumer stateConsumer = new StateConsumer();
        imsMmTelManagerOrThrowExceptionIfNotReady.getFeatureState(this.mExecutor, stateConsumer);
        int orTimeOut = stateConsumer.getOrTimeOut();
        log("getImsServiceState state:" + orTimeOut);
        return orTimeOut;
    }

    boolean isWfcEnabledByPlatform() {
        if (SystemProperties.getInt("persist.dbg.wfc_avail_ovr" + this.mSlotId, -1) == 1 || SystemProperties.getInt("persist.dbg.wfc_avail_ovr", -1) == 1) {
            return true;
        }
        return this.mContext.getResources().getBoolean(android.R.bool.config_dockedStackDividerFreeSnapMode) && getBooleanCarrierConfig("carrier_wfc_ims_available_bool") && isGbaValid();
    }

    boolean isWfcEnabledByUser() {
        boolean booleanCarrierConfig;
        try {
            booleanCarrierConfig = getImsMmTelManagerOrThrowExceptionIfNotReady().isVoWiFiSettingEnabled();
        } catch (Exception unused) {
            booleanCarrierConfig = getBooleanCarrierConfig("carrier_default_wfc_ims_enabled_bool");
        }
        log("isWfcEnabledByUser:" + booleanCarrierConfig);
        return booleanCarrierConfig;
    }

    boolean isWfcRoamingEnabledByUser() {
        boolean booleanCarrierConfig;
        try {
            booleanCarrierConfig = getImsMmTelManagerOrThrowExceptionIfNotReady().isVoWiFiRoamingSettingEnabled();
        } catch (Exception unused) {
            booleanCarrierConfig = getBooleanCarrierConfig("carrier_default_wfc_ims_roaming_enabled_bool");
        }
        log("isWfcRoamingEnabledByUser:" + booleanCarrierConfig);
        return booleanCarrierConfig;
    }

    boolean isCrossSimCallingEnabled() {
        boolean zIsCrossSimCallingEnabledByUser = isCrossSimCallingEnabledByUser();
        boolean zIsCrossSimEnabledByPlatform = isCrossSimEnabledByPlatform();
        boolean zIsWfcProvisionedOnDevice = isWfcProvisionedOnDevice();
        log("isCrossSimCallingEnabled: platformEnabled = " + zIsCrossSimEnabledByPlatform + ", provisioned = " + zIsWfcProvisionedOnDevice + ", userEnabled = " + zIsCrossSimCallingEnabledByUser);
        return zIsCrossSimCallingEnabledByUser && zIsCrossSimEnabledByPlatform && zIsWfcProvisionedOnDevice;
    }

    int getWfcMode(boolean z) {
        int intCarrierConfig;
        int intCarrierConfig2;
        if (!z) {
            try {
                intCarrierConfig = getImsMmTelManagerOrThrowExceptionIfNotReady().getVoWiFiModeSetting();
            } catch (Exception unused) {
                intCarrierConfig = getIntCarrierConfig("carrier_default_wfc_ims_mode_int");
            }
            log("getWfcMode:" + intCarrierConfig);
            return intCarrierConfig;
        }
        try {
            intCarrierConfig2 = getImsMmTelManagerOrThrowExceptionIfNotReady().getVoWiFiRoamingModeSetting();
        } catch (Exception unused2) {
            intCarrierConfig2 = getIntCarrierConfig("carrier_default_wfc_ims_roaming_mode_int");
        }
        log("getWfcMode(roaming):" + intCarrierConfig2);
        return intCarrierConfig2;
    }

    boolean isWfcProvisionedOnDevice() {
        if (getBooleanCarrierConfig("carrier_volte_override_wfc_provisioning_bool") && !isVolteProvisionedOnDevice()) {
            return false;
        }
        if (isMmTelProvisioningRequired(1)) {
            return isWfcProvisioned();
        }
        return true;
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    protected void loge(String str) {
        Log.e(this.mLogTag, str);
    }
}
