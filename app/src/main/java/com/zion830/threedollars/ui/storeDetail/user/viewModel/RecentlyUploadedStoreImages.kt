package com.zion830.threedollars.ui.storeDetail.user.viewModel

import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.data.store.SaveImagesModel

data class RecentlyUploadedStoreImages(val images: List<ImageContentModel> = emptyList()) {

    private val imageIds: Set<Int> get() = images.mapTo(mutableSetOf()) { it.imageId }

    fun prepend(saved: List<SaveImagesModel>): RecentlyUploadedStoreImages {
        val uploaded = saved.map { it.toImageContentModel() }
        val uploadedIds = uploaded.mapTo(mutableSetOf()) { it.imageId }
        return copy(images = uploaded + images.filterNot { it.imageId in uploadedIds })
    }

    fun remove(imageId: Int): RecentlyUploadedStoreImages = copy(images = images.filterNot { it.imageId == imageId })

    fun isUploadedHere(image: ImageContentModel): Boolean = image.imageId in imageIds

    private fun SaveImagesModel.toImageContentModel() = ImageContentModel(
        createdAt = createdAt,
        imageId = imageId,
        updatedAt = updatedAt,
        url = url,
    )
}
