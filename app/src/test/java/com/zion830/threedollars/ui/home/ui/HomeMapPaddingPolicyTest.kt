package com.zion830.threedollars.ui.home.ui

import com.zion830.threedollars.ui.map.ui.MapContentPadding
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeMapPaddingPolicyTest {

    @Test
    fun `TH1714_TC1_지도_콘텐츠_영역은_주소바_아래부터_접힌_바텀시트_위까지다`() {
        val padding = HomeMapPaddingPolicy.contentPadding(addressBottomPx = 126, collapsedSheetHeightPx = 700)

        assertEquals(MapContentPadding(topPx = 126, bottomPx = 700), padding)
    }

    @Test
    fun `TH1714_TC1_레이아웃_전이라_음수가_오면_패딩을_0으로_둔다`() {
        val padding = HomeMapPaddingPolicy.contentPadding(addressBottomPx = -1, collapsedSheetHeightPx = -1)

        assertEquals(MapContentPadding(), padding)
    }

    @Test
    fun `TH1714_TC2_포커스_영역_패딩은_콘텐츠_패딩에_더해지는_값만_준다`() {
        val contentPadding = MapContentPadding(topPx = 126, bottomPx = 700)

        val padding = HomeMapPaddingPolicy.focusBoundsPadding(
            contentPadding = contentPadding,
            headerBottomPx = 284,
            basePaddingPx = 63,
        )

        assertArrayEquals(intArrayOf(63, 284 - 126 + 63, 63, 63), padding)
    }

    @Test
    fun `TH1714_TC2_필터가_콘텐츠_영역_위에_있으면_기본_여백만_준다`() {
        val contentPadding = MapContentPadding(topPx = 300, bottomPx = 700)

        val padding = HomeMapPaddingPolicy.focusBoundsPadding(
            contentPadding = contentPadding,
            headerBottomPx = 284,
            basePaddingPx = 63,
        )

        assertArrayEquals(intArrayOf(63, 63, 63, 63), padding)
    }
}
