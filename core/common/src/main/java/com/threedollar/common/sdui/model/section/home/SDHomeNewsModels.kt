package com.threedollar.common.sdui.model.section.home

import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDImageModel
import com.threedollar.common.sdui.model.element.SDChipModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel

data class SDHomeNewsSectionModel(
    val header: SDHeaderModel? = null,
    val items: List<SDHomeSectionItemModel> = emptyList(),
    val nextCursor: String? = null,
    val hasMore: Boolean = false,
    val impressionLog: SDLogModel? = null
) {
    val nextPageCursor: String?
        get() = nextCursor?.takeIf { hasMore && it.isNotBlank() }
}

data class SDHomeNewsSummaryModel(
    val leadingImage: SDImageModel?,
    val overline: SDTextModel?,
    val title: SDTextModel?,
    val metadata: List<SDChipModel> = emptyList()
)

data class SDHomeNewsBodyBlockModel(
    val heading: SDHomeNewsBodyHeadingModel?,
    val images: List<SDImageModel> = emptyList(),
    val textLeadingImage: SDImageModel?,
    val text: SDTextModel?,
    val style: SDSurfaceStyleModel?
)

data class SDHomeNewsBodyHeadingModel(
    val leadingImage: SDImageModel?,
    val title: SDTextModel?,
    val trailingImages: List<SDImageModel> = emptyList()
)
