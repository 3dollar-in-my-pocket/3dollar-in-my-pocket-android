package com.zion830.threedollars.ui.home.ui.compose

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import base.compose.ColorWhite
import base.compose.Gray10
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.threedollar.common.sdui.model.component.ImagePreviewCardModel
import com.threedollar.common.sdui.model.component.SDAdCardModel
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDAdMobSlotHeight
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCategoryFilterModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.serverdriven.model.HomeListCardModel
import com.zion830.threedollars.BuildConfig
import com.zion830.threedollars.core.ui.sdui.component.card.SDActionCard
import com.zion830.threedollars.core.ui.sdui.component.card.SDAdListCard
import com.zion830.threedollars.core.ui.sdui.section.home.SDHomeCurationCarousel
import com.zion830.threedollars.core.ui.sdui.section.home.SDHomeCurationDefaults
import com.zion830.threedollars.ui.ads.AdMobUnitId
import com.zion830.threedollars.ui.ads.SduiAdMobSlot
import com.zion830.threedollars.ui.feed.ui.FeedCard
import com.zion830.threedollars.ui.home.data.HomeActionCardPlacement
import com.zion830.threedollars.ui.home.data.HomeCarouselsUiState
import com.zion830.threedollars.ui.home.data.HomeCurationAdPolicy
import com.zion830.threedollars.ui.home.data.HomeListVisibleCardTracker
import com.threedollar.common.R as CommonR

private const val HomeSectionAdMobTag = "HomeSectionAdMob"
private val ACTION_CARD_HORIZONTAL_PADDING = 16.dp

@Stable
internal data class HomeSectionItemActions(
    val onBasicCardClick: (HomeListCardModel.BasicCard) -> Unit = {},
    val onBasicCardFavoriteClick: (HomeListCardModel.BasicCard) -> Unit = {},
    val onCarouselCategoryClick: (SDHomeSectionItemModel.Carousel, SDHomeCurationCategoryFilterModel) -> Unit = { _, _ -> },
    val onCarouselRetry: (SDHomeSectionItemModel.Carousel) -> Unit = {},
    val onCarouselCardClick: (ImagePreviewCardModel) -> Unit = {},
    val onCarouselCardVisible: (carouselId: String, cardId: String, impressionLog: SDLogModel?) -> Unit = { _, _, _ -> },
    val onCarouselHeaderAction: (SDActionEvent) -> Unit = {},
    val onContentCardClick: (SDHomeSectionItemModel.ContentCard) -> Unit = {},
    val onContentImageClick: (SDHomeSectionItemModel.ContentCard, blockIndex: Int, imageIndex: Int) -> Unit = { _, _, _ -> },
    val onAdMobClick: (SDAdMobCardModel) -> Unit = {},
    val onAdMobLoadFailed: (SDAdMobCardModel) -> Unit = {},
    val onAdCardClick: (SDAdCardModel) -> Unit = {},
    val onActionCardButtonClick: (SDActionEvent) -> Unit = {},
    val onItemVisible: (SDHomeSectionItemModel) -> Unit = {},
) {
    fun withAdMobLoadFailed(onFailed: (SDAdMobCardModel) -> Unit): HomeSectionItemActions = copy(
        onAdMobLoadFailed = { card ->
            onAdMobLoadFailed(card)
            onFailed(card)
        },
    )
}

internal enum class HomeSectionListStyle(
    @StringRes val adMobFallbackUnitRes: Int,
    val adMobPadding: PaddingValues,
    val contentCardPadding: PaddingValues,
) {
    NEARBY(
        adMobFallbackUnitRes = CommonR.string.admob_list_banner,
        adMobPadding = PaddingValues(vertical = 12.dp),
        contentCardPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    ),
    CURATION(
        adMobFallbackUnitRes = CommonR.string.admob_list_banner,
        adMobPadding = PaddingValues(0.dp),
        contentCardPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    ),
    NEWS(
        adMobFallbackUnitRes = CommonR.string.admob_feed_list_banner,
        adMobPadding = PaddingValues(horizontal = 20.dp),
        contentCardPadding = PaddingValues(horizontal = 20.dp),
    ),
}

@Stable
internal class HomeSectionListStates {
    private val carouselStates = mutableMapOf<String, LazyListState>()
    private val failedCarouselAds = mutableStateMapOf<String, Set<String>>()

    val visibleTracker = HomeListVisibleCardTracker()

    var failedAdKeys: Set<String> by mutableStateOf(emptySet())
        private set

    fun carouselListState(carouselId: String): LazyListState = carouselStates.getOrPut(carouselId) { LazyListState() }

    fun failedCarouselAdIds(carouselId: String): Set<String> = failedCarouselAds[carouselId].orEmpty()

    fun markAdFailed(card: SDAdMobCardModel) {
        failedAdKeys = failedAdKeys + SDHomeSectionItemModel.AdMob(card).key
    }

    fun markCarouselAdFailed(carouselId: String, cardId: String) {
        failedCarouselAds[carouselId] = failedCarouselAdIds(carouselId) + cardId
    }
}

@Composable
internal fun rememberHomeSectionListStates(resetKey: Any?): HomeSectionListStates =
    remember(resetKey) { HomeSectionListStates() }

internal fun LazyListScope.homeSectionItems(
    items: List<SDHomeSectionItemModel>,
    carousels: HomeCarouselsUiState,
    listStates: HomeSectionListStates,
    style: HomeSectionListStyle,
    actions: HomeSectionItemActions,
    hiddenItemKeys: Set<String> = emptySet(),
) {
    val visibleItems = if (hiddenItemKeys.isEmpty()) items else items.filterNot { it.key in hiddenItemKeys }
    itemsIndexed(
        items = visibleItems,
        key = { _, item -> item.key },
        contentType = { _, item -> item::class.simpleName },
    ) { index, item ->
        when (item) {
            is SDHomeSectionItemModel.BasicCard -> HomeListBasicCard(
                card = item.card,
                onClick = { actions.onBasicCardClick(item.card) },
                onFavoriteClick = { actions.onBasicCardFavoriteClick(item.card) },
            )
            is SDHomeSectionItemModel.EmptyCard -> HomeListEmptyCard(card = item.card)
            is SDHomeSectionItemModel.AdMob -> if (style == HomeSectionListStyle.CURATION) {
                HomeCurationSectionAdMob(card = item.card, onLoadFailed = actions.onAdMobLoadFailed)
            } else {
                HomeSectionAdMobCard(
                    card = item.card,
                    style = style,
                    onClick = actions.onAdMobClick,
                    onLoadFailed = actions.onAdMobLoadFailed,
                )
            }
            is SDHomeSectionItemModel.AdCard -> SDAdListCard(model = item.card, onClick = actions.onAdCardClick)
            is SDHomeSectionItemModel.Carousel -> HomeSectionCarousel(
                carousel = item,
                carousels = carousels,
                listState = listStates.carouselListState(item.carouselId),
                listStates = listStates,
                actions = actions,
            )
            is SDHomeSectionItemModel.ContentCard -> FeedCard(
                card = item,
                onClick = { actions.onContentCardClick(item) },
                onImageClick = { blockIndex, imageIndex -> actions.onContentImageClick(item, blockIndex, imageIndex) },
                modifier = Modifier.padding(style.contentCardPadding),
            )
            is SDHomeSectionItemModel.ActionCard -> HomeSectionActionCard(
                card = item,
                placement = HomeActionCardPlacement.of(items = visibleItems, index = index),
                onButtonClick = actions.onActionCardButtonClick,
            )
        }
    }
}

@Composable
private fun HomeSectionActionCard(
    card: SDHomeSectionItemModel.ActionCard,
    placement: HomeActionCardPlacement,
    onButtonClick: (SDActionEvent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SDActionCard(
            model = card,
            onButtonClick = onButtonClick,
            modifier = Modifier.padding(
                start = ACTION_CARD_HORIZONTAL_PADDING,
                end = ACTION_CARD_HORIZONTAL_PADDING,
                top = placement.topPaddingDp.dp,
                bottom = placement.bottomPaddingDp.dp,
            ),
        )
        if (placement.showsDivider) HorizontalDivider(thickness = 1.dp, color = Gray10)
    }
}

@Composable
internal fun HomeSectionVisibleItemsEffect(
    listState: LazyListState,
    items: List<SDHomeSectionItemModel>,
    tracker: HomeListVisibleCardTracker,
    onVisible: (SDHomeSectionItemModel) -> Unit,
) {
    val currentItems by rememberUpdatedState(items)
    val currentOnVisible by rememberUpdatedState(onVisible)
    LaunchedEffect(listState, tracker) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val itemsByKey = currentItems.associateBy { it.key }
            layoutInfo.visibleItemsInfo
                .filter { it.offset < layoutInfo.viewportEndOffset && it.offset + it.size > layoutInfo.viewportStartOffset }
                .mapNotNull { itemsByKey[it.key] }
        }.collect { visible ->
            val entered = tracker.update(visible.map { it.key }).toSet()
            visible.filter { it.key in entered }.forEach { currentOnVisible(it) }
        }
    }
}

@Composable
private fun HomeSectionCarousel(
    carousel: SDHomeSectionItemModel.Carousel,
    carousels: HomeCarouselsUiState,
    listState: LazyListState,
    listStates: HomeSectionListStates,
    actions: HomeSectionItemActions,
) {
    val state = carousels.carousels[carousel.carouselId]
    val failedAdIds = listStates.failedCarouselAdIds(carousel.carouselId)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val carouselWidthDp = (maxWidth - SDHomeCurationDefaults.HorizontalPadding * 2).value.toInt()
        val cards = state?.cards?.cards ?: carousel.cards
        val hiddenAdIds = failedAdIds + cards.filterIsInstance<SDAdMobCardModel>()
            .filter { HomeCurationAdPolicy.dimensions(it.height, carouselWidthDp) == null }
            .map { it.cardId }
        SDHomeCurationCarousel(
            model = carousel,
            cards = cards,
            selectedCategoryId = state?.selectedCategoryId ?: carousel.defaultCategoryId,
            onCategoryClick = { actions.onCarouselCategoryClick(carousel, it) },
            onCardClick = actions.onCarouselCardClick,
            listState = listState,
            onHeaderAction = actions.onCarouselHeaderAction,
            adMobContent = { card ->
                HomeCurationAdMobCard(
                    card = card,
                    availableWidthDp = carouselWidthDp,
                    onLoadFailed = { failedId -> listStates.markCarouselAdFailed(carousel.carouselId, failedId) },
                )
            },
            adMobCardWidth = 320.dp,
            hiddenAdCardIds = hiddenAdIds,
            emptyContent = { HomeCurationStatus(isEmpty = true) },
            stateContent = {
                if (state?.isLoading == true) {
                    HomeCurationStatus(isLoading = true)
                } else if (state?.errorMessage != null) {
                    HomeCurationStatus(onRetry = { actions.onCarouselRetry(carousel) })
                }
            },
            onCardVisible = { actions.onCarouselCardVisible(carousel.carouselId, it.cardId, it.impressionLog) },
            onAdCardClick = actions.onAdCardClick,
            onAdCardVisible = { actions.onCarouselCardVisible(carousel.carouselId, it.cardId, it.impressionLog) },
        )
    }
}

@Composable
private fun HomeCurationSectionAdMob(card: SDAdMobCardModel, onLoadFailed: (SDAdMobCardModel) -> Unit) {
    val currentOnLoadFailed by rememberUpdatedState(onLoadFailed)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val availableWidthDp = maxWidth.value.toInt()
        if (HomeCurationAdPolicy.dimensions(card.height, availableWidthDp) == null) return@BoxWithConstraints
        Box(modifier = Modifier.fillMaxWidth().height(card.height.coerceAtLeast(0).dp)) {
            HomeCurationAdMobCard(
                card = card,
                availableWidthDp = availableWidthDp,
                onLoadFailed = { currentOnLoadFailed(card) },
            )
        }
    }
}

@Composable
private fun HomeSectionAdMobCard(
    card: SDAdMobCardModel,
    style: HomeSectionListStyle,
    onClick: (SDAdMobCardModel) -> Unit,
    onLoadFailed: (SDAdMobCardModel) -> Unit,
) {
    val context = LocalContext.current
    val currentCard by rememberUpdatedState(card)
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLoadFailed by rememberUpdatedState(onLoadFailed)
    val fallbackAdUnitId = context.getString(style.adMobFallbackUnitRes)
    SduiAdMobSlot(
        adUnitId = AdMobUnitId.resolve(serverUnitId = card.adUnitId, fallbackUnitId = fallbackAdUnitId, isDebug = BuildConfig.DEBUG),
        fallbackAdUnitId = fallbackAdUnitId,
        heightDp = SDAdMobSlotHeight.resolve(card.height),
        adListener = remember {
            object : AdListener() {
                override fun onAdLoaded() {
                    Log.d(HomeSectionAdMobTag, "loaded card=${currentCard.cardId}")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.d(HomeSectionAdMobTag, "failed card=${currentCard.cardId} code=${error.code} ${error.message}")
                    currentOnLoadFailed(currentCard)
                }

                override fun onAdClicked() = currentOnClick(currentCard)
            }
        },
        modifier = Modifier
            .padding(style.adMobPadding)
            .then(if (style == HomeSectionListStyle.NEARBY) Modifier.background(ColorWhite) else Modifier),
    )
}
