package com.threedollar.common.sdui.model.section.home

import com.threedollar.common.sdui.model.component.SDAdCardModel
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.component.SDCardModel
import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDButtonModel
import com.threedollar.common.sdui.model.element.SDChipModel
import com.threedollar.common.sdui.model.element.SDImageModel
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel
import com.threedollar.common.serverdriven.model.HomeListCardModel

sealed interface SDHomeSectionItemModel {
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

    data class ActionCard(
        val cardId: String,
        val image: SDImageModel?,
        val title: SDTextModel?,
        val description: SDTextModel?,
        val button: SDButtonModel?,
        val style: SDSurfaceStyleModel?,
        val impressionLog: SDLogModel? = null,
    ) : SDHomeSectionItemModel {
        override val key: String get() = "action:$cardId"
    }
}

fun List<SDHomeSectionItemModel>.basicCards(): List<HomeListCardModel.BasicCard> =
    mapNotNull { (it as? SDHomeSectionItemModel.BasicCard)?.card }

fun List<SDHomeSectionItemModel>.carousels(): List<SDHomeSectionItemModel.Carousel> =
    filterIsInstance<SDHomeSectionItemModel.Carousel>()
