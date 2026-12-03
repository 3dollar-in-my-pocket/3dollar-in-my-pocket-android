package com.zion830.threedollars.ui.home.viewModel

import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.home.SDHomeCurationCategoryFilterModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.threedollar.domain.screen.repository.ScreenRepository
import com.zion830.threedollars.ui.home.data.HomeCarouselsReducer
import com.zion830.threedollars.ui.home.data.HomeCarouselsUiState
import com.zion830.threedollars.ui.home.data.HomeCurationCardImpressionDedup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 탭 하나의 캐러셀 칩 재조회와 캐러셀 안 카드 노출 로그. 세 탭이 같은 동작을 하도록 탭마다 하나씩 둔다.
 * 상태([HomeCarouselsUiState])는 소유자가 들고 있고, 이 클래스는 [readState]·[updateState] 로만 읽고 쓴다.
 */
internal class HomeCarouselController(
    private val scope: CoroutineScope,
    private val screenRepository: ScreenRepository,
    private val readState: () -> HomeCarouselsUiState,
    private val updateState: ((HomeCarouselsUiState) -> HomeCarouselsUiState) -> Unit,
) {
    private val categoryJobs = mutableMapOf<String, Job>()
    private val cardImpressionDedup = HomeCurationCardImpressionDedup()
    private var requestSerial = 0L

    fun selectCategory(carousel: SDHomeSectionItemModel.Carousel, category: SDHomeCurationCategoryFilterModel) {
        SDLogSender.sendClick(category.clickLog)
        requestCategory(carousel, category.categoryId)
    }

    fun retry(carousel: SDHomeSectionItemModel.Carousel) {
        val categoryId = readState().carousels[carousel.carouselId]?.pendingCategoryId ?: return
        requestCategory(carousel, categoryId)
    }

    /** 캐러셀 안 카드 노출. 같은 칩 목록 안에서는 카드당 한 번만 보낸다. */
    fun onCardVisible(carouselId: String, cardId: String, impressionLog: SDLogModel?) {
        impressionLog ?: return
        if (!cardImpressionDedup.shouldSend(carouselId, cardId)) return
        SDLogSender.sendImpression(impressionLog)
    }

    /** 목록을 새로 불러올 때 부른다. 진행 중인 칩 조회를 끊고 카드 노출 기록을 비운다. */
    fun cancelAll() {
        categoryJobs.values.forEach { it.cancel() }
        categoryJobs.clear()
        cardImpressionDedup.resetAll()
    }

    private fun requestCategory(carousel: SDHomeSectionItemModel.Carousel, categoryId: String) {
        val request = HomeCarouselsReducer.cardsRequest(readState(), carousel, categoryId) ?: return
        val carouselId = request.carouselId
        categoryJobs.remove(carouselId)?.cancel()
        val requestId = ++requestSerial
        updateState { HomeCarouselsReducer.startCategoryLoad(it, carouselId, categoryId, requestId) }
        categoryJobs[carouselId] = scope.launch {
            try {
                screenRepository.getHomeCurationCards(
                    tabId = request.tabId,
                    carouselId = carouselId,
                    categoryId = categoryId,
                    mapLatitude = request.location.mapLatitude,
                    mapLongitude = request.location.mapLongitude,
                    maxDistanceM = request.location.maxDistanceM,
                    deviceLatitude = request.location.deviceLatitude,
                    deviceLongitude = request.location.deviceLongitude,
                ).collect { response ->
                    val cards = response.data
                    updateState {
                        if (response.ok && cards != null) {
                            HomeCarouselsReducer.applyCategory(it, carouselId, requestId, request.sectionRequestId, cards)
                        } else {
                            HomeCarouselsReducer.failCategory(it, carouselId, requestId, request.sectionRequestId, response.message.orEmpty())
                        }
                    }
                    if (response.ok && cards != null) cardImpressionDedup.reset(carouselId)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateState { HomeCarouselsReducer.failCategory(it, carouselId, requestId, request.sectionRequestId, "") }
            }
        }
    }
}
