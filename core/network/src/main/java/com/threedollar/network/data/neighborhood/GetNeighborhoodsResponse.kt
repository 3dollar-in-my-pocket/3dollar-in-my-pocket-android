package com.threedollar.network.data.neighborhood


import com.google.gson.annotations.SerializedName

data class GetNeighborhoodsResponse(
    @SerializedName("neighborhoods")
    val neighborhoods: List<Neighborhood>? = null
) {
    data class Neighborhood(
        @SerializedName("description")
        val description: String? = null,
        @SerializedName("districts")
        val districts: List<District>? = null,
        @SerializedName("province")
        val province: String? = null
    ) {
        data class District(
            @SerializedName("description")
            val description: String? = null,
            @SerializedName("district")
            val district: String? = null
        )
    }
}