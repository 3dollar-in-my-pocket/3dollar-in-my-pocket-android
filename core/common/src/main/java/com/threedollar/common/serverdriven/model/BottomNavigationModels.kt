package com.threedollar.common.serverdriven.model

data class BottomNavigationTabModel(
    val id: String,
    val label: String,
    val iconUrl: String?,
    val selectedTintColor: String?,
    val type: String?,
    val link: SDLinkModel?,
    val clickLog: SDClickLogModel?,
)
