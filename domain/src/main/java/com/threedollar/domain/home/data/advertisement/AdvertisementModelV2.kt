package com.threedollar.domain.home.data.advertisement

import com.threedollar.common.data.AdAndStoreItem


data class AdvertisementModelV2(
    val advertisementId: Int,
    val background: Background,
    val extra: Extra,
    val image: Image,
    val link: Link,
    val metadata: MetaData,
    val subTitle: SubTitle,
    val title: Title
) : AdAndStoreItem {
    data class Background(
        val color: String
    )

    data class Extra(
        val content: String,
        val fontColor: String
    )

    data class Image(
        val height: Int,
        val url: String,
        val width: Int
    )

    data class Link(
        val type: String,
        val url: String
    )

    data class SubTitle(
        val content: String,
        val fontColor: String
    )

    data class Title(
        val content: String,
        val fontColor: String
    )

    data class MetaData(
        val exposureIndex: Int
    )
}