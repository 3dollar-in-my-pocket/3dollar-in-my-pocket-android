package com.threedollar.network.sdui

import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.component.SDCardModel
import com.threedollar.common.sdui.model.screen.SDStoreScreenModel
import com.threedollar.common.sdui.model.section.SDStoreAdmobSectionModel
import com.threedollar.network.sdui.core.gson.SDUIGson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SDAdMobUnitIdParsingTest {

    private val gson = SDUIGson.provideGson()

    private fun card(name: String): SDCardModel =
        gson.fromJson(requireNotNull(javaClass.classLoader?.getResource("sdui/home/$name")).readText(), SDCardModel::class.java)

    private fun storeAdMobCards(name: String): List<SDStoreAdmobSectionModel.Card> =
        gson.fromJson(requireNotNull(javaClass.classLoader?.getResource("sdui/store-v2/$name")).readText(), SDStoreScreenModel::class.java)
            .sections.orEmpty()
            .filterIsInstance<SDStoreAdmobSectionModel>()
            .flatMap { it.cards.orEmpty() }

    @Test
    fun `TH1565_TC1_요즘뜨는_애드몹카드에_adUnitId가_있으면_모델에_담긴다`() {
        val fixture = "HomeCurationAdMobCardWithUnitId.json"

        val model = card(fixture)

        assertTrue(model is SDAdMobCardModel)
        assertEquals("ca-app-pub-5385646520024289/6488454438", (model as SDAdMobCardModel).adUnitId)
    }

    @Test
    fun `TH1565_TC1_가게상세_AD_MOB섹션_카드마다_adUnitId가_담긴다`() {
        val fixture = "StoreScreenV2WithAdMobUnitId.json"

        val cards = storeAdMobCards(fixture)

        assertEquals(listOf("ADMOB:AD_MOB", "ADMOB:AD_MOB_2"), cards.map { it.cardId })
        assertTrue(cards.all { it.adUnitId == "ca-app-pub-5385646520024289/7477048617" })
    }

    @Test
    fun `TH1565_TC2_adUnitId가_없는_예전_애드몹카드는_실패없이_null이다`() {
        val fixture = "HomeCurationAdMobCard.json"

        val model = card(fixture) as SDAdMobCardModel

        assertNull(model.adUnitId)
        assertEquals(50, model.height)
    }

    @Test
    fun `TH1565_TC2_adUnitId가_없는_예전_가게상세_응답은_실패없이_null이다`() {
        val fixture = "StoreScreenV2UserStore.json"

        val cards = storeAdMobCards(fixture)

        assertTrue(cards.isNotEmpty())
        assertTrue(cards.all { it.adUnitId == null })
    }
}
