package com.zion830.threedollars

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLinkHostTest {

    @Test
    fun `TH1696_TC2_앱_링크_도메인의_https_링크는_앱이_처리한다`() {
        assertTrue(AppLinkHost.matches("https", PROD_HOST, appLinkHost = PROD_HOST))
        assertTrue(AppLinkHost.matches("https", DEV_HOST, appLinkHost = DEV_HOST))
        assertTrue(AppLinkHost.matches("HTTPS", "APP.THREEDOLLARS.CO.KR", appLinkHost = PROD_HOST))
    }

    @Test
    fun `TH1696_TC2_빌드에_설정된_앱_링크_도메인만_받는다`() {
        val otherHost = if (BuildConfig.APP_LINK_HOST == PROD_HOST) DEV_HOST else PROD_HOST

        assertTrue(AppLinkHost.matches("https", BuildConfig.APP_LINK_HOST))
        assertFalse(AppLinkHost.matches("https", otherHost))
    }

    @Test
    fun `TH1696_TC3_다른_도메인이나_http_링크는_앱_링크로_보지_않는다`() {
        assertFalse(AppLinkHost.matches("http", PROD_HOST, appLinkHost = PROD_HOST))
        assertFalse(AppLinkHost.matches("https", "link.threedollars.co.kr", appLinkHost = PROD_HOST))
        assertFalse(AppLinkHost.matches("https", "app.threedollars.co.kr.evil.com", appLinkHost = PROD_HOST))
        assertFalse(AppLinkHost.matches("https", DEV_HOST, appLinkHost = PROD_HOST))
        assertFalse(AppLinkHost.matches(null, null, appLinkHost = PROD_HOST))
    }

    private companion object {
        const val PROD_HOST = "app.threedollars.co.kr"
        const val DEV_HOST = "app.dev.threedollars.co.kr"
    }
}
