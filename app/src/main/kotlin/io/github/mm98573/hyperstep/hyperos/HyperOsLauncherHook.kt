/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 * HyperStep 新增：HyperOS 桌面最小接入 Hook。
 */
package io.github.mm98573.hyperstep.hyperos

import android.app.Activity
import android.content.Context
import android.view.MotionEvent
import io.github.mm98573.hyperstep.launcher.LauncherPackageResolver
import io.github.mm98573.hyperstep.launcher.LauncherRuntime
import io.github.mm98573.hyperstep.launcher.LauncherTransformController
import io.github.mm98573.hyperstep.logging.HyperStepLog
import io.github.mm98573.hyperstep.xposed.HookGuard
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule

/**
 * HyperOS 桌面最小接入 Hook。
 *
 * 负责在桌面进程里打通两条链路：
 * 1. 控制 / 恢复接收器注册（QUERY / SET / TOGGLE 广播）；
 * 2. 桌面 Activity 生命周期回调，把 Launcher 的 DecorView 交给
 *    [LauncherTransformController]，并在恢复时同步工作区激活状态。
 *
 * 不绑定 ColorOS/OPlus 私有类；所有反射与挂载均走 [HookGuard] fail-open。
 * 桌面变换动画细节、返回动画、最近任务卡片选取等仍需在真机上核对签名后逐步补。
 */
object HyperOsLauncherHook {
    private const val HOME_PACKAGE = "com.miui.home"

    fun install(module: XposedModule, classLoader: ClassLoader) {
        HookGuard.run("hyperos_home_attach") {
            val appClass = Class.forName("android.app.Application", false, classLoader)
            val onCreate = appClass.getDeclaredMethod("onCreate")
            onCreate.isAccessible = true
            module.hook(onCreate).intercept(object : XposedInterface.Hooker {
                override fun intercept(chain: XposedInterface.Chain): Any? {
                    val result = chain.proceed()
                    runCatching {
                        val context = chain.thisObject as? Context ?: return@runCatching
                        if (context.packageName == HOME_PACKAGE) {
                            HyperStepLog.info("hyperos_home", "Attaching HyperOS host runtime")
                            LauncherRuntime.attachHost(context)
                        }
                    }.onFailure { error ->
                        HyperStepLog.warn("hyperos_home", "Unable to attach host runtime", error)
                    }
                    return result
                }
            })
        }

        HookGuard.run("hyperos_home_lifecycle") {
            val onPostResume = Activity::class.java.getDeclaredMethod("onPostResume")
            val dispatchTouchEvent = Activity::class.java.getDeclaredMethod(
                "dispatchTouchEvent",
                MotionEvent::class.java,
            )
            onPostResume.isAccessible = true
            dispatchTouchEvent.isAccessible = true
            module.hook(onPostResume).intercept(HomeLifecycleHooker())
            module.hook(dispatchTouchEvent).intercept(HomeTouchHooker())
            HyperStepLog.info("hyperos_home", "Activity lifecycle hooks installed for $HOME_PACKAGE")
        }
    }

    /**
     * 桌面 Activity 恢复后，把 DecorView 挂到变换控制器并同步工作区状态。
     * 仅在桌面主进程生效；[LauncherRuntime.onHomeResumed] 内部还会再做一次
     * 工作区表面判定，避免把搜索等附属 Activity 误当 HOME 表面。
     */
    private class HomeLifecycleHooker : XposedInterface.Hooker {
        override fun intercept(chain: XposedInterface.Chain): Any? {
            val activity = chain.thisObject as? Activity
            val result = chain.proceed()
            if (activity != null) {
                HookGuard.run("hyperos_home_resume") {
                    if (activity.packageName == HOME_PACKAGE) {
                        LauncherRuntime.onHomeResumed(activity)
                    }
                }
            }
            return result
        }
    }

    /**
     * 变换生效后把屏幕坐标映射回内容坐标，处理完再还原；未激活时映射为空，
     * 不改变原生触摸行为。
     */
    private class HomeTouchHooker : XposedInterface.Hooker {
        override fun intercept(chain: XposedInterface.Chain): Any? {
            val activity = chain.thisObject as? Activity
            if (activity != null && LauncherPackageResolver.isAssistantScreen(activity)) {
                return chain.proceed()
            }
            val event = chain.getArg(0) as? MotionEvent
            val transform = LauncherTransformController.mapToContent(event)
            return try {
                chain.proceed()
            } finally {
                LauncherTransformController.mapToScreen(event, transform)
            }
        }
    }
}
