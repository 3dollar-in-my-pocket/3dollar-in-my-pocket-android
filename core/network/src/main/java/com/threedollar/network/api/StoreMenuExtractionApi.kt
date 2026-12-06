package com.threedollar.network.api

import com.threedollar.common.base.BaseResponse
import com.threedollar.network.data.store.StoreMenuExtractionListResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface StoreMenuExtractionApi {
    @Multipart
    @POST("/api/v1/store-menu-extractions")
    suspend fun extractStoreMenus(
        @Part file: MultipartBody.Part,
    ): Response<BaseResponse<StoreMenuExtractionListResponse>>
}
