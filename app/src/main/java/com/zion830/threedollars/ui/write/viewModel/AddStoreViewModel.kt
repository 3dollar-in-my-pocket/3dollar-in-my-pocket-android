package com.zion830.threedollars.ui.write.viewModel

import android.annotation.SuppressLint
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.naver.maps.geometry.LatLng
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.common.ext.isRunning
import com.threedollar.domain.address.repository.AddressRepository
import com.threedollar.domain.home.data.store.CategoryModel
import com.threedollar.domain.home.data.store.DayOfTheWeekType
import com.threedollar.domain.home.data.store.PaymentType
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.home.request.MenuModelRequest
import com.threedollar.domain.home.request.OpeningHourRequest
import com.threedollar.domain.home.request.UserStoreModelRequest
import com.zion830.threedollars.datasource.StoreDataSource
import com.zion830.threedollars.datasource.model.v2.response.store.toStoreCategories
import com.zion830.threedollars.ui.address.AddressLookup
import com.zion830.threedollars.ui.dialog.NearStoreInfo
import com.zion830.threedollars.ui.write.menuextraction.moveMenu
import com.zion830.threedollars.utils.TimeUtils
import kotlinx.coroutines.flow.collect
import com.zion830.threedollars.utils.isPreciseLocationAvailable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import com.zion830.threedollars.ui.write.menuextraction.MenuBoardImage
import com.zion830.threedollars.ui.write.menuextraction.MenuBoardImageUploader
import com.zion830.threedollars.ui.write.menuextraction.MenuExtractionFlow
import com.zion830.threedollars.ui.write.menuextraction.MenuExtractionLog
import com.zion830.threedollars.ui.write.menuextraction.firstExtractedCategoryId
import com.zion830.threedollars.ui.write.menuextraction.mergeExtracted

@HiltViewModel
class AddStoreViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val fusedLocationProviderClient: FusedLocationProviderClient,
    private val storeDataSource: StoreDataSource,
    private val menuBoardImageUploader: MenuBoardImageUploader,
    addressRepository: AddressRepository,
) : BaseViewModel() {

    private val _state = MutableStateFlow(AddStoreContract.State())
    val state: StateFlow<AddStoreContract.State> = _state.asStateFlow()
    override val screenName: ScreenName = ScreenName.EDIT_STORE

    private val _effect = MutableSharedFlow<AddStoreContract.Effect>()
    val effect: SharedFlow<AddStoreContract.Effect> = _effect.asSharedFlow()

    private val _removedCategoriesData: MutableMap<String, List<UserStoreMenuModel>> = mutableMapOf()

    private var submitStoreJob: Job? = null

    private val menuBoardImage = MenuBoardImage()

    private val addressLookup = AddressLookup(addressRepository, viewModelScope, ADDRESS_LOOKUP_SETTLE_MILLIS)

    init {
        addressLookup.label.onEach { label -> _state.update { it.copy(locationAddress = label) } }.launchIn(viewModelScope)
        loadAvailableCategories()
        loadCurrentLocation()
    }

    @SuppressLint("MissingPermission")
    private fun loadCurrentLocation() {
        if (isPreciseLocationAvailable()) {
            fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
                location?.let { updateLocation(LatLng(it.latitude, it.longitude)) }
            }
        }
    }

    fun processIntent(intent: AddStoreContract.Intent) {
        when (intent) {
            is AddStoreContract.Intent.SetStoreName -> setStoreName(intent.name)
            is AddStoreContract.Intent.SetStoreType -> setStoreType(intent.type)
            is AddStoreContract.Intent.SetAddress -> setAddress(intent.address)
            is AddStoreContract.Intent.UpdateLocation -> updateLocation(intent.location)
            is AddStoreContract.Intent.ChangeSelectCategory -> changeSelectCategory(intent.category)
            is AddStoreContract.Intent.UpdateSelectedCategories -> updateSelectedCategories(intent.categoryIds)
            is AddStoreContract.Intent.RemoveCategory -> removeCategory(intent.category)
            is AddStoreContract.Intent.RemoveAllCategories -> removeAllCategories()
            is AddStoreContract.Intent.SetSelectedCategoryId -> setSelectedCategoryId(intent.categoryId)
            is AddStoreContract.Intent.AddMenuToCategory -> addMenuToCategory(intent.categoryId)
            is AddStoreContract.Intent.RemoveMenuFromCategory -> removeMenuFromCategory(intent.categoryId, intent.menuIndex)
            is AddStoreContract.Intent.MoveMenuInCategory -> moveMenuInCategory(intent.categoryId, intent.fromIndex, intent.toIndex)
            is AddStoreContract.Intent.UpdateMenuInCategory -> updateMenuInCategory(intent.categoryId, intent.menuIndex, intent.name, intent.price, intent.count)
            is AddStoreContract.Intent.TogglePaymentMethod -> togglePaymentMethod(intent.paymentType)
            is AddStoreContract.Intent.ToggleDay -> toggleDay(intent.day)
            is AddStoreContract.Intent.SetStartTime -> setStartTime(intent.time)
            is AddStoreContract.Intent.SetEndTime -> setEndTime(intent.time)
            is AddStoreContract.Intent.SubmitNewStore -> submitNewStore()
            is AddStoreContract.Intent.UpdateStoreWithDetails -> updateStoreWithDetails(intent.isMenuAddition)
            is AddStoreContract.Intent.ClearError -> clearError()
            is AddStoreContract.Intent.SetSelectCategoryList -> setSelectCategoryModelList(intent.list)
            is AddStoreContract.Intent.ApplyExtractedMenus -> applyExtractedMenus(intent.list, intent.menuBoardImage)
            is AddStoreContract.Intent.MarkMenuExtractionUsed -> markMenuExtractionUsed()
            is AddStoreContract.Intent.CheckNearStore -> checkNearStore(intent.location)
            is AddStoreContract.Intent.ResetState -> resetState()
        }
    }

    private fun loadAvailableCategories() {
        viewModelScope.launch(coroutineExceptionHandler) {
            storeDataSource.getCategories().collect { response ->
                if (response.isSuccessful) {
                    val categoriesList = response.body()?.data ?: emptyList()
                    _state.update {
                        it.copy(storeCategories = categoriesList.toStoreCategories())
                    }
                }
            }
        }
    }

    private fun setStoreName(name: String) {
        _state.update { it.copy(storeName = name) }
    }

    private fun setStoreType(type: String?) {
        _state.update { it.copy(storeType = type) }
    }

    private fun setAddress(address: String) {
        _state.update { it.copy(address = address) }
    }

    private fun updateLocation(location: LatLng?) {
        _state.update { it.copy(selectedLocation = location) }
        if (location != null) addressLookup.lookup(location) else addressLookup.clear()
    }

    private fun setSelectedCategoryId(categoryId: String?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
    }

    private fun changeSelectCategory(categoryModel: CategoryModel) {
        _state.update { currentState ->
            val list = currentState.selectCategoryList
            val newList: List<SelectCategoryModel>
            var newSelectedCategoryId = currentState.selectedCategoryId

            val existsInList = list.any { it.menuType.categoryId == categoryModel.categoryId }

            if (existsInList) {
                val categoryToRemove = list.find { it.menuType.categoryId == categoryModel.categoryId }
                categoryToRemove?.menuDetail?.let { menuList ->
                    if (menuList.isNotEmpty()) {
                        _removedCategoriesData[categoryModel.categoryId] = menuList
                    }
                }

                if (currentState.selectedCategoryId == categoryModel.categoryId) {
                    val remaining = list.filter { it.menuType.categoryId != categoryModel.categoryId }
                    newSelectedCategoryId = remaining.firstOrNull()?.menuType?.categoryId
                }

                newList = list.filter { it.menuType.categoryId != categoryModel.categoryId }
            } else {
                if (list.size < 10) {
                    val savedMenus = _removedCategoriesData[categoryModel.categoryId]
                    val menuDetail = savedMenus ?: listOf(
                        UserStoreMenuModel(
                            category = categoryModel,
                            menuId = 0,
                            name = "",
                            price = ""
                        )
                    )
                    newList = list + SelectCategoryModel(menuType = categoryModel, menuDetail = menuDetail)

                    if (list.isEmpty()) {
                        newSelectedCategoryId = categoryModel.categoryId
                    }
                } else {
                    newList = list
                }
            }

            currentState.copy(
                selectCategoryList = newList,
                selectedCategoryId = newSelectedCategoryId
            )
        }
    }

    private fun updateSelectedCategories(categoryIds: List<String>) {
        _state.update { currentState ->
            val existingList = currentState.selectCategoryList
            val existingIds = existingList.map { it.menuType.categoryId }.toSet()
            val newIds = categoryIds.toSet()

            existingList.filter { it.menuType.categoryId !in newIds }.forEach { removed ->
                removed.menuDetail?.let { menuList ->
                    if (menuList.isNotEmpty()) {
                        _removedCategoriesData[removed.menuType.categoryId] = menuList
                    }
                }
            }

            val allCategoryItems = currentState.storeCategories.flatMap { it.items }

            val newList = categoryIds.mapNotNull { categoryId ->
                val existing = existingList.find { it.menuType.categoryId == categoryId }
                if (existing != null) {
                    existing
                } else {
                    val item = allCategoryItems.find { it.id == categoryId }
                    item?.let {
                        val categoryModel = CategoryModel(
                            categoryId = it.id,
                            name = it.name,
                            description = it.description,
                            imageUrl = it.imageUrl,
                            disableImageUrl = it.disableImageUrl,
                            isNew = it.isNew
                        )
                        val savedMenus = _removedCategoriesData[categoryId]
                        val menuDetail = savedMenus ?: listOf(
                            UserStoreMenuModel(
                                category = categoryModel,
                                menuId = 0,
                                name = "",
                                price = ""
                            )
                        )
                        SelectCategoryModel(menuType = categoryModel, menuDetail = menuDetail)
                    }
                }
            }

            val newSelectedCategoryId = when {
                newList.isEmpty() -> null
                newList.any { it.menuType.categoryId == currentState.selectedCategoryId } -> currentState.selectedCategoryId
                else -> newList.firstOrNull()?.menuType?.categoryId
            }

            currentState.copy(
                selectCategoryList = newList,
                selectedCategoryId = newSelectedCategoryId
            )
        }
    }

    private fun removeCategory(categoryModel: CategoryModel) {
        _state.update { currentState ->
            currentState.copy(
                selectCategoryList = currentState.selectCategoryList.filter {
                    it.menuType.categoryId != categoryModel.categoryId
                }
            )
        }
    }

    private fun removeAllCategories() {
        _state.update { it.copy(selectCategoryList = emptyList()) }
    }

    private fun addMenuToCategory(categoryId: String) {
        _state.update { currentState ->
            val updatedList = currentState.selectCategoryList.map { selectCategory ->
                if (selectCategory.menuType.categoryId == categoryId) {
                    val currentMenus = selectCategory.menuDetail ?: emptyList()
                    val newMenu = UserStoreMenuModel(
                        category = selectCategory.menuType,
                        menuId = 0,
                        name = "",
                        price = ""
                    )
                    selectCategory.copy(menuDetail = currentMenus + newMenu)
                } else {
                    selectCategory
                }
            }
            currentState.copy(selectCategoryList = updatedList)
        }
    }

    private fun removeMenuFromCategory(categoryId: String, menuIndex: Int) {
        _state.update { currentState ->
            val updatedList = currentState.selectCategoryList.map { selectCategory ->
                if (selectCategory.menuType.categoryId == categoryId) {
                    val currentMenus = selectCategory.menuDetail ?: emptyList()
                    if (currentMenus.size > 1) {
                        selectCategory.copy(menuDetail = currentMenus.filterIndexed { index, _ -> index != menuIndex })
                    } else {
                        selectCategory
                    }
                } else {
                    selectCategory
                }
            }
            currentState.copy(selectCategoryList = updatedList)
        }
    }

    private fun moveMenuInCategory(categoryId: String, fromIndex: Int, toIndex: Int) {
        _state.update { it.copy(selectCategoryList = it.selectCategoryList.moveMenu(categoryId, fromIndex, toIndex)) }
    }

    private fun updateMenuInCategory(categoryId: String, menuIndex: Int, name: String, price: String, count: Int?) {
        _state.update { currentState ->
            val updatedList = currentState.selectCategoryList.map { selectCategory ->
                if (selectCategory.menuType.categoryId == categoryId) {
                    val currentMenus = selectCategory.menuDetail ?: emptyList()
                    val updatedMenus = currentMenus.mapIndexed { index, menu ->
                        if (index == menuIndex) {
                            menu.copy(name = name, price = price, count = count)
                        } else {
                            menu
                        }
                    }
                    selectCategory.copy(menuDetail = updatedMenus)
                } else {
                    selectCategory
                }
            }
            currentState.copy(selectCategoryList = updatedList)
        }
    }

    private fun togglePaymentMethod(paymentType: PaymentType) {
        _state.update { currentState ->
            val current = currentState.selectedPaymentMethods
            val updated = if (current.contains(paymentType)) {
                current - paymentType
            } else {
                current + paymentType
            }
            currentState.copy(selectedPaymentMethods = updated)
        }
    }

    private fun toggleDay(day: DayOfTheWeekType) {
        _state.update { currentState ->
            val current = currentState.selectedDays
            val updated = if (current.contains(day)) {
                current - day
            } else {
                current + day
            }
            currentState.copy(selectedDays = updated)
        }
    }

    private fun setStartTime(time: String) {
        _state.update { currentState ->
            currentState.copy(openingHours = currentState.openingHours.copy(startTime = time))
        }
    }

    private fun setEndTime(time: String) {
        _state.update { currentState ->
            currentState.copy(openingHours = currentState.openingHours.copy(endTime = time))
        }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }

    private fun validateAndNormalizeMenu(menu: UserStoreMenuModel): UserStoreMenuModel {
        val hasName = !menu.name.isNullOrBlank()
        val hasPrice = !menu.price.isNullOrBlank()
        val hasCount = menu.count != null

        val isNamelessWithOnlyPriceOrCount = !hasName && hasPrice != hasCount
        val isNamedWithPriceButNoCount = hasName && hasPrice && !hasCount

        return when {
            isNamelessWithOnlyPriceOrCount -> menu.copy(price = "", count = null)
            isNamedWithPriceButNoCount -> menu.copy(count = DEFAULT_MENU_COUNT)
            else -> menu
        }
    }

    private fun buildValidatedMenuRequests(
        categories: List<SelectCategoryModel>
    ): List<MenuModelRequest> {
        val validatedMenus = categories.flatMap { category ->
            category.menuDetail?.map { menu ->
                validateAndNormalizeMenu(menu) to category.menuType.categoryId
            } ?: emptyList()
        }

        val menuRequests = validatedMenus.mapNotNull { (menu, categoryId) ->
            val hasName = !menu.name.isNullOrBlank()
            val hasPrice = !menu.price.isNullOrBlank()
            val hasCount = menu.count != null
            if (hasName || (hasPrice && hasCount)) {
                MenuModelRequest(
                    name = menu.name ?: "",
                    count = menu.count,
                    price = menu.price?.toIntOrNull(),
                    category = categoryId,
                    description = null
                )
            } else null
        }

        return menuRequests + emptyMenusForCategoriesWithoutMenu(categories, menuRequests)
    }

    private fun emptyMenusForCategoriesWithoutMenu(
        categories: List<SelectCategoryModel>,
        menuRequests: List<MenuModelRequest>,
    ): List<MenuModelRequest> {
        val categoriesWithMenu = menuRequests.map { it.category }.toSet()
        return categories
            .filter { it.menuType.categoryId !in categoriesWithMenu }
            .map { category ->
                MenuModelRequest(
                    name = "",
                    count = null,
                    price = null,
                    category = category.menuType.categoryId,
                    description = null
                )
            }
    }

    private fun submitNewStore() {
        if (submitStoreJob.isRunning) {
            return
        }

        val currentState = _state.value
        val location = currentState.selectedLocation ?: return
        val name = currentState.storeName

        if (name.isBlank()) return

        val finalMenuRequests = buildValidatedMenuRequests(currentState.selectCategoryList)

        val request = UserStoreModelRequest(
            latitude = location.latitude,
            longitude = location.longitude,
            storeName = name,
            salesType = currentState.storeType,
            appearanceDays = currentState.selectedDays.toList(),
            openingHours = currentState.openingHours.let {
                OpeningHourRequest(
                    startTime = TimeUtils.convertTo24HourFormat(it.startTime),
                    endTime = TimeUtils.convertTo24HourFormat(it.endTime)
                )
            }.takeIf {
                !it.startTime.isNullOrBlank() || !it.endTime.isNullOrBlank()
            },
            paymentMethods = currentState.selectedPaymentMethods.toList(),
            menuRequests = finalMenuRequests,
        )

        addNewStore(request)
    }

    private fun addNewStore(userStoreModelRequest: UserStoreModelRequest) {
        _state.update { it.copy(isLoading = true, error = null) }
        showLoading()

        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.postUserStore(userStoreModelRequest).collect {
                if (it.ok) {
                    it.data?.let { data ->
                        menuBoardImageUploader.upload(data.storeId, menuBoardImage)
                        _state.update { state ->
                            state.copy(
                                isLoading = false,
                                createdStoreId = data.storeId,
                                createdStoreInfo = data
                            )
                        }
                        LogManager.sendPageView(
                            ScreenName.WRITE_DETAIL_COMPLETE,
                            MenuExtractionLog.WRITE_DETAIL_COMPLETE_CLASS_NAME,
                            MenuExtractionLog.writeDetailCompleteParameters(_state.value.isMenuExtractionUsed),
                        )
                        _effect.emit(AddStoreContract.Effect.StoreCreated(data.storeId, data))
                    }
                } else {
                    _state.update { state -> state.copy(isLoading = false, error = it.message) }
                    _effect.emit(AddStoreContract.Effect.ShowError(it.message ?: "Unknown error"))
                    _serverError.emit(it.message)
                }
            }
            hideLoading()
        }.also {
            submitStoreJob = it
        }
    }

    private fun updateStoreWithDetails(isMenuAddition: Boolean) {
        val currentState = _state.value
        val storeId = currentState.createdStoreId ?: return
        val location = currentState.selectedLocation ?: return

        val menuRequests = buildValidatedMenuRequests(currentState.selectCategoryList)

        val request = UserStoreModelRequest(
            latitude = location.latitude,
            longitude = location.longitude,
            storeName = currentState.storeName,
            salesType = currentState.storeType,
            appearanceDays = currentState.selectedDays.toList(),
            openingHours = currentState.openingHours.let {
                OpeningHourRequest(
                    startTime = TimeUtils.convertTo24HourFormat(it.startTime),
                    endTime = TimeUtils.convertTo24HourFormat(it.endTime)
                )
            }.takeIf {
                !it.startTime.isNullOrBlank() || !it.endTime.isNullOrBlank()
            },
            paymentMethods = currentState.selectedPaymentMethods.toList(),
            menuRequests = menuRequests,
        )

        _state.update { it.copy(isLoading = true, error = null) }
        showLoading()

        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.putUserStore(request, storeId).collect {
                if (it.ok) {
                    if (isMenuAddition) {
                        menuBoardImageUploader.upload(storeId, menuBoardImage)
                    }
                    it.data?.let { data ->
                        _state.update { state -> state.copy(isLoading = false, createdStoreInfo = data) }
                    }
                    if (isMenuAddition) {
                        LogManager.sendEvent(
                            MenuExtractionLog.editStoreCompleteEvent(
                                menuExtractionUsed = _state.value.isMenuExtractionUsed,
                                editedMenu = true,
                                flow = MenuExtractionFlow.AFTER_CREATE,
                            )
                        )
                    }
                    _effect.emit(AddStoreContract.Effect.StoreUpdated)
                } else {
                    _state.update { state -> state.copy(isLoading = false, error = it.message) }
                    _effect.emit(AddStoreContract.Effect.ShowError(it.message ?: "Unknown error"))
                    _serverError.emit(it.message)
                }
            }
            hideLoading()
        }
    }

    private fun setSelectCategoryModelList(list: List<SelectCategoryModel>) {
        _state.update { it.copy(selectCategoryList = list) }
    }

    private fun applyExtractedMenus(list: List<SelectCategoryModel>, image: File?) {
        menuBoardImage.register(image)
        _state.update {
            val merged = it.selectCategoryList.mergeExtracted(list)
            it.copy(
                selectCategoryList = merged,
                selectedCategoryId = merged.firstExtractedCategoryId(list),
            )
        }
    }

    private fun markMenuExtractionUsed() {
        _state.update { it.copy(isMenuExtractionUsed = true) }
    }

    private fun checkNearStore(location: LatLng) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.getStoreNearExists(
                distance = 50.0,
                mapLatitude = location.latitude,
                mapLongitude = location.longitude
            ).collect { response ->
                val stores = response.data?.contentModels ?: emptyList()
                val nearStoreInfos = NearStoreInfo.fromContentModels(stores)
                _effect.emit(
                    AddStoreContract.Effect.NearStoreExists(
                        exists = stores.isNotEmpty(),
                        nearStores = nearStoreInfos
                    )
                )
            }
        }
    }

    private fun resetState() {
        menuBoardImage.consume()?.delete()
        addressLookup.clear()
        _state.update { AddStoreContract.State() }
        _removedCategoriesData.clear()
        loadAvailableCategories()
        loadCurrentLocation()
    }
}

private const val DEFAULT_MENU_COUNT = 1
private const val ADDRESS_LOOKUP_SETTLE_MILLIS = 500L
