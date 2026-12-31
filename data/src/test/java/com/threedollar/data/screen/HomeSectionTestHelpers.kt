package com.threedollar.data.screen

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardModel

internal fun jsonHeader(header: Any): JsonElement = Gson().toJsonTree(header)

internal val SDHomeSectionItemModel.basic: HomeListCardModel.BasicCard
    get() = (this as SDHomeSectionItemModel.BasicCard).card

internal val SDHomeSectionItemModel.adMob: SDAdMobCardModel
    get() = (this as SDHomeSectionItemModel.AdMob).card

internal val SDHomeSectionItemModel.carousel: SDHomeSectionItemModel.Carousel
    get() = this as SDHomeSectionItemModel.Carousel

internal val SDHomeSectionItemModel.serverId: String
    get() = when (this) {
        is SDHomeSectionItemModel.BasicCard -> card.cardId
        is SDHomeSectionItemModel.EmptyCard -> card.cardId
        is SDHomeSectionItemModel.AdMob -> card.cardId
        is SDHomeSectionItemModel.AdCard -> card.cardId
        is SDHomeSectionItemModel.Carousel -> carouselId
        is SDHomeSectionItemModel.ContentCard -> cardId
        is SDHomeSectionItemModel.ActionCard -> cardId
    }
