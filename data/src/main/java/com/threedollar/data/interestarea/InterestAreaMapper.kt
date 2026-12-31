package com.threedollar.data.interestarea

import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.model.InterestAreaPageModel
import com.threedollar.domain.interestarea.model.StoreInterestTarget
import com.threedollar.network.data.interestarea.InterestAreaListResponse
import com.threedollar.network.data.interestarea.InterestAreaResponse
import com.threedollar.network.request.InterestAreaSaveRequest

private const val STORE_TARGET_TYPE = "STORE"

fun InterestAreaListResponse.asModel(): InterestAreaPageModel = InterestAreaPageModel(
    areas = contents.orEmpty().mapNotNull { it.asModelOrNull() },
    nextCursor = cursor?.takeIf { it.hasMore == true }?.nextCursor,
)

fun InterestAreaResponse.asModelOrNull(): InterestAreaModel? {
    val id = interestAreaId?.takeIf { it.isNotBlank() } ?: return null
    val latitude = location?.latitude ?: return null
    val longitude = location?.longitude ?: return null
    return InterestAreaModel(
        interestAreaId = id,
        name = name?.takeIf { it.isNotBlank() },
        address = address.orEmpty(),
        latitude = latitude,
        longitude = longitude,
        radiusMeters = radiusMeters ?: 0,
        storeTarget = targets.orEmpty()
            .firstOrNull { it.type == STORE_TARGET_TYPE }
            ?.let { StoreInterestTarget(categoryIds = it.categoryIds.orEmpty()) },
    )
}

fun InterestAreaDraft.asRequest(): InterestAreaSaveRequest = InterestAreaSaveRequest(
    name = name?.takeIf { it.isNotBlank() },
    location = InterestAreaSaveRequest.Location(latitude = latitude, longitude = longitude),
    radiusMeters = radiusMeters,
    targets = listOf(InterestAreaSaveRequest.Target(type = STORE_TARGET_TYPE, categoryIds = categoryIds)),
)
