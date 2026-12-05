package com.zion830.threedollars.ui.storeDetail.displayitem

object StoreDisplayItemRequestPolicy {
    fun shouldRequest(
        storeId: String,
        requestedStoreId: String?,
        hasContent: Boolean,
        hasLocation: Boolean,
    ): Boolean = storeId.isNotBlank() && hasContent && hasLocation && storeId != requestedStoreId
}
