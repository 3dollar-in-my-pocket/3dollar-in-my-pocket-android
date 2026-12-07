package com.zion830.threedollars.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {

    @Test
    fun `TH1454_TC1_분이있는시간은_시와분까지표시된다`() {
        val serverTime = "14:30"

        val display = TimeUtils.toDisplayOpeningHour(serverTime)

        assertEquals("오후 2시 30분", display)
    }

    @Test
    fun `TH1454_TC1_오전시간도_시와분까지표시된다`() {
        val serverTime = "09:10"

        val display = TimeUtils.toDisplayOpeningHour(serverTime)

        assertEquals("오전 9시 10분", display)
    }

    @Test
    fun `TH1454_TC2_정각은_시까지만표시된다`() {
        val serverTime = "10:00"

        val display = TimeUtils.toDisplayOpeningHour(serverTime)

        assertEquals("오전 10시", display)
    }

    @Test
    fun `TH1454_TC2_자정과정오는_12시로표시된다`() {
        val midnight = TimeUtils.formatOpeningHour(hourOfDay = 0, minute = 0)
        val noon = TimeUtils.formatOpeningHour(hourOfDay = 12, minute = 0)

        assertEquals("오전 12시", midnight)
        assertEquals("오후 12시", noon)
    }

    @Test
    fun `TH1454_TC3_표시문자열은_서버형식으로_되돌린다`() {
        val withMinute = TimeUtils.convertTo24HourFormat("오후 2시 30분")
        val onTheHour = TimeUtils.convertTo24HourFormat("오후 2시")
        val legacyPadded = TimeUtils.convertTo24HourFormat("오전 9시 00분")
        val midnight = TimeUtils.convertTo24HourFormat("오전 12시")
        val alreadyServer = TimeUtils.convertTo24HourFormat("22:00")

        assertEquals("14:30", withMinute)
        assertEquals("14:00", onTheHour)
        assertEquals("09:00", legacyPadded)
        assertEquals("00:00", midnight)
        assertEquals("22:00", alreadyServer)
    }

    @Test
    fun `TH1454_TC3_해석할수없는값은_그대로둔다`() {
        val display = TimeUtils.toDisplayOpeningHour("미정")
        val server = TimeUtils.convertTo24HourFormat("미정")

        assertEquals("미정", display)
        assertEquals("미정", server)
    }
}
