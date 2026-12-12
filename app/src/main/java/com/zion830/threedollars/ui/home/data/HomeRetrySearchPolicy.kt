package com.zion830.threedollars.ui.home.data

internal object HomeRetrySearchPolicy {

    fun isAvailable(mapControlFilterValues: Map<String, Boolean>): Boolean =
        mapControlFilterValues.values.none { isFilterOn -> isFilterOn }
}
