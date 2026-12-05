/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.trigger

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceRecoveryPolicyTest {
    @Test fun delayedExitDoesNotUndoReentry() {
        assertFalse(WorkspaceRecoveryPolicy.shouldApply(false, true, true))
    }

    @Test fun explicitExitStillClosesAnActiveWorkspace() {
        assertTrue(WorkspaceRecoveryPolicy.shouldApply(false, false, true))
    }

    @Test fun inactiveRecoveryAndExplicitEntryRemainAvailable() {
        assertTrue(WorkspaceRecoveryPolicy.shouldApply(false, true, false))
        assertTrue(WorkspaceRecoveryPolicy.shouldApply(true, true, false))
        assertTrue(WorkspaceRecoveryPolicy.shouldApply(true, false, false))
    }
}
