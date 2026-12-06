package com.zion830.threedollars.ui.main

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WebTabFragment : Fragment() {

    @Inject
    lateinit var webTabSessionStore: WebTabSessionStore

    private var session: WebTabSession? = null

    private val tabId: String by lazy { requireArguments().getString(ARG_TAB_ID).orEmpty() }
    private val url: String by lazy { requireArguments().getString(ARG_URL).orEmpty() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val session = webTabSessionStore.session(tabId, url)
        this.session = session
        session.detach()
        return FrameLayout(requireContext()).apply {
            setBackgroundColor(Color.WHITE)
            addView(session.view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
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
        session.setOnCanGoBackChangedListener { canGoBack -> webBackCallback.isEnabled = canGoBack }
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
        super.onDestroyView()
    }

    companion object {
        private const val ARG_URL = "url"
        private const val ARG_TAB_ID = "tabId"

        fun arguments(tabId: String, url: String): Bundle = bundleOf(ARG_TAB_ID to tabId, ARG_URL to url)

        fun tabIdOf(arguments: Bundle?): String? = arguments?.getString(ARG_TAB_ID)
    }
}
