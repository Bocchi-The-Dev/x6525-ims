# VoWiFi on this device: why it cannot register

Status 2026-11-13, after pulling the `/sdcard` module and testing on the device.

**Result: VoWiFi cannot be enabled on this build by any property, setting or
carrier-config change.** The vendor IMS app's Wi-Fi-calling control path depends on a
vendor AIDL service that is not shipped in this product. VoLTE is unaffected and
continues to work.

---

## 1. The module that is installed

`/sdcard/UniSoc_GSI_CallFix_v15.6.zip` (526,632 B,
sha256 `2c75b013e4ccd326e7111e8a7bd55ba9b208f217b2bae138123a4b5046faf0fe`) is
unpacked in `modules/UniSoc_GSI_CallFix_v15.6/`. It is the same module already
installed as `/data/adb/modules/FOXXD_A67L_CallFix` (KernelSU).

| File | Purpose |
|---|---|
| `system/system_ext/priv-app/ims/ims.apk` | patched stock Unisoc IMS v15 (identical to the deployed copy, sha256 `0bef8baa…`) |
| `system/system_ext/bin/ims_bridged` | the `/dev/socket/imsbr` bridge daemon |
| `system/system_ext/lib{,64}/libimsbrd.so` | userspace netlink helper used by the app |
| `system/system_ext/etc/init/ims_bridged.rc` | init service definition |
| `system/system_ext/etc/permissions/com.spreadtrum.ims.xml` | priv-app permission allowlist |
| `system.prop` | VoLTE/IMS properties |
| `post-fs-data.sh`, `service.sh`, `customize.sh` | module lifecycle scripts |
| `sepolicy.rule` | SELinux additions |

It targets **VoLTE** throughout. The README documents VoLTE, dual-SIM, data recovery and
IMS-overlay conflicts; **VoWiFi is never claimed**, and nothing in the payload implements it.

## 2. What the device reports

```
gsm.sys.volte.state   = 0,1      (slot 2/SIM 1 registered on LTE)
gsm.sys.vowifi.state  = 0,0      (never registered over Wi-Fi)
```
Wi-Fi is associated, the SIM is Lycamobile UK (MCC/MNC 234/30, subId 1,
`carrierId=2152`) and the modem *is* attached over IWLAN:

```
NetworkRegistrationInfo{ domain=PS transportType=WLAN registrationState=HOME
    accessNetworkTechnology=IWLAN availableServices=[DATA] }
mIsIwlanPreferred=true
```

That is the framework's IWLAN **data** PDN. `availableServices=[DATA]` — not `VOICE` — is the
whole problem: the data side comes up, the voice side never does, so there is no
"Wi-Fi calling" and `gsm.sys.vowifi.state` stays `0`.

## 3. Root cause: the SRMI HAL is absent

The vendor app talks to the CP through **SRMI** (`vendor.unisoc.frameworks.srmi`), not
through `IImsRadio`:

```
decompiled/sources/com/spreadtrum/ims/srmi/SrmiServiceProxy.java:601
    IBinder binder = ServiceManager.waitForDeclaredService(ISrmiManager.DESCRIPTOR + "/default");
```

On the device:

```
$ dmesg | grep srmi
servicemanager: Caller(pid=2747,uid=10196,…) Could not find
vendor.unisoc.frameworks.srmi.ISrmiManager/default in the VINTF manifest.
No alternative instances declared in VINTF.

$ logcat | grep IMS_SRMI
[IMS_SRMI] SrmiChannel(CMCP_CPAP): SrmiMgr do not ready, can not process the other cmds.

$ service list | grep -c srmi                     → 0
$ find /vendor /system_ext /odm /product /system -iname '*srmi*'   → (nothing)
$ pm list packages | grep -i srmi                 → (nothing)
```

The only file on the whole device mentioning SRMI is the IMS permission allowlist
(`com.spreadtrum.ims.permisson.SRMI_COMMON`). None of the pulled vendor libraries
(`urild`, `librilcore.so`, `vendor.unisoc.hardware.radio*-V1-ndk.so`, `libimsstack.so`,
`vendor.sprd.hardware.radio@1.0.so`) contains the string `ISrmiManager`, so the provider is
not hiding inside the radio HAL either.

### What SRMI carries

Channels are named `CMCP_CPAP`, `CMCP_CPAP_SIM1`, `CMCP_CPAP_SIM2`, `VoWifi-cpims`,
`ike-srmi-ap-n3am` (`n3am/vowifi/Constants.java`). The VoWiFi services push these
attributes to the CP:

| Attribute | id | Meaning |
|---|---|---|
| `wfc_enabled` | 2 | WFC on/off — **the one the CP needs to start voice over IWLAN** |
| `wfc_pref_mode` | 3 | Wi-Fi preferred / cellular preferred |
| `wfc_pref_mode_roaming` | 4 | roaming preference |
| `volte_enabled` | 5 | VoLTE on/off |
| `wifi_status` / `wifi_bssid` / `wifi_SSID` | 7 / 8 / 20 | which AP is in use |
| `wifi_ip_same_as_old`, `wifi_disabled`, `wifi_standard` | 9 / 10 / 19 | handover decisions |
| `country_code_response` | 16 | regulatory/home-country decision |
| `sim_ready`, `primary_phone`, `airplane_mode`, `screen_state` | 0 / 1 / 6 / 18 | state sync |

With `ISrmiManager` missing, `WFCStateMonitorService.checkWFCState()` can call
`isWfcEnabledByPlatform()`, but the resulting `wfc_enabled=1` never reaches the CP.
`IImsRadio.notifyVoWifiWhiteList()` (RIL 8085) is a *separate*, working path — it only
tells urild the SIM is VoWiFi-whitelisted; it does not enable WFC.

VoLTE keeps working because it is CP-internal: the kernel module logs
`cptuple-add(sip) … sim1:cpln@cpsk`, i.e. the modem registers SIP over LTE on its own.

## 4. Changes applied to the device (all reversible)

Applied while testing, and left in place because they are correct prerequisites:

```sh
setprop persist.dbg.wfc_avail_ovr 1          # framework: WFC available despite carrier config
setprop persist.sys.vowifi.whitelist true    # vendor: getVoWifiDebugMode()=1 -> RIL 8085
setprop persist.sys.vowifi.lab.sim false     # lab mode (2) broke VoLTE; keep off
settings put global wfc_ims_enabled 1
settings put global wfc_ims_mode 1
settings put global wfc_ims_roaming_enabled 0
content update --uri content://telephony/siminfo \
    --bind wfc_ims_enabled:i:1 --where "_id=1"   # subscription property; isub now reports 1
```

Effect: `dumpsys isub` now shows `isWifiCallingEnabled=1` (was `-1`) and the WFC toggle is no
longer carrier-blocked (`carrier_wfc_ims_available_bool=false` on Lycamobile is bypassed by
`persist.dbg.wfc_avail_ovr`). `gsm.sys.vowifi.state` is still `0,0`, exactly as predicted.

Do **not** set `persist.sys.vowifi.lab.sim=true`: it selects debug mode 2 and, in testing,
left both slots at `gsm.sys.volte.state=0,0` until reverted.

### Things that do not work here

* `cmd phone cc …` (carrier-config overrides, `CarrierConfigManager.overrideConfig`) →
  `cc: Permission denied.` even as root. That is `TelephonyShellCommand`'s own gate — root
  on a non-user build only (`TelephonyUtils.IS_USER`), and this GSI is
  `ro.build.type=user` — not a missing `MODIFY_PHONE_STATE` grant. Overrides cannot be
  written here at all; the module binds MmTel through the RRO instead and reads carrier
  config back through `dumpsys carrier_config`.
* `insmod ims_bridge.ko` → already loaded (`ims_bridge 110592 0 - Live`); the module is not
  the problem.
* Starting `ims_bridged` by hand creates no socket. The process is a zombie
  (`init: Untracked process … state: Z`) because init never parsed the module's
  `ims_bridged.rc`, so `init.svc.ims_bridged` is empty. The bridge is not needed for VoLTE
  and is not the VoWiFi blocker.

## 5. What would actually fix it

1. **Port the SRMI HAL.** Find a Unisoc build that ships
   `vendor.unisoc.frameworks.srmi.ISrmiManager/default` — a vendor service binary plus its
   VINTF fragment and init entry (search a stock firmware for `ISrmiManager`, e.g.
   `/vendor/bin/hw/*srmi*`, `/vendor/lib64/*srmi*`). Add it as a module and re-test;
   success looks like `createSrmiChannelWithCb` succeeding and `CMCP_CPAP` becoming ready
   in logcat, then `gsm.sys.vowifi.state` turning into `1` on the populated slot.
2. **Write a shim service** implementing the four `ISrmiManager`/`ISrmiChannel` methods and
   relaying the attribute TLVs to the CP over sipc. The wire format is undocumented and
   would have to be reverse-engineered from `libimsstack.so`/modem traces.
3. **Nothing else.** Carrier config, WFC settings, whitelist properties and SELinux are all
   already correct; they cannot substitute for the missing HAL.

Note the `com.spreadtrum.vowifi` package (see `device-stack.md`) is unrelated to this: it is
absent too, but nothing calls it. The VoWiFi logic lives in `com.spreadtrum.ims` itself.

## 6. Reproduce the diagnosis

```sh
adb shell getprop gsm.sys.vowifi.state                  # 0,0
adb shell 'su -c dmesg | grep srmi'                    # ISrmiManager not found in VINTF
adb shell 'logcat -d | grep -E "IMS_SRMI|IWLAN"'       # SrmiMgr not ready; IWLAN DATA only
adb shell service list | grep -c srmi                  # 0
adb shell 'dumpsys isub | grep isWifiCallingEnabled'   # 1 (user setting is on)
```

---

## 2026-11-14: what actually blocks IWLAN (supersedes parts of §3)

The SRMI HAL is **not** required to drive the modem. Three separate blockers were found, two fixed:

### 1. `IImsRadio.notifyVoWifiEnable` works without SRMI (fixed knowledge)

`urild` implements WFC control over RIL, and the vendor app never calls it:

```sh
# AIDL txn 54 = notifyVoWifiEnable(serial, enable); oneway, so Parcel(NULL) is normal
su -c "service call vendor.unisoc.hardware.radio.ims.IImsRadio/slot1 54 i32 1 i32 1"
# RIL-AT: AT> AT+VOWIFIEN=1
# RIL-AT: AT< OK
```

So the CP accepts WFC enablement over AT. No SRMI, no missing vendor binary.

### 2. The IWLAN services were not exported (fixed)

The telephony stack (uid 1001) could not bind the app's IWLAN services:

```
W/ActivityManager: Permission Denial: Accessing service com.spreadtrum.ims/.IwlanDataService
  from pid=..., uid=1001 that is not exported from uid 10219
```

`AndroidManifest.xml` declares `.IwlanDataService`, `.IwlanNetworkService` and
`.IwlanQualifiedNetworksService` with `android:exported="false"`. On a GSI the framework must bind
them from `com.android.phone`, so an IWLAN PDN could never be requested.
`modules/patch-ims-exported.sh` flips only that attribute in the binary manifest (typed boolean,
no size/offset changes), keeps the signature-level `BIND_TELEPHONY_*` permissions, and then hands
the APK to `patch-ims.sh` for the dex fix and platform-key signing.

Afterwards the denials are gone and `IwlanDataService` starts for the phone, and
`transportType=WLAN registrationState` moves from `UNKNOWN` to `NOT_REG_OR_SEARCHING` (the
`IwlanNetworkService` is now queryable).

### 3. An IMS APN with the IWLAN bearer is required (fixed, with a caveat)

This GSI's `apns-conf.xml` has **no `ims` APN at all** for 234/30 (only AU/BE/CH/DE/DK Lyca
entries, and those are declared under mnc 26/33 with `mvno_type="spn"`). AOSP expects the IMS APN
to carry the IWLAN bearer bit, otherwise IWLAN setup fails with `NO_SUITABLE_DATA_PROFILE`.

Bearer bit values (`bit = networkType - 1`): LTE 13 -> 4096, IWLAN 18 -> 131072, NR 20 -> 524288.
So LTE|NR = 528384 and LTE|NR|IWLAN = **659456**.

```sh
su -c 'content insert --uri content://telephony/carriers \
  --bind numeric:s:23430 --bind mcc:s:234 --bind mnc:s:30 \
  --bind name:s:"Lycamobile IMS" --bind apn:s:ims --bind type:s:ims \
  --bind protocol:s:IPV4V6 --bind roaming_protocol:s:IPV4V6 \
  --bind network_type_bitmask:i:659456 --bind carrier_editable:i:0 --bind edited:i:1'
```

Caveat: using the data APN (`data.lycamobile.co.uk`) for the IMS APN **breaks VoLTE** (the LTE IMS
PDN is rejected and `gsm.sys.volte.state` drops to `0,0`). `apn=ims` keeps VoLTE at `0,1`.

### 4. Still open

With all three fixed, `IwlanDataService` is bound and startable, the APN carries the IWLAN bearer,
`carrier_wfc_ims_available_bool` is forced true on the SIM slot, and `isWifiCallingEnabled=1`, but
`DataNetworkController` still never places an IMS data request on the WLAN transport, so no
`setupDataCall` reaches `IwlanDataService` and `gsm.sys.vowifi.state` stays `0,0`. That is fixed
in the next section: the gate is the vendor qualified-networks service.

### Dead end: the SRMI shim

A small Java shim was built that registers
`vendor.unisoc.frameworks.srmi.ISrmiManager/default` via `app_process`. It cannot work:
servicemanager only resolves "declared" names (containing `/`) that appear in the **device** VINTF
manifest, and a system-partition module can only contribute to `/system_ext/etc/vintf`, which is a
**framework** manifest:

```
E/servicemanager: VINTF parse error: Cannot add manifest fragment
  /system_ext/etc/vintf/manifest/srmi_shim.xml: Cannot add a device manifest to a framework manifest
E/servicemanager: NULL VINTF MANIFEST!: framework
```

That invalid fragment takes down HAL lookups globally (`netd`, `audioserver`, …) and boot-loops the
device, so it was removed. The shim and its launcher were dropped as well: with the registered
service still resolving to `mISrmiManager is null`, it bought nothing.

---

## 2026-11-14 (cont.): the preferred-transport gate, and the stub QNS

Reading A13 `AccessNetworksManager` and `DataNetworkController` showed the real gate. `ANM`
never decides anything itself: it binds the vendor **QualifiedNetworksService** and takes
`onQualifiedNetworkTypesChanged()` as the answer for each APN type. Only then does
`setPreferredTransports()` move the IMS APN to `TRANSPORT_TYPE_WLAN`, which is what makes
`DataNetworkController` ask `IwlanDataService` for a WLAN IMS PDN.

On this device that callback never arrives. `com.spreadtrum.ims/.IwlanQualifiedNetworksService`
binds successfully (two `ConnectionRecord`s from `com.android.phone`), but the app's SRMI channel
is permanently stuck:

```
D/[IMS_SRMI] SrmiChannel(CMCP_CPAP): The new msg will be added to cmd list with key: 3
W/[IMS_SRMI] SrmiChannel(CMCP_CPAP): SrmiMgr do not ready, can not process the other cmds.
```

So `mAvailableNetworks` stays empty for every APN type, `getPreferredTransport(TYPE_IMS)` returns
WWAN, `ServiceState.mIsIwlanPreferred` stays `false`, and no WLAN request is ever made. Sending
`AT+VOWIFIEN=1` directly over RIL does not change this — the app, not the modem, is the missing
link.

### Fix: `org.buffy.iwlanqns`

`modules/build-qns.sh` builds a platform-signed privileged APK containing a
`QualifiedNetworksService` that reports `[IWLAN, EUTRAN]` for `ApnSetting.TYPE_IMS` while Wi-Fi is
connected and `wfc_ims_enabled=1`, and an empty list otherwise (empty = "no opinion", framework
routes to WWAN). `service.sh` points the framework at it with the carrier config override for
every slot:

```sh
cmd phone cc set-value -s 1 \
  -p carrier_qualified_networks_service_package_override_string org.buffy.iwlanqns
```

The carrier config key is honoured by this build (the ANM code path reads
`KEY_CARRIER_QUALIFIED_NETWORKS_SERVICE_PACKAGE_OVERRIDE_STRING`), and the app is compiled against
the full A13 framework jar in `tools/android-13/android-all-13.jar` (the SDK stub there has no
hidden telephony APIs).

Where `cc` is refused (the user-build gate above), the override cannot be written, so
`service.sh` decides stub-worthiness from `dumpsys carrier_config` and logs that the vendor QNS
stays in use — rather than claiming an override it never made.

Verified working:

```
D/ANM-1: bind to org.buffy.iwlanqns
D/ANM-1: setPreferredTransports: apnType=ims, transport=WLAN
D/DNC-1: onPreferredTransportChanged: IMS preferred on WLAN
D/DNC-1: onEvaluatePreferredTransport: IMS preferred on WLAN
... mIsIwlanPreferred=true
```

`gsm.sys.volte.state` stays `0,1` and the internet PDN is unaffected.

### New last gate

`DataNetworkController` still holds **no IMS network request**: its request list contains only
INTERNET requests, and it logs nothing from `onImsFeatureRegistered`/`onImsFeatureUnregistered`.
`dumpsys activity services` shows the MMTEL feature is created and `READY`
(`FeatureConnector: state=READY, capabilities={EMERGENCY_OVER_MMTEL}`,
`ImsFeature: notifyCapabilitiesStatusChanged Capabilities = 7`), but that readiness never turns
into an IMS data request inside DNC — so there is still nothing for the (now correct) WLAN
preferred transport to act on. That is the next thing to instrument.

---

## 2026-11-14 (cont.): the IMS network request itself

Reading `PhoneSwitcher`/`TelephonyNetworkFactory`/`DataNetworkController` settled the next question:
**nothing in the framework ever requests an IMS PDN by itself**. `DataNetworkController` only creates
INTERNET requests internally; an IMS network comes in as a `ConnectivityManager` request from an app
(AOSP ImsStack does this). The Unisoc app manages its own PDN over RIL instead, so DNC's request list
never contained IMS — that is why even a correct "IMS preferred on WLAN" decision had nothing to act
on.

`org.buffy.iwlanqns` now also requests `TRANSPORT_CELLULAR + NET_CAPABILITY_IMS` while Wi-Fi and Wi-Fi
Calling are both up, and releases it otherwise. The request must come from a privileged app:
`NET_CAPABILITY_IMS` is a restricted capability (`CONNECTIVITY_USE_RESTRICTED_NETWORKS`,
`signature|privileged`). This app is not signed with the platform key, so
`system/system_ext/etc/permissions/privapp-permissions-org.buffy.iwlanqns.xml` allowlists it.

Verified:

```
D/DNC-1: onAddNetworkRequest: added [REQUEST id=68, [Transports: CELLULAR Capabilities: IMS...],
         RequestorPkg: org.buffy.iwlanqns], mPriority=40, state=UNSATISFIED
```

### The request is still rejected, and why

```
Data evaluation: reason=NEW_REQUEST, disallowed: NOT_IN_SERVICE SERVICE_OPTION_NOT_SUPPORTED
NO_SUITABLE_DATA_PROFILE, network type=UNKNOWN, reg state=NOT_REG_OR_SEARCHING
```

`DataNetworkController.evaluateNetworkRequest()` gates every setup on
`serviceStateAllowsPSAttach(mServiceState, transport)`, and for the WLAN transport that reads the
WLAN PS `NetworkRegistrationInfo`. Its registration state is `NOT_REG_OR_SEARCHING` because the IMS
stack has not registered over IWLAN — which cannot happen before the ePDG tunnel exists. That is the
same bootstrap dependency as before, now visible from the framework side: the vendor stack must
report the WLAN transport as in service (or bring up the tunnel) for the framework to proceed.

Operational note: PackageManager does not notice a changed system_ext APK unless the version code
changes. Bump `versionCode` in `qns/AndroidManifest.xml` and clear `/data/system/package_cache/*`
when shipping a new QNS build (the app is then re-scanned at the next boot).

---

## 2026-11-14 (cont.): breaking the bootstrap loop, and where it now stops

The WLAN registration check that blocked the IMS request only applies to *creating* a network on
WLAN. Handing an existing one over is a different path (`evaluateDataNetworkHandover`), and it
only checks the target transport when the framework resource
`config_enhanced_iwlan_handover_check` is true. Our framework RRO now sets it false, so the
sequence becomes:

1. `org.buffy.iwlanqns` reports no qualified networks, so the IMS APN stays on WWAN, and its
   `NET_CAPABILITY_IMS` request is satisfied on cellular: `Creating data network on WWAN with
   [DataProfile: Lycamobile IMS, 3635, ims ...]` → `seth_lte9`, cid 2, IPv6, success.
2. Once that network is up (`onAvailable`), the app starts reporting `[IWLAN, EUTRAN]`.
3. `DataNetworkController` hands the IMS PDN over instead of recreating it:

```
evaluateDataNetworkHandover: source=EUTRAN, target=UNKNOWN ... Did not find matching rule.
tryHandoverDataNetwork: DATA_HANDOVER, allowed reason NORMAL
Start handover [DataNetwork: DN-102-C, ims, state=ConnectedState] to WLAN
D/DSM-C-1: startHandover / onHandoverStarted resultCode = 1
```

4. The framework finally calls the vendor service:

```
I/am_proc_start: com.spreadtrum.ims/com.spreadtrum.ims.IwlanDataService
D/IwlanDataService: setupDataCall 1callback:...
D/IwlanDataService: setupDataCall, apnTypeBitmask:64      # 64 = TYPE_IMS
```

### Where it stops now

The vendor data service accepts `setupDataCall`, then asks SRMI to create the tunnel and blocks:

```
D/[IMS_SRMI] SrmiMsg: Maybe send the msg: 13
W/[IMS_SRMI] SrmiChannel(CMCP_CPAP): SrmiMgr do not ready, can not process the other cmds.
```

No `DataServiceCallback` reply follows, no tunnel interface appears, `vowifi.state` stays `0,0`,
VoLTE stays `0,1`. So the ePDG tunnel itself is created *inside the vendor app through SRMI* — this
is the same missing HAL, now at the last step instead of the first.

### Legacy mode tested and ruled out

Setting `ro.telephony.iwlan_operation_mode=legacy` (modem-owned IWLAN, no AP data service) and
restarting the phone: no IWLAN RAT was ever reported and the WLAN registration stayed
`NOT_REG_OR_SEARCHING`, so this Unisoc modem does not implement IWLAN in the CP. Reverted to
`AP-assisted`.

### Remaining portable option

Everything up to `setupDataCall` is now portable (RRO bool + one privileged helper app + carrier
config override, no framework patches). The only vendor-specific piece left is the tunnel
implementation. AOSP's own open-source `packages/services/Iwlan` does that in the AP with
IKEv2/IpSecManager and needs no SRMI; pointing
`carrier_data_service_wlan_package_override_string` /
`carrier_network_service_wlan_class_override_string` at it would replace the SRMI-gated
implementation on any GSI that keeps the standard carrier config keys.

---

## 2026-11-14 (cont.): AOSP Iwlan tried, and the ePDG says no

With the framework side solved, the last remaining idea was to replace the SRMI-gated vendor
tunnel with AOSP's own `com.google.android.iwlan` (already installed on the GSI at
`/system/system_ext/priv-app/Iwlan`), via:

```sh
cmd phone cc set-value -s 1 -p carrier_data_service_wlan_package_override_string com.google.android.iwlan
cmd phone cc set-value -s 1 -p carrier_network_service_wlan_package_override_string com.google.android.iwlan
```

This works mechanically — the open-source service is bound and does the whole IKEv2 exchange in
the AP with no SRMI anywhere:

```
D/IwlanDataService[1]: Setup data call with network: 5, reason: HANDOVER, pduSessionId: 0,
    DataProfile: [ApnSetting] Lycamobile IMS, 3635, 23430, ims
D/IwlanDataService[1]: bringup Tunnel with result:true
```

The ePDG FQDN is the standard one (`epdg.epc.mnc030.mcc234.pub.3gppnetwork.org` — the vendor app
only embeds the `.pub.3gppnetwork.org` suffix, so both stacks target EE's ePDG) and it resolves
(31.94.76.9). IKE_SA_INIT and the EAP-AKA exchange both complete; the failure is in the *final*
IKE_AUTH response:

```
E/IKE: IkeSessionStateMachine: IKE Session fatal error in CreateIkeLocalIkeAuthPostEap
E/IKE: android.net.ipsec.ike.exceptions.UnrecognizedIkeProtocolException
E/EpdgTunnelManager[1]: Closing tunnel: error: TYPE: IWLAN_IKE_PROTOCOL_EXCEPTION ERR: 16377
D/IwlanDataService[1]: cause=IWLAN_IKE_PRIVATE_PROTOCOL_ERROR(0x4009) ...
```

The ePDG sends a private notify, type **16377**, and AOSP's IKE implementation treats *any*
unrecognized error notify as fatal — `IkeNotifyPayload.validateAndBuildIkeException()` has no
case for the 3GPP private range (8192–16383) or for Ericsson-private values, so it throws
`UnrecognizedIkeProtocolException` and the tunnel is torn down. 16377 is not in the TS 24.302
table (which stops around 11055, e.g. 8192 PDN_CONNECTION_REJECTION, 9002 NO_APN_SUBSCRIPTION),
so it is a network/vendor-specific refusal after authentication succeeded. Making the IKE
exchange IPv4-only (IMS APN protocol changed to `IP`) did not change the result.

### Where this leaves VoWiFi

`vowifi.state` remains `0,0`. Two independent walls remain, and neither is fixable from the GSI:

1. EE's ePDG refuses the tunnel with a private error notify after EAP succeeds. Whether that is
   IMEI/device allowlisting, Lyca VoWiFi provisioning not yet active on this line, or an Ericsson
   private policy, cannot be determined from the UE side.
2. Even with a tunnel, the vendor IMS app has to register over IWLAN, and that logic runs through
   the same SRMI channel that is permanently "not ready".

VoLTE is unaffected and stays at `0,1` with all IWLAN experiments reverted (WLAN service
overrides cleared, `ro.telephony.iwlan_operation_mode=AP-assisted`).

Useful checks if this is picked up again: put the SIM in a phone known to do Lyca VoWiFi, to see
whether the line itself is provisioned; if it is, the remaining variable is device identity, not
the GSI stack.

---

## 2026-11-14 (final): why this device cannot do VoWiFi, with the SIM ruled out

The SIM itself is fine: it does VoWiFi on a Samsung SM-A135F. So the line is provisioned, and the
refusal is device-facing. Two device-side facts close the case:

**1. The SRMI manager service does not exist in this firmware.** The vendor IMS app expects
`vendor.unisoc.frameworks.srmi.ISrmiManager/default`, and servicemanager says it outright:

```
I/servicemanager: Caller(pid=2419,uid=10219) Could not find
  vendor.unisoc.frameworks.srmi.ISrmiManager/default in the VINTF manifest.
```

Searching the whole vendor partition finds no service and no binary that even embeds the interface
name:

```
for f in /vendor/lib64/*.so /vendor/bin/*; do strings "$f" | grep -q ISrmiManager && echo "$f"; done
# (no output — 82 vendor init files, none of them an SRMI service)
```

`/vendor/etc/init/vowifi.rc` (the only VoWiFi file in the vendor image) contains nothing but
property triggers for `persist.dbg.wfc_avail_ovr`; that override was already `1`, and setting
`persist.sys.vowifi.whitelist=true` changed nothing. So the app's whole WFC/IWLAN pipeline is
answered by a service that was never built into this device. That path is dead on stock and GSI
alike, which is also why the vendor `IwlanDataService` hangs at `SrmiMgr do not ready` the moment
the framework finally calls it.

**2. AOSP's own IWLAN stack gets a full IKEv2 + EAP-AKA run and is then refused by the network.**
EE's ePDG answers the final IKE_AUTH with a private notify (16377) that AOSP treats as fatal, so
that substitution cannot complete either. This is consistent with the SIM working in a Samsung:
the carrier is accepting a device/implementation it recognises, not this one.

Conclusion: VoWiFi is not reachable on this device + carrier combination. The module gets VoLTE,
the framework-side IWLAN plumbing (qualified networks, preferred transport WLAN, IMS PDN request
and handover, exported IWLAN services), but the tunnel needs vendor firmware that does not exist
here, and the open-source replacement is rejected by the ePDG. A carrier that does not gate by
device, or vendor firmware that ships the SRMI service, would change the outcome; nothing in the
GSI or this module can.

Final state: `gsm.sys.volte.state=0,1`, `gsm.sys.vowifi.state=0,0`, AP-assisted, all WLAN
overrides cleared.

---

## 2026-11-14 (final): SRMI measured — it is not on the IWLAN path

§5 above assumed that porting the SRMI HAL was the fix. Measuring the shipped
`com.spreadtrum.ims` (v35) dex says otherwise: SRMI is an **RCS / IMS data-channel**
dependency, and the Wi-Fi calling services never touch it.

Where the app references SRMI (class references in `classes.dex`):

| package | references |
|---|---|
| `com/spreadtrum/ims/srmi/rcs/` | 112 |
| `com/spreadtrum/ims/srmi/imsdc/` | 39 |
| `IwlanDataService`, `IwlanNetworkService`, `IwlanQualifiedNetworksService` | **0** |

The two SRMI generations are also different APIs, not two builds of one:

| generation | interface | shape |
|---|---|---|
| Android 13 (`Srmi.apk`, 2020-03-26) | `com.sprd.srmi.ISrmiService`, Java binder, registered by a persistent app — which needs system uid, and the service manager refuses it (`App UIDs cannot add services`) | message buffers: `create(String,int)`, `allocTxMessage`, `putByteExtra`/`putIntExtra`/`putStringExtra`, `sendTxMessage`, `getTLV`, `freeRxMessage`, `destroy` |
| Android 15 (what IMS v35 asks for) | `vendor.unisoc.frameworks.srmi.ISrmiManager/default`, AIDL, vendor-side, missing from this firmware | channels + callbacks: `createSrmiChannelWithCb(...)` → `ISrmiChannel`, `destroySrmiChannel`, `ISrmiCallback` |

A bridge is therefore buildable in principle — a root-registered `ISrmiManager` that
translates channel operations onto the legacy TLV calls — but the payoff would be RCS
bootstrap and IMS-DC, **not VoWiFi**, because nothing on the `Iwlan*` path calls SRMI in
the first place. The Wi-Fi calling services hand the tunnel to the framework's IWLAN data
service instead, which is the half that already works (`IImsRadio.notifyVoWifiEnable`
over RIL 8084). A `SrmiMgr do not ready` line therefore explains a failed RCS/IMS-DC
startup, not Wi-Fi calling. That closes §5 item 1 and item 2 as VoWiFi fixes.

### What the vendor tree does instead

A partial Nokia C12 (Unisoc) platform tree (`platform/vendor/NokiaC12/`) shows Unisoc
ships **two** IMS-side packages, not one:

* `com.spreadtrum.vowifi` + `com.spreadtrum.vowifi.conf`, declared in
  `frameworks/base/data/etc/com.spreadtrum.vowifi.xml` with only
  `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `ACCESS_FINE_LOCATION`,
  `ACCESS_COARSE_LOCATION`, `READ_PRIVILEGED_PHONE_STATE` and `allow-in-power-save`.
  This is the dedicated vendor VoWiFi app; it is absent from every dump we hold, and the
  Hot 40i image ships only `vendor/etc/init/vowifi.rc` (the property triggers below).
* `com.sprd.ImsConnectionManager`, needing only `READ_PRECISE_PHONE_STATE`.

The same tree carries `android/telephony/UniCarrierConfigManager.java`, the vendor
carrier-config namespace the app reads: `show_vowifi_icon_int`, `support_vowifi_mms`,
`support_vowifi_ecall`, `ecall_on_vowifi_first`, `deregister_vowifi_before_ecall`,
`deregister_vowifi_when_cellular_preffered`, `synchronous_setting_for_wfc_volte`,
`carrier_wfc_supports_ims_preferred_bool`, plus OEM EAP Wi-Fi keys. Useful if a future
device gets as far as an active WFC tunnel; none of it substitutes for the ePDG.

`vendor/etc/init/vowifi.rc` (from the X6528B dump) is the supported way to force
availability, rather than fighting CarrierConfig:

```
on property:persist.sys.vowifi.whitelist=true   -> setprop persist.dbg.wfc_avail_ovr 1
on property:persist.sys.vowifi.lab.sim=true     -> setprop persist.dbg.wfc_avail_ovr 1
                                              (both false) -> setprop persist.dbg.wfc_avail_ovr 0
```

On this device the override was already `1` at the time of the ePDG tests, so the
conclusion of the previous section stands unchanged: the framework side is willing, the
network is not.

Unisoc's own hardware guide adds the last piece of context: on UMS9230 a UART is
documented as reserved for low-power VoWiFi to the WCN chip (UMW2652). WFC in this
platform family is carried by vendor firmware, not by anything a GSI module can install.

## 2026-11-14: the VoWiFi stack Infinix left out (itel P682LPN, ums9230)

The vendor VoWiFi implementation is not missing from Unisoc platforms — it is missing
from *this product*. A dump of the itel P682LPN
(`gitgud.io/okbuddygsi-dumps/itel/itel-P682LPN`, one branch,
`sys_tssi_64_infinix-user-11-…-release-keys`) reports `ro.board.platform=ums9230`,
i.e. the same SoC family as the Smart 8 / Hot 40i, and carries the whole stack:

| Path in that dump | Size | What it is |
| --- | --- | --- |
| `system_ext/priv-app/SprdVoWifiService/SprdVoWifiService.apk` | 5.6 MB, 2 dexes | `com.spreadtrum.vowifi`, `sharedUserId=android.uid.phone`, links `com.unisoc.sdk.common`, `System.loadLibrary("support")` |
| `system_ext/priv-app/SprdVoWifiConfiguration/…apk` | — | `com.spreadtrum.vowifi.conf`, the Settings screen |
| `system_ext/bin/ju_ipsec_server` | 76 KB | ePDG IPsec daemon, unix socket `ju_ipsec_server`, `user root`, `group root vpn` |
| `system_ext/etc/init/sprd_vowifi.rc` | — | declares that daemon + the same `persist.dbg.wfc_avail_ovr` triggers listed above |
| `system_ext/etc/vowifi/ut_conf.xml` | — | uSIM/ePDG account config (`spn="Etisalat AE" mcc="424" mnc="{002}"`) |
| `system_ext/etc/permissions/com.spreadtrum.vowifi.xml` | — | privapp grants (`ACCESS_NETWORK_STATE`, `READ_PRIVILEGED_PHONE_STATE`, …, `allow-in-power-save`) |
| `vendor/etc/permissions/android.software.ipsec_tunnels.xml` | — | declares `android.software.ipsec_tunnels` |
| `ImsCM.apk`, `ims_bridged`, `libimsbrd.so`, `libsrmi.so` | — | IMS connection manager + bridge + SRMI |

Three things this settles:

1. **Our firmware has the hook, not the implementation.** The X6528B dump contains
   `vendor/etc/init/vowifi.rc` with byte-for-byte the same property triggers as the
   itel's `sprd_vowifi.rc` — `persist.sys.vowifi.whitelist=true -> persist.dbg.wfc_avail_ovr 1`
   — and no `ju_ipsec_server` service block, no `SprdVoWifiService`, no
   `com.spreadtrum.vowifi` permission file. The SKU was built with the capability wired
   in config and the components omitted.
2. **IPsec tunnel support is not the blocker either.** The feature is declared by the
   vendor XML on the itel and `pm list features` on the GSI already reports
   `android.software.ipsec_tunnels`.
3. **SRMI is still not on this path.** Neither dex in `SprdVoWifiService.apk` references
   `srmi`/`SrmiManager` at all — consistent with the reference counts measured in the
   v35 dex (`srmi/rcs` 112, `srmi/imsdc` 39, `Iwlan*` services 0).

Why it is reference material rather than a port: the service insists on
`android.uid.phone`, which on a GSI means the platform-certificate mismatch that forced
`patch-ims.sh` to strip `sharedUserId` in the first place (an app that needs the phone
uid cannot simply be re-signed). Behind that it needs `com.unisoc.sdk.common`, a native
`libsupport.so`, `ju_ipsec_server`, and an operator XML — and even with all of it in
place, EE's ePDG still answers the IKE_AUTH with private notify `16377`. The rejection
happens before any of this code runs.
