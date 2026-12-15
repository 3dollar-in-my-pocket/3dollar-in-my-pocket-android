package com.zion830.threedollars.storereview

import com.threedollar.common.analytics.CustomEvent
import com.threedollar.common.analytics.EventName
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName

enum class StoreReviewPromptTrigger(val logValue: String, val screen: ScreenName) {
    VISIT("visit", ScreenName.VISIT_STORE),
    REVIEW("review", ScreenName.REVIEW_BOTTOM_SHEET),
    ;

    fun requestEvent(): CustomEvent = CustomEvent(
        screen = screen,
        name = EventName.APP_REVIEW_REQUEST,
        extraParameters = mapOf(ParameterName.TRIGGER to logValue),
    )

    companion object {
        private const val PROMPT_REVIEW_RATING = 5

        fun afterVisitCertified(isSuccess: Boolean, isExist: Boolean): StoreReviewPromptTrigger? =
            VISIT.takeIf { isSuccess && isExist }

        fun afterReviewSubmitted(isSuccess: Boolean, isEdit: Boolean, rating: Int): StoreReviewPromptTrigger? =
            REVIEW.takeIf { isSuccess && !isEdit && rating == PROMPT_REVIEW_RATING }
    }
}
