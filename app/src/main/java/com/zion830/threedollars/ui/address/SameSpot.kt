package com.zion830.threedollars.ui.address

import com.naver.maps.geometry.LatLng

private const val SAME_SPOT_TOLERANCE_METERS = 1.0

fun LatLng.isSameSpotAs(other: LatLng): Boolean = distanceTo(other) < SAME_SPOT_TOLERANCE_METERS
