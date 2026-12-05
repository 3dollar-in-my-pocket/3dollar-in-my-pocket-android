package com.zion830.threedollars.ui.community.data

import com.threedollar.domain.community.data.AdvertisementModelV2
import com.threedollar.domain.community.data.PollItem

sealed class PollListData {
    class Poll(val pollItem: PollItem) : PollListData()
    class Ad(val advertisementModelV2: AdvertisementModelV2) : PollListData()

    data object AdMob : PollListData()
}

private const val DEFAULT_AD_INDEX = 1

fun List<PollListData.Poll>.withAdCard(advertisement: AdvertisementModelV2?): List<PollListData> {
    if (isEmpty()) return this
    val adCard = advertisement?.let { PollListData.Ad(it) } ?: PollListData.AdMob
    val targetIndex = (advertisement?.let { it.metadata.exposureIndex } ?: DEFAULT_AD_INDEX).coerceIn(0, size)
    return toMutableList<PollListData>().apply { add(targetIndex, adCard) }
}
