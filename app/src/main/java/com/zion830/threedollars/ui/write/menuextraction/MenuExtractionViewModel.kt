package com.zion830.threedollars.ui.write.menuextraction

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.threedollar.common.R as CommonR
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.store.repository.StoreRepository
import com.threedollar.network.result.ApiException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MenuExtractionViewModel @Inject constructor(
    private val storeRepository: StoreRepository,
    private val photoFileReader: MenuPhotoFileReader,
) : BaseViewModel() {

    private val _state = MutableStateFlow(MenuExtractionState())
    val state: StateFlow<MenuExtractionState> = _state.asStateFlow()

    private val _effect = Channel<MenuExtractionEffect>(Channel.BUFFERED)
    val effect: Flow<MenuExtractionEffect> = _effect.receiveAsFlow()

    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private var extractionJob: Job? = null
    private var extractedImage: File? = null

    fun createCaptureUri(): Uri = photoFileReader.createCaptureUri()

    fun extract(uri: Uri) {
        if (!_isAvailable.value) return
        extractionJob?.cancel()
        _state.value = MenuExtractionState(phase = MenuExtractionState.Phase.LOADING)
        extractionJob = viewModelScope.launch(coroutineExceptionHandler) {
            val file = photoFileReader.readAsFile(uri)
            if (file == null) {
                failWith(message = null, fallbackMessageRes = CommonR.string.error_unknown_title)
                return@launch
            }
            storeRepository.extractStoreMenus(photoFileReader.toExtractionPart(file))
                .onSuccess { menus ->
                    val categories = menus.toSelectCategories()
                    if (categories.isEmpty()) {
                        failWith(message = null, fallbackMessageRes = CommonR.string.menu_extraction_empty_error)
                        return@onSuccess
                    }
                    _isAvailable.value = false
                    extractedImage = file
                    _state.value = MenuExtractionState(
                        phase = MenuExtractionState.Phase.RESULT,
                        recognizedMenuCount = menus.size,
                        categories = categories,
                        selectedCategoryId = categories.first().menuType.categoryId,
                    )
                }
                .onFailure { throwable ->
                    failWith(
                        message = (throwable as? ApiException)?.message,
                        fallbackMessageRes = CommonR.string.error_unknown_title,
                    )
                }
        }
    }

    fun cancel() {
        extractionJob?.cancel()
        extractionJob = null
        _state.value = MenuExtractionState()
    }

    fun closeResult() {
        _state.value = MenuExtractionState()
    }

    fun selectCategory(categoryId: String) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun addMenu(categoryId: String) {
        _state.update { it.copy(categories = it.categories.addEmptyMenu(categoryId)) }
    }

    fun removeMenu(categoryId: String, menuIndex: Int) {
        _state.update { it.copy(categories = it.categories.removeMenu(categoryId, menuIndex)) }
    }

    fun moveMenu(categoryId: String, fromIndex: Int, toIndex: Int) {
        _state.update { it.copy(categories = it.categories.moveMenu(categoryId, fromIndex, toIndex)) }
    }

    fun updateMenu(categoryId: String, menuIndex: Int, name: String, price: String, count: Int?) {
        _state.update { it.copy(categories = it.categories.updateMenu(categoryId, menuIndex, name, price, count)) }
    }

    fun register() {
        val categories = _state.value.categories
        when (categories.findMenuInputError()) {
            MenuInputError.MIN_PRICE -> _effect.trySend(MenuExtractionEffect.ShowToast(CommonR.string.menu_input_min_price))
            MenuInputError.MIN_COUNT -> _effect.trySend(MenuExtractionEffect.ShowToast(CommonR.string.menu_input_min_count))
            null -> {
                _state.value = MenuExtractionState()
                val menuBoardImage = extractedImage?.let(photoFileReader::keepForUpload)
                extractedImage = null
                _effect.trySend(MenuExtractionEffect.Completed(categories.limitToMaxCategories(), menuBoardImage))
            }
        }
    }

    private suspend fun failWith(message: String?, fallbackMessageRes: Int) {
        _state.value = MenuExtractionState()
        _effect.send(MenuExtractionEffect.ShowErrorAlert(message = message, fallbackMessageRes = fallbackMessageRes))
    }
}
