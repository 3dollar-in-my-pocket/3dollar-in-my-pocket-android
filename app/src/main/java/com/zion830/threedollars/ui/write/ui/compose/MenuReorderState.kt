package com.zion830.threedollars.ui.write.ui.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val AUTO_SCROLL_EDGE = 48.dp
private val AUTO_SCROLL_MAX_STEP = 12.dp
private const val FRAME_DURATION_NANOS = 16_666_667f
internal const val MENU_BOTTOM_KEY_PREFIX = "menu-bottom"

@Composable
internal fun rememberMenuReorderState(listState: LazyListState): MenuReorderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val state = remember(listState) {
        with(density) {
            MenuReorderState(
                listState = listState,
                scope = scope,
                autoScrollEdgePx = AUTO_SCROLL_EDGE.toPx(),
                autoScrollMaxStepPx = AUTO_SCROLL_MAX_STEP.toPx(),
            )
        }
    }
    LaunchedEffect(state) { state.autoScrollWhileDragging() }
    return state
}

internal fun Modifier.menuDragHandle(
    state: MenuReorderState,
    categoryId: String,
    rowKey: String,
    haptic: HapticFeedback,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
): Modifier = pointerInput(rowKey) {
    detectDragGesturesAfterLongPress(
        onDragStart = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            state.startDrag(categoryId, rowKey, onMove)
        },
        onDrag = { change, dragAmount ->
            change.consume()
            state.dragBy(dragAmount.y)
        },
        onDragEnd = { state.endDrag() },
        onDragCancel = { state.endDrag() },
    )
}

internal fun Modifier.menuMoveAccessibilityActions(
    moveUpLabel: String,
    moveDownLabel: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveTo: (offset: Int) -> Unit,
): Modifier = semantics {
    customActions = listOfNotNull(
        CustomAccessibilityAction(moveUpLabel) {
            onMoveTo(-1)
            true
        }.takeIf { canMoveUp },
        CustomAccessibilityAction(moveDownLabel) {
            onMoveTo(1)
            true
        }.takeIf { canMoveDown },
    )
}

@Stable
internal class MenuReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val autoScrollEdgePx: Float,
    private val autoScrollMaxStepPx: Float,
) {
    private val keysByCategory = mutableMapOf<String, MenuRowKeys>()
    private var nextRowId = 0L

    var draggingKey: String? by mutableStateOf(null)
        private set
    var settlingKey: String? by mutableStateOf(null)
        private set
    private var draggingCategoryId: String? = null
    private var onMove: ((Int, Int) -> Unit)? = null
    private var dragStartOffset = 0
    private var dragDistance by mutableFloatStateOf(0f)
    private var awaitingMoveFromIndex: Int? = null
    private val settleOffset = Animatable(0f)

    fun rowKeys(categoryId: String, menus: List<UserStoreMenuModel>): List<String> =
        keysByCategory.getOrPut(categoryId) { MenuRowKeys(categoryId) { nextRowId++ } }.sync(menus)

    fun onMenuRemoved(categoryId: String, index: Int) {
        keysByCategory[categoryId]?.expectRemove(index)
    }

    fun isMoving(rowKey: String): Boolean = rowKey == draggingKey || rowKey == settlingKey

    fun translationOf(rowKey: String): Float = when (rowKey) {
        draggingKey -> visibleItem(rowKey)?.let { dragStartOffset + dragDistance - it.offset } ?: 0f
        settlingKey -> settleOffset.value
        else -> 0f
    }

    fun startDrag(categoryId: String, rowKey: String, onMove: (Int, Int) -> Unit) {
        val item = visibleItem(rowKey) ?: return
        val settlingOffset = if (settlingKey == rowKey) settleOffset.value.toInt() else 0
        settlingKey = null
        draggingKey = rowKey
        draggingCategoryId = categoryId
        this.onMove = onMove
        dragStartOffset = item.offset + settlingOffset
        dragDistance = 0f
        awaitingMoveFromIndex = null
    }

    fun moveByAccessibility(categoryId: String, fromIndex: Int, toIndex: Int, onMove: (Int, Int) -> Unit) {
        val keys = keysByCategory[categoryId] ?: return
        if (draggingKey != null || !keys.changesOrder(fromIndex, toIndex)) return
        keys.expectMove(fromIndex, toIndex)
        onMove(fromIndex, toIndex)
    }

    fun dragBy(delta: Float) {
        if (draggingKey == null) return
        dragDistance += delta
        moveIfNeeded()
    }

    fun endDrag() {
        val rowKey = draggingKey ?: return
        val releasedOffset = translationOf(rowKey)
        draggingKey = null
        draggingCategoryId = null
        onMove = null
        awaitingMoveFromIndex = null
        dragDistance = 0f
        settlingKey = rowKey
        scope.launch {
            settleOffset.snapTo(releasedOffset)
            settleOffset.animateTo(0f)
            if (settlingKey == rowKey) settlingKey = null
        }
    }

    suspend fun autoScrollWhileDragging() {
        snapshotFlow { draggingKey != null }.collectLatest { isDragging ->
            var lastFrameNanos = withFrameNanos { it }
            while (isDragging) {
                val frameNanos = withFrameNanos { it }
                val frameScale = ((frameNanos - lastFrameNanos) / FRAME_DURATION_NANOS).coerceIn(0f, 2f)
                lastFrameNanos = frameNanos
                moveIfNeeded()
                if (awaitingMoveFromIndex != null) continue
                val step = autoScrollStep() * frameScale
                if (step != 0f) {
                    listState.scrollBy(step)
                    moveIfNeeded()
                }
            }
        }
    }

    private fun moveIfNeeded() {
        val rowKey = draggingKey ?: return
        val keys = draggingCategoryId?.let(keysByCategory::get) ?: return
        val dragging = visibleItem(rowKey) ?: return
        if (awaitingMoveFromIndex == dragging.index) return
        awaitingMoveFromIndex = null
        val center = dragStartOffset + dragDistance + dragging.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.key != rowKey && item.key in keys && center >= item.offset && center < item.offset + item.size
        } ?: return
        val fromIndex = keys.indexOf(rowKey)
        val toIndex = keys.indexOf(target.key)
        if (!keys.changesOrder(fromIndex, toIndex)) return
        keepFirstVisibleItem(dragging, target)
        keys.expectMove(fromIndex, toIndex)
        awaitingMoveFromIndex = dragging.index
        onMove?.invoke(fromIndex, toIndex)
    }

    private fun keepFirstVisibleItem(dragging: LazyListItemInfo, target: LazyListItemInfo) {
        val firstIndex = listState.firstVisibleItemIndex
        if (firstIndex == dragging.index || firstIndex == target.index) {
            listState.requestScrollToItem(firstIndex, listState.firstVisibleItemScrollOffset)
        }
    }

    private fun autoScrollStep(): Float {
        val dragging = draggingKey?.let(::visibleItem) ?: return 0f
        val layoutInfo = listState.layoutInfo
        val top = dragStartOffset + dragDistance
        val bottom = top + dragging.size
        val topLimit = topLimit(layoutInfo) + autoScrollEdgePx
        val bottomLimit = layoutInfo.viewportEndOffset - autoScrollEdgePx
        return when {
            top < topLimit -> -autoScrollMaxStepPx * ((topLimit - top) / autoScrollEdgePx).coerceAtMost(1f)
            bottom > bottomLimit -> autoScrollMaxStepPx * ((bottom - bottomLimit) / autoScrollEdgePx).coerceAtMost(1f)
            else -> 0f
        }
    }

    private fun topLimit(layoutInfo: LazyListLayoutInfo): Float {
        val middle = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
        return layoutInfo.visibleItemsInfo
            .filter { it.isAboveMenuRows() && it.offset + it.size <= middle }
            .maxOfOrNull { it.offset + it.size }
            ?.toFloat()
            ?: layoutInfo.viewportStartOffset.toFloat()
    }

    private fun LazyListItemInfo.isAboveMenuRows(): Boolean {
        val key = key as? String ?: return true
        return !key.startsWith(MenuRowKeys.MENU_ROW_KEY_PREFIX) && !key.startsWith(MENU_BOTTOM_KEY_PREFIX)
    }

    private fun visibleItem(rowKey: String): LazyListItemInfo? =
        listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == rowKey }
}
