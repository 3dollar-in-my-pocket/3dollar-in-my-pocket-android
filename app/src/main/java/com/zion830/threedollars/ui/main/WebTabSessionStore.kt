package com.zion830.threedollars.ui.main

import android.content.Context
import com.threedollar.common.utils.SharedPrefUtils
import com.threedollar.network.util.AppUserAgent
import com.zion830.threedollars.BuildConfig
import com.zion830.threedollars.ui.webview.InAppBrowserHeaders
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class WebTabSessionStore @Inject constructor(
    @ActivityContext private val context: Context,
    private val sharedPrefUtils: SharedPrefUtils,
) {
    private val sessions = mutableMapOf<String, WebTabSession>()

    fun session(tabId: String, url: String): WebTabSession {
        sessions[tabId]?.takeIf { it.url == url }?.let { return it }
        sessions.remove(tabId)?.destroy()
        return WebTabSession(
            context = context,
            url = url,
            requestOf = ::browserRequest,
            accessToken = { sharedPrefUtils.getAccessToken().orEmpty() },
        ).also { sessions[tabId] = it }
    }

    fun existingSession(tabId: String): WebTabSession? = sessions[tabId]

    fun pauseAll() {
        sessions.values.forEach(WebTabSession::pause)
    }

    fun destroyAll() {
        sessions.values.forEach(WebTabSession::destroy)
        sessions.clear()
    }

    private fun browserRequest(url: String) = InAppBrowserHeaders.build(
        url = url,
        token = sharedPrefUtils.getAccessToken(),
        userAgent = AppUserAgent.value,
        isDebug = BuildConfig.DEBUG,
    )
}
