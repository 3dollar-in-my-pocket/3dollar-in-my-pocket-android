package com.zion830.threedollars.ui.storeDetail.sdui.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import base.compose.Pink
import com.zion830.threedollars.core.ui.component.compose.components.FlowWithLifecycleEffect
import com.zion830.threedollars.core.ui.sdui.section.store.SDStoreTabSectionDefaults
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailAdLoadPolicy
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailDestination
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSduiUiEffect
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSduiUiIntent
import com.zion830.threedollars.ui.storeDetail.sdui.viewModel.StoreDetailSduiViewModel
import com.zion830.threedollars.ui.storeDetail.user.ui.compose.StoreDetailDisplayItemOverlay
import kotlinx.coroutines.launch

@Composable
fun StoreDetailSduiRoute(
    viewModel: StoreDetailSduiViewModel,
    navigator: StoreDetailSduiNavigator,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    inSheet: Boolean = false,
    collectEffects: Boolean = true,
    isDisplayed: Boolean = true,
    placeholderHeader: (@Composable () -> Unit)? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var canLoadThreadPost by remember(state.storeId) { mutableStateOf(StoreDetailAdLoadPolicy.initial(isDisplayed)) }
    LaunchedEffect(state.storeId, isDisplayed) {
        canLoadThreadPost = StoreDetailAdLoadPolicy.next(canLoad = canLoadThreadPost, isDisplayed = isDisplayed)
    }
    val currentIsDisplayed = rememberUpdatedState(isDisplayed)
    val currentCanLoadThreadPost = rememberUpdatedState(canLoadThreadPost)
    val slots = remember(viewModel) {
        storeDetailSduiSlots(
            onAdClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnAdClick(it)) },
            isDisplayed = { currentIsDisplayed.value },
            canLoadThreadPost = { currentCanLoadThreadPost.value },
        )
    }

    if (collectEffects) {
        StoreDetailSduiEffects(viewModel = viewModel, navigator = navigator, listState = listState)
    }

    Box(modifier = modifier.fillMaxSize()) {
        StoreDetailSduiContent(
            state = state,
            listState = listState,
            onBack = onBack,
            onClose = onClose,
            onFavoriteClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnFavoriteClick) },
            onAction = { viewModel.dispatch(StoreDetailSduiUiIntent.OnAction(it)) },
            onImageClick = { images, index ->
                val urls = images.mapNotNull { it.url }
                if (urls.isNotEmpty()) {
                    navigator.navigate(StoreDetailDestination.ShowImages(urls, index.coerceIn(0, urls.lastIndex)))
                }
            },
            onImpression = { key, log -> viewModel.dispatch(StoreDetailSduiUiIntent.OnImpression(key, log)) },
            slots = slots,
            placeholderHeader = placeholderHeader,
            inSheet = inSheet,
            isDisplayed = isDisplayed,
        )
        val displayItemState by viewModel.displayItemState.collectAsStateWithLifecycle()
        StoreDetailDisplayItemOverlay(
            state = displayItemState,
            onDisplayed = { viewModel.dispatch(StoreDetailSduiUiIntent.OnDisplayItemDisplayed(it)) },
            onVisitClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnVisitInducementClick(it)) },
            onReasonClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnDisappearanceReasonClick(it)) },
            onReportClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnDisappearanceReportClick) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = StoreDetailSduiDefaults.DisplayItemBottomInset),
        )
        if (state.isUploading) {
            CircularProgressIndicator(color = Pink, modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
fun StoreDetailSduiNavigationBarRoute(
    viewModel: StoreDetailSduiViewModel,
    listState: LazyListState,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StoreDetailNavigationBar(
        state = state,
        listState = listState,
        onBack = onBack,
        onFavoriteClick = { viewModel.dispatch(StoreDetailSduiUiIntent.OnFavoriteClick) },
        onClose = onClose,
        modifier = modifier,
    )
}

@Composable
fun StoreDetailSduiEffects(
    viewModel: StoreDetailSduiViewModel,
    navigator: StoreDetailSduiNavigator,
    listState: LazyListState,
    onExpandDetail: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val tabHeightPx = with(LocalDensity.current) { SDStoreTabSectionDefaults.Height.roundToPx() }
    val scrollTo: (Int) -> Unit = { index ->
        scope.launch { listState.scrollToSection(index, viewModel.state.value.sections, tabHeightPx) }
    }
    FlowWithLifecycleEffect(viewModel.effect) { effect ->
        when (effect) {
            is StoreDetailSduiUiEffect.ScrollToSection -> scrollTo(effect.index)
            is StoreDetailSduiUiEffect.ExpandDetail -> {
                onExpandDetail()
                effect.scrollIndex?.let(scrollTo)
            }
            else -> navigator.handleEffect(effect)
        }
    }
}
