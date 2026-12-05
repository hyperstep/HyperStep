/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package com.hyperstep.app.workspace

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import com.hyperstep.app.logging.HyperStepLog
import com.hyperstep.app.trigger.TriggerBroadcastContract

object WorkspaceStateBridge {
    fun requestInactiveFromSystemUi(context: Context) {
        try {
            sendToBroker(context, TriggerBroadcastContract.hostSetIntent(false)
                .putExtra(TriggerBroadcastContract.EXTRA_ONLY_IF_INACTIVE, true))
        } catch (error: Throwable) {
            HyperStepLog.error("workspace_bridge", "Could not request fail-open reset", error)
        }
    }

    // 0x01000000 is the framework's hidden include-background receiver flag on this target.
    @SuppressLint("WrongConstant")
    private fun sendToBroker(context: Context, intent: Intent) {
        intent.addFlags(
            Intent.FLAG_RECEIVER_FOREGROUND or FLAG_RECEIVER_INCLUDE_BACKGROUND_COMPAT,
        )
        context.sendOrderedBroadcast(intent, null)
    }

    private const val FLAG_RECEIVER_INCLUDE_BACKGROUND_COMPAT = 0x01000000
}
