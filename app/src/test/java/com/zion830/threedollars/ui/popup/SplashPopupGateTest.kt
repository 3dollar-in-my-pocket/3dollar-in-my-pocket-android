package com.zion830.threedollars.ui.popup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplashPopupGateTest {

    @Test
    fun `TH1704_TC1_팝업을_한번_띄운_뒤_화면이_재생성돼_다시_요청하면_띄우지_않는다`() {
        val gate = SplashPopupGate()

        val firstRequest = gate.consume(hasPopups = true, isHiddenToday = false)
        val requestAfterRecreate = gate.consume(hasPopups = true, isHiddenToday = false)

        assertTrue(firstRequest)
        assertFalse(requestAfterRecreate)
    }

    @Test
    fun `TH1704_TC2_팝업_목록이_비어_있으면_띄우지_않고_나중에_목록이_오면_띄운다`() {
        val gate = SplashPopupGate()

        val beforeLoaded = gate.consume(hasPopups = false, isHiddenToday = false)
        val afterLoaded = gate.consume(hasPopups = true, isHiddenToday = false)

        assertFalse(beforeLoaded)
        assertTrue(afterLoaded)
    }

    @Test
    fun `TH1704_TC3_오늘_보지_않기를_고른_날이면_띄우지_않는다`() {
        val gate = SplashPopupGate()

        val shouldShow = gate.consume(hasPopups = true, isHiddenToday = true)

        assertFalse(shouldShow)
    }
}
