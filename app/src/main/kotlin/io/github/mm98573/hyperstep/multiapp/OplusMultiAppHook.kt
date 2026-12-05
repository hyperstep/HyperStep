/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.multiapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.mm98573.hyperstep.trigger.TriggerBroadcastContract
import io.github.mm98573.hyperstep.xposed.HookGuard
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule

object OplusMultiAppHook {
    fun install(module: XposedModule, classLoader: ClassLoader) {
        HookGuard.run("multi_app_hooks") {
            val resolverClass = Class.forName(
                "com.oplus.multiapp.chooser.MultiAppResolverActivity",
                false,
                classLoader,
            )
            val onCreate = resolverClass.getDeclaredMethod("onCreate", Bundle::class.java).apply {
                isAccessible = true
            }
            module.hook(onCreate).intercept(MultiAppResolverHooker())
            HyperStepLog.info("multi_app_hooks", "ColorOS resolver hook installed")
        }
    }
}

class MultiAppResolverHooker : XposedInterface.Hooker {
    override fun intercept(chain: XposedInterface.Chain): Any? {
        val activity = chain.thisObject as? Activity ?: return chain.proceed()
        val result = chain.proceed()
        val targetIntent = activity.intent?.getParcelableExtra(
            Intent.EXTRA_INTENT,
            Intent::class.java,
        ) ?: return result
        if (!targetIntent.getBooleanExtra(
                TriggerBroadcastContract.EXTRA_BYPASS_MULTI_APP_CHOOSER,
                false,
            )
        ) {
            return result
        }
        val userId = targetIntent.getIntExtra(
            TriggerBroadcastContract.EXTRA_TARGET_USER_ID,
            -1,
        )
        if (userId < 0) return result
        targetIntent.removeExtra(TriggerBroadcastContract.EXTRA_BYPASS_MULTI_APP_CHOOSER)
        targetIntent.removeExtra(TriggerBroadcastContract.EXTRA_TARGET_USER_ID)
        return runCatching {
            activity.javaClass.getMethod(
                "startActivityAsCaller",
                Int::class.javaPrimitiveType!!,
            ).invoke(activity, userId)
            activity.finish()
            HyperStepLog.info(
                "multi_app_resolver",
                "Opened marked activity target directly for user=$userId",
            )
            result
        }.getOrElse { error ->
            HyperStepLog.warn("multi_app_resolver", "Direct launch failed", error)
            result
        }
    }
}
