package com.threedollar.domain.community.data

data class Neighborhoods(
    val neighborhoods: List<Neighborhood>,
) {
    data class Neighborhood(
        val description: String,
        val districts: List<District>,
        val province: String,
    ) {
        data class District(
            val description: String = "",
            val district: String = "",
        )
    }
}

data class NeighborhoodModel(
    val description: String = "",
    val districts: List<Neighborhoods.Neighborhood.District> = listOf(),
)