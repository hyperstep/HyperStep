/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.display

import org.junit.Assert.assertEquals
import org.junit.Test

class SlotGeometryTest {
    @Test
    fun allSlotsReusePhysicalPortraitCanvasAcrossRotation() {
        val portrait = SlotGeometry.forRecordedDisplay(1080, 2354, 480)
        val landscape = SlotGeometry.forRecordedDisplay(2354, 1080, 480)
        assertEquals(portrait, landscape)
        assertEquals(1080, portrait.width)
        assertEquals(2354, portrait.height)
        assertEquals(480, portrait.densityDpi)
    }
}
