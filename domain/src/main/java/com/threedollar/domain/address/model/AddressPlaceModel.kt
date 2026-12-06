package com.threedollar.domain.address.model

data class AddressPlaceModel(
    val placeName: String,
    val roadAddress: String?,
    val jibunAddress: String?,
    val latitude: Double,
    val longitude: Double,
) {
    val displayAddress: String
        get() = roadAddress?.takeIf { it.isNotBlank() } ?: jibunAddress.orEmpty()
}

data class AddressPlacePageModel(
    val places: List<AddressPlaceModel>,
    val nextCursor: String?,
)
