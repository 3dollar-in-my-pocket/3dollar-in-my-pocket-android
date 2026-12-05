package com.zion830.threedollars.ui.main

import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.serverdriven.model.SDClickLogModel

sealed interface MainTabDestination {
    data object Home : MainTabDestination
    data object StoreCreate : MainTabDestination
    data object Community : MainTabDestination
    data object My : MainTabDestination
    data class Web(val url: String) : MainTabDestination
    data class Deeplink(val link: String) : MainTabDestination
}

data class MainTab(
    val id: String,
    val label: String,
    val iconUrl: String?,
    val selectedTintColor: String?,
    val destination: MainTabDestination,
    val clickLog: SDClickLogModel?,
) {
    val menuItemId: Int get() = id.lowercase().hashCode().takeIf { it != NO_MENU_ID } ?: 1

    val isSelectable: Boolean get() = destination !is MainTabDestination.Deeplink

    val legacyLogObjectId: LogObjectId?
        get() = when (destination) {
            MainTabDestination.Home -> LogObjectId.HOME
            MainTabDestination.StoreCreate -> LogObjectId.WRITE
            MainTabDestination.Community -> LogObjectId.COMMUNITY
            MainTabDestination.My -> LogObjectId.MY_PAGE
            is MainTabDestination.Web, is MainTabDestination.Deeplink -> null
        }

    companion object {
        const val ID_HOME = "home"
        const val ID_STORE_CREATE = "store_create"
        const val ID_COMMUNITY = "community"
        const val ID_MY = "my"

        private const val NO_MENU_ID = 0

        val defaults: List<MainTab> = listOf(
            defaultTab(ID_HOME, MainTabDestination.Home),
            defaultTab(ID_STORE_CREATE, MainTabDestination.StoreCreate),
            defaultTab(ID_COMMUNITY, MainTabDestination.Community),
            defaultTab(ID_MY, MainTabDestination.My),
        )

        fun appDestinationOf(tabId: String): MainTabDestination? = when (tabId.lowercase()) {
            ID_HOME -> MainTabDestination.Home
            ID_STORE_CREATE -> MainTabDestination.StoreCreate
            ID_COMMUNITY -> MainTabDestination.Community
            ID_MY -> MainTabDestination.My
            else -> null
        }

        private fun defaultTab(id: String, destination: MainTabDestination) = MainTab(
            id = id,
            label = "",
            iconUrl = null,
            selectedTintColor = null,
            destination = destination,
            clickLog = null,
        )
    }
}
