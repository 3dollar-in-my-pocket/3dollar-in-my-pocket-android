package com.zion830.threedollars.ui.home.data

import com.naver.maps.geometry.LatLng

internal data class HomeStoreLandingRequest(
    val storeId: Long,
    val expanded: Boolean,
) {
    companion object {
        private const val VIEW_EXPANDED = "expanded"

        fun from(storeId: String?, view: String?, isExternal: Boolean): HomeStoreLandingRequest? {
            if (!isExternal && view.isNullOrBlank()) return null
            val id = storeId?.toLongOrNull()?.takeIf { it > 0L } ?: return null
            return HomeStoreLandingRequest(storeId = id, expanded = view == VIEW_EXPANDED)
        }
    }
}

internal data class HomeStoreLanding(
    val storeId: Long,
    val location: LatLng,
    val expanded: Boolean,
    val refetchesAroundStores: Boolean = true,
)
