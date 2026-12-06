package com.zion830.threedollars.ui.storeDetail.user.viewModel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.home.data.store.ReasonModel
import com.threedollar.domain.home.data.store.ReviewContentModel
import com.threedollar.domain.home.data.store.ReviewSortType
import com.threedollar.domain.home.data.store.StickerModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.home.request.ReportReasonsGroupType
import com.threedollar.domain.home.request.ReportReviewModelRequest
import com.threedollar.domain.store.repository.StoreRepository
import com.zion830.threedollars.ui.like.likeRequestStickerId
import com.zion830.threedollars.ui.like.likeSticker
import com.zion830.threedollars.ui.like.toggledLike
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailErrorMessage
import com.zion830.threedollars.utils.StringUtils
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.threedollar.common.R as CommonR

@HiltViewModel
class StoreReviewListViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val storeRepository: StoreRepository,
) : BaseViewModel() {

    override val screenName: ScreenName = ScreenName.REVIEW_LIST

    private val _reviewPagingData = MutableStateFlow<PagingData<ReviewContentModel>?>(null)
    val reviewPagingData: StateFlow<PagingData<ReviewContentModel>?> = _reviewPagingData.asStateFlow()

    private val _reviewLikeOverrides = MutableStateFlow<Map<Long, List<StickerModel>>>(emptyMap())
    val reviewLikeOverrides: StateFlow<Map<Long, List<StickerModel>>> = _reviewLikeOverrides.asStateFlow()

    private val likingReviewIds = mutableSetOf<Long>()

    private val _reportReasons = MutableStateFlow<List<ReasonModel>?>(null)
    val reportReasons: StateFlow<List<ReasonModel>?> = _reportReasons.asStateFlow()

    init {
        getReportReasons()
    }

    fun getReview(storeId: Int, sortType: ReviewSortType) {
        _reviewLikeOverrides.value = emptyMap()
        viewModelScope.launch {
            homeRepository.getStoreReview(storeId, sortType).cachedIn(viewModelScope).collect {
                _reviewPagingData.value = it
            }
        }
    }

    fun toggleReviewLike(storeId: Int, review: ReviewContentModel) {
        val reviewId = review.review.reviewId
        if (!likingReviewIds.add(reviewId)) return
        val toggled = review.stickers.toggledLike()
        sendClickLike(reviewId, toggled.likeSticker.reactedByMe)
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

    private fun sendClickLike(reviewId: Long, isLiked: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.LIKE,
                additionalParams = mapOf(
                    ParameterName.REVIEW_ID to reviewId.toString(),
                    ParameterName.VALUE to isLiked,
                ),
            ),
        )
    }

    fun sendClickSort(sortType: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.SORT,
                additionalParams = mapOf(ParameterName.VALUE to sortType),
            ),
        )
    }

    fun sendClickWriteReview() {
        sendClickButton(LogObjectId.WRITE_REVIEW)
    }

    fun sendClickReportReview() {
        sendClickButton(LogObjectId.REPORT)
    }

    fun sendClickDeleteReview() {
        sendClickButton(LogObjectId.DELETE_REVIEW)
    }

    private fun sendClickButton(objectId: LogObjectId) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = objectId,
            ),
        )
    }
}
