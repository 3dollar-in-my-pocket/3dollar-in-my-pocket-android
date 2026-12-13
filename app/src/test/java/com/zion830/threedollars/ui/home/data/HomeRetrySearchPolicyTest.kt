package com.zion830.threedollars.ui.home.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRetrySearchPolicyTest {

    @Test
    fun `TH1730_TC1_즐겨찾기를_켜면_재검색버튼을_노출하지_않는다`() {
        val filterValues = mapOf(FAVORITE_PARAM_KEY to true)

        assertFalse(HomeRetrySearchPolicy.isAvailable(filterValues))
    }

    @Test
    fun `TH1730_TC1_지도컨트롤_필터중_하나라도_켜져있으면_재검색버튼을_노출하지_않는다`() {
        val filterValues = mapOf(FAVORITE_PARAM_KEY to true, "otherMapFilter" to false)

        assertFalse(HomeRetrySearchPolicy.isAvailable(filterValues))
    }

    @Test
    fun `TH1730_TC2_즐겨찾기를_끄면_재검색버튼을_다시_노출할수있다`() {
        val filterValues = mapOf(FAVORITE_PARAM_KEY to false)

        assertTrue(HomeRetrySearchPolicy.isAvailable(filterValues))
    }

    @Test
    fun `TH1730_TC2_지도컨트롤_필터값이_없으면_재검색버튼을_노출할수있다`() {
        assertTrue(HomeRetrySearchPolicy.isAvailable(emptyMap()))
    }

    private companion object {
        const val FAVORITE_PARAM_KEY = "focusFavoriteStores"
    }
}
