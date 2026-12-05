package com.zion830.threedollars.ui.home.data

import com.threedollar.common.sdui.model.section.home.SDHomeCurationCardsModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.common.sdui.model.section.home.carousels

/**
 * 한 탭 목록 안 캐러셀들의 칩 선택·카드 상태. 세 탭(주변 가게·요즘 뜨는·동네 소식)이 같은 구조로 하나씩 갖는다.
 *
 * @property tabId 캐러셀이 들어 있는 바텀시트 탭 id. 칩 재조회 경로에 그대로 쓴다. 서버가 탭 id 를 주지 않았으면 null 이고, 그때는 재조회하지 않는다.
 * @property location 이 목록을 불러온 위치. 칩 재조회도 같은 위치로 보낸다.
 * @property sectionRequestId 목록 조회 번호. 목록이 바뀐 뒤 늦게 온 칩 응답을 버리는 데 쓴다.
 */
data class HomeCarouselsUiState(
    val tabId: String? = null,
    val location: HomeCurationRequestLocation? = null,
    val sectionRequestId: Long = 0L,
    val carousels: Map<String, HomeCurationCarouselState> = emptyMap(),
)

/** 칩 재조회 요청 (`/section/curation/{tabId}/carousel/{carouselId}/cards`). */
data class HomeCarouselCardsRequest(
    val tabId: String,
    val carouselId: String,
    val categoryId: String,
    val location: HomeCurationRequestLocation,
    val sectionRequestId: Long,
)

object HomeCarouselsReducer {
    /** 목록을 새로 불러오기 시작하면 진행 중인 칩 로딩·오류 표시를 지우고 새 목록 번호로 바꾼다. */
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

    /** 새 목록(첫 페이지)의 캐러셀로 바꾼다. 서버 기본 칩과 초기 카드로 시작한다. */
    fun replace(state: HomeCarouselsUiState, items: List<SDHomeSectionItemModel>): HomeCarouselsUiState =
        state.copy(carousels = items.carousels().associate { it.carouselId to initialState(it) })

    /** 다음 페이지에서 새로 온 캐러셀만 더한다. 이미 있는 캐러셀의 칩 선택은 그대로 둔다. */
    fun append(state: HomeCarouselsUiState, items: List<SDHomeSectionItemModel>): HomeCarouselsUiState {
        val added = items.carousels().filter { it.carouselId !in state.carousels }
        if (added.isEmpty()) return state
        return state.copy(carousels = state.carousels + added.associate { it.carouselId to initialState(it) })
    }

    /**
     * 칩 재조회 요청을 만든다. 탭 id·위치를 모르거나, 같은 캐러셀이 이미 조회 중이거나, 캐러셀에 없는 칩이면 null.
     * 탭 id 는 캐러셀이 들어 있는 탭의 것을 쓴다 (주변 가게면 서버가 준 주변 가게 탭 id).
     */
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
