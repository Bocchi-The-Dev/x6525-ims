# `ims.apk` — `com.spreadtrum.ims`

The Unisoc/Spreadtrum IMS application: Android's `ImsService` implementation plus
the vendor VoWiFi/IWLAN, GBA, data-channel, video-telephony and RCS pieces.

---

## 1. Container

| Property | Value |
|----------|-------|
| SHA-256 | `0bef8baa04e555e149e127c369bdd55862125025b44ccc0ea9aa6ecd331eb857` |
| Size | 1,565,013 bytes |
| APK signing | `file(1)` reports an **APK Signing Block** and there is **no `META-INF/`** → v2/v3 signature only, no v1 JAR signature |
| Entries | 5 |

| Entry | Size | Notes |
|-------|------|-------|
| `AndroidManifest.xml` | 11,484 | binary XML |
| `classes.dex` | 1,366,220 | `dex\n039` |
| `classes2.dex` | 188,828 | `dex\n039` |
| `resources.arsc` | 40 | **empty resource table** (header only) |
| `com/spreadtrum/ims/RILRequest.uau` | 424 | stray build/debug artifact (see §4) |

Notable absences: no `lib/` (no native code), no `assets/`, no raw resources, no
`META-INF/`. Everything the app needs at runtime lives in the two DEX files; all
drawables/strings come from the framework.

The empty `resources.arsc` is why the code only refers to `android.R.*`
resources — see §6.3, which is directly relevant to GSI portability.

## 2. Build identity

Decoded manifest header:

```xml
<manifest package="com.spreadtrum.ims"
          android:versionCode="35" android:versionName="15"
          android:compileSdkVersion="35" android:compileSdkVersionCodename="15"
          platformBuildVersionCode="35" platformBuildVersionName="15"
          coreApp="true">
    <uses-sdk android:minSdkVersion="35" android:targetSdkVersion="35"/>
```

* Android **15**, API 35, min == target == compile.
* `coreApp="true"` → must be on the system/vendor image and is started early.
* The ELF note in `ims_bridged` says API 33, so the two artifacts were not built
  from the same tree; only the APK is API-35-bound.

## 3. Manifest

### 3.1 Custom permissions (both `system|signature`)

| Permission | Purpose |
|-----------|---------|
| `com.spreadtrum.ims.permisson.IMS_COMMON` | guards `IImsServiceEx`, `IImsUtEx` and `ImsCallParameterService` (note the vendor's spelling: *permisson*) |
| `com.newcall.permission.BIND_DC_SERVICE` | guards `ImsDataChannelService` |

### 3.2 Protected broadcasts

```
com.spreadtrum.ims.VOLTE_REGISTED
com.spreadtrum.ims.acs.AcsController.ACTION_RETRY
com.android.ims.IMS_SERVICE_UP
```

### 3.3 Permissions requested (23)

`BROADCAST_STICKY`, `ACCESS_FINE_LOCATION`, `com.spreadtrum.vowifi.permission.ACCESS_CONFIGURATION`,
`CAMERA`, `WAKE_LOCK`, `UPDATE_DEVICE_STATS`, `DEVICE_POWER`, `MODIFY_PHONE_STATE`,
`READ_PRECISE_PHONE_STATE`, `CONTROL_INCALL_EXPERIENCE`, `READ_PRIVILEGED_PHONE_STATE`,
`com.spreadtrum.ims.permisson.IMS_COMMON`, `com.spreadtrum.ims.permisson.SRMI_COMMON`,
`unisoc.permission.SELF_REGISTER`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`,
`CHANGE_WIFI_STATE`, `WRITE_SECURE_SETTINGS`, `BROADCAST_PACKAGE_REMOVED`,
`READ_CONTACTS`, `SYSTEM_ALERT_WINDOW`, `NETWORK_SETTINGS`.

Most of these are **signature|privileged** on stock Android. On a GSI the app must
therefore be installed as a privileged app *and* signed with a key the system
trusts, otherwise the platform silently downgrades or denies them (see §7).

### 3.4 `<application>`

```xml
<application android:name="ImsApp"
             android:allowBackup="false"
             android:extractNativeLibs="true"
             android:defaultToDeviceProtectedStorage="true"
             android:directBootAware="true"
             android:usesNonSdkApi="true">
```

`android:name="ImsApp"` has no dot, so `PackageParser.buildClassName()` expands it
to `com.spreadtrum.ims.ImsApp`. There are **no activities, receivers or
providers** — the package is service-only. `usesNonSdkApi` acknowledges the
`com.android.internal.*` and `com.android.ims.internal.*` imports.

### 3.5 Services (10)

| Service | Permission | Exported | Intent filter / metadata |
|---------|-----------|----------|--------------------------|
| `ImsAdapterService` | `android.permission.BIND_IMS_SERVICE` | yes | action `android.telephony.ims.ImsService`; metadata `MMTEL_FEATURE=true`, `EMERGENCY_MMTEL_FEATURE=true` |
| `IwlanNetworkService` | `BIND_TELEPHONY_NETWORK_SERVICE` | no | `android.telephony.NetworkService` |
| `IwlanQualifiedNetworksService` | `BIND_TELEPHONY_DATA_SERVICE` | no | `android.telephony.data.QualifiedNetworksService` (and a copy with category `com.unisoc.ims.tests`) |
| `IwlanDataService` | `BIND_TELEPHONY_DATA_SERVICE` | no | `android.telephony.data.DataService` (and test copy) |
| `UnisocGbaService` | `BIND_GBA_SERVICE` | no | `android.telephony.gba.GbaService` |
| `n3am.vowifi.WFCStateMonitorService` | — | no | none |
| `n3am.vowifi.PhoneStateMonitor` | — | no | none |
| `n3am.vowifi.RequestResolver` | — | no | none |
| `n3am.vowifi.VideoStateNotifyService` | — | no | `com.android.ims.internal.IN3AMVideoStateNoitfy` (vendor typo for *Notify*) |
| `datachannel.ImsDataChannelService` | `com.newcall.permission.BIND_DC_SERVICE` | yes | `com.newcalllib.datachannel.V1_0.ImsDataChannelService` |
| `datachannel.ImsCallParameterService` | `IMS_COMMON` | yes | `com.unisoc.ims.ImsCallParameterService` |

The `com.unisoc.ims.tests` categories duplicate the standard filters so that the
vendor's own test harness can bind them explicitly.

## 4. The stray `RILRequest.uau`

The APK contains one file outside the DEX/resource set:

```
signature,file,startline,startcol,endline,endcol,properties
Lcom/spreadtrum/ims/RILRequest;->mSerial:I,vendor/sprd/modules/imsservice/src/com/spreadtrum/ims/RILRequest.java,38,5,38,25,
Lcom/spreadtrum/ims/RILRequest;->mRequest:I,...,40,5,40,25,
Lcom/spreadtrum/ims/RILRequest;->mResult:Landroid/os/Message;,...,42,5,42,25,
Lcom/spreadtrum/ims/RILRequest;->obtain(ILandroid/os/Message;)Lcom/spreadtrum/ims/RILRequest;,...,70,5,70,25,
Lcom/spreadtrum/ims/RILRequest;->release()V,...,153,5,153,25,
Lcom/spreadtrum/ims/RILRequest;->serialString()Ljava/lang/String;,...,181,5,181,25,
Lcom/spreadtrum/ims/RILRequest;->onError(ILjava/lang/Object;)V,...,202,5,202,25,
```

What it tells us:

* It is a **symbol → source-location map** (a Unisoc build tool's debug manifest,
  extension `.uau`), not code and not a signature despite the first column name.
* The original source path is
  `vendor/sprd/modules/imsservice/src/com/spreadtrum/ims/RILRequest.java` — this
  package is Unisoc's fork of AOSP's `frameworks/opt/telephony` RIL request pool,
  moved into the vendor tree.
* It leaked into the APK (build slip), which is why `/tmp`-style debug info for
  exactly one class appears here.
* The line numbers confirm the class layout in the decompiled
  `com/spreadtrum/ims/RILRequest.java` (fields at 38/40/42, methods at
  70/153/181/202).

## 5. Package map (272 classes)

| Package | Classes | Contents |
|---------|---------|----------|
| `vendor.unisoc.hardware.radio.ims` | 80 | AIDL IMS radio HAL types (`IImsRadio`, `IImsRadioIndication`, `IImsRadioResponse`, `Dial`, QoS/slice/traffic-descriptor extensions) |
| `vendor.sprd.hardware.radio.ims.V1_0` | 40 | HIDL `@1.0` IMS radio HAL |
| `com.spreadtrum.ims` | 37 | the app: `ImsApp`, `ImsAdapterService`, `ImsService`, `ImsRadioInterface`, `ImsRadioServiceProxy`, `ImsConfigImpl`, `ImsRegister`, `Iwlan*Service`, UT/ECBM/RCS/VT entry points |
| `com.android.ims.internal` | 24 | vendor copies of AOSP internal IMS AIDL (`IImsServiceEx`, `IImsUtEx`, `ImsManagerEx`, callbacks, `ImsCallIdsInfor`, …) |
| `vendor.sprd.hardware.radio.ims.V1_1` | 13 | HIDL `@1.1` additions (`TerminatedReason`, `UceCapabilitiesInfo`, `OptionsResponseInfo`, …) |
| `com.spreadtrum.ims.acs` | 12 | RCS/ACS provisioning (`AcsProvisioning*`, `TerminalInfo`, `ContactUtil`) |
| `com.newcalllib.datachannel.V1_0` | 10 | AIDL for the "new call" data channel (Google/Unisoc DC API) |
| `com.spreadtrum.ims.n3am.vowifi` | 7 | VoWiFi control plane: `Constants`, `RequestResolver`, `PhoneStateMonitor`, `WFCStateMonitorService`, `VideoStateNotifyService`, `CountryCodeHelper`, `Utilities` |
| `com.spreadtrum.ims.datachannel` | 6 | `ImsDataChannelService`, `ImsCallParameterService`, negotiation/config |
| `com.android.unisoc.telephony` | 5 | `RadioInteractor` (AT/CP bridge), SIM/24.008 indications |
| `com.spreadtrum.ims.srmi.imsdc` / `.rcs` | 5 + 5 | SRMI message plumbing for data-channel and RCS |
| `com.spreadtrum.ims.vt` | 4 | `ImsVideoCallProvider`, `VideoCallEngine`, `VTManagerProxy`, `VideoCallCameraManager` |
| `com.spreadtrum.ims.srmi` | 3 | `SrmiServiceProxy`, `SRMIRequest`, `Utils` |
| `com.spreadtrum.ims.ut` | 3 | `ImsUtImpl`, `ImsUtListenerEx`, `SuppSvcNetworkManager` |
| `vendor.unisoc.frameworks.srmi` | 3 | `ISrmiManager`, `ISrmiChannel`, `ISrmiCallback` (shared-memory CP messaging) |
| `com.spreadtrum.ims.gba` | 2 | `UnisocGbaService`, `GbaHandler` |
| `com.spreadtrum.ims.n3am.util` | 2 | `NativeHelper`, `Utils` |
| `com.spreadtrum.ims.sip` | 2 | `SipDelegateImpl`, `SipTransportImpl` (IMS SIP delegate for RCS) |
| `com.unisoc.datachannel` | 2 | `DataChannelManager`, `PeerConnectionHandler` |
| `android.hidl.base.V1_0` | 2 | HIDL base interface stubs |
| `com.android.unisoc.telephony.aidl` | 2 | `IRadioInteractor(+Listener)` |
| `com.android.unisoc.telephony.numberControl` | 1 | `VowifiNumberControlInfo` |
| `com.spreadtrum.ims.smsDomainSelection` | 1 | `DomainSelectionSmsManager` |
| `com.spreadtrum.ims.utils` | 1 | `Base58` |

Full per-class listing with sizes and method counts: [`class-index.md`](class-index.md).

## 6. Startup and control flow

### 6.1 `ImsApp.onCreate()`

```java
mIMSLogController = new IMSLogController(getBaseContext());

if (!pm.hasSystemFeature("android.hardware.telephony.ims")) {
    Log.w(TAG, "don't support telephony ims feature "); return;
}
Log.i(TAG, "ImsApp Boot Successfully." + versionName);

if (!ImsConfigImpl.isImsEnabledBySystemProperties(this)
        && !ImsConfigImpl.isVoWiFiEnabledByBoard(this)) {
    Log.w(TAG, "Could Not Start Ims Service because volte disabled by system properties!");
    return;
}
if (UserHandle.myUserId() != 0) return;

startService(new Intent().setComponent(
        new ComponentName(getPackageName(), ImsAdapterService.class.getName())));
```

So the app boots only when

* the platform advertises `android.hardware.telephony.ims`, **and**
* one of the enable gates is true (`persist.vendor.sys.volte.enable`,
  `persist.dbg.wfc_avail_ovr == 1`, a framework bool resource, or the board VoWiFi
  bool), **and**
* it runs as user 0.

### 6.2 `ImsAdapterService`

* `onCreate()` re-checks the same gate, builds `ImsService` (the `ImsAdapter`
  implementation) and then registers two **extra** binder services in
  `ServiceManager`:

  ```java
  ServiceManager.addService(ImsManagerEx.IMS_SERVICE_EX, mImsServiceExBinder);
  ServiceManager.addService(ImsManagerEx.IMS_UT_EX,      mImsUtExBinder);
  ```

  Both calls are wrapped in `catch (SecurityException)` logging
  `"addService ims_ex failed (app uid)"` — i.e. **failure is expected and silent
  when the APK is not a platform app**. This is the mechanism by which the whole
  Unisoc extension surface (`IImsServiceEx`, `IImsUtEx`, VoWiFi callbacks) can
  disappear while MMTEL still works.
* `onBind()` returns `mImsServiceController` (`IImsServiceController.Stub`)
  regardless of the intent action, so telephony always gets the AOSP controller.
* Every `IImsServiceEx`/`IImsUtEx` `onTransact` checks
  `checkCallingOrSelfPermission("com.spreadtrum.ims.permisson.IMS_COMMON")` and
  returns `false` on mismatch, logging `"IImsServiceEx-> permission denied !"`.

### 6.3 The two runtime gates (GSI-critical)

From `ImsConfigImpl`:

```java
public static boolean isImsEnabledBySystemProperties(Context context) {
    boolean deviceSupportIms =
        context.getResources().getBoolean(android.R.bool.config_defaultWindowFeatureOptionsPanel);
    return SystemProperties.getBoolean("persist.vendor.sys.volte.enable", false)
        || SystemProperties.getInt("persist.dbg.wfc_avail_ovr", 0) == 1
        || deviceSupportIms;
}

public static boolean isVoWiFiEnabledByBoard(Context context) {
    return context.getResources().getBoolean(
        android.R.bool.config_deviceSupportsHighPerfTransitions);
}
```

Two things to understand:

1. The **property** path is portable: set `persist.vendor.sys.volte.enable=true`
   (and/or `persist.dbg.wfc_avail_ovr=1`) and the gate passes on any build.
2. The **resource** path reads framework `android.R.bool` values that have nothing
   to do with IMS — `config_defaultWindowFeatureOptionsPanel` and
   `config_deviceSupportsHighPerfTransitions`. These are **resource IDs baked into
   the APK at compile time**. Because `resources.arsc` is empty, the app resolves
   them against the *currently installed* `framework-res.apk`. On a GSI whose
   framework has a different resource table (or those bools set to `false`), the
   gate silently fails and `ImsApp` returns before starting anything.

   Practical consequence: **always set the system properties**; never rely on the
   resource fallback when moving this APK to a GSI.

### 6.4 Startup chain summary

```
init (zygote/system_server)
  └─ Application: com.spreadtrum.ims.ImsApp
       ├─ IMSLogController
       ├─ gate: hasSystemFeature(ims) ∧ (volte prop ∨ wfc override ∨ fw bool ∨ board bool)
       └─ startService(ImsAdapterService)
            ├─ ImsService  (implements ImsAdapter: IImsServiceController)
            ├─ ServiceManager.addService("ims_ex",  …)   ← may fail silently
            └─ ServiceManager.addService("ims_ut_ex", …) ← may fail silently
                 ↓ bound by telephony
            telephony → IImsServiceController → createMmTelFeature() / createRcsFeature()
                 ↓
            ImsRadioInterface → ImsRadioServiceProxy → HAL (slot1/slot2)
```

## 7. Notes for GSI use

* Because only v2/v3 signatures are present, `apksigner verify` needs the original
  signer; a re-signed copy will **not** keep `system|signature` permissions unless
  it is signed with the platform key of the ROM in use.
* `README`-level prerequisite on a GSI: the package must live in
  `/system/priv-app/` (or `/system_ext`) *and* be allowlisted for privileged
  permissions, otherwise `MODIFY_PHONE_STATE`, `READ_PRIVILEGED_PHONE_STATE`,
  `WRITE_SECURE_SETTINGS` and `NETWORK_SETTINGS` are denied and the IMS stack
  fails at registration time.
* `coreApp="true"` + `directBootAware` + `defaultToDeviceProtectedStorage` mean the
  app is expected to start before user unlock; on a GSI missing a matching
  `ImsService` binder hookup in `telephony`, the app will idle forever.
* `ImsAdapterService` needs `BIND_IMS_SERVICE` from the caller (telephony) and the
  caller needs the `ImsService` intent filter — both present, so binding works on
  a clean GSI as soon as the package is installed and the gate passes.
* Android 16 dropped `com.android.internal.telephony.metrics.TelephonyMetrics` from
  the boot classpath (it is in neither `telephony-common.jar` nor `framework.jar`), and
  this APK resolves it in `ImsRadioInterface.<init>`, so it dies with
  `NoClassDefFoundError` before `onCreate` and is then deferred for 30 minutes.
  `modules/add-ims-metrics-stub.sh` appends a no-op copy as the next free `classesN.dex`;
  where the platform still ships the real class, the boot classpath wins, so the stub is
  safe on every release.
* The `RILRequest.uau` file is harmless at runtime; it is just a leaked build
  artifact.
