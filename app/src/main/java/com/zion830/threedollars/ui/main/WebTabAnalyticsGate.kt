package com.zion830.threedollars.ui.main

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class WebTabAnalyticsGate {

    private var isHeld = false
    private var blockedTagScriptUrl: String? = null

    @Synchronized
    fun hold() {
        isHeld = true
        blockedTagScriptUrl = null
    }

    @Synchronized
    fun shouldBlock(url: String): Boolean {
        if (!isHeld) return false
        return when (requestKindOf(url)) {
            AnalyticsRequest.TagScript -> {
                blockedTagScriptUrl = url
                true
            }

            AnalyticsRequest.Collect -> true
            null -> false
        }
    }

    @Synchronized
    fun release(): String? {
        if (!isHeld) return null
        isHeld = false
        return blockedTagScriptUrl.also { blockedTagScriptUrl = null }
    }

    enum class AnalyticsRequest {
        TagScript,
        Collect,
    }

    companion object {
        private const val TAG_MANAGER_DOMAIN = "googletagmanager.com"
        private const val TAG_SCRIPT_PATH = "/gtag/js"
        private val COLLECT_DOMAINS = listOf("google-analytics.com", "analytics.google.com")
        private val SAFE_TAG_SCRIPT_URL = Regex("^https://[A-Za-z0-9.-]+/gtag/js\\?[A-Za-z0-9=&_.-]*$")

        fun requestKindOf(url: String): AnalyticsRequest? {
            val httpUrl = url.toHttpUrlOrNull() ?: return null
            return when {
                httpUrl.isOnDomain(TAG_MANAGER_DOMAIN) && httpUrl.encodedPath == TAG_SCRIPT_PATH -> AnalyticsRequest.TagScript
                COLLECT_DOMAINS.any { httpUrl.isOnDomain(it) } -> AnalyticsRequest.Collect
                else -> null
            }
        }

        fun reattachTagScript(tagScriptUrl: String): String? {
            if (requestKindOf(tagScriptUrl) != AnalyticsRequest.TagScript) return null
            if (!SAFE_TAG_SCRIPT_URL.matches(tagScriptUrl)) return null
            return "(function(){if(window.google_tag_manager){return;}" +
                "var s=document.createElement('script');s.async=true;s.src='$tagScriptUrl';" +
                "document.head.appendChild(s);})();"
        }

        private fun HttpUrl.isOnDomain(domain: String): Boolean {
            val normalizedHost = host.trimEnd('.').lowercase()
            return normalizedHost == domain || normalizedHost.endsWith(".$domain")
        }
    }
}
