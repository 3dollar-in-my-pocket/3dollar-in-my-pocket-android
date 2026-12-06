package com.zion830.threedollars.ui.main

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView

class WebTabScrollTopTracker {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var pageGeneration = 0

    var isContentAtTop: Boolean = false
        private set

    @SuppressLint("JavascriptInterface")
    fun attach(webView: WebView) {
        webView.addJavascriptInterface(Bridge(), BRIDGE_NAME)
    }

    fun onPageStarted() {
        pageGeneration += 1
        isContentAtTop = false
    }

    fun onPageFinished(webView: WebView) {
        webView.evaluateJavascript(installScript(pageGeneration), null)
    }

    fun onMainFrameFailed() {
        isContentAtTop = true
    }

    private inner class Bridge {
        @JavascriptInterface
        fun onScrollTopChanged(generation: Int, atTop: Boolean) {
            mainHandler.post {
                if (generation == pageGeneration) isContentAtTop = atTop
            }
        }
    }

    private companion object {
        const val BRIDGE_NAME = "ThreeDollarsWebTab"

        fun installScript(generation: Int): String = "(function(){var w=window;var g=$generation;" +
            "function report(v){$BRIDGE_NAME.onScrollTopChanged(g,v);}" +
            "if(w.__threeDollarsScrollTop){w.__threeDollarsScrollGeneration=g;report(w.__threeDollarsScrollTop());return;}" +
            "w.__threeDollarsScrollGeneration=g;var scrolled=new Set();" +
            "function isVertical(e){return e&&e.nodeType===1&&e.scrollHeight>e.clientHeight;}" +
            "function track(e){if(!isVertical(e)){return;}if(e.scrollTop>0){scrolled.add(e);}else{scrolled.delete(e);}}" +
            "function atTop(){scrolled.forEach(function(e){if(!e.isConnected||e.scrollTop<=0){scrolled.delete(e);}});" +
            "return w.scrollY<=0&&scrolled.size===0;}" +
            "document.querySelectorAll('*').forEach(track);" +
            "var last=atTop();w.__threeDollarsScrollTop=atTop;report(last);" +
            "document.addEventListener('scroll',function(e){track(e.target);var now=atTop();" +
            "if(now!==last){last=now;$BRIDGE_NAME.onScrollTopChanged(w.__threeDollarsScrollGeneration,now);}}," +
            "{capture:true,passive:true});})();"
    }
}
