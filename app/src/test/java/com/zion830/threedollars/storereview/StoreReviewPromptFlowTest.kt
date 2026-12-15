package com.zion830.threedollars.storereview

import com.threedollar.common.analytics.EventName
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class StoreReviewPromptFlowTest {

    private val now = TimeUnit.DAYS.toMillis(1_000)

    private class Recorder(private val initialRequestedAt: Long?) : StoreReviewPromptHistory {
        var waited = 0
        var launched = 0
        var savedAt: Long? = null
        val loggedTriggers = mutableListOf<StoreReviewPromptTrigger>()

        override fun lastRequestedAtMillis(): Long? = savedAt ?: initialRequestedAt

        override fun saveRequestedAtMillis(millis: Long) {
            savedAt = millis
        }
    }

    private fun flow(
        recorder: Recorder,
        variant: String? = "test",
        intervalDays: Long? = null,
        launchSucceeds: Boolean = true,
    ) = StoreReviewPromptFlow(
        config = { StoreReviewPromptConfig(experimentVariant = variant, intervalDays = intervalDays) },
        history = recorder,
        nowMillis = { now },
        waitForCompletionScreenClosed = { recorder.waited++ },
        launchReviewFlow = {
            recorder.launched++
            launchSucceeds
        },
        sendRequestLog = { recorder.loggedTriggers += it },
    )

    private fun requestAfterVisit(flow: StoreReviewPromptFlow, isExist: Boolean): Boolean = runBlocking {
        StoreReviewPromptTrigger.afterVisitCertified(isExist)?.let { flow.run(it) } ?: false
    }

    private fun requestAfterReview(flow: StoreReviewPromptFlow, isEdit: Boolean, rating: Int): Boolean = runBlocking {
        StoreReviewPromptTrigger.afterReviewSubmitted(isEdit, rating)?.let { flow.run(it) } ?: false
    }

    @Test
    fun `TH1742_TC1_실험값이_control이면_방문인증과_리뷰5점_모두_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder, variant = "control")

        assertFalse(requestAfterVisit(flow, isExist = true))
        assertFalse(requestAfterReview(flow, isEdit = false, rating = 5))

        assertEquals(0, recorder.launched)
        assertNull(recorder.savedAt)
        assertTrue(recorder.loggedTriggers.isEmpty())
    }

    @Test
    fun `TH1742_TC1_실험값이_없거나_fetch에_실패하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder, variant = null)

        assertFalse(requestAfterVisit(flow, isExist = true))
        assertFalse(requestAfterReview(flow, isEdit = false, rating = 5))

        assertEquals(0, recorder.launched)
    }

    @Test
    fun `TH1742_TC2_실험값이_test이고_가게있어요로_인증하면_화면이_닫힌뒤_한번_요청하고_visit로그를_남긴다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertTrue(requestAfterVisit(flow, isExist = true))

        assertEquals(1, recorder.waited)
        assertEquals(1, recorder.launched)
        assertEquals(now, recorder.savedAt)
        assertEquals(listOf(StoreReviewPromptTrigger.VISIT), recorder.loggedTriggers)
    }

    @Test
    fun `TH1742_TC2_가게없어요로_인증하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertFalse(requestAfterVisit(flow, isExist = false))

        assertEquals(0, recorder.launched)
    }

    @Test
    fun `TH1742_TC3_실험값이_test이고_리뷰를_5점으로_새로_쓰면_요청하고_review로그를_남긴다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertTrue(requestAfterReview(flow, isEdit = false, rating = 5))

        assertEquals(1, recorder.launched)
        assertEquals(listOf(StoreReviewPromptTrigger.REVIEW), recorder.loggedTriggers)
    }

    @Test
    fun `TH1742_TC3_리뷰가_4점이하이거나_수정이면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        (1..4).forEach { rating -> assertFalse(requestAfterReview(flow, isEdit = false, rating = rating)) }
        assertFalse(requestAfterReview(flow, isEdit = true, rating = 5))

        assertEquals(0, recorder.launched)
    }

    @Test
    fun `TH1742_TC4_마지막_요청후_간격안이면_다시_인증해도_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = now - TimeUnit.DAYS.toMillis(89))
        val flow = flow(recorder)

        assertFalse(requestAfterVisit(flow, isExist = true))

        assertEquals(0, recorder.launched)
    }

    @Test
    fun `TH1742_TC4_한번_요청한뒤_바로_다시_인증하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertTrue(requestAfterVisit(flow, isExist = true))
        assertFalse(requestAfterReview(flow, isEdit = false, rating = 5))

        assertEquals(1, recorder.launched)
    }

    @Test
    fun `TH1742_TC4_기본간격_90일이_지나면_다시_요청한다`() {
        val recorder = Recorder(initialRequestedAt = now - TimeUnit.DAYS.toMillis(90))
        val flow = flow(recorder)

        assertTrue(requestAfterVisit(flow, isExist = true))
    }

    @Test
    fun `TH1742_TC4_원격설정_간격일수를_따른다`() {
        val recorder = Recorder(initialRequestedAt = now - TimeUnit.DAYS.toMillis(30))
        val flow = flow(recorder, intervalDays = 30)

        assertTrue(requestAfterVisit(flow, isExist = true))
    }

    @Test
    fun `TH1742_TC4_팝업요청에_실패하면_시각을_저장하지_않아_다음에_다시_시도한다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder, launchSucceeds = false)

        assertFalse(requestAfterVisit(flow, isExist = true))

        assertNull(recorder.savedAt)
        assertTrue(recorder.loggedTriggers.isEmpty())
    }

    @Test
    fun `TH1742_TC2_요청로그는_트리거별_화면과_trigger값을_담는다`() {
        val visit = StoreReviewPromptTrigger.VISIT.requestEvent()
        val review = StoreReviewPromptTrigger.REVIEW.requestEvent()

        assertEquals(EventName.APP_REVIEW_REQUEST, visit.name)
        assertEquals("app_review_request", visit.name.value)
        assertEquals(ScreenName.VISIT_STORE, visit.screen)
        assertEquals(mapOf(ParameterName.TRIGGER to "visit"), visit.extraParameters)
        assertEquals(ScreenName.REVIEW_BOTTOM_SHEET, review.screen)
        assertEquals(mapOf(ParameterName.TRIGGER to "review"), review.extraParameters)
    }
}
