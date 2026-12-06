package com.zion830.threedollars

object AppSchemeLink {
    private const val RELATIVE_LINK_PREFIX = "/"
    private const val SCHEME_PREFIX = "dollars:/"

    fun toAbsolute(link: String): String =
        if (link.startsWith(RELATIVE_LINK_PREFIX)) "$SCHEME_PREFIX$link" else link
}
