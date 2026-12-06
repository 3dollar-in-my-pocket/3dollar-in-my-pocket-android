package com.zion830.threedollars.ui.home.ui.compose

import kotlin.math.abs

internal enum class StorePreviewSheetValue {
    Detail,
    Preview,
    Collapsed,
}

internal data class StorePreviewSheetOffsets(
    val detailOffset: Float,
    val previewOffset: Float,
    val collapsedOffset: Float,
) {
    val lowestOffset: Float get() = maxOf(previewOffset, collapsedOffset)

    val canCollapse: Boolean get() = collapsedOffset > previewOffset

    fun offsetOf(value: StorePreviewSheetValue): Float = when (value) {
        StorePreviewSheetValue.Detail -> detailOffset
        StorePreviewSheetValue.Preview -> previewOffset
        StorePreviewSheetValue.Collapsed -> if (canCollapse) collapsedOffset else previewOffset
    }

    fun settleValue(currentOffset: Float, velocityY: Float, from: StorePreviewSheetValue): StorePreviewSheetValue {
        val projected = (currentOffset + velocityY * StoreDetailSheetSpec.MOMENTUM_PROJECTION_SECONDS)
            .coerceIn(detailOffset, lowestOffset)
        return reachableValues(from).minBy { abs(offsetOf(it) - projected) }
    }

    private fun reachableValues(from: StorePreviewSheetValue): List<StorePreviewSheetValue> {
        val values = if (canCollapse) StorePreviewSheetValue.entries else listOf(StorePreviewSheetValue.Detail, StorePreviewSheetValue.Preview)
        val fromIndex = values.indexOf(from).takeIf { it >= 0 } ?: values.indexOf(StorePreviewSheetValue.Preview)
        return values.filterIndexed { index, _ -> abs(index - fromIndex) <= 1 }
    }

    companion object {
        fun collapsedOffset(containerHeightPx: Int, collapsedVisibleHeightPx: Int?, previewOffset: Float): Float {
            val visibleHeight = collapsedVisibleHeightPx?.takeIf { it > 0 } ?: return previewOffset
            return maxOf(previewOffset, (containerHeightPx - visibleHeight).toFloat())
        }
    }
}
