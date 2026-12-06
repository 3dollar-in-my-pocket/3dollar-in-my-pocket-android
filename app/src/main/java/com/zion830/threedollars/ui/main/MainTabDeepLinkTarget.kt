package com.zion830.threedollars.ui.main

sealed interface MainTabDeepLinkTarget {
    data class Tab(val tab: MainTab) : MainTabDeepLinkTarget

    data object WaitForTabs : MainTabDeepLinkTarget

    data object Home : MainTabDeepLinkTarget

    companion object {
        fun of(tabs: List<MainTab>, tabId: String?, isTabListLoaded: Boolean): MainTabDeepLinkTarget {
            if (tabId.isNullOrBlank()) return Home
            val tab = tabs.firstOrNull { it.id.equals(tabId, ignoreCase = true) }
            return when {
                tab != null -> Tab(tab)
                isTabListLoaded -> Home
                else -> WaitForTabs
            }
        }
    }
}
