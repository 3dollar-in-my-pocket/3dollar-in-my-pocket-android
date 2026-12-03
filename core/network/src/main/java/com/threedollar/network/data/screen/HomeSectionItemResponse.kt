package com.threedollar.network.data.screen

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * 홈 바텀시트 세 탭(주변 가게 `cards`·요즘 뜨는 `items`·동네 소식 `items`)이 함께 쓰는 모듈 응답.
 * 서버가 어느 탭에든 같은 모듈을 내려줄 수 있어 세 탭이 이 타입 하나로 받는다.
 *
 * `header` 는 모듈마다 모양이 달라(가게 카드 / 캐러셀 / 소식 카드) 원본 JSON 으로 받고, [headerAs] 로 모듈에 맞게 읽는다.
 */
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
    @SerializedName("bodyBlocks") val bodyBlocks: List<HomeNewsBodyBlockResponse>? = emptyList(),
) {
    /** `header` 를 [type] 모양으로 읽는다. 없거나 모양이 맞지 않으면 null. */
    fun <T> headerAs(type: Class<T>): T? {
        val json = header?.takeIf { it.isJsonObject } ?: return null
        return runCatching { headerGson.fromJson(json, type) }.getOrNull()
    }

    private companion object {
        val headerGson = Gson()
    }
}
