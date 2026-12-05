package com.threedollar.domain.store.model

import com.threedollar.domain.home.data.store.CategoryModel

data class ExtractedStoreMenuModel(
    val name: String,
    val count: Int?,
    val price: Int?,
    val category: CategoryModel,
)
