# `ims_bridged` — reverse-engineering report

The VoWiFi packet-bridging daemon from the Unisoc/Spreadtrum IMS stack
(socket name and generic-netlink family: **`imsbr`**).

Everything below was derived from the shipped binary in this folder. No source,
no debug info with types, and no kernel module are available — where a conclusion
is inference rather than an observation it is labelled **(inferred)**.

---

## 1. File facts

| Property | Value |
|----------|-------|
| Size | 20,440 bytes |
| SHA-256 | `5ce5cdce10d36e73e764be65025e8d931bcce4f97a462a296a3627cb68db381c` |
| Format | ELF64, little-endian, `ET_DYN` (PIE), `EM_AARCH64` |
| Interpreter | `/system/bin/linker64` |
| Build ID | `71c129ba56f06730db0a949da3e11749` |
| ABI note | `.note.android.ident` → `Android`, API 33 |
| Stripped? | Yes — `.symtab` removed, **but `.gnu_debugdata` retained** |
| Hardening | `BIND_NOW` + `DF_1_NOW`, stack canary, `__write_chk`/`__open_2` fortify, RELR relocations |
| Entry point | `0x2000` (`_start` → `_start_main` → `main`) |
| `.text` | `0x1b48` bytes (6,984 B), 23 real functions |

### Section map (selected)

| Section | Address | Size | Notes |
|---------|---------|------|-------|
| `.interp` | `0x2e0` | 0x15 | `/system/bin/linker64` |
| `.note.android.ident` | `0x2f8` | 0x18 | Android API 33 |
| `.dynsym` / `.dynstr` | `0x330` / `0x77c` | 0x390 / 0x210 | 38 dynamic symbols |
| `.relr.dyn` | `0x990` | 0x18 | packed relocations (31 slots) |
| `.rela.plt` | `0x9a8` | 0x378 | 37 PLT entries |
| `.rodata` | `0xd20` | 0x678 | all strings + the 12-entry command table targets |
| `.text` | `0x2000` | 0x1b48 | code |
| `.plt` | `0x3b50` | 0x270 | 37 stubs |
| `.data.rel.ro` | `0x4030` | ~0x1c0 | command table (relocated) |
| `.bss` | `0x5000` | — | daemon globals |
| `.gnu_debugdata` | `0x4676` | 0x962 | **XZ stream → mini ELF with symbol names** |

### Symbol recovery

`.gnu_debugdata` is a common Android trick: a small XZ-compressed ELF that carries
only a symbol table (`.text` is `NOBITS`). Decompressing it restores all 25
symbols, which is why every function in this report has the vendor's own name:

```
0x2000    20  _start              0x2af0   452  send_mac
0x2020    64  _start_main         0x2cc0   288  set_lowpower_st
0x2060   392  main                0x2de0   244  modify_spi
0x21f0   196  write_val2file      0x2ee0   392  enable_mark
0x22c0   184  nlsock_init          0x3070   512  rtnetlink_down
0x2380   608  process_request     0x3270   300  disable_dev_feature
0x25e0   424  set_call_state      0x33a0    96  set_vowifi_in_mark
0x2790   252  modify_tuple        0x3400   164  snprintf (C++, inlined)
0x2890   212  reset_tuple         0x34b0   104  logging_in_pkts
0x2970   380  enable_vrt          0x3520   228  exec_cmd
                                  0x3610   464  ip_route_modify
                                  0x37e0   444  attach_virtual_rt
                                  0x39a0   424  ip_rule_modify
```

(Full listing: `decompiled/ims_bridged.symbols.txt`; annotated disassembly:
`decompiled/ims_bridged.disasm.txt`.)

Note the C++ mangled helper
`_ZL8snprintfPcU17pass_object_size1mPKcz` = `snprintf(char*, size_t _FORTIFY,
const char*, ...)`, i.e. this was compiled as C++ with fortify headers.

---

## 2. Dependencies

`DT_NEEDED`, in order:

| Library | Used for |
|---------|----------|
| `libnetutils.so` | `socket_local_server()` (Android reserved-namespace sockets) |
| `liblog.so` | `__android_log_print` (log tag `imsbr`, level 6 = `ANDROID_LOG_ERROR` for failures, 3 = `INFO` for events) |
| `libcutils.so` | pulled in transitively; no direct imports |
| `libnl.so` | `nl_socket_alloc`, `genl_connect`, `genl_ctrl_resolve`, `genlmsg_put`, `nla_put*`, `nl_send_auto_complete`, `nlmsg_*` |
| `libimsbrd.so` | **linked but no symbols imported** — the daemon's own code is fully static in the executable; this NEEDED entry is either a stale link or used only for its constructors **(inferred)** |
| `libc++`, `libc`, `libm`, `libdl` | runtime |

Direct libc usage: `socket`, `accept`, `recvmsg`, `write`, `writev`, `recvfrom`,
`setsockopt`, `getsockopt`, `ioctl`, `close`, `signal`, `sleep`, `strlen`,
`strerror`, `vsnprintf`, `system`, `if_nametoindex`, `inet_ntop`.

The presence of `system()` + `iptables` format strings is the single most
important implementation detail: **the daemon shells out to `iptables`/`ip6tables`
with `system(3)`**.

---

## 3. Global state (`.bss` at `0x5000`)

| Offset | Type | Meaning |
|--------|------|---------|
| `+0x558` | `int` | last call state seen by `set_call_state` (0 initially) |
| `+0x55c` | `int` | rtnetlink socket fd (`-1` = not yet created) |
| `+0x560` | `struct nl_sock *` | generic-netlink handle |
| `+0x568` | `int` | resolved generic-netlink family id for `imsbr` |
| `+0x56c` | `bool` | generic-netlink initialised |
| `+0x570` | `bool` | virtual-routing (policy route/rule) setup already done |

Plus a static `.rodata` timeval at `0xd20`: `{tv_sec = 5, tv_usec = 0}`.

---

## 4. `main()` — startup and accept loop

Reconstructed:

```c
int main(int argc, char **argv) {
    signal(SIGPIPE, SIG_IGN);

    set_vowifi_in_mark();                          // sysfs module parameter
    logging_in_pkts();                             // 4 iptables LOG rules
    write_val2file("/sys/module/ims_bridge/parameters/tcpdump_enable", "0");
    disable_dev_feature(34);                       // GRO off on dummy0
    disable_dev_feature(31);                       // GSO off on dummy0

    int srv = socket_local_server("imsbr", ANDROID_SOCKET_NAMESPACE_RESERVED,
                                  SOCK_STREAM);
    if (srv < 0) {
        ALOGE("imsbr", "fail to create unix socket server: %s", strerror(errno));
        return -1;
    }

    for (;;) {
        int c = accept(srv, NULL, NULL);
        if (c < 0) {
            ALOGE("imsbr", "accept error: %s", strerror(errno));
            sleep(1);
            continue;
        }
        struct timeval tv = { 5, 0 };
        if (setsockopt(c, SOL_SOCKET, SO_RCVTIMEO, &tv, sizeof tv) != 0)
            ALOGE("imsbr", "set %d rcvtimeo fail: %s", c, strerror(errno));

        process_request(c);
        close(c);
    }
}
```

Observations:

* The socket is created in the **reserved** namespace, so it appears at
  `/dev/socket/imsbr` and the server must run as root (or hold
  `android.permission.INTERNET` in the reserved namespace, which only
  system/root get).
* `socket_local_server("imsbr", 1, SOCK_STREAM)` — one connection at a time,
  synchronous, no fork/thread. A stuck client blocks all other clients until the
  5 s receive timeout fires.
* Startup order matters: the sysfs parameters (`vowifi_in_mark`,
  `tcpdump_enable`) must exist before `main` runs, i.e. `ims_bridge.ko` has to be
  loaded first. If it is not, `write_val2file` merely logs `open ... fail`.
* `disable_dev_feature()` runs on `dummy0`, so **the dummy interface must already
  exist** (created by the vendor `init` scripts / `netd`), otherwise the ioctl
  fails and VoWiFi throughput collapses due to segmentation offload.
* There is no `daemon()`, no pid file, no signal handling beyond `SIGPIPE`
  ignore, and no privilege drop: it is meant to be run by `init` as a `service`.

---

## 5. UNIX-socket wire protocol

Transport: `AF_UNIX` / `SOCK_STREAM`, path `/dev/socket/imsbr`.

Framing is **fixed-size messages**, one request per message:

* Request: exactly **60 bytes** (`recvmsg` result must equal `0x3c`, else the
  daemon logs `message is too short %d, error=%s` and answers with `-errno`).
* Response: exactly **4 bytes**, a little-endian `int32_t` status
  (`0` = success, negative errno otherwise).

### Request layout

```c
struct imsbr_req {              /* 60 bytes, little-endian */
    int32_t cmd;                /* 0x00  command index (see table) */
    int32_t pid;                /* 0x04  informational: logged as "from pid-%d" */
    int32_t fd;                 /* 0x08  FILLED BY DAEMON from SCM_RIGHTS */
    union {                     /* 0x0c .. 0x3b  (48 bytes of payload) */
        struct { int32_t state;  /* 0x0c */
                 int32_t arg;    /* 0x10 */ } callstate;
        uint8_t tuple[48];      /* 0x0c  IPSec tuple blob */
        struct { uint8_t addr[16];   /* 0x0c  IPv4 in first 4 bytes, or IPv6 */
                 int32_t is_v6;      /* 0x1c */ } dstmac;
        char    srcmac[48];     /* 0x0c  NUL-terminated MAC string */
        int32_t lowpower;       /* 0x0c  valid 3..6 */
        int32_t spi;            /* 0x0c */
        int32_t table;          /* 0x10  (resettuple) */
        struct { uint8_t pad[0x27];
                 uint8_t media_type;  /* 0x33 1..6 (domark) */ } mark;
    } u;
};
```

The `fd` field is not sent by the client: the daemon overwrites offset `0x08`
with the descriptor obtained from the message's `SCM_RIGHTS` control message.

### File-descriptor passing

`process_request()` allocates a 24-byte control buffer and accepts the fd only if:

```
cmsg_len   >= 16
cmsg_len   == 0x14 (20)
cmsg_level == SOL_SOCKET (1)
cmsg_type  == SCM_RIGHTS (1)
```

otherwise `req->fd = -1` (which makes `domark`/`enablevrt` fail cleanly with
`EBADF` from `getsockopt`).

### Dispatch

`process_request()` validates `cmd` against a 12-slot table and a **validity
mask `0x0fdf`** — i.e. all slots except **command 5**, which is rejected:

```
"request cmd %d is not supported"
```

Slot 5's name is absent from the table (it is a hole; the neighbouring strings
suggest a `lowpower` command once occupied it). Dispatch logs
`now process %s from pid-%d`, calls the handler with
`(struct imsbr_req *req, int is_add)`, and writes the returned int back.

### Minimal client

```c
int fd = socket(AF_UNIX, SOCK_STREAM, 0);
connect(fd, &(struct sockaddr_un){ .sun_family = AF_UNIX,
                                   .sun_path = "/dev/socket/imsbr" }, sizeof ...);

struct imsbr_req r = {0};
r.cmd = 0;            /* callstate */
r.pid = getpid();
r.u.callstate.state = 2;   /* call active */

struct msghdr m = {0};
struct iovec iov = { &r, sizeof r };
char cbuf[CMSG_SPACE(sizeof(int))] = {0};
m.msg_iov = &iov; m.msg_iovlen = 1;
m.msg_control = cbuf; m.msg_controllen = sizeof cbuf;
struct cmsghdr *c = CMSG_FIRSTHDR(&m);
c->cmsg_level = SOL_SOCKET; c->cmsg_type = SCM_RIGHTS;
c->cmsg_len = CMSG_LEN(sizeof(int));
memcpy(CMSG_DATA(c), &some_fd, sizeof(int));

sendmsg(fd, &m, 0);
int32_t status; read(fd, &status, 4);   /* 0 == OK, else -errno */
```

---

## 6. Command table

The table lives in `.data.rel.ro` at `0x4030`, 12 entries × 32 bytes
(`{ int index; const char *name; int (*fn)(void); int is_add; }`), relocated per
load.

| cmd | name | handler | `is_add` | effect |
|-----|------|---------|----------|--------|
| 0 | `callstate` | `set_call_state` | 0 | netlink cmd 1; toggles `tcp_enable_nuke_addr`, logs start/stop |
| 1 | `addtuple` | `modify_tuple` | 1 | netlink cmd 2, 48-byte tuple |
| 2 | `deltuple` | `modify_tuple` | 0 | netlink cmd 3, 48-byte tuple |
| 3 | `resettuple` | `reset_tuple` | 0 | netlink cmd 4, u32 at `0x10` |
| 4 | `enablevrt` | `enable_vrt` | 0 | `SO_MARK |= 0x80000000`, `IP_TRANSPARENT=1`, closes fd |
| 5 | — | — | — | **unsupported** (masked out) |
| 6 | `sendsrcmac` | `send_mac` | 1 | netlink cmd 5, MAC string |
| 7 | `senddstmac` | `send_mac` | 0 | netlink cmd 6, 16-byte IP + v6 flag |
| 8 | `lowpowerst` | `set_lowpower_st` | 0 | netlink cmd 7, state 3..6 |
| 9 | `addspi` | `modify_spi` | 1 | netlink cmd 8, u32 SPI |
| 10 | `delspi` | `modify_spi` | 0 | netlink cmd 9, u32 SPI |
| 11 | `domark` | `enable_mark` | 0 | `SO_MARK |= media-bit`, closes fd |

`is_add` is the fourth word of the table entry and is passed as the handler's
second argument; `modify_tuple`, `send_mac` and `modify_spi` use it to select
add vs. delete.

---

## 7. Generic netlink protocol (family `imsbr`)

`nlsock_init()` performs the standard handshake:

```c
g_nl = nl_socket_alloc();
if (genl_connect(g_nl) < 0)        -> "genl_connect error: %s"           return -1
g_family = genl_ctrl_resolve(g_nl, "imsbr");
if (g_family < 0)                  -> "genl_ctrl_resolve error: %s"      return -1
```

Every command builds a message with
`genlmsg_put(skb, pid=0, seq=0, family, hdrlen=0, flags=NLM_F_REQUEST, cmd, version=1)`
and `nl_send_auto_complete()`; failures log `nl_send_auto_complete fail: %s`,
allocation failures `nlmsg_alloc failed`, and the return value is
`errno` negated.

| netlink cmd | attrs | source | semantics |
|-------------|-------|--------|-----------|
| 1 | 1 = u32 state, 3 = u32 aux | `callstate` | notify kernel module of VoWiFi call state |
| 2 | 2 = 48-byte blob | `addtuple` | install IPSec SA/NAT-T tuple |
| 3 | 2 = 48-byte blob | `deltuple` | remove tuple |
| 4 | 3 = u32 | `resettuple` | flush tuples for an id/table |
| 5 | 4 = string | `sendsrcmac` | set egress/source MAC override |
| 6 | 6 = u32 is_v6, 5 = 16-byte IP | `senddstmac` | set remote peer address |
| 7 | 7 = u32 state | `lowpowerst` | low-power / power-save state (3..6) |
| 8 | 8 = u32 spi | `addspi` | add inbound IPSec SPI |
| 9 | 8 = u32 spi | `delspi` | delete inbound IPSec SPI |

Attribute numbering is dense and consistent (`1..8`), which strongly suggests a
kernel `nla_policy` array indexed by those constants **(inferred)**.

---

## 8. Side effects outside netlink

### 8.1 sysfs / procfs

| Path | Value | When |
|------|-------|------|
| `/sys/module/ims_bridge/parameters/vowifi_in_mark` | `0x40000000` | once at startup (`set_vowifi_in_mark`) |
| `/sys/module/ims_bridge/parameters/tcpdump_enable` | `0` | once at startup |
| `/proc/sys/net/ipv4/tcp_enable_nuke_addr` | `1` | `callstate` → 1 (call end, only if previous state was 2) |
| `/proc/sys/net/ipv4/tcp_enable_nuke_addr` | `0` | `callstate` → 2 (call start, only if previous state was 1) |

`write_val2file(path, value)` = `open(path, O_WRONLY)` → `write(path, strlen(value))`
→ `close`; errors are logged as `open %s fail: %s` / `write %s to %s fail: %s`
but never propagated (startup must not abort on a missing module).

### 8.2 Interface offloads

`disable_dev_feature(n)` opens `AF_INET`/`SOCK_DGRAM`, builds
`ifreq{ ifr_name = "dummy0", ifr_data = &ethtool_value{ cmd = n, data = 0 } }`
and issues `ioctl(SIOCETHTOOL /* 0x8946 */)`.

Called with `34` and `31` — the legacy per-feature `ETHTOOL_S*` selectors for
**`SGRO`** and **`SGSO`**, i.e. the equivalent of
`ethtool -K dummy0 gro off gso off`. Logs
`succeed in disabling dev features %d`, or `failed to create ioctl socket, %s` /
`failed to execute ioctl operation, %s`.

Why: the bridged VoWiFi path hands packets between the Wi-Fi driver and the modem;
GRO/GSO coalescing on the dummy interface would corrupt or re-segment the tunneled
IPSec stream **(inferred, but the standard reason vendors disable offloads there)**.

### 8.3 iptables rules (`logging_in_pkts`)

Four `LOG` rules are installed at startup, in both families and in two chains.
Table of `{chain/command, suffix}` pairs at `0x41b0`:

| # | program + chain | suffix |
|---|-----------------|--------|
| 0 | `iptables -w -I INPUT` | `-in` |
| 1 | `ip6tables -w -I INPUT` | `-in` |
| 2 | `iptables -w -t mangle -I PREROUTING` | `-pre` |
| 3 | `ip6tables -w -t mangle -I PREROUTING` | `-pre` |

All four use the same format string:

```
"%s -m mark --mark %#x/%#x %s -j LOG --log-prefix %s%s"
   ^chain      ^mark   ^mask  ^limit-module ^prefix ^suffix
```

substituted with `mark = 0x40000000`, `mask = 0xc0000000`,
`-m limit --limit 15/min` and prefix `imsbr`, producing:

```sh
iptables  -w -I INPUT              -m mark --mark 0x40000000/0xc0000000 -m limit --limit 15/min -j LOG --log-prefix imsbr-in
ip6tables -w -I INPUT              -m mark --mark 0x40000000/0xc0000000 -m limit --limit 15/min -j LOG --log-prefix imsbr-in
iptables  -w -t mangle -I PREROUTING  -m mark --mark 0x40000000/0xc0000000 -m limit --limit 15/min -j LOG --log-prefix imsbr-pre
ip6tables -w -t mangle -I PREROUTING  -m mark --mark 0x40000000/0xc0000000 -m limit --limit 15/min -j LOG --log-prefix imsbr-pre
```

`exec_cmd(fmt, ...)` formats into a 128-byte stack buffer and calls `system()`,
logging `%s exit with %d`. Consequences worth knowing when debugging:

* Rules are inserted at the **top** of `INPUT`/`PREROUTING` on every daemon start
  and are never removed, so restarts accumulate duplicate rules.
* The format strings are compile-time constants and the only client-influenced
  text that reaches a shell is... none; MAC/IP values go through netlink instead.
  So there is no command-injection path from the socket.

### 8.4 Policy routing (`attach_virtual_rt`, `ip_route_modify`, `ip_rule_modify`)

`enablevrt` triggers a **one-shot** setup (`0x5000+0x570` guard) that installs
routes and rules for the VoWiFi marks:

* routes for `lo` and `dummy0` via `RTM_NEWROUTE`,
  `flags = NLM_F_REQUEST|NLM_F_CREATE|NLM_F_EXCL|NLM_F_ACK (0x605)`;
* rules via `RTM_NEWRULE (32)` / `RTM_DELRULE (33)` for two
  mark/table pairs — **tables `1999` and `31999`**, with mark mask bits
  `0x40000000` and `0x80000000` and the fwmark constants read from the code
  (`0x0bb2ca`, `0x000c0998`).

Programmed strictly through raw rtnetlink (`socket(AF_NETLINK, SOCK_RAW,
NETLINK_ROUTE)`, `writev`, then `recvfrom` of a 36-byte `nlmsgerr`), *not* via
`ip`. Log lines:

```
ip %sroute %s %s default dev %s table %d. %s      ("ip"/"ip -6 ", "add"/"del", "local"/"", dev, table, "ok"/error)
ip %srule  %s fwmark %#x/%#x table %d prio %d. %s
netlink route create fail: %s
rtnetlink_down writev fail: %s
bad netlink response message size (%d != %u)
if_nametoindex %s fail: %s
```

The two tables are the classic Unisoc layout: one table pins the marked traffic to
the tunnel device, the other provides the "local" route so that packets originating
on the host itself (SIP/RTP from the IMS stack) also enter the bridge
**(inferred from names `local`, `lo`, `dummy0` and the mask bits)**.

---

## 9. Socket marking semantics

Two commands touch `SO_MARK` on a client-supplied fd.

### `domark` (`enable_mark`, cmd 11)

```c
int mark; socklen_t l = 4;
if (getsockopt(fd, SOL_SOCKET, SO_MARK, &mark, &l) < 0) -> "enable_mark get fd %d mark fail: %s"
switch (req->u.mark.media_type) {          /* req+0x33 */
case 1: mark |= 0x04000000; break;
case 2: mark |= 0x08000000; break;
case 3: mark |= 0x10000000; break;
case 4: mark |= 0x20000000; break;
/* values up to 6 dispatch through the table at 0x132f */
default: -> "enable_mark failed  media type is wrong !" ; return -1;
}
setsockopt(fd, SOL_SOCKET, SO_MARK, &mark, 4);   /* -> "enable_mark set fd %d mark=%x fail: %s" */
close(fd);
```

So the high nibble of the mark encodes the **media type** (voice/video/RTT/…),
which the kernel module and the iptables rules (`--mark 0x40000000/0xc0000000`)
then use to classify traffic.

### `enablevrt` (cmd 4)

```c
attach_virtual_rt();                       /* one-shot route/rule programming */
getsockopt(fd, SOL_SOCKET, SO_MARK, &mark, &l);
mark |= 0x80000000;                        /* "virtual routing" bit */
setsockopt(fd, SOL_SOCKET, SO_MARK, &mark, 4);
int one = 1;
setsockopt(fd, IPPROTO_IP, IP_TRANSPARENT /* 19 */, &one, 4);  /* "set fd %d transparten fail: %s" */
close(fd);
```

`IP_TRANSPARENT` lets the IMS stack bind a socket to the CP's internal address
while the actual packets leave through Wi-Fi — the core trick that makes
"VoWiFi without a real Wi-Fi-aware modem" work.

---

## 10. Error/log catalogue

Tag is always `imsbr`. Severity 6 = error, 3 = info.

| String (address) | Meaning |
|------------------|---------|
| `fail to create unix socket server: %s` (`0xf65`) | `/dev/socket/imsbr` could not be created (not root / already running) |
| `accept error: %s` (`0xf07`) | accept failed; the loop sleeps 1 s |
| `set %d rcvtimeo fail: %s` (`0x10ee`) | SO_RCVTIMEO could not be set |
| `message is too short %d, error=%s` (`0x126c`) | recvmsg returned ≠ 60 bytes |
| `request cmd %d is not supported` (`0xf19`) | cmd > 11 or cmd == 5 |
| `now process %s from pid-%d` (`0x12ba`) | dispatch trace |
| `call state %u is error!` (`0xf8c`) | `callstate` with state 0 |
| `Start vowifi call...` (`0xd7a`) / `Stop vowifi call...` (`0x1002`) | state transitions 1↔2 |
| `lowpower %d` (`0xded`), `wrong lowpower state %d` (`0x10d2`) | state must be 3..6 |
| `remote ipaddr %s` (`0xe03`) | `senddstmac` address, printed via `inet_ntop` |
| `get fd %d mark fail: %s` (`0xfa5`) | `domark`/`enablevrt` getsockopt failed |
| `set fd %d mark=%x fail: %s` (`0x1304`) | setsockopt failed |
| `enable_mark get fd %d mark fail: %s` (`0x1120`) | `domark` variant |
| `enable_mark set fd %d mark=%x fail: %s` (`0x1017`) | `domark` variant |
| `enable_mark failed  media type is wrong !` (`0x128f`) | media type outside the table |
| `set fd %d transparten fail: %s` (`0xd92`) | `IP_TRANSPARENT` failed (typo is the vendor's) |
| `nlmsg_alloc failed` (`0x10be`) | out of memory |
| `nl_send_auto_complete fail: %s` (`0x12e4`) | netlink send failed |
| `genl_connect error: %s` (`0x1108`) / `genl_ctrl_resolve error: %s` (`0xdc6`) | family `imsbr` not registered → module not loaded |
| `fail to create netlink socket` (`0xfe3`) | `nl_socket_alloc` failed |
| `%s exit with %d` (`0xd69`) | `system()` result of an iptables invocation |
| `write %s to %s fail: %s` (`0xea3`) / `open %s fail: %s` (`0x1230`) | sysfs/procfs write |
| `succeed in disabling dev features %d` (`0x120b`) | ethtool ioctl ok |
| `failed to create ioctl socket, %s` (`0xfbe`) / `failed to execute ioctl operation, %s` (`0x1242`) | ethtool failures |
| `netlink route create fail: %s` (`0xebc`) | rtnetlink socket creation |
| `rtnetlink_down writev fail: %s` (`0x11eb`) | route/rule write failed |
| `bad netlink response message size (%d != %u)` (`0xd3b`) | `nlmsgerr` reply short |
| `if_nametoindex %s fail: %s` (`0xf49`) | `lo`/`dummy0` missing |
| `ip %sroute ...` (`0x1054`) / `ip %srule ...` (`0x11b9`) | route/rule traces |

---

## 11. Operational notes / caveats

* **Root only.** Reserved-namespace socket, `SO_MARK`, `IP_TRANSPARENT`,
  `iptables`, `SIOCETHTOOL` on `dummy0`, sysfs writes — every operation requires
  uid 0 or equivalent capabilities.
* **Requires `ims_bridge.ko`.** Without the module, `genl_ctrl_resolve("imsbr")`
  fails, every netlink command returns an error, but the daemon still runs and
  still installs iptables/route state.
* **Single-threaded, one client at a time**, 5 s receive timeout. A client that
  connects and sends nothing stalls the daemon for 5 s per connection.
* **No authentication**: any process that can open `/dev/socket/imsbr` can install
  IPSec tuples/SPIs and MAC overrides. Access is gated only by filesystem/SELinux
  policy.
* **`send_mac`/`senddstmac`** push attacker-controlled strings/addresses into the
  kernel module; the kernel side must validate (not visible here).
* No `prctl`, no seccomp, no `setuid` — the process is fully privileged while
  running `system()`.
* The ELF declares `libimsbrd.so` but imports nothing from it; if that library is
  missing on a GSI the dynamic linker will refuse to start the daemon. This is a
  common failure mode when transplanting the binary **(inferred)**.
