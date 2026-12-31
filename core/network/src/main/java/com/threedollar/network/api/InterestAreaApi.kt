package com.threedollar.network.api

import com.threedollar.common.base.BaseResponse
import com.threedollar.network.data.interestarea.InterestAreaListResponse
import com.threedollar.network.data.interestarea.InterestAreaResponse
import com.threedollar.network.request.InterestAreaSaveRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InterestAreaApi {
    @GET("/api/v1/my/interest-areas")
    suspend fun getInterestAreas(
        @Query("cursor") cursor: String?,
        @Query("size") size: Int,
    ): Response<BaseResponse<InterestAreaListResponse>>

    @PUT("/api/v1/my/interest-area")
    suspend fun saveInterestArea(
        @Body request: InterestAreaSaveRequest,
    ): Response<BaseResponse<InterestAreaResponse>>

    @DELETE("/api/v1/my/interest-area/{interestAreaId}")
    suspend fun deleteInterestArea(
        @Path("interestAreaId") interestAreaId: String,
    ): Response<BaseResponse<String>>
}
