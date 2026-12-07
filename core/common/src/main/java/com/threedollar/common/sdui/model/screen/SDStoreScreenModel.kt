package com.threedollar.common.sdui.model.screen

import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewSectionModel

data class SDStoreScreenModel(
    val sections: List<SDSectionModel>?,
    val viewLog: SDLogModel?
) {
    val previewMarkerLocation: SDStorePreviewSectionModel.Location?
        get() = sections.orEmpty()
            .filterIsInstance<SDStorePreviewSectionModel>()
            .firstOrNull()
            ?.markers
            ?.firstOrNull()
            ?.location
            ?.takeIf { it.latitude != null && it.longitude != null }
}
