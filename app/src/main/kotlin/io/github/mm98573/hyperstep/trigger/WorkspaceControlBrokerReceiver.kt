/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.trigger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.mm98573.hyperstep.logging.HyperStepLog

class WorkspaceControlBrokerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val callback: (TriggerCoordinator.RequestResult) -> Unit = { result ->
            HyperStepLog.info("trigger_broker", "SystemUI request completed result=$result")
            pendingResult.finish()
        }
        when (intent.action) {
            TriggerBroadcastContract.ACTION_HOST_TOGGLE_REQUEST ->
                TriggerCoordinator.requestToggle(
                    context,
                    TriggerSource.TOP_RIGHT_STATUS_BAR_GESTURE,
                    callback,
                )
            TriggerBroadcastContract.ACTION_HOST_SET_REQUEST ->
                TriggerCoordinator.requestSet(
                    context,
                    intent.getBooleanExtra(
                        TriggerBroadcastContract.EXTRA_REQUESTED_ACTIVE,
                        false,
                    ),
                    TriggerSource.SYSTEM_RECOVERY,
                    onlyIfInactive = intent.getBooleanExtra(TriggerBroadcastContract.EXTRA_ONLY_IF_INACTIVE, false),
                    onResult = callback,
                )
            else -> pendingResult.finish()
        }
    }
}
