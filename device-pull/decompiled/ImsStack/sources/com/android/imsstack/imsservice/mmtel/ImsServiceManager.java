package com.android.imsstack.imsservice.mmtel;

import android.content.Context;
import android.text.TextUtils;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.config.FeatureConfig;
import com.android.imsstack.core.config.FeatureTable;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.imsservice.base.ImsContext;
import com.android.imsstack.imsservice.mmtel.base.IMmTelCallListener;
import com.android.imsstack.imsservice.mmtel.base.IMmTelFeatureCapabilityListener;
import com.android.imsstack.internal.ImsStackRegistry;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.MessageExecutor;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class ImsServiceManager {
    private static ImsServiceManager sServiceManager;
    private final Context mContext;
    private final String[] mCountry;
    private final MessageExecutor mExecutor;
    protected final ImsServiceListener mImsServiceListener;
    private final String[] mOperator;
    protected final int[] mServiceFeatures;
    private final int[] mVoLteServiceFeatures;
    private ConcurrentHashMap mServiceRecords = new ConcurrentHashMap(4, 0.9f, 1);
    private ConcurrentHashMap mCallApps = new ConcurrentHashMap(4, 0.9f, 1);
    private int mDefaultPhoneId = 0;

    public ImsServiceManager(Context context, MessageExecutor messageExecutor) {
        this.mContext = context;
        this.mExecutor = messageExecutor;
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        this.mOperator = new String[supportedSimCount];
        this.mCountry = new String[supportedSimCount];
        this.mServiceFeatures = new int[supportedSimCount];
        this.mVoLteServiceFeatures = new int[supportedSimCount];
        for (int i = 0; i < supportedSimCount; i++) {
            this.mOperator[i] = null;
            this.mCountry[i] = null;
            this.mServiceFeatures[i] = 0;
            this.mVoLteServiceFeatures[i] = 0;
        }
        createServiceRecords();
        ImsServiceListener imsServiceListener = new ImsServiceListener();
        this.mImsServiceListener = imsServiceListener;
        ImsStackRegistry.addImsServiceListener(imsServiceListener);
    }

    public static ImsServiceManager getDefault() {
        return sServiceManager;
    }

    public static void setDefault(ImsServiceManager imsServiceManager) {
        sServiceManager = imsServiceManager;
    }

    public static ImsServiceRecord getServiceRecord(int i) {
        ImsServiceManager imsServiceManager = getDefault();
        if (imsServiceManager != null) {
            return imsServiceManager.getServiceRecordInternal(i);
        }
        return null;
    }

    public ImsCallApp createCallApp(ImsContext imsContext, IMmTelFeatureCapabilityListener iMmTelFeatureCapabilityListener, IMmTelCallListener iMmTelCallListener) {
        boolean z;
        int phoneId = imsContext.getPhoneId();
        log("createCallApp :: phoneId=" + phoneId);
        ImsServiceRecord serviceRecordInternal = getServiceRecordInternal(phoneId);
        if (serviceRecordInternal == null) {
            logi("Fatal :: ServiceRecord is not present; phoneId=" + phoneId);
            return null;
        }
        ImsCallApp callApp = getCallApp(phoneId);
        if (callApp == null) {
            String[] strArr = this.mOperator;
            if (strArr[phoneId] == null) {
                strArr[phoneId] = new String(ImsPrivateProperties.getSimOperator(phoneId));
                this.mCountry[phoneId] = new String(ImsPrivateProperties.getSimCountry(phoneId));
                this.mServiceFeatures[phoneId] = getServiceFeatures(phoneId);
                this.mVoLteServiceFeatures[phoneId] = getVoLteServiceFeatures(phoneId);
            }
            callApp = createCallAppInternal(imsContext, serviceRecordInternal, iMmTelFeatureCapabilityListener, iMmTelCallListener);
            addCallApp(phoneId, callApp);
            setCallAppForServiceRecord(callApp.getPhoneId(), callApp);
            logi("createCallApp :: appCount=" + getCallAppCount());
            z = true;
        } else {
            logi("createCallApp :: app is already opened");
            z = false;
        }
        bindActiveCallAppOnCreated(callApp, z);
        return callApp;
    }

    public void destroyCallApp(int i) {
        ImsCallApp callApp = getCallApp(i);
        if (callApp == null) {
            return;
        }
        setCallAppForServiceRecord(callApp.getPhoneId(), null);
        callApp.close();
        removeCallApp(i);
    }

    public ImsCallApp getCallApp(int i) {
        return (ImsCallApp) this.mCallApps.get(Integer.valueOf(i));
    }

    protected ImsCallApp createCallAppInternal(ImsContext imsContext, ImsServiceRecord imsServiceRecord, IMmTelFeatureCapabilityListener iMmTelFeatureCapabilityListener, IMmTelCallListener iMmTelCallListener) {
        return new ImsCallApp(imsContext, imsServiceRecord.getRegistrationTracker(), iMmTelFeatureCapabilityListener, iMmTelCallListener);
    }

    protected ConcurrentHashMap getCallAppMap() {
        return this.mCallApps;
    }

    protected ConcurrentHashMap getServiceRecordMap() {
        return this.mServiceRecords;
    }

    public int getCallAppCount() {
        return this.mCallApps.size();
    }

    public int getDefaultPhoneId() {
        return this.mDefaultPhoneId;
    }

    public ImsServiceRecord getDefaultServiceRecord() {
        return getServiceRecordInternal(getDefaultPhoneId());
    }

    private void addCallApp(int i, ImsCallApp imsCallApp) {
        this.mCallApps.put(Integer.valueOf(i), imsCallApp);
    }

    private void removeCallApp(int i) {
        this.mCallApps.remove(Integer.valueOf(i));
    }

    private void bindActiveCallAppOnCreated(ImsCallApp imsCallApp, boolean z) {
        ImsCallApp callApp;
        if (imsCallApp.getPhoneId() == -1) {
            if (z) {
                return;
            }
            imsCallApp.unbindCallApp();
            imsCallApp.bindCallApp();
            return;
        }
        if (isMultiImsEnabled()) {
            if (z) {
                return;
            }
            imsCallApp.unbindCallApp();
            imsCallApp.bindCallApp();
            return;
        }
        for (int i = 0; i < this.mServiceRecords.size(); i++) {
            ImsServiceRecord imsServiceRecord = (ImsServiceRecord) this.mServiceRecords.get(Integer.valueOf(i));
            if (imsServiceRecord != null && getDefaultPhoneId() != i && (callApp = imsServiceRecord.getCallApp()) != null) {
                callApp.unbindCallApp();
            }
        }
        ImsServiceRecord defaultServiceRecord = getDefaultServiceRecord();
        ImsCallApp callApp2 = defaultServiceRecord != null ? defaultServiceRecord.getCallApp() : null;
        if (callApp2 == null || z) {
            return;
        }
        callApp2.bindCallApp();
    }

    private void createServiceRecords() {
        ConcurrentHashMap concurrentHashMap;
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        int i = 0;
        while (true) {
            concurrentHashMap = this.mServiceRecords;
            if (i >= supportedSimCount) {
                break;
            }
            concurrentHashMap.put(Integer.valueOf(i), new ImsServiceRecord(this.mContext, this.mExecutor, i));
            i++;
        }
        if (concurrentHashMap.isEmpty()) {
            this.mServiceRecords.put(0, new ImsServiceRecord(this.mContext, this.mExecutor, 0));
        }
    }

    private ImsServiceRecord getServiceRecordInternal(int i) {
        if (i >= 0 && i < this.mServiceRecords.size()) {
            return (ImsServiceRecord) this.mServiceRecords.get(Integer.valueOf(i));
        }
        if (DeviceConfig.isMultiSimEnabled()) {
            return null;
        }
        return (ImsServiceRecord) this.mServiceRecords.get(0);
    }

    private void setCallAppForServiceRecord(int i, ImsCallApp imsCallApp) {
        if (i == -1) {
            for (int i2 = 0; i2 < this.mServiceRecords.size(); i2++) {
                ImsServiceRecord imsServiceRecord = (ImsServiceRecord) this.mServiceRecords.get(Integer.valueOf(i2));
                if (imsServiceRecord != null) {
                    imsServiceRecord.setCallApp(imsCallApp);
                }
            }
            return;
        }
        ImsServiceRecord serviceRecordInternal = getServiceRecordInternal(i);
        if (serviceRecordInternal != null) {
            serviceRecordInternal.setCallApp(imsCallApp);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkOperatorAndRebindCallApp(int i) {
        boolean z;
        boolean z2;
        if (i < 0 || i >= DeviceConfig.getActiveSimCount()) {
            return;
        }
        String simOperator = ImsPrivateProperties.getSimOperator(i);
        boolean zIsEmpty = TextUtils.isEmpty(this.mOperator[i]);
        String[] strArr = this.mOperator;
        boolean z3 = true;
        if (zIsEmpty) {
            strArr[i] = new String(simOperator);
            this.mCountry[i] = new String(ImsPrivateProperties.getSimCountry(i));
            this.mServiceFeatures[i] = getServiceFeatures(i);
            this.mVoLteServiceFeatures[i] = getVoLteServiceFeatures(i);
            if (TextUtils.isEmpty(this.mOperator[i]) || this.mServiceFeatures[i] <= 0) {
                return;
            }
            refreshServiceRecordAndCallApp(i, true);
            return;
        }
        if (!strArr[i].equals(simOperator)) {
            int serviceFeatures = getServiceFeatures(i);
            logi("operatorChanged :: " + this.mOperator[i] + " >> " + simOperator + ", serviceFeatures=0x" + Integer.toHexString(serviceFeatures));
            String[] strArr2 = this.mOperator;
            strArr2[i] = null;
            strArr2[i] = new String(simOperator);
            this.mCountry[i] = new String(ImsPrivateProperties.getSimCountry(i));
            this.mServiceFeatures[i] = serviceFeatures;
            this.mVoLteServiceFeatures[i] = getVoLteServiceFeatures(i);
            z = true;
        } else {
            int serviceFeatures2 = getServiceFeatures(i);
            z = false;
            if (serviceFeatures2 != this.mServiceFeatures[i]) {
                logi("serviceFeaturesChanged :: 0x" + Integer.toHexString(this.mServiceFeatures[i]) + " >> 0x" + Integer.toHexString(serviceFeatures2));
                this.mServiceFeatures[i] = serviceFeatures2;
                z2 = true;
            } else {
                z2 = false;
            }
            int voLteServiceFeatures = getVoLteServiceFeatures(i);
            if (voLteServiceFeatures != this.mVoLteServiceFeatures[i]) {
                logi("voLteServiceFeaturesChanged :: 0x" + Integer.toHexString(this.mVoLteServiceFeatures[i]) + " >> 0x" + Integer.toHexString(voLteServiceFeatures));
                this.mVoLteServiceFeatures[i] = voLteServiceFeatures;
            } else {
                z3 = z2;
            }
        }
        if (z3) {
            refreshServiceRecordAndCallApp(i, z);
        }
    }

    protected int getVoLteServiceFeatures(int i) {
        int voLteServiceFeaturesFromPlatformConfig = getVoLteServiceFeaturesFromPlatformConfig(i);
        if (voLteServiceFeaturesFromPlatformConfig == 0) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, i);
            int simState = simInterface != null ? simInterface.getSimState() : 1;
            if (simState == 1 || simState == 21) {
                logi("SimAbsentOrLocked: VoLTE is enabled for IMS e-call");
                voLteServiceFeaturesFromPlatformConfig |= 17;
            }
        }
        if (voLteServiceFeaturesFromPlatformConfig != 0) {
            return voLteServiceFeaturesFromPlatformConfig;
        }
        logi("NonVoLteSim: VoLTE is enabled for IMS e-call");
        return voLteServiceFeaturesFromPlatformConfig | 17;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v3, types: [int] */
    /* JADX WARN: Type inference failed for: r2v6 */
    /* JADX WARN: Type inference failed for: r2v7 */
    public int getVoLteServiceFeaturesFromPlatformConfig(int i) {
        ServiceCaps serviceCaps = ServiceCaps.getServiceCaps(i);
        logi(serviceCaps.toString());
        boolean zIsVoLteEnabled = serviceCaps.isVoLteEnabled();
        ?? r2 = zIsVoLteEnabled;
        if (serviceCaps.isWfcEnabled()) {
            r2 = (zIsVoLteEnabled ? 1 : 0) | 2;
        }
        return serviceCaps.isVtEnabled() ? r2 | 4 : r2;
    }

    private void refreshServiceRecordAndCallApp(int i, boolean z) {
        logi("refreshServiceRecordAndCallApp :: phoneId=" + i);
        ImsServiceRecord serviceRecordInternal = getServiceRecordInternal(i);
        if (serviceRecordInternal != null) {
            if (z) {
                serviceRecordInternal.reconfigure();
            }
            ImsCallApp callApp = serviceRecordInternal.getCallApp();
            if (callApp != null) {
                callApp.unbindCallApp();
                callApp.bindCallApp();
            }
        }
    }

    private static int getServiceFeatures(int i) {
        int orClearFeature = 0;
        for (FeatureTable.Feature feature : FeatureTable.getServiceFeatures()) {
            orClearFeature = setOrClearFeature(i, feature.getFeature(), feature.getFeatureMask(), orClearFeature);
        }
        return orClearFeature;
    }

    private static int setOrClearFeature(int i, String str, int i2, int i3) {
        return FeatureConfig.isEnabled(i, str) ? i3 | i2 : (~i2) & i3;
    }

    protected boolean isMultiImsEnabled() {
        return MSimUtils.isMultiImsEnabled();
    }

    protected int getPhoneIdFromMSimUtils(int i) {
        return MSimUtils.getPhoneId(i);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    public class ImsServiceListener implements ImsStackRegistry.ImsServiceListener {
        ImsServiceListener() {
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStarted(final int i) {
            ImsServiceManager.logi("onImsServiceStarted: slotId=" + i);
            ImsServiceManager.this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsServiceManager$ImsServiceListener$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onImsServiceStarted$0(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onImsServiceStarted$0(int i) {
            ImsServiceManager.this.checkOperatorAndRebindCallApp(i);
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStopped(int i) {
            ImsServiceManager.logi("onImsServiceStopped: slotId=" + i);
            if (i < 0 || i >= DeviceConfig.getSupportedSimCount() || ImsServiceManager.this.getVoLteServiceFeaturesFromPlatformConfig(i) != 0) {
                return;
            }
            ImsServiceManager.logi("No VoLte services");
            ImsServiceManager.this.mVoLteServiceFeatures[i] = 0;
        }
    }
}
