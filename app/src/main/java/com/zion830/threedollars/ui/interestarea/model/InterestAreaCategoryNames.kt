package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.StoreInterestTarget
import com.zion830.threedollars.ui.dialog.category.StoreCategory

fun StoreInterestTarget.categoryNames(categories: List<StoreCategory>): String {
    val nameById = categories.flatMap { it.items }.associate { it.id to it.name }
    return categoryIds.mapNotNull { nameById[it] }.joinToString(", ")
}
