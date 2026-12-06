package com.zion830.threedollars.ui.storeDetail.user.adapter

import com.zion830.threedollars.utils.StringUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewListDateFormatTest {

    @Test
    fun `TH1684_TC16_리뷰_작성일을_iOS와_같은_yyyy_MM_dd로_보여준다`() {
        val formatted = StringUtils.getTimeString("2025-12-04T10:15:30", REVIEW_LIST_DATE_FORMAT)

        assertEquals("2025.12.04", formatted)
    }
}
