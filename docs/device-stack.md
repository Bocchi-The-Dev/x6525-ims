# Device IMS stack inventory (pulled over adb)

Everything under `device-pull/` was copied from the attached **Infinix X6525**
(Android 13, `ums9230`, GSI-based) with `adb pull`. This document is the map of
what was pulled, what was decompiled, and what is still opaque.

Device facts, live processes and HAL wiring are in
[`vendor-hals.md`](vendor-hals.md); the older standalone APK analysis is in
[`apk.md`](apk.md).

---

## 1. Where the IMS stack lives on this device

```
/system_ext/priv-app/
    ims/ims.apk                      com.spreadtrum.ims            (1,565,013 B)
    ImsStack/ImsStack.apk            com.android.imsstack          (5,004,619 B)
    ImsMediaService/ImsMediaService.apk  com.android.telephony.imsmedia (382,902 B)
    Iwlan/Iwlan.apk                  com.google.android.iwlan      (246,174 B)
    QualifiedNetworksService/*.apk   com.android.telephony.qns     (1,939,687 B)
    CarrierConfig/CarrierConfig.apk  com.android.carrierconfig     (303,682 B)
/product/priv-app/ImsServiceEntitlement/  com.android.imsserviceentitlement
/system_ext/bin/ims_bridged           native daemon (20,440 B)
/system_ext/lib64/{libimsbrd,libimsstack,libimsmedia}.so
/vendor/bin/hw/urild                  AIDL radio HAL service (all radio HALs)
/vendor/lib64/librilcore.so           HAL implementation (incl. IImsRadio)
/vendor_dlkm/lib/modules/ims_bridge.ko  kernel bridge module
```

There is **no** `/vendor/app/*ims*` and **no** HIDL IMS HAL library — the vendor
side is AIDL-only on this build.

### OAT/odex

`ImsStack`, `Iwlan`, `QualifiedNetworksService` and `CarrierConfig` ship
pre-optimised (`oat/arm64/*.odex` + `*.vdex`). Those were pulled but are not
decompilable to Java with the tooling here (no `baksmali`/`dexdump` for OAT);
the APKs contain the same `classes.dex` and were decompiled from there.

---

## 2. Pulled + decompiled APKs

| APK (package) | Decompiled Java files | Notes |
|---------------|----------------------|-------|
| `ImsStack.apk` (`com.android.imsstack`) | **911** | Native IMS core (`System.loadLibrary("imsstack")`); 373 classes in `com.android.imsstack`; `persistent`, `coreApp`, `android:enabled="false"`; service `com.android.imsstack.imsservice.ImsService` (`BIND_IMS_SERVICE`, `MMTEL_FEATURE`); 30 permissions; `minSdkVersion 37` |
| `QualifiedNetworksService.apk` (`com.android.telephony.qns`) | **661** | AOSP QNS bundled with its own copy of telephony/common libraries; decides which access network (IWLAN vs cellular) is qualified for IMS |
| `ImsMediaService.apk` (`com.android.telephony.imsmedia`) | **71** | The IMS media AIDL service (`android.telephony.imsmedia`), runs as `radio` |
| `Iwlan.apk` (`com.google.android.iwlan`) | **46** | AOSP/Google IWLAN (VoWiFi) data service |
| `CarrierConfig.apk` (`com.android.carrierconfig`) | **3** | Carrier config loader (mostly resource/overlay driven) |
| `ims/ims.apk` (`com.spreadtrum.ims`) | already decompiled (272 files) | **Byte-identical** to the `ims.apk` in this repo (SHA-256 `0bef8baa…`), so the existing `decompiled/sources` covers it |

Decompiled trees: `device-pull/decompiled/<App>/sources/…` (jadx, with the
decoded manifest under `resources/AndroidManifest.xml`).

Quick package breakdown for `ImsStack` (911 files):

```
373  com.android.imsstack                 the IMS core (services, JNI, SIP/IMS engine glue)
 28  android.telephony.imsmedia           media AIDL copies
 64  androidx.appcompat.widget
 37  androidx.core.view
 30  com.google.i18n
 21  androidx.emoji2.text
 11  kotlinx.coroutines.flow
```

The JNI surface is `com.android.imsstack.jni.JniIms`:

```java
static native void  nativeInit();
static native void  nativeDeInit();
static native long  nativeGetInterface(int i, int i2);
static native void  nativeReleaseInterface(long j);
static native int   nativeSendCommand(int i, int i2, byte[] bArr);
static native int   nativeSendData(long j, byte[] bArr);
static native byte[] nativeSendDataForSystem(long j, byte[] bArr);
```

implemented by `libimsstack.so` (12.8 MB, 18,774 exports, natives registered
dynamically).

---

## 3. Pulled native artifacts (vendor HAL focus)

| File | Size | Role |
|------|------|------|
| `vendor/bin/hw/urild` | 15,576 | AIDL radio HAL service, `vendor.ril-daemon`, user `radio` |
| `vendor/lib64/librilcore.so` / `vendor/lib/librilcore.so` | 835,696 / 612,972 | Implements `IImsRadio` (98 methods) + all other radio HALs |
| `vendor/lib64/vendor.unisoc.hardware.radio.ims-V1-ndk.so` (+32-bit) | 371,240 / 248,144 | AIDL stubs + parcelables for `IImsRadio` (hash `70beebfb…`, v2) |
| `vendor/lib64/vendor.unisoc.hardware.radio*.so` (7) | 10,616–119,048 | Unisoc ext radio HAL interfaces |
| `vendor/lib64/vendor.sprd.hardware.radio@1.0.so` | 757,200 | Legacy HIDL radio (no IMS variant present) |
| `vendor/lib64/libatci.so` | 70,080 | AT command interface |
| `vendor_dlkm/lib/modules/ims_bridge.ko` | 194,678 | Kernel bridge, not stripped, 49 global funcs |
| `system_ext/bin/ims_bridged` | 20,440 | Root daemon; **identical** to this repo's `ims_bridged` (`5ce5cdce…`) |
| `system_ext/lib64/libimsbrd.so` (+32-bit) | 19,312 / 9,876 | `imsbrd_*` API (13 functions), mtime 2026-11-12 (pushed) |
| `system_ext/lib64/libimsstack.so` | 12,795,144 | Native IMS core (not in git: size) |
| `system_ext/lib64/libimsmedia.so` | 925,416 | IMS media engine |
| `vendor/etc/vintf/**` (35) | 23,511 | `manifest_dualsim.xml` declares the AIDL HALs; compat matrix = vendor-ndk 33 |
| `vendor/etc/init/unisoc.rild.rc`, `vowifi.rc`; `system_ext/etc/init/ims_bridged.rc` | < 1 KB each | Service definitions and property glue |

Analysis outputs in `device-pull/analysis/`:

| File | Contents |
|------|----------|
| `imsradio-impl-methods.txt` | 98 demangled `IImsRadio` implementation methods from `librilcore.so` |
| `imsradio-impl-methods-raw.txt` | same, fully-qualified names |
| `ims_bridge.ko-functions.txt` | 49 global functions of the kernel module |
| `../MANIFEST.txt` | SHA-256 + size of every pulled file |

---

## 4. Service / owner map

| Binder name | Owner process | UID |
|-------------|---------------|-----|
| `vendor.unisoc.hardware.radio.ims.IImsRadio/slot1,slot2` | `urild` | radio (1001) |
| `android.hardware.radio.{data,messaging,modem,network,sim,voice}/slot1,slot2` | `urild` | radio |
| `vendor.unisoc.hardware.radio.*.IExtRadio*/slot1,slot2` | `urild` | radio |
| `telephony_ims` (`IImsRcsController`) | system_server | system |
| `/dev/socket/imsbr` (UNIX) | `ims_bridged` | root |
| generic netlink family `imsbr` | `ims_bridge.ko` | kernel |

---

## 5. IMS-related properties observed

| Property | Value | Meaning |
|----------|-------|---------|
| `persist.vendor.sys.volte.enable` | `true` | master VoLTE gate (read by `ImsConfigImpl`) |
| `persist.vendor.sys.single.imsstack` | `true` | select the CP/single IMS stack (n3am monitors start) |
| `persist.dbg.volte_avail_ovr` | `1` | force VoLTE availability |
| `persist.dbg.wfc_avail_ovr` | `1` | force VoWiFi availability (also set by `vowifi.rc`) |
| `persist.dbg.allow_ims_off` | `1` | allow IMS to be disabled |
| `persist.vendor.radio.imsua.setting` | `1` | carrier IMS UA setting |
| `persist.ims.apn` | `ims` | IMS APN hint |
| `persist.sys.wfc.supp_dual_sim` | `true` | dual-SIM VoWiFi |
| `persist.sys.ims.vt_resolution` | `1` | VT resolution profile |
| `gsm.sys.volte.state` | `0,1` | per-slot VoLTE registration state |
| `gsm.sys.vowifi.state` | `0,0` | per-slot VoWiFi state (not registered at capture time) |
| `gsm.sys.sim.volte.allowedplmn` | `1,1` | CP says VoLTE allowed on both slots |

Note `gsm.sys.vowifi.state = 0,0`: VoLTE was up, VoWiFi was not registered at the
time of capture, so the VoWiFi-only artifacts (`ims_bridged` socket traffic,
SRMI n3am messages) were not exercised.

---

## 6. Evidence of modification

Stock files in the erofs images carry mtime `2009-01-01 00:00`. These do not:

| File | mtime | Implication |
|------|-------|-------------|
| `/system_ext/priv-app/ims/ims.apk` | `2026-11-12 07:40` | pushed (and byte-identical to this repo's copy) |
| `/system_ext/lib64/libimsbrd.so` | `2026-11-12 07:40` | pushed |

So the IMS app and its bridge library on this handset are **user-supplied**, while
`urild`, `librilcore.so`, `ims_bridge.ko`, the VINTF manifests and the init
scripts are stock Unisoc/Infinix.

Additional anomalies consistent with a modded GSI:

* `ims.apk` declares `minSdkVersion 35` and `ImsStack.apk` declares `37`, yet the
  device is SDK 33 and both run.
* SELinux is **Permissive** on a `user` build with `ro.debuggable=0`.
* PHH Treble overlays (`me.phh.treble.overlay.ims*`) plus
  `com.android.overlay.imsstack_telephony` are installed.

---

## 7. Not decompiled / still opaque

* **OAT/VDEX** (`*.odex`, `*.vdex`) — no OAT decompiler available in this
  environment; the APK's `classes.dex` was used instead (same code).
* **`libimsstack.so`** — stripped, 18.8 k exports, C++ with dynamic JNI
  registration; only its surface (exports, deps, JNI signatures) is documented,
  not its internals.
* **`librilcore.so`** — stripped; method-level recovery relies on exported C++
  symbols (which `IImsRadio` has, so the HAL is fully enumerated) and on
  disassembly for bodies.
* **`ims_bridge.ko`** — has a symbol table, so its function inventory is complete,
  but its packet-processing logic is kernel C with CFI, and no source.
* **Modem firmware / `sipc-core`** — the CP-side IMS stack (the actual SIP/IPSec
  implementation) is not on the filesystem; only the AP↔CP shared-memory
  transport (`sipc-core`, used by `ims_bridge.ko` and `libimsstack.so`) is visible.

---

## Missing package: `com.spreadtrum.vowifi`

`com.spreadtrum.ims` requests `com.spreadtrum.vowifi.permission.ACCESS_CONFIGURATION`
(`decompiled/AndroidManifest.xml`, line 25), but the package is not installed on this
device, and no package on the device declares that permission:

```
$ adb shell pm list packages -u | grep -i -E 'vowifi|wfc'          # (no output)
$ adb shell cmd package list permissions | grep ACCESS_CONFIGURATION # (no output)
$ adb shell find /system /system_ext /product /odm /vendor -iname '*vowifi*'
/vendor/etc/init/vowifi.rc                                          # rc file only, no APK
```

Only three `com.spreadtrum.*` permissions exist device-wide
(`com.spreadtrum.ims.permisson.IMS_COMMON` and two from
`com.spreadtrum.proxy.nfwlocation`), so the request for `ACCESS_CONFIGURATION`
is silently dropped at install time.

### Was it findable online?

No. Checked 2026-11-13:

| Source | Result |
|---|---|
| Web search (`"com.spreadtrum.vowifi"`, package + permission, `Vowifi.apk` + spreadtrum) | only unrelated apps: `com.cast4tv.vowifi`, `com.vodafone.gr.vowifi`, `pl.orange.vowifi` |
| APKPure search | 17 unrelated apps, none matching |
| APKMirror search | "No results found matching your query" |
| Google Play | no such package |
| GitHub repo search (`spreadtrum vowifi`, `X6525`) | 0 relevant repos; only a TWRP device tree for X6525 |
| grep.app code index | 429 on every attempt (no hit when it did respond) |

It only ever ships inside the vendor firmware image. Infinix X6525 stock packages are
2.9-3.6 GB `.pac`/super dumps, and the free mirrors (firmwarefile, givemerom, filewale,
halabtech) gate downloads behind accounts or paid tiers.

### What this means

The VoWiFi *implementation* is not in the missing app - it is in code that **is**
present and already decompiled in this repo: `com/spreadtrum/ims/n3am/vowifi/`
(`Constants`, `CountryCodeHelper`, `Utilities`, `RequestResolver`, `PhoneStateMonitor`,
`WFCStateMonitorService`, `VideoStateNotifyService`) plus `libimsstack.so`, driven by the
`persist.sys.vowifi.whitelist` toggles in `/vendor/etc/init/vowifi.rc` (see
`docs/apk.md` and `docs/vendor-hals.md`). `com.spreadtrum.vowifi` is best read as a
legacy Android 9/10-era companion that hosted the WFC settings UI and owned that
permission; on this Android 13 build the app is gone while its permission request
survives, which is harmless but confirms it was dropped from the product.
