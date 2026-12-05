/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.config

object TopContentMode {
    const val ICON = "icon"
    const val TEXT = "text"
    const val TIME = "time"
    const val DATE = "date"
    const val EMPTY = "empty"
    val values = listOf(ICON, TEXT, TIME, DATE, EMPTY)

    fun resolve(value: String?, legacyTitle: String): String =
        value?.takeIf { it in values } ?: if (legacyTitle.isBlank()) ICON else TEXT
}
