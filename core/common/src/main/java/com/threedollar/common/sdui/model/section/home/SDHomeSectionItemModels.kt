package com.threedollar.common.sdui.model.section.home

import com.threedollar.common.sdui.model.component.SDAdCardModel
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.component.SDCardModel
import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDChipModel
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDTextModel
import com.threedollar.common.serverdriven.model.HomeListCardModel

/**
 * 홈 바텀시트 세 탭(주변 가게·요즘 뜨는·동네 소식)이 함께 쓰는 서버 모듈.
 * 서버는 어느 탭에든 아무 모듈이나 내려줄 수 있으므로, 세 탭 목록은 모두 이 타입 하나로 들고 같은 렌더러로 그린다.
 * 새 모듈은 여기, `HomeSectionItemMapper`, 앱의 `HomeSectionItems` 세 곳에만 추가한다.
 */
sealed interface SDHomeSectionItemModel {
    /** 한 목록 안에서 겹치지 않는 키. LazyColumn key 와 노출 추적에 쓴다. */
    val key: String

    data class BasicCard(val card: HomeListCardModel.BasicCard) : SDHomeSectionItemModel {
        override val key: String get() = "card:${card.cardId}"
    }

    data class EmptyCard(val card: HomeListCardModel.EmptyCard) : SDHomeSectionItemModel {
        override val key: String get() = "empty:${card.cardId}"
    }

    data class AdMob(val card: SDAdMobCardModel) : SDHomeSectionItemModel {
        override val key: String get() = "admob:${card.cardId}"
    }

    data class AdCard(val card: SDAdCardModel) : SDHomeSectionItemModel {
        override val key: String get() = "ad:${card.cardId}"
    }

    data class Carousel(
        val carouselId: String,
        val header: SDHeaderModel?,
        val defaultCategoryId: String,
        val categoryFilters: List<SDHomeCurationCategoryFilterModel>,
        val cards: List<SDCardModel> = emptyList(),
        val impressionLog: SDLogModel? = null,
    ) : SDHomeSectionItemModel {
        override val key: String get() = "carousel:$carouselId"
    }

    data class ContentCard(
        val cardId: String,
        val badge: SDChipModel?,
        val trailingText: SDTextModel?,
        val summary: SDHomeNewsSummaryModel?,
        val bodyBlocks: List<SDHomeNewsBodyBlockModel> = emptyList(),
        val link: SDLink?,
        val clickLog: SDLogModel? = null,
        val impressionLog: SDLogModel? = null,
    ) : SDHomeSectionItemModel {
        override val key: String get() = "content:$cardId"
    }
}

fun List<SDHomeSectionItemModel>.basicCards(): List<HomeListCardModel.BasicCard> =
    mapNotNull { (it as? SDHomeSectionItemModel.BasicCard)?.card }

fun List<SDHomeSectionItemModel>.carousels(): List<SDHomeSectionItemModel.Carousel> =
    filterIsInstance<SDHomeSectionItemModel.Carousel>()
