package com.zion830.threedollars.ui.feed.model

import androidx.compose.runtime.Immutable
import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCategoryFilterModel
import com.threedollar.common.sdui.model.section.home.SDHomeNewsSectionModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.zion830.threedollars.ui.home.data.HomeCarouselsUiState
import com.zion830.threedollars.ui.home.data.HomeCurationRequestLocation

@Immutable
data class FeedListUiState(
    val header: SDHeaderModel? = null,
    val items: List<SDHomeSectionItemModel> = emptyList(),
    val nextCursor: String? = null,
    val hasLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val isFailed: Boolean = false,
    val location: FeedLocation? = null,
    val locationRevision: Long = 0L,
    val listRevision: Long? = null,
    val isTabSelected: Boolean = false,
    val newsTabId: String? = null,
    val listNewsTabId: String? = null,
    val hiddenAdCardIds: Set<String> = emptySet(),
    val latestFeedId: String? = null,
    val lastSeenFeedId: String? = null,
    val carouselState: HomeCarouselsUiState = HomeCarouselsUiState(),
) {
    val visibleItems: List<SDHomeSectionItemModel>
        get() = if (hiddenAdCardIds.isEmpty()) items else items.filterNot { it is SDHomeSectionItemModel.AdMob && it.card.cardId in hiddenAdCardIds }

    val canLoadMore: Boolean
        get() = nextCursor != null && !isLoading && !isFailed

    val isEmpty: Boolean
        get() = hasLoaded && items.isEmpty()

    val showsSkeleton: Boolean
        get() = isLoading && !hasLoaded

    val needsReload: Boolean
        get() = location != null && (listRevision != locationRevision || listNewsTabId != newsTabId || isFailed)

    val showsNewBadge: Boolean
        get() = FeedNewBadgePolicy.isVisible(isTabSelected, latestFeedId, lastSeenFeedId)

    fun changeLocation(location: FeedLocation, revision: Long): FeedListUiState {
        if (revision == locationRevision && location == this.location) return this
        return copy(location = location, locationRevision = revision)
    }

    fun startReload(): FeedListUiState = copy(
        items = emptyList(),
        nextCursor = null,
        hasLoaded = false,
        isLoading = true,
        isFailed = false,
        listRevision = locationRevision,
        listNewsTabId = newsTabId,
        hiddenAdCardIds = emptySet(),
    )

    fun appendPage(page: SDHomeNewsSectionModel): FeedListUiState {
        val loadedKeys = items.mapTo(HashSet()) { it.key }
        val newItems = page.items.filter { loadedKeys.add(it.key) }
        return copy(
            header = page.header ?: header,
            items = items + newItems,
            nextCursor = page.nextPageCursor,
            hasLoaded = true,
            isLoading = false,
            isFailed = false,
        )
    }

    fun failPage(): FeedListUiState = if (hasLoaded) {
        copy(isLoading = false)
    } else {
        copy(isLoading = false, isFailed = true)
    }

    fun hideAdCard(cardId: String): FeedListUiState = copy(hiddenAdCardIds = hiddenAdCardIds + cardId)

    fun applyLatestFeedId(feedId: String?): FeedListUiState = copy(latestFeedId = feedId).markSeenIfSelected()

    fun selectTab(selected: Boolean, newsTabId: String? = this.newsTabId): FeedListUiState =
        copy(isTabSelected = selected, newsTabId = newsTabId ?: this.newsTabId).markSeenIfSelected()

    private fun markSeenIfSelected(): FeedListUiState {
        if (!isTabSelected) return this
        val latest = latestFeedId ?: return this
        if (!FeedNewBadgePolicy.isNewer(latest, lastSeenFeedId)) return this
        return copy(lastSeenFeedId = latest)
    }
}

object FeedNewBadgePolicy {
    fun isVisible(isTabSelected: Boolean, latestFeedId: String?, lastSeenFeedId: String?): Boolean {
        if (isTabSelected) return false
        val latest = latestFeedId ?: return false
        return isNewer(latest, lastSeenFeedId)
    }

    fun isNewer(feedId: String, lastSeenFeedId: String?): Boolean = lastSeenFeedId == null || feedId > lastSeenFeedId
}

@Immutable
sealed interface FeedListUiIntent {
    data class OnLocationChanged(val location: FeedLocation, val revision: Long) : FeedListUiIntent
    data class OnTabSelectionChanged(val selected: Boolean, val newsTabId: String? = null) : FeedListUiIntent
    data object OnLoadNextPage : FeedListUiIntent
    data object OnRetry : FeedListUiIntent
    data class OnItemVisible(val item: SDHomeSectionItemModel) : FeedListUiIntent
    data class OnContentCardClick(val card: SDHomeSectionItemModel.ContentCard) : FeedListUiIntent
    data class OnImageClick(val card: SDHomeSectionItemModel.ContentCard, val blockIndex: Int, val imageIndex: Int) : FeedListUiIntent
    data class OnAdMobLoadFailed(val cardId: String) : FeedListUiIntent
    data class OnCarouselCategoryClick(
        val carousel: SDHomeSectionItemModel.Carousel,
        val category: SDHomeCurationCategoryFilterModel,
    ) : FeedListUiIntent
    data class OnCarouselRetry(val carousel: SDHomeSectionItemModel.Carousel) : FeedListUiIntent
    data class OnCarouselCardVisible(val carouselId: String, val cardId: String, val impressionLog: SDLogModel?) : FeedListUiIntent

    data class OnStoreFavoriteChanged(val storeId: String, val isFavorite: Boolean) : FeedListUiIntent
}

@Immutable
sealed interface FeedListUiEffect {
    data class OpenLink(val link: SDLink) : FeedListUiEffect
    data class ShowImages(val imageUrls: List<String>, val startIndex: Int) : FeedListUiEffect
}

object FeedImageViewerRequest {
    fun of(card: SDHomeSectionItemModel.ContentCard, blockIndex: Int, imageIndex: Int): FeedListUiEffect.ShowImages? {
        val urls = card.bodyBlocks.getOrNull(blockIndex)?.images?.mapNotNull { it.url?.takeIf(String::isNotBlank) }
        if (urls.isNullOrEmpty() || imageIndex !in urls.indices) return null
        return FeedListUiEffect.ShowImages(imageUrls = urls, startIndex = imageIndex)
    }
}

class FeedSectionImpressionGate<T : Any> {
    private var pending: T? = null

    fun reset() {
        pending = null
    }

    fun onFirstPage(log: T?, isTabSelected: Boolean): T? {
        if (isTabSelected) {
            pending = null
            return log
        }
        pending = log
        return null
    }

    fun onTabSelected(willReload: Boolean): T? {
        val log = pending
        pending = null
        return log.takeUnless { willReload }
    }
}

class FeedCardImpressionDedup {
    private val sentKeys = mutableSetOf<String>()

    fun shouldSend(key: String): Boolean = sentKeys.add(key)

    fun reset() {
        sentKeys.clear()
    }
}

data class FeedLocation(
    val mapLatitude: Double?,
    val mapLongitude: Double?,
    val deviceLatitude: Double?,
    val deviceLongitude: Double?,
    val maxDistanceM: Double? = null,
) {
    companion object {
        fun of(
            map: Pair<Double, Double>?,
            device: Pair<Double, Double>?,
            maxDistanceM: Double? = null,
        ): FeedLocation {
            val validMap = map?.takeIf { it.isValid() }
            val validDevice = device?.takeIf { it.isValid() }
            val mapPoint = validMap ?: validDevice
            return FeedLocation(
                mapLatitude = mapPoint?.first,
                mapLongitude = mapPoint?.second,
                deviceLatitude = (validDevice ?: validMap)?.first,
                deviceLongitude = (validDevice ?: validMap)?.second,
                maxDistanceM = maxDistanceM,
            )
        }

        private fun Pair<Double, Double>.isValid() = !(first == 0.0 && second == 0.0)
    }
}

fun FeedLocation.carouselLocation(): HomeCurationRequestLocation? {
    val latitude = mapLatitude ?: return null
    val longitude = mapLongitude ?: return null
    return HomeCurationRequestLocation(
        mapLatitude = latitude,
        mapLongitude = longitude,
        deviceLatitude = deviceLatitude,
        deviceLongitude = deviceLongitude,
        maxDistanceM = maxDistanceM,
    )
}
