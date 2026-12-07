package com.threedollar.network.data.screen

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class HomeFilterScreenResponse(
    @SerializedName("sections")
    val sections: List<HomeFilterSectionResponse>? = emptyList(),
    @SerializedName("configuration")
    val configuration: HomeFilterConfigurationResponse? = null,
    @SerializedName("viewLog")
    val viewLog: HomeFilterViewLogResponse? = null,
)

data class HomeFilterConfigurationResponse(
    @SerializedName("initialMapZoomLevel")
    val initialMapZoomLevel: Double? = null,
)

data class HomeFilterViewLogResponse(
    @SerializedName("eventType")
    val eventType: String? = null,
    @SerializedName("screenName")
    val screenName: String? = null,
    @SerializedName("extraParameters")
    val extraParameters: Map<String, JsonElement>? = null,
)

data class HomeFilterSectionResponse(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("bars")
    val bars: List<HomeFilterBarResponse>? = emptyList(),
    @SerializedName("controls")
    val controls: List<HomeMapControlResponse>? = emptyList(),
    @SerializedName("tabs")
    val tabs: List<HomeBottomSheetTabResponse>? = emptyList(),
)

data class HomeBottomSheetTabResponse(
    @SerializedName("tabId") val tabId: String? = null,
    @SerializedName("viewType") val viewType: String? = null,
    @SerializedName("selected") val selected: HomeBottomSheetTabAppearanceResponse? = null,
    @SerializedName("unselected") val unselected: HomeBottomSheetTabAppearanceResponse? = null,
    @SerializedName("defaultSelected") val defaultSelected: Boolean? = false,
    @SerializedName("clickLog") val clickLog: SDClickLogResponse? = null,
)

data class HomeBottomSheetTabAppearanceResponse(
    @SerializedName("title") val title: SDTextResponse? = null,
    @SerializedName("style") val style: SDSurfaceStyleResponse? = null,
)

data class HomeMapControlResponse(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("paramKey")
    val paramKey: String? = null,
    @SerializedName("options")
    val options: List<HomeMapControlFilterOptionResponse>? = emptyList(),
    @SerializedName("button")
    val button: HomeMapControlButtonResponse? = null,
)

data class HomeMapControlFilterOptionResponse(
    @SerializedName("paramValue")
    val paramValue: Boolean? = null,
    @SerializedName("button")
    val button: HomeMapControlButtonResponse? = null,
)

data class HomeMapControlButtonResponse(
    @SerializedName("image")
    val image: HomeFilterImageResponse? = null,
    @SerializedName("style")
    val style: HomeFilterSurfaceStyleResponse? = null,
    @SerializedName("customAction")
    val customAction: SDCustomActionResponse? = null,
    @SerializedName("clickLog")
    val clickLog: HomeFilterClickLogResponse? = null,
)

data class HomeFilterBarResponse(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("categoriesFilter")
    val categoriesFilter: HomeFilterChipResponse? = null,
    @SerializedName("categoriesFilterClickLog")
    val categoriesFilterClickLog: HomeFilterClickLogResponse? = null,
    @SerializedName("currentCategoryFilter")
    val currentCategoryFilter: HomeFilterCurrentCategoryResponse? = null,
    @SerializedName("paramKey")
    val paramKey: String? = null,
    @SerializedName("options")
    val options: List<HomeFilterRadioOptionResponse>? = emptyList(),
    @SerializedName("button")
    val button: HomeFilterButtonResponse? = null,
    @SerializedName("clickLog")
    val clickLog: HomeFilterClickLogResponse? = null,
)

data class HomeFilterChipResponse(
    @SerializedName("image")
    val image: HomeFilterImageResponse? = null,
    @SerializedName("text")
    val text: HomeFilterTextResponse? = null,
    @SerializedName("additionalText")
    val additionalText: HomeFilterTextResponse? = null,
    @SerializedName("style")
    val style: HomeFilterChipStyleResponse? = null,
)

data class HomeFilterChipStyleResponse(
    @SerializedName("backgroundColor")
    val backgroundColor: String? = null,
    @SerializedName("border")
    val border: HomeFilterBorderResponse? = null,
)

data class HomeFilterButtonResponse(
    @SerializedName("text")
    val text: HomeFilterTextResponse? = null,
    @SerializedName("image")
    val image: HomeFilterImageResponse? = null,
    @SerializedName("link")
    val link: HomeFilterLinkResponse? = null,
    @SerializedName("style")
    val style: HomeFilterButtonStyleResponse? = null,
)

data class HomeFilterButtonStyleResponse(
    @SerializedName("backgroundColor")
    val backgroundColor: String? = null,
    @SerializedName("border")
    val border: HomeFilterBorderResponse? = null,
)

data class HomeFilterCurrentCategoryResponse(
    @SerializedName("fontColor")
    val fontColor: String? = null,
    @SerializedName("fontSize")
    val fontSize: Double? = null,
    @SerializedName("fontWeight")
    val fontWeight: Int? = null,
    @SerializedName("style")
    val style: HomeFilterSurfaceStyleResponse? = null,
    @SerializedName("clickLog")
    val clickLog: HomeFilterClickLogResponse? = null,
)

data class HomeFilterRadioOptionResponse(
    @SerializedName("chip")
    val chip: HomeFilterChipResponse? = null,
    @SerializedName("paramValue")
    val paramValue: String? = null,
    @SerializedName("clickLog")
    val clickLog: HomeFilterClickLogResponse? = null,
)

data class HomeFilterTextResponse(
    @SerializedName("text")
    val text: String? = null,
    @SerializedName("isHtml")
    val isHtml: Boolean? = false,
    @SerializedName("fontColor")
    val fontColor: String? = null,
)

data class HomeFilterImageResponse(
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("style")
    val style: HomeFilterImageStyleResponse? = null,
)

data class HomeFilterImageStyleResponse(
    @SerializedName("width")
    val width: Double? = null,
    @SerializedName("height")
    val height: Double? = null,
    @SerializedName("dimmed")
    val dimmed: Boolean? = null,
)

data class HomeFilterLinkResponse(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("link")
    val link: String? = null,
)

data class HomeFilterSurfaceStyleResponse(
    @SerializedName("backgroundColor")
    val backgroundColor: String? = null,
    @SerializedName("border")
    val border: HomeFilterBorderResponse? = null,
)

data class HomeFilterBorderResponse(
    @SerializedName("color")
    val color: String? = null,
    @SerializedName("width")
    val width: Double? = null,
)

data class HomeFilterClickLogResponse(
    @SerializedName("screenName")
    val screenName: String? = null,
    @SerializedName("objectType")
    val objectType: String? = null,
    @SerializedName("objectId")
    val objectId: String? = null,
    @SerializedName("extraParameters")
    val extraParameters: Map<String, JsonElement>? = null,
)
