package com.threedollar.data.screen

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardModel

/** 공용 모듈 DTO 의 `header` 는 원본 JSON 이라, 테스트에서 만든 헤더 DTO 를 JSON 으로 바꿔 넣는다. */
internal fun jsonHeader(header: Any): JsonElement = Gson().toJsonTree(header)

internal val SDHomeSectionItemModel.basic: HomeListCardModel.BasicCard
    get() = (this as SDHomeSectionItemModel.BasicCard).card

internal val SDHomeSectionItemModel.adMob: SDAdMobCardModel
    get() = (this as SDHomeSectionItemModel.AdMob).card

internal val SDHomeSectionItemModel.carousel: SDHomeSectionItemModel.Carousel
    get() = this as SDHomeSectionItemModel.Carousel

/** 서버가 준 모듈 식별자 (카드는 cardId, 캐러셀은 carouselId). */
internal val SDHomeSectionItemModel.serverId: String
    get() = when (this) {
        is SDHomeSectionItemModel.BasicCard -> card.cardId
        is SDHomeSectionItemModel.EmptyCard -> card.cardId
        is SDHomeSectionItemModel.AdMob -> card.cardId
        is SDHomeSectionItemModel.AdCard -> card.cardId
        is SDHomeSectionItemModel.Carousel -> carouselId
        is SDHomeSectionItemModel.ContentCard -> cardId
    }
