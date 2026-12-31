package com.zion830.threedollars.ui.home.data

import com.naver.maps.geometry.LatLng
import com.threedollar.common.sdui.model.element.SDCustomActionType
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel

internal sealed interface HomeActionCardEvent {
    data class OpenInterestAreaAlert(val location: LatLng) : HomeActionCardEvent

    data object OpenStoreCreate : HomeActionCardEvent

    companion object {
        fun from(actionType: SDCustomActionType?, listLocation: HomeCurationRequestLocation?): HomeActionCardEvent? =
            when (actionType) {
                SDCustomActionType.HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT -> listLocation?.let {
                    OpenInterestAreaAlert(LatLng(it.mapLatitude, it.mapLongitude))
                }
                SDCustomActionType.HOME_LIST_SECTION_OPEN_STORE_CREATE -> OpenStoreCreate
                else -> null
            }
    }
}

internal fun List<SDHomeSectionItemModel>.withoutInterestAreaAlertCard(): List<SDHomeSectionItemModel> =
    filterNot {
        it is SDHomeSectionItemModel.ActionCard &&
            it.button?.customAction?.actionType == SDCustomActionType.HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT
    }
