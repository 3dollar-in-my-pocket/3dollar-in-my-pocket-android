package com.zion830.threedollars.ui.storeDetail.user

import com.zion830.threedollars.ui.storeDetail.user.model.StoreCertificationProgress
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreCertificationProgressTest {

    @Test
    fun `TH1375_300m보다_멀면_진행막대는_절반에_고정된다`() {
        val farDistances = listOf(301f, 6504f)

        val percents = farDistances.map(StoreCertificationProgress::percent)

        assertEquals(listOf(50, 50), percents)
    }

    @Test
    fun `TH1375_300m안에서는_가까울수록_진행막대가_찬다`() {
        val distances = listOf(300f, 150f, 0f)

        val percents = distances.map(StoreCertificationProgress::percent)

        assertEquals(listOf(0, 50, 100), percents)
    }
}
