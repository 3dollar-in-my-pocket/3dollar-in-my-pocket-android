package com.zion830.threedollars.ui.storeDetail.sdui

import com.threedollar.common.sdui.model.section.SDStoreMarginSectionModel
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.IMAGE_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.INFO_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.PREVIEW_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.REVIEW_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.sections
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreSectionFragment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StoreSectionFragmentTest {

    @Test
    fun `TH1226_TC18_stores딥링크에서_가게id와_fragment를_읽는다`() {
        val schemeLink = "dollars-dev://stores/120145#review"
        val relativeLink = "/stores/120145#INFO"

        val fromScheme = StoreSectionFragment.parseLink(schemeLink)
        val fromRelative = StoreSectionFragment.parseLink(relativeLink)

        assertEquals(StoreSectionFragment.Link("120145", "review"), fromScheme)
        assertEquals(StoreSectionFragment.Link("120145", "INFO"), fromRelative)
    }

    @Test
    fun `TH1226_TC18_review_fragment는_리뷰섹션_위치로_해석된다`() {
        val fragment = "review"

        val index = StoreSectionFragment.resolveIndex(sections, fragment)

        assertEquals(REVIEW_INDEX, index)
    }

    @Test
    fun `TH1226_TC9_탭링크의_별칭fragment를_섹션위치로_해석한다`() {
        val aliases = mapOf("home" to PREVIEW_INDEX, "preview" to PREVIEW_INDEX, "info" to INFO_INDEX, "images" to IMAGE_INDEX, "reviews" to REVIEW_INDEX)

        val resolved = aliases.keys.associateWith { StoreSectionFragment.resolveIndex(sections, it) }

        assertEquals(aliases, resolved)
    }

    @Test
    fun `TH1226_TC9_sectionId가_일치하면_타입별칭보다_우선한다`() {
        val withCustomId = sections + SDStoreMarginSectionModel(sectionId = "images", height = 8, style = null)

        val index = StoreSectionFragment.resolveIndex(withCustomId, "images")

        assertEquals(withCustomId.lastIndex, index)
    }

    @Test
    fun `모르는_fragment나_가게상세가_아닌_링크는_null이다`() {
        assertNull(StoreSectionFragment.resolveIndex(sections, "unknown-fragment"))
        assertNull(StoreSectionFragment.parseLink("/reviewList?storeId=1"))
        assertNull(StoreSectionFragment.parseLink("dollars://stores/abc#review"))
    }
}
