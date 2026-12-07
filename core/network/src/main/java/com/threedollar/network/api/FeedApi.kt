package com.threedollar.network.api

import com.threedollar.common.base.BaseResponse
import com.threedollar.network.data.feed.FeedListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface FeedApi {
    @GET("/api/v1/feed-ticket/{ticketId}/feeds")
    suspend fun getFeeds(
        @Path("ticketId") ticketId: String,
        @Query("cursor") cursor: String?,
        @Query("size") size: Int,
        @Query("mapLatitude") mapLatitude: Double?,
        @Query("mapLongitude") mapLongitude: Double?,
        @Query("maxDistanceM") maxDistanceM: Double?,
        @Header("X-Device-Latitude") deviceLatitude: Double?,
        @Header("X-Device-Longitude") deviceLongitude: Double?,
    ): Response<BaseResponse<FeedListResponse>>
}
