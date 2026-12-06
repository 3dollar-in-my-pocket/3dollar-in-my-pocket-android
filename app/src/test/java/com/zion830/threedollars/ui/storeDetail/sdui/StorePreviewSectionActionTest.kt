package com.zion830.threedollars.ui.storeDetail.sdui

import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDButtonModel
import com.threedollar.common.sdui.model.element.SDCustomActionModel
import com.threedollar.common.sdui.model.element.SDCustomActionType
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLinkType
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.toActionEvent
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.REVIEW_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.STORE_ID
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.appLink
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.customAction
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.sections
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailActionResolver
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailActionResolver.Resolution
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailDestination
import com.zion830.threedollars.ui.storeDetail.sdui.model.StorePreviewSections
import com.zion830.threedollars.ui.storeDetail.sdui.model.StorePreviewSections.SectionAction
import org.junit.Assert.assertEquals
import org.junit.Test

class StorePreviewSectionActionTest {

    private val context = StoreDetailActionResolver.Context(
        storeId = STORE_ID,
        isBossStore = false,
        storeName = "호떡집",
        sections = sections,
    )

    private val clickLog = SDLogModel(screenName = "store_bottom_sheet", eventType = "CLICK", objectType = "button", objectId = "callout_button")

    private fun sectionAction(event: SDActionEvent, context: StoreDetailActionResolver.Context = this.context) =
        StorePreviewSections.sectionAction(event, context)

    @Test
    fun `TH1666_TC7_섹션버튼에_웹링크가_있으면_상세로_펼치지않고_공통링크처리로_연다`() {
        val webLink = SDLink(type = SDLinkType.WEB, link = "https://threedollars.co.kr/event")
        val event = SDButtonModel(link = webLink, clickLog = clickLog).toActionEvent()

        val action = sectionAction(event)

        assertEquals(SectionAction.Run(Resolution.Navigate(StoreDetailDestination.OpenLink(webLink))), action)
        assertEquals(clickLog, event.clickLog)
    }

    @Test
    fun `TH1666_TC9_다른화면_앱딥링크와_서버액션은_상세와_같은_목적지로_바로_보낸다`() {
        val deepLink = appLink("/home?tab=curation")
        val visitLink = appLink("/visit?storeId=$STORE_ID")
        val writeReview = SDActionEvent(
            customAction = customAction(
                SDCustomActionType.STORE_REVIEW_SECTION_REVIEW_WRITE,
                SDCustomActionModel.STORE_ID to STORE_ID,
                SDCustomActionModel.STORE_NAME to "호떡집",
            ),
        )
        val issueCoupon = SDActionEvent(
            customAction = customAction(
                SDCustomActionType.STORE_COUPON_SECTION_COUPON_ISSUE,
                SDCustomActionModel.STORE_ID to STORE_ID,
                SDCustomActionModel.COUPON_ID to "77",
            ),
        )

        assertEquals(SectionAction.Run(Resolution.Navigate(StoreDetailDestination.OpenLink(deepLink))), sectionAction(SDActionEvent(link = deepLink)))
        assertEquals(SectionAction.Run(Resolution.Navigate(StoreDetailDestination.Visit(STORE_ID))), sectionAction(SDActionEvent(link = visitLink)))
        assertEquals(SectionAction.Run(Resolution.Navigate(StoreDetailDestination.WriteReview(STORE_ID, "호떡집"))), sectionAction(writeReview))
        assertEquals(SectionAction.Run(Resolution.IssueCoupon(STORE_ID, "77")), sectionAction(issueCoupon))
    }

    @Test
    fun `TH1666_TC10_같은가게의_섹션링크는_상세를_펼치고_그_섹션으로_스크롤한다`() {
        val event = SDActionEvent(link = appLink("/stores/$STORE_ID#REVIEW"))

        val action = sectionAction(event)

        assertEquals(SectionAction.ExpandDetail(scrollIndex = REVIEW_INDEX), action)
    }

    @Test
    fun `TH1666_TC11_서버액션이_없거나_해석할수없으면_지금처럼_상세만_펼친다`() {
        val noAction = SDButtonModel(clickLog = clickLog).toActionEvent()
        val blankLink = SDActionEvent(link = SDLink(type = SDLinkType.WEB, link = " "), clickLog = clickLog)
        val missingParam = SDActionEvent(customAction = customAction(SDCustomActionType.STORE_COUPON_SECTION_COUPON_ISSUE))
        val detailNotLoaded = context.copy(sections = emptyList())

        assertEquals(SectionAction.ExpandDetail(scrollIndex = null), sectionAction(noAction))
        assertEquals(SectionAction.ExpandDetail(scrollIndex = null), sectionAction(SDActionEvent()))
        assertEquals(SectionAction.ExpandDetail(scrollIndex = null), sectionAction(blankLink))
        assertEquals(SectionAction.ExpandDetail(scrollIndex = null), sectionAction(missingParam))
        assertEquals(
            SectionAction.ExpandDetail(scrollIndex = null),
            sectionAction(SDActionEvent(link = appLink("/stores/$STORE_ID#REVIEW")), detailNotLoaded),
        )
    }
}
