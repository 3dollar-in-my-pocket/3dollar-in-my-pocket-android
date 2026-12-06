package com.threedollar.common.utils

import android.content.Context
import com.threedollar.common.R

fun Context.getDistanceText(distanceM: Int): String {
    return when {
        distanceM < 1000 -> {
            "${distanceM}m"
        }
        distanceM < 10_000 -> {
            "${distanceM / 1000}km"
        }
        else -> {
            getString(R.string.more_10km)
        }
    }
}