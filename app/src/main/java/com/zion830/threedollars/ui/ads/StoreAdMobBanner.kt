package com.zion830.threedollars.ui.ads

import android.view.View
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDStoreAdmobSectionModel
import com.zion830.threedollars.BuildConfig
import com.threedollar.common.R as CommonR

@Composable
fun StoreAdMobBanner(
    card: SDStoreAdmobSectionModel.Card,
    onAdClick: (SDLogModel?) -> Unit,
    modifier: Modifier = Modifier,
    adVisibility: Int = View.VISIBLE,
) {
    var isFailed by remember(card) { mutableStateOf(false) }
    if (isFailed) return
    val context = LocalContext.current
    val currentCard by rememberUpdatedState(card)
    val currentOnAdClick by rememberUpdatedState(onAdClick)
    val fallbackAdUnitId = context.getString(CommonR.string.admob_store_detail_banner)
    SduiAdMobSlot(
        adUnitId = AdMobUnitId.resolve(
            serverUnitId = card.adUnitId,
            fallbackUnitId = fallbackAdUnitId,
            isDebug = BuildConfig.DEBUG,
        ),
        fallbackAdUnitId = fallbackAdUnitId,
        heightDp = card.slotHeightDp,
        adListener = remember(card) {
            object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    isFailed = true
                }

                override fun onAdClicked() {
                    currentOnAdClick(currentCard.clickLog)
                }
            }
        },
        modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        adVisibility = adVisibility,
    )
}
