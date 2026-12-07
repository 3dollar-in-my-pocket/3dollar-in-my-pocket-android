package com.zion830.threedollars.ui.storeDetail.sdui

import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.screen.SDStoreScreenModel
import com.threedollar.common.sdui.model.section.SDSectionType
import com.threedollar.common.sdui.model.section.SDStoreCalloutSectionModel
import com.threedollar.common.sdui.model.section.SDStoreMarginSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewMoreSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewSectionModel
import com.threedollar.common.sdui.model.section.SDStoreThreadPostSectionModel
import com.threedollar.common.sdui.model.section.SDUnknownSectionModel
import com.threedollar.network.sdui.core.gson.SDUIGson
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSectionImpressions
import com.zion830.threedollars.ui.storeDetail.sdui.model.StorePreviewSections
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StorePreviewDetailSectionsTest {

    private val screen: SDStoreScreenModel by lazy {
        val json = requireNotNull(javaClass.classLoader?.getResource("sdui/StorePreviewWithDetailSections.json")).readText()
        SDUIGson.provideGson().fromJson(json, SDStoreScreenModel::class.java)
    }

    private val more = SDStorePreviewMoreSectionModel(sectionId = "PREVIEW_MORE", header = null, impressionLog = null, style = null)

    @Test
    fun `TH1666_TC1_CALLOUT이_있는_미리보기응답이면_서버순서대로_CALLOUT이_남는다`() {
        val sections = screen.sections.orEmpty().take(3)

        val previewSections = StorePreviewSections.from(sections)

        assertEquals(listOf(SDSectionType.AD_MOB, SDSectionType.CALLOUT, SDSectionType.PREVIEW), previewSections.map { it.type })
        val callout = previewSections[1] as SDStoreCalloutSectionModel
        assertTrue(callout.content?.text?.text.orEmpty().contains("직영점"))
    }

    @Test
    fun `TH1666_TC2_상세섹션타입이_오면_무시하지_않고_서버순서대로_모두_남긴다`() {
        val sections = screen.sections.orEmpty()

        val previewSections = StorePreviewSections.from(sections)

        assertTrue(sections.none { it is SDUnknownSectionModel })
        assertEquals(sections.map { it.type }, previewSections.map { it.type })
        assertTrue(
            previewSections.map { it.type }.containsAll(
                listOf(
                    SDSectionType.TAB,
                    SDSectionType.EDIT,
                    SDSectionType.POST,
                    SDSectionType.INFO_V2,
                    SDSectionType.APPEARANCE_DAY,
                    SDSectionType.IMAGE,
                    SDSectionType.VISIT,
                    SDSectionType.REVIEW,
                    SDSectionType.RELATED_STORES,
                )
            )
        )
    }

    @Test
    fun `TH1666_TC3_MARGIN은_남기고_모르는섹션과_두번째PREVIEW는_버리며_티저는_맨끝에_붙는다`() {
        val all = screen.sections.orEmpty()
        val preview = all.first { it is SDStorePreviewSectionModel }
        val callout = all.first { it is SDStoreCalloutSectionModel }
        val margin = SDStoreMarginSectionModel(sectionId = null, height = 8, style = null)

        val previewSections = StorePreviewSections.from(
            listOf(more, preview, SDUnknownSectionModel("NEW_TYPE"), margin, preview, callout)
        )

        assertEquals(
            listOf(SDSectionType.PREVIEW, SDSectionType.MARGIN, SDSectionType.CALLOUT, SDSectionType.PREVIEW_MORE),
            previewSections.map { it.type },
        )
    }

    @Test
    fun `TH1666_TC4_CALLOUT노출로그는_상세와_같은_서버값과_키규칙에_미리보기접두를_붙인다`() {
        val callout = screen.sections.orEmpty().first { it is SDStoreCalloutSectionModel }

        val previewLogs = StorePreviewSections.impressionLogs(index = 1, section = callout)
        val detailLogs = StoreDetailSectionImpressions.logs("1-CALLOUT", callout)

        assertEquals(listOf("${StorePreviewSections.IMPRESSION_KEY_PREFIX}CALLOUT"), previewLogs.map { it.first })
        assertEquals(detailLogs.map { it.second }, previewLogs.map { it.second })
        assertEquals("CALLOUT", previewLogs.single().second.extraParameters?.get("section_type"))
    }

    @Test
    fun `TH1666_TC5_스레드게시글_노출로그는_서버값이_있을때만_미리보기접두키로_만든다`() {
        val log = SDLogModel(screenName = "store_bottom_sheet", eventType = "IMPRESSION", objectType = "section", objectId = "THREADS_POST")
        val threadPost = SDStoreThreadPostSectionModel(sectionId = null, header = null, cards = null, impressionLog = log, style = null)

        val withLog = StorePreviewSections.threadPostImpressionLog(index = 3, section = threadPost)
        val withoutLog = StorePreviewSections.threadPostImpressionLog(index = 3, section = threadPost.copy(impressionLog = null))
        val notThreadPost = StorePreviewSections.threadPostImpressionLog(index = 3, section = more)

        assertEquals("${StorePreviewSections.IMPRESSION_KEY_PREFIX}3-THREADS_POST" to log, withLog)
        assertNull(withoutLog)
        assertNull(notThreadPost)
        assertTrue(StorePreviewSections.impressionLogs(index = 3, section = threadPost).isEmpty())
    }

    @Test
    fun `TH1666_TC6_섹션사이에는_16간격을_넣되_자체여백이_있는_AD_MOB_앞뒤와_맨위에는_넣지_않는다`() {
        val all = screen.sections.orEmpty()
        val adMob = all.first { it.type == SDSectionType.AD_MOB }
        val callout = all.first { it is SDStoreCalloutSectionModel }
        val preview = all.first { it is SDStorePreviewSectionModel }
        val margin = SDStoreMarginSectionModel(sectionId = null, height = 8, style = null)

        assertFalse(StorePreviewSections.hasGapBefore(previous = null, current = callout))
        assertFalse(StorePreviewSections.hasGapBefore(previous = adMob, current = callout))
        assertFalse(StorePreviewSections.hasGapBefore(previous = preview, current = adMob))
        assertTrue(StorePreviewSections.hasGapBefore(previous = callout, current = preview))
        assertTrue(StorePreviewSections.hasGapBefore(previous = preview, current = margin))
    }
}
