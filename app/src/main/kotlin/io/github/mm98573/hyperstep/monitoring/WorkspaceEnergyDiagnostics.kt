/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.monitoring

import java.util.concurrent.atomic.AtomicLong

/** Work counters only. They do not estimate power or attribute shared-host CPU to HyperStep. */
internal object WorkspaceEnergyDiagnostics {
    val taskQueries = AtomicLong()
    val previewCaptures = AtomicLong()
}
