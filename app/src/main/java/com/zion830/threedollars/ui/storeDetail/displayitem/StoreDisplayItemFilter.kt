package com.zion830.threedollars.ui.storeDetail.displayitem

import com.threedollar.domain.store.model.StoreDisplayItemModel
import com.threedollar.domain.store.model.StoreDisplayItemType

object StoreDisplayItemFilter {
    fun eligible(items: List<StoreDisplayItemModel>, viewCount: Int): List<StoreDisplayItemModel> =
        items.filter { item ->
            item.isVisible &&
                item.itemType != StoreDisplayItemType.UNKNOWN &&
                (item.trigger?.conditions?.sessionViewCountRange?.contains(viewCount) ?: true)
        }
}
