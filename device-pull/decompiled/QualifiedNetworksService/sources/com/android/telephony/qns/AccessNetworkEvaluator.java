package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.data.ApnSetting;
import android.telephony.ims.ImsReasonInfo;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
class AccessNetworkEvaluator {
    protected QnsCallStatusTracker mCallStatusTracker;
    private int mCallType;
    protected CellularNetworkStatusTracker mCellularNetworkStatusTracker;
    protected QualityMonitor mCellularQualityMonitor;
    protected QnsCarrierConfigManager mConfigManager;
    protected final Context mContext;
    private int mCoverage;
    protected DataConnectionStatusTracker mDataConnectionStatusTracker;
    protected final Handler mHandler;
    private final HandlerThread mHandlerThread;
    protected IwlanNetworkStatusTracker mIwlanNetworkStatusTracker;
    private List mLastQualifiedAccessNetworkTypes;
    private final String mLogTag;
    private final int mNetCapability;
    protected QnsComponents mQnsComponents;
    protected QnsEventDispatcher mQnsEventDispatcher;
    protected QnsImsManager mQnsImsManager;
    protected QnsMetrics mQnsMetrics;
    protected QnsProvisioningListener mQnsProvisioningListener;
    protected QnsTelephonyListener mQnsTelephonyListener;
    private final RestrictManager mRestrictManager;
    protected final int mSlotIndex;
    private ThresholdListener mThresholdListener;
    protected WifiBackhaulMonitor mWifiBackhaulMonitor;
    protected QualityMonitor mWifiQualityMonitor;
    protected int mCellularAccessNetworkType = 0;
    protected boolean mCellularAvailable = false;
    protected boolean mIwlanAvailable = false;
    private boolean mIsCrossWfc = false;
    protected QnsRegistrantList mQualifiedNetworksChangedRegistrants = new QnsRegistrantList();
    private int mLatestAvailableCellularAccessNetwork = 0;
    private List mAccessNetworkSelectionPolicies = new ArrayList();
    private boolean mIsNotifiedLastQualifiedAccessNetworkTypes = false;
    private boolean mWfcPlatformEnabled = false;
    private boolean mSettingWfcEnabled = false;
    private int mSettingWfcMode = 1;
    private boolean mSettingWfcRoamingEnabled = false;
    private int mSettingWfcRoamingMode = 2;
    private boolean mAllowIwlanForWfcActivation = false;
    private Map mAnspPolicyMap = null;
    private boolean mInitialized = false;
    private boolean mIsRttCheckSuccess = false;
    private QnsProvisioningListener.QnsProvisioningInfo mLastProvisioningInfo = new QnsProvisioningListener.QnsProvisioningInfo();
    private boolean mSipDialogSessionState = false;
    private int mCachedTransportTypeForEmergencyInitialConnect = -1;
    private int mLastEvaluateSpecificReason = 0;

    AccessNetworkEvaluator(QnsComponents qnsComponents, int i, int i2) {
        this.mNetCapability = i;
        this.mQnsComponents = qnsComponents;
        this.mSlotIndex = i2;
        this.mContext = qnsComponents.getContext();
        this.mLogTag = "QNS_" + AccessNetworkEvaluator.class.getSimpleName() + "_" + i2 + "_" + QnsUtils.getNameOfNetCapability(i);
        log("created AccessNetworkEvaluator");
        StringBuilder sb = new StringBuilder();
        sb.append(AccessNetworkEvaluator.class.getSimpleName());
        sb.append(i);
        HandlerThread handlerThread = new HandlerThread(sb.toString());
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        EvaluatorEventHandler evaluatorEventHandler = new EvaluatorEventHandler(handlerThread.getLooper());
        this.mHandler = evaluatorEventHandler;
        QnsUtils.QnsExecutor qnsExecutor = new QnsUtils.QnsExecutor(evaluatorEventHandler);
        this.mConfigManager = this.mQnsComponents.getQnsCarrierConfigManager(i2);
        this.mCallStatusTracker = this.mQnsComponents.getQnsCallStatusTracker(i2);
        this.mQnsProvisioningListener = this.mQnsComponents.getQnsProvisioningListener(i2);
        this.mIwlanNetworkStatusTracker = this.mQnsComponents.getIwlanNetworkStatusTracker();
        this.mDataConnectionStatusTracker = new DataConnectionStatusTracker(this.mQnsComponents.getQnsTelephonyListener(i2), handlerThread.getLooper(), i2, i);
        this.mQnsImsManager = this.mQnsComponents.getQnsImsManager(i2);
        this.mWifiBackhaulMonitor = this.mQnsComponents.getWifiBackhaulMonitor(i2);
        this.mQnsTelephonyListener = this.mQnsComponents.getQnsTelephonyListener(i2);
        this.mQnsMetrics = this.mQnsComponents.getQnsMetrics();
        this.mCellularNetworkStatusTracker = this.mQnsComponents.getCellularNetworkStatusTracker(i2);
        this.mQnsEventDispatcher = this.mQnsComponents.getQnsEventDispatcher(i2);
        this.mThresholdListener = new ThresholdListener(qnsExecutor);
        this.mWifiQualityMonitor = this.mQnsComponents.getWifiQualityMonitor();
        this.mCellularQualityMonitor = this.mQnsComponents.getCellularQualityMonitor(i2);
        this.mRestrictManager = new RestrictManager(this.mQnsComponents, evaluatorEventHandler.getLooper(), i, this.mDataConnectionStatusTracker, i2);
        evaluatorEventHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0();
            }
        });
        initLastNotifiedQualifiedNetwork();
        initSettings();
        registerListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0() {
        buildAccessNetworkSelectionPolicy(false);
    }

    AccessNetworkEvaluator(QnsComponents qnsComponents, int i, RestrictManager restrictManager, DataConnectionStatusTracker dataConnectionStatusTracker, int i2) {
        this.mQnsComponents = qnsComponents;
        this.mSlotIndex = i2;
        this.mLogTag = "QNS_" + AccessNetworkEvaluator.class.getSimpleName() + "_" + i2 + "_" + QnsUtils.getNameOfNetCapability(i);
        this.mNetCapability = i;
        this.mContext = this.mQnsComponents.getContext();
        this.mRestrictManager = restrictManager;
        this.mConfigManager = this.mQnsComponents.getQnsCarrierConfigManager(i2);
        this.mWifiQualityMonitor = this.mQnsComponents.getWifiQualityMonitor();
        this.mCellularQualityMonitor = this.mQnsComponents.getCellularQualityMonitor(i2);
        this.mCellularNetworkStatusTracker = this.mQnsComponents.getCellularNetworkStatusTracker(i2);
        this.mIwlanNetworkStatusTracker = this.mQnsComponents.getIwlanNetworkStatusTracker();
        this.mDataConnectionStatusTracker = dataConnectionStatusTracker;
        this.mQnsEventDispatcher = this.mQnsComponents.getQnsEventDispatcher(i2);
        this.mCallStatusTracker = this.mQnsComponents.getQnsCallStatusTracker(i2);
        this.mQnsProvisioningListener = this.mQnsComponents.getQnsProvisioningListener(i2);
        this.mQnsImsManager = this.mQnsComponents.getQnsImsManager(i2);
        this.mWifiBackhaulMonitor = this.mQnsComponents.getWifiBackhaulMonitor(i2);
        this.mQnsTelephonyListener = this.mQnsComponents.getQnsTelephonyListener(i2);
        this.mQnsMetrics = this.mQnsComponents.getQnsMetrics();
        HandlerThread handlerThread = new HandlerThread(AccessNetworkEvaluator.class.getSimpleName() + i);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        EvaluatorEventHandler evaluatorEventHandler = new EvaluatorEventHandler(handlerThread.getLooper());
        this.mHandler = evaluatorEventHandler;
        evaluatorEventHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$1();
            }
        });
        initLastNotifiedQualifiedNetwork();
        initSettings();
        registerListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1() {
        buildAccessNetworkSelectionPolicy(false);
    }

    void rebuild() {
        log("rebuild");
        initSettings();
        this.mLastProvisioningInfo.clear();
        this.mConfigManager.setQnsProvisioningInfo(this.mLastProvisioningInfo);
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$rebuild$2();
            }
        });
        this.mRestrictManager.clearRestrictions();
        if (this.mNetCapability == 4) {
            boolean zIsRttCheckEnabled = this.mWifiBackhaulMonitor.isRttCheckEnabled();
            WifiBackhaulMonitor wifiBackhaulMonitor = this.mWifiBackhaulMonitor;
            if (zIsRttCheckEnabled) {
                wifiBackhaulMonitor.registerForRttStatusChange(this.mHandler, 10011);
            } else {
                wifiBackhaulMonitor.clearAll();
            }
        }
        reportQualifiedNetwork(getInitialAccessNetworkTypes());
        initLastNotifiedQualifiedNetwork();
        unregisterThresholdToQualityMonitor();
        if (isAllowed(2) && evaluateAvailability(2, isAllowed(1))) {
            this.mHandler.post(new AccessNetworkEvaluator$$ExternalSyntheticLambda12(this));
        }
        this.mLastEvaluateSpecificReason = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$rebuild$2() {
        buildAccessNetworkSelectionPolicy(true);
    }

    void close() {
        log("close");
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.onClose();
            }
        });
        this.mHandlerThread.quitSafely();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClose() {
        notifyForQualifiedNetworksChanged(getInitialAccessNetworkTypes());
        initLastNotifiedQualifiedNetwork();
        unregisterListeners();
        this.mQualifiedNetworksChangedRegistrants.removeAll();
        this.mDataConnectionStatusTracker.close();
        this.mRestrictManager.close();
    }

    void registerForQualifiedNetworksChanged(Handler handler, int i) {
        this.mInitialized = true;
        this.mQualifiedNetworksChangedRegistrants.addUnique(handler, i, null);
        if (isNotifiedQualifiedAccessNetworkTypes()) {
            log("registerForQualifiedNetworksChanged, report:" + QnsUtils.getStringAccessNetworkTypes(this.mLastQualifiedAccessNetworkTypes));
            notifyForQualifiedNetworksChanged(this.mLastQualifiedAccessNetworkTypes);
        }
        this.mHandler.post(new AccessNetworkEvaluator$$ExternalSyntheticLambda12(this));
    }

    void unregisterForQualifiedNetworksChanged(Handler handler) {
        this.mQualifiedNetworksChangedRegistrants.remove(handler);
    }

    private List getInitialAccessNetworkTypes() {
        return Collections.EMPTY_LIST;
    }

    protected int getLastQualifiedTransportType() {
        return (this.mLastQualifiedAccessNetworkTypes.size() <= 0 || ((Integer) this.mLastQualifiedAccessNetworkTypes.get(0)).intValue() != 5) ? 1 : 2;
    }

    protected boolean isNotifiedQualifiedAccessNetworkTypes() {
        return this.mIsNotifiedLastQualifiedAccessNetworkTypes;
    }

    protected void initLastNotifiedQualifiedNetwork() {
        this.mIsNotifiedLastQualifiedAccessNetworkTypes = false;
        this.mLastQualifiedAccessNetworkTypes = getInitialAccessNetworkTypes();
        log("initLastNotifiedQualifiedNetwork mLastQualifiedAccessNetworkTypes:" + QnsUtils.getStringAccessNetworkTypes(this.mLastQualifiedAccessNetworkTypes));
    }

    protected boolean equalsLastNotifiedQualifiedNetwork(List list) {
        return this.mLastQualifiedAccessNetworkTypes.equals(list);
    }

    protected void updateLastNotifiedQualifiedNetwork(List list) {
        this.mLastQualifiedAccessNetworkTypes = list;
        this.mRestrictManager.updateLastNotifiedTransportType(getLastQualifiedTransportType());
        log("updateLastNotifiedQualifiedNetwork mLastQualifiedAccessNetworkTypes:" + QnsUtils.getStringAccessNetworkTypes(this.mLastQualifiedAccessNetworkTypes));
    }

    protected void notifyForQualifiedNetworksChanged(List list) {
        this.mIsNotifiedLastQualifiedAccessNetworkTypes = true;
        QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo = new QualifiedNetworksServiceImpl.QualifiedNetworksInfo(this.mNetCapability, list);
        this.mQualifiedNetworksChangedRegistrants.notifyRegistrants(new QnsAsyncResult(null, qualifiedNetworksInfo, null));
        sendMetricsForQualifiedNetworks(qualifiedNetworksInfo);
    }

    private void initSettings() {
        this.mWfcPlatformEnabled = QnsUtils.isWfcEnabledByPlatform(this.mQnsImsManager);
        this.mSettingWfcEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, false);
        this.mSettingWfcMode = QnsUtils.getWfcMode(this.mQnsImsManager, false);
        this.mSettingWfcRoamingEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, true);
        this.mSettingWfcRoamingMode = QnsUtils.getWfcMode(this.mQnsImsManager, true);
        this.mAllowIwlanForWfcActivation = false;
        this.mSipDialogSessionState = false;
        this.mCachedTransportTypeForEmergencyInitialConnect = -1;
        log("WfcSettings. mWfcPlatformEnabled:" + this.mWfcPlatformEnabled + " WfcEnabled:" + this.mSettingWfcEnabled + " WfcMode:" + QnsConstants.preferenceToString(this.mSettingWfcMode) + " WfcRoamingEnabled:" + this.mSettingWfcRoamingEnabled + " WfcRoamingMode:" + QnsConstants.preferenceToString(this.mSettingWfcRoamingMode));
    }

    protected void registerListeners() {
        log("registerListeners");
        this.mWifiQualityMonitor.registerThresholdChange(this.mThresholdListener, this.mNetCapability, null, this.mSlotIndex);
        this.mCellularQualityMonitor.registerThresholdChange(this.mThresholdListener, this.mNetCapability, null, this.mSlotIndex);
        this.mIwlanNetworkStatusTracker.registerIwlanNetworksChanged(this.mSlotIndex, this.mHandler, 10000);
        this.mDataConnectionStatusTracker.registerDataConnectionStatusChanged(this.mHandler, 10006);
        this.mQnsImsManager.registerImsRegistrationStatusChanged(this.mHandler, 10010);
        this.mQnsImsManager.registerSipDialogSessionStateChanged(this.mHandler, 10012);
        this.mCellularNetworkStatusTracker.registerQnsTelephonyInfoChanged(this.mNetCapability, this.mHandler, 10001);
        int i = this.mNetCapability;
        if (i == 4 || i == 10) {
            this.mCallStatusTracker.registerCallTypeChangedListener(i, this.mHandler, 10005, null);
        }
        if (this.mNetCapability == 4 && this.mWifiBackhaulMonitor.isRttCheckEnabled()) {
            this.mWifiBackhaulMonitor.registerForRttStatusChange(this.mHandler, 10011);
        }
        this.mQnsProvisioningListener.registerProvisioningItemInfoChanged(this.mHandler, 10008, null, true);
        if (this.mNetCapability == 4) {
            this.mQnsTelephonyListener.registerImsCallDropDisconnectCauseListener(this.mHandler, 10013, null);
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(7);
        arrayList.add(8);
        arrayList.add(9);
        arrayList.add(10);
        arrayList.add(11);
        arrayList.add(12);
        arrayList.add(13);
        arrayList.add(14);
        arrayList.add(15);
        arrayList.add(16);
        arrayList.add(21);
        arrayList.add(22);
        arrayList.add(23);
        arrayList.add(100);
        arrayList.add(101);
        this.mQnsEventDispatcher.registerEvent(arrayList, this.mHandler);
        this.mRestrictManager.registerRestrictInfoChanged(this.mHandler, 10004);
    }

    protected void unregisterListeners() {
        log("unregisterListeners");
        this.mWifiQualityMonitor.unregisterThresholdChange(this.mNetCapability, this.mSlotIndex);
        this.mCellularQualityMonitor.unregisterThresholdChange(this.mNetCapability, this.mSlotIndex);
        this.mDataConnectionStatusTracker.unRegisterDataConnectionStatusChanged(this.mHandler);
        this.mQnsImsManager.unregisterImsRegistrationStatusChanged(this.mHandler);
        this.mQnsImsManager.unregisterSipDialogSessionStateChanged(this.mHandler);
        this.mCellularNetworkStatusTracker.unregisterQnsTelephonyInfoChanged(this.mNetCapability, this.mHandler);
        this.mIwlanNetworkStatusTracker.unregisterIwlanNetworksChanged(this.mSlotIndex, this.mHandler);
        int i = this.mNetCapability;
        if (i == 4 || i == 10) {
            this.mCallStatusTracker.unregisterCallTypeChangedListener(i, this.mHandler);
            if (this.mWifiBackhaulMonitor.isRttCheckEnabled()) {
                this.mWifiBackhaulMonitor.unRegisterForRttStatusChange(this.mHandler);
            }
        }
        if (this.mNetCapability == 4) {
            this.mQnsTelephonyListener.unregisterImsCallDropDisconnectCauseListener(this.mHandler);
        }
        this.mQnsProvisioningListener.unregisterProvisioningItemInfoChanged(this.mHandler);
        this.mQnsEventDispatcher.unregisterEvent(this.mHandler);
        this.mRestrictManager.unRegisterRestrictInfoChanged(this.mHandler);
    }

    private boolean isIwlanAvailableWithoutRestrict() {
        return this.mIwlanAvailable && !this.mRestrictManager.isRestricted(2);
    }

    private boolean isCellularAvailableWithoutRestrict() {
        return this.mCellularAvailable && !this.mRestrictManager.isRestricted(1);
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    protected void onQnsTelephonyInfoChanged(QnsTelephonyListener.QnsTelephonyInfo qnsTelephonyInfo) {
        boolean zIsVolteRoamingSupported;
        boolean zVopsCheckRequired;
        boolean z = true;
        boolean z2 = false;
        if (qnsTelephonyInfo instanceof QnsTelephonyListener.QnsTelephonyInfoIms) {
            QnsTelephonyListener.QnsTelephonyInfoIms qnsTelephonyInfoIms = (QnsTelephonyListener.QnsTelephonyInfoIms) qnsTelephonyInfo;
            int cellularAccessNetworkType = QnsUtils.getCellularAccessNetworkType(qnsTelephonyInfoIms.getDataRegState(), qnsTelephonyInfoIms.getDataNetworkType());
            int coverage = getCoverage(qnsTelephonyInfoIms);
            if (this.mNetCapability == 4 && qnsTelephonyInfoIms.isCellularAvailable()) {
                zVopsCheckRequired = vopsCheckRequired(cellularAccessNetworkType, coverage, this.mCallType);
                zIsVolteRoamingSupported = this.mConfigManager.isVolteRoamingSupported(coverage);
            } else {
                zIsVolteRoamingSupported = true;
                zVopsCheckRequired = false;
            }
            boolean zIsServiceBarringCheckSupported = this.mConfigManager.isServiceBarringCheckSupported();
            log("checkVoPs:" + zVopsCheckRequired + ", checkBarring:" + zIsServiceBarringCheckSupported + ", volteRoamingSupported:" + zIsVolteRoamingSupported);
            boolean zIsCellularAvailable = qnsTelephonyInfoIms.isCellularAvailable(this.mNetCapability, zVopsCheckRequired, zIsServiceBarringCheckSupported, zIsVolteRoamingSupported);
            if (this.mCellularAvailable != zIsCellularAvailable) {
                this.mCellularAvailable = zIsCellularAvailable;
                log("onQnsTelephonyInfoChanged cellularAvailableIms:" + this.mCellularAvailable);
                z2 = true;
            }
        } else if (this.mCellularAvailable != qnsTelephonyInfo.isCellularAvailable()) {
            this.mCellularAvailable = qnsTelephonyInfo.isCellularAvailable();
            log("onQnsTelephonyInfoChanged cellularAvailable:" + this.mCellularAvailable);
            z2 = true;
        }
        if (this.mCellularAccessNetworkType != QnsUtils.getCellularAccessNetworkType(qnsTelephonyInfo.getDataRegState(), qnsTelephonyInfo.getDataNetworkType())) {
            int cellularAccessNetworkType2 = QnsUtils.getCellularAccessNetworkType(qnsTelephonyInfo.getDataRegState(), qnsTelephonyInfo.getDataNetworkType());
            this.mCellularAccessNetworkType = cellularAccessNetworkType2;
            this.mRestrictManager.setCellularAccessNetwork(cellularAccessNetworkType2);
            int i = this.mCellularAccessNetworkType;
            if (i != 0) {
                this.mLatestAvailableCellularAccessNetwork = i;
            }
            log("onQnsTelephonyInfoChanged cellularAccessNetworkType:" + this.mCellularAccessNetworkType);
            z2 = true;
        }
        int coverage2 = getCoverage(qnsTelephonyInfo);
        if (this.mCoverage != coverage2) {
            this.mCoverage = coverage2;
            this.mRestrictManager.setCellularCoverage(coverage2);
            log("onQnsTelephonyInfoChanged Coverage:" + this.mCoverage);
        } else {
            z = z2;
        }
        if (z) {
            evaluate();
        }
    }

    int getCoverage(QnsTelephonyListener.QnsTelephonyInfo qnsTelephonyInfo) {
        log("getCoverage roaming=" + qnsTelephonyInfo.isCoverage());
        return qnsTelephonyInfo.isCoverage() ? 1 : 0;
    }

    protected void onIwlanNetworkStatusChanged(IwlanNetworkStatusTracker.IwlanAvailabilityInfo iwlanAvailabilityInfo) {
        if (iwlanAvailabilityInfo != null) {
            if (this.mIwlanAvailable != iwlanAvailabilityInfo.getIwlanAvailable()) {
                this.mIwlanAvailable = iwlanAvailabilityInfo.getIwlanAvailable();
            }
            this.mIsCrossWfc = iwlanAvailabilityInfo.isCrossWfc();
            log("onIwlanNetworkStatusChanged IwlanAvailable:" + this.mIwlanAvailable);
            if (iwlanAvailabilityInfo.getNotifyIwlanDisabled()) {
                evaluate(1);
            } else {
                evaluate();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onWfcEnabledChanged(boolean z, boolean z2) {
        StringBuilder sb = new StringBuilder("onWfcEnabledChanged enabled:");
        sb.append(z);
        sb.append(" coverage:");
        sb.append(QnsConstants.coverageToString(z2 ? 1 : 0));
        boolean z3 = false;
        if (!z2 && this.mSettingWfcEnabled != z) {
            z3 = this.mCoverage == 0;
            this.mSettingWfcEnabled = z;
            sb.append(" mSettingWfcEnabled:");
            sb.append(this.mSettingWfcEnabled);
        } else if (z2 && this.mSettingWfcRoamingEnabled != z) {
            z3 = this.mCoverage == 1;
            this.mSettingWfcRoamingEnabled = z;
            sb.append(" mSettingWfcRoamingEnabled:");
            sb.append(this.mSettingWfcRoamingEnabled);
        }
        if (z3) {
            sb.append(" evaluate.");
            log(sb.toString());
            if (z) {
                evaluate();
                return;
            } else {
                evaluate(1);
                return;
            }
        }
        log(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:21:0x0059  */
    /* JADX WARN: Code duplicated, block: B:23:0x0069  */
    public void onWfcModeChanged(int i, boolean z) {
        boolean z2;
        StringBuilder sb = new StringBuilder("onWfcModeChanged mode:");
        sb.append(QnsConstants.preferenceToString(i));
        sb.append(" coverage:");
        sb.append(QnsConstants.coverageToString(z ? 1 : 0));
        boolean z3 = false;
        if (!z && this.mSettingWfcMode != i) {
            z2 = this.mCoverage == 0;
            this.mSettingWfcMode = i;
            sb.append(" mSettingWfcMode:");
            sb.append(QnsConstants.preferenceToString(this.mSettingWfcMode));
        } else {
            if (z && this.mSettingWfcRoamingMode != i) {
                z2 = this.mCoverage == 1;
                this.mSettingWfcRoamingMode = i;
                sb.append(" mSettingWfcRoamingMode:");
                sb.append(QnsConstants.preferenceToString(this.mSettingWfcRoamingMode));
            }
            if (z3) {
                sb.append(" evaluate.");
                log(sb.toString());
                evaluate();
                return;
            }
            log(sb.toString());
        }
        z3 = z2;
        if (z3) {
            sb.append(" evaluate.");
            log(sb.toString());
            evaluate();
            return;
        }
        log(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onWfcPlatformChanged(boolean z) {
        StringBuilder sb = new StringBuilder("onWfcPlatformChanged bWfcPlatformEnabled:");
        sb.append(z);
        if (this.mWfcPlatformEnabled == z) {
            sb.append(" no changes");
            log(sb.toString());
            return;
        }
        this.mWfcPlatformEnabled = z;
        if (z) {
            sb.append(" evaluate.");
            log(sb.toString());
            evaluate();
        } else {
            sb.append(" report cellular as qualified network directly.");
            log(sb.toString());
            reportQualifiedNetwork(new ArrayList(List.of(Integer.valueOf(this.mCellularAccessNetworkType))));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSimAbsent() {
        log("onSimAbsent");
        reportQualifiedNetwork(getInitialAccessNetworkTypes());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRestrictInfoChanged() {
        log("onRestrictInfoChanged");
        evaluate();
    }

    void onTryWfcConnectionStateChanged(boolean z) {
        log("onTryWfcConnectionStateChanged enabled:" + z);
        int vowifiRegistrationTimerForVowifiActivation = this.mConfigManager.getVowifiRegistrationTimerForVowifiActivation();
        if (this.mAllowIwlanForWfcActivation == z) {
            return;
        }
        Handler handler = this.mHandler;
        if (z) {
            handler.sendEmptyMessageDelayed(101, vowifiRegistrationTimerForVowifiActivation + 3000);
        } else {
            handler.removeMessages(101);
        }
        this.mAllowIwlanForWfcActivation = z;
        evaluate();
    }

    void onSetCallType(int i) {
        if (this.mNetCapability == 4 && i == 3 && !this.mDataConnectionStatusTracker.isActiveState()) {
            return;
        }
        sendMetricsForCallTypeChanged(this.mCallType, i);
        this.mCallType = i;
        this.mRestrictManager.setQnsCallType(i);
        log("onSetCallType CallType:" + this.mCallType);
        evaluate();
    }

    void onEmergencyPreferredTransportTypeChanged(final int i) {
        if (this.mNetCapability != 10) {
            return;
        }
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onEmergencyPreferredTransportTypeChanged$3(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onEmergencyPreferredTransportTypeChanged$3(int i) {
        log("onEmergencyPreferredTransportTypeChanged transport:" + QnsConstants.transportTypeToString(i));
        if (this.mDataConnectionStatusTracker.isInactiveState() || (this.mDataConnectionStatusTracker.isActiveState() && this.mCallType == 0)) {
            enforceNotifyQualifiedNetworksWithTransportType(i);
            return;
        }
        log("cache transportType for emergency: " + QnsConstants.transportTypeToString(i));
        this.mCachedTransportTypeForEmergencyInitialConnect = i;
    }

    private void enforceNotifyQualifiedNetworksWithTransportType(int i) {
        ArrayList arrayList = new ArrayList();
        if (i == 2) {
            arrayList.add(5);
        } else {
            int i2 = this.mCellularAccessNetworkType;
            if (i2 != 0) {
                arrayList.add(Integer.valueOf(i2));
            }
        }
        updateLastNotifiedQualifiedNetwork(arrayList);
        notifyForQualifiedNetworksChanged(arrayList);
    }

    void onDataConnectionStateChanged(final DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
        log("onDataConnectionStateChanged info:" + dataConnectionChangedInfo);
        int event = dataConnectionChangedInfo.getEvent();
        boolean z = true;
        int i = 2;
        if (event != 0) {
            if (event != 2) {
                i = 3;
                if (event != 3) {
                    z = false;
                    i = 0;
                } else if (this.mNetCapability == 10) {
                    notifyCachedTransportTypeForEmergency();
                    unregisterThresholdToQualityMonitor();
                }
            } else {
                this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDataConnectionStateChanged$4(dataConnectionChangedInfo);
                    }
                });
                i = 4;
            }
            z = false;
        } else if (this.mNetCapability == 10) {
            notifyCachedTransportTypeForEmergency();
            unregisterThresholdToQualityMonitor();
            z = false;
        } else {
            initLastNotifiedQualifiedNetwork();
        }
        sendMetricsForDataConnectionChanged(dataConnectionChangedInfo);
        if (z) {
            evaluate(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onDataConnectionStateChanged$4(DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
        onDataConnectionConnected(dataConnectionChangedInfo.getTransportType());
    }

    private void notifyCachedTransportTypeForEmergency() {
        int i = this.mCachedTransportTypeForEmergencyInitialConnect;
        if (i != -1) {
            enforceNotifyQualifiedNetworksWithTransportType(i);
            this.mCachedTransportTypeForEmergencyInitialConnect = -1;
        }
    }

    private void onDataConnectionConnected(int i) {
        log("onDataConnectionConnected :" + QnsConstants.transportTypeToString(i));
        if (i == -1) {
            log("Error: onDataConnectionConnected invalid transport type.");
            return;
        }
        if (this.mRestrictManager.isRestricted(i == 2 ? 1 : 2)) {
            return;
        }
        evaluate();
    }

    protected void onProvisioningInfoChanged(QnsProvisioningListener.QnsProvisioningInfo qnsProvisioningInfo) {
        boolean z;
        log("onProvisioningInfoChanged info:" + qnsProvisioningInfo);
        if (qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 56)) {
            z = false;
        } else {
            log("onProvisioningInfoChanged, KEY_LTE_THRESHOLD_1(56) is provisioned to " + qnsProvisioningInfo.getIntegerItem(56));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z = true;
        }
        boolean z2 = z;
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 57)) {
            log("onProvisioningInfoChanged, KEY_LTE_THRESHOLD_2(57) is provisioned to " + qnsProvisioningInfo.getIntegerItem(57));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z = true;
            z2 = true;
        }
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 58)) {
            log("onProvisioningInfoChanged, KEY_LTE_THRESHOLD_3(58) is provisioned to " + qnsProvisioningInfo.getIntegerItem(58));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z = true;
            z2 = true;
        }
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 60)) {
            log("onProvisioningInfoChanged, KEY_WIFI_THRESHOLD_A(60) is provisioned to " + qnsProvisioningInfo.getIntegerItem(60));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z = true;
            z2 = true;
        }
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 61)) {
            log("onProvisioningInfoChanged, KEY_WIFI_THRESHOLD_B(61) is provisioned to " + qnsProvisioningInfo.getIntegerItem(61));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z = true;
            z2 = true;
        }
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 62)) {
            log("onProvisioningInfoChanged, KEY_LTE_EPDG_TIMER_SEC(62) is provisioned to " + qnsProvisioningInfo.getIntegerItem(62));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z2 = true;
        }
        if (!qnsProvisioningInfo.equalsIntegerItem(this.mLastProvisioningInfo, 63)) {
            log("onProvisioningInfoChanged, KEY_WIFI_EPDG_TIMER_SEC(63) is provisioned to " + qnsProvisioningInfo.getIntegerItem(63));
            this.mConfigManager.setQnsProvisioningInfo(qnsProvisioningInfo);
            z2 = true;
        }
        this.mLastProvisioningInfo = qnsProvisioningInfo;
        if (z) {
            buildAccessNetworkSelectionPolicy(true);
        }
        if (z2) {
            evaluate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onImsRegStateChanged(QnsImsManager.ImsRegistrationState imsRegistrationState) {
        if (this.mConfigManager.getRatPreference(this.mNetCapability) != 2) {
            return;
        }
        int transportType = imsRegistrationState.getTransportType();
        int event = imsRegistrationState.getEvent();
        if (event == 2 || event == 0) {
            log("onImsRegStateChanged, " + QnsConstants.transportTypeToString(transportType) + "," + QnsConstants.imsRegistrationEventToString(event));
            evaluate();
        }
    }

    protected void onSipDialogSessionStateChanged(boolean z) {
        if (this.mConfigManager.getSipDialogSessionPolicy() == 0) {
            this.mSipDialogSessionState = false;
            return;
        }
        if (this.mSipDialogSessionState != z) {
            this.mSipDialogSessionState = z;
            log("onSipDialogSessionStateChanged isActive:" + z);
            evaluate();
        }
    }

    protected void onImsCallDisconnectCauseChanged(ImsReasonInfo imsReasonInfo) {
        if (imsReasonInfo != null && this.mNetCapability == 4 && imsReasonInfo.getCode() == 402) {
            log("onImsCallDisconnectCauseChanged: iwlanAvailable=" + this.mIwlanAvailable + " cellularAvailable=" + this.mCellularAvailable + " imsReasonInfo=" + imsReasonInfo);
            if (this.mIwlanAvailable && this.mCellularAvailable) {
                sendMetricsForImsCallDropStats();
            }
        }
    }

    protected void onCellularQualityChanged(Threshold[] thresholdArr) {
        if (thresholdArr == null || thresholdArr.length == 0) {
            log("onCellularQualityChanged: E threshold is null");
            return;
        }
        log("onCellularQualityChanged Threshold:" + Arrays.toString(thresholdArr));
        evaluate();
    }

    protected void onWiFiQualityChanged(Threshold[] thresholdArr) {
        if (thresholdArr == null || thresholdArr.length == 0) {
            log("onCellularQualityChanged: E threshold is null");
            return;
        }
        log("onWiFiQualityChanged Threshold:" + Arrays.toString(thresholdArr));
        evaluate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRttStatusChanged(boolean z) {
        log("onRttStatusChanged status: " + z);
        if (z != this.mIsRttCheckSuccess) {
            this.mIsRttCheckSuccess = z;
            if (z) {
                evaluate();
            }
        }
    }

    protected boolean isWfcEnabled() {
        validateWfcSettingsAndUpdate();
        if (this.mAllowIwlanForWfcActivation) {
            return true;
        }
        if (!this.mWfcPlatformEnabled) {
            log("isWfcPlatformEnabled:false");
            return false;
        }
        int i = this.mCoverage;
        if (i == 0 && this.mSettingWfcEnabled) {
            return true;
        }
        if ((i == 1 || this.mIwlanNetworkStatusTracker.isInternationalRoaming(this.mSlotIndex)) && this.mSettingWfcRoamingEnabled) {
            return true;
        }
        if (this.mConfigManager.allowImsOverIwlanCellularLimitedCase() && !isAccessNetworkAllowed(this.mCellularAccessNetworkType, this.mNetCapability) && this.mCallType == 0 && this.mIwlanAvailable) {
            log("isWfcEnabled:true for idle, allow wfc");
            return true;
        }
        if (!this.mConfigManager.allowVideoOverIWLANWithCellularLimitedCase() || this.mCallType != 2 || this.mNetCapability != 4) {
            return false;
        }
        log("isWfcEnabled:true for video");
        return true;
    }

    private void validateWfcSettingsAndUpdate() {
        boolean z = this.mCoverage == 1;
        boolean zIsWfcEnabled = QnsUtils.isWfcEnabled(this.mQnsImsManager, this.mQnsProvisioningListener, z);
        if (z && this.mSettingWfcRoamingEnabled != zIsWfcEnabled) {
            log("validateWfcSettingsAndUpdate, found wfc roaming setting mismatch");
            if (zIsWfcEnabled) {
                this.mWfcPlatformEnabled = true;
                this.mSettingWfcRoamingEnabled = true;
            } else {
                this.mWfcPlatformEnabled = QnsUtils.isWfcEnabledByPlatform(this.mQnsImsManager);
                this.mSettingWfcRoamingEnabled = false;
            }
            this.mSettingWfcRoamingMode = QnsUtils.getWfcMode(this.mQnsImsManager, true);
            return;
        }
        if (z || this.mSettingWfcEnabled == zIsWfcEnabled) {
            return;
        }
        log("validateWfcSettingsAndUpdate, found wfc setting mismatch");
        if (zIsWfcEnabled) {
            this.mWfcPlatformEnabled = true;
            this.mSettingWfcEnabled = true;
        } else {
            this.mWfcPlatformEnabled = QnsUtils.isWfcEnabledByPlatform(this.mQnsImsManager);
            this.mSettingWfcEnabled = false;
        }
        this.mSettingWfcMode = QnsUtils.getWfcMode(this.mQnsImsManager, false);
    }

    private boolean isAccessNetworkAllowed(int i, int i2) {
        if (i2 == 4 || i2 == 9 || i2 == 10) {
            return this.mConfigManager.isAccessNetworkAllowed(i, i2);
        }
        return i != 0;
    }

    private boolean isAllowed(int i) {
        StringBuilder sb = new StringBuilder(" evaluate isAllowed for transportType:");
        sb.append(QnsConstants.transportTypeToString(i));
        if (i == 2) {
            boolean zIsWfcEnabled = isWfcEnabled();
            sb.append(" isWfcEnabled:");
            sb.append(zIsWfcEnabled);
            if (!zIsWfcEnabled) {
                log(sb.toString());
                return false;
            }
            if (this.mQnsEventDispatcher.isAirplaneModeToggleOn()) {
                boolean zAllowWFCOnAirplaneModeOn = this.mConfigManager.allowWFCOnAirplaneModeOn();
                sb.append(" isWfcAllowInAirplaneMode:");
                sb.append(zAllowWFCOnAirplaneModeOn);
                if (!zAllowWFCOnAirplaneModeOn) {
                    log(sb.toString());
                    return false;
                }
            }
            if (this.mNetCapability == 4 && ((this.mQnsEventDispatcher.isAirplaneModeToggleOn() || !this.mQnsComponents.getQnsTelephonyListener(this.mSlotIndex).getLastQnsTelephonyInfo().isCellularAvailable()) && this.mIwlanNetworkStatusTracker.isInternationalRoaming(this.mSlotIndex))) {
                boolean zBlockIwlanInInternationalRoamWithoutWwan = this.mConfigManager.blockIwlanInInternationalRoamWithoutWwan();
                sb.append(" isBlockIwlanInInternationalRoamWithoutWwan:");
                sb.append(zBlockIwlanInInternationalRoamWithoutWwan);
                if (zBlockIwlanInInternationalRoamWithoutWwan) {
                    log(sb.toString());
                    return false;
                }
            }
        }
        if (i == 1) {
            if (this.mQnsEventDispatcher.isAirplaneModeToggleOn()) {
                sb.append(" AirplaneModeOn");
                log(sb.toString());
                return false;
            }
            if (getPreferredMode() == 0) {
                sb.append(" isWiFiOnly:false");
                log(sb.toString());
                return false;
            }
        }
        if (this.mConfigManager.getRatPreference(this.mNetCapability) != 0) {
            int ratPreference = this.mConfigManager.getRatPreference(this.mNetCapability);
            if (ratPreference != 1) {
                if (ratPreference != 2) {
                    if (ratPreference != 3) {
                        if (ratPreference == 4) {
                            if (i == 1 && (!this.mCellularAvailable || this.mCoverage != 0)) {
                                sb.append(" isAllowRatPrefNotHome:false");
                                log(sb.toString());
                                return false;
                            }
                            sb.append(" isAllowRatPrefNotHome:true");
                        }
                    } else {
                        if (i == 2 && this.mCellularAvailable) {
                            sb.append(" isAllowRatPrefNoCell:false");
                            log(sb.toString());
                            return false;
                        }
                        sb.append(" isAllowRatPrefNoCell:true");
                    }
                } else {
                    if ((i == 1 && this.mQnsImsManager.isImsRegistered(2)) || (i == 2 && !this.mQnsImsManager.isImsRegistered(2))) {
                        sb.append(" isAllowRatPrefWfcAvail:false");
                        log(sb.toString());
                        return false;
                    }
                    sb.append(" isAllowRatPrefWfcAvail:true");
                }
            } else {
                if (i == 1) {
                    sb.append(" isAllowRatPrefWiFiOnly:false");
                    log(sb.toString());
                    return false;
                }
                sb.append(" isAllowRatPrefWiFiOnly:true");
            }
        }
        log(sb.toString());
        return true;
    }

    private boolean evaluateAvailability(int i, boolean z) {
        boolean z2;
        if (i == 2) {
            z2 = this.mIwlanAvailable;
        } else {
            z2 = this.mCellularAvailable;
        }
        boolean z3 = z && (i == 2 ? this.mCellularAvailable : this.mIwlanAvailable);
        boolean zIsRestricted = this.mRestrictManager.isRestricted(i);
        boolean zIsAllowedOnSingleTransport = this.mRestrictManager.isAllowedOnSingleTransport(i);
        StringBuilder sb = new StringBuilder(" evaluate Available for transportType:");
        sb.append(QnsConstants.transportTypeToString(i));
        sb.append(" isAvailable:");
        sb.append(z2);
        if (!z2) {
            log(sb.toString());
            return false;
        }
        if (i == 2 && this.mIsCrossWfc && !isCrossWfcAllowed(this.mCellularAvailable)) {
            sb.append(" CrossWfc is not allowed. mCellularAvailable:");
            sb.append(this.mCellularAvailable);
            log(sb.toString());
            return false;
        }
        if (zIsRestricted) {
            AccessNetworkSelectionPolicy.PreCondition matchingPreCondition = getMatchingPreCondition();
            if ((matchingPreCondition instanceof AccessNetworkSelectionPolicy.GuardingPreCondition) && ((AccessNetworkSelectionPolicy.GuardingPreCondition) matchingPreCondition).getGuarding() != 0) {
                zIsRestricted = this.mRestrictManager.isRestrictedExceptGuarding(i);
                sb.append(" isRestrictedExceptGuarding:");
                sb.append(zIsRestricted);
            } else {
                sb.append(" isRestricted:");
                sb.append(zIsRestricted);
            }
        } else {
            sb.append(" isRestricted:");
            sb.append(zIsRestricted);
        }
        if (!zIsRestricted) {
            log(sb.toString());
            return true;
        }
        sb.append(" hasIgnorableRestriction:");
        sb.append(zIsAllowedOnSingleTransport);
        if (!zIsAllowedOnSingleTransport) {
            log(sb.toString());
            return false;
        }
        sb.append(" isOtherTypeAvailable:");
        sb.append(z3);
        log(sb.toString());
        return !z3;
    }

    protected void evaluate() {
        evaluate(0);
    }

    protected synchronized void evaluate(int i) {
        int i2;
        if (!this.mInitialized) {
            log("ANE is not initialized yet.");
            return;
        }
        this.mLastEvaluateSpecificReason = i;
        log("evaluate reason:" + evaluateSpecificReasonToString(i));
        if (this.mNetCapability == 10 && !this.mDataConnectionStatusTracker.isActiveState()) {
            log("QNS only handles HO of EMERGENCY data connection");
            return;
        }
        if (this.mDataConnectionStatusTracker.isActiveState()) {
            if (isHandoverPolicyCheckAvailable()) {
                if (!moveTransportTypeAllowed()) {
                    log("Handover is not allowed. Skip this evaluation.");
                    return;
                }
            } else if (i == 1 && !this.mCellularAvailable) {
                log("Allow evaluation without handover policy check");
            } else {
                log("Handover policy check is not available. Skip this evaluation.");
                return;
            }
        }
        boolean zIsAllowed = isAllowed(2);
        boolean zIsAllowed2 = isAllowed(1);
        boolean z = zIsAllowed && evaluateAvailability(2, zIsAllowed2);
        boolean z2 = zIsAllowed2 && evaluateAvailability(1, zIsAllowed);
        log(" availability Iwlan:" + z + " Cellular:" + z2);
        if (this.mWifiBackhaulMonitor.isRttCheckEnabled() && (i2 = this.mNetCapability) == 4) {
            this.mWifiBackhaulMonitor.setCellularAvailable(z2 && isAccessNetworkAllowed(this.mCellularAccessNetworkType, i2));
        }
        if (z && z2) {
            updateAccessNetworkSelectionPolicy();
            reportSatisfiedAccessNetworkTypesByState(evaluateAccessNetworkSelectionPolicy(z, z2), true);
            reevaluateLastNotifiedSecondAccessNetwork();
        } else if (z) {
            updateAccessNetworkSelectionPolicy();
            if (!this.mIsCrossWfc && hasWifiThresholdWithoutCellularCondition()) {
                reportSatisfiedAccessNetworkTypesByState(evaluateAccessNetworkSelectionPolicy(z, z2), true);
            } else {
                reportSatisfiedAccessNetworkTypesByState(List.of(5), false);
            }
        } else if (z2) {
            reportSatisfiedAccessNetworkTypesByState(new ArrayList(List.of(Integer.valueOf(this.mCellularAccessNetworkType))), false);
        } else {
            log("evaluate nothing without an available network.");
            if (i == 1) {
                reportQualifiedNetwork(getInitialAccessNetworkTypes());
            }
        }
    }

    boolean vopsCheckRequired(int i, int i2, int i3) {
        if (!this.mConfigManager.isMmtelCapabilityRequired(i2)) {
            return false;
        }
        if (i != 3 && i != 6) {
            return false;
        }
        if (this.mDataConnectionStatusTracker.isInactiveState()) {
            return true;
        }
        if (this.mDataConnectionStatusTracker.getLastTransportType() == 2) {
            return i3 == 0 || !this.mConfigManager.isInCallHoDecisionWlanToWwanWithoutVopsCondition();
        }
        return this.mDataConnectionStatusTracker.getLastTransportType() == 1 && i3 == 0;
    }

    private boolean hasWifiThresholdWithoutCellularCondition() {
        List list = this.mAccessNetworkSelectionPolicies;
        if (list != null && !list.isEmpty()) {
            Iterator it = this.mAccessNetworkSelectionPolicies.iterator();
            while (it.hasNext()) {
                if (((AccessNetworkSelectionPolicy) it.next()).hasWifiThresholdWithoutCellularCondition()) {
                    return true;
                }
            }
        }
        return false;
    }

    protected synchronized void reportSatisfiedAccessNetworkTypesByState(List list, boolean z) {
        DataConnectionStatusTracker dataConnectionStatusTracker = this.mDataConnectionStatusTracker;
        try {
            if (z) {
                if (dataConnectionStatusTracker.isInactiveState()) {
                    if (list.size() > 0) {
                        reportQualifiedNetwork(list);
                        updateAccessNetworkSelectionPolicy();
                    }
                    updateQualityMonitor();
                } else if (!this.mDataConnectionStatusTracker.isConnectionInProgress()) {
                    if (isHandoverNeeded(list)) {
                        reportQualifiedNetwork(list);
                        unregisterThresholdToQualityMonitor();
                    } else if (isFallbackCase(list)) {
                        reportQualifiedNetwork(list);
                        updateAccessNetworkSelectionPolicy();
                        updateQualityMonitor();
                    } else {
                        updateQualityMonitor();
                    }
                }
            } else {
                if (dataConnectionStatusTracker.isInactiveState()) {
                    reportQualifiedNetwork(list);
                } else if (!this.mDataConnectionStatusTracker.isConnectionInProgress() && (isHandoverNeeded(list) || isFallbackCase(list))) {
                    reportQualifiedNetwork(list);
                }
                unregisterThresholdToQualityMonitor();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    protected int getTargetTransportType(List list) {
        if (list == null || list.size() == 0) {
            return -1;
        }
        return ((Integer) list.get(0)).intValue() == 5 ? 2 : 1;
    }

    boolean isHandoverPolicyCheckAvailable() {
        boolean z;
        if (this.mDataConnectionStatusTracker.isActiveState()) {
            int lastTransportType = this.mDataConnectionStatusTracker.getLastTransportType();
            if (lastTransportType == 2) {
                z = this.mCellularAvailable;
            } else {
                z = this.mIwlanAvailable;
            }
            if (lastTransportType == getLastQualifiedTransportType() && z) {
                log(" handover policy check is available for this evaluation.");
                return true;
            }
        }
        log("handover policy check is not available for this evaluation.");
        return false;
    }

    boolean moveTransportTypeAllowed() {
        int i = this.mDataConnectionStatusTracker.getLastTransportType() == 2 ? 5 : this.mLatestAvailableCellularAccessNetwork;
        int i2 = i == 5 ? this.mCellularAccessNetworkType : 5;
        if (this.mConfigManager.isHandoverAllowedByPolicy(this.mNetCapability, i, i2, this.mCoverage)) {
            return true;
        }
        if (this.mNetCapability == 4 && this.mCallStatusTracker.isCallIdle(4)) {
            log("handover is not allowed. but need to move to target Transport.");
            return true;
        }
        if (i2 == 5 && useDifferentApnOverIwlan()) {
            log("handover is not allowed. but need to move to target Transport using different apn over IWLAN.");
            return true;
        }
        if (i2 == 5 || !this.mCellularAvailable || this.mConfigManager.getRatPreference(this.mNetCapability) != 3) {
            return false;
        }
        log("handover is not allowed. but need to move to target Transport for the RAT_PREFERENCE_WIFI_WHEN_NO_CELLULAR.");
        return true;
    }

    private boolean useDifferentApnOverIwlan() {
        int i = this.mNetCapability;
        if (i != 0 && i != 9 && i != 5) {
            return false;
        }
        ApnSetting lastApnSetting = this.mDataConnectionStatusTracker.getLastApnSetting(1);
        if (lastApnSetting != null && (lastApnSetting.getApnTypeBitmask() & 17) != 0 && (lastApnSetting.getNetworkTypeBitmask() & 131072) == 0) {
            log("useDifferentApnOverIwlan true");
            return true;
        }
        log("useDifferentApnOverIwlan false");
        return false;
    }

    protected boolean isHandoverNeeded(List list) {
        int targetTransportType;
        return (this.mDataConnectionStatusTracker.isInactiveState() || this.mDataConnectionStatusTracker.isHandoverState() || (targetTransportType = getTargetTransportType(list)) == -1 || this.mDataConnectionStatusTracker.getLastTransportType() == targetTransportType) ? false : true;
    }

    protected boolean isFallbackCase(List list) {
        int targetTransportType;
        if (this.mDataConnectionStatusTracker.isInactiveState() || (targetTransportType = getTargetTransportType(list)) == -1 || targetTransportType != this.mDataConnectionStatusTracker.getLastTransportType() || getLastQualifiedTransportType() == targetTransportType) {
            return false;
        }
        log("isFallbackcase:true");
        return true;
    }

    protected void reportQualifiedNetwork(List list) {
        if (list.contains(0)) {
            log("reportQualifiedNetwork, remove UNKNOWN access network." + QnsUtils.getStringAccessNetworkTypes(list));
            list.remove(0);
        }
        ArrayList arrayList = new ArrayList();
        if (this.mConfigManager.allowImsOverIwlanCellularLimitedCase()) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                Integer num = (Integer) it.next();
                if (num.intValue() == 5 || isAccessNetworkAllowed(num.intValue(), this.mNetCapability)) {
                    arrayList.add(num);
                }
            }
            if (!list.isEmpty() && arrayList.isEmpty()) {
                log("supportAccessNetworkTypes is empty");
                return;
            }
        } else {
            arrayList.addAll(list);
        }
        log("reportQualifiedNetwork supportAccessNetworkTypes:" + QnsUtils.getStringAccessNetworkTypes(arrayList));
        if (equalsLastNotifiedQualifiedNetwork(arrayList)) {
            return;
        }
        if (this.mNetCapability == 4 && this.mWifiBackhaulMonitor.isRttCheckEnabled()) {
            if (arrayList.contains(5)) {
                if (!isRttSuccess()) {
                    this.mWifiBackhaulMonitor.requestRttCheck();
                    return;
                }
            } else {
                this.mIsRttCheckSuccess = false;
            }
        }
        updateLastNotifiedQualifiedNetwork(arrayList);
        notifyForQualifiedNetworksChanged(arrayList);
    }

    private List findUnmatchedThresholds() {
        ArrayList arrayList = new ArrayList();
        List list = this.mAccessNetworkSelectionPolicies;
        if (list != null && list.size() != 0) {
            ArrayList arrayList2 = new ArrayList();
            boolean zIsIwlanAvailableWithoutRestrict = isIwlanAvailableWithoutRestrict();
            boolean zIsCellularAvailableWithoutRestrict = isCellularAvailableWithoutRestrict();
            Iterator it = this.mAccessNetworkSelectionPolicies.iterator();
            while (it.hasNext()) {
                List<Threshold> listFindUnmatchedThresholds = ((AccessNetworkSelectionPolicy) it.next()).findUnmatchedThresholds(this.mWifiQualityMonitor, this.mCellularQualityMonitor);
                if (listFindUnmatchedThresholds != null && listFindUnmatchedThresholds.size() != 0) {
                    for (Threshold threshold : listFindUnmatchedThresholds) {
                        if (zIsIwlanAvailableWithoutRestrict && threshold.getAccessNetwork() == 5) {
                            arrayList.add(threshold);
                        }
                        if (zIsCellularAvailableWithoutRestrict && threshold.getAccessNetwork() != 5) {
                            if (threshold.getAccessNetwork() == this.mCellularAccessNetworkType) {
                                arrayList.add(threshold);
                            } else if (threshold.getGroupId() >= 0) {
                                arrayList2.add(Integer.valueOf(threshold.getGroupId()));
                            }
                        }
                    }
                }
            }
            int size = arrayList2.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayList2.get(i);
                i++;
                final int iIntValue = ((Integer) obj).intValue();
                arrayList.removeIf(new Predicate() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda9
                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj2) {
                        return AccessNetworkEvaluator.$r8$lambda$DZ__hilW5jhMuWbUWxd45vjVorA(iIntValue, (Threshold) obj2);
                    }
                });
            }
        }
        return arrayList;
    }

    public static /* synthetic */ boolean $r8$lambda$DZ__hilW5jhMuWbUWxd45vjVorA(int i, Threshold threshold) {
        return threshold.getGroupId() == i;
    }

    private void updateQualityMonitor() {
        int i;
        List listFindUnmatchedThresholds = findUnmatchedThresholds();
        if (listFindUnmatchedThresholds.size() == 0) {
            log("updateQualityMonitor empty unmatchedThresholds.");
            unregisterThresholdToQualityMonitor();
            return;
        }
        log("updateQualityMonitor");
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        HashMap map = new HashMap();
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        Iterator it = listFindUnmatchedThresholds.iterator();
        while (true) {
            i = 0;
            if (!it.hasNext()) {
                break;
            }
            Threshold threshold = (Threshold) it.next();
            if (threshold.getGroupId() >= 0) {
                linkedHashSet.add(Integer.valueOf(threshold.getGroupId()));
                int measurementType = threshold.getMeasurementType() | (threshold.getAccessNetwork() << 16);
                map.put(Integer.valueOf(measurementType), Integer.valueOf(((Integer) map.getOrDefault(Integer.valueOf(measurementType), 0)).intValue() + 1));
            }
        }
        ArrayList arrayList = new ArrayList(map.entrySet());
        arrayList.sort(Map.Entry.comparingByValue());
        int size = arrayList.size();
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            linkedHashSet2.add((Integer) ((Map.Entry) obj).getKey());
        }
        LinkedHashSet linkedHashSet3 = new LinkedHashSet();
        Iterator it2 = linkedHashSet2.iterator();
        while (it2.hasNext()) {
            final int iIntValue = ((Integer) it2.next()).intValue();
            linkedHashSet3.clear();
            Iterator it3 = listFindUnmatchedThresholds.iterator();
            while (true) {
                if (it3.hasNext()) {
                    Threshold threshold2 = (Threshold) it3.next();
                    if (iIntValue == ((threshold2.getAccessNetwork() << 16) | threshold2.getMeasurementType())) {
                        if (threshold2.getGroupId() < 0) {
                            break;
                        }
                    } else {
                        linkedHashSet3.add(Integer.valueOf(threshold2.getGroupId()));
                    }
                } else {
                    if (!linkedHashSet3.containsAll(linkedHashSet)) {
                        break;
                    }
                    listFindUnmatchedThresholds.removeIf(new Predicate() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda4
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj2) {
                            return AccessNetworkEvaluator.$r8$lambda$5sjgpDcUaq3BEzcFT5MR8WgHueM(iIntValue, (Threshold) obj2);
                        }
                    });
                    break;
                }
            }
        }
        registerThresholdsToQualityMonitor(listFindUnmatchedThresholds);
    }

    public static /* synthetic */ boolean $r8$lambda$5sjgpDcUaq3BEzcFT5MR8WgHueM(int i, Threshold threshold) {
        return i == (threshold.getMeasurementType() | (threshold.getAccessNetwork() << 16));
    }

    private void unregisterThresholdToQualityMonitor() {
        this.mWifiQualityMonitor.updateThresholdsForNetCapability(this.mNetCapability, this.mSlotIndex, null);
        this.mCellularQualityMonitor.updateThresholdsForNetCapability(this.mNetCapability, this.mSlotIndex, null);
    }

    private void registerThresholdsToQualityMonitor(List list) {
        if (list == null) {
            list = new ArrayList();
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Threshold threshold : list) {
            if (threshold.getAccessNetwork() == 5) {
                arrayList.add(threshold);
            } else {
                arrayList2.add(threshold);
            }
        }
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            log("  monitorWiFiThresholds th:" + ((Threshold) obj).toShortString());
        }
        int size2 = arrayList2.size();
        int i2 = 0;
        while (i2 < size2) {
            Object obj2 = arrayList2.get(i2);
            i2++;
            log("  monitorCellThresholds th:" + ((Threshold) obj2).toShortString());
        }
        this.mWifiQualityMonitor.updateThresholdsForNetCapability(this.mNetCapability, this.mSlotIndex, (Threshold[]) arrayList.toArray(new Threshold[0]));
        this.mCellularQualityMonitor.updateThresholdsForNetCapability(this.mNetCapability, this.mSlotIndex, (Threshold[]) arrayList2.toArray(new Threshold[0]));
    }

    protected void updateThrottleStatus(boolean z, long j, int i) {
        this.mRestrictManager.notifyThrottling(z, j, i);
    }

    protected int getPreferredMode() {
        if (this.mAllowIwlanForWfcActivation) {
            return 2;
        }
        if (this.mCoverage == 1) {
            return this.mSettingWfcRoamingMode;
        }
        return this.mSettingWfcMode;
    }

    private int getPreferredAccessNetwork() {
        int preferredMode = getPreferredMode();
        if (preferredMode == 0) {
            return 5;
        }
        if (preferredMode == 1) {
            return this.mCellularAccessNetworkType;
        }
        if (preferredMode != 2) {
            return this.mCellularAccessNetworkType;
        }
        return 5;
    }

    private boolean isRttSuccess() {
        return !isAccessNetworkAllowed(this.mCellularAccessNetworkType, 4) || this.mIsRttCheckSuccess;
    }

    private List evaluateAccessNetworkSelectionPolicy(boolean z, boolean z2) {
        int qnsIwlanHoRestrictReason;
        log("evaluateAccessNetworkSelectionPolicy");
        List list = this.mAccessNetworkSelectionPolicies;
        if (list == null || list.isEmpty()) {
            return new ArrayList();
        }
        ArrayList arrayList = new ArrayList();
        for (AccessNetworkSelectionPolicy accessNetworkSelectionPolicy : this.mAccessNetworkSelectionPolicies) {
            boolean z3 = z;
            boolean z4 = z2;
            if (accessNetworkSelectionPolicy.satisfiedByThreshold(this.mWifiQualityMonitor, this.mCellularQualityMonitor, z3, z4, this.mCellularAccessNetworkType)) {
                log("  satisfiedByThreshold TargetTransportType:" + QnsConstants.transportTypeToString(accessNetworkSelectionPolicy.getTargetTransportType()));
                if (accessNetworkSelectionPolicy.getTargetTransportType() == 2) {
                    if (!arrayList.contains(5)) {
                        arrayList.add(5);
                    }
                } else {
                    if (!arrayList.contains(Integer.valueOf(this.mCellularAccessNetworkType))) {
                        if (z4) {
                            arrayList.add(Integer.valueOf(this.mCellularAccessNetworkType));
                        } else {
                            arrayList.add(0);
                        }
                    }
                    int i = this.mCallType;
                    if ((i == 1 || i == 3) && accessNetworkSelectionPolicy.satisfiedWithWifiLowSignalStrength() && ((qnsIwlanHoRestrictReason = this.mConfigManager.getQnsIwlanHoRestrictReason()) == 2 || qnsIwlanHoRestrictReason == 1)) {
                        log("WWAN decision with Wi-Fi low signalStrength in Voice call");
                        this.mRestrictManager.increaseCounterToRestrictIwlanInCall();
                    }
                }
            }
            z = z3;
            z2 = z4;
        }
        boolean z5 = z;
        boolean z6 = z2;
        if (!isNotifiedQualifiedAccessNetworkTypes()) {
            if (arrayList.size() == 0) {
                arrayList.add(Integer.valueOf(getPreferredAccessNetwork()));
                log("  no candidate access network, use preferred:" + QnsUtils.getStringAccessNetworkTypes(arrayList));
            } else if (arrayList.size() > 1) {
                arrayList.remove(Integer.valueOf(getPreferredAccessNetwork()));
                arrayList.add(0, Integer.valueOf(getPreferredAccessNetwork()));
                log("  two more candidate access network, use preferred:" + QnsUtils.getStringAccessNetworkTypes(arrayList));
            }
        }
        if (z5 && z6 && this.mConfigManager.isOverrideImsPreferenceSupported()) {
            if (!arrayList.isEmpty() && ((Integer) arrayList.get(0)).intValue() != 5 && getPreferredMode() == 1 && isAccessNetworkAllowed(((Integer) arrayList.get(0)).intValue(), this.mNetCapability)) {
                if (!arrayList.contains(5)) {
                    arrayList.add(5);
                    log("  add a second accessNetworkTypes : " + QnsUtils.getStringAccessNetworkTypes(arrayList));
                }
            } else if (arrayList.isEmpty() && !this.mLastQualifiedAccessNetworkTypes.isEmpty() && ((Integer) this.mLastQualifiedAccessNetworkTypes.get(0)).intValue() != 5 && getPreferredMode() == 1 && isAccessNetworkAllowed(((Integer) this.mLastQualifiedAccessNetworkTypes.get(0)).intValue(), this.mNetCapability) && !this.mLastQualifiedAccessNetworkTypes.contains(5)) {
                arrayList.addAll(this.mLastQualifiedAccessNetworkTypes);
                arrayList.add(5);
                log("  add a second accessNetworkTypes in existing mLastQualifiedAccessNetworkTypes : " + QnsUtils.getStringAccessNetworkTypes(arrayList));
            }
        }
        log("  accessNetworkTypes:" + QnsUtils.getStringAccessNetworkTypes(arrayList));
        return arrayList;
    }

    private void reevaluateLastNotifiedSecondAccessNetwork() {
        if (this.mConfigManager.isOverrideImsPreferenceSupported() && this.mLastQualifiedAccessNetworkTypes.size() > 1 && ((Integer) this.mLastQualifiedAccessNetworkTypes.get(1)).intValue() == 5) {
            if (isAccessNetworkAllowed(this.mCellularAccessNetworkType, this.mNetCapability) && getPreferredMode() == 1) {
                return;
            }
            log("reevaluateLastNotifiedSecondAccessNetwork, Removed a second access network");
            reportQualifiedNetwork(new ArrayList(List.of((Integer) this.mLastQualifiedAccessNetworkTypes.get(0))));
        }
    }

    private Map buildAccessNetworkSelectionPolicy(boolean z) {
        if (this.mAnspPolicyMap == null || z) {
            log("Building list of AccessNetworkSelectionPolicy.");
            Map mapBuild = AccessNetworkSelectionPolicyBuilder.build(this.mConfigManager, this.mNetCapability);
            this.mAnspPolicyMap = mapBuild;
            mapBuild.values().forEach(new Consumer() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$buildAccessNetworkSelectionPolicy$8((List) obj);
                }
            });
        }
        return this.mAnspPolicyMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildAccessNetworkSelectionPolicy$8(List list) {
        list.stream().map(new Function() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda6
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AccessNetworkEvaluator.m46$r8$lambda$sX3UubyousdV04bcmLR9sZs5o8((AccessNetworkSelectionPolicy) obj);
            }
        }).forEach(new Consumer() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda7
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.log((String) obj);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$sX3UubyousdV04bcmLR9sZs-5o8, reason: not valid java name */
    public static /* synthetic */ String m46$r8$lambda$sX3UubyousdV04bcmLR9sZs5o8(AccessNetworkSelectionPolicy accessNetworkSelectionPolicy) {
        return " retriMap ANSP=" + accessNetworkSelectionPolicy;
    }

    private void updateAccessNetworkSelectionPolicy() {
        int i = 0;
        Map mapBuildAccessNetworkSelectionPolicy = buildAccessNetworkSelectionPolicy(false);
        if (mapBuildAccessNetworkSelectionPolicy == null) {
            mapBuildAccessNetworkSelectionPolicy = new HashMap();
        }
        log("Create a list of AccessNetworkSelectionPolicy that match the preconditions.");
        AccessNetworkSelectionPolicy.PreCondition matchingPreCondition = getMatchingPreCondition();
        ArrayList arrayList = new ArrayList();
        List<AccessNetworkSelectionPolicy> list = (List) mapBuildAccessNetworkSelectionPolicy.get(matchingPreCondition);
        if (list != null) {
            for (AccessNetworkSelectionPolicy accessNetworkSelectionPolicy : list) {
                if (accessNetworkSelectionPolicy.satisfyPrecondition(matchingPreCondition) && !this.mDataConnectionStatusTracker.isConnectionInProgress() && (!isNotifiedQualifiedAccessNetworkTypes() || getLastQualifiedTransportType() != accessNetworkSelectionPolicy.getTargetTransportType())) {
                    arrayList.add(accessNetworkSelectionPolicy);
                }
            }
        }
        if (this.mAccessNetworkSelectionPolicies.equals(arrayList)) {
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                Object obj = arrayList.get(i2);
                i2++;
                log("  Matched ANSP=" + ((AccessNetworkSelectionPolicy) obj));
            }
        }
        int size2 = arrayList.size();
        while (i < size2) {
            Object obj2 = arrayList.get(i);
            i++;
            log("  Found new ANSP=" + ((AccessNetworkSelectionPolicy) obj2));
        }
        this.mAccessNetworkSelectionPolicies = arrayList;
    }

    private AccessNetworkSelectionPolicy.PreCondition getMatchingPreCondition() {
        int i = this.mCallType;
        int i2 = this.mNetCapability;
        int i3 = 1;
        if ((i2 == 10 || i2 == 4) && i == 3) {
            i = 1;
        }
        int sipDialogSessionPolicy = this.mConfigManager.getSipDialogSessionPolicy();
        if (i == 0 && this.mSipDialogSessionState) {
            if (sipDialogSessionPolicy > 0) {
                log("apply sipDialogPolicy:" + QnsConstants.qnsSipDialogSessionPolicyToString(sipDialogSessionPolicy));
            }
            if (sipDialogSessionPolicy == 1) {
                i = 1;
            } else if (sipDialogSessionPolicy == 2) {
                i = 2;
            }
        }
        if (this.mConfigManager.hasThresholdGapWithGuardTimer()) {
            int lastQualifiedTransportType = getLastQualifiedTransportType();
            if (lastQualifiedTransportType != 2 && this.mRestrictManager.hasRestrictionType(2, 1)) {
                i3 = 2;
            } else if (lastQualifiedTransportType == 1 || !this.mRestrictManager.hasRestrictionType(1, 1)) {
                i3 = 0;
            }
            return new AccessNetworkSelectionPolicy.GuardingPreCondition(i, getPreferredMode(), this.mCoverage, i3);
        }
        return new AccessNetworkSelectionPolicy.PreCondition(i, getPreferredMode(), this.mCoverage);
    }

    private String evaluateSpecificReasonToString(int i) {
        if (i == 0) {
            return "EVALUATE_SPECIFIC_REASON_NONE";
        }
        if (i == 1) {
            return "EVALUATE_SPECIFIC_REASON_IWLAN_DISABLE";
        }
        if (i == 2) {
            return "EVALUATE_SPECIFIC_REASON_DATA_DISCONNECTED";
        }
        if (i == 3) {
            return "EVALUATE_SPECIFIC_REASON_DATA_FAILED";
        }
        if (i == 4) {
            return "EVALUATE_SPECIFIC_REASON_DATA_CONNECTED";
        }
        return "UNKNOWN";
    }

    private boolean isCrossWfcAllowed(boolean z) {
        if (this.mConfigManager.getRatPreference(this.mNetCapability) == 2) {
            return true;
        }
        return !z;
    }

    class EvaluatorEventHandler extends Handler {
        EvaluatorEventHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            AccessNetworkEvaluator.this.log("handleMessage msg=" + message.what);
            QnsAsyncResult qnsAsyncResult = (QnsAsyncResult) message.obj;
            int i = message.what;
            if (i == 100) {
                AccessNetworkEvaluator.this.onTryWfcConnectionStateChanged(true);
                return;
            }
            if (i == 101) {
                AccessNetworkEvaluator.this.onTryWfcConnectionStateChanged(false);
                return;
            }
            if (i == 10000) {
                AccessNetworkEvaluator.this.onIwlanNetworkStatusChanged((IwlanNetworkStatusTracker.IwlanAvailabilityInfo) qnsAsyncResult.mResult);
                return;
            }
            if (i == 10001) {
                AccessNetworkEvaluator.this.onQnsTelephonyInfoChanged((QnsTelephonyListener.QnsTelephonyInfo) qnsAsyncResult.mResult);
                return;
            }
            if (i == 10008) {
                AccessNetworkEvaluator.this.onProvisioningInfoChanged((QnsProvisioningListener.QnsProvisioningInfo) qnsAsyncResult.mResult);
                return;
            }
            switch (i) {
                case 7:
                    AccessNetworkEvaluator.this.onWfcEnabledChanged(true, false);
                    break;
                case 8:
                    AccessNetworkEvaluator.this.onWfcEnabledChanged(false, false);
                    break;
                case 9:
                    AccessNetworkEvaluator.this.onWfcModeChanged(0, false);
                    break;
                case 10:
                    AccessNetworkEvaluator.this.onWfcModeChanged(1, false);
                    break;
                case 11:
                    AccessNetworkEvaluator.this.onWfcModeChanged(2, false);
                    break;
                case 12:
                    AccessNetworkEvaluator.this.onWfcEnabledChanged(true, true);
                    break;
                case 13:
                    AccessNetworkEvaluator.this.onWfcEnabledChanged(false, true);
                    break;
                case 14:
                    AccessNetworkEvaluator.this.onWfcModeChanged(0, true);
                    break;
                case 15:
                    AccessNetworkEvaluator.this.onWfcModeChanged(1, true);
                    break;
                case 16:
                    AccessNetworkEvaluator.this.onWfcModeChanged(2, true);
                    break;
                default:
                    switch (i) {
                        case 21:
                            AccessNetworkEvaluator.this.onWfcPlatformChanged(true);
                            break;
                        case 22:
                            AccessNetworkEvaluator.this.onWfcPlatformChanged(false);
                            break;
                        case 23:
                            AccessNetworkEvaluator.this.onSimAbsent();
                            break;
                        default:
                            switch (i) {
                                case 10004:
                                    AccessNetworkEvaluator.this.onRestrictInfoChanged();
                                    break;
                                case 10005:
                                    AccessNetworkEvaluator.this.onSetCallType(((Integer) qnsAsyncResult.mResult).intValue());
                                    break;
                                case 10006:
                                    AccessNetworkEvaluator.this.onDataConnectionStateChanged((DataConnectionStatusTracker.DataConnectionChangedInfo) qnsAsyncResult.mResult);
                                    break;
                                default:
                                    switch (i) {
                                        case 10010:
                                            AccessNetworkEvaluator.this.onImsRegStateChanged((QnsImsManager.ImsRegistrationState) qnsAsyncResult.mResult);
                                            break;
                                        case 10011:
                                            AccessNetworkEvaluator.this.onRttStatusChanged(((Boolean) qnsAsyncResult.mResult).booleanValue());
                                            break;
                                        case 10012:
                                            AccessNetworkEvaluator.this.onSipDialogSessionStateChanged(((Boolean) qnsAsyncResult.mResult).booleanValue());
                                            break;
                                        case 10013:
                                            AccessNetworkEvaluator.this.onImsCallDisconnectCauseChanged((ImsReasonInfo) qnsAsyncResult.mResult);
                                            break;
                                        default:
                                            AccessNetworkEvaluator.this.log("never reach here msg=" + message.what);
                                            break;
                                    }
                                    break;
                            }
                            break;
                    }
                    break;
            }
        }
    }

    class ThresholdListener extends ThresholdCallback implements ThresholdCallback.WifiThresholdListener, ThresholdCallback.CellularThresholdListener {
        ThresholdListener(Executor executor) {
            init(executor);
        }

        @Override // com.android.telephony.qns.ThresholdCallback.WifiThresholdListener
        public void onWifiThresholdChanged(Threshold[] thresholdArr) {
            AccessNetworkEvaluator.this.onWiFiQualityChanged(thresholdArr);
        }

        @Override // com.android.telephony.qns.ThresholdCallback.CellularThresholdListener
        public void onCellularThresholdChanged(Threshold[] thresholdArr) {
            AccessNetworkEvaluator.this.onCellularQualityChanged(thresholdArr);
        }
    }

    void dump(final PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "ANE[" + QnsUtils.getNameOfNetCapability(this.mNetCapability) + "_" + this.mSlotIndex + "]:");
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("mInitialized=");
        sb.append(this.mInitialized);
        printWriter.println(sb.toString());
        printWriter.println(str + "mQualifiedNetworksChangedRegistrant size=" + this.mQualifiedNetworksChangedRegistrants.size());
        printWriter.println(str + "mCellularAccessNetworkType=" + QnsConstants.accessNetworkTypeToString(this.mCellularAccessNetworkType) + ", mLatestAvailableCellularAccessNetwork=" + QnsConstants.accessNetworkTypeToString(this.mLatestAvailableCellularAccessNetwork) + ", mIsNotifiedLastQualifiedAccessNetworkTypes=" + this.mIsNotifiedLastQualifiedAccessNetworkTypes);
        StringBuilder sb2 = new StringBuilder();
        sb2.append(str);
        sb2.append("mLastQualifiedAccessNetworkTypes=");
        printWriter.print(sb2.toString());
        this.mLastQualifiedAccessNetworkTypes.forEach(new Consumer() { // from class: com.android.telephony.qns.AccessNetworkEvaluator$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                printWriter.print(QnsConstants.accessNetworkTypeToString(((Integer) obj).intValue()) + "|");
            }
        });
        StringBuilder sb3 = new StringBuilder(", mIsNotifiedLastQualifiedAccessNetworkTypes=");
        sb3.append(this.mIsNotifiedLastQualifiedAccessNetworkTypes);
        printWriter.println(sb3.toString());
        printWriter.println(str + "mCellularAvailable=" + this.mCellularAvailable + ", mIwlanAvailable=" + this.mIwlanAvailable + ", mIsCrossWfc=" + QnsConstants.callTypeToString(this.mCallType) + ", mCoverage" + QnsConstants.coverageToString(this.mCoverage));
        printWriter.println(str + "mWfcPlatformEnabled=" + this.mWfcPlatformEnabled + ", mSettingWfcEnabled=" + this.mSettingWfcEnabled + ", mSettingWfcMode=" + QnsConstants.preferenceToString(this.mSettingWfcMode) + ", mSettingWfcRoamingEnabled=" + this.mSettingWfcRoamingEnabled + ", mSettingWfcRoamingMode=" + QnsConstants.preferenceToString(this.mSettingWfcRoamingMode) + ", mAllowIwlanForWfcActivation=" + this.mAllowIwlanForWfcActivation);
        StringBuilder sb4 = new StringBuilder();
        sb4.append(str);
        sb4.append("mLastProvisioningInfo=");
        sb4.append(this.mLastProvisioningInfo);
        printWriter.println(sb4.toString());
        StringBuilder sb5 = new StringBuilder();
        sb5.append(str);
        sb5.append("mAccessNetworkSelectionPolicies=");
        sb5.append(this.mAccessNetworkSelectionPolicies);
        printWriter.println(sb5.toString());
        printWriter.println(str + "mAnspPolicyMap=" + this.mAnspPolicyMap);
        printWriter.println(str + "mCachedTransportTypeForEmergencyInitialConnect" + this.mCachedTransportTypeForEmergencyInitialConnect);
        this.mRestrictManager.dump(printWriter, str + "  ");
    }

    boolean getSipDialogSessionState() {
        return this.mSipDialogSessionState;
    }

    private void sendMetricsForQualifiedNetworks(QualifiedNetworksServiceImpl.QualifiedNetworksInfo qualifiedNetworksInfo) {
        if (!this.mCellularAvailable || !this.mIwlanAvailable || this.mCellularAccessNetworkType == 0 || this.mLastEvaluateSpecificReason == 2) {
            return;
        }
        this.mQnsMetrics.reportAtomForQualifiedNetworks(qualifiedNetworksInfo, this.mSlotIndex, this.mDataConnectionStatusTracker.getLastTransportType(), this.mCoverage, this.mSettingWfcEnabled, this.mSettingWfcRoamingEnabled, this.mSettingWfcMode, this.mSettingWfcRoamingMode, this.mCellularAccessNetworkType, this.mIwlanAvailable, this.mIsCrossWfc, this.mRestrictManager, this.mCellularQualityMonitor, this.mWifiQualityMonitor, this.mCallType);
    }

    private void sendMetricsForCallTypeChanged(int i, int i2) {
        this.mQnsMetrics.reportAtomForCallTypeChanged(this.mNetCapability, this.mSlotIndex, i, i2, this.mRestrictManager, this.mDataConnectionStatusTracker.getLastTransportType());
    }

    private void sendMetricsForDataConnectionChanged(DataConnectionStatusTracker.DataConnectionChangedInfo dataConnectionChangedInfo) {
        this.mQnsMetrics.reportAtomForDataConnectionChanged(this.mNetCapability, this.mSlotIndex, dataConnectionChangedInfo, this.mConfigManager.getCarrierId());
    }

    private void sendMetricsForImsCallDropStats() {
        this.mQnsMetrics.reportAtomForImsCallDropStats(this.mNetCapability, this.mSlotIndex, this.mRestrictManager, this.mCellularQualityMonitor, this.mWifiQualityMonitor, this.mDataConnectionStatusTracker.getLastTransportType(), this.mCellularAccessNetworkType);
    }
}
