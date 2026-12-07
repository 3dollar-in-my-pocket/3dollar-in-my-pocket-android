package com.threedollar.common.listener

import android.app.Activity
import android.content.Context

interface ActivityStarter {
    fun startStoreDetailActivity(
        context: Context,
        storeId: Int? = null,
        startCertification: Boolean = false,
        deepLinkStoreId: String? = null
    )

    fun startBossDetailActivity(context: Context, storeId: String? = null, deepLinkStoreId: String? = null)

    fun startFavoriteActivity(context: Context)

    fun activityNavigateToMainActivityOnCloseIfNeeded(activity: Activity)
}