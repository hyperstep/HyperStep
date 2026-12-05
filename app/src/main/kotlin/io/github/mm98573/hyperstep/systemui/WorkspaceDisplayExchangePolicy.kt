/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemui

/** Reject mixed app, floating-window, rotation and lock transitions. */
internal object WorkspaceDisplayExchangePolicy {
    enum class Kind { EXCHANGE, HOME, WALLPAPER, STATIONARY_DISPLAY, STATIONARY_SLOT_DISPLAY, OTHER }
    data class Change(val kind: Kind, val rotates: Boolean = false)

    // ColorOS also reports cross-display moves as OPEN/CLOSE/TO_FRONT/TO_BACK.
    // The caller must still establish ownership of the exchanging task.
    fun isExchangeMode(mode: Int): Boolean = mode in setOf(1, 2, 3, 4, 6)

    fun shouldFinishImmediately(
        type: Int,
        changes: List<Change>,
        hasRecentSlotMove: Boolean = false,
    ): Boolean =
        type in setOf(1, 2, 3, 4, 6) &&
            (changes.any { it.kind == Kind.EXCHANGE } ||
                (hasRecentSlotMove && changes.any { it.kind == Kind.HOME } &&
                    changes.any { it.kind == Kind.STATIONARY_DISPLAY })) &&
            changes.all { !it.rotates && it.kind != Kind.OTHER }
}
