/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.workspace

import android.view.animation.PathInterpolator

/** Shared timing for task surfaces, HOME and workspace panels. */
internal object WorkspaceTransitionSpec {
    const val DURATION_MS = 300L
    val interpolator = PathInterpolator(0.22f, 0f, 0.12f, 1f)
}
