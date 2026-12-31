package com.zion830.threedollars.ui.interestarea.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import base.compose.AppTop
import base.compose.AppTopTheme
import base.compose.ColorWhite
import base.compose.Gray100
import base.compose.Gray40
import base.compose.Gray50
import base.compose.Gray80
import base.compose.Gray95
import base.compose.PretendardFontFamily
import base.compose.Red
import base.compose.dpToSp
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.zion830.threedollars.core.ui.component.compose.LottieFishLoading
import com.zion830.threedollars.core.ui.component.compose.components.noRippleClickable
import com.zion830.threedollars.ui.dialog.category.StoreCategory
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAddress
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListUiState
import com.zion830.threedollars.ui.interestarea.model.InterestAreaRadius
import com.zion830.threedollars.ui.interestarea.model.categoryNames
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import com.threedollar.common.R as CommonR

private val RowShape = RoundedCornerShape(12.dp)
private const val PAGING_TRIGGER_DISTANCE = 3

@Composable
internal fun InterestAreaListScreen(
    state: InterestAreaListUiState,
    categories: List<StoreCategory>,
    onIntent: (InterestAreaListIntent) -> Unit,
    onAreaClick: (InterestAreaModel) -> Unit,
    onBack: () -> Unit,
) {
    val listState = rememberLazyListState()
    PagingTrigger(
        listState = listState,
        canLoadMore = state.canLoadMore,
        onLoadNextPage = { onIntent(InterestAreaListIntent.OnLoadNextPage) },
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Gray100)
            .statusBarsPadding(),
    ) {
        AppTop(
            title = stringResource(CommonR.string.interest_area_list_title),
            theme = AppTopTheme.Dark,
            onBackClick = onBack,
            backContentDescription = stringResource(CommonR.string.cd_back),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { ListHeader(state = state) }
            items(items = state.areas, key = { it.interestAreaId }) { area ->
                AreaRow(
                    area = area,
                    categories = categories,
                    onClick = { onAreaClick(area) },
                    onDeleteClick = { onIntent(InterestAreaListIntent.OnDeleteClick(area)) },
                )
            }
            when {
                state.isLoading -> item { ListLoading() }
                state.hasLoadFailed -> item { ListRetry(onClick = { onIntent(InterestAreaListIntent.OnRetryClick) }) }
                state.isEmpty -> item { ListEmpty() }
            }
            if (state.areas.isNotEmpty()) {
                item {
                    ListText(
                        text = stringResource(CommonR.string.interest_area_list_footer),
                        color = Gray40,
                        sizeDp = 12,
                    )
                }
            }
            item { Spacer(modifier = Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun ListHeader(state: InterestAreaListUiState) {
    Column(
        modifier = Modifier.padding(bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ListText(
                text = stringResource(CommonR.string.interest_area_list_section_title),
                color = ColorWhite,
                sizeDp = 16,
                weight = FontWeight.Bold,
            )
            if (state.hasLoaded) {
                val countRes = if (state.hasMore) {
                    CommonR.string.interest_area_list_count_more
                } else {
                    CommonR.string.interest_area_list_count
                }
                ListText(
                    text = stringResource(countRes, state.areas.size),
                    color = Red,
                    sizeDp = 16,
                    weight = FontWeight.Bold,
                )
            }
        }
        ListText(
            text = stringResource(CommonR.string.interest_area_list_section_description),
            color = Gray50,
            sizeDp = 13,
        )
    }
}

@Composable
private fun AreaRow(
    area: InterestAreaModel,
    categories: List<StoreCategory>,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray95, RowShape)
            .noRippleClickable(onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val place = area.name ?: stringResource(
                CommonR.string.interest_area_near,
                InterestAreaAddress.withoutRegion(area.address),
            )
            ListText(
                text = stringResource(
                    CommonR.string.interest_area_list_item_title,
                    place,
                    InterestAreaRadius.kilometers(area.radiusMeters),
                ),
                color = ColorWhite,
                sizeDp = 16,
                weight = FontWeight.Bold,
            )
            area.categoryText(categories)?.let { ListText(text = it, color = Gray50, sizeDp = 12) }
        }
        ListText(
            text = stringResource(CommonR.string.delete),
            color = ColorWhite,
            sizeDp = 13,
            weight = FontWeight.Medium,
            modifier = Modifier
                .background(Gray80, RoundedCornerShape(8.dp))
                .noRippleClickable(onClick = onDeleteClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun InterestAreaModel.categoryText(categories: List<StoreCategory>): String? {
    val target = storeTarget ?: return null
    if (target.isAllCategories) return stringResource(CommonR.string.interest_area_all_categories)
    return target.categoryNames(categories).takeIf { it.isNotBlank() }
}

@Composable
private fun ListLoading() {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        LottieFishLoading(modifier = Modifier.size(72.dp))
    }
}

@Composable
private fun ListRetry(onClick: () -> Unit) {
    ListText(
        text = stringResource(CommonR.string.interest_area_list_retry),
        color = ColorWhite,
        sizeDp = 13,
        weight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray80, RowShape)
            .noRippleClickable(onClick = onClick)
            .padding(12.dp),
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ListEmpty() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray95, RowShape)
            .padding(vertical = 40.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ListText(
            text = stringResource(CommonR.string.interest_area_list_empty_title),
            color = ColorWhite,
            sizeDp = 15,
            weight = FontWeight.Bold,
        )
        ListText(
            text = stringResource(CommonR.string.interest_area_list_empty_description),
            color = Gray50,
            sizeDp = 13,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PagingTrigger(
    listState: LazyListState,
    canLoadMore: Boolean,
    onLoadNextPage: () -> Unit,
) {
    LaunchedEffect(listState, canLoadMore) {
        if (!canLoadMore) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo }
            .map { layout ->
                val lastVisibleIndex = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
                layout.totalItemsCount > 0 && lastVisibleIndex >= layout.totalItemsCount - PAGING_TRIGGER_DISTANCE
            }
            .distinctUntilChanged()
            .filter { it }
            .collect { onLoadNextPage() }
    }
}

@Composable
private fun ListText(
    text: String,
    color: Color,
    sizeDp: Int,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = PretendardFontFamily,
        fontWeight = weight,
        fontSize = dpToSp(sizeDp),
        lineHeight = dpToSp(sizeDp * 3 / 2),
        textAlign = textAlign,
    )
}
