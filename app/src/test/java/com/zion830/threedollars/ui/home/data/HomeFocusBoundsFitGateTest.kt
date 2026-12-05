package com.zion830.threedollars.ui.home.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFocusBoundsFitGateTest {

    @Test
    fun `TH1684_TC3_필터를_켠뒤_첫_목록응답에서만_지도범위를_맞춘다`() {
        val gate = HomeFocusBoundsFitGate()

        gate.onMapControlFilterToggled(isTurnedOn = true)
        val results = List(3) { gate.consumeForListRequest() }

        assertEquals(listOf(true, false, false), results)
    }

    @Test
    fun `TH1684_TC3_필터를_끄면_지도범위를_맞추지_않는다`() {
        val gate = HomeFocusBoundsFitGate()

        gate.onMapControlFilterToggled(isTurnedOn = true)
        gate.onMapControlFilterToggled(isTurnedOn = false)

        assertEquals(false, gate.consumeForListRequest())
    }

    @Test
    fun `TH1684_TC3_껐다가_다시_켜면_한번더_맞춘다`() {
        val gate = HomeFocusBoundsFitGate()
        gate.onMapControlFilterToggled(isTurnedOn = true)
        gate.consumeForListRequest()
        gate.onMapControlFilterToggled(isTurnedOn = false)
        gate.consumeForListRequest()

        gate.onMapControlFilterToggled(isTurnedOn = true)

        assertEquals(true, gate.consumeForListRequest())
    }

    @Test
    fun `TH1684_TC3_preset_필터화면을_받은뒤_첫_목록요청에서만_지도범위를_맞춘다`() {
        val gate = HomeFocusBoundsFitGate()

        gate.armForNextListRequest()
        val results = List(2) { gate.consumeForListRequest() }

        assertEquals(listOf(true, false), results)
    }
}
