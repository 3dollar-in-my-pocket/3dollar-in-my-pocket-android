package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeCurationCardsModel
import com.threedollar.common.sdui.model.section.home.carousels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCarouselsReducerTest {

    private val section = HomeCurationTestFixtures.section()
    private val popular = HomeCurationTestFixtures.carousel(section, "POPULAR_SNACKS")
    private val location = HomeCurationTestFixtures.location

    private fun loaded(tabId: String?) = HomeCarouselsReducer.replace(
        HomeCarouselsReducer.startSectionLoad(HomeCarouselsUiState(), tabId, location, sectionRequestId = 7L),
        section.items,
    )

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_주변가게캐러셀칩을누르면_서버가준_주변가게탭id로_재조회한다`() {
        // Given
        val state = loaded(tabId = "DEFAULT")

        // When
        val request = HomeCarouselsReducer.cardsRequest(state, popular, "WAKBBU_SALT_BREAD")

        // Then
        assertEquals(
            HomeCarouselCardsRequest(
                tabId = "DEFAULT",
                carouselId = "POPULAR_SNACKS",
                categoryId = "WAKBBU_SALT_BREAD",
                location = location,
                sectionRequestId = 7L,
            ),
            request,
        )
    }

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_탭id를_모르면_DEFAULT를_지어내지않고_재조회하지않는다`() {
        // Given
        val noTab = loaded(tabId = null)
        val blankTab = loaded(tabId = " ")

        // When
        val requests = listOf(
            HomeCarouselsReducer.cardsRequest(noTab, popular, "WAKBBU_SALT_BREAD"),
            HomeCarouselsReducer.cardsRequest(blankTab, popular, "WAKBBU_SALT_BREAD"),
        )

        // Then
        assertTrue(requests.all { it == null })
    }

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_위치가없거나_조회중이거나_캐러셀에없는칩이면_재조회하지않는다`() {
        // Given
        val state = loaded(tabId = "DEFAULT")
        val noLocation = state.copy(location = null)
        val loading = HomeCarouselsReducer.startCategoryLoad(state, "POPULAR_SNACKS", "WAKBBU_SALT_BREAD", 1L)

        // When
        val requests = listOf(
            HomeCarouselsReducer.cardsRequest(noLocation, popular, "WAKBBU_SALT_BREAD"),
            HomeCarouselsReducer.cardsRequest(loading, popular, "BUNGEOPPANG"),
            HomeCarouselsReducer.cardsRequest(state, popular, "NOT_IN_FILTERS"),
        )

        // Then
        assertTrue(requests.all { it == null })
    }

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_칩응답이오면_그캐러셀의_선택칩과_카드만_바꾼다`() {
        // Given
        val state = loaded(tabId = "DEFAULT")
        val loading = HomeCarouselsReducer.startCategoryLoad(state, "POPULAR_SNACKS", "WAKBBU_SALT_BREAD", 1L)
        val cards = HomeCurationTestFixtures.cards()

        // When
        val applied = HomeCarouselsReducer.applyCategory(loading, "POPULAR_SNACKS", 1L, 7L, cards)

        // Then
        val popularState = applied.carousels.getValue("POPULAR_SNACKS")
        assertEquals("WAKBBU_SALT_BREAD", popularState.selectedCategoryId)
        assertEquals(cards, popularState.cards)
        assertFalse(popularState.isLoading)
        assertNull(popularState.pendingCategoryId)
        assertEquals(state.carousels.getValue("TASTE_SNACKS"), applied.carousels.getValue("TASTE_SNACKS"))
    }

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_목록을_다시불러온뒤_온_이전칩응답은_버린다`() {
        // Given
        val state = loaded(tabId = "DEFAULT")
        val loading = HomeCarouselsReducer.startCategoryLoad(state, "POPULAR_SNACKS", "WAKBBU_SALT_BREAD", 1L)
        val reloaded = HomeCarouselsReducer.startSectionLoad(loading, "DEFAULT", location, sectionRequestId = 8L)

        // When
        val late = HomeCarouselsReducer.applyCategory(reloaded, "POPULAR_SNACKS", 1L, 7L, HomeCurationTestFixtures.cards())

        // Then
        assertSame(reloaded, late)
    }

    // TH-1643 TC4
    @Test
    fun `TH1643_TC4_다음페이지는_새캐러셀만_더하고_기존칩선택은_유지한다`() {
        // Given
        val firstPage = section.items.filter { it.key == "carousel:POPULAR_SNACKS" }
        val nextPage = section.items
        val state = HomeCarouselsReducer.replace(
            HomeCarouselsUiState(tabId = "DEFAULT", location = location, sectionRequestId = 7L),
            firstPage,
        )
        val changed = HomeCarouselsReducer.applyCategory(
            HomeCarouselsReducer.startCategoryLoad(state, "POPULAR_SNACKS", "WAKBBU_SALT_BREAD", 1L),
            "POPULAR_SNACKS", 1L, 7L, HomeCurationTestFixtures.cards(),
        )

        // When
        val appended = HomeCarouselsReducer.append(changed, nextPage)

        // Then
        assertEquals(setOf("POPULAR_SNACKS", "TASTE_SNACKS"), appended.carousels.keys)
        assertEquals("WAKBBU_SALT_BREAD", appended.carousels.getValue("POPULAR_SNACKS").selectedCategoryId)
        val taste = section.items.carousels().single { it.carouselId == "TASTE_SNACKS" }
        assertEquals(taste.defaultCategoryId, appended.carousels.getValue("TASTE_SNACKS").selectedCategoryId)
        assertEquals(SDHomeCurationCardsModel(taste.cards), appended.carousels.getValue("TASTE_SNACKS").cards)
    }
}
