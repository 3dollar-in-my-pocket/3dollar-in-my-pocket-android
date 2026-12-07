package com.zion830.threedollars.ui.coupon.model

import com.threedollar.domain.store.model.IssuedCouponModel
import com.threedollar.domain.store.model.IssuedCouponPageModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

object CouponDisplay {
    private val PERIOD_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")

    fun periodDates(coupon: IssuedCouponModel): Pair<String, String> =
        coupon.startDateTime.toDisplayDate() to coupon.endDateTime.toDisplayDate()

    fun remainingDays(coupon: IssuedCouponModel, today: LocalDate = LocalDate.now()): Long? {
        val endDate = coupon.endDateTime.toLocalDate() ?: return null
        return ChronoUnit.DAYS.between(today, endDate).takeIf { it >= 0 }
    }

    fun sectionCount(page: IssuedCouponPageModel): SectionCount =
        SectionCount(count = page.coupons.size, hasMore = page.hasMore)

    data class SectionCount(val count: Int, val hasMore: Boolean)

    private fun String.toLocalDate(): LocalDate? = try {
        LocalDateTime.parse(this, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalDate()
    } catch (e: DateTimeParseException) {
        null
    }

    private fun String.toDisplayDate(): String = toLocalDate()?.format(PERIOD_FORMAT) ?: this
}
