package com.zion830.threedollars.utils

import android.location.Location
import com.naver.maps.geometry.LatLng


object NaverMapUtils {
    private val SEOUL_CENTER = LatLng(37.56, 126.97)
    val DEFAULT_LOCATION = SEOUL_CENTER
    val DEFAULT_DISTANCE_M = 100000.0 // CI 실패 확인용 주석, 곧 되돌린다
    const val LOCATION_PERMISSION_REQUEST_CODE = 1000
    private const val VIEWPORT_DIAGONAL_PER_SEARCH_DISTANCE = 3.0

    fun searchDistanceM(viewportDiagonalM: Double): Double =
        viewportDiagonalM / VIEWPORT_DIAGONAL_PER_SEARCH_DISTANCE

    fun calculateDistance(first: LatLng?, second: LatLng?): Float {
        if (first == null || second == null) {
            return 1000f
        }

        val result = FloatArray(3)
        Location.distanceBetween(
            first.latitude,
            first.longitude,
            second.latitude,
            second.longitude,
            result
        )

        return result[0]
    }
}
