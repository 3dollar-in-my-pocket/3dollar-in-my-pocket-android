package com.zion830.threedollars.ui.edit.viewModel

import androidx.lifecycle.viewModelScope
import com.naver.maps.geometry.LatLng
import com.threedollar.domain.address.repository.AddressRepository
import com.zion830.threedollars.ui.address.AddressLookup
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.common.base.BaseResponse
import com.threedollar.common.utils.toDefaultInt
import com.threedollar.domain.home.data.store.CategoryModel
import com.threedollar.domain.home.data.store.DayOfTheWeekType
import com.threedollar.domain.home.data.store.PaymentType
import com.threedollar.domain.home.data.store.PostUserStoreModel
import com.threedollar.domain.home.data.store.SaveImagesModel
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.home.request.MenuModelRequest
import com.threedollar.domain.home.request.OpeningHourRequest
import com.threedollar.domain.home.request.UserStoreModelRequest
import com.zion830.threedollars.datasource.StoreDataSource
import com.zion830.threedollars.datasource.model.v2.response.store.toStoreCategories
import com.zion830.threedollars.ui.write.menuextraction.moveMenu
import com.zion830.threedollars.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject
import com.zion830.threedollars.ui.write.menuextraction.MenuBoardImage
import com.zion830.threedollars.ui.write.menuextraction.MenuBoardImageUploader
import com.zion830.threedollars.ui.write.menuextraction.MenuExtractionFlow
import com.zion830.threedollars.ui.write.menuextraction.MenuExtractionLog
import com.zion830.threedollars.ui.write.menuextraction.firstExtractedCategoryId
import com.zion830.threedollars.ui.write.menuextraction.mergeExtracted

@HiltViewModel
class EditStoreViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val storeDataSource: StoreDataSource,
    private val menuBoardImageUploader: MenuBoardImageUploader,
    addressRepository: AddressRepository,
) : BaseViewModel() {

    private val _state = MutableStateFlow(EditStoreContract.State())
    val state: StateFlow<EditStoreContract.State> = _state.asStateFlow()
    override val screenName: ScreenName = ScreenName.EDIT_STORE

    private val _effect = MutableSharedFlow<EditStoreContract.Effect>()
    val effect: SharedFlow<EditStoreContract.Effect> = _effect.asSharedFlow()
    private var pendingStoreUpdateRetry = false
    private var pendingPhotoUploadRetry = false
    private var lastSubmitRequest: UserStoreModelRequest? = null
    private var isMenuEditConfirmed = false
    private val menuBoardImage = MenuBoardImage()
    private val tempAddressLookup = AddressLookup(addressRepository, viewModelScope)

    init {
        tempAddressLookup.label.onEach { label -> _state.update { it.copy(tempLocationAddress = label) } }.launchIn(viewModelScope)
        loadAvailableCategories()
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

    fun processIntent(intent: EditStoreContract.Intent) {
        when (intent) {
            is EditStoreContract.Intent.LoadStoreDetail -> loadStoreDetail(intent.storeId)
            is EditStoreContract.Intent.InitWithStoreData -> initWithStoreData(intent)
            is EditStoreContract.Intent.UpdateLocation -> updateLocation(intent.location)
            is EditStoreContract.Intent.UpdateTempLocation -> updateTempLocation(intent.location)
            is EditStoreContract.Intent.ConfirmLocation -> confirmLocation()
            is EditStoreContract.Intent.CancelLocationEdit -> cancelLocationEdit()
            is EditStoreContract.Intent.SetSelectCategoryList -> setSelectCategoryList(intent.list)
            is EditStoreContract.Intent.ApplyExtractedMenus -> applyExtractedMenus(intent.list, intent.menuBoardImage)
            is EditStoreContract.Intent.MarkMenuExtractionUsed -> markMenuExtractionUsed()
            is EditStoreContract.Intent.ChangeSelectCategory -> changeSelectCategory(intent.category)
            is EditStoreContract.Intent.UpdateSelectedCategories -> updateSelectedCategories(intent.categoryIds)
            is EditStoreContract.Intent.RemoveCategory -> removeCategory(intent.category)
            is EditStoreContract.Intent.RemoveAllCategories -> removeAllCategories()
            is EditStoreContract.Intent.SubmitEdit -> submitEdit(intent.request)
            is EditStoreContract.Intent.RetrySubmit -> retrySubmit()
            is EditStoreContract.Intent.NavigateToScreen -> navigateToScreen(intent.screen)
            is EditStoreContract.Intent.NavigateBack -> navigateBack()
            is EditStoreContract.Intent.OpenPhotoPicker -> openPhotoPicker()
            is EditStoreContract.Intent.AddPendingPhotos -> addPendingPhotos(intent.photos)
            is EditStoreContract.Intent.RemovePendingPhoto -> removePendingPhoto(intent.photoId)
            is EditStoreContract.Intent.UpdateStoreName -> updateStoreName(intent.name)
            is EditStoreContract.Intent.UpdateStoreType -> updateStoreType(intent.type)
            is EditStoreContract.Intent.TogglePaymentMethod -> togglePaymentMethod(intent.method)
            is EditStoreContract.Intent.ToggleAppearanceDay -> toggleAppearanceDay(intent.day)
            is EditStoreContract.Intent.UpdateStartTime -> updateStartTime(intent.time)
            is EditStoreContract.Intent.UpdateEndTime -> updateEndTime(intent.time)
            is EditStoreContract.Intent.UpdateAddress -> updateAddress(intent.address)
            is EditStoreContract.Intent.SetSelectedCategoryId -> setSelectedCategoryId(intent.categoryId)
            is EditStoreContract.Intent.AddMenuToCategory -> addMenuToCategory(intent.categoryId)
            is EditStoreContract.Intent.RemoveMenuFromCategory -> removeMenuFromCategory(intent.categoryId, intent.menuIndex)
            is EditStoreContract.Intent.MoveMenuInCategory -> moveMenuInCategory(intent.categoryId, intent.fromIndex, intent.toIndex)
            is EditStoreContract.Intent.UpdateMenuInCategory -> updateMenuInCategory(intent.categoryId, intent.menuIndex, intent.name, intent.price, intent.count)
            is EditStoreContract.Intent.ShowExitConfirmDialog -> showExitConfirmDialog()
            is EditStoreContract.Intent.HideExitConfirmDialog -> hideExitConfirmDialog()
            is EditStoreContract.Intent.ConfirmExit -> confirmExit()
            is EditStoreContract.Intent.ClearError -> clearError()
            is EditStoreContract.Intent.DismissSubmitError -> dismissSubmitError()
            is EditStoreContract.Intent.StartInfoEdit -> startInfoEdit()
            is EditStoreContract.Intent.ConfirmInfoChanges -> confirmInfoChanges()
            is EditStoreContract.Intent.CancelInfoEdit -> cancelInfoEdit()
            is EditStoreContract.Intent.StartMenuEdit -> startMenuEdit()
            is EditStoreContract.Intent.ConfirmMenuChanges -> confirmMenuChanges()
            is EditStoreContract.Intent.CancelMenuEdit -> cancelMenuEdit()
        }
    }

    private fun loadStoreDetail(storeId: Int) {
        if (_state.value.isInitialized) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _state.update { it.copy(isLoading = true) }
            showLoading()

            homeRepository.getUserStoreDetail(
                storeId = storeId,
                deviceLatitude = 0.0,
                deviceLongitude = 0.0,
                storeImagesCount = null,
                reviewsCount = null,
                visitHistoriesCount = null,
                filterVisitStartDate = ""
            ).collect { response ->
                hideLoading()
                val storeDetail = response.data
                if (response.ok && storeDetail != null) {
                    initializeFromStoreDetail(storeDetail)
                } else {
                    _state.update { it.copy(isLoading = false, isPhotoUploading = false) }
                    _effect.emit(EditStoreContract.Effect.ShowError(response.message ?: "Failed to load store"))
                }
            }
        }
    }

    private fun initializeFromStoreDetail(storeDetail: com.threedollar.domain.home.data.store.UserStoreDetailModel) {
        val store = storeDetail.store
        val location = LatLng(store.location.latitude, store.location.longitude)

        val selectCategoryModelList = store.categories.map { categoryModel ->
            val menus = store.menus.filter { menuModel ->
                menuModel.category.categoryId == categoryModel.categoryId
            }
            SelectCategoryModel(menuType = categoryModel, menus)
        }

        val openingHours = com.threedollar.domain.home.request.OpeningHourRequest(
            startTime = TimeUtils.toDisplayOpeningHour(store.openingHoursModel.startTime),
            endTime = TimeUtils.toDisplayOpeningHour(store.openingHoursModel.endTime)
        )

        _state.update {
            it.copy(
                storeId = store.storeId,
                storeName = store.name,
                storeType = store.salesType.name,
                photoCount = storeDetail.images.cursor.totalCount.toDefaultInt(),
                selectedLocation = location,
                address = store.address.fullAddress,
                selectCategoryList = selectCategoryModelList,
                selectedPaymentMethods = store.paymentMethods.toSet(),
                selectedDays = store.appearanceDays.sortedBy { it.ordinal }.toCollection(linkedSetOf()),
                openingHours = openingHours,
                isLoading = false,
                isPhotoUploading = false,
                isInitialized = true,
                pendingPhotos = emptyList(),
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
                originalStoreData = EditStoreContract.OriginalStoreData(
                    storeName = store.name,
                    storeType = store.salesType.name,
                    location = location,
                    address = store.address.fullAddress,
                    paymentMethods = store.paymentMethods.toSet(),
                    appearanceDays = store.appearanceDays.sortedBy { it.ordinal }.toCollection(linkedSetOf()),
                    openingHours = openingHours,
                    categories = selectCategoryModelList
                )
            )
        }
    }

    private fun initWithStoreData(intent: EditStoreContract.Intent.InitWithStoreData) {
        val openingHours = intent.openingHours.copy(
            startTime = TimeUtils.toDisplayOpeningHour(intent.openingHours.startTime),
            endTime = TimeUtils.toDisplayOpeningHour(intent.openingHours.endTime)
        )
        _state.update {
            it.copy(
                storeId = intent.storeId,
                storeName = intent.storeName,
                storeType = intent.storeType,
                photoCount = 0,
                selectedLocation = intent.location,
                address = intent.address,
                selectCategoryList = intent.categories,
                selectedPaymentMethods = intent.paymentMethods,
                selectedDays = intent.appearanceDays.sortedBy { it.ordinal }.toCollection(linkedSetOf()),
                openingHours = openingHours,
                isInitialized = true,
                pendingPhotos = emptyList(),
                isPhotoUploading = false,
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
                originalStoreData = EditStoreContract.OriginalStoreData(
                    storeName = intent.storeName,
                    storeType = intent.storeType,
                    location = intent.location,
                    address = intent.address,
                    paymentMethods = intent.paymentMethods,
                    appearanceDays = intent.appearanceDays.sortedBy { it.ordinal }.toCollection(linkedSetOf()),
                    openingHours = openingHours,
                    categories = intent.categories
                )
            )
        }
    }

    private fun updateLocation(location: LatLng?) {
        _state.update { currentState ->
            val newState = currentState.copy(selectedLocation = location)
            newState.copy(hasLocationChanges = checkLocationChanges(newState))
        }
    }

    private fun updateTempLocation(location: LatLng?) {
        _state.update { it.copy(tempLocation = location) }
        if (location != null) tempAddressLookup.lookup(location) else tempAddressLookup.clear()
    }

    private fun confirmLocation() {
        tempAddressLookup.clear()
        _state.update { currentState ->
            val newState = currentState.copy(selectedLocation = currentState.tempLocation, tempLocation = null)
            newState.copy(hasLocationChanges = checkLocationChanges(newState))
        }
    }

    private fun cancelLocationEdit() {
        tempAddressLookup.clear()
        _state.update { it.copy(tempLocation = null) }
    }

    private fun applyExtractedMenus(list: List<SelectCategoryModel>, image: File?) {
        menuBoardImage.register(image)
        _state.update {
            val merged = (it.tempSelectCategoryList ?: it.selectCategoryList).mergeExtracted(list)
            it.copy(
                tempSelectCategoryList = merged,
                selectedCategoryId = merged.firstExtractedCategoryId(list),
            )
        }
    }

    private fun markMenuExtractionUsed() {
        _state.update { it.copy(isMenuExtractionUsed = true) }
    }

    private fun setSelectCategoryList(list: List<SelectCategoryModel>) {
        _state.update { currentState ->
            val newState = currentState.copy(selectCategoryList = list)
            newState.copy(hasMenuChanges = checkMenuChanges(newState))
        }
    }

    private fun changeSelectCategory(categoryModel: CategoryModel) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            val existsInList = list.any { it.menuType.categoryId == categoryModel.categoryId }

            val newList = if (existsInList) {
                list.filter { it.menuType.categoryId != categoryModel.categoryId }
            } else {
                if (list.size < 10) {
                    list + SelectCategoryModel(
                        menuType = categoryModel,
                        menuDetail = listOf(
                            UserStoreMenuModel(
                                category = categoryModel,
                                menuId = 0,
                                name = "",
                                price = ""
                            )
                        )
                    )
                } else {
                    list
                }
            }

            currentState.copy(tempSelectCategoryList = newList)
        }
    }

    private fun updateSelectedCategories(categoryIds: List<String>) {
        _state.update { currentState ->
            val existingList = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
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
                        SelectCategoryModel(
                            menuType = categoryModel,
                            menuDetail = listOf(
                                UserStoreMenuModel(
                                    category = categoryModel,
                                    menuId = 0,
                                    name = "",
                                    price = ""
                                )
                            )
                        )
                    }
                }
            }

            val newSelectedCategoryId = when {
                newList.isEmpty() -> null
                newList.any { it.menuType.categoryId == currentState.selectedCategoryId } -> currentState.selectedCategoryId
                else -> newList.firstOrNull()?.menuType?.categoryId
            }

            currentState.copy(
                tempSelectCategoryList = newList,
                selectedCategoryId = newSelectedCategoryId
            )
        }
    }

    private fun removeCategory(categoryModel: CategoryModel) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            currentState.copy(
                tempSelectCategoryList = list.filter {
                    it.menuType.categoryId != categoryModel.categoryId
                }
            )
        }
    }

    private fun removeAllCategories() {
        _state.update { currentState ->
            currentState.copy(tempSelectCategoryList = emptyList())
        }
    }

    private fun validateAndNormalizeMenu(menu: UserStoreMenuModel): UserStoreMenuModel {
        val hasName = !menu.name.isNullOrBlank()
        val hasPrice = !menu.price.isNullOrBlank()
        val hasCount = menu.count != null

        return when {
            !hasName && hasPrice && !hasCount -> menu.copy(price = "", count = null)
            !hasName && !hasPrice && hasCount -> menu.copy(price = "", count = null)
            hasName && hasPrice && !hasCount -> menu.copy(count = 1)
            else -> menu
        }
    }

    private fun buildValidatedMenuRequests(categories: List<SelectCategoryModel>): List<MenuModelRequest> {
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
                    description = menu.description.ifEmpty { null }
                )
            } else null
        }

        val categoriesWithMenu = menuRequests.map { it.category }.toSet()
        val missingCategoryMenus = categories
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

        return menuRequests + missingCategoryMenus
    }

    private fun buildSubmitRequest(): UserStoreModelRequest {
        val state = _state.value
        val original = state.originalStoreData

        val hasLocationChange = original?.location?.latitude != state.selectedLocation?.latitude ||
            original?.location?.longitude != state.selectedLocation?.longitude
        val hasNameChange = original?.storeName != state.storeName
        val hasTypeChange = original?.storeType != state.storeType
        val hasDaysChange = original?.appearanceDays != state.selectedDays
        val hasHoursChange = original?.openingHours != state.openingHours
        val hasPaymentChange = original?.paymentMethods != state.selectedPaymentMethods
        val hasMenuChange = original?.categories != state.selectCategoryList

        val menuRequests = if (hasMenuChange) {
            buildValidatedMenuRequests(state.selectCategoryList)
        } else null

        return UserStoreModelRequest(
            latitude = if (hasLocationChange) state.selectedLocation?.latitude else null,
            longitude = if (hasLocationChange) state.selectedLocation?.longitude else null,
            storeName = if (hasNameChange) state.storeName else null,
            salesType = if (hasTypeChange) state.storeType else null,
            appearanceDays = if (hasDaysChange) state.selectedDays.toList() else null,
            openingHours = if (hasHoursChange) {
                OpeningHourRequest(
                    startTime = TimeUtils.convertTo24HourFormat(state.openingHours.startTime),
                    endTime = TimeUtils.convertTo24HourFormat(state.openingHours.endTime)
                )
            } else null,
            paymentMethods = if (hasPaymentChange) state.selectedPaymentMethods.toList() else null,
            menuRequests = menuRequests
        )
    }

    private fun submitEdit(requestParam: UserStoreModelRequest? = null) {
        val storeId = _state.value.storeId
        if (storeId == 0) return
        val request = requestParam ?: buildSubmitRequest()
        lastSubmitRequest = request

        viewModelScope.launch(coroutineExceptionHandler) {
            submitEditInternal(
                storeId = storeId,
                request = request,
                retryPendingOnly = false,
            )
        }
    }

    private fun retrySubmit() {
        val storeId = _state.value.storeId
        if (storeId == 0) return
        val request = lastSubmitRequest ?: buildSubmitRequest()

        viewModelScope.launch(coroutineExceptionHandler) {
            submitEditInternal(
                storeId = storeId,
                request = request,
                retryPendingOnly = true,
            )
        }
    }

    private suspend fun submitEditInternal(
        storeId: Int,
        request: UserStoreModelRequest,
        retryPendingOnly: Boolean,
    ) = coroutineScope {
        val currentState = _state.value
        val hasFieldChanges = currentState.hasLocationChanges ||
            currentState.hasInfoChanges ||
            currentState.hasMenuChanges
        val hasPendingRetry = pendingStoreUpdateRetry || pendingPhotoUploadRetry
        val shouldUpdateStore = pendingStoreUpdateRetry ||
            hasFieldChanges ||
            (currentState.pendingPhotos.isNotEmpty() && !hasPendingRetry && !retryPendingOnly)
        val shouldUploadPhotos = pendingPhotoUploadRetry || currentState.pendingPhotos.isNotEmpty()

        if (!shouldUpdateStore && !shouldUploadPhotos) {
            return@coroutineScope
        }

        val photoParts = if (shouldUploadPhotos) {
            buildPendingPhotoParts(currentState.pendingPhotos)
        } else {
            emptyList()
        }

        if (shouldUploadPhotos && photoParts == null) {
            pendingStoreUpdateRetry = shouldUpdateStore
            pendingPhotoUploadRetry = true
            _state.update {
                it.copy(
                    isLoading = false,
                    isPhotoUploading = false,
                    showSubmitErrorDialog = true,
                    submitErrorMessage = "사진 파일을 다시 선택한 뒤 재시도해주세요.",
                )
            }
            return@coroutineScope
        }

        pendingStoreUpdateRetry = shouldUpdateStore
        pendingPhotoUploadRetry = shouldUploadPhotos
        _state.update {
            it.copy(
                isLoading = true,
                isPhotoUploading = shouldUploadPhotos,
                error = null,
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
            )
        }
        showLoading()

        val storeDeferred = if (shouldUpdateStore) {
            async {
                runCatching {
                    homeRepository.putUserStore(request, storeId).first()
                }.getOrNull()
            }
        } else {
            null
        }
        val photoDeferred = if (shouldUploadPhotos) {
            async {
                runCatching {
                    homeRepository.saveImages(photoParts.orEmpty(), storeId)
                }.getOrNull()
            }
        } else {
            null
        }

        val storeResult = storeDeferred?.await()
        val photoResult = photoDeferred?.await()
        hideLoading()
        handleSubmitResults(
            shouldUpdateStore = shouldUpdateStore,
            shouldUploadPhotos = shouldUploadPhotos,
            storeResult = storeResult,
            photoResult = photoResult,
        )
    }

    private suspend fun handleSubmitResults(
        shouldUpdateStore: Boolean,
        shouldUploadPhotos: Boolean,
        storeResult: BaseResponse<PostUserStoreModel>?,
        photoResult: BaseResponse<List<SaveImagesModel>>?,
    ) {
        val storeSuccess = !shouldUpdateStore || storeResult?.ok == true
        val photoSuccess = !shouldUploadPhotos || photoResult?.ok == true
        var nextState = _state.value.copy(
            isLoading = false,
            isPhotoUploading = false,
        )

        if (storeSuccess && shouldUpdateStore) {
            pendingStoreUpdateRetry = false
            nextState = syncStateAfterStoreUpdate(nextState)
        }

        if (photoSuccess && shouldUploadPhotos) {
            pendingPhotoUploadRetry = false
            nextState = syncStateAfterPhotoUpload(nextState)
        }

        if (storeSuccess && photoSuccess) {
            if (isMenuEditConfirmed) {
                menuBoardImageUploader.upload(_state.value.storeId, menuBoardImage)
            }
            lastSubmitRequest = null
            _state.update {
                nextState.copy(
                    showSubmitErrorDialog = false,
                    submitErrorMessage = null,
                )
            }
            LogManager.sendEvent(
                MenuExtractionLog.editStoreCompleteEvent(
                    menuExtractionUsed = nextState.isMenuExtractionUsed,
                    editedMenu = isMenuEditConfirmed,
                    flow = MenuExtractionFlow.EDIT,
                )
            )
            isMenuEditConfirmed = false
            _effect.emit(EditStoreContract.Effect.StoreUpdated)
            return
        }

        pendingStoreUpdateRetry = shouldUpdateStore && !storeSuccess
        pendingPhotoUploadRetry = shouldUploadPhotos && !photoSuccess
        _state.update {
            nextState.copy(
                showSubmitErrorDialog = true,
                submitErrorMessage = buildSubmitErrorMessage(
                    storeResult = storeResult,
                    photoResult = photoResult,
                ),
            )
        }
    }

    private fun syncStateAfterStoreUpdate(state: EditStoreContract.State): EditStoreContract.State {
        val updatedOriginal = EditStoreContract.OriginalStoreData(
            storeName = state.storeName,
            storeType = state.storeType,
            location = state.selectedLocation,
            address = state.address,
            paymentMethods = state.selectedPaymentMethods,
            appearanceDays = state.selectedDays,
            openingHours = state.openingHours,
            categories = state.selectCategoryList,
        )

        return state.copy(
            originalStoreData = updatedOriginal,
            hasLocationChanges = false,
            hasInfoChanges = false,
            hasMenuChanges = false,
        )
    }

    private fun syncStateAfterPhotoUpload(state: EditStoreContract.State): EditStoreContract.State {
        return state.copy(
            photoCount = state.photoCount + state.pendingPhotoCount,
            pendingPhotos = emptyList(),
        )
    }

    private fun buildPendingPhotoParts(
        pendingPhotos: List<EditStoreContract.PendingPhoto>,
    ): List<MultipartBody.Part>? {
        val parts = mutableListOf<MultipartBody.Part>()
        pendingPhotos.forEach { photo ->
            val file = File(photo.cachedFilePath)
            if (!file.exists()) {
                return null
            }
            val requestFile = file.asRequestBody("image/*".toMediaType())
            parts.add(
                MultipartBody.Part.createFormData(
                    "images",
                    photo.displayName.ifEmpty { file.name },
                    requestFile,
                )
            )
        }
        return parts
    }

    private fun buildSubmitErrorMessage(
        storeResult: BaseResponse<PostUserStoreModel>?,
        photoResult: BaseResponse<List<SaveImagesModel>>?,
    ): String {
        return listOfNotNull(
            storeResult?.message?.takeIf { it.isNotBlank() },
            photoResult?.message?.takeIf { it.isNotBlank() },
        ).firstOrNull() ?: "가게 정보 수정 또는 사진 업로드에 실패했어요. 다시 시도해주세요."
    }

    private fun navigateToScreen(screen: EditStoreContract.EditScreen) {
        when (screen) {
            EditStoreContract.EditScreen.Location -> {
                viewModelScope.launch {
                    _effect.emit(EditStoreContract.Effect.NavigateToLocationEdit)
                }
            }
            EditStoreContract.EditScreen.StoreInfo -> {
                startInfoEdit()
                _state.update { it.copy(currentScreen = screen) }
            }
            EditStoreContract.EditScreen.StoreMenu -> {
                startMenuEdit()
                _state.update { it.copy(currentScreen = screen) }
            }
            else -> {
                _state.update { it.copy(currentScreen = screen) }
            }
        }
    }

    private fun navigateBack() {
        val currentState = _state.value
        if (currentState.currentScreen == EditStoreContract.EditScreen.Selection) {
            viewModelScope.launch {
                _effect.emit(EditStoreContract.Effect.NavigateBack)
            }
        } else {
            _state.update { it.copy(currentScreen = EditStoreContract.EditScreen.Selection) }
        }
    }

    private fun openPhotoPicker() {
        viewModelScope.launch {
            _effect.emit(EditStoreContract.Effect.LaunchPhotoPicker)
        }
    }

    private fun addPendingPhotos(photos: List<EditStoreContract.PendingPhoto>) {
        _state.update { currentState ->
            val existingUris = currentState.pendingPhotos.map { it.uriString }.toSet()
            val deduplicatedPhotos = photos.filterNot { it.uriString in existingUris }

            currentState.copy(
                pendingPhotos = currentState.pendingPhotos + deduplicatedPhotos,
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
            )
        }
    }

    private fun removePendingPhoto(photoId: String) {
        _state.update { currentState ->
            currentState.copy(
                pendingPhotos = currentState.pendingPhotos.filterNot { it.id == photoId }
            )
        }
    }

    private fun updateStoreName(name: String) {
        _state.update { it.copy(tempStoreName = name) }
    }

    private fun updateStoreType(type: String) {
        _state.update { it.copy(tempStoreType = type) }
    }

    private fun togglePaymentMethod(method: PaymentType) {
        _state.update { currentState ->
            val currentMethods = currentState.tempSelectedPaymentMethods ?: currentState.selectedPaymentMethods
            val newMethods = if (currentMethods.contains(method)) {
                currentMethods - method
            } else {
                currentMethods + method
            }
            currentState.copy(tempSelectedPaymentMethods = newMethods)
        }
    }

    private fun toggleAppearanceDay(day: DayOfTheWeekType) {
        _state.update { currentState ->
            val currentDays = currentState.tempSelectedDays ?: currentState.selectedDays
            val newDays = if (currentDays.contains(day)) {
                currentDays - day
            } else {
                currentDays + day
            }.sortedBy { it.ordinal }.toCollection(linkedSetOf())
            currentState.copy(tempSelectedDays = newDays)
        }
    }

    private fun updateStartTime(time: String?) {
        _state.update { currentState ->
            val currentHours = currentState.tempOpeningHours ?: currentState.openingHours
            currentState.copy(tempOpeningHours = currentHours.copy(startTime = time))
        }
    }

    private fun updateEndTime(time: String?) {
        _state.update { currentState ->
            val currentHours = currentState.tempOpeningHours ?: currentState.openingHours
            currentState.copy(tempOpeningHours = currentHours.copy(endTime = time))
        }
    }

    private fun updateAddress(address: String) {
        _state.update { currentState ->
            val newState = currentState.copy(address = address)
            newState.copy(hasLocationChanges = checkLocationChanges(newState))
        }
    }

    private fun setSelectedCategoryId(categoryId: String?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
    }

    private fun addMenuToCategory(categoryId: String) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            val updatedList = list.map { category ->
                if (category.menuType.categoryId == categoryId) {
                    val currentMenus = category.menuDetail?.toMutableList() ?: mutableListOf()
                    currentMenus.add(UserStoreMenuModel())
                    category.copy(menuDetail = currentMenus)
                } else {
                    category
                }
            }
            currentState.copy(tempSelectCategoryList = updatedList)
        }
    }

    private fun removeMenuFromCategory(categoryId: String, menuIndex: Int) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            val updatedList = list.map { category ->
                if (category.menuType.categoryId == categoryId) {
                    val currentMenus = category.menuDetail?.toMutableList() ?: mutableListOf()
                    if (menuIndex in currentMenus.indices) {
                        currentMenus.removeAt(menuIndex)
                    }
                    category.copy(menuDetail = currentMenus)
                } else {
                    category
                }
            }
            currentState.copy(tempSelectCategoryList = updatedList)
        }
    }

    private fun moveMenuInCategory(categoryId: String, fromIndex: Int, toIndex: Int) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            currentState.copy(tempSelectCategoryList = list.moveMenu(categoryId, fromIndex, toIndex))
        }
    }

    private fun updateMenuInCategory(categoryId: String, menuIndex: Int, name: String, price: String, count: Int?) {
        _state.update { currentState ->
            val list = currentState.tempSelectCategoryList ?: currentState.selectCategoryList
            val updatedList = list.map { category ->
                if (category.menuType.categoryId == categoryId) {
                    val currentMenus = category.menuDetail?.toMutableList() ?: mutableListOf()
                    if (menuIndex in currentMenus.indices) {
                        val existingMenu = currentMenus[menuIndex]
                        currentMenus[menuIndex] = existingMenu.copy(name = name, price = price, count = count)
                    }
                    category.copy(menuDetail = currentMenus)
                } else {
                    category
                }
            }
            currentState.copy(tempSelectCategoryList = updatedList)
        }
    }

    private fun showExitConfirmDialog() {
        _state.update { it.copy(showExitConfirmDialog = true) }
    }

    private fun hideExitConfirmDialog() {
        _state.update { it.copy(showExitConfirmDialog = false) }
    }

    private fun confirmExit() {
        viewModelScope.launch {
            _state.update { it.copy(showExitConfirmDialog = false) }
            _effect.emit(EditStoreContract.Effect.CloseScreen)
        }
    }

    private fun clearError() {
        _state.update {
            it.copy(
                error = null,
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
            )
        }
    }

    private fun dismissSubmitError() {
        _state.update {
            it.copy(
                showSubmitErrorDialog = false,
                submitErrorMessage = null,
            )
        }
    }

    private fun startInfoEdit() {
        _state.update { currentState ->
            currentState.copy(
                tempStoreName = currentState.storeName,
                tempStoreType = currentState.storeType,
                tempSelectedPaymentMethods = currentState.selectedPaymentMethods,
                tempSelectedDays = currentState.selectedDays,
                tempOpeningHours = currentState.openingHours
            )
        }
    }

    private fun confirmInfoChanges() {
        _state.update { currentState ->
            val newState = currentState.copy(
                storeName = currentState.tempStoreName ?: currentState.storeName,
                storeType = currentState.tempStoreType ?: currentState.storeType,
                selectedPaymentMethods = currentState.tempSelectedPaymentMethods ?: currentState.selectedPaymentMethods,
                selectedDays = currentState.tempSelectedDays ?: currentState.selectedDays,
                openingHours = currentState.tempOpeningHours ?: currentState.openingHours,
                tempStoreName = null,
                tempStoreType = null,
                tempSelectedPaymentMethods = null,
                tempSelectedDays = null,
                tempOpeningHours = null,
                currentScreen = EditStoreContract.EditScreen.Selection
            )
            newState.copy(hasInfoChanges = checkInfoChanges(newState))
        }
    }

    private fun cancelInfoEdit() {
        _state.update { currentState ->
            currentState.copy(
                tempStoreName = null,
                tempStoreType = null,
                tempSelectedPaymentMethods = null,
                tempSelectedDays = null,
                tempOpeningHours = null,
                currentScreen = EditStoreContract.EditScreen.Selection
            )
        }
    }

    private fun startMenuEdit() {
        _state.update { currentState ->
            currentState.copy(
                tempSelectCategoryList = currentState.selectCategoryList
            )
        }
    }

    private fun confirmMenuChanges() {
        isMenuEditConfirmed = true
        _state.update { currentState ->
            val newState = currentState.copy(
                selectCategoryList = currentState.tempSelectCategoryList ?: currentState.selectCategoryList,
                tempSelectCategoryList = null,
                currentScreen = EditStoreContract.EditScreen.Selection
            )
            newState.copy(hasMenuChanges = checkMenuChanges(newState))
        }
    }

    private fun cancelMenuEdit() {
        menuBoardImage.consume()?.delete()
        _state.update { currentState ->
            currentState.copy(
                tempSelectCategoryList = null,
                currentScreen = EditStoreContract.EditScreen.Selection
            )
        }
    }

    private fun checkInfoChanges(state: EditStoreContract.State): Boolean {
        val original = state.originalStoreData ?: return false
        return state.storeName != original.storeName ||
            state.storeType != original.storeType ||
            state.selectedPaymentMethods != original.paymentMethods ||
            state.selectedDays != original.appearanceDays ||
            state.openingHours != original.openingHours
    }

    private fun checkLocationChanges(state: EditStoreContract.State): Boolean {
        val original = state.originalStoreData ?: return false
        return state.selectedLocation != original.location ||
            state.address != original.address
    }

    private fun checkMenuChanges(state: EditStoreContract.State): Boolean {
        val original = state.originalStoreData ?: return false
        return state.selectCategoryList != original.categories
    }
}
