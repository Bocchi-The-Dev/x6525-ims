package com.android.ims.internal;

import android.net.LinkProperties;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Messenger;
import android.os.Parcel;
import android.os.RemoteException;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.ImsSuppServiceNotification;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IImsServiceEx extends IInterface {
    public static final String DESCRIPTOR = "com.android.ims.internal.IImsServiceEx";

    void addImsEventListener(IImsEventListener iImsEventListener) throws RemoteException;

    void addImsPdnStateListener(int i, IImsPdnStateListener iImsPdnStateListener) throws RemoteException;

    int cancelCurrentRequest() throws RemoteException;

    ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) throws RemoteException;

    void deactivateImsDataCall(int i, int i2, Messenger messenger, int i3, int i4) throws RemoteException;

    int getAliveCallJitter() throws RemoteException;

    int getAliveCallLose() throws RemoteException;

    int getAliveCallRtt() throws RemoteException;

    int getCLIRStatus(int i) throws RemoteException;

    int getCallType() throws RemoteException;

    void getCallWaitingStatus(int i) throws RemoteException;

    String getCurLocalAddress() throws RemoteException;

    String getCurPcscfAddress() throws RemoteException;

    int getCurrentImsFeature() throws RemoteException;

    int getCurrentImsFeatureForPhone(int i) throws RemoteException;

    int getCurrentImsVideoState() throws RemoteException;

    void getImsCNIInfor() throws RemoteException;

    void getImsEmergencySupport(Messenger messenger, int i, int i2) throws RemoteException;

    String getImsPcscfAddress() throws RemoteException;

    String getImsRegAddress() throws RemoteException;

    String[] getPAU(int i) throws RemoteException;

    PhoneNumber getValidPhoneNumberFromAndroid(String str) throws RemoteException;

    int getVolteRegisterState() throws RemoteException;

    int getVolteRegisterStateForPhone(int i) throws RemoteException;

    boolean isSupportMobike() throws RemoteException;

    boolean isSupportVoWifiMms(int i) throws RemoteException;

    boolean isVoWifiAttached() throws RemoteException;

    boolean isWifiIPAvailable() throws RemoteException;

    void notifyImsEvent(int i, int i2, ImsSuppServiceNotification imsSuppServiceNotification) throws RemoteException;

    void notifyMmsTranportStateChange(int i, boolean z) throws RemoteException;

    void notifyNetworkUnavailable() throws RemoteException;

    void notifySrvccCallInfos(List<ImsSrvccCallInfo> list) throws RemoteException;

    void notifyVideoCapabilityChange() throws RemoteException;

    void notifyVoWiFiAttachState(int i, int i2) throws RemoteException;

    void notifyVoWiFiAvailable(int i) throws RemoteException;

    void notifyVoWiFiUnavailable(int i) throws RemoteException;

    void notifyWifiIPStateChange(boolean z, boolean z2) throws RemoteException;

    GbaAuthResult onAuthenticationRequest(int i, int i2, int i3, String str, byte[] bArr, boolean z) throws RemoteException;

    void registerForDataCallListChanged(IImsDataCallListChangedCallback iImsDataCallListChangedCallback) throws RemoteException;

    void registerForImsEmergencySupport(IImsEmergencySupportListener iImsEmergencySupportListener) throws RemoteException;

    void registerIwlanAttachActionListener(IIwlanAttachActionListener iIwlanAttachActionListener) throws RemoteException;

    void registerIwlanMmsActionListener(IIwlanMmsActionListener iIwlanMmsActionListener) throws RemoteException;

    void registerWifiIPStateListener(IWifiIPStateListener iWifiIPStateListener) throws RemoteException;

    void registerforImsRegisterStateChanged(IImsRegisterListener iImsRegisterListener) throws RemoteException;

    void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback iVoWiFiAttachCallback) throws RemoteException;

    void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback iVoWiFiAvailabilityCallback) throws RemoteException;

    int releaseVoWifiResource() throws RemoteException;

    void removeImsEventListener(IImsEventListener iImsEventListener) throws RemoteException;

    void removeImsPdnStateListener(int i, IImsPdnStateListener iImsPdnStateListener) throws RemoteException;

    void responseReceived(ContactId contactId) throws RemoteException;

    void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) throws RemoteException;

    void setImsServiceListener(IImsServiceListenerEx iImsServiceListenerEx) throws RemoteException;

    void setMonitorPeriodForNoData(int i) throws RemoteException;

    int setVoWifiUnavailable(int i, boolean z) throws RemoteException;

    void setVowifiRegister(int i) throws RemoteException;

    void setupImsDataCall(int i, DataProfile dataProfile, boolean z, boolean z2, int i2, LinkProperties linkProperties, int i3, NetworkSliceInfo networkSliceInfo, TrafficDescriptor trafficDescriptor, boolean z3, Messenger messenger, int i4, int i5) throws RemoteException;

    void showVowifiNotification() throws RemoteException;

    int startHandover(int i) throws RemoteException;

    void startMobike() throws RemoteException;

    int switchImsFeature(int i) throws RemoteException;

    void terminateCalls(int i) throws RemoteException;

    void unregisterForDataCallListChanged(IImsDataCallListChangedCallback iImsDataCallListChangedCallback) throws RemoteException;

    void unregisterForImsEmergencySupport(IImsEmergencySupportListener iImsEmergencySupportListener) throws RemoteException;

    void unregisterIwlanAttachActionListener(IIwlanAttachActionListener iIwlanAttachActionListener) throws RemoteException;

    void unregisterIwlanMmsActionListener(IIwlanMmsActionListener iIwlanMmsActionListener) throws RemoteException;

    void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback iVoWiFiAttachCallback) throws RemoteException;

    void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback iVoWiFiAvailabilityCallback) throws RemoteException;

    void unregisterWifiIPStateListener(IWifiIPStateListener iWifiIPStateListener) throws RemoteException;

    void unregisterforImsRegisterStateChanged(IImsRegisterListener iImsRegisterListener) throws RemoteException;

    int updateCLIRStatus(int i) throws RemoteException;

    public static class Default implements IImsServiceEx {
        @Override // com.android.ims.internal.IImsServiceEx
        public int switchImsFeature(int type) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int startHandover(int targetType) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyNetworkUnavailable() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCurrentImsFeature() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCurrentImsFeatureForPhone(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isVoWifiAttached() throws RemoteException {
            return false;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setImsServiceListener(IImsServiceListenerEx listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String getImsRegAddress() throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int releaseVoWifiResource() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int setVoWifiUnavailable(int wifiState, boolean isOnlySendAT) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int cancelCurrentRequest() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforImsRegisterStateChanged(IImsRegisterListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterforImsRegisterStateChanged(IImsRegisterListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void terminateCalls(int wifiState) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String getCurPcscfAddress() throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setMonitorPeriodForNoData(int millis) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void showVowifiNotification() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String getCurLocalAddress() throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCurrentImsVideoState() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getAliveCallLose() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getAliveCallJitter() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getAliveCallRtt() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getVolteRegisterState() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getVolteRegisterStateForPhone(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCallType() throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifySrvccCallInfos(List<ImsSrvccCallInfo> list) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String getImsPcscfAddress() throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public String[] getPAU(int PhoneID) throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setVowifiRegister(int action) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void addImsPdnStateListener(int slotId, IImsPdnStateListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void removeImsPdnStateListener(int slotId, IImsPdnStateListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int getCLIRStatus(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public int updateCLIRStatus(int action) throws RemoteException {
            return 0;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVideoCapabilityChange() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void startMobike() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isSupportMobike() throws RemoteException {
            return false;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void getCallWaitingStatus(int phoneId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void getImsCNIInfor() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void addImsEventListener(IImsEventListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void removeImsEventListener(IImsEventListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyImsEvent(int eventType, int eventCode, ImsSuppServiceNotification ssNotification) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiAvailable(int slotId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiUnavailable(int slotId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyVoWiFiAttachState(int slotId, int pdnState) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public GbaAuthResult onAuthenticationRequest(int subscriptionId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerIwlanAttachActionListener(IIwlanAttachActionListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterIwlanAttachActionListener(IIwlanAttachActionListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerIwlanMmsActionListener(IIwlanMmsActionListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterIwlanMmsActionListener(IIwlanMmsActionListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyMmsTranportStateChange(int slotId, boolean isRetrySend) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isSupportVoWifiMms(int slotId) throws RemoteException {
            return false;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerForDataCallListChanged(IImsDataCallListChangedCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterForDataCallListChanged(IImsDataCallListChangedCallback callBack) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public PhoneNumber getValidPhoneNumberFromAndroid(String contact) throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void responseReceived(ContactId contact) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) throws RemoteException {
            return null;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerWifiIPStateListener(IWifiIPStateListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterWifiIPStateListener(IWifiIPStateListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void notifyWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public boolean isWifiIPAvailable() throws RemoteException {
            return false;
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void getImsEmergencySupport(Messenger messenger, int messageWhat, int slotId) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void registerForImsEmergencySupport(IImsEmergencySupportListener listener) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceEx
        public void unregisterForImsEmergencySupport(IImsEmergencySupportListener listener) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsServiceEx {
        static final int TRANSACTION_addImsEventListener = 39;
        static final int TRANSACTION_addImsPdnStateListener = 30;
        static final int TRANSACTION_cancelCurrentRequest = 11;
        static final int TRANSACTION_createContactIdFromValidatedData = 63;
        static final int TRANSACTION_deactivateImsDataCall = 57;
        static final int TRANSACTION_getAliveCallJitter = 21;
        static final int TRANSACTION_getAliveCallLose = 20;
        static final int TRANSACTION_getAliveCallRtt = 22;
        static final int TRANSACTION_getCLIRStatus = 32;
        static final int TRANSACTION_getCallType = 25;
        static final int TRANSACTION_getCallWaitingStatus = 37;
        static final int TRANSACTION_getCurLocalAddress = 18;
        static final int TRANSACTION_getCurPcscfAddress = 15;
        static final int TRANSACTION_getCurrentImsFeature = 4;
        static final int TRANSACTION_getCurrentImsFeatureForPhone = 5;
        static final int TRANSACTION_getCurrentImsVideoState = 19;
        static final int TRANSACTION_getImsCNIInfor = 38;
        static final int TRANSACTION_getImsEmergencySupport = 68;
        static final int TRANSACTION_getImsPcscfAddress = 27;
        static final int TRANSACTION_getImsRegAddress = 8;
        static final int TRANSACTION_getPAU = 28;
        static final int TRANSACTION_getValidPhoneNumberFromAndroid = 61;
        static final int TRANSACTION_getVolteRegisterState = 23;
        static final int TRANSACTION_getVolteRegisterStateForPhone = 24;
        static final int TRANSACTION_isSupportMobike = 36;
        static final int TRANSACTION_isSupportVoWifiMms = 55;
        static final int TRANSACTION_isVoWifiAttached = 6;
        static final int TRANSACTION_isWifiIPAvailable = 67;
        static final int TRANSACTION_notifyImsEvent = 41;
        static final int TRANSACTION_notifyMmsTranportStateChange = 54;
        static final int TRANSACTION_notifyNetworkUnavailable = 3;
        static final int TRANSACTION_notifySrvccCallInfos = 26;
        static final int TRANSACTION_notifyVideoCapabilityChange = 34;
        static final int TRANSACTION_notifyVoWiFiAttachState = 48;
        static final int TRANSACTION_notifyVoWiFiAvailable = 44;
        static final int TRANSACTION_notifyVoWiFiUnavailable = 45;
        static final int TRANSACTION_notifyWifiIPStateChange = 66;
        static final int TRANSACTION_onAuthenticationRequest = 49;
        static final int TRANSACTION_registerForDataCallListChanged = 58;
        static final int TRANSACTION_registerForImsEmergencySupport = 69;
        static final int TRANSACTION_registerIwlanAttachActionListener = 50;
        static final int TRANSACTION_registerIwlanMmsActionListener = 52;
        static final int TRANSACTION_registerWifiIPStateListener = 64;
        static final int TRANSACTION_registerforImsRegisterStateChanged = 12;
        static final int TRANSACTION_registerforVoWiFiAttachStateChanged = 46;
        static final int TRANSACTION_registerforVoWiFiAvailabilityChanged = 42;
        static final int TRANSACTION_releaseVoWifiResource = 9;
        static final int TRANSACTION_removeImsEventListener = 40;
        static final int TRANSACTION_removeImsPdnStateListener = 31;
        static final int TRANSACTION_responseReceived = 62;
        static final int TRANSACTION_setCallInfor = 60;
        static final int TRANSACTION_setImsServiceListener = 7;
        static final int TRANSACTION_setMonitorPeriodForNoData = 16;
        static final int TRANSACTION_setVoWifiUnavailable = 10;
        static final int TRANSACTION_setVowifiRegister = 29;
        static final int TRANSACTION_setupImsDataCall = 56;
        static final int TRANSACTION_showVowifiNotification = 17;
        static final int TRANSACTION_startHandover = 2;
        static final int TRANSACTION_startMobike = 35;
        static final int TRANSACTION_switchImsFeature = 1;
        static final int TRANSACTION_terminateCalls = 14;
        static final int TRANSACTION_unregisterForDataCallListChanged = 59;
        static final int TRANSACTION_unregisterForImsEmergencySupport = 70;
        static final int TRANSACTION_unregisterIwlanAttachActionListener = 51;
        static final int TRANSACTION_unregisterIwlanMmsActionListener = 53;
        static final int TRANSACTION_unregisterVoWiFiAttachStateChanged = 47;
        static final int TRANSACTION_unregisterVoWiFiAvailabilityChanged = 43;
        static final int TRANSACTION_unregisterWifiIPStateListener = 65;
        static final int TRANSACTION_unregisterforImsRegisterStateChanged = 13;
        static final int TRANSACTION_updateCLIRStatus = 33;

        public Stub() {
            attachInterface(this, IImsServiceEx.DESCRIPTOR);
        }

        public static IImsServiceEx asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsServiceEx.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsServiceEx)) {
                return (IImsServiceEx) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IImsServiceEx.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IImsServiceEx.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            int _arg0 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result = switchImsFeature(_arg0);
                            reply.writeNoException();
                            reply.writeInt(_result);
                            return true;
                        case 2:
                            int _arg1 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result2 = startHandover(_arg1);
                            reply.writeNoException();
                            reply.writeInt(_result2);
                            return true;
                        case 3:
                            notifyNetworkUnavailable();
                            reply.writeNoException();
                            return true;
                        case 4:
                            int _result3 = getCurrentImsFeature();
                            reply.writeNoException();
                            reply.writeInt(_result3);
                            return true;
                        case 5:
                            int _arg2 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result4 = getCurrentImsFeatureForPhone(_arg2);
                            reply.writeNoException();
                            reply.writeInt(_result4);
                            return true;
                        case 6:
                            boolean _result5 = isVoWifiAttached();
                            reply.writeNoException();
                            reply.writeBoolean(_result5);
                            return true;
                        case 7:
                            IImsServiceListenerEx _arg3 = IImsServiceListenerEx.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            setImsServiceListener(_arg3);
                            reply.writeNoException();
                            return true;
                        case 8:
                            String _result6 = getImsRegAddress();
                            reply.writeNoException();
                            reply.writeString(_result6);
                            return true;
                        case 9:
                            int _result7 = releaseVoWifiResource();
                            reply.writeNoException();
                            reply.writeInt(_result7);
                            return true;
                        case 10:
                            int _arg4 = data.readInt();
                            boolean _arg5 = data.readBoolean();
                            data.enforceNoDataAvail();
                            int _result8 = setVoWifiUnavailable(_arg4, _arg5);
                            reply.writeNoException();
                            reply.writeInt(_result8);
                            return true;
                        case 11:
                            int _result9 = cancelCurrentRequest();
                            reply.writeNoException();
                            reply.writeInt(_result9);
                            return true;
                        case 12:
                            IImsRegisterListener _arg6 = IImsRegisterListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerforImsRegisterStateChanged(_arg6);
                            reply.writeNoException();
                            return true;
                        case 13:
                            IImsRegisterListener _arg7 = IImsRegisterListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterforImsRegisterStateChanged(_arg7);
                            reply.writeNoException();
                            return true;
                        case 14:
                            int _arg8 = data.readInt();
                            data.enforceNoDataAvail();
                            terminateCalls(_arg8);
                            reply.writeNoException();
                            return true;
                        case 15:
                            String _result10 = getCurPcscfAddress();
                            reply.writeNoException();
                            reply.writeString(_result10);
                            return true;
                        case 16:
                            int _arg9 = data.readInt();
                            data.enforceNoDataAvail();
                            setMonitorPeriodForNoData(_arg9);
                            reply.writeNoException();
                            return true;
                        case 17:
                            showVowifiNotification();
                            reply.writeNoException();
                            return true;
                        case 18:
                            String _result11 = getCurLocalAddress();
                            reply.writeNoException();
                            reply.writeString(_result11);
                            return true;
                        case 19:
                            int _result12 = getCurrentImsVideoState();
                            reply.writeNoException();
                            reply.writeInt(_result12);
                            return true;
                        case 20:
                            int _result13 = getAliveCallLose();
                            reply.writeNoException();
                            reply.writeInt(_result13);
                            return true;
                        case 21:
                            int _result14 = getAliveCallJitter();
                            reply.writeNoException();
                            reply.writeInt(_result14);
                            return true;
                        case 22:
                            int _result15 = getAliveCallRtt();
                            reply.writeNoException();
                            reply.writeInt(_result15);
                            return true;
                        case 23:
                            int _result16 = getVolteRegisterState();
                            reply.writeNoException();
                            reply.writeInt(_result16);
                            return true;
                        case 24:
                            int _arg10 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result17 = getVolteRegisterStateForPhone(_arg10);
                            reply.writeNoException();
                            reply.writeInt(_result17);
                            return true;
                        case 25:
                            int _result18 = getCallType();
                            reply.writeNoException();
                            reply.writeInt(_result18);
                            return true;
                        case 26:
                            List<ImsSrvccCallInfo> _arg11 = data.createTypedArrayList(ImsSrvccCallInfo.CREATOR);
                            data.enforceNoDataAvail();
                            notifySrvccCallInfos(_arg11);
                            reply.writeNoException();
                            return true;
                        case 27:
                            String _result19 = getImsPcscfAddress();
                            reply.writeNoException();
                            reply.writeString(_result19);
                            return true;
                        case 28:
                            int _arg12 = data.readInt();
                            data.enforceNoDataAvail();
                            String[] _result20 = getPAU(_arg12);
                            reply.writeNoException();
                            reply.writeStringArray(_result20);
                            return true;
                        case 29:
                            int _arg13 = data.readInt();
                            data.enforceNoDataAvail();
                            setVowifiRegister(_arg13);
                            reply.writeNoException();
                            return true;
                        case 30:
                            int _arg14 = data.readInt();
                            IImsPdnStateListener _arg15 = IImsPdnStateListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            addImsPdnStateListener(_arg14, _arg15);
                            reply.writeNoException();
                            return true;
                        case 31:
                            int _arg16 = data.readInt();
                            IImsPdnStateListener _arg17 = IImsPdnStateListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            removeImsPdnStateListener(_arg16, _arg17);
                            reply.writeNoException();
                            return true;
                        case 32:
                            int _arg18 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result21 = getCLIRStatus(_arg18);
                            reply.writeNoException();
                            reply.writeInt(_result21);
                            return true;
                        case 33:
                            int _arg19 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result22 = updateCLIRStatus(_arg19);
                            reply.writeNoException();
                            reply.writeInt(_result22);
                            return true;
                        case 34:
                            notifyVideoCapabilityChange();
                            reply.writeNoException();
                            return true;
                        case 35:
                            startMobike();
                            reply.writeNoException();
                            return true;
                        case 36:
                            boolean _result23 = isSupportMobike();
                            reply.writeNoException();
                            reply.writeBoolean(_result23);
                            return true;
                        case 37:
                            int _arg20 = data.readInt();
                            data.enforceNoDataAvail();
                            getCallWaitingStatus(_arg20);
                            reply.writeNoException();
                            return true;
                        case 38:
                            getImsCNIInfor();
                            reply.writeNoException();
                            return true;
                        case 39:
                            IImsEventListener _arg21 = IImsEventListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            addImsEventListener(_arg21);
                            reply.writeNoException();
                            return true;
                        case 40:
                            IImsEventListener _arg22 = IImsEventListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            removeImsEventListener(_arg22);
                            reply.writeNoException();
                            return true;
                        case 41:
                            int _arg23 = data.readInt();
                            int _arg24 = data.readInt();
                            ImsSuppServiceNotification _arg25 = (ImsSuppServiceNotification) data.readTypedObject(ImsSuppServiceNotification.CREATOR);
                            data.enforceNoDataAvail();
                            notifyImsEvent(_arg23, _arg24, _arg25);
                            reply.writeNoException();
                            return true;
                        case 42:
                            IVoWiFiAvailabilityCallback _arg26 = IVoWiFiAvailabilityCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerforVoWiFiAvailabilityChanged(_arg26);
                            reply.writeNoException();
                            return true;
                        case 43:
                            IVoWiFiAvailabilityCallback _arg27 = IVoWiFiAvailabilityCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterVoWiFiAvailabilityChanged(_arg27);
                            reply.writeNoException();
                            return true;
                        case 44:
                            int _arg28 = data.readInt();
                            data.enforceNoDataAvail();
                            notifyVoWiFiAvailable(_arg28);
                            reply.writeNoException();
                            return true;
                        case 45:
                            int _arg29 = data.readInt();
                            data.enforceNoDataAvail();
                            notifyVoWiFiUnavailable(_arg29);
                            reply.writeNoException();
                            return true;
                        case 46:
                            IVoWiFiAttachCallback _arg30 = IVoWiFiAttachCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerforVoWiFiAttachStateChanged(_arg30);
                            reply.writeNoException();
                            return true;
                        case 47:
                            IVoWiFiAttachCallback _arg31 = IVoWiFiAttachCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterVoWiFiAttachStateChanged(_arg31);
                            reply.writeNoException();
                            return true;
                        case 48:
                            int _arg32 = data.readInt();
                            int _arg33 = data.readInt();
                            data.enforceNoDataAvail();
                            notifyVoWiFiAttachState(_arg32, _arg33);
                            reply.writeNoException();
                            return true;
                        case 49:
                            int _arg34 = data.readInt();
                            int _arg35 = data.readInt();
                            int _arg36 = data.readInt();
                            String _arg37 = data.readString();
                            byte[] _arg38 = data.createByteArray();
                            boolean _arg39 = data.readBoolean();
                            data.enforceNoDataAvail();
                            GbaAuthResult _result24 = onAuthenticationRequest(_arg34, _arg35, _arg36, _arg37, _arg38, _arg39);
                            reply.writeNoException();
                            reply.writeTypedObject(_result24, 1);
                            return true;
                        case 50:
                            IIwlanAttachActionListener _arg40 = IIwlanAttachActionListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerIwlanAttachActionListener(_arg40);
                            reply.writeNoException();
                            return true;
                        case 51:
                            IIwlanAttachActionListener _arg41 = IIwlanAttachActionListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterIwlanAttachActionListener(_arg41);
                            reply.writeNoException();
                            return true;
                        case 52:
                            IIwlanMmsActionListener _arg42 = IIwlanMmsActionListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerIwlanMmsActionListener(_arg42);
                            reply.writeNoException();
                            return true;
                        case 53:
                            IIwlanMmsActionListener _arg43 = IIwlanMmsActionListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterIwlanMmsActionListener(_arg43);
                            reply.writeNoException();
                            return true;
                        case 54:
                            int _arg44 = data.readInt();
                            boolean _arg45 = data.readBoolean();
                            data.enforceNoDataAvail();
                            notifyMmsTranportStateChange(_arg44, _arg45);
                            reply.writeNoException();
                            return true;
                        case 55:
                            int _arg46 = data.readInt();
                            data.enforceNoDataAvail();
                            boolean _result25 = isSupportVoWifiMms(_arg46);
                            reply.writeNoException();
                            reply.writeBoolean(_result25);
                            return true;
                        case 56:
                            int _arg47 = data.readInt();
                            DataProfile _arg48 = (DataProfile) data.readTypedObject(DataProfile.CREATOR);
                            boolean _arg49 = data.readBoolean();
                            boolean _arg50 = data.readBoolean();
                            int _arg51 = data.readInt();
                            LinkProperties _arg52 = (LinkProperties) data.readTypedObject(LinkProperties.CREATOR);
                            int _arg53 = data.readInt();
                            NetworkSliceInfo _arg54 = (NetworkSliceInfo) data.readTypedObject(NetworkSliceInfo.CREATOR);
                            TrafficDescriptor _arg55 = (TrafficDescriptor) data.readTypedObject(TrafficDescriptor.CREATOR);
                            boolean _arg56 = data.readBoolean();
                            Messenger _arg110 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg111 = data.readInt();
                            int _arg112 = data.readInt();
                            data.enforceNoDataAvail();
                            setupImsDataCall(_arg47, _arg48, _arg49, _arg50, _arg51, _arg52, _arg53, _arg54, _arg55, _arg56, _arg110, _arg111, _arg112);
                            reply.writeNoException();
                            return true;
                        case 57:
                            int _arg57 = data.readInt();
                            int _arg58 = data.readInt();
                            Messenger _arg59 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg60 = data.readInt();
                            int _arg61 = data.readInt();
                            data.enforceNoDataAvail();
                            deactivateImsDataCall(_arg57, _arg58, _arg59, _arg60, _arg61);
                            reply.writeNoException();
                            return true;
                        case 58:
                            IImsDataCallListChangedCallback _arg62 = IImsDataCallListChangedCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerForDataCallListChanged(_arg62);
                            reply.writeNoException();
                            return true;
                        case 59:
                            IImsDataCallListChangedCallback _arg63 = IImsDataCallListChangedCallback.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterForDataCallListChanged(_arg63);
                            reply.writeNoException();
                            return true;
                        case 60:
                            ImsCallIdsInfor _arg64 = (ImsCallIdsInfor) data.readTypedObject(ImsCallIdsInfor.CREATOR);
                            data.enforceNoDataAvail();
                            setCallInfor(_arg64);
                            reply.writeNoException();
                            return true;
                        case 61:
                            String _arg65 = data.readString();
                            data.enforceNoDataAvail();
                            PhoneNumber _result26 = getValidPhoneNumberFromAndroid(_arg65);
                            reply.writeNoException();
                            reply.writeTypedObject(_result26, 1);
                            return true;
                        case 62:
                            ContactId _arg66 = (ContactId) data.readTypedObject(ContactId.CREATOR);
                            data.enforceNoDataAvail();
                            responseReceived(_arg66);
                            reply.writeNoException();
                            return true;
                        case 63:
                            PhoneNumber _arg67 = (PhoneNumber) data.readTypedObject(PhoneNumber.CREATOR);
                            data.enforceNoDataAvail();
                            ContactId _result27 = createContactIdFromValidatedData(_arg67);
                            reply.writeNoException();
                            reply.writeTypedObject(_result27, 1);
                            return true;
                        case 64:
                            IWifiIPStateListener _arg68 = IWifiIPStateListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerWifiIPStateListener(_arg68);
                            reply.writeNoException();
                            return true;
                        case 65:
                            IWifiIPStateListener _arg69 = IWifiIPStateListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterWifiIPStateListener(_arg69);
                            reply.writeNoException();
                            return true;
                        case 66:
                            boolean _arg70 = data.readBoolean();
                            boolean _arg71 = data.readBoolean();
                            data.enforceNoDataAvail();
                            notifyWifiIPStateChange(_arg70, _arg71);
                            reply.writeNoException();
                            return true;
                        case 67:
                            boolean _result28 = isWifiIPAvailable();
                            reply.writeNoException();
                            reply.writeBoolean(_result28);
                            return true;
                        case 68:
                            Messenger _arg72 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg73 = data.readInt();
                            int _arg74 = data.readInt();
                            data.enforceNoDataAvail();
                            getImsEmergencySupport(_arg72, _arg73, _arg74);
                            reply.writeNoException();
                            return true;
                        case 69:
                            IImsEmergencySupportListener _arg75 = IImsEmergencySupportListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            registerForImsEmergencySupport(_arg75);
                            reply.writeNoException();
                            return true;
                        case 70:
                            IImsEmergencySupportListener _arg76 = IImsEmergencySupportListener.Stub.asInterface(data.readStrongBinder());
                            data.enforceNoDataAvail();
                            unregisterForImsEmergencySupport(_arg76);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IImsServiceEx {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsServiceEx.DESCRIPTOR;
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int switchImsFeature(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int startHandover(int targetType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(targetType);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyNetworkUnavailable() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getCurrentImsFeature() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getCurrentImsFeatureForPhone(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public boolean isVoWifiAttached() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void setImsServiceListener(IImsServiceListenerEx listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public String getImsRegAddress() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int releaseVoWifiResource() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int setVoWifiUnavailable(int wifiState, boolean isOnlySendAT) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(wifiState);
                    _data.writeBoolean(isOnlySendAT);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int cancelCurrentRequest() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerforImsRegisterStateChanged(IImsRegisterListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterforImsRegisterStateChanged(IImsRegisterListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void terminateCalls(int wifiState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(wifiState);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public String getCurPcscfAddress() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void setMonitorPeriodForNoData(int millis) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(millis);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void showVowifiNotification() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public String getCurLocalAddress() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getCurrentImsVideoState() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getAliveCallLose() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getAliveCallJitter() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getAliveCallRtt() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getVolteRegisterState() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getVolteRegisterStateForPhone(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getCallType() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifySrvccCallInfos(List<ImsSrvccCallInfo> list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeTypedList(list, 0);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public String getImsPcscfAddress() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(27, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public String[] getPAU(int PhoneID) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(PhoneID);
                    this.mRemote.transact(28, _data, _reply, 0);
                    _reply.readException();
                    String[] _result = _reply.createStringArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void setVowifiRegister(int action) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(action);
                    this.mRemote.transact(29, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void addImsPdnStateListener(int slotId, IImsPdnStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(30, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void removeImsPdnStateListener(int slotId, IImsPdnStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(31, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int getCLIRStatus(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(32, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public int updateCLIRStatus(int action) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(action);
                    this.mRemote.transact(33, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyVideoCapabilityChange() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(34, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void startMobike() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(35, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public boolean isSupportMobike() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(36, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void getCallWaitingStatus(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(37, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void getImsCNIInfor() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(38, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void addImsEventListener(IImsEventListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(39, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void removeImsEventListener(IImsEventListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(40, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyImsEvent(int eventType, int eventCode, ImsSuppServiceNotification ssNotification) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(eventType);
                    _data.writeInt(eventCode);
                    _data.writeTypedObject(ssNotification, 0);
                    this.mRemote.transact(41, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(42, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(43, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyVoWiFiAvailable(int slotId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    this.mRemote.transact(44, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyVoWiFiUnavailable(int slotId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    this.mRemote.transact(45, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(46, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterVoWiFiAttachStateChanged(IVoWiFiAttachCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(47, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyVoWiFiAttachState(int slotId, int pdnState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeInt(pdnState);
                    this.mRemote.transact(48, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public GbaAuthResult onAuthenticationRequest(int subscriptionId, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(subscriptionId);
                    _data.writeInt(token);
                    _data.writeInt(appType);
                    _data.writeString(nafUrl);
                    _data.writeByteArray(securityProtocol);
                    _data.writeBoolean(forceBootStrapping);
                    this.mRemote.transact(49, _data, _reply, 0);
                    _reply.readException();
                    GbaAuthResult _result = (GbaAuthResult) _reply.readTypedObject(GbaAuthResult.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerIwlanAttachActionListener(IIwlanAttachActionListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(50, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterIwlanAttachActionListener(IIwlanAttachActionListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(51, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerIwlanMmsActionListener(IIwlanMmsActionListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(52, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterIwlanMmsActionListener(IIwlanMmsActionListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(53, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyMmsTranportStateChange(int slotId, boolean isRetrySend) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeBoolean(isRetrySend);
                    this.mRemote.transact(54, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public boolean isSupportVoWifiMms(int slotId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(slotId);
                    this.mRemote.transact(55, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void setupImsDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, Messenger messenger, int messageWhat, int phoneId) throws Throwable {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(accessNetworkType);
                    _data.writeTypedObject(dataProfile, 0);
                    try {
                        _data.writeBoolean(isRoaming);
                        try {
                            _data.writeBoolean(allowRoaming);
                            try {
                                _data.writeInt(reason);
                                try {
                                    _data.writeTypedObject(linkProperties, 0);
                                    try {
                                        _data.writeInt(pduSessionId);
                                        try {
                                            _data.writeTypedObject(sliceInfo, 0);
                                            try {
                                                _data.writeTypedObject(trafficDescriptor, 0);
                                                try {
                                                    _data.writeBoolean(matchAllRuleAllowed);
                                                    try {
                                                        _data.writeTypedObject(messenger, 0);
                                                        try {
                                                            _data.writeInt(messageWhat);
                                                            try {
                                                                _data.writeInt(phoneId);
                                                                this.mRemote.transact(56, _data, _reply, 0);
                                                                _reply.readException();
                                                                _reply.recycle();
                                                                _data.recycle();
                                                            } catch (Throwable th) {
                                                                th = th;
                                                                _reply.recycle();
                                                                _data.recycle();
                                                                throw th;
                                                            }
                                                        } catch (Throwable th2) {
                                                            th = th2;
                                                            _reply.recycle();
                                                            _data.recycle();
                                                            throw th;
                                                        }
                                                    } catch (Throwable th3) {
                                                        th = th3;
                                                        _reply.recycle();
                                                        _data.recycle();
                                                        throw th;
                                                    }
                                                } catch (Throwable th4) {
                                                    th = th4;
                                                    _reply.recycle();
                                                    _data.recycle();
                                                    throw th;
                                                }
                                            } catch (Throwable th5) {
                                                th = th5;
                                                _reply.recycle();
                                                _data.recycle();
                                                throw th;
                                            }
                                        } catch (Throwable th6) {
                                            th = th6;
                                            _reply.recycle();
                                            _data.recycle();
                                            throw th;
                                        }
                                    } catch (Throwable th7) {
                                        th = th7;
                                        _reply.recycle();
                                        _data.recycle();
                                        throw th;
                                    }
                                } catch (Throwable th8) {
                                    th = th8;
                                    _reply.recycle();
                                    _data.recycle();
                                    throw th;
                                }
                            } catch (Throwable th9) {
                                th = th9;
                                _reply.recycle();
                                _data.recycle();
                                throw th;
                            }
                        } catch (Throwable th10) {
                            th = th10;
                            _reply.recycle();
                            _data.recycle();
                            throw th;
                        }
                    } catch (Throwable th11) {
                        th = th11;
                        _reply.recycle();
                        _data.recycle();
                        throw th;
                    }
                } catch (Throwable th12) {
                    th = th12;
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void deactivateImsDataCall(int cid, int reason, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeInt(cid);
                    _data.writeInt(reason);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(57, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerForDataCallListChanged(IImsDataCallListChangedCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(58, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterForDataCallListChanged(IImsDataCallListChangedCallback callBack) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    this.mRemote.transact(59, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void setCallInfor(ImsCallIdsInfor imsCallIdsInfor) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeTypedObject(imsCallIdsInfor, 0);
                    this.mRemote.transact(60, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public PhoneNumber getValidPhoneNumberFromAndroid(String contact) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeString(contact);
                    this.mRemote.transact(61, _data, _reply, 0);
                    _reply.readException();
                    PhoneNumber _result = (PhoneNumber) _reply.readTypedObject(PhoneNumber.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void responseReceived(ContactId contact) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeTypedObject(contact, 0);
                    this.mRemote.transact(62, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeTypedObject(phoneNumber, 0);
                    this.mRemote.transact(63, _data, _reply, 0);
                    _reply.readException();
                    ContactId _result = (ContactId) _reply.readTypedObject(ContactId.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerWifiIPStateListener(IWifiIPStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(64, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterWifiIPStateListener(IWifiIPStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(65, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void notifyWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeBoolean(isWifiConnected);
                    _data.writeBoolean(isWifiIPAvailable);
                    this.mRemote.transact(66, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public boolean isWifiIPAvailable() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    this.mRemote.transact(67, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void getImsEmergencySupport(Messenger messenger, int messageWhat, int slotId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(slotId);
                    this.mRemote.transact(68, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void registerForImsEmergencySupport(IImsEmergencySupportListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(69, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceEx
            public void unregisterForImsEmergencySupport(IImsEmergencySupportListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceEx.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(70, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
