package com.threedollar.common.sdui.model.section

import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDChipModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel
import com.threedollar.common.sdui.model.element.SDLogModel

data class SDStoreInfoV1SectionModel(
    override val sectionId: String?,
    val header: SDHeaderModel?,
    val informationCard: InformationCard?,
    val menuCard: MenuCard?,
    override val style: SDSurfaceStyleModel?,
    override val impressionLog: SDLogModel? = null
) : SDSectionModel {
    override val type: SDSectionType get() = SDSectionType.INFO_V1

    data class InformationCard(
        val rows: List<Row>?,
        val style: SDSurfaceStyleModel?
    )

    enum class RowType {
        TRAILING_TEXT,
        CHIP_GROUP,
        INLINE_OPTION
    }

    data class Row(
        val type: RowType?,
        val label: SDTextModel?,
        val value: SDTextModel?,
        val chips: List<SDChipModel>?,
        val items: List<SelectableText>?
    )

    data class SelectableText(
        val text: SDTextModel?,
        val isSelected: Boolean?
    )

    data class MenuCard(
        val groups: List<MenuGroup>?,
        val style: SDSurfaceStyleModel?
    )

    data class MenuGroup(
        val header: SDChipModel?,
        val items: List<MenuItem>?
    )

    data class MenuItem(
        val primaryText: SDTextModel?,
        val secondaryText: SDTextModel?
    )
}
