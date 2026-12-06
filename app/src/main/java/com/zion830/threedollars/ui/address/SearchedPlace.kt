package com.zion830.threedollars.ui.address

import com.naver.maps.geometry.LatLng

data class SearchedPlace(
    val location: LatLng,
    val placeName: String,
) {
    fun isAt(other: LatLng): Boolean = location.isSameSpotAs(other)
}
