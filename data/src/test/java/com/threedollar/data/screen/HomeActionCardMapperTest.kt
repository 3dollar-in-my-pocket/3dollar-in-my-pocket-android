package com.threedollar.data.screen

import com.google.gson.Gson
import com.threedollar.common.sdui.model.element.SDCustomActionType
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.network.data.screen.HomeListSectionResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HomeActionCardMapperTest {

    private val items = Gson().fromJson(
        requireNotNull(javaClass.classLoader?.getResource("screen/HomeListSectionWithActionCards.json")).readText(),
        HomeListSectionResponse::class.java,
    ).asModel().cards

    private val actionCards = items.filterIsInstance<SDHomeSectionItemModel.ActionCard>()

    @Test
    fun `TH1782_TC7_액션카드는_서버_순서대로_읽고_모르는_타입과_빈_id는_버린다`() {
        assertEquals(listOf("EMPTY", "NEW_STORE_ALERT", "STORE_REPORT", "FUTURE_CARD"), items.map { it.serverId })
    }

    @Test
    fun `TH1782_TC8_카드의_문구_색_이미지는_서버_값을_그대로_옮긴다`() {
        val card = actionCards.first()

        assertEquals("이 근처에 새 가게가 생기면", card.title?.text)
        assertEquals("가장 먼저 알려 드릴게요", card.description?.text)
        assertEquals("#FFEFEF", card.style?.backgroundColor)
        assertEquals("https://example.com/new_store_alert.png", card.image?.url)
        assertEquals("알림 받기", card.button?.text?.text)
        assertEquals("#FF8181", card.button?.style?.backgroundColor)
    }

    @Test
    fun `TH1782_TC9_카드_노출_로그와_버튼_클릭_로그를_옮긴다`() {
        val card = actionCards.first()

        assertNotNull(card.impressionLog)
        assertNotNull(card.button?.clickLog)
        assertEquals("new_store_alert", card.impressionLog?.objectId)
        assertEquals("new_store_alert", card.button?.clickLog?.objectId)
    }

    @Test
    fun `TH1782_TC10_설명이_없는_카드와_모르는_버튼_동작도_크래시_없이_읽는다`() {
        assertNull(actionCards[1].description)
        assertEquals(
            listOf(
                SDCustomActionType.HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT,
                SDCustomActionType.HOME_LIST_SECTION_OPEN_STORE_CREATE,
                null,
            ),
            actionCards.map { it.button?.customAction?.actionType },
        )
    }
}
