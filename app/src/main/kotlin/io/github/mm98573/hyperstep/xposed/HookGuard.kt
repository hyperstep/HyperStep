/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.xposed

import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.mm98573.hyperstep.safety.SafetyMode

object HookGuard {
    /**
     * 执行单个 Hook 安装；任何异常都 fail-open 并记录到安全模式计数器。
     *
     * @param feature 日志 / 特性标签
     * @param scope   崩溃归属作用域（进程或包名），用于反复崩溃检测；缺省同 feature
     */
    inline fun run(feature: String, scope: String = feature, block: () -> Unit): Boolean = try {
        block()
        true
    } catch (error: Throwable) {
        HyperStepLog.error(feature, "Hook initialization failed open", error)
        SafetyMode.recordCrash(scope, error)
        false
    }
}
