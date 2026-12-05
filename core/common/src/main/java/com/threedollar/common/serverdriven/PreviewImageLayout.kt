package com.threedollar.common.serverdriven

import com.threedollar.common.serverdriven.model.SDImageModel
import com.threedollar.common.serverdriven.model.SDImageStyleModel
import kotlin.math.floor

object PreviewImageLayout {

    const val FILL_MAX_COUNT = 3

    fun fillWidth(count: Int, availableWidth: Float, spacing: Float): Float? {
        if (count <= 0 || count > FILL_MAX_COUNT) return null
        if (availableWidth <= 0f || !availableWidth.isFinite()) return null

        val totalSpacing = spacing * (count - 1)
        val width = floor((availableWidth - totalSpacing) / count)

        return width.takeIf { it > 0f }
    }

    fun itemWidth(
        style: SDImageStyleModel?,
        count: Int,
        availableWidth: Float,
        spacing: Float,
        defaultWidth: Float,
    ): Float = fillWidth(count, availableWidth, spacing) ?: resolve(style?.width, defaultWidth)

    fun itemHeight(style: SDImageStyleModel?, defaultHeight: Float): Float = resolve(style?.height, defaultHeight)

    fun rowHeight(images: List<SDImageModel>, defaultHeight: Float): Float {
        if (images.isEmpty()) return 0f

        return images.maxOf { resolve(it.style?.height, defaultHeight) }
    }

    private fun resolve(value: Double?, default: Float): Float {
        val resolved = value?.toFloat() ?: return default

        return if (resolved > 0f) resolved else default
    }
}
