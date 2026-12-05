/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemui

import android.content.Context

object SystemUiContextResolver {
    fun fromHookTarget(target: Any?): Context? = when (target) {
        is Context -> target.applicationContext ?: target
        else -> null
    }
}
