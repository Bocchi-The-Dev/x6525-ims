# Class index — all 272 decompiled classes

Generated from the jadx output of `classes.dex` + `classes2.dex`. `LOC` is the size
of the decompiled `.java` file; `M` is the number of method declarations jadx
emitted. Sources live in `decompiled/sources/<path>`.

| Package | Classes | LOC | Methods |
|---|---:|---:|---:|
| `vendor.unisoc.hardware.radio.ims` | 80 | 15499 | 2115 |
| `vendor.sprd.hardware.radio.ims.V1_0` | 40 | 9861 | 953 |
| `com.spreadtrum.ims` | 37 | 20522 | 2689 |
| `com.android.ims.internal` | 24 | 5743 | 706 |
| `vendor.sprd.hardware.radio.ims.V1_1` | 13 | 7178 | 779 |
| `com.spreadtrum.ims.acs` | 12 | 2079 | 468 |
| `com.newcalllib.datachannel.V1_0` | 10 | 1602 | 225 |
| `com.spreadtrum.ims.n3am.vowifi` | 7 | 2086 | 225 |
| `com.spreadtrum.ims.datachannel` | 6 | 1343 | 213 |
| `com.android.unisoc.telephony` | 5 | 1557 | 175 |
| `com.spreadtrum.ims.srmi.imsdc` | 5 | 653 | 92 |
| `com.spreadtrum.ims.srmi.rcs` | 5 | 1916 | 294 |
| `com.spreadtrum.ims.vt` | 4 | 2032 | 306 |
| `com.spreadtrum.ims.srmi` | 3 | 810 | 90 |
| `com.spreadtrum.ims.ut` | 3 | 1705 | 205 |
| `vendor.unisoc.frameworks.srmi` | 3 | 2427 | 253 |
| `android.hidl.base.V1_0` | 2 | 526 | 74 |
| `com.android.unisoc.telephony.aidl` | 2 | 3699 | 429 |
| `com.spreadtrum.ims.gba` | 2 | 153 | 21 |
| `com.spreadtrum.ims.n3am.util` | 2 | 73 | 11 |
| `com.spreadtrum.ims.sip` | 2 | 356 | 43 |
| `com.unisoc.datachannel` | 2 | 729 | 69 |
| `com.android.unisoc.telephony.numberControl` | 1 | 190 | 32 |
| `com.spreadtrum.ims.smsDomainSelection` | 1 | 433 | 19 |
| `com.spreadtrum.ims.utils` | 1 | 125 | 8 |

---

## `vendor.unisoc.hardware.radio.ims` — 80 classes

*AIDL IMS radio HAL (types + IImsRadio 2.x)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `AccessNetworkExt` | 12 | 0 | `vendor/unisoc/hardware/radio/ims/AccessNetworkExt.java` |
| `ApnAuthTypeExt` | 9 | 0 | `vendor/unisoc/hardware/radio/ims/ApnAuthTypeExt.java` |
| `ApnTypes` | 17 | 0 | `vendor/unisoc/hardware/radio/ims/ApnTypes.java` |
| `CallForwardInfoUri` | 141 | 17 | `vendor/unisoc/hardware/radio/ims/CallForwardInfoUri.java` |
| `CallInfoType` | 9 | 0 | `vendor/unisoc/hardware/radio/ims/CallInfoType.java` |
| `CallState` | 11 | 0 | `vendor/unisoc/hardware/radio/ims/CallState.java` |
| `CallVoLTE` | 279 | 31 | `vendor/unisoc/hardware/radio/ims/CallVoLTE.java` |
| `CdmaSmsAddress` | 149 | 15 | `vendor/unisoc/hardware/radio/ims/CdmaSmsAddress.java` |
| `CdmaSmsMessage` | 143 | 17 | `vendor/unisoc/hardware/radio/ims/CdmaSmsMessage.java` |
| `CdmaSmsSubaddress` | 103 | 13 | `vendor/unisoc/hardware/radio/ims/CdmaSmsSubaddress.java` |
| `ClipStatus` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/ClipStatus.java` |
| `Clir` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/Clir.java` |
| `DataCallFailCauseExt` | 345 | 0 | `vendor/unisoc/hardware/radio/ims/DataCallFailCauseExt.java` |
| `DataProfileId` | 12 | 0 | `vendor/unisoc/hardware/radio/ims/DataProfileId.java` |
| `DataProfileInfo` | 231 | 26 | `vendor/unisoc/hardware/radio/ims/DataProfileInfo.java` |
| `DataProfileInfoExt` | 279 | 30 | `vendor/unisoc/hardware/radio/ims/DataProfileInfoExt.java` |
| `DataProfileInfoType` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/DataProfileInfoType.java` |
| `DataRequestReasonExt` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/DataRequestReasonExt.java` |
| `DelegateRegistrationStateInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/DelegateRegistrationStateInfo.java` |
| `Dial` | 109 | 13 | `vendor/unisoc/hardware/radio/ims/Dial.java` |
| `EmergencyCallRouting` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/EmergencyCallRouting.java` |
| `EmergencyServiceCategory` | 13 | 0 | `vendor/unisoc/hardware/radio/ims/EmergencyServiceCategory.java` |
| `EpsQosExt` | 99 | 13 | `vendor/unisoc/hardware/radio/ims/EpsQosExt.java` |
| `GbaResult` | 101 | 13 | `vendor/unisoc/hardware/radio/ims/GbaResult.java` |
| `GsmSmsMessage` | 90 | 12 | `vendor/unisoc/hardware/radio/ims/GsmSmsMessage.java` |
| `IImsRadio` | 3727 | 556 | `vendor/unisoc/hardware/radio/ims/IImsRadio.java` |
| `IImsRadioIndication` | 1696 | 251 | `vendor/unisoc/hardware/radio/ims/IImsRadioIndication.java` |
| `IImsRadioResponse` | 3497 | 546 | `vendor/unisoc/hardware/radio/ims/IImsRadioResponse.java` |
| `ImsCallExtInfo` | 101 | 13 | `vendor/unisoc/hardware/radio/ims/ImsCallExtInfo.java` |
| `ImsErrorCauseInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/ImsErrorCauseInfo.java` |
| `ImsHandoverToVoWifiResult` | 11 | 0 | `vendor/unisoc/hardware/radio/ims/ImsHandoverToVoWifiResult.java` |
| `ImsHandoverType` | 9 | 0 | `vendor/unisoc/hardware/radio/ims/ImsHandoverType.java` |
| `ImsNetworkInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/ImsNetworkInfo.java` |
| `ImsPdnStatus` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/ImsPdnStatus.java` |
| `ImsRadioError` | 89 | 0 | `vendor/unisoc/hardware/radio/ims/ImsRadioError.java` |
| `ImsRadioIndicationType` | 7 | 0 | `vendor/unisoc/hardware/radio/ims/ImsRadioIndicationType.java` |
| `ImsRadioResponseInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/ImsRadioResponseInfo.java` |
| `ImsRadioResponseType` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/ImsRadioResponseType.java` |
| `ImsSmsMessage` | 141 | 16 | `vendor/unisoc/hardware/radio/ims/ImsSmsMessage.java` |
| `LastCallFailCause` | 101 | 0 | `vendor/unisoc/hardware/radio/ims/LastCallFailCause.java` |
| `LastCallFailCauseInfo` | 81 | 11 | `vendor/unisoc/hardware/radio/ims/LastCallFailCauseInfo.java` |
| `LinkAddressExt` | 103 | 13 | `vendor/unisoc/hardware/radio/ims/LinkAddressExt.java` |
| `MvnoType` | 9 | 0 | `vendor/unisoc/hardware/radio/ims/MvnoType.java` |
| `NrQosExt` | 121 | 15 | `vendor/unisoc/hardware/radio/ims/NrQosExt.java` |
| `OptionsResponseInfo` | 101 | 13 | `vendor/unisoc/hardware/radio/ims/OptionsResponseInfo.java` |
| `OsAppIdExt` | 71 | 10 | `vendor/unisoc/hardware/radio/ims/OsAppIdExt.java` |
| `PdpProtocolTypeExt` | 12 | 0 | `vendor/unisoc/hardware/radio/ims/PdpProtocolTypeExt.java` |
| `PortRangeExt` | 83 | 11 | `vendor/unisoc/hardware/radio/ims/PortRangeExt.java` |
| `PublishAndSubscribeResponseInfo` | 111 | 14 | `vendor/unisoc/hardware/radio/ims/PublishAndSubscribeResponseInfo.java` |
| `QosBandwidthExt` | 81 | 11 | `vendor/unisoc/hardware/radio/ims/QosBandwidthExt.java` |
| `QosExt` | 172 | 40 | `vendor/unisoc/hardware/radio/ims/QosExt.java` |
| `QosFilterExt` | 177 | 20 | `vendor/unisoc/hardware/radio/ims/QosFilterExt.java` |
| `QosFilterIpsecSpiExt` | 133 | 33 | `vendor/unisoc/hardware/radio/ims/QosFilterIpsecSpiExt.java` |
| `QosFilterIpv6FlowLabelExt` | 133 | 33 | `vendor/unisoc/hardware/radio/ims/QosFilterIpv6FlowLabelExt.java` |
| `QosFilterTypeOfServiceExt` | 133 | 33 | `vendor/unisoc/hardware/radio/ims/QosFilterTypeOfServiceExt.java` |
| `QosSessionExt` | 109 | 13 | `vendor/unisoc/hardware/radio/ims/QosSessionExt.java` |
| `RadioAccessFamily` | 25 | 0 | `vendor/unisoc/hardware/radio/ims/RadioAccessFamily.java` |
| `RadioState` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/RadioState.java` |
| `RadioTechnology` | 26 | 0 | `vendor/unisoc/hardware/radio/ims/RadioTechnology.java` |
| `RadioTechnologyFamily` | 7 | 0 | `vendor/unisoc/hardware/radio/ims/RadioTechnologyFamily.java` |
| `RcsSipMessage` | 121 | 15 | `vendor/unisoc/hardware/radio/ims/RcsSipMessage.java` |
| `SendSmsResult` | 101 | 13 | `vendor/unisoc/hardware/radio/ims/SendSmsResult.java` |
| `SetupDataCallResultExt` | 266 | 28 | `vendor/unisoc/hardware/radio/ims/SetupDataCallResultExt.java` |
| `SimRefreshResult` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/SimRefreshResult.java` |
| `SimRefreshType` | 8 | 0 | `vendor/unisoc/hardware/radio/ims/SimRefreshType.java` |
| `SipDelegateImsConfigurationInfo` | 421 | 45 | `vendor/unisoc/hardware/radio/ims/SipDelegateImsConfigurationInfo.java` |
| `SliceInfoExt` | 121 | 14 | `vendor/unisoc/hardware/radio/ims/SliceInfoExt.java` |
| `SmsAcknowledgeFailCause` | 7 | 0 | `vendor/unisoc/hardware/radio/ims/SmsAcknowledgeFailCause.java` |
| `SmsAcknowledgeFailCause` | 39 | 4 | `vendor/unisoc/hardware/radio/ims/SmsAcknowledgeFailCause$$.java` |
| `SrvccState` | 9 | 0 | `vendor/unisoc/hardware/radio/ims/SrvccState.java` |
| `SuppSvcNotification` | 111 | 14 | `vendor/unisoc/hardware/radio/ims/SuppSvcNotification.java` |
| `TerminatedReason` | 81 | 11 | `vendor/unisoc/hardware/radio/ims/TerminatedReason.java` |
| `TrafficDescriptorExt` | 89 | 12 | `vendor/unisoc/hardware/radio/ims/TrafficDescriptorExt.java` |
| `UceCapabilitiesInfo` | 81 | 11 | `vendor/unisoc/hardware/radio/ims/UceCapabilitiesInfo.java` |
| `UceCapabilitiesResponseInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/UceCapabilitiesResponseInfo.java` |
| `UssdModeType` | 11 | 0 | `vendor/unisoc/hardware/radio/ims/UssdModeType.java` |
| `UusDcs` | 10 | 0 | `vendor/unisoc/hardware/radio/ims/UusDcs.java` |
| `UusInfo` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/UusInfo.java` |
| `UusType` | 12 | 0 | `vendor/unisoc/hardware/radio/ims/UusType.java` |
| `VideoPhoneDial` | 91 | 12 | `vendor/unisoc/hardware/radio/ims/VideoPhoneDial.java` |

## `vendor.sprd.hardware.radio.ims.V1_0` — 40 classes

*HIDL IMS radio HAL @1.0*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ApnAuthType` | 49 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ApnAuthType.java` |
| `ApnTypes` | 113 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ApnTypes.java` |
| `CallForwardInfoUri` | 103 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/CallForwardInfoUri.java` |
| `CallState` | 65 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/CallState.java` |
| `CallVoLTE` | 143 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/CallVoLTE.java` |
| `ClipStatus` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ClipStatus.java` |
| `Clir` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/Clir.java` |
| `DataProfileId` | 73 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/DataProfileId.java` |
| `DataProfileInfo` | 134 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/DataProfileInfo.java` |
| `DataProfileInfoType` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/DataProfileInfoType.java` |
| `Dial` | 101 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/Dial.java` |
| `EmergencyCallRouting` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/EmergencyCallRouting.java` |
| `EmergencyServiceCategory` | 81 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/EmergencyServiceCategory.java` |
| `IImsRadio` | 2394 | 319 | `vendor/sprd/hardware/radio/ims/V1_0/IImsRadio.java` |
| `IImsRadioIndication` | 1017 | 139 | `vendor/sprd/hardware/radio/ims/V1_0/IImsRadioIndication.java` |
| `IImsRadioResponse` | 2324 | 313 | `vendor/sprd/hardware/radio/ims/V1_0/IImsRadioResponse.java` |
| `ImsErrorCauseInfo` | 87 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/ImsErrorCauseInfo.java` |
| `ImsHandoverToVoWifiResult` | 65 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsHandoverToVoWifiResult.java` |
| `ImsHandoverType` | 52 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsHandoverType.java` |
| `ImsNetworkInfo` | 87 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/ImsNetworkInfo.java` |
| `ImsPdnStatus` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsPdnStatus.java` |
| `ImsRadioError` | 689 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsRadioError.java` |
| `ImsRadioIndicationType` | 33 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsRadioIndicationType.java` |
| `ImsRadioResponseInfo` | 86 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/ImsRadioResponseInfo.java` |
| `ImsRadioResponseType` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/ImsRadioResponseType.java` |
| `LastCallFailCause` | 788 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/LastCallFailCause.java` |
| `LastCallFailCauseInfo` | 84 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/LastCallFailCauseInfo.java` |
| `MvnoType` | 49 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/MvnoType.java` |
| `RadioAccessFamily` | 172 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/RadioAccessFamily.java` |
| `RadioState` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/RadioState.java` |
| `RadioTechnology` | 177 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/RadioTechnology.java` |
| `RadioTechnologyFamily` | 33 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/RadioTechnologyFamily.java` |
| `SimRefreshResult` | 87 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/SimRefreshResult.java` |
| `SimRefreshType` | 41 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/SimRefreshType.java` |
| `SrvccState` | 49 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/SrvccState.java` |
| `SuppSvcNotification` | 93 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/SuppSvcNotification.java` |
| `UusDcs` | 57 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/UusDcs.java` |
| `UusInfo` | 87 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/UusInfo.java` |
| `UusType` | 73 | 2 | `vendor/sprd/hardware/radio/ims/V1_0/UusType.java` |
| `VideoPhoneDial` | 88 | 11 | `vendor/sprd/hardware/radio/ims/V1_0/VideoPhoneDial.java` |

## `com.spreadtrum.ims` — 37 classes

*Application core (services, adapters, RIL plumbing)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `CarrierConfigStrings` | 25 | 0 | `com/spreadtrum/ims/CarrierConfigStrings.java` |
| `IMSLogController` | 69 | 11 | `com/spreadtrum/ims/IMSLogController.java` |
| `ImsAdapter` | 229 | 57 | `com/spreadtrum/ims/ImsAdapter.java` |
| `ImsAdapterService` | 475 | 77 | `com/spreadtrum/ims/ImsAdapterService.java` |
| `ImsAidlServiceIndication` | 575 | 57 | `com/spreadtrum/ims/ImsAidlServiceIndication.java` |
| `ImsAidlServiceResponse` | 848 | 135 | `com/spreadtrum/ims/ImsAidlServiceResponse.java` |
| `ImsApp` | 55 | 1 | `com/spreadtrum/ims/ImsApp.java` |
| `ImsCallParameterManager` | 206 | 23 | `com/spreadtrum/ims/ImsCallParameterManager.java` |
| `ImsCallSessionImpl` | 3077 | 206 | `com/spreadtrum/ims/ImsCallSessionImpl.java` |
| `ImsConfigImpl` | 500 | 46 | `com/spreadtrum/ims/ImsConfigImpl.java` |
| `ImsDriverCall` | 382 | 22 | `com/spreadtrum/ims/ImsDriverCall.java` |
| `ImsEcbmImpl` | 13 | 2 | `com/spreadtrum/ims/ImsEcbmImpl.java` |
| `ImsRadioConstants` | 160 | 0 | `com/spreadtrum/ims/ImsRadioConstants.java` |
| `ImsRadioIndication` | 473 | 46 | `com/spreadtrum/ims/ImsRadioIndication.java` |
| `ImsRadioInterface` | 3506 | 661 | `com/spreadtrum/ims/ImsRadioInterface.java` |
| `ImsRadioResponse` | 808 | 240 | `com/spreadtrum/ims/ImsRadioResponse.java` |
| `ImsRadioServiceProxy` | 1617 | 119 | `com/spreadtrum/ims/ImsRadioServiceProxy.java` |
| `ImsRegister` | 284 | 24 | `com/spreadtrum/ims/ImsRegister.java` |
| `ImsRegistrationImpl` | 81 | 13 | `com/spreadtrum/ims/ImsRegistrationImpl.java` |
| `ImsService` | 12 | 1 | `com/spreadtrum/ims/ImsService$$ExternalSyntheticLambda0.java` |
| `ImsService` | 1537 | 239 | `com/spreadtrum/ims/ImsService.java` |
| `ImsServiceCallTracker` | 1464 | 104 | `com/spreadtrum/ims/ImsServiceCallTracker.java` |
| `ImsServiceImpl` | 1969 | 338 | `com/spreadtrum/ims/ImsServiceImpl.java` |
| `ImsServiceState` | 15 | 1 | `com/spreadtrum/ims/ImsServiceState.java` |
| `ImsUtils` | 23 | 1 | `com/spreadtrum/ims/ImsUtils.java` |
| `IwlanDataService` | 506 | 51 | `com/spreadtrum/ims/IwlanDataService.java` |
| `IwlanNetworkService` | 220 | 28 | `com/spreadtrum/ims/IwlanNetworkService.java` |
| `IwlanQualifiedNetworksService` | 288 | 34 | `com/spreadtrum/ims/IwlanQualifiedNetworksService.java` |
| `Manifest` | 10 | 0 | `com/spreadtrum/ims/Manifest.java` |
| `OptionsResult` | 92 | 17 | `com/spreadtrum/ims/OptionsResult.java` |
| `PublishAndSubscribeResult` | 103 | 19 | `com/spreadtrum/ims/PublishAndSubscribeResult.java` |
| `R` | 5 | 0 | `com/spreadtrum/ims/R.java` |
| `RILRequest` | 147 | 13 | `com/spreadtrum/ims/RILRequest.java` |
| `RcsCapabilityExchangeImpl` | 482 | 59 | `com/spreadtrum/ims/RcsCapabilityExchangeImpl.java` |
| `RcsFeatureImpl` | 119 | 16 | `com/spreadtrum/ims/RcsFeatureImpl.java` |
| `SetUceCapabilitiesResult` | 79 | 15 | `com/spreadtrum/ims/SetUceCapabilitiesResult.java` |
| `TerminatedReasonResult` | 68 | 13 | `com/spreadtrum/ims/TerminatedReasonResult.java` |

## `com.android.ims.internal` — 24 classes

*Vendor copies of AOSP internal IMS AIDL*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ContactId` | 71 | 10 | `com/android/ims/internal/ContactId.java` |
| `DataCallResponse` | 469 | 55 | `com/android/ims/internal/DataCallResponse.java` |
| `GbaAuthResult` | 116 | 18 | `com/android/ims/internal/GbaAuthResult.java` |
| `IImsDataCallListChangedCallback` | 107 | 14 | `com/android/ims/internal/IImsDataCallListChangedCallback.java` |
| `IImsEmergencySupportListener` | 106 | 14 | `com/android/ims/internal/IImsEmergencySupportListener.java` |
| `IImsEventListener` | 132 | 18 | `com/android/ims/internal/IImsEventListener.java` |
| `IImsPdnStateListener` | 104 | 14 | `com/android/ims/internal/IImsPdnStateListener.java` |
| `IImsRegisterListener` | 104 | 14 | `com/android/ims/internal/IImsRegisterListener.java` |
| `IImsServiceEx` | 2232 | 262 | `com/android/ims/internal/IImsServiceEx.java` |
| `IImsServiceListenerEx` | 418 | 58 | `com/android/ims/internal/IImsServiceListenerEx.java` |
| `IImsUtEx` | 226 | 23 | `com/android/ims/internal/IImsUtEx.java` |
| `IImsUtListenerEx` | 363 | 46 | `com/android/ims/internal/IImsUtListenerEx.java` |
| `IIwlanAttachActionListener` | 106 | 14 | `com/android/ims/internal/IIwlanAttachActionListener.java` |
| `IIwlanMmsActionListener` | 106 | 14 | `com/android/ims/internal/IIwlanMmsActionListener.java` |
| `IN3AMVideoStateNoitfy` | 140 | 18 | `com/android/ims/internal/IN3AMVideoStateNoitfy.java` |
| `IVoWiFiAttachCallback` | 106 | 14 | `com/android/ims/internal/IVoWiFiAttachCallback.java` |
| `IVoWiFiAvailabilityCallback` | 132 | 18 | `com/android/ims/internal/IVoWiFiAvailabilityCallback.java` |
| `IWifiIPStateListener` | 106 | 14 | `com/android/ims/internal/IWifiIPStateListener.java` |
| `ImsCallForwardInfoEx` | 70 | 10 | `com/android/ims/internal/ImsCallForwardInfoEx.java` |
| `ImsCallIdsInfor` | 104 | 10 | `com/android/ims/internal/ImsCallIdsInfor.java` |
| `ImsManagerEx` | 280 | 25 | `com/android/ims/internal/ImsManagerEx.java` |
| `ImsSmsResponse` | 26 | 4 | `com/android/ims/internal/ImsSmsResponse.java` |
| `ImsSrvccCallInfo` | 75 | 11 | `com/android/ims/internal/ImsSrvccCallInfo.java` |
| `PhoneNumber` | 44 | 8 | `com/android/ims/internal/PhoneNumber.java` |

## `vendor.sprd.hardware.radio.ims.V1_1` — 13 classes

*HIDL IMS radio HAL @1.1 (RCS/termination additions)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `DelegateRegistrationStateInfo` | 87 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/DelegateRegistrationStateInfo.java` |
| `GbaResult` | 91 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/GbaResult.java` |
| `IImsRadio` | 2514 | 269 | `vendor/sprd/hardware/radio/ims/V1_1/IImsRadio.java` |
| `IImsRadioIndication` | 1210 | 143 | `vendor/sprd/hardware/radio/ims/V1_1/IImsRadioIndication.java` |
| `IImsRadioResponse` | 2440 | 265 | `vendor/sprd/hardware/radio/ims/V1_1/IImsRadioResponse.java` |
| `OptionsResponseInfo` | 105 | 12 | `vendor/sprd/hardware/radio/ims/V1_1/OptionsResponseInfo.java` |
| `PublishAndSubscribeResponseInfo` | 94 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/PublishAndSubscribeResponseInfo.java` |
| `RcsSipMessage` | 112 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/RcsSipMessage.java` |
| `SipDelegateImsConfigurationInfo` | 206 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/SipDelegateImsConfigurationInfo.java` |
| `TerminatedReason` | 85 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/TerminatedReason.java` |
| `UceCapabilitiesInfo` | 83 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/UceCapabilitiesInfo.java` |
| `UceCapabilitiesResponseInfo` | 86 | 11 | `vendor/sprd/hardware/radio/ims/V1_1/UceCapabilitiesResponseInfo.java` |
| `UssdModeType` | 65 | 2 | `vendor/sprd/hardware/radio/ims/V1_1/UssdModeType.java` |

## `com.spreadtrum.ims.acs` — 12 classes

*RCS/ACS provisioning*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `AcsController` | 185 | 26 | `com/spreadtrum/ims/acs/AcsController.java` |
| `AcsProvisioningConnection` | 124 | 18 | `com/spreadtrum/ims/acs/AcsProvisioningConnection.java` |
| `AcsProvisioningManager` | 942 | 103 | `com/spreadtrum/ims/acs/AcsProvisioningManager.java` |
| `AcsProvisioningMsisdnInput` | 55 | 5 | `com/spreadtrum/ims/acs/AcsProvisioningMsisdnInput.java` |
| `AcsProvisioningSMS` | 106 | 10 | `com/spreadtrum/ims/acs/AcsProvisioningSMS.java` |
| `AcsProvisioningUtils` | 30 | 4 | `com/spreadtrum/ims/acs/AcsProvisioningUtils.java` |
| `AcsUtils` | 67 | 6 | `com/spreadtrum/ims/acs/AcsUtils.java` |
| `ContactUtil` | 375 | 254 | `com/spreadtrum/ims/acs/ContactUtil.java` |
| `ProvisioningInfo` | 94 | 22 | `com/spreadtrum/ims/acs/ProvisioningInfo.java` |
| `RcsPermissionDeniedException` | 20 | 6 | `com/spreadtrum/ims/acs/RcsPermissionDeniedException.java` |
| `RcsServiceException` | 36 | 8 | `com/spreadtrum/ims/acs/RcsServiceException.java` |
| `TerminalInfo` | 45 | 6 | `com/spreadtrum/ims/acs/TerminalInfo.java` |

## `com.newcalllib.datachannel.V1_0` — 10 classes

*Call-data-channel AIDL (newcalllib)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `IAudioCallParameter` | 139 | 25 | `com/newcalllib/datachannel/V1_0/IAudioCallParameter.java` |
| `IDCSendDataCallback` | 102 | 14 | `com/newcalllib/datachannel/V1_0/IDCSendDataCallback.java` |
| `IImsCallParameter` | 106 | 14 | `com/newcalllib/datachannel/V1_0/IImsCallParameter.java` |
| `IImsDCObserver` | 134 | 18 | `com/newcalllib/datachannel/V1_0/IImsDCObserver.java` |
| `IImsDataChannel` | 420 | 49 | `com/newcalllib/datachannel/V1_0/IImsDataChannel.java` |
| `IImsDataChannelCallback` | 130 | 18 | `com/newcalllib/datachannel/V1_0/IImsDataChannelCallback.java` |
| `IImsDataChannelServiceController` | 142 | 18 | `com/newcalllib/datachannel/V1_0/IImsDataChannelServiceController.java` |
| `IImsVideoCallParameterCallback` | 138 | 18 | `com/newcalllib/datachannel/V1_0/IImsVideoCallParameterCallback.java` |
| `IVideoCallParameter` | 247 | 43 | `com/newcalllib/datachannel/V1_0/IVideoCallParameter.java` |
| `ImsDCStatus` | 44 | 8 | `com/newcalllib/datachannel/V1_0/ImsDCStatus.java` |

## `com.spreadtrum.ims.n3am.vowifi` — 7 classes

*VoWiFi (n3am) control plane*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `Constants` | 114 | 0 | `com/spreadtrum/ims/n3am/vowifi/Constants.java` |
| `CountryCodeHelper` | 193 | 15 | `com/spreadtrum/ims/n3am/vowifi/CountryCodeHelper.java` |
| `PhoneStateMonitor` | 1021 | 94 | `com/spreadtrum/ims/n3am/vowifi/PhoneStateMonitor.java` |
| `RequestResolver` | 320 | 24 | `com/spreadtrum/ims/n3am/vowifi/RequestResolver.java` |
| `Utilities` | 264 | 69 | `com/spreadtrum/ims/n3am/vowifi/Utilities.java` |
| `VideoStateNotifyService` | 74 | 7 | `com/spreadtrum/ims/n3am/vowifi/VideoStateNotifyService.java` |
| `WFCStateMonitorService` | 100 | 16 | `com/spreadtrum/ims/n3am/vowifi/WFCStateMonitorService.java` |

## `com.spreadtrum.ims.datachannel` — 6 classes

*Call data channel + call parameter services*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `DataChannelNegotiateResult` | 201 | 39 | `com/spreadtrum/ims/datachannel/DataChannelNegotiateResult.java` |
| `ImsCallParameterService` | 62 | 11 | `com/spreadtrum/ims/datachannel/ImsCallParameterService.java` |
| `ImsDataChannel` | 195 | 38 | `com/spreadtrum/ims/datachannel/ImsDataChannel.java` |
| `ImsDataChannelCallBack` | 26 | 5 | `com/spreadtrum/ims/datachannel/ImsDataChannelCallBack.java` |
| `ImsDataChannelConfiguration` | 139 | 27 | `com/spreadtrum/ims/datachannel/ImsDataChannelConfiguration.java` |
| `ImsDataChannelService` | 720 | 93 | `com/spreadtrum/ims/datachannel/ImsDataChannelService.java` |

## `com.android.unisoc.telephony` — 5 classes

*Unisoc telephony helpers (RadioInteractor, indications)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ModemStatusIndication` | 27 | 5 | `com/android/unisoc/telephony/ModemStatusIndication.java` |
| `RadioInteractor` | 1032 | 93 | `com/android/unisoc/telephony/RadioInteractor.java` |
| `RadioInteractorListener` | 450 | 69 | `com/android/unisoc/telephony/RadioInteractorListener.java` |
| `Sib24StatusIndication` | 27 | 5 | `com/android/unisoc/telephony/Sib24StatusIndication.java` |
| `UtilLog` | 21 | 3 | `com/android/unisoc/telephony/UtilLog.java` |

## `com.spreadtrum.ims.srmi.imsdc` — 5 classes

*SRMI plumbing for data channel*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `Constants` | 72 | 0 | `com/spreadtrum/ims/srmi/imsdc/Constants.java` |
| `ImsSRMIIndication` | 98 | 9 | `com/spreadtrum/ims/srmi/imsdc/ImsSRMIIndication.java` |
| `ImsSRMIInterface` | 162 | 15 | `com/spreadtrum/ims/srmi/imsdc/ImsSRMIInterface.java` |
| `ImsSRMIResponse` | 140 | 10 | `com/spreadtrum/ims/srmi/imsdc/ImsSRMIResponse.java` |
| `Utilities` | 181 | 58 | `com/spreadtrum/ims/srmi/imsdc/Utilities.java` |

## `com.spreadtrum.ims.srmi.rcs` — 5 classes

*SRMI plumbing for RCS*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `Constants` | 195 | 0 | `com/spreadtrum/ims/srmi/rcs/Constants.java` |
| `ImsSRMIIndication` | 365 | 23 | `com/spreadtrum/ims/srmi/rcs/ImsSRMIIndication.java` |
| `ImsSRMIInterface` | 484 | 51 | `com/spreadtrum/ims/srmi/rcs/ImsSRMIInterface.java` |
| `ImsSRMIResponse` | 271 | 22 | `com/spreadtrum/ims/srmi/rcs/ImsSRMIResponse.java` |
| `Utilities` | 601 | 198 | `com/spreadtrum/ims/srmi/rcs/Utilities.java` |

## `com.spreadtrum.ims.vt` — 4 classes

*Video telephony*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ImsVideoCallProvider` | 634 | 103 | `com/spreadtrum/ims/vt/ImsVideoCallProvider.java` |
| `VTManagerProxy` | 396 | 62 | `com/spreadtrum/ims/vt/VTManagerProxy.java` |
| `VideoCallCameraManager` | 427 | 51 | `com/spreadtrum/ims/vt/VideoCallCameraManager.java` |
| `VideoCallEngine` | 575 | 90 | `com/spreadtrum/ims/vt/VideoCallEngine.java` |

## `com.spreadtrum.ims.srmi` — 3 classes

*SRMI client (shared-memory CP messaging)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `SRMIRequest` | 102 | 10 | `com/spreadtrum/ims/srmi/SRMIRequest.java` |
| `SrmiServiceProxy` | 691 | 79 | `com/spreadtrum/ims/srmi/SrmiServiceProxy.java` |
| `Utils` | 17 | 1 | `com/spreadtrum/ims/srmi/Utils.java` |

## `com.spreadtrum.ims.ut` — 3 classes

*UT / supplementary services*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ImsUtImpl` | 1263 | 159 | `com/spreadtrum/ims/ut/ImsUtImpl.java` |
| `ImsUtListenerEx` | 105 | 12 | `com/spreadtrum/ims/ut/ImsUtListenerEx.java` |
| `SuppSvcNetworkManager` | 337 | 34 | `com/spreadtrum/ims/ut/SuppSvcNetworkManager.java` |

## `vendor.unisoc.frameworks.srmi` — 3 classes

*SRMI framework AIDL*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `ISrmiCallback` | 202 | 26 | `vendor/unisoc/frameworks/srmi/ISrmiCallback.java` |
| `ISrmiChannel` | 989 | 105 | `vendor/unisoc/frameworks/srmi/ISrmiChannel.java` |
| `ISrmiManager` | 1236 | 122 | `vendor/unisoc/frameworks/srmi/ISrmiManager.java` |

## `android.hidl.base.V1_0` — 2 classes

*HIDL base stubs*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `DebugInfo` | 123 | 13 | `android/hidl/base/V1_0/DebugInfo.java` |
| `IBase` | 403 | 61 | `android/hidl/base/V1_0/IBase.java` |

## `com.android.unisoc.telephony.aidl` — 2 classes

*RadioInteractor AIDL*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `IRadioInteractor` | 2910 | 315 | `com/android/unisoc/telephony/aidl/IRadioInteractor.java` |
| `IRadioInteractorListener` | 789 | 114 | `com/android/unisoc/telephony/aidl/IRadioInteractorListener.java` |

## `com.spreadtrum.ims.gba` — 2 classes

*GBA / ISIM bootstrapping*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `GbaHandler` | 88 | 11 | `com/spreadtrum/ims/gba/GbaHandler.java` |
| `UnisocGbaService` | 65 | 10 | `com/spreadtrum/ims/gba/UnisocGbaService.java` |

## `com.spreadtrum.ims.n3am.util` — 2 classes

*n3am helpers*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `NativeHelper` | 22 | 3 | `com/spreadtrum/ims/n3am/util/NativeHelper.java` |
| `Utils` | 51 | 8 | `com/spreadtrum/ims/n3am/util/Utils.java` |

## `com.spreadtrum.ims.sip` — 2 classes

*SIP delegate / transport (RCS)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `SipDelegateImpl` | 276 | 34 | `com/spreadtrum/ims/sip/SipDelegateImpl.java` |
| `SipTransportImpl` | 80 | 9 | `com/spreadtrum/ims/sip/SipTransportImpl.java` |

## `com.unisoc.datachannel` — 2 classes

*Data channel manager / peer connection*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `DataChannelManager` | 466 | 46 | `com/unisoc/datachannel/DataChannelManager.java` |
| `PeerConnectionHandler` | 263 | 23 | `com/unisoc/datachannel/PeerConnectionHandler.java` |

## `com.android.unisoc.telephony.numberControl` — 1 classes

*VoWiFi number-control info*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `VowifiNumberControlInfo` | 190 | 32 | `com/android/unisoc/telephony/numberControl/VowifiNumberControlInfo.java` |

## `com.spreadtrum.ims.smsDomainSelection` — 1 classes

*SMS domain selection*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `DomainSelectionSmsManager` | 433 | 19 | `com/spreadtrum/ims/smsDomainSelection/DomainSelectionSmsManager.java` |

## `com.spreadtrum.ims.utils` — 1 classes

*Misc utilities (Base58)*

| Class | LOC | M | Source |
|---|---:|---:|---|
| `Base58` | 125 | 8 | `com/spreadtrum/ims/utils/Base58.java` |
