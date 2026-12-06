package com.threedollar.data.fake

import com.google.gson.Gson
import com.threedollar.common.base.BaseResponse
import com.threedollar.network.api.AddressApi
import com.threedollar.network.data.address.AddressKeywordSearchListResponse
import com.threedollar.network.data.address.AddressResponse
import retrofit2.Response

class FakeAddressApi : AddressApi {

    var addressResponse: Response<BaseResponse<AddressResponse>> =
        Response.success(BaseResponse(ok = true, data = AddressResponse()))

    var keywordResponse: Response<BaseResponse<AddressKeywordSearchListResponse>> =
        Response.success(BaseResponse(ok = true, data = AddressKeywordSearchListResponse()))

    val keywordRequests = mutableListOf<KeywordRequest>()

    fun givenAddressFixture(path: String) {
        addressResponse = Response.success(BaseResponse(ok = true, data = Gson().fromJson(read(path), AddressResponse::class.java)))
    }

    fun givenKeywordFixture(path: String) {
        keywordResponse = Response.success(
            BaseResponse(ok = true, data = Gson().fromJson(read(path), AddressKeywordSearchListResponse::class.java)),
        )
    }

    override suspend fun getAddressByLocation(latitude: Double, longitude: Double): Response<BaseResponse<AddressResponse>> =
        addressResponse

    override suspend fun searchByKeyword(
        query: String,
        cursor: String?,
        size: Int,
    ): Response<BaseResponse<AddressKeywordSearchListResponse>> {
        keywordRequests += KeywordRequest(query, cursor, size)
        return keywordResponse
    }

    private fun read(path: String) = requireNotNull(javaClass.classLoader?.getResource(path)).readText()

    data class KeywordRequest(val query: String, val cursor: String?, val size: Int)
}
