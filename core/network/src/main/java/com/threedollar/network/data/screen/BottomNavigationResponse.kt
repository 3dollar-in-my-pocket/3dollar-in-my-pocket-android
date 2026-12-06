package com.threedollar.network.data.screen

import com.google.gson.annotations.SerializedName

data class BottomNavigationResponse(
    @SerializedName("tabs")
    val tabs: List<BottomNavigationTabResponse>? = emptyList(),
)

data class BottomNavigationTabResponse(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("label")
    val label: String? = null,
    @SerializedName("icon")
    val icon: SDImageResponse? = null,
    @SerializedName("selectedTintColor")
    val selectedTintColor: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("link")
    val link: SDLinkResponse? = null,
    @SerializedName("clickLog")
    val clickLog: SDClickLogResponse? = null,
)
