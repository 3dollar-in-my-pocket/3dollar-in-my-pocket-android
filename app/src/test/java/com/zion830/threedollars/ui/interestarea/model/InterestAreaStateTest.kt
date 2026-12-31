package com.zion830.threedollars.ui.interestarea.model

import com.naver.maps.geometry.LatLng
import com.threedollar.domain.interestarea.model.InterestAreaPageModel
import com.zion830.threedollars.ui.address.AddressLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterestAreaStateTest {

    private val seocho = interestArea(id = "seocho", name = "회사")
    private val yeoksam = interestArea(id = "yeoksam", address = "서울특별시 강남구 역삼동")
    private val opened = InterestAreaAlertUiState(
        location = LatLng(37.4979, 127.0276),
        addressLabel = AddressLabel.Found("서울특별시 서초구 서초동 1373"),
        registeredAreas = listOf(seocho, yeoksam),
    )

    @Test
    fun `TH1782_TC18_주소에서_시군구를_떼고_동만_남긴다`() {
        assertEquals("서초동", InterestAreaAddress.withoutRegion("서울특별시 서초구 서초동"))
        assertEquals("용호동", InterestAreaAddress.withoutRegion("경상남도 창원시 성산구 용호동"))
        assertEquals("기장읍 대변리", InterestAreaAddress.withoutRegion("부산광역시 기장군 기장읍 대변리"))
        assertEquals("", InterestAreaAddress.withoutRegion(""))
    }

    @Test
    fun `TH1782_TC19_앞글자만_같은_다른_동은_같은_동으로_보지_않는다`() {
        val fullAddress = "서울특별시 종로구 종로1가 1"

        assertTrue(InterestAreaAddress.isSameNeighborhood(fullAddress, "서울특별시 종로구 종로1가"))
        assertFalse(InterestAreaAddress.isSameNeighborhood(fullAddress, "서울특별시 종로구 종로"))
        assertFalse(InterestAreaAddress.isSameNeighborhood(fullAddress, ""))
    }

    @Test
    fun `TH1782_TC20_반경은_km로_보여주고_저장된_다른_반경도_고를_수_있다`() {
        assertEquals("1", InterestAreaRadius.kilometers(1_000))
        assertEquals("1.5", InterestAreaRadius.kilometers(1_500))
        assertEquals(15, InterestAreaRadius.walkingMinutes(1_000))
        assertEquals(listOf(1_000, 2_000), InterestAreaRadius.choices(savedMeters = null))
        assertEquals(listOf(1_000, 1_500, 2_000), InterestAreaRadius.choices(savedMeters = 1_500))
    }

    @Test
    fun `TH1782_TC21_같은_동에_등록한_지역이_있으면_바뀔_지역을_알려주고_별칭을_지킨다`() {
        assertEquals(seocho, opened.replacedArea)
        assertEquals("회사", opened.toDraft()?.name)
    }

    @Test
    fun `TH1782_TC22_고치고_있는_지역_자신은_바뀔_지역으로_안내하지_않는다`() {
        assertNull(opened.copy(editingArea = seocho).replacedArea)
        assertEquals(seocho, opened.copy(editingArea = yeoksam).replacedArea)
    }

    @Test
    fun `TH1782_TC23_간식을_모두_해제하면_모든_간식이_된다`() {
        val selected = opened.toggleCategory("BUNGEOPPANG")

        assertFalse(selected.isAllCategories)
        assertTrue(selected.toggleCategory("BUNGEOPPANG").isAllCategories)
    }

    @Test
    fun `TH1782_TC24_다음_페이지를_이어_붙이고_마지막이면_더_없다`() {
        val first = InterestAreaListUiState().loading().appendPage(InterestAreaPageModel(listOf(seocho), nextCursor = "c"))
        val second = first.loading().appendPage(InterestAreaPageModel(listOf(seocho, yeoksam), nextCursor = null))

        assertTrue(first.hasMore)
        assertTrue(first.canLoadMore)
        assertEquals(listOf(seocho, yeoksam), second.areas)
        assertFalse(second.hasMore)
        assertFalse(second.canLoadMore)
    }

    @Test
    fun `TH1782_TC25_조회에_실패하면_자동으로_다시_부르지_않는다`() {
        val failed = InterestAreaListUiState()
            .appendPage(InterestAreaPageModel(listOf(seocho), nextCursor = "c"))
            .loading()
            .loadFailed()

        assertFalse(failed.canLoadMore)
        assertEquals(listOf(seocho), failed.areas)
    }

    @Test
    fun `TH1782_TC26_저장_결과에_따라_목록을_바꾼다`() {
        val state = InterestAreaListUiState(areas = listOf(seocho), hasLoaded = true)
        val updated = seocho.copy(radiusMeters = 2_000)
        val restored = seocho.copy(interestAreaId = "restored")

        assertEquals(listOf(updated), state.applied(InterestAreaSaveOutcome.Saved(updated)).areas)
        assertEquals(
            listOf(yeoksam),
            state.applied(InterestAreaSaveOutcome.Saved(yeoksam, removedAreaId = "seocho")).areas,
        )
        assertEquals(
            listOf(restored),
            state.applied(InterestAreaSaveOutcome.Failed(IllegalStateException(), "seocho", restored)).areas,
        )
        assertEquals(state, state.applied(InterestAreaSaveOutcome.Failed(IllegalStateException())))
    }

    @Test
    fun `TH1782_TC27_마지막_지역을_지우면_빈_상태가_된다`() {
        val state = InterestAreaListUiState(areas = listOf(seocho), hasLoaded = true)

        assertTrue(state.removed("seocho").isEmpty)
    }
}
