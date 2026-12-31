package com.threedollar.data.screen

import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.network.data.screen.HomeSectionItemResponse

internal fun HomeSectionItemResponse.asHomeSectionItemOrNull(): SDHomeSectionItemModel? =
    when (type.orEmpty().uppercase()) {
        "BASIC_CARD", "BASIC" -> asHomeBasicCardOrNull()?.let(SDHomeSectionItemModel::BasicCard)
        "EMPTY_CARD" -> SDHomeSectionItemModel.EmptyCard(asHomeEmptyCard())
        "ADMOB_CARD", "AD_MOB" -> SDHomeSectionItemModel.AdMob(asHomeAdMobCard())
        "AD_CARD" -> SDHomeSectionItemModel.AdCard(asHomeAdCard())
        "CAROUSEL" -> asHomeCarouselOrNull()
        "CONTENT_CARD" -> asHomeContentCardOrNull()
        "ACTION_CARD" -> asHomeActionCardOrNull()
        else -> if (hasBasicCardShape()) asHomeBasicCardOrNull()?.let(SDHomeSectionItemModel::BasicCard) else null
    }

internal fun List<HomeSectionItemResponse>?.asHomeSectionItems(): List<SDHomeSectionItemModel> =
    orEmpty().mapNotNull { it.asHomeSectionItemOrNull() }.distinctBy { it.key }
