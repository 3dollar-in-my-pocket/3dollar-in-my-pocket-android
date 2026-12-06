package com.zion830.threedollars.ui.storeDetail.user.viewModel

import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.data.store.SaveImagesModel

data class StoreImageLocalChanges(
    val uploadedImages: List<ImageContentModel> = emptyList(),
    val deletedImageIds: Set<Int> = emptySet(),
) {

    fun prependUploaded(saved: List<SaveImagesModel>): StoreImageLocalChanges {
        val uploaded = saved.map { it.toImageContentModel() }.sortedByDescending { it.imageId }
        val uploadedIds = uploaded.mapTo(mutableSetOf()) { it.imageId }
        return copy(uploadedImages = uploaded + uploadedImages.filterNot { it.imageId in uploadedIds })
    }

    fun delete(imageId: Int): StoreImageLocalChanges = copy(
        uploadedImages = uploadedImages.filterNot { it.imageId == imageId },
        deletedImageIds = deletedImageIds + imageId,
    )

    fun hidesFromServerList(image: ImageContentModel): Boolean =
        image.imageId in deletedImageIds || uploadedImages.any { it.imageId == image.imageId }

    private fun SaveImagesModel.toImageContentModel() = ImageContentModel(
        createdAt = createdAt,
        imageId = imageId,
        updatedAt = updatedAt,
        url = url,
    )
}
