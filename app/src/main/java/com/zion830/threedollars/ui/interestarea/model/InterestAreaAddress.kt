package com.zion830.threedollars.ui.interestarea.model

object InterestAreaAddress {
    private val REGION_SUFFIXES = listOf("특별시", "광역시", "특별자치시", "특별자치도", "도", "시", "군", "구")

    fun withoutRegion(address: String): String {
        val words = address.split(" ").filter { it.isNotBlank() }
        val neighborhoodIndex = words.indexOfFirst { word -> REGION_SUFFIXES.none { word.endsWith(it) } }
        return words.drop(neighborhoodIndex.coerceAtLeast(0)).joinToString(" ")
    }

    fun isSameNeighborhood(fullAddress: String, neighborhoodAddress: String): Boolean =
        neighborhoodAddress.isNotBlank() &&
            (fullAddress == neighborhoodAddress || fullAddress.startsWith("$neighborhoodAddress "))
}
