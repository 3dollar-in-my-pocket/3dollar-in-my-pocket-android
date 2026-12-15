package com.zion830.threedollars.storereview

import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewManager
import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import com.threedollar.abtest.source.ABTestDataSource
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.utils.SharedPrefUtils
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class StoreReviewPrompter @Inject constructor(
    abTestDataSource: ABTestDataSource,
    sharedPrefUtils: SharedPrefUtils,
    private val reviewManager: ReviewManager,
    private val foregroundActivityTracker: ForegroundActivityTracker,
) {
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler { _, throwable ->
            Firebase.crashlytics.recordException(throwable)
        },
    )

    private val flow = StoreReviewPromptFlow(
        config = {
            StoreReviewPromptConfig(
                experimentVariant = abTestDataSource.getActivatedABTestValue(StoreReviewPromptPolicy.EXPERIMENT_KEY),
                intervalDays = abTestDataSource.getLong(StoreReviewPromptPolicy.INTERVAL_DAYS_KEY),
            )
        },
        history = object : StoreReviewPromptHistory {
            override fun lastRequestedAtMillis(): Long? = sharedPrefUtils.getStoreReviewPromptRequestedAtMillis()

            override fun saveRequestedAtMillis(millis: Long) {
                sharedPrefUtils.saveStoreReviewPromptRequestedAtMillis(millis)
            }
        },
        nowMillis = System::currentTimeMillis,
        waitForCompletionScreenClosed = { delay(COMPLETION_SCREEN_CLOSE_DELAY_MILLIS) },
        prepareReviewFlow = ::prepareReviewFlow,
        sendRequestLog = { LogManager.sendEvent(it.requestEvent()) },
    )

    fun request(trigger: StoreReviewPromptTrigger) {
        scope.launch { flow.run(trigger) }
    }

    private suspend fun prepareReviewFlow(): PreparedReviewFlow? {
        val reviewInfo = reviewManager.requestReviewFlow().awaitResultOrNull() ?: return null
        return PreparedReviewFlow {
            val activity = foregroundActivityTracker.resumedActivity ?: return@PreparedReviewFlow false
            reviewManager.launchReviewFlow(activity, reviewInfo)
            true
        }
    }

    private suspend fun <T> Task<T>.awaitResultOrNull(): T? = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (continuation.isActive) continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }

    companion object {
        private const val COMPLETION_SCREEN_CLOSE_DELAY_MILLIS = 800L
    }
}
