package com.zion830.threedollars.ui.interestarea.viewModel

import com.threedollar.common.base.UdfViewModel
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.repository.InterestAreaRepository
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class InterestAreaListViewModel @Inject constructor(
    private val interestAreaRepository: InterestAreaRepository,
) : UdfViewModel<InterestAreaListIntent, InterestAreaListUiState, InterestAreaListEffect>() {

    private val stateStore = MutableStateFlow(InterestAreaListUiState())
    override val state: StateFlow<InterestAreaListUiState> = stateStore.asStateFlow()

    private val _effect = Channel<InterestAreaListEffect>(Channel.BUFFERED)
    override val effect: Flow<InterestAreaListEffect> = _effect.receiveAsFlow()

    override fun dispatch(intent: InterestAreaListIntent) {
        when (intent) {
            InterestAreaListIntent.OnInit -> if (!stateStore.value.hasLoaded) loadPage()
            InterestAreaListIntent.OnLoadNextPage -> if (stateStore.value.canLoadMore) loadPage()
            InterestAreaListIntent.OnRetryClick -> loadPage()
            is InterestAreaListIntent.OnDeleteClick -> delete(intent.area)
            is InterestAreaListIntent.OnSaveFinished -> stateStore.update { it.applied(intent.outcome) }
        }
    }

    private fun loadPage() {
        if (stateStore.value.isLoading) return
        stateStore.update { it.loading() }
        launch {
            interestAreaRepository.getInterestAreas(cursor = stateStore.value.nextCursor)
                .onSuccess { page -> stateStore.update { it.appendPage(page) } }
                .onFailure { error ->
                    stateStore.update { it.loadFailed() }
                    _effect.send(InterestAreaListEffect.ShowError(error))
                }
        }
    }

    private fun delete(area: InterestAreaModel) {
        if (area.interestAreaId in stateStore.value.deletingAreaIds) return
        stateStore.update { it.deleting(area.interestAreaId) }
        launch {
            interestAreaRepository.deleteInterestArea(area.interestAreaId)
                .onSuccess { stateStore.update { it.removed(area.interestAreaId) } }
                .onFailure { error ->
                    stateStore.update { it.deleteFailed(area.interestAreaId) }
                    _effect.send(InterestAreaListEffect.ShowError(error))
                }
        }
    }
}
