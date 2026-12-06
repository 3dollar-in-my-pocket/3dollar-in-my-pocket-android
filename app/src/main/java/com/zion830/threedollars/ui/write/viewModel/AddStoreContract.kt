package com.zion830.threedollars.ui.write.viewModel

import com.naver.maps.geometry.LatLng
import com.threedollar.domain.home.data.store.CategoryModel
import com.threedollar.domain.home.data.store.DayOfTheWeekType
import com.threedollar.domain.home.data.store.PaymentType
import com.threedollar.domain.home.data.store.PostUserStoreModel
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.request.OpeningHourRequest
import com.threedollar.domain.home.request.UserStoreModelRequest
import com.zion830.threedollars.ui.address.AddressLabel
import com.zion830.threedollars.ui.dialog.NearStoreInfo
import com.zion830.threedollars.ui.dialog.category.StoreCategory
import java.io.File

object AddStoreContract {

    data class State(
        val storeName: String = "",
        val storeType: String? = null,
        val address: String = "",
        val selectedLocation: LatLng? = null,
        val locationAddress: AddressLabel = AddressLabel.Loading,
        val selectCategoryList: List<SelectCategoryModel> = emptyList(),
        val selectedCategoryId: String? = null,
        val storeCategories: List<StoreCategory> = emptyList(),
        val selectedPaymentMethods: Set<PaymentType> = emptySet(),
        val selectedDays: Set<DayOfTheWeekType> = emptySet(),
        val openingHours: OpeningHourRequest = OpeningHourRequest(),
        val createdStoreId: Int? = null,
        val createdStoreInfo: PostUserStoreModel? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isMenuExtractionUsed: Boolean = false,
    ) {
        val isRequiredInfoValid: Boolean
            get() = storeName.isNotBlank() && storeType != null && selectedLocation != null

        val isMenuDetailCompleted: Boolean
            get() = selectCategoryList.any { category ->
                category.menuDetail?.any { menu ->
                    !menu.name.isNullOrBlank() || !menu.price.isNullOrBlank()
                } == true
            }

        val isStoreDetailCompleted: Boolean
            get() = selectedPaymentMethods.isNotEmpty() ||
                    selectedDays.isNotEmpty() ||
                !openingHours.startTime.isNullOrBlank() ||
                !openingHours.endTime.isNullOrBlank()
    }

    sealed class Intent {
        data class SetStoreName(val name: String) : Intent()
        data class SetStoreType(val type: String?) : Intent()
        data class SetAddress(val address: String) : Intent()
        data class UpdateLocation(val location: LatLng?) : Intent()
        data class ChangeSelectCategory(val category: CategoryModel) : Intent()
        data class UpdateSelectedCategories(val categoryIds: List<String>) : Intent()
        data class RemoveCategory(val category: CategoryModel) : Intent()
        object RemoveAllCategories : Intent()
        data class SetSelectedCategoryId(val categoryId: String?) : Intent()
        data class AddMenuToCategory(val categoryId: String) : Intent()
        data class RemoveMenuFromCategory(val categoryId: String, val menuIndex: Int) : Intent()
        data class MoveMenuInCategory(val categoryId: String, val fromIndex: Int, val toIndex: Int) : Intent()
        data class UpdateMenuInCategory(
            val categoryId: String,
            val menuIndex: Int,
            val name: String,
            val price: String,
            val count: Int?
        ) : Intent()
        data class TogglePaymentMethod(val paymentType: PaymentType) : Intent()
        data class ToggleDay(val day: DayOfTheWeekType) : Intent()
        data class SetStartTime(val time: String) : Intent()
        data class SetEndTime(val time: String) : Intent()
        object SubmitNewStore : Intent()
        data class UpdateStoreWithDetails(val isMenuAddition: Boolean) : Intent()
        object ClearError : Intent()
        data class SetSelectCategoryList(val list: List<SelectCategoryModel>) : Intent()

        data class ApplyExtractedMenus(val list: List<SelectCategoryModel>, val menuBoardImage: File?) : Intent()
        object MarkMenuExtractionUsed : Intent()
        data class CheckNearStore(val location: LatLng) : Intent()
        object ResetState : Intent()
    }

    sealed class Effect {
        data class ShowToast(val message: String) : Effect()
        data class ShowError(val message: String) : Effect()
        data class StoreCreated(val storeId: Int, val storeInfo: PostUserStoreModel) : Effect()
        object StoreUpdated : Effect()
        data class NearStoreExists(
            val exists: Boolean,
            val nearStores: List<NearStoreInfo> = emptyList()
        ) : Effect()
    }
}
