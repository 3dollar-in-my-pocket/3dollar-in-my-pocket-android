package com.zion830.threedollars.ui.ads

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun SduiAdMobSlot(
    adUnitId: String,
    fallbackAdUnitId: String,
    heightDp: Int,
    adListener: AdListener,
    modifier: Modifier = Modifier,
    adVisibility: Int = View.VISIBLE,
) {
    var requestUnitId by remember(adUnitId) { mutableStateOf(adUnitId) }
    val currentAdListener by rememberUpdatedState(adListener)
    val retryingAdListener = remember(requestUnitId, fallbackAdUnitId) {
        object : AdListener() {
            override fun onAdLoaded() = currentAdListener.onAdLoaded()
            override fun onAdImpression() = currentAdListener.onAdImpression()
            override fun onAdClicked() = currentAdListener.onAdClicked()
            override fun onAdOpened() = currentAdListener.onAdOpened()
            override fun onAdClosed() = currentAdListener.onAdClosed()

            override fun onAdFailedToLoad(error: LoadAdError) {
                val retryUnitId = AdMobUnitId.retryUnitId(failedUnitId = requestUnitId, fallbackUnitId = fallbackAdUnitId)
                if (retryUnitId != null) {
                    requestUnitId = retryUnitId
                } else {
                    currentAdListener.onAdFailedToLoad(error)
                }
            }
        }
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp),
        contentAlignment = Alignment.Center,
    ) {
        val widthDp = maxWidth.value.toInt()
        key(widthDp, requestUnitId) {
            AdMobSlotView(
                adUnitId = requestUnitId,
                widthDp = widthDp,
                heightDp = heightDp,
                adListener = retryingAdListener,
                adVisibility = adVisibility,
            )
        }
    }
}

@Composable
private fun AdMobSlotView(adUnitId: String, widthDp: Int, heightDp: Int, adListener: AdListener, adVisibility: Int) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            FrameLayout(context).apply {
                descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                addView(
                    AdView(context).apply {
                        visibility = adVisibility
                        setAdSize(AdSize.getInlineAdaptiveBannerAdSize(widthDp, heightDp))
                        this.adUnitId = adUnitId
                        this.adListener = adListener
                        loadAd(AdRequest.Builder().build())
                    },
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER,
                    ),
                )
            }
        },
        update = { container -> container.getChildAt(0)?.visibility = adVisibility },
        onRelease = { container -> (container.getChildAt(0) as? AdView)?.destroy() },
    )
}
