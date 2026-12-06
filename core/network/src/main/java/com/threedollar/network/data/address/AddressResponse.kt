package com.threedollar.network.data.address

import com.google.gson.annotations.SerializedName
import com.threedollar.network.data.store.Cursor

data class AddressResponse(
    @SerializedName("fullAddress")
    val fullAddress: String? = null,
)

data class AddressKeywordSearchListResponse(
    @SerializedName("contents")
    val contents: List<AddressKeywordSearchResponse>? = null,
    @SerializedName("cursor")
    val cursor: Cursor? = null,
)

data class AddressKeywordSearchResponse(
    @SerializedName("placeName")
    val placeName: String? = null,
    @SerializedName("roadAddress")
    val roadAddress: String? = null,
    @SerializedName("jibunAddress")
    val jibunAddress: String? = null,
    @SerializedName("location")
    val location: AddressLocationResponse? = null,
)

data class AddressLocationResponse(
    @SerializedName("latitude")
    val latitude: Double? = null,
    @SerializedName("longitude")
    val longitude: Double? = null,
)
