/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.logging

import android.os.Build
import android.util.Log

object HyperStepLog {
    private const val TAG = "HyperStep"

    fun debug(feature: String, message: String) = write(Log.DEBUG, feature, message, null)
    fun info(feature: String, message: String) = write(Log.INFO, feature, message, null)
    fun warn(feature: String, message: String, error: Throwable? = null) =
        write(Log.WARN, feature, message, error)
    fun error(feature: String, message: String, error: Throwable? = null) =
        write(Log.ERROR, feature, message, error)

    private fun write(priority: Int, feature: String, message: String, error: Throwable?) {
        val enriched = "pid=${android.os.Process.myPid()} thread=${Thread.currentThread().name} " +
            "feature=$feature sdk=${Build.VERSION.SDK_INT} message=$message"
        val output = if (error == null) enriched else "$enriched\n${Log.getStackTraceString(error)}"
        Log.println(priority, TAG, output)
    }
}
