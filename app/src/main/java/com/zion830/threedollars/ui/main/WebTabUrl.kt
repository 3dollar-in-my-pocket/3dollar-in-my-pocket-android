package com.zion830.threedollars.ui.main

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object WebTabUrl {
    private const val DEBUG_BASE_URL = "https://echo.dev.threedollars.co.kr"
    private const val RELEASE_BASE_URL = "https://web.threedollars.co.kr"
    private const val SECURE_SCHEME = "https"

    fun baseUrl(isDebug: Boolean): String = if (isDebug) DEBUG_BASE_URL else RELEASE_BASE_URL

    fun resolve(link: String, baseUrl: String): String? {
        val trimmed = link.trim()
        if (trimmed.isEmpty()) return null

        trimmed.toHttpUrlOrNull()?.let { url ->
            return if (url.scheme == SECURE_SCHEME) trimmed else null
        }
        if (!trimmed.startsWith("/")) return null
        return baseUrl.trimEnd('/') + trimmed
    }
}
