package com.zion830.threedollars.ui.home.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import com.google.firebase.messaging.FirebaseMessaging
import com.naver.maps.geometry.LatLng
import com.threedollar.common.analytics.CustomEvent
import com.threedollar.common.analytics.EventName
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseFragment
import com.threedollar.common.data.AdAndStoreItem
import com.threedollar.common.ext.addNewFragment
import com.threedollar.common.listener.OnItemClickListener
import com.threedollar.common.listener.OnSnapPositionChangeListener
import com.threedollar.common.listener.SnapOnScrollListener
import com.threedollar.common.serverdriven.model.HomeListCardModel
import com.threedollar.common.sdui.model.element.SDLinkType
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetViewType
import com.threedollar.common.serverdriven.model.SDLinkModel
import com.threedollar.common.serverdriven.model.SDLocationBoundsModel
import com.threedollar.common.utils.Constants
import com.threedollar.common.utils.Constants.USER_STORE
import com.threedollar.domain.home.data.advertisement.AdvertisementModelV2
import com.threedollar.domain.home.data.advertisement.AdvertisementModelV2Empty
import com.threedollar.domain.home.data.store.ContentModel
import com.zion830.threedollars.DynamicLinkActivity
import com.zion830.threedollars.MainActivity
import com.zion830.threedollars.R
import com.zion830.threedollars.databinding.FragmentHomeBinding
import com.zion830.threedollars.datasource.model.v2.response.store.BossNearStoreResponse
import com.zion830.threedollars.ui.dialog.MarketingDialog
import com.zion830.threedollars.ui.dialog.category.SelectCategoryDialogFragment
import com.zion830.threedollars.ui.feed.model.FeedListUiEffect
import com.zion830.threedollars.ui.feed.model.FeedListUiIntent
import com.zion830.threedollars.ui.feed.model.FeedLocation
import com.zion830.threedollars.ui.feed.viewModel.FeedListViewModel
import com.zion830.threedollars.ui.home.ui.compose.HomeSectionItemActions
import com.threedollar.common.sdui.model.component.SDAdMobCardModel
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCategoryFilterModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.sdui.model.section.home.basicCards
import com.zion830.threedollars.ui.home.adapter.AroundStoreMapViewRecyclerAdapter
import com.zion830.threedollars.ui.home.data.HomeListCardFavorite
import com.zion830.threedollars.ui.home.data.HomeStoreLanding
import com.zion830.threedollars.ui.home.data.HomeStoreLandingRequest
import com.zion830.threedollars.ui.home.data.StoreFavoriteState
import com.zion830.threedollars.ui.home.data.storePreviewStoreIdOrNull
import com.zion830.threedollars.ui.home.data.storePreviewStoreTypeOrNull
import com.zion830.threedollars.ui.home.ui.compose.HomeBottomSheetContent
import com.zion830.threedollars.ui.home.ui.compose.StorePreviewSduiContent
import com.zion830.threedollars.ui.home.ui.compose.HomeFilterChipsRow
import com.zion830.threedollars.ui.home.ui.compose.HomeMapControlColumn
import com.zion830.threedollars.ui.home.ui.compose.HomeWriteButton
import com.zion830.threedollars.ui.home.viewModel.HomeViewModel
import com.zion830.threedollars.ui.home.viewModel.SearchAddressViewModel
import com.zion830.threedollars.ui.map.ui.NearStoreNaverMapFragment
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreCertificationActivity
import com.zion830.threedollars.ui.storeDetail.user.ui.MoreImageActivity
import com.zion830.threedollars.ui.write.ui.AddStoreDetailFragment
import com.zion830.threedollars.ui.edit.ui.EditStoreFragment
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSduiUiIntent
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailDestination
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiActivity
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiNavigator
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiEffects
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiNavigationBarRoute
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiRoute
import com.zion830.threedollars.ui.storeDetail.sdui.viewModel.StoreDetailSduiViewModel
import com.zion830.threedollars.utils.LOCATION_PERMISSIONS
import com.zion830.threedollars.utils.NaverMapUtils
import com.zion830.threedollars.utils.SizeUtils
import com.zion830.threedollars.utils.getCurrentLocationName
import com.zion830.threedollars.utils.goToPermissionSetting
import com.zion830.threedollars.utils.isLocationAvailable
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import base.compose.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import zion830.com.common.base.onSingleClick
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

private const val FOCUS_BOUNDS_PADDING_DP = 24f

/** 주소 바와 같은 좌우 여백. 필터 줄은 화면 끝까지 스크롤되고 첫·끝 칩만 이만큼 들어간다. */
private const val HOME_FILTER_HORIZONTAL_PADDING_DP = 20

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by activityViewModels()

    private val searchViewModel: SearchAddressViewModel by activityViewModels()

    private val storeDetailViewModel: StoreDetailSduiViewModel by viewModels()

    private val feedListViewModel: FeedListViewModel by activityViewModels()

    /** 다른 화면에서 돌아와 수집이 다시 시작될 때와, 미리보기를 닫았다가 같은 가게를 다시 여는 것을 구분한다. */
    private var openedPreviewStoreId: Long? = null

    private val storeDetailResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnStoreChanged)
        refreshHomeAfterStoreUpdate()
    }

    private val storeDetailImagePickerLauncher: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        storeDetailNavigator.onImagesPicked(uris)
    }

    private val storeDetailNavigator by lazy(LazyThreadSafetyMode.NONE) {
        StoreDetailSduiNavigator(
            activity = requireActivity(),
            fragmentContainerId = R.id.layout_container,
            dispatch = storeDetailViewModel::dispatch,
            launchForResult = storeDetailResultLauncher::launch,
            launchImagePicker = {
                storeDetailImagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onClose = {
                viewModel.closeStorePreview()
                refreshHomeAfterStoreUpdate()
            },
        )
    }

    private lateinit var adapter: AroundStoreMapViewRecyclerAdapter

    private lateinit var naverMapFragment: NearStoreNaverMapFragment

    private var hasRequestedLocationPermission = false
    private var locationPermissionDialog: AlertDialog? = null

    private var isFirstLoad = true

    private var homeBottomSheetFullListTopPx by mutableIntStateOf(0)
    private var homeBottomSheetVisibleHeightPx = 0

    private val homeBackPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (viewModel.isStoreDetailExpanded.value) {
                viewModel.setStoreDetailExpanded(false)
            } else {
                viewModel.closeStorePreview()
            }
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        when {
            // "대략적인 위치"만 허용해도 FINE 결과는 false 이므로 권한 상태로 다시 판정한다.
            isLocationAvailable() -> {
                onLocationPermissionGranted()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                // 재요청 가능 상태: 다이얼로그 없이 기본 위치 사용
                useDefaultLocation()
            }
            else -> {
                // "다시 묻지 않음" 상태: 설명 다이얼로그 표시
                showLocationPermissionDialog()
            }
        }
    }

    // Android 13+ 알림 권한을 따로 요청하면 위치 권한 다이얼로그와 겹쳐 한쪽이 자동 거부될 수 있어 함께 요청한다.
    private val startUpPermissions: Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LOCATION_PERMISSIONS + Manifest.permission.POST_NOTIFICATIONS
    } else {
        LOCATION_PERMISSIONS
    }

    override fun initView() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, homeBackPressedCallback)
        requireActivity().supportFragmentManager.setFragmentResultListener(
            EditStoreFragment.STORE_EDITED_RESULT_KEY,
            viewLifecycleOwner,
        ) { _, _ ->
            storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnStoreChanged)
            refreshHomeAfterStoreUpdate()
        }
        initMap()
        initAdapter()
        initFilterComposeView()
        initMapControlComposeViews()
        initHomeBottomSheetBehavior()
        initHomeBottomSheetComposeView()
        initViewModel()
        initFlow()
        initButton()
        initScroll()

        arguments?.getInt(AddStoreDetailFragment.NAVIGATE_STORE_ID, 0)?.takeIf { it != 0 }?.let { storeId ->
            arguments?.remove(AddStoreDetailFragment.NAVIGATE_STORE_ID)
            startActivity(StoreDetailSduiActivity.getIntent(requireContext(), storeId = storeId.toString()))
        }
        consumeStorePreviewDeepLink()
    }

    private fun initScroll() {
        val snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(binding.aroundStoreRecyclerView)
        binding.aroundStoreRecyclerView.addOnScrollListener(
            SnapOnScrollListener(
                snapHelper,
                onSnapPositionChangeListener = object : OnSnapPositionChangeListener {
                    override fun onSnapPositionChange(position: Int) {
                        if (adapter.getItemLocation(position) != null) {
                            naverMapFragment.updateMarkerIcon(
                                drawableRes = DesignSystemR.drawable.ic_store_off,
                                position = adapter.focusedIndex,
                                markerModel = adapter.getItemMarker(if (adapter.focusedIndex <= 0) adapter.focusedIndex else adapter.focusedIndex + 1),
                                isSelected = false
                            )
                            adapter.focusedIndex = if (position > 0) position - 1 else position
                            naverMapFragment.updateMarkerIcon(
                                drawableRes = DesignSystemR.drawable.ic_mappin_focused_on,
                                position = adapter.focusedIndex,
                                markerModel = adapter.getItemMarker(position),
                                isSelected = true
                            )
                            adapter.getItemLocation(position)?.let {
                                naverMapFragment.moveCameraWithAnim(it)
                            }
                        }
                    }
                })
        )
    }

    private fun initViewModel() {
        viewModel.getUserInfo()
    }

    private fun initAdapter() {
        adapter = AroundStoreMapViewRecyclerAdapter(object : OnItemClickListener<ContentModel> {
            override fun onClick(item: ContentModel) {
                viewModel.sendClickStore(item.storeModel)
                val intent = StoreDetailSduiActivity.getIntent(requireContext(), item.storeModel.storeId)
                startActivityForResult(intent, Constants.SHOW_STORE_BY_CATEGORY)

            }
        }, object : OnItemClickListener<AdvertisementModelV2> {
            override fun onClick(item: AdvertisementModelV2) {
                viewModel.sendClickAdvertisementCardLog(item)
                if (item.link.type == "APP_SCHEME") {
                    startActivity(
                        Intent(requireContext(), DynamicLinkActivity::class.java).apply {
                            putExtra("link", item.link.url)
                        },
                    )
                } else {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.link.url)))
                }
            }
        }) { item ->
            viewModel.sendClickVisitButtonLog()
            startActivity(StoreCertificationActivity.getIntent(requireContext(), item.storeModel.storeId.toInt()))
        }
        binding.aroundStoreRecyclerView.adapter = adapter
    }

    private fun initMap() {
        naverMapFragment = NearStoreNaverMapFragment(
            cameraMoved = {
                binding.tvRetrySearch.isVisible = true
            },
        )
        naverMapFragment.onAdMarkerClicked = { advertisementId ->
            viewModel.sendClickAdvertisementMarkerLog(advertisementId)
        }
        childFragmentManager.beginTransaction().replace(R.id.container, naverMapFragment).commit()
        
        // Check and request location permission after login
        lifecycleScope.launch {
            delay(500L)
            checkAndRequestLocationPermission()
        }
        
        naverMapFragment.currentPosition.observe(viewLifecycleOwner) {
            viewModel.updateCurrentLocation(it, deviceLocationAvailable = isLocationAvailable())
        }

        naverMapFragment.mapPosition.observe(viewLifecycleOwner) {
            viewModel.updateMapPosition(it)
        }

        naverMapFragment.mapViewPortDistance.observe(viewLifecycleOwner) {
            viewModel.updateDistanceM(it)
        }
    }

    private fun initFilterComposeView() {
        binding.filterComposeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        binding.filterComposeView.setContent {
            AppTheme {
                val cells = viewModel.filterCells.collectAsStateWithLifecycle().value
                HomeFilterChipsRow(
                    cells = cells,
                    contentPadding = PaddingValues(horizontal = HOME_FILTER_HORIZONTAL_PADDING_DP.dp),
                    onCategoryClick = {
                        viewModel.sendClickCategoryFilter()
                        showSelectCategoryDialog()
                    },
                    onRadioClick = viewModel::selectRadioOption,
                    onActionClick = viewModel::handleActionLink,
                    onCloseSelectedCategoryClick = viewModel::closeSelectedCategory,
                )
            }
        }
    }

    private fun initMapControlComposeViews() {
        updateMapControlBottomMargin(
            SizeUtils.dpToPx(HomeSheetLayout.COLLAPSED_PEEK_HEIGHT_DP)
        )
        binding.mapControlComposeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        binding.mapControlComposeView.setContent {
            AppTheme {
                val items = viewModel.mapControlItems.collectAsStateWithLifecycle().value
                HomeMapControlColumn(
                    items = items,
                    onClick = viewModel::clickMapControl,
                )
            }
        }
        binding.writeButtonComposeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        binding.writeButtonComposeView.setContent {
            AppTheme {
                HomeWriteButton(onClick = ::moveToWriteStore)
            }
        }
    }

    /** 홈 [+ 가게 제보]: 하단 탭의 가게 제보와 같은 화면으로 이동한다. 탭바 클릭 로그 대신 홈 버튼 로그를 남긴다. */
    private fun moveToWriteStore() {
        viewModel.sendClickWriteButtonLog()
        (activity as? MainActivity)?.selectWriteTab()
    }

    private fun initHomeBottomSheetComposeView() {
        binding.homeBottomSheetComposeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        binding.homeBottomSheetComposeView.setContent {
            AppTheme {
                val homeListSection = viewModel.homeListSection.collectAsStateWithLifecycle().value
                val curationState = viewModel.curationState.collectAsStateWithLifecycle().value
                val feedState = feedListViewModel.state.collectAsStateWithLifecycle().value
                val storeScreen = viewModel.selectedStoreScreen.collectAsStateWithLifecycle().value
                val isStoreDetailExpanded = viewModel.isStoreDetailExpanded.collectAsStateWithLifecycle().value
                val selectedStoreId = viewModel.selectedStorePreviewStoreId.collectAsStateWithLifecycle().value
                val storeDetailListState = remember(selectedStoreId) { LazyListState() }
                LaunchedEffect(isStoreDetailExpanded) {
                    if (!isStoreDetailExpanded) storeDetailListState.scrollToItem(0)
                }
                StoreDetailSduiEffects(
                    viewModel = storeDetailViewModel,
                    navigator = storeDetailNavigator,
                    listState = storeDetailListState,
                )
                val storePreview = storeDetailViewModel.preview.collectAsStateWithLifecycle().value
                    ?.takeIf { it.additionalInfos?.storeId == null || it.additionalInfos?.storeId == selectedStoreId?.toString() }
                val storePreviewSections = storeDetailViewModel.previewSections.collectAsStateWithLifecycle().value
                val nearbyListResetRevision = viewModel.nearbyListResetRevision.collectAsStateWithLifecycle().value
                val nearbyCarousels = viewModel.nearbyCarousels.collectAsStateWithLifecycle().value
                val nearbyActions = remember {
                    homeSectionItemActions(
                        onCarouselCategoryClick = viewModel::selectNearbyCarouselCategory,
                        onCarouselRetry = viewModel::retryNearbyCarousel,
                        onCarouselCardVisible = viewModel::onNearbyCarouselCardVisible,
                        onItemVisible = viewModel::onSectionItemVisible,
                    )
                }
                val curationActions = remember {
                    homeSectionItemActions(
                        onCarouselCategoryClick = viewModel::selectCurationCategory,
                        onCarouselRetry = viewModel::retryCurationCarousel,
                        onCarouselCardVisible = viewModel::onCurationCarouselCardVisible,
                        onItemVisible = viewModel::onCurationSectionItemVisible,
                    )
                }
                val newsActions = remember {
                    homeSectionItemActions(
                        onCarouselCategoryClick = { carousel, category ->
                            feedListViewModel.dispatch(FeedListUiIntent.OnCarouselCategoryClick(carousel, category))
                        },
                        onCarouselRetry = { feedListViewModel.dispatch(FeedListUiIntent.OnCarouselRetry(it)) },
                        onCarouselCardVisible = { carouselId, cardId, log ->
                            feedListViewModel.dispatch(FeedListUiIntent.OnCarouselCardVisible(carouselId, cardId, log))
                        },
                        onItemVisible = { feedListViewModel.dispatch(FeedListUiIntent.OnItemVisible(it)) },
                        onAdMobLoadFailed = { feedListViewModel.dispatch(FeedListUiIntent.OnAdMobLoadFailed(it.cardId)) },
                    )
                }
                HomeBottomSheetContent(
                    homeListSection = homeListSection,
                    nearbyListResetRevision = nearbyListResetRevision,
                    nearbyCarousels = nearbyCarousels,
                    nearbyActions = nearbyActions,
                    curationState = curationState,
                    curationActions = curationActions,
                    onCurationTabClick = viewModel::selectCurationTab,
                    onRetryCuration = viewModel::retryHomeCurationSection,
                    feedState = feedState,
                    newsActions = newsActions,
                    onFeedIntent = feedListViewModel::dispatch,
                    storeScreen = storeScreen,
                    onLoadNextPage = viewModel::fetchNextHomeListSection,
                    onStorePreviewClick = { viewModel.setStoreDetailExpanded(true) },
                    fullListTopPx = homeBottomSheetFullListTopPx,
                    onFullListBackgroundVisibleChange = { isVisible ->
                        binding.homeFullListTopBackgroundView.isVisible = isVisible
                    },
                    onVisibleHeightChange = ::updateMapControlBottomMargin,
                    onMapViewClick = viewModel::sendClickMapViewLog,
                    storeDetailExpanded = isStoreDetailExpanded,
                    onStoreDetailExpandedChange = viewModel::setStoreDetailExpanded,
                    storeDetailContent = { isDisplayed, placeholderHeader ->
                        StoreDetailSduiRoute(
                            viewModel = storeDetailViewModel,
                            navigator = storeDetailNavigator,
                            onBack = { viewModel.setStoreDetailExpanded(false) },
                            onClose = viewModel::closeStorePreview,
                            listState = storeDetailListState,
                            inSheet = true,
                            collectEffects = false,
                            isDisplayed = isDisplayed,
                            placeholderHeader = placeholderHeader,
                        )
                    },
                    storePreview = storePreview?.let { preview ->
                        { showHeaderButtons ->
                            val isFavorite = storeDetailViewModel.state.collectAsStateWithLifecycle().value.isFavorite
                            StorePreviewSduiContent(
                                preview = preview,
                                isFavorite = isFavorite,
                                onFavoriteClick = { storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnFavoriteClick) },
                                onClose = viewModel::closeStorePreview,
                                onAction = { storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnAction(it)) },
                                onImageClick = ::showStorePreviewImages,
                                onAddPhotoClick = if (canAddPhotoToStorePreview()) ::moveStorePreviewPhotoAdd else null,
                                showHeaderButtons = showHeaderButtons,
                                // 자리표시(false)는 미리보기 뒤 상세에 그려지므로 광고를 넣으면 가려진 채 노출이 잡힌다 (TH-1465).
                                sections = if (showHeaderButtons) storePreviewSections else emptyList(),
                                onAdClick = { storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnAdClick(it)) },
                                onImpression = { key, log ->
                                    storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnImpression(key, log))
                                },
                            )
                        }
                    },
                    storeDetailNavigationBar = { navigationModifier ->
                        StoreDetailSduiNavigationBarRoute(
                            viewModel = storeDetailViewModel,
                            listState = storeDetailListState,
                            onBack = { viewModel.setStoreDetailExpanded(false) },
                            onClose = viewModel::closeStorePreview,
                            modifier = navigationModifier,
                        )
                    },
                )
            }
        }
    }

    private fun initHomeBottomSheetBehavior() {
        homeBottomSheetVisibleHeightPx = SizeUtils.dpToPx(HomeSheetLayout.COLLAPSED_PEEK_HEIGHT_DP)
        binding.homeBottomSheetComposeView.apply {
            isVisible = true
            elevation = SizeUtils.dpToPx(10f).toFloat()
            bringToFront()
            translationY = 0f
        }
        binding.homeFullListTopBackgroundView.isVisible = false
        binding.root.doOnLayout { updateHomeBottomSheetFullListTop() }
        binding.filterComposeView.doOnLayout { updateHomeBottomSheetFullListTop() }
        binding.mapControlComposeView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateMapControlsVisibility()
        }
        binding.writeButtonComposeView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateMapControlsVisibility()
        }
    }

    private fun updateHomeBottomSheetFullListTop() {
        homeBottomSheetFullListTopPx = binding.filterComposeView.bottom
            .takeIf { it > 0 }
            ?: SizeUtils.dpToPx(188f)
        updateMapControlsVisibility()
    }

    private fun updateMapControlBottomMargin(sheetVisibleHeightPx: Int) {
        homeBottomSheetVisibleHeightPx = sheetVisibleHeightPx
        val bottomMarginPx = sheetVisibleHeightPx +
            SizeUtils.dpToPx(HomeSheetLayout.LOCATION_BUTTON_GAP_FROM_SHEET_DP - HomeSheetLayout.MAP_CONTROL_SHADOW_INSET_DP)
        val params = binding.mapControlComposeView.layoutParams as ViewGroup.MarginLayoutParams
        if (params.bottomMargin != bottomMarginPx) {
            binding.mapControlComposeView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = bottomMarginPx
            }
        }
        updateMapControlsVisibility()
    }

    private fun updateMapControlsVisibility() {
        val visible = HomeMapControlsVisibilityPolicy.isVisible(
            sheetTopPx = binding.homeBottomSheetComposeView.height - homeBottomSheetVisibleHeightPx,
            headerBottomPx = binding.filterComposeView.bottom,
            controlsHeightPx = maxOf(binding.mapControlComposeView.height, binding.writeButtonComposeView.height),
            gapFromSheetPx = SizeUtils.dpToPx(
                HomeSheetLayout.LOCATION_BUTTON_GAP_FROM_SHEET_DP - HomeSheetLayout.MAP_CONTROL_SHADOW_INSET_DP,
            ),
            isStorePreviewShowing = viewModel.selectedStoreScreen.value != null,
        )
        // 실측 높이를 유지해야 드래그 중 숨김/복원이 같은 경계에서 결정된다.
        val visibility = if (visible) View.VISIBLE else View.INVISIBLE
        binding.mapControlComposeView.visibility = visibility
        binding.writeButtonComposeView.visibility = visibility
    }

    private fun initButton() {
        binding.layoutAddress.onSingleClick {
            viewModel.sendClickAddress()
            requireActivity().supportFragmentManager.addNewFragment(
                R.id.layout_container,
                SearchAddressFragment.newInstance(),
                SearchAddressFragment::class.java.name
            )
        }

        binding.listViewTextView.onSingleClick {
            findNavController().navigate(R.id.action_home_to_home_list_view)
        }
        binding.tvRetrySearch.onSingleClick {
            viewModel.fetchAroundStores(refreshCuration = true)
            viewModel.getAdvertisement(latLng = naverMapFragment.getMapCenterLatLng())
            binding.tvRetrySearch.isVisible = false
        }
    }

    private fun initFlow() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.userInfo.collect {
                        if (it.marketingConsent == "UNVERIFIED") {
                            showMarketingDialog()
                        }
                    }
                }
                launch {
                    viewModel.carouselUpdate
                        .collect { itemList ->
                            collectCarouselItemList(itemList, viewModel.consumeShouldResetScroll())
                        }
                }
                launch {
                    viewModel.filterDeepLink.collect { link ->
                        handleFilterDeepLink(link)
                    }
                }
                launch {
                    viewModel.curationLink.collect { link -> handleCurationLink(link) }
                }
                launch {
                    viewModel.mapQuery.filterNotNull().collect { query ->
                        val location = query.location
                        val feedLocation = FeedLocation.of(
                            map = location.mapLatitude to location.mapLongitude,
                            device = location.deviceLatitude?.let { latitude ->
                                location.deviceLongitude?.let { longitude -> latitude to longitude }
                            },
                            maxDistanceM = location.maxDistanceM,
                        )
                        feedListViewModel.dispatch(FeedListUiIntent.OnLocationChanged(feedLocation, query.revision))
                    }
                }
                launch {
                    viewModel.curationState
                        .map { state ->
                            val newsTabId = state.tabs.firstOrNull { it.viewType == SDHomeBottomSheetViewType.NEWS }?.tabId
                            state.isNewsTabSelected to newsTabId
                        }
                        .distinctUntilChanged()
                        .collect { (selected, newsTabId) ->
                            feedListViewModel.dispatch(FeedListUiIntent.OnTabSelectionChanged(selected, newsTabId))
                        }
                }
                launch {
                    feedListViewModel.effect.collect(::handleFeedEffect)
                }
                launch {
                    viewModel.homeListSection.collect { section ->
                        val cards = section.cards.basicCards()
                        if (cards.isEmpty()) {
                            naverMapFragment.clearMarker()
                            return@collect
                        }
                        naverMapFragment.addHomeListMarkers(
                            drawableRes = DesignSystemR.drawable.ic_store_off,
                            list = cards,
                        ) { card ->
                            viewModel.selectHomeListMarker(card)
                        }
                        updateHomeListMarkerSelection(cards, viewModel.selectedHomeListCardId.value)
                    }
                }
                launch {
                    viewModel.selectedHomeListCardId.collect { selectedCardId ->
                        updateHomeListMarkerSelection(currentHomeListCards(), selectedCardId)
                    }
                }
                launch {
                    combine(viewModel.storeLanding, viewModel.homeListSection) { landing, section ->
                        landing?.takeIf { target ->
                            section.cards.basicCards()
                                .none { it.storePreviewStoreIdOrNull() == target.storeId }
                        }?.location
                    }.collect { position ->
                        naverMapFragment.updateLandingStoreMarker(DesignSystemR.drawable.ic_mappin_focused_on, position)
                    }
                }
                launch {
                    viewModel.storeLandingMove.collect(::moveToStoreLanding)
                }
                launch {
                    viewModel.storeLandingFailure.collect { storeId ->
                        startActivityForResult(
                            StoreDetailSduiActivity.getIntent(requireContext(), storeId.toString()),
                            Constants.SHOW_STORE_BY_CATEGORY,
                        )
                    }
                }
                launch {
                    viewModel.selectedStoreScreen.collect { screen ->
                        homeBackPressedCallback.isEnabled = screen != null
                        updateMapControlsVisibility()
                    }
                }
                launch {
                    viewModel.moveToCurrentLocation.collect { zoomLevel ->
                        checkLocationPermissionForButton(zoomLevel)
                    }
                }
                launch {
                    viewModel.selectedStorePreviewStoreId.collect { storeId ->
                        val isNewSelection = storeId != openedPreviewStoreId
                        openedPreviewStoreId = storeId
                        if (storeId == null) return@collect
                        val location = viewModel.uiState.value.userLocation
                        storeDetailViewModel.dispatch(
                            StoreDetailSduiUiIntent.Load(
                                storeId = storeId.toString(),
                                latitude = location.latitude,
                                longitude = location.longitude,
                                withPreview = true,
                                startsNewSession = isNewSelection,
                                showsDisplayItems = true,
                            )
                        )
                    }
                }
                launch {
                    viewModel.isStoreDetailExpanded.filter { it }.collect {
                        storeDetailViewModel.dispatch(StoreDetailSduiUiIntent.OnDisplayed)
                    }
                }
                launch {
                    viewModel.serverError.collect {
                        it?.let {
                            showToast(it)
                        }
                    }
                }
                launch {
                    viewModel.storePreviewToast.collect {
                        showToast(it)
                    }
                }
                launch {
                    viewModel.homeListFavoriteToast.collect { messageRes ->
                        showToast(messageRes)
                    }
                }
                launch {
                    viewModel.homeListFavoriteChanges.collect { change ->
                        feedListViewModel.dispatch(FeedListUiIntent.OnStoreFavoriteChanged(change.storeId, change.isFavorite))
                    }
                }
                launch {
                    var previous: StoreFavoriteState? = null
                    storeDetailViewModel.state.collect { state ->
                        val current = StoreFavoriteState(storeId = state.storeId, isFavorite = state.isFavorite)
                        HomeListCardFavorite.favoriteChangeOrNull(previous, current)?.let {
                            viewModel.syncHomeListCardFavorite(it.storeId, it.isFavorite)
                        }
                        previous = current
                    }
                }
                launch {
                    viewModel.initialMapZoomLevel.collect { zoomLevel ->
                        zoomLevel?.let { naverMapFragment.applyInitialZoomLevel(it) }
                    }
                }
                launch {
                    viewModel.focusBounds.collect { bounds ->
                        moveMapToFocusBounds(bounds)
                    }
                }
                launch {
                    searchViewModel.searchResultLocation.collect {
                        naverMapFragment.moveCamera(it, viewModel.initialMapZoomLevel.value)
                        binding.tvRetrySearch.isVisible = false
                        viewModel.updateMapPosition(it)
                        naverMapFragment.currentViewportDistanceM()?.let(viewModel::updateDistanceM)
                        viewModel.fetchAroundStores(refreshCuration = true)
                        binding.tvAddress.text =
                            getCurrentLocationName(it) ?: getString(CommonR.string.location_no_address)
                    }
                }
                launch {
                    viewModel.currentLocation.collect {
                        binding.tvAddress.text = getCurrentLocationName(it) ?: getString(CommonR.string.location_no_address)
                    }
                }
            }
        }
    }

    private fun moveMapToFocusBounds(bounds: SDLocationBoundsModel) {
        val basePaddingPx = SizeUtils.dpToPx(FOCUS_BOUNDS_PADDING_DP)
        naverMapFragment.moveCameraToBounds(
            southWest = LatLng(bounds.southWest.latitude, bounds.southWest.longitude),
            northEast = LatLng(bounds.northEast.latitude, bounds.northEast.longitude),
            paddingPx = intArrayOf(
                basePaddingPx,
                binding.filterComposeView.bottom + basePaddingPx,
                basePaddingPx,
                SizeUtils.dpToPx(HomeSheetLayout.COLLAPSED_PEEK_HEIGHT_DP) + basePaddingPx,
            ),
        )
    }

    private fun handleFilterDeepLink(link: SDLinkModel) {
        val url = link.link
        if (url.isBlank()) return
        if (link.type == "APP_SCHEME") {
            startActivity(
                Intent(requireContext(), DynamicLinkActivity::class.java).apply {
                    putExtra("link", url)
                }
            )
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun handleFeedEffect(effect: FeedListUiEffect) {
        when (effect) {
            is FeedListUiEffect.OpenLink -> {
                val url = effect.link.link?.takeIf { it.isNotBlank() } ?: return
                if (effect.link.type == SDLinkType.WEB) {
                    startActivitySafely(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } else {
                    DynamicLinkActivity.launch(requireContext(), url)
                }
            }
            is FeedListUiEffect.ShowImages -> showStorePreviewImages(effect.imageUrls, effect.startIndex)
        }
    }

    private fun startActivitySafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showToast(CommonR.string.store_detail_error_default)
        }
    }

    private fun handleCurationLink(link: com.threedollar.common.sdui.model.element.SDLink) {
        val url = link.link?.takeIf { it.isNotBlank() } ?: return
        if (link.type == com.threedollar.common.sdui.model.element.SDLinkType.APP_SCHEME && url.substringBefore('?') == "/store") {
            val route = HomeStorePreviewRoute.fromLink(url) ?: return
            startActivityForResult(StoreDetailSduiActivity.getIntent(requireContext(), route.storeId.toString()), Constants.SHOW_STORE_BY_CATEGORY)
        } else {
            val type = link.type?.name ?: return
            handleFilterDeepLink(SDLinkModel(type = type, link = url))
        }
    }

    private fun consumeStorePreviewDeepLink() {
        val intent = requireActivity().intent
        val storeId = intent.getLongExtra(DynamicLinkActivity.STORE_PREVIEW, 0L).takeIf { it > 0L } ?: return
        intent.removeExtra(DynamicLinkActivity.STORE_PREVIEW)
        if (intent.hasExtra(DynamicLinkActivity.STORE_PREVIEW_EXPANDED)) {
            val expanded = intent.getBooleanExtra(DynamicLinkActivity.STORE_PREVIEW_EXPANDED, false)
            intent.removeExtra(DynamicLinkActivity.STORE_PREVIEW_EXPANDED)
            viewModel.openStoreLanding(HomeStoreLandingRequest(storeId = storeId, expanded = expanded))
            return
        }
        viewModel.fetchStoreScreen(storeId)
    }

    private fun moveToStoreLanding(landing: HomeStoreLanding) {
        naverMapFragment.moveCameraWithAnim(landing.location)
        binding.tvRetrySearch.isVisible = false
        viewModel.fetchAroundStoreLanding(landing)
    }

    private fun moveStorePreviewPhotoAdd() {
        val route = currentStorePreviewRoute() ?: return
        startActivityForResult(
            MoreImageActivity.getIntent(requireContext(), route.storeId.toInt()),
            Constants.SHOW_STORE_BY_CATEGORY,
        )
    }

    private fun canAddPhotoToStorePreview(): Boolean {
        return currentStorePreviewRoute()?.storeType == USER_STORE
    }

    private fun showStorePreviewImages(imageUrls: List<String>, index: Int) {
        if (imageUrls.isEmpty()) return
        storeDetailNavigator.navigate(StoreDetailDestination.ShowImages(imageUrls, index.coerceIn(0, imageUrls.lastIndex)))
    }

    /**
     * 세 탭 목록의 모듈 콜백. 가게 카드·캐러셀 카드·광고·소식 카드는 어느 탭에서 눌러도 같은 곳으로 가고,
     * 칩 재조회·노출처럼 탭이 소유한 것만 인자로 받는다.
     */
    private fun homeSectionItemActions(
        onCarouselCategoryClick: (SDHomeSectionItemModel.Carousel, SDHomeCurationCategoryFilterModel) -> Unit,
        onCarouselRetry: (SDHomeSectionItemModel.Carousel) -> Unit,
        onCarouselCardVisible: (carouselId: String, cardId: String, impressionLog: SDLogModel?) -> Unit,
        onItemVisible: (SDHomeSectionItemModel) -> Unit,
        onAdMobLoadFailed: (SDAdMobCardModel) -> Unit = {},
    ) = HomeSectionItemActions(
        onBasicCardClick = ::selectHomeListCard,
        onBasicCardFavoriteClick = viewModel::toggleHomeListCardFavorite,
        onCarouselCategoryClick = onCarouselCategoryClick,
        onCarouselRetry = onCarouselRetry,
        onCarouselCardClick = viewModel::openCurationCard,
        onCarouselCardVisible = onCarouselCardVisible,
        onCarouselHeaderAction = viewModel::onCurationHeaderAction,
        onContentCardClick = { feedListViewModel.dispatch(FeedListUiIntent.OnContentCardClick(it)) },
        onContentImageClick = { card, blockIndex, imageIndex ->
            feedListViewModel.dispatch(FeedListUiIntent.OnImageClick(card, blockIndex, imageIndex))
        },
        onAdMobClick = viewModel::sendClickAdMobCard,
        onAdMobLoadFailed = onAdMobLoadFailed,
        onAdCardClick = viewModel::openAdCard,
        onItemVisible = onItemVisible,
    )

    /**
     * 홈 리스트 카드 탭: 지도를 그 가게로 옮기고 마커를 선택한 뒤 미리보기 시트를 띄운다(iOS 동일).
     * 가게 id 를 알 수 없는 카드만 링크로 바로 상세를 연다.
     */
    private fun selectHomeListCard(card: HomeListCardModel.BasicCard) {
        if (card.storePreviewStoreIdOrNull() == null) {
            moveHomeListCardDetail(card)
            return
        }
        viewModel.selectHomeListCard(card)
        naverMapFragment.moveCameraWithAnim(LatLng(card.marker.location.latitude, card.marker.location.longitude))
    }

    private fun moveHomeListCardDetail(card: HomeListCardModel.BasicCard) {
        viewModel.sendClickHomeListCard(card)
        val route = HomeStorePreviewRoute.fromLink(
            link = card.link?.link,
            fallbackStoreId = card.storePreviewStoreIdOrNull(),
            fallbackStoreType = card.storePreviewStoreTypeOrNull(),
        ) ?: return
        val intent = StoreDetailSduiActivity.getIntent(requireContext(), route.storeId.toString())
        startActivityForResult(intent, Constants.SHOW_STORE_BY_CATEGORY)
    }


    private fun currentHomeListCards(): List<HomeListCardModel.BasicCard> {
        return viewModel.homeListSection.value.cards.basicCards()
    }

    private fun currentHomeListCard(): HomeListCardModel.BasicCard? {
        val selectedCardId = viewModel.selectedHomeListCardId.value
        return currentHomeListCards().firstOrNull { it.cardId == selectedCardId }
    }

    private fun currentStorePreviewRoute(
        fallbackStoreId: Long? = null,
        fallbackStoreType: String? = null,
    ): HomeStorePreviewRoute? {
        val card = currentHomeListCard()
        return HomeStorePreviewRoute.fromLink(
            link = card?.link?.link,
            fallbackStoreId = fallbackStoreId
                ?: viewModel.selectedStorePreviewStoreId.value
                ?: card?.storePreviewStoreIdOrNull(),
            fallbackStoreType = fallbackStoreType ?: card?.storePreviewStoreTypeOrNull(),
        )
    }

    private fun updateHomeListMarkerSelection(
        cards: List<HomeListCardModel.BasicCard>,
        selectedCardId: String?,
    ) {
        cards.forEachIndexed { index, card ->
            val selected = card.cardId == selectedCardId
            naverMapFragment.updateHomeListMarkerIcon(
                drawableRes = if (selected) DesignSystemR.drawable.ic_mappin_focused_on else DesignSystemR.drawable.ic_store_off,
                position = index,
                card = card,
                isSelected = selected,
            )
        }
    }

    private fun showSelectCategoryDialog() {
        SelectCategoryDialogFragment
            .newInstance(
                latLng = viewModel.uiState.value.userLocation
            )
            .show(parentFragmentManager, SelectCategoryDialogFragment.TAG)
    }

    private fun onStoreClicked(adAndStoreItem: AdAndStoreItem) {
        val position = adapter.getItemPosition(adAndStoreItem)
        if (position >= 0) {
            if (adAndStoreItem is ContentModel) {
                viewModel.sendClickMarkerLog(adAndStoreItem.storeModel)
            }

            naverMapFragment.updateMarkerIcon(
                drawableRes = DesignSystemR.drawable.ic_store_off,
                position = adapter.focusedIndex,
                markerModel = adapter.getItemMarker(if (adapter.focusedIndex <= 0) adapter.focusedIndex else adapter.focusedIndex + 1),
                isSelected = false
            )
            adapter.focusedIndex = if (position > 0) position - 1 else position
            naverMapFragment.updateMarkerIcon(
                drawableRes = DesignSystemR.drawable.ic_mappin_focused_on,
                position = adapter.focusedIndex,
                markerModel = adapter.getItemMarker(position),
                isSelected = true
            )
            naverMapFragment.moveCameraWithAnim(
                if (adAndStoreItem is ContentModel) {
                    LatLng(adAndStoreItem.storeModel.locationModel.latitude, adAndStoreItem.storeModel.locationModel.longitude)
                } else {
                    val location =
                        (adAndStoreItem as BossNearStoreResponse.BossNearStoreModel).location
                    LatLng(location.latitude, location.longitude)
                }
            )

            adapter.notifyDataSetChanged()
            binding.aroundStoreRecyclerView.scrollToPosition(position)
        }
    }

    private fun showMarketingDialog() {
        val dialog = MarketingDialog()
        dialog.setDialogListener(object : MarketingDialog.DialogListener {
            override fun accept(isMarketing: Boolean) {
                FirebaseMessaging.getInstance().token.addOnCompleteListener {
                    if (it.isSuccessful) {
                        viewModel.putPushInformation(pushToken = it.result, isMarketing = isMarketing)
                    }
                }
            }
        })
        dialog.show(parentFragmentManager, dialog.tag)
    }
    
    private fun checkAndRequestLocationPermission() {
        when {
            isLocationAvailable() -> {
                loadHomeWithCurrentLocation(showAnim = false)
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                // 이전에 거부했지만 재요청 가능: 바로 권한 요청
                locationPermissionLauncher.launch(startUpPermissions)
            }
            hasRequestedLocationPermission -> {
                // "다시 묻지 않음" 상태: 설명 다이얼로그
                showLocationPermissionDialog()
            }
            else -> {
                // 첫 요청: 바로 권한 요청
                hasRequestedLocationPermission = true
                locationPermissionLauncher.launch(startUpPermissions)
            }
        }
    }
    
    private fun checkLocationPermissionForButton(zoomLevel: Double?) {
        if (isLocationAvailable()) {
            naverMapFragment.enableLocationTracking()
            naverMapFragment.moveToCurrentLocation(showAnim = true, zoomLevel = zoomLevel) { currentLocation ->
                if (currentLocation != null) {
                    binding.tvRetrySearch.isVisible = true
                }
            }
        } else {
            showLocationPermissionDialog()
        }
    }
    
    /**
     * 현재 위치를 확인하지 못했을 때 사용할 위치로 지도를 이동한다.
     *
     * 마지막으로 확인된 위치가 있으면 그 위치를, 없으면 기본 위치(서울 중심)를 쓴다.
     */
    private fun useDefaultLocation() {
        val cachedLocation = naverMapFragment.getCachedUserLocation()
        val fallbackLocation = cachedLocation ?: NaverMapUtils.DEFAULT_LOCATION
        val deviceLocationAvailable = cachedLocation != null && isLocationAvailable()
        val landing = viewModel.storeLanding.value
        if (landing != null) {
            viewModel.updateCurrentLocation(fallbackLocation, deviceLocationAvailable = deviceLocationAvailable)
            moveToStoreLanding(landing)
        } else {
            naverMapFragment.moveCamera(fallbackLocation)
            viewModel.fetchAroundStores(
                mapPosition = fallbackLocation,
                userLocation = fallbackLocation,
                deviceLocationAvailable = deviceLocationAvailable,
            )
        }
        viewModel.getAdvertisement(latLng = fallbackLocation)
    }
    
    private fun showLocationPermissionDialog() {
        locationPermissionDialog = AlertDialog.Builder(requireContext())
            .setTitle(getString(CommonR.string.location_permission_title))
            .setMessage(getString(CommonR.string.location_permission_message))
            .setPositiveButton(
                if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    getString(CommonR.string.location_permission_grant)
                } else {
                    getString(CommonR.string.location_permission_settings)
                }
            ) { dialog, _ ->
                dialog.dismiss()
                if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    // 재요청 가능한 상태: 권한 요청
                    locationPermissionLauncher.launch(startUpPermissions)
                } else {
                    // "다시 묻지 않음" 상태: 설정 페이지로
                    requireContext().goToPermissionSetting()
                }
            }
            .setNegativeButton(getString(CommonR.string.cancel)) { dialog, _ ->
                dialog.dismiss()
                useDefaultLocation()
            }
            .setCancelable(false)
            .create()
        
        locationPermissionDialog?.show()
    }
    
    private fun onLocationPermissionGranted() {
        loadHomeWithCurrentLocation(showAnim = true)
    }

    private fun loadHomeWithCurrentLocation(showAnim: Boolean) {
        naverMapFragment.enableLocationTracking()
        naverMapFragment.moveToCurrentLocation(showAnim) { currentLocation ->
            if (currentLocation == null) {
                useDefaultLocation()
                return@moveToCurrentLocation
            }

            val landing = viewModel.storeLanding.value
            if (landing != null) {
                viewModel.updateCurrentLocation(currentLocation)
                moveToStoreLanding(landing)
            } else {
                viewModel.fetchAroundStores(
                    mapPosition = currentLocation,
                    userLocation = currentLocation,
                )
            }
            viewModel.getAdvertisement(latLng = currentLocation)
        }
    }

    private suspend fun collectCarouselItemList(itemList: List<AdAndStoreItem>, shouldResetScroll: Boolean) {
        if (itemList.isEmpty()) return
        val resultList = mutableListOf<AdAndStoreItem>()
        resultList.addAll(itemList)
        resultList.add(
            1,
            viewModel.advertisementModel.value ?: AdvertisementModelV2Empty()
        )

        adapter.submitList(resultList)

        if (shouldResetScroll) {
            val list = itemList.filterIsInstance<ContentModel>()
            naverMapFragment.addStoreMarkers(DesignSystemR.drawable.ic_store_off, list) {
                onStoreClicked(it)
            }
            naverMapFragment.updateMarkerIcon(
                drawableRes = DesignSystemR.drawable.ic_mappin_focused_on,
                position = 0,
                markerModel = list.firstOrNull()?.markerModel,
                isSelected = true
            )
            delay(200L)
            binding.aroundStoreRecyclerView.scrollToPosition(0)
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == Constants.GET_LOCATION_PERMISSION) {
            naverMapFragment.onActivityResult(requestCode, resultCode, data)
        }

        if (requestCode == Constants.SHOW_STORE_BY_CATEGORY) {
            refreshHomeAfterStoreUpdate()
        }
    }

    private fun refreshHomeAfterStoreUpdate() {
        viewModel.refreshHomeListSectionAfterStoreUpdate()
        if (viewModel.selectedStoreScreen.value == null) return
        viewModel.refreshSelectedStorePreview()
    }
    
    override fun onResume() {
        super.onResume()
        consumeStorePreviewDeepLink()
        // Check if permission was granted from settings
        if (hasRequestedLocationPermission && isLocationAvailable()) {
            onLocationPermissionGranted()
        }

        if (!isFirstLoad) {
            LogManager.sendEvent(CustomEvent(
                viewModel.screenName,
                EventName.HOME_REOPEN
            ))
        }
        isFirstLoad = false
    }

    override fun sendPageView(screen: ScreenName, extraParameters: Map<ParameterName, Any>) {
        viewModel.sendPageView()
    }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentHomeBinding =
        FragmentHomeBinding.inflate(inflater, container, false)
    
    override fun onDestroy() {
        super.onDestroy()
        locationPermissionDialog?.dismiss()
        locationPermissionDialog = null
    }
}
