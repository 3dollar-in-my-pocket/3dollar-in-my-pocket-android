package com.threedollar.common.sdui.model.section.home

import com.threedollar.common.sdui.model.component.SDCardModel
import com.threedollar.common.sdui.model.element.SDChipModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel

object SDHomeBottomSheetViewType {
    const val STORE_LIST = "STORE_LIST"
    const val CURATION = "CURATION"
    const val NEWS = "NEWS"

    val supported: Set<String> = setOf(STORE_LIST, CURATION, NEWS)
}

data class SDHomeBottomSheetTabsModel(
    val tabs: List<SDHomeBottomSheetTabModel> = emptyList()
)

data class SDHomeBottomSheetTabModel(
    val tabId: String,
    val viewType: String,
    val selected: SDHomeTabAppearanceModel,
    val unselected: SDHomeTabAppearanceModel,
    val defaultSelected: Boolean,
    val clickLog: SDLogModel? = null
)

data class SDHomeTabAppearanceModel(
    val title: SDTextModel?,
    val style: SDSurfaceStyleModel?
)

data class SDHomeCurationSectionModel(
    val items: List<SDHomeSectionItemModel> = emptyList(),
    val impressionLog: SDLogModel? = null
)

data class SDHomeCurationCategoryFilterModel(
    val categoryId: String,
    val selected: SDChipModel?,
    val unselected: SDChipModel?,
    val clickLog: SDLogModel? = null
)

data class SDHomeCurationCardsModel(
    val cards: List<SDCardModel> = emptyList()
)
