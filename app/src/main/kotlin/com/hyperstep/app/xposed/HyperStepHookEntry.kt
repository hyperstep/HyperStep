/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.xposed

import android.util.Log
import com.hyperstep.app.logging.HyperStepLog
import com.hyperstep.app.launcher.ColorOsLauncherHook
import com.hyperstep.app.multiapp.OplusMultiAppHook
import com.hyperstep.app.framework.TaskSurfaceCompat
import com.hyperstep.app.hyperos.HyperOsLauncherHook
import com.hyperstep.app.safety.EmergencyDisable
import com.hyperstep.app.safety.FeatureGate
import com.hyperstep.app.systemui.SystemUiHook
import com.hyperstep.app.systemserver.SystemServerHook
import com.hyperstep.app.rom.RomCompatibility
import com.hyperstep.app.safety.SafetyMode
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

        if (packageName == "com.hyperstep.app") {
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
