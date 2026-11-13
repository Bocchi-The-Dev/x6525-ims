# Interface reference

The AIDL/HIDL surfaces the APK implements or consumes, extracted from the
decompiled sources. `DESCRIPTOR` is the binder interface token; `HASH`/`VER` are
the AIDL stability hash and version (empty for HIDL / older AIDL). Several
interfaces exist once per HAL generation, hence the package column.

| Interface | Package | Methods | Hash | Ver |
|---|---|---:|---|---|
| `IImsRadio` | `vendor.unisoc.hardware.radio.ims` | 327 | `70beebfb650e6191eb01f274476db7462ba8633c` | 2 |
| `IImsRadioResponse` | `vendor.unisoc.hardware.radio.ims` | 321 | `70beebfb650e6191eb01f274476db7462ba8633c` | 2 |
| `IImsRadio` | `vendor.sprd.hardware.radio.ims.V1_0` | 191 | — | — |
| `IImsRadioResponse` | `vendor.sprd.hardware.radio.ims.V1_0` | 187 | — | — |
| `IImsRadioIndication` | `vendor.unisoc.hardware.radio.ims` | 144 | `70beebfb650e6191eb01f274476db7462ba8633c` | 2 |
| `IRadioInteractor` | `com.android.unisoc.telephony.aidl` | 141 | — | — |
| `IImsRadio` | `vendor.sprd.hardware.radio.ims.V1_1` | 129 | — | — |
| `IImsRadioResponse` | `vendor.sprd.hardware.radio.ims.V1_1` | 127 | — | — |
| `IImsServiceEx` | `com.android.ims.internal` | 114 | — | — |
| `IImsRadioIndication` | `vendor.sprd.hardware.radio.ims.V1_0` | 71 | — | — |
| `IImsRadioIndication` | `vendor.sprd.hardware.radio.ims.V1_1` | 64 | — | — |
| `ISrmiManager` | `vendor.unisoc.frameworks.srmi` | 59 | `151b4855369d15ef4d9be5bb9ec3c3559c87a191` | 1 |
| `IRadioInteractorListener` | `com.android.unisoc.telephony.aidl` | 54 | — | — |
| `ISrmiChannel` | `vendor.unisoc.frameworks.srmi` | 50 | `151b4855369d15ef4d9be5bb9ec3c3559c87a191` | 1 |
| `IImsServiceListenerEx` | `com.android.ims.internal` | 26 | — | — |
| `IImsUtListenerEx` | `com.android.ims.internal` | 20 | — | — |
| `IBase` | `android.hidl.base.V1_0` | 19 | — | — |
| `IImsDataChannel` | `com.newcalllib.datachannel.V1_0` | 17 | — | — |
| `ISrmiCallback` | `vendor.unisoc.frameworks.srmi` | 9 | `151b4855369d15ef4d9be5bb9ec3c3559c87a191` | 1 |
| `IImsUtEx` | `com.android.ims.internal` | 7 | — | — |
| `IImsDCObserver` | `com.newcalllib.datachannel.V1_0` | 6 | — | — |
| `IImsDataChannelCallback` | `com.newcalllib.datachannel.V1_0` | 6 | — | — |
| `IImsDataChannelServiceController` | `com.newcalllib.datachannel.V1_0` | 6 | — | — |
| `IImsEventListener` | `com.android.ims.internal` | 6 | — | — |
| `IImsVideoCallParameterCallback` | `com.newcalllib.datachannel.V1_0` | 6 | — | — |
| `IN3AMVideoStateNoitfy` | `com.android.ims.internal` | 6 | — | — |
| `IVoWiFiAvailabilityCallback` | `com.android.ims.internal` | 6 | — | — |
| `IDCSendDataCallback` | `com.newcalllib.datachannel.V1_0` | 4 | — | — |
| `IImsCallParameter` | `com.newcalllib.datachannel.V1_0` | 4 | — | — |
| `IImsDataCallListChangedCallback` | `com.android.ims.internal` | 4 | — | — |
| `IImsEmergencySupportListener` | `com.android.ims.internal` | 4 | — | — |
| `IImsPdnStateListener` | `com.android.ims.internal` | 4 | — | — |
| `IImsRegisterListener` | `com.android.ims.internal` | 4 | — | — |
| `IIwlanAttachActionListener` | `com.android.ims.internal` | 4 | — | — |
| `IIwlanMmsActionListener` | `com.android.ims.internal` | 4 | — | — |
| `IVoWiFiAttachCallback` | `com.android.ims.internal` | 4 | — | — |
| `IWifiIPStateListener` | `com.android.ims.internal` | 4 | — | — |
| `SmsAcknowledgeFailCause$$` | `vendor.unisoc.hardware.radio.ims` | 2 | — | — |

---

## `IBase` — `android.hidl.base.V1_0`

Source: `decompiled/sources/android/hidl/base/V1_0/IBase.java`

* `IHwBinder asBinder();`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `DebugInfo getDebugInfo();`
* `ArrayList<byte[]> getHashChain();`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifySyspropsChanged();`
* `void ping();`
* `void setHALInstrumentation();`
* `boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient);`
* `    return getService("default", retry);`
* `    return getService("default");`
* `        registerService(serviceName);`
* `                debug(fd, options);`
* `                        throw new IllegalArgumentException("Array element is not of the expected length");`
* `                setHALInstrumentation();`
* `                ping();`
* `                notifySyspropsChanged();`

## `IDCSendDataCallback` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IDCSendDataCallback.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IDCSendDataCallback`

* `void onSendDataResult(int i);`
* `        attachInterface(this, IDCSendDataCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                onSendDataResult(_arg0);`

## `IImsCallParameter` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsCallParameter.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsCallParameter`

* `void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback iImsVideoCallParameterCallback, int i, String str);`
* `        attachInterface(this, IImsCallParameter.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                setImsVideoCallParameterCallback(_arg0, _arg1, _arg2);`

## `IImsDCObserver` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsDCObserver.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsDCObserver`

* `void onDataChannelStateChange(ImsDCStatus imsDCStatus, int i);`
* `void onMessage(byte[] bArr, int i);`
* `        attachInterface(this, IImsDCObserver.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                onDataChannelStateChange(_arg0, _arg1);`
* `                onMessage(_arg2, _arg3);`

## `IImsDataCallListChangedCallback` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsDataCallListChangedCallback.java`
Descriptor: `com.android.ims.internal.IImsDataCallListChangedCallback`

* `void onImsDataCallListChanged(int i, List<DataCallResponse> list);`
* `        attachInterface(this, IImsDataCallListChangedCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onImsDataCallListChanged(_arg0, _arg1);`

## `IImsDataChannel` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsDataChannel.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsDataChannel`

* `long bufferedAmount();`
* `void close();`
* `int getDCType();`
* `String getDcLabel();`
* `String getPhoneNumber();`
* `ImsDCStatus getState();`
* `String getStreamId();`
* `String getSubProtocol();`
* `String getTelecomCallId();`
* `void registerObserver(IImsDCObserver iImsDCObserver);`
* `boolean send(byte[] bArr, int i, IDCSendDataCallback iDCSendDataCallback);`
* `void unregisterObserver();`
* `        attachInterface(this, IImsDataChannel.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                registerObserver(_arg0);`
* `                unregisterObserver();`
* `                close();`

## `IImsDataChannelCallback` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsDataChannelCallback.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsDataChannelCallback`

* `void onApplicationDataChannelResponse(IImsDataChannel iImsDataChannel);`
* `void onBootstrapDataChannelResponse(IImsDataChannel iImsDataChannel);`
* `        attachInterface(this, IImsDataChannelCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                onBootstrapDataChannelResponse(_arg0);`
* `                onApplicationDataChannelResponse(_arg1);`

## `IImsDataChannelServiceController` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsDataChannelServiceController.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController`

* `void createImsDataChannel(String[] strArr, String str, int i, String str2, String str3);`
* `void setImsDataChannelCallback(IImsDataChannelCallback iImsDataChannelCallback, int i, String str);`
* `        attachInterface(this, IImsDataChannelServiceController.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                createImsDataChannel(_arg0, _arg1, _arg2, _arg3, _arg4);`
* `                setImsDataChannelCallback(_arg5, _arg6, _arg7);`

## `IImsEmergencySupportListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsEmergencySupportListener.java`
Descriptor: `com.android.ims.internal.IImsEmergencySupportListener`

* `void onImsEmergencySupport(int i, int i2);`
* `        attachInterface(this, IImsEmergencySupportListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onImsEmergencySupport(_arg0, _arg1);`

## `IImsEventListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsEventListener.java`
Descriptor: `com.android.ims.internal.IImsEventListener`

* `void onImsCallEvent(int i);`
* `void onImsRegisterEvent(int i);`
* `        attachInterface(this, IImsEventListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onImsRegisterEvent(_arg0);`
* `                        onImsCallEvent(_arg1);`

## `IImsPdnStateListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsPdnStateListener.java`
Descriptor: `com.android.ims.internal.IImsPdnStateListener`

* `void imsPdnStateChange(int i);`
* `        attachInterface(this, IImsPdnStateListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        imsPdnStateChange(_arg0);`

## `IImsRadio` — `vendor.sprd.hardware.radio.ims.V1_0`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_0/IImsRadio.java`

* `void ImsAddGroupCall(int i, String str);`
* `void ImsEnableLocalConference(int i, boolean z);`
* `void ImsHandover(int i, int i2);`
* `void ImsHoldSingleCall(int i, int i2, boolean z);`
* `void ImsInitialGroupCall(int i, String str);`
* `void ImsMuteSingleCall(int i, int i2, boolean z);`
* `void ImsSilenceSingleCall(int i, int i2, boolean z);`
* `void acceptCall(int i);`
* `IHwBinder asBinder();`
* `void callMediaChangeRequestTimeOut(int i, int i2);`
* `void conference(int i);`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `void dial(int i, Dial dial);`
* `void dialRTT(int i, Dial dial);`
* `void emergencyDial(int i, Dial dial, int i2, ArrayList<String> arrayList, int i3, boolean z, boolean z2);`
* `void emergencyDialRTT(int i, Dial dial, int i2, ArrayList<String> arrayList, int i3, boolean z, boolean z2);`
* `void enableIms(int i, boolean z);`
* `void enableLocalHold(int i, boolean z);`
* `void enableWiFiParamReport(int i, boolean z);`
* `void explicitCallTransfer(int i);`
* `void getCallForwardStatusUri(int i, CallForwardInfoUri callForwardInfoUri);`
* `void getCallWaiting(int i, int i2);`
* `void getClip(int i);`
* `void getClir(int i);`
* `DebugInfo getDebugInfo();`
* `void getFacilityLockForApp(int i, String str, String str2, int i2, String str3);`
* `ArrayList<byte[]> getHashChain();`
* `void getImsBearerState(int i);`
* `void getImsCurrentCalls(int i);`
* `void getImsPaniInfo(int i);`
* `void getImsPcscfAddress(int i);`
* `void getImsRegAddress(int i);`
* `void getImsRegistrationState(int i);`
* `void getImsStackVersion(int i);`
* `void getImsUserAgent(int i);`
* `void getImsVoiceCallAvailability(int i);`
* `void getLastCallFailCause(int i);`
* `void getPAU(int i);`
* `void getRTTAllowedPLMN(int i);`
* `void getSmsBearer(int i);`
* `void getSpecialRatcap(int i, int i2);`
* `void getSrvccCapbility(int i);`
* `void getVideoResolution(int i);`
* `void getVoLTEAllowedPLMN(int i);`
* `void hangup(int i, int i2);`
* `void hangupForegroundResumeBackground(int i);`
* `void hangupWaitingOrBackground(int i);`
* `void holdActiveCall(int i);`
* `void initISIM(int i);`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifyDataRouterUpdate(int i);`
* `void notifyHandoverCallInfo(int i, String str);`
* `void notifyImsCallEnd(int i, int i2);`
* `void notifyImsHandoverStatusUpdate(int i, int i2);`
* `void notifyImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo);`
* `void notifySyspropsChanged();`
* `void notifyVoWifiCallStateChanged(int i, boolean z);`
* `void notifyVoWifiEnable(int i, boolean z);`
* … and 131 more

## `IImsRadio` — `vendor.sprd.hardware.radio.ims.V1_1`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_1/IImsRadio.java`

* `IHwBinder asBinder();`
* `void bootstrapAuthentication(int i, int i2, int i3, String str, ArrayList<Byte> arrayList, boolean z);`
* `void closeDialog(int i, String str);`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `DebugInfo getDebugInfo();`
* `ArrayList<byte[]> getHashChain();`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifySyspropsChanged();`
* `void ping();`
* `void publishCapabilities(int i, String str);`
* `void sendOptionsCapabilityRequest(int i, String str, ArrayList<String> arrayList);`
* `void sendSipMessage(int i, RcsSipMessage rcsSipMessage);`
* `void setCarrierImsUserAgent(int i, String str);`
* `void setHALInstrumentation();`
* `void setLocalTone(int i, int i2);`
* `void setUceCapabilities(int i, ArrayList<UceCapabilitiesInfo> arrayList);`
* `void subscribeForCapabilities(int i, ArrayList<String> arrayList);`
* `void triggerFullNetworkRegistration(int i, int i2, String str);`
* `void triggerSipDelegateDeregistration(int i);`
* `boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient);`
* `void updateSipDelegateRegistration(int i, ArrayList<String> arrayList);`
* `    return getService("default", retry);`
* `    return getService("default");`
* `        registerService(serviceName);`
* `                setImsResponseFunctions(radioResponse, radioIndication);`
* `                responseAcknowledgement();`
* `                getImsRegistrationState(serial);`
* `                dial(serial2, dialInfo);`
* `                emergencyDial(serial3, dialInfo2, categories, urns, routing, hasKnownUserIntentEmergency, isTesting);`
* `                hangup(serial4, gsmIndex);`
* `                hangupWaitingOrBackground(serial5);`
* `                hangupForegroundResumeBackground(serial6);`
* `                switchWaitingOrHoldingAndActive(serial7);`
* `                conference(serial8);`
* `                acceptCall(serial9);`
* `                rejectCall(serial10);`
* `                getLastCallFailCause(serial11);`
* `                startDtmf(serial12, s);`
* `                sendDtmf(serial13, s2);`
* `                stopDtmf(serial14);`
* `                getClir(serial15);`
* `                setClir(serial16, status);`
* `                getClip(serial17);`
* `                getCallWaiting(serial18, serviceClass);`
* `                setCallWaiting(serial19, enable, serviceClass2);`
* `                separateConnection(serial20, gsmIndex2);`
* `                setMute(serial21, enable2);`
* `                explicitCallTransfer(serial22);`
* `                setBarringPassword(serial23, facility, oldPassword, newPassword);`
* `                getFacilityLockForApp(serial24, facility2, password, serviceClass3, appId);`
* `                setFacilityLockForApp(serial25, facility3, lockState, password2, serviceClass4, appId2);`
* `                sendUssd(serial26, ussd);`
* `                initISIM(serial27);`
* `                enableIms(serial28, enabled);`
* `                videoPhoneDial(serial29, dialInfo3);`
* `                getImsCurrentCalls(serial30);`
* `                volteCallFallBackToVoice(serial31, callID);`
* `                ImsInitialGroupCall(serial32, numbers);`
* … and 69 more

## `IImsRadio` — `vendor.unisoc.hardware.radio.ims`

Source: `decompiled/sources/vendor/unisoc/hardware/radio/ims/IImsRadio.java`
Descriptor: `vendor$unisoc$hardware$radio$ims$IImsRadio`
Stability hash: `70beebfb650e6191eb01f274476db7462ba8633c`  ·  version `2`

* `void ImsAddGroupCall(int i, String str);`
* `void ImsEnableLocalConference(int i, boolean z);`
* `void ImsHandover(int i, int i2);`
* `void ImsHoldSingleCall(int i, int i2, boolean z);`
* `void ImsInitialGroupCall(int i, String str);`
* `void ImsMuteSingleCall(int i, int i2, boolean z);`
* `void ImsSilenceSingleCall(int i, int i2, boolean z);`
* `void acceptCall(int i);`
* `void acknowledgeSms(int i, boolean z, int i2);`
* `void bootstrapAuthentication(int i, int i2, int i3, String str, byte[] bArr, boolean z);`
* `void callMediaChangeRequestTimeOut(int i, int i2);`
* `void closeDialog(int i, String str);`
* `void conference(int i);`
* `void deactivateImsDataCall(int i, int i2, int i3);`
* `void dial(int i, Dial dial);`
* `void dialRTT(int i, Dial dial);`
* `void emergencyDial(int i, Dial dial, int i2, String[] strArr, int i3, boolean z, boolean z2);`
* `void emergencyDialRTT(int i, Dial dial, int i2, String[] strArr, int i3, boolean z, boolean z2);`
* `void enableExceptionEvents(int i, boolean z, String str, String str2);`
* `void enableIms(int i, boolean z);`
* `void enableLocalHold(int i, boolean z);`
* `void enableWiFiParamReport(int i, boolean z);`
* `void explicitCallTransfer(int i);`
* `void getCallForwardStatusUri(int i, CallForwardInfoUri callForwardInfoUri);`
* `void getCallWaiting(int i, int i2);`
* `void getClip(int i);`
* `void getClir(int i);`
* `void getDataChannelCapability(int i);`
* `void getFacilityLockForApp(int i, String str, String str2, int i2, String str3);`
* `void getImsBearerState(int i);`
* `void getImsCurrentCalls(int i);`
* `void getImsEmergencySupport(int i);`
* `void getImsPaniInfo(int i);`
* `void getImsPcscfAddress(int i);`
* `void getImsRegAddress(int i);`
* `void getImsRegistrationState(int i);`
* `void getImsStackVersion(int i);`
* `void getImsUserAgent(int i);`
* `void getImsVoiceCallAvailability(int i);`
* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `void getLastCallFailCause(int i);`
* `void getPAU(int i);`
* `void getRTTAllowedPLMN(int i);`
* `void getSmsBearer(int i);`
* `void getSpecialRatcap(int i, int i2);`
* `void getSrvccCapbility(int i);`
* `void getVideoResolution(int i);`
* `void getVoLTEAllowedPLMN(int i);`
* `void hangup(int i, int i2);`
* `void hangupForegroundResumeBackground(int i);`
* `void hangupWaitingOrBackground(int i);`
* `void holdActiveCall(int i);`
* `void initISIM(int i);`
* `void notifyDataRouterUpdate(int i);`
* `void notifyHandoverCallInfo(int i, String str);`
* `void notifyImsCallEnd(int i, int i2);`
* `void notifyImsHandoverStatusUpdate(int i, int i2);`
* `void notifyImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo);`
* `void notifyVoWifiCallStateChanged(int i, boolean z);`
* … and 267 more

## `IImsRadioIndication` — `vendor.sprd.hardware.radio.ims.V1_0`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_0/IImsRadioIndication.java`

* `void IMSHandoverStateChangedInd(int i, int i2, int i3);`
* `void ImsBearerEstablished(int i, int i2);`
* `void ImsCallStateChanged(int i);`
* `void ImsCsfbVendorCauseInd(int i, String str);`
* `void ImsErrorCauseInd(int i, ImsErrorCauseInfo imsErrorCauseInfo);`
* `void ImsHandoverRequestInd(int i, int i2);`
* `void ImsHandoverStatusChanged(int i, int i2);`
* `void ImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo);`
* `void ImsNetworkStateChanged(int i, int i2);`
* `void ImsNewSmsStatusReportInd(int i, ArrayList<Byte> arrayList);`
* `void ImsRegisterAddressChanged(int i, ArrayList<String> arrayList);`
* `void ImsWifiParamInd(int i, ArrayList<Integer> arrayList);`
* `void RttCPSCapabilityChangeInd(int i, int i2, int i3);`
* `void RttMessageReceived(int i, ArrayList<Byte> arrayList);`
* `void airPlaneModeExitRequestInd(int i);`
* `IHwBinder asBinder();`
* `void callStateChanged(int i);`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `void earlyMediaInd(int i, int i2);`
* `DebugInfo getDebugInfo();`
* `ArrayList<byte[]> getHashChain();`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifySyspropsChanged();`
* `void ping();`
* `void radioStateChanged(int i, int i2);`
* `void setHALInstrumentation();`
* `void simMgrSimStatusChangedInd(int i, int i2);`
* `void simRefresh(int i, SimRefreshResult simRefreshResult);`
* `void srvccStateNotify(int i, int i2);`
* `void suppSvcNotify(int i, SuppSvcNotification suppSvcNotification);`
* `boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient);`
* `void videoQualityInd(int i, ArrayList<Integer> arrayList);`
* `void voWifiAttachStateChangedInd(int i, int i2);`
* `void voWifiEmergencyAttachStateChangedInd(int i, int i2);`
* `void volteEmergencyBearerStateChangedInd(int i, int i2);`
* `    return getService("default", retry);`
* `    return getService("default");`
* `        registerService(serviceName);`
* `                radioStateChanged(type, radioState);`
* `                callStateChanged(type2);`
* `                srvccStateNotify(type3, state);`
* `                suppSvcNotify(type4, suppSvc);`
* `                simRefresh(type5, refreshResult);`
* `                ImsCallStateChanged(type6);`
* `                ImsBearerEstablished(type7, status);`
* `                videoQualityInd(type8, data);`
* `                ImsNetworkStateChanged(type9, status2);`
* `                ImsHandoverRequestInd(type10, status3);`
* `                ImsHandoverStatusChanged(type11, status4);`
* `                ImsNetworkInfoChanged(type12, nwInfo);`
* `                ImsRegisterAddressChanged(type13, data2);`
* `                ImsWifiParamInd(type14, data3);`
* `                ImsErrorCauseInd(type15, errCauseInfo);`
* `                ImsCsfbVendorCauseInd(type16, csfbVendorCause);`
* `                earlyMediaInd(type17, data4);`
* `                ImsNewSmsStatusReportInd(type18, pdu);`
* `                RttCPSCapabilityChangeInd(type19, call_id, status5);`
* `                RttMessageReceived(type20, response);`
* … and 11 more

## `IImsRadioIndication` — `vendor.sprd.hardware.radio.ims.V1_1`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_1/IImsRadioIndication.java`

* `void ImsConfigurationChangedInd(int i, SipDelegateImsConfigurationInfo sipDelegateImsConfigurationInfo);`
* `IHwBinder asBinder();`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `void featureTagRegistrationChangedInd(int i, ArrayList<DelegateRegistrationStateInfo> arrayList);`
* `DebugInfo getDebugInfo();`
* `ArrayList<byte[]> getHashChain();`
* `void holdToneInd(int i, int i2);`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifyCapabilitiesChangedInd(int i, ArrayList<String> arrayList);`
* `void notifySyspropsChanged();`
* `void onImsUssd(int i, int i2, String str);`
* `void onRemoteCapabilitiesDemandInd(int i, String str, ArrayList<String> arrayList);`
* `void onResourceTerminatedInd(int i, ArrayList<TerminatedReason> arrayList);`
* `void onTerminatedInd(int i, String str, long j);`
* `void ping();`
* `void receiveSipMessageInd(int i, RcsSipMessage rcsSipMessage);`
* `void sendSipMessageResultInd(int i, int i2, String str, int i3);`
* `void setHALInstrumentation();`
* `boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient);`
* `    return getService("default", retry);`
* `    return getService("default");`
* `        registerService(serviceName);`
* `                radioStateChanged(type, radioState);`
* `                callStateChanged(type2);`
* `                srvccStateNotify(type3, state);`
* `                suppSvcNotify(type4, suppSvc);`
* `                simRefresh(type5, refreshResult);`
* `                ImsCallStateChanged(type6);`
* `                ImsBearerEstablished(type7, status);`
* `                videoQualityInd(type8, data);`
* `                ImsNetworkStateChanged(type9, status2);`
* `                ImsHandoverRequestInd(type10, status3);`
* `                ImsHandoverStatusChanged(type11, status4);`
* `                ImsNetworkInfoChanged(type12, nwInfo);`
* `                ImsRegisterAddressChanged(type13, data2);`
* `                ImsWifiParamInd(type14, data3);`
* `                ImsErrorCauseInd(type15, errCauseInfo);`
* `                ImsCsfbVendorCauseInd(type16, csfbVendorCause);`
* `                earlyMediaInd(type17, data4);`
* `                ImsNewSmsStatusReportInd(type18, pdu);`
* `                RttCPSCapabilityChangeInd(type19, call_id, status5);`
* `                RttMessageReceived(type20, response);`
* `                voWifiAttachStateChangedInd(type21, status6);`
* `                IMSHandoverStateChangedInd(type22, handoverType, status7);`
* `                airPlaneModeExitRequestInd(type23);`
* `                volteEmergencyBearerStateChangedInd(type24, status8);`
* `                voWifiEmergencyAttachStateChangedInd(type25, status9);`
* `                simMgrSimStatusChangedInd(type26, data5);`
* `                onRemoteCapabilitiesDemandInd(type27, contactUri, remoteCapabilities);`
* `                notifyCapabilitiesChangedInd(type28, pidfXmls);`
* `                onResourceTerminatedInd(type29, uriTerminatedReasons);`
* `                onTerminatedInd(type30, reason, retryAfterMilliseconds);`
* `                sendSipMessageResultInd(type31, delegateId, viaBranch, failCause);`
* `                receiveSipMessageInd(type32, message);`
* `                ImsConfigurationChangedInd(type33, info);`
* `                onImsUssd(type35, modeType, msg);`
* `                holdToneInd(type36, data6);`
* `                debug(fd, options);`
* … and 4 more

## `IImsRadioIndication` — `vendor.unisoc.hardware.radio.ims`

Source: `decompiled/sources/vendor/unisoc/hardware/radio/ims/IImsRadioIndication.java`
Descriptor: `vendor$unisoc$hardware$radio$ims$IImsRadioIndication`
Stability hash: `70beebfb650e6191eb01f274476db7462ba8633c`  ·  version `2`

* `void IMSHandoverStateChangedInd(int i, int i2, int i3);`
* `void ImsBearerEstablished(int i, int i2);`
* `void ImsCallStateChanged(int i);`
* `void ImsCallTextInfoInd(int i, int i2, int i3, int i4, String str);`
* `void ImsConfigurationChangedInd(int i, SipDelegateImsConfigurationInfo sipDelegateImsConfigurationInfo);`
* `void ImsCsfbVendorCauseInd(int i, String str);`
* `void ImsEncryptCallInfoInd(int i, ImsCallExtInfo imsCallExtInfo);`
* `void ImsErrorCauseInd(int i, ImsErrorCauseInfo imsErrorCauseInfo);`
* `void ImsHandoverRequestInd(int i, int i2);`
* `void ImsHandoverStatusChanged(int i, int i2);`
* `void ImsNetworkInfoChanged(int i, ImsNetworkInfo imsNetworkInfo);`
* `void ImsNetworkStateChanged(int i, int i2);`
* `void ImsNewSmsStatusReportInd(int i, byte[] bArr);`
* `void ImsPdnRejCauseInd(int i, int i2);`
* `void ImsRegisterAddressChanged(int i, String[] strArr);`
* `void ImsWifiParamInd(int i, int[] iArr);`
* `void RttCPSCapabilityChangeInd(int i, int i2, int i3);`
* `void RttMessageReceived(int i, byte[] bArr);`
* `void airPlaneModeExitRequestInd(int i);`
* `void callStateChanged(int i);`
* `void ctccAutoSwitchInd(int i, int i2);`
* `void earlyMediaInd(int i, int i2);`
* `void exceptionEventsImsInd(int i, String str);`
* `void featureTagRegistrationChangedInd(int i, DelegateRegistrationStateInfo[] delegateRegistrationStateInfoArr);`
* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `void holdToneInd(int i, int i2);`
* `void imsCallBarringPwdRequiredInd(int i, int i2);`
* `void imsDataCallListChangedInd(int i, SetupDataCallResultExt[] setupDataCallResultExtArr);`
* `void imsEmergencySupportInd(int i, int i2);`
* `void notifyCapabilitiesChangedInd(int i, String[] strArr);`
* `void onImsUssd(int i, int i2, String str);`
* `void onRemoteCapabilitiesDemandInd(int i, String str, String[] strArr);`
* `void onResourceTerminatedInd(int i, TerminatedReason[] terminatedReasonArr);`
* `void onTerminatedInd(int i, String str, long j);`
* `void radioStateChanged(int i, int i2);`
* `void receiveSipMessageInd(int i, RcsSipMessage rcsSipMessage);`
* `void sendSipMessageResultInd(int i, int i2, String str, int i3);`
* `void simMgrSimStatusChangedInd(int i, int i2);`
* `void simRefresh(int i, SimRefreshResult simRefreshResult);`
* `void srvccStateNotify(int i, int i2);`
* `void subscriberAssociatedUriChangedInd(int i, String[] strArr);`
* `void suppSvcNotify(int i, SuppSvcNotification suppSvcNotification);`
* `void unsolAtCmdImsInd(int i, String str);`
* `void videoQualityInd(int i, int[] iArr);`
* `void voWifiAttachStateChangedInd(int i, int i2);`
* `void voWifiEmergencyAttachStateChangedInd(int i, int i2);`
* `void volteEmergencyBearerStateChangedInd(int i, int i2);`
* `        markVintfStability();`
* `        attachInterface(this, DESCRIPTOR);`
* `        return new Proxy(obj);`
* `        return getDefaultTransactionName(transactionCode);`
* `                IMSHandoverStateChangedInd(_arg0, _arg1, _arg2);`
* `                ImsBearerEstablished(_arg3, _arg4);`
* `                ImsCallStateChanged(_arg5);`
* `                ImsConfigurationChangedInd(_arg6, _arg7);`
* `                ImsCsfbVendorCauseInd(_arg8, _arg9);`
* `                ImsErrorCauseInd(_arg10, _arg11);`
* `                ImsHandoverRequestInd(_arg12, _arg13);`
* `                ImsHandoverStatusChanged(_arg14, _arg15);`
* … and 84 more

## `IImsRadioResponse` — `vendor.sprd.hardware.radio.ims.V1_0`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_0/IImsRadioResponse.java`

* `void ImsAddGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsHandoverResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsHoldSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsInitialGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsMuteSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsSilenceSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void acceptCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `IHwBinder asBinder();`
* `void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void conferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `void dialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void dialResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void emergencyDialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void emergencyDialResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableImsResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableLocalHoldResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableWiFiParamReportResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void explicitCallTransferResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void getCallForwardStatusUriResponse(ImsRadioResponseInfo imsRadioResponseInfo, ArrayList<CallForwardInfoUri> arrayList);`
* `void getCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i);`
* `void getClipResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getClirResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i, int i2);`
* `DebugInfo getDebugInfo();`
* `void getFacilityLockForAppResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `ArrayList<byte[]> getHashChain();`
* `void getImsBearerStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsCurrentCallsResponse(ImsRadioResponseInfo imsRadioResponseInfo, ArrayList<CallVoLTE> arrayList);`
* `void getImsPaniInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo, ImsNetworkInfo imsNetworkInfo);`
* `void getImsPcscfAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getImsRegAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, ArrayList<String> arrayList);`
* `void getImsRegistrationStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i);`
* `void getImsStackVersionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getLastCallFailCauseResponse(ImsRadioResponseInfo imsRadioResponseInfo, LastCallFailCauseInfo lastCallFailCauseInfo);`
* `void getPAUResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getRTTAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSmsBearerResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSpecialRatcapResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSrvccCapbilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getVideoResolutionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void hangupResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void holdActiveCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void initISIMResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifyDataRouterUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyHandoverCallInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsCallEndResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifySyspropsChanged();`
* `void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyVoWifiEnableResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* … and 127 more

## `IImsRadioResponse` — `vendor.sprd.hardware.radio.ims.V1_1`

Source: `decompiled/sources/vendor/sprd/hardware/radio/ims/V1_1/IImsRadioResponse.java`

* `IHwBinder asBinder();`
* `void bootstrapAuthenticationResponse(ImsRadioResponseInfo imsRadioResponseInfo, GbaResult gbaResult);`
* `void closeDialogResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void debug(NativeHandle nativeHandle, ArrayList<String> arrayList);`
* `DebugInfo getDebugInfo();`
* `ArrayList<byte[]> getHashChain();`
* `ArrayList<String> interfaceChain();`
* `String interfaceDescriptor();`
* `boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j);`
* `void notifySyspropsChanged();`
* `void ping();`
* `void publishCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo);`
* `void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo imsRadioResponseInfo, OptionsResponseInfo optionsResponseInfo);`
* `void sendSipMessageResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void setCarrierImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void setHALInstrumentation();`
* `void setLocalToneResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void setUceCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, ArrayList<UceCapabilitiesResponseInfo> arrayList);`
* `void subscribeForCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo);`
* `void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient);`
* `void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `    return getService("default", retry);`
* `    return getService("default");`
* `        registerService(serviceName);`
* `                getImsRegistrationStateResponse(info, isRegistered, ratFamily);`
* `                dialResponse(info2);`
* `                emergencyDialResponse(info3);`
* `                hangupResponse(info4);`
* `                hangupWaitingOrBackgroundResponse(info5);`
* `                hangupForegroundResumeBackgroundResponse(info6);`
* `                switchWaitingOrHoldingAndActiveResponse(info7);`
* `                conferenceResponse(info8);`
* `                acceptCallResponse(info9);`
* `                rejectCallResponse(info10);`
* `                getLastCallFailCauseResponse(info11, failCauseinfo);`
* `                startDtmfResponse(info12);`
* `                sendDtmfResponse(info13);`
* `                stopDtmfResponse(info14);`
* `                getClirResponse(info15, n, m);`
* `                setClirResponse(info16);`
* `                getClipResponse(info17, status);`
* `                getCallWaitingResponse(info18, enable, serviceClass);`
* `                setCallWaitingResponse(info19);`
* `                separateConnectionResponse(info20);`
* `                setMuteResponse(info21);`
* `                explicitCallTransferResponse(info22);`
* `                setBarringPasswordResponse(info23);`
* `                getFacilityLockForAppResponse(info24, status2);`
* `                setFacilityLockForAppResponse(info25, retry);`
* `                sendUssdResponse(info26);`
* `                initISIMResponse(info27, response);`
* `                enableImsResponse(info28);`
* `                videoPhoneDialResponse(info29);`
* `                getImsCurrentCallsResponse(info30, calls);`
* `                volteCallFallBackToVoiceResponse(info31);`
* `                ImsInitialGroupCallResponse(info32);`
* `                ImsAddGroupCallResponse(info33);`
* `                ImsHandoverResponse(info34);`
* … and 67 more

## `IImsRadioResponse` — `vendor.unisoc.hardware.radio.ims`

Source: `decompiled/sources/vendor/unisoc/hardware/radio/ims/IImsRadioResponse.java`
Descriptor: `vendor$unisoc$hardware$radio$ims$IImsRadioResponse`
Stability hash: `70beebfb650e6191eb01f274476db7462ba8633c`  ·  version `2`

* `void ImsAddGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsHandoverResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsHoldSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsInitialGroupCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsMuteSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void ImsSilenceSingleCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void acceptCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void acknowledgeSmsResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void bootstrapAuthenticationResponse(ImsRadioResponseInfo imsRadioResponseInfo, GbaResult gbaResult);`
* `void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void closeDialogResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void conferenceResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void deactivateImsDataCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void dialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void dialResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void emergencyDialRTTResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void emergencyDialResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableExceptionEventsResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableImsResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableLocalHoldResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void enableWiFiParamReportResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void explicitCallTransferResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void getCallForwardStatusUriResponse(ImsRadioResponseInfo imsRadioResponseInfo, CallForwardInfoUri[] callForwardInfoUriArr);`
* `void getCallWaitingResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i);`
* `void getClipResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getClirResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i, int i2);`
* `void getDataChannelCapabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getFacilityLockForAppResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsBearerStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsCurrentCallsResponse(ImsRadioResponseInfo imsRadioResponseInfo, CallVoLTE[] callVoLTEArr);`
* `void getImsEmergencySupportResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsPaniInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo, ImsNetworkInfo imsNetworkInfo);`
* `void getImsPcscfAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getImsRegAddressResponse(ImsRadioResponseInfo imsRadioResponseInfo, String[] strArr);`
* `void getImsRegistrationStateResponse(ImsRadioResponseInfo imsRadioResponseInfo, boolean z, int i);`
* `void getImsStackVersionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `void getLastCallFailCauseResponse(ImsRadioResponseInfo imsRadioResponseInfo, LastCallFailCauseInfo lastCallFailCauseInfo);`
* `void getPAUResponse(ImsRadioResponseInfo imsRadioResponseInfo, String str);`
* `void getRTTAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSmsBearerResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSpecialRatcapResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getSrvccCapbilityResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getVideoResolutionResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void hangupResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void holdActiveCallResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void initISIMResponse(ImsRadioResponseInfo imsRadioResponseInfo, int i);`
* `void notifyDataRouterUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyHandoverCallInfoResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsCallEndResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* `void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo imsRadioResponseInfo);`
* … and 261 more

## `IImsRegisterListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsRegisterListener.java`
Descriptor: `com.android.ims.internal.IImsRegisterListener`

* `void imsRegisterStateChange(boolean z);`
* `        attachInterface(this, IImsRegisterListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        imsRegisterStateChange(_arg0);`

## `IImsServiceEx` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsServiceEx.java`
Descriptor: `com.android.ims.internal.IImsServiceEx`

* `void addImsEventListener(IImsEventListener iImsEventListener);`
* `void addImsPdnStateListener(int i, IImsPdnStateListener iImsPdnStateListener);`
* `int cancelCurrentRequest();`
* `ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber);`
* `void deactivateImsDataCall(int i, int i2, Messenger messenger, int i3, int i4);`
* `int getAliveCallJitter();`
* `int getAliveCallLose();`
* `int getAliveCallRtt();`
* `int getCLIRStatus(int i);`
* `int getCallType();`
* `void getCallWaitingStatus(int i);`
* `String getCurLocalAddress();`
* `String getCurPcscfAddress();`
* `int getCurrentImsFeature();`
* `int getCurrentImsFeatureForPhone(int i);`
* `int getCurrentImsVideoState();`
* `void getImsCNIInfor();`
* `void getImsEmergencySupport(Messenger messenger, int i, int i2);`
* `String getImsPcscfAddress();`
* `String getImsRegAddress();`
* `String[] getPAU(int i);`
* `PhoneNumber getValidPhoneNumberFromAndroid(String str);`
* `int getVolteRegisterState();`
* `int getVolteRegisterStateForPhone(int i);`
* `boolean isSupportMobike();`
* `boolean isSupportVoWifiMms(int i);`
* `boolean isVoWifiAttached();`
* `boolean isWifiIPAvailable();`
* `void notifyImsEvent(int i, int i2, ImsSuppServiceNotification imsSuppServiceNotification);`
* `void notifyMmsTranportStateChange(int i, boolean z);`
* `void notifyNetworkUnavailable();`
* `void notifySrvccCallInfos(List<ImsSrvccCallInfo> list);`
* `void notifyVideoCapabilityChange();`
* `void notifyVoWiFiAttachState(int i, int i2);`
* `void notifyVoWiFiAvailable(int i);`
* `void notifyVoWiFiUnavailable(int i);`
* `void notifyWifiIPStateChange(boolean z, boolean z2);`
* `GbaAuthResult onAuthenticationRequest(int i, int i2, int i3, String str, byte[] bArr, boolean z);`
* `void registerForDataCallListChanged(IImsDataCallListChangedCallback iImsDataCallListChangedCallback);`
* `void registerForImsEmergencySupport(IImsEmergencySupportListener iImsEmergencySupportListener);`
* `void registerIwlanAttachActionListener(IIwlanAttachActionListener iIwlanAttachActionListener);`
* `void registerIwlanMmsActionListener(IIwlanMmsActionListener iIwlanMmsActionListener);`
* `void registerWifiIPStateListener(IWifiIPStateListener iWifiIPStateListener);`
* `void registerforImsRegisterStateChanged(IImsRegisterListener iImsRegisterListener);`
* `void registerforVoWiFiAttachStateChanged(IVoWiFiAttachCallback iVoWiFiAttachCallback);`
* `void registerforVoWiFiAvailabilityChanged(IVoWiFiAvailabilityCallback iVoWiFiAvailabilityCallback);`
* `int releaseVoWifiResource();`
* `void removeImsEventListener(IImsEventListener iImsEventListener);`
* `void removeImsPdnStateListener(int i, IImsPdnStateListener iImsPdnStateListener);`
* `void responseReceived(ContactId contactId);`
* `void setCallInfor(ImsCallIdsInfor imsCallIdsInfor);`
* `void setImsServiceListener(IImsServiceListenerEx iImsServiceListenerEx);`
* `void setMonitorPeriodForNoData(int i);`
* `int setVoWifiUnavailable(int i, boolean z);`
* `void setVowifiRegister(int i);`
* `void setupImsDataCall(int i, DataProfile dataProfile, boolean z, boolean z2, int i2, LinkProperties linkProperties, int i3, NetworkSliceInfo networkSliceInfo, TrafficDescriptor trafficDescriptor, boolean z3, Messenger messenger, int i4, int i5);`
* `void showVowifiNotification();`
* `int startHandover(int i);`
* `void startMobike();`
* `int switchImsFeature(int i);`
* … and 54 more

## `IImsServiceListenerEx` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsServiceListenerEx.java`
Descriptor: `com.android.ims.internal.IImsServiceListenerEx`

* `void imsCallEnd(int i);`
* `void imsPdnStateChange(int i);`
* `void onDPDDisconnected();`
* `void onMediaQualityChanged(boolean z, int i, int i2, int i3);`
* `void onNoRtpReceived(boolean z);`
* `void onRtpReceived(boolean z);`
* `void onSetVowifiRegister(int i);`
* `void onSrvccFaild();`
* `void onVideoStateChanged(int i);`
* `void onVoWiFiError(int i);`
* `void operationFailed(int i, String str, int i2);`
* `void operationSuccessed(int i, int i2);`
* `        attachInterface(this, IImsServiceListenerEx.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        operationSuccessed(_arg0, _arg1);`
* `                        operationFailed(_arg2, _arg3, _arg4);`
* `                        imsCallEnd(_arg5);`
* `                        imsPdnStateChange(_arg6);`
* `                        onDPDDisconnected();`
* `                        onNoRtpReceived(_arg7);`
* `                        onVoWiFiError(_arg8);`
* `                        onRtpReceived(_arg9);`
* `                        onMediaQualityChanged(_arg10, _arg11, _arg12, _arg13);`
* `                        onSrvccFaild();`
* `                        onVideoStateChanged(_arg14);`
* `                        onSetVowifiRegister(_arg15);`

## `IImsUtEx` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsUtEx.java`
Descriptor: `com.android.ims.internal.IImsUtEx`

* `int changeBarringPassword(int i, String str, String str2, String str3);`
* `int getCallForwardingOption(int i, int i2, int i3, String str);`
* `int setCallForwardingOption(int i, int i2, int i3, int i4, String str, int i5, String str2);`
* `void setListenerEx(int i, IImsUtListenerEx iImsUtListenerEx);`
* `        attachInterface(this, IImsUtEx.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        setListenerEx(_arg11, _arg12);`

## `IImsUtListenerEx` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IImsUtListenerEx.java`
Descriptor: `com.android.ims.internal.IImsUtListenerEx`

* `void utConfigurationCallBarringFailed(int i, int[] iArr, int i2);`
* `void utConfigurationCallBarringQueried(IImsUt iImsUt, int i, ImsSsInfo[] imsSsInfoArr);`
* `void utConfigurationCallBarringResult(int i, int[] iArr);`
* `void utConfigurationCallForwardQueried(IImsUt iImsUt, int i, ImsCallForwardInfoEx[] imsCallForwardInfoExArr);`
* `void utConfigurationCallWaitingQueried(IImsUt iImsUt, int i, ImsSsInfo[] imsSsInfoArr);`
* `void utConfigurationQueried(IImsUt iImsUt, int i, Bundle bundle);`
* `void utConfigurationQueryFailed(IImsUt iImsUt, int i, ImsReasonInfo imsReasonInfo);`
* `void utConfigurationUpdateFailed(IImsUt iImsUt, int i, ImsReasonInfo imsReasonInfo);`
* `void utConfigurationUpdated(IImsUt iImsUt, int i);`
* `        attachInterface(this, IImsUtListenerEx.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        utConfigurationUpdated(_arg0, _arg1);`
* `                        utConfigurationUpdateFailed(_arg2, _arg3, _arg4);`
* `                        utConfigurationQueried(_arg5, _arg6, _arg7);`
* `                        utConfigurationQueryFailed(_arg8, _arg9, _arg10);`
* `                        utConfigurationCallBarringQueried(_arg11, _arg12, _arg13);`
* `                        utConfigurationCallForwardQueried(_arg14, _arg15, _arg16);`
* `                        utConfigurationCallWaitingQueried(_arg17, _arg18, _arg19);`
* `                        utConfigurationCallBarringFailed(_arg20, _arg21, _arg22);`
* `                        utConfigurationCallBarringResult(_arg23, _arg24);`

## `IImsVideoCallParameterCallback` — `com.newcalllib.datachannel.V1_0`

Source: `decompiled/sources/com/newcalllib/datachannel/V1_0/IImsVideoCallParameterCallback.java`
Descriptor: `com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback`

* `void onAudioCallParameterResponse(IAudioCallParameter iAudioCallParameter, int i, String str);`
* `void onVideoCallParameterResponse(IVideoCallParameter iVideoCallParameter, int i, String str);`
* `        attachInterface(this, IImsVideoCallParameterCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                onVideoCallParameterResponse(_arg0, _arg1, _arg2);`
* `                onAudioCallParameterResponse(_arg3, _arg4, _arg5);`

## `IIwlanAttachActionListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IIwlanAttachActionListener.java`
Descriptor: `com.android.ims.internal.IIwlanAttachActionListener`

* `void onVoWifiAttachStateChange(int i, int i2);`
* `        attachInterface(this, IIwlanAttachActionListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onVoWifiAttachStateChange(_arg0, _arg1);`

## `IIwlanMmsActionListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IIwlanMmsActionListener.java`
Descriptor: `com.android.ims.internal.IIwlanMmsActionListener`

* `void onMmsTransportStateChange(int i, boolean z);`
* `        attachInterface(this, IIwlanMmsActionListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onMmsTransportStateChange(_arg0, _arg1);`

## `IN3AMVideoStateNoitfy` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IN3AMVideoStateNoitfy.java`
Descriptor: `com.android.ims.internal.IN3AMVideoStateNoitfy`

* `void notifyRtpReceived(int i, boolean z);`
* `void notifyVideoQos(int i, int i2, int i3, int i4);`
* `        attachInterface(this, IN3AMVideoStateNoitfy.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        notifyVideoQos(_arg0, _arg1, _arg2, _arg3);`
* `                        notifyRtpReceived(_arg4, _arg5);`

## `IRadioInteractor` — `com.android.unisoc.telephony.aidl`

Source: `decompiled/sources/com/android/unisoc/telephony/aidl/IRadioInteractor.java`
Descriptor: `com.android.unisoc.telephony.aidl.IRadioInteractor`

* `void attachDataConn(boolean z, int i);`
* `void enableNrSwitch(int i, int i2, int i3);`
* `void enableRadioPowerFallback(boolean z, int i);`
* `void enableRadioPowerFallbackWithScenarioId(boolean z, int i, int i2);`
* `void enableRauNotify(int i);`
* `void enableSmartNrSwitch(int i, int i2);`
* `void explicitCallTransfer(int i);`
* `void forceDetachDataConn(Messenger messenger, int i, int i2);`
* `int getActivePdpCount(int i);`
* `void getBigDataOfNetAndCall(int i, int i2, boolean z, Messenger messenger, int i3, int i4);`
* `void getCNAP(Messenger messenger, int i, int i2);`
* `String getCpComLogVersion(int i);`
* `String getExceptionEvents(int i, int i2, int i3, int i4, int i5);`
* `int getIccAppType(int i);`
* `String getIccIdFromIccStatus(int i);`
* `void getIdentityState(Messenger messenger, int i, int i2);`
* `void getLteSpeedAndSignalStrength(Messenger messenger, int i, int i2);`
* `void getNrSpeedAndSignalStrength(Messenger messenger, int i, int i2);`
* `void getNsaConnStatus(Messenger messenger, int i, int i2);`
* `VowifiNumberControlInfo getNumberControl(int i, String str, int i2);`
* `String getPcba(int i);`
* `int getPreferredNetworkType(int i);`
* `String getRadioPreference(String str, int i);`
* `int getRealSimSatus(int i);`
* `void getSA(Messenger messenger, int i, int i2);`
* `String getSimCapacity(int i);`
* `int getSimLockRemainTimes(int i, int i2);`
* `int getSimLockStatus(int i, int i2);`
* `int[] getSimlockDummys(int i);`
* `String getSimlockWhitelist(int i, int i2);`
* `int getSmsBearer(int i);`
* `void getSpecialRatcap(Messenger messenger, int i, int i2, int i3);`
* `int getSubsidyLockStatus(int i);`
* `void getTPMRState(Messenger messenger, int i, int i2);`
* `int getVoLTEAllowedPLMN(int i);`
* `String iccGetAtr(int i);`
* `void iccIOForAllFile(int i, Message message);`
* `void iccIOForApp(Messenger messenger, int i, int i2, String str, int i3, int i4, int i5, String str2, String str3, String str4, int i6, int i7);`
* `void listenForSlot(int i, IRadioInteractorListener iRadioInteractorListener, int i2, boolean z);`
* `void queryCOLP(Messenger messenger, int i, int i2);`
* `void queryCOLR(Messenger messenger, int i, int i2);`
* `void queryFacilityLock(String str, String str2, int i, Messenger messenger, int i2, int i3);`
* `boolean queryHdVoiceState(int i);`
* `String queryPlmn(int i, int i2);`
* `void queryRootNode(int i);`
* `String querySmsStorageMode(int i);`
* `void readNvcodeFromMiscdata(Messenger messenger, int i, int i2);`
* `void requestDCTrafficClass(int i, int i2);`
* `void requestReattach(int i);`
* `void requestSetSinglePDNByNetwork(boolean z, int i);`
* `boolean requestShutdown(int i);`
* `void resetModem(int i);`
* `void sendAsynchAtCmd(String str, Messenger messenger, int i, int i2);`
* `int sendAtCmd(String str, String[] strArr, int i);`
* `void sendScreenInteractionExtras(int i, int i2, int i3, int i4, String str, int i5, int i6);`
* `void setEmergencyOnly(boolean z, Messenger messenger, int i, int i2);`
* `void setFacilityLock(String str, boolean z, String str2, int i, String str3, Messenger messenger, int i2, int i3);`
* `void setFacilityLockByUser(String str, boolean z, Messenger messenger, int i, int i2);`
* `void setFastReturnNetwork(String str, int i, int i2, int i3, int i4, int i5);`
* `void setFdnList(int i, String str, int i2);`
* … and 81 more

## `IRadioInteractorListener` — `com.android.unisoc.telephony.aidl`

Source: `decompiled/sources/com/android/unisoc/telephony/aidl/IRadioInteractorListener.java`
Descriptor: `com.android.unisoc.telephony.aidl.IRadioInteractorListener`

* `void onAbnormalPowerDetectionEvent(String str);`
* `void onAtCmdEvent(String str);`
* `void onEarlyMediaEvent(int i);`
* `void onExpireSimEvent(int i);`
* `void onHdStatusChangedEvent(int i);`
* `void onImsCsfbVendorCauseEvent(String str);`
* `void onMNOPResetModem();`
* `void onModemStateChangedEvent(int i, String str);`
* `void onNrCfgInfoEvent(int[] iArr);`
* `void onNsaConnStatusEvent(int i);`
* `void onPostUrspEvent(String str);`
* `void onPseudoStationInforReportEvent(String str);`
* `void onRachFailEvent();`
* `void onRadiointeractorEmbmsEvent();`
* `void onRadiointeractorEvent();`
* `void onRauSuccessEvent();`
* `void onRealSimStateChangedEvent();`
* `void onReasonsForRegRejectedEvent(String str);`
* `void onRiConnectedEvent();`
* `void onSib24StateChangedEvent(int i, int i2);`
* `void onSimRefreshEvent();`
* `void onSimmgrSimStateChangedEvent(int i);`
* `void onSmartNrChangedEvent();`
* `void onSubsidyLockEvent(int i);`
* `void onSuppServiceFailedEvent(int i);`
* `void onUnsolExceptionEvent(String str);`
* `        attachInterface(this, IRadioInteractorListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onRadiointeractorEvent();`
* `                        onRiConnectedEvent();`
* `                        onRadiointeractorEmbmsEvent();`
* `                        onSuppServiceFailedEvent(_arg1);`
* `                        onRealSimStateChangedEvent();`
* `                        onExpireSimEvent(_arg2);`
* `                        onEarlyMediaEvent(_arg3);`
* `                        onHdStatusChangedEvent(_arg4);`
* `                        onSubsidyLockEvent(_arg5);`
* `                        onImsCsfbVendorCauseEvent(_arg6);`
* `                        onSimRefreshEvent();`
* `                        onModemStateChangedEvent(_arg7, _arg8);`
* `                        onMNOPResetModem();`
* `                        onSmartNrChangedEvent();`
* `                        onNrCfgInfoEvent(_arg0);`
* `                        onSimmgrSimStateChangedEvent(_arg9);`
* `                        onUnsolExceptionEvent(_arg10);`
* `                        onNsaConnStatusEvent(_arg11);`
* `                        onSib24StateChangedEvent(_arg12, _arg13);`
* `                        onReasonsForRegRejectedEvent(_arg14);`
* `                        onPseudoStationInforReportEvent(_arg15);`
* `                        onRauSuccessEvent();`
* `                        onPostUrspEvent(_arg16);`
* `                        onAbnormalPowerDetectionEvent(_arg17);`
* `                        onRachFailEvent();`
* `                        onAtCmdEvent(_arg18);`

## `ISrmiCallback` — `vendor.unisoc.frameworks.srmi`

Source: `decompiled/sources/vendor/unisoc/frameworks/srmi/ISrmiCallback.java`
Descriptor: `vendor$unisoc$frameworks$srmi$ISrmiCallback`
Stability hash: `151b4855369d15ef4d9be5bb9ec3c3559c87a191`  ·  version `1`

* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `void onMsgReceived(int i, String str);`
* `        markVintfStability();`
* `        attachInterface(this, DESCRIPTOR);`
* `        return new Proxy(obj);`
* `        return getDefaultTransactionName(transactionCode);`
* `                onMsgReceived(_arg0, _arg1);`
* `                    throw new RemoteException("Method onMsgReceived is unimplemented.");`

## `ISrmiChannel` — `vendor.unisoc.frameworks.srmi`

Source: `decompiled/sources/vendor/unisoc/frameworks/srmi/ISrmiChannel.java`
Descriptor: `vendor$unisoc$frameworks$srmi$ISrmiChannel`
Stability hash: `151b4855369d15ef4d9be5bb9ec3c3559c87a191`  ·  version `1`

* `int allocTxMessage(int i);`
* `void freeRxMessage(int i);`
* `void freeTxMessage(int i);`
* `byte getByteExtra(int i, int i2);`
* `int getIntExtra(int i, int i2);`
* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `int getShortExtra(int i, int i2);`
* `String getStringExtra(int i, int i2);`
* `String getTLV(int i, int i2);`
* `int putByteExtra(int i, int i2, byte b);`
* `int putIntExtra(int i, int i2, int i3);`
* `int putShortExtra(int i, int i2, int i3);`
* `int putStringExtra(int i, int i2, String str);`
* `int putTLV(int i, int i2, String str);`
* `int recvMessage();`
* `void registerCallback(ISrmiCallback iSrmiCallback);`
* `int sendByteMessage(int i, int i2, byte b);`
* `int sendIntMessage(int i, int i2, int i3, int i4);`
* `int sendMessage(int i);`
* `int sendStringMessage(int i, int i2, String str);`
* `void unRegisterCallback(ISrmiCallback iSrmiCallback);`
* `        markVintfStability();`
* `        attachInterface(this, DESCRIPTOR);`
* `        return new Proxy(obj);`
* `        return getDefaultTransactionName(transactionCode);`
* `                registerCallback(_arg0);`
* `                unRegisterCallback(_arg1);`
* `                freeTxMessage(_arg3);`
* `                freeRxMessage(_arg4);`
* `                    throw new RemoteException("Method registerCallback is unimplemented.");`
* `                    throw new RemoteException("Method unRegisterCallback is unimplemented.");`
* `                    throw new RemoteException("Method allocTxMessage is unimplemented.");`
* `                    throw new RemoteException("Method freeTxMessage is unimplemented.");`
* `                    throw new RemoteException("Method freeRxMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendStringMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendIntMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendByteMessage is unimplemented.");`
* `                    throw new RemoteException("Method recvMessage is unimplemented.");`
* `                    throw new RemoteException("Method putByteExtra is unimplemented.");`
* `                    throw new RemoteException("Method putShortExtra is unimplemented.");`
* `                    throw new RemoteException("Method putIntExtra is unimplemented.");`
* `                    throw new RemoteException("Method putStringExtra is unimplemented.");`
* `                    throw new RemoteException("Method getByteExtra is unimplemented.");`
* `                    throw new RemoteException("Method getShortExtra is unimplemented.");`
* `                    throw new RemoteException("Method getIntExtra is unimplemented.");`
* `                    throw new RemoteException("Method getStringExtra is unimplemented.");`
* `                    throw new RemoteException("Method getTLV is unimplemented.");`
* `                    throw new RemoteException("Method putTLV is unimplemented.");`

## `ISrmiManager` — `vendor.unisoc.frameworks.srmi`

Source: `decompiled/sources/vendor/unisoc/frameworks/srmi/ISrmiManager.java`
Descriptor: `vendor$unisoc$frameworks$srmi$ISrmiManager`
Stability hash: `151b4855369d15ef4d9be5bb9ec3c3559c87a191`  ·  version `1`

* `int allocTxMessage(int i, String str, int i2);`
* `int createSrmiChannel(int i, String str);`
* `int createSrmiChannelWithCb(int i, String str, ISrmiCallback iSrmiCallback);`
* `void destroySrmiChannel(int i, String str);`
* `void freeRxMessage(int i, String str, int i2);`
* `void freeTxMessage(int i, String str, int i2);`
* `byte getByteExtra(int i, String str, int i2, int i3);`
* `int getIntExtra(int i, String str, int i2, int i3);`
* `String getInterfaceHash();`
* `int getInterfaceVersion();`
* `int getShortExtra(int i, String str, int i2, int i3);`
* `ISrmiChannel getSrmiChannel(int i, String str);`
* `String getStringExtra(int i, String str, int i2, int i3);`
* `String getTLV(int i, String str, int i2, int i3);`
* `int putByteExtra(int i, String str, int i2, int i3, byte b);`
* `int putIntExtra(int i, String str, int i2, int i3, int i4);`
* `int putShortExtra(int i, String str, int i2, int i3, int i4);`
* `int putStringExtra(int i, String str, int i2, int i3, String str2);`
* `int putTLV(int i, String str, int i2, int i3, String str2);`
* `int recvMessage(int i, String str);`
* `void registerCallback(int i, String str, ISrmiCallback iSrmiCallback);`
* `int sendByteMessage(int i, String str, int i2, int i3, byte b);`
* `int sendIntMessage(int i, String str, int i2, int i3, int i4, int i5);`
* `int sendMessage(int i, String str, int i2);`
* `int sendStringMessage(int i, String str, int i2, int i3, String str2);`
* `void unRegisterCallback(int i, String str, ISrmiCallback iSrmiCallback);`
* `        markVintfStability();`
* `        attachInterface(this, DESCRIPTOR);`
* `        return new Proxy(obj);`
* `        return getDefaultTransactionName(transactionCode);`
* `                registerCallback(_arg0, _arg1, _arg2);`
* `                unRegisterCallback(_arg3, _arg4, _arg5);`
* `                destroySrmiChannel(_arg13, _arg14);`
* `                freeTxMessage(_arg18, _arg19, _arg20);`
* `                freeRxMessage(_arg21, _arg22, _arg23);`
* `                    throw new RemoteException("Method registerCallback is unimplemented.");`
* `                    throw new RemoteException("Method unRegisterCallback is unimplemented.");`
* `                    throw new RemoteException("Method createSrmiChannel is unimplemented.");`
* `                    throw new RemoteException("Method createSrmiChannelWithCb is unimplemented.");`
* `                    throw new RemoteException("Method getSrmiChannel is unimplemented.");`
* `                    throw new RemoteException("Method destroySrmiChannel is unimplemented.");`
* `                    throw new RemoteException("Method allocTxMessage is unimplemented.");`
* `                    throw new RemoteException("Method freeTxMessage is unimplemented.");`
* `                    throw new RemoteException("Method freeRxMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendStringMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendIntMessage is unimplemented.");`
* `                    throw new RemoteException("Method sendByteMessage is unimplemented.");`
* `                    throw new RemoteException("Method recvMessage is unimplemented.");`
* `                    throw new RemoteException("Method putByteExtra is unimplemented.");`
* `                    throw new RemoteException("Method putShortExtra is unimplemented.");`
* `                    throw new RemoteException("Method putIntExtra is unimplemented.");`
* `                    throw new RemoteException("Method putStringExtra is unimplemented.");`
* `                    throw new RemoteException("Method getByteExtra is unimplemented.");`
* `                    throw new RemoteException("Method getShortExtra is unimplemented.");`
* `                    throw new RemoteException("Method getIntExtra is unimplemented.");`
* `                    throw new RemoteException("Method getStringExtra is unimplemented.");`
* `                    throw new RemoteException("Method getTLV is unimplemented.");`
* `                    throw new RemoteException("Method putTLV is unimplemented.");`

## `IVoWiFiAttachCallback` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IVoWiFiAttachCallback.java`
Descriptor: `com.android.ims.internal.IVoWiFiAttachCallback`

* `void onVoWiFiAttachStateChanged(int i, int i2);`
* `        attachInterface(this, IVoWiFiAttachCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onVoWiFiAttachStateChanged(_arg0, _arg1);`

## `IVoWiFiAvailabilityCallback` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IVoWiFiAvailabilityCallback.java`
Descriptor: `com.android.ims.internal.IVoWiFiAvailabilityCallback`

* `void onVoWiFiAvailable(int i);`
* `void onVoWiFiUnavailable(int i);`
* `        attachInterface(this, IVoWiFiAvailabilityCallback.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onVoWiFiAvailable(_arg0);`
* `                        onVoWiFiUnavailable(_arg1);`

## `IWifiIPStateListener` — `com.android.ims.internal`

Source: `decompiled/sources/com/android/ims/internal/IWifiIPStateListener.java`
Descriptor: `com.android.ims.internal.IWifiIPStateListener`

* `void onWifiIPStateChange(boolean z, boolean z2);`
* `        attachInterface(this, IWifiIPStateListener.DESCRIPTOR);`
* `        return new Proxy(obj);`
* `                        onWifiIPStateChange(_arg0, _arg1);`

## `SmsAcknowledgeFailCause$$` — `vendor.unisoc.hardware.radio.ims`

Source: `decompiled/sources/vendor/unisoc/hardware/radio/ims/SmsAcknowledgeFailCause$$.java`

* `        throw new IllegalArgumentException("not an array: " + _aidl_v);`
* `            throw new IllegalArgumentException("wrong type: " + _aidl_cls);`
