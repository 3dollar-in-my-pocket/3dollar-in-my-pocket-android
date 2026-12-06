package com.threedollar.data.address

import com.threedollar.domain.address.model.AddressPlaceModel
import com.threedollar.domain.address.model.AddressPlacePageModel
import com.threedollar.network.data.address.AddressKeywordSearchListResponse
import com.threedollar.network.data.address.AddressKeywordSearchResponse
import com.threedollar.network.data.address.AddressResponse

fun AddressResponse.asAddressOrNull(): String? = fullAddress?.takeIf { it.isNotBlank() }

fun AddressKeywordSearchListResponse.asModel(): AddressPlacePageModel = AddressPlacePageModel(
    places = contents.orEmpty().mapNotNull { it.asModelOrNull() },
    nextCursor = cursor?.takeIf { it.hasMore == true }?.nextCursor,
)

private fun AddressKeywordSearchResponse.asModelOrNull(): AddressPlaceModel? {
    val name = placeName?.takeIf { it.isNotBlank() } ?: return null
    val coordinate = location ?: return null
    val latitude = coordinate.latitude ?: return null
    val longitude = coordinate.longitude ?: return null
    return AddressPlaceModel(
        placeName = name,
        roadAddress = roadAddress,
        jibunAddress = jibunAddress,
        latitude = latitude,
        longitude = longitude,
    )
}
