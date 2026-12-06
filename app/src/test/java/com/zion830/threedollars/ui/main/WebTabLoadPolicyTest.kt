package com.zion830.threedollars.ui.main

import com.zion830.threedollars.ui.main.WebTabLoadPolicy.Action
import com.zion830.threedollars.ui.main.WebTabLoadPolicy.LoadRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebTabLoadPolicyTest {

    private val loadedAt = 1_000_000L

    @Test
    fun `TH1660_TC1_로드한적없으면_첫페이지를_로드한다`() {
        val action = WebTabLoadPolicy.actionOnEnter(lastLoad = null, currentAccessToken = "token", nowMillis = loadedAt)

        assertEquals(Action.LoadInitialPage, action)
    }

    @Test
    fun `TH1660_TC2_토큰이같고_10분안이면_다시로드하지않는다`() {
        val lastLoad = LoadRecord(accessToken = "token", loadedAtMillis = loadedAt)

        val action = WebTabLoadPolicy.actionOnEnter(lastLoad, currentAccessToken = "token", nowMillis = loadedAt + 60_000L)

        assertEquals(Action.Keep, action)
    }

    @Test
    fun `TH1660_TC3_로그인토큰이바뀌면_첫페이지를_다시로드한다`() {
        val lastLoad = LoadRecord(accessToken = "token", loadedAtMillis = loadedAt)

        val changed = WebTabLoadPolicy.actionOnEnter(lastLoad, currentAccessToken = "other", nowMillis = loadedAt + 1L)
        val loggedOut = WebTabLoadPolicy.actionOnEnter(lastLoad, currentAccessToken = "", nowMillis = loadedAt + 1L)

        assertEquals(Action.LoadInitialPage, changed)
        assertEquals(Action.LoadInitialPage, loggedOut)
    }

    @Test
    fun `TH1660_TC4_마지막로드후_10분이지나면_현재페이지를_새로고침한다`() {
        val lastLoad = LoadRecord(accessToken = "token", loadedAtMillis = loadedAt)
        val staleAt = loadedAt + WebTabLoadPolicy.STALE_INTERVAL_MILLIS

        val justBefore = WebTabLoadPolicy.actionOnEnter(lastLoad, currentAccessToken = "token", nowMillis = staleAt - 1L)
        val atStale = WebTabLoadPolicy.actionOnEnter(lastLoad, currentAccessToken = "token", nowMillis = staleAt)

        assertEquals(Action.Keep, justBefore)
        assertEquals(Action.ReloadCurrentPage, atStale)
        assertEquals(10 * 60 * 1000L, WebTabLoadPolicy.STALE_INTERVAL_MILLIS)
    }

    @Test
    fun `TH1660_TC11_로드를_유지할때만_막아둔_GA스크립트를_다시붙여_page_view를_한번보낸다`() {
        assertTrue(Action.Keep.reattachesHeldAnalytics)
        assertFalse(Action.LoadInitialPage.reattachesHeldAnalytics)
        assertFalse(Action.ReloadCurrentPage.reattachesHeldAnalytics)
    }
}
