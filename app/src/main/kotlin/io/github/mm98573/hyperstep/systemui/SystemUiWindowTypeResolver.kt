/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemui

import android.view.WindowManager
import io.github.mm98573.hyperstep.logging.HyperStepLog

object SystemUiWindowTypeResolver {
    private val candidates = listOf(
        // SystemUI is allowed to use this system-only legacy type. Its layer is above
        // applications but below game assistants, system dialogs and the IME. Status-bar
        // panel types cover those windows even when their owners bring them to the front.
        "TYPE_PHONE",
    )

    fun resolve(): Int? {
        for (candidate in candidates) {
            try {
                val field = WindowManager.LayoutParams::class.java.getDeclaredField(candidate)
                field.isAccessible = true
                val value = field.getInt(null)
                HyperStepLog.info("systemui_window", "Selected window type=$candidate")
                return value
            } catch (error: Throwable) {
                HyperStepLog.debug("systemui_window", "Unavailable window type=$candidate: $error")
            }
        }
        HyperStepLog.warn("systemui_window", "No validated SystemUI window type candidate")
        return null
    }
}
