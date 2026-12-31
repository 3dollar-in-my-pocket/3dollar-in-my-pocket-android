package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.repository.InterestAreaRepository
import com.threedollar.network.result.ApiException

sealed interface InterestAreaSaveOutcome {
    data class Saved(
        val area: InterestAreaModel,
        val removedAreaId: String? = null,
        val removalError: Throwable? = null,
    ) : InterestAreaSaveOutcome

    data class Failed(
        val error: Throwable,
        val removedAreaId: String? = null,
        val restoredArea: InterestAreaModel? = null,
    ) : InterestAreaSaveOutcome
}

class InterestAreaSaver(private val repository: InterestAreaRepository) {

    suspend fun save(draft: InterestAreaDraft, editingArea: InterestAreaModel?): InterestAreaSaveOutcome =
        repository.saveInterestArea(draft).fold(
            onSuccess = { saved -> finish(saved, editingArea) },
            onFailure = { error ->
                if (editingArea != null && error.isMaxCountReached()) {
                    replaceAtMaxCount(draft, editingArea)
                } else {
                    InterestAreaSaveOutcome.Failed(error)
                }
            },
        )

    private suspend fun finish(saved: InterestAreaModel, editingArea: InterestAreaModel?): InterestAreaSaveOutcome {
        if (editingArea == null || editingArea.interestAreaId == saved.interestAreaId) {
            return InterestAreaSaveOutcome.Saved(saved)
        }
        val removal = repository.deleteInterestArea(editingArea.interestAreaId)
        return InterestAreaSaveOutcome.Saved(
            area = saved,
            removedAreaId = editingArea.interestAreaId.takeIf { removal.isSuccess },
            removalError = removal.exceptionOrNull(),
        )
    }

    private suspend fun replaceAtMaxCount(
        draft: InterestAreaDraft,
        editingArea: InterestAreaModel,
    ): InterestAreaSaveOutcome {
        repository.deleteInterestArea(editingArea.interestAreaId)
            .onFailure { return InterestAreaSaveOutcome.Failed(it) }
        return repository.saveInterestArea(draft).fold(
            onSuccess = { InterestAreaSaveOutcome.Saved(area = it, removedAreaId = editingArea.interestAreaId) },
            onFailure = { error ->
                InterestAreaSaveOutcome.Failed(
                    error = error,
                    removedAreaId = editingArea.interestAreaId,
                    restoredArea = repository.saveInterestArea(editingArea.toDraft()).getOrNull(),
                )
            },
        )
    }

    private fun Throwable.isMaxCountReached(): Boolean = (this as? ApiException)?.errorCode == MAX_COUNT_ERROR_CODE

    private companion object {
        const val MAX_COUNT_ERROR_CODE = "forbidden_max_interest_area_count"
    }
}
