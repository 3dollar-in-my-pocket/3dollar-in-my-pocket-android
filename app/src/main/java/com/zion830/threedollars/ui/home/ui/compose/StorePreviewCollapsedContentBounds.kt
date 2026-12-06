package com.zion830.threedollars.ui.home.ui.compose

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import kotlin.math.roundToInt

@Stable
internal class StorePreviewCollapsedContentBounds {

    private var previewCoordinates: LayoutCoordinates? = null
    private var collapsedContentCoordinates: LayoutCoordinates? = null

    var visibleHeightPx: Int? by mutableStateOf(null)
        private set

    fun onPreviewPositioned(coordinates: LayoutCoordinates) {
        previewCoordinates = coordinates
        updateVisibleHeight()
    }

    fun onCollapsedContentPositioned(coordinates: LayoutCoordinates) {
        collapsedContentCoordinates = coordinates
        updateVisibleHeight()
    }

    private fun updateVisibleHeight() {
        val preview = previewCoordinates?.takeIf { it.isAttached } ?: return
        val content = collapsedContentCoordinates?.takeIf { it.isAttached } ?: return
        val contentTop = preview.localPositionOf(content, Offset.Zero).y
        val height = (contentTop + content.size.height).roundToInt()
        if (height > 0 && height != visibleHeightPx) visibleHeightPx = height
    }
}
