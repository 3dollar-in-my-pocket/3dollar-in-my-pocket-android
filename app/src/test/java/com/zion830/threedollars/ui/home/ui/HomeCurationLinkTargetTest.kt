package com.zion830.threedollars.ui.home.ui

import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLinkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeCurationLinkTargetTest {

    @Test
    fun `TH1684_TC12_앱_가게링크는_상세_대신_가게_미리보기로_연다`() {
        val target = HomeCurationLinkTarget.from(SDLink(SDLinkType.APP_SCHEME, "/store?storeId=12806182&storeType=USER_STORE"))

        assertEquals(HomeCurationLinkTarget.StorePreview(12806182L), target)
    }

    @Test
    fun `TH1684_TC12_가게id가_없는_가게링크는_링크로_연다`() {
        val target = HomeCurationLinkTarget.from(SDLink(SDLinkType.APP_SCHEME, "/store?storeType=USER_STORE"))

        assertEquals(HomeCurationLinkTarget.Link(type = "APP_SCHEME", link = "/store?storeType=USER_STORE"), target)
    }

    @Test
    fun `TH1684_TC12_웹_링크는_가게링크_형태여도_링크로_연다`() {
        val target = HomeCurationLinkTarget.from(SDLink(SDLinkType.WEB, "/store?storeId=1"))

        assertEquals(HomeCurationLinkTarget.Link(type = "WEB", link = "/store?storeId=1"), target)
    }

    @Test
    fun `TH1684_TC12_빈_링크는_무시한다`() {
        assertNull(HomeCurationLinkTarget.from(SDLink(SDLinkType.APP_SCHEME, " ")))
    }
}
