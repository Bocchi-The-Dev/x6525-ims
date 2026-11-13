package com.android.unisoc.telephony;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import com.android.unisoc.telephony.aidl.IRadioInteractor;
import com.android.unisoc.telephony.numberControl.VowifiNumberControlInfo;
import java.util.function.Supplier;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class RadioInteractor {
    private static String RADIOINTERACTOR_SERVER = "irit";
    private static final Supplier<IRadioInteractor> RADIOINTERACTOR_SUPPLIER = new Supplier() { // from class: com.android.unisoc.telephony.RadioInteractor$$ExternalSyntheticLambda0
        @Override // java.util.function.Supplier
        public final Object get() {
            return IRadioInteractor.Stub.asInterface(ServiceManager.getService(RadioInteractor.RADIOINTERACTOR_SERVER));
        }
    };
    private static final String TAG = "RadioInteractor";
    private Context mContext;

    public RadioInteractor(Context context) {
        this.mContext = context;
    }

    public void listen(RadioInteractorListener radioInteractorListener, int events) {
        listen(radioInteractorListener, events, true);
    }

    public void listen(RadioInteractorListener radioInteractorListener, int events, boolean notifyNow) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.listenForSlot(radioInteractorListener.mPhoneId, radioInteractorListener.mCallback, events, notifyNow);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "listen RemoteException ", e);
        }
    }

    public int sendAtCmd(String oemReq, String[] oemResp, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.sendAtCmd(oemReq, oemResp, phoneId);
            }
            return 0;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "sendAtCmd RemoteException ", e);
            return 0;
        } catch (NullPointerException ex) {
            UtilLog.loge("RadioInteractor", "sendAtCmd NullPointerException ", ex);
            return 0;
        }
    }

    public String getSimCapacity(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSimCapacity(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSimCapacity RemoteException ", e);
            return null;
        }
    }

    public void enableRauNotify(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.enableRauNotify(phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "enableRauNotify RemoteException ", e);
        }
    }

    public String iccGetAtr(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.iccGetAtr(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "iccGetAtr RemoteException ", e);
            return null;
        }
    }

    public boolean queryHdVoiceState(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.queryHdVoiceState(phoneId);
            }
            return false;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryHdVoiceState RemoteException ", e);
            return false;
        }
    }

    public boolean storeSmsToSim(boolean enable, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.storeSmsToSim(enable, phoneId);
            }
            return false;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "storeSmsToSim RemoteException ", e);
            return false;
        }
    }

    public String querySmsStorageMode(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.querySmsStorageMode(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "querySmsStorageMode RemoteException ", e);
            return null;
        }
    }

    public void explicitCallTransfer(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.explicitCallTransfer(phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "explicitCallTransfer RemoteException ", e);
        }
    }

    public void dialVP(String address, String sub_address, int clirMode, Message result, int phoneId) {
    }

    public void codecVP(int type, Bundle param, Message result, int phoneId) {
    }

    public void fallBackVP(Message result, int phoneId) {
    }

    public void sendVPString(String str, Message result, int phoneId) {
    }

    public void controlVPLocalMedia(int datatype, int sw, boolean bReplaceImg, Message result, int phoneId) {
    }

    public void controlIFrame(boolean isIFrame, boolean needIFrame, Message result, int phoneId) {
    }

    public void requestDCTrafficClass(int type, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.requestDCTrafficClass(type, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "requestDCTrafficClass RemoteException ", e);
        }
    }

    public void requestReattach(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.requestReattach(phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "requestReattach RemoteException ", e);
        }
    }

    public void requestSetSinglePDNByNetwork(boolean isSinglePDN, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.requestSetSinglePDNByNetwork(isSinglePDN, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "requestSetSinglePDNByNetwork RemoteException ", e);
        }
    }

    public void setLteEnabled(boolean enable, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setLteEnabled(enable, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setLteEnabled RemoteException ", e);
        }
    }

    public void attachDataConn(boolean enable, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.attachDataConn(enable, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "attachDataConn RemoteException ", e);
        }
    }

    public void forceDetachDataConn(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.forceDetachDataConn(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "forceDetachDataConn RemoteException ", e);
        }
    }

    public boolean requestShutdown(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.requestShutdown(phoneId);
            }
            return false;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "requestShutdown RemoteException ", e);
            return false;
        }
    }

    public int getSimLockRemainTimes(int type, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSimLockRemainTimes(type, phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSimLockRemainTimes RemoteException ", e);
            return -1;
        }
    }

    public int getSimLockStatus(int type, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSimLockStatus(type, phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSimLockStatus RemoteException ", e);
            return -1;
        }
    }

    public void setFacilityLockByUser(String facility, boolean lockState, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setFacilityLockByUser(facility, lockState, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setFacilityLockByUser RemoteException ", e);
        }
    }

    public void setFacilityLock(String facility, boolean lockState, String password, int serviceClass, String appId, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setFacilityLock(facility, lockState, password, serviceClass, appId, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setFacilityLock RemoteException ", e);
        }
    }

    public void setSimPower(boolean enabled, int phoneId) {
        if (this.mContext != null) {
            try {
                IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
                if (radioInteractor != null) {
                    radioInteractor.setSimPower(this.mContext.getPackageName(), enabled, phoneId);
                }
            } catch (RemoteException e) {
                UtilLog.loge("RadioInteractor", "setSimPower RemoteException ", e);
            }
        }
    }

    public void setSimPowerReal(Boolean enable, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setSimPowerReal(this.mContext.getPackageName(), enable.booleanValue(), phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setSimPowerReal RemoteException ", e);
        }
    }

    public int setPreferredNetworkType(int networkType, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.setPreferredNetworkType(networkType, phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setPreferredNetworkType RemoteException ", e);
            return -1;
        }
    }

    public int getPreferredNetworkType(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getPreferredNetworkType(phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getPreferredNetworkType RemoteException ", e);
            return -1;
        }
    }

    public void updateRealEccList(String realEccList, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.updateRealEccList(realEccList, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "updateRealEccList RemoteException ", e);
        }
    }

    public void queryCOLR(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.queryCOLR(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryCOLR RemoteException ", e);
        }
    }

    public void queryCOLP(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.queryCOLP(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryCOLP RemoteException ", e);
        }
    }

    public void updateOperatorName(String plmn, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.updateOperatorName(plmn, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "updateOperatorName RemoteException ", e);
        }
    }

    public int getRealSimSatus(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getRealSimSatus(phoneId);
            }
            return 0;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getRealSimSatus RemoteException ", e);
            return 0;
        }
    }

    public void setXcapIPAddress(String cid, String ipv4Addr, String ipv6Addr, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setXcapIPAddress(cid, ipv4Addr, ipv6Addr, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setXcapIPAddress RemoteException ", e);
        }
    }

    public int[] getSimlockDummys(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSimlockDummys(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSimlockDummys RemoteException ", e);
            return null;
        }
    }

    public String getSimlockWhitelist(int type, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSimlockWhitelist(type, phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSimlockWhitelist RemoteException ", e);
            return null;
        }
    }

    public void updateCLIP(int enable, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.updateCLIP(enable, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "updateCLIP RemoteException ", e);
        }
    }

    public void setTPMRState(int state, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setTPMRState(state, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setTPMRState RemoteException ", e);
        }
    }

    public void getTPMRState(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getTPMRState(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getTPMRState RemoteException ", e);
        }
    }

    public int updatePlmn(int phoneId, int type, int action, String plmn, int act1, int act2, int act3) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.updatePlmn(type, action, plmn, act1, act2, act3, phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "updatePlmn RemoteException ", e);
            return -1;
        }
    }

    public String queryPlmn(int type, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.queryPlmn(type, phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryPlmn RemoteException ", e);
            return null;
        }
    }

    public String getRadioPreference(String key, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getRadioPreference(key, phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getRadioPreference RemoteException ", e);
            return null;
        }
    }

    public void setRadioPreference(String key, String value, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setRadioPreference(key, value, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setRadioPreference RemoteException ", e);
        }
    }

    public void enableRadioPowerFallback(boolean enable, int phoneId) {
        if (!SystemProperties.getBoolean("ro.vendor.radio.fallback.enable", false)) {
            return;
        }
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.enableRadioPowerFallback(enable, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "enableRadioPowerFallback RemoteException ", e);
        }
    }

    public void enableRadioPowerFallbackWithScenarioId(boolean enable, int scenarioId, int phoneId) {
        if (!SystemProperties.getBoolean("ro.vendor.radio.fallback.enable", false)) {
            return;
        }
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.enableRadioPowerFallbackWithScenarioId(enable, scenarioId, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "enableRadioPowerFallbackWithScenarioId RemoteException ", e);
        }
    }

    public void getCNAP(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getCNAP(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getCNAP RemoteException ", e);
        }
    }

    public void setLocationInfo(String longitude, String latitude, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setLocationInfo(longitude, latitude, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setLocationInfo RemoteException ", e);
        }
    }

    public void setEmergencyOnly(boolean emergencyOnly, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setEmergencyOnly(emergencyOnly, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setEmergencyOnly RemoteException ", e);
        }
    }

    public int getSubsidyLockStatus(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSubsidyLockStatus(phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSubsidyLockStatus RemoteException ", e);
            return -1;
        }
    }

    public void iccIOForApp(Messenger messenger, int command, int fileId, String path, int p1, int p2, int p3, String data, String pin2, String aid, int phoneId, int serial) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.iccIOForApp(messenger, command, fileId, path, p1, p2, p3, data, pin2, aid, phoneId, serial);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "iccIOForApp RemoteException ", e);
        }
    }

    public int getIccAppType(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getIccAppType(phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getIccAppType RemoteException ", e);
            return -1;
        }
    }

    public String getIccIdFromIccStatus(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getIccIdFromIccStatus(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getIccIdFromIccStatus RemoteException ", e);
            return null;
        }
    }

    public int getActivePdpCount(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getActivePdpCount(phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getActivePdpCount RemoteException ", e);
            return -1;
        }
    }

    public void queryFacilityLock(String facility, String password, int serviceClass, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.queryFacilityLock(facility, password, serviceClass, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryFacilityLock RemoteException ", e);
        }
    }

    public void setImsUserAgent(String sipUserAgent, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setImsUserAgent(sipUserAgent, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setImsUserAgent RemoteException ", e);
        }
    }

    public void resetModem(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.resetModem(phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "resetModem RemoteException ", e);
        }
    }

    public int getVoLTEAllowedPLMN(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getVoLTEAllowedPLMN(phoneId);
            }
            return -1;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getVoLTEAllowedPLMN RemoteException ", e);
            return -1;
        }
    }

    public void queryRootNode(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.queryRootNode(phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "queryRootNode RemoteException ", e);
        }
    }

    public void setPsDataOff(int phoneId, boolean onOff, int value) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setPsDataOff(phoneId, onOff, value);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setPsDataOff RemoteException ", e);
        }
    }

    public void getLteSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getLteSpeedAndSignalStrength(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getLteSpeedAndSignalStrength RemoteException ", e);
        }
    }

    public int getSmsBearer(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getSmsBearer(phoneId);
            }
            return 0;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSmsBearer RemoteException ", e);
            return 0;
        }
    }

    public void getSpecialRatcap(Messenger messenger, int messageWhat, int value, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getSpecialRatcap(messenger, messageWhat, value, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSpecialRatcap RemoteException ", e);
        }
    }

    public void setMNOParam(int dataLen, String data, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setMNOParam(dataLen, data, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setMNOParam RemoteException ", e);
        }
    }

    public VowifiNumberControlInfo getNumberControl(int type, String number, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getNumberControl(type, number, phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getNumberControl RemoteException ", e);
            return null;
        }
    }

    public String getPcba(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getPcba(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getPcba RemoteException ", e);
            return null;
        }
    }

    public void setSuppServiceFlag(int mode, int serviceClass, int description, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setSuppServiceFlag(mode, serviceClass, description, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setSuppServiceFlag RemoteException ", e);
        }
    }

    public String getExceptionEvents(int eventId, int sceneId, int para3, int para4, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getExceptionEvents(eventId, sceneId, para3, para4, phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getExceptionEvents RemoteException ", e);
            return null;
        }
    }

    public String getCpComLogVersion(int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                return radioInteractor.getCpComLogVersion(phoneId);
            }
            return null;
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getCpComLogVersion RemoteException ", e);
            return null;
        }
    }

    public void iccIOForAllFile(int phoneId, Message onLoaded) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.iccIOForAllFile(phoneId, onLoaded);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "iccIOForAllFile RemoteException ", e);
        }
    }

    public void enableNrSwitch(int phoneId, int mode, int enable) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.enableNrSwitch(phoneId, mode, enable);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "enableNrSwitch RemoteException ", e);
        }
    }

    public void setSA(int type, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setSA(type, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setSA RemoteException ", e);
        }
    }

    public void getSA(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getSA(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getSA RemoteException ", e);
        }
    }

    public void setUsbShareStateSwitch(boolean switchState, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setUsbShareStateSwitch(switchState, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setUsbShareStateSwitch RemoteException ", e);
        }
    }

    public void setFdnList(int operation, String extendFdnList, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setFdnList(operation, extendFdnList, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setFdnList RemoteException ", e);
        }
    }

    public void enableSmartNrSwitch(int enable, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.enableSmartNrSwitch(enable, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "enableSmartNrSwitch RemoteException ", e);
        }
    }

    public void getBigDataOfNetAndCall(int appId, int moduleId, boolean ifQuery, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getBigDataOfNetAndCall(appId, moduleId, ifQuery, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getBigDataOfNetAndCall RemoteException ", e);
        }
    }

    public void setSCGAllow(boolean allowSCGadd, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setSCGAllow(allowSCGadd, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setSCGAllow RemoteException ", e);
        }
    }

    public void sendScreenInteractionExtras(int functionFlag, int imsCallId, int interactTextAckflag, int eventType, String digits, int duration, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.sendScreenInteractionExtras(functionFlag, imsCallId, interactTextAckflag, eventType, digits, duration, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "sendScreenInteractionExtras RemoteException ", e);
        }
    }

    public void getNsaConnStatus(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getNsaConnStatus(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getNsaConnStatus RemoteException ", e);
        }
    }

    public void setSupCardState(String oemReq, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setSupCardState(oemReq, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setSupCardState RemoteException ", e);
        }
    }

    public void setRadioPowerFallbackWithType(boolean enable, int scenarioId, int type, int phoneId) {
        if (!SystemProperties.getBoolean("ro.vendor.radio.fallback.enable", false)) {
            return;
        }
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setRadioPowerFallbackWithType(enable, scenarioId, type, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setRadioPowerFallbackWithType RemoteException ", e);
        }
    }

    public void getIdentityState(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getIdentityState(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getIdentityState RemoteException ", e);
        }
    }

    public void sendAsynchAtCmd(String oemReq, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.sendAsynchAtCmd(oemReq, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "sendAsynchAtCmd RemoteException ", e);
        }
    }

    public void readNvcodeFromMiscdata(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.readNvcodeFromMiscdata(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "readNvcodeFromMiscdata RemoteException ", e);
        }
    }

    public void setNvcodeToMiscdata(String nvcode, Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setNvcodeToMiscdata(nvcode, messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setNvcodeToMiscdata RemoteException ", e);
        }
    }

    public void getNrSpeedAndSignalStrength(Messenger messenger, int messageWhat, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.getNrSpeedAndSignalStrength(messenger, messageWhat, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "getNrSpeedAndSignalStrength RemoteException ", e);
        }
    }

    public void setFastReturnNetwork(String plmn, int rat, int srchtype, int rerpThreshold, int priority, int phoneId) {
        try {
            IRadioInteractor radioInteractor = RADIOINTERACTOR_SUPPLIER.get();
            if (radioInteractor != null) {
                radioInteractor.setFastReturnNetwork(plmn, rat, srchtype, rerpThreshold, priority, phoneId);
            }
        } catch (RemoteException e) {
            UtilLog.loge("RadioInteractor", "setFastReturnNetwork RemoteException ", e);
        }
    }
}
