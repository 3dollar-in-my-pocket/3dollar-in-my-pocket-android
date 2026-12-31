package com.threedollar.domain.interestarea.model

data class InterestAreaModel(
    val interestAreaId: String,
    val name: String?,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int,
    val storeTarget: StoreInterestTarget?,
) {
    fun toDraft(): InterestAreaDraft = InterestAreaDraft(
        name = name,
        latitude = latitude,
        longitude = longitude,
        radiusMeters = radiusMeters,
        categoryIds = storeTarget?.categoryIds.orEmpty(),
    )
}

data class StoreInterestTarget(val categoryIds: List<String>) {
    val isAllCategories: Boolean
        get() = categoryIds.isEmpty()
}

data class InterestAreaDraft(
    val name: String?,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int,
    val categoryIds: List<String>,
)

data class InterestAreaPageModel(
    val areas: List<InterestAreaModel>,
    val nextCursor: String?,
) {
    val hasMore: Boolean
        get() = nextCursor != null
}
