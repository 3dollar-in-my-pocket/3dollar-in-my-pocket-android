package com.zion830.threedollars.ui.popup

import android.annotation.TargetApi
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.threedollar.common.base.BaseFragment
import com.threedollar.common.ext.getCurrentDate
import com.threedollar.common.ext.loadImage
import com.threedollar.common.utils.SharedPrefUtils
import com.zion830.threedollars.DynamicLinkActivity
import com.zion830.threedollars.databinding.FragmentPopupBinding
import dagger.hilt.android.AndroidEntryPoint
import zion830.com.common.base.onSingleClick
import java.net.URISyntaxException
import javax.inject.Inject

@AndroidEntryPoint
class PopupFragment : BaseFragment<FragmentPopupBinding, PopupViewModel>() {

    @Inject
    lateinit var sharedPrefUtils: SharedPrefUtils

    override val viewModel: PopupViewModel by activityViewModels()

    override fun initView() {
        binding.run {
            viewModel.popups.value.firstOrNull()?.let {
                ivPopup.loadImage(it.image.url)
            }

            tvClose.onSingleClick {
                viewModel.sendClickClose()
                findNavController().navigateUp()
            }
            tvTodayNotPopup.onSingleClick {
                viewModel.sendClickDoNotShowToday()
                sharedPrefUtils.setTodayNotPopupDate(getCurrentDate())
                findNavController().navigateUp()
            }
            ivPopup.onSingleClick {
                ivPopup.isVisible = false
                webView.isVisible = true
                viewModel.popups.value.let { popups ->
                    popups.firstOrNull()?.let { popup ->
                        viewModel.sendClickAdvertisement(popup.advertisementId.toString())
                        if (popup.link.type == "APP_SCHEME") {
                            startActivity(
                                Intent(requireContext(), DynamicLinkActivity::class.java).apply {
                                    putExtra("link", popup.link.url)
                                },
                            )
                            findNavController().navigateUp()
                        } else {
                            webView.loadUrl(popup.link.url)
                        }
                    }
                }
            }
            webView.apply {
                settings.apply {
                    javaScriptEnabled = true
                    setSupportMultipleWindows(false)
                    javaScriptCanOpenWindowsAutomatically = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    setSupportZoom(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                    layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    domStorageEnabled = true
                    databaseEnabled = true
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                    allowFileAccess = false
                    allowContentAccess = false
                }
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            }
        }
    }

    inner class WebViewClient : android.webkit.WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            if (!isAdded || activity == null) return false

            val intent = parse(url)
            return if (isIntent(url)) {
                if (isExistInfo(intent) || isExistPackage(intent))
                    start(intent)
                else
                    gotoMarket(intent)
            } else if (isMarket(url))
                start(intent)
            else
                false
        }

        @TargetApi(Build.VERSION_CODES.N)
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            if (!isAdded || activity == null) return false

            val url = request.url.toString()
            val intent = parse(url)
            return if (isIntent(url)) {
                if (isExistInfo(intent) || isExistPackage(intent))
                    start(intent)
                else
                    gotoMarket(intent)
            } else if (isMarket(url))
                start(intent)
            else
                false
        }

        private fun isIntent(url: String?) = url?.matches(Regex("^intent:?\\w*://\\S+$")) ?: false

        private fun isMarket(url: String?) = url?.matches(Regex("^market://\\S+$")) ?: false

        private fun isExistInfo(intent: Intent?): Boolean {
            return try {
                activity?.let {
                    intent != null && it.packageManager.getPackageInfo(
                        intent.`package`.toString(),
                        PackageManager.GET_ACTIVITIES
                    ) != null
                } ?: false
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }

        private fun isExistPackage(intent: Intent?): Boolean {
            return intent != null && isAdded && activity?.packageManager?.getLaunchIntentForPackage(intent.`package`.toString()) != null
        }

        private fun parse(url: String): Intent? {
            return try {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
            } catch (e: URISyntaxException) {
                null
            }
        }

        private fun start(intent: Intent?): Boolean {
            if (!isAdded || activity == null) return false
            intent?.let { startActivity(it) }
            return true
        }

        private fun gotoMarket(intent: Intent?): Boolean {
            if (!isAdded || activity == null) return false
            intent?.let {
                start(Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("market://details?id=${it.`package`}")
                })
            }
            return true
        }
    }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentPopupBinding =
        FragmentPopupBinding.inflate(inflater, container, false)

    override fun onDestroyView() {
        binding.webView.apply {
            stopLoading()
            clearHistory()
            clearCache(true)
            destroy()
        }
        super.onDestroyView()
    }
}
