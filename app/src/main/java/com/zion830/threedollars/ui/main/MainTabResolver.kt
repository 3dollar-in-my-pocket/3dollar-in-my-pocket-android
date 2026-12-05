package com.zion830.threedollars.ui.main

import com.threedollar.common.serverdriven.model.BottomNavigationTabModel
import com.threedollar.common.serverdriven.model.SDLinkModel

object MainTabResolver {

    const val MAX_TAB_COUNT = 5

    private const val TYPE_APP_DEFINED = "APP_DEFINED"
    private const val TYPE_DYNAMIC = "DYNAMIC"
    private const val LINK_TYPE_WEB = "WEB"
    private const val LINK_TYPE_APP_SCHEME = "APP_SCHEME"

    fun resolve(tabs: List<BottomNavigationTabModel>?, webBaseUrl: String): List<MainTab> {
        if (tabs.isNullOrEmpty()) return MainTab.defaults

        val usedMenuIds = mutableSetOf<Int>()
        val usedAppDestinations = mutableSetOf<MainTabDestination>()
        val resolved = tabs.mapNotNull { tab ->
            val destination = destinationOf(tab, webBaseUrl) ?: return@mapNotNull null
            if (destination.isAppScreen && !usedAppDestinations.add(destination)) return@mapNotNull null
            MainTab(
                id = tab.id,
                label = tab.label,
                iconUrl = tab.iconUrl,
                selectedTintColor = tab.selectedTintColor,
                destination = destination,
                clickLog = tab.clickLog,
            ).takeIf { usedMenuIds.add(it.menuItemId) }
        }.take(MAX_TAB_COUNT)

        return if (resolved.any { it.destination == MainTabDestination.Home }) resolved else MainTab.defaults
    }

    fun initialTab(tabs: List<MainTab>): MainTab {
        val first = tabs.firstOrNull() ?: return MainTab.defaults.first()
        return when (first.destination) {
            MainTabDestination.StoreCreate, is MainTabDestination.Deeplink ->
                tabs.firstOrNull { it.destination == MainTabDestination.Home } ?: first

            else -> first
        }
    }

    private fun destinationOf(tab: BottomNavigationTabModel, webBaseUrl: String): MainTabDestination? =
        when (tab.type) {
            TYPE_APP_DEFINED -> MainTab.appDestinationOf(tab.id)
            TYPE_DYNAMIC -> dynamicDestinationOf(tab.link, webBaseUrl)
            null -> MainTab.appDestinationOf(tab.id)
                ?: tab.link?.takeIf { it.type == LINK_TYPE_WEB }?.let { dynamicDestinationOf(it, webBaseUrl) }

            else -> null
        }

    private fun dynamicDestinationOf(link: SDLinkModel?, webBaseUrl: String): MainTabDestination? {
        link ?: return null
        return when (link.type) {
            LINK_TYPE_WEB -> WebTabUrl.resolve(link.link, webBaseUrl)?.let(MainTabDestination::Web)
            LINK_TYPE_APP_SCHEME -> link.link.trim().takeIf { it.isNotEmpty() }?.let(MainTabDestination::Deeplink)
            else -> null
        }
    }

    private val MainTabDestination.isAppScreen: Boolean
        get() = this !is MainTabDestination.Web && this !is MainTabDestination.Deeplink
}
