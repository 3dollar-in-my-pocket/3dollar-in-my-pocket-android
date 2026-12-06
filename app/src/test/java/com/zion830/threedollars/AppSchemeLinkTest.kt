package com.zion830.threedollars

import com.zion830.threedollars.ui.splash.ui.SplashPendingLink
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSchemeLinkTest {

    @Test
    fun `TH1663_TC1_인코딩하지_않은_상대경로_browser_링크는_스킴을_붙여_browser가_호스트가_되게_한다`() {
        val link = "/browser?url=https://echo.dev.threedollars.co.kr/events/my-siblings-romance-2"

        val absolute = AppSchemeLink.toAbsolute(link)

        assertEquals("dollars://browser?url=https://echo.dev.threedollars.co.kr/events/my-siblings-romance-2", absolute)
        assertEquals("browser", absolute.substringAfter("://").substringBefore('?'))
    }

    @Test
    fun `TH1663_TC2_인코딩한_상대경로_링크도_같은_형태로_바뀐다`() {
        val link = "/browser?url=https%3A%2F%2Fecho.dev.threedollars.co.kr"

        assertEquals("dollars://browser?url=https%3A%2F%2Fecho.dev.threedollars.co.kr", AppSchemeLink.toAbsolute(link))
    }

    @Test
    fun `TH1663_TC3_스킴이_있는_링크는_그대로_둔다`() {
        val links = listOf(
            "dollars://store?storeId=527060",
            "dollars-dev://myCoupons",
            "https://link.threedollars.co.kr/store?storeId=1",
        )

        links.forEach { assertEquals(it, AppSchemeLink.toAbsolute(it)) }
    }

    @Test
    fun `TH1663_TC4_백그라운드_푸시의_상대경로_링크도_로그인뒤_열_앱링크로_남긴다`() {
        assertEquals("dollars://myCoupons", SplashPendingLink.resolve(pushLink = "/myCoupons", kakaoStoreId = null))
    }
}
