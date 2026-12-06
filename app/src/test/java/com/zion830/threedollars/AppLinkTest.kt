package com.zion830.threedollars

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLinkTest {

    @Test
    fun `TH1664_TC1_WEB_타입의_https_링크는_인앱_브라우저로_연다`() {
        val url = "https://echo.dev.threedollars.co.kr/events/my-siblings-romance-2"

        assertEquals(AppLinkDestination.InAppBrowser(url), AppLink.resolve("WEB", url))
        assertEquals(AppLinkDestination.InAppBrowser("http://example.com"), AppLink.resolve("WEB", " http://example.com "))
    }

    @Test
    fun `TH1664_TC2_APP_SCHEME_타입은_딥링크로_연다`() {
        assertEquals(AppLinkDestination.DeepLink("/browser?url=https://threedollars.co.kr"), AppLink.resolve("APP_SCHEME", "/browser?url=https://threedollars.co.kr"))
        assertEquals(AppLinkDestination.DeepLink("dollars://myCoupons"), AppLink.resolve("app_scheme", "dollars://myCoupons"))
    }

    @Test
    fun `TH1664_TC3_알_수_없는_타입은_어느_구좌에서든_무시한다`() {
        listOf("STORE", "UNKNOWN", "", null).forEach { type ->
            assertEquals(AppLinkDestination.Ignore, AppLink.resolve(type, "https://threedollars.co.kr"))
        }
    }

    @Test
    fun `TH1664_TC4_WEB_타입이지만_웹_스킴이_아니면_외부_앱으로_넘긴다`() {
        assertEquals(AppLinkDestination.ExternalApp("market://details?id=com.zion830.threedollars"), AppLink.resolve("WEB", "market://details?id=com.zion830.threedollars"))
        assertEquals(AppLinkDestination.ExternalApp("tel:01012345678"), AppLink.resolve("WEB", "tel:01012345678"))
        assertEquals(AppLinkDestination.Ignore, AppLink.resolve("WEB", "www.threedollars.co.kr"))
    }

    @Test
    fun `TH1664_TC5_링크가_비어_있으면_무시한다`() {
        assertEquals(AppLinkDestination.Ignore, AppLink.resolve("WEB", "  "))
        assertEquals(AppLinkDestination.Ignore, AppLink.resolve("APP_SCHEME", null))
    }

    @Test
    fun `TH1664_TC6_인앱_브라우저는_웹이_아닌_스킴만_밖으로_보낸다`() {
        listOf(
            "intent://scan/#Intent;scheme=zxing;package=com.google.zxing.client.android;end",
            "market://details?id=com.kakao.talk",
            "kakaotalk://open",
            "tel:01012345678",
        ).forEach { assertTrue(it, ExternalAppLink.opensOutsideWebView(it)) }

        listOf(
            "https://threedollars.co.kr",
            "http://example.com",
            "about:blank",
            "javascript:void(0)",
            "relative/path",
        ).forEach { assertFalse(it, ExternalAppLink.opensOutsideWebView(it)) }
    }

    @Test
    fun `TH1664_TC7_인앱_브라우저의_앱_스킴_링크는_앱_안에서_딥링크로_연다`() {
        assertTrue(ExternalAppLink.isAppScheme("dollars://store?storeId=1"))
        assertTrue(ExternalAppLink.isAppScheme("dollars-dev://myCoupons"))
        assertFalse(ExternalAppLink.isAppScheme("https://threedollars.co.kr"))
        assertFalse(ExternalAppLink.isAppScheme("market://details?id=com.kakao.talk"))
    }
}
