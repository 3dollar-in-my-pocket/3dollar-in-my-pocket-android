package com.zion830.threedollars.ui.home.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeNewsTabStateTest {

    @Test
    fun `TH1427_TC1_NEWS포함_3탭을_서버순서로_두고_서버기본탭을_선택한다`() {
        val tabs = HomeCurationTestFixtures.tabs("HomeFilterScreenWithNewsTab.json")

        val state = HomeCurationStateReducer.updateTabs(HomeCurationUiState(), tabs)

        assertEquals(listOf("DEFAULT", "CURATION", "NEWS"), state.tabs.map { it.tabId })
        assertEquals("DEFAULT", state.selectedTabId)
        assertTrue(state.isStoreListVisible)
        assertFalse(state.isNewsTabSelected)
    }

    @Test
    fun `TH1427_TC2_동네소식탭을_누르면_소식탭이_선택되고_서버_클릭로그를_가진다`() {
        val state = HomeCurationStateReducer.updateTabs(
            HomeCurationUiState(),
            HomeCurationTestFixtures.tabs("HomeFilterScreenWithNewsTab.json"),
        )
        val newsTab = state.tabs.single { it.tabId == "NEWS" }

        val selected = HomeCurationStateReducer.selectTab(state, newsTab.tabId)

        assertTrue(selected.isNewsTabSelected)
        assertFalse(selected.isCurationTabSelected)
        assertFalse(selected.isStoreListVisible)
        assertEquals("NEWS", newsTab.clickLog?.extraParameters?.get("value"))
    }

    @Test
    fun `TH1427_TC15_앱을_새로열면_이전에_보던탭과_무관하게_서버기본탭으로_시작한다`() {
        val tabs = HomeCurationTestFixtures.tabs("HomeFilterScreenWithNewsTab.json")
        val previousRun = HomeCurationStateReducer.selectTab(HomeCurationStateReducer.updateTabs(HomeCurationUiState(), tabs), "NEWS")

        val relaunched = HomeCurationStateReducer.updateTabs(HomeCurationUiState(), tabs)
        val sameRun = HomeCurationStateReducer.updateTabs(previousRun, tabs)

        assertEquals("DEFAULT", relaunched.selectedTabId)
        assertEquals("NEWS", sameRun.selectedTabId)
    }

    @Test
    fun `TH1427_TC19_모르는viewType탭은_숨기고_NEWS탭은_남긴다`() {
        val tabs = HomeCurationTestFixtures.rawTabs("HomeFilterScreenWithNewsAndUnknownTab.json")

        val state = HomeCurationStateReducer.updateTabs(HomeCurationUiState(), tabs)

        assertEquals(listOf("DEFAULT", "NEWS"), state.tabs.map { it.tabId })
        assertEquals("DEFAULT", state.selectedTabId)
    }
}
