package com.zion830.threedollars

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.StateListDrawable
import android.os.Bundle
import android.view.Menu
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withResumed
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.zion830.threedollars.ui.home.data.HomeDeepLinkRequest
import com.zion830.threedollars.ui.home.viewModel.HomeViewModel
import com.zion830.threedollars.ui.my.page.MyPageViewModel
import com.naver.maps.geometry.LatLng
import com.zion830.threedollars.core.designsystem.R as DesignSystemR
import com.threedollar.common.R as CommonR
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.SDClickLogger
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.analytics.sendClick
import com.threedollar.common.base.BaseActivity
import com.threedollar.common.ext.getCurrentDate
import com.threedollar.common.ext.isNotNullOrEmpty
import com.threedollar.common.ext.showSnack
import com.threedollar.common.listener.OnBackPressedListener
import com.threedollar.common.utils.AdvertisementsPosition
import com.threedollar.common.utils.GlobalEvent
import com.threedollar.common.utils.SharedPrefUtils
import com.zion830.threedollars.databinding.ActivityHomeBinding
import com.zion830.threedollars.ui.main.MainTab
import com.zion830.threedollars.ui.main.MainTabDeepLinkTarget
import com.zion830.threedollars.ui.main.MainTabDestination
import com.zion830.threedollars.ui.main.MainTabResolver
import com.zion830.threedollars.ui.main.MainTabStore
import com.zion830.threedollars.ui.main.WebTabFragment
import com.zion830.threedollars.ui.main.WebTabParkingLayout
import com.zion830.threedollars.ui.main.WebTabSessionStore
import com.zion830.threedollars.ui.main.WebTabUrl
import com.zion830.threedollars.ui.popup.PopupViewModel
import com.zion830.threedollars.ui.webview.WebActivity
import com.zion830.threedollars.utils.isLocationServiceEnabled
import com.zion830.threedollars.utils.isLocationAvailable
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityHomeBinding, UserInfoViewModel>({ ActivityHomeBinding.inflate(it) }) {

    @Inject
    lateinit var sharedPrefUtils: SharedPrefUtils

    @Inject
    lateinit var mainTabStore: MainTabStore

    @Inject
    lateinit var webTabSessionStore: WebTabSessionStore

    override val viewModel: UserInfoViewModel by viewModels()
    private val myPageViewModel: MyPageViewModel by viewModels()
    private val popupViewModel: PopupViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()

    private lateinit var navHostFragment: NavHostFragment
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    private var isTabChangingByDeepLink = false

    private var mainTabs: List<MainTab> = MainTab.defaults

    private var isFirstCreate = false

    private var pendingTabId: String? = null
    private var hasTabLoadFailed = false

    private var webTabPreloadJob: Job? = null

    override fun initView() {
        setDarkSystemBars()
        GlobalEvent.resetLogoutEvent()
        fusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(this)
        if (isLocationAvailable() && isLocationServiceEnabled()) {
            val locationResult = fusedLocationProviderClient.lastLocation
            locationResult.addOnSuccessListener {
                if (it != null) {
                    popupViewModel.getPopups(
                        position = AdvertisementsPosition.SPLASH,
                        latLng = LatLng(it.latitude, it.longitude)
                    )
                }
            }
        }

        navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.navView.itemIconTintList = null
        mainTabs = MainTabResolver.resolve(mainTabStore.tabs, WebTabUrl.baseUrl(BuildConfig.DEBUG))
        buildTabMenu()
        if (mainTabStore.tabs == null) loadTabsWithoutSplash(navController) else scheduleWebTabPreload()

        viewModel.msgTextId.observe(this) {
            binding.container.showSnack(it, color = DesignSystemR.color.color_main_red)
        }
        initFlow()
        initNavController(navController)
        initNavView()
        onBackPressedDispatcher.addCallback(this, mainBackPressedCallback)
    }

    override fun sendPageView(screen: ScreenName, extraParameters: Map<ParameterName, Any>) = Unit

    private fun initFlow() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                launch {
                    popupViewModel.popups.collect { popups ->
                        val isHiddenToday = getCurrentDate() == sharedPrefUtils.getTodayNotPopupDate()
                        if (popupViewModel.consumeSplashPopup(popups, isHiddenToday)) showSplashPopup()
                    }
                }
                launch {
                    popupViewModel.serverError.collect {
                        it?.let {
                            showToast(it)
                        }
                    }
                }
            }
        }
    }

    private fun showSplashPopup() {
        val navController = navHostFragment.navController
        if (navController.currentDestination?.id == R.id.navigation_popup) return
        navController.navigate(R.id.navigation_popup)
    }

    private fun loadTabsWithoutSplash(navController: NavController) {
        lifecycleScope.launch {
            if (!mainTabStore.load()) {
                hasTabLoadFailed = true
                selectHomeIfTabStillPending()
                return@launch
            }
            mainTabs = MainTabResolver.resolve(mainTabStore.tabs, WebTabUrl.baseUrl(BuildConfig.DEBUG))
            buildTabMenu()
            navController.currentBackStackEntry?.let { entry ->
                tabShownAt(entry.destination.id, entry.arguments)?.let(::checkTab)
            }
            pendingTabId?.let { tabId ->
                pendingTabId = null
                selectTabById(tabId)
            }
            scheduleWebTabPreload()
        }
    }

    private fun scheduleWebTabPreload() {
        webTabPreloadJob?.cancel()
        webTabPreloadJob = lifecycleScope.launch {
            delay(WEB_TAB_PRELOAD_DELAY_MILLIS)
            withResumed { preloadWebTabs() }
        }
    }

    private fun preloadWebTabs() {
        val shownTabId = currentTab()?.id
        mainTabs.forEach { tab ->
            val destination = tab.destination as? MainTabDestination.Web ?: return@forEach
            if (tab.id == shownTabId) return@forEach
            webTabSessionStore.session(tab.id, destination.url).preload(webTabParkingLayout())
        }
    }

    private fun webTabParkingLayout(): WebTabParkingLayout {
        binding.container.children.filterIsInstance<WebTabParkingLayout>().firstOrNull()?.let { return it }
        val host = binding.navHostFragment
        return WebTabParkingLayout(this).also { parking ->
            binding.container.addView(parking, 0, FrameLayout.LayoutParams(host.width, host.height))
        }
    }

    private fun currentTab(): MainTab? {
        val entry = binding.navHostFragment.findNavController().currentBackStackEntry ?: return null
        return tabShownAt(entry.destination.id, entry.arguments)
    }

    private fun checkTab(tab: MainTab) {
        binding.navView.menu.findItem(tab.menuItemId)?.isChecked = true
    }

    private fun buildTabMenu() {
        val menu = binding.navView.menu
        menu.clear()
        mainTabs.forEachIndexed { index, tab ->
            val label = tab.label.ifBlank { tab.defaultLabelRes?.let(::getString).orEmpty() }
            val item = menu.add(Menu.NONE, tab.menuItemId, index, label)
            tab.defaultIconRes?.let(item::setIcon)
            loadTabIcon(tab)
        }
    }

    private fun loadTabIcon(tab: MainTab) {
        val url = tab.iconUrl ?: return
        val sizePx = (TAB_ICON_SIZE_DP * resources.displayMetrics.density).toInt()
        Glide.with(this).asBitmap().load(url).into(object : CustomTarget<Bitmap>(sizePx, sizePx) {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                val bitmap = resource.copy(resource.config ?: Bitmap.Config.ARGB_8888, false)
                binding.navView.menu.findItem(tab.menuItemId)?.icon = tabIconDrawable(bitmap, tab.selectedColor())
            }

            override fun onLoadCleared(placeholder: Drawable?) = Unit
        })
    }

    private fun tabIconDrawable(bitmap: Bitmap, selectedColor: Int): Drawable = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_checked), BitmapDrawable(resources, bitmap).apply { setTint(selectedColor) })
        addState(
            intArrayOf(),
            BitmapDrawable(resources, bitmap).apply { setTint(ContextCompat.getColor(this@MainActivity, DesignSystemR.color.gray40)) },
        )
    }

    private fun MainTab.selectedColor(): Int =
        selectedTintColor?.let { runCatching { Color.parseColor(it) }.getOrNull() }
            ?: ContextCompat.getColor(this@MainActivity, DesignSystemR.color.red)

    private val MainTab.defaultLabelRes: Int?
        get() = when (destination) {
            MainTabDestination.Home -> CommonR.string.title_home
            MainTabDestination.StoreCreate -> CommonR.string.title_add_store
            MainTabDestination.Community -> CommonR.string.title_community
            MainTabDestination.My -> CommonR.string.title_mypage
            is MainTabDestination.Web, is MainTabDestination.Deeplink -> null
        }

    private val MainTab.defaultIconRes: Int?
        get() = when (destination) {
            MainTabDestination.Home -> DesignSystemR.drawable.selector_home
            MainTabDestination.StoreCreate -> DesignSystemR.drawable.selector_write
            MainTabDestination.Community -> DesignSystemR.drawable.selector_vote
            MainTabDestination.My -> DesignSystemR.drawable.selector_mypage
            is MainTabDestination.Web, is MainTabDestination.Deeplink -> null
        }

    private fun tabOf(menuItemId: Int): MainTab? = mainTabs.firstOrNull { it.menuItemId == menuItemId }

    private fun initNavView() {
        binding.navView.setOnItemSelectedListener { item ->
            val tab = tabOf(item.itemId) ?: return@setOnItemSelectedListener false
            sendTabClickLog(tab)
            openTab(tab)
        }
        binding.navView.setOnItemReselectedListener { item ->
            val tab = tabOf(item.itemId) ?: return@setOnItemReselectedListener
            sendTabClickLog(tab)
            when {
                isShowingOtherTabScreen(tab) -> openTab(tab)
                !isTabChangingByDeepLink && tab.destination is MainTabDestination.Web && currentTab()?.id == tab.id ->
                    webTabSessionStore.existingSession(tab.id)?.scrollToTopAndRefresh()
            }
        }
        if (isFirstCreate) binding.navView.post { selectInitialTab() }
        navigateToMedalPageWithDeepLink(intent)
    }

    private fun isShowingOtherTabScreen(tab: MainTab): Boolean {
        val entry = binding.navHostFragment.findNavController().currentBackStackEntry ?: return false
        if (entry.destination.id !in TAB_DESTINATION_IDS) return false
        return tabShownAt(entry.destination.id, entry.arguments)?.id != tab.id
    }

    private fun openTab(tab: MainTab): Boolean {
        val navController = binding.navHostFragment.findNavController()
        when (val destination = tab.destination) {
            MainTabDestination.Home -> navController.navigate(R.id.navigation_home)
            MainTabDestination.StoreCreate -> navController.navigate(R.id.navigation_write)
            MainTabDestination.Community -> navController.navigate(R.id.navigation_vote)
            MainTabDestination.My -> navController.navigate(R.id.navigation_mypage)
            is MainTabDestination.Web ->
                navController.navigate(R.id.navigation_web_tab, WebTabFragment.arguments(tab.id, destination.url))

            is MainTabDestination.Deeplink -> {
                DynamicLinkActivity.launch(this, destination.link)
                return false
            }
        }
        showBottomNavigation(tab.destination != MainTabDestination.StoreCreate)
        return true
    }

    private fun sendTabClickLog(tab: MainTab) {
        if (isTabChangingByDeepLink) return
        tab.legacyLogObjectId?.let { objectId ->
            LogManager.sendClick(
                screen = ScreenName.MAIN_TAB_BAR,
                objectType = LogObjectType.TAB,
                objectId = objectId
            )
        }
        tab.clickLog?.let(SDClickLogger::send)
    }

    fun openStoreCreateKeepingTab() {
        val navController = binding.navHostFragment.findNavController()
        if (navController.currentDestination?.id == R.id.navigation_write) return
        navController.navigate(
            R.id.navigation_write,
            bundleOf(ARGUMENT_KEEPS_SELECTED_TAB to true),
        )
        showBottomNavigation(false)
    }

    fun selectWriteTab() {
        selectTabWithoutClickLog(MainTabDestination.StoreCreate)
    }

    private fun selectTabWithoutClickLog(destination: MainTabDestination) {
        val tab = mainTabs.firstOrNull { it.destination == destination }
        if (tab != null) {
            selectTabWithoutClickLog(tab)
            return
        }
        MainTab.defaults.firstOrNull { it.destination == destination }?.let(::openTab)
    }

    private fun selectTabWithoutClickLog(tab: MainTab) {
        if (!tab.isSelectable) {
            openTab(tab)
            return
        }
        isTabChangingByDeepLink = true
        try {
            binding.navView.selectedItemId = tab.menuItemId
        } finally {
            isTabChangingByDeepLink = false
        }
    }

    private fun selectTabById(tabId: String) {
        val target = MainTabDeepLinkTarget.of(
            tabs = mainTabs,
            tabId = tabId,
            isTabListLoaded = mainTabStore.tabs != null || hasTabLoadFailed,
        )
        when (target) {
            is MainTabDeepLinkTarget.Tab -> selectTabWithoutClickLog(target.tab)
            MainTabDeepLinkTarget.WaitForTabs -> pendingTabId = tabId
            MainTabDeepLinkTarget.Home -> selectTabWithoutClickLog(MainTabDestination.Home)
        }
    }

    private fun selectHomeIfTabStillPending() {
        if (pendingTabId == null) return
        pendingTabId = null
        selectTabWithoutClickLog(MainTabDestination.Home)
    }

    private fun selectInitialTab() {
        val initialTab = MainTabResolver.initialTab(mainTabs)
        if (initialTab.destination != MainTabDestination.Home) selectTabWithoutClickLog(initialTab)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        isFirstCreate = savedInstanceState == null
        if (!isFirstCreate) intent.removeExtra(DynamicLinkActivity.BROWSER)
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) resumePendingLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        navigateToMedalPageWithDeepLink(intent)
        resumePendingLink(intent)
    }

    private fun resumePendingLink(intent: Intent) {
        val link = intent.getStringExtra(EXTRA_RESUME_LINK)
        if (link.isNullOrBlank()) return
        intent.removeExtra(EXTRA_RESUME_LINK)
        startActivity(DynamicLinkActivity.getExternalIntent(this, link))
    }

    private fun initNavController(navController: NavController) {
        navController.addOnDestinationChangedListener { _, destination, arguments ->
            tabShownAt(destination.id, arguments)?.let(::checkTab)
            binding.navView.itemBackgroundResource = if (destination.id == R.id.navigation_mypage) {
                DesignSystemR.color.gray100
            } else {
                android.R.color.white
            }
            binding.divider.setBackgroundColor(
                if (destination.id == R.id.navigation_mypage) {
                    ContextCompat.getColor(this, DesignSystemR.color.gray80)
                } else {
                    ContextCompat.getColor(this, DesignSystemR.color.gray20)
                }
            )
            binding.navView.isVisible = destination.id != R.id.navigation_popup
        }
    }

    private fun tabShownAt(destinationId: Int, arguments: Bundle?): MainTab? = when (destinationId) {
        R.id.navigation_home -> mainTabs.firstOrNull { it.destination == MainTabDestination.Home }
        R.id.navigation_write -> mainTabs.firstOrNull { it.destination == MainTabDestination.StoreCreate }
            ?.takeIf { arguments?.getBoolean(ARGUMENT_KEEPS_SELECTED_TAB) != true }
        R.id.navigation_vote -> mainTabs.firstOrNull { it.destination == MainTabDestination.Community }
        R.id.navigation_mypage -> mainTabs.firstOrNull { it.destination == MainTabDestination.My }
        R.id.navigation_web_tab -> WebTabFragment.tabIdOf(arguments)?.let { id -> mainTabs.firstOrNull { it.id == id } }
        else -> null
    }

    override fun onStop() {
        webTabSessionStore.pauseAll()
        super.onStop()
    }

    override fun onDestroy() {
        webTabSessionStore.destroyAll()
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 5000) {
            if (resultCode != Activity.RESULT_OK) {
                showToast("앱 업데이트가 필요합니다!")
                finish()
            }
        } else {
            navHostFragment.childFragmentManager.fragments.forEach { fragment ->
                fragment.onActivityResult(requestCode, resultCode, data)
            }
        }
    }

    private val mainBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            handleMainBack()
        }
    }

    private fun handleMainBack() {
        val fragmentList = supportFragmentManager.fragments
        for (fragment in fragmentList) {
            if (fragment is OnBackPressedListener) {
                (fragment as OnBackPressedListener).onBackPressed()
                return
            }
        }
        if (goBackInShownWebTab()) return
        val navController = binding.navHostFragment.findNavController()
        when (navController.currentDestination?.id) {
            R.id.navigation_popup -> navController.navigateUp()
            R.id.navigation_write -> dispatchBackToNextHandler()
            R.id.navigation_home -> dispatchBackToNextHandler()
            else -> navController.navigate(R.id.navigation_home)
        }
    }

    private fun goBackInShownWebTab(): Boolean {
        val tab = currentTab()?.takeIf { it.destination is MainTabDestination.Web } ?: return false
        val session = webTabSessionStore.existingSession(tab.id)?.takeIf { it.canGoBack } ?: return false
        session.goBack()
        return true
    }

    private fun dispatchBackToNextHandler() {
        mainBackPressedCallback.isEnabled = false
        try {
            onBackPressedDispatcher.onBackPressed()
        } finally {
            mainBackPressedCallback.isEnabled = true
        }
    }

    private fun navigateToMedalPageWithDeepLink(intent: Intent) {
        if (intent.getStringExtra(DynamicLinkActivity.MEDAL).isNotNullOrEmpty()) {
            binding.navView.post {
                myPageViewModel.isMoveMedalPage = true
                selectTabWithoutClickLog(MainTabDestination.My)
            }
        } else if (intent.getStringExtra(DynamicLinkActivity.COMMUNITY).isNotNullOrEmpty()) {
            binding.navView.post {
                selectTabWithoutClickLog(MainTabDestination.Community)
            }
        } else if (intent.getStringExtra(DynamicLinkActivity.HOME).isNotNullOrEmpty()) {
            binding.navView.post {
                selectTabWithoutClickLog(MainTabDestination.Home)
            }
            val tabId = intent.getStringExtra(DynamicLinkActivity.HOME_TAB_ID)
            intent.removeExtra(DynamicLinkActivity.HOME_TAB_ID)
            HomeDeepLinkRequest.from(
                preset = intent.getStringExtra(DynamicLinkActivity.HOME_PRESET),
                tabId = tabId,
            )?.let(homeViewModel::applyHomeDeepLink)
        } else if (intent.hasExtra(DynamicLinkActivity.STORE_PREVIEW)) {
            val isStoreLanding = intent.hasExtra(DynamicLinkActivity.STORE_PREVIEW_EXPANDED)
            binding.navView.post {
                if (isStoreLanding) closeScreensAboveHome()
                selectTabWithoutClickLog(MainTabDestination.Home)
            }
        } else if (intent.hasExtra(DynamicLinkActivity.TAB)) {
            val tabId = intent.getStringExtra(DynamicLinkActivity.TAB).orEmpty()
            intent.removeExtra(DynamicLinkActivity.TAB)
            binding.navView.post { selectTabById(tabId) }
        } else if (intent.getStringExtra(DynamicLinkActivity.BROWSER).isNotNullOrEmpty()) {
            val url = intent.getStringExtra(DynamicLinkActivity.BROWSER).orEmpty()
            intent.removeExtra(DynamicLinkActivity.BROWSER)
            startActivity(WebActivity.getIntent(this, url))
        }
    }

    private fun closeScreensAboveHome() {
        if (supportFragmentManager.isStateSaved) return
        supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        dismissCancelableDialogs(supportFragmentManager)
    }

    private fun dismissCancelableDialogs(fragmentManager: FragmentManager) {
        fragmentManager.fragments.forEach { fragment ->
            if (fragment is DialogFragment && fragment.isCancelable) {
                fragment.dismissAllowingStateLoss()
            } else {
                dismissCancelableDialogs(fragment.childFragmentManager)
            }
        }
    }

    fun showBottomNavigation(state: Boolean) {
        if (isBindingInitialized()) {
            binding.navView.isVisible = state
        }
    }

    companion object {

        private const val ARGUMENT_KEEPS_SELECTED_TAB = "keepsSelectedTab"
        private const val EXTRA_RESUME_LINK = "extra_resume_link"
        private const val TAB_ICON_SIZE_DP = 24
        private const val WEB_TAB_PRELOAD_DELAY_MILLIS = 1500L
        private val TAB_DESTINATION_IDS = setOf(
            R.id.navigation_home,
            R.id.navigation_write,
            R.id.navigation_vote,
            R.id.navigation_mypage,
            R.id.navigation_web_tab,
        )

        fun getIntent(context: Context, resumeLink: String? = null): Intent =
            Intent(context, MainActivity::class.java).apply {
                if (!resumeLink.isNullOrBlank()) putExtra(EXTRA_RESUME_LINK, resumeLink)
            }
    }
}
