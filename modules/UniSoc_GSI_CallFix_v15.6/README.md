# UniSoc GSI Call Fix — Android 15+ IMS port

Magisk/KernelSU module that makes the **stock Android 15 Unisoc IMS app**
(`com.spreadtrum.ims`, versionCode 35) usable on Android 15, 16, and 17
GSI/PHH-style ROMs.

This is a port of [1ndevelopment/UniSoc_GSI_CallFix](https://github.com/1ndevelopment/UniSoc_GSI_CallFix)
from the Android 14 IMS APK to the Android 15 APK supplied with this project,
with additional Android 17 handling and dual-SIM support.

The goal is VoLTE: the vendor RIL (`urild`) must be driven through the Unisoc
`IImsRadio` interface so the IMS PDN is established. GSI ROMs ship FLOSS IMS,
which never calls the Unisoc interface.

---

## What was done to the APK

Original file: `com.spreadtrum.ims.ImsApp-15.apk`
(app version 15, versionCode 35, compiled/target SDK 35, Infinix/XOS signature)

| # | Change | Reason |
|---|--------|--------|
| 1 | Removed `android:sharedUserId="android.uid.phone"` | The GSI's TeleService/platform package does not share the OEM's phone UID. Keeping it makes the app fail signature/UID checks. |
| 2 | Added privileged permissions that the OEM obtained through the phone UID: `MODIFY_PHONE_STATE`, `READ_PRECISE_PHONE_STATE`, `WRITE_SECURE_SETTINGS`, `UPDATE_DEVICE_STATS`, `DEVICE_POWER`, `CONTROL_INCALL_EXPERIENCE`, `WAKE_LOCK`, `BROADCAST_PACKAGE_REMOVED`, `READ_CONTACTS`, `SYSTEM_ALERT_WINDOW`, etc. | Without the phone UID these are no longer implicit. |
| 3 | Wrapped `Context.sendBroadcast("com.android.ims.IMS_SERVICE_UP")` in `try/catch (SecurityException)` | GSI does not grant the OEM broadcast permission. |
| 4 | Wrapped `ServiceManager.addService("ims_ex"/"ims_ut_ex")` in `try/catch (SecurityException)` | A normal/priv app UID is not allowed to register these services; failure must not kill `ImsAdapterService`. |
| 5 | Wrapped `SystemProperties.set()` in `ImsService.setTelephonyProperty()` in `try/catch (Throwable)` | Property writes can be blocked by SELinux/`radio_prop`. |
| 6 | Wrapped `sendImsRegistedBroadcast()` in `try/catch (SecurityException)` | The broadcast is sent with `com.spreadtrum.ims.permisson.IMS_COMMON`; the app may not hold it on GSI. |
| 7 | Merged **96 missing Unisoc IMS framework classes** from the working Android 14 module into `classes2.dex` (`com.android.ims.internal.*`, `com.android.unisoc.telephony.*`) | These live in Unisoc framework JARs on stock ROMs and do not exist on AOSP/GSI. |
| 8 | Added a small `com.android.ims.internal.ImsSmsResponse` class | Android 15 stock code uses it for IMS SMS results; it is not in the Android 14 framework dump or AOSP. |
| 9 | Added a `NoSuchMethodError` fallback around `IImsUtListenerEx.onImsCallBarringRequiredChange()` | The Android 14 framework interface does not contain this Android 15 method. |
| 10 | Re-signed the APK with the **AOSP platform test key** | The original APK is OEM-signed and will not receive platform/privileged treatment on a GSI. |
| 11 | Split the boot logic into `post-fs-data.sh` (early, non-blocking) and `service.sh` (late, waits for boot) | Upstream waited for `sys.boot_completed` and used `setprop` inside Magisk's blocking `post-fs-data` stage. |
| 12 | Android 17: wrapped the `startService(ImsAdapterService)` call in `ImsApp.onCreate()` with a `BackgroundServiceStartNotAllowedException` catch | Android 17 blocks background service starts from a non-phone UID; without this the app process died before telephony could bind it. |

The `ims_bridged` binary, `libimsbrd.so` (arm/arm64), init `.rc`, properties,
and SELinux rules are reused unchanged from the upstream module.

### Boot scripts

The upstream module did all of this from `post-fs-data.sh`, including waiting
for `sys.boot_completed` and calling `setprop`. Magisk's `post-fs-data` stage is
**blocking**, so that layout can time out before it does anything. This port
splits it:

* `post-fs-data.sh` — only early SELinux policy setup (Magisk `magiskpolicy`
  or KernelSU `ksud sepolicy apply`) plus a permissive fallback. No waiting, no
  `setprop`.
* `service.sh` — non-blocking late-start stage; waits (with a timeout) for boot
  completion, applies network/VoLTE settings for **both SIM slots**, enables the
  SPRD overlay (and disables other IMS overlays only if they exist), applies
  SELinux rules, starts `ims_bridged`, and shortens the Android 17 data
  deactivation timeout (see below).
* `customize.sh` — checks the Android version and Unisoc IMS HAL, fixes file
  modes, clears stale `ims-*` entries from `/data/system/package_cache`, and
  disables conflicting IMS overlays **before the next boot**.

### Android 17 GSI with `com.android.imsstack`

Recent AOSP/Langsdorff Android 17 GSIs ship a reference IMS stack
(`com.android.imsstack`) plus `com.android.overlay.imsstack_telephony`, which
forces `config_ims_mmtel_package` to that package. While it is enabled,
`ImsResolver` ignores `com.spreadtrum.ims` and VoLTE never registers. The module
disables that overlay (and `com.langsdorff.overlay.ims_telephony`) at install
time and at every boot. If you apply the change manually, reboot once so
`ImsResolver` re-reads the configuration:

```sh
cmd overlay disable com.android.overlay.imsstack_telephony
cmd overlay disable com.langsdorff.overlay.ims_telephony
```

### Mobile data stuck after an off/on toggle (Android 17 / RLOS)

On Android 17 GSIs the Unisoc RIL occasionally does not deliver the
`UNSOL_DATA_CALL_LIST_CHANGED` event after `deactivateDataCall()`. AOSP's
`DataNetwork` state machine then stays in `DISCONNECTING` until the
`anomaly_network_disconnecting_timeout` expires (300 seconds by default).
During that time mobile data looks broken: the data interface is gone, no new
call is set up, and even re-enabling data is ignored because the network is
still disconnecting. Restarting `com.android.phone` used to be the only
recovery.

The module lowers that fallback timeout to 5 seconds at every boot:

```sh
device_config put telephony anomaly_network_disconnecting_timeout 5000
```

When the RIL event does arrive it is still handled immediately, so normal data
teardown is unchanged. If the event is lost, the framework now reaches
`DISCONNECTED` after ~5 s and `DataNetworkController` reconnects as soon as
mobile data is enabled. This was reproduced and verified on RestlessOS
(Android 17, SDK 37) with the same phone: before the change a data toggle left
`mDataConnectionState=4` for 300 s with no `seth_lte*` interface; after the
change the state returned to `0` and data reconnected (global IPv6 + 464xlat
`v4-seth_lte*`, ICMP to 8.8.8.8 working) within ~6 s.

---

### Dual SIM

The Unisoc app already exposes one IMS feature per phone/slot. The module
configures both:

```sh
settings put global preferred_network_mode0 9
settings put global preferred_network_mode1 9
```

`gsm.sys.volte.state` is reported per slot (`slot0,slot1`). An empty slot simply
shows `0` and is ignored; it does not prevent the populated slot from
registering.

---

## Install

1. Copy `UniSoc_GSI_CallFix_v15.6.zip` to the device.
2. Install with Magisk/KernelSU (Modules → Install from storage) or:
   ```
   adb push UniSoc_GSI_CallFix_v15.6.zip /data/local/tmp/
   adb shell su -c "magisk --install-module /data/local/tmp/UniSoc_GSI_CallFix_v15.6.zip"
   # KernelSU:
   adb shell su -c "/data/adb/ksud module install /data/local/tmp/UniSoc_GSI_CallFix_v15.6.zip"
   ```
3. Reboot.

The module overlays:

```
/system/system_ext/priv-app/ims/ims.apk
/system/system_ext/bin/ims_bridged
/system/system_ext/lib{,64}/libimsbrd.so
/system/system_ext/etc/init/ims_bridged.rc
/system/system_ext/etc/permissions/com.spreadtrum.ims.xml
```

---

## Verify

After boot:

```sh
getprop gsm.sys.volte.state        # expected: 0,1 (slot 1 registered)
getprop persist.vendor.sys.volte.enable
ps -A | grep ims_bridge            # daemon should be running
dumpsys phone | grep -A5 'Active controllers:'   # isBound=true
dumpsys phone | grep 'state=READY'
logcat -d | grep -E 'EVENT_IMS_BEARER|notifyImsRegister|volteEnable'
```

If `gsm.sys.volte.state` is empty and `ims_bridge` is not running:

```sh
adb shell su -c 'nohup /system/system_ext/bin/ims_bridged >/dev/null 2>&1 &'
adb shell su -c 'kill $(pidof com.spreadtrum.ims)'
```

Then check logcat for the app:

```sh
adb logcat -d | grep -E 'ImsAdapterService|ImsServiceImpl|ImsRegister|AndroidRuntime'
```

Useful patched log lines:

```
ImsAdapterService: addService ims_ex failed (app uid)
ImsServiceImpl: broadcast IMS_SERVICE_UP failed
ImsService: setTelephonyProperty: SystemProperties.set failed
sendImsRegistedBroadcast failed
```

Those are expected on some GSIs and are now non-fatal.

---

## Important caveats

* **Tested on Android 17** (GSI SDK 37, Unisoc T616 / `ums9230`, KernelSU):
  IMS registers, `*#*#4636#*#*` shows Registered / VoLTE Available, and a real
  outgoing call ran over LTE (`okCALL_VOLTE`) with no CS fallback. Runtime
  behaviour still depends on the device's `urild`, the GSI's SELinux policy,
  and the carrier. Verified on two different Android 17 GSIs, including
  RestlessOS (RLOS) and one that ships `com.android.imsstack` (see below).
* **Mobile data recovery:** the module sets
  `anomaly_network_disconnecting_timeout=5000` in the `telephony` DeviceConfig
  namespace. This does not force mobile data on; it only shortens the framework
  fallback when the RIL drops the deactivate event. Without it, a data off/on
  toggle can leave the phone without data for 5 minutes on Android 17 GSIs.
* **Conflicting AOSP IMS stack:** some Android 17 GSIs ship
  `com.android.imsstack` plus `com.android.overlay.imsstack_telephony`, which
  forces `config_ims_mmtel_package` away from `com.spreadtrum.ims`. The module
  disables that overlay (and `com.langsdorff.overlay.ims_telephony`) at install
  time and at every boot, and enables `me.phh.treble.overlay.sprdims_telephony`.
  A reboot is required before `ImsResolver` re-reads the configuration.
* On Android 17, if a newly mounted APK is ignored, clear
  `/data/system/package_cache/` and reboot. Android 17 caches the parsed
  `system_ext` package and can keep reporting the old version.
* The APK is signed with the **AOSP platform test key** (`build/target/product/security/platform`).
  Most PHH/AOSP-based GSIs use the same test keys. If your GSI was signed with
  different keys, signature-level permissions will not match. You can re-sign
  the APK (and reinstall the module) with your ROM's `platform.pk8` /
  `platform.x509.pem`.
* The upstream `sepolicy.rule` and `post-fs-data.sh` set SELinux permissive as a
  fallback. That is broad and reduces device security; remove that block once
  the device works if you prefer enforcing SELinux.
* The `ims_bridged` binary and libraries are device/vendor specific (Unisoc
  SC9863A-era). They are reused from the upstream project, not rebuilt here.
* If the GSI already ships a `com.spreadtrum.ims` package, make sure the stock
  one is removed/overlaid; otherwise PackageManager may keep using the old one
  until the next clean boot.
* **The old `ki5k_ims_calls` module is not needed and was removed.** It binds
  the HIDL `vendor.sprd.hardware.radio.ims@1.0::IImsRadio`, but this device
  only exposes the AIDL `vendor.unisoc.hardware.radio.ims.IImsRadio`. Its
  daemon logged `register failed: java.util.NoSuchElementException` forever,
  and its only overlay (`me.ki5k.sprdimslabel`) just relabels a settings
  string. Do not install both modules together.

---

## Rebuilding from source

The patched APK was produced with:

```sh
apktool d -f -o build com.spreadtrum.ims.ImsApp-15.apk
# apply the smali/manifest changes described above
apktool b -f build -o patched-unsigned.apk
zipalign -f -p 4 patched-unsigned.apk patched-aligned.apk
apksigner sign --key platform.pk8 --cert platform.x509.pem \
    --v1-signing-enabled false --v2-signing-enabled true \
    --v3-signing-enabled true --out ims.apk patched-aligned.apk
```

Tool versions used:

* apktool 3.0.3 (smali 3.0.9)
* Android build-tools 35 (`zipalign`, `apksigner`, `dexdump`, `aapt2`)
* OpenJDK 27
* AOSP `platform.pk8` / `platform.x509.pem` (main branch)

`dexdump` is a useful sanity check: both `classes.dex` and `classes2.dex` must
report `DEX version '039'`. An apktool 2.11.x build with `minSdkVersion: 35`
can emit `dex 041` with a 112-byte header, which Android 15's `dexdump`/ART
rejects (“Header size is 112 but 120 was expected”). Apktool 3.0.3 correctly
emits dex 039 for this app.
