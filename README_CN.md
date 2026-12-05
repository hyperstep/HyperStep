# HyperStep

> 此文档由上游 NeXtep 文档修改而来；原始项目 NeXtep — Copyright 2026 lujinxin，依据 Apache License 2.0 发布。

HyperStep 是基于 [NeXtep](https://github.com/lujinxin/NeXtep) 移植、并针对 **HyperOS 1 ~ 4** 适配的侧屏工作区 LSPosed 模块，设置界面采用 **Miuix 风格**。

## 兼容性

- **Android 版本：14（API 34）及以上**，不向下兼容更早版本。
- **系统版本：HyperOS 1、2、3、4**。默认作用域（SystemUI、系统框架、`com.miui.home` 桌面、助理面板、应用分身等）见 `app/src/main/resources/META-INF/xposed/scope.list`。
- 兼容性以真机实测为准；未覆盖的固件与机型不提供兼容保证。

## 当前状态与适配说明

- 本仓库由 NeXtep 源码 fork 而来。上游 Hook 原本针对 ColorOS / OPlus 私有实现编写；在 HyperOS 设备上，这些 ColorOS / OPlus 分支由 `RomCompatibility` 判定为**休眠、不安装**。
- HyperOS 专用的桌面 / SystemUI Hook 已预留接入位置（见 `HyperStepHookEntry` 中的 TODO 注释），需要在真机上结合 MIUI / HyperOS 私有类进一步适配与验证。
- 工作区、任务槽、拖拽、监控、视频宿主等引擎逻辑继承自上游，通过 Android 任务 / 表面 / 显示兼容封装调用系统 API。

## 环境要求

- Root（KernelSU / Magisk + Zygisk 等兼容方案）。
- 支持现代 libxposed API 的 LSPosed 框架。
- 在 LSPosed 中为 `scope.list` 所列作用域启用模块后重启设备。

## 构建

见 [docs/BUILDING.md](docs/BUILDING.md)。工具链：Android SDK 35、JDK 17、Gradle 8.9、AGP 8.7.3。

```bash
./gradlew :app:assembleDebug
```

## 许可证与署名

- HyperStep 依据 **Apache License 2.0** 发布。
- 完整保留上游版权：**NeXtep — Copyright 2026 lujinxin (Jensen Lu)**，详见项目根目录 `LICENSE` 与 `NOTICE`。
- 应用内置一份 Apache 2.0 许可证副本：`app/src/main/assets/licenses/LICENSE-APACHE-2.0.txt`。
- 所有由上游修改而来的文件，文件头均标注“此文件已被修改（This file has been modified）”；未改动的上游文件保留其原始署名与声明。
- 启动图标、关于页徽章与 QS 磁贴标志均为 HyperStep 自绘，**未沿用 NeXtep 上游任何图标或位图素材**。

## 第三方组件

见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)：libxposed API、AndroidX、Material Components、lunar-java（MIT）。
