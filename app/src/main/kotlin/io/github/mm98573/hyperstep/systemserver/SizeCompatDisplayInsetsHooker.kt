/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemserver

import android.content.Context
import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.mm98573.hyperstep.workspace.SystemServerWorkspaceBridge
import io.github.libxposed.api.XposedInterface

class SizeCompatDisplayInsetsHooker : XposedInterface.Hooker {
    override fun intercept(chain: XposedInterface.Chain): Any? {
        val context = findContext(chain.thisObject) ?: return chain.proceed()
        if (SystemServerWorkspaceBridge.activePhysicalAspectRatio(context) == null) {
            return chain.proceed()
        }
        return false
    }

    private fun findContext(target: Any?): Context? = runCatching {
        val activityRecord = if (target?.javaClass?.name == ACTIVITY_RECORD_CLASS) {
            target
        } else {
            readField(target, "mActivityRecord")
        } ?: return@runCatching null
        val service = readField(activityRecord, "mAtmService") ?: return@runCatching null
        readField(service, "mContext") as? Context
    }.onFailure { error ->
        HyperStepLog.warn("size_compat_display_insets", "Context lookup failed open", error)
    }.getOrNull()

    private fun readField(target: Any?, name: String): Any? {
        var type: Class<*>? = target?.javaClass
        while (type != null && type != Any::class.java) {
            val current = type
            runCatching {
                return current.getDeclaredField(name).apply { isAccessible = true }.get(target)
            }
            type = current.superclass
        }
        return null
    }

    private companion object {
        const val ACTIVITY_RECORD_CLASS = "com.android.server.wm.ActivityRecord"
    }
}
