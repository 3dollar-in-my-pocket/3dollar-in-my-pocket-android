package com.zion830.threedollars.ui.feed.viewModel

import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.base.UdfViewModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.home.SDHomeNewsSectionModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.utils.SharedPrefUtils
import com.threedollar.domain.feed.repository.FeedRepository
import com.threedollar.domain.screen.repository.ScreenRepository
import com.zion830.threedollars.ui.feed.model.FeedCardImpressionDedup
import com.zion830.threedollars.ui.feed.model.FeedImageViewerRequest
import com.zion830.threedollars.ui.feed.model.FeedListUiEffect
import com.zion830.threedollars.ui.feed.model.FeedListUiIntent
import com.zion830.threedollars.ui.feed.model.FeedListUiState
import kotlinx.coroutines.CancellationException
import com.zion830.threedollars.ui.feed.model.FeedLocation
import com.zion830.threedollars.ui.feed.model.FeedSectionImpressionGate
import com.zion830.threedollars.ui.feed.model.carouselLocation
import com.zion830.threedollars.ui.home.data.HomeCarouselsReducer
import com.zion830.threedollars.ui.home.data.HomeListCardFavorite
import com.zion830.threedollars.ui.home.data.HomeSectionItemLogs
import com.zion830.threedollars.ui.home.viewModel.HomeCarouselController
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import javax.inject.Inject

/**
 * 홈 바텀시트 동네 소식 탭. 목록은 서버 소식 섹션(SDUI)을 그대로 그리고,
 * 새 소식 점은 기존처럼 피드 API 최신 1건의 feedId 로 판단한다.
 */
@HiltViewModel
class FeedListViewModel @Inject constructor(
    private val screenRepository: ScreenRepository,
    private val feedRepository: FeedRepository,
    private val sharedPrefUtils: SharedPrefUtils,
) : UdfViewModel<FeedListUiIntent, FeedListUiState, FeedListUiEffect>() {

    private var listJob: Job? = null
    private var latestJob: Job? = null
    private var listLocation: FeedLocation? = null
    private var failedPageCursor: String? = null
    private var carouselSectionSerial = 0L
    private val cardImpressionDedup = FeedCardImpressionDedup()
    private val sectionImpression = FeedSectionImpressionGate<SDLogModel>()

    private val stateStore = MutableStateFlow(FeedListUiState(lastSeenFeedId = sharedPrefUtils.getLastSeenLocalNewsFeedId()))
    override val state: StateFlow<FeedListUiState> = stateStore.asStateFlow()
    private val carouselController = HomeCarouselController(
        scope = viewModelScope,
        screenRepository = screenRepository,
        readState = { stateStore.value.carouselState },
        updateState = { transform -> updateState { it.copy(carouselState = transform(it.carouselState)) } },
    )

    private val _effect = Channel<FeedListUiEffect>(
        capacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val effect: Flow<FeedListUiEffect> = _effect.receiveAsFlow()

    override fun dispatch(intent: FeedListUiIntent) {
        when (intent) {
            is FeedListUiIntent.OnLocationChanged -> onLocationChanged(intent.location, intent.revision)
            is FeedListUiIntent.OnTabSelectionChanged -> onTabSelectionChanged(intent.selected, intent.newsTabId)
            FeedListUiIntent.OnLoadNextPage -> loadNextPage()
            FeedListUiIntent.OnRetry -> reload()
            is FeedListUiIntent.OnItemVisible -> onItemVisible(intent.item)
            is FeedListUiIntent.OnContentCardClick -> onContentCardClick(intent.card)
            is FeedListUiIntent.OnImageClick -> onImageClick(intent)
            is FeedListUiIntent.OnAdMobLoadFailed -> updateState { it.hideAdCard(intent.cardId) }
            is FeedListUiIntent.OnStoreFavoriteChanged -> updateState { state ->
                state.copy(items = HomeListCardFavorite.withFavorite(state.items, intent.storeId, intent.isFavorite))
            }
            is FeedListUiIntent.OnCarouselCategoryClick -> carouselController.selectCategory(intent.carousel, intent.category)
            is FeedListUiIntent.OnCarouselRetry -> carouselController.retry(intent.carousel)
            is FeedListUiIntent.OnCarouselCardVisible ->
                carouselController.onCardVisible(intent.carouselId, intent.cardId, intent.impressionLog)
        }
    }

    private fun onLocationChanged(location: FeedLocation, revision: Long) {
        val current = stateStore.value
        val changed = current.changeLocation(location, revision)
        if (changed === current) return
        stateStore.value = changed
        if (changed.isTabSelected) reload() else fetchLatestFeedId()
    }

    private fun onTabSelectionChanged(selected: Boolean, newsTabId: String?) {
        val current = stateStore.value
        if (current.isTabSelected == selected && (newsTabId == null || newsTabId == current.newsTabId)) return
        updateState { it.selectTab(selected, newsTabId) }
        if (!selected) return
        val willReload = stateStore.value.needsReload
        SDLogSender.sendImpression(sectionImpression.onTabSelected(willReload))
        if (willReload) reload()
    }

    private fun reload() {
        val current = stateStore.value
        val location = current.location ?: return
        val newsTabId = current.newsTabId ?: return
        listJob?.cancel()
        failedPageCursor = null
        listLocation = location
        cardImpressionDedup.reset()
        sectionImpression.reset()
        carouselController.cancelAll()
        updateState { it.startReload() }
        val revision = stateStore.value.listRevision
        val carouselSectionId = ++carouselSectionSerial
        updateState {
            it.copy(carouselState = HomeCarouselsReducer.startSectionLoad(it.carouselState, newsTabId, location.carouselLocation(), carouselSectionId))
        }
        fetchLatestFeedId()
        listJob = launch {
            val result = fetchPage(newsTabId, location, cursor = null)
            if (!isActive || stateStore.value.listRevision != revision) return@launch
            result
                .onSuccess { page ->
                    updateState { it.appendPage(page).copy(carouselState = HomeCarouselsReducer.replace(it.carouselState, page.items)) }
                    SDLogSender.sendImpression(sectionImpression.onFirstPage(page.impressionLog, stateStore.value.isTabSelected))
                }
                .onFailure { updateState { it.failPage() } }
        }
    }

    private fun loadNextPage() {
        val current = stateStore.value
        val location = listLocation ?: return
        val newsTabId = current.listNewsTabId ?: return
        val cursor = current.nextCursor ?: return
        if (!current.canLoadMore || cursor == failedPageCursor) return
        val revision = current.listRevision
        updateState { it.copy(isLoading = true) }
        listJob = launch {
            val result = fetchPage(newsTabId, location, cursor)
            if (!isActive || stateStore.value.listRevision != revision) return@launch
            result
                .onSuccess { page ->
                    updateState { it.appendPage(page).copy(carouselState = HomeCarouselsReducer.append(it.carouselState, page.items)) }
                }
                .onFailure {
                    failedPageCursor = cursor
                    updateState { it.failPage() }
                }
        }
    }

    /**
     * 캐러셀은 다른 탭과 같이 화면에 다시 들어올 때마다 보낸다(트래커가 들어온 순간만 넘겨준다).
     * 기존 소식 모듈(소식·광고 카드)은 TH-1559 규칙대로 목록을 새로 불러오기 전까지 한 번만 보낸다.
     */
    private fun onItemVisible(item: SDHomeSectionItemModel) {
        if (item !is SDHomeSectionItemModel.Carousel && !cardImpressionDedup.shouldSend(item.key)) return
        HomeSectionItemLogs.sendImpression(item)
    }

    private fun onContentCardClick(card: SDHomeSectionItemModel.ContentCard) {
        SDLogSender.sendClick(card.clickLog)
        card.link?.let { _effect.trySend(FeedListUiEffect.OpenLink(it)) }
    }

    private fun onImageClick(intent: FeedListUiIntent.OnImageClick) {
        FeedImageViewerRequest.of(intent.card, intent.blockIndex, intent.imageIndex)?.let { _effect.trySend(it) }
    }

    private fun fetchLatestFeedId() {
        val current = stateStore.value
        val location = current.location ?: return
        val revision = current.locationRevision
        latestJob?.cancel()
        latestJob = launch {
            val result = feedRepository.getLocalNewsFeeds(
                cursor = null,
                mapLatitude = location.mapLatitude,
                mapLongitude = location.mapLongitude,
                maxDistanceM = location.maxDistanceM,
                deviceLatitude = location.deviceLatitude,
                deviceLongitude = location.deviceLongitude,
                size = LATEST_FEED_SIZE,
            )
            if (!isActive || stateStore.value.locationRevision != revision) return@launch
            result.onSuccess { page -> updateState { it.applyLatestFeedId(page.feeds.firstOrNull()?.feedId) } }
        }
    }

    private suspend fun fetchPage(newsTabId: String, location: FeedLocation, cursor: String?): Result<SDHomeNewsSectionModel> {
        val mapLatitude = location.mapLatitude ?: return Result.failure(IllegalStateException(MISSING_MAP_LOCATION))
        val mapLongitude = location.mapLongitude ?: return Result.failure(IllegalStateException(MISSING_MAP_LOCATION))
        return try {
            val response = screenRepository.getHomeNewsSection(
                newsTabId = newsTabId,
                mapLatitude = mapLatitude,
                mapLongitude = mapLongitude,
                maxDistanceM = location.maxDistanceM,
                cursor = cursor,
                deviceLatitude = location.deviceLatitude,
                deviceLongitude = location.deviceLongitude,
            ).first()
            val section = response.data
            if (response.ok && section != null) Result.success(section) else Result.failure(IllegalStateException(response.message.orEmpty()))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private fun updateState(transform: (FeedListUiState) -> FeedListUiState) {
        val previousSeen = stateStore.value.lastSeenFeedId
        stateStore.update(transform)
        val seen = stateStore.value.lastSeenFeedId
        if (seen != null && seen != previousSeen) sharedPrefUtils.saveLastSeenLocalNewsFeedId(seen)
    }

    private companion object {
        const val LATEST_FEED_SIZE = 1
        const val MISSING_MAP_LOCATION = "map location is required"
    }
}
