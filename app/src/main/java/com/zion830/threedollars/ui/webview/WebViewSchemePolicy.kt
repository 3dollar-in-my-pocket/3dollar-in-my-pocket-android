package com.zion830.threedollars.ui.webview

import android.content.ActivityNotFoundException
import android.content.Intent
import android.webkit.WebView
import com.threedollar.common.ext.openUrl
import java.net.URISyntaxException

object WebViewSchemePolicy {
    private const val INTENT_SCHEME = "intent"
    private val WEB_SCHEMES = setOf("http", "https")
    private val IN_WEBVIEW_SCHEMES = WEB_SCHEMES + setOf("about", "data", "blob", "javascript", "file")

    fun opensOutsideWebView(url: String): Boolean {
        val scheme = schemeOf(url) ?: return false
        return scheme !in IN_WEBVIEW_SCHEMES
    }

    fun isIntentScheme(url: String): Boolean = schemeOf(url) == INTENT_SCHEME

    fun isWebUrl(url: String): Boolean = schemeOf(url) in WEB_SCHEMES

    private fun schemeOf(url: String): String? =
        url.trim().substringBefore(':', missingDelimiterValue = "").lowercase().takeIf { it.isNotEmpty() }
}

private const val EXTRA_BROWSER_FALLBACK_URL = "browser_fallback_url"
private const val PLAY_STORE_DETAIL_URL = "market://details?id="

fun WebView.openOutsideWebView(url: String) {
    if (!WebViewSchemePolicy.isIntentScheme(url)) {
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
            fallbackUrl != null && WebViewSchemePolicy.isWebUrl(fallbackUrl) -> loadUrl(fallbackUrl)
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
