package com.zion830.threedollars.ui.interestarea.model

import androidx.compose.runtime.Immutable
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.model.InterestAreaPageModel

@Immutable
data class InterestAreaListUiState(
    val areas: List<InterestAreaModel> = emptyList(),
    val nextCursor: String? = null,
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val hasLoadFailed: Boolean = false,
    val deletingAreaIds: Set<String> = emptySet(),
) {
    val hasMore: Boolean
        get() = nextCursor != null

    val canLoadMore: Boolean
        get() = hasLoaded && hasMore && !isLoading && !hasLoadFailed

    val isEmpty: Boolean
        get() = hasLoaded && areas.isEmpty() && !hasMore

    fun loading(): InterestAreaListUiState = copy(isLoading = true, hasLoadFailed = false)

    fun loadFailed(): InterestAreaListUiState = copy(isLoading = false, hasLoadFailed = true)

    fun appendPage(page: InterestAreaPageModel): InterestAreaListUiState = copy(
        areas = (areas + page.areas).distinctBy { it.interestAreaId },
        nextCursor = page.nextCursor,
        isLoading = false,
        hasLoaded = true,
        hasLoadFailed = false,
    )

    fun deleting(interestAreaId: String): InterestAreaListUiState =
        copy(deletingAreaIds = deletingAreaIds + interestAreaId)

    fun deleteFailed(interestAreaId: String): InterestAreaListUiState =
        copy(deletingAreaIds = deletingAreaIds - interestAreaId)

    fun removed(interestAreaId: String): InterestAreaListUiState = copy(
        areas = areas.filterNot { it.interestAreaId == interestAreaId },
        deletingAreaIds = deletingAreaIds - interestAreaId,
    )

    fun applied(outcome: InterestAreaSaveOutcome): InterestAreaListUiState = when (outcome) {
        is InterestAreaSaveOutcome.Saved -> saved(outcome.area).let { state ->
            outcome.removedAreaId?.let(state::removed) ?: state
        }
        is InterestAreaSaveOutcome.Failed -> outcome.removedAreaId?.let { removedId ->
            outcome.restoredArea?.let { replaced(removedId, it) } ?: removed(removedId)
        } ?: this
    }

    private fun saved(area: InterestAreaModel): InterestAreaListUiState =
        if (areas.any { it.interestAreaId == area.interestAreaId }) {
            replaced(area.interestAreaId, area)
        } else {
            copy(areas = listOf(area) + areas)
        }

    private fun replaced(interestAreaId: String, area: InterestAreaModel): InterestAreaListUiState =
        copy(areas = areas.map { if (it.interestAreaId == interestAreaId) area else it })
}

sealed interface InterestAreaListIntent {
    data object OnInit : InterestAreaListIntent
    data object OnLoadNextPage : InterestAreaListIntent
    data object OnRetryClick : InterestAreaListIntent
    data class OnDeleteClick(val area: InterestAreaModel) : InterestAreaListIntent
    data class OnSaveFinished(val outcome: InterestAreaSaveOutcome) : InterestAreaListIntent
}

sealed interface InterestAreaListEffect {
    data class ShowError(val error: Throwable) : InterestAreaListEffect
}
