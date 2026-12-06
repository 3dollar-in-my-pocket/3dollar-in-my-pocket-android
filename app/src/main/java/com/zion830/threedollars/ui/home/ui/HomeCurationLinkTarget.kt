package com.zion830.threedollars.ui.home.ui

import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLinkType

internal sealed interface HomeCurationLinkTarget {
    data class StorePreview(val storeId: Long) : HomeCurationLinkTarget
    data class Link(val type: String, val link: String) : HomeCurationLinkTarget

    companion object {
        private const val STORE_PATH = "/store"

        fun from(link: SDLink): HomeCurationLinkTarget? {
            val url = link.link?.takeIf { it.isNotBlank() } ?: return null
            val storeId = url.takeIf { link.type == SDLinkType.APP_SCHEME && it.substringBefore('?') == STORE_PATH }
                ?.let { HomeStorePreviewRoute.fromLink(it)?.storeId }
            return storeId?.let(::StorePreview) ?: link.type?.let { Link(type = it.name, link = url) }
        }
    }
}
