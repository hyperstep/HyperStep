/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.display

/** Recovery must survive a resolver becoming topmost without crossing into another user. */
internal data class TaskRecoveryIdentity(val taskId: Int, val userId: Int?, val packageName: String) {
    fun <T> find(tasks: List<T>, id: (T) -> Int, user: (T) -> Int?, pkg: (T) -> String): T? {
        if (userId == null || userId < 0) return null
        val sameUser = tasks.filter { user(it) == userId }
        return sameUser.firstOrNull { id(it) == taskId }
            ?: sameUser.firstOrNull { pkg(it) == packageName }
    }
}
