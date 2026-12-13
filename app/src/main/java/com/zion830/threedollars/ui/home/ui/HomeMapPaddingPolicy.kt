package com.zion830.threedollars.ui.home.ui

import com.zion830.threedollars.ui.map.ui.MapContentPadding

internal object HomeMapPaddingPolicy {
    fun contentPadding(addressBottomPx: Int, collapsedSheetHeightPx: Int): MapContentPadding =
        MapContentPadding(
            topPx = addressBottomPx.coerceAtLeast(0),
            bottomPx = collapsedSheetHeightPx.coerceAtLeast(0),
        )

    fun focusBoundsPadding(
        contentPadding: MapContentPadding,
        headerBottomPx: Int,
        basePaddingPx: Int,
    ): IntArray = intArrayOf(
        basePaddingPx,
        (headerBottomPx - contentPadding.topPx).coerceAtLeast(0) + basePaddingPx,
        basePaddingPx,
        basePaddingPx,
    )
}
