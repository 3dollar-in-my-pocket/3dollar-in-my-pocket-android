package com.zion830.threedollars.ui.webview

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.threedollar.common.R as CommonR
import com.threedollar.common.base.BaseComposeActivity
import com.zion830.threedollars.utils.showToast
import com.zion830.threedollars.DynamicLinkActivity
import com.zion830.threedollars.ExternalAppLink
import dagger.hilt.android.AndroidEntryPoint
import base.compose.ColorBlack
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

@AndroidEntryPoint
class WebActivity : BaseComposeActivity<WebViewModel>() {

    override val viewModel: WebViewModel by viewModels()

    private val url: String by lazy {
        intent.getStringExtra(EXTRA_URL) ?: ""
    }

    private val fixedTitle: String? by lazy {
        intent.getStringExtra(EXTRA_TITLE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent {
            MaterialTheme {
                WebViewScreen(
                    url = url,
                    fixedTitle = fixedTitle,
                    viewModel = viewModel,
                    onClose = { finish() },
                    onCopyUrl = { currentUrl ->
                        copyToClipboard(currentUrl)
                        showToast(CommonR.string.copy)
                    }
                )
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("URL", text)
        clipboard.setPrimaryClip(clip)
    }

    companion object {
        private const val EXTRA_URL = "extra_url"
        private const val EXTRA_TITLE = "extra_title"

        fun getIntent(context: Context, url: String, title: String? = null): Intent {
            return Intent(context, WebActivity::class.java).apply {
                putExtra(EXTRA_URL, url)
                title?.let { putExtra(EXTRA_TITLE, it) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewTopBar(
    title: String,
    onClose: () -> Unit,
    onCopyUrl: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .height(56.dp)
            .shadow(elevation = 1.dp)
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                painter = painterResource(id = com.zion830.threedollars.core.designsystem.R.drawable.ic_close_white),
                contentDescription = "Close",
                tint = ColorBlack
            )
        }

        Text(
            text = title.ifEmpty { "웹페이지" },
            style = MaterialTheme.typography.titleLarge,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp)
        )

        IconButton(
            onClick = onCopyUrl,
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Icon(
                painter = painterResource(id = DesignSystemR.drawable.ic_copy_18),
                contentDescription = "Copy URL",
                tint = Color.Black
            )
        }
    }
}

@Composable
fun WebViewScreen(
    url: String,
    viewModel: WebViewModel,
    fixedTitle: String? = null,
    onClose: () -> Unit,
    onCopyUrl: (String) -> Unit
) {
    val pageTitle by viewModel.title.collectAsState()
    val title = fixedTitle ?: pageTitle
    val currentUrl by viewModel.currentUrl.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            onClose()
        }
    }

    Scaffold(
        topBar = {
            WebViewTopBar(
                title = title,
                onClose = onClose,
                onCopyUrl = { onCopyUrl(currentUrl) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AndroidView(
                factory = { context ->
                    FrameLayout(context).apply {
                        addView(
                            WebView(context).apply {
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    setSupportZoom(true)
                                    builtInZoomControls = false
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                        val requestUrl = request.url.toString()
                                        if (ExternalAppLink.opensOutsideWebView(requestUrl)) {
                                            if (request.hasGesture() || request.isRedirect) view.openOutsideWebView(requestUrl, viewModel)
                                            return true
                                        }
                                        if (request.isForMainFrame) {
                                            view.settings.userAgentString = viewModel.browserRequest(requestUrl).userAgent
                                        }
                                        return false
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        super.onReceivedTitle(view, title)
                                        title?.let { viewModel.updateTitle(it) }
                                    }
                                }

                                webView = this
                                viewModel.updateCurrentUrl(url)
                                val request = viewModel.browserRequest(url)
                                settings.userAgentString = request.userAgent
                                loadUrl(url, request.headers)
                            },
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            ),
                        )
                    }
                },
                update = { view ->
                    (view.getChildAt(0) as WebView).url?.let { viewModel.updateCurrentUrl(it) }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun WebView.openOutsideWebView(url: String, viewModel: WebViewModel) {
    if (ExternalAppLink.isAppScheme(url)) {
        DynamicLinkActivity.launch(context, url)
        return
    }
    ExternalAppLink.open(context, url) { fallbackUrl ->
        val request = viewModel.browserRequest(fallbackUrl)
        settings.userAgentString = request.userAgent
        loadUrl(fallbackUrl, request.headers)
    }
}

@Preview(showBackground = true)
@Composable
fun WebViewTopBarPreview() {
    MaterialTheme {
        WebViewTopBar(
            title = "예제 웹페이지 타이틀",
            onClose = {},
            onCopyUrl = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WebViewTopBarEmptyTitlePreview() {
    MaterialTheme {
        WebViewTopBar(
            title = "",
            onClose = {},
            onCopyUrl = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WebViewTopBarLongTitlePreview() {
    MaterialTheme {
        WebViewTopBar(
            title = "이것은 매우 긴 웹페이지 타이틀입니다. 오버플로우 처리를 확인하기 위한 예제입니다.",
            onClose = {},
            onCopyUrl = {}
        )
    }
}
