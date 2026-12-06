package com.zion830.threedollars.ui.main

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import base.compose.AppTop
import base.compose.AppTopTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.threedollar.common.R as CommonR

@AndroidEntryPoint
class WebTabFragment : Fragment() {

    @Inject
    lateinit var webTabSessionStore: WebTabSessionStore

    private var session: WebTabSession? = null
    private var topBar: View? = null

    private val tabId: String by lazy { requireArguments().getString(ARG_TAB_ID).orEmpty() }
    private val url: String by lazy { requireArguments().getString(ARG_URL).orEmpty() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val session = webTabSessionStore.session(tabId, url)
        this.session = session
        session.detach()
        val topBar = createTopBar(session).apply { isVisible = session.canGoBack }
        this.topBar = topBar
        return LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            addView(topBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            addView(session.view, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        }
    }

    private fun createTopBar(session: WebTabSession): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            AppTop(
                title = null,
                theme = AppTopTheme.Light,
                onBackClick = session::goBack,
                backContentDescription = getString(CommonR.string.cd_back),
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = session ?: return
        val webBackCallback = object : OnBackPressedCallback(session.canGoBack) {
            override fun handleOnBackPressed() {
                session.goBack()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, webBackCallback)
        session.setOnCanGoBackChangedListener { canGoBack ->
            webBackCallback.isEnabled = canGoBack
            topBar?.isVisible = canGoBack
        }
        session.enter()
    }

    override fun onResume() {
        super.onResume()
        session?.resume()
    }

    override fun onPause() {
        session?.pause()
        super.onPause()
    }

    override fun onDestroyView() {
        session?.detach()
        session = null
        topBar = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_URL = "url"
        private const val ARG_TAB_ID = "tabId"

        fun arguments(tabId: String, url: String): Bundle = bundleOf(ARG_TAB_ID to tabId, ARG_URL to url)

        fun tabIdOf(arguments: Bundle?): String? = arguments?.getString(ARG_TAB_ID)
    }
}
