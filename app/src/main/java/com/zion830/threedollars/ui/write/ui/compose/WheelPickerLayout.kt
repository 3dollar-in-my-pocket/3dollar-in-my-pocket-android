package com.zion830.threedollars.ui.write.ui.compose

import kotlin.math.roundToInt

internal data class WheelPickerLayout(
    val itemHeightPx: Int,
    val visibleItemCount: Int,
) {
    val viewportHeightPx: Int = itemHeightPx * visibleItemCount
    val edgePaddingItemCount: Int = visibleItemCount / 2

    companion object {
        private const val ITEM_HEIGHT_DP = 36f
        private const val VISIBLE_ITEM_COUNT = 5

        fun of(density: Float): WheelPickerLayout = WheelPickerLayout(
            itemHeightPx = (ITEM_HEIGHT_DP * density).roundToInt(),
            visibleItemCount = VISIBLE_ITEM_COUNT,
        )
    }
}
