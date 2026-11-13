# Vendor IMS/radio HALs — decompiled from the device

Everything here was pulled from the attached **Infinix X6525** (`Infinix Smart 8`)
over `adb` and analysed on the host. This document covers the vendor HAL layer that
the IMS stack actually talks to, which is different from what the standalone
`ims.apk` in this repo *expects* (see §9).

---

## 1. Device of record

| Property | Value |
|----------|-------|
| Model / device | `Infinix_X6525` / `Infinix-X6525`, product `X6525-OPPJ` |
| Build fingerprint | `Infinix/X6525-OPPJ/Infinix-X6525:13/TP1A.220624.014/250909V212:user/release-keys` |
| Android | 13 (SDK **33**), `user` build, `ro.debuggable=0`, `ro.secure=1` |
| Platform | `ums9230` (Unisoc T6xx class), `arm64-v8a` |
| Boot | A/B, active slot `_a`, `ro.virtual_ab.enabled=true` |
| Partitions | `/vendor`, `/odm`, `/vendor_dlkm` → **erofs**, read-only |
| SELinux | **Permissive** |
| System | GSI-based: PHH Treble overlays installed (`me.phh.treble.overlay.*`, `com.android.overlay.imsstack_telephony`) |

Two consequences worth knowing up front:

* `ro.debuggable=0` means `adb root` is unavailable; all pulls were done as the
  `shell` user, which is enough because the vendor APKs and libs are world-readable
  and `/vendor/bin` is only `x`-searchable (that is why `ls /vendor/bin` fails but
  exact paths still pull).
* The device is **SELinux permissive**, which is why the pushed/modded IMS pieces
  can run at all.

### Processes serving IMS (live)

```
root      1563  [imsbr-ctrl[5-3]]          <- kernel workqueue thread (ims_bridge.ko)
root      1564  [imsbr-data[5-2]]          <- kernel workqueue thread
u0_a122   2249  com.android.imsstack       <- com.android.imsstack (native IMS core)
radio     2285  com.android.telephony.imsmedia
u0_a196   2720  com.spreadtrum.ims         <- the vendor IMS app (this repo's ims.apk)
u0_a107   3553  com.android.imsserviceentitlement
root      3067  ims_bridged                <- /system_ext/bin/ims_bridged
radio     1388  urild                      <- /vendor/bin/hw/urild  (all radio HALs)
```

`service list` confirms the HAL instances actually registered:

```
vendor.unisoc.hardware.radio.ims.IImsRadio/slot1:      [...]
vendor.unisoc.hardware.radio.ims.IImsRadio/slot2:      [...]
android.hardware.radio.{data,messaging,modem,network,sim,voice}/slot{1,2}
vendor.unisoc.hardware.radio.{data,messaging,modem,network,sim,voice}.IExtRadio*/slot{1,2}
telephony_ims: [android.telephony.ims.aidl.IImsRcsController]
```

**There is no HIDL IMS HAL on this device.** `vendor.sprd.hardware.radio.ims@1.0/1.1`
does not exist; only the AIDL interface `vendor.unisoc.hardware.radio.ims.IImsRadio`
(V1 NDK backend, instances `slot1`/`slot2`) is declared in VINTF and served.

---

## 2. HAL topology

```
 com.spreadtrum.ims (apk)                     com.android.imsstack (apk, persistent)
      │  ImsRadioInterface                        │  JniIms (native)
      │  (HIDL 1.0/1.1 path: absent)              │  System.loadLibrary("imsstack")
      ▼                                           ▼
 binder ndk: vendor.unisoc.hardware.radio.ims.IImsRadio/slotN
      │                                           libimsstack.so (12.8 MB, ELF Android 37)
      ▼
 /vendor/bin/hw/urild  ── links ──►  librilcore.so (835 KB, stripped)
      │                                  ├─ aidl::vendor::unisoc::hardware::radio::ims::ImsRadio       (98 methods)
      │                                  ├─ aidl::android::hardware::radio::voice::RadioVoice
      │                                  ├─ ...network / sim / data / messaging / modem
      │                                  └─ vendor.unisoc.hardware.radio.*::IExtRadio*
      ▼
 dispatchVoid/dispatchInts/dispatchString/dispatchStrings/dispatchRaw   (RIL request codes, 8000+)
      ▼
 vendor RIL ↔ CP (modem firmware), shared memory via sipc-core
      ▼
 ims_bridge.ko  ← generic netlink "imsbr" ← ims_bridged (root daemon)
```

Note that `librilcore.so` is not an IMS-only library: it implements **every**
radio AIDL HAL for this device in one process (`urild`). The IMS HAL is one class
among many.

---

## 3. The `IImsRadio` interface

| Property | Value |
|----------|-------|
| AIDL name | `vendor.unisoc.hardware.radio.ims.IImsRadio` |
| Descriptor | `vendor.unisoc.hardware.radio.ims.IImsRadio` |
| Stability hash | `70beebfb650e6191eb01f274476db7462ba8633c` |
| Version | **2** |
| Backend | NDK (`-V1-ndk.so`), i.e. `libbinder_ndk` |
| Instances | `slot1`, `slot2` |
| Transactions | 107 (+ `getInterfaceHash` 16777214, `getInterfaceVersion` 16777215) |
| Methods implemented in `librilcore` | **98** |

The interface library (`/vendor/lib64/vendor.unisoc.hardware.radio.ims-V1-ndk.so`,
371,240 B, stripped, 758 dynsyms) contains only `Bn*`/`Bp*` stubs, the
`IImsRadioDefault` no-op implementation and the parcelables. Its symbol table
proves the shape of the API:

```
aidl::vendor::unisoc::hardware::radio::ims::IImsRadio            (22 symbols)
aidl::...::BnImsRadio / BpImsRadio                               (Bp: 106)
aidl::...::IImsRadioResponse / BpImsRadioResponse / ...Default
aidl::...::IImsRadioIndication / BpImsRadioIndication / ...Default
parcelables: Dial, VideoPhoneDial, CallVoLTE, CallForwardInfoUri, UusInfo,
             ImsNetworkInfo, ImsRadioResponseInfo, ImsRadioIndicationType,
             ImsErrorCauseInfo, UceCapabilitiesInfo/ResponseInfo,
             DelegateRegistrationStateInfo, TerminatedReason, SliceInfoExt,
             TrafficDescriptorExt, QosExt/EpsQosExt/NrQosExt, OsAppIdExt, ...
```

Transaction IDs (from the matching AIDL in the decompiled APK) run
`1..106` with a second block `100..106` for the newer additions, e.g.
`TRANSACTION_dial = 13`, `TRANSACTION_acceptCall = 8`,
`TRANSACTION_getImsRegistrationState = 31`,
`TRANSACTION_setupImsDataCall = 99`, `TRANSACTION_deactivateImsDataCall = 100`,
`TRANSACTION_getImsEmergencySupport = 101`,
`TRANSACTION_getDataChannelCapability = 102`. Full tables:
`device-pull/analysis/imsradio-impl-methods.txt` (98 impl methods, demangled).

---

## 4. The implementation: `librilcore.so`

| Property | Value |
|----------|-------|
| Path | `/vendor/lib64/librilcore.so` (835,696 B) and `/vendor/lib/librilcore.so` (612,972 B) |
| Build ID | `5ed62c17deaf09627b31efa572722ade` |
| Stripped | yes (no `.symtab`), 1,488 dynsyms, 1,230 defined |
| Loaded by | `/vendor/bin/hw/urild` (15,576 B bootstrap, also stripped) |

The IMS HAL class is `aidl::vendor::unisoc::hardware::radio::ims::ImsRadio`, a
`BnImsRadio` subclass. Its 98 instance methods are exported symbols, which makes
the whole HAL surface recoverable without guesswork:

```
ImsRadio::dial(int, Dial const&)              ImsRadio::acceptCall(int)
ImsRadio::dialRTT / emergencyDial / emergencyDialRTT / videoPhoneDial
ImsRadio::hangup / hangupForegroundResumeBackground / hangupWaitingOrBackground
ImsRadio::conference / explicitCallTransfer / ImsInitialGroupCall / ImsAddGroupCall
ImsRadio::ImsHoldSingleCall / ImsMuteSingleCall / ImsSilenceSingleCall
ImsRadio::ImsEnableLocalConference / ImsHandover / holdActiveCall / enableLocalHold
ImsRadio::requestVolteCallMediaChange / responseVolteCallMediaChange
ImsRadio::volteCallFallBackToVoice / callMediaChangeRequestTimeOut
ImsRadio::getCallWaiting / setCallWaiting / getClip / getClir / updateCLIP
ImsRadio::getCallForwardStatusUri / setCallForwardUri / getFacilityLockForApp
ImsRadio::sendUssd / changeBarringPassword / getLastCallFailCause
ImsRadio::sendSms / acknowledgeSms / getSmsBearer / setSmsBearer / setImsSmscAddress
ImsRadio::getImsRegistrationState / initISIM / getVoLTEAllowedPLMN / getRTTAllowedPLMN
ImsRadio::getPAU / setPAU / getImsRegAddress / setImsRegAddress
ImsRadio::getImsPcscfAddress / setImsPcscfAddress / getImsPaniInfo
ImsRadio::getImsStackVersion / getImsUserAgent / setCarrierImsUserAgent
ImsRadio::getSrvccCapbility / getSpecialRatcap / getImsBearerState
ImsRadio::getImsVoiceCallAvailability / setImsVoiceCallAvailability
ImsRadio::getImsCurrentCalls / setLocalTone / enableIms
ImsRadio::setupImsDataCall / deactivateImsDataCall / getDataChannelCapability
ImsRadio::notifyVoWifiEnable / notifyVoWifiCallStateChanged / notifyVoWifiWhiteList
ImsRadio::notifyDataRouterUpdate / notifyImsHandoverStatusUpdate
ImsRadio::notifyImsNetworkInfoChanged / notifyImsCallEnd / notifyHandoverCallInfo
ImsRadio::enableWiFiParamReport / enableExceptionEvents / setRTTEnable
ImsRadio::setRTTChannelEnable / sendRTTMessage / getRTTAllowedPLMN
ImsRadio::bootstrapAuthentication / publishCapabilities / subscribeForCapabilities
ImsRadio::sendOptionsCapabilityRequest / sendSipMessage / closeDialog
ImsRadio::setUceCapabilities / updateSipDelegateRegistration
ImsRadio::triggerSipDelegateDeregistration / triggerFullNetworkRegistration
ImsRadio::setVideoResolution / getVideoResolution / enableLocalHold
```

### How a call reaches the modem

Each method is a thin marshaller onto the vendor RIL channel. Example
(`ImsRadio::acceptCall`, `0xabe70`):

```asm
ldr   w1, [x20, #0x50]        ; client id
mov   w0, w19                 ; AIDL serial
mov   w2, #0x1f49             ; RIL request 8009 = IMS_ACCEPT_CALL
bl    dispatchVoid            ; (serial, clientId, request)
bl    AStatus_newOk           ; return status
ret
```

so `acceptCall` → `dispatchVoid(serial, client, 8009)`, i.e. the vendor's IMS RIL
request namespace starts at **8000**. The dispatchers themselves are exported:

```
dispatchVoid(int,int,int)
dispatchInts(int,int,int,int,...)
dispatchString(int,int,int,char const*)
dispatchStrings(int,int,int,std::vector<std::string> const&)
dispatchStrings(int,int,int,bool,int,...)
dispatchRaw(int,int,int,std::vector<unsigned char> const&)
```

Responses come back through free functions in the same namespace, which the RIL
channel calls when the CP replies:

```
ims::populateImsResponseInfo(ImsRadioResponseInfo&, int serial, int error, RIL_Errno)
ims::imsResponseInt(ImsRadioResponseInfo&, int, int, RIL_Errno, void*, size_t)
ims::imsResponseIntOrEmpty(...)      ims::acceptCallResponse(...)
ims::convertIntToImsRadioIndicationType(int)
```

That is the complete request/response/indication plumbing: AIDL → `dispatch*` →
`RIL_REQUEST_*` (8000+) → CP, and CP → `*Response` → `IImsRadioResponse` /
`IImsRadioIndication` callbacks.

---

## 5. `urild` and its init script

`/vendor/bin/hw/urild` (15,576 B, PIE, stripped) is a bootstrapper: it links
`libcutils`, `liblog`, `librilcore.so` and exports almost nothing itself
(`record_stream_free`, a pile of `RIL_SIM_SAP_*_fields` tables).

`/vendor/etc/init/unisoc.rild.rc`:

```rc
service vendor.ril-daemon /vendor/bin/hw/urild
    class core
    user radio
    group radio cache inet misc audio log readproc wakelock sdcard_rw shell system dhcp
    capabilities BLOCK_SUSPEND NET_ADMIN NET_RAW

#STK BIP IPV6
service vendor.stk /vendor/bin/netbox.sh stk
    user root
    disabled
    oneshot
```

`NET_ADMIN` + `NET_RAW` are exactly what the IMS/VoWiFi data path needs (policy
routing, raw sockets), and `urild` runs as `radio`, not root — so anything that
needs root (marks on foreign fds, iptables) is done by `ims_bridged` instead.

---

## 6. `libimsbrd.so` — the library twin of `ims_bridged`

| Property | Value |
|----------|-------|
| Path | `/system_ext/lib64/libimsbrd.so` (19,312 B), `/system_ext/lib/libimsbrd.so` (9,876 B) |
| NEEDED | `liblog`, `libnetutils`, `libcutils`, `libnetlink`, `libc++`, `libc`, `libm`, `libdl` |
| Exports | 13 functions |

```
imsbrd_send_src_mac      imsbrd_send_dst_mac      imsbrd_set_callstate
imsbrd_set_cur_call_sim  imsbrd_add_tuple         imsbrd_del_tuple
imsbrd_reset_tuple       imsbrd_add_spi           imsbrd_del_spi
imsbrd_get_oseq_by_spi   imsbrd_set_lp_state      imsbrd_enable_mark
imsbrd_enable_vrt
```

This is the same command set as the `ims_bridged` socket protocol (see
[`ims-bridged.md`](ims-bridged.md) §6), exposed as C functions so an in-process
client can skip the socket. Note:

* `ims_bridged` declares `libimsbrd.so` in `DT_NEEDED` but imports **no** symbols
  from it — it carries its own copy of the logic (that resolves the open question
  in the earlier report: the library is a parallel implementation, not a dependency
  in practice).
* Nothing in `librilcore.so` or `libimsstack.so` imports `imsbrd_*` either, so on
  this build the library is effectively unused by the HALs (kept for ABI
  compatibility / other vendor clients).
* `/system_ext/lib64/libimsbrd.so` has mtime **2026-11-12 07:40**, the same as
  `ims.apk`, while every stock file is dated `2009-01-01` — both were pushed onto
  the device after the fact.

---

## 7. `libimsstack.so` — the new (AOSP-style) IMS core

`/system/system_ext/lib64/libimsstack.so`: **12,795,144 B**, `ELF 64-bit ... for
Android 37`, stripped, **18,774 exported symbols**, no `Java_*` exports.

NEEDED: `libcrypto`, `libssl`, `libaconfig_storage_read_api_cc`, `libbinder`,
`libcutils`, `liblog`, `libnativehelper`, `libutils`, `libxml2`, `libz`,
`server_configurable_flags`, `libc++`, `libc`, `libm`, `libdl`.

It is the native engine behind `com.android.imsstack` (i.e. `ImsStack.apk`, 911
decompiled classes, package `com.android.imsstack`, `persistent`, `coreApp`,
`android:enabled="false"`, service
`com.android.imsstack.imsservice.ImsService` with `BIND_IMS_SERVICE` +
`MMTEL_FEATURE`). Because it registers its natives dynamically (no `Java_*`
symbols), the JNI surface is best read from the Java side
(`com/android/imsstack/jni/JniIms.java`):

```java
nativeInit();  nativeDeInit();
nativeGetInterface(int, int) -> long        // interface handle, per slot/type
nativeReleaseInterface(long);
nativeSendCommand(int, int, byte[])  -> int
nativeSendData(long, byte[])         -> int
nativeSendDataForSystem(long, byte[])-> byte[]
```

So the "IMS core" is a single native library driven by opaque
command/interface handles — a very different architecture from the older
`com.spreadtrum.ims` (which talks to the radio HAL from Java). Both are present
and both run on this device, which is what `persist.vendor.sys.single.imsstack`
selects between.

---

## 8. `ims_bridge.ko` — the kernel half of VoWiFi

| Property | Value |
|----------|-------|
| Path | `/vendor_dlkm/lib/modules/ims_bridge.ko` (194,678 B) |
| Type | ELF64 relocatable AArch64, BuildID `a413c723d0421331`, **not stripped** |
| modinfo | `name=ims_bridge`, `license=GPL`, `depends=sipc-core`, `description=IMS bridge for two IMS Stacks in both AP and CP` |
| vermagic | `5.4.210-android12-9-667269-g856cdf2f247e-ab665 SMP preempt mod_unload modversions aarch64` |
| Params | `vowifi_in_mark:uint`, `tcpdump_enable:int` (exactly the two sysfs files `ims_bridged` writes) |
| Code | `.text` 0xb650, 49 global functions, CFI checks, `.init.text`, `.exit.text` |

Recovered function inventory (49, `device-pull/analysis/ims_bridge.ko-functions.txt`):

```
imsbr_core_init / imsbr_core_exit          module init/exit
imsbr_netlink_init / imsbr_netlink_exit    generic netlink family "imsbr"
imsbr_hooks_init / imsbr_hooks_exit        netfilter hook registration
imsbr_nf_register / imsbr_nf_unregister
imsbr_sipc_init / imsbr_sipc_exit / imsbr_sipc_init_work /
imsbr_sipc_query_to_register / imsbr_sipc_destroy            shared-memory IPC to CP
imsbr_flow_add / del / match / reset       tuple (IPSec SA) table
imsbr_spi_match / imsbr_tuple2nftuple / imsbr_parse_nfttuple / imsbr_tuple_validate
imsbr_process_packet / imsbr_process_msg / imsbr_packet_relay2cp
imsbr_set_callstate / imsbr_do_call_state / imsbr_do_lp_state
imsbr_build_cmd / imsbr_allocskb / imsbr_dumpcap
imsbr_sblock_get / put / receive / release / send
imsbr_dst_get_neighbour / imsbr_notify_ltevideo_apsk
imsbr_test_init / imsbr_test_exit
```

Command vocabulary inside the module (string table):

```
aptuple / aptuple-add / aptuple-del / aptuple-reset
cptuple / cptuple-add / cptuple-del / cptuple-reset
add spi / del spi
```

i.e. the module keeps **two** tuple tables — AP-side and CP-side — and mirrors
them, which is why the daemon's netlink command 2 is "addtuple" for both
directions and why the module needs a reset per side. Runtime traces:

```
sprd-imsbr: add esp spi %x / del esp spi %x
sprd-imsbr: spi %x seq %d
sprd-imsbr: output spi %x matched, update seq to %d
sprd-imsbr: reset %d %stuple flows
sprd-imsbr: parse tuple fail, len=%d, nhoff=%d, l3num=%d
sprd-imsbr: mac: %02x:..., local mac %02x:...
sprd-imsbr: %s: src=%pI4 dst=%pI4 p=%u len=%u mark=%#x
```

The two kernel threads observed in `ps` (`[imsbr-ctrl[5-3]]`,
`[imsbr-data[5-2]]`) match `imsbr_ctrl`/`imsbr_data` workqueues in the module.

### Init ordering (from the pulled rc files)

```rc
# /system_ext/etc/init/ims_bridged.rc
service ims_bridged /system_ext/bin/ims_bridged
    class main
    user root
#write /sys/module/ims_bridge/parameters/volte_video_apsk 1
```

`ims_bridged` therefore starts in `class main` as **root**, while `urild` starts
in `class core` as `radio`. Both the socket (`/dev/socket/imsbr`) and the sysfs
parameter writes require root; `ims_bridge.ko` must already be loaded
(`vendor_dlkm`) or the daemon logs `genl_ctrl_resolve error`.

`/vendor/etc/init/vowifi.rc` is purely property glue:

```rc
on property:persist.sys.vowifi.whitelist=true
    setprop persist.dbg.wfc_avail_ovr 1
on property:persist.sys.vowifi.lab.sim=true
    setprop persist.dbg.wfc_avail_ovr 1
on property:persist.sys.vowifi.lab.sim=false && property:persist.sys.vowifi.whitelist=false
    setprop persist.dbg.wfc_avail_ovr 0
```

---

## 9. What this tells us about the two IMS APKs

`vendor.unisoc.hardware.radio.ims` is **AIDL only** here, but the older
`com.spreadtrum.ims` app in this repo contains both a HIDL path
(`vendor.sprd.hardware.radio.ims@1.0/1.1`, service names `slot1..slot3`) and an
AIDL path. On this device the HIDL libraries are absent, so:

* `ImsRadioInterface.getRadioProxy()` will fail on the HIDL attempts and fall back
  to the AIDL (`vendor.unisoc.hardware.radio.ims-V1-ndk.so` + `librilcore.so`).
* The APK's `V1_0`/`V1_1` HIDL stubs are dead code on this build.

Two further discrepancies are worth flagging:

| Artifact | Declares | Device | Observation |
|----------|----------|--------|-------------|
| `ims.apk` (`com.spreadtrum.ims`) | `minSdkVersion 35`, `targetSdk 35` | SDK 33 | Android 13 cannot normally install a minSdk-35 APK; it is present and running, and its mtime (`2026-11-12 07:40`) shows it was **pushed**, not shipped in the erofs image. |
| `ImsStack.apk` (`com.android.imsstack`) | `minSdkVersion 37`, `compileSdk 37` | SDK 33 | Same anomaly; `android:enabled="false"`, `persistent`, started by overlay/config. |

Together with `ro.debuggable=0` but SELinux permissive and PHH overlays installed,
this device is a **modded GSI setup** where the IMS APKs and `libimsbrd.so` have
been replaced on `/system_ext` after the fact. That is the environment the
documented stack has to survive in.

---

## 10. Files pulled (vendor HAL focus)

| Path on device | Size | In git |
|----------------|------|--------|
| `/vendor/bin/hw/urild` | 15,576 | yes |
| `/vendor/lib64/librilcore.so` | 835,696 | yes |
| `/vendor/lib/librilcore.so` | 612,972 | yes |
| `/vendor/lib64/vendor.unisoc.hardware.radio.ims-V1-ndk.so` | 371,240 | yes |
| `/vendor/lib64/vendor.unisoc.hardware.radio{,.data,.messaging,.modem,.network,.sim,.voice}-V1-ndk.so` | 10,616–119,048 | yes |
| `/vendor/lib64/vendor.sprd.hardware.radio@1.0.so` | 757,200 | yes |
| `/vendor/lib64/libatci.so` | 70,080 | yes |
| `/vendor/lib/vendor.unisoc.hardware.radio.ims-V1-ndk.so` | 248,144 | yes |
| `/vendor_dlkm/lib/modules/ims_bridge.ko` | 194,678 | yes |
| `/vendor/etc/init/unisoc.rild.rc`, `/vendor/etc/init/vowifi.rc` | < 1 KB each | yes |
| `/vendor/etc/vintf/**` (35 files incl. `manifest_dualsim.xml`) | 23,511 | yes |
| `/system/system_ext/bin/ims_bridged` | 20,440 | yes (identical to repo copy) |
| `/system/system_ext/lib64/libimsbrd.so`, `/system_ext/lib/libimsbrd.so` | 19,312 / 9,876 | yes |
| `/system/system_ext/etc/init/ims_bridged.rc` | — | yes |
| `/system/system_ext/lib64/libimsstack.so` | 12,795,144 | no (size) |
| `/system/system_ext/lib64/libimsmedia.so` | 925,416 | yes |
| `/system_ext/priv-app/**/*.apk`, `*.odex`, `*.vdex` | 19 MB + 12 MB | no (size) |

Hashes for every pulled file: `device-pull/MANIFEST.txt`.
APK-level inventory and decompiled-class summaries: [`device-stack.md`](device-stack.md).

---

## 11. Reproducing this analysis

```bash
D=<device-serial>
adb -s $D shell 'service list | grep -i -E "ims|radio"'        # HAL instances
adb -s $D shell 'lshal | grep -i ims'                          # (empty: AIDL only)
adb -s $D pull /vendor/lib64/librilcore.so .
nm -D -C --defined-only librilcore.so | grep 'ims::ImsRadio::' # 98 methods
readelf -d librilcore.so | grep NEEDED                         # deps
readelf -sW /vendor_dlkm/lib/modules/ims_bridge.ko | awk '$4=="FUNC"'  # .ko symbols
strings -a ims_bridge.ko | grep -E '^parm|vermagic|imsbr'
```

Caveats: `librilcore.so`, `urild`, `libimsstack.so` and `vendor.unisoc.hardware.
radio.ims-V1-ndk.so` are **stripped**, so method bodies are disassembly-only;
method names survive only because C++ exports them. `ims_bridge.ko` is not
stripped and has a full symbol table, but is kernel code compiled for
`5.4.210-android12-9` with CFI and modversions.
