package com.android.imsstack.core.agents.dcm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.DataSpecificRegistrationInfo;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.ServiceState;
import android.telephony.VopsSupportInfo;
import android.util.Pair;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import com.android.imsstack.core.agents.ImsPhoneStateListener;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public class DcNetWatcher implements IDcNetWatcher {
    private static final List DEFAULT_IMS_SUPPORTED_NETWORKS = List.of(3, 6, 5);
    protected static final int EVENT_AIRPLANE_MODE_CHANGED = 2001;
    private Context mContext;
    protected Handler mDcNetWatcherHandler;
    private IDcSettings mDcSettings;
    private DcNetWatcherNativeStateListener mNativeStateListener;
    private final int mSlotId;
    private ISystem mSystem;
    private DcNetWatcherReceiver mDcNetWatcherReceiver = null;
    protected DcNetWatcherPhoneStateListener mPhoneStateListener = null;
    protected DcNetWatcherConfigListener mConfigListener = null;
    protected List mImsSupportedAccessNetworks = Collections.EMPTY_LIST;
    private final Set mListeners = new CopyOnWriteArraySet();
    private int mVoiceRoamingType = 0;
    private int mDataRoamingType = 0;
    private int mNetworkType = 0;
    private int mVoiceNetworkType = 0;
    private int mVoiceServiceState = 1;
    private int mDataServiceState = 1;
    private int mCellularDataServiceState = 1;
    private int mNetworkRegistrationState = 0;
    private int mNetworkRegistrationRejectCause = 0;
    private String mNetworkOperator = "";
    private boolean mDataRoaming = false;
    private boolean mVoiceRoaming = false;
    private boolean mRoamingChanged = false;
    private boolean mDataNetworkRoaming = false;
    private boolean mAirplaneMode = false;
    private boolean mHasCrossSimCapability = false;
    private int mImsVopsState = -1;
    private String mImsVopsPlmn = "";
    private boolean mEmcbs = false;
    private int mLteAttachResultType = 0;
    private int mLteAttachExtraInfo = 0;

    private static int getAccessNetwork(int i) {
        switch (i) {
            case 1:
            case 2:
            case 16:
                return 1;
            case 3:
            case 8:
            case 9:
            case 10:
            case 15:
            case 17:
                return 2;
            case 4:
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
            case 6:
            case 7:
            case 12:
            case 14:
                return 4;
            case 11:
            default:
                return 0;
            case 13:
            case 19:
                return 3;
            case 18:
                return 5;
            case 20:
                return 6;
        }
    }

    private static int getLteAttachExtraInfo(int i) {
        int i2 = (i & 1) > 0 ? 1 : 0;
        return (i & 2) > 0 ? i2 | 2 : i2;
    }

    private static int getLteAttachResultType(int i) {
        return i == 2 ? 2 : 1;
    }

    public DcNetWatcher(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void init(Context context) {
        ImsLog.d(this.mSlotId, "");
        if (context == null) {
            return;
        }
        this.mContext = context;
        IDcSettings iDcSettings = (IDcSettings) DcFactory.getDcAgent(IDcSettings.class, this.mSlotId);
        this.mDcSettings = iDcSettings;
        if (iDcSettings == null) {
            ImsLog.w(this.mSlotId, "IDcSettings is null");
        }
        loadImsSupportedAccessNetworks();
        this.mAirplaneMode = getAirplaneMode() == 1;
        this.mDcNetWatcherHandler = new DcNetWatcherHandler(Looper.myLooper());
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        this.mSystem = system;
        if (system == null) {
            return;
        }
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            DcNetWatcherNativeStateListener dcNetWatcherNativeStateListener = new DcNetWatcherNativeStateListener();
            this.mNativeStateListener = dcNetWatcherNativeStateListener;
            nativeStateInterface.addListener(dcNetWatcherNativeStateListener);
        }
        DcNetWatcherReceiver dcNetWatcherReceiver = new DcNetWatcherReceiver();
        this.mDcNetWatcherReceiver = dcNetWatcherReceiver;
        dcNetWatcherReceiver.register();
        DcNetWatcherPhoneStateListener dcNetWatcherPhoneStateListener = new DcNetWatcherPhoneStateListener();
        this.mPhoneStateListener = dcNetWatcherPhoneStateListener;
        dcNetWatcherPhoneStateListener.setListener();
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null) {
            DcNetWatcherConfigListener dcNetWatcherConfigListener = new DcNetWatcherConfigListener();
            this.mConfigListener = dcNetWatcherConfigListener;
            configInterface.addListener(dcNetWatcherConfigListener);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void cleanup() {
        DcNetWatcherConfigListener dcNetWatcherConfigListener;
        ImsLog.d(this.mSlotId, "");
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null && (dcNetWatcherConfigListener = this.mConfigListener) != null) {
            configInterface.removeListener(dcNetWatcherConfigListener);
            this.mConfigListener = null;
        }
        Handler handler = this.mDcNetWatcherHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        DcNetWatcherPhoneStateListener dcNetWatcherPhoneStateListener = this.mPhoneStateListener;
        if (dcNetWatcherPhoneStateListener != null) {
            dcNetWatcherPhoneStateListener.dispose();
            this.mPhoneStateListener = null;
        }
        DcNetWatcherReceiver dcNetWatcherReceiver = this.mDcNetWatcherReceiver;
        if (dcNetWatcherReceiver != null) {
            dcNetWatcherReceiver.unregister();
            this.mDcNetWatcherReceiver = null;
        }
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        this.mSystem = null;
        this.mDcSettings = null;
        this.mImsSupportedAccessNetworks = Collections.EMPTY_LIST;
        this.mVoiceRoamingType = 0;
        this.mDataRoamingType = 0;
        this.mNetworkType = 0;
        this.mVoiceNetworkType = 0;
        this.mVoiceServiceState = 1;
        this.mDataServiceState = 1;
        this.mNetworkRegistrationState = 0;
        this.mNetworkRegistrationRejectCause = 0;
        this.mNetworkOperator = "";
        this.mDataRoaming = false;
        this.mVoiceRoaming = false;
        this.mDataNetworkRoaming = false;
        this.mAirplaneMode = false;
        this.mImsVopsState = -1;
        this.mEmcbs = false;
        this.mLteAttachResultType = 0;
        this.mLteAttachExtraInfo = 0;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getCellularDataServiceState() {
        return this.mCellularDataServiceState;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getDataServiceState() {
        return this.mDataServiceState;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getNetworkType() {
        return this.mNetworkType;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getVoiceNetworkType() {
        return this.mVoiceNetworkType;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getVoiceServiceState() {
        return this.mVoiceServiceState;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getNetworkRegistrationRejectCause() {
        return this.mNetworkRegistrationRejectCause;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void clearNetworkRegistrationRejectCause() {
        this.mNetworkRegistrationRejectCause = 0;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isAirplaneMode() {
        return this.mAirplaneMode;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isEmergencyOnly() {
        return this.mNetworkRegistrationState == 6;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isEmergencyServiceSupported() {
        return this.mEmcbs;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isRoaming() {
        return this.mDataRoaming || this.mVoiceRoaming;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isVoiceRoaming() {
        return this.mVoiceRoaming;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isDataNetworkRoaming() {
        return this.mDataNetworkRoaming;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getVoiceRoamingType() {
        return this.mVoiceRoamingType;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public int getDataRoamingType() {
        return this.mDataRoamingType;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean is3G() {
        return getAccessNetwork(this.mNetworkType) == 2;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean is4G() {
        return getAccessNetwork(this.mNetworkType) == 3;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean is5G() {
        return getAccessNetwork(this.mNetworkType) == 6;
    }

    public boolean isImsSupportedNetworkType(int i) {
        return this.mImsSupportedAccessNetworks.contains(Integer.valueOf(getAccessNetwork(i)));
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isVopsSupported() {
        IDcSettings iDcSettings = (IDcSettings) DcFactory.getDcAgent(IDcSettings.class, this.mSlotId);
        return iDcSettings == null || iDcSettings.isVopsIgnored() || this.mImsVopsState != 0;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public boolean isCrossSimCapabilityEnabled() {
        return this.mHasCrossSimCapability;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void addListener(IDcNetWatcher.Listener listener) {
        this.mListeners.add(listener);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void removeListener(IDcNetWatcher.Listener listener) {
        this.mListeners.remove(listener);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void notifyDataConnectionState(EApnType eApnType, EDataState eDataState) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onDataConnectionStateChanged(eApnType, eDataState);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void notifyPdnConnectionFailed(EApnType eApnType, int i) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onPdnConnectionFailed(eApnType, i);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher
    public void notifyImsCapabilities(List list) {
        boolean zAnyMatch = list.stream().anyMatch(new Predicate() { // from class: com.android.imsstack.core.agents.dcm.DcNetWatcher$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return DcNetWatcher.$r8$lambda$lGGyWBAS9FCJra72AYH_apJ37qc((Pair) obj);
            }
        });
        if (this.mHasCrossSimCapability != zAnyMatch) {
            this.mHasCrossSimCapability = zAnyMatch;
            ImsLog.d(this.mSlotId, "CrossSim capability enabled: " + this.mHasCrossSimCapability);
        }
    }

    public static /* synthetic */ boolean $r8$lambda$lGGyWBAS9FCJra72AYH_apJ37qc(Pair pair) {
        return ((Integer) pair.first).equals(2) && ((Integer) pair.second).equals(1);
    }

    private static int getInternalAccessNetworkType(int i) {
        int accessNetwork = getAccessNetwork(i);
        if (accessNetwork == 1) {
            return 2;
        }
        if (accessNetwork == 2) {
            return 3;
        }
        if (accessNetwork == 3) {
            return 4;
        }
        if (accessNetwork != 4) {
            return accessNetwork != 6 ? 0 : 5;
        }
        if (i != 4) {
            if (i != 5 && i != 6) {
                if (i != 7) {
                    if (i != 12) {
                        return i != 14 ? 0 : 1;
                    }
                }
            }
            return 7;
        }
        return 6;
    }

    private int getAvailableInternalAccessNetworkType(int i) {
        if (isImsSupportedNetworkType(i)) {
            return getInternalAccessNetworkType(i);
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadImsSupportedAccessNetworks() {
        List imsSupportedAccessNetworks;
        IDcSettings iDcSettings = this.mDcSettings;
        if (iDcSettings != null) {
            imsSupportedAccessNetworks = iDcSettings.getImsSupportedAccessNetworks();
        } else {
            imsSupportedAccessNetworks = DEFAULT_IMS_SUPPORTED_NETWORKS;
        }
        this.mImsSupportedAccessNetworks = imsSupportedAccessNetworks;
        if (imsSupportedAccessNetworks.isEmpty()) {
            this.mImsSupportedAccessNetworks = DEFAULT_IMS_SUPPORTED_NETWORKS;
        }
    }

    private static boolean getDataRoaming(ServiceState serviceState) {
        return getDataRoamingType(serviceState) != 0;
    }

    private static int getDataRoamingType(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getRoamingType();
        }
        return 0;
    }

    private static int getVoiceRoamingType(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getRoamingType();
        }
        return 0;
    }

    private static boolean getVoiceRoaming(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        return (networkRegistrationInfo == null || networkRegistrationInfo.getRoamingType() == 0) ? false : true;
    }

    private static boolean getDataNetworkRoaming(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.isNetworkRoaming();
        }
        return false;
    }

    private static int getAccessNetworkTechnology(ServiceState serviceState, int i) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(i, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getAccessNetworkTechnology();
        }
        return 0;
    }

    private static int getCellularDataServiceState(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        return nriStateToServiceState(networkRegistrationInfo != null ? networkRegistrationInfo.getNetworkRegistrationState() : 0, serviceState, networkRegistrationInfo);
    }

    private static int getDataServiceState(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 2);
        NetworkRegistrationInfo networkRegistrationInfo2 = serviceState.getNetworkRegistrationInfo(2, 1);
        int networkRegistrationState = 0;
        if (networkRegistrationInfo == null || !networkRegistrationInfo.isNetworkRegistered()) {
            if (networkRegistrationInfo2 != null) {
                networkRegistrationState = networkRegistrationInfo2.getNetworkRegistrationState();
            }
        } else if (networkRegistrationInfo2 != null && !networkRegistrationInfo2.isNetworkRegistered()) {
            networkRegistrationState = networkRegistrationInfo.getNetworkRegistrationState();
        } else if (networkRegistrationInfo2 != null) {
            networkRegistrationState = networkRegistrationInfo2.getNetworkRegistrationState();
        }
        return nriStateToServiceState(networkRegistrationState, serviceState, networkRegistrationInfo2);
    }

    private static int nriStateToServiceState(int i, ServiceState serviceState, NetworkRegistrationInfo networkRegistrationInfo) {
        if (serviceState.getState() == 3) {
            return 3;
        }
        if (i == 1 || i == 5) {
            return 0;
        }
        return (networkRegistrationInfo == null || !networkRegistrationInfo.isEmergencyEnabled()) ? 1 : 2;
    }

    private static int getWwanNetworkRegistrationState(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getNetworkRegistrationState();
        }
        return 0;
    }

    private static int getWwanNetworkRegistrationRejectCause(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getRejectCause();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateVoiceServiceState(ServiceState serviceState) {
        int state = serviceState.getState();
        if (this.mVoiceServiceState == state) {
            return false;
        }
        this.mVoiceServiceState = state;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateNetworkOperator(ServiceState serviceState) {
        String operatorNumeric = serviceState.getOperatorNumeric();
        if (operatorNumeric == null) {
            this.mNetworkOperator = "";
            return false;
        }
        if (this.mNetworkOperator.equals(operatorNumeric) || getDataServiceState(serviceState) != 0) {
            return false;
        }
        this.mNetworkOperator = operatorNumeric;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateDataServiceState(ServiceState serviceState) {
        int dataServiceState = getDataServiceState(serviceState);
        this.mCellularDataServiceState = getCellularDataServiceState(serviceState);
        if (this.mDataServiceState == dataServiceState) {
            return false;
        }
        this.mDataServiceState = dataServiceState;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateNetworkType(ServiceState serviceState) {
        int accessNetworkTechnology = getAccessNetworkTechnology(serviceState, 2);
        if (this.mNetworkType == accessNetworkTechnology) {
            return false;
        }
        this.mNetworkType = accessNetworkTechnology;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateVoiceNetworkType(ServiceState serviceState) {
        int accessNetworkTechnology = getAccessNetworkTechnology(serviceState, 1);
        if (this.mVoiceNetworkType == accessNetworkTechnology) {
            return false;
        }
        this.mVoiceNetworkType = accessNetworkTechnology;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateRoamingState(ServiceState serviceState) {
        boolean zIsRoaming = isRoaming();
        boolean zUpdateVoiceRoamingState = updateVoiceRoamingState(serviceState);
        boolean zUpdateDataRoamingState = updateDataRoamingState(serviceState);
        this.mRoamingChanged = zIsRoaming != isRoaming();
        return zUpdateVoiceRoamingState || zUpdateDataRoamingState;
    }

    private boolean updateVoiceRoamingState(ServiceState serviceState) {
        boolean z;
        boolean voiceRoaming = getVoiceRoaming(serviceState);
        int voiceRoamingType = getVoiceRoamingType(serviceState);
        if (this.mVoiceRoaming != voiceRoaming) {
            this.mVoiceRoaming = voiceRoaming;
            z = true;
        } else {
            z = false;
        }
        if (this.mVoiceRoamingType != voiceRoamingType) {
            this.mVoiceRoamingType = voiceRoamingType;
        }
        return z;
    }

    private boolean updateDataRoamingState(ServiceState serviceState) {
        boolean z;
        boolean dataRoaming = getDataRoaming(serviceState);
        int dataRoamingType = getDataRoamingType(serviceState);
        if (this.mDataRoaming != dataRoaming) {
            this.mDataRoaming = dataRoaming;
            z = true;
        } else {
            z = false;
        }
        if (this.mDataRoamingType != dataRoamingType) {
            this.mDataRoamingType = dataRoamingType;
        }
        this.mDataNetworkRoaming = getDataNetworkRoaming(serviceState);
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateVopsState(ServiceState serviceState) {
        DataSpecificRegistrationInfo dataSpecificInfo;
        VopsSupportInfo vopsSupportInfo;
        IDcSettings iDcSettings;
        if (!is4G() && !is5G()) {
            this.mImsVopsState = -1;
            return false;
        }
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo == null || (dataSpecificInfo = networkRegistrationInfo.getDataSpecificInfo()) == null || (vopsSupportInfo = dataSpecificInfo.getVopsSupportInfo()) == null) {
            return false;
        }
        boolean zIsEmergencyServiceSupported = vopsSupportInfo.isEmergencyServiceSupported();
        if (this.mEmcbs != zIsEmergencyServiceSupported) {
            ImsLog.w(this.mSlotId, "update emergency service supported info : " + zIsEmergencyServiceSupported);
            this.mEmcbs = zIsEmergencyServiceSupported;
        }
        if (!networkRegistrationInfo.isNetworkRegistered()) {
            this.mImsVopsState = -1;
            return false;
        }
        int i = (vopsSupportInfo.isVopsSupported() || (iDcSettings = this.mDcSettings) == null || iDcSettings.isVopsIgnored()) ? 1 : 0;
        if (this.mImsVopsState == i && this.mImsVopsPlmn.equals(this.mNetworkOperator)) {
            return false;
        }
        int i2 = this.mSlotId;
        StringBuilder sb = new StringBuilder("VoPS support indication is updated to [");
        sb.append(i == 1 ? "SUPPORTED" : "NOT_SUPPORTED");
        sb.append("] on PLMN(");
        sb.append(this.mNetworkOperator);
        sb.append(")");
        ImsLog.d(i2, sb.toString());
        this.mImsVopsState = i;
        this.mImsVopsPlmn = this.mNetworkOperator;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateLteInfo(ServiceState serviceState) {
        DataSpecificRegistrationInfo dataSpecificInfo;
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo == null || (dataSpecificInfo = networkRegistrationInfo.getDataSpecificInfo()) == null) {
            return false;
        }
        int lteAttachResultType = getLteAttachResultType(dataSpecificInfo.getLteAttachResultType());
        int lteAttachExtraInfo = getLteAttachExtraInfo(dataSpecificInfo.getLteAttachExtraInfo());
        if (this.mLteAttachResultType == lteAttachResultType && this.mLteAttachExtraInfo == lteAttachExtraInfo) {
            return false;
        }
        ImsLog.d(this.mSlotId, "lte attach result = " + lteAttachResultType + ", extra = " + lteAttachExtraInfo);
        this.mLteAttachResultType = lteAttachResultType;
        this.mLteAttachExtraInfo = lteAttachExtraInfo;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateNetworkRegistrationState(ServiceState serviceState) {
        boolean z;
        int wwanNetworkRegistrationState = getWwanNetworkRegistrationState(serviceState);
        if (wwanNetworkRegistrationState != this.mNetworkRegistrationState) {
            this.mNetworkRegistrationState = wwanNetworkRegistrationState;
            z = true;
        } else {
            z = false;
        }
        int i = this.mNetworkRegistrationState;
        if (i == 1 || i == 5) {
            this.mNetworkRegistrationRejectCause = 0;
            return z;
        }
        int wwanNetworkRegistrationRejectCause = getWwanNetworkRegistrationRejectCause(serviceState);
        if (wwanNetworkRegistrationRejectCause != 0) {
            this.mNetworkRegistrationRejectCause = wwanNetworkRegistrationRejectCause;
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyNetworkOperatorChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onNetworkOperatorChanged(this.mNetworkOperator);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDataServiceStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onDataServiceStateChanged(this.mDataServiceState);
        }
        this.mSystem.notifyServiceStateChanged(this.mDataServiceState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyVoiceServiceStateChanged() {
        this.mSystem.notifyEvent(16, this.mVoiceServiceState, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyNetworkTypeChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onDataNetworkTypeChanged();
        }
        this.mSystem.notifyNetworkTypeChanged(getAvailableInternalAccessNetworkType(this.mNetworkType));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyVoiceNetworkTypeChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onVoiceNetworkTypeChanged();
        }
        this.mSystem.notifyVoiceNetworkTypeChanged(getInternalAccessNetworkType(this.mVoiceNetworkType));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyRoamingState(boolean z, boolean z2) {
        if (this.mRoamingChanged) {
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                ((IDcNetWatcher.Listener) it.next()).onRoamingStateChanged(isRoaming());
            }
            this.mRoamingChanged = false;
        }
        this.mSystem.notifyEvent(4, z ? 1 : 0, z2 ? 1 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyImsNetworkVopsChanged() {
        int i = this.mImsVopsState;
        if (i == -1) {
            return;
        }
        this.mSystem.notifyEvent(64, i, 0);
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onVopsStateChanged(this.mImsVopsState, this.mImsVopsPlmn);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLteInfoChanged() {
        this.mSystem.notifyEvent(32, this.mLteAttachResultType, this.mLteAttachExtraInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyNetworkRegistrationStateChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IDcNetWatcher.Listener) it.next()).onNetworkRegistrationStateChanged(this.mNetworkRegistrationState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getAirplaneMode() {
        return AppContext.getInstance().getContentProviderProxy().getGlobalSettings().getInt("airplane_mode_on", -1);
    }

    public class DcNetWatcherReceiver extends BroadcastReceiver {
        public DcNetWatcherReceiver() {
        }

        public void register() {
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, new IntentFilter("android.intent.action.AIRPLANE_MODE"));
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            ImsLog.i(DcNetWatcher.this.mSlotId, ImsLog.lastSubString(action, "."));
            if (DcNetWatcher.this.mDcNetWatcherHandler == null) {
                return;
            }
            if ("android.intent.action.AIRPLANE_MODE".equals(action)) {
                Message.obtain(DcNetWatcher.this.mDcNetWatcherHandler, DcNetWatcher.EVENT_AIRPLANE_MODE_CHANGED, intent).sendToTarget();
            }
        }
    }

    class DcNetWatcherConfigListener implements ConfigInterface.Listener {
        private DcNetWatcherConfigListener() {
        }

        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsLog.i(DcNetWatcher.this.mSlotId, "carrier config is changed");
            DcNetWatcher.this.loadImsSupportedAccessNetworks();
        }
    }

    final class DcNetWatcherNativeStateListener implements NativeStateInterface.Listener {
        private DcNetWatcherNativeStateListener() {
        }

        @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
        public void onNativeServiceReady() {
            ImsLog.i(DcNetWatcher.this.mSlotId, "NativeState: service ready.");
            Iterator it = DcNetWatcher.this.mListeners.iterator();
            while (it.hasNext()) {
                ((IDcNetWatcher.Listener) it.next()).onAirplaneModeChanged(DcNetWatcher.this.mAirplaneMode);
            }
            if (DcNetWatcher.this.mSystem != null) {
                DcNetWatcher.this.mSystem.notifyAirplaneModeChanged(DcNetWatcher.this.mAirplaneMode ? 1 : 0);
            }
            DcNetWatcher dcNetWatcher = DcNetWatcher.this;
            dcNetWatcher.notifyRoamingState(dcNetWatcher.mDataRoaming, DcNetWatcher.this.mVoiceRoaming);
            DcNetWatcher.this.notifyVoiceServiceStateChanged();
            DcNetWatcher.this.mSystem.notifyEvent(32, DcNetWatcher.this.mLteAttachResultType, DcNetWatcher.this.mLteAttachExtraInfo);
        }
    }

    class DcNetWatcherPhoneStateListener implements ImsPhoneStateListener {
        private IPhoneStateNotifier mNotifier;
        private PhoneStateInterface mPhoneState;

        enum NetworkServiceState {
            VOICE_SERVICE_STATE,
            NETWORK_OPERATOR,
            DATA_SERVICE_STATE,
            DATA_NETWORK_TYPE,
            VOICE_NETWORK_TYPE,
            ROAMING_STATE,
            VOPS_STATE,
            LTE_INFO,
            NETWORK_REGISTRATION_STATE
        }

        DcNetWatcherPhoneStateListener() {
        }

        public void dispose() {
            IPhoneStateNotifier iPhoneStateNotifier = this.mNotifier;
            if (iPhoneStateNotifier != null) {
                PhoneStateInterface phoneStateInterface = this.mPhoneState;
                if (phoneStateInterface != null) {
                    phoneStateInterface.removeNotifier(iPhoneStateNotifier);
                }
                this.mNotifier.setListener(null);
                this.mNotifier = null;
                this.mPhoneState = null;
            }
        }

        public void setListener() {
            PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, DcNetWatcher.this.mSlotId);
            this.mPhoneState = phoneStateInterface;
            if (phoneStateInterface != null) {
                IPhoneStateNotifier iPhoneStateNotifierCreateNotifier = phoneStateInterface.createNotifier(this, DcNetWatcher.this.mDcNetWatcherHandler.getLooper());
                this.mNotifier = iPhoneStateNotifierCreateNotifier;
                iPhoneStateNotifierCreateNotifier.setEvents(7);
                this.mPhoneState.addNotifier(this.mNotifier);
            }
        }

        @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
        public void onServiceStateChanged(ServiceState serviceState) {
            EnumSet enumSetNoneOf = EnumSet.noneOf(NetworkServiceState.class);
            if (DcNetWatcher.this.updateVoiceServiceState(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.VOICE_SERVICE_STATE);
            }
            if (DcNetWatcher.this.updateNetworkOperator(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.NETWORK_OPERATOR);
            }
            if (DcNetWatcher.this.updateDataServiceState(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.DATA_SERVICE_STATE);
            }
            if (DcNetWatcher.this.updateNetworkType(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.DATA_NETWORK_TYPE);
            }
            if (DcNetWatcher.this.updateVoiceNetworkType(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.VOICE_NETWORK_TYPE);
            }
            if (DcNetWatcher.this.updateRoamingState(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.ROAMING_STATE);
            }
            if (DcNetWatcher.this.updateVopsState(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.VOPS_STATE);
            }
            if (DcNetWatcher.this.is4G() && DcNetWatcher.this.updateLteInfo(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.LTE_INFO);
            }
            if (DcNetWatcher.this.updateNetworkRegistrationState(serviceState)) {
                enumSetNoneOf.add(NetworkServiceState.NETWORK_REGISTRATION_STATE);
            }
            if (enumSetNoneOf.isEmpty()) {
                return;
            }
            notifyServiceStateChanged(enumSetNoneOf);
        }

        private void notifyServiceStateChanged(Set set) {
            if (set.contains(NetworkServiceState.VOICE_SERVICE_STATE)) {
                DcNetWatcher.this.notifyVoiceServiceStateChanged();
            }
            if (set.contains(NetworkServiceState.NETWORK_OPERATOR)) {
                DcNetWatcher.this.notifyNetworkOperatorChanged();
            }
            if (set.contains(NetworkServiceState.DATA_SERVICE_STATE)) {
                DcNetWatcher.this.notifyDataServiceStateChanged();
            }
            if (set.contains(NetworkServiceState.DATA_NETWORK_TYPE)) {
                DcNetWatcher.this.notifyNetworkTypeChanged();
            }
            if (set.contains(NetworkServiceState.VOICE_NETWORK_TYPE)) {
                DcNetWatcher.this.notifyVoiceNetworkTypeChanged();
            }
            if (set.contains(NetworkServiceState.ROAMING_STATE)) {
                DcNetWatcher dcNetWatcher = DcNetWatcher.this;
                dcNetWatcher.notifyRoamingState(dcNetWatcher.mDataRoaming, DcNetWatcher.this.mVoiceRoaming);
            }
            if (set.contains(NetworkServiceState.VOPS_STATE)) {
                DcNetWatcher.this.notifyImsNetworkVopsChanged();
            }
            if (set.contains(NetworkServiceState.LTE_INFO)) {
                DcNetWatcher.this.notifyLteInfoChanged();
            }
            if (set.contains(NetworkServiceState.NETWORK_REGISTRATION_STATE)) {
                DcNetWatcher.this.notifyNetworkRegistrationStateChanged();
            }
        }
    }

    class DcNetWatcherHandler extends Handler {
        DcNetWatcherHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Objects.requireNonNull(message, "msg must not be null");
            ImsLog.i(DcNetWatcher.this.mSlotId, "Message(" + message.what + ")");
            if (message.what == DcNetWatcher.EVENT_AIRPLANE_MODE_CHANGED) {
                handleAirplaneModeChanged(message);
            }
        }

        private void handleAirplaneModeChanged(Message message) {
            Intent intent = (Intent) message.obj;
            if (intent == null) {
                return;
            }
            int i = 0;
            boolean booleanExtra = intent.getBooleanExtra("state", false);
            if (DcNetWatcher.this.mAirplaneMode == booleanExtra || DcNetWatcher.this.mContext == null) {
                return;
            }
            int airplaneMode = DcNetWatcher.getAirplaneMode();
            int i2 = DcNetWatcher.this.mSlotId;
            StringBuilder sb = new StringBuilder("AirplaneMode :: settings-db=");
            sb.append(airplaneMode);
            sb.append(", intent=");
            sb.append(booleanExtra ? 1 : 0);
            sb.append("-");
            sb.append(!booleanExtra ? "OFF" : "ON");
            ImsLog.i(i2, sb.toString());
            if (airplaneMode == 0 || airplaneMode == 1) {
                i = airplaneMode;
            } else {
                ImsLog.w(DcNetWatcher.this.mSlotId, "AirplaneMode :: settings(" + airplaneMode + ") is not valid; fallback to the default value(0)");
            }
            DcNetWatcher dcNetWatcher = DcNetWatcher.this;
            if (booleanExtra != i) {
                ImsLog.w(dcNetWatcher.mSlotId, "AirplaneMode :: state (intent=" + booleanExtra + ", settings=" + i + ") is not matched; ignored...");
                return;
            }
            dcNetWatcher.mAirplaneMode = booleanExtra;
            if (DcNetWatcher.this.mSystem != null) {
                DcNetWatcher.this.mSystem.notifyAirplaneModeChanged(DcNetWatcher.this.mAirplaneMode ? 1 : 0);
            }
            Iterator it = DcNetWatcher.this.mListeners.iterator();
            while (it.hasNext()) {
                ((IDcNetWatcher.Listener) it.next()).onAirplaneModeChanged(DcNetWatcher.this.mAirplaneMode);
            }
        }
    }
}
