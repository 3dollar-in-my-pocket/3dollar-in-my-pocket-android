package com.threedollar.network.data.advertisement


import com.google.gson.annotations.SerializedName

data class AdvertisementResponse(
    @SerializedName("advertisements")
    val advertisements: List<Advertisement>? = null
) {
    data class Advertisement(
        @SerializedName("advertisementId")
        val advertisementId: Int? = null,
        @SerializedName("title")
        val title: Title? = null,
        @SerializedName("subTitle")
        val subTitle: SubTitle? = null,
        @SerializedName("extra")
        val extra: Extra? = null,
        @SerializedName("background")
        val background: Background? = null,
        @SerializedName("link")
        val link: Link? = null,
        @SerializedName("image")
        val image: Image? = null,
        @SerializedName("metadata")
        val metadata: MetaData? = null,
    ) {

        data class MetaData(
            @SerializedName("exposureIndex")
            val exposureIndex: Int? = null
        )

        data class Background(
            @SerializedName("color")
            val color: String? = null
        )

        data class Extra(
            @SerializedName("content")
            val content: String? = null,
            @SerializedName("fontColor")
            val fontColor: String? = null
        )

        data class Image(
            @SerializedName("height")
            val height: Int? = null,
            @SerializedName("url")
            val url: String? = null,
            @SerializedName("width")
            val width: Int? = null
        )

        data class Link(
            @SerializedName("type")
            val type: String? = null,
            @SerializedName("url")
            val url: String? = null
        )

        data class SubTitle(
            @SerializedName("content")
            val content: String? = null,
            @SerializedName("fontColor")
            val fontColor: String? = null
        )

        data class Title(
            @SerializedName("content")
            val content: String? = null,
            @SerializedName("fontColor")
            val fontColor: String? = null
        )
    }
}