/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.trigger

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.app.PendingIntent

object TriggerBroadcastContract {
    const val ACTION_TOGGLE_WORKSPACE = "com.hyperstep.app.action.TOGGLE_WORKSPACE"
    const val ACTION_SET_WORKSPACE = "com.hyperstep.app.action.SET_WORKSPACE"
    const val ACTION_QUERY_WORKSPACE = "com.hyperstep.app.action.QUERY_WORKSPACE"
    const val ACTION_HOST_TOGGLE_REQUEST = "com.hyperstep.app.action.HOST_TOGGLE_REQUEST"
    const val ACTION_HOST_SET_REQUEST = "com.hyperstep.app.action.HOST_SET_REQUEST"
    const val ACTION_SYSTEMUI_SET_WORKSPACE = "com.hyperstep.app.action.SYSTEMUI_SET_WORKSPACE"
    const val ACTION_LAUNCH_SLOT_TEST = "com.hyperstep.app.action.LAUNCH_SLOT_TEST"
    const val ACTION_LAUNCHER_APP_REQUEST = "com.hyperstep.app.action.LAUNCHER_APP_REQUEST"
    const val ACTION_FOUR_FINGER_WORKSPACE = "com.hyperstep.app.action.FOUR_FINGER_WORKSPACE"
    const val CONTROL_PERMISSION = "com.hyperstep.app.permission.CONTROL_WORKSPACE"
    const val EXTRA_SOURCE = "com.hyperstep.app.extra.TRIGGER_SOURCE"
    const val EXTRA_ACTIVE = "com.hyperstep.app.extra.WORKSPACE_ACTIVE"
    const val EXTRA_REQUESTED_ACTIVE = "com.hyperstep.app.extra.REQUESTED_ACTIVE"
    const val EXTRA_GESTURE_EVENT_TIME = "com.hyperstep.app.extra.GESTURE_EVENT_TIME"
    const val EXTRA_ONLY_IF_INACTIVE = "com.hyperstep.app.extra.ONLY_IF_INACTIVE"
    const val EXTRA_HOME_PACKAGE = "com.hyperstep.app.extra.HOME_PACKAGE"
    const val EXTRA_RUNTIME_PROTOCOL_VERSION = "com.hyperstep.app.extra.RUNTIME_PROTOCOL_VERSION"
    const val EXTRA_SLOT_STATES = "com.hyperstep.app.extra.SLOT_STATES"
    const val EXTRA_LAUNCH_INTENT = "com.hyperstep.app.extra.LAUNCH_INTENT"
    const val EXTRA_LAUNCHER_IDENTITY = "com.hyperstep.app.extra.LAUNCHER_IDENTITY"
    const val EXTRA_SYSTEMUI_IDENTITY = "com.hyperstep.app.extra.SYSTEMUI_IDENTITY"
    const val EXTRA_TARGET_USER = "com.hyperstep.app.extra.TARGET_USER"
    const val EXTRA_TARGET_USER_ID = "com.hyperstep.app.extra.TARGET_USER_ID"
    const val EXTRA_BYPASS_MULTI_APP_CHOOSER =
        "com.hyperstep.app.extra.BYPASS_MULTI_APP_CHOOSER"
    const val RUNTIME_PROTOCOL_VERSION = 39
    const val RESULT_HANDLED = 0x4E58
    const val RESULT_NOT_READY = 0

    const val SYSTEM_UI_PACKAGE = "com.android.systemui"
    const val MODULE_PACKAGE = "com.hyperstep.app"
    const val ASSISTANT_SCREEN_PACKAGE = "com.coloros.assistantscreen"

    fun queryIntent(targetPackage: String): Intent =
        targetIntent(ACTION_QUERY_WORKSPACE, targetPackage)

    fun setIntent(targetPackage: String, active: Boolean, source: TriggerSource): Intent =
        targetIntent(ACTION_SET_WORKSPACE, targetPackage)
            .putExtra(EXTRA_REQUESTED_ACTIVE, active)
            .putExtra(EXTRA_SOURCE, source.name)

    fun hostSetIntent(active: Boolean): Intent = Intent(ACTION_HOST_SET_REQUEST)
        .setComponent(
            ComponentName(
                MODULE_PACKAGE,
                "com.hyperstep.app.trigger.WorkspaceControlBrokerReceiver",
            ),
        )
        .putExtra(EXTRA_REQUESTED_ACTIVE, active)

    fun systemUiSetIntent(context: Context, active: Boolean): Intent? =
        resolveHomePackage(context)?.let { homePackage ->
            val identity = PendingIntent.getBroadcast(
                context,
                1,
                Intent(ACTION_SYSTEMUI_SET_WORKSPACE).setPackage(context.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            targetIntent(ACTION_SYSTEMUI_SET_WORKSPACE, homePackage)
                .putExtra(EXTRA_REQUESTED_ACTIVE, active)
                .putExtra(EXTRA_SYSTEMUI_IDENTITY, identity)
        }

    fun assistantScreenSetIntent(context: Context, active: Boolean): Intent {
        val identity = PendingIntent.getBroadcast(
            context,
            2,
            Intent(ACTION_SYSTEMUI_SET_WORKSPACE).setPackage(context.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return targetIntent(ACTION_SYSTEMUI_SET_WORKSPACE, ASSISTANT_SCREEN_PACKAGE)
            .putExtra(EXTRA_REQUESTED_ACTIVE, active)
            .putExtra(EXTRA_SYSTEMUI_IDENTITY, identity)
    }

    fun launcherAppRequestIntent(context: Context, launchIntent: Intent): Intent {
        val identity = PendingIntent.getBroadcast(
            context,
            0,
            Intent(ACTION_LAUNCHER_APP_REQUEST).setPackage(context.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return targetIntent(ACTION_LAUNCHER_APP_REQUEST, SYSTEM_UI_PACKAGE)
            .putExtra(EXTRA_LAUNCH_INTENT, Intent(launchIntent))
            .putExtra(EXTRA_LAUNCHER_IDENTITY, identity)
    }

    fun resolveHomePackage(context: Context): String? {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return context.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
            ?.takeIf { it.isNotBlank() && it != "android" }
    }

    private fun targetIntent(action: String, targetPackage: String): Intent =
        Intent(action).setPackage(targetPackage)
}
