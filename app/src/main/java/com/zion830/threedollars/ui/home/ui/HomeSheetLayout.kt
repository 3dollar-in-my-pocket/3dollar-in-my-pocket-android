package com.zion830.threedollars.ui.home.ui

internal object HomeSheetLayout {
    private const val FIGMA_PEEK_HEIGHT_FROM_SCREEN_BOTTOM_DP = 349f
    private const val BOTTOM_NAVIGATION_HEIGHT_DP = 56f
    const val COLLAPSED_PEEK_HEIGHT_DP = FIGMA_PEEK_HEIGHT_FROM_SCREEN_BOTTOM_DP - BOTTOM_NAVIGATION_HEIGHT_DP
    const val LOCATION_BUTTON_GAP_FROM_SHEET_DP = 16f
    const val HANDLE_HEIGHT_DP = 20f
    const val TABS_AREA_HEIGHT_DP = 68f

    const val MAP_CONTROL_SHADOW_INSET_DP = 4f

    const val LOCATION_BUTTON_BOTTOM_MARGIN_DP =
        COLLAPSED_PEEK_HEIGHT_DP + LOCATION_BUTTON_GAP_FROM_SHEET_DP

    fun minimizedPeekHeightDp(hasTabs: Boolean): Float =
        if (hasTabs) HANDLE_HEIGHT_DP + TABS_AREA_HEIGHT_DP else HANDLE_HEIGHT_DP
}
