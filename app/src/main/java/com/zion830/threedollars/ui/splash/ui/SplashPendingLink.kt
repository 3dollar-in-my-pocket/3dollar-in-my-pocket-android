package com.zion830.threedollars.ui.splash.ui

import com.zion830.threedollars.AppSchemeLink

internal object SplashPendingLink {
    private const val DOLLARS_SCHEME = "dollars"
    private const val STORE_DETAIL_LINK_PREFIX = "dollars://stores/"

    fun resolve(pushLink: String?, kakaoStoreId: String?): String? {
        if (kakaoStoreId != null) return storeDetailLink(kakaoStoreId)
        return pushLink?.let(AppSchemeLink::toAbsolute)?.takeIf { it.contains(DOLLARS_SCHEME) }
    }

    fun storeDetailLink(storeId: String?): String? =
        storeId?.takeIf { id -> id.isNotEmpty() && id.all(Char::isDigit) }?.let { "$STORE_DETAIL_LINK_PREFIX$it" }
}
