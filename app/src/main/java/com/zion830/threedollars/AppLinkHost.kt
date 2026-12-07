package com.zion830.threedollars

object AppLinkHost {
    private const val HTTPS = "https"

    fun matches(scheme: String?, host: String?, appLinkHost: String = BuildConfig.APP_LINK_HOST): Boolean =
        scheme.equals(HTTPS, ignoreCase = true) && host.equals(appLinkHost, ignoreCase = true)
}
