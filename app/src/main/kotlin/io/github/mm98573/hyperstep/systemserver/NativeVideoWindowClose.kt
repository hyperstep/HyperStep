/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemserver

import android.os.ParcelFileDescriptor

/** Closing runs the owner's own listener, including when its player chrome auto-hides. */
internal object NativeVideoWindowClose {
    fun request(
        isCurrent: () -> Boolean,
        execute: (String, String, ParcelFileDescriptor) -> Unit,
        onFinished: (Result<Unit>) -> Unit,
    ) = NativeVideoWindowControls.request(NativeVideoWindowControls.Action.CLOSE, isCurrent, execute, onFinished)

    internal fun findCloseTarget(hierarchy: String): String? = NativeVideoWindowControls.findControls(hierarchy).close
}
