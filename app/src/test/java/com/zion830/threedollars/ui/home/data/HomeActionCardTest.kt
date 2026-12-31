package com.zion830.threedollars.ui.home.data

import com.naver.maps.geometry.LatLng
import com.threedollar.common.sdui.model.element.SDButtonModel
import com.threedollar.common.sdui.model.element.SDCustomActionModel
import com.threedollar.common.sdui.model.element.SDCustomActionType
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeActionCardTest {

    private val alertCard = actionCard("NEW_STORE_ALERT", SDCustomActionType.HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT)
    private val reportCard = actionCard("STORE_REPORT", SDCustomActionType.HOME_LIST_SECTION_OPEN_STORE_CREATE)
    private val emptyCard = SDHomeSectionItemModel.EmptyCard(HomeListCardModel.EmptyCard(type = "EMPTY_CARD", cardId = "EMPTY"))
    private val listLocation = HomeCurationRequestLocation(
        mapLatitude = 37.4979,
        mapLongitude = 127.0276,
        deviceLatitude = 35.0,
        deviceLongitude = 128.0,
    )

    @Test
    fun `TH1782_TC28_알림_카드는_기기가_아닌_목록_조회_지도_위치로_모달을_연다`() {
        assertEquals(
            HomeActionCardEvent.OpenInterestAreaAlert(LatLng(37.4979, 127.0276)),
            HomeActionCardEvent.from(SDCustomActionType.HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT, listLocation),
        )
    }

    @Test
    fun `TH1782_TC29_제보_카드는_제보_화면을_열고_모르는_동작은_무시한다`() {
        assertEquals(
            HomeActionCardEvent.OpenStoreCreate,
            HomeActionCardEvent.from(SDCustomActionType.HOME_LIST_SECTION_OPEN_STORE_CREATE, listLocation = null),
        )
        assertNull(HomeActionCardEvent.from(actionType = null, listLocation = listLocation))
        assertNull(HomeActionCardEvent.from(SDCustomActionType.STORE_EDIT_SECTION_UPDATE, listLocation))
    }

    @Test
    fun `TH1782_TC30_저장하면_알림_카드만_목록에서_뺀다`() {
        assertEquals(
            listOf(emptyCard, reportCard),
            listOf(emptyCard, alertCard, reportCard).withoutInterestAreaAlertCard(),
        )
    }

    @Test
    fun `TH1782_TC31_카드가_이어지면_사이만_12이고_목록_끝에는_구분선이_없다`() {
        val items = listOf(emptyCard, alertCard, reportCard)

        assertEquals(HomeActionCardPlacement(16, 12, showsDivider = false), HomeActionCardPlacement.of(items, 1))
        assertEquals(HomeActionCardPlacement(0, 16, showsDivider = false), HomeActionCardPlacement.of(items, 2))
    }

    @Test
    fun `TH1782_TC32_다른_카드가_뒤에_오면_구분선을_보여준다`() {
        val items = listOf(alertCard, emptyCard)

        assertEquals(HomeActionCardPlacement(16, 16, showsDivider = true), HomeActionCardPlacement.of(items, 0))
    }

    private fun actionCard(cardId: String, actionType: SDCustomActionType) = SDHomeSectionItemModel.ActionCard(
        cardId = cardId,
        image = null,
        title = null,
        description = null,
        button = SDButtonModel(customAction = SDCustomActionModel(actionType = actionType, extraParams = null)),
        style = null,
    )
}
