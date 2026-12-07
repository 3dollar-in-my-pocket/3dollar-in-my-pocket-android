package com.zion830.threedollars.ui.storeDetail.sdui.model

import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDSectionModel
import com.threedollar.common.sdui.model.section.SDSectionType
import com.threedollar.common.sdui.model.section.SDStoreAdmobSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewMoreSectionModel
import com.threedollar.common.sdui.model.section.SDStorePreviewSectionModel
import com.threedollar.common.sdui.model.section.SDStoreThreadPostSectionModel
import com.threedollar.common.sdui.model.section.SDUnknownSectionModel

object StorePreviewSections {

    const val IMPRESSION_KEY_PREFIX = "preview-"

    sealed interface SectionAction {
        data class Run(val resolution: StoreDetailActionResolver.Resolution) : SectionAction
        data class ExpandDetail(val scrollIndex: Int?) : SectionAction
    }

    fun sectionAction(event: SDActionEvent, context: StoreDetailActionResolver.Context): SectionAction =
        when (val resolution = StoreDetailActionResolver.resolve(event, context)) {
            StoreDetailActionResolver.Resolution.Ignore -> SectionAction.ExpandDetail(scrollIndex = null)
            is StoreDetailActionResolver.Resolution.ScrollTo -> SectionAction.ExpandDetail(scrollIndex = resolution.index)
            else -> SectionAction.Run(resolution)
        }

    fun from(sections: List<SDSectionModel>?): List<SDSectionModel> {
        var hasPreview = false
        val body = sections.orEmpty().filter { section ->
            when (section) {
                is SDStorePreviewSectionModel -> !hasPreview.also { hasPreview = true }
                is SDStoreAdmobSectionModel -> section.cards?.firstOrNull() != null
                is SDStorePreviewMoreSectionModel, is SDUnknownSectionModel -> false
                else -> true
            }
        }
        val more = sections.orEmpty().filterIsInstance<SDStorePreviewMoreSectionModel>().firstOrNull()
        return if (more != null && hasPreview) body + more else body
    }

    fun hasGapBefore(previous: SDSectionModel?, current: SDSectionModel): Boolean =
        previous != null && previous !is SDStoreAdmobSectionModel && current !is SDStoreAdmobSectionModel

    fun peekLayoutHeight(bodyPx: Int, peekPx: Int?, maxPeekPx: Int): Int =
        bodyPx + (peekPx?.coerceIn(0, maxPeekPx) ?: 0)

    fun detailSections(sections: List<SDSectionModel>?): List<SDSectionModel> =
        sections.orEmpty().filter { it.type != SDSectionType.UNKNOWN && it.type != SDSectionType.PREVIEW_MORE }

    fun impressionLogs(index: Int, section: SDSectionModel): List<Pair<String, SDLogModel>> =
        StoreDetailSectionImpressions.logs("$index-${section.type}", section)
            .map { (key, log) -> "$IMPRESSION_KEY_PREFIX$key" to log }

    fun threadPostImpressionLog(index: Int, section: SDSectionModel): Pair<String, SDLogModel>? {
        val log = (section as? SDStoreThreadPostSectionModel)?.impressionLog ?: return null
        return "$IMPRESSION_KEY_PREFIX$index-${section.type}" to log
    }
}
