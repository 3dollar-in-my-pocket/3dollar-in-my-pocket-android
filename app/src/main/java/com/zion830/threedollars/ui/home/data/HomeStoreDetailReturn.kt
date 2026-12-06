package com.zion830.threedollars.ui.home.data

import android.app.Activity

internal data class HomeStoreDetailReturn(
    val refreshesHomeList: Boolean,
    val refreshesStorePreview: Boolean,
) {
    companion object {
        fun from(resultCode: Int, isStorePreviewOpen: Boolean): HomeStoreDetailReturn =
            HomeStoreDetailReturn(
                refreshesHomeList = resultCode == Activity.RESULT_OK,
                refreshesStorePreview = isStorePreviewOpen,
            )
    }
}
