package com.threedollar.data.screen

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardModel
import com.threedollar.common.serverdriven.model.SDSectionModel
import com.threedollar.network.data.screen.HomeFilterScreenResponse
import com.threedollar.network.data.screen.HomeListSectionResponse
import com.threedollar.network.data.screen.StoreContributorScreenResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class SDUILogMapperTest {

    private inline fun <reified T> loadData(name: String): T {
        val json = requireNotNull(javaClass.classLoader?.getResource("screen/$name")).readText()
        val data = JsonParser.parseString(json).asJsonObject.get("data")
        return Gson().fromJson(data, T::class.java)
    }

    @Test
    fun `TH1435_TC1_홈화면_viewLog의_preset을_그대로_매핑한다`() {
        val response = loadData<HomeFilterScreenResponse>("HomeFilterScreenWithMapControl.json")

        val viewLog = response.asModel().viewLog

        assertEquals("home", viewLog?.screenName)
        assertEquals("DEFAULT", viewLog?.extraParameters?.get("preset")?.anyValue)
    }

    @Test
    fun `TH1435_TC13_빈목록의_EMPTY_CARD는_impressionLog를_가진다`() {
        val response = loadData<HomeListSectionResponse>("HomeListEmptyCard.json")

        val card = (response.asModel().cards.single() as SDHomeSectionItemModel.EmptyCard).card

        assertEquals("home", card.impressionLog?.screenName)
        assertEquals("card", card.impressionLog?.objectType)
        assertEquals("empty", card.impressionLog?.objectId)
    }

    @Test
    fun `TH1435_TC2_제보자화면_viewLog에_store_id가_담긴다`() {
        val response = loadData<StoreContributorScreenResponse>("StoreContributorScreen.json")

        val viewLog = response.asModel().viewLog

        assertEquals("store_contributors", viewLog?.screenName)
        assertEquals("139", viewLog?.extraParameters?.get("store_id")?.anyValue)
    }

    @Test
    fun `TH1435_TC16_제보자화면_수정버튼_actionBar의_clickLog를_매핑한다`() {
        val response = loadData<StoreContributorScreenResponse>("StoreContributorScreen.json")

        val clickLog = response.asModel().sections
            .filterIsInstance<SDSectionModel.ActionBarSection>()
            .single()
            .actionBar
            .clickLog

        assertEquals("store_contributors", clickLog?.screenName)
        assertEquals("button", clickLog?.objectType)
        assertEquals("edit", clickLog?.objectId)
    }
}
