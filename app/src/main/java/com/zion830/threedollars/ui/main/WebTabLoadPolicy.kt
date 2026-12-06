package com.zion830.threedollars.ui.main

object WebTabLoadPolicy {

    const val STALE_INTERVAL_MILLIS: Long = 10 * 60 * 1000L

    enum class Action(val reattachesHeldAnalytics: Boolean) {
        LoadInitialPage(reattachesHeldAnalytics = false),
        ReloadCurrentPage(reattachesHeldAnalytics = false),
        Keep(reattachesHeldAnalytics = true),
    }

    data class LoadRecord(
        val accessToken: String,
        val loadedAtMillis: Long,
    )

    fun actionOnEnter(lastLoad: LoadRecord?, currentAccessToken: String, nowMillis: Long): Action = when {
        lastLoad == null -> Action.LoadInitialPage
        lastLoad.accessToken != currentAccessToken -> Action.LoadInitialPage
        nowMillis - lastLoad.loadedAtMillis >= STALE_INTERVAL_MILLIS -> Action.ReloadCurrentPage
        else -> Action.Keep
    }
}
