package com.zion830.threedollars

import android.content.Context
import com.zion830.threedollars.ui.webview.WebActivity

sealed interface AppLinkDestination {
    data class DeepLink(val link: String) : AppLinkDestination
    data class InAppBrowser(val url: String) : AppLinkDestination
    data class ExternalApp(val url: String) : AppLinkDestination
    data object Ignore : AppLinkDestination
}

object AppLink {
    const val TYPE_APP_SCHEME = "APP_SCHEME"
    const val TYPE_WEB = "WEB"

    private val WEB_SCHEMES = setOf("http", "https")
    private val SCHEME_PATTERN = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):")

    fun resolve(type: String?, link: String?): AppLinkDestination {
        val target = link?.trim().orEmpty()
        if (target.isEmpty()) return AppLinkDestination.Ignore
        return when {
            type.equals(TYPE_APP_SCHEME, ignoreCase = true) -> AppLinkDestination.DeepLink(target)
            type.equals(TYPE_WEB, ignoreCase = true) -> resolveWeb(target)
            else -> AppLinkDestination.Ignore
        }
    }

    private fun resolveWeb(url: String): AppLinkDestination {
        val scheme = SCHEME_PATTERN.find(url)?.groupValues?.get(1)?.lowercase() ?: return AppLinkDestination.Ignore
        return if (scheme in WEB_SCHEMES) AppLinkDestination.InAppBrowser(url) else AppLinkDestination.ExternalApp(url)
    }
}

fun Context.openAppLink(type: String?, link: String?) {
    openAppLink(AppLink.resolve(type, link))
}

fun Context.openAppLink(destination: AppLinkDestination) {
    when (destination) {
        is AppLinkDestination.DeepLink -> DynamicLinkActivity.launch(this, destination.link)
        is AppLinkDestination.InAppBrowser -> startActivity(WebActivity.getIntent(this, destination.url))
        is AppLinkDestination.ExternalApp -> ExternalAppLink.open(this, destination.url) { fallbackUrl ->
            startActivity(WebActivity.getIntent(this, fallbackUrl))
        }
        AppLinkDestination.Ignore -> Unit
    }
}
