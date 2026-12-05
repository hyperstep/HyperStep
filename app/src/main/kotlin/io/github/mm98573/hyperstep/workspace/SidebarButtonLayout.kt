/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.workspace

/** The button diagram is the authority for rail placement in the control panel's axes. */
internal object SidebarButtonLayout {
    fun sideInPanel(selectedButton: SidebarSide): SidebarSide = selectedButton

    fun isAtScreenTop(selectedButton: SidebarSide, landscape: Boolean, controlOnLeft: Boolean): Boolean =
        landscape && ((sideInPanel(selectedButton) == SidebarSide.LEFT) != controlOnLeft)
}
