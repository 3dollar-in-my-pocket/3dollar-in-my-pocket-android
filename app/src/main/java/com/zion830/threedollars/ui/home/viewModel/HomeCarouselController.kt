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

    fun onCardVisible(carouselId: String, cardId: String, impressionLog: SDLogModel?) {
        impressionLog ?: return
        if (!cardImpressionDedup.shouldSend(carouselId, cardId)) return
        SDLogSender.sendImpression(impressionLog)
    }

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
