package com.zion830.threedollars.ui.storeDetail.user.viewModel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class StorePhotoViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
) : BaseViewModel() {

    private val _imagePagingData = MutableStateFlow<PagingData<ImageContentModel>?>(null)
    val imagePagingData: StateFlow<PagingData<ImageContentModel>?> = _imagePagingData.asStateFlow()

    private val _uploadImageStatus = MutableSharedFlow<Boolean>()
    val uploadImageStatus: SharedFlow<Boolean> = _uploadImageStatus.asSharedFlow()

    private val _photoDeleted = MutableSharedFlow<Boolean>()
    val photoDeleted: SharedFlow<Boolean> = _photoDeleted.asSharedFlow()

    fun getImage(storeId: Int) {
        viewModelScope.launch {
            homeRepository.getStoreImages(storeId).cachedIn(viewModelScope).collect {
                _imagePagingData.value = it
            }
        }
    }

    fun saveImages(images: List<MultipartBody.Part>, storeId: Int) {
        if (images.isEmpty()) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _uploadImageStatus.emit(true)
            val result = homeRepository.saveImages(images = images, storeId = storeId)
            if (result == null) {
                _serverError.emit("인터넷이 불안정해요.")
            } else {
                getImage(storeId)
            }
            _uploadImageStatus.emit(false)
        }
    }

    fun deletePhoto(selectedImage: ImageContentModel?) {
        val image = selectedImage ?: return
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deleteImage(image.imageId).collect { _photoDeleted.emit(it.ok) }
        }
    }
}
