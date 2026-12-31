package com.threedollar.network.data.interestarea

import com.google.gson.annotations.SerializedName
import com.threedollar.network.data.store.Cursor

data class InterestAreaListResponse(
    @SerializedName("contents")
    val contents: List<InterestAreaResponse>? = null,
    @SerializedName("cursor")
    val cursor: Cursor? = null,
)

data class InterestAreaResponse(
    @SerializedName("interestAreaId")
    val interestAreaId: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("address")
    val address: String? = null,
    @SerializedName("location")
    val location: InterestAreaLocationResponse? = null,
    @SerializedName("radiusMeters")
    val radiusMeters: Int? = null,
    @SerializedName("targets")
    val targets: List<InterestAreaTargetResponse>? = null,
)

data class InterestAreaLocationResponse(
    @SerializedName("latitude")
    val latitude: Double? = null,
    @SerializedName("longitude")
    val longitude: Double? = null,
)

data class InterestAreaTargetResponse(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("categoryIds")
    val categoryIds: List<String>? = null,
)
