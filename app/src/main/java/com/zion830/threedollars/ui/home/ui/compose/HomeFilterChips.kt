package com.zion830.threedollars.ui.home.ui.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import base.compose.ColorWhite
import base.compose.Gray30
import base.compose.Gray70
import base.compose.Pink
import base.compose.dpToSp
import coil3.compose.AsyncImage
import com.threedollar.common.compose.utils.toColor
import com.threedollar.common.sdui.model.element.SDTextModel as SduiTextModel
import com.threedollar.common.serverdriven.ext.displayText
import com.threedollar.common.serverdriven.model.HomeFilterCurrentCategory
import com.threedollar.common.serverdriven.model.SDButtonModel
import com.threedollar.common.serverdriven.model.SDChipModel
import com.threedollar.common.serverdriven.model.SDImageModel
import com.threedollar.common.serverdriven.model.SDLinkModel
import com.threedollar.common.serverdriven.model.SDSurfaceStyleModel
import com.threedollar.common.serverdriven.model.SDTextModel
import com.zion830.threedollars.core.ui.sdui.element.SDText
import com.zion830.threedollars.ui.home.data.ChipAction
import com.zion830.threedollars.ui.home.data.HomeFilterCellType
import kotlinx.coroutines.launch
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

@Composable
fun HomeFilterChipsRow(
    cells: List<HomeFilterCellType>,
    onCategoryClick: () -> Unit,
    onRadioClick: (paramKey: String, optionIndex: Int) -> Unit,
    onActionClick: (SDLinkModel) -> Unit,
    onCloseSelectedCategoryClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 0.dp),
) {
    var pendingRadioReveal by remember { mutableStateOf<PendingRadioChipReveal?>(null) }
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = contentPadding,
    ) {
        items(
            items = cells,
            key = { it.stableHomeFilterKey() },
            contentType = { it.homeFilterContentType() },
        ) { cell ->
            val radioAction = (cell as? HomeFilterCellType.Chip)?.action as? ChipAction.SelectRadio
            val shouldReveal = pendingRadioReveal?.let { pending ->
                radioAction?.paramKey == pending.paramKey && cell.stableHomeFilterKey() != pending.previousKey
            } == true
            HomeFilterCell(
                cell = cell,
                onCategoryClick = onCategoryClick,
                onRadioClick = { paramKey, optionIndex ->
                    pendingRadioReveal = PendingRadioChipReveal(paramKey, cell.stableHomeFilterKey())
                    onRadioClick(paramKey, optionIndex)
                },
                onActionClick = onActionClick,
                onCloseSelectedCategoryClick = onCloseSelectedCategoryClick,
                revealAfterPlacement = shouldReveal,
                onRevealRequested = { pendingRadioReveal = null },
            )
        }
    }
}

@Composable
private fun HomeFilterCell(
    cell: HomeFilterCellType,
    onCategoryClick: () -> Unit,
    onRadioClick: (paramKey: String, optionIndex: Int) -> Unit,
    onActionClick: (SDLinkModel) -> Unit,
    onCloseSelectedCategoryClick: () -> Unit,
    revealAfterPlacement: Boolean,
    onRevealRequested: () -> Unit,
) {
    when (cell) {
        is HomeFilterCellType.Chip -> HomeFilterActionChip(
            chip = cell.chip,
            revealAfterPlacement = revealAfterPlacement,
            onRevealRequested = onRevealRequested,
            onClick = {
                when (val action = cell.action) {
                    ChipAction.OpenCategoryFilter -> onCategoryClick()
                    is ChipAction.SelectRadio -> onRadioClick(action.paramKey, action.optionIndex)
                    is ChipAction.DeepLink -> onActionClick(action.link)
                }
            },
        )

        is HomeFilterCellType.SelectedCategoryChip -> HomeFilterSelectedCategoryChip(
            chip = cell.chip,
            current = cell.current,
            onCloseClick = onCloseSelectedCategoryClick,
        )

        is HomeFilterCellType.Button -> HomeFilterButtonChip(
            button = cell.button,
            onClick = {
                cell.button.link?.let(onActionClick)
            },
        )
    }
}

@Composable
private fun HomeFilterActionChip(
    chip: SDChipModel,
    revealAfterPlacement: Boolean,
    onRevealRequested: () -> Unit,
    onClick: () -> Unit,
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    var hasRequestedReveal by remember { mutableStateOf(false) }
    HomeFilterChipSurface(
        style = chip.style,
        contentDescription = chip.accessibilityText(),
        modifier = Modifier
            .bringIntoViewRequester(bringIntoViewRequester)
            .onGloballyPositioned {
                if (revealAfterPlacement && !hasRequestedReveal) {
                    hasRequestedReveal = true
                    onRevealRequested()
                    coroutineScope.launch { bringIntoViewRequester.bringIntoView() }
                }
            }
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        HomeFilterChipContent(chip = chip)
    }
}

@Composable
private fun HomeFilterSelectedCategoryChip(
    chip: SDChipModel,
    current: HomeFilterCurrentCategory?,
    onCloseClick: () -> Unit,
) {
    val textColor = chip.text.fontColor.toColor(fallback = Pink)
    HomeFilterChipSurface(
        style = current?.style ?: chip.style ?: DEFAULT_SELECTED_CATEGORY_STYLE,
        contentDescription = chip.accessibilityText(),
    ) {
        HomeFilterChipContent(chip = chip, textAppearance = current.selectedCategoryTextAppearance())
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onCloseClick)
                .semantics {
                    contentDescription = "카테고리 필터 해제"
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = DesignSystemR.drawable.ic_close_chip),
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun HomeFilterButtonChip(
    button: SDButtonModel,
    onClick: () -> Unit,
) {
    HomeFilterChipSurface(
        style = button.style,
        contentDescription = button.text.displayText(),
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        button.image?.let { image ->
            HomeFilterImage(image = image)
            Spacer(modifier = Modifier.width(4.dp))
        }
        HomeFilterText(text = button.text)
    }
}

@Composable
private fun HomeFilterChipSurface(
    style: SDSurfaceStyleModel?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val backgroundColor = style?.backgroundColor.toColor(fallback = ColorWhite)
    val border = style?.border
    val borderWidth = (border?.width ?: 1.0).dp
    val borderColor = border?.color.toColor(fallback = Gray30)
    val borderModifier = if (borderWidth.value > 0f) {
        Modifier.border(BorderStroke(borderWidth, borderColor), shape)
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(shape)
            .background(backgroundColor)
            .then(borderModifier)
            .then(modifier)
            .padding(horizontal = 10.dp)
            .semantics {
                this.contentDescription = contentDescription
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun HomeFilterChipContent(
    chip: SDChipModel,
    textAppearance: HomeFilterTextAppearance = DefaultHomeFilterTextAppearance,
) {
    chip.image?.let { image ->
        HomeFilterImage(image = image)
        Spacer(modifier = Modifier.width(4.dp))
    }
    HomeFilterText(text = chip.text, appearance = textAppearance)
    chip.additionalText?.let { additionalText ->
        Spacer(modifier = Modifier.width(4.dp))
        HomeFilterText(text = additionalText, appearance = textAppearance)
    }
}

@Composable
private fun HomeFilterImage(image: SDImageModel) {
    AsyncImage(
        model = image.url,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(
                width = (image.style?.width ?: 20.0).dp,
                height = (image.style?.height ?: 20.0).dp,
            ),
    )
}

@Composable
private fun HomeFilterText(
    text: SDTextModel,
    appearance: HomeFilterTextAppearance = DefaultHomeFilterTextAppearance,
) {
    val fontScale = LocalDensity.current.fontScale
    SDText(
        model = SduiTextModel(text = text.text, isHtml = text.isHtml, fontColor = text.fontColor),
        color = text.fontColor.toColor(fallback = Gray70),
        fontWeight = text.fontWeight.toServerDrivenFontWeight(appearance.fontWeight),
        fontSize = (appearance.fontSizeDp / fontScale).sp,
        lineHeight = dpToSp(20),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun SDChipModel.accessibilityText(): String {
    val mainText = text.displayText()
    val additional = additionalText?.displayText()
    return listOfNotNull(mainText.takeIf { it.isNotBlank() }, additional?.takeIf { it.isNotBlank() })
        .joinToString(" ")
}

private data class PendingRadioChipReveal(
    val paramKey: String,
    val previousKey: String,
)

private fun HomeFilterCellType.stableHomeFilterKey(): String = when (this) {
    is HomeFilterCellType.Chip -> when (val action = action) {
        ChipAction.OpenCategoryFilter -> "category:${chip.text.text}"
        is ChipAction.SelectRadio -> "radio:${action.paramKey}:${action.optionIndex}:${chip.text.text}"
        is ChipAction.DeepLink -> "link:${action.link.type}:${action.link.link}:${chip.text.text}"
    }

    is HomeFilterCellType.SelectedCategoryChip -> "selected-category:${chip.text.text}:${chip.image?.url}"
    is HomeFilterCellType.Button -> "button:${button.link?.type}:${button.link?.link}:${button.text.text}"
}

private fun HomeFilterCellType.homeFilterContentType(): String = when (this) {
    is HomeFilterCellType.Chip -> "chip"
    is HomeFilterCellType.SelectedCategoryChip -> "selected-category-chip"
    is HomeFilterCellType.Button -> "button"
}

private val DEFAULT_SELECTED_CATEGORY_STYLE = SDSurfaceStyleModel(
    backgroundColor = "#FFEFEF",
    border = com.threedollar.common.serverdriven.model.SDBorderModel(color = "#FF8181", width = 1.0),
)
