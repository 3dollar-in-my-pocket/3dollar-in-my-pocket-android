package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.InterestAreaPageModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterestAreaPagesTest {

    private val first = interestArea("first")
    private val second = interestArea("second")
    private val firstPage = Result.success(InterestAreaPageModel(listOf(first), nextCursor = "c"))

    @Test
    fun `TH1782_TC33_같은_동_확인은_다음_페이지까지_모두_읽는다`() = runBlocking {
        val lastPage = Result.success(InterestAreaPageModel(listOf(second), nextCursor = null))
        val repository = FakeInterestAreaRepository(pages = mapOf(null to firstPage, "c" to lastPage))

        assertEquals(listOf(first, second), repository.getAllInterestAreas().getOrThrow())
    }

    @Test
    fun `TH1782_TC34_한_페이지라도_실패하면_일부만_읽은_것을_성공으로_보지_않는다`() = runBlocking {
        val repository = FakeInterestAreaRepository(
            pages = mapOf(null to firstPage, "c" to Result.failure(IllegalStateException())),
        )

        assertTrue(repository.getAllInterestAreas().isFailure)
    }
}
