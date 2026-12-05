/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.systemui

import android.app.Application
import com.hyperstep.app.logging.HyperStepLog
import com.hyperstep.app.safety.SafetyMode
import com.hyperstep.app.trigger.TriggerBroadcastContract
import io.github.libxposed.api.XposedInterface

/**
 * Framework-level fallback for OEM builds that rename, wrap, or invoke their SystemUI
 * Application differently from AOSP's SystemUIApplication.
 */
class SystemUiApplicationHooker : XposedInterface.Hooker {
    override fun intercept(chain: XposedInterface.Chain): Any? {
        val application = chain.getArg(0) as? Application
        val result = chain.proceed()
        if (application?.packageName != TriggerBroadcastContract.SYSTEM_UI_PACKAGE) return result

        try {
            SystemUiRuntime.initialize(application)
        } catch (error: Throwable) {
            HyperStepLog.error("systemui_framework_startup", "Fallback initialization failed open", error)
        }
        if (SafetyMode.consumePendingNotice()) {
            SafetyMode.showSafeModeToast(application)
        }
        return result
    }
}
