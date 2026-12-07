package com.zion830.threedollars.ui.storeDetail.user.model

object StoreCertificationProgress {
    const val BASE_DISTANCE_M = 300f
    private const val FAR_PROGRESS = 0.5f

    fun percent(distanceM: Float): Int {
        val ratio = if (distanceM > BASE_DISTANCE_M) FAR_PROGRESS else (BASE_DISTANCE_M - distanceM.coerceAtLeast(0f)) / BASE_DISTANCE_M
        return (ratio * 100).toInt()
    }
}
