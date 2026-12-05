/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.icons

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.mm98573.hyperstep.R

internal enum class LauncherIconStyle(
    val key: String,
    @StringRes val label: Int,
    @DrawableRes val artwork: Int,
    val aliasName: String,
) {
    DEFAULT("default", R.string.launcher_icon_default,
        R.drawable.ic_launcher_square_artwork, "DefaultLauncher"),
    SPRING("spring", R.string.launcher_icon_spring,
        R.drawable.ic_launcher_spring_artwork, "SpringLauncher"),
    SUMMER("summer", R.string.launcher_icon_summer,
        R.drawable.ic_launcher_summer_artwork, "SummerLauncher"),
    AUTUMN("autumn", R.string.launcher_icon_autumn,
        R.drawable.ic_launcher_autumn_artwork, "AutumnLauncher"),
    WINTER("winter", R.string.launcher_icon_winter,
        R.drawable.ic_launcher_winter_artwork, "WinterLauncher"),
    NIGHT("night", R.string.launcher_icon_night,
        R.drawable.ic_launcher_night_artwork, "NightLauncher");

    companion object {
        val selectable = entries.filter { it != NIGHT }

        fun fromKey(key: String?): LauncherIconStyle? = selectable.firstOrNull { it.key == key }
    }
}
