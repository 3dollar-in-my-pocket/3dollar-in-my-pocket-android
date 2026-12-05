package com.zion830.threedollars.ui.storeDetail.post.model

object StorePostListDeepLink {
    fun validStoreId(storeId: String?): String? = storeId?.trim()?.takeIf { it.toLongOrNull() != null }
}
