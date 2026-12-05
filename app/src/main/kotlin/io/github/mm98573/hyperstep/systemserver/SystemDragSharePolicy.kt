/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemserver

/** Match only the OEM's drag interception windows, never application drop targets. */
internal object SystemDragSharePolicy {
    const val PORTAL_PACKAGE = "com.oplus.contentportal"
    private val portalWindows = setOf("ContentPortal-DragEventReceiver", "ContentPortalWindow")

    fun shouldBlock(workspaceActive: Boolean, enabled: Boolean, displayId: Int,
        packageName: String?, title: String?): Boolean =
        workspaceActive && enabled && displayId == 0 &&
            packageName == PORTAL_PACKAGE && title in portalWindows
}
