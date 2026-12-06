package com.zion830.threedollars.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class MainTabDeepLinkTargetTest {

    private val tabs = MainTab.defaults

    @Test
    fun `TH1684_TC1_id가_없거나_비어있으면_홈탭을_연다`() {
        val tabIds = listOf(null, "", "  ")

        val targets = tabIds.map { MainTabDeepLinkTarget.of(tabs = tabs, tabId = it, isTabListLoaded = false) }

        assertEquals(List(tabIds.size) { MainTabDeepLinkTarget.Home }, targets)
    }

    @Test
    fun `TH1684_TC1_탭목록을_받은뒤에도_모르는_id면_홈탭을_연다`() {
        val tabId = "unknown_tab"

        val target = MainTabDeepLinkTarget.of(tabs = tabs, tabId = tabId, isTabListLoaded = true)

        assertEquals(MainTabDeepLinkTarget.Home, target)
    }

    @Test
    fun `TH1684_TC1_탭목록을_받기전_모르는_id면_목록을_기다린다`() {
        val tabId = "event"

        val target = MainTabDeepLinkTarget.of(tabs = tabs, tabId = tabId, isTabListLoaded = false)

        assertEquals(MainTabDeepLinkTarget.WaitForTabs, target)
    }

    @Test
    fun `TH1684_TC1_아는_id는_대소문자와_상관없이_그탭을_연다`() {
        val tabId = "MY"

        val target = MainTabDeepLinkTarget.of(tabs = tabs, tabId = tabId, isTabListLoaded = true)

        assertEquals(MainTabDeepLinkTarget.Tab(tabs.first { it.id == MainTab.ID_MY }), target)
    }
}
