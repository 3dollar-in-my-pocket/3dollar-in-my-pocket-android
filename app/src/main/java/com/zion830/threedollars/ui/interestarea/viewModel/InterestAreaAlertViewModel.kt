package com.zion830.threedollars.ui.interestarea.viewModel

import androidx.lifecycle.viewModelScope
import com.naver.maps.geometry.LatLng
import com.threedollar.common.base.UdfViewModel
import com.threedollar.domain.address.repository.AddressRepository
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.repository.InterestAreaRepository
import com.zion830.threedollars.datasource.StoreDataSource
import com.zion830.threedollars.datasource.model.v2.response.store.toStoreCategories
import com.zion830.threedollars.ui.address.AddressLookup
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertPicker
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertUiState
import com.zion830.threedollars.ui.interestarea.model.InterestAreaSaveOutcome
import com.zion830.threedollars.ui.interestarea.model.InterestAreaSaver
import com.zion830.threedollars.ui.interestarea.model.RegisteredAreasCheck
import com.zion830.threedollars.ui.interestarea.model.getAllInterestAreas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class InterestAreaAlertViewModel @Inject constructor(
    private val interestAreaRepository: InterestAreaRepository,
    private val storeDataSource: StoreDataSource,
    addressRepository: AddressRepository,
) : UdfViewModel<InterestAreaAlertIntent, InterestAreaAlertUiState, InterestAreaAlertEffect>() {

    private val saver = InterestAreaSaver(interestAreaRepository)
    private val addressLookup = AddressLookup(addressRepository, viewModelScope)
    private val pickerAddressLookup = AddressLookup(addressRepository, viewModelScope)

    private val stateStore = MutableStateFlow(InterestAreaAlertUiState())
    override val state: StateFlow<InterestAreaAlertUiState> = stateStore.asStateFlow()

    private val _effect = Channel<InterestAreaAlertEffect>(Channel.BUFFERED)
    override val effect: Flow<InterestAreaAlertEffect> = _effect.receiveAsFlow()

    private var registeredAreasJob: Job? = null
    private var submitsWhenNotificationEnabled = false

    init {
        launch { addressLookup.label.collect { label -> stateStore.update { it.copy(addressLabel = label) } } }
        launch { pickerAddressLookup.label.collect { label -> stateStore.update { it.copy(pickerAddressLabel = label) } } }
    }

    override fun dispatch(intent: InterestAreaAlertIntent) {
        when (intent) {
            InterestAreaAlertIntent.LoadCategories -> loadCategories()
            is InterestAreaAlertIntent.OpenForRegister -> open(location = intent.location, editingArea = null)
            is InterestAreaAlertIntent.OpenForEdit ->
                open(location = LatLng(intent.area.latitude, intent.area.longitude), editingArea = intent.area)
            is InterestAreaAlertIntent.OnDeviceStateChanged -> onDeviceStateChanged(intent)
            InterestAreaAlertIntent.OnDismiss -> if (!stateStore.value.isSaving) close()
            InterestAreaAlertIntent.OnNotificationSettingClick ->
                _effect.trySend(InterestAreaAlertEffect.OpenNotificationSetting)
            InterestAreaAlertIntent.OnSubmitClick -> submit()
            is InterestAreaAlertIntent.Edit -> edit(intent)
        }
    }

    private fun edit(intent: InterestAreaAlertIntent.Edit) {
        when (intent) {
            is InterestAreaAlertIntent.OnRadiusClick -> stateStore.update { it.copy(radiusMeters = intent.radiusMeters) }
            InterestAreaAlertIntent.OnAllCategoriesClick -> stateStore.update { it.copy(selectedCategoryIds = emptySet()) }
            is InterestAreaAlertIntent.OnCategoryClick -> stateStore.update { it.toggleCategory(intent.categoryId) }
            InterestAreaAlertIntent.OnMoreCategoriesClick -> showPicker(InterestAreaAlertPicker.CATEGORY)
            is InterestAreaAlertIntent.OnCategoriesPicked ->
                stateStore.update { it.copy(selectedCategoryIds = intent.categoryIds, picker = null) }
            InterestAreaAlertIntent.OnChangeLocationClick -> showLocationPicker()
            is InterestAreaAlertIntent.OnPickerLocationMoved -> pickerAddressLookup.lookup(intent.location)
            is InterestAreaAlertIntent.OnLocationPicked -> changeLocation(intent.location)
            InterestAreaAlertIntent.OnPickerClose -> stateStore.update { it.copy(picker = null) }
        }
    }

    private fun open(location: LatLng, editingArea: InterestAreaModel?) {
        val draft = editingArea?.toDraft()
        stateStore.update { current ->
            val initial = current.closed()
            initial.copy(
                location = location,
                editingArea = editingArea,
                radiusMeters = draft?.radiusMeters ?: initial.radiusMeters,
                selectedCategoryIds = draft?.categoryIds.orEmpty().toSet(),
            )
        }
        submitsWhenNotificationEnabled = false
        addressLookup.clear()
        pickerAddressLookup.clear()
        addressLookup.lookup(location)
        loadCategories()
        loadRegisteredAreas()
    }

    private fun close() {
        registeredAreasJob?.cancel()
        submitsWhenNotificationEnabled = false
        stateStore.update { it.closed() }
    }

    private fun showPicker(picker: InterestAreaAlertPicker) {
        loadCategories()
        stateStore.update { it.copy(picker = picker) }
    }

    private fun showLocationPicker() {
        val location = stateStore.value.location ?: return
        pickerAddressLookup.lookup(location)
        showPicker(InterestAreaAlertPicker.LOCATION)
    }

    private fun changeLocation(location: LatLng) {
        stateStore.update { it.copy(location = location, picker = null) }
        addressLookup.lookup(location)
    }

    private fun onDeviceStateChanged(intent: InterestAreaAlertIntent.OnDeviceStateChanged) {
        val hasLoggedIn = !stateStore.value.isLoggedIn && intent.isLoggedIn
        stateStore.update {
            it.copy(isLoggedIn = intent.isLoggedIn, isNotificationEnabled = intent.isNotificationEnabled)
        }
        if (!stateStore.value.isVisible) return
        if (hasLoggedIn) loadRegisteredAreas()
        val submitsNow = submitsWhenNotificationEnabled && intent.isNotificationEnabled
        submitsWhenNotificationEnabled = false
        if (submitsNow) submit()
    }

    private fun loadCategories() {
        if (stateStore.value.categories.isNotEmpty()) return
        launchIfIdle(tag = CATEGORIES_TAG) {
            storeDataSource.getCategories().collect { response ->
                val categories = response.body()?.data?.toStoreCategories().orEmpty()
                stateStore.update { it.copy(categories = categories) }
            }
        }
    }

    private fun loadRegisteredAreas() {
        registeredAreasJob?.cancel()
        if (!stateStore.value.isLoggedIn) return
        stateStore.update { it.copy(registeredAreasCheck = RegisteredAreasCheck.LOADING) }
        registeredAreasJob = launch { checkRegisteredAreas() }
    }

    private suspend fun checkRegisteredAreas(): Result<Unit> = interestAreaRepository.getAllInterestAreas()
        .onSuccess { areas ->
            stateStore.update { it.copy(registeredAreas = areas, registeredAreasCheck = RegisteredAreasCheck.DONE) }
        }
        .onFailure {
            stateStore.update { it.copy(registeredAreasCheck = RegisteredAreasCheck.FAILED) }
        }
        .map { }

    private fun recheckRegisteredAreasBeforeSave() {
        stateStore.update { it.copy(registeredAreasCheck = RegisteredAreasCheck.LOADING) }
        registeredAreasJob = launch {
            checkRegisteredAreas()
                .onSuccess { if (stateStore.value.replacedArea == null) save(stateStore.value) }
                .onFailure { _effect.send(InterestAreaAlertEffect.ShowError(it)) }
        }
    }

    private fun submit() {
        val current = stateStore.value
        when {
            !current.isLoggedIn -> _effect.trySend(InterestAreaAlertEffect.RequestLogin)
            !current.isNotificationEnabled -> {
                submitsWhenNotificationEnabled = true
                _effect.trySend(InterestAreaAlertEffect.OpenNotificationSetting)
            }
            !current.canSubmit -> Unit
            current.registeredAreasCheck == RegisteredAreasCheck.FAILED -> recheckRegisteredAreasBeforeSave()
            else -> save(current)
        }
    }

    private fun save(current: InterestAreaAlertUiState) {
        val draft = current.toDraft() ?: return
        stateStore.update { it.copy(isSaving = true) }
        launch {
            val outcome = saver.save(draft = draft, editingArea = current.editingArea)
            stateStore.update { it.copy(isSaving = false) }
            when (outcome) {
                is InterestAreaSaveOutcome.Saved -> close()
                is InterestAreaSaveOutcome.Failed -> continueWithRestoredArea(outcome)
            }
            _effect.send(InterestAreaAlertEffect.Finished(outcome))
        }
    }

    private fun continueWithRestoredArea(outcome: InterestAreaSaveOutcome.Failed) {
        val restoredArea = outcome.restoredArea ?: return
        stateStore.update { it.copy(editingArea = restoredArea) }
    }

    private companion object {
        const val CATEGORIES_TAG = "categories"
    }
}
