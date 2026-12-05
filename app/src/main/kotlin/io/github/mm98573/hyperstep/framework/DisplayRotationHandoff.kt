/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.framework

/** Freeze fitted-task polling while the panel viewport catches up with native rotation. */
internal class DisplayRotationHandoff {
    data class Ticket(val generation: Long, val rotation: Int, val tasks: Set<Int>, val until: Long)
    private var nextGeneration = 0L
    private var pending: Ticket? = null

    @Synchronized fun begin(rotation: Int, tasks: Set<Int>, now: Long): Ticket =
        Ticket(++nextGeneration, rotation, tasks.toSet(), now + 1_500L).also { pending = it }

    @Synchronized fun ticket(generation: Long): Ticket? = pending?.takeIf { it.generation == generation }

    @Synchronized fun holds(taskId: Int, now: Long): Boolean =
        pending?.let { now < it.until && taskId in it.tasks } == true

    @Synchronized fun complete(generation: Long) {
        if (pending?.generation == generation) pending = null
    }
}
