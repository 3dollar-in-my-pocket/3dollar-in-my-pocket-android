package com.zion830.threedollars.ui.write.ui.compose

import com.zion830.threedollars.utils.TimeUtils
import java.time.LocalTime

internal data class TimePickerSelection(
    val periodIndex: Int,
    val hourIndex: Int,
    val minuteIndex: Int,
) {
    companion object {
        fun initial(selectedTime: String?, now: LocalTime): TimePickerSelection {
            val selected = selectedTime?.takeIf { it.isNotBlank() }?.let(TimeUtils::parse)
            return of(selected ?: now.withMinute(0))
        }

        private fun of(time: LocalTime): TimePickerSelection {
            val hour12 = if (time.hour % 12 == 0) 12 else time.hour % 12
            return TimePickerSelection(
                periodIndex = if (time.hour < 12) 0 else 1,
                hourIndex = (hour12 - 1).coerceIn(0, 11),
                minuteIndex = (time.minute / 10).coerceIn(0, 5),
            )
        }
    }
}
