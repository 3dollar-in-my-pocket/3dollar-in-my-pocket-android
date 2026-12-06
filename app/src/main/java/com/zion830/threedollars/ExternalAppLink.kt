package com.zion830.threedollars

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.threedollar.common.ext.openUrl
import java.net.URISyntaxException

object ExternalAppLink {
    private const val INTENT_SCHEME = "intent"
    private const val APP_SCHEME_PREFIX = "dollars"
    private const val EXTRA_BROWSER_FALLBACK_URL = "browser_fallback_url"
    private const val PLAY_STORE_DETAIL_URL = "market://details?id="
    private val WEB_SCHEMES = setOf("http", "https")
    private val IN_WEBVIEW_SCHEMES = WEB_SCHEMES + setOf("about", "data", "blob", "javascript", "file")

    fun opensOutsideWebView(url: String): Boolean {
        val scheme = schemeOf(url) ?: return false
        return scheme !in IN_WEBVIEW_SCHEMES
    }

    fun isAppScheme(url: String): Boolean = schemeOf(url)?.startsWith(APP_SCHEME_PREFIX) == true

    fun isWebUrl(url: String): Boolean = schemeOf(url) in WEB_SCHEMES

    fun open(context: Context, url: String, openWebFallback: (String) -> Unit) {
        if (schemeOf(url) != INTENT_SCHEME) {
            context.openUrl(url)
            return
        }
        val intent = parseBrowsableIntent(url) ?: return
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            val fallbackUrl = intent.getStringExtra(EXTRA_BROWSER_FALLBACK_URL)
            val packageName = intent.`package`
            when {
                fallbackUrl != null && isWebUrl(fallbackUrl) -> openWebFallback(fallbackUrl)
                packageName != null -> context.openUrl(PLAY_STORE_DETAIL_URL + packageName)
            }
        }
    }

    private fun parseBrowsableIntent(url: String): Intent? =
        try {
            Intent.parseUri(url, Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
            }
        } catch (_: URISyntaxException) {
            null
        }

    private fun schemeOf(url: String): String? =
        url.trim().substringBefore(':', missingDelimiterValue = "").lowercase().takeIf { it.isNotEmpty() }
}
