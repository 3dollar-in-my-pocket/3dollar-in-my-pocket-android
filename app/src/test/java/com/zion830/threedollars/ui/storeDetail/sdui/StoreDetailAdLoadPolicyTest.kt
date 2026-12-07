package com.zion830.threedollars.ui.storeDetail.sdui

import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailAdLoadPolicy
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreDetailAdLoadPolicyTest {

    @Test
    fun `TH1465_TC1_홈시트_tip에서_상세가_미리그려진_상태면_임베드를_로드하지_않는다`() {
        val isDisplayed = false

        val canLoad = StoreDetailAdLoadPolicy.next(
            canLoad = StoreDetailAdLoadPolicy.initial(isDisplayed),
            isDisplayed = isDisplayed,
        )

        assertFalse(canLoad)
    }

    @Test
    fun `TH1465_TC2_상세가_보이는_순간_임베드를_로드한다`() {
        val beforeDisplayed = StoreDetailAdLoadPolicy.initial(isDisplayed = false)

        val canLoad = StoreDetailAdLoadPolicy.next(canLoad = beforeDisplayed, isDisplayed = true)

        assertTrue(canLoad)
    }

    @Test
    fun `TH1465_TC3_같은가게에서_tip으로_다시_내려도_로드한_임베드를_유지한다`() {
        val displayedOnce = StoreDetailAdLoadPolicy.next(
            canLoad = StoreDetailAdLoadPolicy.initial(isDisplayed = false),
            isDisplayed = true,
        )

        val afterCollapse = StoreDetailAdLoadPolicy.next(canLoad = displayedOnce, isDisplayed = false)

        assertTrue(afterCollapse)
    }

    @Test
    fun `TH1465_TC4_독립_가게상세_화면은_처음부터_임베드를_로드한다`() {
        val isDisplayed = true

        val canLoad = StoreDetailAdLoadPolicy.initial(isDisplayed)

        assertTrue(canLoad)
    }

    @Test
    fun `TH1465_TC5_다른가게를_열면_tip_기준으로_다시_막는다`() {
        val previousStoreLoadedAfterDisplay = StoreDetailAdLoadPolicy.next(
            canLoad = StoreDetailAdLoadPolicy.initial(isDisplayed = false),
            isDisplayed = true,
        )
        assertTrue(previousStoreLoadedAfterDisplay)

        val newStoreCanLoad = StoreDetailAdLoadPolicy.initial(isDisplayed = false)

        assertFalse(newStoreCanLoad)
    }

    @Test
    fun `TH1571_TC3_미리보기_상태에서는_배너를_INVISIBLE로_둔다`() {
        val isDisplayed = false

        val visibility = StoreDetailAdLoadPolicy.bannerVisibility(isDisplayed)

        assertEquals(View.INVISIBLE, visibility)
    }

    @Test
    fun `TH1571_TC4_상세가_보이면_미리_로드한_배너를_VISIBLE로_바꾼다`() {
        val isDisplayed = true

        val visibility = StoreDetailAdLoadPolicy.bannerVisibility(isDisplayed)

        assertEquals(View.VISIBLE, visibility)
    }
}
