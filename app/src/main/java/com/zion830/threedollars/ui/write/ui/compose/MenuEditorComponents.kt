package com.zion830.threedollars.ui.write.ui.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import base.compose.AppTextField
import base.compose.ColorWhite
import base.compose.Gray10
import base.compose.Gray100
import base.compose.Gray20
import base.compose.Gray40
import base.compose.Gray60
import base.compose.Gray70
import base.compose.Gray95
import base.compose.PretendardFontFamily
import base.compose.Red
import coil3.compose.AsyncImage
import com.threedollar.common.R as CommonR
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

private const val MENU_NUMBER_MAX_LENGTH = 9

@Composable
internal fun MenuCategoryTabRow(
    categories: List<SelectCategoryModel>,
    selectedCategoryId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    onFilterClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorWhite),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                items(categories, key = { it.menuType.categoryId }) { category ->
                    MenuCategoryTab(
                        name = category.menuType.name,
                        isSelected = category.menuType.categoryId == selectedCategoryId,
                        onClick = { onSelect(category.menuType.categoryId) },
                    )
                }
            }
            if (onFilterClick != null) {
                Icon(
                    painter = painterResource(DesignSystemR.drawable.ic_menu_category_filter),
                    contentDescription = stringResource(CommonR.string.add_store_food_category),
                    tint = Gray70,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .size(20.dp)
                        .clickable(onClick = onFilterClick),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Gray20),
        )
    }
}

@Composable
private fun MenuCategoryTab(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.W700 else FontWeight.W500,
            fontFamily = PretendardFontFamily,
            color = if (isSelected) Gray100 else Gray60,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (isSelected) Gray100 else Color.Transparent),
        )
    }
}

@Composable
internal fun MenuCategoryStickyHeader(
    categories: List<SelectCategoryModel>,
    selectedCategory: SelectCategoryModel?,
    onSelect: (String) -> Unit,
    onAddMenu: (categoryId: String) -> Unit,
    modifier: Modifier = Modifier,
    onFilterClick: (() -> Unit)? = null,
) {
    Column(modifier = modifier) {
        MenuCategoryTabRow(
            categories = categories,
            selectedCategoryId = selectedCategory?.menuType?.categoryId,
            onSelect = onSelect,
            onFilterClick = onFilterClick,
        )
        if (selectedCategory != null) {
            MenuCategoryAddHeader(
                selectCategory = selectedCategory,
                onAddMenu = { onAddMenu(selectedCategory.menuType.categoryId) },
            )
        }
    }
}

@Composable
private fun MenuCategoryAddHeader(
    selectCategory: SelectCategoryModel,
    onAddMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorWhite),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = selectCategory.menuType.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = selectCategory.menuType.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.W700,
                fontFamily = PretendardFontFamily,
                color = Gray95,
                modifier = Modifier.weight(1f),
            )
            MenuAddPillButton(onClick = onAddMenu)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Gray20),
        )
    }
}

internal fun LazyListScope.menuCategoryEditorItems(
    selectCategory: SelectCategoryModel,
    reorderState: MenuReorderState,
    onRemoveMenu: (Int) -> Unit,
    onMoveMenu: (fromIndex: Int, toIndex: Int) -> Unit,
    onUpdateMenu: (index: Int, name: String, price: String, count: Int?) -> Unit,
) {
    val categoryId = selectCategory.menuType.categoryId
    val menus = selectCategory.menuDetail.orEmpty()
    val rowKeys = reorderState.rowKeys(categoryId, menus)
    menus.forEachIndexed { index, menu ->
        val rowKey = rowKeys[index]
        item(key = rowKey) {
            val currentOnMoveMenu by rememberUpdatedState(onMoveMenu)
            val haptic = LocalHapticFeedback.current
            DisposableEffect(rowKey) {
                onDispose { if (reorderState.draggingKey == rowKey) reorderState.endDrag() }
            }
            MenuInputRow(
                index = index,
                menu = menu,
                canRemove = menus.size > 1,
                onRemove = {
                    reorderState.onMenuRemoved(categoryId, index)
                    onRemoveMenu(index)
                },
                onUpdateName = { name -> onUpdateMenu(index, name, menu.price.orEmpty(), menu.count) },
                onUpdatePrice = { price -> onUpdateMenu(index, menu.name.orEmpty(), price, menu.count) },
                onUpdateCount = { count -> onUpdateMenu(index, menu.name.orEmpty(), menu.price.orEmpty(), count) },
                dragHandleModifier = Modifier
                    .menuDragHandle(reorderState, categoryId, rowKey, haptic) { from, to -> currentOnMoveMenu(from, to) }
                    .menuMoveAccessibilityActions(
                        moveUpLabel = stringResource(CommonR.string.add_store_menu_move_up),
                        moveDownLabel = stringResource(CommonR.string.add_store_menu_move_down),
                        canMoveUp = index > 0,
                        canMoveDown = index < menus.lastIndex,
                    ) { offset -> reorderState.moveByAccessibility(categoryId, index, index + offset, currentOnMoveMenu) },
                modifier = Modifier
                    .then(
                        if (reorderState.isMoving(rowKey)) {
                            Modifier.zIndex(1f)
                        } else {
                            Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                        },
                    )
                    .graphicsLayer { translationY = reorderState.translationOf(rowKey) }
                    .background(ColorWhite)
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp),
            )
        }
    }
    item(key = "$MENU_BOTTOM_KEY_PREFIX-$categoryId") {
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
internal fun rememberScrollToAddedMenu(listState: LazyListState, selectCategory: SelectCategoryModel?): () -> Unit {
    val categoryId = selectCategory?.menuType?.categoryId
    val menuCount = selectCategory?.menuDetail?.size ?: 0
    var pendingAdd by remember { mutableStateOf<Pair<String, Int>?>(null) }
    LaunchedEffect(categoryId, menuCount) {
        val (pendingCategoryId, countBeforeAdd) = pendingAdd ?: return@LaunchedEffect
        pendingAdd = null
        if (categoryId == pendingCategoryId && menuCount > countBeforeAdd) {
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }
    return { if (categoryId != null) pendingAdd = categoryId to menuCount }
}

@Composable
private fun MenuAddPillButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(Gray70)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_menu_add_small),
            contentDescription = null,
            tint = Gray10,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(CommonR.string.add_store_add_menu),
            fontSize = 12.sp,
            fontWeight = FontWeight.W700,
            fontFamily = PretendardFontFamily,
            color = Gray10,
        )
    }
}

@Composable
private fun MenuInputRow(
    index: Int,
    menu: UserStoreMenuModel,
    canRemove: Boolean,
    onRemove: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdatePrice: (String) -> Unit,
    onUpdateCount: (Int?) -> Unit,
    dragHandleModifier: Modifier,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(CommonR.string.add_store_menu_format, index + 1),
                fontSize = 14.sp,
                fontWeight = FontWeight.W600,
                fontFamily = PretendardFontFamily,
                color = Gray100,
                modifier = Modifier.weight(1f),
            )
            if (canRemove) {
                Text(
                    text = stringResource(CommonR.string.delete),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W600,
                    fontFamily = PretendardFontFamily,
                    color = Red,
                    modifier = Modifier.clickable(onClick = onRemove),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    painter = painterResource(DesignSystemR.drawable.ic_drag_handle),
                    contentDescription = stringResource(CommonR.string.add_store_menu_reorder),
                    tint = Gray40,
                    modifier = Modifier
                        .size(24.dp)
                        .then(dragHandleModifier),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AppTextField(
            value = menu.name.orEmpty(),
            onValueChange = onUpdateName,
            placeholder = stringResource(CommonR.string.add_store_menu_name_placeholder),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            var countText by remember(menu.count) { mutableStateOf(menu.count?.toString().orEmpty()) }
            var priceText by remember(menu.price) { mutableStateOf(menu.price?.takeIf { it != "-" }.orEmpty()) }

            AppTextField(
                value = countText,
                onValueChange = { newValue ->
                    if (newValue.isMenuNumber()) {
                        countText = newValue
                        onUpdateCount(newValue.toIntOrNull())
                    }
                },
                placeholder = stringResource(CommonR.string.add_store_count_placeholder),
                suffix = stringResource(CommonR.string.unit_count),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(90.dp),
            )
            AppTextField(
                value = priceText,
                onValueChange = { newValue ->
                    if (newValue.isMenuNumber()) {
                        priceText = newValue
                        onUpdatePrice(newValue)
                    }
                },
                placeholder = stringResource(CommonR.string.add_store_price_placeholder),
                suffix = stringResource(CommonR.string.unit_currency_won),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun String.isMenuNumber(): Boolean = all { it.isDigit() } && length <= MENU_NUMBER_MAX_LENGTH

@Composable
internal fun MenuImageAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ColorWhite)
            .border(BorderStroke(1.dp, Gray20), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(CommonR.string.menu_extraction_add_by_image),
            fontSize = 14.sp,
            fontWeight = FontWeight.W600,
            fontFamily = PretendardFontFamily,
            color = Gray70,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_menu_extraction_add_image),
            contentDescription = null,
            tint = Gray70,
            modifier = Modifier.size(18.dp),
        )
    }
}
