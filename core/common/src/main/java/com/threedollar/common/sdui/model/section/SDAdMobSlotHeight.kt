package com.threedollar.common.sdui.model.section

object SDAdMobSlotHeight {
    const val MIN_DP = 50

    fun resolve(height: Int?): Int = (height ?: MIN_DP).coerceAtLeast(MIN_DP)
}
