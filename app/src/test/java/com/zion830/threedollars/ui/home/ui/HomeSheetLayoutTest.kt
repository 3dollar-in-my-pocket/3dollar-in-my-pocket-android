package com.zion830.threedollars.ui.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeSheetLayoutTest {

    @Test
    fun `TH1684_TC10_기본_시트_높이와_펼침_상단은_iOS와_같은_267_95다`() {
        assertEquals(267f, HomeSheetLayout.COLLAPSED_PEEK_HEIGHT_DP, 0f)
        assertEquals(95f, HomeSheetLayout.FULL_LIST_TOP_DP, 0f)
    }

    @Test
    fun `TH1684_TC10_최소화_높이는_iOS와_같이_탭이_있으면_80_없으면_24다`() {
        assertEquals(80f, HomeSheetLayout.minimizedPeekHeightDp(hasTabs = true), 0f)
        assertEquals(24f, HomeSheetLayout.minimizedPeekHeightDp(hasTabs = false), 0f)
    }

    @Test
    fun `TH1731_TC2_펼침_상단은_주소_바와_같은_상태바_여백만큼_함께_내려간다`() {
        assertEquals(12f, HomeSheetLayout.STATUS_BAR_GAP_DP, 0f)
        assertEquals(
            HomeSheetLayout.STATUS_BAR_GAP_DP + HomeSheetLayout.FULL_LIST_TOP_DP,
            HomeSheetLayout.FULL_LIST_TOP_BELOW_STATUS_BAR_DP,
            0f,
        )
    }

    @Test
    fun `location button sits above collapsed home sheet`() {
        assertEquals(
            HomeSheetLayout.COLLAPSED_PEEK_HEIGHT_DP + 16f,
            HomeSheetLayout.LOCATION_BUTTON_BOTTOM_MARGIN_DP,
            0f,
        )
    }
}
