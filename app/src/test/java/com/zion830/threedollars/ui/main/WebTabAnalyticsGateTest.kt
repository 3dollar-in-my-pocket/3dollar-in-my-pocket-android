package com.zion830.threedollars.ui.main

import com.zion830.threedollars.ui.main.WebTabAnalyticsGate.AnalyticsRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebTabAnalyticsGateTest {

    private val tagScriptUrl = "https://www.googletagmanager.com/gtag/js?id=G-MNTW3Z5S2W"
    private val collectUrl = "https://region1.google-analytics.com/g/collect?v=2&tid=G-MNTW3Z5S2W&en=page_view"
    private val pageUrl = "https://echo.dev.threedollars.co.kr/events/point"

    @Test
    fun `TH1660_TC11_GA스크립트와_수집요청만_GA요청으로_본다`() {
        assertEquals(AnalyticsRequest.TagScript, WebTabAnalyticsGate.requestKindOf(tagScriptUrl))
        assertEquals(AnalyticsRequest.Collect, WebTabAnalyticsGate.requestKindOf(collectUrl))
        assertEquals(AnalyticsRequest.Collect, WebTabAnalyticsGate.requestKindOf("https://analytics.google.com/g/collect?v=2"))
        assertNull(WebTabAnalyticsGate.requestKindOf(pageUrl))
        assertNull(WebTabAnalyticsGate.requestKindOf("https://www.googletagmanager.com/gtm.js?id=GTM-1"))
        assertNull(WebTabAnalyticsGate.requestKindOf("https://googletagmanager.com.evil.example/gtag/js?id=G-1"))
        assertNull(WebTabAnalyticsGate.requestKindOf("not a url"))
    }

    @Test
    fun `TH1660_TC11_프리로드중에는_GA요청을_막고_막은_스크립트주소를_돌려준다`() {
        val gate = WebTabAnalyticsGate()
        gate.hold()

        val blockedScript = gate.shouldBlock(tagScriptUrl)
        val blockedCollect = gate.shouldBlock(collectUrl)
        val blockedPage = gate.shouldBlock(pageUrl)
        val released = gate.release()

        assertTrue(blockedScript)
        assertTrue(blockedCollect)
        assertFalse(blockedPage)
        assertEquals(tagScriptUrl, released)
    }

    @Test
    fun `TH1660_TC11_풀린뒤와_잡기전에는_GA요청을_막지않는다`() {
        val gate = WebTabAnalyticsGate()

        val beforeHold = gate.shouldBlock(tagScriptUrl)
        gate.hold()
        gate.release()
        val afterRelease = gate.shouldBlock(tagScriptUrl)
        val releasedTwice = gate.release()

        assertFalse(beforeHold)
        assertFalse(afterRelease)
        assertNull(releasedTwice)
    }

    @Test
    fun `TH1660_TC11_막은_GA스크립트는_안전한주소일때만_다시붙인다`() {
        val script = WebTabAnalyticsGate.reattachTagScript(tagScriptUrl)

        assertTrue(script.orEmpty().contains("s.src='$tagScriptUrl'"))
        assertTrue(script.orEmpty().contains("window.google_tag_manager"))
        assertNull(WebTabAnalyticsGate.reattachTagScript("https://www.googletagmanager.com/gtag/js?id=G-1');alert(1);//"))
        assertNull(WebTabAnalyticsGate.reattachTagScript(collectUrl))
    }
}
