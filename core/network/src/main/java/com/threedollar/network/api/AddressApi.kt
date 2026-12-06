package com.threedollar.network.api

import com.threedollar.common.base.BaseResponse
import com.threedollar.network.data.address.AddressKeywordSearchListResponse
import com.threedollar.network.data.address.AddressResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AddressApi {
    @GET("/api/v1/addresses/by-location")
    suspend fun getAddressByLocation(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
    ): Response<BaseResponse<AddressResponse>>

    @GET("/api/v1/addresses/search-by-keyword")
    suspend fun searchByKeyword(
        @Query("query") query: String,
        @Query("cursor") cursor: String?,
        @Query("size") size: Int,
    ): Response<BaseResponse<AddressKeywordSearchListResponse>>
}
