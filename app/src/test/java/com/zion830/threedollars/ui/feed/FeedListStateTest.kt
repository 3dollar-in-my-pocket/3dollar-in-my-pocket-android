package com.zion830.threedollars.ui.feed

import com.zion830.threedollars.ui.feed.model.FeedListUiState
import com.zion830.threedollars.ui.feed.model.FeedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedListStateTest {

    private fun page(ids: IntRange, nextCursor: String?) = FeedNewsFixtures.pageOf(ids, nextCursor)

    @Test
    fun `TH646_TC6_다음페이지를_이어붙이고_커서가_없으면_더_요청하지_않는다`() {
        val first = FeedListUiState().appendPage(page(1..20, nextCursor = "MjA="))

        val last = first.appendPage(page(21..25, nextCursor = null))

        assertTrue(first.canLoadMore)
        assertEquals(25, last.items.size)
        assertFalse(last.canLoadMore)
    }

    @Test
    fun `TH646_TC6_조회중에는_다음페이지를_요청하지_않는다`() {
        val state = FeedListUiState().appendPage(page(1..20, nextCursor = "MjA="))

        val loading = state.copy(isLoading = true)

        assertFalse(loading.canLoadMore)
    }

    @Test
    fun `TH646_TC9_첫조회가_끝나고_0건이면_빈화면이다`() {
        val initial = FeedListUiState(isLoading = true)

        val empty = initial.appendPage(page(IntRange.EMPTY, nextCursor = null))
        val loaded = initial.appendPage(page(1..1, nextCursor = null))

        assertFalse(initial.isEmpty)
        assertTrue(empty.isEmpty)
        assertFalse(loaded.isEmpty)
    }

    @Test
    fun `TH646_TC14_홈_지도좌표가_없으면_기기위치로_대신하고_둘다_없으면_생략한다`() {
        val device = 37.36 to 126.93
        val map = 37.50 to 127.02

        val withMap = FeedLocation.of(map = map, device = device)
        val withoutMap = FeedLocation.of(map = 0.0 to 0.0, device = device)
        val none = FeedLocation.of(map = null, device = null)

        assertEquals(37.50, withMap.mapLatitude!!, 0.0)
        assertEquals(37.36, withMap.deviceLatitude!!, 0.0)
        assertEquals(37.36, withoutMap.mapLatitude!!, 0.0)
        assertNull(none.mapLatitude)
        assertNull(none.deviceLongitude)
    }

    @Test
    fun `TH1601_TC4_피드위치는_홈의_지도반경을_함께_들고간다`() {
        val map = 37.50 to 127.00

        val withRadius = FeedLocation.of(map = map, device = null, maxDistanceM = 6_000.0)
        val withoutRadius = FeedLocation.of(map = map, device = null)

        assertEquals(6_000.0, withRadius.maxDistanceM!!, 0.0)
        assertNull(withoutRadius.maxDistanceM)
    }
}
