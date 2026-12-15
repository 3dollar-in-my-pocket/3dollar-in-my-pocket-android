package com.zion830.threedollars.storereview

import com.threedollar.common.analytics.EventName
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class StoreReviewPromptFlowTest {

    private val now = TimeUnit.DAYS.toMillis(1_000)

    private class Recorder(private val initialRequestedAt: Long?) : StoreReviewPromptHistory {
        val steps = mutableListOf<String>()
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
        reviewInfoAvailable: Boolean = true,
        hasForegroundActivity: Boolean = true,
        waitUntil: CompletableDeferred<Unit>? = null,
    ) = StoreReviewPromptFlow(
        config = { StoreReviewPromptConfig(experimentVariant = variant, intervalDays = intervalDays) },
        history = recorder,
        nowMillis = { now },
        waitForCompletionScreenClosed = {
            recorder.steps += "wait-start"
            yield()
            waitUntil?.await()
            recorder.steps += "wait-end"
        },
        prepareReviewFlow = {
            recorder.steps += "prepare"
            if (reviewInfoAvailable) {
                PreparedReviewFlow {
                    recorder.steps += "launch"
                    recorder.launched++
                    hasForegroundActivity
                }
            } else {
                null
            }
        },
        sendRequestLog = { recorder.loggedTriggers += it },
    )

    private fun requestAfterVisit(flow: StoreReviewPromptFlow, isSuccess: Boolean = true, isExist: Boolean): Boolean = runBlocking {
        StoreReviewPromptTrigger.afterVisitCertified(isSuccess, isExist)?.let { flow.run(it) } ?: false
    }

    private fun requestAfterReview(flow: StoreReviewPromptFlow, isSuccess: Boolean = true, isEdit: Boolean, rating: Int): Boolean = runBlocking {
        StoreReviewPromptTrigger.afterReviewSubmitted(isSuccess, isEdit, rating)?.let { flow.run(it) } ?: false
    }

    @Test
    fun `TH1742_TC1_실험값이_control이면_방문인증과_리뷰5점_모두_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder, variant = "control")

        assertFalse(requestAfterVisit(flow, isExist = true))
        assertFalse(requestAfterReview(flow, isEdit = false, rating = 5))

        assertTrue(recorder.steps.isEmpty())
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

        assertEquals(listOf("wait-start", "prepare", "wait-end", "launch"), recorder.steps)
        assertEquals(1, recorder.launched)
        assertEquals(now, recorder.savedAt)
        assertEquals(listOf(StoreReviewPromptTrigger.VISIT), recorder.loggedTriggers)
    }

    @Test
    fun `TH1742_TC2_가게없어요로_인증하거나_인증요청이_실패하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertFalse(requestAfterVisit(flow, isExist = false))
        assertFalse(requestAfterVisit(flow, isSuccess = false, isExist = true))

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
    fun `TH1742_TC3_리뷰가_4점이하이거나_수정이거나_등록에_실패하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        (1..4).forEach { rating -> assertFalse(requestAfterReview(flow, isEdit = false, rating = rating)) }
        assertFalse(requestAfterReview(flow, isEdit = true, rating = 5))
        assertFalse(requestAfterReview(flow, isSuccess = false, isEdit = false, rating = 5))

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
    fun `TH1742_TC4_한번_요청한뒤_바로_리뷰5점을_써도_요청하지_않는다`() {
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
    fun `TH1742_TC4_원격설정_간격일수가_음수이면_기본90일을_쓴다`() {
        val recorder = Recorder(initialRequestedAt = now - TimeUnit.DAYS.toMillis(30))
        val flow = flow(recorder, intervalDays = -1)

        assertFalse(requestAfterVisit(flow, isExist = true))
    }

    @Test
    fun `TH1742_TC4_리뷰정보를_못받거나_보이는화면이_없으면_시각을_저장하지_않아_다음에_다시_시도한다`() {
        val noReviewInfo = Recorder(initialRequestedAt = null)
        val noActivity = Recorder(initialRequestedAt = null)

        assertFalse(requestAfterVisit(flow(noReviewInfo, reviewInfoAvailable = false), isExist = true))
        assertFalse(requestAfterVisit(flow(noActivity, hasForegroundActivity = false), isExist = true))

        assertNull(noReviewInfo.savedAt)
        assertNull(noActivity.savedAt)
        assertTrue(noReviewInfo.loggedTriggers.isEmpty() && noActivity.loggedTriggers.isEmpty())
    }

    @Test
    fun `TH1742_TC4_요청이_진행중일때_들어온_두번째_트리거는_무시한다`() = runBlocking {
        val recorder = Recorder(initialRequestedAt = null)
        val gate = CompletableDeferred<Unit>()
        val flow = flow(recorder, waitUntil = gate)

        val first = async { flow.run(StoreReviewPromptTrigger.VISIT) }
        yield()
        val second = flow.run(StoreReviewPromptTrigger.REVIEW)
        gate.complete(Unit)

        assertFalse(second)
        assertTrue(first.await())
        assertEquals(listOf(StoreReviewPromptTrigger.VISIT), recorder.loggedTriggers)
    }

    @Test
    fun `TH1742_TC5_방문인증_유도모달에서_가게있어요로_인증에_성공하면_방문인증화면과_같은규칙으로_visit요청한다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertTrue(requestAfterVisit(flow, isSuccess = true, isExist = true))

        assertEquals(listOf("wait-start", "prepare", "wait-end", "launch"), recorder.steps)
        assertEquals(listOf(StoreReviewPromptTrigger.VISIT), recorder.loggedTriggers)
    }

    @Test
    fun `TH1742_TC5_방문인증_유도모달에서_가게없어요를_누르거나_인증에_실패하면_요청하지_않는다`() {
        val recorder = Recorder(initialRequestedAt = null)
        val flow = flow(recorder)

        assertFalse(requestAfterVisit(flow, isSuccess = true, isExist = false))
        assertFalse(requestAfterVisit(flow, isSuccess = false, isExist = true))

        assertTrue(recorder.steps.isEmpty())
    }

    @Test
    fun `TH1742_TC5_방문인증_유도모달도_실험값이_control이거나_간격안이면_요청하지_않는다`() {
        val control = Recorder(initialRequestedAt = null)
        val withinInterval = Recorder(initialRequestedAt = now - TimeUnit.DAYS.toMillis(1))

        assertFalse(requestAfterVisit(flow(control, variant = "control"), isExist = true))
        assertFalse(requestAfterVisit(flow(withinInterval), isExist = true))

        assertEquals(0, control.launched + withinInterval.launched)
    }

    @Test
    fun `TH1742_TC2_요청로그는_app_review_request이고_트리거별_화면과_trigger값을_담는다`() {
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
