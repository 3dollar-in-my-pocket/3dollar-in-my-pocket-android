package com.zion830.threedollars.ui.home.ui.compose

import kotlin.math.PI

object StoreDetailSheetSpec {
    const val MOMENTUM_PROJECTION_SECONDS = 0.499f

    const val DETAIL_SWAP_PROGRESS = 0.02f

    private const val SPRING_RESPONSE_SECONDS = 0.4f

    val SPRING_STIFFNESS: Float = (2 * PI / SPRING_RESPONSE_SECONDS).let { (it * it).toFloat() }

    fun shouldExpand(currentOffset: Float, tipOffset: Float, velocityY: Float, fullOffset: Float = 0f): Boolean {
        val projected = (currentOffset + velocityY * MOMENTUM_PROJECTION_SECONDS).coerceIn(fullOffset, tipOffset)
        return projected < (tipOffset + fullOffset) / 2f
    }

    fun expandProgress(currentOffset: Float, tipOffset: Float, fullOffset: Float): Float {
        if (tipOffset <= fullOffset) return 1f
        return ((tipOffset - currentOffset) / (tipOffset - fullOffset)).coerceIn(0f, 1f)
    }
}
