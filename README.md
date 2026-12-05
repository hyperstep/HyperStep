# HyperStep

> This document was modified from the upstream NeXtep documentation. Original project: NeXtep — Copyright 2026 lujinxin, licensed under the Apache License 2.0.

HyperStep is a side-workspace LSPosed module forked from [NeXtep](https://github.com/lujinxin/NeXtep) and adapted to **HyperOS 1 ~ 4**. Its settings interface follows a **Miuix-style** design.

## Compatibility

- **Android: 14 (API 34) or above**; older Android versions are not supported.
- **System: HyperOS 1, 2, 3, 4**. The default scope (SystemUI, system framework, `com.miui.home` launcher, assistant panel, app clones, …) is listed in `app/src/main/resources/META-INF/xposed/scope.list`.
- Compatibility must be validated on real devices; unsupported firmware and devices carry no guarantee.

## Status and adaptation notes

- This repository is forked from the NeXtep source. The upstream hooks were originally written against ColorOS / OPlus private implementations. On HyperOS devices those ColorOS / OPlus branches are detected by `RomCompatibility` and kept **dormant (not installed)**.
- Seams for HyperOS-specific launcher / SystemUI hooks are reserved (see the TODO note in `HyperStepHookEntry`) and must be adapted and verified against real MIUI / HyperOS private classes on a device.
- The workspace, task slots, drag-and-drop, monitoring and video-host engines are inherited from upstream and call system APIs through checked Android task / surface / display compatibility wrappers.

## Requirements

- Root (KernelSU / Magisk + Zygisk or a compatible solution).
- An LSPosed framework supporting the modern libxposed API.
- Enable the module for every package in `scope.list` in LSPosed, then reboot.

## Build

See [docs/BUILDING.md](docs/BUILDING.md). Toolchain: Android SDK 35, JDK 17, Gradle 8.9, AGP 8.7.3.

```bash
./gradlew :app:assembleDebug
```

## License and attribution

- HyperStep is released under the **Apache License 2.0**.
- The upstream copyright is preserved: **NeXtep — Copyright 2026 lujinxin (Jensen Lu)**; see `LICENSE` and `NOTICE` at the project root.
- A copy of the Apache 2.0 license is bundled inside the app: `app/src/main/assets/licenses/LICENSE-APACHE-2.0.txt`.
- Every file derived from upstream and modified for HyperStep carries a prominent "此文件已被修改 / This file has been modified" notice in its header; unchanged upstream files keep their original notices.
- The launcher icon, About badge and Quick Settings tile mark are original HyperStep artwork; **no NeXtep upstream icon or bitmap asset is reused**.

## Third-party components

See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md): libxposed API, AndroidX, Material Components, lunar-java (MIT).
