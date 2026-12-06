package com.zion830.threedollars.ui.home.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeStoreLandingRequestTest {

    @Test
    fun `TH1537_TC1_앱밖에서온_store링크면_그가게로_홈랜딩을_요청한다`() {
        val storeId = "12806182"

        val request = HomeStoreLandingRequest.from(storeId = storeId, view = null, isExternal = true)

        assertEquals(HomeStoreLandingRequest(storeId = 12806182L, expanded = false), request)
    }

    @Test
    fun `TH1537_TC3_view가_collapsed면_미리보기로_연다`() {
        val view = "collapsed"

        val request = HomeStoreLandingRequest.from(storeId = "100", view = view, isExternal = true)

        assertEquals(false, request?.expanded)
    }

    @Test
    fun `TH1537_TC4_view가_expanded면_펼쳐서_연다`() {
        val view = "expanded"

        val request = HomeStoreLandingRequest.from(storeId = "100", view = view, isExternal = true)

        assertEquals(true, request?.expanded)
    }

    @Test
    fun `TH1537_TC5_view가_없거나_알수없는값이면_미리보기로_연다`() {
        val views = listOf(null, "", "unknown", "COLLAPSED")

        val expanded = views.map { HomeStoreLandingRequest.from(storeId = "100", view = it, isExternal = true)?.expanded }

        assertEquals(listOf(false, false, false, false), expanded)
    }

    @Test
    fun `TH1537_TC10_앱안에서연_store링크에_view가_없으면_홈랜딩하지않고_기존상세로간다`() {
        val views = listOf(null, "", " ")

        val requests = views.map { HomeStoreLandingRequest.from(storeId = "100", view = it, isExternal = false) }

        assertEquals(listOf(null, null, null), requests)
    }

    @Test
    fun `TH1684_TC6_앱안에서연_store링크라도_view가_있으면_홈미리보기로_랜딩한다`() {
        val views = listOf("collapsed", "expanded")

        val requests = views.map { HomeStoreLandingRequest.from(storeId = "100", view = it, isExternal = false) }

        assertEquals(
            listOf(
                HomeStoreLandingRequest(storeId = 100L, expanded = false),
                HomeStoreLandingRequest(storeId = 100L, expanded = true),
            ),
            requests,
        )
    }

    @Test
    fun `회귀_storeId가_숫자가아니거나_0이하면_홈랜딩하지않는다`() {
        val storeIds = listOf(null, "", "abc", "0", "-1")

        val requests = storeIds.map { HomeStoreLandingRequest.from(storeId = it, view = null, isExternal = true) }

        assertEquals(listOf(null, null, null, null, null), requests)
    }
}
