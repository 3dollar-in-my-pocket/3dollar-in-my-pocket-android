package com.zion830.threedollars.storereview

import java.util.concurrent.atomic.AtomicBoolean

data class StoreReviewPromptConfig(
    val experimentVariant: String?,
    val intervalDays: Long?,
)

interface StoreReviewPromptHistory {
    fun lastRequestedAtMillis(): Long?

    fun saveRequestedAtMillis(millis: Long)
}

class StoreReviewPromptFlow(
    private val config: () -> StoreReviewPromptConfig,
    private val history: StoreReviewPromptHistory,
    private val nowMillis: () -> Long,
    private val waitForCompletionScreenClosed: suspend () -> Unit,
    private val launchReviewFlow: suspend () -> Boolean,
    private val sendRequestLog: (StoreReviewPromptTrigger) -> Unit,
) {
    private val isRunning = AtomicBoolean(false)

    suspend fun run(trigger: StoreReviewPromptTrigger): Boolean {
        if (!isEligible()) return false
        if (!isRunning.compareAndSet(false, true)) return false
        return try {
            waitForCompletionScreenClosed()
            val launched = launchReviewFlow()
            if (launched) {
                history.saveRequestedAtMillis(nowMillis())
                sendRequestLog(trigger)
            }
            launched
        } finally {
            isRunning.set(false)
        }
    }

    private fun isEligible(): Boolean {
        val current = config()
        return StoreReviewPromptPolicy.isPromptVariant(current.experimentVariant) &&
            StoreReviewPromptPolicy.isOutsideInterval(history.lastRequestedAtMillis(), current.intervalDays, nowMillis())
    }
}
