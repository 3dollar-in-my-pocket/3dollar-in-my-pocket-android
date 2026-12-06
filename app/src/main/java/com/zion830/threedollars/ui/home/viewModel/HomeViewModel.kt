package com.zion830.threedollars.ui.home.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.naver.maps.geometry.LatLng
import com.threedollar.domain.address.repository.AddressRepository
import com.zion830.threedollars.ui.address.AddressLabel
import com.zion830.threedollars.ui.address.AddressLookup
import com.zion830.threedollars.ui.address.SearchedPlace
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.SDClickLogger
import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.sdui.model.component.ImagePreviewCardModel
import com.threedollar.common.sdui.model.component.SDAdCardModel
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabsModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetViewType
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCategoryFilterModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.sdui.model.section.home.basicCards
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.common.data.AdAndStoreItem
import com.threedollar.common.serverdriven.model.HomeFilterBar
import com.threedollar.common.serverdriven.model.HomeFilterBarType
import com.threedollar.common.serverdriven.model.HomeFilterCurrentCategory
import com.threedollar.common.serverdriven.model.HomeFilterScreenModel
import com.threedollar.common.serverdriven.model.HomeListCardModel
import com.threedollar.common.serverdriven.model.HomeListSectionModel
import com.threedollar.common.serverdriven.model.HomeMapControl
import com.threedollar.common.serverdriven.model.HomeScreenSection
import com.threedollar.common.serverdriven.model.SDBorderModel
import com.threedollar.common.serverdriven.model.SDChipModel
import com.threedollar.common.serverdriven.model.SDClickLogModel
import com.threedollar.common.serverdriven.model.SDImpressionLogModel
import com.threedollar.common.serverdriven.model.SDViewLogModel
import com.threedollar.common.serverdriven.model.SDImageModel
import com.threedollar.common.serverdriven.model.SDImageStyleModel
import com.threedollar.common.serverdriven.model.SDLinkModel
import com.threedollar.common.serverdriven.model.SDLocationBoundsModel
import com.threedollar.common.serverdriven.model.SDSurfaceStyleModel
import com.threedollar.common.serverdriven.model.SDTextModel
import com.threedollar.common.serverdriven.model.StoreActionBarModel
import com.threedollar.common.serverdriven.model.StoreScreenModel
import com.threedollar.common.utils.AdvertisementsPosition
import com.threedollar.domain.home.data.advertisement.AdvertisementModelV2
import com.threedollar.domain.home.data.store.ContentModel
import com.threedollar.domain.home.data.store.StoreModel
import com.threedollar.domain.home.data.store.UserStoreModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.my.model.UserInfoModel
import com.threedollar.domain.my.repository.MyRepository
import com.threedollar.domain.screen.repository.ScreenRepository
import com.threedollar.domain.store.repository.StoreRepository
import com.zion830.threedollars.datasource.model.v2.response.StoreEmptyResponse
import com.zion830.threedollars.ui.dialog.category.StoreCategoryItem
import com.zion830.threedollars.ui.home.data.HomeAroundStoreRequestParamsBuilder
import com.zion830.threedollars.ui.home.data.ChipAction
import com.zion830.threedollars.ui.home.data.HomeFilterCellType
import com.zion830.threedollars.ui.home.data.HomeFocusBoundsFitGate
import com.zion830.threedollars.ui.home.data.HomeListSectionQueryParamsBuilder
import com.zion830.threedollars.ui.home.data.HomeMapControlItem
import com.zion830.threedollars.ui.home.data.HomeMapControlResolver
import com.zion830.threedollars.ui.home.data.HomeStoreLanding
import com.zion830.threedollars.ui.home.data.HomeStoreLandingRequest
import com.zion830.threedollars.ui.home.data.HomeUIState
import com.zion830.threedollars.ui.home.data.HomeCurationUiState
import com.zion830.threedollars.ui.home.data.HomeDeepLinkRequest
import com.zion830.threedollars.ui.home.data.HomeCurationStateReducer
import com.zion830.threedollars.ui.home.data.HomeCurationRequestLocation
import com.zion830.threedollars.ui.home.data.HomeCurationQueryPolicy
import com.zion830.threedollars.ui.home.data.HomeCurationQuerySnapshot
import com.zion830.threedollars.ui.home.data.HomeCarouselsReducer
import com.zion830.threedollars.ui.home.data.HomeCarouselsUiState
import com.zion830.threedollars.ui.home.data.HomeSectionItemLogs
import com.zion830.threedollars.ui.home.data.HomeListCardFavorite
import com.zion830.threedollars.ui.home.data.StoreFavoriteState
import com.zion830.threedollars.ui.home.data.HomeListFavoriteRequestGate
import com.zion830.threedollars.ui.home.data.PendingSectionImpression
import com.zion830.threedollars.ui.home.data.storePreviewStoreIdOrNull
import com.zion830.threedollars.ui.home.data.toFallbackStorePreviewScreen
import com.zion830.threedollars.ui.home.data.withStorePreviewFavoriteOverride
import com.zion830.threedollars.utils.NaverMapUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val myRepository: MyRepository,
    private val screenRepository: ScreenRepository,
    private val storeRepository: StoreRepository,
    addressRepository: AddressRepository,
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    override val screenName: ScreenName = ScreenName.HOME

    private val _userInfo: MutableStateFlow<UserInfoModel> = MutableStateFlow(UserInfoModel())
    val userInfo: StateFlow<UserInfoModel> get() = _userInfo

    private val _currentLocation: MutableStateFlow<LatLng> = MutableStateFlow(NaverMapUtils.DEFAULT_LOCATION)
    val currentLocation: StateFlow<LatLng> = _currentLocation.asStateFlow()

    private val addressLookup = AddressLookup(addressRepository, viewModelScope)
    val addressLabel: StateFlow<AddressLabel> = addressLookup.label

    private var searchedPlace: SearchedPlace? = null

    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState = _uiState.asStateFlow()

    private val _carouselUpdate = MutableSharedFlow<List<AdAndStoreItem>>(replay = 1)
    val carouselUpdate = _carouselUpdate.asSharedFlow()

    private val _filterCells = MutableStateFlow<List<HomeFilterCellType>>(emptyList())
    val filterCells: StateFlow<List<HomeFilterCellType>> = _filterCells.asStateFlow()

    private val _initialMapZoomLevel = MutableStateFlow<Double?>(null)
    val initialMapZoomLevel: StateFlow<Double?> = _initialMapZoomLevel.asStateFlow()

    private val _mapControlItems = MutableStateFlow<List<HomeMapControlItem>>(
        listOf(HomeMapControlItem.FallbackCurrentLocation)
    )

    val mapControlItems: StateFlow<List<HomeMapControlItem>> = _mapControlItems.asStateFlow()

    private val _moveToCurrentLocation = MutableSharedFlow<Double?>(extraBufferCapacity = 1)

    val moveToCurrentLocation: SharedFlow<Double?> = _moveToCurrentLocation.asSharedFlow()

    private val _filterDeepLink = MutableSharedFlow<SDLinkModel>(extraBufferCapacity = 1)
    val filterDeepLink: SharedFlow<SDLinkModel> = _filterDeepLink.asSharedFlow()

    private val _focusBounds = MutableSharedFlow<SDLocationBoundsModel>(extraBufferCapacity = 1)
    val focusBounds: SharedFlow<SDLocationBoundsModel> = _focusBounds.asSharedFlow()

    private val _homeListSection = MutableStateFlow(HomeListSectionModel())
    val homeListSection: StateFlow<HomeListSectionModel> = _homeListSection.asStateFlow()

    private val _nearbyListResetRevision = MutableStateFlow(0L)
    val nearbyListResetRevision: StateFlow<Long> = _nearbyListResetRevision.asStateFlow()

    private val _curationState = MutableStateFlow(HomeCurationUiState())
    val curationState: StateFlow<HomeCurationUiState> = _curationState.asStateFlow()
    private val _curationLink = MutableSharedFlow<SDLink>(extraBufferCapacity = 1)
    val curationLink: SharedFlow<SDLink> = _curationLink.asSharedFlow()
    private var curationSectionJob: Job? = null
    private val curationCarousels = HomeCarouselController(
        scope = viewModelScope,
        screenRepository = screenRepository,
        readState = { _curationState.value.carouselState },
        updateState = { transform -> _curationState.update { it.copy(carouselState = transform(it.carouselState)) } },
    )
    private val _nearbyCarousels = MutableStateFlow(HomeCarouselsUiState())
    val nearbyCarousels: StateFlow<HomeCarouselsUiState> = _nearbyCarousels.asStateFlow()
    private val nearbyCarouselController = HomeCarouselController(
        scope = viewModelScope,
        screenRepository = screenRepository,
        readState = { _nearbyCarousels.value },
        updateState = { transform -> _nearbyCarousels.update(transform) },
    )
    private val curationSectionImpression = PendingSectionImpression<SDLogModel>()
    private val homeListSectionImpression = PendingSectionImpression<SDImpressionLogModel>()
    private var curationRequestSerial = 0L
    private var curationQuery: HomeCurationQuerySnapshot? = null
    private val _mapQuery = MutableStateFlow<HomeCurationQuerySnapshot?>(null)
    val mapQuery: StateFlow<HomeCurationQuerySnapshot?> = _mapQuery.asStateFlow()
    private var curationRequestedRevision: Long? = null
    private var hasDeviceLocation = false

    private val _selectedStoreScreen = MutableStateFlow<StoreScreenModel?>(null)
    val selectedStoreScreen: StateFlow<StoreScreenModel?> = _selectedStoreScreen.asStateFlow()

    private val _selectedStorePreviewStoreId = MutableStateFlow<Long?>(null)
    val selectedStorePreviewStoreId: StateFlow<Long?> = _selectedStorePreviewStoreId.asStateFlow()

    private val _collapsedStorePreviewStoreId = MutableStateFlow<Long?>(null)
    val collapsedStorePreviewStoreId: StateFlow<Long?> = _collapsedStorePreviewStoreId.asStateFlow()

    private val _isStoreDetailExpanded = MutableStateFlow(false)

    val isStoreDetailExpanded: StateFlow<Boolean> = _isStoreDetailExpanded.asStateFlow()

    private val _storePreviewToast = MutableSharedFlow<String>()
    val storePreviewToast: SharedFlow<String> = _storePreviewToast.asSharedFlow()

    private val storePreviewFavoriteOverrides = mutableMapOf<Long, Boolean>()

    private val _homeListFavoriteToast = MutableSharedFlow<Int>(extraBufferCapacity = 1)

    val homeListFavoriteToast: SharedFlow<Int> = _homeListFavoriteToast.asSharedFlow()

    private val _homeListFavoriteChanges = MutableSharedFlow<StoreFavoriteState>(extraBufferCapacity = 8)

    internal val homeListFavoriteChanges: SharedFlow<StoreFavoriteState> = _homeListFavoriteChanges.asSharedFlow()

    private val homeListFavoriteRequestGate = HomeListFavoriteRequestGate()

    private val _selectedHomeListCardId = MutableStateFlow<String?>(null)
    val selectedHomeListCardId: StateFlow<String?> = _selectedHomeListCardId.asStateFlow()

    private val _storeLanding = MutableStateFlow<HomeStoreLanding?>(null)

    internal val storeLanding: StateFlow<HomeStoreLanding?> = _storeLanding.asStateFlow()

    private val _storeLandingMove = MutableSharedFlow<HomeStoreLanding>(extraBufferCapacity = 1)

    internal val storeLandingMove: SharedFlow<HomeStoreLanding> = _storeLandingMove.asSharedFlow()

    private val _storeLandingFailure = MutableSharedFlow<Long>(extraBufferCapacity = 1)

    val storeLandingFailure: SharedFlow<Long> = _storeLandingFailure.asSharedFlow()

    private var homeListRequestSerial = 0L

    private var homeListNextCursor: String? = null

    private var preset: String? = null
    private var homeTabsJob: Job? = null
    private var homeDeepLinkSerial = 0L
    private var homeViewLog: SDViewLogModel? = null
    private var hasHomeViewLogResult = false
    private var isPageViewPending = false

    private var hasRequestedHomeList = false
    private val focusBoundsFitGate = HomeFocusBoundsFitGate()
    private var isHomeListLoading = false

    private var shouldResetScroll = false

    fun consumeShouldResetScroll(): Boolean {
        val value = shouldResetScroll
        shouldResetScroll = false
        return value
    }

    private val _advertisementModel: MutableStateFlow<AdvertisementModelV2?> = MutableStateFlow(null)
    val advertisementModel: StateFlow<AdvertisementModelV2?> get() = _advertisementModel

    private val _advertisementListModel: MutableStateFlow<AdvertisementModelV2?> = MutableStateFlow(null)
    val advertisementListModel: StateFlow<AdvertisementModelV2?> get() = _advertisementListModel

    init {
        updateFilterCells()
        fetchHomeFilterScreen()
        observeCurrentLocationAddress()
    }

    private fun observeCurrentLocationAddress() {
        viewModelScope.launch {
            currentLocation.collect { location ->
                val place = searchedPlace?.takeIf { it.isAt(location) }
                searchedPlace = place
                if (place != null) addressLookup.show(place.placeName) else addressLookup.lookup(location)
            }
        }
    }

    fun showSearchedPlace(place: SearchedPlace) {
        searchedPlace = place
        addressLookup.show(place.placeName)
    }

    fun getUserInfo() {
        viewModelScope.launch(coroutineExceptionHandler) {
            myRepository.getUserInfo(includeActivities = false).collect { response ->
                if (response.ok) {
                    response.data?.let { _userInfo.value = it }
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    fun updateCurrentLocation(latLng: LatLng, deviceLocationAvailable: Boolean = true) {
        _uiState.update { it.copy(userLocation = latLng) }
        hasDeviceLocation = deviceLocationAvailable
    }

    fun updateDistanceM(distanceM: Double) {
        _uiState.update { it.copy(currentDistanceM = distanceM) }
    }

    fun updateMapPosition(mapPosition: LatLng) {
        _uiState.update { it.copy(mapPosition = mapPosition) }
        savedStateHandle[KEY_MAP_POSITION] = mapPosition
    }

    fun getSavedMapPosition(): LatLng? {
        return savedStateHandle.get<LatLng>(KEY_MAP_POSITION)
    }

    fun updateUserLocation(latLng: LatLng) {
        _uiState.update { it.copy(userLocation = latLng) }
        hasDeviceLocation = true
    }

    fun fetchAroundStores(refreshCuration: Boolean = false) {
        fetchAroundStores(uiState.value, refreshCuration)
    }

    fun fetchAroundStores(
        mapPosition: LatLng,
        userLocation: LatLng = mapPosition,
        deviceLocationAvailable: Boolean = true,
    ) {
        val state = uiState.value.copy(
            mapPosition = mapPosition,
            userLocation = userLocation,
        )
        _uiState.value = state
        savedStateHandle[KEY_MAP_POSITION] = mapPosition
        hasDeviceLocation = deviceLocationAvailable
        fetchAroundStores(state, refreshCuration = true)
    }

    private fun fetchAroundStores(
        state: HomeUIState,
        refreshCuration: Boolean = false,
        landingStoreId: Long? = null,
    ) {
        curationQuery = HomeCurationQueryPolicy.commit(
            previous = curationQuery,
            location = HomeCurationRequestLocation(
                mapLatitude = state.mapPosition.latitude,
                mapLongitude = state.mapPosition.longitude,
                deviceLatitude = state.userLocation.latitude.takeIf { hasDeviceLocation },
                deviceLongitude = state.userLocation.longitude.takeIf { hasDeviceLocation },
                maxDistanceM = HomeCurationQueryPolicy.maxDistanceM(state.currentDistanceM),
            ),
            refresh = refreshCuration,
        )
        _mapQuery.value = curationQuery
        fetchHomeListSection(state = state, cursor = null, append = false, landingStoreId = landingStoreId)
        requestHomeCurationSection(forceRefresh = refreshCuration)
    }

    internal fun openCurationStore(storeId: Long) {
        openStoreLanding(HomeStoreLandingRequest(storeId = storeId, expanded = false), refetchesAroundStores = false)
    }

    internal fun openStoreLanding(request: HomeStoreLandingRequest, refetchesAroundStores: Boolean = true) {
        viewModelScope.launch(coroutineExceptionHandler) {
            val userLocation = uiState.value.userLocation
            val location = storeRepository.getStorePreviewScreen(
                storeId = request.storeId.toString(),
                lat = userLocation.latitude.takeIf { hasDeviceLocation },
                lng = userLocation.longitude.takeIf { hasDeviceLocation },
            ).getOrNull()?.previewMarkerLocation
            val latitude = location?.latitude
            val longitude = location?.longitude
            if (latitude == null || longitude == null) {
                _storeLandingFailure.emit(request.storeId)
                return@launch
            }
            val landing = HomeStoreLanding(
                storeId = request.storeId,
                location = LatLng(latitude, longitude),
                expanded = request.expanded,
                refetchesAroundStores = refetchesAroundStores,
            )
            showStoreLanding(landing)
            _storeLandingMove.emit(landing)
        }
    }

    private fun showStoreLanding(landing: HomeStoreLanding) {
        val card = _homeListSection.value.cards
            .basicCards()
            .firstOrNull { it.storePreviewStoreIdOrNull() == landing.storeId }
        if (_selectedStorePreviewStoreId.value != landing.storeId) {
            _isStoreDetailExpanded.value = false
        }
        _storeLanding.value = landing
        _collapsedStorePreviewStoreId.value = null
        _selectedHomeListCardId.value = card?.cardId
        _selectedStorePreviewStoreId.value = landing.storeId
        _selectedStoreScreen.value = card?.toFallbackStorePreviewScreen(
            isSubscriber = storePreviewFavoriteOverrides[landing.storeId] ?: false,
        ) ?: StoreScreenModel()
        _isStoreDetailExpanded.value = landing.expanded
    }

    internal fun fetchAroundStoreLanding(landing: HomeStoreLanding) {
        val state = uiState.value.copy(mapPosition = landing.location)
        _uiState.value = state
        savedStateHandle[KEY_MAP_POSITION] = landing.location
        fetchAroundStores(state, refreshCuration = true, landingStoreId = landing.storeId)
    }

    fun refreshHomeListSectionAfterStoreUpdate() {
        fetchHomeListSection(
            state = uiState.value,
            cursor = null,
            append = false,
            preserveSelectedStore = true,
        )
        requestHomeCurationSection(forceRefresh = true)
    }

    fun selectCurationTab(tab: SDHomeBottomSheetTabModel) {
        if (_curationState.value.tabs.none { it.tabId == tab.tabId }) return
        SDLogSender.sendClick(tab.clickLog)
        _curationState.update { HomeCurationStateReducer.selectTab(it, tab.tabId) }
        requestHomeCurationSection()
        flushSectionImpressions()
    }

    fun retryHomeCurationSection() = requestHomeCurationSection(forceRefresh = true)

    private fun requestHomeCurationSection(forceRefresh: Boolean = false) {
        val snapshot = curationQuery ?: return
        val current = _curationState.value
        val tab = current.tabs.firstOrNull { it.tabId == current.selectedTabId && it.viewType == SDHomeBottomSheetViewType.CURATION } ?: return
        val location = snapshot.location
        if (!forceRefresh && HomeCurationQueryPolicy.canReuse(current, snapshot, curationRequestedRevision, tab.tabId)) return

        curationSectionJob?.cancel()
        curationCarousels.cancelAll()
        val requestId = ++curationRequestSerial
        curationRequestedRevision = snapshot.revision
        curationSectionImpression.clear()
        _curationState.update { HomeCurationStateReducer.startSectionLoad(it, tab.tabId, location, requestId) }
        curationSectionJob = viewModelScope.launch {
            try {
                screenRepository.getHomeCurationSection(
                    tabId = tab.tabId,
                    mapLatitude = location.mapLatitude,
                    mapLongitude = location.mapLongitude,
                    maxDistanceM = location.maxDistanceM,
                    deviceLatitude = location.deviceLatitude,
                    deviceLongitude = location.deviceLongitude,
                ).collect { response ->
                    val section = response.data
                    _curationState.update {
                        if (response.ok && section != null) HomeCurationStateReducer.applySection(it, section, requestId)
                        else HomeCurationStateReducer.failSection(it, response.message.orEmpty(), requestId)
                    }
                    if (response.ok && section != null && _curationState.value.sectionRequestId == requestId) {
                        SDLogSender.sendImpression(curationSectionImpression.offer(section.impressionLog, isCurationTabSelected()))
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _curationState.update { HomeCurationStateReducer.failSection(it, "", requestId) }
            }
        }
    }

    fun selectCurationCategory(carousel: SDHomeSectionItemModel.Carousel, category: SDHomeCurationCategoryFilterModel) {
        if (_curationState.value.isLoading) return
        curationCarousels.selectCategory(carousel, category)
    }

    fun retryCurationCarousel(carousel: SDHomeSectionItemModel.Carousel) {
        if (_curationState.value.isLoading) return
        curationCarousels.retry(carousel)
    }

    fun onCurationCarouselCardVisible(carouselId: String, cardId: String, impressionLog: SDLogModel?) {
        curationCarousels.onCardVisible(carouselId, cardId, impressionLog)
    }

    fun selectNearbyCarouselCategory(carousel: SDHomeSectionItemModel.Carousel, category: SDHomeCurationCategoryFilterModel) {
        nearbyCarouselController.selectCategory(carousel, category)
    }

    fun retryNearbyCarousel(carousel: SDHomeSectionItemModel.Carousel) {
        nearbyCarouselController.retry(carousel)
    }

    fun onNearbyCarouselCardVisible(carouselId: String, cardId: String, impressionLog: SDLogModel?) {
        nearbyCarouselController.onCardVisible(carouselId, cardId, impressionLog)
    }

    fun onSectionItemVisible(item: SDHomeSectionItemModel) {
        HomeSectionItemLogs.sendImpression(item)
    }

    fun onCurationSectionItemVisible(item: SDHomeSectionItemModel) {
        if (item is SDHomeSectionItemModel.AdMob) return
        HomeSectionItemLogs.sendImpression(item)
    }

    private fun isCurationTabSelected(): Boolean = _curationState.value.isCurationTabSelected

    private fun flushSectionImpressions() {
        val state = _curationState.value
        SDLogSender.sendImpression(curationSectionImpression.flush(isVisible = state.isCurationTabSelected))
        homeListSectionImpression.flush(isVisible = state.isStoreListVisible)?.let { SDClickLogger.send(it) }
    }

    fun openAdCard(card: SDAdCardModel) {
        SDLogSender.sendClick(card.clickLog)
        val link = card.link?.takeIf { !it.link.isNullOrBlank() } ?: return
        _curationLink.tryEmit(link)
    }

    fun openCurationCard(card: ImagePreviewCardModel) {
        val link = card.link?.takeIf { !it.link.isNullOrBlank() } ?: return
        SDLogSender.sendClick(card.clickLog)
        _curationLink.tryEmit(link)
    }

    fun onCurationHeaderAction(action: SDActionEvent) {
        val link = action.link?.takeIf { !it.link.isNullOrBlank() } ?: return
        SDLogSender.sendClick(action.clickLog)
        _curationLink.tryEmit(link)
    }

    fun fetchNextHomeListSection() {
        val cursor = homeListNextCursor ?: return
        if (isHomeListLoading) return
        fetchHomeListSection(state = uiState.value, cursor = cursor, append = true)
    }

    private fun fetchHomeListSection(
        state: HomeUIState,
        cursor: String?,
        append: Boolean,
        preserveSelectedStore: Boolean = false,
        landingStoreId: Long? = null,
    ) {
        val requestSerial = if (append) homeListRequestSerial else ++homeListRequestSerial
        val shouldFitFocusBounds = !append && focusBoundsFitGate.consumeForListRequest()
        viewModelScope.launch(coroutineExceptionHandler) {
            isHomeListLoading = true
            hasRequestedHomeList = true
            val previousSelectedCardId = _selectedHomeListCardId.value
            val previousSelectedStoreId = _selectedStorePreviewStoreId.value
            val params = HomeAroundStoreRequestParamsBuilder.build(
                state = state,
                bars = allBars(),
                mapControls = mapControls(),
            )
            val carouselLocation = HomeCurationRequestLocation(
                mapLatitude = params.mapLatitude,
                mapLongitude = params.mapLongitude,
                deviceLatitude = params.deviceLatitude,
                deviceLongitude = params.deviceLongitude,
                maxDistanceM = params.distanceM,
            )
            if (!append) {
                nearbyCarouselController.cancelAll()
                _nearbyCarousels.update {
                    HomeCarouselsReducer.startSectionLoad(
                        state = it,
                        tabId = nearbyTabId(),
                        location = it.location,
                        sectionRequestId = requestSerial,
                    )
                }
            }

            screenRepository.getHomeListSection(
                distanceM = params.distanceM,
                categoryIds = params.categoryIds,
                targetStores = params.targetStores,
                mapLatitude = params.mapLatitude,
                mapLongitude = params.mapLongitude,
                deviceLatitude = params.deviceLatitude,
                deviceLongitude = params.deviceLongitude,
                dynamicParams = HomeListSectionQueryParamsBuilder.build(params.dynamicParams),
                cursor = cursor,
            ).collect { response ->
                if (requestSerial != homeListRequestSerial) return@collect
                isHomeListLoading = false
                if (response.ok) {
                    val section = response.data ?: HomeListSectionModel()
                    val nextCards = if (append) {
                        (_homeListSection.value.cards + section.cards).distinctBy { it.key }
                    } else {
                        section.cards
                    }
                    _currentLocation.emit(state.mapPosition)
                    _homeListSection.value = section.copy(cards = nextCards)
                    _nearbyCarousels.update {
                        if (append) {
                            HomeCarouselsReducer.append(it, section.cards)
                        } else {
                            HomeCarouselsReducer.replace(it.copy(location = carouselLocation), section.cards)
                        }
                    }
                    homeListNextCursor = section.cursor?.nextCursor?.takeIf { section.cursor?.hasMore == true }
                    if (!append) {
                        if (!preserveSelectedStore) _nearbyListResetRevision.update { it + 1L }
                        if (landingStoreId == null && shouldFitFocusBounds) {
                            section.focusBounds?.let { _focusBounds.tryEmit(it) }
                        }
                        val cards = section.cards.basicCards()
                        val selectedCardId = when {
                            landingStoreId != null -> cards.firstOrNull { it.storePreviewStoreIdOrNull() == landingStoreId }?.cardId
                            preserveSelectedStore -> cards.selectedCardIdAfterRefresh(
                                previousSelectedCardId = previousSelectedCardId,
                                previousSelectedStoreId = previousSelectedStoreId,
                            )
                            else -> cards.firstOrNull()?.cardId
                        }
                        _selectedHomeListCardId.value = selectedCardId
                        if (preserveSelectedStore && previousSelectedStoreId != null && _selectedStoreScreen.value != null) {
                            cards.firstOrNull { it.cardId == selectedCardId }
                                ?.let { updateStorePreviewFromCard(previousSelectedStoreId, it) }
                        }
                    }
                    homeListSectionImpression.offer(section.impressionLog, isVisible = _curationState.value.isStoreListVisible)
                        ?.let { SDClickLogger.send(it) }
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    private fun List<HomeListCardModel.BasicCard>.selectedCardIdAfterRefresh(
        previousSelectedCardId: String?,
        previousSelectedStoreId: Long?,
    ): String? {
        return firstOrNull { it.cardId == previousSelectedCardId }?.cardId
            ?: previousSelectedStoreId?.let { storeId ->
                firstOrNull { it.storePreviewStoreIdOrNull() == storeId }?.cardId
            }
            ?: firstOrNull()?.cardId
    }

    fun selectHomeListCard(card: HomeListCardModel.BasicCard) {
        _selectedHomeListCardId.value = card.cardId
        card.clickLog?.let { SDClickLogger.send(it) }
        val storeId = card.storePreviewStoreIdOrNull()
        fetchStoreScreen(storeId, fallbackCard = card)
    }

    fun sendClickHomeListCard(card: HomeListCardModel.BasicCard) {
        card.clickLog?.let { SDClickLogger.send(it) }
    }

    fun selectHomeListMarker(card: HomeListCardModel.BasicCard) {
        _selectedHomeListCardId.value = card.cardId
        _collapsedStorePreviewStoreId.value = null
        card.marker.clickLog?.let { SDClickLogger.send(it) }
        val storeId = card.storePreviewStoreIdOrNull()
        fetchStoreScreen(storeId, fallbackCard = card)
    }

    fun fetchStoreScreen(storeId: Long?, fallbackCard: HomeListCardModel.BasicCard? = null) {
        if (storeId == null) {
            return
        }
        if (_selectedStorePreviewStoreId.value != storeId) {
            _isStoreDetailExpanded.value = false
        }
        if (_storeLanding.value?.storeId != storeId) {
            _storeLanding.value = null
        }
        _selectedStorePreviewStoreId.value = storeId
        val card = fallbackCard ?: _homeListSection.value.cards
            .basicCards()
            .firstOrNull { it.storePreviewStoreIdOrNull() == storeId }
        card?.let { updateStorePreviewFromCard(storeId, it) }
    }

    private fun updateStorePreviewFromCard(
        storeId: Long,
        card: HomeListCardModel.BasicCard,
    ) {
        card.toFallbackStorePreviewScreen(
            isSubscriber = storePreviewFavoriteOverrides[storeId] ?: false,
        )?.let { fallbackScreen ->
            _selectedStoreScreen.value = fallbackScreen
        }
    }

    fun closeStorePreview() {
        _storeLanding.value = null
        _selectedStoreScreen.value = null
        _selectedStorePreviewStoreId.value = null
        _selectedHomeListCardId.value = null
        _isStoreDetailExpanded.value = false
        _collapsedStorePreviewStoreId.value = null
    }

    fun setStoreDetailExpanded(isExpanded: Boolean) {
        if (isExpanded && _selectedStoreScreen.value == null) return
        if (isExpanded) _collapsedStorePreviewStoreId.value = null
        _isStoreDetailExpanded.value = isExpanded
    }

    fun setStorePreviewCollapsed(isCollapsed: Boolean) {
        val selectedStoreId = _selectedStorePreviewStoreId.value
        _collapsedStorePreviewStoreId.value = selectedStoreId.takeIf { isCollapsed && _selectedStoreScreen.value != null }
    }

    fun clickStorePreview() {
        val isCollapsed = _collapsedStorePreviewStoreId.value != null &&
            _collapsedStorePreviewStoreId.value == _selectedStorePreviewStoreId.value
        if (isCollapsed) {
            setStorePreviewCollapsed(false)
        } else {
            setStoreDetailExpanded(true)
        }
    }

    fun refreshSelectedStorePreview() {
        fetchStoreScreen(_selectedStorePreviewStoreId.value)
    }

    fun sendStorePreviewActionLog(actionBar: StoreActionBarModel) {
        actionBar.clickLog?.let { SDClickLogger.send(it) }
    }

    fun putFavoriteFromStorePreview(storeId: Long? = _selectedStorePreviewStoreId.value) {
        val targetStoreId = storeId ?: return
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.putFavorite(targetStoreId.toString()).collect { response ->
                if (response.ok) {
                    updateStorePreviewFavorite(storeId = targetStoreId, isFavorite = true)
                    _storePreviewToast.emit("가게를 저장했어요")
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    fun deleteFavoriteFromStorePreview(storeId: Long? = _selectedStorePreviewStoreId.value) {
        val targetStoreId = storeId ?: return
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deleteFavorite(targetStoreId.toString()).collect { response ->
                if (response.ok) {
                    updateStorePreviewFavorite(storeId = targetStoreId, isFavorite = false)
                    _storePreviewToast.emit("가게 저장을 취소했어요")
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    fun toggleHomeListCardFavorite(card: HomeListCardModel.BasicCard) {
        val storeInfo = card.storeInfo ?: return
        if (!homeListFavoriteRequestGate.tryStart(storeInfo.storeId)) return
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.FAVORITE,
                additionalParams = HomeListCardFavorite.clickLogParams(storeInfo),
            )
        )
        val willFavorite = !storeInfo.isSubscriber
        viewModelScope.launch(coroutineExceptionHandler) {
            try {
                val request = if (willFavorite) {
                    homeRepository.putFavorite(storeInfo.storeId)
                } else {
                    homeRepository.deleteFavorite(storeInfo.storeId)
                }
                if (request.first().ok) {
                    syncHomeListCardFavorite(storeInfo.storeId, willFavorite)
                    _homeListFavoriteToast.emit(HomeListCardFavorite.toastMessageRes(willFavorite))
                }
            } finally {
                homeListFavoriteRequestGate.finish(storeInfo.storeId)
            }
        }
    }

    fun syncHomeListCardFavorite(storeId: String, isFavorite: Boolean) {
        _homeListSection.update { section ->
            section.copy(cards = HomeListCardFavorite.withFavorite(section.cards, storeId, isFavorite))
        }
        _curationState.update { state ->
            val section = state.section ?: return@update state
            state.copy(section = section.copy(items = HomeListCardFavorite.withFavorite(section.items, storeId, isFavorite)))
        }
        _homeListFavoriteChanges.tryEmit(StoreFavoriteState(storeId = storeId, isFavorite = isFavorite))
    }

    fun updateSelectedStorePreviewFavorite(isFavorite: Boolean) {
        updateStorePreviewFavorite(storeId = _selectedStorePreviewStoreId.value, isFavorite = isFavorite)
    }

    private fun updateStorePreviewFavorite(storeId: Long?, isFavorite: Boolean) {
        storeId?.let {
            storePreviewFavoriteOverrides[it] = isFavorite
        }
        _selectedStoreScreen.update { screen ->
            screen?.withStorePreviewFavoriteOverride(isFavorite)
        }
    }

    fun putPushInformation(pushToken: String, isMarketing: Boolean) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.putPushInformation(pushToken).collect { response ->
                if (response.ok) {
                    putMarketingConsent(if (isMarketing) "APPROVE" else "DENY")
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    fun changeSelectCategory(selected: StoreCategoryItem?) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.CATEGORY_FILTER,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.CATEGORY,
                additionalParams = selected?.id?.let {
                    mapOf(ParameterName.CATEGORY_ID to it)
                } ?: emptyMap()
            )
        )

        viewModelScope.launch(coroutineExceptionHandler) {
            _uiState.update { it.copy(selectedCategory = selected) }
            fetchAroundStores()
            updateFilterCells()
        }
    }

    fun updateHomeFilterEvent(
        filterCertifiedStores: Boolean? = null,
    ) {
        viewModelScope.launch(coroutineExceptionHandler) {
            _uiState.update {
                it.copy(
                    filterCertifiedStores = filterCertifiedStores ?: it.filterCertifiedStores,
                )
            }
            fetchAroundStores()
            updateFilterCells()
        }
    }

    fun getAdvertisement(latLng: LatLng) {
        getAdvertisementList(latLng = latLng)
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.getAdvertisements(
                position = AdvertisementsPosition.MAIN_PAGE_CARD,
                deviceLatitude = latLng.latitude,
                deviceLongitude = latLng.longitude
            ).collect { response ->
                if (response.ok) {
                    _advertisementModel.value = response.data?.firstOrNull()
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    private fun getAdvertisementList(latLng: LatLng) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.getAdvertisements(
                position = AdvertisementsPosition.STORE_LIST,
                deviceLatitude = latLng.latitude,
                deviceLongitude = latLng.longitude
            ).collect { response ->
                if (response.ok) {
                    _advertisementListModel.value = response.data?.firstOrNull()
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    private fun putMarketingConsent(marketingConsent: String) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.putMarketingConsent(marketingConsent).collect { response ->
                if (response.ok) {
                    getUserInfo()
                } else {
                    _serverError.emit(response.message)
                }
            }
        }
    }

    private fun updateCarouselItemList(itemList: List<AdAndStoreItem>) {
        viewModelScope.launch {
            shouldResetScroll = true
            _carouselUpdate.emit(itemList)
        }
    }

    fun sendClickAdMobCard(card: SDAdMobCardModel) {
        SDLogSender.sendClick(card.clickLog)
    }

    fun updateStoreItem(userStore: UserStoreModel) {
        val currentList = _carouselUpdate.replayCache.firstOrNull()?.toMutableList() ?: return
        val index = currentList.indexOfFirst { item ->
            (item as? ContentModel)?.storeModel?.storeId == userStore.storeId.toString()
        }

        if (index != -1) {
            val item = currentList[index] as ContentModel
            val updatedStoreModel = item.storeModel.copy(
                storeName = userStore.name,
                categories = userStore.categories,
                locationModel = userStore.location,
            )
            currentList[index] = item.copy(storeModel = updatedStoreModel)
            viewModelScope.launch {
                _carouselUpdate.emit(currentList)
            }
        }
    }

    internal fun applyHomeDeepLink(request: HomeDeepLinkRequest) {
        val serial = ++homeDeepLinkSerial
        homeTabsJob?.cancel()
        when (request) {
            is HomeDeepLinkRequest.Screen -> {
                preset = request.preset
                homeViewLog = null
                hasHomeViewLogResult = false
                fetchHomeFilterScreen(shouldRefreshCards = true, tabId = request.tabId, deepLinkSerial = serial)
            }

            is HomeDeepLinkRequest.Tabs -> fetchHomeTabs(tabId = request.tabId, deepLinkSerial = serial)
        }
    }

    fun sendPageView() {
        isPageViewPending = true
        sendPendingPageView()
    }

    private fun onHomeViewLogResult(viewLog: SDViewLogModel?) {
        homeViewLog = viewLog
        hasHomeViewLogResult = true
        sendPendingPageView()
    }

    private fun sendPendingPageView() {
        if (!isPageViewPending || !hasHomeViewLogResult) return
        isPageViewPending = false
        homeViewLog?.let { SDClickLogger.send(it) }
            ?: LogManager.sendPageView(screenName, HOME_PAGE_VIEW_CLASS_NAME)
    }

    private fun fetchHomeFilterScreen(
        shouldRefreshCards: Boolean = false,
        tabId: String? = null,
        deepLinkSerial: Long = homeDeepLinkSerial,
    ) {
        val requestedPreset = preset
        viewModelScope.launch(coroutineExceptionHandler) {
            screenRepository.getHomeFilterScreen(preset = requestedPreset, tabId = tabId).catch { throwable ->
                if (requestedPreset == preset) onHomeViewLogResult(null)
                throw throwable
            }.collect { response ->
                if (requestedPreset != preset) return@collect
                if (response.ok && response.data != null) {
                    val screen = response.data!!
                    onHomeViewLogResult(screen.viewLog)
                    _uiState.update {
                        it.copy(
                            filterSections = screen.sections,
                            hasLoadedFilterScreen = true,
                            mapControlFilterValues = emptyMap(),
                        )
                    }
                    focusBoundsFitGate.armForNextListRequest()
                    _initialMapZoomLevel.value = screen.configuration?.initialMapZoomLevel
                    applyBottomSheetTabs(screen, resetSelection = shouldResetTabSelection(tabId, deepLinkSerial))
                    applyServerSelectionDefaults()
                    updateFilterCells()
                    updateMapControlItems()

                    if (shouldRefreshCards && hasRequestedHomeList) {
                        fetchAroundStores()
                    }
                } else {
                    _filterCells.value = makeFallbackFilterCells(uiState.value.selectedCategory)
                    onHomeViewLogResult(null)
                }
            }
        }
    }

    private fun fetchHomeTabs(tabId: String, deepLinkSerial: Long) {
        homeTabsJob = viewModelScope.launch(coroutineExceptionHandler) {
            screenRepository.getHomeFilterScreen(tabId = tabId).collect { response ->
                val screen = response.data ?: return@collect
                if (!response.ok || screen.bottomSheetTabs().tabs.isEmpty()) return@collect
                applyBottomSheetTabs(screen, resetSelection = shouldResetTabSelection(tabId, deepLinkSerial))
            }
        }
    }

    private fun shouldResetTabSelection(tabId: String?, deepLinkSerial: Long): Boolean =
        HomeDeepLinkRequest.shouldResetTabSelection(
            requestedTabId = tabId,
            requestSerial = deepLinkSerial,
            latestSerial = homeDeepLinkSerial,
        )

    private fun nearbyTabId(): String? =
        _curationState.value.tabs.firstOrNull { it.viewType == SDHomeBottomSheetViewType.STORE_LIST }?.tabId

    private fun HomeFilterScreenModel.bottomSheetTabs(): SDHomeBottomSheetTabsModel =
        sections.filterIsInstance<HomeScreenSection.HomeBottomSheetTabSectionModel>()
            .firstOrNull()?.tabs ?: SDHomeBottomSheetTabsModel()

    private fun applyBottomSheetTabs(screen: HomeFilterScreenModel, resetSelection: Boolean) {
        val tabs = screen.bottomSheetTabs()
        _curationState.update { HomeCurationStateReducer.updateTabs(it, tabs, resetSelection) }
        _nearbyCarousels.update { it.copy(tabId = nearbyTabId()) }
        requestHomeCurationSection()
        if (resetSelection) flushSectionImpressions()
    }

    fun selectRadioOption(paramKey: String, optionIndex: Int) {
        val radioBar = allBars().firstOrNull {
            (it as? HomeFilterBar.RadioBar)?.paramKey == paramKey
        } as? HomeFilterBar.RadioBar ?: return
        val option = radioBar.options.getOrNull(optionIndex) ?: return

        _uiState.update { state ->
            val newSelection = state.radioSelection.toMutableMap()
            newSelection[paramKey] = optionIndex
            state.copy(radioSelection = newSelection)
        }
        option.clickLog?.let { sendClickEvent(it) }
            ?: sendLegacyFallbackFilterLog(paramKey = paramKey, paramValue = option.paramValue)
        fetchAroundStores()
        updateFilterCells()
    }

    fun clickMapControl(item: HomeMapControlItem) {
        when (item) {
            HomeMapControlItem.FallbackCurrentLocation -> {
                sendClickCurrentLocationLog()
                _moveToCurrentLocation.tryEmit(null)
            }

            is HomeMapControlItem.ServerDriven -> {
                item.button.clickLog?.let(::sendClickEvent)
                when (val control = item.control) {
                    is HomeMapControl.Action -> {
                        val action = control.button.customAction
                        if (HomeMapControlResolver.isMoveToCurrentLocation(action)) {
                            _moveToCurrentLocation.tryEmit(HomeMapControlResolver.zoomLevel(action))
                        }
                    }

                    is HomeMapControl.Filter -> toggleMapControlFilter(control)
                }
            }
        }
    }

    private fun toggleMapControlFilter(filter: HomeMapControl.Filter) {
        _uiState.update {
            it.copy(mapControlFilterValues = HomeMapControlResolver.toggle(filter, it.mapControlFilterValues))
        }
        focusBoundsFitGate.onMapControlFilterToggled(isTurnedOn = uiState.value.mapControlFilterValues[filter.paramKey] == true)
        updateMapControlItems()
        if (hasRequestedHomeList) fetchAroundStores()
    }

    private fun mapControls(): List<HomeMapControl> =
        HomeMapControlResolver.controls(uiState.value.filterSections)

    private fun updateMapControlItems() {
        _mapControlItems.value = HomeMapControlResolver.items(
            controls = mapControls(),
            filterValues = uiState.value.mapControlFilterValues,
        )
    }

    fun handleActionLink(link: SDLinkModel) {
        sendActionBarClickLog(link)
        viewModelScope.launch { _filterDeepLink.emit(link) }
    }

    fun closeSelectedCategory() {
        sendCurrentCategoryCloseLog()
        changeSelectCategory(null)
    }

    private fun allBars(): List<HomeFilterBar> {
        val serverBars = uiState.value.filterSections
            .filterIsInstance<HomeScreenSection.HomeFilterSectionModel>()
            .flatMap { it.bars }
        return serverBars.ifEmpty { fallbackBars() }
    }

    private fun applyServerSelectionDefaults() {
        val newSelection = mutableMapOf<String, Int>()
        for (bar in allBars()) {
            if (bar is HomeFilterBar.RadioBar) {
                newSelection[bar.paramKey] = 0
            }
        }
        _uiState.update { it.copy(radioSelection = newSelection) }
    }

    private fun updateFilterCells() {
        val state = uiState.value
        _filterCells.value = if (state.hasLoadedFilterScreen) {
            flattenFilterCells(state)
        } else {
            makeFallbackFilterCells(state.selectedCategory)
        }
    }

    private fun flattenFilterCells(state: HomeUIState): List<HomeFilterCellType> {
        return flattenFilterCells(state = state, bars = allBars())
    }

    private fun flattenFilterCells(
        state: HomeUIState,
        bars: List<HomeFilterBar>,
    ): List<HomeFilterCellType> {
        val cells = mutableListOf<HomeFilterCellType>()
        for (bar in bars) {
            when (bar) {
                is HomeFilterBar.CategoryBar -> {
                    cells.add(HomeFilterCellType.Chip(bar.categoriesFilter, ChipAction.OpenCategoryFilter))
                    state.selectedCategory?.let { category ->
                        val fontColor = bar.currentCategoryFilter?.fontColor ?: "#000000"
                        val chip = makeSelectedCategoryChip(category, fontColor)
                        cells.add(HomeFilterCellType.SelectedCategoryChip(chip, bar.currentCategoryFilter))
                    }
                }
                is HomeFilterBar.RadioBar -> {
                    if (bar.options.isEmpty()) continue
                    val selectedIndex = state.radioSelection[bar.paramKey] ?: 0
                    val currentOption = bar.options.getOrNull(selectedIndex) ?: continue
                    val nextIndex = (selectedIndex + 1) % bar.options.size
                    cells.add(
                        HomeFilterCellType.Chip(
                            currentOption.chip,
                            ChipAction.SelectRadio(bar.paramKey, nextIndex),
                        )
                    )
                }
                is HomeFilterBar.ActionBar -> {
                    cells.add(HomeFilterCellType.Button(bar.button, bar.clickLog))
                }
                is HomeFilterBar.Unknown -> Unit
            }
        }
        return cells
    }

    private fun makeFallbackFilterCells(selectedCategory: StoreCategoryItem?): List<HomeFilterCellType> {
        return flattenFilterCells(
            state = uiState.value.copy(selectedCategory = selectedCategory),
            bars = fallbackBars(),
        )
    }

    private fun fallbackBars(): List<HomeFilterBar> = listOf(
        HomeFilterBar.CategoryBar(
            type = HomeFilterBarType.CATEGORY_BAR,
            categoriesFilter = fallbackChip(text = "음식 종류"),
            categoriesFilterClickLog = null,
            currentCategoryFilter = HomeFilterCurrentCategory(
                fontColor = "#FF8181",
                style = SELECTED_CATEGORY_STYLE,
                clickLog = null,
            ),
        ),
    )

    private fun fallbackChip(
        text: String,
        selected: Boolean = false,
    ): SDChipModel = SDChipModel(
        image = null,
        text = SDTextModel(
            text = text,
            isHtml = false,
            fontColor = if (selected) "#FF8181" else "#5A5A5A",
        ),
        additionalText = null,
        style = if (selected) SELECTED_CATEGORY_STYLE else DEFAULT_CHIP_STYLE,
    )

    private fun makeSelectedCategoryChip(category: StoreCategoryItem, fontColor: String): SDChipModel = SDChipModel(
        image = SDImageModel(url = category.imageUrl, style = SDImageStyleModel(width = 16.0, height = 16.0)),
        text = SDTextModel(text = category.name, isHtml = false, fontColor = fontColor),
        additionalText = null,
        style = null,
    )

    private fun sendLegacyFallbackFilterLog(
        paramKey: String,
        paramValue: String?,
    ) {
        when (paramKey) {
            "filterConditions" -> {
                LogManager.sendEvent(
                    ClickEvent(
                        screen = screenName,
                        objectType = LogObjectType.BUTTON,
                        objectId = LogObjectId.RECENT_ACTIVITY_FILTER,
                        additionalParams = mapOf(ParameterName.VALUE to (paramValue != null).toString())
                    )
                )
            }
            "sortType" -> paramValue?.let(::sendClickSorting)
            "targetStores" -> sendClickBossFilter(paramValue != null)
        }
    }

    private fun sendActionBarClickLog(link: SDLinkModel) {
        val actionBar = allBars()
            .filterIsInstance<HomeFilterBar.ActionBar>()
            .firstOrNull { it.button.link == link }
        val log = actionBar?.clickLog ?: return
        sendClickEvent(log)
    }

    private fun sendCurrentCategoryCloseLog() {
        val current = allBars()
            .filterIsInstance<HomeFilterBar.CategoryBar>()
            .firstOrNull()
            ?.currentCategoryFilter
        val log = current?.clickLog ?: return
        sendClickEvent(log)
    }

    private fun sendClickEvent(log: SDClickLogModel) {
        SDClickLogger.send(log)
    }

    fun sendClickStore(store: StoreModel) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.STORE,
                additionalParams = mapOf(
                    ParameterName.STORE_ID to store.storeId,
                    ParameterName.STORE_TYPE to store.storeType
                )
            )
        )
    }

    fun sendClickAdvertisementCardLog(ad: AdvertisementModelV2) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.CARD,
                objectId = LogObjectId.ADVERTISEMENT,
                additionalParams = mapOf(ParameterName.ADVERTISEMENT_ID to ad.advertisementId.toString())
            )
        )
    }

    fun sendClickMapViewLog() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.MAP_VIEW
            )
        )
    }

    private fun sendClickCurrentLocationLog() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.CURRENT_LOCATION
            )
        )
    }

    fun sendClickWriteButtonLog() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.WRITE
            )
        )
    }

    fun sendClickAddress() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.ADDRESS
            )
        )
    }

    fun sendClickCategoryFilter() {
        val log = allBars()
            .filterIsInstance<HomeFilterBar.CategoryBar>()
            .firstOrNull()
            ?.categoriesFilterClickLog
        if (log != null) {
            sendClickEvent(log)
            return
        }
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.CATEGORY_FILTER
            )
        )
    }

    fun sendClickBossFilter(value: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.BOSS_FILTER,
                additionalParams = mapOf(ParameterName.VALUE to value.toString())
            )
        )
    }

    fun sendClickSorting(sortType: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.SORTING,
                additionalParams = mapOf(ParameterName.VALUE to sortType)
            )
        )
    }

    fun sendClickVisitButtonLog() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.VISIT
            )
        )
    }

    fun sendClickMarkerLog(store: StoreModel) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.MARKER,
                objectId = LogObjectId.STORE,
                additionalParams = mapOf(ParameterName.STORE_ID to store.storeId)
            )
        )
    }

    fun sendClickAdvertisementMarkerLog(advertisementId: Int) {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.MARKER,
                objectId = LogObjectId.ADVERTISEMENT,
                additionalParams = mapOf(ParameterName.ADVERTISEMENT_ID to advertisementId.toString())
            )
        )
    }

    fun sendClickStoreInList(storeId: String, storeType: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.CARD,
                objectId = LogObjectId.STORE,
                additionalParams = mapOf(
                    ParameterName.STORE_ID to storeId,
                    ParameterName.STORE_TYPE to storeType
                )
            )
        )
    }

    fun sendClickCategoryFilterInList() {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.CATEGORY_FILTER
            )
        )
    }

    fun sendClickSortingInList(value: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.SORTING,
                additionalParams = mapOf(ParameterName.VALUE to value)
            )
        )
    }

    fun sendClickAdvertisementInList(advertisementId: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BANNER,
                objectId = LogObjectId.ADVERTISEMENT,
                additionalParams = mapOf(ParameterName.ADVERTISEMENT_ID to advertisementId)
            )
        )
    }

    fun sendClickBossFilterInList(value: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.BOSS_FILTER,
                additionalParams = mapOf(ParameterName.VALUE to value.toString())
            )
        )
    }

    fun sendClickOnlyVisitInList(value: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.ONLY_VISIT,
                additionalParams = mapOf(ParameterName.VALUE to value.toString())
            )
        )
    }

    fun sendClickRecentActivityFilterInList(value: Boolean) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.HOME_LIST,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.RECENT_ACTIVITY_FILTER,
                additionalParams = mapOf(ParameterName.VALUE to value.toString())
            )
        )
    }

    companion object {
        private const val KEY_MAP_POSITION = "map_position"
        private const val HOME_PAGE_VIEW_CLASS_NAME = "HomeFragment"
        private val DEFAULT_CHIP_STYLE = SDSurfaceStyleModel(
            backgroundColor = "#FFFFFF",
            border = SDBorderModel(color = "#D0D0D0", width = 1.0),
        )
        private val SELECTED_CATEGORY_STYLE = SDSurfaceStyleModel(
            backgroundColor = "#FFEFEF",
            border = SDBorderModel(color = "#FF8181", width = 1.0),
        )
    }
}
