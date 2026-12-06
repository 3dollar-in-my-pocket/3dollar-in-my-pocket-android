package com.zion830.threedollars.ui.main

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView

class WebTabScrollTopTracker {

    private val mainHandler = Handler(Looper.getMainLooper())

    var isContentAtTop: Boolean = false
        private set

    @SuppressLint("JavascriptInterface")
    fun attach(webView: WebView) {
        webView.addJavascriptInterface(Bridge(), BRIDGE_NAME)
    }

    fun onPageStarted() {
        isContentAtTop = false
    }

    fun onPageFinished(webView: WebView) {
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
        const val INSTALL_SCRIPT = "(function(){var w=window;" +
            "if(w.__threeDollarsScrollTop){$BRIDGE_NAME.onScrollTopChanged(w.__threeDollarsScrollTop());return;}" +
            "var scrolled=new Set();" +
            "function isVertical(e){return e&&e.nodeType===1&&e.scrollHeight>e.clientHeight;}" +
            "function track(e){if(!isVertical(e)){return;}if(e.scrollTop>0){scrolled.add(e);}else{scrolled.delete(e);}}" +
            "function atTop(){scrolled.forEach(function(e){if(!e.isConnected||e.scrollTop<=0){scrolled.delete(e);}});" +
            "return w.scrollY<=0&&scrolled.size===0;}" +
            "document.querySelectorAll('*').forEach(track);" +
            "var last=atTop();w.__threeDollarsScrollTop=atTop;$BRIDGE_NAME.onScrollTopChanged(last);" +
            "document.addEventListener('scroll',function(e){track(e.target);var now=atTop();" +
            "if(now!==last){last=now;$BRIDGE_NAME.onScrollTopChanged(now);}},{capture:true,passive:true});})();"
    }
}
