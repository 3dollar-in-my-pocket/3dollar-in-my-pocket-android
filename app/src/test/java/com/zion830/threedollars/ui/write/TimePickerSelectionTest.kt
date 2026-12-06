package com.zion830.threedollars.ui.write

import com.zion830.threedollars.ui.write.ui.compose.TimePickerSelection
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class TimePickerSelectionTest {

    @Test
    fun `TH1684_TC8_값이_없으면_현재시각의_정시로_연다`() {
        val now = LocalTime.of(14, 37)

        val selection = TimePickerSelection.initial(selectedTime = null, now = now)

        assertEquals(TimePickerSelection(periodIndex = 1, hourIndex = 1, minuteIndex = 0), selection)
    }

    @Test
    fun `TH1684_TC8_자정과_정오_근처도_오전12시_오후12시로_연다`() {
        val times = listOf(LocalTime.of(0, 5), LocalTime.of(12, 59))

        val selections = times.map { TimePickerSelection.initial(selectedTime = "", now = it) }

        assertEquals(
            listOf(
                TimePickerSelection(periodIndex = 0, hourIndex = 11, minuteIndex = 0),
                TimePickerSelection(periodIndex = 1, hourIndex = 11, minuteIndex = 0),
            ),
            selections,
        )
    }

    @Test
    fun `TH1684_TC8_이미_고른_시간이_있으면_그_시간으로_연다`() {
        val selectedTime = "오전 9시 30분"

        val selection = TimePickerSelection.initial(selectedTime = selectedTime, now = LocalTime.of(14, 37))

        assertEquals(TimePickerSelection(periodIndex = 0, hourIndex = 8, minuteIndex = 3), selection)
    }

    @Test
    fun `TH1684_TC8_읽을수없는_값이면_현재시각의_정시로_연다`() {
        val selectedTime = "알 수 없음"

        val selection = TimePickerSelection.initial(selectedTime = selectedTime, now = LocalTime.of(20, 10))

        assertEquals(TimePickerSelection(periodIndex = 1, hourIndex = 7, minuteIndex = 0), selection)
    }
}
