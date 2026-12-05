/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.systemserver

import org.junit.Test

class ContentDropPermissionHookInitializationTest {
    @Test fun permissionHookCanInitializeBeforeTheSystemMainLooperExists() {
        // The local Android stubs reject Looper access, just as early system
        // startup cannot supply the main Looper yet. Loading the hook must not
        // create a Handler; only an actual later drop may need its timer.
        Class.forName(ContentDropPermissionHook::class.java.name, true, javaClass.classLoader)
    }
}
