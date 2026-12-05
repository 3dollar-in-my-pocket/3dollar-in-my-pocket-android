package com.zion830.threedollars.ui.home.data

import com.zion830.threedollars.utils.NaverMapUtils.DEFAULT_DISTANCE_M

data class HomeCurationQuerySnapshot(
    val location: HomeCurationRequestLocation,
    val revision: Long,
)

object HomeCurationQueryPolicy {
    fun maxDistanceM(currentDistanceM: Double): Double? =
        currentDistanceM.takeIf { it > 0.0 && it != DEFAULT_DISTANCE_M }

    fun commit(
        previous: HomeCurationQuerySnapshot?,
        location: HomeCurationRequestLocation,
        refresh: Boolean,
    ): HomeCurationQuerySnapshot {
        if (previous != null && !refresh) return previous
        return HomeCurationQuerySnapshot(location, revision = (previous?.revision ?: 0L) + 1L)
    }

    fun canReuse(
        state: HomeCurationUiState,
        snapshot: HomeCurationQuerySnapshot,
        requestedRevision: Long?,
        tabId: String,
    ): Boolean = requestedRevision == snapshot.revision &&
        state.requestLocation == snapshot.location &&
        state.sectionTabId == tabId &&
        (state.isLoading || (state.section != null && state.errorMessage == null))
}
