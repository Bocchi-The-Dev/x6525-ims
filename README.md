# Unisoc/Spreadtrum IMS bundle for the Infinix Smart 8 (GSI VoLTE/VoWiFi)

This folder contains the two pieces of Unisoc's IMS stack that are needed to get
**VoLTE and VoWiFi working on a generic system image (GSI)** on the Infinix Smart 8
(Unisoc T606-class platform, `ums9230` family):

| File | Type | Size | Role |
|------|------|------|------|
| `ims.apk` | Android package, `com.spreadtrum.ims` | 1,565,013 B | The IMS application: implements the Android `ImsService` framework API and talks to the Unisoc CP through the vendor IMS radio HAL. |
| `ims_bridged` | ELF 64-bit AArch64 PIE, stripped | 20,440 B | A root daemon that programs the `ims_bridge` kernel module plus netfilter/policy-routing so VoWiFi (IPSec-over-Wi-Fi) packets take the right path. |

Both are decompiled and documented here. Nothing in this folder is a build tree or
source release: these are shipped vendor/system artifacts recovered from the device.

## TL;DR — what each piece is

**`ims.apk` (`com.spreadtrum.ims`, versionName `15`, versionCode `35`, SDK 35)**

This is the vendor's implementation of Android's IMS service contract. It is a
"core app" (`coreApp="true"`), `directBootAware`, and it registers the following
framework-facing services:

* `ImsAdapterService` — bound by telephony as `android.telephony.ims.ImsService`
  (`IImsServiceController`), i.e. the entry point Android uses for MMTEL/VoLTE.
* `IwlanDataService`, `IwlanNetworkService`, `IwlanQualifiedNetworksService` —
  the IWLAN (VoWiFi) data path services that Android's telephony data stack binds.
* `UnisocGbaService` — GBA/ISIM bootstrapping for RCS/UT.
* `ImsDataChannelService`, `ImsCallParameterService` — the vendor "data channel"
  (WebRTC-style call data channel) and call-parameter extensions.
* `WFCStateMonitorService`, `PhoneStateMonitor`, `RequestResolver`,
  `VideoStateNotifyService` — the `n3am` VoWiFi control-plane monitors.

Over the binder it exposes Unisoc extensions (`IImsServiceEx`, `IImsUtEx`,
`ImsManagerEx.IMS_SERVICE_EX` / `IMS_UT_EX`) on top of the AOSP interfaces, and it
speaks to the modem through `vendor.sprd.hardware.radio.ims@1.0` / `@1.1` (HIDL)
or `vendor.unisoc.hardware.radio.ims` (AIDL), service names `slot1`/`slot2`/`slot3`.

**`ims_bridged` (the `imsbr` daemon)**

A ~7 KB code daemon that:

1. Disables GSO/GRO on `dummy0` via `SIOCETHTOOL`.
2. Writes the VoWiFi mark (`1073741824` = `0x40000000`) into
   `/sys/module/ims_bridge/parameters/vowifi_in_mark`.
3. Installs four `LOG` rules (v4/v6 × `INPUT`/`PREROUTING`) keyed on that mark.
4. Creates an abstract/`/dev/socket` UNIX server named **`imsbr`** and serves an
   11-command RPC interface that programs the `ims_bridge` kernel module over
   generic netlink (family `imsbr`): call state, IPSec tuples, IPSec SPIs,
   source/destination MAC, low-power state, and socket marking (`SO_MARK`).

The kernel module `ims_bridge` (loaded from the vendor boot image, e.g.
`ims_bridge.ko`) is the third piece and is **not** in this folder — only its
userspace controller (`ims_bridged`) is.

## How the two artifacts relate

They do not call each other. The APK never references `ims_bridged` (verified: no
matches for `ims_bridged`, `imsbr`, `vowifi_in_mark` or `ims_bridge` anywhere in
the 272 decompiled classes). The coupling is entirely through the kernel and the
CP:

```
 Dialer / Telephony framework
            │  IImsServiceController (AIDL)
            ▼
   com.spreadtrum.ims  (apk)  ──HIDL/AIDL──►  vendor IMS RIL  ──►  modem / CP
            │                                                     (SIP, IPSec)
            │ IWLAN data call (cid 100/101)
            ▼
   kernel: rmnet / dummy0 / ims_bridge.ko  ◄── generic netlink ("imsbr")
            ▲                                        │
            │ iptables marks, policy routes          │
            └────────────── ims_bridged ◄────────────┘
                        (root daemon, UNIX socket "imsbr")
```

`ims_bridged` gives the VoWiFi data path its identity: the CP/SIP stack requests a
mark, the daemon applies it to the passed file descriptor (`SO_MARK`, plus
`IP_TRANSPARENT` for the virtual-routing variant), and the kernel module uses that
mark to steer IKE/ESP/SIP/RTP between Wi-Fi and the modem's internal network.

## Documentation index

| Document | Contents |
|----------|----------|
| [`docs/ims-bridged.md`](docs/ims-bridged.md) | Full reverse engineering of the daemon: ELF layout, recovered symbols, imports, startup sequence, UNIX-socket wire protocol, command table, generic-netlink attributes, sysfs/iptables/policy-routing side effects. |
| [`docs/apk.md`](docs/apk.md) | APK container analysis: build identity, empty resource table, manifest walkthrough (permissions/services/broadcasts), the stray `.uau` debug-info file, package map, startup path, GSI-relevant gating logic. |
| [`docs/architecture.md`](docs/architecture.md) | End-to-end architecture: framework ⇄ vendor boundaries, VoLTE registration/call flow, the VoWiFi (`n3am`/SRMI) control plane, IWLAN PDN handling, data channels, VT, GBA/UT/RCS, system-property reference, deployment checklist for a GSI. |
| [`docs/class-index.md`](docs/class-index.md) | Every one of the 272 decompiled classes, grouped by package, with line counts and method counts. |
| [`docs/interfaces.md`](docs/interfaces.md) | The AIDL/HIDL surfaces the APK implements or consumes (descriptors, hashes, version, method counts). |
| [`docs/vendor-hals.md`](docs/vendor-hals.md) | **Pulled from the device.** Vendor HAL layer: `IImsRadio` (AIDL v2, `70beebfb…`), its `librilcore.so` implementation (98 methods, RIL request 8000+), `urild`, `libimsbrd`, `libimsstack`, `ims_bridge.ko`. |
| [`docs/device-stack.md`](docs/device-stack.md) | **Pulled from the device.** Inventory of the six IMS APKs, decompiled class counts, service/owner map, IMS property snapshot, and evidence of which files were pushed. |
| [docs/vowifi.md](docs/vowifi.md) | Why Wi-Fi calling cannot register on this build: the missing SRMI HAL. |
| [docs/overlay.md](docs/overlay.md) | The RRO overlays that bind the Unisoc stack and enable the VoLTE gates, and their on-device verification. |
| [docs/modules.md](docs/modules.md) | The merged KernelSU/Magisk module `sprdims_unified`: CallFix payload + bundled overlays, the enforcing-SELinux rule set, the patched IMS APK, build, install, verify, rollback. |

## Recovered artifacts

| Path | What it is |
|------|------------|
| `decompiled/sources/` | jadx output — 272 `.java` files (readable Java, not bytecode). |
| `decompiled/AndroidManifest.xml` | Decoded (plain-text) manifest. |
| `decompiled/RILRequest.uau` | Byte-for-byte copy of the stray debug-info file from the APK. |
| `decompiled/ims_bridged.disasm.txt` | Annotated AArch64 disassembly, grouped per recovered function. |
| `decompiled/ims_bridged.symbols.txt` | The 25 symbols recovered from `.gnu_debugdata`. |

## Device pull (Infinix X6525, Android 13)

A second pass pulled the live stack off the handset (`device-pull/`, ~19 MB of
APKs plus native artifacts):

| Component | Where | Why it matters |
|-----------|-------|----------------|
| `com.spreadtrum.ims` | `/system_ext/priv-app/ims/ims.apk` | byte-identical to this repo's `ims.apk` (`0bef8baa…`) — the copy here is the device's |
| `com.android.imsstack` | `/system_ext/priv-app/ImsStack` | the *new* native IMS core (911 decompiled classes + 12.8 MB `libimsstack.so`) |
| AIDL radio HAL | `/vendor/lib64/librilcore.so` + `/vendor/bin/hw/urild` | implements `vendor.unisoc.hardware.radio.ims.IImsRadio` (98 methods) |
| VoWiFi bridge | `/system_ext/bin/ims_bridged`, `libimsbrd.so`, `ims_bridge.ko` | identical daemon to this folder's, plus the kernel module it drives |

There is **no HIDL IMS HAL** on this device — only AIDL — so the HIDL path in
`ims.apk` (`vendor.sprd.hardware.radio.ims@1.0/1.1`) is dead code there. Details:
[`docs/vendor-hals.md`](docs/vendor-hals.md).

Large binaries (APKs, OAT, `libimsstack.so`) are kept on disk but not committed;
`device-pull/MANIFEST.txt` records size and SHA-256 for every pulled file.

## How this was produced (reproducible)

```bash
# APK: container + manifest + Java
unzip -o ims.apk -d apk/
jadx -d apk/src --no-res apk/classes.dex apk/classes2.dex
jadx -d apk/full ims.apk                     # decodes AndroidManifest.xml

# ELF: symbols (the file is stripped, but .gnu_debugdata is an XZ mini-symbol table)
objcopy --dump-section .gnu_debugdata=dd.xz ims_bridged
xz -dc dd.xz > dd.elf && readelf --syms -W dd.elf

# ELF: code (GNU binutils needs binutils-aarch64-linux-gnu; llvm-objdump works as-is)
llvm-objdump -d --no-show-raw-insn ims_bridged
```

## SHA-256

```
0bef8baa04e555e149e127c369bdd55862125025b44ccc0ea9aa6ecd331eb857  ims.apk
5ce5cdce10d36e73e764be65025e8d931bcce4f97a462a296a3627cb68db381c  ims_bridged
```

## Portability across GSIs

The module's scripts do not assume this GSI. Everything vendor-specific is gated
on a probe, and a failed probe is a log line rather than a broken boot. Shared
detection lives in `modules/sprdims_unified/common.sh`, sourced by both boot
stages and by the installer.

| Decision | Gate | Behaviour when it does not match |
|----------|------|----------------------------------|
| Unisoc-only work (IMS props, `gsm.radio.networkmode`, `ims_bridged`, QNS override, overlay binding) | `is_unisoc()` — matches `ums*`, `sprd*`, `unisoc*`, `sharkl*`, `qogirn*`, `T6xx`/`T72xx`–`T76xx` in `ro.board.platform`/`ro.hardware`/`ro.soc.model` | module installs, all Unisoc steps skipped, nothing else on the device is changed |
| Preferred network mode | `ensure_lte_mode()` only writes mode 9 when the current value has **no** LTE in it (unset/`null`/0–7) | an existing LTE or 5G mode (8, 9, 11, 22, …) is preserved verbatim |
| Competing IMS overlays | explicit conflict list, matched against installed packages only | unknown overlays are logged as `overlay noticed (not touched)` instead of being disabled blind |
| Privileged app permissions | `ensure_privapp_logging()` sets `ro.control_privapp_permissions=log` when the GSI enforces and the testkey-signed APK would be refused | GSI with a matching key is unaffected; the resulting value is logged |
| SELinux | `apply_sepolicy()` tries `magiskpolicy`, then `ksud sepolicy apply`, then `apd sepolicy apply` | the persistent `sepolicy.rule` is left for whichever manager is installed |
| IWLAN qualified-networks stub | `qns_stub_needed()` — only when it can change the outcome: Unisoc, **no** SRMI, **and** a WLAN IMS data service that can tunnel without SRMI | dropped from the payload at install, and any override this module set earlier is cleared again |

The IWLAN stub deserves its own note, because it is the only part of the module
that changes framework behaviour. It is carried only when it can actually change
the outcome, which needs both of these to be true:

1. the vendor `IwlanQualifiedNetworksService` cannot report, because it asks
   SRMI for usable transports and no SRMI manager service exists; and
2. something on the device can answer with a tunnel anyway — a WLAN IMS data
   service that does not need SRMI, i.e. `carrier_data_service_wlan_package_override_string`
   set to an installed package.

| Situation | Stub | Why |
|-----------|------|-----|
| SRMI present | dropped, stale override cleared | the vendor QNS and data service work; replacing them would break real Wi-Fi calling |
| No SRMI, alternate data service selected | kept, override installed | the framework is the only thing missing; a tunnel can actually be built |
| No SRMI, no alternate data service (this Infinix build) | dropped | the stub would only push IMS onto a WLAN path nothing can bring up |

Escape hatches, both take effect on the next boot:

```
touch /data/adb/sprdims_unified/force_iwlan_stub    # carry it regardless (e.g. while testing a patched Iwlan APK)
touch /data/adb/sprdims_unified/disable_iwlan_stub  # never carry it
```

Both stages log to tag `SprdImsUnified`, ending with a one-line summary of what
the GSI actually provided:

```
service: ims.apk=present hal=present privapp=log enforcing=Enforcing
service: votle=0,1 vowifi=0,0
```

That summary is the first thing to read when the module is tried on a new GSI:
`hal=missing` means the vendor IMS radio is absent and no amount of module
configuration will register IMS.

## Caveats

* Every Java file is jadx output. Control flow is faithful, but local variable
  names, `switch` ordering and synthetic lambdas may be rewritten; comments in the
  decompiled tree such as `JADX WARN` mark known simplifications.
* `ims_bridged` is stripped and only a symbol table (no types, no debug info)
  survives. Function names below are therefore the vendor's own, but argument
  types are inferred from the code and are marked as inferred where relevant.
* No kernel module, no `libimsbrd.so`, no `.rc` init script and no signing keys
  are present in this folder; statements about them are explicitly flagged as
  inference.
* Both artifacts target Android 15 (`compileSdkVersion=35`, `minSdkVersion=35`,
  ELF note "for Android 33"). They are not expected to work on older GSIs.
