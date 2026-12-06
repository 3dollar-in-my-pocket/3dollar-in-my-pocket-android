package com.threedollar.domain.feed.repository

import com.threedollar.domain.feed.model.FeedPageModel

interface FeedRepository {
    suspend fun getLocalNewsFeeds(
        cursor: String?,
        mapLatitude: Double?,
        mapLongitude: Double?,
        maxDistanceM: Double?,
        deviceLatitude: Double?,
        deviceLongitude: Double?,
        size: Int = DEFAULT_PAGE_SIZE,
    ): Result<FeedPageModel>

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
