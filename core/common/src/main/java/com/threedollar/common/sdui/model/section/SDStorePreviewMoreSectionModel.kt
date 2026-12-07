package com.threedollar.common.sdui.model.section

import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel

data class SDStorePreviewMoreSectionModel(
    override val sectionId: String?,
    val header: SDHeaderModel?,
    override val style: SDSurfaceStyleModel?,
    override val impressionLog: SDLogModel? = null,
) : SDSectionModel {
    override val type: SDSectionType get() = SDSectionType.PREVIEW_MORE
}
