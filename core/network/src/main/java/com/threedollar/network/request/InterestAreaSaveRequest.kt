package com.threedollar.network.request

import com.google.gson.annotations.SerializedName

data class InterestAreaSaveRequest(
    @SerializedName("name")
    val name: String?,
    @SerializedName("location")
    val location: Location,
    @SerializedName("radiusMeters")
    val radiusMeters: Int,
    @SerializedName("targets")
    val targets: List<Target>,
) {
    data class Location(
        @SerializedName("latitude")
        val latitude: Double,
        @SerializedName("longitude")
        val longitude: Double,
    )

    data class Target(
        @SerializedName("type")
        val type: String,
        @SerializedName("categoryIds")
        val categoryIds: List<String>,
    )
}
