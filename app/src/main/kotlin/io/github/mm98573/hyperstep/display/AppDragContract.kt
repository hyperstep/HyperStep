/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.display

import android.content.ClipData
import android.content.ClipDescription
import android.content.ComponentName
import android.content.Intent

object AppDragContract {
    const val MIME_TYPE = "application/vnd.io.github.mm98573.hyperstep.launcher-activity"

    fun accepts(description: ClipDescription?): Boolean =
        description?.hasMimeType(MIME_TYPE) == true

    fun readLaunchIntent(clipData: ClipData?): Intent? {
        val component = clipData
            ?.takeIf { accepts(it.description) && it.itemCount > 0 }
            ?.getItemAt(0)
            ?.text
            ?.toString()
            ?.let(ComponentName::unflattenFromString)
            ?: return null
        return Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
