/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 * HyperStep 新增：崩溃循环检测、安全模式、模块总开关与上次异常退出进程记录。
 */
package io.github.mm98573.hyperstep.safety

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import io.github.mm98573.hyperstep.logging.HyperStepLog
import org.json.JSONObject
import java.io.File

/**
 * 安全模式状态存储。
 *
 * 模块运行在 system_server / SystemUI / 桌面等特权进程中，与 App 私有
 * SharedPreferences 不互通；因此状态写入 `/data/adb/hyperstep/` 下的文件，
 * 与既有 [EmergencyDisable] 使用同一目录约定。所有文件读写均做异常兜底，
 * 不可访问时按“启用、未进入安全模式”的安全默认值处理。
 */
object SafetyMode {
    private val rootDir = File("/data/adb/hyperstep")
    private val enabledFile = File(rootDir, "module_enabled")
    private val safeModeFile = File(rootDir, "safe_mode")
    private val lastCrashFile = File(rootDir, "last_crash.json")
    private val countsFile = File(rootDir, "crash_counts.json")
    private val pendingNoticeFile = File(rootDir, "pending_notice")

    /** 同一作用域累计崩溃达到该次数后进入安全模式，停止后续注入。 */
    const val CRASH_THRESHOLD = 3

    data class LastCrash(
        val scope: String,
        val time: Long,
        val count: Int,
    )

    // ---------------------------------------------------------------------
    // 模块总开关
    // ---------------------------------------------------------------------

    /** 模块功能是否启用；缺省视为启用。 */
    fun moduleEnabled(): Boolean = readText(enabledFile)?.trim() != "0"

    /** 写入模块总开关状态。 */
    fun setModuleEnabled(enabled: Boolean) {
        writeText(enabledFile, if (enabled) "1" else "0")
        HyperStepLog.info("safety", "Module master switch set enabled=$enabled")
    }

    // ---------------------------------------------------------------------
    // 安全模式与崩溃记录
    // ---------------------------------------------------------------------

    /** 是否已进入安全模式（反复崩溃后已停止注入）。 */
    fun isSafeMode(): Boolean = safeModeFile.exists()

    /**
     * 记录一次作用域崩溃。累计达到 [CRASH_THRESHOLD] 后进入安全模式，
     * 写入最后一次崩溃的作用域、时间与次数，并挂起一条待展示的 Toast 通知。
     */
    fun recordCrash(scope: String, error: Throwable? = null) {
        val counts = readCounts().toMutableMap()
        val next = (counts[scope] ?: 0) + 1
        counts[scope] = next
        writeCounts(counts)
        HyperStepLog.warn("safety", "Crash recorded scope=$scope count=$next", error)

        if (next >= CRASH_THRESHOLD) {
            engageSafeMode(scope, next)
        }
    }

    private fun engageSafeMode(scope: String, count: Int) {
        runCatching { safeModeFile.writeText("1") }
        writeLastCrash(LastCrash(scope, System.currentTimeMillis(), count))
        runCatching { pendingNoticeFile.writeText("1") }
        HyperStepLog.error("safety", "Safe mode engaged after $count crashes in $scope")
    }

    /** 上一次异常退出的作用域（进程 / 包名），无记录返回 null。 */
    fun lastCrash(): LastCrash? = readText(lastCrashFile)?.let { raw ->
        runCatching {
            val json = JSONObject(raw)
            LastCrash(
                scope = json.optString("scope").ifBlank { "unknown" },
                time = json.optLong("time"),
                count = json.optInt("count"),
            )
        }.getOrNull()
    }

    /** 是否存在待展示的安全模式 Toast；消费后清除标记。 */
    fun consumePendingNotice(): Boolean = runCatching {
        val pending = pendingNoticeFile.exists()
        if (pending) pendingNoticeFile.delete()
        pending
    }.getOrDefault(false)

    /** 解除安全模式并清空崩溃计数与上次崩溃记录。 */
    fun reset() {
        listOf(safeModeFile, lastCrashFile, countsFile, pendingNoticeFile).forEach { file ->
            runCatching { if (file.exists()) file.delete() }
        }
        HyperStepLog.info("safety", "Safe mode and crash records reset")
    }

    // ---------------------------------------------------------------------
    // Toast 通知
    // ---------------------------------------------------------------------

    /**
     * 进入安全模式后弹出 Toast 提示。无可用 Context 时仅保留待展示标记，
     * 待后续拿到 Context 再提示；不允许在 Hook 进程中因 Toast 失败而抛异常。
     */
    fun showSafeModeToast(context: Context?) {
        if (context == null) return
        val appContext = context.applicationContext ?: return
        Handler(Looper.getMainLooper()).post {
            runCatching {
                Toast.makeText(appContext, TOAST_SAFE_MODE_EXITED, Toast.LENGTH_LONG).show()
            }
        }
    }

    // ---------------------------------------------------------------------
    // 内部持久化
    // ---------------------------------------------------------------------

    private fun readCounts(): Map<String, Int> = readText(countsFile)?.let { raw ->
        runCatching {
            val json = JSONObject(raw)
            buildMap {
                for (key in json.keys()) put(key, json.optInt(key, 0))
            }
        }.getOrNull()
    }.orEmpty()

    private fun writeCounts(counts: Map<String, Int>) {
        val json = JSONObject()
        counts.forEach { (scope, count) -> json.put(scope, count) }
        writeText(countsFile, json.toString())
    }

    private fun writeLastCrash(crash: LastCrash) {
        val json = JSONObject()
            .put("scope", crash.scope)
            .put("time", crash.time)
            .put("count", crash.count)
        writeText(lastCrashFile, json.toString())
    }

    private fun readText(file: File): String? = runCatching {
        if (!file.exists()) return@runCatching null
        file.readText()
    }.onFailure { error ->
        HyperStepLog.warn("safety", "Unable to read ${file.name}", error)
    }.getOrNull()

    private fun writeText(file: File, content: String) {
        runCatching {
            runCatching { rootDir.mkdirs() }
            file.writeText(content)
        }.onFailure { error ->
            HyperStepLog.warn("safety", "Unable to write ${file.name}", error)
        }
    }

    const val TOAST_SAFE_MODE_EXITED = "HyperStep遇到问题，已退出"
}
