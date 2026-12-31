package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel

internal data class HomeActionCardPlacement(
    val topPaddingDp: Int,
    val bottomPaddingDp: Int,
    val showsDivider: Boolean,
) {
    companion object {
        private const val LIST_GAP_DP = 16
        private const val CARD_GAP_DP = 12

        fun of(items: List<SDHomeSectionItemModel>, index: Int): HomeActionCardPlacement {
            val followsCard = items.getOrNull(index - 1) is SDHomeSectionItemModel.ActionCard
            val next = items.getOrNull(index + 1)
            val precedesCard = next is SDHomeSectionItemModel.ActionCard
            return HomeActionCardPlacement(
                topPaddingDp = if (followsCard) 0 else LIST_GAP_DP,
                bottomPaddingDp = if (precedesCard) CARD_GAP_DP else LIST_GAP_DP,
                showsDivider = next != null && !precedesCard,
            )
        }
    }
}
