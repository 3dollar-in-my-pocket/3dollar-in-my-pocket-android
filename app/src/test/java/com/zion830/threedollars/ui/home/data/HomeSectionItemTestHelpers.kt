package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel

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
