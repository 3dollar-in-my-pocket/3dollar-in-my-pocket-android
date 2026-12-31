package com.zion830.threedollars.ui.interestarea.model

import androidx.compose.runtime.Immutable
import com.naver.maps.geometry.LatLng
import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.zion830.threedollars.ui.address.AddressLabel
import com.zion830.threedollars.ui.dialog.category.StoreCategory
import com.zion830.threedollars.ui.dialog.category.StoreCategoryItem

enum class InterestAreaAlertPicker {
    LOCATION,
    CATEGORY,
}

enum class RegisteredAreasCheck {
    LOADING,
    FAILED,
    DONE,
}

@Immutable
data class InterestAreaAlertUiState(
    val location: LatLng? = null,
    val editingArea: InterestAreaModel? = null,
    val addressLabel: AddressLabel = AddressLabel.Loading,
    val pickerAddressLabel: AddressLabel = AddressLabel.Loading,
    val radiusMeters: Int = InterestAreaRadius.DEFAULT_METERS,
    val selectedCategoryIds: Set<String> = emptySet(),
    val categories: List<StoreCategory> = emptyList(),
    val registeredAreas: List<InterestAreaModel> = emptyList(),
    val registeredAreasCheck: RegisteredAreasCheck = RegisteredAreasCheck.DONE,
    val isLoggedIn: Boolean = true,
    val isNotificationEnabled: Boolean = true,
    val isSaving: Boolean = false,
    val picker: InterestAreaAlertPicker? = null,
) {
    val isVisible: Boolean
        get() = location != null

    val radiusChoices: List<Int>
        get() = InterestAreaRadius.choices(editingArea?.radiusMeters)

    val isAllCategories: Boolean
        get() = selectedCategoryIds.isEmpty()

    val shortcutCategories: List<StoreCategoryItem>
        get() = categories.flatMap { it.items }
            .distinctBy { it.id }
            .filterIndexed { index, item -> index < SHORTCUT_CATEGORY_COUNT || item.id in selectedCategoryIds }

    val replacedArea: InterestAreaModel?
        get() {
            val address = (addressLabel as? AddressLabel.Found)?.address ?: return null
            return registeredAreas.firstOrNull {
                it.interestAreaId != editingArea?.interestAreaId &&
                    InterestAreaAddress.isSameNeighborhood(fullAddress = address, neighborhoodAddress = it.address)
            }
        }

    val canSubmit: Boolean
        get() = !isSaving && registeredAreasCheck != RegisteredAreasCheck.LOADING && addressLabel != AddressLabel.Loading

    fun toDraft(): InterestAreaDraft? = location?.let {
        InterestAreaDraft(
            name = editingArea?.name ?: replacedArea?.name,
            latitude = it.latitude,
            longitude = it.longitude,
            radiusMeters = radiusMeters,
            categoryIds = selectedCategoryIds.toList(),
        )
    }

    fun toggleCategory(categoryId: String): InterestAreaAlertUiState = copy(
        selectedCategoryIds = if (categoryId in selectedCategoryIds) {
            selectedCategoryIds - categoryId
        } else {
            selectedCategoryIds + categoryId
        },
    )

    fun closed(): InterestAreaAlertUiState = InterestAreaAlertUiState(
        categories = categories,
        isLoggedIn = isLoggedIn,
        isNotificationEnabled = isNotificationEnabled,
    )

    private companion object {
        const val SHORTCUT_CATEGORY_COUNT = 2
    }
}

sealed interface InterestAreaAlertIntent {
    data object LoadCategories : InterestAreaAlertIntent
    data class OpenForRegister(val location: LatLng) : InterestAreaAlertIntent
    data class OpenForEdit(val area: InterestAreaModel) : InterestAreaAlertIntent
    data class OnDeviceStateChanged(val isLoggedIn: Boolean, val isNotificationEnabled: Boolean) : InterestAreaAlertIntent
    data object OnDismiss : InterestAreaAlertIntent
    data object OnNotificationSettingClick : InterestAreaAlertIntent
    data object OnSubmitClick : InterestAreaAlertIntent

    sealed interface Edit : InterestAreaAlertIntent
    data class OnRadiusClick(val radiusMeters: Int) : Edit
    data object OnAllCategoriesClick : Edit
    data class OnCategoryClick(val categoryId: String) : Edit
    data object OnMoreCategoriesClick : Edit
    data class OnCategoriesPicked(val categoryIds: Set<String>) : Edit
    data object OnChangeLocationClick : Edit
    data class OnPickerLocationMoved(val location: LatLng) : Edit
    data class OnLocationPicked(val location: LatLng) : Edit
    data object OnPickerClose : Edit
}

sealed interface InterestAreaAlertEffect {
    data class ShowError(val error: Throwable) : InterestAreaAlertEffect
    data class Finished(val outcome: InterestAreaSaveOutcome) : InterestAreaAlertEffect
    data object RequestLogin : InterestAreaAlertEffect
    data object OpenNotificationSetting : InterestAreaAlertEffect
}
