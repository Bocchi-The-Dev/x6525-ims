package com.spreadtrum.ims;

import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Uri;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.PhoneNumberUtils;
import android.telephony.Rlog;
import android.telephony.ServiceState;
import android.telephony.data.DataProfile;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.telephony.ims.SipMessage;
import android.telephony.ims.feature.RcsFeature;
import com.android.internal.telephony.HalVersion;
import com.android.internal.telephony.UUSInfo;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import vendor.sprd.hardware.radio.ims.V1_0.IImsRadio;
import vendor.unisoc.hardware.radio.ims.CallForwardInfoUri;
import vendor.unisoc.hardware.radio.ims.CdmaSmsMessage;
import vendor.unisoc.hardware.radio.ims.DataProfileInfoExt;
import vendor.unisoc.hardware.radio.ims.Dial;
import vendor.unisoc.hardware.radio.ims.GsmSmsMessage;
import vendor.unisoc.hardware.radio.ims.ImsCallExtInfo;
import vendor.unisoc.hardware.radio.ims.ImsNetworkInfo;
import vendor.unisoc.hardware.radio.ims.ImsSmsMessage;
import vendor.unisoc.hardware.radio.ims.LinkAddressExt;
import vendor.unisoc.hardware.radio.ims.OsAppIdExt;
import vendor.unisoc.hardware.radio.ims.RcsSipMessage;
import vendor.unisoc.hardware.radio.ims.SliceInfoExt;
import vendor.unisoc.hardware.radio.ims.TrafficDescriptorExt;
import vendor.unisoc.hardware.radio.ims.UceCapabilitiesInfo;
import vendor.unisoc.hardware.radio.ims.UusInfo;
import vendor.unisoc.hardware.radio.ims.VideoPhoneDial;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsRadioServiceProxy {
    static final String TAG = "ImsRadioServiceProxy";
    boolean mIsAidl;
    HalVersion mHalVersion = ImsRadioInterface.IMS_RADIO_HAL_VERSION_UNKNOWN;
    volatile IImsRadio mRadioProxy = null;
    private volatile vendor.unisoc.hardware.radio.ims.IImsRadio mAidlProxy = null;

    public boolean isAidl() {
        return this.mIsAidl;
    }

    public void setHidl(HalVersion halVersion, IImsRadio imsRadio) {
        this.mHalVersion = halVersion;
        this.mRadioProxy = imsRadio;
        this.mIsAidl = false;
        Rlog.d(TAG, "HIDL initialized");
    }

    public IImsRadio getHidl() {
        return this.mRadioProxy;
    }

    public HalVersion setAidl(HalVersion halVersion, vendor.unisoc.hardware.radio.ims.IImsRadio imsRadio) {
        HalVersion version = halVersion;
        try {
            version = ImsRadioInterface.getServiceHalVersion(imsRadio.getInterfaceVersion());
        } catch (RemoteException e) {
            Rlog.e(TAG, "setAidl: " + e);
        }
        this.mHalVersion = version;
        this.mAidlProxy = imsRadio;
        this.mIsAidl = true;
        Rlog.d(TAG, "AIDL initialized mHalVersion=" + this.mHalVersion);
        return this.mHalVersion;
    }

    public vendor.unisoc.hardware.radio.ims.IImsRadio getAidl() {
        return this.mAidlProxy;
    }

    public void clear() {
        this.mHalVersion = ImsRadioInterface.IMS_RADIO_HAL_VERSION_UNKNOWN;
        if (isAidl()) {
            this.mAidlProxy = null;
        } else {
            this.mRadioProxy = null;
        }
    }

    public boolean isEmpty() {
        return this.mRadioProxy == null && this.mAidlProxy == null;
    }

    public void responseAcknowledgement() throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.responseAcknowledgement();
        } else {
            this.mRadioProxy.responseAcknowledgement();
        }
    }

    public void getImsRegistrationState(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsRegistrationState(serial);
        } else {
            this.mRadioProxy.getImsRegistrationState(serial);
        }
    }

    public void setBarringPassword(int serial, String facility, String oldPwd, String newPwd) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setBarringPassword(serial, facility, oldPwd, newPwd);
        } else {
            this.mRadioProxy.setBarringPassword(serial, facility, oldPwd, newPwd);
        }
    }

    public void dial(int serial, String address, int clirMode, UUSInfo uusInfo) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            Dial dialInfo = new Dial();
            dialInfo.address = convertNullToEmptyString(address);
            dialInfo.clir = clirMode;
            if (uusInfo != null) {
                UusInfo info = new UusInfo();
                info.uusType = uusInfo.getType();
                info.uusDcs = uusInfo.getDcs();
                info.uusData = new String(uusInfo.getUserData());
                dialInfo.uusInfo = new UusInfo[]{info};
            } else {
                dialInfo.uusInfo = new UusInfo[0];
            }
            this.mAidlProxy.dial(serial, dialInfo);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.Dial dialInfo2 = new vendor.sprd.hardware.radio.ims.V1_0.Dial();
        dialInfo2.address = convertNullToEmptyString(address);
        dialInfo2.clir = clirMode;
        if (uusInfo != null) {
            vendor.sprd.hardware.radio.ims.V1_0.UusInfo info2 = new vendor.sprd.hardware.radio.ims.V1_0.UusInfo();
            info2.uusType = uusInfo.getType();
            info2.uusDcs = uusInfo.getDcs();
            info2.uusData = new String(uusInfo.getUserData());
            dialInfo2.uusInfo.add(info2);
        }
        this.mRadioProxy.dial(serial, dialInfo2);
    }

    public void emergencyDial(int serial, String address, int categories, List<String> emergencyUrns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting, int clirMode, UUSInfo uusInfo) throws RemoteException {
        String[] ret;
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            Dial dialInfo = new Dial();
            dialInfo.address = convertNullToEmptyString(address);
            dialInfo.clir = clirMode;
            if (uusInfo != null) {
                UusInfo info = new UusInfo();
                info.uusType = uusInfo.getType();
                info.uusDcs = uusInfo.getDcs();
                info.uusData = new String(uusInfo.getUserData());
                dialInfo.uusInfo = new UusInfo[]{info};
            } else {
                dialInfo.uusInfo = new UusInfo[0];
            }
            if (emergencyUrns != null) {
                String[] ret2 = new String[emergencyUrns.size()];
                for (int i = 0; i < emergencyUrns.size(); i++) {
                    ret2[i] = emergencyUrns.get(i);
                }
                ret = ret2;
            } else {
                String[] ret3 = new String[0];
                ret = ret3;
            }
            this.mAidlProxy.emergencyDial(serial, dialInfo, categories, ret, routing, hasKnownUserIntentEmergency, isTesting);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.Dial dialInfo2 = new vendor.sprd.hardware.radio.ims.V1_0.Dial();
        dialInfo2.address = convertNullToEmptyString(address);
        dialInfo2.clir = clirMode;
        if (uusInfo != null) {
            vendor.sprd.hardware.radio.ims.V1_0.UusInfo info2 = new vendor.sprd.hardware.radio.ims.V1_0.UusInfo();
            info2.uusType = uusInfo.getType();
            info2.uusDcs = uusInfo.getDcs();
            info2.uusData = new String(uusInfo.getUserData());
            dialInfo2.uusInfo.add(info2);
        }
        this.mRadioProxy.emergencyDial(serial, dialInfo2, categories, emergencyUrns != null ? new ArrayList<>(emergencyUrns) : new ArrayList<>(), routing, hasKnownUserIntentEmergency, isTesting);
    }

    public void hangupWaitingOrBackground(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.hangupWaitingOrBackground(serial);
        } else {
            this.mRadioProxy.hangupWaitingOrBackground(serial);
        }
    }

    public void hangupForegroundResumeBackground(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.hangupForegroundResumeBackground(serial);
        } else {
            this.mRadioProxy.hangupForegroundResumeBackground(serial);
        }
    }

    public void hangup(int serial, int gsmIndex) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.hangup(serial, gsmIndex);
        } else {
            this.mRadioProxy.hangup(serial, gsmIndex);
        }
    }

    public void switchWaitingOrHoldingAndActive(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.switchWaitingOrHoldingAndActive(serial);
        } else {
            this.mRadioProxy.switchWaitingOrHoldingAndActive(serial);
        }
    }

    public void conference(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.conference(serial);
        } else {
            this.mRadioProxy.conference(serial);
        }
    }

    public void acceptCall(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.acceptCall(serial);
        } else {
            this.mRadioProxy.acceptCall(serial);
        }
    }

    public void rejectCall(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.rejectCall(serial);
        } else {
            this.mRadioProxy.rejectCall(serial);
        }
    }

    public void explicitCallTransfer(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.explicitCallTransfer(serial);
        } else {
            this.mRadioProxy.explicitCallTransfer(serial);
        }
    }

    public void getLastCallFailCause(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getLastCallFailCause(serial);
        } else {
            this.mRadioProxy.getLastCallFailCause(serial);
        }
    }

    public void setMute(int serial, boolean enableMute) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setMute(serial, enableMute);
        } else {
            this.mRadioProxy.setMute(serial, enableMute);
        }
    }

    public void sendDtmf(int serial, String s) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.sendDtmf(serial, s + "");
        } else {
            this.mRadioProxy.sendDtmf(serial, s + "");
        }
    }

    public void startDtmf(int serial, String s) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.startDtmf(serial, s + "");
        } else {
            this.mRadioProxy.startDtmf(serial, s + "");
        }
    }

    public void stopDtmf(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.stopDtmf(serial);
        } else {
            this.mRadioProxy.stopDtmf(serial);
        }
    }

    public void getClir(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getClir(serial);
        } else {
            this.mRadioProxy.getClir(serial);
        }
    }

    public void setClir(int serial, int clirMode) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setClir(serial, clirMode);
        } else {
            this.mRadioProxy.setClir(serial, clirMode);
        }
    }

    public void getCallWaiting(int serial, int serviceClass) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getCallWaiting(serial, serviceClass);
        } else {
            this.mRadioProxy.getCallWaiting(serial, serviceClass);
        }
    }

    public void setCallWaiting(int serial, boolean enable, int serviceClass) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setCallWaiting(serial, enable, serviceClass);
        } else {
            this.mRadioProxy.setCallWaiting(serial, enable, serviceClass);
        }
    }

    public void getClip(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getClip(serial);
        } else {
            this.mRadioProxy.getClip(serial);
        }
    }

    public void queryColp(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.queryColp(serial);
        } else {
            this.mRadioProxy.queryColp(serial);
        }
    }

    public void queryColr(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.queryColr(serial);
        } else {
            this.mRadioProxy.queryColr(serial);
        }
    }

    public void getFacilityLockForApp(int serial, String facility, String password, int serviceClass, String appId) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getFacilityLockForApp(serial, facility, password, serviceClass, appId);
        } else {
            this.mRadioProxy.getFacilityLockForApp(serial, facility, password, serviceClass, appId);
        }
    }

    public void setFacilityLockForApp(int serial, String facility, boolean lockState, String password, int serviceClass, String appId) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setFacilityLockForApp(serial, facility, lockState, password, serviceClass, appId);
        } else {
            this.mRadioProxy.setFacilityLockForApp(serial, facility, lockState, password, serviceClass, appId);
        }
    }

    public void sendUssd(int serial, String ussdString) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.sendUssd(serial, ussdString);
        } else {
            this.mRadioProxy.sendUssd(serial, ussdString);
        }
    }

    public void videoPhoneDial(int serial, String address, String sub_address, int clirMode) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            VideoPhoneDial vpDial = new VideoPhoneDial();
            vpDial.address = convertNullToEmptyString(address);
            vpDial.subAddress = convertNullToEmptyString(sub_address);
            vpDial.clir = clirMode;
            this.mAidlProxy.videoPhoneDial(serial, vpDial);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.VideoPhoneDial vpDial2 = new vendor.sprd.hardware.radio.ims.V1_0.VideoPhoneDial();
        vpDial2.address = convertNullToEmptyString(address);
        vpDial2.subAddress = convertNullToEmptyString(sub_address);
        vpDial2.clir = clirMode;
        this.mRadioProxy.videoPhoneDial(serial, vpDial2);
    }

    public void getImsCurrentCalls(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsCurrentCalls(serial);
        } else {
            this.mRadioProxy.getImsCurrentCalls(serial);
        }
    }

    public void setImsVoiceCallAvailability(int serial, int state) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setImsVoiceCallAvailability(serial, state);
        } else {
            this.mRadioProxy.setImsVoiceCallAvailability(serial, state);
        }
    }

    public void getImsVoiceCallAvailability(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsVoiceCallAvailability(serial);
        } else {
            this.mRadioProxy.getImsVoiceCallAvailability(serial);
        }
    }

    public void initISIM(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.initISIM(serial);
        } else {
            this.mRadioProxy.initISIM(serial);
        }
    }

    public void requestVolteCallMediaChange(int serial, int callId, int action) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.requestVolteCallMediaChange(serial, callId, action);
        } else {
            this.mRadioProxy.requestVolteCallMediaChange(serial, callId, action);
        }
    }

    public void responseVolteCallMediaChange(int serial, int callId, boolean isAccept, Message response) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        int mediaRequest = 1000;
        if (response != null) {
            mediaRequest = response.arg1;
        }
        if (isAidl()) {
            this.mAidlProxy.responseVolteCallMediaChange(serial, callId, isAccept, mediaRequest);
        } else {
            this.mRadioProxy.responseVolteCallMediaChange(serial, callId, isAccept, mediaRequest);
        }
    }

    public void setImsSmscAddress(int serial, String smsc) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setImsSmscAddress(serial, smsc);
        } else {
            this.mRadioProxy.setImsSmscAddress(serial, smsc);
        }
    }

    public void volteCallFallBackToVoice(int serial, int callId) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.volteCallFallBackToVoice(serial, callId);
        } else {
            this.mRadioProxy.volteCallFallBackToVoice(serial, callId);
        }
    }

    public void ImsInitialGroupCall(int serial, String numbers) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsInitialGroupCall(serial, numbers);
        } else {
            this.mRadioProxy.ImsInitialGroupCall(serial, numbers);
        }
    }

    public void ImsAddGroupCall(int serial, String numbers) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsAddGroupCall(serial, numbers);
        } else {
            this.mRadioProxy.ImsAddGroupCall(serial, numbers);
        }
    }

    public void setCallForwardUri(int serial, int action, int cfReason, int serviceClass, String number, int timeSeconds, String ruleSet) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            CallForwardInfoUri info = new CallForwardInfoUri();
            info.status = action;
            info.reason = cfReason;
            if (number != null && PhoneNumberUtils.isUriNumber(number)) {
                info.numberType = 1;
            } else {
                info.numberType = 2;
            }
            info.ton = PhoneNumberUtils.toaFromString(number);
            info.serviceClass = serviceClass;
            info.number = convertNullToEmptyString(number);
            info.timeSeconds = timeSeconds;
            info.ruleset = convertNullToEmptyString(ruleSet);
            this.mAidlProxy.setCallForwardUri(serial, info);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri info2 = new vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri();
        info2.status = action;
        info2.reason = cfReason;
        if (number != null && PhoneNumberUtils.isUriNumber(number)) {
            info2.numberType = 1;
        } else {
            info2.numberType = 2;
        }
        info2.ton = PhoneNumberUtils.toaFromString(number);
        info2.serviceClass = serviceClass;
        info2.number = convertNullToEmptyString(number);
        info2.timeSeconds = timeSeconds;
        info2.ruleset = convertNullToEmptyString(ruleSet);
        this.mRadioProxy.setCallForwardUri(serial, info2);
    }

    public void getCallForwardStatusUri(int serial, int cfReason, int serviceClass, String number, String ruleSet) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            CallForwardInfoUri info = new CallForwardInfoUri();
            info.reason = cfReason;
            if (number != null && PhoneNumberUtils.isUriNumber(number)) {
                info.numberType = 1;
            } else {
                info.numberType = 2;
            }
            info.ton = PhoneNumberUtils.toaFromString(number);
            info.serviceClass = serviceClass;
            info.number = convertNullToEmptyString(number);
            info.ruleset = convertNullToEmptyString(ruleSet);
            info.status = 2;
            info.timeSeconds = 0;
            this.mAidlProxy.getCallForwardStatusUri(serial, info);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri info2 = new vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri();
        info2.reason = cfReason;
        if (number != null && PhoneNumberUtils.isUriNumber(number)) {
            info2.numberType = 1;
        } else {
            info2.numberType = 2;
        }
        info2.ton = PhoneNumberUtils.toaFromString(number);
        info2.serviceClass = serviceClass;
        info2.number = convertNullToEmptyString(number);
        info2.ruleset = convertNullToEmptyString(ruleSet);
        info2.status = 2;
        info2.timeSeconds = 0;
        this.mRadioProxy.getCallForwardStatusUri(serial, info2);
    }

    public void enableIms(int serial, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.enableIms(serial, enable);
        } else {
            this.mRadioProxy.enableIms(serial, enable);
        }
    }

    public void getImsBearerState(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsBearerState(serial);
        } else {
            this.mRadioProxy.getImsBearerState(serial);
        }
    }

    public void notifyVoWifiEnable(int serial, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyVoWifiEnable(serial, enable);
        } else {
            this.mRadioProxy.notifyVoWifiEnable(serial, enable);
        }
    }

    public void notifyVoWifiCallStateChanged(int serial, boolean incall) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyVoWifiCallStateChanged(serial, incall);
        } else {
            this.mRadioProxy.notifyVoWifiCallStateChanged(serial, incall);
        }
    }

    public void notifyDataRouterUpdate(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyDataRouterUpdate(serial);
        } else {
            this.mRadioProxy.notifyDataRouterUpdate(serial);
        }
    }

    public void ImsHandover(int serial, int type) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsHandover(serial, type);
        } else {
            this.mRadioProxy.ImsHandover(serial, type);
        }
    }

    public void notifyImsHandoverStatusUpdate(int serial, int status) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyImsHandoverStatusUpdate(serial, status);
        } else {
            this.mRadioProxy.notifyImsHandoverStatusUpdate(serial, status);
        }
    }

    public void notifyImsNetworkInfoChanged(int serial, int type, String info) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            ImsNetworkInfo imsNetworkInfo = new ImsNetworkInfo();
            imsNetworkInfo.info = convertNullToEmptyString(info);
            imsNetworkInfo.type = type;
            this.mAidlProxy.notifyImsNetworkInfoChanged(serial, imsNetworkInfo);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo imsNetworkInfo2 = new vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo();
        imsNetworkInfo2.info = convertNullToEmptyString(info);
        imsNetworkInfo2.type = type;
        this.mRadioProxy.notifyImsNetworkInfoChanged(serial, imsNetworkInfo2);
    }

    public void notifyImsCallEnd(int serial, int type) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyImsCallEnd(serial, type);
        } else {
            this.mRadioProxy.notifyImsCallEnd(serial, type);
        }
    }

    public void ImsHoldSingleCall(int serial, int callid, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsHoldSingleCall(serial, callid, enable);
        } else {
            this.mRadioProxy.ImsHoldSingleCall(serial, callid, enable);
        }
    }

    public void ImsMuteSingleCall(int serial, int callid, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsMuteSingleCall(serial, callid, enable);
        } else {
            this.mRadioProxy.ImsMuteSingleCall(serial, callid, enable);
        }
    }

    public void ImsSilenceSingleCall(int serial, int callid, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsSilenceSingleCall(serial, callid, enable);
        } else {
            this.mRadioProxy.ImsSilenceSingleCall(serial, callid, enable);
        }
    }

    public void ImsEnableLocalConference(int serial, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.ImsEnableLocalConference(serial, enable);
        } else {
            this.mRadioProxy.ImsEnableLocalConference(serial, enable);
        }
    }

    public void notifyHandoverCallInfo(int serial, String callInfo) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyHandoverCallInfo(serial, callInfo);
        } else {
            this.mRadioProxy.notifyHandoverCallInfo(serial, callInfo);
        }
    }

    public void setImsPcscfAddress(int serial, String addr) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setImsPcscfAddress(serial, addr);
        } else {
            this.mRadioProxy.setImsPcscfAddress(serial, addr);
        }
    }

    public void getSrvccCapbility(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getSrvccCapbility(serial);
        } else {
            this.mRadioProxy.getSrvccCapbility(serial);
        }
    }

    public void getImsPcscfAddress(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsPcscfAddress(serial);
        } else {
            this.mRadioProxy.getImsPcscfAddress(serial);
        }
    }

    public void getPAU(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getPAU(serial);
        } else {
            this.mRadioProxy.getPAU(serial);
        }
    }

    public void getImsRegAddress(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsRegAddress(serial);
        } else {
            this.mRadioProxy.getImsRegAddress(serial);
        }
    }

    public void updateCLIP(int serial, int enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.updateCLIP(serial, enable);
        } else {
            this.mRadioProxy.updateCLIP(serial, enable);
        }
    }

    public void setVideoResolution(int serial, int resolution) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setVideoResolution(serial, resolution);
        } else {
            this.mRadioProxy.setVideoResolution(serial, resolution);
        }
    }

    public void enableLocalHold(int serial, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.enableLocalHold(serial, enable);
        } else {
            this.mRadioProxy.enableLocalHold(serial, enable);
        }
    }

    public void enableWiFiParamReport(int serial, boolean enable) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.enableWiFiParamReport(serial, enable);
        } else {
            this.mRadioProxy.enableWiFiParamReport(serial, enable);
        }
    }

    public void callMediaChangeRequestTimeOut(int serial, int callId) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.callMediaChangeRequestTimeOut(serial, callId);
        } else {
            this.mRadioProxy.callMediaChangeRequestTimeOut(serial, callId);
        }
    }

    public void getVideoResolution(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getVideoResolution(serial);
        } else {
            this.mRadioProxy.getVideoResolution(serial);
        }
    }

    public void getSpecialRatcap(int serial, int value) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getSpecialRatcap(serial, value);
        } else {
            this.mRadioProxy.getSpecialRatcap(serial, value);
        }
    }

    public void getImsPaniInfo(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsPaniInfo(serial);
        } else {
            this.mRadioProxy.getImsPaniInfo(serial);
        }
    }

    public void setImsRegAddress(int serial, int iPType, String address) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setImsRegAddress(serial, iPType, address);
        } else {
            this.mRadioProxy.setImsRegAddress(serial, iPType, address);
        }
    }

    public void getSmsBearer(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getSmsBearer(serial);
        } else {
            this.mRadioProxy.getSmsBearer(serial);
        }
    }

    public void setSmsBearer(int serial, int type) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setSmsBearer(serial, type);
        } else {
            this.mRadioProxy.setSmsBearer(serial, type);
        }
    }

    public void getVoLTEAllowedPLMN(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getVoLTEAllowedPLMN(serial);
        } else {
            this.mRadioProxy.getVoLTEAllowedPLMN(serial);
        }
    }

    public void holdActiveCall(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.holdActiveCall(serial);
        } else {
            this.mRadioProxy.holdActiveCall(serial);
        }
    }

    public void setPAU(int serial, String pau) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setPAU(serial, pau);
        } else {
            this.mRadioProxy.setPAU(serial, pau);
        }
    }

    public void setRTTEnable(int serial, int state) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setRTTEnable(serial, state);
        } else {
            this.mRadioProxy.setRTTEnable(serial, state);
        }
    }

    public void getRTTAllowedPLMN(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getRTTAllowedPLMN(serial);
        } else {
            this.mRadioProxy.getRTTAllowedPLMN(serial);
        }
    }

    public void dialRTT(int serial, String address, int clirMode, UUSInfo uusInfo) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            Dial dialInfo = new Dial();
            dialInfo.address = convertNullToEmptyString(address);
            dialInfo.clir = clirMode;
            if (uusInfo != null) {
                UusInfo info = new UusInfo();
                info.uusType = uusInfo.getType();
                info.uusDcs = uusInfo.getDcs();
                info.uusData = new String(uusInfo.getUserData());
                dialInfo.uusInfo = new UusInfo[]{info};
            } else {
                dialInfo.uusInfo = new UusInfo[0];
            }
            this.mAidlProxy.dialRTT(serial, dialInfo);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.Dial dialInfo2 = new vendor.sprd.hardware.radio.ims.V1_0.Dial();
        dialInfo2.address = convertNullToEmptyString(address);
        dialInfo2.clir = clirMode;
        if (uusInfo != null) {
            vendor.sprd.hardware.radio.ims.V1_0.UusInfo info2 = new vendor.sprd.hardware.radio.ims.V1_0.UusInfo();
            info2.uusType = uusInfo.getType();
            info2.uusDcs = uusInfo.getDcs();
            info2.uusData = new String(uusInfo.getUserData());
            dialInfo2.uusInfo.add(info2);
        }
        this.mRadioProxy.dialRTT(serial, dialInfo2);
    }

    public void emergencyDialRTT(int serial, String address, int categories, List<String> emergencyUrns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting, int clirMode, UUSInfo uusInfo) throws RemoteException {
        String[] ret;
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            Dial dialInfo = new Dial();
            dialInfo.address = convertNullToEmptyString(address);
            dialInfo.clir = clirMode;
            if (uusInfo != null) {
                UusInfo info = new UusInfo();
                info.uusType = uusInfo.getType();
                info.uusDcs = uusInfo.getDcs();
                info.uusData = new String(uusInfo.getUserData());
                dialInfo.uusInfo = new UusInfo[]{info};
            } else {
                dialInfo.uusInfo = new UusInfo[0];
            }
            if (emergencyUrns != null) {
                String[] ret2 = new String[emergencyUrns.size()];
                for (int i = 0; i < emergencyUrns.size(); i++) {
                    ret2[i] = emergencyUrns.get(i);
                }
                ret = ret2;
            } else {
                String[] ret3 = new String[0];
                ret = ret3;
            }
            this.mAidlProxy.emergencyDialRTT(serial, dialInfo, categories, ret, routing, hasKnownUserIntentEmergency, isTesting);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_0.Dial dialInfo2 = new vendor.sprd.hardware.radio.ims.V1_0.Dial();
        dialInfo2.address = convertNullToEmptyString(address);
        dialInfo2.clir = clirMode;
        if (uusInfo != null) {
            vendor.sprd.hardware.radio.ims.V1_0.UusInfo info2 = new vendor.sprd.hardware.radio.ims.V1_0.UusInfo();
            info2.uusType = uusInfo.getType();
            info2.uusDcs = uusInfo.getDcs();
            info2.uusData = new String(uusInfo.getUserData());
            dialInfo2.uusInfo.add(info2);
        }
        this.mRadioProxy.emergencyDialRTT(serial, dialInfo2, categories, emergencyUrns != null ? new ArrayList<>(emergencyUrns) : new ArrayList<>(), routing, hasKnownUserIntentEmergency, isTesting);
    }

    public void setRTTChannelEnable(int serial, int state) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setRTTChannelEnable(serial, state);
        } else {
            this.mRadioProxy.setRTTChannelEnable(serial, state);
        }
    }

    public void sendRTTMessage(int serial, String msg) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.sendRTTMessage(serial, msg);
        } else {
            this.mRadioProxy.sendRTTMessage(serial, msg);
        }
    }

    public void notifyVoWifiWhiteList(int serial, int type) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.notifyVoWifiWhiteList(serial, type);
        } else {
            this.mRadioProxy.notifyVoWifiWhiteList(serial, type);
        }
    }

    public void getImsStackVersion(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsStackVersion(serial);
        } else {
            this.mRadioProxy.getImsStackVersion(serial);
        }
    }

    public void getImsUserAgent(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsUserAgent(serial);
        } else {
            this.mRadioProxy.getImsUserAgent(serial);
        }
    }

    public void setCarrierImsUserAgent(int serial, String pau) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setCarrierImsUserAgent(serial, pau);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).setCarrierImsUserAgent(serial, pau);
        }
    }

    public void bootstrapAuthentication(int serial, int token, int appType, String nafUrl, byte[] securityProtocol, boolean forceBootStrapping) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.bootstrapAuthentication(serial, token, appType, nafUrl.toString(), securityProtocol, forceBootStrapping);
            return;
        }
        ArrayList<Byte> arrList = new ArrayList<>();
        for (byte b : securityProtocol) {
            arrList.add(Byte.valueOf(b));
        }
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).bootstrapAuthentication(serial, token, appType, nafUrl.toString(), arrList, forceBootStrapping);
    }

    public void setUceCapabilities(int serial, ConcurrentHashMap<Integer, RcsFeature.RcsImsCapabilities> rcsUceCapabilities) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            ArrayList<UceCapabilitiesInfo> uceCapabilitiesInfo = new ArrayList<>();
            for (Map.Entry<Integer, RcsFeature.RcsImsCapabilities> entry : rcsUceCapabilities.entrySet()) {
                UceCapabilitiesInfo uceCapabilities = new UceCapabilitiesInfo();
                uceCapabilities.radioTech = entry.getKey().intValue();
                uceCapabilities.capabilities = entry.getValue().getMask();
                uceCapabilitiesInfo.add(uceCapabilities);
            }
            UceCapabilitiesInfo[] Info = new UceCapabilitiesInfo[uceCapabilitiesInfo.size()];
            for (int i = 0; i < uceCapabilitiesInfo.size(); i++) {
                Info[i] = uceCapabilitiesInfo.get(i);
            }
            this.mAidlProxy.setUceCapabilities(serial, Info);
            return;
        }
        ArrayList<vendor.sprd.hardware.radio.ims.V1_1.UceCapabilitiesInfo> uceCapabilitiesInfo2 = new ArrayList<>();
        for (Map.Entry<Integer, RcsFeature.RcsImsCapabilities> entry2 : rcsUceCapabilities.entrySet()) {
            vendor.sprd.hardware.radio.ims.V1_1.UceCapabilitiesInfo uceCapabilities2 = new vendor.sprd.hardware.radio.ims.V1_1.UceCapabilitiesInfo();
            uceCapabilities2.radioTech = entry2.getKey().intValue();
            uceCapabilities2.capabilities = entry2.getValue().getMask();
            uceCapabilitiesInfo2.add(uceCapabilities2);
        }
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).setUceCapabilities(serial, uceCapabilitiesInfo2);
    }

    public void publishCapabilities(int serial, String pidfXml) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.publishCapabilities(serial, pidfXml);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).publishCapabilities(serial, pidfXml);
        }
    }

    public void subscribeForCapabilities(int serial, Collection<Uri> uris) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            ArrayList<String> urisString = new ArrayList<>();
            Iterator<Uri> it = uris.iterator();
            while (it.hasNext()) {
                urisString.add(it.next().toString());
            }
            String[] ret = new String[urisString.size()];
            for (int i = 0; i < urisString.size(); i++) {
                ret[i] = urisString.get(i);
            }
            this.mAidlProxy.subscribeForCapabilities(serial, ret);
            return;
        }
        ArrayList<String> urisString2 = new ArrayList<>();
        Iterator<Uri> it2 = uris.iterator();
        while (it2.hasNext()) {
            urisString2.add(it2.next().toString());
        }
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).subscribeForCapabilities(serial, urisString2);
    }

    public void sendOptionsCapabilityRequest(int serial, String contactUri, Set<String> myCapabilities) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            ArrayList<String> optionsCapabilities = new ArrayList<>();
            Iterator<String> it = myCapabilities.iterator();
            while (it.hasNext()) {
                optionsCapabilities.add(it.next());
            }
            String[] ret = new String[optionsCapabilities.size()];
            for (int i = 0; i < optionsCapabilities.size(); i++) {
                ret[i] = optionsCapabilities.get(i);
            }
            this.mAidlProxy.sendOptionsCapabilityRequest(serial, contactUri, ret);
            return;
        }
        ArrayList<String> optionsCapabilities2 = new ArrayList<>();
        Iterator<String> it2 = myCapabilities.iterator();
        while (it2.hasNext()) {
            optionsCapabilities2.add(it2.next());
        }
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).sendOptionsCapabilityRequest(serial, contactUri, optionsCapabilities2);
    }

    public void sendSipMessage(int serial, int delegate, SipMessage message) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            RcsSipMessage sipMessage = new RcsSipMessage();
            sipMessage.delegateid = delegate;
            sipMessage.startLine = message.getStartLine();
            sipMessage.headerSection = message.getHeaderSection();
            sipMessage.content = message.getContent();
            sipMessage.viaBranch = message.getViaBranchParameter();
            sipMessage.callId = message.getCallIdParameter();
            this.mAidlProxy.sendSipMessage(serial, sipMessage);
            return;
        }
        vendor.sprd.hardware.radio.ims.V1_1.RcsSipMessage sipMessage2 = new vendor.sprd.hardware.radio.ims.V1_1.RcsSipMessage();
        sipMessage2.delegateid = delegate;
        sipMessage2.startLine = message.getStartLine();
        sipMessage2.headerSection = message.getHeaderSection();
        sipMessage2.content = primitiveArrayToArrayList(message.getContent());
        sipMessage2.viaBranch = message.getViaBranchParameter();
        sipMessage2.callId = message.getCallIdParameter();
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).sendSipMessage(serial, sipMessage2);
    }

    public void updateSipDelegateRegistration(int serial, ArrayList<String> featureTagList) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            String[] ret = new String[featureTagList.size()];
            for (int i = 0; i < featureTagList.size(); i++) {
                ret[i] = featureTagList.get(i);
            }
            this.mAidlProxy.updateSipDelegateRegistration(serial, ret);
            return;
        }
        ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).updateSipDelegateRegistration(serial, featureTagList);
    }

    public void triggerSipDelegateDeregistration(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.triggerSipDelegateDeregistration(serial);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).triggerSipDelegateDeregistration(serial);
        }
    }

    public void triggerFullNetworkRegistration(int serial, int sipCode, String sipReason) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.triggerFullNetworkRegistration(serial, sipCode, sipReason);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).triggerFullNetworkRegistration(serial, sipCode, sipReason);
        }
    }

    public void closeDialog(int serial, String callId) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.closeDialog(serial, callId);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).closeDialog(serial, callId);
        }
    }

    public void setLocalTone(int serial, int pau) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.setLocalTone(serial, pau);
        } else {
            ((vendor.sprd.hardware.radio.ims.V1_1.IImsRadio) this.mRadioProxy).setLocalTone(serial, pau);
        }
    }

    public void getImsEmergencySupport(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getImsEmergencySupport(serial);
        } else {
            Rlog.d(TAG, "getImsEmergencySupport is not implemented in HIDL.");
        }
    }

    public void setupImsDataCall(int serial, int accessNetworkType, DataProfile dataProfileInfo, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed) throws RemoteException {
        String[] dnsesArr;
        if (isEmpty()) {
            return;
        }
        ArrayList<String> addresses = new ArrayList<>();
        ArrayList<String> dnses = new ArrayList<>();
        if (linkProperties != null) {
            for (InetAddress address : linkProperties.getAddresses()) {
                addresses.add(address.getHostAddress());
            }
            dnsesArr = new String[linkProperties.getDnsServers().size()];
            for (int i = 0; i < linkProperties.getDnsServers().size(); i++) {
                dnses.add(linkProperties.getDnsServers().get(i).getHostAddress());
                dnsesArr[i] = linkProperties.getDnsServers().get(i).getHostAddress();
            }
        } else {
            dnsesArr = new String[0];
        }
        if (isAidl()) {
            DataProfile dp = new DataProfile.Builder().setType(dataProfileInfo.getType()).setPreferred(dataProfileInfo.isPreferred()).setTrafficDescriptor(trafficDescriptor).setApnSetting(dataProfileInfo.getApnSetting()).build();
            this.mAidlProxy.setupImsDataCall(serial, accessNetworkType, convertToHalDataProfile(dp), isRoaming, reason, convertToHalLinkProperties(linkProperties), dnsesArr, pduSessionId, convertToHalSliceInfoAidl(sliceInfo), matchAllRuleAllowed);
            return;
        }
        Rlog.d(TAG, "HIDL setupImsDataCall interface has not apply.");
    }

    public void deactivateImsDataCall(int serial, int cid, int reason) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.deactivateImsDataCall(serial, cid, reason);
        } else {
            Rlog.d(TAG, "HIDL deactivateImsDataCall interface has not apply.");
        }
    }

    private static String convertNullToEmptyString(String string) {
        return string != null ? string : "";
    }

    public static DataProfileInfoExt convertToHalDataProfile(DataProfile dp) {
        DataProfileInfoExt dpi = new DataProfileInfoExt();
        dpi.apn = dp.getApn();
        dpi.protocol = dp.getProtocolType();
        dpi.roamingProtocol = dp.getRoamingProtocolType();
        dpi.authType = dp.getAuthType();
        dpi.user = convertNullToEmptyString(dp.getUserName());
        dpi.password = convertNullToEmptyString(dp.getPassword());
        dpi.type = dp.getType();
        dpi.maxConnsTime = dp.getMaxConnectionsTime();
        dpi.maxConns = dp.getMaxConnections();
        dpi.waitTime = dp.getWaitTime();
        dpi.enabled = dp.isEnabled();
        dpi.supportedApnTypesBitmap = dp.getSupportedApnTypesBitmask();
        dpi.bearerBitmap = ServiceState.convertNetworkTypeBitmaskToBearerBitmask(dp.getBearerBitmask()) << 1;
        dpi.mtuV4 = dp.getMtuV4();
        dpi.mtuV6 = dp.getMtuV6();
        dpi.persistent = dp.isPersistent();
        dpi.preferred = dp.isPreferred();
        dpi.alwaysOn = false;
        if (dp.getApnSetting() != null) {
            dpi.alwaysOn = dp.getApnSetting().isAlwaysOn();
        }
        dpi.trafficDescriptor = convertToHalTrafficDescriptorAidl(dp.getTrafficDescriptor());
        dpi.profileId = dpi.persistent ? dp.getProfileId() : -1;
        return dpi;
    }

    public static TrafficDescriptorExt convertToHalTrafficDescriptorAidl(TrafficDescriptor trafficDescriptor) {
        if (trafficDescriptor == null) {
            return new TrafficDescriptorExt();
        }
        TrafficDescriptorExt td = new TrafficDescriptorExt();
        td.dnn = trafficDescriptor.getDataNetworkName();
        if (trafficDescriptor.getOsAppId() == null) {
            td.osAppId = null;
        } else {
            OsAppIdExt osAppId = new OsAppIdExt();
            osAppId.osAppId = trafficDescriptor.getOsAppId();
            td.osAppId = osAppId;
        }
        return td;
    }

    public static LinkAddressExt[] convertToHalLinkProperties(LinkProperties linkProperties) {
        if (linkProperties == null) {
            return new LinkAddressExt[0];
        }
        LinkAddressExt[] addresses = new LinkAddressExt[linkProperties.getAllLinkAddresses().size()];
        for (int i = 0; i < linkProperties.getAllLinkAddresses().size(); i++) {
            LinkAddress la = (LinkAddress) linkProperties.getAllLinkAddresses().get(i);
            LinkAddressExt linkAddress = new LinkAddressExt();
            linkAddress.address = la.getAddress().getHostAddress();
            linkAddress.addressProperties = la.getFlags();
            linkAddress.deprecationTime = la.getDeprecationTime();
            linkAddress.expirationTime = la.getExpirationTime();
            addresses[i] = linkAddress;
        }
        return addresses;
    }

    public static SliceInfoExt convertToHalSliceInfoAidl(NetworkSliceInfo sliceInfo) {
        if (sliceInfo == null) {
            return null;
        }
        SliceInfoExt si = new SliceInfoExt();
        si.sliceServiceType = (byte) sliceInfo.getSliceServiceType();
        si.mappedHplmnSst = (byte) sliceInfo.getMappedHplmnSliceServiceType();
        si.sliceDifferentiator = sliceInfo.getSliceDifferentiator();
        si.mappedHplmnSd = sliceInfo.getMappedHplmnSliceDifferentiator();
        return si;
    }

    public void getDataChannelCapability(int serial) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.getDataChannelCapability(serial);
        } else {
            Rlog.d(TAG, "getDataChannelCapability is not implemented in HIDL.");
        }
    }

    public void sendImsEncryptCallInfo(int serial, ImsCallExtInfo callExtInfo) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.sendImsEncryptCallInfo(serial, callExtInfo);
        } else {
            Rlog.d(TAG, "sendImsEncryptCallInfo is not implemented in HIDL.");
        }
    }

    public void enableExceptionEvents(int serial, boolean enable, String eventList, String scenariaList) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.enableExceptionEvents(serial, enable, eventList, scenariaList);
        } else {
            Rlog.d(TAG, "enableExceptionEvents is not implemented in HIDL.");
        }
    }

    public void sendSms(int serial, int messageRef, String format, String smsc, boolean retry, String pdu) throws RemoteException {
        int retryResult;
        boolean z;
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            ImsSmsMessage msg = new ImsSmsMessage();
            msg.tech = 0;
            if (!retry) {
                retryResult = 0;
            } else {
                retryResult = 1;
            }
            if (((byte) retryResult) < 1) {
                z = false;
            } else {
                z = true;
            }
            msg.retry = z;
            msg.messageRef = messageRef;
            if (pdu != null) {
                msg.gsmMessage = new GsmSmsMessage[]{convertToHalGsmSmsMessageAidl(smsc, pdu)};
                msg.cdmaMessage = new CdmaSmsMessage[0];
            }
            this.mAidlProxy.sendSms(serial, msg);
            return;
        }
        Rlog.d(TAG, "sendImsSms is not implemented in HIDL.");
    }

    public static GsmSmsMessage convertToHalGsmSmsMessageAidl(String smscPdu, String pdu) {
        GsmSmsMessage msg = new GsmSmsMessage();
        msg.smscPdu = convertNullToEmptyString(smscPdu);
        msg.pdu = convertNullToEmptyString(pdu);
        return msg;
    }

    public void acknowledgeSms(int serial, boolean success, int result) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.acknowledgeSms(serial, success, result);
        } else {
            Rlog.d(TAG, "acknowledgeSms is not implemented in HIDL.");
        }
    }

    public void sendCmdAsyncIms(int serial, String cmd) throws RemoteException {
        if (isEmpty()) {
            return;
        }
        if (isAidl()) {
            this.mAidlProxy.sendCmdAsyncIms(serial, cmd);
        } else {
            Rlog.d(TAG, "sendCmdAsyncIms is not implemented in HIDL.");
        }
    }

    public static ArrayList<Byte> primitiveArrayToArrayList(byte[] arr) {
        ArrayList<Byte> arrayList = new ArrayList<>(arr.length);
        for (byte b : arr) {
            arrayList.add(Byte.valueOf(b));
        }
        return arrayList;
    }
}
