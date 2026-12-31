package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.network.result.ApiException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class InterestAreaSaverTest {

    private val old = interestArea(id = "old", name = "집", radiusMeters = 2_000, categoryIds = listOf("BUNGEOPPANG"))
    private val moved = interestArea(id = "new", address = "서울특별시 강남구 역삼동")
    private val draft: InterestAreaDraft = moved.toDraft()
    private val maxCountError = ApiException(message = "한도 도달", errorCode = "forbidden_max_interest_area_count")
    private val otherError = ApiException(message = "주소 없음", errorCode = "missing_place_address")

    @Test
    fun `TH1782_TC11_새로_등록하면_저장만_하고_지우지_않는다`() = runBlocking {
        val repository = FakeInterestAreaRepository(listOf(Result.success(moved)))

        val outcome = InterestAreaSaver(repository).save(draft, editingArea = null)

        assertEquals(InterestAreaSaveOutcome.Saved(moved), outcome)
        assertEquals(listOf("save"), repository.calls)
    }

    @Test
    fun `TH1782_TC12_같은_동에서_고치면_id가_같아_기존_것을_지우지_않는다`() = runBlocking {
        val updated = old.copy(radiusMeters = 1_000)
        val repository = FakeInterestAreaRepository(listOf(Result.success(updated)))

        val outcome = InterestAreaSaver(repository).save(updated.toDraft(), editingArea = old)

        assertEquals(InterestAreaSaveOutcome.Saved(updated), outcome)
        assertEquals(listOf("save"), repository.calls)
    }

    @Test
    fun `TH1782_TC13_다른_동으로_옮기면_새로_저장한_뒤_기존_것을_지운다`() = runBlocking {
        val repository = FakeInterestAreaRepository(listOf(Result.success(moved)))

        val outcome = InterestAreaSaver(repository).save(draft, editingArea = old)

        assertEquals(InterestAreaSaveOutcome.Saved(moved, removedAreaId = "old"), outcome)
        assertEquals(listOf("save", "delete:old"), repository.calls)
    }

    @Test
    fun `TH1782_TC14_옮긴_뒤_기존_것_삭제가_실패하면_실패를_알려준다`() = runBlocking {
        val repository = FakeInterestAreaRepository(listOf(Result.success(moved)))
        repository.deleteResult = Result.failure(otherError)

        val outcome = InterestAreaSaver(repository).save(draft, editingArea = old)

        assertEquals(InterestAreaSaveOutcome.Saved(moved, removedAreaId = null, removalError = otherError), outcome)
    }

    @Test
    fun `TH1782_TC15_상한에서_옮기면_기존_것을_먼저_지우고_다시_저장한다`() = runBlocking {
        val repository = FakeInterestAreaRepository(listOf(Result.failure(maxCountError), Result.success(moved)))

        val outcome = InterestAreaSaver(repository).save(draft, editingArea = old)

        assertEquals(InterestAreaSaveOutcome.Saved(moved, removedAreaId = "old"), outcome)
        assertEquals(listOf("save", "delete:old", "save"), repository.calls)
    }

    @Test
    fun `TH1782_TC16_상한에서_옮기다_다시_실패하면_기존_설정을_되살린다`() = runBlocking {
        val restored = old.copy(interestAreaId = "restored")
        val repository = FakeInterestAreaRepository(
            listOf(Result.failure(maxCountError), Result.failure(otherError), Result.success(restored)),
        )

        val outcome = InterestAreaSaver(repository).save(draft, editingArea = old)

        assertEquals(
            InterestAreaSaveOutcome.Failed(otherError, removedAreaId = "old", restoredArea = restored),
            outcome,
        )
        assertEquals(old.toDraft(), repository.savedDrafts.last())
    }

    @Test
    fun `TH1782_TC17_상한에서_새로_등록하거나_다른_오류면_아무것도_지우지_않는다`() = runBlocking {
        val atMaxCount = FakeInterestAreaRepository(listOf(Result.failure(maxCountError)))
        val withOtherError = FakeInterestAreaRepository(listOf(Result.failure(otherError)))

        val registerOutcome = InterestAreaSaver(atMaxCount).save(draft, editingArea = null)
        val editOutcome = InterestAreaSaver(withOtherError).save(draft, editingArea = old)

        assertEquals(InterestAreaSaveOutcome.Failed(maxCountError), registerOutcome)
        assertEquals(InterestAreaSaveOutcome.Failed(otherError), editOutcome)
        assertEquals(listOf("save"), atMaxCount.calls)
        assertEquals(listOf("save"), withOtherError.calls)
    }
}
