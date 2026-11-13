package com.android.imsstack.system;

import android.os.Parcel;
import android.telephony.ims.stub.ImsConfigImplBase;
import android.util.ArraySet;
import android.util.SparseArray;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.jni.JniSystemListener;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.LocalLog;
import com.android.imsstack.util.MessageExecutor;
import java.io.FileDescriptor;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class SystemInterface implements JniSystemListener {
    private static final Map METHOD_TO_STRING = Map.ofEntries(Map.entry(601, "SET_TIMER"), Map.entry(602, "KILL_TIMER"), Map.entry(1, "GET_UUID"), Map.entry(2, "GET_BATTERY_LEVEL"), Map.entry(202, "IS_EMERGENCY_NUMBER"), Map.entry(203, "GET_TTY_MODE"), Map.entry(204, "GET_RTT_MODE"), Map.entry(412, "IS_IMS_VOICE_CALL_SUPPORTED"), Map.entry(405, "REQUEST_NETWORK"), Map.entry(406, "RELEASE_NETWORK"), Map.entry(404, "GET_ACCESS_NETWORK_INFO"), Map.entry(407, "GET_APN_NAME"), Map.entry(408, "GET_DATA_CONNECTION_STATE"), Map.entry(416, "GET_HOST_BY_NAME"), Map.entry(415, "GET_IFACE_ID"), Map.entry(413, "GET_IFACE_NAME"), Map.entry(411, "GET_IPCAN_CATEGORY"), Map.entry(414, "GET_LAST_ACCESS_NETWORK_INFO"), Map.entry(409, "GET_LOCAL_ADDRESS"), Map.entry(410, "GET_PCSCF_ADDRESSES"), Map.entry(402, "GET_ROAMING_STATE"), Map.entry(403, "GET_SERVICE_STATE"), Map.entry(419, "IS_EMERGENCY_ONLY"), Map.entry(417, "IS_IMS_EMERGENCY_CALL_SUPPORTED"), Map.entry(420, "IS_MOBILE_DATA_ENABLED"), Map.entry(421, "GET_VOICE_SERVICE_STATE"), Map.entry(422, "GET_VOICE_ROAMING_TYPE"), Map.entry(423, "GET_DATA_ROAMING_TYPE"), Map.entry(424, "GET_MTU"), Map.entry(425, "IS_EMERGENCY_ATTACH_SUPPORTED"), Map.entry(426, "BIND_SOCKET"), Map.entry(427, "IS_IPV6_PREFERRED"), Map.entry(428, "GET_NETWORK_REGISTRATION_REJECT_CAUSE"), Map.entry(429, "GET_CELLULAR_SERVICE_STATE"), Map.entry(430, "GET_ACCESS_NETWORK_PLMN"), Map.entry(431, "IS_DATA_NETWORK_ROAMING"), Map.entry(701, "GET_PREFERENCE"), Map.entry(702, "SET_PREFERENCE"), Map.entry(704, "GET_PRIVATE_PROPERTY"), Map.entry(705, "SET_PRIVATE_PROPERTY"), Map.entry(706, "GET_CARRIER_CONFIG"), Map.entry(801, "SEND_EVENT"), Map.entry(151, "GET_ISIM_STATE"), Map.entry(152, "GET_ISIM_RECORD"), Map.entry(153, "REQUEST_ISIM_AUTH"), Map.entry(154, "REQUEST_USIM_AUTH"), Map.entry(401, "GET_NETWORK_TYPE"), Map.entry(418, "GET_VOICE_NETWORK_TYPE"), Map.entry(201, "GET_CS_CALL_STATE"), Map.entry(101, "GET_DEVICE_ID"), Map.entry(102, "GET_DEVICE_NAME"), Map.entry(103, "GET_DEVICE_SOFTWARE_VERSION"), Map.entry(104, "GET_EXTERNAL_STORAGE_PATH"), Map.entry(105, "GET_PHONE_NUMBER"), Map.entry(106, "GET_SUBSCRIBER_ID"), Map.entry(107, "GET_SIM_MCC"), Map.entry(108, "GET_SIM_MNC"), Map.entry(109, "GET_SIM_COUNTRY_ISO"), Map.entry(110, "GET_NETWORK_COUNTRY_ISO"), Map.entry(111, "GET_NETWORK_OPERATOR"), Map.entry(503, "GET_WIFI_STATE"), Map.entry(502, "GET_WIFI_CONNECTION_STATE"), Map.entry(501, "GET_WIFI_BSS_ID"), Map.entry(504, "GET_WIFI_SSID"), Map.entry(1101, "IS_WFC_ENABLED"), Map.entry(1102, "GET_WFC_PREFERENCES"), Map.entry(1103, "IS_WFC_PROVISIONED"), Map.entry(1104, "GET_WFC_ADDRESS_ID"), Map.entry(1201, "START_LISTENING_FOR_LOCATION"), Map.entry(1202, "STOP_LISTENING_FOR_LOCATION"), Map.entry(1203, "GET_LAST_KNOWN_LOCATION"), Map.entry(1204, "REQUEST_LOCATION_UPDATE"), Map.entry(1205, "CANCEL_LOCATION_UPDATE"), Map.entry(802, "SET_EVENT"), Map.entry(803, "RESET_EVENT"), Map.entry(205, "GET_CS_CALL_STATE_IN_OTHER_SLOT"), Map.entry(1501, "ADD_IPSEC_SA_PARAMETER"), Map.entry(1502, "REMOVE_IPSEC_SA_PARAMETER"), Map.entry(1503, "APPLY_IPSEC_SA"), Map.entry(1504, "REMOVE_IPSEC_SA"), Map.entry(1301, "START_IMS_TRAFFIC"), Map.entry(1302, "STOP_IMS_TRAFFIC"), Map.entry(1303, "TRIGGER_EPS_FALLBACK"), Map.entry(1304, "SET_TRAFFIC_PRIORITY"), Map.entry(206, "IS_CROSS_SIM_REDIALING_AVAILABLE"), Map.entry(1601, "LOG_SIP_MESSAGE"));
    private static SystemInterface sSystemInterface = null;
    private final MessageExecutor mDefaultExecutor;
    private DefaultSystemCallInterface mDefaultSystemCall;
    private long mNativeObject;
    private final LocalLog mSystemCallLog;
    private final SparseArray mSystems;

    private SystemInterface() {
        this(new MessageExecutor(SystemInterface.class.getSimpleName()));
    }

    protected SystemInterface(MessageExecutor messageExecutor) {
        this.mNativeObject = 0L;
        this.mSystemCallLog = new LocalLog(100);
        this.mSystems = new SparseArray(2);
        this.mDefaultExecutor = messageExecutor;
    }

    public static SystemInterface getInstance() {
        if (sSystemInterface == null) {
            sSystemInterface = new SystemInterface();
        }
        return sSystemInterface;
    }

    public static void setSystemInterface(SystemInterface systemInterface) {
        sSystemInterface = systemInterface;
    }

    public void init() {
        ImsLog.i("ImsSystem#init: nativeObject=" + this.mNativeObject);
        if (this.mNativeObject == 0) {
            long j = JniImsProxy.getInterface(1, 0);
            this.mNativeObject = j;
            JniImsProxy.setSystemListener(j, this);
        }
    }

    private ImsSystem getSystemForSlot(int i) {
        ImsSystem imsSystem;
        synchronized (this.mSystems) {
            imsSystem = (ImsSystem) this.mSystems.get(i);
        }
        return imsSystem;
    }

    public ISystem getSystem(int i) {
        return getSystemForSlot(i);
    }

    protected void start(int i, MessageExecutor messageExecutor, MmTelFeatureRegistry mmTelFeatureRegistry) {
        Objects.requireNonNull(mmTelFeatureRegistry, "mmTelFeatureRegistry must not be null");
        ImsLog.d(i, "ImsSystem" + i + " is started.");
        if (getSystemForSlot(i) == null) {
            ImsSystem imsSystem = new ImsSystem(i, messageExecutor, mmTelFeatureRegistry);
            synchronized (this.mSystems) {
                this.mSystems.put(i, imsSystem);
            }
        }
    }

    public void start(int i) {
        start(i, null, ImsServiceRegistry.getInstance(i).getMmTelFeatureRegistry());
    }

    public void stop(int i) {
        ImsLog.d(i, "ImsSystem" + i + " is stopped.");
        ImsSystem systemForSlot = getSystemForSlot(i);
        if (systemForSlot != null) {
            systemForSlot.dispose();
        }
        synchronized (this.mSystems) {
            this.mSystems.remove(i);
        }
    }

    public void setSystemCallInterface(DefaultSystemCallInterface defaultSystemCallInterface) {
        this.mDefaultSystemCall = defaultSystemCallInterface;
    }

    public void notifyLowBatteryStateChanged() {
        synchronized (this.mSystems) {
            for (int i = 0; i < this.mSystems.size(); i++) {
                try {
                    ImsSystem imsSystem = (ImsSystem) this.mSystems.get(i);
                    if (imsSystem != null) {
                        imsSystem.notifyEvent(1, 1, 0);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public void notifyLowBatteryState() {
        synchronized (this.mSystems) {
            for (int i = 0; i < this.mSystems.size(); i++) {
                try {
                    ImsSystem imsSystem = (ImsSystem) this.mSystems.get(i);
                    if (imsSystem != null) {
                        imsSystem.notifyEvent(1, 0, 0);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public void notifyLowBatteryState(int i) {
        ImsSystem systemForSlot = getSystemForSlot(i);
        if (systemForSlot != null) {
            systemForSlot.notifyEvent(1, 0, 0);
        }
    }

    public void notifyTimerExpired(final long j) {
        this.mDefaultExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyTimerExpired$0(j);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyTimerExpired$0(long j) {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInt(0);
            parcelObtain.writeInt(524290);
            parcelObtain.writeLong(j);
            sendSystemEvent(parcelObtain);
        } finally {
            parcelObtain.recycle();
        }
    }

    public void notifyBatteryLevelChanged(final int i) {
        this.mDefaultExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyBatteryLevelChanged$1(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyBatteryLevelChanged$1(int i) {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInt(0);
            parcelObtain.writeInt(262147);
            parcelObtain.writeInt(i);
            sendSystemEvent(parcelObtain);
        } finally {
            parcelObtain.recycle();
        }
    }

    public void notifyWifiStateChanged(final int i) {
        this.mDefaultExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyWifiStateChanged$2(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyWifiStateChanged$2(int i) {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInt(0);
            parcelObtain.writeInt(131080);
            parcelObtain.writeInt(i);
            sendSystemEvent(parcelObtain);
        } finally {
            parcelObtain.recycle();
        }
    }

    public void notifyWifiConnectionStateChanged(final int i) {
        this.mDefaultExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyWifiConnectionStateChanged$3(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyWifiConnectionStateChanged$3(int i) {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInt(0);
            parcelObtain.writeInt(131081);
            parcelObtain.writeInt(i);
            sendSystemEvent(parcelObtain);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.android.imsstack.jni.JniSystemListener
    public byte[] onMessage(Parcel parcel, FileDescriptor fileDescriptor) {
        Parcel parcelObtain = Parcel.obtain();
        try {
            handleMessage(parcel, fileDescriptor, parcelObtain);
            if (parcelObtain.dataSize() != 0) {
                byte[] bArrMarshall = parcelObtain.marshall();
                parcelObtain.recycle();
                return bArrMarshall;
            }
        } catch (Throwable th) {
            try {
                ImsLog.i("ImsSystem#onMessage: " + th.toString());
                th.printStackTrace();
            } finally {
                parcelObtain.recycle();
            }
        }
        return JniImsProxy.RESULT_FAILURE;
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("SystemInterface:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("System call logs:");
        indentingPrintWriter.increaseIndent();
        this.mSystemCallLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.decreaseIndent();
    }

    private void handleMessage(Parcel parcel, FileDescriptor fileDescriptor, Parcel parcel2) {
        int i = parcel.readInt();
        int i2 = parcel.readInt();
        LocalLog localLog = this.mSystemCallLog;
        StringBuilder sb = new StringBuilder("S");
        sb.append(i);
        sb.append(": ");
        Map map = METHOD_TO_STRING;
        sb.append((String) map.get(Integer.valueOf(i2)));
        localLog.log(sb.toString());
        if (!handleDefaultSystemCall(i2, parcel, parcel2)) {
            parcel.setDataPosition(0);
            i = parcel.readInt();
            i2 = parcel.readInt();
            ImsSystem systemForSlot = getSystemForSlot(i);
            if (systemForSlot != null) {
                systemForSlot.handleSystemCall(i2, parcel, fileDescriptor, parcel2);
            }
        }
        if (parcel2.dataSize() == 0) {
            StringBuilder sb2 = new StringBuilder("ImsSystem: ");
            sb2.append(ImsLog.DBG ? (String) map.get(Integer.valueOf(i2)) : Integer.toString(i2));
            sb2.append(" is not handled.");
            ImsLog.d(i, sb2.toString());
        }
    }

    private boolean handleDefaultSystemCall(int i, Parcel parcel, Parcel parcel2) {
        if (this.mDefaultSystemCall == null) {
            return false;
        }
        if (i == 1 || i == 2) {
            handleSystemCallForCommon(i, parcel, parcel2);
        } else if (i == 102 || i == 104) {
            handleSystemCallForDevice(i, parcel2);
        } else if (i == 206) {
            handleSystemCallForCrossSimRedialing(i, parcel, parcel2);
        } else {
            if (i == 801) {
                return handleSystemCallForEvent(i, parcel, parcel2);
            }
            if (i == 1304) {
                handleSystemCallForRadio(i, parcel, parcel2);
            } else if (i == 601 || i == 602) {
                handleSystemCallForTimer(i, parcel, parcel2);
            } else if (i == 701 || i == 702) {
                handleSystemCallForPreference(i, parcel, parcel2);
            } else if (i != 704 && i != 705) {
                switch (i) {
                    case 501:
                    case 502:
                    case 503:
                    case 504:
                        handleSystemCallForWifi(i, parcel2);
                        break;
                    default:
                        return false;
                }
            } else {
                handleSystemCallForConfiguration(i, parcel, parcel2);
            }
        }
        return true;
    }

    private void handleSystemCallForTimer(int i, Parcel parcel, Parcel parcel2) {
        if (i == 601) {
            long j = parcel.readLong();
            parcel2.writeInt(this.mDefaultSystemCall.startTimer(parcel.readLong(), j) ? 1 : 0);
        } else if (i == 602) {
            this.mDefaultSystemCall.stopTimer(parcel.readLong());
            parcel2.writeInt(1);
        }
    }

    private void handleSystemCallForPreference(int i, Parcel parcel, Parcel parcel2) {
        if (i == 701) {
            parcel2.writeString(this.mDefaultSystemCall.getPreference(parcel.readString(), parcel.readString(), parcel.readInt()));
            return;
        }
        if (i == 702) {
            parcel2.writeInt(this.mDefaultSystemCall.setPreference(parcel.readString(), parcel.readString(), parcel.readString(), parcel.readInt()) ? 1 : 0);
        }
    }

    private void handleSystemCallForWifi(int i, Parcel parcel) {
        WifiInterface wifiInterface = this.mDefaultSystemCall.getWifiInterface();
        if (wifiInterface != null) {
            if (i == 503) {
                parcel.writeInt(wifiInterface.isWifiEnabled() ? 1 : 0);
                return;
            }
            if (i == 502) {
                parcel.writeInt(wifiInterface.isWifiConnected() ? 1 : 0);
                return;
            } else if (i == 501) {
                parcel.writeString(wifiInterface.getBssId());
                return;
            } else {
                if (i == 504) {
                    parcel.writeString(wifiInterface.getSsId());
                    return;
                }
                return;
            }
        }
        if (i == 503) {
            parcel.writeInt(0);
            return;
        }
        if (i == 502) {
            parcel.writeInt(0);
        } else if (i == 501) {
            parcel.writeString("");
        } else if (i == 504) {
            parcel.writeString("");
        }
    }

    private void handleSystemCallForCommon(int i, Parcel parcel, Parcel parcel2) {
        if (i == 1) {
            int i2 = parcel.readInt();
            parcel2.writeString(this.mDefaultSystemCall.getUuid(i2, i2 == 3 ? parcel.readString() : null));
        } else if (i == 2) {
            parcel2.writeInt(this.mDefaultSystemCall.getBatteryLevel());
        }
    }

    private void handleSystemCallForDevice(int i, Parcel parcel) {
        if (i == 102) {
            parcel.writeString(this.mDefaultSystemCall.getDeviceName());
        } else if (i == 104) {
            parcel.writeString(this.mDefaultSystemCall.getExternalStoragePath());
        }
    }

    private void handleSystemCallForConfiguration(int i, Parcel parcel, Parcel parcel2) {
        if (i == 704) {
            int i2 = parcel.readInt();
            String string = parcel.readString();
            int i3 = parcel.readInt();
            if (i2 == 1) {
                parcel2.writeString(ImsPrivateProperties.Persistent.get(string, "", i3));
                return;
            } else {
                parcel2.writeString(ImsPrivateProperties.Ephemeral.get(string, "", i3));
                return;
            }
        }
        if (i == 705) {
            int i4 = parcel.readInt();
            String string2 = parcel.readString();
            String string3 = parcel.readString();
            int i5 = parcel.readInt();
            if (i4 == 1) {
                ImsPrivateProperties.Persistent.set(string2, string3, i5);
            } else {
                ImsPrivateProperties.Ephemeral.set(string2, string3, i5);
            }
            parcel2.writeInt(1);
        }
    }

    private boolean handleSystemCallForEvent(int i, Parcel parcel, Parcel parcel2) {
        if (i == 801) {
            int i2 = parcel.readInt();
            int i3 = parcel.readInt();
            int i4 = parcel.readInt();
            if (i2 == 2) {
                this.mDefaultSystemCall.acquireWakeLock(i4);
                parcel2.writeInt(1);
                return true;
            }
            if (i2 == 4) {
                WifiInterface wifiInterface = this.mDefaultSystemCall.getWifiInterface();
                if (wifiInterface != null) {
                    wifiInterface.requestWifiService(i3 == 1);
                    parcel2.writeInt(1);
                } else {
                    parcel2.writeInt(0);
                }
                return true;
            }
        }
        return false;
    }

    private void handleSystemCallForRadio(int i, Parcel parcel, Parcel parcel2) {
        if (i == 1304) {
            this.mDefaultSystemCall.setTrafficPriority(parcel.readInt(), parcel.readInt());
            parcel2.writeInt(1);
        }
    }

    private void handleSystemCallForCrossSimRedialing(int i, Parcel parcel, Parcel parcel2) {
        if (i == 206) {
            parcel2.writeInt(this.mDefaultSystemCall.isCrossSimRedialingAvailable(parcel.readInt()) ? 1 : 0);
        }
    }

    protected void sendSystemEvent(Parcel parcel) {
        try {
            JniImsProxy.sendDataForSystem(this.mNativeObject, parcel.marshall());
        } catch (RuntimeException e) {
            ImsLog.e("ImsSystem#sendSystemEvent: " + e);
        }
    }

    class ImsSystem implements ISystem, MmTelFeatureRegistry.Listener {
        private final MessageExecutor mExecutor;
        private final MmTelFeatureRegistry mMmTelFeatureRegistry;
        private final ArraySet mRegisteredEvents = new ArraySet();
        private final int mSlotId;
        private SystemCallInterface mSystemCall;

        ImsSystem(int i, MessageExecutor messageExecutor, MmTelFeatureRegistry mmTelFeatureRegistry) {
            this.mSlotId = i;
            if (messageExecutor == null) {
                messageExecutor = new MessageExecutor("ImsSystem" + i);
            }
            this.mExecutor = messageExecutor;
            this.mMmTelFeatureRegistry = mmTelFeatureRegistry;
            mmTelFeatureRegistry.addListener(this);
        }

        public void dispose() {
            this.mMmTelFeatureRegistry.removeListener(this);
            this.mExecutor.removeCallbacksAndMessages(null);
        }

        @Override // com.android.imsstack.system.ISystem
        public void setSystemCallInterface(SystemCallInterface systemCallInterface) {
            this.mSystemCall = systemCallInterface;
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyAirplaneModeChanged(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyAirplaneModeChanged$0(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyAirplaneModeChanged$0(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65537);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyDataConnectionFailed(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyDataConnectionFailed$1(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyDataConnectionFailed$1(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65540);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyDataConnectionIpcanChanged(final int i, final int i2) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyDataConnectionIpcanChanged$2(i, i2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyDataConnectionIpcanChanged$2(int i, int i2) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65550);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyDataConnectionStateChanged(final int i, final int i2) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyDataConnectionStateChanged$3(i, i2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyDataConnectionStateChanged$3(int i, int i2) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65541);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyNetworkTypeChanged(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyNetworkTypeChanged$4(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyNetworkTypeChanged$4(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65542);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyVoiceNetworkTypeChanged(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyVoiceNetworkTypeChanged$5(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyVoiceNetworkTypeChanged$5(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65551);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyServiceStateChanged(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyServiceStateChanged$6(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyServiceStateChanged$6(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(65543);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyConfigurationChanged(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyConfigurationChanged$7(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyConfigurationChanged$7(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(1048586);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyEvent(final int i, final int i2, final int i3) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyEvent$8(i, i2, i3);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyEvent$8(int i, int i2, int i3) {
            if (!isEventRegistered(i)) {
                ImsLog.w("Event(0x" + Integer.toHexString(i) + ") is not registered");
                return;
            }
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(2097163);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                parcelObtain.writeInt(i3);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyIsimState(final int i, final String str) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyIsimState$9(i, str);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyIsimState$9(int i, String str) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(4194316);
                parcelObtain.writeInt(i);
                parcelObtain.writeString(str);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyIsimAuthenticationResponse(final int i, final String str, final long j) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyIsimAuthenticationResponse$10(i, str, j);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyIsimAuthenticationResponse$10(int i, String str, long j) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(4194316);
                parcelObtain.writeInt(i);
                parcelObtain.writeString(str);
                parcelObtain.writeLong(j);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyUsimAuthenticationResponse(final int i, final String str, final long j) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyUsimAuthenticationResponse$11(i, str, j);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyUsimAuthenticationResponse$11(int i, String str, long j) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(8388621);
                parcelObtain.writeInt(i);
                parcelObtain.writeString(str);
                parcelObtain.writeLong(j);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyRadioConnectionFailed(final int i, final int i2, final int i3, final int i4, final int i5) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyRadioConnectionFailed$12(i, i2, i3, i4, i5);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyRadioConnectionFailed$12(int i, int i2, int i3, int i4, int i5) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(16777232);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                parcelObtain.writeInt(i3);
                parcelObtain.writeInt(i4);
                parcelObtain.writeInt(i5);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyRadioConnectionSetupPrepared(final int i, final int i2) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyRadioConnectionSetupPrepared$13(i, i2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyRadioConnectionSetupPrepared$13(int i, int i2) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(16777232);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifySsacInfo(final int i, final int i2, final int i3, final int i4, final int i5) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifySsacInfo$14(i, i2, i3, i4, i5);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifySsacInfo$14(int i, int i2, int i3, int i4, int i5) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(16777232);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(i2);
                parcelObtain.writeInt(i3);
                parcelObtain.writeInt(i4);
                parcelObtain.writeInt(i5);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifySimultaneousCallingSupportChanged(final int i, final boolean z) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifySimultaneousCallingSupportChanged$15(i, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifySimultaneousCallingSupportChanged$15(int i, boolean z) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(16777232);
                parcelObtain.writeInt(i);
                parcelObtain.writeInt(z ? 1 : 0);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.system.ISystem
        public void notifyLocationUpdateCompleted(final int i) {
            this.mExecutor.execute(new Runnable() { // from class: com.android.imsstack.system.SystemInterface$ImsSystem$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyLocationUpdateCompleted$16(i);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyLocationUpdateCompleted$16(int i) {
            Parcel parcelObtain = Parcel.obtain();
            try {
                parcelObtain.writeInt(this.mSlotId);
                parcelObtain.writeInt(33554449);
                parcelObtain.writeInt(1);
                parcelObtain.writeInt(i);
                SystemInterface.this.sendSystemEvent(parcelObtain);
            } finally {
                parcelObtain.recycle();
            }
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onAdvancedCallingSettingChanged() {
            notifyEvent(256, this.mMmTelFeatureRegistry.isAdvancedCallingSettingEnabled() ? 1 : 0, 0);
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onVoWiFiSettingChanged() {
            boolean zIsVoWiFiSettingEnabled = this.mMmTelFeatureRegistry.isVoWiFiSettingEnabled();
            notifyEvent(128, zIsVoWiFiSettingEnabled ? 1 : 0, this.mMmTelFeatureRegistry.getVoWiFiModeSetting());
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onRttModeChanged() {
            notifyEvent(1024, this.mMmTelFeatureRegistry.getRttMode(), 0);
        }

        public boolean isEventRegistered(int i) {
            boolean zContains;
            synchronized (this.mRegisteredEvents) {
                zContains = this.mRegisteredEvents.contains(Integer.valueOf(i));
            }
            return zContains;
        }

        public void registerEvent(int i) {
            ImsLog.d(this.mSlotId, "registerEvent: 0x" + Integer.toHexString(i));
            synchronized (this.mRegisteredEvents) {
                this.mRegisteredEvents.add(Integer.valueOf(i));
            }
        }

        public void unregisterEvent(int i) {
            ImsLog.d(this.mSlotId, "unregisterEvent: 0x" + Integer.toHexString(i));
            synchronized (this.mRegisteredEvents) {
                this.mRegisteredEvents.remove(Integer.valueOf(i));
            }
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:43:0x0082 A[FALL_THROUGH] */
        /* JADX WARN: Code duplicated, block: B:45:0x0086 A[FALL_THROUGH] */
        /* JADX WARN: Switch 'out' block B:43:0x0082 for B:10:0x0012 already processed. Defaulting to fallback option. */
        public void handleSystemCall(int i, Parcel parcel, FileDescriptor fileDescriptor, Parcel parcel2) {
            if (this.mSystemCall == null) {
                return;
            }
            switch (i) {
                case 101:
                case 103:
                case 418:
                    handleSystemCallForTelephony(i, parcel, parcel2);
                    break;
                case 419:
                case 420:
                case 421:
                case 422:
                case 423:
                case 424:
                case 425:
                case 426:
                case 427:
                case 428:
                case 429:
                case 430:
                case 431:
                    handleSystemCallForNetwork(i, parcel, fileDescriptor, parcel2);
                    break;
                case 1501:
                case 1502:
                case 1503:
                case 1504:
                    handleSystemCallForIpSec(i, parcel, fileDescriptor, parcel2);
                    break;
                case 1601:
                    int i2 = parcel.readInt();
                    byte[] bArrCreateByteArray = parcel.createByteArray();
                    if (bArrCreateByteArray != null) {
                        this.mSystemCall.logSipMessage(new String(bArrCreateByteArray, StandardCharsets.UTF_8), this.mSlotId, i2);
                    }
                    parcel2.writeInt(1);
                    break;
                default:
                    switch (i) {
                        default:
                            switch (i) {
                                case 151:
                                case 152:
                                case 153:
                                case 154:
                                    handleSystemCallForSim(i, parcel, parcel2);
                                    break;
                                default:
                                    switch (i) {
                                        case 201:
                                        case 202:
                                        case 205:
                                            break;
                                        case 203:
                                        case 204:
                                            handleSystemCallForCallSettings(i, parcel2);
                                            break;
                                        default:
                                            switch (i) {
                                                case 401:
                                                    break;
                                                default:
                                                    switch (i) {
                                                        case 413:
                                                        case 414:
                                                        case 415:
                                                        case 416:
                                                            break;
                                                        default:
                                                            switch (i) {
                                                                case 801:
                                                                    if (parcel.readInt() == 1) {
                                                                        parcel2.writeInt(this.mSystemCall.updateNativeServiceReady(true));
                                                                    }
                                                                    break;
                                                                case 802:
                                                                    registerEvent(parcel.readInt());
                                                                    parcel2.writeInt(1);
                                                                    break;
                                                                case 803:
                                                                    unregisterEvent(parcel.readInt());
                                                                    parcel2.writeInt(1);
                                                                    break;
                                                                default:
                                                                    switch (i) {
                                                                        case 1101:
                                                                        case 1102:
                                                                        case 1103:
                                                                        case 1104:
                                                                            handleSystemCallForWifiCalling(i, parcel2);
                                                                            break;
                                                                        default:
                                                                            switch (i) {
                                                                                case 1201:
                                                                                case 1202:
                                                                                case 1203:
                                                                                case 1204:
                                                                                case 1205:
                                                                                    handleSystemCallForLocation(i, parcel, parcel2);
                                                                                    break;
                                                                                default:
                                                                                    switch (i) {
                                                                                        case 1301:
                                                                                        case 1302:
                                                                                        case 1303:
                                                                                            handleSystemCallForRadio(i, parcel, parcel2);
                                                                                            break;
                                                                                        default:
                                                                                            handleSystemCallForOthers(i, parcel2);
                                                                                            break;
                                                                                    }
                                                                                    break;
                                                                            }
                                                                            break;
                                                                    }
                                                                    break;
                                                            }
                                                            break;
                                                    }
                                                case 402:
                                                case 403:
                                                case 404:
                                                case 405:
                                                case 406:
                                                case 407:
                                                case 408:
                                                case 409:
                                                case 410:
                                                case 411:
                                                    handleSystemCallForNetwork(i, parcel, fileDescriptor, parcel2);
                                                    break;
                                            }
                                            break;
                                    }
                                    break;
                            }
                        case 105:
                        case 106:
                        case 107:
                        case 108:
                        case 109:
                        case 110:
                        case 111:
                            handleSystemCallForTelephony(i, parcel, parcel2);
                            break;
                    }
                    break;
            }
        }

        private void handleSystemCallForCallSettings(int i, Parcel parcel) {
            if (i == 203) {
                parcel.writeInt(this.mMmTelFeatureRegistry.getTtyMode());
            } else if (i == 204) {
                parcel.writeInt(this.mMmTelFeatureRegistry.getRttMode());
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r0v12, types: [boolean] */
        /* JADX WARN: Type inference failed for: r0v14, types: [boolean] */
        /* JADX WARN: Type inference failed for: r0v19 */
        private void handleSystemCallForNetwork(int i, Parcel parcel, FileDescriptor fileDescriptor, Parcel parcel2) {
            int ifaceId;
            int iBindSocket = 0;
            int mtu = 0;
            String localAddress = null;
            String[] hostByName = null;
            String ifaceName = null;
            switch (i) {
                case 402:
                    parcel2.writeInt(this.mSystemCall.isNetworkRoaming() ? 1 : 0);
                    break;
                case 403:
                    parcel2.writeInt(this.mSystemCall.getDataServiceState());
                    break;
                case 404:
                    IDcUtils.AccessNetworkInfo accessNetworkInfo = this.mSystemCall.getAccessNetworkInfo(parcel.readInt());
                    parcel2.writeInt(accessNetworkInfo.mNetworkType);
                    String[] strArr = accessNetworkInfo.mAni;
                    int length = strArr != null ? strArr.length : 0;
                    parcel2.writeInt(length);
                    for (int i2 = 0; i2 < length; i2++) {
                        parcel2.writeString(accessNetworkInfo.mAni[i2]);
                    }
                    break;
                case 405:
                    parcel2.writeInt(this.mSystemCall.requestNetwork(parcel.readInt()) ? 1 : 0);
                    break;
                case 406:
                    parcel2.writeInt(this.mSystemCall.releaseNetwork(parcel.readInt()) ? 1 : 0);
                    break;
                case 407:
                    parcel2.writeString(this.mSystemCall.getApnName(parcel.readInt()));
                    break;
                case 408:
                    parcel2.writeInt(this.mSystemCall.getDataConnectionState(parcel.readInt()));
                    break;
                case 409:
                    int i3 = parcel.readInt();
                    int i4 = parcel.readInt();
                    if (i3 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        if (wifiInterface != null) {
                            localAddress = wifiInterface.getLocalAddress(i4);
                        }
                    } else {
                        localAddress = this.mSystemCall.getLocalAddress(i3, i4);
                    }
                    parcel2.writeString(localAddress);
                    break;
                case 410:
                    String[] pcscfAddresses = this.mSystemCall.getPcscfAddresses(parcel.readInt(), parcel.readInt());
                    parcel2.writeInt(pcscfAddresses.length);
                    for (String str : pcscfAddresses) {
                        parcel2.writeString(str);
                    }
                    break;
                case 411:
                    int i5 = parcel.readInt();
                    if (i5 == EApnType.WIFI.getType()) {
                        parcel2.writeInt(1);
                    } else {
                        parcel2.writeInt(this.mSystemCall.getIpcanCategory(i5));
                    }
                    break;
                case 413:
                    int i6 = parcel.readInt();
                    if (i6 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface2 = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        if (wifiInterface2 != null) {
                            ifaceName = wifiInterface2.getIfaceName();
                        }
                    } else {
                        ifaceName = this.mSystemCall.getIfaceName(i6);
                    }
                    parcel2.writeString(ifaceName);
                    break;
                case 414:
                    String[] lastAccessNetworkInfo = this.mSystemCall.getLastAccessNetworkInfo(parcel.readInt());
                    parcel2.writeInt(lastAccessNetworkInfo.length);
                    for (String str2 : lastAccessNetworkInfo) {
                        parcel2.writeString(str2);
                    }
                    break;
                case 415:
                    int i7 = parcel.readInt();
                    if (i7 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface3 = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        ifaceId = wifiInterface3 != null ? wifiInterface3.getIfaceId() : -1;
                    } else {
                        ifaceId = this.mSystemCall.getIfaceId(i7);
                    }
                    parcel2.writeInt(ifaceId);
                    break;
                case 416:
                    int i8 = parcel.readInt();
                    int i9 = parcel.readInt();
                    String string = parcel.readString();
                    if (i8 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface4 = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        if (wifiInterface4 != null) {
                            hostByName = wifiInterface4.getHostByName(i9, string);
                        }
                    } else {
                        hostByName = this.mSystemCall.getHostByName(i8, i9, string);
                    }
                    int length2 = hostByName != null ? hostByName.length : 0;
                    parcel2.writeInt(length2);
                    for (int i10 = 0; i10 < length2; i10++) {
                        parcel2.writeString(hostByName[i10]);
                    }
                    break;
                case 419:
                    parcel2.writeInt(this.mSystemCall.isEmergencyOnly() ? 1 : 0);
                    break;
                case 420:
                    parcel2.writeInt(this.mSystemCall.isMobileDataEnabled() ? 1 : 0);
                    break;
                case 421:
                    parcel2.writeInt(this.mSystemCall.getVoiceServiceState());
                    break;
                case 422:
                    parcel2.writeInt(this.mSystemCall.getVoiceRoamingType());
                    break;
                case 423:
                    parcel2.writeInt(this.mSystemCall.getDataRoamingType());
                    break;
                case 424:
                    int i11 = parcel.readInt();
                    if (i11 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface5 = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        if (wifiInterface5 != null) {
                            mtu = wifiInterface5.getMtu();
                        }
                    } else {
                        mtu = this.mSystemCall.getMtu(i11);
                    }
                    parcel2.writeInt(mtu);
                    break;
                case 425:
                    parcel2.writeInt(this.mSystemCall.isEmergencyAttachSupported() ? 1 : 0);
                    break;
                case 426:
                    int i12 = parcel.readInt();
                    if (i12 == EApnType.WIFI.getType()) {
                        WifiInterface wifiInterface6 = SystemInterface.this.mDefaultSystemCall != null ? SystemInterface.this.mDefaultSystemCall.getWifiInterface() : null;
                        if (wifiInterface6 != null) {
                            iBindSocket = wifiInterface6.bindSocket(fileDescriptor);
                        }
                    } else {
                        iBindSocket = this.mSystemCall.bindSocket(i12, fileDescriptor);
                    }
                    parcel2.writeInt(iBindSocket);
                    break;
                case 427:
                    parcel2.writeInt(this.mSystemCall.isIpv6Preferred(parcel.readInt()) ? 1 : 0);
                    break;
                case 428:
                    parcel2.writeInt(this.mSystemCall.getNetworkRegistrationRejectCause());
                    break;
                case 429:
                    parcel2.writeInt(this.mSystemCall.getCellularDataServiceState());
                    break;
                case 430:
                    parcel2.writeString(this.mSystemCall.getAccessNetworkPlmn());
                    break;
                case 431:
                    parcel2.writeInt(this.mSystemCall.isDataNetworkRoaming() ? 1 : 0);
                    break;
            }
        }

        private void handleSystemCallForSim(int i, Parcel parcel, Parcel parcel2) {
            switch (i) {
                case 151:
                    parcel2.writeString(this.mSystemCall.getIsimState());
                    break;
                case 152:
                    List isimRecord = this.mSystemCall.getIsimRecord(parcel.readInt());
                    parcel2.writeInt(isimRecord.size());
                    Iterator it = isimRecord.iterator();
                    while (it.hasNext()) {
                        parcel2.writeString((String) it.next());
                    }
                    break;
                case 153:
                    parcel2.writeInt(this.mSystemCall.requestIsimAuthentication(parcel.readString(), parcel.readLong()));
                    break;
                case 154:
                    parcel2.writeInt(this.mSystemCall.requestUsimAuthentication(parcel.readString(), parcel.readLong()));
                    break;
            }
        }

        private void handleSystemCallForTelephony(int i, Parcel parcel, Parcel parcel2) {
            if (i == 101) {
                parcel2.writeString(this.mSystemCall.getImei());
                return;
            }
            if (i == 103) {
                parcel2.writeString(this.mSystemCall.getDeviceSoftwareVersion());
                return;
            }
            if (i == 205) {
                parcel2.writeInt(this.mSystemCall.getCsCallStateInOtherSlot());
                return;
            }
            if (i == 401) {
                parcel2.writeInt(this.mSystemCall.getNetworkType());
                return;
            }
            if (i == 418) {
                parcel2.writeInt(this.mSystemCall.getVoiceNetworkType());
                return;
            }
            if (i == 201) {
                parcel2.writeInt(this.mSystemCall.getCsCallState());
                return;
            }
            if (i != 202) {
                switch (i) {
                    case 105:
                        parcel2.writeString(this.mSystemCall.getPhoneNumber());
                        break;
                    case 106:
                        parcel2.writeString(this.mSystemCall.getSubscriberId());
                        break;
                    case 107:
                        parcel2.writeString(this.mSystemCall.getSimMcc());
                        break;
                    case 108:
                        parcel2.writeString(this.mSystemCall.getSimMnc());
                        break;
                    case 109:
                        parcel2.writeString(this.mSystemCall.getSimCountryIso());
                        break;
                    case 110:
                        parcel2.writeString(this.mSystemCall.getNetworkCountryIso());
                        break;
                    case 111:
                        parcel2.writeString(this.mSystemCall.getNetworkOperator());
                        break;
                }
                return;
            }
            parcel2.writeInt(this.mSystemCall.isEmergencyNumber(parcel.readString()) ? 1 : 0);
        }

        private void handleSystemCallForWifiCalling(int i, Parcel parcel) {
            String configString;
            if (i == 1101) {
                parcel.writeInt(this.mMmTelFeatureRegistry.isVoWiFiSettingEnabled() ? 1 : 0);
                return;
            }
            if (i == 1102) {
                parcel.writeInt(this.mMmTelFeatureRegistry.getVoWiFiModeSetting());
                return;
            }
            if (i == 1103) {
                parcel.writeInt(1);
                return;
            }
            if (i == 1104) {
                ImsConfigImplBase imsConfig = ImsServiceRegistry.getInstance(this.mSlotId).getImsConfig();
                if (imsConfig != null) {
                    configString = imsConfig.getConfigString(67);
                } else {
                    configString = "";
                }
                parcel.writeString(configString);
            }
        }

        private void handleSystemCallForLocation(int i, Parcel parcel, Parcel parcel2) {
            if (i == 1201) {
                this.mSystemCall.startListeningForLocation(parcel.readInt());
                parcel2.writeInt(1);
                return;
            }
            if (i == 1202) {
                this.mSystemCall.stopListeningForLocation();
                parcel2.writeInt(1);
                return;
            }
            if (i == 1203) {
                String[] lastKnownLocation = this.mSystemCall.getLastKnownLocation(parcel.readInt());
                parcel2.writeInt(lastKnownLocation.length);
                for (String str : lastKnownLocation) {
                    parcel2.writeString(str);
                }
                return;
            }
            if (i == 1204) {
                parcel2.writeInt(this.mSystemCall.requestLocationUpdate(parcel.readInt()));
            } else if (i == 1205) {
                this.mSystemCall.cancelLocationUpdate(parcel.readInt());
                parcel2.writeInt(1);
            }
        }

        private void handleSystemCallForRadio(int i, Parcel parcel, Parcel parcel2) {
            if (i == 1301) {
                this.mSystemCall.startImsTraffic(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt());
                parcel2.writeInt(1);
                return;
            }
            if (i == 1302) {
                this.mSystemCall.stopImsTraffic(parcel.readInt());
                parcel2.writeInt(1);
            } else if (i == 1303) {
                parcel2.writeInt(this.mSystemCall.triggerEpsFallback(parcel.readInt()) ? 1 : 0);
            }
        }

        private void handleSystemCallForIpSec(int i, Parcel parcel, FileDescriptor fileDescriptor, Parcel parcel2) {
            if (i == 1501) {
                parcel2.writeInt(this.mSystemCall.addIpSecSaParameter((IpSecSaParameter) IpSecSaParameter.CREATOR.createFromParcel(parcel)));
                return;
            }
            if (i == 1502) {
                this.mSystemCall.removeIpSecSaParameter(parcel.readInt());
                parcel2.writeInt(1);
                return;
            }
            if (i == 1503) {
                parcel2.writeInt(this.mSystemCall.applyIpSecSa(parcel.readInt(), parcel.readInt(), parcel.readInt(), fileDescriptor));
                return;
            }
            if (i == 1504) {
                this.mSystemCall.removeIpSecSa(parcel.readInt(), parcel.readInt(), parcel.readInt(), fileDescriptor);
                parcel2.writeInt(1);
            }
        }

        private void handleSystemCallForOthers(int i, Parcel parcel) {
            if (i != 706) {
                if (i == 412) {
                    parcel.writeInt(this.mSystemCall.isImsVoiceCallSupported() ? 1 : 0);
                }
            } else {
                CarrierConfig carrierConfig = this.mSystemCall.getCarrierConfig();
                if (carrierConfig != null) {
                    parcel.writeInt(1);
                    carrierConfig.writeToParcel(parcel);
                } else {
                    parcel.writeInt(0);
                }
            }
        }
    }
}
