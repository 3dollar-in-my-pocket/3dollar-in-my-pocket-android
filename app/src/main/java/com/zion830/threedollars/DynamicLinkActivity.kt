package com.zion830.threedollars

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.TaskStackBuilder
import androidx.core.net.toUri
import com.threedollar.common.ext.isNotNullOrEmpty
import com.threedollar.common.ext.orEmpty
import com.threedollar.common.ext.toStringDefault
import com.zion830.threedollars.ui.community.poll.PollDetailActivity
import com.zion830.threedollars.ui.coupon.ui.MyCouponsActivity
import com.zion830.threedollars.ui.favorite.viewer.FavoriteViewerActivity
import com.zion830.threedollars.ui.home.data.HomeStoreLandingRequest
import com.zion830.threedollars.ui.login.ui.LoginActivity
import com.zion830.threedollars.ui.storeDetail.contributor.ui.StoreContributorActivity
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreSectionFragment
import com.zion830.threedollars.ui.storeDetail.post.model.StorePostListDeepLink
import com.zion830.threedollars.ui.storeDetail.post.ui.StorePostListActivity
import com.zion830.threedollars.ui.storeDetail.sdui.ui.StoreDetailSduiActivity
import com.zion830.threedollars.ui.storeDetail.user.ui.MoreImageActivity
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreCertificationActivity
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreReviewDetailActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DynamicLinkActivity : AppCompatActivity() {
    companion object {
        const val BOOKMARK = "bookmark"
        const val HOME = "home"
        const val MEDAL = "medal"
        const val STORE = "store"
        const val STORE_PREVIEW = "storePreview"
        const val STORE_PREVIEW_EXPANDED = "storePreviewExpanded"
        const val VISIT = "visit"
        const val POLL = "pollDetail"
        const val COMMUNITY = "community"
        const val REVIEW_LIST = "reviewList"
        const val POST_LIST = "postList"
        const val MY_COUPONS = "myCoupons"
        const val BROWSER = "browser"
        const val HOME_PRESET = "homePreset"
        const val HOME_TAB_ID = "homeTabId"
        const val STORE_CONTRIBUTORS = "store-contributors"
        const val STORE_IMAGES = "images"

        const val TAB = "tab"

        private const val LINK = "link"
        private const val EXTRA_IN_APP = "extra_in_app"
        private const val EXTRA_EXTERNAL = "extra_external"
        private const val SCHEME_DOLLARS = "dollars"
        private const val FOLDER_ID = "folderId"
        private const val FAVORITE_ID = "favoriteId"
        private const val STORE_ID = "storeId"
        private const val POLL_ID = "pollId"
        private const val ID = "id"
        private const val URL = "url"
        private const val PRESET = "preset"
        private const val TAB_ID = "tabId"
        private const val VIEW = "view"

        fun launch(context: Context, link: String) {
            Intent(context, DynamicLinkActivity::class.java).apply {
                putExtra(LINK, link)
                putExtra(EXTRA_IN_APP, true)
            }.let {
                context.startActivity(it)
            }
        }

        fun getExternalIntent(context: Context, link: String): Intent =
            Intent(context, DynamicLinkActivity::class.java).apply {
                putExtra(LINK, link)
                putExtra(EXTRA_EXTERNAL, true)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDeepLink()
    }

    private fun handleDeepLink() {
        val pushLink = intent.getStringExtra(LINK)
        val (deeplink, isExternal) = when {
            pushLink.isNotNullOrEmpty() ->
                pushLink?.let(AppSchemeLink::toAbsolute)?.toUri().orEmpty() to intent.getBooleanExtra(EXTRA_EXTERNAL, false)

            intent.data.isExternalEntryLink() -> intent.data.orEmpty() to true

            else -> {
                finish()
                return
            }
        }

        if (!GlobalApplication.isLoggedIn && !deeplink.isGuestAllowed()) {
            startActivity(LoginActivity.getIntent(this, pendingLink = deeplink.toString()))
            finish()
            return
        }

        if (isExternal) PendingDeepLink.record(deeplink.toString())
        handleDeepLinkNavigation(deeplink, isExternal = isExternal)
    }

    private fun Uri?.isExternalEntryLink(): Boolean =
        this != null && (scheme.toStringDefault().contains(SCHEME_DOLLARS) || AppLinkHost.matches(scheme, host))

    private fun Uri.isGuestAllowed(): Boolean = (lastPathSegment ?: host) == BOOKMARK

    private fun handleDeepLinkNavigation(deeplink: Uri, isExternal: Boolean) {
        StoreSectionFragment.parseLink(deeplink.toString())?.let { link ->
            startActivity(StoreDetailSduiActivity.getIntent(this, link.storeId, link.fragment))
            finish()
            return
        }

        when (deeplink.lastPathSegment ?: deeplink.host ?: "") {
            BOOKMARK -> {
                val id = deeplink.getQueryParameter(FOLDER_ID).toStringDefault()
                startActivity(Intent(this, FavoriteViewerActivity::class.java).apply {
                    putExtra(FAVORITE_ID, id)
                })
            }

            MEDAL -> {
                startActivity(MainActivity.getIntent(this).apply {
                    putExtra(MEDAL, MEDAL)
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            STORE -> {
                val id = deeplink.getQueryParameter(STORE_ID)
                val landing = HomeStoreLandingRequest.from(
                    storeId = id,
                    view = deeplink.getQueryParameter(VIEW),
                    isExternal = isExternal,
                )
                when {
                    id.isNullOrBlank() -> startActivity(MainActivity.getIntent(this))
                    landing != null -> startActivity(MainActivity.getIntent(this).apply {
                        putExtra(STORE_PREVIEW, landing.storeId)
                        putExtra(STORE_PREVIEW_EXPANDED, landing.expanded)
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                    })
                    else -> startActivity(StoreDetailSduiActivity.getIntent(this, id))
                }
            }

            STORE_CONTRIBUTORS -> {
                val id = deeplink.getQueryParameter(STORE_ID)
                if (id.isNullOrBlank()) {
                    startActivity(MainActivity.getIntent(this))
                } else {
                    startActivity(StoreContributorActivity.getIntent(this, id))
                }
            }

            STORE_IMAGES -> {
                if (deeplink.isStorePath()) {
                    val id = deeplink.getQueryParameter(STORE_ID)?.toIntOrNull()
                    startActivity(MoreImageActivity.getIntent(this, id))
                } else {
                    startActivity(MainActivity.getIntent(this))
                }
            }

            STORE_PREVIEW -> {
                val id = deeplink.getQueryParameter(STORE_ID)?.toLongOrNull()
                startActivity(MainActivity.getIntent(this).apply {
                    id?.let { putExtra(STORE_PREVIEW, it) }
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            VISIT -> {
                deeplink.getQueryParameter(STORE_ID)?.toIntOrNull()?.let { id ->
                    startActivity(StoreCertificationActivity.getIntent(this, id))
                }
            }

            POLL -> {
                val id = deeplink.getQueryParameter(POLL_ID).toStringDefault()
                startActivity(Intent(this, PollDetailActivity::class.java).apply {
                    putExtra(ID, id)
                })
            }

            COMMUNITY -> {
                startActivity(MainActivity.getIntent(this).apply {
                    putExtra(COMMUNITY, COMMUNITY)
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            HOME -> {
                startActivity(MainActivity.getIntent(this).apply {
                    putExtra(HOME, HOME)
                    deeplink.getQueryParameter(PRESET)?.let { putExtra(HOME_PRESET, it) }
                    deeplink.getQueryParameter(TAB_ID)?.let { putExtra(HOME_TAB_ID, it) }
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            REVIEW_LIST -> {
                val storeId = deeplink.getQueryParameter(STORE_ID)

                if (storeId != null) {
                    startStoreListStack(storeId, StoreReviewDetailActivity.getInstance(this, storeId.toIntOrNull() ?: 0))
                    finish()
                    return
                }
            }
            POST_LIST -> {
                val storeId = StorePostListDeepLink.validStoreId(deeplink.getQueryParameter(STORE_ID))
                if (storeId == null) {
                    startActivity(MainActivity.getIntent(this))
                } else {
                    startStoreListStack(storeId, StorePostListActivity.getIntent(this, storeId))
                }
            }

            MY_COUPONS -> startActivity(MyCouponsActivity.getIntent(this))

            TAB -> {
                val tabId = deeplink.getQueryParameter(ID)
                startActivity(MainActivity.getIntent(this).apply {
                    putExtra(TAB, tabId.orEmpty())
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            BROWSER -> {
                val url = deeplink.getQueryParameter(URL).toStringDefault()
                startActivity(MainActivity.getIntent(this).apply {
                    putExtra(BROWSER, url)
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
            }

            else -> {
                startActivity(MainActivity.getIntent(this))
            }
        }
        finish()
    }

    private fun startStoreListStack(storeId: String, listIntent: Intent) {
        val storeDetailIntent = StoreDetailSduiActivity.getIntent(this, storeId)
        if (intent.getBooleanExtra(EXTRA_IN_APP, false)) {
            startActivities(arrayOf(storeDetailIntent, listIntent))
            return
        }
        TaskStackBuilder.create(this)
            .addNextIntent(MainActivity.getIntent(this))
            .addNextIntent(storeDetailIntent)
            .addNextIntent(listIntent)
            .startActivities()
    }

    private fun Uri.isStorePath(): Boolean = host == STORE || pathSegments.contains(STORE)
}
