package com.threedollar.data.interestarea

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.threedollar.data.fake.FakeInterestAreaApi
import com.threedollar.data.interestarea.repository.InterestAreaRepositoryImpl
import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.network.result.ApiException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterestAreaRepositoryImplTest {

    private val api = FakeInterestAreaApi()
    private val repository = InterestAreaRepositoryImpl(api)
    private val draft = InterestAreaDraft(
        name = null,
        latitude = 35.2279,
        longitude = 128.6811,
        radiusMeters = 1_000,
        categoryIds = emptyList(),
    )

    @Test
    fun `TH1782_TC1_다음_페이지가_있으면_커서를_돌려주고_20개씩_조회한다`() = runBlocking {
        api.givenListFixture("interestarea/InterestAreasFirstPage.json")

        val page = repository.getInterestAreas(cursor = null).getOrThrow()

        assertEquals("6b35dc96292f117476996a12", page.nextCursor)
        assertTrue(page.hasMore)
        assertEquals(listOf<Pair<String?, Int>>(null to 20), api.listRequests)
    }

    @Test
    fun `TH1782_TC2_마지막_페이지면_커서가_없다`() = runBlocking {
        api.givenListFixture("interestarea/InterestAreasLastPage.json")

        val page = repository.getInterestAreas(cursor = "6b35dc96292f117476996a12").getOrThrow()

        assertNull(page.nextCursor)
        assertFalse(page.hasMore)
    }

    @Test
    fun `TH1782_TC3_모르는_대상_타입은_무시하고_가게_대상만_읽는다`() = runBlocking {
        api.givenListFixture("interestarea/InterestAreasFirstPage.json")

        val areas = repository.getInterestAreas(cursor = null).getOrThrow().areas

        assertTrue(areas[0].storeTarget?.isAllCategories == true)
        assertEquals(listOf("BUNGEOPPANG"), areas[1].storeTarget?.categoryIds)
        assertNull(areas[2].storeTarget)
        assertEquals(listOf(null, "집", null), areas.map { it.name })
    }

    @Test
    fun `TH1782_TC4_저장_요청은_빈_카테고리를_빈_배열로_보내고_없는_별칭은_뺀다`() = runBlocking {
        api.givenSavedFixture("interestarea/InterestAreaSaved.json")

        repository.saveInterestArea(draft).getOrThrow()

        val expected = """
            {"location":{"latitude":35.2279,"longitude":128.6811},"radiusMeters":1000,
            "targets":[{"type":"STORE","categoryIds":[]}]}
        """
        assertEquals(JsonParser.parseString(expected), Gson().toJsonTree(api.saveRequests.single()))
    }

    @Test
    fun `TH1782_TC5_개수_상한_오류는_서버_문구와_오류_코드를_담는다`() = runBlocking {
        api.givenSaveErrorFixture(code = 403, path = "interestarea/InterestAreaMaxCountError.json")

        val error = repository.saveInterestArea(draft).exceptionOrNull() as ApiException

        assertEquals("관심 지역 개수가 최대 한도에 도달했어요", error.message)
        assertEquals("forbidden_max_interest_area_count", error.errorCode)
    }

    @Test
    fun `TH1782_TC6_삭제는_관심지역_id로_요청한다`() = runBlocking {
        val result = repository.deleteInterestArea("6b35dc99292f117476996a14")

        assertTrue(result.isSuccess)
        assertEquals(listOf("6b35dc99292f117476996a14"), api.deletedIds)
    }
}
