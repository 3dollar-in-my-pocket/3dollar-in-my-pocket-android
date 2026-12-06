package com.threedollar.data.screen

import com.google.gson.Gson
import com.threedollar.common.sdui.model.component.ImagePreviewCardModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.sdui.model.section.home.carousels
import com.threedollar.network.data.screen.HomeCurationSectionResponse
import com.threedollar.network.data.screen.HomeListSectionResponse
import com.threedollar.network.data.screen.HomeNewsSectionResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSectionItemMapperTest {
    private val gson = Gson()

    private fun <T> load(name: String, type: Class<T>): T = gson.fromJson(
        requireNotNull(javaClass.classLoader?.getResource("screen/$name")).readText(),
        type,
    )

    private val allModuleIds = listOf(
        "S:12806244",
        "NEW_STORES",
        "NEWS:6b03d032fdb9ab52247e1939",
        "ADMOB:6e68aeb1-6147-4b9f-8a03-c21282c22c06",
        "AD:111",
        "EMPTY",
    )

    private val allModuleTypes = listOf(
        SDHomeSectionItemModel.BasicCard::class,
        SDHomeSectionItemModel.Carousel::class,
        SDHomeSectionItemModel.ContentCard::class,
        SDHomeSectionItemModel.AdMob::class,
        SDHomeSectionItemModel.AdCard::class,
        SDHomeSectionItemModel.EmptyCard::class,
    )

    @Test
    fun `TH1643_TC1_주변가게응답에_CAROUSEL이오면_서버순서자리에_캐러셀로_디코딩한다`() {
        val response = load("HomeListSectionWithCarousel.json", HomeListSectionResponse::class.java)

        val cards = response.asModel().cards
        val carousel = cards[3].carousel

        assertEquals(19, cards.size)
        assertEquals("NEW_STORES", carousel.carouselId)
        assertEquals("ALL", carousel.defaultCategoryId)
        assertTrue(carousel.categoryFilters.isEmpty())
        assertEquals(listOf("S:12806286", "S:12806274"), carousel.cards.map { it.cardId })
        assertTrue(carousel.cards.all { it is ImagePreviewCardModel })
        assertTrue(carousel.header?.title?.text.orEmpty().contains("새롭게 발견한 주변 가게"))
    }

    @Test
    fun `TH1643_TC2_주변가게목록에_6종모듈과_모르는type이오면_6종만_순서대로_남긴다`() {
        val response = load("HomeSectionAllModules.json", HomeListSectionResponse::class.java)

        val cards = response.asModel().cards

        assertEquals(allModuleIds, cards.map { it.serverId })
        assertEquals(allModuleTypes, cards.map { it::class })
    }

    @Test
    fun `TH1643_TC2_요즘뜨는섹션에_6종모듈과_모르는type이오면_6종만_순서대로_남긴다`() {
        val response = load("HomeSectionAllModules.json", HomeCurationSectionResponse::class.java)

        val items = response.asCurationModel().items

        assertEquals(allModuleIds, items.map { it.serverId })
        assertEquals(allModuleTypes, items.map { it::class })
    }

    @Test
    fun `TH1643_TC2_동네소식섹션에_6종모듈과_모르는type이오면_6종만_순서대로_남긴다`() {
        val response = load("HomeSectionAllModules.json", HomeNewsSectionResponse::class.java)

        val items = response.asNewsModel().items

        assertEquals(allModuleIds, items.map { it.serverId })
        assertEquals(allModuleTypes, items.map { it::class })
    }

    @Test
    fun `TH1643_TC2_id가없는_캐러셀과_소식카드는_크래시없이_건너뛴다`() {
        val json = """{"cards":[
            {"type":"CAROUSEL","cards":[]},
            {"type":"CAROUSEL","carouselId":"  ","cards":[]},
            {"type":"CONTENT_CARD"},
            {"type":"carousel","carouselId":"LOWER","cards":[]}
        ]}"""

        val cards = gson.fromJson(json, HomeListSectionResponse::class.java).asModel().cards

        assertEquals(listOf("LOWER"), cards.map { it.serverId })
    }

    @Test
    fun `TH1643_TC2_같은id의_모듈이_두번오면_처음것만_남겨_목록key가_겹치지않는다`() {
        val json = """{"items":[
            {"type":"CAROUSEL","carouselId":"NEW_STORES","cards":[]},
            {"type":"ADMOB_CARD","cardId":"ADMOB:1","height":50},
            {"type":"CAROUSEL","carouselId":"NEW_STORES","cards":[]},
            {"type":"ADMOB_CARD","cardId":"ADMOB:1","height":50}
        ]}"""

        val items = gson.fromJson(json, HomeNewsSectionResponse::class.java).asNewsModel().items

        assertEquals(listOf("carousel:NEW_STORES", "admob:ADMOB:1"), items.map { it.key })
    }

    @Test
    fun `TH1643_TC3_주변가게캐러셀의_impressionLog를_iOS와같은_키와값으로_옮긴다`() {
        val response = load("HomeListSectionWithCarousel.json", HomeListSectionResponse::class.java)

        val log = response.asModel().cards.carousels().single().impressionLog

        assertNotNull(log)
        assertEquals("IMPRESSION", log?.eventType)
        assertEquals("home", log?.screenName)
        assertEquals("carousel", log?.objectType)
        assertEquals("curation_carousel", log?.objectId)
        assertEquals("DEFAULT", log?.extraParameters?.get("tabId"))
        assertEquals("NEW_STORES", log?.extraParameters?.get("carouselId"))
    }

    @Test
    fun `TH1643_TC3_impressionLog가없는_캐러셀도_그리고_로그는_null이다`() {
        val json = """{"items":[{"type":"CAROUSEL","carouselId":"NO_LOG","cards":[]}]}"""

        val carousel = gson.fromJson(json, HomeCurationSectionResponse::class.java).asCurationModel().items.single().carousel

        assertEquals("NO_LOG", carousel.carouselId)
        assertNull(carousel.impressionLog)
    }
}
