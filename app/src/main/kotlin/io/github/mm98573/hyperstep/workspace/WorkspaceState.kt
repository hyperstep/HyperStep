/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.workspace

sealed interface WorkspaceState {
    data object Disabled : WorkspaceState
    data object Entering : WorkspaceState
    data class Active(val geometry: WorkspaceGeometry) : WorkspaceState
    data class Suspended(val geometry: WorkspaceGeometry) : WorkspaceState
    data object Exiting : WorkspaceState
    data class Faulted(val reason: String) : WorkspaceState
}
