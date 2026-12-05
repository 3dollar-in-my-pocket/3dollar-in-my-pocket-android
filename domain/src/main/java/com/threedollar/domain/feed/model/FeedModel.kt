package com.threedollar.domain.feed.model

import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel

data class FeedPageModel(
    val feeds: List<FeedModel>,
    val nextCursor: String?,
)

data class FeedModel(
    val feedId: String,
    val category: FeedCategoryModel?,
    val header: FeedHeaderModel?,
    val body: FeedBodyModel?,
    val link: SDLink?,
    val updatedAt: String,
)

data class FeedCategoryModel(
    val name: SDTextModel,
    val style: SDSurfaceStyleModel?,
)

data class FeedHeaderModel(
    val type: FeedHeaderType,
    val imageUrl: String?,
    val top: SDTextModel?,
    val content: SDTextModel?,
    val metadata: List<FeedHeaderMetadataModel>,
)

enum class FeedHeaderType {
    GENERAL;

    companion object {
        fun from(value: String?): FeedHeaderType = entries.firstOrNull { it.name == value } ?: GENERAL
    }
}

data class FeedHeaderMetadataModel(
    val iconUrl: String?,
    val content: SDTextModel?,
)

data class FeedBodyModel(
    val type: FeedBodyType,
    val title: SDTextModel?,
    val content: SDTextModel?,
    val contentLeadingImageUrl: String?,
    val images: List<FeedImageModel>,
    val style: SDSurfaceStyleModel?,
    val rating: FeedRatingModel?,
)

enum class FeedBodyType {
    CONTENT_ONLY,
    CONTENT_WITH_TITLE,
    CONTENT_WITH_TITLE_AND_IMAGES,
    CONTENT_WITH_IMAGES;

    companion object {
        private const val TITLE_CONTENT_IMAGES = "TITLE_CONTENT_IMAGES"

        fun from(value: String?): FeedBodyType = when (value) {
            TITLE_CONTENT_IMAGES -> CONTENT_WITH_IMAGES
            else -> entries.firstOrNull { it.name == value } ?: CONTENT_ONLY
        }
    }
}

data class FeedImageModel(
    val imageUrl: String,
    val ratio: Float,
)

data class FeedRatingModel(
    val starRating: Float,
    val maxRating: Int,
    val filledColor: String?,
    val emptyColor: String?,
)
