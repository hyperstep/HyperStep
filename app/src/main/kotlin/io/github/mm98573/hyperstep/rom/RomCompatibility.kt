/*
 * HyperStep 新增文件（非 NeXtep 上游文件）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin（Apache License 2.0）。
 * 本类用于识别设备 ROM 与 HyperOS 版本，作为 HyperOS 1 ~ 4 适配的兼容判断入口。
 */
package io.github.mm98573.hyperstep.rom

import android.os.Build

/**
 * ROM / HyperOS 版本兼容判断。
 *
 * HyperStep 仅支持 **Android 14（API 34）及以上** 的 **HyperOS 1 ~ 4**。
 * 上游 NeXtep 针对 ColorOS / OPlus 编写的 Hook 在 HyperOS 上保持休眠，
 * 由这里的判断统一拦截，避免误注入厂商私有实现。
 */
object RomCompatibility {

    private const val MIN_SUPPORTED_HYPEROS_MAJOR = 1
    private const val MAX_SUPPORTED_HYPEROS_MAJOR = 4

    /** Android 14（UPSIDE_DOWN_CAKE, API 34）及以上。 */
    fun android14OrLater(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    /**
     * 尽力解析 HyperOS 主版本号（1 ~ 4）；无法识别时返回 null。
     * 不同设备/固件的系统属性命名不一，此结果仅用于兼容性门控，不用于功能判定。
     */
    fun hyperOsMajorVersion(): Int? {
        val candidates = listOf(
            getProp("ro.mi.os.version.name"),
            getProp("ro.miui.ui.version.name"),
            getProp("ro.miui.ui.version.code"),
        )
        for (candidate in candidates) {
            extractMajor(candidate)?.let { return it }
        }
        return null
    }

    /** 是否为本模块声明支持的 HyperOS 版本（Android 14+ 且主版本在 1 ~ 4 之间）。 */
    fun isSupportedHyperOs(): Boolean {
        if (!android14OrLater()) return false
        val major = hyperOsMajorVersion() ?: return false
        return major in MIN_SUPPORTED_HYPEROS_MAJOR..MAX_SUPPORTED_HYPEROS_MAJOR
    }

    /**
     * 上游 NeXtep 适配的 ColorOS / OPlus 设备。
     * 这些厂商私有 Hook 在 HyperOS 设备上不应被安装。
     */
    fun isOplusColorOs(): Boolean {
        val brand = getProp("ro.product.brand")?.lowercase().orEmpty()
        if (brand in listOf("oneplus", "oppo", "realme", "coloros")) return true
        return !getProp("ro.build.version.oplusrom").isNullOrEmpty()
    }

    private fun extractMajor(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val digits = Regex("\\d+").find(raw)?.value?.toIntOrNull() ?: return null
        // 形如 V140 / 1.0 的版本号做启发式归并；仅用于门控。
        return if (digits >= 100) digits / 100 else digits
    }

    private fun getProp(key: String): String? = runCatching {
        val cls = Class.forName("android.os.SystemProperties")
        val method = cls.getMethod("get", String::class.java)
        method.invoke(null, key) as? String
    }.getOrNull()
}
