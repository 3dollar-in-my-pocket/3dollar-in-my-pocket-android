package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabsModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetViewType
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCardsModel
import com.threedollar.common.sdui.model.section.home.SDHomeCurationSectionModel

data class HomeCurationUiState(
    val tabs: List<SDHomeBottomSheetTabModel> = emptyList(),
    val selectedTabId: String? = null,
    val section: SDHomeCurationSectionModel? = null,
    val carouselState: HomeCarouselsUiState = HomeCarouselsUiState(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val carousels: Map<String, HomeCurationCarouselState>
        get() = carouselState.carousels

    val sectionRequestId: Long
        get() = carouselState.sectionRequestId

    val sectionTabId: String?
        get() = carouselState.tabId

    val requestLocation: HomeCurationRequestLocation?
        get() = carouselState.location

    val selectedViewType: String?
        get() = tabs.firstOrNull { it.tabId == selectedTabId }?.viewType

    val isCurationTabSelected: Boolean
        get() = selectedViewType == SDHomeBottomSheetViewType.CURATION

    val isNewsTabSelected: Boolean
        get() = selectedViewType == SDHomeBottomSheetViewType.NEWS

    val isStoreListVisible: Boolean
        get() = !isCurationTabSelected && !isNewsTabSelected
}

data class HomeCurationCarouselState(
    val selectedCategoryId: String,
    val cards: SDHomeCurationCardsModel,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val requestId: Long = 0L,
    val pendingCategoryId: String? = null,
)

data class HomeCurationRequestLocation(
    val mapLatitude: Double,
    val mapLongitude: Double,
    val deviceLatitude: Double?,
    val deviceLongitude: Double?,
    val maxDistanceM: Double? = null,
)

object HomeCurationStateReducer {
    fun updateTabs(
        state: HomeCurationUiState,
        tabs: SDHomeBottomSheetTabsModel,
        resetSelection: Boolean = false,
    ): HomeCurationUiState {
        val supportedTabs = tabs.tabs.filter { it.viewType in SDHomeBottomSheetViewType.supported }
        val selectedTabId = state.selectedTabId
            ?.takeIf { current -> !resetSelection && supportedTabs.any { it.tabId == current } }
            ?: supportedTabs.firstOrNull { it.defaultSelected }?.tabId
            ?: supportedTabs.firstOrNull()?.tabId
        return state.copy(tabs = supportedTabs, selectedTabId = selectedTabId)
    }

    fun selectTab(state: HomeCurationUiState, tabId: String): HomeCurationUiState {
        if (state.selectedTabId == tabId || state.tabs.none { it.tabId == tabId }) return state
        return state.copy(selectedTabId = tabId)
    }

    fun startSectionLoad(
        state: HomeCurationUiState,
        tabId: String,
        location: HomeCurationRequestLocation,
        requestId: Long,
    ): HomeCurationUiState = state.copy(
        isLoading = true,
        errorMessage = null,
        carouselState = HomeCarouselsReducer.startSectionLoad(state.carouselState, tabId, location, requestId),
    )

    fun applySection(state: HomeCurationUiState, section: SDHomeCurationSectionModel, requestId: Long): HomeCurationUiState {
        if (state.sectionRequestId != requestId || !state.isLoading) return state
        return state.copy(
            section = section,
            carouselState = HomeCarouselsReducer.replace(state.carouselState, section.items),
            isLoading = false,
            errorMessage = null,
        )
    }

    fun failSection(state: HomeCurationUiState, message: String, requestId: Long): HomeCurationUiState {
        if (state.sectionRequestId != requestId || !state.isLoading) return state
        return state.copy(isLoading = false, errorMessage = message)
    }

    fun startCategoryLoad(
        state: HomeCurationUiState,
        carouselId: String,
        categoryId: String,
        requestId: Long,
    ): HomeCurationUiState = state.withCarousels(HomeCarouselsReducer.startCategoryLoad(state.carouselState, carouselId, categoryId, requestId))

    fun applyCategory(
        state: HomeCurationUiState,
        carouselId: String,
        requestId: Long,
        sectionRequestId: Long,
        cards: SDHomeCurationCardsModel,
    ): HomeCurationUiState = state.withCarousels(HomeCarouselsReducer.applyCategory(state.carouselState, carouselId, requestId, sectionRequestId, cards))

    fun failCategory(
        state: HomeCurationUiState,
        carouselId: String,
        requestId: Long,
        sectionRequestId: Long,
        message: String,
    ): HomeCurationUiState = state.withCarousels(HomeCarouselsReducer.failCategory(state.carouselState, carouselId, requestId, sectionRequestId, message))

    /** 캐러셀 상태가 그대로면 같은 인스턴스를 돌려줘 늦은 응답이 recomposition 을 만들지 않게 한다. */
    private fun HomeCurationUiState.withCarousels(next: HomeCarouselsUiState): HomeCurationUiState =
        if (next === carouselState) this else copy(carouselState = next)
}
