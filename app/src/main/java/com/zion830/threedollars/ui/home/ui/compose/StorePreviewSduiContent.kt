package com.zion830.threedollars.ui.home.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import base.compose.Gray100
import base.compose.Pink
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDImageModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDSectionModel
import com.threedollar.common.sdui.model.section.SDStoreAdmobSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewMoreSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewSectionModel
import com.zion830.threedollars.core.ui.sdui.section.store.SDStoreAdmobSection
import com.zion830.threedollars.core.ui.sdui.section.store.SDStorePreviewMoreSection
import com.zion830.threedollars.core.ui.sdui.section.store.SDStorePreviewMoreSectionDefaults
import com.zion830.threedollars.core.ui.sdui.section.store.SDStorePreviewSection
import com.zion830.threedollars.core.ui.sdui.section.store.SDStorePreviewSectionSlots
import com.zion830.threedollars.core.ui.sdui.section.store.SDStoreSection
import com.zion830.threedollars.core.ui.sdui.section.store.SDStoreSectionSlots
import com.zion830.threedollars.ui.ads.StoreAdMobBanner
import com.zion830.threedollars.ui.storeDetail.sdui.model.StorePreviewSections
import com.zion830.threedollars.ui.storeDetail.sdui.ui.storeDetailSduiSlots
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

@Composable
internal fun StorePreviewSduiContent(
    preview: SDStorePreviewSectionModel,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClose: () -> Unit,
    onAction: (SDActionEvent) -> Unit,
    onImageClick: (imageUrls: List<String>, index: Int) -> Unit,
    onAddPhotoClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    collapsedContentModifier: Modifier = Modifier,
    showHeaderButtons: Boolean = true,
    sections: List<SDSectionModel> = emptyList(),
    onAdClick: (SDLogModel?) -> Unit = {},
    onDetailSectionAction: (SDActionEvent) -> Unit = {},
    onImpression: (key: String, log: SDLogModel) -> Unit = { _, _ -> },
) {
    val canSave = preview.additionalInfos != null
    val buttonCount = if (canSave) 2 else 1
    val headerTrailingWidth = if (showHeaderButtons) {
        StorePreviewIconButtonSize * buttonCount + StorePreviewIconButtonGap * buttonCount
    } else {
        0.dp
    }
    val slots = remember(showHeaderButtons, canSave, isFavorite, onAddPhotoClick, collapsedContentModifier) {
        SDStorePreviewSectionSlots(
            headerTrailing = if (showHeaderButtons) {
                {
                    Row(horizontalArrangement = Arrangement.spacedBy(StorePreviewIconButtonGap)) {
                        if (canSave) {
                            StorePreviewIconButton(
                                iconRes = if (isFavorite) {
                                    DesignSystemR.drawable.ic_bookmark_solid
                                } else {
                                    DesignSystemR.drawable.ic_bookmark_line
                                },
                                tint = if (isFavorite) Pink else Gray100,
                                onClick = onFavoriteClick,
                            )
                        }
                        StorePreviewIconButton(
                            iconRes = DesignSystemR.drawable.ic_store_preview_close,
                            tint = Gray100,
                            onClick = onClose,
                        )
                    }
                }
            } else {
                null
            },
            headerTrailingWidth = headerTrailingWidth,
            imagesTrailing = onAddPhotoClick?.let { onAdd -> { rowHeight -> AddPhotoTile(tileSize = rowHeight, onClick = onAdd) } },
            bodiesAsCarousel = true,
            summaryModifier = collapsedContentModifier,
        )
    }
    val orderedSections = sections.takeIf { list -> list.any { it is SDStorePreviewSectionModel } } ?: listOf(preview)
    val moreIndex = orderedSections.indexOfLast { it is SDStorePreviewMoreSectionModel }
    val more = orderedSections.getOrNull(moreIndex) as? SDStorePreviewMoreSectionModel
    PeekBottomLayout(
        peekHeight = SDStorePreviewMoreSectionDefaults.PeekHeight,
        modifier = modifier,
        body = {
            StorePreviewBody(
                sections = orderedSections,
                previewContent = {
                    SDStorePreviewSection(
                        model = preview,
                        onAction = onAction,
                        onImageClick = { images, imageIndex -> onImageClick(images.mapNotNull { it.url }, imageIndex) },
                        slots = slots,
                    )
                },
                onAdClick = onAdClick,
                onDetailSectionAction = onDetailSectionAction,
                onImpression = onImpression,
            )
        },
        peek = more?.let { section ->
            { StorePreviewMoreSection(index = moreIndex, section = section, onImpression = onImpression) }
        },
    )
}

@Composable
private fun StorePreviewBody(
    sections: List<SDSectionModel>,
    previewContent: @Composable () -> Unit,
    onAdClick: (SDLogModel?) -> Unit,
    onDetailSectionAction: (SDActionEvent) -> Unit,
    onImpression: (key: String, log: SDLogModel) -> Unit,
) {
    val detailSlots = remember { storeDetailSduiSlots(onAdClick = {}) }
    Column {
        sections.forEachIndexed { index, section ->
            if (section is SDStorePreviewMoreSectionModel) return@forEachIndexed
            if (StorePreviewSections.hasGapBefore(sections.getOrNull(index - 1), section)) {
                Spacer(modifier = Modifier.height(StorePreviewSectionSpacing))
            }
            StorePreviewSectionImpression(index = index, section = section, onImpression = onImpression)
            when (section) {
                is SDStorePreviewSectionModel -> previewContent()
                is SDStoreAdmobSectionModel -> SDStoreAdmobSection(
                    model = section,
                    adContent = { card, adModifier -> StoreAdMobBanner(card = card, onAdClick = onAdClick, modifier = adModifier) },
                )
                else -> StorePreviewDetailSection(
                    index = index,
                    section = section,
                    onAction = onDetailSectionAction,
                    onImageClick = { _, _ -> onDetailSectionAction(SDActionEvent()) },
                    slots = detailSlots,
                    onImpression = onImpression,
                )
            }
        }
    }
}

@Composable
private fun PeekBottomLayout(
    peekHeight: Dp,
    body: @Composable () -> Unit,
    peek: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            body()
            peek?.invoke()
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val bodyPlaceable = measurables[0].measure(childConstraints)
        val peekPlaceable = measurables.getOrNull(1)?.measure(childConstraints)
        val width = maxOf(bodyPlaceable.width, peekPlaceable?.width ?: 0).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = StorePreviewSections.peekLayoutHeight(
            bodyPx = bodyPlaceable.height,
            peekPx = peekPlaceable?.height,
            maxPeekPx = peekHeight.roundToPx(),
        ).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            bodyPlaceable.placeRelative(0, 0)
            peekPlaceable?.placeRelative(0, bodyPlaceable.height)
        }
    }
}

@Composable
private fun StorePreviewMoreSection(
    index: Int,
    section: SDStorePreviewMoreSectionModel,
    onImpression: (key: String, log: SDLogModel) -> Unit,
) {
    val logs = StorePreviewSections.impressionLogs(index, section)
    LaunchedEffect(logs) {
        logs.forEach { (key, log) -> onImpression(key, log) }
    }
    SDStorePreviewMoreSection(model = section)
}

private val StorePreviewSectionSpacing = 16.dp

@Composable
private fun StorePreviewSectionImpression(
    index: Int,
    section: SDSectionModel,
    onImpression: (key: String, log: SDLogModel) -> Unit,
) {
    val logs = StorePreviewSections.impressionLogs(index, section)
    LaunchedEffect(logs) {
        logs.forEach { (key, log) -> onImpression(key, log) }
    }
}

@Composable
private fun StorePreviewDetailSection(
    index: Int,
    section: SDSectionModel,
    onAction: (SDActionEvent) -> Unit,
    onImageClick: (images: List<SDImageModel>, index: Int) -> Unit,
    slots: SDStoreSectionSlots,
    onImpression: (key: String, log: SDLogModel) -> Unit,
) {
    var isThreadPostRendered by remember(section) { mutableStateOf(false) }
    val threadPostLog = StorePreviewSections.threadPostImpressionLog(index, section)
    LaunchedEffect(threadPostLog, isThreadPostRendered) {
        if (isThreadPostRendered) threadPostLog?.let { (key, log) -> onImpression(key, log) }
    }
    SDStoreSection(
        section = section,
        onAction = onAction,
        onImageClick = onImageClick,
        slots = slots,
        onThreadPostRendered = { isThreadPostRendered = true },
    )
}
