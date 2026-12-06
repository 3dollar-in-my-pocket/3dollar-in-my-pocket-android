package com.zion830.threedollars.ui.main

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView

class WebTabScrollTopTracker {

    private val mainHandler = Handler(Looper.getMainLooper())

    var isContentAtTop: Boolean = true
        private set

    @SuppressLint("JavascriptInterface")
    fun attach(webView: WebView) {
        webView.addJavascriptInterface(Bridge(), BRIDGE_NAME)
    }

    fun onPageFinished(webView: WebView) {
        isContentAtTop = true
        webView.evaluateJavascript(INSTALL_SCRIPT, null)
    }

    private inner class Bridge {
        @JavascriptInterface
        fun onScrollTopChanged(atTop: Boolean) {
            mainHandler.post { isContentAtTop = atTop }
        }
    }

    private companion object {
        const val BRIDGE_NAME = "ThreeDollarsWebTab"
        const val INSTALL_SCRIPT = "(function(){if(window.__threeDollarsScrollTopTracker){return;}" +
            "window.__threeDollarsScrollTopTracker=true;var verticalTop=0;var lastAtTop=true;" +
            "document.addEventListener('scroll',function(e){var t=e.target;" +
            "if(t&&t.nodeType===1&&t.scrollHeight>t.clientHeight){verticalTop=t.scrollTop;}" +
            "var atTop=window.scrollY<=0&&verticalTop<=0;" +
            "if(atTop!==lastAtTop){lastAtTop=atTop;$BRIDGE_NAME.onScrollTopChanged(atTop);}}," +
            "{capture:true,passive:true});})();"
    }
}
