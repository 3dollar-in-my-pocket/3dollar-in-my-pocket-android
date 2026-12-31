package com.threedollar.network.data.screen

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class HomeSectionItemResponse(
    @SerializedName("type") val type: String? = null,
    @SerializedName("cardId") val cardId: String? = null,
    @SerializedName("header") val header: JsonElement? = null,
    @SerializedName("metadata") val metadata: HomeListCardMetadataResponse? = null,
    @SerializedName("images") val images: List<SDImageResponse>? = emptyList(),
    @SerializedName("bodies") val bodies: List<SDTextResponse>? = emptyList(),
    @SerializedName("marker") val marker: HomeListMarkerResponse? = null,
    @SerializedName("link") val link: SDLinkResponse? = null,
    @SerializedName("style") val style: SDSurfaceStyleResponse? = null,
    @SerializedName("additionalInfos") val additionalInfos: StoreSectionAdditionalInfosResponse? = null,
    @SerializedName("clickLog") val clickLog: SDClickLogResponse? = null,
    @SerializedName("impressionLog") val impressionLog: SDImpressionLogResponse? = null,
    @SerializedName("height") val height: Int? = null,
    @SerializedName("adUnitId") val adUnitId: String? = null,
    @SerializedName("title") val title: SDTextResponse? = null,
    @SerializedName("subTitle") val subTitle: SDTextResponse? = null,
    @SerializedName("labels") val labels: List<SDChipResponse>? = emptyList(),
    @SerializedName("image") val image: SDImageResponse? = null,
    @SerializedName("trailingIcon") val trailingIcon: SDImageResponse? = null,
    @SerializedName("carouselId") val carouselId: String? = null,
    @SerializedName("defaultCategoryId") val defaultCategoryId: String? = null,
    @SerializedName("categoryFilters") val categoryFilters: List<HomeCurationCategoryFilterResponse>? = emptyList(),
    @SerializedName("cards") val cards: List<HomeCurationCardResponse>? = emptyList(),
    @SerializedName("description") val description: SDTextResponse? = null,
    @SerializedName("button") val button: SDButtonResponse? = null,
    @SerializedName("bodyBlocks") val bodyBlocks: List<HomeNewsBodyBlockResponse>? = emptyList(),
) {
    fun <T> headerAs(type: Class<T>): T? {
        val json = header?.takeIf { it.isJsonObject } ?: return null
        return runCatching { headerGson.fromJson(json, type) }.getOrNull()
    }

    private companion object {
        val headerGson = Gson()
    }
}
