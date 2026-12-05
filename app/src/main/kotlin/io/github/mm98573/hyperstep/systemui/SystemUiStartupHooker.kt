/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemui

import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.libxposed.api.XposedInterface

class SystemUiStartupHooker : XposedInterface.Hooker {
    override fun intercept(chain: XposedInterface.Chain): Any? {
        val target = chain.thisObject
        val result = chain.proceed()
        try {
            val context = SystemUiContextResolver.fromHookTarget(target)
            if (context == null) {
                HyperStepLog.warn("systemui_startup", "Startup target did not expose a Context")
            } else {
                SystemUiRuntime.initialize(context)
            }
        } catch (error: Throwable) {
            HyperStepLog.error("systemui_startup", "Initialization failed open", error)
        }
        return result
    }
}
