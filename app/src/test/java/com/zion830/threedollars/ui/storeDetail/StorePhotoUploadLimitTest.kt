package com.zion830.threedollars.ui.storeDetail

import org.junit.Assert.assertEquals
import org.junit.Test

class StorePhotoUploadLimitTest {

    @Test
    fun `TH1684_TC14_사진을_5장보다_많이_고르면_앞에서부터_5장만_올린다`() {
        val picked = (1..7).toList()

        val uploaded = StorePhotoUploadLimit.limit(picked)

        assertEquals(listOf(1, 2, 3, 4, 5), uploaded)
    }

    @Test
    fun `TH1684_TC14_5장_이하로_고르면_고른_그대로_올린다`() {
        val picked = listOf("a", "b", "c")

        val uploaded = StorePhotoUploadLimit.limit(picked)

        assertEquals(picked, uploaded)
    }
}
