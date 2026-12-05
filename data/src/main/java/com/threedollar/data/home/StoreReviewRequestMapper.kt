package com.threedollar.data.home

import com.threedollar.domain.home.data.store.UploadFileModel
import com.threedollar.network.request.ImageRequest
import com.threedollar.network.request.StoreReviewRequest

internal fun storeReviewCreateRequest(contents: String, rating: Int?, storeId: Int, images: List<UploadFileModel>) = StoreReviewRequest(
    contents = contents,
    rating = rating,
    storeId = storeId,
    images = images.map { it.asImageRequest() },
    feedbacks = emptyList(),
)

internal fun storeReviewUpdateRequest(contents: String, rating: Int, images: List<UploadFileModel>) = StoreReviewRequest(
    contents = contents,
    rating = rating,
    images = images.map { it.asImageRequest() },
)

private fun UploadFileModel.asImageRequest() = ImageRequest(url = imageUrl, width = width, height = height)
