package com.threedollar.data.screen

import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.network.data.screen.HomeSectionItemResponse

/**
 * 홈 바텀시트 세 탭이 함께 쓰는 모듈 매핑. 세 섹션 응답(주변 가게·요즘 뜨는·동네 소식)이 모두 여기를 거친다.
 * 새 모듈은 이 `when` 에 한 줄 추가한다. 모르는 타입은 크래시 없이 null 로 빠진다.
 */
internal fun HomeSectionItemResponse.asHomeSectionItemOrNull(): SDHomeSectionItemModel? =
    when (type.orEmpty().uppercase()) {
        "BASIC_CARD", "BASIC" -> asHomeBasicCardOrNull()?.let(SDHomeSectionItemModel::BasicCard)
        "EMPTY_CARD" -> SDHomeSectionItemModel.EmptyCard(asHomeEmptyCard())
        "ADMOB_CARD", "AD_MOB" -> SDHomeSectionItemModel.AdMob(asHomeAdMobCard())
        "AD_CARD" -> SDHomeSectionItemModel.AdCard(asHomeAdCard())
        "CAROUSEL" -> asHomeCarouselOrNull()
        "CONTENT_CARD" -> asHomeContentCardOrNull()
        else -> if (hasBasicCardShape()) asHomeBasicCardOrNull()?.let(SDHomeSectionItemModel::BasicCard) else null
    }

/** 섹션 목록 매핑. 화면 목록이 [SDHomeSectionItemModel.key] 를 key 로 쓰므로 같은 key 는 처음 것만 남긴다. */
internal fun List<HomeSectionItemResponse>?.asHomeSectionItems(): List<SDHomeSectionItemModel> =
    orEmpty().mapNotNull { it.asHomeSectionItemOrNull() }.distinctBy { it.key }
