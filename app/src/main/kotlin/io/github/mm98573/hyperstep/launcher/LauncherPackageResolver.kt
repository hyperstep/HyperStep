/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.launcher

import android.content.Context
import io.github.mm98573.hyperstep.trigger.TriggerBroadcastContract

object LauncherPackageResolver {
    fun isCurrentHome(context: Context): Boolean =
        TriggerBroadcastContract.resolveHomePackage(context) == context.packageName

    fun isWorkspaceSurface(context: Context): Boolean =
        isCurrentHome(context) || context.packageName == ASSISTANT_SCREEN_PACKAGE

    fun isAssistantScreen(context: Context): Boolean =
        context.packageName == ASSISTANT_SCREEN_PACKAGE

    private const val ASSISTANT_SCREEN_PACKAGE = "com.coloros.assistantscreen"
}
