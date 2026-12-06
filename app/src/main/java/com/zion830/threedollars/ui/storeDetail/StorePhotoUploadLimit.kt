package com.zion830.threedollars.ui.storeDetail

import androidx.activity.result.contract.ActivityResultContracts

object StorePhotoUploadLimit {
    const val MAX_PHOTO_COUNT = 5

    fun <T> limit(items: List<T>): List<T> = items.take(MAX_PHOTO_COUNT)

    fun pickerContract() = ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTO_COUNT)
}
