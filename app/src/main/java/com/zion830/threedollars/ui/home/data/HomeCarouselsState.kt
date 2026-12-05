package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeCurationCardsModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.sdui.model.section.home.carousels

data class HomeCarouselsUiState(
    val tabId: String? = null,
    val location: HomeCurationRequestLocation? = null,
    val sectionRequestId: Long = 0L,
    val carousels: Map<String, HomeCurationCarouselState> = emptyMap(),
)

data class HomeCarouselCardsRequest(
    val tabId: String,
    val carouselId: String,
    val categoryId: String,
    val location: HomeCurationRequestLocation,
    val sectionRequestId: Long,
)

object HomeCarouselsReducer {
    fun startSectionLoad(
        state: HomeCarouselsUiState,
        tabId: String?,
        location: HomeCurationRequestLocation?,
        sectionRequestId: Long,
    ): HomeCarouselsUiState = state.copy(
        tabId = tabId,
        location = location,
        sectionRequestId = sectionRequestId,
        carousels = state.carousels.mapValues { (_, carousel) ->
            carousel.copy(isLoading = false, errorMessage = null, pendingCategoryId = null)
        },
    )

    fun replace(state: HomeCarouselsUiState, items: List<SDHomeSectionItemModel>): HomeCarouselsUiState =
        state.copy(carousels = items.carousels().associate { it.carouselId to initialState(it) })

    fun append(state: HomeCarouselsUiState, items: List<SDHomeSectionItemModel>): HomeCarouselsUiState {
        val added = items.carousels().filter { it.carouselId !in state.carousels }
        if (added.isEmpty()) return state
        return state.copy(carousels = state.carousels + added.associate { it.carouselId to initialState(it) })
    }

    fun cardsRequest(
        state: HomeCarouselsUiState,
        carousel: SDHomeSectionItemModel.Carousel,
        categoryId: String,
    ): HomeCarouselCardsRequest? {
        val tabId = state.tabId?.takeIf { it.isNotBlank() } ?: return null
        val location = state.location ?: return null
        val current = state.carousels[carousel.carouselId] ?: return null
        if (current.isLoading || carousel.categoryFilters.none { it.categoryId == categoryId }) return null
        return HomeCarouselCardsRequest(
            tabId = tabId,
            carouselId = carousel.carouselId,
            categoryId = categoryId,
            location = location,
            sectionRequestId = state.sectionRequestId,
        )
    }

    fun startCategoryLoad(
        state: HomeCarouselsUiState,
        carouselId: String,
        categoryId: String,
        requestId: Long,
    ): HomeCarouselsUiState {
        val carousel = state.carousels[carouselId] ?: return state
        return state.copy(
            carousels = state.carousels + (carouselId to carousel.copy(
                isLoading = true,
                errorMessage = null,
                requestId = requestId,
                pendingCategoryId = categoryId,
            )),
        )
    }

    fun applyCategory(
        state: HomeCarouselsUiState,
        carouselId: String,
        requestId: Long,
        sectionRequestId: Long,
        cards: SDHomeCurationCardsModel,
    ): HomeCarouselsUiState {
        val carousel = state.carousels[carouselId] ?: return state
        if (state.sectionRequestId != sectionRequestId || carousel.requestId != requestId || !carousel.isLoading) return state
        val categoryId = carousel.pendingCategoryId ?: return state
        return state.copy(
            carousels = state.carousels + (carouselId to carousel.copy(
                selectedCategoryId = categoryId,
                cards = cards,
                isLoading = false,
                errorMessage = null,
                pendingCategoryId = null,
            )),
        )
    }

    fun failCategory(
        state: HomeCarouselsUiState,
        carouselId: String,
        requestId: Long,
        sectionRequestId: Long,
        message: String,
    ): HomeCarouselsUiState {
        val carousel = state.carousels[carouselId] ?: return state
        if (state.sectionRequestId != sectionRequestId || carousel.requestId != requestId || !carousel.isLoading) return state
        return state.copy(
            carousels = state.carousels + (carouselId to carousel.copy(
                isLoading = false,
                errorMessage = message,
            )),
        )
    }

    private fun initialState(carousel: SDHomeSectionItemModel.Carousel) = HomeCurationCarouselState(
        selectedCategoryId = carousel.defaultCategoryId,
        cards = SDHomeCurationCardsModel(cards = carousel.cards),
    )
}
