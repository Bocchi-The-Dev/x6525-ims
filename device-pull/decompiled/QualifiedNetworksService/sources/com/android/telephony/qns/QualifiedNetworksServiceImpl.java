package com.android.telephony.qns;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.data.QualifiedNetworksService;
import android.telephony.data.ThrottleStatus;
import android.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class QualifiedNetworksServiceImpl extends QualifiedNetworksService {
    static final String LOG_TAG = QualifiedNetworksServiceImpl.class.getSimpleName();
    Context mContext;
    HandlerThread mHandlerThread;
    QnsComponents mQnsComponents;
    HashMap mProviderMap = new HashMap();
    HashMap mHandlerThreadMap = new HashMap();

    public QualifiedNetworksServiceImpl() {
        log("created QualifiedNetworksServiceImpl.");
    }

    public QualifiedNetworksService.NetworkAvailabilityProvider onCreateNetworkAvailabilityProvider(int i) {
        log("Qualified Networks Service created for slot " + i);
        if (!QnsUtils.isValidSlotIndex(this.mContext, i)) {
            log("Invalid slotIndex " + i + ". fail to create NetworkAvailabilityProvider");
            return null;
        }
        if (!this.mHandlerThreadMap.containsKey(Integer.valueOf(i))) {
            HandlerThread handlerThread = new HandlerThread("NapConfigHandler-" + i);
            handlerThread.start();
            this.mHandlerThreadMap.put(Integer.valueOf(i), handlerThread);
        }
        NetworkAvailabilityProviderImpl networkAvailabilityProviderImpl = new NetworkAvailabilityProviderImpl(i);
        this.mProviderMap.put(Integer.valueOf(i), networkAvailabilityProviderImpl);
        return networkAvailabilityProviderImpl;
    }

    public void onCreate() {
        log("onCreate");
        Context applicationContext = getApplicationContext();
        this.mContext = applicationContext;
        this.mQnsComponents = new QnsComponents(applicationContext);
        HandlerThread handlerThread = new HandlerThread(LOG_TAG);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
    }

    public void onDestroy() {
        log("onDestroy");
        Iterator it = this.mProviderMap.values().iterator();
        while (it.hasNext()) {
            ((NetworkAvailabilityProviderImpl) it.next()).close();
        }
        Iterator it2 = this.mHandlerThreadMap.values().iterator();
        while (it2.hasNext()) {
            ((HandlerThread) it2.next()).quitSafely();
        }
        this.mHandlerThreadMap.clear();
        this.mProviderMap.clear();
        this.mHandlerThread.quitSafely();
        super.onDestroy();
    }

    protected void log(String str) {
        Log.d(LOG_TAG, str);
    }

    class QualifiedNetworksInfo {
        List mAccessNetworkTypes;
        int mNetCapability;

        QualifiedNetworksInfo(int i, List list) {
            this.mNetCapability = i;
            this.mAccessNetworkTypes = list;
        }

        int getNetCapability() {
            return this.mNetCapability;
        }

        List getAccessNetworkTypes() {
            return this.mAccessNetworkTypes;
        }
    }

    public class NetworkAvailabilityProviderImpl extends QualifiedNetworksService.NetworkAvailabilityProvider {
        Handler mConfigHandler;
        protected QnsCarrierConfigManager mConfigManager;
        protected HashMap mEvaluators;
        Handler mHandler;
        private boolean mIsClosed;
        private boolean mIsQnsConfigChangeRegistered;
        private final String mLogTag;
        private final int mSlotIndex;

        protected void onConfigurationChanged() {
        }

        public NetworkAvailabilityProviderImpl(int i) {
            super(QualifiedNetworksServiceImpl.this, i);
            this.mIsQnsConfigChangeRegistered = false;
            this.mEvaluators = new HashMap();
            this.mLogTag = NetworkAvailabilityProviderImpl.class.getSimpleName() + "_" + i;
            this.mIsClosed = false;
            this.mSlotIndex = i;
            NapHandler napHandler = new NapHandler(((HandlerThread) QualifiedNetworksServiceImpl.this.mHandlerThreadMap.get(Integer.valueOf(i))).getLooper());
            this.mConfigHandler = napHandler;
            napHandler.post(new Runnable() { // from class: com.android.telephony.qns.QualifiedNetworksServiceImpl$NetworkAvailabilityProviderImpl$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.initNetworkAvailabilityProvider();
                }
            });
            this.mHandler = new NapHandler(QualifiedNetworksServiceImpl.this.mHandlerThread.getLooper());
        }

        class NapHandler extends Handler {
            NapHandler(Looper looper) {
                super(looper);
            }

            @Override // android.os.Handler
            public void handleMessage(Message message) {
                super.handleMessage(message);
                int i = message.what;
                if (i == 1) {
                    NetworkAvailabilityProviderImpl.this.onConfigurationLoaded();
                    return;
                }
                if (i != 2) {
                    NetworkAvailabilityProviderImpl networkAvailabilityProviderImpl = NetworkAvailabilityProviderImpl.this;
                    if (i == 3) {
                        networkAvailabilityProviderImpl.log("Qns Configuration changed received");
                        NetworkAvailabilityProviderImpl.this.onConfigurationChanged();
                        return;
                    } else {
                        networkAvailabilityProviderImpl.log("got event " + message.what + " never reached here.");
                        return;
                    }
                }
                NetworkAvailabilityProviderImpl.this.onQualifiedNetworksChanged((QualifiedNetworksInfo) ((QnsAsyncResult) message.obj).mResult);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void initNetworkAvailabilityProvider() {
            QualifiedNetworksServiceImpl.this.mQnsComponents.createQnsComponents(this.mSlotIndex);
            QnsCarrierConfigManager qnsCarrierConfigManager = QualifiedNetworksServiceImpl.this.mQnsComponents.getQnsCarrierConfigManager(this.mSlotIndex);
            this.mConfigManager = qnsCarrierConfigManager;
            qnsCarrierConfigManager.registerForConfigurationLoaded(this.mConfigHandler, 1);
        }

        protected void onConfigurationLoaded() {
            log("onConfigurationLoaded");
            if (!this.mIsQnsConfigChangeRegistered) {
                this.mConfigManager.registerForConfigurationChanged(this.mConfigHandler, 3);
                this.mIsQnsConfigChangeRegistered = true;
            }
            HashMap map = new HashMap();
            for (Integer num : this.mConfigManager.getQnsSupportedNetCapabilities()) {
                int iIntValue = num.intValue();
                int qnsSupportedTransportType = this.mConfigManager.getQnsSupportedTransportType(iIntValue);
                if (qnsSupportedTransportType >= 0 && qnsSupportedTransportType != 0) {
                    if (this.mEvaluators.get(num) != null) {
                        AccessNetworkEvaluator accessNetworkEvaluator = (AccessNetworkEvaluator) this.mEvaluators.remove(num);
                        map.put(num, accessNetworkEvaluator);
                        accessNetworkEvaluator.rebuild();
                    } else {
                        AccessNetworkEvaluator accessNetworkEvaluator2 = new AccessNetworkEvaluator(QualifiedNetworksServiceImpl.this.mQnsComponents, iIntValue, this.mSlotIndex);
                        accessNetworkEvaluator2.registerForQualifiedNetworksChanged(this.mHandler, 2);
                        map.put(num, accessNetworkEvaluator2);
                    }
                }
            }
            Iterator it = this.mEvaluators.keySet().iterator();
            while (it.hasNext()) {
                AccessNetworkEvaluator accessNetworkEvaluator3 = (AccessNetworkEvaluator) this.mEvaluators.get((Integer) it.next());
                accessNetworkEvaluator3.unregisterForQualifiedNetworksChanged(this.mHandler);
                accessNetworkEvaluator3.close();
            }
            this.mEvaluators.clear();
            this.mEvaluators = map;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void onQualifiedNetworksChanged(QualifiedNetworksInfo qualifiedNetworksInfo) {
            log("Calling updateQualifiedNetworkTypes for mNetCapability[" + QnsUtils.getNameOfNetCapability(qualifiedNetworksInfo.getNetCapability()) + "], preferred networks " + QnsUtils.getStringAccessNetworkTypes(qualifiedNetworksInfo.getAccessNetworkTypes()));
            updateQualifiedNetworkTypes(QnsUtils.getApnTypeFromNetCapability(qualifiedNetworksInfo.getNetCapability()), qualifiedNetworksInfo.getAccessNetworkTypes());
        }

        public void reportThrottleStatusChanged(List list) {
            AccessNetworkEvaluator accessNetworkEvaluator;
            log("reportThrottleStatusChanged: statuses size=" + list.size());
            Iterator it = list.iterator();
            while (it.hasNext()) {
                ThrottleStatus throttleStatus = (ThrottleStatus) it.next();
                try {
                    int netCapabilityFromApnType = QnsUtils.getNetCapabilityFromApnType(throttleStatus.getApnType());
                    log("ThrottleStatus:" + throttleStatus + ", netCapability" + netCapabilityFromApnType);
                    if (throttleStatus.getSlotIndex() == getSlotIndex() && (accessNetworkEvaluator = (AccessNetworkEvaluator) this.mEvaluators.get(Integer.valueOf(netCapabilityFromApnType))) != null) {
                        accessNetworkEvaluator.updateThrottleStatus(throttleStatus.getThrottleType() == 2, throttleStatus.getThrottleExpiryTimeMillis(), throttleStatus.getTransportType());
                    }
                } catch (IllegalArgumentException unused) {
                }
            }
        }

        public void reportEmergencyDataNetworkPreferredTransportChanged(int i) {
            log("reportEmergencyDataNetworkPreferredTransportChanged: " + QnsConstants.transportTypeToString(i));
            AccessNetworkEvaluator accessNetworkEvaluator = (AccessNetworkEvaluator) this.mEvaluators.get(10);
            if (accessNetworkEvaluator != null) {
                accessNetworkEvaluator.onEmergencyPreferredTransportTypeChanged(i);
            } else {
                log("There is no Emergency ANE");
            }
        }

        public synchronized void close() {
            this.mConfigHandler.post(new Runnable() { // from class: com.android.telephony.qns.QualifiedNetworksServiceImpl$NetworkAvailabilityProviderImpl$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.onClose();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public synchronized void onClose() {
            try {
                if (!this.mIsClosed) {
                    this.mIsClosed = true;
                    log("closing NetworkAvailabilityProviderImpl");
                    this.mConfigManager.unregisterForConfigurationLoaded(this.mConfigHandler);
                    this.mConfigManager.unregisterForConfigurationChanged(this.mConfigHandler);
                    this.mIsQnsConfigChangeRegistered = false;
                    Iterator it = this.mEvaluators.keySet().iterator();
                    while (it.hasNext()) {
                        AccessNetworkEvaluator accessNetworkEvaluator = (AccessNetworkEvaluator) this.mEvaluators.get((Integer) it.next());
                        accessNetworkEvaluator.unregisterForQualifiedNetworksChanged(this.mHandler);
                        accessNetworkEvaluator.close();
                    }
                    QualifiedNetworksServiceImpl.this.mQnsComponents.closeComponents(this.mSlotIndex);
                    this.mEvaluators.clear();
                }
            } catch (Throwable th) {
                throw th;
            }
        }

        protected void log(String str) {
            Log.d(this.mLogTag, str);
        }

        void dump(PrintWriter printWriter, String str) {
            printWriter.println(str + "------------------------------");
            printWriter.println(str + "NetworkAvailabilityProviderImpl[" + this.mSlotIndex + "]:");
            Iterator it = this.mEvaluators.entrySet().iterator();
            while (it.hasNext()) {
                ((AccessNetworkEvaluator) ((Map.Entry) it.next()).getValue()).dump(printWriter, str + "  ");
            }
            QnsTelephonyListener qnsTelephonyListener = QualifiedNetworksServiceImpl.this.mQnsComponents.getQnsTelephonyListener(this.mSlotIndex);
            if (qnsTelephonyListener != null) {
                qnsTelephonyListener.dump(printWriter, str + "  ");
            }
            CellularQualityMonitor cellularQualityMonitor = QualifiedNetworksServiceImpl.this.mQnsComponents.getCellularQualityMonitor(this.mSlotIndex);
            if (cellularQualityMonitor != null) {
                cellularQualityMonitor.dump(printWriter, str + "  ");
            }
        }
    }

    protected void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        super.dump(fileDescriptor, printWriter, strArr);
        printWriter.println("QualifiedNetworksServiceImpl:");
        printWriter.println("==============================");
        Iterator it = this.mProviderMap.entrySet().iterator();
        while (it.hasNext()) {
            ((NetworkAvailabilityProviderImpl) ((Map.Entry) it.next()).getValue()).dump(printWriter, "  ");
        }
        this.mQnsComponents.dump(printWriter);
        printWriter.println("==============================");
    }
}
