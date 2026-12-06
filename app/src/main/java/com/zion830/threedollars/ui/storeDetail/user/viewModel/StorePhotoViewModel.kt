package com.zion830.threedollars.ui.storeDetail.user.viewModel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.insertHeaderItem
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class StorePhotoViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
) : BaseViewModel() {

    private val _imagePagingData = MutableStateFlow<PagingData<ImageContentModel>?>(null)
    val imagePagingData: StateFlow<PagingData<ImageContentModel>?> = _imagePagingData.asStateFlow()
    private val imageLocalChanges = MutableStateFlow(StoreImageLocalChanges())
    private var imageJob: Job? = null
    private var loadedImageStoreId: Int? = null

    private val _uploadImageStatus = MutableSharedFlow<Boolean>()
    val uploadImageStatus: SharedFlow<Boolean> = _uploadImageStatus.asSharedFlow()

    private val _photoDeleted = MutableSharedFlow<Boolean>()
    val photoDeleted: SharedFlow<Boolean> = _photoDeleted.asSharedFlow()

    fun loadImagesIfNeeded(storeId: Int) {
        if (loadedImageStoreId != storeId) getImage(storeId)
    }

    fun getImage(storeId: Int) {
        imageJob?.cancel()
        loadedImageStoreId = storeId
        imageLocalChanges.value = StoreImageLocalChanges()
        imageJob = viewModelScope.launch {
            val serverImages = homeRepository.getStoreImages(storeId).cachedIn(this)
            combine(serverImages, imageLocalChanges) { pagingData, changes ->
                pagingData.withLocalChanges(changes)
            }.cachedIn(this).collect {
                _imagePagingData.value = it
            }
        }
    }

    private fun PagingData<ImageContentModel>.withLocalChanges(changes: StoreImageLocalChanges) =
        changes.uploadedImages.asReversed().fold(filter { !changes.hidesFromServerList(it) }) { pagingData, image ->
            pagingData.insertHeaderItem(item = image)
        }

    fun saveImages(images: List<MultipartBody.Part>, storeId: Int) {
        if (images.isEmpty()) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _uploadImageStatus.emit(true)
            val result = homeRepository.saveImages(images = images, storeId = storeId)
            if (result == null) {
                _serverError.emit("인터넷이 불안정해요.")
            } else {
                imageLocalChanges.update { it.prependUploaded(result.data.orEmpty()) }
            }
            _uploadImageStatus.emit(false)
        }
    }

    fun deletePhoto(selectedImage: ImageContentModel?) {
        val image = selectedImage ?: return
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deleteImage(image.imageId).collect {
                if (it.ok) imageLocalChanges.update { changes -> changes.delete(image.imageId) }
                _photoDeleted.emit(it.ok)
            }
        }
    }
}
