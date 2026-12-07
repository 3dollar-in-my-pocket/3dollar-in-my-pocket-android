package com.threedollar.common.sdui.model.section

import com.threedollar.common.sdui.model.component.SDCardModel
import com.threedollar.common.sdui.model.component.SDHeaderModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel

enum class SDSectionType {
    PREVIEW,
    PREVIEW_MORE,
    TAB,
    EDIT,
    COUPON,
    VISIT,
    POST,
    IMAGE,
    APPEARANCE_DAY,
    INFO_V1,
    INFO_V2,
    RELATED_STORES,
    CTA,
    REVIEW,
    CALLOUT,
    AD_MOB,
    AD,
    MARGIN,
    THREADS_POST,
    UNKNOWN;

    companion object {
        fun from(raw: String?): SDSectionType = entries.firstOrNull { it.name == raw } ?: UNKNOWN
    }
}

interface SDSectionModel {
    val type: SDSectionType
    val sectionId: String? get() = null
    val style: SDSurfaceStyleModel? get() = null
    val impressionLog: SDLogModel? get() = null
}

data class SDUnknownSectionModel(
    val rawType: String?
) : SDSectionModel {
    override val type: SDSectionType get() = SDSectionType.UNKNOWN
}

data class SDRelatedStoresSectionModel(
    val header: SDHeaderModel?,
    val cards: List<SDCardModel>,
    val reference: List<Reference>?,
    override val sectionId: String? = null,
    override val impressionLog: SDLogModel? = null,
    override val style: SDSurfaceStyleModel? = null
) : SDSectionModel {
    override val type: SDSectionType get() = SDSectionType.RELATED_STORES

    data class Reference(
        val type: String?,
        val experimentKey: String?,
        val variant: String?
    )
}
