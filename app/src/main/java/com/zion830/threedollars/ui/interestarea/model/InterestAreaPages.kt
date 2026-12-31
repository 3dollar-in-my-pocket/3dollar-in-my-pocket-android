package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.repository.InterestAreaRepository

suspend fun InterestAreaRepository.getAllInterestAreas(): Result<List<InterestAreaModel>> {
    val areas = mutableListOf<InterestAreaModel>()
    var cursor: String? = null
    do {
        val page = getInterestAreas(cursor).getOrElse { return Result.failure(it) }
        areas += page.areas
        cursor = page.nextCursor
    } while (cursor != null)
    return Result.success(areas)
}
