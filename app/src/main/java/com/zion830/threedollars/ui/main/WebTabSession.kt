package com.zion830.threedollars.ui.main

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import base.compose.AppTop
import base.compose.AppTopTheme
import com.zion830.threedollars.DynamicLinkActivity
import com.zion830.threedollars.ui.webview.InAppBrowserRequest
import java.io.ByteArrayInputStream
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

class WebTabSession(
    private val context: Context,
    val url: String,
    private val requestOf: (String) -> InAppBrowserRequest,
    private val accessToken: () -> String,
    private val nowMillis: () -> Long = SystemClock::elapsedRealtime,
) {
    private val analyticsGate = WebTabAnalyticsGate()
    private val scrollTopTracker = WebTabScrollTopTracker()
    private var lastLoad: WebTabLoadPolicy.LoadRecord? = null
    private var onCanGoBackChanged: ((Boolean) -> Unit)? = null

    private val topBar = ComposeView(context).apply {
        isVisible = false
        setContent {
            AppTop(
                title = null,
                theme = AppTopTheme.Light,
                onBackClick = ::goBack,
                backContentDescription = context.getString(CommonR.string.cd_back),
            )
        }
    }

    private val refreshLayout = SwipeRefreshLayout(context).apply {
        setColorSchemeResources(DesignSystemR.color.red)
        setOnRefreshListener { reloadCurrentPage() }
        setOnChildScrollUpCallback { _, _ -> webView.canScrollVertically(-1) || !scrollTopTracker.isContentAtTop }
    }

    private var webView: WebView = createWebView()

    val view: View = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.WHITE)
        addView(topBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        addView(refreshLayout, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    val canGoBack: Boolean get() = webView.canGoBack()

    fun setOnCanGoBackChangedListener(listener: ((Boolean) -> Unit)?) {
        onCanGoBackChanged = listener
    }

    fun preload(width: Int, height: Int) {
        if (lastLoad != null) return
        if (view.parent == null && width > 0 && height > 0) {
            view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
            view.layout(0, 0, width, height)
        }
        analyticsGate.hold()
        loadInitialPage()
    }

    fun enter() {
        val action = WebTabLoadPolicy.actionOnEnter(lastLoad, accessToken(), nowMillis())
        releaseAnalytics(reattachHeldTagScript = action == WebTabLoadPolicy.Action.Keep)
        when (action) {
            WebTabLoadPolicy.Action.LoadInitialPage -> {
                if (lastLoad != null) replaceWebView()
                loadInitialPage()
            }

            WebTabLoadPolicy.Action.ReloadCurrentPage -> {
                refreshLayout.isRefreshing = true
                reloadCurrentPage()
            }

            WebTabLoadPolicy.Action.Keep -> Unit
        }
    }

    fun scrollToTopAndRefresh() {
        webView.evaluateJavascript(SCROLL_TO_TOP_SCRIPT, null)
        webView.scrollTo(0, 0)
        refreshLayout.isRefreshing = true
        reloadCurrentPage()
    }

    fun goBack() {
        if (webView.canGoBack()) webView.goBack()
    }

    fun resume() {
        webView.onResume()
    }

    fun pause() {
        webView.onPause()
    }

    fun detach() {
        onCanGoBackChanged = null
        (view.parent as? ViewGroup)?.removeView(view)
    }

    fun destroy() {
        detach()
        destroyWebView(webView)
    }

    private fun loadInitialPage() {
        recordLoad()
        val request = requestOf(url)
        webView.settings.userAgentString = request.userAgent
        webView.loadUrl(url, request.headers)
    }

    private fun reloadCurrentPage() {
        recordLoad()
        webView.reload()
    }

    private fun recordLoad() {
        lastLoad = WebTabLoadPolicy.LoadRecord(accessToken = accessToken(), loadedAtMillis = nowMillis())
    }

    private fun releaseAnalytics(reattachHeldTagScript: Boolean) {
        val heldTagScriptUrl = analyticsGate.release() ?: return
        if (!reattachHeldTagScript) return
        WebTabAnalyticsGate.reattachTagScript(heldTagScriptUrl)?.let { script -> webView.evaluateJavascript(script, null) }
    }

    private fun replaceWebView() {
        destroyWebView(webView)
        webView = createWebView()
        updateCanGoBack(false)
    }

    private fun destroyWebView(target: WebView) {
        refreshLayout.removeView(target)
        target.stopLoading()
        target.destroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(): WebView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        webChromeClient = WebChromeClient()
        webViewClient = TabWebViewClient()
        scrollTopTracker.attach(this)
        refreshLayout.addView(this, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private fun updateCanGoBack(canGoBack: Boolean) {
        topBar.isVisible = canGoBack
        onCanGoBackChanged?.invoke(canGoBack)
    }

    private inner class TabWebViewClient : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val target = request.url
            if (target.scheme.orEmpty().startsWith(APP_SCHEME_PREFIX)) {
                DynamicLinkActivity.launch(view.context, target.toString())
                return true
            }
            if (request.isForMainFrame) {
                view.settings.userAgentString = requestOf(target.toString()).userAgent
            }
            return false
        }

        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            if (!analyticsGate.shouldBlock(request.url.toString())) return null
            return blockedResponse()
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            super.doUpdateVisitedHistory(view, url, isReload)
            if (view === webView) updateCanGoBack(view.canGoBack())
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            if (view !== webView) return
            refreshLayout.isRefreshing = false
            scrollTopTracker.onPageFinished(view)
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            super.onReceivedError(view, request, error)
            if (view === webView && request.isForMainFrame) refreshLayout.isRefreshing = false
        }
    }

    private fun blockedResponse(): WebResourceResponse = WebResourceResponse(
        BLOCKED_MIME_TYPE,
        BLOCKED_ENCODING,
        BLOCKED_STATUS_CODE,
        BLOCKED_REASON,
        mapOf(CACHE_CONTROL_HEADER to NO_STORE),
        ByteArrayInputStream(ByteArray(0)),
    )

    private companion object {
        const val APP_SCHEME_PREFIX = "dollars"
        const val BLOCKED_MIME_TYPE = "text/plain"
        const val BLOCKED_ENCODING = "utf-8"
        const val BLOCKED_STATUS_CODE = 404
        const val BLOCKED_REASON = "Not Found"
        const val CACHE_CONTROL_HEADER = "Cache-Control"
        const val NO_STORE = "no-store"
        const val SCROLL_TO_TOP_SCRIPT = "(function(){window.scrollTo(0,0);" +
            "document.querySelectorAll('*').forEach(function(e){if(e.scrollTop>0){e.scrollTop=0;}});})();"
    }
}
