package com.zion830.threedollars.ui.write.menuextraction

import androidx.annotation.StringRes
import com.threedollar.domain.home.data.store.SelectCategoryModel
import java.io.File

data class MenuExtractionState(
    val phase: Phase = Phase.IDLE,
    val recognizedMenuCount: Int = 0,
    val categories: List<SelectCategoryModel> = emptyList(),
    val selectedCategoryId: String? = null,
) {
    enum class Phase { IDLE, LOADING, RESULT }
}

sealed interface MenuExtractionEffect {
    data class ShowErrorAlert(val message: String?, @StringRes val fallbackMessageRes: Int) : MenuExtractionEffect
    data class ShowToast(@StringRes val messageRes: Int) : MenuExtractionEffect

    data class Completed(val categories: List<SelectCategoryModel>, val menuBoardImage: File?) : MenuExtractionEffect
}
