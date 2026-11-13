package com.android.telephony.qns;

import android.content.Context;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.telephony.BarringInfo;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.NrVopsSupportInfo;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.MediaQualityStatus;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
class QnsTelephonyListener {
    private static final Archiving sArchivingPreciseDataConnectionState = new Archiving();
    private int mCallState;
    private final Context mContext;
    private int mCoverage;
    private final Handler mHandler;
    private final HandlerThread mHandlerThread;
    private final String mLogTag;
    private final int mSlotIndex;
    private int mSubId;
    private final SubscriptionManager mSubscriptionManager;
    final SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionsChangeListener;
    TelephonyListener mTelephonyListener;
    QnsRegistrantList mCallStateListener = new QnsRegistrantList();
    QnsRegistrantList mSrvccStateListener = new QnsRegistrantList();
    QnsRegistrantList mSubscriptionIdListener = new QnsRegistrantList();
    QnsRegistrantList mIwlanServiceStateListener = new QnsRegistrantList();
    QnsRegistrantList mImsCallDropDisconnectCauseListener = new QnsRegistrantList();
    List mCallStatesConsumerList = new ArrayList();
    List mSrvccStateConsumerList = new ArrayList();
    List mMediaQualityConsumerList = new ArrayList();
    protected ConcurrentHashMap mQnsTelephonyInfoRegistrantMap = new ConcurrentHashMap();
    protected ConcurrentHashMap mNetCapabilityRegistrantMap = new ConcurrentHashMap();
    protected QnsTelephonyInfo mLastQnsTelephonyInfo = new QnsTelephonyInfo(this);
    protected QnsTelephonyInfoIms mLastQnsTelephonyInfoIms = new QnsTelephonyInfoIms();
    protected ServiceState mLastServiceState = new ServiceState();
    protected HashMap mLastPreciseDataConnectionState = new HashMap();

    public interface OnBarringInfoListener {
        void onBarringInfoChanged(BarringInfo barringInfo);
    }

    public interface OnCallStateListener {
        void onCallStateChanged(int i);
    }

    public interface OnImsCallDisconnectCauseListener {
        void onImsCallDisconnectCauseChanged(ImsReasonInfo imsReasonInfo);
    }

    public interface OnPreciseDataConnectionStateListener {
        void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState);
    }

    public interface OnServiceStateListener {
        void onServiceStateChanged(ServiceState serviceState);
    }

    public interface OnSrvccStateChangedCallback {
        void onSrvccStateChanged(int i);
    }

    private static int registrationStateToServiceState(int i) {
        return (i == 1 || i == 5) ? 0 : 1;
    }

    QnsTelephonyListener(Context context, int i) {
        SubscriptionManager.OnSubscriptionsChangedListener onSubscriptionsChangedListener = new SubscriptionManager.OnSubscriptionsChangedListener() { // from class: com.android.telephony.qns.QnsTelephonyListener.1
            @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
            public void onSubscriptionsChanged() {
                int subId = QnsUtils.getSubId(QnsTelephonyListener.this.mContext, QnsTelephonyListener.this.mSlotIndex);
                if (QnsTelephonyListener.this.mSubId == subId || subId == -1) {
                    return;
                }
                QnsTelephonyListener qnsTelephonyListener = QnsTelephonyListener.this;
                qnsTelephonyListener.stopTelephonyListener(qnsTelephonyListener.mSubId);
                QnsTelephonyListener.this.mSubId = subId;
                QnsTelephonyListener.this.onSubscriptionIdChanged(subId);
                QnsTelephonyListener.this.startTelephonyListener(subId);
            }
        };
        this.mSubscriptionsChangeListener = onSubscriptionsChangedListener;
        this.mLogTag = QnsTelephonyListener.class.getSimpleName() + "_" + i;
        this.mSlotIndex = i;
        this.mContext = context;
        SubscriptionManager subscriptionManager = (SubscriptionManager) context.getSystemService(SubscriptionManager.class);
        this.mSubscriptionManager = subscriptionManager;
        HandlerThread handlerThread = new HandlerThread(QnsTelephonyListener.class.getSimpleName());
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        Handler handler = new Handler(handlerThread.getLooper());
        this.mHandler = handler;
        int subId = QnsUtils.getSubId(context, i);
        this.mSubId = subId;
        startTelephonyListener(subId);
        if (subscriptionManager != null) {
            subscriptionManager.addOnSubscriptionsChangedListener(new QnsUtils.QnsExecutor(handler), onSubscriptionsChangedListener);
        }
    }

    protected void notifyQnsTelephonyInfo(QnsTelephonyInfo qnsTelephonyInfo) {
        QnsAsyncResult qnsAsyncResult;
        for (Integer num : this.mQnsTelephonyInfoRegistrantMap.keySet()) {
            if (num.intValue() == 4 || num.intValue() == 10) {
                qnsAsyncResult = new QnsAsyncResult(null, this.mLastQnsTelephonyInfoIms, null);
            } else {
                qnsAsyncResult = new QnsAsyncResult(null, qnsTelephonyInfo, null);
            }
            ((QnsRegistrantList) this.mQnsTelephonyInfoRegistrantMap.get(num)).notifyRegistrants(qnsAsyncResult);
        }
    }

    protected void notifyQnsTelephonyInfoIms(QnsTelephonyInfoIms qnsTelephonyInfoIms) {
        QnsAsyncResult qnsAsyncResult = new QnsAsyncResult(null, qnsTelephonyInfoIms, null);
        QnsRegistrantList qnsRegistrantList = (QnsRegistrantList) this.mQnsTelephonyInfoRegistrantMap.get(4);
        QnsRegistrantList qnsRegistrantList2 = (QnsRegistrantList) this.mQnsTelephonyInfoRegistrantMap.get(10);
        if (qnsRegistrantList != null) {
            qnsRegistrantList.notifyRegistrants(qnsAsyncResult);
        }
        if (qnsRegistrantList2 != null) {
            qnsRegistrantList2.notifyRegistrants(qnsAsyncResult);
        }
    }

    protected void notifyIwlanServiceStateInfo(boolean z) {
        this.mIwlanServiceStateListener.notifyResult(Boolean.valueOf(z));
    }

    protected void notifyPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
        List<Integer> netCapabilitiesFromApnTypeBitmask = QnsUtils.getNetCapabilitiesFromApnTypeBitmask(preciseDataConnectionState.getApnSetting().getApnTypeBitmask());
        QnsAsyncResult qnsAsyncResult = new QnsAsyncResult(null, preciseDataConnectionState, null);
        for (Integer num : netCapabilitiesFromApnTypeBitmask) {
            int iIntValue = num.intValue();
            PreciseDataConnectionState lastPreciseDataConnectionState = getLastPreciseDataConnectionState(iIntValue);
            if (lastPreciseDataConnectionState == null || !lastPreciseDataConnectionState.equals(preciseDataConnectionState)) {
                this.mLastPreciseDataConnectionState.put(num, preciseDataConnectionState);
                sArchivingPreciseDataConnectionState.put(this.mSubId, preciseDataConnectionState.getTransportType(), iIntValue, preciseDataConnectionState);
                QnsRegistrantList qnsRegistrantList = (QnsRegistrantList) this.mNetCapabilityRegistrantMap.get(num);
                if (qnsRegistrantList != null) {
                    qnsRegistrantList.notifyRegistrants(qnsAsyncResult);
                }
            } else {
                log("onPreciseDataConnectionStateChanged state received for netCapability is same:" + iIntValue);
            }
        }
    }

    QnsTelephonyInfo getLastQnsTelephonyInfo() {
        return this.mLastQnsTelephonyInfo;
    }

    PreciseDataConnectionState getLastPreciseDataConnectionState(int i) {
        return (PreciseDataConnectionState) this.mLastPreciseDataConnectionState.get(Integer.valueOf(i));
    }

    void registerQnsTelephonyInfoChanged(int i, Handler handler, int i2, Object obj, boolean z) {
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i2, obj);
            QnsRegistrantList qnsRegistrantList = (QnsRegistrantList) this.mQnsTelephonyInfoRegistrantMap.get(Integer.valueOf(i));
            if (qnsRegistrantList == null) {
                qnsRegistrantList = new QnsRegistrantList();
                this.mQnsTelephonyInfoRegistrantMap.put(Integer.valueOf(i), qnsRegistrantList);
            }
            qnsRegistrantList.add(qnsRegistrant);
            if (z) {
                qnsRegistrant.notifyRegistrant(new QnsAsyncResult(null, getLastQnsTelephonyInfo(), null));
            }
        }
    }

    void registerPreciseDataConnectionStateChanged(int i, Handler handler, int i2, Object obj, boolean z) {
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i2, obj);
            QnsRegistrantList qnsRegistrantList = (QnsRegistrantList) this.mNetCapabilityRegistrantMap.get(Integer.valueOf(i));
            if (qnsRegistrantList == null) {
                qnsRegistrantList = new QnsRegistrantList();
                this.mNetCapabilityRegistrantMap.put(Integer.valueOf(i), qnsRegistrantList);
            }
            qnsRegistrantList.add(qnsRegistrant);
            PreciseDataConnectionState lastPreciseDataConnectionState = getLastPreciseDataConnectionState(i);
            if (!z || lastPreciseDataConnectionState == null) {
                return;
            }
            qnsRegistrant.notifyRegistrant(new QnsAsyncResult(null, lastPreciseDataConnectionState, null));
        }
    }

    void registerCallStateListener(Handler handler, int i, Object obj, boolean z) {
        log("registerCallStateListener");
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i, obj);
            this.mCallStateListener.add(qnsRegistrant);
            if (z) {
                qnsRegistrant.notifyRegistrant(new QnsAsyncResult(null, Integer.valueOf(this.mCallState), null));
            }
        }
    }

    void registerSrvccStateListener(Handler handler, int i, Object obj) {
        log("registerSrvccStateListener");
        if (handler != null) {
            this.mSrvccStateListener.add(new QnsRegistrant(handler, i, obj));
        }
    }

    void registerSubscriptionIdListener(Handler handler, int i, Object obj) {
        log("registerSubscriptionIdListener");
        if (handler != null) {
            this.mSubscriptionIdListener.add(new QnsRegistrant(handler, i, obj));
        }
    }

    void registerIwlanServiceStateListener(Handler handler, int i, Object obj) {
        log("registerIwlanServiceStateListener");
        if (handler != null) {
            QnsRegistrant qnsRegistrant = new QnsRegistrant(handler, i, obj);
            this.mIwlanServiceStateListener.add(qnsRegistrant);
            NetworkRegistrationInfo networkRegistrationInfo = this.mLastServiceState.getNetworkRegistrationInfo(2, 2);
            if (networkRegistrationInfo != null) {
                qnsRegistrant.notifyRegistrant(new QnsAsyncResult(null, Boolean.valueOf(networkRegistrationInfo.isNetworkRegistered()), null));
            }
        }
    }

    void registerImsCallDropDisconnectCauseListener(Handler handler, int i, Object obj) {
        log("registerImsCallDropDisconnectCauseListener");
        if (handler != null) {
            this.mImsCallDropDisconnectCauseListener.add(new QnsRegistrant(handler, i, obj));
        }
    }

    void unregisterQnsTelephonyInfoChanged(int i, Handler handler) {
        QnsRegistrantList qnsRegistrantList;
        if (handler == null || (qnsRegistrantList = (QnsRegistrantList) this.mQnsTelephonyInfoRegistrantMap.get(Integer.valueOf(i))) == null) {
            return;
        }
        qnsRegistrantList.remove(handler);
    }

    void unregisterPreciseDataConnectionStateChanged(int i, Handler handler) {
        QnsRegistrantList qnsRegistrantList;
        if (handler == null || (qnsRegistrantList = (QnsRegistrantList) this.mNetCapabilityRegistrantMap.get(Integer.valueOf(i))) == null) {
            return;
        }
        qnsRegistrantList.remove(handler);
    }

    void unregisterCallStateChanged(Handler handler) {
        log("unregisterCallStateChanged");
        if (handler != null) {
            this.mCallStateListener.remove(handler);
        }
    }

    void unregisterSrvccStateChanged(Handler handler) {
        log("unregisterSrvccStateChanged");
        if (handler != null) {
            this.mSrvccStateListener.remove(handler);
        }
    }

    void unregisterSubscriptionIdChanged(Handler handler) {
        log("unregisterSubscriptionIdChanged");
        if (handler != null) {
            this.mSubscriptionIdListener.remove(handler);
        }
    }

    void unregisterIwlanServiceStateChanged(Handler handler) {
        log("unregisterIwlanServiceStateChanged");
        if (handler != null) {
            this.mIwlanServiceStateListener.remove(handler);
        }
    }

    void unregisterImsCallDropDisconnectCauseListener(Handler handler) {
        log("unregisterImsCallDropDisconnectCauseListener");
        if (handler != null) {
            this.mImsCallDropDisconnectCauseListener.remove(handler);
        }
    }

    private void createTelephonyListener() {
        if (this.mTelephonyListener == null) {
            TelephonyListener telephonyListener = new TelephonyListener(this.mContext.getMainExecutor());
            this.mTelephonyListener = telephonyListener;
            telephonyListener.setServiceStateListener(new OnServiceStateListener() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda0
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnServiceStateListener
                public final void onServiceStateChanged(ServiceState serviceState) {
                    this.f$0.lambda$createTelephonyListener$0(serviceState);
                }
            });
            this.mTelephonyListener.setPreciseDataConnectionStateListener(new OnPreciseDataConnectionStateListener() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda1
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnPreciseDataConnectionStateListener
                public final void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
                    this.f$0.lambda$createTelephonyListener$1(preciseDataConnectionState);
                }
            });
            this.mTelephonyListener.setBarringInfoListener(new OnBarringInfoListener() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda2
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnBarringInfoListener
                public final void onBarringInfoChanged(BarringInfo barringInfo) {
                    this.f$0.lambda$createTelephonyListener$2(barringInfo);
                }
            });
            this.mTelephonyListener.setCallStateListener(new OnCallStateListener() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda3
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnCallStateListener
                public final void onCallStateChanged(int i) {
                    this.f$0.lambda$createTelephonyListener$3(i);
                }
            });
            this.mTelephonyListener.setSrvccStateListener(new OnSrvccStateChangedCallback() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda4
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnSrvccStateChangedCallback
                public final void onSrvccStateChanged(int i) {
                    this.f$0.lambda$createTelephonyListener$4(i);
                }
            });
            this.mTelephonyListener.setImsCallDisconnectCauseListener(new OnImsCallDisconnectCauseListener() { // from class: com.android.telephony.qns.QnsTelephonyListener$$ExternalSyntheticLambda5
                @Override // com.android.telephony.qns.QnsTelephonyListener.OnImsCallDisconnectCauseListener
                public final void onImsCallDisconnectCauseChanged(ImsReasonInfo imsReasonInfo) {
                    this.f$0.lambda$createTelephonyListener$5(imsReasonInfo);
                }
            });
        }
    }

    protected void stopTelephonyListener(int i) {
        TelephonyListener telephonyListener = this.mTelephonyListener;
        if (telephonyListener == null) {
            return;
        }
        telephonyListener.unregister(i);
        cleanupQnsTelephonyListenerSettings();
    }

    protected void startTelephonyListener(int i) {
        if (i == -1) {
            return;
        }
        if (this.mTelephonyListener == null) {
            createTelephonyListener();
        }
        this.mTelephonyListener.register(this.mContext, i);
    }

    private void cleanupQnsTelephonyListenerSettings() {
        log("cleanupQnsTelephonyListenerSettings");
        this.mLastQnsTelephonyInfo = new QnsTelephonyInfo(this);
        this.mLastQnsTelephonyInfoIms = new QnsTelephonyInfoIms();
        this.mLastServiceState = new ServiceState();
        this.mLastPreciseDataConnectionState = new HashMap();
        this.mCallState = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onServiceStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$0(ServiceState serviceState) {
        QnsTelephonyInfo qnsTelephonyInfo = new QnsTelephonyInfo(this, this.mLastQnsTelephonyInfo);
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 2);
        NetworkRegistrationInfo networkRegistrationInfo2 = this.mLastServiceState.getNetworkRegistrationInfo(2, 2);
        if (networkRegistrationInfo != null && (networkRegistrationInfo2 == null || networkRegistrationInfo.isNetworkRegistered() != networkRegistrationInfo2.isNetworkRegistered())) {
            log("Iwlan is in service: " + networkRegistrationInfo.isNetworkRegistered());
            notifyIwlanServiceStateInfo(networkRegistrationInfo.isNetworkRegistered());
        }
        NetworkRegistrationInfo networkRegistrationInfo3 = serviceState.getNetworkRegistrationInfo(2, 1);
        NetworkRegistrationInfo networkRegistrationInfo4 = this.mLastServiceState.getNetworkRegistrationInfo(2, 1);
        NetworkRegistrationInfo networkRegistrationInfo5 = serviceState.getNetworkRegistrationInfo(1, 1);
        if (networkRegistrationInfo5 != null) {
            qnsTelephonyInfo.setVoiceNetworkType(networkRegistrationInfo5.getAccessNetworkTechnology());
        }
        if (networkRegistrationInfo3 != null) {
            qnsTelephonyInfo.setDataNetworkType(networkRegistrationInfo3.getAccessNetworkTechnology());
            qnsTelephonyInfo.setDataRegState(registrationStateToServiceState(networkRegistrationInfo3.getNetworkRegistrationState()));
            if (!networkRegistrationInfo3.isNetworkRoaming()) {
                this.mCoverage = 0;
            } else {
                this.mCoverage = 1;
            }
            qnsTelephonyInfo.setRegisteredPlmn(networkRegistrationInfo3.getRegisteredPlmn());
            qnsTelephonyInfo.setCoverage(this.mCoverage == 1);
        } else {
            qnsTelephonyInfo.setRegisteredPlmn(null);
        }
        boolean z = this.mLastServiceState.getState() != 3 && serviceState.getState() == 3;
        if ((networkRegistrationInfo4 == null || !networkRegistrationInfo4.isNetworkRegistered() || z) && networkRegistrationInfo3 != null && networkRegistrationInfo3.isNetworkRegistered()) {
            qnsTelephonyInfo.setCellularAvailable(true);
        }
        if (networkRegistrationInfo4 != null && networkRegistrationInfo4.isNetworkRegistered() && (networkRegistrationInfo3 == null || !networkRegistrationInfo3.isNetworkRegistered())) {
            qnsTelephonyInfo.setCellularAvailable(false);
        }
        boolean zIsSupportVoPS = isSupportVoPS(networkRegistrationInfo3);
        boolean zIsSupportEmergencyService = isSupportEmergencyService(networkRegistrationInfo3);
        boolean z2 = zIsSupportVoPS != this.mLastQnsTelephonyInfoIms.getVopsSupport();
        boolean z3 = zIsSupportEmergencyService != this.mLastQnsTelephonyInfoIms.getVopsEmergencySupport();
        if (!qnsTelephonyInfo.equals(this.mLastQnsTelephonyInfo)) {
            StringBuilder sb = new StringBuilder();
            if (qnsTelephonyInfo.getVoiceNetworkType() != this.mLastQnsTelephonyInfo.getVoiceNetworkType()) {
                sb.append(" voiceTech:");
                sb.append(qnsTelephonyInfo.getVoiceNetworkType());
            }
            if (qnsTelephonyInfo.getDataNetworkType() != this.mLastQnsTelephonyInfo.getDataNetworkType()) {
                sb.append(" dataTech:");
                sb.append(qnsTelephonyInfo.getDataNetworkType());
            }
            if (qnsTelephonyInfo.getDataRegState() != this.mLastQnsTelephonyInfo.getDataRegState()) {
                sb.append(" dataRegState:");
                sb.append(qnsTelephonyInfo.getDataRegState());
            }
            if (qnsTelephonyInfo.isCoverage() != this.mLastQnsTelephonyInfo.isCoverage()) {
                sb.append(" coverage:");
                sb.append(qnsTelephonyInfo.isCoverage() ? "ROAM" : "HOME");
            }
            if (qnsTelephonyInfo.isCellularAvailable() != this.mLastQnsTelephonyInfo.isCellularAvailable()) {
                sb.append(" cellAvailable:");
                sb.append(qnsTelephonyInfo.isCellularAvailable());
            }
            if (z2) {
                sb.append(" VOPS support:");
                sb.append(zIsSupportVoPS);
            }
            if (z2) {
                sb.append(" VOPS emergency support:");
                sb.append(zIsSupportEmergencyService);
            }
            log("onCellularServiceStateChanged QnsTelephonyInfo:" + ((Object) sb));
            this.mLastQnsTelephonyInfo = qnsTelephonyInfo;
            this.mLastQnsTelephonyInfoIms = new QnsTelephonyInfoIms(qnsTelephonyInfo, zIsSupportVoPS, zIsSupportEmergencyService, this.mLastQnsTelephonyInfoIms.getVoiceBarring(), this.mLastQnsTelephonyInfoIms.getEmergencyBarring());
            this.mLastServiceState = serviceState;
            notifyQnsTelephonyInfo(qnsTelephonyInfo);
        } else if (z2 || z3) {
            log("onCellularServiceStateChanged VoPS enabled" + zIsSupportVoPS);
            log("onCellularServiceStateChanged VoPS EMC support" + zIsSupportEmergencyService);
            this.mLastQnsTelephonyInfoIms.setVopsSupport(zIsSupportVoPS);
            this.mLastQnsTelephonyInfoIms.setVopsEmergencySupport(zIsSupportEmergencyService);
            notifyQnsTelephonyInfoIms(this.mLastQnsTelephonyInfoIms);
        }
        this.mLastServiceState = serviceState;
    }

    boolean isAirplaneModeEnabled() {
        return this.mLastServiceState.getState() == 3;
    }

    private boolean isSupportVoPS(NetworkRegistrationInfo networkRegistrationInfo) {
        try {
            NrVopsSupportInfo vopsSupportInfo = networkRegistrationInfo.getDataSpecificInfo().getVopsSupportInfo();
            if (vopsSupportInfo instanceof NrVopsSupportInfo) {
                return vopsSupportInfo.getVopsSupport() == 1;
            }
            return vopsSupportInfo.isVopsSupported();
        } catch (NullPointerException unused) {
            return false;
        }
    }

    private boolean isSupportEmergencyService(NetworkRegistrationInfo networkRegistrationInfo) {
        try {
            NrVopsSupportInfo vopsSupportInfo = networkRegistrationInfo.getDataSpecificInfo().getVopsSupportInfo();
            if (vopsSupportInfo instanceof NrVopsSupportInfo) {
                return vopsSupportInfo.isEmergencyServiceSupported();
            }
            return vopsSupportInfo.isEmergencyServiceSupported();
        } catch (NullPointerException unused) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onPreciseDataConnectionStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$1(PreciseDataConnectionState preciseDataConnectionState) {
        if (!validatePreciseDataConnectionStateChanged(preciseDataConnectionState)) {
            log("invalid onPreciseDataConnectionStateChanged:" + preciseDataConnectionState);
        } else {
            log("onPreciseDataConnectionStateChanged state:" + preciseDataConnectionState);
            notifyPreciseDataConnectionStateChanged(preciseDataConnectionState);
        }
    }

    private boolean validatePreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
        try {
            if (preciseDataConnectionState.getState() != 2 && preciseDataConnectionState.getState() != 5) {
                return true;
            }
            Iterator it = QnsUtils.getNetCapabilitiesFromApnTypeBitmask(preciseDataConnectionState.getApnSetting().getApnTypeBitmask()).iterator();
            while (it.hasNext()) {
                int iIntValue = ((Integer) it.next()).intValue();
                PreciseDataConnectionState lastPreciseDataConnectionState = getLastPreciseDataConnectionState(iIntValue);
                if (((PreciseDataConnectionState) sArchivingPreciseDataConnectionState.get(this.mSubId, preciseDataConnectionState.getTransportType(), iIntValue)).equals(preciseDataConnectionState) && lastPreciseDataConnectionState == null) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log("got Exception in validatePreciseDataConnectionStateChanged:" + e);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onBarringInfoChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$2(BarringInfo barringInfo) {
        boolean z = false;
        boolean z2 = true;
        boolean z3 = barringInfo.getBarringServiceInfo(6).getConditionalBarringFactor() == 100;
        boolean z4 = barringInfo.getBarringServiceInfo(8).getConditionalBarringFactor() == 100;
        log("onBarringInfoChanged voiceBarringByFactor:" + z3 + " emergencyBarringFactor" + z4);
        if (this.mLastQnsTelephonyInfoIms.getVoiceBarring() != z3) {
            log(" onBarringInfoChanged voiceBarring changed:" + z3);
            this.mLastQnsTelephonyInfoIms.setVoiceBarring(z3);
            z = true;
        }
        if (this.mLastQnsTelephonyInfoIms.getEmergencyBarring() != z4) {
            log(" onBarringInfoChanged emergencyBarring changed:" + z4);
            this.mLastQnsTelephonyInfoIms.setEmergencyBarring(z4);
        } else {
            z2 = z;
        }
        if (z2) {
            notifyQnsTelephonyInfoIms(this.mLastQnsTelephonyInfoIms);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onCallStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$3(int i) {
        this.mCallState = i;
        this.mCallStateListener.notifyResult(Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onSrvccStateChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$4(int i) {
        this.mSrvccStateListener.notifyResult(Integer.valueOf(i));
    }

    protected void onSubscriptionIdChanged(int i) {
        this.mSubscriptionIdListener.notifyResult(Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: onImsCallDisconnectCauseChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$createTelephonyListener$5(ImsReasonInfo imsReasonInfo) {
        this.mImsCallDropDisconnectCauseListener.notifyResult(imsReasonInfo);
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    void close() {
        this.mSubscriptionManager.removeOnSubscriptionsChangedListener(this.mSubscriptionsChangeListener);
        this.mHandlerThread.quitSafely();
        TelephonyListener telephonyListener = this.mTelephonyListener;
        if (telephonyListener != null) {
            telephonyListener.unregister(this.mSubId);
        }
        this.mNetCapabilityRegistrantMap.clear();
        this.mQnsTelephonyInfoRegistrantMap.clear();
        this.mLastPreciseDataConnectionState.clear();
        this.mIwlanServiceStateListener.removeAll();
    }

    public class Archiving {
        protected HashMap mArchiving = new HashMap();

        Archiving() {
        }

        private String getKey(int i, int i2, int i3) {
            return i + "_" + i2 + "_" + i3;
        }

        void put(int i, int i2, int i3, Object obj) {
            this.mArchiving.put(getKey(i, i2, i3), obj);
        }

        Object get(int i, int i2, int i3) {
            return this.mArchiving.get(getKey(i, i2, i3));
        }
    }

    class QnsTelephonyInfoIms extends QnsTelephonyInfo {
        private boolean mEmergencyBarring;
        private boolean mVoiceBarring;
        private boolean mVopsEmergencySupport;
        private boolean mVopsSupport;

        QnsTelephonyInfoIms() {
            super(QnsTelephonyListener.this);
            this.mVoiceBarring = false;
            this.mVopsSupport = false;
            this.mEmergencyBarring = false;
            this.mVopsEmergencySupport = false;
        }

        QnsTelephonyInfoIms(QnsTelephonyInfo qnsTelephonyInfo, boolean z, boolean z2, boolean z3, boolean z4) {
            super(QnsTelephonyListener.this, qnsTelephonyInfo);
            this.mVopsSupport = z;
            this.mVopsEmergencySupport = z2;
            this.mVoiceBarring = z3;
            this.mEmergencyBarring = z4;
        }

        boolean getVopsSupport() {
            return this.mVopsSupport;
        }

        void setVopsSupport(boolean z) {
            this.mVopsSupport = z;
        }

        boolean getVopsEmergencySupport() {
            return this.mVopsEmergencySupport;
        }

        void setVopsEmergencySupport(boolean z) {
            this.mVopsEmergencySupport = z;
        }

        boolean getVoiceBarring() {
            return this.mVoiceBarring;
        }

        void setVoiceBarring(boolean z) {
            this.mVoiceBarring = z;
        }

        boolean getEmergencyBarring() {
            return this.mEmergencyBarring;
        }

        void setEmergencyBarring(boolean z) {
            this.mEmergencyBarring = z;
        }

        @Override // com.android.telephony.qns.QnsTelephonyListener.QnsTelephonyInfo
        public boolean equals(Object obj) {
            boolean zEquals = super.equals(obj);
            if (!zEquals) {
                return zEquals;
            }
            if (!(obj instanceof QnsTelephonyInfoIms)) {
                return false;
            }
            QnsTelephonyInfoIms qnsTelephonyInfoIms = (QnsTelephonyInfoIms) obj;
            return this.mVoiceBarring == qnsTelephonyInfoIms.getVoiceBarring() && this.mVopsSupport == qnsTelephonyInfoIms.getVopsSupport() && this.mVopsEmergencySupport == qnsTelephonyInfoIms.getVopsEmergencySupport() && this.mEmergencyBarring == qnsTelephonyInfoIms.getEmergencyBarring();
        }

        @Override // com.android.telephony.qns.QnsTelephonyListener.QnsTelephonyInfo
        public String toString() {
            return "QnsTelephonyInfoIms{mVopsSupport=" + this.mVopsSupport + ", mVopsEmergencySupport=" + this.mVopsEmergencySupport + ", mVoiceBarring=" + this.mVoiceBarring + ", mEmergencyBarring=" + this.mEmergencyBarring + ", mVoiceNetworkType=" + getVoiceNetworkType() + ", mDataRegState=" + getDataRegState() + ", mDataNetworkType=" + getDataNetworkType() + ", mCoverage=" + QnsTelephonyListener.this.mCoverage + ", mRegisteredPlmn='" + getRegisteredPlmn() + "', mCellularAvailable=" + isCellularAvailable() + '}';
        }

        boolean isCellularAvailable(int i, boolean z, boolean z2, boolean z3) {
            if (i == 4) {
                return super.isCellularAvailable() && (!z || this.mVopsSupport) && (!(z2 && this.mVoiceBarring) && z3);
            }
            return i == 10 && super.isCellularAvailable() && !((z && !this.mVopsEmergencySupport) || z2 || this.mEmergencyBarring);
        }
    }

    class QnsTelephonyInfo {
        private boolean mCellularAvailable;
        private boolean mCoverage;
        private int mDataNetworkType;
        private int mDataRegState;
        private String mRegisteredPlmn;
        private int mVoiceNetworkType;

        QnsTelephonyInfo(QnsTelephonyListener qnsTelephonyListener) {
            this.mVoiceNetworkType = 0;
            this.mDataRegState = 1;
            this.mDataNetworkType = 0;
            this.mCoverage = false;
            this.mCellularAvailable = false;
            this.mRegisteredPlmn = "";
        }

        QnsTelephonyInfo(QnsTelephonyListener qnsTelephonyListener, QnsTelephonyInfo qnsTelephonyInfo) {
            this.mVoiceNetworkType = qnsTelephonyInfo.mVoiceNetworkType;
            this.mDataRegState = qnsTelephonyInfo.mDataRegState;
            this.mDataNetworkType = qnsTelephonyInfo.mDataNetworkType;
            this.mCoverage = qnsTelephonyInfo.mCoverage;
            this.mCellularAvailable = qnsTelephonyInfo.mCellularAvailable;
            this.mRegisteredPlmn = qnsTelephonyInfo.mRegisteredPlmn;
        }

        int getVoiceNetworkType() {
            return this.mVoiceNetworkType;
        }

        void setVoiceNetworkType(int i) {
            this.mVoiceNetworkType = i;
        }

        int getDataRegState() {
            return this.mDataRegState;
        }

        void setDataRegState(int i) {
            this.mDataRegState = i;
        }

        int getDataNetworkType() {
            return this.mDataNetworkType;
        }

        void setDataNetworkType(int i) {
            this.mDataNetworkType = i;
        }

        String getRegisteredPlmn() {
            return this.mRegisteredPlmn;
        }

        void setRegisteredPlmn(String str) {
            if (str == null) {
                this.mRegisteredPlmn = "";
            } else {
                this.mRegisteredPlmn = str;
            }
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof QnsTelephonyInfo)) {
                return false;
            }
            QnsTelephonyInfo qnsTelephonyInfo = (QnsTelephonyInfo) obj;
            return this.mVoiceNetworkType == qnsTelephonyInfo.mVoiceNetworkType && this.mDataRegState == qnsTelephonyInfo.mDataRegState && this.mDataNetworkType == qnsTelephonyInfo.mDataNetworkType && this.mCoverage == qnsTelephonyInfo.mCoverage && this.mRegisteredPlmn.equals(qnsTelephonyInfo.mRegisteredPlmn) && this.mCellularAvailable == qnsTelephonyInfo.mCellularAvailable;
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.mVoiceNetworkType), Integer.valueOf(this.mDataRegState), Integer.valueOf(this.mDataNetworkType), Boolean.valueOf(this.mCoverage), Boolean.valueOf(this.mCellularAvailable));
        }

        public String toString() {
            return "QnsTelephonyInfo{mVoiceNetworkType=" + this.mVoiceNetworkType + ", mDataRegState=" + this.mDataRegState + ", mDataNetworkType=" + this.mDataNetworkType + ", mCoverage=" + this.mCoverage + ", mRegisteredPlmn='" + this.mRegisteredPlmn + "', mCellularAvailable=" + this.mCellularAvailable + '}';
        }

        boolean isCoverage() {
            return this.mCoverage;
        }

        void setCoverage(boolean z) {
            this.mCoverage = z;
        }

        boolean isCellularAvailable() {
            return this.mCellularAvailable;
        }

        void setCellularAvailable(boolean z) {
            this.mCellularAvailable = z;
        }
    }

    public class TelephonyListener extends TelephonyCallback implements TelephonyCallback.ServiceStateListener, TelephonyCallback.PreciseDataConnectionStateListener, TelephonyCallback.BarringInfoListener, TelephonyCallback.CallStateListener, TelephonyCallback.SrvccStateListener, TelephonyCallback.CallAttributesListener, TelephonyCallback.MediaQualityStatusChangedListener, TelephonyCallback.ImsCallDisconnectCauseListener {
        private OnBarringInfoListener mBarringInfoListener;
        private OnCallStateListener mCallStateListener;
        private final Executor mExecutor;
        private OnImsCallDisconnectCauseListener mImsCallDisconnectCauseListener;
        private OnPreciseDataConnectionStateListener mPreciseDataConnectionStateListener;
        private OnServiceStateListener mServiceStateListener;
        private OnSrvccStateChangedCallback mSrvccStateListener;
        private TelephonyManager mTelephonyManager;

        TelephonyListener(Executor executor) {
            this.mExecutor = executor;
        }

        void setServiceStateListener(OnServiceStateListener onServiceStateListener) {
            this.mServiceStateListener = onServiceStateListener;
        }

        void setPreciseDataConnectionStateListener(OnPreciseDataConnectionStateListener onPreciseDataConnectionStateListener) {
            this.mPreciseDataConnectionStateListener = onPreciseDataConnectionStateListener;
        }

        void setBarringInfoListener(OnBarringInfoListener onBarringInfoListener) {
            this.mBarringInfoListener = onBarringInfoListener;
        }

        void setCallStateListener(OnCallStateListener onCallStateListener) {
            this.mCallStateListener = onCallStateListener;
        }

        void setSrvccStateListener(OnSrvccStateChangedCallback onSrvccStateChangedCallback) {
            this.mSrvccStateListener = onSrvccStateChangedCallback;
        }

        void setImsCallDisconnectCauseListener(OnImsCallDisconnectCauseListener onImsCallDisconnectCauseListener) {
            this.mImsCallDisconnectCauseListener = onImsCallDisconnectCauseListener;
        }

        void register(Context context, int i) {
            QnsTelephonyListener.this.log("register TelephonyCallback for sub:" + i);
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                TelephonyManager telephonyManagerCreateForSubscriptionId = ((TelephonyManager) context.getSystemService(TelephonyManager.class)).createForSubscriptionId(i);
                this.mTelephonyManager = telephonyManagerCreateForSubscriptionId;
                telephonyManagerCreateForSubscriptionId.registerTelephonyCallback(0, this.mExecutor, this);
            } catch (NullPointerException e) {
                QnsTelephonyListener.this.log("got NullPointerException e:" + e);
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        void unregister(int i) {
            QnsTelephonyListener.this.log("unregister TelephonyCallback for sub:" + i);
            this.mTelephonyManager.unregisterTelephonyCallback(this);
        }

        @Override // android.telephony.TelephonyCallback.ServiceStateListener
        public void onServiceStateChanged(ServiceState serviceState) {
            OnServiceStateListener onServiceStateListener = this.mServiceStateListener;
            if (onServiceStateListener != null) {
                onServiceStateListener.onServiceStateChanged(serviceState);
            }
        }

        @Override // android.telephony.TelephonyCallback.PreciseDataConnectionStateListener
        public void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
            OnPreciseDataConnectionStateListener onPreciseDataConnectionStateListener = this.mPreciseDataConnectionStateListener;
            if (onPreciseDataConnectionStateListener != null) {
                onPreciseDataConnectionStateListener.onPreciseDataConnectionStateChanged(preciseDataConnectionState);
            }
        }

        @Override // android.telephony.TelephonyCallback.BarringInfoListener
        public void onBarringInfoChanged(BarringInfo barringInfo) {
            OnBarringInfoListener onBarringInfoListener = this.mBarringInfoListener;
            if (onBarringInfoListener != null) {
                onBarringInfoListener.onBarringInfoChanged(barringInfo);
            }
        }

        @Override // android.telephony.TelephonyCallback.CallStateListener
        public void onCallStateChanged(int i) {
            OnCallStateListener onCallStateListener = this.mCallStateListener;
            if (onCallStateListener != null) {
                onCallStateListener.onCallStateChanged(i);
            }
        }

        public void onSrvccStateChanged(int i) {
            OnSrvccStateChangedCallback onSrvccStateChangedCallback = this.mSrvccStateListener;
            if (onSrvccStateChangedCallback != null) {
                onSrvccStateChangedCallback.onSrvccStateChanged(i);
            }
            Iterator it = QnsTelephonyListener.this.mSrvccStateConsumerList.iterator();
            while (it.hasNext()) {
                ((Consumer) it.next()).accept(Integer.valueOf(i));
            }
        }

        public void onCallStatesChanged(List list) {
            Iterator it = QnsTelephonyListener.this.mCallStatesConsumerList.iterator();
            while (it.hasNext()) {
                ((Consumer) it.next()).accept(list);
            }
        }

        public void onMediaQualityStatusChanged(MediaQualityStatus mediaQualityStatus) {
            Iterator it = QnsTelephonyListener.this.mMediaQualityConsumerList.iterator();
            while (it.hasNext()) {
                ((Consumer) it.next()).accept(mediaQualityStatus);
            }
        }

        @Override // android.telephony.TelephonyCallback.ImsCallDisconnectCauseListener
        public void onImsCallDisconnectCauseChanged(ImsReasonInfo imsReasonInfo) {
            OnImsCallDisconnectCauseListener onImsCallDisconnectCauseListener = this.mImsCallDisconnectCauseListener;
            if (onImsCallDisconnectCauseListener != null) {
                onImsCallDisconnectCauseListener.onImsCallDisconnectCauseChanged(imsReasonInfo);
            }
        }
    }

    void addCallStatesChangedCallback(Consumer consumer) {
        this.mCallStatesConsumerList.add(consumer);
    }

    void removeCallStatesChangedCallback(Consumer consumer) {
        this.mCallStatesConsumerList.remove(consumer);
    }

    void addSrvccStateChangedCallback(Consumer consumer) {
        this.mSrvccStateConsumerList.add(consumer);
    }

    void removeSrvccStateChangedCallback(Consumer consumer) {
        this.mSrvccStateConsumerList.remove(consumer);
    }

    void addMediaQualityStatusCallback(Consumer consumer) {
        this.mMediaQualityConsumerList.add(consumer);
    }

    void removeMediaQualityStatusCallback(Consumer consumer) {
        this.mMediaQualityConsumerList.remove(consumer);
    }

    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "QnsTelephonyListener[" + this.mSlotIndex + "]:");
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("mLastQnsTelephonyInfo=");
        sb.append(this.mLastQnsTelephonyInfo);
        printWriter.println(sb.toString());
        printWriter.println(str + "mLastQnsTelephonyInfoIms=" + this.mLastQnsTelephonyInfoIms);
        printWriter.println(str + "mLastServiceState=" + this.mLastServiceState);
        printWriter.println(str + "mLastPreciseDataConnectionState=" + this.mLastPreciseDataConnectionState);
    }
}
