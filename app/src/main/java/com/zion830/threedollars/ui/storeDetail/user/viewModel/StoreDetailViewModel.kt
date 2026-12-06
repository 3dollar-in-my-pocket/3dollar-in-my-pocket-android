package com.zion830.threedollars.ui.storeDetail.user.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.insertHeaderItem
import com.threedollar.domain.home.data.store.DeleteType
import com.threedollar.domain.home.data.store.FavoriteModel
import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.data.store.ReasonModel
import com.threedollar.domain.home.data.store.ReviewContentModel
import com.threedollar.domain.home.data.store.ReviewSortType
import com.threedollar.domain.home.data.store.StickerModel
import com.threedollar.domain.home.data.store.UserStoreDetailModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.home.request.ReportReasonsGroupType
import com.threedollar.domain.home.request.ReportReviewModelRequest
import com.naver.maps.geometry.LatLng
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.store.repository.StoreRepository
import com.threedollar.common.sdui.model.section.SDRelatedStoresSectionModel
import com.threedollar.common.sdui.model.section.SDSectionType
import com.zion830.threedollars.ui.like.likeRequestStickerId
import com.zion830.threedollars.ui.like.likeSticker
import com.zion830.threedollars.ui.like.toggledLike
import com.zion830.threedollars.ui.storeDetail.displayitem.StoreDisplayItemController
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailErrorMessage
import com.zion830.threedollars.ui.storeDetail.user.model.StoreDetailDisplayItem
import com.zion830.threedollars.utils.StringUtils
import com.zion830.threedollars.utils.showCustomBlackToast
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject
import com.threedollar.common.R as CommonR

@HiltViewModel
class StoreDetailViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val storeRepository: StoreRepository
) : BaseViewModel() {

    override val screenName: ScreenName = ScreenName.STORE_DETAIL

    private val _userStoreDetailModel: MutableStateFlow<UserStoreDetailModel?> = MutableStateFlow(null)
    val userStoreDetailModel: StateFlow<UserStoreDetailModel?> get() = _userStoreDetailModel

    private val _selectedLocation: MutableLiveData<LatLng?> = MutableLiveData()

    private val _uploadImageStatus: MutableSharedFlow<Boolean> = MutableSharedFlow()
    val uploadImageStatus: SharedFlow<Boolean> get() = _uploadImageStatus

    private val _photoDeleted: MutableSharedFlow<Boolean> = MutableSharedFlow()
    val photoDeleted: SharedFlow<Boolean> get() = _photoDeleted

    private val _isDeleteStore: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDeleteStore: StateFlow<Boolean> get() = _isDeleteStore

    private val _favoriteModel: MutableStateFlow<FavoriteModel> = MutableStateFlow(FavoriteModel())
    val favoriteModel: StateFlow<FavoriteModel> get() = _favoriteModel

    private val _imagePagingData = MutableStateFlow<PagingData<ImageContentModel>?>(null)
    val imagePagingData get() = _imagePagingData
    private val imageLocalChanges = MutableStateFlow(StoreImageLocalChanges())
    private var imageJob: Job? = null
    private var loadedImageStoreId: Int? = null

    private val _reviewPagingData = MutableStateFlow<PagingData<ReviewContentModel>?>(null)
    val reviewPagingData get() = _reviewPagingData

    private val deletedReviewIds = MutableStateFlow<Set<Long>>(emptySet())
    private var reviewJob: Job? = null
    private val _reviewLikeOverrides = MutableStateFlow<Map<Long, List<StickerModel>>>(emptyMap())

    val reviewLikeOverrides: StateFlow<Map<Long, List<StickerModel>>> get() = _reviewLikeOverrides

    private val likingReviewIds = mutableSetOf<Long>()

    private val _reportReasons = MutableStateFlow<List<ReasonModel>?>(null)
    val reportReasons: StateFlow<List<ReasonModel>?> get() = _reportReasons

    private val _relatedStoreSection = MutableStateFlow<SDRelatedStoresSectionModel?>(null)
    val relatedStoreSection = _relatedStoreSection.asStateFlow()

    private val displayItemController = StoreDisplayItemController(
        scope = viewModelScope,
        storeRepository = storeRepository,
        homeRepository = homeRepository,
        screenName = screenName,
    )
    val displayItemState = displayItemController.state
    val displayItemEffect = displayItemController.effect

    init {
        getReportReasons()
        viewModelScope.launch {
            displayItemController.serverError.collect { _serverError.emit(it) }
        }
    }

    fun onDisplayItemDisplayed(item: StoreDetailDisplayItem) = displayItemController.onDisplayed(item)

    fun onVisitInducementClick(isOpened: Boolean) = displayItemController.onVisitClick(isOpened)

    fun onDisappearanceReasonClick(reason: ReasonModel) = displayItemController.onReasonClick(reason)

    fun onDisappearanceReportClick() = displayItemController.onReportClick()

    fun getUserStoreDetail(
        storeId: Int,
        deviceLatitude: Double?,
        deviceLongitude: Double?,
        storeImagesCount: Int? = 30,
        reviewsCount: Int? = null,
        visitHistoriesCount: Int? = null,
        filterVisitStartDate: String,
    ) {
        if (deviceLatitude != null && deviceLongitude != null) {
            displayItemController.load(
                storeId = storeId,
                deviceLatitude = deviceLatitude,
                deviceLongitude = deviceLongitude,
            )
        }

        viewModelScope.launch {
            storeRepository.getScreenStore(
                storeId = storeId,
                lat = deviceLatitude ?: 0.0,
                lng = deviceLongitude ?: 0.0
            ).onSuccess { ret ->
                _relatedStoreSection.update {
                    ret.sections?.find { it.type == SDSectionType.RELATED_STORES } as? SDRelatedStoresSectionModel
                }
            }.onFailure {
                _reportReasons.update { null }
            }
        }

        viewModelScope.launch(coroutineExceptionHandler) {
            if (deviceLatitude != null && deviceLongitude != null) {
                homeRepository.getUserStoreDetail(
                    storeId = storeId,
                    deviceLatitude = deviceLatitude,
                    deviceLongitude = deviceLongitude,
                    storeImagesCount = storeImagesCount,
                    reviewsCount = reviewsCount,
                    visitHistoriesCount = visitHistoriesCount,
                    filterVisitStartDate = filterVisitStartDate
                ).collect {
                    if (it.ok) {
                        it.data?.let { data ->
                            _userStoreDetailModel.value = data
                            _favoriteModel.value = data.favorite
                        }
                    } else {
                        if (it.error == "not_exists_store") {
                            _isDeleteStore.value = true
                        }
                        _serverError.emit(it.message)
                    }
                }
            }
        }
    }

    fun deleteStore(deleteType: DeleteType) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deleteStore(userStoreDetailModel.value?.store?.storeId ?: -1, deleteType.key).collect {
                if (!it.ok) {
                    _serverError.emit(it.message)
                }
            }
        }
    }

    fun saveImages(images: List<MultipartBody.Part>, storeId: Int) {
        if (images.isEmpty()) {
            return
        }

        viewModelScope.launch(coroutineExceptionHandler) {
            _uploadImageStatus.emit(true)
            val result = homeRepository.saveImages(
                images = images,
                storeId = storeId
            )
            if (result == null) {
                _serverError.emit("인터넷이 불안정해요.")
            } else {
                imageLocalChanges.update { it.prependUploaded(result.data.orEmpty()) }
            }
            _uploadImageStatus.emit(false)
        }
    }

    fun updateLocation(latLng: LatLng?) {
        _selectedLocation.value = latLng
    }

    fun deletePhoto(selectedImage: ImageContentModel?) {
        viewModelScope.launch(coroutineExceptionHandler) {
            selectedImage?.let {
                homeRepository.deleteImage(selectedImage.imageId).collect {
                    if (it.ok) imageLocalChanges.update { changes -> changes.delete(selectedImage.imageId) }
                    _photoDeleted.emit(it.ok)
                }
            }
        }
    }

    fun putFavorite(storeId: String) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.putFavorite(storeId).collect { model ->
                if (model.ok) {
                    showCustomBlackToast(StringUtils.getString(CommonR.string.toast_favorite_add))
                    _favoriteModel.update {
                        it.copy(isFavorite = true, totalSubscribersCount = it.totalSubscribersCount + 1)
                    }
                } else {
                    model.message?.let { message -> showCustomBlackToast(message) }
                }
            }
        }
    }

    fun deleteFavorite(storeId: String) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deleteFavorite(storeId).collect { model ->
                if (model.ok) {
                    showCustomBlackToast(StringUtils.getString(CommonR.string.toast_favorite_delete))
                    _favoriteModel.update {
                        it.copy(isFavorite = false, totalSubscribersCount = it.totalSubscribersCount - 1)
                    }
                } else {
                    model.message?.let { message -> showCustomBlackToast(message) }
                }
            }
        }
    }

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

    fun getReview(storeId: Int, sortType: ReviewSortType) {
        _reviewLikeOverrides.value = emptyMap()
        reviewJob?.cancel()
        deletedReviewIds.value = emptySet()
        reviewJob = viewModelScope.launch {
            val serverReviews = homeRepository.getStoreReview(storeId, sortType).cachedIn(this)
            combine(serverReviews, deletedReviewIds) { pagingData, deletedIds ->
                pagingData.filter { it.review.reviewId !in deletedIds }
            }.collect {
                _reviewPagingData.value = it
            }
        }
    }

    fun deleteReview(reviewId: Long) {
        if (reviewId in deletedReviewIds.value) return
        deletedReviewIds.update { it + reviewId }
        viewModelScope.launch(coroutineExceptionHandler) {
            storeRepository.deleteStoreReview(reviewId.toString()).onFailure {
                deletedReviewIds.update { ids -> ids - reviewId }
                _serverError.emit(StoreDetailErrorMessage.from(it) ?: StringUtils.getString(CommonR.string.connection_failed))
            }
        }
    }

    fun toggleReviewLike(storeId: Int, review: ReviewContentModel) {
        val reviewId = review.review.reviewId
        if (!likingReviewIds.add(reviewId)) return
        val toggled = review.stickers.toggledLike()
        sendClickLikeFromList(reviewId, toggled.likeSticker.reactedByMe)
        _reviewLikeOverrides.update { it + (reviewId to toggled) }
        viewModelScope.launch {
            try {
                storeRepository.putStoreReviewSticker(storeId.toString(), reviewId.toString(), review.stickers.likeRequestStickerId())
                    .onFailure { throwable ->
                        _reviewLikeOverrides.update { overrides ->
                            if (overrides[reviewId] == toggled) overrides + (reviewId to review.stickers) else overrides
                        }
                        _serverError.emit(StoreDetailErrorMessage.from(throwable) ?: StringUtils.getString(CommonR.string.connection_failed))
                    }
            } finally {
                likingReviewIds.remove(reviewId)
            }
        }
    }

    fun reportReview(storeId: Int, reviewId: Long, reportReviewModelRequest: ReportReviewModelRequest) {
        viewModelScope.launch {
            homeRepository.reportStoreReview(storeId, reviewId, reportReviewModelRequest).collect {
                if (it.ok) {
                    getReview(storeId, ReviewSortType.LATEST)
                    showToast("신고 완료!")
                } else {
                    _serverError.emit(it.message)
                }
            }
        }
    }

    private fun getReportReasons() {
        viewModelScope.launch {
            homeRepository.getReportReasons(ReportReasonsGroupType.REVIEW).collect {
                if (it.ok) {
                    _reportReasons.value = it.data?.reasonModels
                } else {
                    _serverError.emit(it.message)
                }
            }
        }
    }

    fun sendClickReportStore(reportType: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REPORT_STORE,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.REPORT,
                additionalParams = mapOf(ParameterName.VALUE to reportType)
            )
        )
    }

    fun sendClickFavorite(isOn: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.FAVORITE,
                additionalParams = mapOf(ParameterName.VALUE to if (isOn) "on" else "off")
            )
        )
    }

    fun sendClickShare() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.SHARE
            )
        )
    }

    fun sendClickWriteReview() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.WRITE_REVIEW
            )
        )
    }

    fun sendClickNavigation() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.NAVIGATION
            )
        )
    }

    fun sendClickZoomMap() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.ZOOM_MAP
            )
        )
    }

    fun sendClickCopyAddress() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.COPY_ADDRESS
            )
        )
    }

    fun sendClickVisit() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.VISIT
            )
        )
    }

    fun sendClickReportButton() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.REPORT
            )
        )
    }

    private fun sendClickLikeFromList(reviewId: Long, isLiked: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REVIEW_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.LIKE,
                additionalParams = mapOf(
                    ParameterName.REVIEW_ID to reviewId.toString(),
                    ParameterName.VALUE to isLiked
                )
            )
        )
    }

    fun sendClickSortReviewList(sortType: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REVIEW_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.SORT,
                additionalParams = mapOf(ParameterName.VALUE to sortType)
            )
        )
    }

    fun sendClickWriteReviewFromList() {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REVIEW_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.WRITE_REVIEW
            )
        )
    }

    fun sendClickReportReviewFromList() {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REVIEW_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.REPORT
            )
        )
    }

    fun sendClickDeleteReviewFromList() {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.REVIEW_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.DELETE_REVIEW
            )
        )
    }

    override fun handleError(t: Throwable) {
        super.handleError(t)
        _msgTextId.postValue(CommonR.string.connection_failed)
        hideLoading()
    }
}
