/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.icons

import android.content.Context
import android.content.res.Configuration
import android.os.PowerManager

/** Night artwork is a presentation override; it never changes a launcher component. */
internal object AppIconAppearance {
    fun usesNightIcon(context: Context, configuration: Configuration = context.resources.configuration): Boolean {
        val dark = configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        return dark || context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
    }
}
