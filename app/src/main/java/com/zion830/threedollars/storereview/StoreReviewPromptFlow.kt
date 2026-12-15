package com.zion830.threedollars.storereview

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.atomic.AtomicBoolean

data class StoreReviewPromptConfig(
    val experimentVariant: String?,
    val intervalDays: Long?,
)

interface StoreReviewPromptHistory {
    fun lastRequestedAtMillis(): Long?

    fun saveRequestedAtMillis(millis: Long)
}

fun interface PreparedReviewFlow {
    fun launchOnForegroundActivity(): Boolean
}

class StoreReviewPromptFlow(
    private val config: () -> StoreReviewPromptConfig,
    private val history: StoreReviewPromptHistory,
    private val nowMillis: () -> Long,
    private val waitForCompletionScreenClosed: suspend () -> Unit,
    private val prepareReviewFlow: suspend () -> PreparedReviewFlow?,
    private val sendRequestLog: (StoreReviewPromptTrigger) -> Unit,
) {
    private val isRunning = AtomicBoolean(false)

    suspend fun run(trigger: StoreReviewPromptTrigger): Boolean {
        if (!isEligible()) return false
        if (!isRunning.compareAndSet(false, true)) return false
        return try {
            requestAfterCompletionScreenClosed(trigger)
        } finally {
            isRunning.set(false)
        }
    }

    private suspend fun requestAfterCompletionScreenClosed(trigger: StoreReviewPromptTrigger): Boolean = coroutineScope {
        val prepared = async { prepareReviewFlow() }
        waitForCompletionScreenClosed()
        val launched = prepared.await()?.launchOnForegroundActivity() == true
        if (launched) {
            history.saveRequestedAtMillis(nowMillis())
            sendRequestLog(trigger)
        }
        launched
    }

    private fun isEligible(): Boolean {
        val current = config()
        return StoreReviewPromptPolicy.isPromptVariant(current.experimentVariant) &&
            StoreReviewPromptPolicy.isOutsideInterval(history.lastRequestedAtMillis(), current.intervalDays, nowMillis())
    }
}
