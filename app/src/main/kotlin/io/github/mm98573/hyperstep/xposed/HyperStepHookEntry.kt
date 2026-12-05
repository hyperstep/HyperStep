/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.xposed

import android.util.Log
import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.mm98573.hyperstep.launcher.ColorOsLauncherHook
import io.github.mm98573.hyperstep.multiapp.OplusMultiAppHook
import io.github.mm98573.hyperstep.framework.TaskSurfaceCompat
import io.github.mm98573.hyperstep.hyperos.HyperOsLauncherHook
import io.github.mm98573.hyperstep.safety.EmergencyDisable
import io.github.mm98573.hyperstep.safety.FeatureGate
import io.github.mm98573.hyperstep.systemui.SystemUiHook
import io.github.mm98573.hyperstep.systemserver.SystemServerHook
import io.github.mm98573.hyperstep.rom.RomCompatibility
import io.github.mm98573.hyperstep.safety.SafetyMode
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageLoadedParam
import io.github.libxposed.api.XposedModuleInterface.SystemServerStartingParam

class HyperStepHookEntry : XposedModule() {
    override fun onModuleLoaded(param: ModuleLoadedParam) {
        super.onModuleLoaded(param)
        HyperStepLog.info("module", "HyperStepHookEntry loaded; systemServer=${param.isSystemServer}")
        if (param.isSystemServer) {
            log(Log.INFO, "HyperStep", "system_server module generation loaded")
        }
    }

    override fun onSystemServerStarting(param: SystemServerStartingParam) {
        log(Log.INFO, "HyperStep", "system_server starting callback received")
        if (EmergencyDisable.isRequested() ||
            !FeatureGate.SYSTEM_SERVER_PATCHES.defaultEnabled ||
            !SafetyMode.moduleEnabled() ||
            SafetyMode.isSafeMode()
        ) {
            log(Log.WARN, "HyperStep", "system_server hooks disabled by safety gate")
            return
        }
        SystemServerHook.install(this, param.classLoader)
    }

    override fun onPackageLoaded(param: PackageLoadedParam) {
        if (!param.isFirstPackage) return
        val packageName = param.packageName
        HyperStepLog.info(
            "dispatcher",
            "Observed package=$packageName",
        )

        if (!SafetyMode.moduleEnabled() || SafetyMode.isSafeMode()) {
            HyperStepLog.info(
                "dispatcher",
                "Injection skipped: module disabled or in safe mode (pkg=$packageName)",
            )
            return
        }

        if (packageName == "com.android.systemui") {
            if (!EmergencyDisable.isRequested() && FeatureGate.SYSTEM_UI.defaultEnabled) {
                TaskSurfaceCompat.initialize(param.defaultClassLoader)
                SystemUiHook.install(this, param.defaultClassLoader)
            }
            return
        }

        if (packageName == "io.github.mm98573.hyperstep") {
            return
        }

        if (packageName == "com.oplus.multiapp") {
            // 上游 OPlus 分身 Hook 仅在 ColorOS/OPlus 设备安装；HyperOS 上保持休眠。
            if (RomCompatibility.isOplusColorOs() && !EmergencyDisable.isRequested() &&
                FeatureGate.LAUNCHER_TRANSFORM.defaultEnabled
            ) {
                OplusMultiAppHook.install(this, param.defaultClassLoader)
            }
            return
        }

        if (EmergencyDisable.isRequested() || !FeatureGate.LAUNCHER_TRANSFORM.defaultEnabled) return

        if (RomCompatibility.isOplusColorOs()) {
            ColorOsLauncherHook.install(this, packageName, param.defaultClassLoader)
        } else {
            // HyperOS / MIUI 桌面最小接入：注册控制 / 恢复接收器，打通广播链路。
            HyperOsLauncherHook.install(this, param.defaultClassLoader)
        }
    }
}
