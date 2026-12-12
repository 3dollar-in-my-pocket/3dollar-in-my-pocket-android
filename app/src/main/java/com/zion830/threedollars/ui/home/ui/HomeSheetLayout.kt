package com.zion830.threedollars.ui.home.ui

internal object HomeSheetLayout {
    const val COLLAPSED_PEEK_HEIGHT_DP = 267f
    const val FULL_LIST_TOP_DP = 95f
    const val ADDRESS_TOP_GAP_DP = 12f
    const val LOCATION_BUTTON_GAP_FROM_SHEET_DP = 16f
    const val CONTENT_TOP_INSET_DP = 12f
    const val TABS_AREA_HEIGHT_DP = 68f
    const val LIST_TOP_INSET_DP = 12f

    const val MAP_CONTROL_SHADOW_INSET_DP = 4f

    const val FULL_LIST_TOP_WITH_ADDRESS_GAP_DP = ADDRESS_TOP_GAP_DP + FULL_LIST_TOP_DP

    const val LOCATION_BUTTON_BOTTOM_MARGIN_DP =
        COLLAPSED_PEEK_HEIGHT_DP + LOCATION_BUTTON_GAP_FROM_SHEET_DP

    fun minimizedPeekHeightDp(hasTabs: Boolean): Float =
        CONTENT_TOP_INSET_DP + if (hasTabs) TABS_AREA_HEIGHT_DP else LIST_TOP_INSET_DP
}
