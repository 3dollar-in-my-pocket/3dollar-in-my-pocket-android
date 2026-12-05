package com.zion830.threedollars.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NaverMapUtilsTest {

    @Test
    fun `TH1356_TC1_조회반경은_화면대각선의_3분의1이다`() {
        val viewportDiagonalM = 6_804.0

        val distanceM = NaverMapUtils.searchDistanceM(viewportDiagonalM)

        assertEquals(2_268.0, distanceM, 0.001)
    }

    @Test
    fun `TH1356_TC1_조회반경은_화면중심에서_꼭짓점까지보다_짧다`() {
        val viewportDiagonalM = 30_000.0

        val distanceM = NaverMapUtils.searchDistanceM(viewportDiagonalM)

        assertTrue(distanceM < viewportDiagonalM / 2)
    }
}
