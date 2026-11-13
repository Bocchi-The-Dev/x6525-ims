# Architecture — how VoLTE/VoWiFi is put together on this device

Scope: the two artifacts in this folder (`ims.apk`, `ims_bridged`) and the
Android/vendor boundaries they plug into. The kernel module `ims_bridge` and the
modem firmware are referenced but not present here.

---

## 1. Layered view

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ Apps: Dialer / Messages / carrier apps                                      │
└───────────────▲─────────────────────────────────────────────────────────────┘
                │ Telephony APIs (ImsManager, TelephonyManager, ImsMmTelManager)
┌───────────────┴─────────────────────────────────────────────────────────────┐
│ system_server / frameworks:                                                 │
│   • ImsResolver + ImsServiceController  → binds `android.telephony.ims.ImsService`
│   • ImsPhoneCallTracker / MmTelFeature  → IImsMmTelFeature                   │
│   • DataServiceController               → android.telephony.data.DataService │
│   • NetworkService / QualifiedNetworks  → IWLAN availability                 │
└───────────────▲─────────────────────────────────────────────────────────────┘
                │ AIDL: IImsServiceController, IImsMmTelFeature, IImsConfig,
                │       IImsRegistration, ISipTransport, IImsServiceEx (vendor)
┌───────────────┴─────────────────────────────────────────────────────────────┐
│ com.spreadtrum.ims  (ims.apk)                                               │
│   ImsAdapterService → ImsService (ImsAdapter)                               │
│   ├─ MMTEL/ECBM/UT/RCS feature implementations                              │
│   ├─ ImsRadioInterface ⇄ ImsRadioServiceProxy                               │
│   ├─ IwlanDataService / IwlanNetworkService / IwlanQualifiedNetworksService  │
│   └─ n3am.vowifi (SRMI control plane), datachannel, vt, gba                 │
└───────────────▲─────────────────────────────────────────────────────────────┘
                │ HIDL @1.0/@1.1 `vendor.sprd.hardware.radio.ims`  (slot1/slot2)
                │ or AIDL `vendor.unisoc.hardware.radio.ims`       (2.0/2.1)
┌───────────────┴─────────────────────────────────────────────────────────────┐
│ Vendor RIL / CP (Unisoc): SIP stack, IPSec, IMS PDN, SRMI shared memory      │
└───────────────▲─────────────────────────────────────────────────────────────┘
                │ packets, marks, tuples, SPIs
┌───────────────┴─────────────────────────────────────────────────────────────┐
│ Kernel: rmnet / dummy0 / iptables / policy routing / ims_bridge.ko          │
│         ▲ generic netlink family "imsbr"                                    │
│         │                                                                   │
│   ims_bridged (root daemon, /dev/socket/imsbr)                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. The framework contract

`ImsAdapterService` is declared with

```xml
<service android:name="com.spreadtrum.ims.ImsAdapterService"
         android:permission="android.permission.BIND_IMS_SERVICE"
         android:exported="true">
    <meta-data android:name="android.telephony.ims.MMTEL_FEATURE"           android:value="true"/>
    <meta-data android:name="android.telephony.ims.EMERGENCY_MMTEL_FEATURE" android:value="true"/>
    <intent-filter><action android:name="android.telephony.ims.ImsService"/></intent-filter>
</service>
```

so `ImsResolver` binds it whenever the device has an IMS-capable SIM slot. The
binder it returns is an `IImsServiceController.Stub` that forwards:

| Framework call | Target |
|----------------|--------|
| `createMmTelFeature(slotId, subId)` | `ImsService.createMmTelFeature` → `ImsMmTelFeatureImpl` |
| `createEmergencyOnlyMmTelFeature(slotId)` | emergency-only MMTEL |
| `createRcsFeature(slotId, subId)` | `RcsFeatureImpl` |
| `getConfig(slotId, subId)` | `ImsConfigImpl.getIImsConfig()` |
| `getRegistration(slotId, subId)` | `ImsRegistrationImpl.getBinder()` |
| `getSipTransport(slotId)` | `SipTransportImpl.getBinder()` |
| `enableIms` / `disableIms` / `resetIms` | guarded by `MODIFY_PHONE_STATE` |
| `add/removeFeatureStatusCallback` | `ImsAdapter` feature status fan-out |
| `querySupportedImsFeatures` | `ImsFeatureConfiguration` |
| `getImsServiceCapabilities` | sanitised against `CAPABILITY_MAX_INDEX` (bits 1 = emergency-over-MMTEL, 2 = SIP delegate) |

`absent` methods are deliberate: `notifyImsServiceReadyForFeatureCreation()` is a
no-op, because the vendor initialises on first feature creation instead.

### Vendor extension surface

On top of AOSP, the app publishes two extra binder services into
`servicemanager`:

| Name | Interface | Guard |
|------|-----------|-------|
| `ImsManagerEx.IMS_SERVICE_EX` | `com.android.ims.internal.IImsServiceEx` | `com.spreadtrum.ims.permisson.IMS_COMMON` |
| `ImsManagerEx.IMS_UT_EX` | `com.android.ims.internal.IImsUtEx` | same |

`IImsServiceEx` adds: current IMS feature, VoLTE registration state per phone,
PAU, IMS event listeners, **VoWiFi availability/attach callbacks**, IWLAN
attach/MMS action listeners, WiFi-IP state listeners, GBA authentication
requests, IMS data call setup/teardown, emergency support, contact/phone-number
validation and `setCallInfor`.

These are the calls the carrier apps and the vendor telephony stack use; they are
invisible to a stock GSI unless the APK is privileged (see §10).

---

## 3. IMS radio HAL

`ImsRadioInterface` (1,617 lines of plumbing in `ImsRadioServiceProxy`) speaks
**two** HAL generations and picks the best available:

| Generation | Package | Service names | Detection |
|-----------|---------|---------------|-----------|
| HIDL 1.1 | `vendor.sprd.hardware.radio.ims@1.1::IImsRadio` | `slot1`, `slot2`, `slot3` | `getService(name, true)` |
| HIDL 1.0 | `vendor.sprd.hardware.radio.ims@1.0::IImsRadio` | same | fallback |
| AIDL 2.0 / 2.1 | `vendor.unisoc.hardware.radio.ims.IImsRadio` | `getService()` + `getInterfaceVersion()` | preferred when the HAL advertises 2.x |

`mRadioVersion` is a map keyed by a service index (0 = HIDL, 1 = AIDL), so both
can coexist; `isImsRadioVersion2_0()` and `getServiceHalVersion()` gate
version-specific calls.

### Request machinery

`RILRequest` is a **pooled** request object (max 4 idle) carrying:

```java
int mSerial;          // monotonically increasing, wrapped at Integer.MAX_VALUE
int mRequest;         // request code (ImsRadioInterface.requestToString)
Message mResult;      // caller's response Message
WorkSource mWorkSource; long mStartTimeMs; int mWakeLockType;
```

`ImsRadioInterface` keeps a sparse `mRequestList`, acquires a partial wake lock per
in-flight request (`acquireWakeLock(rr, 0)`), and releases it on response/ack.
Responses arrive through `IImsRadioResponse` → `processResponse()` →
`processResponseDone()`; unsolicited events arrive through `IImsRadioIndication` →
`processIndication()`, which **acks every indication back to the HAL**
(`sendAck`) — a HIDL requirement.

Timeouts/failures are converted with `CommandException.fromRilErrno()`; a HAL
`RuntimeException` maps to error 39 (`GENERIC_FAILURE`) with response type 0 and
tears down the proxy (`resetProxyAndRequestList`).

### What the HAL exposes

* calls: `dial`, `dialRTT`, `emergencyDial`, `emergencyDialRTT`, `dialVP`
  (video-phone dial), `acceptCall`, `rejectCall`, `hangup*`, `conference`,
  `explicitCallTransfer`, `Ims{Initial,Add}GroupCall`, `ImsHoldSingleCall`,
  `ImsMuteSingleCall`, `ImsSilenceSingleCall`, `ImsEnableLocalConference`,
  `requestVolteCallMediaChange`, `volteCallFallBackToVoice`,
  `callMediaChangeRequestTimeOut`, `enableLocalHold`, `holdActiveCall`;
* SMS: `sendSms`, `acknowledgeSms`, `getSmsBearer`, `setSmsBearer`,
  `setImsSmscAddress`;
* supplementary services: CLIR/CLIP/COLP/COLR, call waiting, call forwarding
  (incl. `setCallForwardUri` / `getCallForwardStatusUri`), facility lock,
  `sendUssd`, `changeBarringPassword`;
* registration & network: `getImsRegistrationState`, `initISIM`,
  `getVoLTEAllowedPLMN`, `getRTTAllowedPLMN`, `getImsRegAddress`,
  `setImsRegAddress`, `getImsPcscfAddress`, `setImsPcscfAddress`, `getPAU`,
  `setPAU`, `getSrvccCapbility`, `getImsNetworkInfo`, `notifyImsNetworkInfo`,
  handover (`requestImsHandover`, `notifyImsHandoverStatus`,
  `notifyHandoverCallInfo`), `enableExceptionEvents`, `getImsStackVersion`;
* VoWiFi: `notifyVoWifiEnable`, `notifyVoWifiCallStateChanged`,
  `notifyVoWifiWhiteList`, `enableWiFiParamReport`, `notifyDataRouter`;
* data: `setupImsDataCall`, `deactivateImsDataCall`, `getDataChannelCapability`;
* RCS/SIP delegate: `bootstrapAuthentication`, `setUceCapabilities`,
  `publishCapabilities`, `subscribeForCapabilities`, `sendOptionsCapabilityRequest`,
  `sendSipMessage`, `updateSipDelegateRegistration`,
  `triggerSipDelegateDeregistration`, `triggerFullNetworkRegistration`,
  `setCarrierImsUserAgent`, `setLocalTone`;
* device: `setVideoResolution`, `getVideoResolution`, `setMute`, DTMF,
  `getLastCallFailCause`, `sendImsEncryptCallInfo`, `sendCmdAsyncIms`.

The AIDL `vendor.unisoc.hardware.radio.ims.IImsRadio` is the richest surface
(~200 methods), the HIDL `@1.0` the smallest.

---

## 4. IMS registration and SIM handling (`ImsRegister`)

`ImsRegister` is the per-slot registration driver. It subscribes to:

* `EVENT_RADIO_STATE_CHANGED (203)` — on radio-on: `initISIM()`, `SetUserAgent()`,
  refresh PLMN/RTT properties; on radio-off: clear `mInitISIMDone`.
* `EVENT_INIT_ISIM_DONE (204)` — success ⇒ re-query VoLTE-allowed PLMN.
* `EVENT_RADIO_CAPABILITY_CHANGED (207)` — from
  `ACTION_SET_RADIO_CAPABILITY_DONE`; if slot lost LTE capability, invalidate ISIM.
* `EVENT_SIM_REFRESH (208)` — `IccRefreshResponse.refreshResult == 1` ⇒ re-init ISIM.
* `EVENT_GET_VOLTE_ALLOWED_PLMN (209)` ⇒
  `setTelephonyProperty(phoneId, "gsm.sys.sim.volte.allowedplmn", "1"/"0")`.
* `EVENT_GET_RTT_ALLOWED (210)` ⇒ `gsm.sys.sim.rtt.allowed = "1"/"0"`.

`initISIM()` requires **all** of: `mSIMReady` (records-ready event seen), radio on,
`!mInitISIMDone`, SIM state `READY(5)` and LTE capability present. Then it calls
`mCi.initISIM()`, which makes the CP read the ISIM/IMPI/IMPU.

`SetUserAgent()` reads `ro.config.useragent` (default `SPRD VOLTE`) and, when
overridden, logs the AT command it would issue
(`AT+SPENGMDVOLTE=22,1,"<ua>"`).

`onUpdateIccAvailability()` polls `RadioInteractor.getIccIdFromIccStatus()` and
marks `mSimChanged` when the ICC id changes, which resets the ISIM state machine.

Registration state is published to the framework via `ImsRegistrationImpl`, and
the legacy vendor listeners via `IImsRegisterListener`
(`registerforImsRegisterStateChanged`, `getVolteRegisterState[ForPhone]`).

---

## 5. VoLTE call flow (happy path)

```
Dialer → TelephonyConnectionService → ImsPhoneCallTracker
   → IImsMmTelFeature.startSession(...)                     [AOSP AIDL]
      → ImsService.createCallSessionInternal → ImsCallSessionImpl
         → ImsRadioInterface.dial(address, clir, uus, msg)
            → RILRequest.obtain(DIAL, msg, workSource)
            → ImsRadioServiceProxy → HAL dial(Dial{...})
               → vendor RIL → CP SIP INVITE
   ← IImsRadioResponse.dialResponse(serial, error)
      → processResponse → RILRequest.mResult → ImsCallSessionImpl callback
   ← IImsRadioIndication.callStateChanged(...)              [unsolicited]
      → processIndication → sendAck → ImsServiceCallTracker → listeners
```

Media/QoS side channels in the same session:

* `requestVolteCallMediaChange` / `responseVolteCallMediaChange` (re-INVITE for
  media direction changes, e.g. hold/video upgrade),
* `volteCallFallBackToVoice` (SRVCC-ish fallback),
* `getImsVideoQos` / `registerForImsVideoQos` indications,
* `setVideoResolution` + `getVideoResolution` for VT,
* `getImsBearerState` / `registerForImsBearerStateChanged` for dedicated bearers.

Emergency calls use `createEmergencyOnlyMmTelFeature`, `emergencyDial` and the
separate `EMERGENCY_MMTEL_FEATURE` metadata. `getImsEmergencySupport` lets the
platform ask the CP whether emergency IMS is currently available.

`ImsServiceCallTracker` threads all of this into per-call state and handles
`ImsCallSessionImpl` lifecycle; `ImsServiceState`, `ImsDriverCall`,
`ImsAidlServiceIndication`/`Response` are the data carriers.

---

## 6. Supplementary services (UT) and SMS

**UT/XCAP** — `ImsUtImpl` implements `IImsUt`; `SuppSvcNetworkManager` performs the
XCAP/HTTP transactions, with `IImsUtListenerEx` delivering USSD/CF/CLIP results
back to the vendor telephony layer. Call forwarding supports a `ruleSet` URI
(`setCallForwardingOption`, `getCallForwardingOption`), and CLIR/CLIP/COLR/COLP
plus facility lock and barring-password change go straight to the HAL.

**SMS over IMS** — `DomainSelectionSmsManager` chooses CS vs. IMS;
`ImsSmsMessage`/`GsmSmsMessage`/`CdmaSmsMessage` carry the PDU; `sendSms` and
`acknowledgeSms` are the HAL entry points; `getSmsBearer`/`setSmsBearer` select
the bearer, and `setImsSmscAddress` configures the SMSC. Incoming status reports
arrive as `registerForImsNewSmsStatusReport`.

---

## 7. VoWiFi (`n3am`) — the vendor control plane

Unisoc splits VoWiFi into an Android-side controller and a CP-side stack that
communicate over **SRMI** (a shared-memory message channel, `vendor.unisoc.
frameworks.srmi`). The app package is written as "n3am" (the internal codename).

### 7.1 Services

| Service | Role |
|---------|------|
| `WFCStateMonitorService` | master switch. Starts only when `persist.vendor.sys.single.imsstack=true`; monitors `isWfcEnabledByPlatform()` per slot and starts the three below. It binds `RequestResolver`, `PhoneStateMonitor`, `VideoStateNotifyService` by name. |
| `RequestResolver` | resolves WFC-related requests from the CP (country code, reconnection, Wi-Fi status) |
| `PhoneStateMonitor` | feeds SIM/airplane/screen/primary-SIM state to the CP |
| `VideoStateNotifyService` | `IN3AMVideoStateNoitfy` — RTP/video state to the CP (first RTP, 5 s no RTP, QoS) |
| `CountryCodeHelper`, `Utilities`, `Utils` | helpers (country code resolution, dual-VoWiFi detection, slot helpers) |

### 7.2 SRMI channels and messages

Channels (`Constants`):

| Channel | Constant |
|---------|----------|
| `CMCP_CPAP` / `CMCP_CPAP_SIM1` / `CMCP_CPAP_SIM2` | `SRMI_NAME_CM*` — call-manager ⇄ AP |
| `ike-srmi-ap-n3am` | `SRMI_NAME_IKE` — IKE/IPSec config (DSCP marking) |
| `VoWifi-cpims` | `SRMI_NAME_IMS` — CP IMS notifications |

`SrmiServiceProxy` obtains `ISrmiManager` from servicemanager, opens channels by
name, retries 5× with 2 s spacing, keeps `ISrmiCallback` per channel and supports
typed attributes (`int`, `int8`, `string`, `TLV`). Communication domains:
`SRMI_COMM_APCP(0)`, `APCP2(1)`, `CPCP2(2)`, `LOOP1(3)`, `LOOP2(4)`.

**Call-manager message ids** (`CmMsgId`): `NOTIFY_CARD(1)`, `NOTIFY_WFC(2)`,
`NOTIFY_PREFER_MODE(3)`, `NOTIFY_VOLTE_ENABLE(4)`, `NOTIFY_WIFI_STATUS(5)`,
`NOTIFY_AIRPLANE_MODE(6)`, `NOTIFY_POWER_OFF(7)`, `NOTIFY_VIDEO_QOS(8)`,
`NOTIFY_VIDEO_5S_NO_RTP(9)`, `NOTIFY_VIDEO_FIRST_RTP(10)`,
`NOTIFY_COUNTRY_RSP(11)`, `NOTIFY_WIFI_RSSI_RSP(12)`, `NOTIFY_SCREEN_STATE(13)`,
requests `NOTIFY_COUNTRY_REQ(129)`, `NOTIFY_OBSERVE_WIFI_REQ(130)`,
`NOTIFY_WIFI_STATUS_REQ(131)`, `NOTIFY_RECONNECT_WIFI_REQ(132)`,
`NOTIFY_WIFI_RSSI_REQ(224)`.

**Call-manager attributes** (`CmAttr`): `sim_ready(0)`, `primary_phone(1)`,
`wfc_enabled(2)`, `wfc_pref_mode(3)`, `wfc_pref_mode_roaming(4)`,
`volte_enabled(5)`, `airplane_mode(6)`, `wifi_status(7)`, `wifi_bssid(8)`,
`wifi_ip_same_as_old(9)`, `wifi_disabled(10)`, `video_qos_loss(11)`,
`video_qos_jitter(12)`, `video_qos_rtt(13)`, `video_no_rtp(14)`,
`video_rtp_received(15)`, `country_code_response(16)`, `notify_observe_wifi(17)`,
`screen_state(18)`, `wifi_standard(19)`, `wifi_SSID(20)`,
`wifi_rssi_response(224)`.

**IMS channel** (`ImsMsgId`): `CALL_START(1)`, `CALL_TALKING(2)`, `CALL_END(3)`,
`COUNTRY_CODE_REQUEST(4)`, `COUNTRY_CODE_RESPONSE(5)`, `REGISTER_SUCCESS(6)`;
attribute `country_code_response(1)`.

**IKE channel** (`IkeMsgId`): `NOTIFY_EVENT_CFG_DSCP(0)`, `NOTIFY_EVENT_DEL_DSCP(1)`;
attributes `DSCP_IKE(0)`, `DSCP_SIP(1)`, `DSCP_AUDIO(2)`, `DSCP_VIDEO(3)`,
`DSCP_REMOTE_ADDR(4)`, `DSCP_PORT1(5)`, `DSCP_PORT2(7)`.

This is how the CP tells the AP "Wi-Fi is up, here is my IP/BSSID, start IKE", and
how the AP tells the CP "screen off / airplane on / RSSI is bad" so the modem can
suspend or migrate the tunnel.

### 7.3 IWLAN data plane

`IwlanDataService` (a `DataService`) provides the IWLAN PDN to telephony:

* one `IwlanDataServiceProvider` per slot (`mIwlanProviderArray`);
* fixed CIDs: **100 = VoWiFi IMS PDN**, **101 = VoWiFi MMS PDN**;
* binds the app's own `IImsServiceEx` and registers
  `IVoWiFiAttachCallback` + `IImsDataCallListChangedCallback`;
* internal handler codes: `IWLAN_PDN_STATE_CHANGED(1001)`,
  `IMS_DATA_CALL_LIST_CHANGED(1002)`, plus the framework's
  `SETUP_DATA_CALL_COMPLETE(1)`, `DEACTIVATE_DATA_ALL_COMPLETE(2)`,
  `SET_INITIAL_ATTACH_APN_COMPLETE(3)`, `SET_DATA_PROFILE_COMPLETE(4)`,
  `REQUEST_DATA_CALL_LIST_COMPLETE(5)`;
* listens for `com.android.ims.IMS_SERVICE_UP` to (re)bind the IMS listener.

`IwlanNetworkService` (a `NetworkService`) and `IwlanQualifiedNetworksService`
(a `QualifiedNetworksService`) tell telephony when Wi-Fi is "qualified" for IMS, so
the platform will route IMS traffic over IWLAN instead of cellular.

---

## 8. Where `ims_bridged` fits

The modem's ESP/SIP/RTP packets must leave through the **Wi-Fi** interface while
the CP believes it is talking to its own internal network. The vendor implements
this as a kernel module (`ims_bridge`) plus this daemon:

1. **Startup** — `ims_bridged` publishes the mark `0x40000000` into
   `vowifi_in_mark`, disables GRO/GSO on `dummy0`, and installs four `LOG` rules
   (`imsbr-in`, `imsbr-pre`) to make the traffic visible in `dmesg`/`logcat`.
2. **Call state** — the AP tells the CP (and the daemon) when a VoWiFi call starts
   (`callstate 2`) or ends (`callstate 1`); the daemon relays it to the module and
   flips `/proc/sys/net/ipv4/tcp_enable_nuke_addr`.
3. **IPSec** — for each SA the CP asks the daemon for `addtuple`/`deltuple` (48-byte
   tuple) and `addspi`/`delspi`; the module then recognises inbound ESP by SPI and
   translates addresses/ports.
4. **L2 addressing** — `sendsrcmac`/`senddstmac` give the module the Wi-Fi peer MAC
   and remote IP so it can emit frames that the AP will accept without a normal
   neighbour entry.
5. **Socket marking** — the IMS stack passes the fd of its SIP/RTP socket and the
   media type; `domark` sets `SO_MARK |= 0x04000000/0x08000000/0x10000000/
   0x20000000` (voice/video/…), and `enablevrt` additionally sets
   `SO_MARK |= 0x80000000` and `IP_TRANSPARENT`.
6. **Routing** — `enablevrt` installs the policy routes/rules for tables `1999` and
   `31999` so marked traffic and locally-originated traffic both enter the bridge.

The iptables rules key on `0x40000000/0xc0000000`, i.e. the `vowifi_in_mark` value
OR'd with the media bits — that is the shared vocabulary between daemon, module and
netfilter. Nothing in the APK references the daemon, so this coordination is
driven by the CP/vendor services (and, on stock ROMs, by `init` starting both in the
right order).

---

## 9. Other subsystems

**Data channel (call data channel / "newcall")** — `ImsDataChannelService`
(`com.newcalllib.datachannel.V1_0.IImsDataChannelService`) and
`ImsCallParameterService` expose WebRTC-style data channels and audio/video call
parameters to a carrier app; `com.unisoc.datachannel.DataChannelManager` +
`PeerConnectionHandler` implement negotiation (`DataChannelNegotiateResult`,
`ImsDataChannelConfiguration`). Gated by `persist.vendor.sys.datachannel.enable`.

**Video telephony** — `vt.ImsVideoCallProvider` (the AOSP `ImsVideoCallProvider`
subclass), `VideoCallEngine`, `VTManagerProxy` (SRMI to the CP's VT manager) and
`VideoCallCameraManager` (camera/format selection). The HAL side is `dialVP`
(video-phone dial) and `setVideoResolution`.

**GBA** — `gba.UnisocGbaService` implements `android.telephony.gba.GbaService`;
`GbaHandler` performs bootstrapping via `bootstrapAuthentication` on the IMS HAL and
returns `GbaAuthResult` to `IImsServiceEx.onAuthenticationRequest`. Used by RCS/UT
for GAA/GBA_DIGEST authentication.

**RCS / ACS** — `acs.AcsProvisioningManager` + `AcsProvisioningConnection` +
`AcsProvisioningSMS`/`MsisdnInput` fetch carrier provisioning (HTTP or SMS
triggered, `AcsController.ACTION_RETRY` protected broadcast), `TerminalInfo`
describes the device, `ProvisioningInfo` holds the result.
`RcsFeatureImpl` / `RcsCapabilityExchangeImpl` implement the RCS feature and
OPTIONS/PUBLISH/SUBSCRIBE, and `sip.SipDelegateImpl`/`SipTransportImpl` expose the
IMS SIP stack to the RCS stack via `ISipTransport`.
`VowifiNumberControlInfo` (`com.android.unisoc.telephony.numberControl`) carries
carrier number-control data for VoWiFi.

**Telephony helpers** — `com.android.unisoc.telephony.RadioInteractor`
(+ `IRadioInteractor` AIDL) is the AT/CP bridge used for ICC id, SIM status and
vendor AT commands; `ModemStatusIndication`, `Sib24StatusIndication` surface modem
events; `UtilLog` is the shared logger.

---

## 10. System property reference

| Property | Type | Read by | Effect |
|----------|------|---------|--------|
| `persist.vendor.sys.volte.enable` | bool | `ImsConfigImpl.isImsEnabledBySystemProperties`, `ImsApp`, `ImsAdapterService` | master VoLTE gate |
| `persist.dbg.wfc_avail_ovr` | int (`1`) | same | force-enable IMS/VoWiFi gate |
| `persist.vendor.sys.single.imsstack` | bool | `WFCStateMonitorService` | CP VoWiFi / single-IMS-stack mode; without it the VoWiFi monitors stop themselves |
| `persist.vendor.sys.datachannel.enable` | string | `ImsDataChannelService` | enable call data channel |
| `persist.vendor.sys.qostest.enable` | bool | `ImsServiceCallTracker`, `ImsServiceImpl` | QoS test instrumentation |
| `persist.vendor.radio.imsua.setting` | string | `ImsServiceImpl` | IMS user-agent override |
| `ro.config.useragent` | string | `ImsRegister.SetUserAgent` | SIP UA (default `SPRD VOLTE`) |
| `gsm.sys.sim.volte.allowedplmn` | per-phone telephony prop | `ImsRegister` (writes) | CP says VoLTE allowed on current PLMN |
| `gsm.sys.sim.rtt.allowed` | per-phone telephony prop | `ImsRegister` (writes) | CP says RTT allowed |
| `ro.debuggable` | int (`1`) | `ImsRegister`, `ImsAdapterService` | verbose logging |

Framework booleans used as gates (resource IDs, see `docs/apk.md` §6.3):
`android.R.bool.config_defaultWindowFeatureOptionsPanel`,
`android.R.bool.config_deviceSupportsHighPerfTransitions`.

Kernel-module parameters written by `ims_bridged`:
`/sys/module/ims_bridge/parameters/vowifi_in_mark` (`0x40000000`),
`/sys/module/ims_bridge/parameters/tcpdump_enable` (`0`).

---

## 11. Namespaces and endpoints

| Endpoint | Owner | Type |
|----------|-------|------|
| `/dev/socket/imsbr` | `ims_bridged` | UNIX stream server, 60-byte request / 4-byte reply |
| generic-netlink family `imsbr` | `ims_bridge.ko` | netlink commands 1–9 |
| `slot1`/`slot2`/`slot3` (`vendor.sprd.hardware.radio.ims@1.x`) | vendor RIL | HIDL IMS radio |
| `vendor.unisoc.hardware.radio.ims` | vendor RIL | AIDL IMS radio |
| `ims_ex`, `ims_ut_ex` | `ImsAdapterService` | binder services in servicemanager |
| `srmi`/`ISrmiManager` | vendor SRMI service | AIDL, channels by name |
| `com.android.ims.IMS_SERVICE_UP` | platform/this app | broadcast (protected) |
| `com.spreadtrum.ims.VOLTE_REGISTED` | this app | broadcast (protected) |
| `com.spreadtrum.ims.acs.AcsController.ACTION_RETRY` | this app | broadcast (protected) |

---

## 12. Deployment checklist for a GSI

Order matters; each step is a known failure point.

1. **Match the Android version.** APK `minSdk=35`, so an Android 15 GSI.
2. **Install as a privileged system app** (`/system/priv-app/`), signed with a key
   the ROM trusts, otherwise the signature|privileged permissions (and therefore
   `MODIFY_PHONE_STATE`, `READ_PRIVILEGED_PHONE_STATE`, `WRITE_SECURE_SETTINGS`)
   are denied.
3. **Set the enable gates explicitly**:
   `persist.vendor.sys.volte.enable=true` (and `persist.dbg.wfc_avail_ovr=1` if the
   board bool path is not reliable). Do not depend on the framework resource bools.
4. **Keep the vendor partition intact** — the IMS radio HAL
   (`vendor.sprd.hardware.radio.ims@1.x` / `vendor.unisoc.hardware.radio.ims`),
   the SRMI service, `libimsbrd.so`, `ims_bridge.ko`, the `dummy0` interface and
   the RIL all live there.
5. **Load `ims_bridge.ko` before starting `ims_bridged`**, and start the daemon as
   root (`/dev/socket/imsbr`, `SO_MARK`, `IP_TRANSPARENT` require it). Verify:
   `getprop | grep ims`, `ls /sys/module/ims_bridge/parameters/`,
   `ls -l /dev/socket/imsbr`, `logcat -s imsbr`.
6. **For VoWiFi**, set `persist.vendor.sys.single.imsstack=true` and confirm the
   carrier config enables WFC (`isWfcEnabledByPlatform`), otherwise
   `WFCStateMonitorService` stops itself and no SRMI traffic flows.
7. **Watch the failure signatures**:
   * `ImsApp: Could Not Start Ims Service because volte disabled by system properties!`
     → step 3.
   * `ImsAdapterService: addService ims_ex failed (app uid)` → app not privileged
     (step 2); MMTEL may work but VoWiFi/UT extensions will not.
   * `imsbr: fail to create unix socket server` → not root or already running.
   * `imsbr: genl_ctrl_resolve error` → module not loaded (step 5).
   * `imsbr: if_nametoindex dummy0 fail` → no `dummy0`.
