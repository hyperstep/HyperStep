/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.safety

enum class FeatureGate(val defaultEnabled: Boolean) {
    TOP_RIGHT_STATUS_BAR_GESTURE(true),
    SYSTEM_UI(true),
    LAUNCHER_TRANSFORM(true),
    VIRTUAL_DISPLAY_SLOTS(true),
    TASK_SWAP(true),
    SYSTEM_SERVER_PATCHES(true),
    FIXED_ORIENTATION_LETTERBOX(true),
    SIZE_COMPAT_DISPLAY_INSETS(true),
}
