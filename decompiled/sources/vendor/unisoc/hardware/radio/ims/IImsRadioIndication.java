package vendor.unisoc.hardware.radio.ims;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadioIndication extends IInterface {
    public static final String DESCRIPTOR = "vendor$unisoc$hardware$radio$ims$IImsRadioIndication".replace('$', '.');
    public static final String HASH = "70beebfb650e6191eb01f274476db7462ba8633c";
    public static final int VERSION = 2;

    void IMSHandoverStateChangedInd(int i, int i2, int i3) throws RemoteException;

    void ImsBearerEstablished(int i, int i2) throws RemoteException;

    void ImsCallStateChanged(int i) throws RemoteException;

    void ImsCallTextInfoInd(int i, int i2, int i3, int i4, String str) throws RemoteException;

    void ImsConfigurationChangedInd(int i, SipDelegateImsConfigurationInfo sipDelegateImsConfigurationInfo) throws RemoteException;

    void ImsCsfbVendorCauseInd(int i, String str) throws RemoteException;

    void ImsEncryptCallInfoInd(int i, ImsCallExtInfo imsCallExtInfo) throws RemoteException;

    void ImsErrorCauseInd(int i, ImsErrorCauseInfo imsErrorCauseInfo) throws RemoteException;

    void ImsHandoverRequestInd(int i, int i2) throws RemoteException;

    void ImsHandoverStatusChanged(int i, int i2) throws RemoteException;

    void ImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo) throws RemoteException;

    void ImsNetworkStateChanged(int i, int i2) throws RemoteException;

    void ImsNewSmsStatusReportInd(int i, byte[] bArr) throws RemoteException;

    void ImsPdnRejCauseInd(int i, int i2) throws RemoteException;

    void ImsRegisterAddressChanged(int i, String[] strArr) throws RemoteException;

    void ImsWifiParamInd(int i, int[] iArr) throws RemoteException;

    void RttCPSCapabilityChangeInd(int i, int i2, int i3) throws RemoteException;

    void RttMessageReceived(int i, byte[] bArr) throws RemoteException;

    void airPlaneModeExitRequestInd(int i) throws RemoteException;

    void callStateChanged(int i) throws RemoteException;

    void ctccAutoSwitchInd(int i, int i2) throws RemoteException;

    void earlyMediaInd(int i, int i2) throws RemoteException;

    void exceptionEventsImsInd(int i, String str) throws RemoteException;

    void featureTagRegistrationChangedInd(int i, DelegateRegistrationStateInfo[] delegateRegistrationStateInfoArr) throws RemoteException;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    void holdToneInd(int i, int i2) throws RemoteException;

    void imsCallBarringPwdRequiredInd(int i, int i2) throws RemoteException;

    void imsDataCallListChangedInd(int i, SetupDataCallResultExt[] setupDataCallResultExtArr) throws RemoteException;

    void imsEmergencySupportInd(int i, int i2) throws RemoteException;

    void notifyCapabilitiesChangedInd(int i, String[] strArr) throws RemoteException;

    void onImsUssd(int i, int i2, String str) throws RemoteException;

    void onRemoteCapabilitiesDemandInd(int i, String str, String[] strArr) throws RemoteException;

    void onResourceTerminatedInd(int i, TerminatedReason[] terminatedReasonArr) throws RemoteException;

    void onTerminatedInd(int i, String str, long j) throws RemoteException;

    void radioStateChanged(int i, int i2) throws RemoteException;

    void receiveSipMessageInd(int i, RcsSipMessage rcsSipMessage) throws RemoteException;

    void sendSipMessageResultInd(int i, int i2, String str, int i3) throws RemoteException;

    void simMgrSimStatusChangedInd(int i, int i2) throws RemoteException;

    void simRefresh(int i, SimRefreshResult simRefreshResult) throws RemoteException;

    void srvccStateNotify(int i, int i2) throws RemoteException;

    void subscriberAssociatedUriChangedInd(int i, String[] strArr) throws RemoteException;

    void suppSvcNotify(int i, SuppSvcNotification suppSvcNotification) throws RemoteException;

    void unsolAtCmdImsInd(int i, String str) throws RemoteException;

    void videoQualityInd(int i, int[] iArr) throws RemoteException;

    void voWifiAttachStateChangedInd(int i, int i2) throws RemoteException;

    void voWifiEmergencyAttachStateChangedInd(int i, int i2) throws RemoteException;

    void volteEmergencyBearerStateChangedInd(int i, int i2) throws RemoteException;

    public static class Default implements IImsRadioIndication {
        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void IMSHandoverStateChangedInd(int type, int handoverType, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsBearerEstablished(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsCallStateChanged(int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsConfigurationChangedInd(int type, SipDelegateImsConfigurationInfo info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsCsfbVendorCauseInd(int type, String csfbVendorCause) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsErrorCauseInd(int type, ImsErrorCauseInfo errCauseInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsHandoverRequestInd(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsHandoverStatusChanged(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsNetworkInfoChanged(int type, ImsNetworkInfo nwInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsNetworkStateChanged(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsNewSmsStatusReportInd(int type, byte[] pdu) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsRegisterAddressChanged(int type, String[] data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsWifiParamInd(int type, int[] data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void RttCPSCapabilityChangeInd(int type, int call_id, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void RttMessageReceived(int type, byte[] response) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void airPlaneModeExitRequestInd(int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void callStateChanged(int type) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void earlyMediaInd(int type, int data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void featureTagRegistrationChangedInd(int type, DelegateRegistrationStateInfo[] info) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void notifyCapabilitiesChangedInd(int type, String[] pidfXmls) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void onImsUssd(int type, int modeType, String msg) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void onRemoteCapabilitiesDemandInd(int type, String contactUri, String[] remoteCapabilities) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void onResourceTerminatedInd(int type, TerminatedReason[] uriTerminatedReasons) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void onTerminatedInd(int type, String reason, long retryAfterMilliseconds) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void radioStateChanged(int type, int radioState) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void receiveSipMessageInd(int type, RcsSipMessage message) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void sendSipMessageResultInd(int type, int delegateId, String viaBranch, int failCause) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void simMgrSimStatusChangedInd(int type, int data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void simRefresh(int type, SimRefreshResult refreshResult) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void srvccStateNotify(int type, int state) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void suppSvcNotify(int type, SuppSvcNotification suppSvc) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void videoQualityInd(int type, int[] data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void voWifiAttachStateChangedInd(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void voWifiEmergencyAttachStateChangedInd(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void volteEmergencyBearerStateChangedInd(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void holdToneInd(int type, int toneType) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ctccAutoSwitchInd(int type, int status) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void subscriberAssociatedUriChangedInd(int type, String[] linkUri) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsCallTextInfoInd(int type, int callId, int tag, int cause, String text) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void imsDataCallListChangedInd(int type, SetupDataCallResultExt[] dcList) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void imsEmergencySupportInd(int type, int support) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsPdnRejCauseInd(int type, int cause) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void ImsEncryptCallInfoInd(int type, ImsCallExtInfo callExtInfo) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void exceptionEventsImsInd(int type, String data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void imsCallBarringPwdRequiredInd(int type, int pwdId) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public void unsolAtCmdImsInd(int type, String data) throws RemoteException {
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsRadioIndication {
        static final int TRANSACTION_IMSHandoverStateChangedInd = 1;
        static final int TRANSACTION_ImsBearerEstablished = 2;
        static final int TRANSACTION_ImsCallStateChanged = 3;
        static final int TRANSACTION_ImsCallTextInfoInd = 39;
        static final int TRANSACTION_ImsConfigurationChangedInd = 4;
        static final int TRANSACTION_ImsCsfbVendorCauseInd = 5;
        static final int TRANSACTION_ImsEncryptCallInfoInd = 43;
        static final int TRANSACTION_ImsErrorCauseInd = 6;
        static final int TRANSACTION_ImsHandoverRequestInd = 7;
        static final int TRANSACTION_ImsHandoverStatusChanged = 8;
        static final int TRANSACTION_ImsNetworkInfoChanged = 9;
        static final int TRANSACTION_ImsNetworkStateChanged = 10;
        static final int TRANSACTION_ImsNewSmsStatusReportInd = 11;
        static final int TRANSACTION_ImsPdnRejCauseInd = 42;
        static final int TRANSACTION_ImsRegisterAddressChanged = 12;
        static final int TRANSACTION_ImsWifiParamInd = 13;
        static final int TRANSACTION_RttCPSCapabilityChangeInd = 14;
        static final int TRANSACTION_RttMessageReceived = 15;
        static final int TRANSACTION_airPlaneModeExitRequestInd = 16;
        static final int TRANSACTION_callStateChanged = 17;
        static final int TRANSACTION_ctccAutoSwitchInd = 37;
        static final int TRANSACTION_earlyMediaInd = 18;
        static final int TRANSACTION_exceptionEventsImsInd = 44;
        static final int TRANSACTION_featureTagRegistrationChangedInd = 19;
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_holdToneInd = 36;
        static final int TRANSACTION_imsCallBarringPwdRequiredInd = 45;
        static final int TRANSACTION_imsDataCallListChangedInd = 40;
        static final int TRANSACTION_imsEmergencySupportInd = 41;
        static final int TRANSACTION_notifyCapabilitiesChangedInd = 20;
        static final int TRANSACTION_onImsUssd = 21;
        static final int TRANSACTION_onRemoteCapabilitiesDemandInd = 22;
        static final int TRANSACTION_onResourceTerminatedInd = 23;
        static final int TRANSACTION_onTerminatedInd = 24;
        static final int TRANSACTION_radioStateChanged = 25;
        static final int TRANSACTION_receiveSipMessageInd = 26;
        static final int TRANSACTION_sendSipMessageResultInd = 27;
        static final int TRANSACTION_simMgrSimStatusChangedInd = 28;
        static final int TRANSACTION_simRefresh = 29;
        static final int TRANSACTION_srvccStateNotify = 30;
        static final int TRANSACTION_subscriberAssociatedUriChangedInd = 38;
        static final int TRANSACTION_suppSvcNotify = 31;
        static final int TRANSACTION_unsolAtCmdImsInd = 46;
        static final int TRANSACTION_videoQualityInd = 32;
        static final int TRANSACTION_voWifiAttachStateChangedInd = 33;
        static final int TRANSACTION_voWifiEmergencyAttachStateChangedInd = 34;
        static final int TRANSACTION_volteEmergencyBearerStateChangedInd = 35;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IImsRadioIndication asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IImsRadioIndication)) {
                return (IImsRadioIndication) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public static String getDefaultTransactionName(int transactionCode) {
            switch (transactionCode) {
                case 1:
                    return "IMSHandoverStateChangedInd";
                case 2:
                    return "ImsBearerEstablished";
                case 3:
                    return "ImsCallStateChanged";
                case 4:
                    return "ImsConfigurationChangedInd";
                case 5:
                    return "ImsCsfbVendorCauseInd";
                case 6:
                    return "ImsErrorCauseInd";
                case 7:
                    return "ImsHandoverRequestInd";
                case 8:
                    return "ImsHandoverStatusChanged";
                case 9:
                    return "ImsNetworkInfoChanged";
                case 10:
                    return "ImsNetworkStateChanged";
                case 11:
                    return "ImsNewSmsStatusReportInd";
                case 12:
                    return "ImsRegisterAddressChanged";
                case 13:
                    return "ImsWifiParamInd";
                case 14:
                    return "RttCPSCapabilityChangeInd";
                case 15:
                    return "RttMessageReceived";
                case 16:
                    return "airPlaneModeExitRequestInd";
                case 17:
                    return "callStateChanged";
                case 18:
                    return "earlyMediaInd";
                case 19:
                    return "featureTagRegistrationChangedInd";
                case 20:
                    return "notifyCapabilitiesChangedInd";
                case 21:
                    return "onImsUssd";
                case 22:
                    return "onRemoteCapabilitiesDemandInd";
                case 23:
                    return "onResourceTerminatedInd";
                case 24:
                    return "onTerminatedInd";
                case 25:
                    return "radioStateChanged";
                case 26:
                    return "receiveSipMessageInd";
                case 27:
                    return "sendSipMessageResultInd";
                case 28:
                    return "simMgrSimStatusChangedInd";
                case 29:
                    return "simRefresh";
                case 30:
                    return "srvccStateNotify";
                case 31:
                    return "suppSvcNotify";
                case 32:
                    return "videoQualityInd";
                case 33:
                    return "voWifiAttachStateChangedInd";
                case 34:
                    return "voWifiEmergencyAttachStateChangedInd";
                case 35:
                    return "volteEmergencyBearerStateChangedInd";
                case 36:
                    return "holdToneInd";
                case 37:
                    return "ctccAutoSwitchInd";
                case 38:
                    return "subscriberAssociatedUriChangedInd";
                case 39:
                    return "ImsCallTextInfoInd";
                case 40:
                    return "imsDataCallListChangedInd";
                case 41:
                    return "imsEmergencySupportInd";
                case 42:
                    return "ImsPdnRejCauseInd";
                case 43:
                    return "ImsEncryptCallInfoInd";
                case 44:
                    return "exceptionEventsImsInd";
                case 45:
                    return "imsCallBarringPwdRequiredInd";
                case 46:
                    return "unsolAtCmdImsInd";
                case TRANSACTION_getInterfaceHash /* 16777214 */:
                    return "getInterfaceHash";
                case TRANSACTION_getInterfaceVersion /* 16777215 */:
                    return "getInterfaceVersion";
                default:
                    return null;
            }
        }

        public String getTransactionName(int transactionCode) {
            return getDefaultTransactionName(transactionCode);
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String descriptor = DESCRIPTOR;
            if (code >= 1 && code <= TRANSACTION_getInterfaceVersion) {
                data.enforceInterface(descriptor);
            }
            if (code == 1598968902) {
                reply.writeString(descriptor);
                return true;
            }
            if (code == TRANSACTION_getInterfaceVersion) {
                reply.writeNoException();
                reply.writeInt(getInterfaceVersion());
                return true;
            }
            if (code == TRANSACTION_getInterfaceHash) {
                reply.writeNoException();
                reply.writeString(getInterfaceHash());
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    IMSHandoverStateChangedInd(_arg0, _arg1, _arg2);
                    return true;
                case 2:
                    int _arg3 = data.readInt();
                    int _arg4 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsBearerEstablished(_arg3, _arg4);
                    return true;
                case 3:
                    int _arg5 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsCallStateChanged(_arg5);
                    return true;
                case 4:
                    int _arg6 = data.readInt();
                    SipDelegateImsConfigurationInfo _arg7 = (SipDelegateImsConfigurationInfo) data.readTypedObject(SipDelegateImsConfigurationInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsConfigurationChangedInd(_arg6, _arg7);
                    return true;
                case 5:
                    int _arg8 = data.readInt();
                    String _arg9 = data.readString();
                    data.enforceNoDataAvail();
                    ImsCsfbVendorCauseInd(_arg8, _arg9);
                    return true;
                case 6:
                    int _arg10 = data.readInt();
                    ImsErrorCauseInfo _arg11 = (ImsErrorCauseInfo) data.readTypedObject(ImsErrorCauseInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsErrorCauseInd(_arg10, _arg11);
                    return true;
                case 7:
                    int _arg12 = data.readInt();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsHandoverRequestInd(_arg12, _arg13);
                    return true;
                case 8:
                    int _arg14 = data.readInt();
                    int _arg15 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsHandoverStatusChanged(_arg14, _arg15);
                    return true;
                case 9:
                    int _arg16 = data.readInt();
                    ImsNetworkInfo _arg17 = (ImsNetworkInfo) data.readTypedObject(ImsNetworkInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsNetworkInfoChanged(_arg16, _arg17);
                    return true;
                case 10:
                    int _arg18 = data.readInt();
                    int _arg19 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsNetworkStateChanged(_arg18, _arg19);
                    return true;
                case 11:
                    int _arg20 = data.readInt();
                    byte[] _arg21 = data.createByteArray();
                    data.enforceNoDataAvail();
                    ImsNewSmsStatusReportInd(_arg20, _arg21);
                    return true;
                case 12:
                    int _arg22 = data.readInt();
                    String[] _arg23 = data.createStringArray();
                    data.enforceNoDataAvail();
                    ImsRegisterAddressChanged(_arg22, _arg23);
                    return true;
                case 13:
                    int _arg24 = data.readInt();
                    int[] _arg25 = data.createIntArray();
                    data.enforceNoDataAvail();
                    ImsWifiParamInd(_arg24, _arg25);
                    return true;
                case 14:
                    int _arg26 = data.readInt();
                    int _arg27 = data.readInt();
                    int _arg28 = data.readInt();
                    data.enforceNoDataAvail();
                    RttCPSCapabilityChangeInd(_arg26, _arg27, _arg28);
                    return true;
                case 15:
                    int _arg29 = data.readInt();
                    byte[] _arg30 = data.createByteArray();
                    data.enforceNoDataAvail();
                    RttMessageReceived(_arg29, _arg30);
                    return true;
                case 16:
                    int _arg31 = data.readInt();
                    data.enforceNoDataAvail();
                    airPlaneModeExitRequestInd(_arg31);
                    return true;
                case 17:
                    int _arg32 = data.readInt();
                    data.enforceNoDataAvail();
                    callStateChanged(_arg32);
                    return true;
                case 18:
                    int _arg33 = data.readInt();
                    int _arg34 = data.readInt();
                    data.enforceNoDataAvail();
                    earlyMediaInd(_arg33, _arg34);
                    return true;
                case 19:
                    int _arg35 = data.readInt();
                    DelegateRegistrationStateInfo[] _arg36 = (DelegateRegistrationStateInfo[]) data.createTypedArray(DelegateRegistrationStateInfo.CREATOR);
                    data.enforceNoDataAvail();
                    featureTagRegistrationChangedInd(_arg35, _arg36);
                    return true;
                case 20:
                    int _arg37 = data.readInt();
                    String[] _arg38 = data.createStringArray();
                    data.enforceNoDataAvail();
                    notifyCapabilitiesChangedInd(_arg37, _arg38);
                    return true;
                case 21:
                    int _arg39 = data.readInt();
                    int _arg40 = data.readInt();
                    String _arg41 = data.readString();
                    data.enforceNoDataAvail();
                    onImsUssd(_arg39, _arg40, _arg41);
                    return true;
                case 22:
                    int _arg42 = data.readInt();
                    String _arg43 = data.readString();
                    String[] _arg44 = data.createStringArray();
                    data.enforceNoDataAvail();
                    onRemoteCapabilitiesDemandInd(_arg42, _arg43, _arg44);
                    return true;
                case 23:
                    int _arg45 = data.readInt();
                    TerminatedReason[] _arg46 = (TerminatedReason[]) data.createTypedArray(TerminatedReason.CREATOR);
                    data.enforceNoDataAvail();
                    onResourceTerminatedInd(_arg45, _arg46);
                    return true;
                case 24:
                    int _arg47 = data.readInt();
                    String _arg48 = data.readString();
                    long _arg49 = data.readLong();
                    data.enforceNoDataAvail();
                    onTerminatedInd(_arg47, _arg48, _arg49);
                    return true;
                case 25:
                    int _arg50 = data.readInt();
                    int _arg51 = data.readInt();
                    data.enforceNoDataAvail();
                    radioStateChanged(_arg50, _arg51);
                    return true;
                case 26:
                    int _arg52 = data.readInt();
                    RcsSipMessage _arg53 = (RcsSipMessage) data.readTypedObject(RcsSipMessage.CREATOR);
                    data.enforceNoDataAvail();
                    receiveSipMessageInd(_arg52, _arg53);
                    return true;
                case 27:
                    int _arg54 = data.readInt();
                    int _arg55 = data.readInt();
                    String _arg56 = data.readString();
                    int _arg57 = data.readInt();
                    data.enforceNoDataAvail();
                    sendSipMessageResultInd(_arg54, _arg55, _arg56, _arg57);
                    return true;
                case 28:
                    int _arg58 = data.readInt();
                    int _arg59 = data.readInt();
                    data.enforceNoDataAvail();
                    simMgrSimStatusChangedInd(_arg58, _arg59);
                    return true;
                case 29:
                    int _arg60 = data.readInt();
                    SimRefreshResult _arg61 = (SimRefreshResult) data.readTypedObject(SimRefreshResult.CREATOR);
                    data.enforceNoDataAvail();
                    simRefresh(_arg60, _arg61);
                    return true;
                case 30:
                    int _arg62 = data.readInt();
                    int _arg63 = data.readInt();
                    data.enforceNoDataAvail();
                    srvccStateNotify(_arg62, _arg63);
                    return true;
                case 31:
                    int _arg64 = data.readInt();
                    SuppSvcNotification _arg65 = (SuppSvcNotification) data.readTypedObject(SuppSvcNotification.CREATOR);
                    data.enforceNoDataAvail();
                    suppSvcNotify(_arg64, _arg65);
                    return true;
                case 32:
                    int _arg66 = data.readInt();
                    int[] _arg67 = data.createIntArray();
                    data.enforceNoDataAvail();
                    videoQualityInd(_arg66, _arg67);
                    return true;
                case 33:
                    int _arg68 = data.readInt();
                    int _arg69 = data.readInt();
                    data.enforceNoDataAvail();
                    voWifiAttachStateChangedInd(_arg68, _arg69);
                    return true;
                case 34:
                    int _arg70 = data.readInt();
                    int _arg71 = data.readInt();
                    data.enforceNoDataAvail();
                    voWifiEmergencyAttachStateChangedInd(_arg70, _arg71);
                    return true;
                case 35:
                    int _arg72 = data.readInt();
                    int _arg73 = data.readInt();
                    data.enforceNoDataAvail();
                    volteEmergencyBearerStateChangedInd(_arg72, _arg73);
                    return true;
                case 36:
                    int _arg74 = data.readInt();
                    int _arg75 = data.readInt();
                    data.enforceNoDataAvail();
                    holdToneInd(_arg74, _arg75);
                    return true;
                case 37:
                    int _arg76 = data.readInt();
                    int _arg77 = data.readInt();
                    data.enforceNoDataAvail();
                    ctccAutoSwitchInd(_arg76, _arg77);
                    return true;
                case 38:
                    int _arg78 = data.readInt();
                    String[] _arg79 = data.createStringArray();
                    data.enforceNoDataAvail();
                    subscriberAssociatedUriChangedInd(_arg78, _arg79);
                    return true;
                case 39:
                    int _arg80 = data.readInt();
                    int _arg81 = data.readInt();
                    int _arg82 = data.readInt();
                    int _arg83 = data.readInt();
                    String _arg84 = data.readString();
                    data.enforceNoDataAvail();
                    ImsCallTextInfoInd(_arg80, _arg81, _arg82, _arg83, _arg84);
                    return true;
                case 40:
                    int _arg85 = data.readInt();
                    SetupDataCallResultExt[] _arg86 = (SetupDataCallResultExt[]) data.createTypedArray(SetupDataCallResultExt.CREATOR);
                    data.enforceNoDataAvail();
                    imsDataCallListChangedInd(_arg85, _arg86);
                    return true;
                case 41:
                    int _arg87 = data.readInt();
                    int _arg88 = data.readInt();
                    data.enforceNoDataAvail();
                    imsEmergencySupportInd(_arg87, _arg88);
                    return true;
                case 42:
                    int _arg89 = data.readInt();
                    int _arg90 = data.readInt();
                    data.enforceNoDataAvail();
                    ImsPdnRejCauseInd(_arg89, _arg90);
                    return true;
                case 43:
                    int _arg91 = data.readInt();
                    ImsCallExtInfo _arg92 = (ImsCallExtInfo) data.readTypedObject(ImsCallExtInfo.CREATOR);
                    data.enforceNoDataAvail();
                    ImsEncryptCallInfoInd(_arg91, _arg92);
                    return true;
                case 44:
                    int _arg93 = data.readInt();
                    String _arg94 = data.readString();
                    data.enforceNoDataAvail();
                    exceptionEventsImsInd(_arg93, _arg94);
                    return true;
                case 45:
                    int _arg95 = data.readInt();
                    int _arg96 = data.readInt();
                    data.enforceNoDataAvail();
                    imsCallBarringPwdRequiredInd(_arg95, _arg96);
                    return true;
                case 46:
                    int _arg97 = data.readInt();
                    String _arg98 = data.readString();
                    data.enforceNoDataAvail();
                    unsolAtCmdImsInd(_arg97, _arg98);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsRadioIndication {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void IMSHandoverStateChangedInd(int type, int handoverType, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(handoverType);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(1, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method IMSHandoverStateChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsBearerEstablished(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(2, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsBearerEstablished is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsCallStateChanged(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(3, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsCallStateChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsConfigurationChangedInd(int type, SipDelegateImsConfigurationInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(info, 0);
                    boolean _status = this.mRemote.transact(4, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsConfigurationChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsCsfbVendorCauseInd(int type, String csfbVendorCause) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(csfbVendorCause);
                    boolean _status = this.mRemote.transact(5, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsCsfbVendorCauseInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsErrorCauseInd(int type, ImsErrorCauseInfo errCauseInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(errCauseInfo, 0);
                    boolean _status = this.mRemote.transact(6, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsErrorCauseInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsHandoverRequestInd(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(7, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHandoverRequestInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsHandoverStatusChanged(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(8, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsHandoverStatusChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsNetworkInfoChanged(int type, ImsNetworkInfo nwInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(nwInfo, 0);
                    boolean _status = this.mRemote.transact(9, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsNetworkInfoChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsNetworkStateChanged(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(10, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsNetworkStateChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsNewSmsStatusReportInd(int type, byte[] pdu) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeByteArray(pdu);
                    boolean _status = this.mRemote.transact(11, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsNewSmsStatusReportInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsRegisterAddressChanged(int type, String[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeStringArray(data);
                    boolean _status = this.mRemote.transact(12, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsRegisterAddressChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsWifiParamInd(int type, int[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeIntArray(data);
                    boolean _status = this.mRemote.transact(13, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsWifiParamInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void RttCPSCapabilityChangeInd(int type, int call_id, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(call_id);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(14, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method RttCPSCapabilityChangeInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void RttMessageReceived(int type, byte[] response) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeByteArray(response);
                    boolean _status = this.mRemote.transact(15, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method RttMessageReceived is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void airPlaneModeExitRequestInd(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(16, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method airPlaneModeExitRequestInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void callStateChanged(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    boolean _status = this.mRemote.transact(17, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method callStateChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void earlyMediaInd(int type, int data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(data);
                    boolean _status = this.mRemote.transact(18, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method earlyMediaInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void featureTagRegistrationChangedInd(int type, DelegateRegistrationStateInfo[] info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedArray(info, 0);
                    boolean _status = this.mRemote.transact(19, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method featureTagRegistrationChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void notifyCapabilitiesChangedInd(int type, String[] pidfXmls) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeStringArray(pidfXmls);
                    boolean _status = this.mRemote.transact(20, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method notifyCapabilitiesChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void onImsUssd(int type, int modeType, String msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(modeType);
                    _data.writeString(msg);
                    boolean _status = this.mRemote.transact(21, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onImsUssd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void onRemoteCapabilitiesDemandInd(int type, String contactUri, String[] remoteCapabilities) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(contactUri);
                    _data.writeStringArray(remoteCapabilities);
                    boolean _status = this.mRemote.transact(22, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onRemoteCapabilitiesDemandInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void onResourceTerminatedInd(int type, TerminatedReason[] uriTerminatedReasons) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedArray(uriTerminatedReasons, 0);
                    boolean _status = this.mRemote.transact(23, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onResourceTerminatedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void onTerminatedInd(int type, String reason, long retryAfterMilliseconds) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(reason);
                    _data.writeLong(retryAfterMilliseconds);
                    boolean _status = this.mRemote.transact(24, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onTerminatedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void radioStateChanged(int type, int radioState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(radioState);
                    boolean _status = this.mRemote.transact(25, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method radioStateChanged is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void receiveSipMessageInd(int type, RcsSipMessage message) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(message, 0);
                    boolean _status = this.mRemote.transact(26, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method receiveSipMessageInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void sendSipMessageResultInd(int type, int delegateId, String viaBranch, int failCause) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(delegateId);
                    _data.writeString(viaBranch);
                    _data.writeInt(failCause);
                    boolean _status = this.mRemote.transact(27, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method sendSipMessageResultInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void simMgrSimStatusChangedInd(int type, int data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(data);
                    boolean _status = this.mRemote.transact(28, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method simMgrSimStatusChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void simRefresh(int type, SimRefreshResult refreshResult) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(refreshResult, 0);
                    boolean _status = this.mRemote.transact(29, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method simRefresh is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void srvccStateNotify(int type, int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(state);
                    boolean _status = this.mRemote.transact(30, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method srvccStateNotify is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void suppSvcNotify(int type, SuppSvcNotification suppSvc) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(suppSvc, 0);
                    boolean _status = this.mRemote.transact(31, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method suppSvcNotify is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void videoQualityInd(int type, int[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeIntArray(data);
                    boolean _status = this.mRemote.transact(32, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method videoQualityInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void voWifiAttachStateChangedInd(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(33, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method voWifiAttachStateChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void voWifiEmergencyAttachStateChangedInd(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(34, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method voWifiEmergencyAttachStateChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void volteEmergencyBearerStateChangedInd(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(35, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method volteEmergencyBearerStateChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void holdToneInd(int type, int toneType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(toneType);
                    boolean _status = this.mRemote.transact(36, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method holdToneInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ctccAutoSwitchInd(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    boolean _status = this.mRemote.transact(37, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ctccAutoSwitchInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void subscriberAssociatedUriChangedInd(int type, String[] linkUri) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeStringArray(linkUri);
                    boolean _status = this.mRemote.transact(38, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method subscriberAssociatedUriChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsCallTextInfoInd(int type, int callId, int tag, int cause, String text) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(callId);
                    _data.writeInt(tag);
                    _data.writeInt(cause);
                    _data.writeString(text);
                    boolean _status = this.mRemote.transact(39, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsCallTextInfoInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void imsDataCallListChangedInd(int type, SetupDataCallResultExt[] dcList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedArray(dcList, 0);
                    boolean _status = this.mRemote.transact(40, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method imsDataCallListChangedInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void imsEmergencySupportInd(int type, int support) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(support);
                    boolean _status = this.mRemote.transact(41, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method imsEmergencySupportInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsPdnRejCauseInd(int type, int cause) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(cause);
                    boolean _status = this.mRemote.transact(42, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsPdnRejCauseInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void ImsEncryptCallInfoInd(int type, ImsCallExtInfo callExtInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(callExtInfo, 0);
                    boolean _status = this.mRemote.transact(43, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method ImsEncryptCallInfoInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void exceptionEventsImsInd(int type, String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(data);
                    boolean _status = this.mRemote.transact(44, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method exceptionEventsImsInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void imsCallBarringPwdRequiredInd(int type, int pwdId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(pwdId);
                    boolean _status = this.mRemote.transact(45, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method imsCallBarringPwdRequiredInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public void unsolAtCmdImsInd(int type, String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(data);
                    boolean _status = this.mRemote.transact(46, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method unsolAtCmdImsInd is unimplemented.");
                    }
                    _data.recycle();
                } catch (Throwable th) {
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public int getInterfaceVersion() throws RemoteException {
                if (this.mCachedVersion == -1) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceVersion, data, reply, 0);
                        reply.readException();
                        this.mCachedVersion = reply.readInt();
                    } finally {
                        reply.recycle();
                        data.recycle();
                    }
                }
                return this.mCachedVersion;
            }

            @Override // vendor.unisoc.hardware.radio.ims.IImsRadioIndication
            public synchronized String getInterfaceHash() throws RemoteException {
                if ("-1".equals(this.mCachedHash)) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceHash, data, reply, 0);
                        reply.readException();
                        this.mCachedHash = reply.readString();
                        reply.recycle();
                        data.recycle();
                    } catch (Throwable th) {
                        reply.recycle();
                        data.recycle();
                        throw th;
                    }
                }
                return this.mCachedHash;
            }
        }

        public int getMaxTransactionId() {
            return TRANSACTION_getInterfaceHash;
        }
    }
}
