package com.zion830.threedollars.ui.interestarea.model

import java.math.BigDecimal

object InterestAreaRadius {
    const val DEFAULT_METERS = 1_000
    private const val WALKING_MINUTES_PER_KM = 15
    private const val METERS_PER_KM = 1_000

    private val CHOICES = listOf(DEFAULT_METERS, 2_000)

    fun choices(savedMeters: Int?): List<Int> = (CHOICES + listOfNotNull(savedMeters)).distinct().sorted()

    fun kilometers(meters: Int): String =
        BigDecimal(meters).movePointLeft(3).stripTrailingZeros().toPlainString()

    fun walkingMinutes(meters: Int): Int = meters * WALKING_MINUTES_PER_KM / METERS_PER_KM
}
