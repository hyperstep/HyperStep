/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.trigger

internal object WorkspaceRecoveryPolicy {
    /** An old inactive reconciliation must not undo a newer entry. */
    fun shouldApply(requestedActive: Boolean, onlyIfInactive: Boolean, currentActive: Boolean): Boolean =
        requestedActive || !onlyIfInactive || !currentActive
}
