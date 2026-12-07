package com.threedollar.data.screen

import com.google.gson.Gson
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.network.data.screen.HomeCurationCardsResponse
import com.threedollar.network.data.screen.HomeCurationSectionResponse
import com.threedollar.network.data.screen.HomeListSectionResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAdMobUnitIdMapperTest {
    private val gson = Gson()

    private fun <T> load(name: String, type: Class<T>): T = gson.fromJson(
        requireNotNull(javaClass.classLoader?.getResource("screen/$name")).readText(),
        type,
    )

    @Test
    fun `TH1565_TC1_홈주변가게_애드몹카드의_adUnitId를_모델로_옮긴다`() {
        val response = load("HomeListSectionWithAdMobUnitId.json", HomeListSectionResponse::class.java)

        val adMob = response.asModel().cards.filterIsInstance<SDHomeSectionItemModel.AdMob>().single().card

        assertEquals("ca-app-pub-5385646520024289/3147975229", adMob.adUnitId)
        assertEquals(50, adMob.height)
    }

    @Test
    fun `TH1565_TC1_요즘뜨는_섹션_애드몹카드의_adUnitId를_모델로_옮긴다`() {
        val response = load("HomeCurationSectionWithAdMobUnitId.json", HomeCurationSectionResponse::class.java)

        val adMob = response.asCurationModel().items.filterIsInstance<SDHomeSectionItemModel.AdMob>().single()

        assertEquals("ca-app-pub-5385646520024289/6488454438", adMob.card.adUnitId)
    }

    @Test
    fun `TH1565_TC1_요즘뜨는_캐러셀카드_애드몹의_adUnitId를_모델로_옮긴다`() {
        val response = load("HomeCurationCardsWithAdMobUnitId.json", HomeCurationCardsResponse::class.java)

        val adMob = response.asCurationCardsModel().cards.filterIsInstance<SDAdMobCardModel>().single()

        assertEquals("ca-app-pub-5385646520024289/6488454438", adMob.adUnitId)
    }

    @Test
    fun `TH1565_TC2_adUnitId가_없는_예전_홈응답은_실패없이_null이다`() {
        val list = load("HomeListSectionWithAdCard.json", HomeListSectionResponse::class.java)
        val section = load("HomeCurationSectionWithAdCard.json", HomeCurationSectionResponse::class.java)
        val cards = load("HomeCurationCardsWithDevice.json", HomeCurationCardsResponse::class.java)

        val listAdMob = list.asModel().cards.filterIsInstance<SDHomeSectionItemModel.AdMob>()
        val sectionAdMob = section.asCurationModel().items.filterIsInstance<SDHomeSectionItemModel.AdMob>()
        val carouselAdMob = cards.asCurationCardsModel().cards.filterIsInstance<SDAdMobCardModel>()

        assertTrue(listAdMob.isNotEmpty() && sectionAdMob.isNotEmpty() && carouselAdMob.isNotEmpty())
        listAdMob.forEach { assertNull(it.card.adUnitId) }
        sectionAdMob.forEach { assertNull(it.card.adUnitId) }
        carouselAdMob.forEach { assertNull(it.adUnitId) }
    }
}
