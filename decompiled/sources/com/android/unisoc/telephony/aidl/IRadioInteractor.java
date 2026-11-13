package com.android.unisoc.telephony.aidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Message;
import android.os.Messenger;
import android.os.Parcel;
import android.os.RemoteException;
import com.android.unisoc.telephony.numberControl.VowifiNumberControlInfo;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IRadioInteractor extends IInterface {
    public static final String DESCRIPTOR = "com.android.unisoc.telephony.aidl.IRadioInteractor";

    void attachDataConn(boolean z, int i) throws RemoteException;

    void enableNrSwitch(int i, int i2, int i3) throws RemoteException;

    void enableRadioPowerFallback(boolean z, int i) throws RemoteException;

    void enableRadioPowerFallbackWithScenarioId(boolean z, int i, int i2) throws RemoteException;

    void enableRauNotify(int i) throws RemoteException;

    void enableSmartNrSwitch(int i, int i2) throws RemoteException;

    void explicitCallTransfer(int i) throws RemoteException;

    void forceDetachDataConn(Messenger messenger, int i, int i2) throws RemoteException;

    int getActivePdpCount(int i) throws RemoteException;

    void getBigDataOfNetAndCall(int i, int i2, boolean z, Messenger messenger, int i3, int i4) throws RemoteException;

    void getCNAP(Messenger messenger, int i, int i2) throws RemoteException;

    String getCpComLogVersion(int i) throws RemoteException;

    String getExceptionEvents(int i, int i2, int i3, int i4, int i5) throws RemoteException;

    int getIccAppType(int i) throws RemoteException;

    String getIccIdFromIccStatus(int i) throws RemoteException;

    void getIdentityState(Messenger messenger, int i, int i2) throws RemoteException;

    void getLteSpeedAndSignalStrength(Messenger messenger, int i, int i2) throws RemoteException;

    void getNrSpeedAndSignalStrength(Messenger messenger, int i, int i2) throws RemoteException;

    void getNsaConnStatus(Messenger messenger, int i, int i2) throws RemoteException;

    VowifiNumberControlInfo getNumberControl(int i, String str, int i2) throws RemoteException;

    String getPcba(int i) throws RemoteException;

    int getPreferredNetworkType(int i) throws RemoteException;

    String getRadioPreference(String str, int i) throws RemoteException;

    int getRealSimSatus(int i) throws RemoteException;

    void getSA(Messenger messenger, int i, int i2) throws RemoteException;

    String getSimCapacity(int i) throws RemoteException;

    int getSimLockRemainTimes(int i, int i2) throws RemoteException;

    int getSimLockStatus(int i, int i2) throws RemoteException;

    int[] getSimlockDummys(int i) throws RemoteException;

    String getSimlockWhitelist(int i, int i2) throws RemoteException;

    int getSmsBearer(int i) throws RemoteException;

    void getSpecialRatcap(Messenger messenger, int i, int i2, int i3) throws RemoteException;

    int getSubsidyLockStatus(int i) throws RemoteException;

    void getTPMRState(Messenger messenger, int i, int i2) throws RemoteException;

    int getVoLTEAllowedPLMN(int i) throws RemoteException;

    String iccGetAtr(int i) throws RemoteException;

    void iccIOForAllFile(int i, Message message) throws RemoteException;

    void iccIOForApp(Messenger messenger, int i, int i2, String str, int i3, int i4, int i5, String str2, String str3, String str4, int i6, int i7) throws RemoteException;

    void listenForSlot(int i, IRadioInteractorListener iRadioInteractorListener, int i2, boolean z) throws RemoteException;

    void queryCOLP(Messenger messenger, int i, int i2) throws RemoteException;

    void queryCOLR(Messenger messenger, int i, int i2) throws RemoteException;

    void queryFacilityLock(String str, String str2, int i, Messenger messenger, int i2, int i3) throws RemoteException;

    boolean queryHdVoiceState(int i) throws RemoteException;

    String queryPlmn(int i, int i2) throws RemoteException;

    void queryRootNode(int i) throws RemoteException;

    String querySmsStorageMode(int i) throws RemoteException;

    void readNvcodeFromMiscdata(Messenger messenger, int i, int i2) throws RemoteException;

    void requestDCTrafficClass(int i, int i2) throws RemoteException;

    void requestReattach(int i) throws RemoteException;

    void requestSetSinglePDNByNetwork(boolean z, int i) throws RemoteException;

    boolean requestShutdown(int i) throws RemoteException;

    void resetModem(int i) throws RemoteException;

    void sendAsynchAtCmd(String str, Messenger messenger, int i, int i2) throws RemoteException;

    int sendAtCmd(String str, String[] strArr, int i) throws RemoteException;

    void sendScreenInteractionExtras(int i, int i2, int i3, int i4, String str, int i5, int i6) throws RemoteException;

    void setEmergencyOnly(boolean z, Messenger messenger, int i, int i2) throws RemoteException;

    void setFacilityLock(String str, boolean z, String str2, int i, String str3, Messenger messenger, int i2, int i3) throws RemoteException;

    void setFacilityLockByUser(String str, boolean z, Messenger messenger, int i, int i2) throws RemoteException;

    void setFastReturnNetwork(String str, int i, int i2, int i3, int i4, int i5) throws RemoteException;

    void setFdnList(int i, String str, int i2) throws RemoteException;

    void setImsUserAgent(String str, Messenger messenger, int i, int i2) throws RemoteException;

    void setLocationInfo(String str, String str2, Messenger messenger, int i, int i2) throws RemoteException;

    void setLteEnabled(boolean z, int i) throws RemoteException;

    void setMNOParam(int i, String str, int i2) throws RemoteException;

    void setNvcodeToMiscdata(String str, Messenger messenger, int i, int i2) throws RemoteException;

    int setPreferredNetworkType(int i, int i2) throws RemoteException;

    void setPsDataOff(int i, boolean z, int i2) throws RemoteException;

    void setRadioPowerFallbackWithType(boolean z, int i, int i2, int i3) throws RemoteException;

    void setRadioPreference(String str, String str2, int i) throws RemoteException;

    void setSA(int i, Messenger messenger, int i2, int i3) throws RemoteException;

    void setSCGAllow(boolean z, Messenger messenger, int i, int i2) throws RemoteException;

    void setSimPower(String str, boolean z, int i) throws RemoteException;

    void setSimPowerReal(String str, boolean z, int i) throws RemoteException;

    void setSupCardState(String str, int i) throws RemoteException;

    void setSuppServiceFlag(int i, int i2, int i3, int i4) throws RemoteException;

    void setTPMRState(int i, Messenger messenger, int i2, int i3) throws RemoteException;

    void setUsbShareStateSwitch(boolean z, int i) throws RemoteException;

    void setXcapIPAddress(String str, String str2, String str3, Messenger messenger, int i, int i2) throws RemoteException;

    boolean storeSmsToSim(boolean z, int i) throws RemoteException;

    void updateCLIP(int i, Messenger messenger, int i2, int i3) throws RemoteException;

    void updateOperatorName(String str, int i) throws RemoteException;

    int updatePlmn(int i, int i2, String str, int i3, int i4, int i5, int i6) throws RemoteException;

    void updateRealEccList(String str, int i) throws RemoteException;

    public static class Default implements IRadioInteractor {
        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void listenForSlot(int phoneId, IRadioInteractorListener callback, int events, boolean notifyNow) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int sendAtCmd(String oemReq, String[] oemResp, int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getSimCapacity(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void enableRauNotify(int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public boolean queryHdVoiceState(int phoneId) throws RemoteException {
            return false;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public boolean storeSmsToSim(boolean enable, int phoneId) throws RemoteException {
            return false;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String querySmsStorageMode(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public boolean requestShutdown(int phoneId) throws RemoteException {
            return false;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String iccGetAtr(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void explicitCallTransfer(int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getSimLockRemainTimes(int type, int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getSimLockStatus(int type, int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSimPower(String pkgname, boolean enabled, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int setPreferredNetworkType(int networkType, int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getRealSimSatus(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int[] getSimlockDummys(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getSimlockWhitelist(int type, int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int updatePlmn(int type, int action, String plmn, int act1, int act2, int act3, int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String queryPlmn(int type, int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSimPowerReal(String pkgname, boolean enabled, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getRadioPreference(String key, int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setRadioPreference(String key, String value, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getPreferredNetworkType(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void enableRadioPowerFallback(boolean enable, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void enableRadioPowerFallbackWithScenarioId(boolean enable, int scenarioId, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void forceDetachDataConn(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void iccIOForApp(Messenger messenger, int command, int fileId, String path, int p1, int p2, int p3, String data, String pin2, String aid, int phoneId, int serial) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getIccAppType(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setEmergencyOnly(boolean emergencyOnly, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getIccIdFromIccStatus(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void requestDCTrafficClass(int type, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void requestReattach(int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void requestSetSinglePDNByNetwork(boolean isSinglePDN, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setLteEnabled(boolean enable, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void attachDataConn(boolean enable, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setFacilityLockByUser(String facility, boolean lockState, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void updateRealEccList(String realEccList, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void queryCOLR(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void queryCOLP(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void updateOperatorName(String plmn, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setXcapIPAddress(String cid, String ipv4Addr, String ipv6Addr, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void updateCLIP(int enable, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setTPMRState(int state, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getTPMRState(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getCNAP(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setLocationInfo(String longitude, String latitude, Messenger result, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getSubsidyLockStatus(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getActivePdpCount(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void queryFacilityLock(String facility, String password, int serviceClass, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void resetModem(int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setImsUserAgent(String sipUserAgent, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getVoLTEAllowedPLMN(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void queryRootNode(int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setPsDataOff(int phoneId, boolean onOff, int value) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public int getSmsBearer(int phoneId) throws RemoteException {
            return 0;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getLteSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setFacilityLock(String facility, boolean lockState, String password, int serviceClass, String appId, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getSpecialRatcap(Messenger messenger, int messageWhat, int value, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setMNOParam(int dataLen, String data, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public VowifiNumberControlInfo getNumberControl(int type, String number, int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getPcba(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSuppServiceFlag(int mode, int serviceClass, int description, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getExceptionEvents(int eventId, int sceneId, int para3, int para4, int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public String getCpComLogVersion(int phoneId) throws RemoteException {
            return null;
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void iccIOForAllFile(int phoneId, Message onLoaded) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void enableNrSwitch(int phoneId, int mode, int enable) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSA(int type, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getSA(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setUsbShareStateSwitch(boolean switchState, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setFdnList(int operation, String extendFdnList, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void enableSmartNrSwitch(int enable, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getBigDataOfNetAndCall(int appId, int moduleId, boolean ifQuery, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSCGAllow(boolean allowSCGadd, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void sendScreenInteractionExtras(int functionFlag, int imsCallId, int interactTextAckflag, int eventType, String digits, int duration, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getNsaConnStatus(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setSupCardState(String oemReq, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setRadioPowerFallbackWithType(boolean enable, int scenarioId, int type, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getIdentityState(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void sendAsynchAtCmd(String oemReq, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void readNvcodeFromMiscdata(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setNvcodeToMiscdata(String nvcode, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void getNrSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
        public void setFastReturnNetwork(String plmn, int rat, int srchtype, int rerpThreshold, int priority, int phoneId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IRadioInteractor {
        static final int TRANSACTION_attachDataConn = 35;
        static final int TRANSACTION_enableNrSwitch = 66;
        static final int TRANSACTION_enableRadioPowerFallback = 24;
        static final int TRANSACTION_enableRadioPowerFallbackWithScenarioId = 25;
        static final int TRANSACTION_enableRauNotify = 4;
        static final int TRANSACTION_enableSmartNrSwitch = 71;
        static final int TRANSACTION_explicitCallTransfer = 10;
        static final int TRANSACTION_forceDetachDataConn = 26;
        static final int TRANSACTION_getActivePdpCount = 48;
        static final int TRANSACTION_getBigDataOfNetAndCall = 72;
        static final int TRANSACTION_getCNAP = 45;
        static final int TRANSACTION_getCpComLogVersion = 64;
        static final int TRANSACTION_getExceptionEvents = 63;
        static final int TRANSACTION_getIccAppType = 28;
        static final int TRANSACTION_getIccIdFromIccStatus = 30;
        static final int TRANSACTION_getIdentityState = 78;
        static final int TRANSACTION_getLteSpeedAndSignalStrength = 56;
        static final int TRANSACTION_getNrSpeedAndSignalStrength = 82;
        static final int TRANSACTION_getNsaConnStatus = 75;
        static final int TRANSACTION_getNumberControl = 60;
        static final int TRANSACTION_getPcba = 61;
        static final int TRANSACTION_getPreferredNetworkType = 23;
        static final int TRANSACTION_getRadioPreference = 21;
        static final int TRANSACTION_getRealSimSatus = 15;
        static final int TRANSACTION_getSA = 68;
        static final int TRANSACTION_getSimCapacity = 3;
        static final int TRANSACTION_getSimLockRemainTimes = 11;
        static final int TRANSACTION_getSimLockStatus = 12;
        static final int TRANSACTION_getSimlockDummys = 16;
        static final int TRANSACTION_getSimlockWhitelist = 17;
        static final int TRANSACTION_getSmsBearer = 55;
        static final int TRANSACTION_getSpecialRatcap = 58;
        static final int TRANSACTION_getSubsidyLockStatus = 47;
        static final int TRANSACTION_getTPMRState = 44;
        static final int TRANSACTION_getVoLTEAllowedPLMN = 52;
        static final int TRANSACTION_iccGetAtr = 9;
        static final int TRANSACTION_iccIOForAllFile = 65;
        static final int TRANSACTION_iccIOForApp = 27;
        static final int TRANSACTION_listenForSlot = 1;
        static final int TRANSACTION_queryCOLP = 39;
        static final int TRANSACTION_queryCOLR = 38;
        static final int TRANSACTION_queryFacilityLock = 49;
        static final int TRANSACTION_queryHdVoiceState = 5;
        static final int TRANSACTION_queryPlmn = 19;
        static final int TRANSACTION_queryRootNode = 53;
        static final int TRANSACTION_querySmsStorageMode = 7;
        static final int TRANSACTION_readNvcodeFromMiscdata = 80;
        static final int TRANSACTION_requestDCTrafficClass = 31;
        static final int TRANSACTION_requestReattach = 32;
        static final int TRANSACTION_requestSetSinglePDNByNetwork = 33;
        static final int TRANSACTION_requestShutdown = 8;
        static final int TRANSACTION_resetModem = 50;
        static final int TRANSACTION_sendAsynchAtCmd = 79;
        static final int TRANSACTION_sendAtCmd = 2;
        static final int TRANSACTION_sendScreenInteractionExtras = 74;
        static final int TRANSACTION_setEmergencyOnly = 29;
        static final int TRANSACTION_setFacilityLock = 57;
        static final int TRANSACTION_setFacilityLockByUser = 36;
        static final int TRANSACTION_setFastReturnNetwork = 83;
        static final int TRANSACTION_setFdnList = 70;
        static final int TRANSACTION_setImsUserAgent = 51;
        static final int TRANSACTION_setLocationInfo = 46;
        static final int TRANSACTION_setLteEnabled = 34;
        static final int TRANSACTION_setMNOParam = 59;
        static final int TRANSACTION_setNvcodeToMiscdata = 81;
        static final int TRANSACTION_setPreferredNetworkType = 14;
        static final int TRANSACTION_setPsDataOff = 54;
        static final int TRANSACTION_setRadioPowerFallbackWithType = 77;
        static final int TRANSACTION_setRadioPreference = 22;
        static final int TRANSACTION_setSA = 67;
        static final int TRANSACTION_setSCGAllow = 73;
        static final int TRANSACTION_setSimPower = 13;
        static final int TRANSACTION_setSimPowerReal = 20;
        static final int TRANSACTION_setSupCardState = 76;
        static final int TRANSACTION_setSuppServiceFlag = 62;
        static final int TRANSACTION_setTPMRState = 43;
        static final int TRANSACTION_setUsbShareStateSwitch = 69;
        static final int TRANSACTION_setXcapIPAddress = 41;
        static final int TRANSACTION_storeSmsToSim = 6;
        static final int TRANSACTION_updateCLIP = 42;
        static final int TRANSACTION_updateOperatorName = 40;
        static final int TRANSACTION_updatePlmn = 18;
        static final int TRANSACTION_updateRealEccList = 37;

        public Stub() {
            attachInterface(this, IRadioInteractor.DESCRIPTOR);
        }

        public static IRadioInteractor asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IRadioInteractor.DESCRIPTOR);
            if (iin != null && (iin instanceof IRadioInteractor)) {
                return (IRadioInteractor) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String[] _arg1;
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IRadioInteractor.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IRadioInteractor.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            int _arg0 = data.readInt();
                            IRadioInteractorListener _arg2 = IRadioInteractorListener.Stub.asInterface(data.readStrongBinder());
                            int _arg3 = data.readInt();
                            boolean _arg4 = data.readBoolean();
                            data.enforceNoDataAvail();
                            listenForSlot(_arg0, _arg2, _arg3, _arg4);
                            reply.writeNoException();
                            return true;
                        case 2:
                            String _arg5 = data.readString();
                            int _arg1_length = data.readInt();
                            if (_arg1_length < 0) {
                                _arg1 = null;
                            } else {
                                _arg1 = new String[_arg1_length];
                            }
                            int _arg6 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result = sendAtCmd(_arg5, _arg1, _arg6);
                            reply.writeNoException();
                            reply.writeInt(_result);
                            reply.writeStringArray(_arg1);
                            return true;
                        case 3:
                            int _arg7 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result2 = getSimCapacity(_arg7);
                            reply.writeNoException();
                            reply.writeString(_result2);
                            return true;
                        case 4:
                            int _arg8 = data.readInt();
                            data.enforceNoDataAvail();
                            enableRauNotify(_arg8);
                            reply.writeNoException();
                            return true;
                        case 5:
                            int _arg9 = data.readInt();
                            data.enforceNoDataAvail();
                            boolean _result3 = queryHdVoiceState(_arg9);
                            reply.writeNoException();
                            reply.writeBoolean(_result3);
                            return true;
                        case 6:
                            boolean _arg10 = data.readBoolean();
                            int _arg11 = data.readInt();
                            data.enforceNoDataAvail();
                            boolean _result4 = storeSmsToSim(_arg10, _arg11);
                            reply.writeNoException();
                            reply.writeBoolean(_result4);
                            return true;
                        case 7:
                            int _arg12 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result5 = querySmsStorageMode(_arg12);
                            reply.writeNoException();
                            reply.writeString(_result5);
                            return true;
                        case 8:
                            int _arg13 = data.readInt();
                            data.enforceNoDataAvail();
                            boolean _result6 = requestShutdown(_arg13);
                            reply.writeNoException();
                            reply.writeBoolean(_result6);
                            return true;
                        case 9:
                            int _arg14 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result7 = iccGetAtr(_arg14);
                            reply.writeNoException();
                            reply.writeString(_result7);
                            return true;
                        case 10:
                            int _arg15 = data.readInt();
                            data.enforceNoDataAvail();
                            explicitCallTransfer(_arg15);
                            reply.writeNoException();
                            return true;
                        case 11:
                            int _arg16 = data.readInt();
                            int _arg17 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result8 = getSimLockRemainTimes(_arg16, _arg17);
                            reply.writeNoException();
                            reply.writeInt(_result8);
                            return true;
                        case 12:
                            int _arg18 = data.readInt();
                            int _arg19 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result9 = getSimLockStatus(_arg18, _arg19);
                            reply.writeNoException();
                            reply.writeInt(_result9);
                            return true;
                        case 13:
                            String _arg20 = data.readString();
                            boolean _arg21 = data.readBoolean();
                            int _arg22 = data.readInt();
                            data.enforceNoDataAvail();
                            setSimPower(_arg20, _arg21, _arg22);
                            reply.writeNoException();
                            return true;
                        case 14:
                            int _arg23 = data.readInt();
                            int _arg24 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result10 = setPreferredNetworkType(_arg23, _arg24);
                            reply.writeNoException();
                            reply.writeInt(_result10);
                            return true;
                        case 15:
                            int _arg25 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result11 = getRealSimSatus(_arg25);
                            reply.writeNoException();
                            reply.writeInt(_result11);
                            return true;
                        case 16:
                            int _arg26 = data.readInt();
                            data.enforceNoDataAvail();
                            int[] _result12 = getSimlockDummys(_arg26);
                            reply.writeNoException();
                            reply.writeIntArray(_result12);
                            return true;
                        case 17:
                            int _arg27 = data.readInt();
                            int _arg28 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result13 = getSimlockWhitelist(_arg27, _arg28);
                            reply.writeNoException();
                            reply.writeString(_result13);
                            return true;
                        case 18:
                            int _arg29 = data.readInt();
                            int _arg30 = data.readInt();
                            String _arg31 = data.readString();
                            int _arg32 = data.readInt();
                            int _arg33 = data.readInt();
                            int _arg34 = data.readInt();
                            int _arg35 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result14 = updatePlmn(_arg29, _arg30, _arg31, _arg32, _arg33, _arg34, _arg35);
                            reply.writeNoException();
                            reply.writeInt(_result14);
                            return true;
                        case 19:
                            int _arg36 = data.readInt();
                            int _arg37 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result15 = queryPlmn(_arg36, _arg37);
                            reply.writeNoException();
                            reply.writeString(_result15);
                            return true;
                        case 20:
                            String _arg38 = data.readString();
                            boolean _arg39 = data.readBoolean();
                            int _arg40 = data.readInt();
                            data.enforceNoDataAvail();
                            setSimPowerReal(_arg38, _arg39, _arg40);
                            reply.writeNoException();
                            return true;
                        case 21:
                            String _arg41 = data.readString();
                            int _arg42 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result16 = getRadioPreference(_arg41, _arg42);
                            reply.writeNoException();
                            reply.writeString(_result16);
                            return true;
                        case 22:
                            String _arg43 = data.readString();
                            String _arg44 = data.readString();
                            int _arg45 = data.readInt();
                            data.enforceNoDataAvail();
                            setRadioPreference(_arg43, _arg44, _arg45);
                            reply.writeNoException();
                            return true;
                        case 23:
                            int _arg46 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result17 = getPreferredNetworkType(_arg46);
                            reply.writeNoException();
                            reply.writeInt(_result17);
                            return true;
                        case 24:
                            boolean _arg47 = data.readBoolean();
                            int _arg48 = data.readInt();
                            data.enforceNoDataAvail();
                            enableRadioPowerFallback(_arg47, _arg48);
                            reply.writeNoException();
                            return true;
                        case 25:
                            boolean _arg49 = data.readBoolean();
                            int _arg50 = data.readInt();
                            int _arg51 = data.readInt();
                            data.enforceNoDataAvail();
                            enableRadioPowerFallbackWithScenarioId(_arg49, _arg50, _arg51);
                            reply.writeNoException();
                            return true;
                        case 26:
                            Messenger _arg52 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg53 = data.readInt();
                            int _arg54 = data.readInt();
                            data.enforceNoDataAvail();
                            forceDetachDataConn(_arg52, _arg53, _arg54);
                            reply.writeNoException();
                            return true;
                        case 27:
                            Messenger _arg55 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg56 = data.readInt();
                            int _arg57 = data.readInt();
                            String _arg58 = data.readString();
                            int _arg59 = data.readInt();
                            int _arg60 = data.readInt();
                            int _arg61 = data.readInt();
                            String _arg62 = data.readString();
                            String _arg63 = data.readString();
                            String _arg64 = data.readString();
                            int _arg110 = data.readInt();
                            int _arg111 = data.readInt();
                            data.enforceNoDataAvail();
                            iccIOForApp(_arg55, _arg56, _arg57, _arg58, _arg59, _arg60, _arg61, _arg62, _arg63, _arg64, _arg110, _arg111);
                            reply.writeNoException();
                            return true;
                        case 28:
                            int _arg65 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result18 = getIccAppType(_arg65);
                            reply.writeNoException();
                            reply.writeInt(_result18);
                            return true;
                        case 29:
                            boolean _arg66 = data.readBoolean();
                            Messenger _arg67 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg68 = data.readInt();
                            int _arg69 = data.readInt();
                            data.enforceNoDataAvail();
                            setEmergencyOnly(_arg66, _arg67, _arg68, _arg69);
                            reply.writeNoException();
                            return true;
                        case 30:
                            int _arg70 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result19 = getIccIdFromIccStatus(_arg70);
                            reply.writeNoException();
                            reply.writeString(_result19);
                            return true;
                        case 31:
                            int _arg71 = data.readInt();
                            int _arg72 = data.readInt();
                            data.enforceNoDataAvail();
                            requestDCTrafficClass(_arg71, _arg72);
                            reply.writeNoException();
                            return true;
                        case 32:
                            int _arg73 = data.readInt();
                            data.enforceNoDataAvail();
                            requestReattach(_arg73);
                            reply.writeNoException();
                            return true;
                        case 33:
                            boolean _arg74 = data.readBoolean();
                            int _arg75 = data.readInt();
                            data.enforceNoDataAvail();
                            requestSetSinglePDNByNetwork(_arg74, _arg75);
                            reply.writeNoException();
                            return true;
                        case 34:
                            boolean _arg76 = data.readBoolean();
                            int _arg77 = data.readInt();
                            data.enforceNoDataAvail();
                            setLteEnabled(_arg76, _arg77);
                            reply.writeNoException();
                            return true;
                        case 35:
                            boolean _arg78 = data.readBoolean();
                            int _arg79 = data.readInt();
                            data.enforceNoDataAvail();
                            attachDataConn(_arg78, _arg79);
                            reply.writeNoException();
                            return true;
                        case 36:
                            String _arg80 = data.readString();
                            boolean _arg81 = data.readBoolean();
                            Messenger _arg82 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg83 = data.readInt();
                            int _arg84 = data.readInt();
                            data.enforceNoDataAvail();
                            setFacilityLockByUser(_arg80, _arg81, _arg82, _arg83, _arg84);
                            reply.writeNoException();
                            return true;
                        case 37:
                            String _arg85 = data.readString();
                            int _arg86 = data.readInt();
                            data.enforceNoDataAvail();
                            updateRealEccList(_arg85, _arg86);
                            reply.writeNoException();
                            return true;
                        case 38:
                            Messenger _arg87 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg88 = data.readInt();
                            int _arg89 = data.readInt();
                            data.enforceNoDataAvail();
                            queryCOLR(_arg87, _arg88, _arg89);
                            reply.writeNoException();
                            return true;
                        case 39:
                            Messenger _arg90 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg91 = data.readInt();
                            int _arg92 = data.readInt();
                            data.enforceNoDataAvail();
                            queryCOLP(_arg90, _arg91, _arg92);
                            reply.writeNoException();
                            return true;
                        case 40:
                            String _arg93 = data.readString();
                            int _arg94 = data.readInt();
                            data.enforceNoDataAvail();
                            updateOperatorName(_arg93, _arg94);
                            reply.writeNoException();
                            return true;
                        case 41:
                            String _arg95 = data.readString();
                            String _arg96 = data.readString();
                            String _arg97 = data.readString();
                            Messenger _arg98 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg99 = data.readInt();
                            int _arg100 = data.readInt();
                            data.enforceNoDataAvail();
                            setXcapIPAddress(_arg95, _arg96, _arg97, _arg98, _arg99, _arg100);
                            reply.writeNoException();
                            return true;
                        case 42:
                            int _arg101 = data.readInt();
                            Messenger _arg102 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg103 = data.readInt();
                            int _arg104 = data.readInt();
                            data.enforceNoDataAvail();
                            updateCLIP(_arg101, _arg102, _arg103, _arg104);
                            reply.writeNoException();
                            return true;
                        case 43:
                            int _arg105 = data.readInt();
                            Messenger _arg106 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg107 = data.readInt();
                            int _arg108 = data.readInt();
                            data.enforceNoDataAvail();
                            setTPMRState(_arg105, _arg106, _arg107, _arg108);
                            reply.writeNoException();
                            return true;
                        case 44:
                            Messenger _arg109 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg112 = data.readInt();
                            int _arg113 = data.readInt();
                            data.enforceNoDataAvail();
                            getTPMRState(_arg109, _arg112, _arg113);
                            reply.writeNoException();
                            return true;
                        case 45:
                            Messenger _arg114 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg115 = data.readInt();
                            int _arg116 = data.readInt();
                            data.enforceNoDataAvail();
                            getCNAP(_arg114, _arg115, _arg116);
                            reply.writeNoException();
                            return true;
                        case 46:
                            String _arg117 = data.readString();
                            String _arg118 = data.readString();
                            Messenger _arg119 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg120 = data.readInt();
                            int _arg121 = data.readInt();
                            data.enforceNoDataAvail();
                            setLocationInfo(_arg117, _arg118, _arg119, _arg120, _arg121);
                            reply.writeNoException();
                            return true;
                        case 47:
                            int _arg122 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result20 = getSubsidyLockStatus(_arg122);
                            reply.writeNoException();
                            reply.writeInt(_result20);
                            return true;
                        case 48:
                            int _arg123 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result21 = getActivePdpCount(_arg123);
                            reply.writeNoException();
                            reply.writeInt(_result21);
                            return true;
                        case 49:
                            String _arg124 = data.readString();
                            String _arg125 = data.readString();
                            int _arg126 = data.readInt();
                            Messenger _arg127 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg128 = data.readInt();
                            int _arg129 = data.readInt();
                            data.enforceNoDataAvail();
                            queryFacilityLock(_arg124, _arg125, _arg126, _arg127, _arg128, _arg129);
                            reply.writeNoException();
                            return true;
                        case 50:
                            int _arg130 = data.readInt();
                            data.enforceNoDataAvail();
                            resetModem(_arg130);
                            reply.writeNoException();
                            return true;
                        case 51:
                            String _arg131 = data.readString();
                            Messenger _arg132 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg133 = data.readInt();
                            int _arg134 = data.readInt();
                            data.enforceNoDataAvail();
                            setImsUserAgent(_arg131, _arg132, _arg133, _arg134);
                            reply.writeNoException();
                            return true;
                        case 52:
                            int _arg135 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result22 = getVoLTEAllowedPLMN(_arg135);
                            reply.writeNoException();
                            reply.writeInt(_result22);
                            return true;
                        case 53:
                            int _arg136 = data.readInt();
                            data.enforceNoDataAvail();
                            queryRootNode(_arg136);
                            reply.writeNoException();
                            return true;
                        case 54:
                            int _arg137 = data.readInt();
                            boolean _arg138 = data.readBoolean();
                            int _arg139 = data.readInt();
                            data.enforceNoDataAvail();
                            setPsDataOff(_arg137, _arg138, _arg139);
                            reply.writeNoException();
                            return true;
                        case 55:
                            int _arg140 = data.readInt();
                            data.enforceNoDataAvail();
                            int _result23 = getSmsBearer(_arg140);
                            reply.writeNoException();
                            reply.writeInt(_result23);
                            return true;
                        case 56:
                            Messenger _arg141 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg142 = data.readInt();
                            int _arg143 = data.readInt();
                            data.enforceNoDataAvail();
                            getLteSpeedAndSignalStrength(_arg141, _arg142, _arg143);
                            reply.writeNoException();
                            return true;
                        case 57:
                            String _arg144 = data.readString();
                            boolean _arg145 = data.readBoolean();
                            String _arg146 = data.readString();
                            int _arg147 = data.readInt();
                            String _arg148 = data.readString();
                            Messenger _arg149 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg150 = data.readInt();
                            int _arg151 = data.readInt();
                            data.enforceNoDataAvail();
                            setFacilityLock(_arg144, _arg145, _arg146, _arg147, _arg148, _arg149, _arg150, _arg151);
                            reply.writeNoException();
                            return true;
                        case 58:
                            Messenger _arg152 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg153 = data.readInt();
                            int _arg154 = data.readInt();
                            int _arg155 = data.readInt();
                            data.enforceNoDataAvail();
                            getSpecialRatcap(_arg152, _arg153, _arg154, _arg155);
                            reply.writeNoException();
                            return true;
                        case 59:
                            int _arg156 = data.readInt();
                            String _arg157 = data.readString();
                            int _arg158 = data.readInt();
                            data.enforceNoDataAvail();
                            setMNOParam(_arg156, _arg157, _arg158);
                            reply.writeNoException();
                            return true;
                        case 60:
                            int _arg159 = data.readInt();
                            String _arg160 = data.readString();
                            int _arg161 = data.readInt();
                            data.enforceNoDataAvail();
                            VowifiNumberControlInfo _result24 = getNumberControl(_arg159, _arg160, _arg161);
                            reply.writeNoException();
                            reply.writeTypedObject(_result24, 1);
                            return true;
                        case 61:
                            int _arg162 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result25 = getPcba(_arg162);
                            reply.writeNoException();
                            reply.writeString(_result25);
                            return true;
                        case 62:
                            int _arg163 = data.readInt();
                            int _arg164 = data.readInt();
                            int _arg165 = data.readInt();
                            int _arg166 = data.readInt();
                            data.enforceNoDataAvail();
                            setSuppServiceFlag(_arg163, _arg164, _arg165, _arg166);
                            reply.writeNoException();
                            return true;
                        case 63:
                            int _arg167 = data.readInt();
                            int _arg168 = data.readInt();
                            int _arg169 = data.readInt();
                            int _arg170 = data.readInt();
                            int _arg171 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result26 = getExceptionEvents(_arg167, _arg168, _arg169, _arg170, _arg171);
                            reply.writeNoException();
                            reply.writeString(_result26);
                            return true;
                        case 64:
                            int _arg172 = data.readInt();
                            data.enforceNoDataAvail();
                            String _result27 = getCpComLogVersion(_arg172);
                            reply.writeNoException();
                            reply.writeString(_result27);
                            return true;
                        case 65:
                            int _arg173 = data.readInt();
                            Message _arg174 = (Message) data.readTypedObject(Message.CREATOR);
                            data.enforceNoDataAvail();
                            iccIOForAllFile(_arg173, _arg174);
                            reply.writeNoException();
                            return true;
                        case 66:
                            int _arg175 = data.readInt();
                            int _arg176 = data.readInt();
                            int _arg177 = data.readInt();
                            data.enforceNoDataAvail();
                            enableNrSwitch(_arg175, _arg176, _arg177);
                            reply.writeNoException();
                            return true;
                        case 67:
                            int _arg178 = data.readInt();
                            Messenger _arg179 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg180 = data.readInt();
                            int _arg181 = data.readInt();
                            data.enforceNoDataAvail();
                            setSA(_arg178, _arg179, _arg180, _arg181);
                            reply.writeNoException();
                            return true;
                        case 68:
                            Messenger _arg182 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg183 = data.readInt();
                            int _arg184 = data.readInt();
                            data.enforceNoDataAvail();
                            getSA(_arg182, _arg183, _arg184);
                            reply.writeNoException();
                            return true;
                        case 69:
                            boolean _arg185 = data.readBoolean();
                            int _arg186 = data.readInt();
                            data.enforceNoDataAvail();
                            setUsbShareStateSwitch(_arg185, _arg186);
                            reply.writeNoException();
                            return true;
                        case 70:
                            int _arg187 = data.readInt();
                            String _arg188 = data.readString();
                            int _arg189 = data.readInt();
                            data.enforceNoDataAvail();
                            setFdnList(_arg187, _arg188, _arg189);
                            reply.writeNoException();
                            return true;
                        case 71:
                            int _arg190 = data.readInt();
                            int _arg191 = data.readInt();
                            data.enforceNoDataAvail();
                            enableSmartNrSwitch(_arg190, _arg191);
                            reply.writeNoException();
                            return true;
                        case 72:
                            int _arg192 = data.readInt();
                            int _arg193 = data.readInt();
                            boolean _arg194 = data.readBoolean();
                            Messenger _arg195 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg196 = data.readInt();
                            int _arg197 = data.readInt();
                            data.enforceNoDataAvail();
                            getBigDataOfNetAndCall(_arg192, _arg193, _arg194, _arg195, _arg196, _arg197);
                            reply.writeNoException();
                            return true;
                        case 73:
                            boolean _arg198 = data.readBoolean();
                            Messenger _arg199 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg200 = data.readInt();
                            int _arg201 = data.readInt();
                            data.enforceNoDataAvail();
                            setSCGAllow(_arg198, _arg199, _arg200, _arg201);
                            reply.writeNoException();
                            return true;
                        case 74:
                            int _arg202 = data.readInt();
                            int _arg203 = data.readInt();
                            int _arg204 = data.readInt();
                            int _arg205 = data.readInt();
                            String _arg206 = data.readString();
                            int _arg207 = data.readInt();
                            int _arg208 = data.readInt();
                            data.enforceNoDataAvail();
                            sendScreenInteractionExtras(_arg202, _arg203, _arg204, _arg205, _arg206, _arg207, _arg208);
                            reply.writeNoException();
                            return true;
                        case 75:
                            Messenger _arg209 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg210 = data.readInt();
                            int _arg211 = data.readInt();
                            data.enforceNoDataAvail();
                            getNsaConnStatus(_arg209, _arg210, _arg211);
                            reply.writeNoException();
                            return true;
                        case 76:
                            String _arg212 = data.readString();
                            int _arg213 = data.readInt();
                            data.enforceNoDataAvail();
                            setSupCardState(_arg212, _arg213);
                            reply.writeNoException();
                            return true;
                        case TRANSACTION_setRadioPowerFallbackWithType /* 77 */:
                            boolean _arg214 = data.readBoolean();
                            int _arg215 = data.readInt();
                            int _arg216 = data.readInt();
                            int _arg217 = data.readInt();
                            data.enforceNoDataAvail();
                            setRadioPowerFallbackWithType(_arg214, _arg215, _arg216, _arg217);
                            reply.writeNoException();
                            return true;
                        case TRANSACTION_getIdentityState /* 78 */:
                            Messenger _arg218 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg219 = data.readInt();
                            int _arg220 = data.readInt();
                            data.enforceNoDataAvail();
                            getIdentityState(_arg218, _arg219, _arg220);
                            reply.writeNoException();
                            return true;
                        case 79:
                            String _arg221 = data.readString();
                            Messenger _arg222 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg223 = data.readInt();
                            int _arg224 = data.readInt();
                            data.enforceNoDataAvail();
                            sendAsynchAtCmd(_arg221, _arg222, _arg223, _arg224);
                            reply.writeNoException();
                            return true;
                        case TRANSACTION_readNvcodeFromMiscdata /* 80 */:
                            Messenger _arg225 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg226 = data.readInt();
                            int _arg227 = data.readInt();
                            data.enforceNoDataAvail();
                            readNvcodeFromMiscdata(_arg225, _arg226, _arg227);
                            reply.writeNoException();
                            return true;
                        case 81:
                            String _arg228 = data.readString();
                            Messenger _arg229 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg230 = data.readInt();
                            int _arg231 = data.readInt();
                            data.enforceNoDataAvail();
                            setNvcodeToMiscdata(_arg228, _arg229, _arg230, _arg231);
                            reply.writeNoException();
                            return true;
                        case TRANSACTION_getNrSpeedAndSignalStrength /* 82 */:
                            Messenger _arg232 = (Messenger) data.readTypedObject(Messenger.CREATOR);
                            int _arg233 = data.readInt();
                            int _arg234 = data.readInt();
                            data.enforceNoDataAvail();
                            getNrSpeedAndSignalStrength(_arg232, _arg233, _arg234);
                            reply.writeNoException();
                            return true;
                        case TRANSACTION_setFastReturnNetwork /* 83 */:
                            String _arg235 = data.readString();
                            int _arg236 = data.readInt();
                            int _arg237 = data.readInt();
                            int _arg238 = data.readInt();
                            int _arg239 = data.readInt();
                            int _arg240 = data.readInt();
                            data.enforceNoDataAvail();
                            setFastReturnNetwork(_arg235, _arg236, _arg237, _arg238, _arg239, _arg240);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IRadioInteractor {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IRadioInteractor.DESCRIPTOR;
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void listenForSlot(int phoneId, IRadioInteractorListener callback, int events, boolean notifyNow) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    _data.writeStrongInterface(callback);
                    _data.writeInt(events);
                    _data.writeBoolean(notifyNow);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int sendAtCmd(String oemReq, String[] oemResp, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(oemReq);
                    _data.writeInt(oemResp.length);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.readStringArray(oemResp);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getSimCapacity(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void enableRauNotify(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public boolean queryHdVoiceState(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public boolean storeSmsToSim(boolean enable, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String querySmsStorageMode(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public boolean requestShutdown(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String iccGetAtr(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void explicitCallTransfer(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getSimLockRemainTimes(int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getSimLockStatus(int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSimPower(String pkgname, boolean enabled, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(pkgname);
                    _data.writeBoolean(enabled);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int setPreferredNetworkType(int networkType, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(networkType);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getRealSimSatus(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int[] getSimlockDummys(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getSimlockWhitelist(int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int updatePlmn(int type, int action, String plmn, int act1, int act2, int act3, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(action);
                    _data.writeString(plmn);
                    _data.writeInt(act1);
                    _data.writeInt(act2);
                    _data.writeInt(act3);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String queryPlmn(int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSimPowerReal(String pkgname, boolean enabled, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(pkgname);
                    _data.writeBoolean(enabled);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getRadioPreference(String key, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(key);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setRadioPreference(String key, String value, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(key);
                    _data.writeString(value);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getPreferredNetworkType(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void enableRadioPowerFallback(boolean enable, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void enableRadioPowerFallbackWithScenarioId(boolean enable, int scenarioId, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(scenarioId);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void forceDetachDataConn(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void iccIOForApp(Messenger messenger, int command, int fileId, String path, int p1, int p2, int p3, String data, String pin2, String aid, int phoneId, int serial) throws Throwable {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(command);
                    try {
                        _data.writeInt(fileId);
                        try {
                            _data.writeString(path);
                            try {
                                _data.writeInt(p1);
                                try {
                                    _data.writeInt(p2);
                                    try {
                                        _data.writeInt(p3);
                                        try {
                                            _data.writeString(data);
                                            try {
                                                _data.writeString(pin2);
                                                try {
                                                    _data.writeString(aid);
                                                    try {
                                                        _data.writeInt(phoneId);
                                                        try {
                                                            _data.writeInt(serial);
                                                            try {
                                                                this.mRemote.transact(27, _data, _reply, 0);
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

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getIccAppType(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(28, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setEmergencyOnly(boolean emergencyOnly, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(emergencyOnly);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(29, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getIccIdFromIccStatus(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(30, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void requestDCTrafficClass(int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(31, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void requestReattach(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(32, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void requestSetSinglePDNByNetwork(boolean isSinglePDN, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(isSinglePDN);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(33, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setLteEnabled(boolean enable, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(34, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void attachDataConn(boolean enable, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(35, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setFacilityLockByUser(String facility, boolean lockState, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(facility);
                    _data.writeBoolean(lockState);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(36, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void updateRealEccList(String realEccList, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(realEccList);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(37, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void queryCOLR(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(38, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void queryCOLP(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(39, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void updateOperatorName(String plmn, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(plmn);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(40, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setXcapIPAddress(String cid, String ipv4Addr, String ipv6Addr, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(cid);
                    _data.writeString(ipv4Addr);
                    _data.writeString(ipv6Addr);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(41, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void updateCLIP(int enable, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(enable);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(42, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setTPMRState(int state, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(state);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(43, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getTPMRState(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(44, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getCNAP(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(45, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setLocationInfo(String longitude, String latitude, Messenger result, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(longitude);
                    _data.writeString(latitude);
                    _data.writeTypedObject(result, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(46, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getSubsidyLockStatus(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(47, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getActivePdpCount(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(48, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void queryFacilityLock(String facility, String password, int serviceClass, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(facility);
                    _data.writeString(password);
                    _data.writeInt(serviceClass);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(49, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void resetModem(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(50, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setImsUserAgent(String sipUserAgent, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(sipUserAgent);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(51, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getVoLTEAllowedPLMN(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(52, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void queryRootNode(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(53, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setPsDataOff(int phoneId, boolean onOff, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    _data.writeBoolean(onOff);
                    _data.writeInt(value);
                    this.mRemote.transact(54, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public int getSmsBearer(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(55, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getLteSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(56, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setFacilityLock(String facility, boolean lockState, String password, int serviceClass, String appId, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(facility);
                    _data.writeBoolean(lockState);
                    _data.writeString(password);
                    _data.writeInt(serviceClass);
                    _data.writeString(appId);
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

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getSpecialRatcap(Messenger messenger, int messageWhat, int value, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(value);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(58, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setMNOParam(int dataLen, String data, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(dataLen);
                    _data.writeString(data);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(59, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public VowifiNumberControlInfo getNumberControl(int type, String number, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(number);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(60, _data, _reply, 0);
                    _reply.readException();
                    VowifiNumberControlInfo _result = (VowifiNumberControlInfo) _reply.readTypedObject(VowifiNumberControlInfo.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getPcba(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(61, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSuppServiceFlag(int mode, int serviceClass, int description, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(mode);
                    _data.writeInt(serviceClass);
                    _data.writeInt(description);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(62, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getExceptionEvents(int eventId, int sceneId, int para3, int para4, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(eventId);
                    _data.writeInt(sceneId);
                    _data.writeInt(para3);
                    _data.writeInt(para4);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(63, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public String getCpComLogVersion(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(64, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void iccIOForAllFile(int phoneId, Message onLoaded) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    _data.writeTypedObject(onLoaded, 0);
                    this.mRemote.transact(65, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void enableNrSwitch(int phoneId, int mode, int enable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    _data.writeInt(mode);
                    _data.writeInt(enable);
                    this.mRemote.transact(66, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSA(int type, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(67, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getSA(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(68, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setUsbShareStateSwitch(boolean switchState, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(switchState);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(69, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setFdnList(int operation, String extendFdnList, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(operation);
                    _data.writeString(extendFdnList);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(70, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void enableSmartNrSwitch(int enable, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(enable);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(71, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getBigDataOfNetAndCall(int appId, int moduleId, boolean ifQuery, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(appId);
                    _data.writeInt(moduleId);
                    _data.writeBoolean(ifQuery);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(72, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSCGAllow(boolean allowSCGadd, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(allowSCGadd);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(73, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void sendScreenInteractionExtras(int functionFlag, int imsCallId, int interactTextAckflag, int eventType, String digits, int duration, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeInt(functionFlag);
                    _data.writeInt(imsCallId);
                    _data.writeInt(interactTextAckflag);
                    _data.writeInt(eventType);
                    _data.writeString(digits);
                    _data.writeInt(duration);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(74, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getNsaConnStatus(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(75, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setSupCardState(String oemReq, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(oemReq);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(76, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setRadioPowerFallbackWithType(boolean enable, int scenarioId, int type, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeBoolean(enable);
                    _data.writeInt(scenarioId);
                    _data.writeInt(type);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(Stub.TRANSACTION_setRadioPowerFallbackWithType, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getIdentityState(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(Stub.TRANSACTION_getIdentityState, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void sendAsynchAtCmd(String oemReq, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(oemReq);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(79, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void readNvcodeFromMiscdata(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(Stub.TRANSACTION_readNvcodeFromMiscdata, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setNvcodeToMiscdata(String nvcode, Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(nvcode);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(81, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void getNrSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeTypedObject(messenger, 0);
                    _data.writeInt(messageWhat);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(Stub.TRANSACTION_getNrSpeedAndSignalStrength, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractor
            public void setFastReturnNetwork(String plmn, int rat, int srchtype, int rerpThreshold, int priority, int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractor.DESCRIPTOR);
                    _data.writeString(plmn);
                    _data.writeInt(rat);
                    _data.writeInt(srchtype);
                    _data.writeInt(rerpThreshold);
                    _data.writeInt(priority);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(Stub.TRANSACTION_setFastReturnNetwork, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
