package com.zion830.threedollars.ui.storeDetail.sdui.model

object StoreDetailScrollSpec {

    const val TITLE_FADE_RANGE_DP = 48f

    fun titleAlpha(firstVisibleIndex: Int, firstVisibleOffsetDp: Float, previewIndex: Int?): Float {
        val anchor = previewIndex ?: 0
        return when {
            firstVisibleIndex > anchor -> 1f
            firstVisibleIndex < anchor -> 0f
            else -> (firstVisibleOffsetDp / TITLE_FADE_RANGE_DP).coerceIn(0f, 1f)
        }
    }

    fun selectedTab(tabTargets: List<Int?>, anchorIndex: Int, isAtBottom: Boolean): Int {
        if (tabTargets.isEmpty()) return 0
        if (isAtBottom) return tabTargets.indexOfLast { it != null }.coerceAtLeast(0)
        val selected = tabTargets.indices.lastOrNull { index ->
            val target = tabTargets[index]
            target != null && target <= anchorIndex
        }
        return selected ?: 0
    }

    fun isBottomBarVisible(
        hasActionBars: Boolean,
        previewIndex: Int?,
        firstVisibleIndex: Int,
        actionBarBottom: Float?,
        viewportTop: Float,
    ): Boolean {
        if (!hasActionBars || previewIndex == null) return false
        if (firstVisibleIndex > previewIndex) return true
        if (firstVisibleIndex < previewIndex) return false
        return actionBarBottom != null && actionBarBottom <= viewportTop
    }
}
