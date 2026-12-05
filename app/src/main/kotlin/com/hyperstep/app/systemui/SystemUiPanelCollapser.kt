/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.systemui

import android.content.Context
import com.hyperstep.app.logging.HyperStepLog

object SystemUiPanelCollapser {
    fun collapse(context: Context) {
        runCatching {
            val manager = context.getSystemService("statusbar")
                ?: error("StatusBarManager unavailable")
            manager.javaClass.getMethod("collapsePanels").invoke(manager)
        }.onFailure { error ->
            HyperStepLog.warn("systemui_panel", "Unable to collapse SystemUI panels", error)
        }
    }
}
