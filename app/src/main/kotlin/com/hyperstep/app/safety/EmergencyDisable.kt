/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.safety

import com.hyperstep.app.logging.HyperStepLog
import java.io.File

object EmergencyDisable {
    private val disableFile = File("/data/adb/hyperstep/disable")

    fun isRequested(): Boolean = try {
        disableFile.exists().also { disabled ->
            if (disabled) HyperStepLog.warn("safety", "Emergency disable file is present")
        }
    } catch (error: SecurityException) {
        HyperStepLog.warn("safety", "Emergency disable file could not be inspected", error)
        false
    }
}
