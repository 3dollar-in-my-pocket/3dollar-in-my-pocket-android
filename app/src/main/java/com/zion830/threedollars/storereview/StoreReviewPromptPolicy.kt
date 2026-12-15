package com.zion830.threedollars.storereview

import java.util.concurrent.TimeUnit

object StoreReviewPromptPolicy {
    const val EXPERIMENT_KEY = "abtest_store_review_prompt"
    const val INTERVAL_DAYS_KEY = "store_review_prompt_interval_days"
    const val DEFAULT_INTERVAL_DAYS = 90L
    private const val PROMPT_VARIANT = "test"

    fun isPromptVariant(variant: String?): Boolean = variant?.trim() == PROMPT_VARIANT

    fun isOutsideInterval(lastRequestedAtMillis: Long?, intervalDays: Long?, nowMillis: Long): Boolean {
        val lastRequestedAt = lastRequestedAtMillis ?: return true
        if (nowMillis < lastRequestedAt) return true
        val days = intervalDays?.takeIf { it >= 0 } ?: DEFAULT_INTERVAL_DAYS
        return nowMillis - lastRequestedAt >= TimeUnit.DAYS.toMillis(days)
    }
}
