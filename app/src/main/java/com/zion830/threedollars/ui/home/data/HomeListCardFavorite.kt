package com.zion830.threedollars.ui.home.data

import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardStoreInfoModel
import com.threedollar.common.R as CommonR

internal object HomeListCardFavorite {

    fun withFavorite(
        cards: List<SDHomeSectionItemModel>,
        storeId: String,
        isFavorite: Boolean,
    ): List<SDHomeSectionItemModel> {
        return cards.map { item ->
            val basic = item as? SDHomeSectionItemModel.BasicCard
            val storeInfo = basic?.card?.storeInfo
            if (storeInfo == null || storeInfo.storeId != storeId || storeInfo.isSubscriber == isFavorite) {
                item
            } else {
                basic.copy(card = basic.card.copy(storeInfo = storeInfo.copy(isSubscriber = isFavorite)))
            }
        }
    }

    fun clickLogParams(storeInfo: HomeListCardStoreInfoModel): Map<ParameterName, String> {
        return buildMap {
            put(ParameterName.STORE_ID, storeInfo.storeId)
            storeInfo.storeType?.let { put(ParameterName.STORE_TYPE, it) }
            put(ParameterName.VALUE, if (storeInfo.isSubscriber) "off" else "on")
        }
    }

    fun favoriteChangeOrNull(previous: StoreFavoriteState?, current: StoreFavoriteState): StoreFavoriteState? {
        if (previous == null || current.storeId.isBlank()) return null
        if (previous.storeId != current.storeId || previous.isFavorite == current.isFavorite) return null
        return current
    }

    fun toastMessageRes(isFavorite: Boolean): Int {
        return if (isFavorite) CommonR.string.store_detail_favorite_added else CommonR.string.store_detail_favorite_removed
    }
}

internal data class StoreFavoriteState(val storeId: String, val isFavorite: Boolean)

internal class HomeListFavoriteRequestGate {
    private val inFlightStoreIds = mutableSetOf<String>()

    fun tryStart(storeId: String): Boolean = inFlightStoreIds.add(storeId)

    fun finish(storeId: String) {
        inFlightStoreIds.remove(storeId)
    }
}
