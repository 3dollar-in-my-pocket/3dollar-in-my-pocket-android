package com.threedollar.common.analytics

enum class EventName(val value: String) {
    Click("click"),
    IMPRESSION("impression"),
    HOME_REOPEN("home_reopen"),
    EDIT_STORE_COMPLETE("edit_store_complete"),
    APP_REVIEW_REQUEST("app_review_request");

    override fun toString(): String = value
}
