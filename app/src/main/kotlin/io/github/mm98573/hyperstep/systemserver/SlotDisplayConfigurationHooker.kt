/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemserver

import android.content.res.Configuration
import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.libxposed.api.XposedInterface

/** A slot is a preview on the physical screen, not a different user input environment. */
class SlotDisplayConfigurationHooker : XposedInterface.Hooker {
    override fun intercept(chain: XposedInterface.Chain): Any? {
        val result = chain.proceed()
        val display = chain.thisObject ?: return result
        val configuration = chain.getArg(0) as? Configuration ?: return result
        runCatching {
            val info = call(display, "getDisplayInfo") ?: return@runCatching
            val name = field(info, "name") as? String ?: return@runCatching
            if (!name.startsWith("HyperStep-slot-")) return@runCatching
            val service = field(display, "mWmService") ?: error("Window manager unavailable")
            val root = field(service, "mRoot") ?: error("Display root unavailable")
            val physical = call(root, "getDefaultDisplay") ?: error("Default display unavailable")
            val reference = call(physical, "getConfiguration") as? Configuration
                ?: error("Default display configuration unavailable")
            // Keep virtual-window bounds and rotation intact. Resolution/density already
            // use Display 0 in portrait order; match the remaining display capabilities.
            // No Activity restart decision or package-specific configChanges is overridden.
            configuration.colorMode = reference.colorMode
            configuration.touchscreen = reference.touchscreen
            configuration.keyboard = reference.keyboard
            configuration.keyboardHidden = reference.keyboardHidden
            configuration.hardKeyboardHidden = reference.hardKeyboardHidden
            configuration.navigation = reference.navigation
            configuration.navigationHidden = reference.navigationHidden
            HyperStepLog.info("slot_display_config", "$name matched physical capabilities color=${reference.colorMode} touch=${reference.touchscreen}")
        }.onFailure {
            HyperStepLog.warn("slot_display_config", "Display capability matching failed open", it)
        }
        return result
    }

    private fun field(target: Any, name: String): Any? =
        generateSequence(target.javaClass as Class<*>?) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }.firstOrNull { it.name == name }
            ?.apply { isAccessible = true }?.get(target)

    private fun call(target: Any, name: String): Any? =
        generateSequence(target.javaClass as Class<*>?) { it.superclass }
            .flatMap { it.declaredMethods.asSequence() }
            .firstOrNull { it.name == name && it.parameterTypes.isEmpty() }
            ?.apply { isAccessible = true }?.invoke(target)
}
