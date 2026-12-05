<!-- 此文件已被修改（This file has been modified）。原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。 -->
# Building HyperStep

## Toolchain

- Android Studio (Ladybug or newer) with **Android SDK 35** installed
- **JDK 17** for Gradle and the Android Gradle Plugin
- Gradle Wrapper **8.9** (included in this repository)
- Android Gradle Plugin **8.7.3**

The application is written in Kotlin with JVM 17 bytecode compatibility.
HyperStep targets API 35, requires a minimum of **API 34 (Android 14)**, and
resolves dependencies from Google Maven and Maven Central.

Create `local.properties` locally if Android Studio does not generate it:

```properties
sdk.dir=C\:\\path\\to\\Android\\Sdk
```

## Build commands

On Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

On macOS or Linux:

```bash
./gradlew :app:assembleDebug
```

The debug APK is written below `app/build/outputs/apk/debug/`.

Configure release signing locally before producing a distributable APK.

## Device validation

Because HyperStep hooks privileged system processes, validate changes on a
recoverable test device and confirm that LSPosed (or a compatible Zygisk
framework) can be disabled during recovery.

## Compatibility note

This source tree is the HyperOS-adapted fork. The system-level hooks inherited
from NeXtep were originally developed against ColorOS / OPlus private
implementations. HyperOS-specific launcher and SystemUI hooks must be verified
on real HyperOS 1 ~ 4 devices running Android 14 or above; untested
configurations carry no compatibility guarantee.
