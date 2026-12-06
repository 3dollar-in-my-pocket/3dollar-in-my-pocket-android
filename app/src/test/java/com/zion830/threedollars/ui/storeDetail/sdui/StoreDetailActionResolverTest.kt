package com.zion830.threedollars.ui.storeDetail.sdui

import com.threedollar.common.sdui.model.component.SDAdCardModel
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDCustomActionModel
import com.threedollar.common.sdui.model.element.SDCustomActionType
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLinkType
import com.threedollar.common.sdui.model.element.toActionEvent
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.INFO_INDEX
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.STORE_ID
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.appLink
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.customAction
import com.zion830.threedollars.ui.storeDetail.sdui.StoreDetailSduiFixtures.sections
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailActionResolver
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailActionResolver.Resolution
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreDetailActionResolverTest {

    private val context = StoreDetailActionResolver.Context(
        storeId = STORE_ID,
        isBossStore = false,
        storeName = "호떡집",
        sections = sections,
    )

    private fun resolve(event: SDActionEvent, context: StoreDetailActionResolver.Context = this.context) =
        StoreDetailActionResolver.resolve(event, context)

    private fun customEvent(type: SDCustomActionType?, vararg params: Pair<String, Any?>) =
        SDActionEvent(customAction = customAction(type, *params))

    @Test
    fun `TH1226_TC12_공유는_서버가_내려준_URL로_공유시트를_연다`() {
        val event = customEvent(
            SDCustomActionType.STORE_PREVIEW_SECTION_SHARE,
            SDCustomActionModel.STORE_ID to STORE_ID,
            SDCustomActionModel.URL to "https://link.threedollars.co.kr/stores/118",
        )

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.Share("https://link.threedollars.co.kr/stores/118")), resolution)
    }

    @Test
    fun `TH1226_TC9_같은가게의_탭링크는_해당섹션으로_스크롤한다`() {
        val event = SDActionEvent(link = appLink("/stores/$STORE_ID#INFO"))

        val resolution = resolve(event)

        assertEquals(Resolution.ScrollTo(INFO_INDEX), resolution)
    }

    @Test
    fun `TH1226_TC19_같은가게의_reviewList링크는_상세를_새로띄우지않고_리뷰목록으로_간다`() {
        val event = SDActionEvent(link = appLink("/reviewList?storeType=USER_STORE&storeId=$STORE_ID"))
        val otherStore = SDActionEvent(link = appLink("/reviewList?storeType=USER_STORE&storeId=999"))

        val sameStore = resolve(event)
        val fromOtherStore = resolve(otherStore)

        assertEquals(Resolution.Navigate(StoreDetailDestination.ReviewList(STORE_ID)), sameStore)
        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(otherStore.link!!)), fromOtherStore)
    }

    @Test
    fun `TH197_TC2_같은가게의_postList링크는_상세를_새로띄우지않고_소식목록만_연다`() {
        val sameStore = SDActionEvent(link = appLink("/postList?storeId=$STORE_ID"))
        val otherStore = SDActionEvent(link = appLink("/postList?storeId=999"))

        val fromSameStore = resolve(sameStore)
        val fromOtherStore = resolve(otherStore)

        assertEquals(Resolution.Navigate(StoreDetailDestination.PostList(STORE_ID)), fromSameStore)
        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(otherStore.link!!)), fromOtherStore)
    }

    @Test
    fun `TH1372_리뷰작성은_가게타입과_상관없이_같은_작성화면으로_간다`() {
        val event = customEvent(SDCustomActionType.STORE_REVIEW_SECTION_REVIEW_WRITE, SDCustomActionModel.STORE_ID to STORE_ID)

        val userStore = resolve(event)
        val bossStore = resolve(event, context.copy(isBossStore = true))

        assertEquals(Resolution.Navigate(StoreDetailDestination.WriteReview(STORE_ID)), userStore)
        assertEquals(Resolution.Navigate(StoreDetailDestination.WriteReview(STORE_ID)), bossStore)
    }

    @Test
    fun `TH1422_TC16_리뷰작성액션에_가게명이있으면_작성시트에_가게명을_넘긴다`() {
        val event = customEvent(
            SDCustomActionType.STORE_PREVIEW_SECTION_REVIEW_WRITE,
            SDCustomActionModel.STORE_ID to STORE_ID,
            SDCustomActionModel.STORE_NAME to "강남역 주변 가게",
        )

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.WriteReview(STORE_ID, "강남역 주변 가게")), resolution)
    }

    @Test
    fun `TH1226_TC14_가게신고는_신고다이얼로그를_연다`() {
        val event = customEvent(SDCustomActionType.STORE_EDIT_SECTION_REPORT, SDCustomActionModel.STORE_ID to STORE_ID)

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.ReportStore(STORE_ID)), resolution)
    }

    @Test
    fun `길안내는_숫자로_온_좌표와_가게명으로_지도앱선택을_연다`() {
        val event = customEvent(
            SDCustomActionType.STORE_PREVIEW_SECTION_NAVIGATION,
            SDCustomActionModel.LATITUDE to 37.4979,
            SDCustomActionModel.LONGITUDE to 127.0276,
            SDCustomActionModel.STORE_NAME to "호떡집",
        )

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.Directions(37.4979, 127.0276, "호떡집")), resolution)
    }

    @Test
    fun `지도크게보기는_EDIT섹션의_가게위치를_쓴다`() {
        val event = customEvent(SDCustomActionType.STORE_EDIT_SECTION_MAP_ENLARGE)

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.MapEnlarge(37.4979, 127.0276, "호떡집")), resolution)
    }

    @Test
    fun `TH1383_가게사진_탭은_삭제가능한_가게사진_뷰어를_탭한사진_위치로_연다`() {
        val event = customEvent(
            SDCustomActionType.STORE_IMAGE_SECTION_IMAGE_ENLARGE,
            SDCustomActionModel.IMAGE_ID to "1",
            SDCustomActionModel.IMAGE_URL to "https://image/b.png",
        )

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.StorePhotos(STORE_ID, startIndex = 1)), resolution)
    }

    @Test
    fun `리뷰와_소식_좋아요는_스티커를_등록하고_취소는_스티커를_비운다`() {
        val addReviewLike = customEvent(SDCustomActionType.STORE_REVIEW_SECTION_ADD_LIKE, SDCustomActionModel.REVIEW_ID to "10", SDCustomActionModel.STICKER_ID to "LIKE")
        val cancelPostLike = customEvent(SDCustomActionType.STORE_POST_SECTION_CANCEL_LIKE, SDCustomActionModel.POST_ID to "79")
        val unknownPostLike = customEvent(null, SDCustomActionModel.POST_ID to "79")

        val addReview = resolve(addReviewLike)
        val cancelPost = resolve(cancelPostLike)
        val unknownPost = resolve(unknownPostLike)

        assertEquals(Resolution.LikeReview(STORE_ID, "10", "LIKE"), addReview)
        assertEquals(Resolution.LikePost(STORE_ID, "79", null), cancelPost)
        assertEquals(Resolution.LikePost(STORE_ID, "79", StoreDetailActionResolver.DEFAULT_STICKER_ID), unknownPost)
    }

    @Test
    fun `쿠폰발급은_바로_발급하고_쿠폰사용은_확인알럿을_먼저_띄운다`() {
        val issue = customEvent(SDCustomActionType.STORE_COUPON_SECTION_COUPON_ISSUE, SDCustomActionModel.COUPON_ID to "881960829125365760")
        val use = customEvent(SDCustomActionType.STORE_COUPON_SECTION_COUPON_USE, SDCustomActionModel.COUPON_ISSUED_KEY to "issued-key")

        val issueResolution = resolve(issue)
        val useResolution = resolve(use)

        assertEquals(Resolution.IssueCoupon(STORE_ID, "881960829125365760"), issueResolution)
        assertEquals(Resolution.Navigate(StoreDetailDestination.ConfirmUseCoupon("issued-key")), useResolution)
    }

    @Test
    fun `리뷰삭제는_확인알럿을_띄우고_리뷰신고는_신고사유를_먼저_조회한다`() {
        val delete = customEvent(SDCustomActionType.STORE_REVIEW_SECTION_DELETE, SDCustomActionModel.REVIEW_ID to "10")
        val report = customEvent(SDCustomActionType.STORE_REVIEW_SECTION_REPORT, SDCustomActionModel.REVIEW_ID to "10")

        val deleteResolution = resolve(delete)
        val reportResolution = resolve(report)

        assertEquals(Resolution.Navigate(StoreDetailDestination.ConfirmDeleteReview("10")), deleteResolution)
        assertEquals(Resolution.ReportReview(STORE_ID, 10L), reportResolution)
    }

    @Test
    fun `TH1375_방문인증링크는_가게id로_방문인증을_연다`() {
        val event = SDActionEvent(link = appLink("/visit?storeId=$STORE_ID"))

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.Visit(STORE_ID)), resolution)
    }

    @Test
    fun `웹링크와_다른화면_앱링크는_공통링크처리로_넘긴다`() {
        val web = SDActionEvent(link = SDLink(type = SDLinkType.WEB, link = "https://instagram.com/store"))
        val contributors = SDActionEvent(link = appLink("/store-contributors?storeId=$STORE_ID"))

        val webResolution = resolve(web)
        val contributorsResolution = resolve(contributors)

        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(web.link!!)), webResolution)
        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(contributors.link!!)), contributorsResolution)
    }

    @Test
    fun `필수파라미터가_빠진_액션은_무시한다`() {
        val shareWithoutUrl = customEvent(SDCustomActionType.STORE_PREVIEW_SECTION_SHARE)

        val resolution = resolve(shareWithoutUrl)

        assertEquals(Resolution.Ignore, resolution)
    }

    @Test
    fun `계좌복사는_계좌문구가_있을때만_복사하고_다른_파라미터는_복사하지_않는다`() {
        val withAccount = customEvent(
            SDCustomActionType.STORE_INFO_V2_SECTION_COPY_ACCOUNT_HOLDER,
            SDCustomActionModel.STORE_ID to STORE_ID,
            SDCustomActionModel.ACCOUNT_NUMBER to "카카오뱅크 3333-01-1234567",
        )
        val withoutAccount = customEvent(SDCustomActionType.STORE_INFO_V2_SECTION_COPY_ACCOUNT_HOLDER, SDCustomActionModel.STORE_ID to STORE_ID)

        val copy = resolve(withAccount)
        val ignored = resolve(withoutAccount)

        assertEquals(Resolution.Navigate(StoreDetailDestination.CopyText("카카오뱅크 3333-01-1234567")), copy)
        assertEquals(Resolution.Ignore, ignored)
    }

    @Test
    fun `TH1529_TC8_WEB링크_광고카드를_탭하면_클릭로그를_싣고_링크페이지를_연다`() {
        val link = SDLink(type = SDLinkType.WEB, link = "https://web.threedollars.co.kr/")
        val card = SDAdCardModel(cardId = "AD:108", link = link, clickLog = adClickLog)

        val event = card.toActionEvent()
        val resolution = resolve(event)

        assertEquals(adClickLog, event.clickLog)
        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(link)), resolution)
    }

    @Test
    fun `TH1529_TC9_APP_SCHEME링크_광고카드를_탭하면_앱내_화면으로_이동한다`() {
        val link = SDLink(type = SDLinkType.APP_SCHEME, link = "dollars-dev://store?storeId=12806246&storeType=USER_STORE")
        val card = SDAdCardModel(cardId = "AD:108", link = link, clickLog = adClickLog)

        val resolution = resolve(card.toActionEvent())

        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenLink(link)), resolution)
    }

    @Test
    fun `TH1529_TC14_링크없는_광고카드를_탭하면_이동없이_클릭로그만_남는다`() {
        val card = SDAdCardModel(cardId = "AD:108", link = null, clickLog = adClickLog)

        val event = card.toActionEvent()
        val resolution = resolve(event)

        assertEquals(adClickLog, event.clickLog)
        assertEquals(Resolution.Ignore, resolution)
    }

    private val adClickLog = SDLogModel(eventType = "CLICK", screenName = "store_detail", objectType = "card", objectId = "advertisement")

    @Test
    fun `TH1664_TC8_앱이_만든_외부_링크는_인앱_브라우저가_아니라_외부로_연다`() {
        val event = SDActionEvent(externalUrl = "https://www.threads.com/@store/post/1")

        val resolution = resolve(event)

        assertEquals(Resolution.Navigate(StoreDetailDestination.OpenExternal("https://www.threads.com/@store/post/1")), resolution)
    }
}
