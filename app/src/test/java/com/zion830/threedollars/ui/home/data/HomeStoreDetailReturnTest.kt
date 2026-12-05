package com.zion830.threedollars.ui.home.data

import android.app.Activity
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeStoreDetailReturnTest {

    @Test
    fun `TH1684_TC11_상세에서_가게가_바뀌지_않았으면_목록을_다시_부르지_않고_열린_미리보기만_갱신한다`() {
        val detailReturn = HomeStoreDetailReturn.from(resultCode = Activity.RESULT_CANCELED, isStorePreviewOpen = true)

        assertEquals(HomeStoreDetailReturn(refreshesHomeList = false, refreshesStorePreview = true), detailReturn)
    }

    @Test
    fun `TH1684_TC11_미리보기가_닫혀있고_가게가_바뀌지_않았으면_아무것도_다시_부르지_않는다`() {
        val detailReturn = HomeStoreDetailReturn.from(resultCode = Activity.RESULT_CANCELED, isStorePreviewOpen = false)

        assertEquals(HomeStoreDetailReturn(refreshesHomeList = false, refreshesStorePreview = false), detailReturn)
    }

    @Test
    fun `TH1684_TC11_상세가_가게_변경을_알리면_목록을_다시_부른다`() {
        val detailReturn = HomeStoreDetailReturn.from(resultCode = Activity.RESULT_OK, isStorePreviewOpen = false)

        assertEquals(HomeStoreDetailReturn(refreshesHomeList = true, refreshesStorePreview = false), detailReturn)
    }
}
